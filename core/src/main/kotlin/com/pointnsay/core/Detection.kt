package com.pointnsay.core

/** One label reported by the recognizer for a frame. */
public data class Detection(val label: String, val confidence: Float)

/**
 * Maps raw recognizer labels to words. The player never sees raw labels (PRD section 5).
 *
 * A detection counts only when its confidence reaches [minConfidence], or the word's own
 * threshold in [perWord] when one is set.
 */
public class WordMatcher(
    words: List<Word>,
    private val minConfidence: Float = DEFAULT_MIN_CONFIDENCE,
    private val perWord: Map<String, Float> = emptyMap(),
) {
    private val byLabel: Map<String, List<Word>> =
        buildMap<String, MutableList<Word>> {
            for (word in words) {
                for (label in word.labels) {
                    getOrPut(label.lowercase()) { mutableListOf() }.add(word)
                }
            }
        }

    /** The most confident word among [detections], limited to [allowed] ids when given. */
    public fun best(
        detections: List<Detection>,
        allowed: Set<String>? = null,
    ): Word? {
        var bestWord: Word? = null
        var bestConfidence = -1f
        for (detection in detections) {
            val candidates = byLabel[detection.label.lowercase()] ?: continue
            for (word in candidates) {
                val threshold = perWord[word.id] ?: minConfidence
                val permitted = allowed == null || word.id in allowed
                if (permitted && detection.confidence >= threshold && detection.confidence > bestConfidence) {
                    bestWord = word
                    bestConfidence = detection.confidence
                }
            }
        }
        return bestWord
    }

    public companion object {
        public const val DEFAULT_MIN_CONFIDENCE: Float = 0.6f
    }
}
