package fi.vladi.valvontapoytakirja

import com.android.billingclient.api.Purchase
import org.json.JSONObject
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

internal const val PLAY_LOCAL_ANCHOR = "pro-play-device-v1"
internal const val PLAY_OFFLINE_WINDOW = 7L * 24L * 60L * 60L * 1000L

/** Only a validated-online Play query creates a new lease; its end is not a subscription expiry. */
internal fun playOfflineReceipt(now: OfflineClock): OfflineReceipt? {
    if (now.elapsed < 0L || now.wall <= 0L || now.wall > Long.MAX_VALUE - PLAY_OFFLINE_WINDOW) return null
    return OfflineReceipt(PLAY_LOCAL_ANCHOR, now.wall + PLAY_OFFLINE_WINDOW,
        now.wall, now.boot, now.elapsed, now.wall)
}

internal fun verifyPlaySignature(publicKey: String, data: String, signature: String): Boolean = runCatching {
    val decoder = Base64.getDecoder()
    val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(decoder.decode(publicKey)))
    Signature.getInstance("SHA1withRSA").run {
        initVerify(key)
        update(data.toByteArray(Charsets.UTF_8))
        verify(decoder.decode(signature))
    }
}.getOrDefault(false)

internal fun verifyProPurchase(purchase: Purchase, packageName: String, key: String): Boolean =
    purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isSuspended &&
        PREMIUM_PRODUCT in purchase.products && purchase.purchaseToken.isNotBlank() &&
        verifyPlaySignature(key, purchase.originalJson, purchase.signature) &&
        runCatching {
            val payload = JSONObject(purchase.originalJson)
            payload.getString("packageName") == packageName &&
                (payload.optString("purchaseToken").ifBlank { payload.optString("token") }) == purchase.purchaseToken
        }.getOrDefault(false)
