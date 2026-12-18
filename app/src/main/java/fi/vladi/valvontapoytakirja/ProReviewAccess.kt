package fi.vladi.valvontapoytakirja

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

internal data class ReviewDemoConfig(val enabled: Boolean, val verifier: String) {
    val available: Boolean get() = enabled && Regex("[a-f0-9]{64}").matches(verifier)

    fun accepts(rawCode: String): Boolean {
        if (!available || rawCode.length > 128) return false
        val code = rawCode.trim()
        if (!Regex("PRO-[0-9A-F]{24}").matches(code)) return false
        val expected = ByteArray(32) { verifier.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        val received = MessageDigest.getInstance("SHA-256").digest(code.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(expected, received)
    }
}

internal fun proReviewConfig(
    release: Boolean, debug: Boolean, preview: Boolean, checkout: Boolean,
    developer: Boolean, verifier: String,
): ReviewDemoConfig = ReviewDemoConfig(release && !debug && !preview && checkout && !developer, verifier)

internal fun productionReviewConfig() = proReviewConfig(
    BuildConfig.PRO_REVIEW_ENABLED, BuildConfig.DEBUG, BuildConfig.OFFLINE_PREVIEW,
    BuildConfig.PREMIUM_CHECKOUT_ENABLED, BuildConfig.PRO_DEVELOPER_TEST, BuildConfig.PRO_REVIEW_CODE_SHA256,
)

/** Only unlocks the sample-only app review area; never grants a payment, Drive or trial entitlement. */
internal class ProReviewAccessStore(
    context: Context,
    private val config: ReviewDemoConfig = productionReviewConfig(),
) {
    private val prefs = context.applicationContext.getSharedPreferences("pro_play_review_demo_v1", Context.MODE_PRIVATE)
    val available: Boolean get() = config.available

    fun active(): Boolean = available && runCatching {
        val saved = prefs.getString("proof", null) ?: return@runCatching false
        MessageDigest.isEqual(Base64.decode(saved, Base64.NO_WRAP), proof(create = false))
    }.getOrDefault(false)

    fun activate(code: String): Boolean {
        if (!config.accepts(code)) return false
        return runCatching {
            val value = Base64.encodeToString(proof(create = true), Base64.NO_WRAP)
            prefs.edit().putString("proof", value).commit() && active()
        }.getOrDefault(false)
    }

    fun deactivate(): Boolean {
        runCatching { prefs.edit().remove("proof").commit() }
        runCatching { synchronized(lock) { keyStore().deleteEntry(KEY_ALIAS) } }
        return !active()
    }

    private fun proof(create: Boolean): ByteArray = synchronized(lock) {
        val store = keyStore()
        val key = store.getKey(KEY_ALIAS, null) as? SecretKey ?: run {
            check(create)
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore").apply {
                init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY).build())
            }.generateKey()
        }
        // Rotating the per-app verifier invalidates old local approvals.
        Mac.getInstance("HmacSHA256").apply { init(key) }
            .doFinal(("tarkastus-pro-play-review-demo-v1:" + config.verifier).toByteArray(Charsets.UTF_8))
    }

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private companion object {
        const val KEY_ALIAS = "tarkastus_pro_play_review_demo_v1"
        val lock = Any()
    }
}
