package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class OfflineWorkPolicyTest {
    private val now = OfflineClock(4, elapsed = 1_000L, wall = 800_000L)
    private fun verified(state: SubscriptionState, uid: String = "user") =
        VerifiedSubscription(uid, state, expiresAt = 12_000L, offlineExpiresAt = 10_000L, verifiedAt = 2_000L)

    @Test fun freeRequiresValidationUnlessWithinRecentHandoff() {
        assertFalse(canStartLocalWork(false, false, 0, 0))
        assertTrue(canStartLocalWork(false, true, 0, 50))
        assertTrue(canStartLocalWork(false, false, 50 + FREE_HANDOFF_MS, 51))
        assertFalse(canStartLocalWork(false, false, 50 + FREE_HANDOFF_MS, 50 + FREE_HANDOFF_MS))
        assertTrue(canStartLocalWork(true, false, 0, 50))
    }

    @Test fun onlyPaidVerifiedAccountAndStatesCanEstablishReceipt() {
        for (state in SubscriptionState.entries) {
            val proof = OfflineReceipt.accept(verified(state), now, 990L)
            assertEquals(state.name, state in setOf(SubscriptionState.ACTIVE, SubscriptionState.CANCELLED, SubscriptionState.GRACE_PERIOD), proof != null)
        }
        val proof = OfflineReceipt.accept(verified(SubscriptionState.ACTIVE), now, 990L)!!
        assertNotNull(proof.advance("user", now))
        assertNull(proof.advance(null, now))
        assertNull(proof.advance("different-user", now))
        assertNull(OfflineReceipt.accept(VerifiedSubscription("user", SubscriptionState.ACTIVE, Long.MAX_VALUE), now, 0L))
    }

    @Test fun monotonicExpiryIsNotExtendedByWallClockAndNormalRebootDoesNotRestartReceipt() {
        val proof = OfflineReceipt.accept(verified(SubscriptionState.ACTIVE), now, 900L)!!
        val unchanged = now.copy(elapsed = 2_000, wall = now.wall - 100)
        assertEquals(3_100L, proof.advance("user", unchanged)!!.trustedAt)
        assertNull(proof.advance("user", now.copy(elapsed = 8_900, wall = now.wall - 100)))
        val checkpoint = proof.advance("user", now.copy(elapsed = 2_000, wall = now.wall + 1_000))!!
        val reboot = now.copy(boot = 5, elapsed = 200, wall = now.wall + 2_000)
        assertEquals(4_100L, checkpoint.advance("user", reboot)!!.trustedAt)
        assertNull(checkpoint.advance("user", reboot.copy(wall = now.wall - 5)))
        assertNull(checkpoint.advance("user", reboot.copy(wall = now.wall + 10_000)))
    }
}
