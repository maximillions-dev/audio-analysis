package com.maximillions.audio.analysis.model

data class AudioAnalysisResult(
    val bpm: Double,
    val bpmConfidence: Double,
    val beats: List<Beat>,
    val energy: EnergyData,
    val spectral: SpectralData,
    val onsets: List<Double>,
    val averageZeroCrossingRate: Double,
    val chroma: FloatArray,
    val musicalKey: MusicalKey?,
    val mfcc: FloatArray,
    val waveform: FloatArray,
    val durationSeconds: Double,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioAnalysisResult) return false
        return bpm == other.bpm &&
                bpmConfidence == other.bpmConfidence &&
                beats == other.beats &&
                energy == other.energy &&
                spectral == other.spectral &&
                onsets == other.onsets &&
                averageZeroCrossingRate == other.averageZeroCrossingRate &&
                chroma.contentEquals(other.chroma) &&
                musicalKey == other.musicalKey &&
                mfcc.contentEquals(other.mfcc) &&
                waveform.contentEquals(other.waveform) &&
                durationSeconds == other.durationSeconds
    }

    override fun hashCode(): Int {
        var result = bpm.hashCode()
        result = 31 * result + bpmConfidence.hashCode()
        result = 31 * result + beats.hashCode()
        result = 31 * result + energy.hashCode()
        result = 31 * result + spectral.hashCode()
        result = 31 * result + onsets.hashCode()
        result = 31 * result + averageZeroCrossingRate.hashCode()
        result = 31 * result + chroma.contentHashCode()
        result = 31 * result + (musicalKey?.hashCode() ?: 0)
        result = 31 * result + mfcc.contentHashCode()
        result = 31 * result + waveform.contentHashCode()
        result = 31 * result + durationSeconds.hashCode()
        return result
    }
}
