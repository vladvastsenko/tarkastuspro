package fi.vladi.valvontapoytakirja

import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class ProPlayEntitlementTest {
    @Test fun leaseEndsSevenDaysAfterCheckAndRejectsRollbackAcrossBoot() {
        val now = OfflineClock(42, 500L, 1_800_000_000_000L)
        val lease = requireNotNull(playOfflineReceipt(now))
        assertEquals(PLAY_OFFLINE_WINDOW, lease.expiresAt - lease.trustedAt)
        assertNotNull(lease.advance(PLAY_LOCAL_ANCHOR, now.copy(elapsed = now.elapsed + PLAY_OFFLINE_WINDOW - 1)))
        assertNull(lease.advance(PLAY_LOCAL_ANCHOR, now.copy(elapsed = now.elapsed + PLAY_OFFLINE_WINDOW)))
        assertNull(lease.advance(PLAY_LOCAL_ANCHOR, now.copy(boot = 43, elapsed = 2L, wall = now.wall - 1)))
        assertNull(lease.advance("legacy-account", now))
    }

    @Test fun checksSignedPayloadAndRejectsModifiedPurchase() {
        val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val key = Base64.getEncoder().encodeToString(pair.public.encoded)
        val data = """{"packageName":"fi.vladi.tarkastuspro","purchaseToken":"fixture"}"""
        val signature = Signature.getInstance("SHA1withRSA").run {
            initSign(pair.private)
            update(data.toByteArray(Charsets.UTF_8))
            Base64.getEncoder().encodeToString(sign())
        }
        assertTrue(verifyPlaySignature(key, data, signature))
        assertFalse(verifyPlaySignature(key, data.replace("fixture","another"), signature))
        assertFalse(verifyPlaySignature("not a key", data, signature))
    }
}
