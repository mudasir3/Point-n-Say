package com.pointnsay.core

import kotlin.random.Random

/** A question a young child cannot answer, written in words so it cannot be skimmed (PRD section 7). */
public data class GateChallenge(val question: String, val answer: Int)

public object ParentalGate {
    private val NUMBER_WORDS =
        mapOf(
            6 to "six",
            7 to "seven",
            8 to "eight",
            9 to "nine",
        )

    public fun challenge(seed: Long): GateChallenge {
        val rng = Random(seed)
        val a = NUMBER_WORDS.keys.random(rng)
        val b = NUMBER_WORDS.keys.random(rng)
        return GateChallenge("What is ${NUMBER_WORDS.getValue(a)} plus ${NUMBER_WORDS.getValue(b)}?", a + b)
    }

    public fun isCorrect(
        challenge: GateChallenge,
        input: String,
    ): Boolean = input.trim().toIntOrNull() == challenge.answer
}
