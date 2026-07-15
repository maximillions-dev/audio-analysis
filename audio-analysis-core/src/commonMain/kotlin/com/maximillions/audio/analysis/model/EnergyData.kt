package com.maximillions.audio.analysis.model

data class EnergyData(
    val rms: FloatArray,
    val peak: FloatArray,
    val frameSize: Int,
    val hopSize: Int,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EnergyData) return false
        return rms.contentEquals(other.rms) &&
                peak.contentEquals(other.peak) &&
                frameSize == other.frameSize &&
                hopSize == other.hopSize
    }

    override fun hashCode(): Int {
        var result = rms.contentHashCode()
        result = 31 * result + peak.contentHashCode()
        result = 31 * result + frameSize
        result = 31 * result + hopSize
        return result
    }
}
