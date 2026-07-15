package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.AudioBuffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.math.PI
import kotlin.math.sin

class AudioAnalyzerTest {

    /** Generate a synthetic audio buffer: pure sine waves + noise. */
    private fun createTestBuffer(
        sampleRate: Int = 44100,
        durationSeconds: Double = 2.0,
        bpm: Double = 128.0,
    ): AudioBuffer {
        val totalSamples = (sampleRate * durationSeconds).toInt()
        val samples = FloatArray(totalSamples)

        // Metronome-like signal: short clicks at BPM rate
        val beatInterval = 60.0 / bpm
        val clickLength = (sampleRate * 0.05).toInt() // 50ms clicks

        for (i in samples.indices) {
            val t = i.toDouble() / sampleRate
            // Underlying tone
            samples[i] = (sin(2.0 * PI * 440.0 * t) * 0.3f).toFloat()

            // Beat clicks
            val beatPos = t % beatInterval
            if (beatPos < 0.05) {
                val clickIdx = (beatPos * sampleRate).toInt()
                val env = (1.0 - clickIdx.toDouble() / clickLength).coerceAtLeast(0.0)
                samples[i] += (env * 0.5f).toFloat()
            }
        }

        return AudioBuffer(samples, sampleRate, 1)
    }

    @Test
    fun `analyze detects BPM within reasonable range`() {
        val buffer = createTestBuffer(bpm = 128.0)
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertTrue(result.bpm > 100.0, "BPM ${result.bpm} too low")
        assertTrue(result.bpm < 160.0, "BPM ${result.bpm} too high")
    }

    @Test
    fun `analyze returns non-empty waveform`() {
        val buffer = createTestBuffer()
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertTrue(result.waveform.isNotEmpty())
        assertTrue(result.waveform.any { it != 0f })
    }

    @Test
    fun `analyze returns non-zero energy`() {
        val buffer = createTestBuffer()
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertTrue(result.energy.rms.isNotEmpty())
        assertTrue(result.energy.rms.any { it > 0f })
    }

    @Test
    fun `analyze returns spectral data`() {
        val buffer = createTestBuffer()
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertTrue(result.spectral.frameCount > 0)
        assertTrue(result.spectral.centroids.isNotEmpty())
    }

    @Test
    fun `analyze produces reasonable duration`() {
        val buffer = createTestBuffer(durationSeconds = 1.0)
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertEquals(1.0, result.durationSeconds, 0.05)
    }

    @Test
    fun `analyze handles very short audio gracefully`() {
        val buffer = AudioBuffer(FloatArray(100) { 0f }, 44100, 1)
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        // Should not crash; results may be empty/zero
        assertEquals(0.0, result.bpm)
    }
}
