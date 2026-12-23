package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StabilizerTest {
    @Test
    fun accepts_afterHoldTime() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        assertNull(s.onFrame(0, "cup"))
        assertNull(s.onFrame(300, "cup"))
        assertEquals("cup", s.onFrame(500, "cup"))
    }

    @Test
    fun accepts_onlyOnce_whileStillInFrame() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        s.onFrame(0, "cup")
        assertEquals("cup", s.onFrame(500, "cup"))
        assertNull(s.onFrame(700, "cup"))
        assertNull(s.onFrame(2000, "cup"))
    }

    @Test
    fun flicker_toAnotherWord_restartsTheHold() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        s.onFrame(0, "cup")
        s.onFrame(300, "bottle")
        assertNull(s.onFrame(600, "cup"))
        assertEquals("cup", s.onFrame(1100, "cup"))
    }

    @Test
    fun shortGap_doesNotBreakTheHold() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        s.onFrame(0, "cup")
        s.onFrame(200, null)
        assertEquals("cup", s.onFrame(500, "cup"))
    }

    @Test
    fun longGap_resetsAndAllowsAcceptingAgain() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        s.onFrame(0, "cup")
        assertEquals("cup", s.onFrame(500, "cup"))
        s.onFrame(600, null)
        s.onFrame(1000, null)
        assertNull(s.onFrame(1100, "cup"))
        assertEquals("cup", s.onFrame(1600, "cup"))
    }

    @Test
    fun reset_allowsTheSameWordAgain() {
        val s = Stabilizer(holdMs = 500, maxGapMs = 250)
        s.onFrame(0, "cup")
        assertEquals("cup", s.onFrame(500, "cup"))
        s.reset()
        s.onFrame(600, "cup")
        assertEquals("cup", s.onFrame(1100, "cup"))
    }
}
