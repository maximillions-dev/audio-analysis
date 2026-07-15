package com.maximillions.audio.analysis.core

import kotlin.math.sqrt


class BPMDetector(
    val minBpm: Double = 60.0,
    val maxBpm: Double = 200.0,
) {
    
    fun detect(monoSamples: FloatArray, sampleRate: Int): BpmResult {
        // 1. Compute onset envelope via spectral flux
        val envelope = onsetEnvelope(monoSamples, sampleRate)
        if (envelope.isEmpty()) return BpmResult(0.0, 0.0)

        // 2. Autocorrelation
        val ac = autocorrelation(envelope)

        // 3. Find valid lag range
        val minLag = ((60.0 * sampleRate / maxBpm) / HOP_SIZE).toInt().coerceAtLeast(1)
        val maxLag = ((60.0 * sampleRate / minBpm) / HOP_SIZE).toInt().coerceAtMost(ac.size - 1)

        if (minLag >= maxLag) return BpmResult(0.0, 0.0)

        // 4. Find peak within range
        var peakLag = minLag
        var peakVal = ac[minLag]
        for (lag in minLag + 1..maxLag) {
            if (ac[lag] > peakVal) {
                peakVal = ac[lag]
                peakLag = lag
            }
        }

        if (peakVal <= 0f) return BpmResult(0.0, 0.0)

        // 5. Quadratic interpolation for finer BPM
        val refinedLag = quadraticInterpolate(ac, peakLag)
        val bpm = 60.0 * sampleRate / (refinedLag * HOP_SIZE)

        // 6. Confidence: ratio of peak to median of autocorrelation
        val median = ac.drop(minLag).take(maxLag - minLag).sorted().let { sorted ->
            if (sorted.isEmpty()) 0f else sorted[sorted.size / 2]
        }
        val confidence = (peakVal / (median + 1e-10f)).coerceIn(0f, 1f).toDouble()

        return BpmResult(bpm.coerceIn(minBpm, maxBpm), confidence)
    }

    
    private fun onsetEnvelope(samples: FloatArray, sampleRate: Int): FloatArray {
        val fft = FFT(FFT_SIZE)
        val window = com.maximillions.audio.analysis.util.WindowFunction.HANN.apply(FFT_SIZE)
        val frameCount = ((samples.size - FFT_SIZE) / HOP_SIZE) + 1
        if (frameCount <= 1) return FloatArray(0)

        var prevMag = FloatArray(FFT_SIZE / 2 + 1)
        val flux = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * HOP_SIZE
            val frame = FloatArray(FFT_SIZE)
            for (i in 0 until FFT_SIZE) {
                val src = offset + i
                frame[i] = if (src < samples.size) samples[src] * window[i] else 0f
            }
            val mag = fft.magnitudeSpectrum(frame)
            // Half-wave rectified spectral flux
            var sum = 0f
            for (i in mag.indices) {
                val diff = mag[i] - prevMag[i]
                if (diff > 0f) sum += diff
            }
            flux[f] = sum
            prevMag = mag
        }

        // Compress and normalize
        val maxFlux = flux.maxOrNull() ?: return FloatArray(0)
        if (maxFlux > 0f) {
            for (i in flux.indices) flux[i] = kotlin.math.ln(1f + flux[i] / maxFlux).toFloat()
        }
        return flux
    }

    private fun autocorrelation(signal: FloatArray): FloatArray {
        val n = signal.size
        val ac = FloatArray(n)
        for (lag in 0 until n) {
            var sum = 0f
            for (i in 0 until n - lag) {
                sum += signal[i] * signal[i + lag]
            }
            ac[lag] = sum / (n - lag)
        }
        return ac
    }

    private fun quadraticInterpolate(ac: FloatArray, peak: Int): Double {
        if (peak <= 0 || peak >= ac.size - 1) return peak.toDouble()
        val y0 = ac[peak - 1].toDouble()
        val y1 = ac[peak].toDouble()
        val y2 = ac[peak + 1].toDouble()
        val denom = y0 - 2.0 * y1 + y2
        if (denom == 0.0) return peak.toDouble()
        return peak + (y0 - y2) / (2.0 * denom)
    }

    data class BpmResult(
        val bpm: Double,
        val confidence: Double,
    )

    companion object {
        private const val FFT_SIZE = 1024
        private const val HOP_SIZE = 256
    }
}
