package com.maximillions.audio.analysis.core


class WaveformGenerator {

    
    fun generate(monoSamples: FloatArray, targetSize: Int): FloatArray {
        if (monoSamples.isEmpty() || targetSize <= 0) return FloatArray(0)

        val waveform = FloatArray(targetSize)
        val samplesPerBucket = (monoSamples.size.toDouble() / targetSize).coerceAtLeast(1.0)

        for (i in 0 until targetSize) {
            val start = (i * samplesPerBucket).toInt()
            val end = ((i + 1) * samplesPerBucket).toInt().coerceAtMost(monoSamples.size)

            var peak = 0f
            for (j in start until end) {
                val abs = kotlin.math.abs(monoSamples[j])
                if (abs > peak) peak = abs
            }

            // Determine sign from the sample with the largest magnitude
            var sign = 1f
            var maxVal = 0f
            for (j in start until end) {
                val abs = kotlin.math.abs(monoSamples[j])
                if (abs > maxVal) {
                    maxVal = abs
                    sign = if (monoSamples[j] >= 0f) 1f else -1f
                }
            }
            waveform[i] = peak * sign
        }

        return waveform
    }
}
