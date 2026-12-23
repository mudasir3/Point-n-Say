package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WordMatcherTest {
    private val matcher = WordMatcher(WordList.ALL, minConfidence = 0.6f)

    @Test
    fun best_picksTheMostConfidentMappedLabel() {
        val word = matcher.best(listOf(Detection("Bottle", 0.7f), Detection("Cup", 0.9f)))
        assertEquals("cup", word?.id)
    }

    @Test
    fun best_ignoresLabelsBelowThreshold() {
        assertNull(matcher.best(listOf(Detection("Cup", 0.59f))))
    }

    @Test
    fun best_ignoresUnmappedLabels() {
        assertNull(matcher.best(listOf(Detection("Person", 0.99f), Detection("Sky", 0.95f))))
    }

    @Test
    fun best_isCaseInsensitive() {
        assertEquals("bottle", matcher.best(listOf(Detection("water BOTTLE", 0.8f)))?.id)
    }

    @Test
    fun best_respectsAllowedSet() {
        val detections = listOf(Detection("Cup", 0.9f), Detection("Bottle", 0.7f))
        assertEquals("bottle", matcher.best(detections, allowed = setOf("bottle"))?.id)
        assertNull(matcher.best(detections, allowed = setOf("bed")))
    }

    @Test
    fun best_usesPerWordThreshold() {
        val strict = WordMatcher(WordList.ALL, minConfidence = 0.6f, perWord = mapOf("cup" to 0.9f))
        assertNull(strict.best(listOf(Detection("Cup", 0.8f))))
        assertEquals("cup", strict.best(listOf(Detection("Cup", 0.95f)))?.id)
    }

    @Test
    fun noPlaceholderForPeople() {
        val labels = WordList.ALL.flatMap { it.labels }.map { it.lowercase() }
        assertEquals(emptyList(), labels.filter { it in setOf("person", "face", "man", "woman", "child") })
    }
}
