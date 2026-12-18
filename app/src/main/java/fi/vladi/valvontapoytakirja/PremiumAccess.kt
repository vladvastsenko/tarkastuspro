package fi.vladi.valvontapoytakirja
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

internal fun permitsCloudLease(preview: Boolean, verified: VerifiedSubscription?, uid: String?, wallNow: Long, elapsedNow: Long, deadline: Long): Boolean =
    !preview && elapsedNow < deadline && verified?.permitsPremium(uid, wallNow) == true

internal fun permitsDeveloperTest(debug: Boolean, preview: Boolean, checkout: Boolean, privateBuild: Boolean): Boolean =
    debug && !preview && !checkout && privateBuild

internal fun isDeveloperTestAccount(): Boolean =
    permitsDeveloperTest(BuildConfig.DEBUG, BuildConfig.OFFLINE_PREVIEW, BuildConfig.PREMIUM_CHECKOUT_ENABLED,
        BuildConfig.PRO_DEVELOPER_TEST)

internal fun proValidatedInternet(context: Context): Boolean = runCatching {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    manager?.getNetworkCapabilities(manager.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
}.getOrDefault(false)

internal fun proDriveEntitled(preview: Boolean, online: Boolean, verifiedPlayAccess: Boolean, installationTrial: Boolean): Boolean =
    !preview && online && (verifiedPlayAccess || installationTrial)

internal object PremiumAccess {
    private data class Binding(val app: Context, val active: () -> Boolean)
    @Volatile private var binding: Binding? = null
    @Volatile private var installationTrial: PremiumTrial? = null
    private val developerMode = DeveloperTestMode()
    @Synchronized fun attachTrial(trial: PremiumTrial) {
        if (!isDeveloperTestAccount()) installationTrial = trial
    }
    @Synchronized fun detachTrial(trial: PremiumTrial) {
        if (installationTrial === trial) installationTrial = null
    }
    fun bind(app: Context, active: () -> Boolean) { binding = Binding(app.applicationContext, active) }
    fun setDeveloperFree(free: Boolean) {
        if (isDeveloperTestAccount()) developerMode.select("private-test", free)
    }
    fun developerPremium(): Boolean = isDeveloperTestAccount() && developerMode.premium("private-test")
    fun canUseDrive(): Boolean {
        val current = binding ?: return false
        if (BuildConfig.OFFLINE_PREVIEW || !proValidatedInternet(current.app)) return false
        return proDriveEntitled(false, true, current.active(), installationTrial?.activeNow() == true)
    }
    fun requireCloud() { check(canUseDrive()) { "Online Premium required" } }
}

internal class DeveloperTestMode {
    private data class Selection(val uid: String, val free: Boolean)
    @Volatile private var selection: Selection? = null
    fun reset() { selection = null }
    fun select(uid: String?, free: Boolean) { selection = uid?.let { Selection(it, free) } }
    fun premium(uid: String?): Boolean {
        val current = selection
        return uid != null && !(current?.uid == uid && current.free)
    }
}
