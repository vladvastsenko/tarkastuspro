package fi.vladi.valvontapoytakirja

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Refresh consent on each launch. Never load an ad unless UMP says ads may be requested.
 * Configure a GDPR message and privacy options in AdMob Privacy & messaging.
 * Keep production ad unit disabled until consent and store disclosures are reviewed.
 */
internal class AdConsentManager(private val activity: Activity) {
    private val info = UserMessagingPlatform.getConsentInformation(activity)
    var canRequestAds by mutableStateOf(false)
        private set
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    var requestInProgress by mutableStateOf(false)
        private set
    private var automaticComplete = false

    var diagnostic by mutableStateOf("Not requested")
        private set

    private fun recordDiagnostic(message:String){
        diagnostic=message
        android.util.Log.i("TarkastusProUMP",statusText())
    }

    var debugEea by mutableStateOf(false)
        private set
    var testDeviceHash by mutableStateOf(
        activity.getSharedPreferences("ump_debug", Activity.MODE_PRIVATE).getString("test_device_hash", "") ?: ""
    )
        private set

    fun saveTestDeviceHash(value: String) {
        testDeviceHash = value.trim()
        activity.getSharedPreferences("ump_debug", Activity.MODE_PRIVATE)
            .edit().putString("test_device_hash", testDeviceHash).apply()
    }

    fun testEea() {
        if (testDeviceHash.isBlank()) {
            diagnostic = "Enter the UMP test device hashed ID from Logcat first."
            return
        }
        debugEea = true
        info.reset()
        canRequestAds = false
        request()
    }

    fun resetTestConsent() {
        info.reset()
        canRequestAds = false
        request()
    }

    /** Refresh UMP once per activity launch, independent of subscription or login. */
    fun requestForLaunch(completed: () -> Unit) {
        if (automaticComplete) { completed(); return }
        request {
            automaticComplete = true
            completed()
        }
    }

    fun request(completed: () -> Unit = {}) {
        if (requestInProgress) return
        requestInProgress = true
        diagnostic = "Requesting consent information…"
        // A previously valid UMP decision can be reused while the refresh completes.
        update()
        val builder = ConsentRequestParameters.Builder()
        if (debugEea && testDeviceHash.isNotBlank()) {
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .addTestDeviceHashedId(testDeviceHash)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .build()
            builder.setConsentDebugSettings(debugSettings)
        }
        val params = builder.build()
        info.requestConsentInfoUpdate(activity, params, {
            update()
            if (activity.isFinishing || activity.isDestroyed) {
                requestInProgress = false
                completed()
            } else {
                diagnostic = "Consent information updated; checking form…"
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    update()
                    recordDiagnostic(if (formError == null) "Consent form check completed" else "Consent form error ${formError.errorCode}: ${formError.message}")
                    requestInProgress = false
                    completed()
                }
            }
        }, { error ->
            update()
            recordDiagnostic("Consent request error ${error.errorCode}: ${error.message}")
            requestInProgress = false
            completed()
        })
    }

    private fun update() {
        canRequestAds = info.canRequestAds()
        privacyOptionsRequired =
            info.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    fun statusText(): String {
        val status=when(info.consentStatus){
            ConsentInformation.ConsentStatus.REQUIRED->"REQUIRED"
            ConsentInformation.ConsentStatus.NOT_REQUIRED->"NOT_REQUIRED"
            ConsentInformation.ConsentStatus.OBTAINED->"OBTAINED"
            else->"UNKNOWN"
        }
        return "UMP: $status; ads allowed: $canRequestAds; privacy options: ${info.privacyOptionsRequirementStatus}; test EEA: $debugEea; result: $diagnostic"
    }

    /** Explicit user action is available even for Premium or unknown UMP status. */
    fun openPrivacyOptions(onUnavailable: () -> Unit) {
        if (requestInProgress || activity.isFinishing || activity.isDestroyed) return
        requestInProgress = true
        canRequestAds = false
        fun finish(unavailable: Boolean) {
            update()
            requestInProgress = false
            if (unavailable && !activity.isFinishing && !activity.isDestroyed) onUnavailable()
        }
        fun showIfRequired() {
            if (activity.isFinishing || activity.isDestroyed) {
                finish(false)
            } else if (info.consentStatus == ConsentInformation.ConsentStatus.REQUIRED) {
                // A failed or interrupted initial check can be retried from settings.
                // Ask UMP itself to show the required consent form; do not reset stored choices.
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity){error->
                    update()
                    recordDiagnostic(if(error==null)"Required consent form check completed" else "Consent form error ${error.errorCode}: ${error.message}")
                    finish(error!=null || info.consentStatus==ConsentInformation.ConsentStatus.REQUIRED)
                }
            } else if (info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
                UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
                    update()
                    recordDiagnostic(if(error==null)"Privacy options completed" else "Privacy options error ${error.errorCode}: ${error.message}")
                    finish(error != null)
                }
            } else {
                recordDiagnostic("Google does not require a privacy options form")
                finish(true)
            }
        }
        if (info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            showIfRequired()
        } else {
            info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(),
                { update();showIfRequired() }, { error->
                    update()
                    recordDiagnostic("Consent request error ${error.errorCode}: ${error.message}")
                    finish(true)
                })
        }
    }

    fun showPrivacyOptions() = openPrivacyOptions { }
}
