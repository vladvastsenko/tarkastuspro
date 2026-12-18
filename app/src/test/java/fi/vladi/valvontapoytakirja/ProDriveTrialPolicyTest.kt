package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class ProDriveTrialPolicyTest {
    @Test fun driveRequiresOnlineTrialOrPaidAccessAndNeverOpensInPreview() {
        assertTrue(proDriveEntitled(false, true, false, true))
        assertTrue(proDriveEntitled(false, true, true, false))
        assertFalse(proDriveEntitled(false, true, false, false))
        assertFalse(proDriveEntitled(false, false, true, true))
        assertFalse(proDriveEntitled(true, true, true, true))
    }

    @Test fun guestAuthorizationEndsAtSevenDaysWithoutResettingRecord() {
        val start = TrialTime(2_000_000L, 500L, 6)
        val record = TrialRecord.start(start)
        fun authorizedAfter(elapsed: Long): Boolean {
            val now = start.copy(wall = start.wall + elapsed, elapsed = start.elapsed + elapsed)
            return proDriveEntitled(false, true, false, record.remaining(now) > 0L)
        }
        assertTrue(authorizedAfter(TRIAL_DURATION_MS - 1))
        assertFalse(authorizedAfter(TRIAL_DURATION_MS))
        assertEquals(start.wall, record.started)
    }
}
