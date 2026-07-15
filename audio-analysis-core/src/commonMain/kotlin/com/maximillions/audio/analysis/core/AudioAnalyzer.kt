package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.model.AudioAnalysisResult
import com.maximillions.audio.analysis.model.AudioBuffer

class AudioAnalyzer(
    val fftSize: Int = 2048,
    val hopSize: Int = 512,
    val minBpm: Double = 60.0,
    val maxBpm: Double = 200.0,
    val waveformTargetPoints: Int = 1000,
) {
    private val spectralAnalyzer = SpectralAnalyzer(fftSize, hopSize)
    private val bpmDetector = BPMDetector(minBpm, maxBpm)
    private val onsetDetector = OnsetDetector(fftSize, hopSize)
    private val energyAnalyzer = EnergyAnalyzer(fftSize, hopSize)
    private val zeroCrossingRate = ZeroCrossingRate(fftSize, hopSize)
    private val chromaFeatures = ChromaFeatures(fftSize, hopSize)
    private val keyDetector = KeyDetector()
    private val mfcc = MFCC(fftSize, hopSize)
    private val beatGrid = BeatGrid(hopSize)
    private val waveformGenerator = WaveformGenerator()

    fun analyze(buffer: AudioBuffer): AudioAnalysisResult {
        val mono = buffer.mixToMono()
        val duration = buffer.durationSeconds

        val bpmResult = bpmDetector.detect(mono, buffer.sampleRate)
        val beats = beatGrid.track(mono, bpmResult.bpm)
        val energy = energyAnalyzer.analyze(mono)
        val spectral = spectralAnalyzer.analyze(mono)
        val onsets = onsetDetector.detect(mono, buffer.sampleRate)
        val zcr = zeroCrossingRate.average(mono)
        val chroma = chromaFeatures.aggregate(mono)
        val key = keyDetector.detect(chroma)
        val mfccResult = mfcc.aggregate(mono)
        val waveform = waveformGenerator.generate(mono, waveformTargetPoints)

        return AudioAnalysisResult(
            bpm = bpmResult.bpm,
            bpmConfidence = bpmResult.confidence,
            beats = beats,
            energy = energy,
            spectral = spectral,
            onsets = onsets,
            averageZeroCrossingRate = zcr,
            chroma = chroma,
            musicalKey = key,
            mfcc = mfccResult,
            waveform = waveform,
            durationSeconds = duration,
        )
    }

    fun analyze(
        monoSamples: FloatArray,
        sampleRate: Int,
    ): AudioAnalysisResult = analyze(
        AudioBuffer(monoSamples, sampleRate, 1)
    )
}
