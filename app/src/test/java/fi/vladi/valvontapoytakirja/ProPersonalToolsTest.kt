package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class ProPersonalToolsTest {
    @Test fun freePaidOfflineAndBothTrialStates() {
        assertFalse(proPersonalToolsAllowed(false, false, false, false))
        assertTrue(proPersonalToolsAllowed(true, false, false, false))
        assertTrue(proPersonalToolsAllowed(false, true, false, false))
        assertTrue(proPersonalToolsAllowed(false, false, true, false))
        assertTrue(proPersonalToolsAllowed(false, false, false, true))
    }
}
