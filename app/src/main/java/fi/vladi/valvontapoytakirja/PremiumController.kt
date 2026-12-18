package fi.vladi.valvontapoytakirja

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.android.billingclient.api.*
import kotlinx.coroutines.delay

internal class PremiumController(private val app: Context) {
    private val store = if (BuildConfig.PREMIUM_CHECKOUT_ENABLED) OfflinePremiumStore(app) else null
    init {
        PremiumAccess.bind(app, ::canUseDrive)
    }

    var offlinePaid by mutableStateOf(false)
        private set
    var active by mutableStateOf(false)
        private set
    var adsStatusKnown by mutableStateOf(!BuildConfig.PREMIUM_CHECKOUT_ENABLED)
        private set
    var error by mutableStateOf(false)
        private set
    var subscriptionState by mutableStateOf(SubscriptionState.FREE)
        private set
    var simulatedState by mutableStateOf(SubscriptionState.FREE)
        private set
    var busy by mutableStateOf(false)
        private set
    var ready by mutableStateOf(false)
        private set
    var details by mutableStateOf<ProductDetails?>(null)
        private set
    var offer by mutableStateOf<ProductDetails.SubscriptionOfferDetails?>(null)
        private set
    private var billing: PremiumBilling? = null
    private var generation = 0
    @Volatile private var driveConfirmedUntil = 0L
    val paidSettingsBadge: Boolean get() = proPaidSettingsBadge(
        checkoutEnabled = BuildConfig.PREMIUM_CHECKOUT_ENABLED,
        debug = BuildConfig.DEBUG,
        preview = BuildConfig.OFFLINE_PREVIEW,
        developerOverride = isDeveloperTestAccount(),
        verifiedReceiptActive = offlinePaid,
    )
    val driveAllowed: Boolean get() = active && canUseDrive()
    private fun canUseDrive(): Boolean = canWorkOfflineNow() &&
        (isDeveloperTestAccount() || SystemClock.elapsedRealtime() < driveConfirmedUntil)

    fun canWorkOfflineNow(): Boolean {
        if (BuildConfig.OFFLINE_PREVIEW) return BuildConfig.DEBUG
        if (isDeveloperTestAccount()) return PremiumAccess.developerPremium()
        return runCatching { store?.valid(PLAY_LOCAL_ANCHOR, offlineClock(app), false) == true }.getOrDefault(false)
    }

    fun tick(forceCheckpoint: Boolean = false) {
        if (BuildConfig.OFFLINE_PREVIEW) return
        val entitled = when {
            isDeveloperTestAccount() -> PremiumAccess.developerPremium()
            else -> runCatching { store?.valid(PLAY_LOCAL_ANCHOR, offlineClock(app), true, forceCheckpoint) == true }.getOrDefault(false)
        }
        active = entitled
        offlinePaid = entitled
        if (entitled) subscriptionState = SubscriptionState.ACTIVE
        else if (subscriptionState == SubscriptionState.ACTIVE) subscriptionState = SubscriptionState.UNKNOWN
    }

    fun simulate(state: SubscriptionState) {
        if (!BuildConfig.DEBUG || !BuildConfig.OFFLINE_PREVIEW) return
        simulatedState = state
        subscriptionState = state
        active = VerifiedSubscription("preview", state, Long.MAX_VALUE).permitsPremium("preview", 0)
    }

    fun setDeveloperFree(free: Boolean) {
        PremiumAccess.setDeveloperFree(free)
        tick()
        if (isDeveloperTestAccount() && free) subscriptionState = SubscriptionState.FREE
    }

    fun start() {
        tick()
        if (!BuildConfig.PREMIUM_CHECKOUT_ENABLED || billing != null) return
        val client = PremiumBilling(app) { result, _ ->
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK, BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> refresh()
                BillingClient.BillingResponseCode.USER_CANCELED -> Unit
                else -> error = true
            }
        }
        billing = client
        client.connect {
            ready = it.responseCode == BillingClient.BillingResponseCode.OK
            if (ready) {
                queryOffer(client)
                refresh()
            }
        }
    }

    private fun queryOffer(client: PremiumBilling) {
        if (!proValidatedInternet(app)) return
        client.queryOffer { result, details, offer ->
            if (client == billing && result.responseCode == BillingClient.BillingResponseCode.OK) {
                this.details = details
                this.offer = offer
            }
        }
    }

    fun refresh() {
        tick()
        val client = billing ?: return
        if (!proValidatedInternet(app) || busy) return
        if (!ready) {
            client.close()
            billing = null
            start()
            return
        }
        if (offer == null) queryOffer(client)
        val epoch = ++generation
        busy = true
        error = false
        client.queryPurchases { result, purchases ->
            if (epoch != generation || client != billing) return@queryPurchases
            busy = false
            if (result.responseCode != BillingClient.BillingResponseCode.OK || !proValidatedInternet(app)) {
                error = true
                return@queryPurchases
            }
            adsStatusKnown = true
            val trusted = purchases.filter { verifyProPurchase(it, app.packageName, BuildConfig.PLAY_LICENSE_KEY) }
            if (trusted.isEmpty()) {
                driveConfirmedUntil = 0L
                store?.clear()
                subscriptionState = when {
                    purchases.any { it.isSuspended } -> SubscriptionState.ON_HOLD
                    purchases.any { it.purchaseState == Purchase.PurchaseState.PENDING } -> SubscriptionState.PENDING
                    else -> SubscriptionState.FREE
                }
            } else {
                driveConfirmedUntil = SystemClock.elapsedRealtime() + 300_000L
                playOfflineReceipt(offlineClock(app))?.let { store?.replace(it) }
                for (purchase in trusted.distinctBy { it.purchaseToken }) {
                    if (!purchase.isAcknowledged && acknowledging.add(purchase.purchaseToken)) {
                        client.acknowledge(purchase) { acknowledged ->
                            acknowledging.remove(purchase.purchaseToken)
                            if (billing == client && acknowledged.responseCode != BillingClient.BillingResponseCode.OK) error = true
                        }
                    }
                }
            }
            tick()
        }
    }

    private val acknowledging = mutableSetOf<String>()

    fun buy(activity: Activity) {
        if (!BuildConfig.PREMIUM_CHECKOUT_ENABLED || active || busy || !ready ||
            subscriptionState == SubscriptionState.PENDING || !proValidatedInternet(app)) return
        val result = billing?.launchPurchase(activity, details ?: return, offer ?: return) ?: return
        error = result.responseCode !in setOf(BillingClient.BillingResponseCode.OK, BillingClient.BillingResponseCode.USER_CANCELED)
        if (result.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) refresh()
    }

    fun stop() {
        tick(forceCheckpoint = true)
        generation++
        busy = false
        ready = false
        billing?.close()
        billing = null
        acknowledging.clear()
    }
}

@Composable
internal fun rememberPremiumController(): PremiumController {
    val context = LocalContext.current
    val controller = remember(context) { PremiumController(context.applicationContext) }
    DisposableEffect(context, controller) {
        val lifecycle = (context as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) controller.refresh()
            if (event == Lifecycle.Event.ON_STOP) controller.tick(forceCheckpoint = true)
        }
        controller.start()
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer); controller.stop() }
    }
    LaunchedEffect(controller) { while (true) { controller.tick(); delay(1000L) } }
    LaunchedEffect(controller) { while (true) { delay(60_000L); controller.refresh() } }
    return controller
}
