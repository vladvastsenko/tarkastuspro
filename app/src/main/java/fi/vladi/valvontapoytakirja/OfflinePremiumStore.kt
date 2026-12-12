package fi.vladi.valvontapoytakirja

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal fun offlineClock(context: Context) = OfflineClock(
    Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1),
    SystemClock.elapsedRealtime(),
    System.currentTimeMillis()
)

/** Device-bound cache, never included in the exported ZIP, Drive files or Android backups. */
internal enum class ReceiptKind(val fileName: String, val keyAlias: String) {
    PAID("pro-play-offline-premium-v2", "pro-play-offline-entitlement-v2"),
    TRIAL("pro-offline-trial-v1", "pro-offline-trial-entitlement-v1")
}
internal class OfflinePremiumStore(context: Context, private val kind: ReceiptKind = ReceiptKind.PAID) {
    private val marker = AtomicFile(File(context.noBackupFilesDir, kind.fileName))
    @Volatile var receipt: OfflineReceipt? = load()
        private set
    private var persisted = receipt

    fun replace(value: OfflineReceipt) {
        receipt = value
        save(value)
    }

    fun clear() {
        receipt = null
        persisted = null
        marker.delete()
    }

    fun valid(uid: String?, now: OfflineClock, checkpoint: Boolean, force: Boolean = false): Boolean {
        val anchor = receipt ?: return false
        if (uid != anchor.uid) return false
        val advanced = anchor.advance(uid, now) ?: run {
            if (checkpoint) clear() // Never revive an expired or rolled-back proof on this installation.
            return false
        }
        if (checkpoint && (force || persisted == null || advanced.boot != persisted?.boot ||
            advanced.trustedAt - (persisted?.trustedAt ?: 0L) >= 30_000L)) {
            receipt = advanced
            save(advanced)
        }
        return true
    }

    private fun key(create: Boolean): SecretKey {
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keys.getKey(kind.keyAlias, null)
        if (existing is SecretKey) return existing
        check(create) { "Offline Premium key unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(kind.keyAlias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build())
            generateKey()
        }
    }

    private fun load(): OfflineReceipt? = runCatching {
        val bytes = marker.readFully()
        require(bytes.size in 29..4096)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        val fields = JSONObject(cipher.doFinal(bytes.copyOfRange(12, bytes.size)).decodeToString())
        OfflineReceipt(fields.getString("uid"), fields.getLong("expires"), fields.getLong("trusted"),
            fields.getInt("boot"), fields.getLong("elapsed"), fields.getLong("wall"))
    }.getOrNull()

    private fun save(value: OfflineReceipt) {
        var stream: java.io.FileOutputStream? = null
        try {
            val fields = JSONObject().put("uid", value.uid).put("expires", value.expiresAt)
                .put("trusted", value.trustedAt).put("boot", value.boot)
                .put("elapsed", value.elapsedAt).put("wall", value.wallHighWater)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key(true))
            check(cipher.iv.size == 12)
            val encoded = cipher.iv + cipher.doFinal(fields.toString().encodeToByteArray())
            stream = marker.startWrite()
            stream.write(encoded)
            marker.finishWrite(stream)
            persisted = value
        } catch (_: Exception) {
            stream?.let(marker::failWrite)
        }
    }

}
