package fi.vladi.valvontapoytakirja

/** Server epoch is the initial authority; elapsedRealtime owns time within an Android boot. */
internal data class OfflineClock(val boot: Int, val elapsed: Long, val wall: Long)
internal data class OfflineReceipt(
    val uid: String, val expiresAt: Long, val trustedAt: Long,
    val boot: Int, val elapsedAt: Long, val wallHighWater: Long
) {
    fun advance(currentUid: String?, now: OfflineClock): OfflineReceipt? {
        if (uid.isBlank() || currentUid != uid || trustedAt <= 0L || expiresAt <= trustedAt ||
            now.elapsed < 0L || now.wall <= 0L) return null
        val delta = if (boot >= 0 && boot == now.boot) {
            if (now.elapsed < elapsedAt) return null
            now.elapsed - elapsedAt
        } else {
            // Across reboot the OS elapsed clock resets. Reject wall rollback rather than
            // granting time again. Normally advancing device time can retain the proof.
            if (now.wall < wallHighWater) return null
            now.wall - wallHighWater
        }
        if (delta >= expiresAt - trustedAt) return null
        return copy(trustedAt = trustedAt + delta, boot = now.boot, elapsedAt = now.elapsed,
            wallHighWater = maxOf(now.wall, wallHighWater))
    }

    companion object {
        fun accept(verified: VerifiedSubscription, now: OfflineClock, requestElapsed: Long): OfflineReceipt? {
            val serverTime = verified.verifiedAt
            val end = verified.offlineExpiresAt
            if (serverTime <= 0 || !verified.copy(expiresAt = end).permitsPremium(verified.uid, serverTime) ||
                now.elapsed < requestElapsed || now.wall <= 0 || now.elapsed < 0) return null
            // Count the entire round trip conservatively; never add time to the Play end date.
            val timeInFlight = now.elapsed - requestElapsed
            if (timeInFlight >= end - serverTime) return null
            return OfflineReceipt(verified.uid, end, serverTime + timeInFlight, now.boot, now.elapsed, now.wall)
        }
    }
}

internal const val FREE_HANDOFF_MS = 3_000L
internal fun canStartLocalWork(verifiedOffline: Boolean, validated: Boolean, graceUntil: Long, now: Long): Boolean =
    verifiedOffline || validated || now < graceUntil
