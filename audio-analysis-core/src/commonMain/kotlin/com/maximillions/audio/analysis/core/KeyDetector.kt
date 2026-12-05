package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.Mode
import com.maximillions.audio.analysis.model.MusicalKey


class KeyDetector {

    
    fun detect(chroma: FloatArray): MusicalKey? {
        if (chroma.size != 12) return null

        var bestKey: MusicalKey? = null
        var bestCorrelation = -1.0

        for (tonic in MusicalKey.PitchClass.entries) {
            val majorCorr = correlate(chroma, MusicalKey.majorProfile, tonic.ordinal)
            if (majorCorr > bestCorrelation) {
                bestCorrelation = majorCorr
                bestKey = MusicalKey(tonic, Mode.MAJOR)
            }
            val minorCorr = correlate(chroma, MusicalKey.minorProfile, tonic.ordinal)
            if (minorCorr > bestCorrelation) {
                bestCorrelation = minorCorr
                bestKey = MusicalKey(tonic, Mode.MINOR)
            }
        }

        // Require a minimum correlation to make a guess
        return if (bestCorrelation > 0.3) bestKey else null
    }

    
    private fun correlate(chroma: FloatArray, profile: FloatArray, tonic: Int): Double {
        val rotated = FloatArray(12)
        for (i in 0 until 12) rotated[i] = profile[(i - tonic + 12) % 12]

        val cMean = chroma.average()
        val pMean = rotated.average()
        var num = 0.0
        var denC = 0.0
        var denP = 0.0
        for (i in 0 until 12) {
            val cd = chroma[i] - cMean
            val pd = rotated[i] - pMean
            num += cd * pd
            denC += cd * cd
            denP += pd * pd
        }
        val denom = kotlin.math.sqrt(denC * denP)
        return if (denom > 0.0) num / denom else 0.0
    }
}
