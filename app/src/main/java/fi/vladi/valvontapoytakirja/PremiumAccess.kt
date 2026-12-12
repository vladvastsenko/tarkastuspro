package fi.vladi.valvontapoytakirja
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

internal fun permitsCloudLease(preview: Boolean, verified: VerifiedSubscription?, uid: String?, wallNow: Long, elapsedNow: Long, deadline: Long): Boolean =
    !preview && elapsedNow < deadline && verified?.permitsPremium(uid, wallNow) == true

// Temporary authenticated test access; never enabled in release or checkout builds.
internal fun permitsDeveloperTest(debug: Boolean, preview: Boolean, checkout: Boolean, verified: Boolean, email: String?): Boolean =
    debug && !preview && !checkout && verified && email.equals("vlad.vastsenko@gmail.com", ignoreCase = true)

internal fun isDeveloperTestAccount(): Boolean =
    BuildConfig.DEBUG && BuildConfig.PRO_DEVELOPER_TEST &&
        !BuildConfig.OFFLINE_PREVIEW && !BuildConfig.PREMIUM_CHECKOUT_ENABLED

internal fun proValidatedInternet(context: Context): Boolean = runCatching {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    manager?.getNetworkCapabilities(manager.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
}.getOrDefault(false)

internal object PremiumAccess {
    private data class Binding(val app: Context, val active: () -> Boolean)
    @Volatile private var binding: Binding? = null
    private val developerMode = DeveloperTestMode()
    fun bind(app: Context, active: () -> Boolean) { binding = Binding(app.applicationContext, active) }
    fun setDeveloperFree(free: Boolean) {
        if (isDeveloperTestAccount()) developerMode.select("private-test", free)
    }
    fun developerPremium(): Boolean = isDeveloperTestAccount() && developerMode.premium("private-test")
    fun requireCloud() {
        val current = binding
        check(!BuildConfig.OFFLINE_PREVIEW && current != null &&
            proValidatedInternet(current.app) && current.active()) { "Online Premium required" }
    }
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
