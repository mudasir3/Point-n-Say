package com.pointnsay.core

/** The player's collection: found words and their review state (PRD section 3, Progression). */
public class Collection(initial: Map<String, ReviewState> = emptyMap()) {
    private val states: MutableMap<String, ReviewState> = initial.toMutableMap()

    public val foundIds: Set<String> get() = states.keys.toSet()

    public val reviewStates: Map<String, ReviewState> get() = states.toMap()

    public fun isFound(wordId: String): Boolean = wordId in states

    /** Records a successful find on [today] and schedules the next review. */
    public fun markFound(
        wordId: String,
        today: Long,
    ) {
        states[wordId] = Leitner.afterAnswer(states[wordId], correct = true, today = today)
    }

    /** Records a missed review answer. Never removes a found word. */
    public fun markMissed(
        wordId: String,
        today: Long,
    ) {
        states[wordId] = Leitner.afterAnswer(states[wordId], correct = false, today = today)
    }

    /** Share of the pack's words found at least once, from 0.0 to 1.0. */
    public fun packProgress(
        pack: Pack,
        words: List<Word> = WordList.ALL,
    ): Double {
        val inPack = words.filter { it.pack == pack }
        if (inPack.isEmpty()) return 0.0
        return inPack.count { isFound(it.id) }.toDouble() / inPack.size
    }

    /**
     * Packs the player may play. The first pack is always open; each later pack opens once the
     * previous one reaches [UNLOCK_RATIO] (70%).
     */
    public fun unlockedPacks(words: List<Word> = WordList.ALL): Set<Pack> {
        val open = mutableSetOf<Pack>()
        var previousOpen = true
        for (pack in Pack.entries) {
            if (!previousOpen) break
            open += pack
            previousOpen = packProgress(pack, words) >= UNLOCK_RATIO
        }
        return open
    }

    public companion object {
        public const val UNLOCK_RATIO: Double = 0.7
    }
}
