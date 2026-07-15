package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.Beat


class BeatGrid(
    val hopSize: Int = 256,
    val sampleRate: Int = 44100,
) {
    
    fun track(monoSamples: FloatArray, bpm: Double): List<Beat> {
        if (bpm <= 0.0) return emptyList()

        // Onset strength envelope
        val detector = OnsetDetector(hopSize = hopSize)
        val flux = onsetEnvelope(monoSamples)
        if (flux.isEmpty()) return emptyList()

        val beatInterval = (60.0 * sampleRate / (bpm * hopSize))
        if (beatInterval <= 0.0) return emptyList()

        // Simple beat tracking: pick peaks near expected positions
        val beats = mutableListOf<Beat>()
        var position = 0.0 // in frames
        val halfInterval = beatInterval / 2.0

        while (position.toInt() < flux.size) {
            val center = position.toInt()
            val start = (center - halfInterval.toInt()).coerceAtLeast(0)
            val end = (center + halfInterval.toInt() + 1).coerceAtMost(flux.size)

            // Find the highest peak in the search window
            var bestIdx = center
            var bestVal = flux[center]
            for (i in start until end) {
                if (flux[i] > bestVal) {
                    bestVal = flux[i]
                    bestIdx = i
                }
            }

            val seconds = bestIdx.toDouble() * hopSize / sampleRate
            beats.add(Beat(seconds, bestVal.coerceIn(0f, 1f)))

            position += beatInterval
        }

        return beats
    }

    private fun onsetEnvelope(samples: FloatArray): FloatArray {
        val fft = FFT(1024)
        val window = com.maximillions.audio.analysis.util.WindowFunction.HANN.apply(1024)
        val frameCount = ((samples.size - 1024) / hopSize) + 1
        if (frameCount <= 1) return FloatArray(0)

        var prevMag = FloatArray(1024 / 2 + 1)
        val flux = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            val frame = FloatArray(1024)
            for (i in 0 until 1024) {
                val src = offset + i
                frame[i] = if (src < samples.size) samples[src] * window[i] else 0f
            }
            val mag = fft.magnitudeSpectrum(frame)
            var sum = 0f
            for (i in mag.indices) {
                val diff = mag[i] - prevMag[i]
                if (diff > 0f) sum += diff
            }
            flux[f] = sum
            prevMag = mag
        }

        val max = flux.maxOrNull() ?: return FloatArray(0)
        if (max > 0f) for (i in flux.indices) flux[i] /= max
        return flux
    }
}
