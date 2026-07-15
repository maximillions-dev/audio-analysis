package com.maximillions.audio.analysis.model

data class SpectralData(
    val magnitudes: Array<FloatArray>,
    val centroids: FloatArray,
    val bandwidth: FloatArray,
    val fftSize: Int,
    val hopSize: Int,
    val sampleRate: Int,
) {
    val frameCount: Int get() = centroids.size

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SpectralData) return false
        return magnitudes.contentDeepEquals(other.magnitudes) &&
                centroids.contentEquals(other.centroids) &&
                bandwidth.contentEquals(other.bandwidth) &&
                fftSize == other.fftSize &&
                hopSize == other.hopSize &&
                sampleRate == other.sampleRate
    }

    override fun hashCode(): Int {
        var result = magnitudes.contentDeepHashCode()
        result = 31 * result + centroids.contentHashCode()
        result = 31 * result + bandwidth.contentHashCode()
        result = 31 * result + fftSize
        result = 31 * result + hopSize
        result = 31 * result + sampleRate
        return result
    }
}
