package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.util.WindowFunction


class OnsetDetector(
    val fftSize: Int = 1024,
    val hopSize: Int = 256,
    val thresholdMultiplier: Double = 1.5,
) {
    
    fun detect(monoSamples: FloatArray, sampleRate: Int): List<Double> {
        val flux = spectralFlux(monoSamples)
        if (flux.isEmpty()) return emptyList()

        val peaks = peakPick(flux)
        return peaks.map { it.toDouble() * hopSize / sampleRate }
    }

    private fun spectralFlux(samples: FloatArray): FloatArray {
        val fft = FFT(fftSize)
        val window = WindowFunction.HANN.apply(fftSize)
        val frameCount = ((samples.size - fftSize) / hopSize) + 1
        if (frameCount <= 1) return FloatArray(0)

        var prevMag = FloatArray(fftSize / 2 + 1)
        val flux = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            val frame = FloatArray(fftSize)
            for (i in 0 until fftSize) {
                val src = offset + i
                frame[i] = if (src < samples.size) samples[src] * window[i] else 0f
            }
            val mag = fft.magnitudeSpectrum(frame)

            var sum = 0f
            for (i in mag.indices) {
                val diff = mag[i] - prevMag[i]
                if (diff > 0f) sum += diff * diff
            }
            flux[f] = sum
            prevMag = mag
        }
        return flux
    }

    private fun peakPick(flux: FloatArray): List<Int> {
        val peaks = mutableListOf<Int>()
        val halfWindow = 3 // look at ±3 frames

        for (i in halfWindow until flux.size - halfWindow) {
            if (flux[i] <= 0f) continue

            var isPeak = true
            for (j in -halfWindow..halfWindow) {
                if (j == 0) continue
                if (flux[i] <= flux[i + j]) {
                    isPeak = false
                    break
                }
            }
            if (!isPeak) continue

            val local = FloatArray(halfWindow * 2 + 1)
            for (j in -halfWindow..halfWindow) local[j + halfWindow] = flux[i + j]
            local.sort()
            val median = local[halfWindow]
            val threshold = median * thresholdMultiplier.toFloat()

            if (flux[i] >= threshold) {
                peaks.add(i)
            }
        }
        return peaks
    }
}
