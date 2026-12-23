package com.pointnsay.core

/** The three age modes from PRD section 2. They change pace and vocabulary, never the core game. */
public enum class AgeMode(
    /** Seconds allowed per Hunt round, or null when the round has no timer. */
    public val huntSeconds: Int?,
    /** Seconds before the hint appears. */
    public val hintAfterSeconds: Int,
    /** Words per Hunt session. */
    public val roundWords: Int,
    /** Highest word tier this mode draws from. */
    public val maxTier: Int,
    /** Whether a manual "I found it" button is always available. */
    public val manualConfirm: Boolean,
) {
    LITTLE(huntSeconds = null, hintAfterSeconds = 20, roundWords = 5, maxTier = 1, manualConfirm = true),
    EXPLORER(huntSeconds = 90, hintAfterSeconds = 30, roundWords = 6, maxTier = 2, manualConfirm = false),
    PLUS(huntSeconds = 60, hintAfterSeconds = 30, roundWords = 8, maxTier = 3, manualConfirm = false),
}
