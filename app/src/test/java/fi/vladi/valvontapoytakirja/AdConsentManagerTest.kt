package fi.vladi.valvontapoytakirja

import androidx.activity.ComponentActivity
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdConsentManagerTest {
    private class FakeUmp : ProUmpClient {
        override var consentStatus = ConsentInformation.ConsentStatus.REQUIRED
        override var privacyOptionsStatus = ConsentInformation.PrivacyOptionsRequirementStatus.UNKNOWN
        var adsAllowed = false
        var refreshCount = 0
        var forms = 0
        var options = 0
        var resets = 0
        lateinit var updated: () -> Unit
        lateinit var failed: (String) -> Unit
        lateinit var result: (String?) -> Unit

        override fun canRequestAds() = adsAllowed
        override fun reset() { resets++ }
        override fun refresh(params: ConsentRequestParameters, onUpdated: () -> Unit, onError: (String) -> Unit) {
            refreshCount++
            updated = onUpdated
            failed = onError
        }
        override fun showRequiredForm(onResult: (String?) -> Unit) { forms++; result = onResult }
        override fun showPrivacyOptions(onResult: (String?) -> Unit) { options++; result = onResult }
    }

    @Test fun failedUpdateOrFormCanRetryThenSuccessfulCheckFinishesLaunch() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val sdk = FakeUmp()
        val consent = AdConsentManager(activity, sdk)
        consent.requestForLaunch()
        consent.requestForLaunch()
        assertEquals(1, sdk.refreshCount)
        assertFalse(consent.canRequestAds)
        sdk.failed("timeout")
        assertFalse(consent.requestInProgress)
        assertFalse(consent.canRequestAds)

        consent.requestForLaunch()
        assertEquals(2, sdk.refreshCount)
        sdk.updated()
        assertEquals(1, sdk.forms)
        sdk.result("retryable load error")
        assertFalse(consent.canRequestAds)

        consent.requestForLaunch()
        assertEquals(3, sdk.refreshCount)
        sdk.updated()
        sdk.adsAllowed = true
        sdk.consentStatus = ConsentInformation.ConsentStatus.OBTAINED
        sdk.result(null)
        assertTrue(consent.canRequestAds)
        assertFalse(consent.requestInProgress)
        consent.requestForLaunch()
        assertEquals(3, sdk.refreshCount)
        assertEquals(0, sdk.resets)
    }

    @Test fun doesNotPresentOnPausedActivityAndRetriesWhenResumed() {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val sdk = FakeUmp()
        val consent = AdConsentManager(controller.get(), sdk)
        consent.requestForLaunch()
        controller.pause()
        sdk.updated()
        assertEquals(0, sdk.forms)
        assertFalse(consent.requestInProgress)
        consent.requestForLaunch()
        assertEquals(1, sdk.refreshCount)

        controller.resume()
        consent.requestForLaunch()
        sdk.updated()
        assertEquals(2, sdk.refreshCount)
        assertEquals(1, sdk.forms)
        sdk.result(null) // UMP can complete without a visible form where not required.
        assertFalse(consent.canRequestAds)
    }

    @Test fun settingsCanRetryRequiredFormAndReopenRealPrivacyOptionsWithoutReset() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val sdk = FakeUmp()
        val consent = AdConsentManager(activity, sdk)
        var unavailable = 0
        consent.openPrivacyOptions { unavailable++ }
        assertEquals(1, sdk.refreshCount)
        sdk.updated()
        assertEquals(1, sdk.forms)
        sdk.privacyOptionsStatus = ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        sdk.consentStatus = ConsentInformation.ConsentStatus.OBTAINED
        sdk.adsAllowed = true
        sdk.result(null)
        assertTrue(consent.canRequestAds)
        assertTrue(consent.privacyOptionsRequired)

        consent.openPrivacyOptions { unavailable++ }
        assertEquals(1, sdk.options)
        assertFalse(consent.canRequestAds)
        sdk.adsAllowed = false
        sdk.result(null)
        assertFalse(consent.canRequestAds)
        assertEquals(0, unavailable)
        assertEquals(0, sdk.resets)
    }
}
