package fi.vladi.valvontapoytakirja

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/** Narrow gateway so lifecycle and error tests never send AdMob requests. */
internal interface ProUmpClient {
    val consentStatus: Int
    val privacyOptionsStatus: ConsentInformation.PrivacyOptionsRequirementStatus
    fun canRequestAds(): Boolean
    fun reset()
    fun refresh(params: ConsentRequestParameters, onUpdated: () -> Unit, onError: (String) -> Unit)
    fun showRequiredForm(onResult: (String?) -> Unit)
    fun showPrivacyOptions(onResult: (String?) -> Unit)
}

private class GoogleProUmpClient(private val activity: Activity) : ProUmpClient {
    private val info = UserMessagingPlatform.getConsentInformation(activity)
    override val consentStatus get() = info.consentStatus
    override val privacyOptionsStatus get() = info.privacyOptionsRequirementStatus
    override fun canRequestAds() = info.canRequestAds()
    override fun reset() = info.reset()
    override fun refresh(params: ConsentRequestParameters, onUpdated: () -> Unit, onError: (String) -> Unit) {
        info.requestConsentInfoUpdate(activity, params, { onUpdated() }, { onError("${it.errorCode}: ${it.message}") })
    }
    override fun showRequiredForm(onResult: (String?) -> Unit) {
        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
            onResult(error?.let { "${it.errorCode}: ${it.message}" })
        }
    }
    override fun showPrivacyOptions(onResult: (String?) -> Unit) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            onResult(error?.let { "${it.errorCode}: ${it.message}" })
        }
    }
}

/**
 * Refresh consent on each launch. Never load an ad unless UMP says ads may be requested.
 * Configure a GDPR message and privacy options in AdMob Privacy & messaging.
 * Keep production ad unit disabled until consent and store disclosures are reviewed.
 */
internal class AdConsentManager(
    private val activity: ComponentActivity,
    private val ump: ProUmpClient = GoogleProUmpClient(activity),
) {
    var canRequestAds by mutableStateOf(false)
        private set
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    var requestInProgress by mutableStateOf(false)
        private set
    private var automaticComplete = false

    var diagnostic by mutableStateOf("Not requested")
        private set

    private fun recordDiagnostic(message: String) {
        if (BuildConfig.DEBUG) {
            diagnostic = message
            android.util.Log.i("TarkastusProUMP", statusText())
        }
    }

    var debugEea by mutableStateOf(false)
        private set
    var testDeviceHash by mutableStateOf(
        if (BuildConfig.DEBUG) activity.getSharedPreferences("ump_debug", Activity.MODE_PRIVATE)
            .getString("test_device_hash", "").orEmpty() else ""
    )
        private set

    fun saveTestDeviceHash(value: String) {
        if (!BuildConfig.DEBUG) return
        testDeviceHash = value.trim()
        activity.getSharedPreferences("ump_debug", Activity.MODE_PRIVATE)
            .edit().putString("test_device_hash", testDeviceHash).apply()
    }

    fun testEea() {
        if (!BuildConfig.DEBUG) return
        if (testDeviceHash.isBlank()) {
            diagnostic = "Enter the UMP test device hashed ID from Logcat first."
            return
        }
        debugEea = true
        ump.reset()
        canRequestAds = false
        request()
    }

    fun resetTestConsent() {
        if (!BuildConfig.DEBUG) return
        ump.reset()
        canRequestAds = false
        request()
    }

    /** Refresh on launch; a transient failure can retry on the next foreground or reconnection. */
    fun requestForLaunch() {
        if (automaticComplete) return
        request { checked -> if (checked) automaticComplete = true }
    }

    private fun canPresentForm(): Boolean =
        !activity.isFinishing && !activity.isDestroyed &&
            activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    private fun request(completed: (Boolean) -> Unit = {}) {
        if (requestInProgress || !canPresentForm()) return
        requestInProgress = true
        if (BuildConfig.DEBUG) diagnostic = "Requesting consent information…"
        // A previously valid UMP decision can be reused while the refresh completes.
        update()
        val builder = ConsentRequestParameters.Builder()
        if (BuildConfig.DEBUG && debugEea && testDeviceHash.isNotBlank()) {
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .addTestDeviceHashedId(testDeviceHash)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .build()
            builder.setConsentDebugSettings(debugSettings)
        }
        val params = builder.build()
        ump.refresh(params, {
            update()
            if (!canPresentForm()) {
                recordDiagnostic("Consent form check deferred until app is in foreground")
                requestInProgress = false
                completed(false)
            } else {
                if (BuildConfig.DEBUG) diagnostic = "Consent information updated; checking form…"
                ump.showRequiredForm { error ->
                    update()
                    recordDiagnostic(if (error == null) "Consent form check completed" else "Consent form error $error")
                    requestInProgress = false
                    completed(error == null)
                }
            }
        }, { error ->
            update()
            recordDiagnostic("Consent request error $error")
            requestInProgress = false
            completed(false)
        })
    }

    private fun update() {
        canRequestAds = ump.canRequestAds()
        privacyOptionsRequired =
            ump.privacyOptionsStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    fun statusText(): String {
        val status=when(ump.consentStatus){
            ConsentInformation.ConsentStatus.REQUIRED->"REQUIRED"
            ConsentInformation.ConsentStatus.NOT_REQUIRED->"NOT_REQUIRED"
            ConsentInformation.ConsentStatus.OBTAINED->"OBTAINED"
            else->"UNKNOWN"
        }
        return "UMP: $status; ads allowed: $canRequestAds; privacy options: ${ump.privacyOptionsStatus}; test EEA: $debugEea; result: $diagnostic"
    }

    /** Explicit user action is available even for Premium or unknown UMP status. */
    fun openPrivacyOptions(onUnavailable: () -> Unit) {
        if (requestInProgress || !canPresentForm()) return
        requestInProgress = true
        canRequestAds = false
        fun finish(unavailable: Boolean) {
            update()
            requestInProgress = false
            if (unavailable && canPresentForm()) onUnavailable()
        }
        fun showIfRequired() {
            if (!canPresentForm()) {
                finish(false)
            } else if (ump.consentStatus == ConsentInformation.ConsentStatus.REQUIRED) {
                // A failed or interrupted initial check can be retried from settings.
                // Ask UMP itself to show the required consent form; do not reset stored choices.
                ump.showRequiredForm { error ->
                    update()
                    recordDiagnostic(if (error == null) "Required consent form check completed" else "Consent form error $error")
                    finish(error != null || ump.consentStatus == ConsentInformation.ConsentStatus.REQUIRED)
                }
            } else if (ump.privacyOptionsStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
                ump.showPrivacyOptions { error ->
                    update()
                    recordDiagnostic(if (error == null) "Privacy options completed" else "Privacy options error $error")
                    finish(error != null)
                }
            } else {
                recordDiagnostic("Google does not require a privacy options form")
                finish(true)
            }
        }
        if (ump.privacyOptionsStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            showIfRequired()
        } else {
            ump.refresh(ConsentRequestParameters.Builder().build(), { update(); showIfRequired() }, { error ->
                update()
                recordDiagnostic("Consent request error $error")
                finish(true)
            })
        }
    }

    fun showPrivacyOptions() = openPrivacyOptions { }
}
