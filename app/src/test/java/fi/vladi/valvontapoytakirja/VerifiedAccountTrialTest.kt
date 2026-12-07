package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class VerifiedAccountTrialTest {
    private val t0 = 5_000_000L
    private val current = OfflineClock(4, elapsed = 52L, wall = 800_000L)
    private val packet = mapOf<String, Any>("uid" to "a", "source" to "trial", "state" to "TRIAL",
        "eligible" to true, "verifiedAt" to t0, "offlineExpiresAt" to (t0 + TRIAL_DURATION_MS),
        "expiresAt" to (t0 + 300_000L))

    @Test fun onlyVerifiedTrialSourceAndExactAccountCanCreateLease() {
        assertNull(VerifiedAccountTrial.parse(packet, "b"))
        assertNull(VerifiedAccountTrial.parse(packet + ("source" to "paid"), "a"))
        assertNull(VerifiedAccountTrial.parse(packet + ("state" to "ACTIVE"), "a"))
        val grant = VerifiedAccountTrial.parse(packet, "a")!!
        assertEquals(300_040L, grant.liveDeadline("a", 40L))
        assertEquals(0L, grant.liveDeadline("b", 40L))
        assertNull(grant.receipt("b", current, 40L))
        assertEquals(t0 + 12L, grant.receipt("a", current, 40L)!!.trustedAt)
    }

    @Test fun expiredOrOverlongTrialNeverGrantsDriveOrOffline() {
        val maximum = VerifiedAccountTrial.parse(packet + ("offlineExpiresAt" to t0 + TRIAL_DURATION_MS + 1), "a")!!
        assertEquals(0L, maximum.liveDeadline("a", 40L))
        assertNull(maximum.receipt("a", current, 40L))
        val expired = VerifiedAccountTrial.parse(packet + mapOf("eligible" to false, "offlineExpiresAt" to t0, "expiresAt" to 0L), "a")!!
        assertEquals(0L, expired.liveDeadline("a", 40L))
        assertNull(expired.receipt("a", current, 40L))
    }

    @Test fun guestClaimMayShortenButDoesNotRestartLocalTrial() {
        val start = TrialTime(2_000_000_000L, 7_000L, 41)
        val later = start.copy(wall = start.wall + 10_000L, elapsed = start.elapsed + 10_000L)
        val local = TrialRecord.start(start)
        val capped = local.capRemaining(later, 500L)
        assertEquals(500L, capped.remaining(later))
        assertEquals(0L, capped.remaining(later.copy(elapsed = later.elapsed + 500L)))
        assertEquals(capped.maximumDuration, capped.capRemaining(later, TRIAL_DURATION_MS).maximumDuration)
    }
}
