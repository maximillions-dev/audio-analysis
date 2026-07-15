package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.util.WindowFunction
import kotlin.math.ln
import kotlin.math.pow


class MFCC(
    val fftSize: Int = 2048,
    val hopSize: Int = 512,
    val sampleRate: Int = 44100,
    val numCoefficients: Int = 13,
    val numFilters: Int = 26,
) {
    private val fft = FFT(fftSize)
    private val halfBin = fftSize / 2

    private val filterBank: Array<FloatArray> by lazy { createMelFilterBank() }

    
    fun compute(monoSamples: FloatArray): Array<FloatArray> {
        val window = WindowFunction.HANN.apply(fftSize)
        val frameCount = ((monoSamples.size - fftSize) / hopSize) + 1
        val mfccs = mutableListOf<FloatArray>()

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            val frame = FloatArray(fftSize)
            for (i in 0 until fftSize) {
                val src = offset + i
                frame[i] = if (src < monoSamples.size) monoSamples[src] * window[i] else 0f
            }

            val power = fft.powerSpectrum(frame)
            val melEnergies = FloatArray(numFilters)
            for (m in 0 until numFilters) {
                var sum = 0f
                for (k in 0..halfBin) {
                    sum += power[k] * filterBank[m][k]
                }
                melEnergies[m] = if (sum > 1e-10f) ln(sum).toFloat() else 0f
            }

            val mfcc = FloatArray(numCoefficients)
            for (i in 0 until numCoefficients) {
                var sum = 0.0
                for (j in 0 until numFilters) {
                    sum += melEnergies[j] * kotlin.math.cos(PI * i * (j + 0.5) / numFilters)
                }
                mfcc[i] = sum.toFloat()
            }
            mfccs.add(mfcc)
        }

        return mfccs.toTypedArray()
    }

    
    fun aggregate(monoSamples: FloatArray): FloatArray {
        val all = compute(monoSamples)
        if (all.isEmpty()) return FloatArray(numCoefficients)
        val mean = FloatArray(numCoefficients)
        for (frame in all) {
            for (i in 0 until numCoefficients) mean[i] += frame[i]
        }
        val n = all.size.toFloat()
        for (i in mean.indices) mean[i] /= n
        return mean
    }

    
    private fun createMelFilterBank(): Array<FloatArray> {
        val lowMel = hzToMel(0.0)
        val highMel = hzToMel(sampleRate / 2.0)
        val mels = DoubleArray(numFilters + 2) { i ->
            lowMel + i * (highMel - lowMel) / (numFilters + 1)
        }
        val hz = mels.map { melToHz(it) }
        val bins = hz.map { (it * fftSize / sampleRate).toInt().coerceAtMost(halfBin) }

        val bank = Array(numFilters) { FloatArray(halfBin + 1) }
        for (m in 0 until numFilters) {
            val left = bins[m]
            val center = bins[m + 1]
            val right = bins[m + 2]
            // Upward slope
            for (k in left..center) {
                if (left != center) {
                    bank[m][k] = (k - left).toFloat() / (center - left)
                }
            }
            // Downward slope
            for (k in center..right) {
                if (right != center) {
                    bank[m][k] = (right - k).toFloat() / (right - center)
                }
            }
        }
        return bank
    }

    private companion object {
        private const val PI = kotlin.math.PI

        private fun hzToMel(hz: Double): Double =
            2595.0 * kotlin.math.log10(1.0 + hz / 700.0)

        private fun melToHz(mel: Double): Double =
            700.0 * (10.0.pow(mel / 2595.0) - 1.0)
    }
}
