package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.SpectralData
import com.maximillions.audio.analysis.util.WindowFunction


class SpectralAnalyzer(
    val fftSize: Int = 2048,
    val hopSize: Int = 512,
    val sampleRate: Int = 44100,
    val window: WindowFunction = WindowFunction.HANN,
) {
    private val fft = FFT(fftSize)
    private val halfBin = fftSize / 2
    private val windowWeights = window.apply(fftSize)
    private val windowCorrection: Float = run {
        var sumSq = 0f
        for (w in windowWeights) sumSq += w * w
        fftSize.toFloat() / sumSq
    }

    
    fun analyze(monoSamples: FloatArray): SpectralData {
        if (monoSamples.size < fftSize) {
            return SpectralData(
                magnitudes = emptyArray(),
                centroids = FloatArray(0),
                bandwidth = FloatArray(0),
                fftSize = fftSize,
                hopSize = hopSize,
                sampleRate = sampleRate,
            )
        }
        val frameCount = ((monoSamples.size - fftSize) / hopSize) + 1
        val mags = mutableListOf<FloatArray>()
        val cents = FloatArray(frameCount)
        val bws = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            val frame = FloatArray(fftSize)
            // Copy and apply window
            for (i in 0 until fftSize) {
                val src = offset + i
                frame[i] = if (src < monoSamples.size) monoSamples[src] * windowWeights[i] else 0f
            }

            val mag = fft.magnitudeSpectrum(frame)
            // Normalize magnitude
            for (i in mag.indices) mag[i] *= windowCorrection / fftSize

            // Spectral centroid
            var weightedSum = 0f
            var totalMag = 0f
            val freqPerBin = sampleRate.toFloat() / fftSize
            for (i in 0..halfBin) {
                weightedSum += mag[i] * i * freqPerBin
                totalMag += mag[i]
            }
            cents[f] = if (totalMag > 1e-10f) weightedSum / totalMag else 0f

            // Spectral bandwidth
            var bwSum = 0f
            for (i in 0..halfBin) {
                val diff = i * freqPerBin - cents[f]
                bwSum += mag[i] * diff * diff
            }
            bws[f] = if (totalMag > 1e-10f) kotlin.math.sqrt(bwSum / totalMag).toFloat() else 0f

            mags.add(mag)
        }

        return SpectralData(
            magnitudes = mags.toTypedArray(),
            centroids = cents,
            bandwidth = bws,
            fftSize = fftSize,
            hopSize = hopSize,
            sampleRate = sampleRate,
        )
    }
}
