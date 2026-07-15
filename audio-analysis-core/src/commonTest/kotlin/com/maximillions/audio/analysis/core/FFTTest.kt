package com.maximillions.audio.analysis.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.math.PI
import kotlin.math.sin

class FFTTest {

    @Test
    fun `magnitude spectrum of pure sine wave peaks at expected bin`() {
        val sampleRate = 44100
        val fftSize = 1024
        val freq = 440.0 // A4
        val signal = FloatArray(fftSize) { i ->
            sin(2.0 * PI * freq * i / sampleRate).toFloat()
        }

        val fft = FFT(fftSize)
        val mag = fft.magnitudeSpectrum(signal)

        // Find peak bin
        var peakBin = 0
        var peakVal = 0f
        for (i in mag.indices) {
            if (mag[i] > peakVal) {
                peakVal = mag[i]
                peakBin = i
            }
        }

        // Expected bin: freq * fftSize / sampleRate ≈ 10.2, so bin 10 or 11
        val expectedBin = (freq * fftSize / sampleRate).toInt()
        assertTrue(
            peakBin in (expectedBin - 1)..(expectedBin + 1),
            "Peak bin $peakBin not near expected $expectedBin",
        )
    }

    @Test
    fun `power spectrum preserves Parseval's theorem approximately`() {
        val fftSize = 512
        val signal = FloatArray(fftSize) { i ->
            (sin(2.0 * PI * 440.0 * i / 44100.0) + sin(2.0 * PI * 880.0 * i / 44100.0)).toFloat()
        }

        val fft = FFT(fftSize)
        val power = fft.powerSpectrum(signal)

        // Total energy in time domain: sum(|x[n]|^2)
        val timeEnergy = signal.sumOf { (it * it).toDouble() }

        // Parseval: sum(|x[n]|^2) = (1/N) * sum(|X[k]|^2)
        // For real signals, |X[k]|^2 = |X[N-k]|^2, so:
        // sum(|X[k]|^2) = power[0] + 2*sum(power[1..N/2-1]) + power[N/2]
        val halfSize = fftSize / 2
        var totalFreqPower = power[0].toDouble() + power[halfSize].toDouble()
        for (i in 1 until halfSize) {
            totalFreqPower += 2.0 * power[i]
        }

        // Parseval: timeEnergy ≈ totalFreqPower / N
        val ratio = timeEnergy * fftSize / (totalFreqPower + 1e-10)
        assertTrue(ratio in 0.9..1.1, "Parseval ratio $ratio out of range (expected ~1.0)")
    }

    @Test
    fun `FFT of impulse gives flat spectrum`() {
        val fftSize = 256
        val signal = FloatArray(fftSize) { if (it == 0) 1f else 0f }

        val fft = FFT(fftSize)
        val mag = fft.magnitudeSpectrum(signal)

        // All bins should have roughly equal magnitude
        val first = mag[0]
        for (i in 1 until mag.size) {
            assertTrue(
                mag[i] > first * 0.5f,
                "Bin $i magnitude ${mag[i]} too low relative to DC $first",
            )
        }
    }

    @Test
    fun `FFT requires power of two size`() {
        var threw = false
        try {
            FFT(500)
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw, "Should throw for non-power-of-two size")
    }

    @Test
    fun `FFT of silence is zero`() {
        val fftSize = 128
        val signal = FloatArray(fftSize)
        val fft = FFT(fftSize)
        val mag = fft.magnitudeSpectrum(signal)
        for (m in mag) {
            assertEquals(0f, m, 1e-6f)
        }
    }
}
