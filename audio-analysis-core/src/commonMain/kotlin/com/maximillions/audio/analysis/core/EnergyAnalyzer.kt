package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.EnergyData


class EnergyAnalyzer(
    val frameSize: Int = 1024,
    val hopSize: Int = 256,
) {
    
    fun analyze(monoSamples: FloatArray): EnergyData {
        if (monoSamples.size < frameSize) {
            return EnergyData(FloatArray(0), FloatArray(0), frameSize, hopSize)
        }
        val frameCount = ((monoSamples.size - frameSize) / hopSize) + 1
        val rms = FloatArray(frameCount)
        val peak = FloatArray(frameCount)

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            var sumSq = 0f
            var peakVal = 0f
            for (i in 0 until frameSize) {
                val src = offset + i
                if (src < monoSamples.size) {
                    val s = monoSamples[src]
                    sumSq += s * s
                    val abs = kotlin.math.abs(s)
                    if (abs > peakVal) peakVal = abs
                }
            }
            rms[f] = kotlin.math.sqrt((sumSq / frameSize).toDouble()).toFloat()
            peak[f] = peakVal
        }

        return EnergyData(rms, peak, frameSize, hopSize)
    }
}
