package com.pointnsay.core

/** Leitner box and next due day (days since epoch) for one word. */
public data class ReviewState(val box: Int, val dueDay: Long)

/** Spaced-repetition scheduling (PRD section 3, Review mode). Five boxes with growing gaps. */
public object Leitner {
    private val INTERVAL_DAYS = intArrayOf(0, 1, 3, 7, 14, 30)

    public val maxBox: Int = INTERVAL_DAYS.size - 1

    /** State after an answer. A miss drops the word back to box 0; a hit moves it up one box. */
    public fun afterAnswer(
        state: ReviewState?,
        correct: Boolean,
        today: Long,
    ): ReviewState {
        val box = if (correct) minOf((state?.box ?: -1) + 1, maxBox) else 0
        return ReviewState(box, today + INTERVAL_DAYS[box])
    }

    public fun isDue(
        state: ReviewState,
        today: Long,
    ): Boolean = state.dueDay <= today

    /** Ids of words due for review today, most overdue first. */
    public fun dueIds(
        states: Map<String, ReviewState>,
        today: Long,
    ): List<String> =
        states.entries
            .filter { isDue(it.value, today) }
            .sortedBy { it.value.dueDay }
            .map { it.key }
}
