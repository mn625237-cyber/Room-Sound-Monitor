package com.roomsoundmonitor.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ConsecutiveHitPolicyTest {
    @Test
    fun differentLabelsInSameGroupRemainConsecutive() {
        val first = ConsecutiveHitPolicy.next(ConsecutiveHitState(), "impact")
        val second = ConsecutiveHitPolicy.next(first, "impact")
        assertEquals(2, second.count)
        assertEquals("impact", second.group)
    }

    @Test
    fun changingGroupStartsANewSequence() {
        val first = ConsecutiveHitPolicy.next(ConsecutiveHitState(), "impact")
        val next = ConsecutiveHitPolicy.next(first, "siren")
        assertEquals(1, next.count)
        assertEquals("siren", next.group)
    }
}
