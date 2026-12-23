package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WordListAndGateChallengeTest {
    @Test
    fun ids_areUnique_andFieldsFilled() {
        val ids = WordList.ALL.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (word in WordList.ALL) {
            assertTrue(word.en.isNotBlank() && word.ur.isNotBlank() && word.urRoman.isNotBlank(), word.id)
            assertTrue(word.labels.isNotEmpty(), word.id)
            assertTrue(word.tier in 1..3, word.id)
        }
    }

    @Test
    fun everyPackHasWords_andLittleModeHasEnoughToPlay() {
        for (pack in Pack.entries) assertTrue(WordList.inPack(pack).isNotEmpty(), pack.name)
        val tierOneInFirstPack = WordList.inPack(Pack.KITCHEN).count { it.tier <= AgeMode.LITTLE.maxTier }
        assertTrue(tierOneInFirstPack >= AgeMode.LITTLE.roundWords)
    }

    @Test
    fun direction_choosesTargetKnownAndRoman() {
        val cup = WordList.byId("cup")!!
        assertEquals(cup.ur, cup.target(Direction.LEARN_URDU))
        assertEquals(cup.en, cup.known(Direction.LEARN_URDU))
        assertEquals(cup.en, cup.target(Direction.LEARN_ENGLISH))
        assertEquals(null, cup.roman(Direction.LEARN_ENGLISH))
        assertEquals(cup.urRoman, cup.roman(Direction.LEARN_URDU))
    }

    @Test
    fun gateChallenge_isDeterministic_andChecksAnswers() {
        val a = ParentalGate.challenge(5)
        assertEquals(a, ParentalGate.challenge(5))
        assertTrue(ParentalGate.isCorrect(a, " ${a.answer} "))
        assertFalse(ParentalGate.isCorrect(a, "${a.answer + 1}"))
        assertFalse(ParentalGate.isCorrect(a, "seven"))
        assertTrue(a.question.endsWith("?"))
    }
}
