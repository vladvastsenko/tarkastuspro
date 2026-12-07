package fi.vladi.valvontapoytakirja

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.android.billingclient.api.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

internal class PremiumController(private val app: Context? = null) {
    private val offlineStore = app?.takeUnless { BuildConfig.OFFLINE_PREVIEW }?.let { OfflinePremiumStore(it) }
    var offlinePaid by mutableStateOf(false)
        private set

    fun canWorkOfflineNow(): Boolean {
        if (BuildConfig.OFFLINE_PREVIEW) return BuildConfig.DEBUG
        if (isDeveloperTestAccount()) return PremiumAccess.developerPremium()
        val account = FirebaseAuth.getInstance().currentUser?.uid ?: return false
        if (account != uid) return false
        return runCatching { offlineStore?.valid(account, offlineClock(checkNotNull(app)), false) == true }.getOrDefault(false)
    }

    private fun updateOfflineState(forceCheckpoint: Boolean = false) {
        val account = uid
        if (app != null && account != null) {
            runCatching { offlineStore?.valid(account, offlineClock(checkNotNull(app)), true, forceCheckpoint) }
        }
        offlinePaid = canWorkOfflineNow()
    }

    fun checkpointOnStop() { updateOfflineState(forceCheckpoint = true) }

    fun changeAccount(account: String?) {
        if (account != offlineStore?.receipt?.uid) offlineStore?.clear()
        invalidate()
        uid = account
        updateOfflineState()
        refresh()
    }

    var active by mutableStateOf(false)
        private set
    // Do not mistake the initial FREE placeholder for verified advertising eligibility.
    var adsStatusKnown by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set
    var subscriptionState by mutableStateOf(SubscriptionState.FREE)
        private set
    var simulatedState by mutableStateOf(SubscriptionState.FREE)
        private set
    fun simulate(state: SubscriptionState) {
        if (!BuildConfig.DEBUG || !BuildConfig.OFFLINE_PREVIEW) return
        simulatedState = state
        subscriptionState = state
        active = VerifiedSubscription("preview", state, Long.MAX_VALUE).permitsPremium("preview", 0)
    }
    fun setDeveloperFree(free: Boolean) {
        if (!isDeveloperTestAccount()) return
        PremiumAccess.setDeveloperFree(free)
        refresh()
    }
    var busy by mutableStateOf(false)
    var ready by mutableStateOf(false)
    var details by mutableStateOf<ProductDetails?>(null)
    var offer by mutableStateOf<ProductDetails.SubscriptionOfferDetails?>(null)
    var uid by mutableStateOf<String?>(null)
    var billing: PremiumBilling? = null
    private var generation = 0
    private var deadline = 0L
    fun invalidate() { PremiumAccess.clear(); generation++; adsStatusKnown = false; subscriptionState = SubscriptionState.FREE; active = false; busy = false; deadline = 0L; offlinePaid = false }
    fun tick() { updateOfflineState(); if (isDeveloperTestAccount()) { refresh(); return }; if (deadline == Long.MAX_VALUE) { PremiumAccess.resetDeveloperMode(); invalidate() }; if (active && SystemClock.elapsedRealtime() >= deadline) { active = false; subscriptionState = SubscriptionState.UNKNOWN; PremiumAccess.clear() } }
    fun refresh() {
        if (isDeveloperTestAccount()) {
            generation++; busy = false; error = false; active = PremiumAccess.developerPremium(); adsStatusKnown = true
            deadline = Long.MAX_VALUE
            subscriptionState = if (active) SubscriptionState.ACTIVE else SubscriptionState.FREE
            updateOfflineState()
            return
        }
        if (deadline == Long.MAX_VALUE) invalidate()
        val client = billing ?: return
        if (!ready || busy || uid == null) return
        val epoch = ++generation
        val account = uid
        busy = true
        error = false
        client.queryPurchases { result, purchases ->
            if (epoch != generation) return@queryPurchases
            val purchase = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && PREMIUM_PRODUCT in it.products }.let { candidates ->
                candidates.firstOrNull { it.accountIdentifiers?.obfuscatedAccountId == account?.let(::premiumAccountHash) }
                    ?: candidates.singleOrNull()
            }
            if (result.responseCode != BillingClient.BillingResponseCode.OK || purchase == null) {
                adsStatusKnown = result.responseCode == BillingClient.BillingResponseCode.OK
                subscriptionState = if (result.responseCode != BillingClient.BillingResponseCode.OK) SubscriptionState.UNKNOWN else if (purchases.any { PREMIUM_PRODUCT in it.products && it.purchaseState == Purchase.PurchaseState.PENDING && it.accountIdentifiers?.obfuscatedAccountId == account?.let(::premiumAccountHash) }) SubscriptionState.PENDING else SubscriptionState.FREE
                PremiumAccess.clear(); busy = false; active = false; error = result.responseCode != BillingClient.BillingResponseCode.OK; return@queryPurchases
            }
            if (purchase.isSuspended) {
                offlineStore?.clear()
                PremiumAccess.clear(); active = false; subscriptionState = SubscriptionState.UNKNOWN
                updateOfflineState()
            }
            val start = SystemClock.elapsedRealtime()
            verifyPremiumPurchase(purchase) { verified ->
                if (epoch == generation && account == uid) {
                    if (!purchase.isSuspended && verified != null && app != null &&
                        verified.uid == account && verified.verifiedAt > 0) {
                        runCatching {
                            val receipt = OfflineReceipt.accept(verified, offlineClock(checkNotNull(app)), start)
                            if (receipt == null) offlineStore?.clear() else offlineStore?.replace(receipt)
                        }
                    }
                    val duration = ((verified?.expiresAt ?: 0L) - System.currentTimeMillis()).coerceIn(0L, 300000L)
                    deadline = start + duration
                    active = !purchase.isSuspended && verified?.permitsPremium(account, System.currentTimeMillis()) == true && SystemClock.elapsedRealtime() < deadline
                    subscriptionState = verified?.state ?: SubscriptionState.UNKNOWN
                    adsStatusKnown = verified != null
                    PremiumAccess.update(if (active) verified else null, deadline)
                    updateOfflineState()
                    error = verified == null
                    busy = false
                }
            }
        }
    }
    fun buy(activity: Activity) {
        if (!BuildConfig.PREMIUM_CHECKOUT_ENABLED || active || busy || !ready) return
        val account = uid ?: return
        val d = details ?: return
        val o = offer ?: return
        error = billing?.launchPurchase(activity,d,o,premiumAccountHash(account))?.responseCode != BillingClient.BillingResponseCode.OK
    }
}

@Composable
internal fun rememberPremiumController(): PremiumController {
    val context = LocalContext.current
    val controller = remember { PremiumController(context.applicationContext) }
    if (!BuildConfig.OFFLINE_PREVIEW) {
        DisposableEffect(context) {
            val auth = FirebaseAuth.getInstance()
            val listener = FirebaseAuth.AuthStateListener {
                val uid = it.currentUser?.uid
                if (uid != controller.uid) { PremiumAccess.resetDeveloperMode(); controller.changeAccount(uid) }
            }
            auth.addAuthStateListener(listener)
            val lifecycle = (context as? androidx.lifecycle.LifecycleOwner)?.lifecycle
            val checkpoint = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) controller.checkpointOnStop()
            }
            lifecycle?.addObserver(checkpoint)
            val billing = PremiumBilling(context) { _, _ -> controller.refresh() }
            controller.billing = billing
            billing.connect {
                controller.ready = it.responseCode == BillingClient.BillingResponseCode.OK
                if (controller.ready) {
                    billing.queryOffer { result, details, offer ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            controller.details = details; controller.offer = offer
                        }
                    }
                    controller.refresh()
                }
            }
            onDispose { lifecycle?.removeObserver(checkpoint); auth.removeAuthStateListener(listener); controller.invalidate(); controller.ready = false; controller.billing = null; billing.close() }
        }
        LaunchedEffect(controller) {
            while (true) { controller.tick(); delay(1000) }
        }
        LaunchedEffect(controller) {
            while (true) { delay(60000); controller.refresh() }
        }
    }
    return controller
}
