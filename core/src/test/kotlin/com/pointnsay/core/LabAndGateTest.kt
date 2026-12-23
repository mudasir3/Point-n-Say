package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LabAndGateTest {
    private val matcher = WordMatcher(WordList.ALL, minConfidence = 0.6f)

    private fun sample(
        wordId: String,
        label: String,
        confidence: Float,
    ) = LabSample(wordId, listOf(Detection(label, confidence)))

    @Test
    fun evaluate_countsCorrectMissAndFalseAccept() {
        val samples =
            listOf(
                sample("cup", "Cup", 0.9f),
                sample("cup", "Cup", 0.8f),
                sample("cup", "Sky", 0.9f),
                sample("bottle", "Cup", 0.9f),
                sample("bottle", "Bottle", 0.9f),
            )
        val stats = Lab.evaluate(samples, matcher).associateBy { it.wordId }
        val cup = stats.getValue("cup")
        assertEquals(3, cup.samples)
        assertEquals(2, cup.correct)
        assertEquals(1, cup.falseAccepts)
        assertEquals(2, cup.otherSamples)
        assertEquals(0.5, cup.falseAcceptRate, 1e-9)
        val bottle = stats.getValue("bottle")
        assertEquals(1, bottle.correct)
        assertEquals(0, bottle.falseAccepts)
    }

    @Test
    fun gate_requiresRatesAndEnoughSamples() {
        val good = LabWordStat("cup", samples = 3, correct = 3, falseAccepts = 0, otherSamples = 297)
        val lowCorrect = good.copy(correct = 2)
        val noisy = good.copy(falseAccepts = 30)
        val tooFew = good.copy(samples = 2, correct = 2)
        assertTrue(good.passes())
        assertFalse(lowCorrect.passes())
        assertFalse(noisy.passes())
        assertFalse(tooFew.passes())
        assertEquals(listOf(good), Lab.passing(listOf(good, lowCorrect, noisy, tooFew)))
    }

    @Test
    fun csv_hasHeaderTopFiveAndEscapes() {
        val samples =
            listOf(
                LabSample(
                    "cup",
                    listOf(Detection("Cup", 0.91f), Detection("Mug, blue", 0.5f), Detection("A \"b\"", 0.4f)),
                ),
            )
        val lines = Lab.toCsv(samples).lines()
        assertEquals("word_id,label1,conf1,label2,conf2,label3,conf3,label4,conf4,label5,conf5", lines[0])
        assertEquals("cup,Cup,0.91,\"Mug, blue\",0.50,\"A \"\"b\"\"\",0.40,,,,", lines[1])
    }
}
