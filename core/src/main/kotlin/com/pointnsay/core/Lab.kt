package com.pointnsay.core

/** One captured test: the word the tester pointed at, and what the recognizer reported. */
public data class LabSample(val wordId: String, val detections: List<Detection>)

/** Per-word result of the Phase 0 recognition test (PRD section 10, Gate 1). */
public data class LabWordStat(
    val wordId: String,
    val samples: Int,
    val correct: Int,
    /** Samples of other words that were wrongly accepted as this word. */
    val falseAccepts: Int,
    /** Samples of other words in the whole test. */
    val otherSamples: Int,
) {
    public val correctRate: Double get() = if (samples == 0) 0.0 else correct.toDouble() / samples

    public val falseAcceptRate: Double get() = if (otherSamples == 0) 0.0 else falseAccepts.toDouble() / otherSamples

    /** Gate 1 rule: correct at least [minCorrect] of the time, wrongly accepted at most [maxFalse]. */
    public fun passes(
        minCorrect: Double = GATE_MIN_CORRECT,
        maxFalse: Double = GATE_MAX_FALSE,
        minSamples: Int = GATE_MIN_SAMPLES,
    ): Boolean = samples >= minSamples && correctRate >= minCorrect && falseAcceptRate <= maxFalse

    public companion object {
        public const val GATE_MIN_CORRECT: Double = 0.85
        public const val GATE_MAX_FALSE: Double = 0.05
        public const val GATE_MIN_SAMPLES: Int = 3
    }
}

public object Lab {
    /** Scores [samples] with [matcher]. Only words that appear in the samples are reported. */
    public fun evaluate(
        samples: List<LabSample>,
        matcher: WordMatcher,
    ): List<LabWordStat> {
        val accepted = samples.map { matcher.best(it.detections)?.id }
        return samples
            .map { it.wordId }
            .distinct()
            .map { id ->
                val own = samples.indices.filter { samples[it].wordId == id }
                val others = samples.indices.filter { samples[it].wordId != id }
                LabWordStat(
                    wordId = id,
                    samples = own.size,
                    correct = own.count { accepted[it] == id },
                    falseAccepts = others.count { accepted[it] == id },
                    otherSamples = others.size,
                )
            }
    }

    /** Words passing Gate 1. */
    public fun passing(stats: List<LabWordStat>): List<LabWordStat> = stats.filter { it.passes() }

    /** CSV of raw samples: word id, then the top [TOP_N] labels with confidences. */
    public fun toCsv(samples: List<LabSample>): String {
        val header =
            buildList {
                add("word_id")
                for (i in 1..TOP_N) {
                    add("label$i")
                    add("conf$i")
                }
            }.joinToString(",")
        val rows =
            samples.map { sample ->
                val top = sample.detections.sortedByDescending { it.confidence }.take(TOP_N)
                buildList {
                    add(csv(sample.wordId))
                    for (i in 0 until TOP_N) {
                        val detection = top.getOrNull(i)
                        add(csv(detection?.label.orEmpty()))
                        add(detection?.let { "%.2f".format(java.util.Locale.ROOT, it.confidence) }.orEmpty())
                    }
                }.joinToString(",")
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun csv(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' }) "\"" + value.replace("\"", "\"\"") + "\"" else value

    private const val TOP_N = 5
}
