package fi.vladi.valvontapoytakirja

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.delay

/** Not a paid SubscriptionState. Never feeds purchase/registration or the paid cache. */
internal data class VerifiedAccountTrial(
    val uid: String, val eligible: Boolean, val verifiedAt: Long, val offlineExpiresAt: Long, val liveExpiresAt: Long
) {
    fun receipt(expectedUid: String?, now: OfflineClock, startElapsed: Long): OfflineReceipt? {
        if (!eligible || uid.isBlank() || expectedUid != uid || verifiedAt <= 0 ||
            offlineExpiresAt <= verifiedAt || offlineExpiresAt - verifiedAt > TRIAL_DURATION_MS ||
            startElapsed < 0 || now.elapsed < startElapsed || now.wall <= 0) return null
        val inFlight = now.elapsed - startElapsed
        if (inFlight >= offlineExpiresAt - verifiedAt) return null
        return OfflineReceipt(uid, offlineExpiresAt, verifiedAt + inFlight, now.boot, now.elapsed, now.wall)
    }

    fun liveDeadline(expectedUid: String?, requestElapsed: Long): Long {
        if (!eligible || expectedUid != uid || uid.isBlank() || requestElapsed < 0 || verifiedAt <= 0 ||
            offlineExpiresAt <= verifiedAt || offlineExpiresAt - verifiedAt > TRIAL_DURATION_MS ||
            liveExpiresAt !in (verifiedAt + 1)..offlineExpiresAt) return 0
        return requestElapsed + (liveExpiresAt - verifiedAt).coerceAtMost(300_000L)
    }

    companion object {
        fun parse(input: Any?, expectedUid: String): VerifiedAccountTrial? = runCatching {
            val data = input as Map<*, *>
            require(data["uid"] == expectedUid && data["source"] == "trial" && data["state"] == "TRIAL")
            val eligible = data["eligible"] as Boolean
            val verifiedAt = (data["verifiedAt"] as Number).toLong()
            val end = (data["offlineExpiresAt"] as Number).toLong()
            val live = (data["expiresAt"] as Number).toLong()
            require(verifiedAt > 0 && end >= 0 && live >= 0)
            require(if (eligible) end > verifiedAt && live > verifiedAt && live <= end
                else end <= verifiedAt && live == 0L)
            VerifiedAccountTrial(expectedUid, eligible, verifiedAt, end, live)
        }.getOrNull()
    }
}

/** Server-authorized UID-bound online trial access. There is deliberately no local-trial input. */
internal object TrialCloudAccess {
    private data class Lease(val uid: String, val deadline: Long)
    @Volatile private var lease: Lease? = null
    fun clearExcept(uid: String?) { if (lease?.uid != uid) lease = null }
    fun clear() { lease = null }
    fun update(expectedUid: String, grant: VerifiedAccountTrial, requestElapsed: Long) {
        lease = grant.liveDeadline(expectedUid, requestElapsed).takeIf { it > SystemClock.elapsedRealtime() }
            ?.let { Lease(expectedUid, it) }
    }
    fun permits(uid: String?, nowElapsed: Long = SystemClock.elapsedRealtime()): Boolean =
        lease?.let { uid != null && uid == it.uid && nowElapsed < it.deadline } == true
}

internal class AccountTrialController(private val app: Context) {
    private val cache = OfflinePremiumStore(app, ReceiptKind.TRIAL)
    var uid by mutableStateOf<String?>(null)
        private set
    var started by mutableStateOf(false)
        private set
    var active by mutableStateOf(false)
        private set
    var canUseCloud by mutableStateOf(false)
        private set
    var daysRemaining by mutableIntStateOf(0)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set
    var justVerifiedRemaining by mutableStateOf<Long?>(null)
        private set
    private var generation = 0

    fun changeAccount(account: String?) {
        generation++
        uid = account
        busy = false
        error = false
        justVerifiedRemaining = null
        if (account != cache.receipt?.uid) cache.clear()
        TrialCloudAccess.clearExcept(account)
        started = cache.receipt != null
        active = false
        canUseCloud = false
        daysRemaining = 0
        tick()
    }

    fun canWorkOfflineNow(): Boolean {
        if (!BuildConfig.PREMIUM_TRIAL_SERVER_ENABLED) return false
        val account = FirebaseAuth.getInstance().currentUser?.uid ?: return false
        if (uid != account) return false
        return runCatching { cache.valid(account, offlineClock(app), checkpoint = false) }.getOrDefault(false)
    }

    fun tick() {
        val account = uid
        if (account == null) return
        val now = runCatching { offlineClock(app) }.getOrNull() ?: return
        if (cache.receipt?.uid == account) {
            active = cache.valid(account, now, checkpoint = true)
            val proof = cache.receipt?.advance(account, now)
            val remainder = proof?.let { it.expiresAt - it.trustedAt } ?: 0L
            daysRemaining = ((remainder + 86_399_999L) / 86_400_000L).toInt()
        } else {
            active = false
            daysRemaining = 0
        }
        canUseCloud = TrialCloudAccess.permits(account)
    }

    fun refresh(startForMs: Long? = null) {
        if (!BuildConfig.PREMIUM_TRIAL_SERVER_ENABLED || busy) return
        val account = uid ?: return
        if (account != FirebaseAuth.getInstance().currentUser?.uid) return
        val start = SystemClock.elapsedRealtime()
        val epoch = ++generation
        busy = true
        error = false
        val input = if (startForMs != null) mapOf("trialAction" to "start", "remainingMs" to startForMs)
                    else mapOf("trialAction" to "status")
        FirebaseFunctions.getInstance("europe-west1").getHttpsCallable("verifyPremium")
            .call(input).addOnCompleteListener { task ->
                if (epoch != generation || uid != account || FirebaseAuth.getInstance().currentUser?.uid != account)
                    return@addOnCompleteListener
                busy = false
                val grant = if (task.isSuccessful) VerifiedAccountTrial.parse(task.result.data, account) else null
                if (grant == null) { error = true; return@addOnCompleteListener }
                val time = runCatching { offlineClock(app) }.getOrNull() ?: return@addOnCompleteListener
                val proof = grant.receipt(account, time, start)
                if (proof == null) cache.clear() else cache.replace(proof)
                TrialCloudAccess.update(account, grant, start)
                started = grant.offlineExpiresAt > 0L
                justVerifiedRemaining = proof?.let { it.expiresAt - it.trustedAt } ?: if (started) 0L else null
                tick()
            }
    }
}

/** Preserve a validated Google-enrollment receipt when the app changes from guest to signed-in. */
internal fun cacheGoogleTrial(context: Context, uid: String, value: Any?, requestElapsed: Long): Long? {
    val grant = VerifiedAccountTrial.parse(value, uid) ?: return null
    val time = runCatching { offlineClock(context) }.getOrNull() ?: return null
    val cache = OfflinePremiumStore(context, ReceiptKind.TRIAL)
    val proof = grant.receipt(uid, time, requestElapsed)
    if (proof == null) cache.clear() else cache.replace(proof)
    TrialCloudAccess.update(uid, grant, requestElapsed)
    return proof?.let { it.expiresAt - it.trustedAt } ?: if (grant.offlineExpiresAt > 0L) 0L else null
}

@Composable
internal fun rememberAccountTrial(): AccountTrialController {
    val context = LocalContext.current.applicationContext
    val controller = remember(context) { AccountTrialController(context) }
    if (BuildConfig.PREMIUM_TRIAL_SERVER_ENABLED) {
        DisposableEffect(controller) {
            val auth = FirebaseAuth.getInstance()
            val listener = FirebaseAuth.AuthStateListener {
                if (controller.uid != it.currentUser?.uid) controller.changeAccount(it.currentUser?.uid)
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        }
        LaunchedEffect(controller) { while (true) { controller.tick(); delay(1_000L) } }
    }
    return controller
}
