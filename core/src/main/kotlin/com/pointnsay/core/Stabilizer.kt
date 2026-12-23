package com.pointnsay.core

/**
 * Accepts a word only after it has been seen continuously for [holdMs] (PRD section 3, step 3).
 *
 * Feed it one candidate key per frame (a word id, or null for nothing). Short gaps up to [maxGapMs]
 * do not break a hold. After a key is accepted it is not accepted again until it has left the frame.
 * Pure and deterministic: time comes from the caller.
 */
public class Stabilizer(
    private val holdMs: Long = DEFAULT_HOLD_MS,
    private val maxGapMs: Long = DEFAULT_MAX_GAP_MS,
) {
    private var candidate: String? = null
    private var since: Long = 0
    private var lastSeen: Long = 0
    private var emitted: String? = null

    /** Returns the key once it has been held long enough, otherwise null. */
    public fun onFrame(
        nowMs: Long,
        key: String?,
    ): String? {
        if (key == null) {
            if (candidate != null && nowMs - lastSeen > maxGapMs) reset()
            return null
        }
        if (key != candidate) {
            candidate = key
            since = nowMs
            if (key != emitted) emitted = null
        }
        lastSeen = nowMs
        val held = nowMs - since >= holdMs
        if (held && emitted != key) {
            emitted = key
            return key
        }
        return null
    }

    /** Forget the current candidate and allow the same word to be accepted again. */
    public fun reset() {
        candidate = null
        emitted = null
        since = 0
        lastSeen = 0
    }

    public companion object {
        public const val DEFAULT_HOLD_MS: Long = 500
        public const val DEFAULT_MAX_GAP_MS: Long = 250
    }
}
