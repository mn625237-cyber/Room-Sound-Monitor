package com.roomsoundmonitor.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundLevelPolicyTest {
    @Test
    fun silenceMapsToFloorWithoutNegativeInfinity() {
        val samples = FloatArray(1024)
        assertEquals(-90.0, SoundLevelPolicy.rmsDbfs(samples, samples.size), 0.001)
        assertEquals(0, SoundLevelPolicy.toGaugePercent(-90.0))
    }

    @Test
    fun fullScaleSamplesAreApproximatelyZeroDbfs() {
        val samples = FloatArray(1024) { 1f }
        assertEquals(0.0, SoundLevelPolicy.rmsDbfs(samples, samples.size), 0.001)
        assertEquals(100, SoundLevelPolicy.toGaugePercent(0.0))
    }

    @Test
    fun halfScaleSamplesAreApproximatelyMinusSixDbfs() {
        val samples = FloatArray(1024) { 0.5f }
        assertEquals(-6.0206, SoundLevelPolicy.rmsDbfs(samples, samples.size), 0.01)
    }

    @Test
    fun smoothingAttacksFasterThanItReleases() {
        val attack = SoundLevelPolicy.smoothDbfs(-40.0, -10.0)
        val release = SoundLevelPolicy.smoothDbfs(-10.0, -40.0)
        assertTrue(attack > -40.0)
        assertTrue(release < -10.0)
        assertTrue(attack - (-40.0) > (-10.0) - release)
    }
}
