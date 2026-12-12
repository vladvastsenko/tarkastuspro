package fi.vladi.valvontapoytakirja

import android.os.SystemClock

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
