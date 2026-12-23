package com.pointnsay.core

import kotlin.random.Random

/** State of one Hunt round. */
public sealed interface HuntStatus {
    public data class Running(
        /** Seconds left, or null when this mode has no timer. */
        val secondsLeft: Int?,
        val hintVisible: Boolean,
        val canSkip: Boolean,
    ) : HuntStatus

    public data object Found : HuntStatus

    public data object TimedOut : HuntStatus

    public data object Skipped : HuntStatus
}

/** One find-the-object round. Time comes from the caller so rounds are deterministic. */
public class HuntRound(
    public val target: Word,
    private val mode: AgeMode,
    private val startMs: Long,
) {
    private var finished: HuntStatus? = null

    /** Current status at [nowMs]. A finished round keeps its final status. */
    public fun status(nowMs: Long): HuntStatus {
        finished?.let { return it }
        val elapsed = ((nowMs - startMs) / MS_PER_SECOND).toInt()
        val limit = mode.huntSeconds
        if (limit != null && elapsed >= limit) {
            finished = HuntStatus.TimedOut
            return HuntStatus.TimedOut
        }
        return HuntStatus.Running(
            secondsLeft = limit?.let { it - elapsed },
            hintVisible = elapsed >= mode.hintAfterSeconds,
            canSkip = elapsed >= SKIP_AFTER_SECONDS || mode.manualConfirm,
        )
    }

    /** The recognizer accepted the target, or the player pressed "I found it" in a mode that allows it. */
    public fun found(nowMs: Long): HuntStatus {
        if (status(nowMs) is HuntStatus.Running) finished = HuntStatus.Found
        return finished ?: HuntStatus.Found
    }

    /** Skip is offered after [SKIP_AFTER_SECONDS], or at any time in modes with a manual button. */
    public fun skip(nowMs: Long): HuntStatus {
        val current = status(nowMs)
        if (current is HuntStatus.Running && current.canSkip) finished = HuntStatus.Skipped
        return finished ?: current
    }

    public companion object {
        public const val SKIP_AFTER_SECONDS: Int = 10
        private const val MS_PER_SECOND = 1000L
    }
}

/** Picks the words for a Hunt session. */
public object HuntPlanner {
    /**
     * Chooses up to [AgeMode.roundWords] words from [unlocked] packs within the mode's tier cap.
     * Words not found yet come first; found words fill any remaining slots.
     */
    public fun plan(
        words: List<Word>,
        mode: AgeMode,
        unlocked: Set<Pack>,
        found: Set<String>,
        seed: Long,
    ): List<Word> {
        val rng = Random(seed)
        val eligible = words.filter { it.pack in unlocked && it.tier <= mode.maxTier }
        val fresh = eligible.filter { it.id !in found }.shuffled(rng)
        val known = eligible.filter { it.id in found }.shuffled(rng)
        return (fresh + known).take(mode.roundWords)
    }
}

/** A run through a planned list of targets. */
public class HuntSession(
    public val targets: List<Word>,
    private val mode: AgeMode,
) {
    private var index = 0
    private var round: HuntRound? = null
    private val results = mutableListOf<Pair<Word, HuntStatus>>()

    public val isFinished: Boolean get() = index >= targets.size

    public val foundCount: Int get() = results.count { it.second == HuntStatus.Found }

    public val finishedRounds: List<Pair<Word, HuntStatus>> get() = results.toList()

    /** Starts the round for the current target, or returns null when the session is over. */
    public fun startRound(nowMs: Long): HuntRound? {
        if (isFinished) return null
        return HuntRound(targets[index], mode, nowMs).also { round = it }
    }

    /** Records how the current round ended and moves to the next target. */
    public fun finishRound(status: HuntStatus) {
        check(status !is HuntStatus.Running) { "A running round cannot be recorded" }
        results += targets[index] to status
        index++
        round = null
    }
}
