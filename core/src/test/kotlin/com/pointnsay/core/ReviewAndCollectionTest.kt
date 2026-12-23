package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReviewAndCollectionTest {
    @Test
    fun leitner_climbsOneBoxPerHit_andCapsAtTop() {
        var state: ReviewState? = null
        val boxes = mutableListOf<Int>()
        repeat(8) {
            state = Leitner.afterAnswer(state, correct = true, today = 100)
            boxes += state!!.box
        }
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 5, 5), boxes)
        assertEquals(130, state!!.dueDay)
    }

    @Test
    fun leitner_missDropsToBoxZero_dueToday() {
        val up = ReviewState(box = 4, dueDay = 200)
        val missed = Leitner.afterAnswer(up, correct = false, today = 150)
        assertEquals(ReviewState(0, 150), missed)
    }

    @Test
    fun dueIds_orderMostOverdueFirst() {
        val states =
            mapOf(
                "a" to ReviewState(1, 10),
                "b" to ReviewState(1, 5),
                "c" to ReviewState(1, 99),
            )
        assertEquals(listOf("b", "a"), Leitner.dueIds(states, today = 20))
    }

    @Test
    fun markFound_schedulesReview_andNeverUnfinds() {
        val c = Collection()
        c.markFound("cup", today = 10)
        assertTrue(c.isFound("cup"))
        c.markMissed("cup", today = 11)
        assertTrue(c.isFound("cup"))
        assertEquals(ReviewState(0, 11), c.reviewStates.getValue("cup"))
    }

    @Test
    fun firstPackOnlyAtStart() {
        assertEquals(setOf(Pack.KITCHEN), Collection().unlockedPacks())
    }

    @Test
    fun nextPackOpensAt70Percent() {
        val kitchen = WordList.inPack(Pack.KITCHEN)
        val needed = kotlin.math.ceil(kitchen.size * Collection.UNLOCK_RATIO).toInt()
        val c = Collection()
        kitchen.take(needed - 1).forEach { c.markFound(it.id, 0) }
        assertFalse(Pack.BEDROOM in c.unlockedPacks())
        c.markFound(kitchen[needed - 1].id, 0)
        assertTrue(Pack.BEDROOM in c.unlockedPacks())
        assertFalse(Pack.LIVING_ROOM in c.unlockedPacks())
    }
}
