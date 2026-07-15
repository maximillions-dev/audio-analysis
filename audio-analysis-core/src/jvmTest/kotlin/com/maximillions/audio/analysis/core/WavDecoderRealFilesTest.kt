package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.wav.WavDecoder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import java.io.File

/**
 * Tests the WAV decoder and full analysis pipeline with real WAV files
 * of different bit depths and channel counts.
 */
class WavDecoderRealFilesTest {

    private val decoder = WavDecoder()

    @Test
    fun `decode 16-bit mono WAV`() {
        val buffer = decodeTestWav("test_16bit.wav")
        assertEquals(1, buffer.channels)
        assertEquals(44100, buffer.sampleRate)
        assertTrue(buffer.totalSamples > 0)
        // Verify sample values are in valid range
        for (i in buffer.samples.indices) {
            val s = buffer.samples[i]
            assertTrue(s in -1.0f..1.0f, "Sample $s out of range")
        }
    }

    @Test
    fun `decode 8-bit mono WAV`() {
        val buffer = decodeTestWav("test_8bit.wav")
        assertEquals(1, buffer.channels)
        assertEquals(44100, buffer.sampleRate)
        for (i in buffer.samples.indices) {
            assertTrue(buffer.samples[i] in -1.0f..1.0f, "Sample out of range")
        }
    }

    @Test
    fun `decode 24-bit mono WAV`() {
        val buffer = decodeTestWav("test_24bit.wav")
        assertEquals(1, buffer.channels)
        assertEquals(44100, buffer.sampleRate)
        for (i in buffer.samples.indices) {
            assertTrue(buffer.samples[i] in -1.0f..1.0f, "Sample out of range")
        }
    }

    @Test
    fun `decode 32-bit mono WAV`() {
        val buffer = decodeTestWav("test_32bit.wav")
        assertEquals(1, buffer.channels)
        assertEquals(44100, buffer.sampleRate)
        for (i in buffer.samples.indices) {
            assertTrue(buffer.samples[i] in -1.0f..1.0f, "Sample out of range")
        }
    }

    @Test
    fun `decode stereo 16-bit WAV`() {
        val buffer = decodeTestWav("test_stereo_16bit.wav")
        assertEquals(2, buffer.channels)
        assertEquals(44100, buffer.sampleRate)
        assertTrue(buffer.totalSamples == 88200 * 2) // 2 channels
        for (i in buffer.samples.indices) {
            assertTrue(buffer.samples[i] in -1.0f..1.0f, "Sample out of range")
        }
    }

    @Test
    fun `full analysis pipeline on 16-bit WAV`() {
        val buffer = decodeTestWav("test_16bit.wav")
        val analyzer = AudioAnalyzer()
        val result = analyzer.analyze(buffer)

        assertTrue(result.bpm > 0, "BPM should be non-zero, got ${result.bpm}")
        assertTrue(result.beats.isNotEmpty(), "Should detect beats")
        assertTrue(result.onsets.isNotEmpty(), "Should detect onsets")
        assertTrue(result.energy.rms.isNotEmpty(), "Should compute energy")
        assertTrue(result.spectral.frameCount > 0, "Should compute spectral data")
        assertTrue(result.waveform.isNotEmpty(), "Should generate waveform")
        // All chroma values should be non-negative
        assertTrue(result.chroma.all { it >= 0f }, "Chroma values should be >= 0")
        // MFCC should have all 13 coefficients
        assertEquals(13, result.mfcc.size)
    }

    @Test
    fun `analysis produces consistent BPM across bit depths`() {
        val result16 = AudioAnalyzer().analyze(decodeTestWav("test_16bit.wav"))
        val result8 = AudioAnalyzer().analyze(decodeTestWav("test_8bit.wav"))
        val result24 = AudioAnalyzer().analyze(decodeTestWav("test_24bit.wav"))

        // All should produce similar BPM (within 10%)
        val bpms = listOf(result16.bpm, result8.bpm, result24.bpm)
        val maxBpm = bpms.max()
        val minBpm = bpms.min()
        assertTrue(maxBpm - minBpm < 20.0,
            "BPMs differ too much: $bpms")
    }

    @Test
    fun `decode known file sizes`() {
        val buf16 = decodeTestWav("test_16bit.wav")
        val buf8 = decodeTestWav("test_8bit.wav")
        val buf24 = decodeTestWav("test_24bit.wav")
        val buf32 = decodeTestWav("test_32bit.wav")

        // All have same duration (2s @ 44100Hz = 88200 frames)
        assertEquals(88200, buf16.totalSamples / buf16.channels)
        assertEquals(88200, buf8.totalSamples / buf8.channels)
        assertEquals(88200, buf24.totalSamples / buf24.channels)
        assertEquals(88200, buf32.totalSamples / buf32.channels)
    }

    private fun decodeTestWav(fileName: String) =
        decoder.decode(File("/tmp/test_wavs", fileName).readBytes())
}
