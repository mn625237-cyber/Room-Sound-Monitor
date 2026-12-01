package com.roomsoundmonitor.app

import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Digital microphone level helpers. Values are dBFS-relative, not calibrated dB SPL.
 */
internal object SoundLevelPolicy {
    private const val SILENCE_RMS = 0.000001
    private const val MIN_DBFS = -90.0
    private const val GAUGE_FLOOR_DBFS = -60.0

    fun rmsDbfs(samples: FloatArray, count: Int): Double {
        if (count <= 0) return MIN_DBFS
        var sum = 0.0
        for (index in 0 until count) {
            val sample = samples[index].toDouble()
            sum += sample * sample
        }
        val rms = sqrt(sum / count)
        return if (rms > SILENCE_RMS) 20.0 * log10(rms) else MIN_DBFS
    }

    fun smoothDbfs(previous: Double, current: Double): Double {
        val alpha = if (current >= previous) 0.65 else 0.20
        return previous + alpha * (current - previous)
    }

    fun toGaugePercent(dbfs: Double): Int {
        return (((dbfs - GAUGE_FLOOR_DBFS) / -GAUGE_FLOOR_DBFS) * 100.0)
            .toInt()
            .coerceIn(0, 100)
    }
}
