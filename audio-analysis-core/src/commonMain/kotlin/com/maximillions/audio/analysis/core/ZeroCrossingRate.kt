package com.maximillions.audio.analysis.core


class ZeroCrossingRate(
    val frameSize: Int = 1024,
    val hopSize: Int = 256,
) {
    
    fun compute(monoSamples: FloatArray): FloatArray {
        if (monoSamples.size < frameSize) return FloatArray(0)
        val frameCount = ((monoSamples.size - frameSize) / hopSize) + 1

        val zcr = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            var crossings = 0
            for (i in 1 until frameSize) {
                val src = offset + i
                val prev = offset + i - 1
                if (src < monoSamples.size) {
                    if (monoSamples[prev] >= 0f && monoSamples[src] < 0f) crossings++
                    else if (monoSamples[prev] < 0f && monoSamples[src] >= 0f) crossings++
                }
            }
            zcr[f] = crossings.toFloat() / frameSize
        }

        return zcr
    }

    
    fun average(monoSamples: FloatArray): Double {
        val zcr = compute(monoSamples)
        if (zcr.isEmpty()) return 0.0
        return zcr.average()
    }
}
