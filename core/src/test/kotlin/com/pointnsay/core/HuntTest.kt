package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HuntTest {
    private val cup = WordList.byId("cup")!!

    @Test
    fun little_hasNoTimer_hintAfter20s_manualSkip() {
        val round = HuntRound(cup, AgeMode.LITTLE, startMs = 0)
        val early = assertIs<HuntStatus.Running>(round.status(5_000))
        assertEquals(null, early.secondsLeft)
        assertFalse(early.hintVisible)
        assertTrue(early.canSkip)
        val late = assertIs<HuntStatus.Running>(round.status(600_000))
        assertTrue(late.hintVisible)
    }

    @Test
    fun explorer_countsDown_andTimesOutAt90s() {
        val round = HuntRound(cup, AgeMode.EXPLORER, startMs = 0)
        val running = assertIs<HuntStatus.Running>(round.status(30_000))
        assertEquals(60, running.secondsLeft)
        assertTrue(running.hintVisible)
        assertEquals(HuntStatus.TimedOut, round.status(90_000))
        assertEquals(HuntStatus.TimedOut, round.status(10_000))
    }

    @Test
    fun skip_isOfferedOnlyAfter10s_whenNoManualButton() {
        val round = HuntRound(cup, AgeMode.PLUS, startMs = 0)
        assertFalse(assertIs<HuntStatus.Running>(round.status(9_000)).canSkip)
        assertIs<HuntStatus.Running>(round.skip(9_000))
        assertEquals(HuntStatus.Skipped, round.skip(10_000))
    }

    @Test
    fun found_endsTheRound_andSticks() {
        val round = HuntRound(cup, AgeMode.EXPLORER, startMs = 0)
        assertEquals(HuntStatus.Found, round.found(4_000))
        assertEquals(HuntStatus.Found, round.status(500_000))
    }

    @Test
    fun found_afterTimeout_doesNotCount() {
        val round = HuntRound(cup, AgeMode.EXPLORER, startMs = 0)
        assertEquals(HuntStatus.TimedOut, round.found(95_000))
    }

    @Test
    fun planner_isDeterministic_andRespectsModeAndPacks() {
        val unlocked = setOf(Pack.KITCHEN, Pack.BEDROOM)
        val a = HuntPlanner.plan(WordList.ALL, AgeMode.LITTLE, unlocked, emptySet(), seed = 7)
        val b = HuntPlanner.plan(WordList.ALL, AgeMode.LITTLE, unlocked, emptySet(), seed = 7)
        assertEquals(a, b)
        assertEquals(AgeMode.LITTLE.roundWords, a.size)
        assertTrue(a.all { it.tier <= 1 && it.pack in unlocked })
    }

    @Test
    fun planner_prefersWordsNotFoundYet() {
        val unlocked = setOf(Pack.KITCHEN)
        val tierOne = WordList.ALL.filter { it.pack == Pack.KITCHEN && it.tier <= 1 }
        val found = tierOne.drop(1).map { it.id }.toSet()
        val plan = HuntPlanner.plan(WordList.ALL, AgeMode.LITTLE, unlocked, found, seed = 1)
        assertEquals(tierOne.first().id, plan.first().id)
    }

    @Test
    fun session_walksThroughTargets() {
        val targets = listOf(cup, WordList.byId("bed")!!)
        val session = HuntSession(targets, AgeMode.EXPLORER)
        assertFalse(session.isFinished)
        val first = session.startRound(0)!!
        session.finishRound(first.found(1_000))
        val second = session.startRound(2_000)!!
        session.finishRound(second.status(200_000))
        assertTrue(session.isFinished)
        assertEquals(1, session.foundCount)
        assertEquals(null, session.startRound(3_000))
    }
}
