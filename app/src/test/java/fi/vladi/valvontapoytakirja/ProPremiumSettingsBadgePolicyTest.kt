package fi.vladi.valvontapoytakirja

import org.junit.Assert.*
import org.junit.Test

class ProPremiumSettingsBadgePolicyTest {
    @Test fun onlyVerifiedReleaseReceiptGrantsGoldWithoutRequiringNetwork() {
        assertTrue(proPaidSettingsBadge(true, false, false, false, true))
        assertFalse(proPaidSettingsBadge(true, false, false, false, false))
        assertFalse(proPaidSettingsBadge(true, true, false, false, true))
        assertFalse(proPaidSettingsBadge(true, false, true, false, true))
        assertFalse(proPaidSettingsBadge(true, false, false, true, true))
        assertFalse(proPaidSettingsBadge(false, false, false, false, true))
    }
}
