package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.cloud.isGoogleDriveBackupAuthority
import org.junit.Assert.*
import org.junit.Test

class ProPersonalToolsTest {
    @Test fun deviceZipRejectsGoogleDriveDocumentsButAcceptsDeviceProviders() {
        assertTrue(isGoogleDriveBackupAuthority("com.google.android.apps.docs"))
        assertTrue(isGoogleDriveBackupAuthority("com.google.android.apps.docs.storage"))
        assertFalse(isGoogleDriveBackupAuthority("com.android.externalstorage.documents"))
        assertFalse(isGoogleDriveBackupAuthority("com.android.providers.downloads.documents"))
        assertFalse(isGoogleDriveBackupAuthority(null))
    }

    @Test fun freePaidOfflineAndBothTrialStates() {
        assertFalse(proPersonalToolsAllowed(false, false, false, false))
        assertTrue(proPersonalToolsAllowed(true, false, false, false))
        assertTrue(proPersonalToolsAllowed(false, true, false, false))
        assertTrue(proPersonalToolsAllowed(false, false, true, false))
        assertTrue(proPersonalToolsAllowed(false, false, false, true))
    }
}
