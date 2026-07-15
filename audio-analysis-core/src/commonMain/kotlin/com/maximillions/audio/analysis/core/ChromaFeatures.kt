package com.maximillions.audio.analysis.core

import com.maximillions.audio.analysis.util.WindowFunction


class ChromaFeatures(
    val fftSize: Int = 2048,
    val hopSize: Int = 512,
    val sampleRate: Int = 44100,
    val minFreq: Double = 65.41,  // C2
    val maxFreq: Double = 2093.0, // C7
) {
    private val fft = FFT(fftSize)
    private val halfBin = fftSize / 2
    // Pre-compute bin-to-chroma mapping
    private val binToChroma: IntArray by lazy {
        val map = IntArray(halfBin + 1)
        for (bin in 0..halfBin) {
            val freq = bin.toDouble() * sampleRate / fftSize
            if (freq < minFreq || freq > maxFreq) {
                map[bin] = -1
            } else {
                // MIDI note number, then chroma
                val midi = 69.0 + 12.0 * kotlin.math.log2(freq / 440.0)
                map[bin] = ((midi.toInt() % 12) + 12) % 12
            }
        }
        map
    }

    
    fun compute(monoSamples: FloatArray): Array<FloatArray> {
        val window = WindowFunction.HANN.apply(fftSize)
        val frameCount = ((monoSamples.size - fftSize) / hopSize) + 1
        val chromagram = mutableListOf<FloatArray>()

        for (f in 0 until frameCount) {
            val offset = f * hopSize
            val frame = FloatArray(fftSize)
            for (i in 0 until fftSize) {
                val src = offset + i
                frame[i] = if (src < monoSamples.size) monoSamples[src] * window[i] else 0f
            }

            val mag = fft.magnitudeSpectrum(frame)
            val chroma = FloatArray(12)
            for (bin in 1 until halfBin) {
                val c = binToChroma[bin]
                if (c >= 0) chroma[c] += mag[bin]
            }

            val sum = chroma.sum()
            if (sum > 1e-10f) {
                for (i in chroma.indices) chroma[i] /= sum
            }
            chromagram.add(chroma)
        }

        return chromagram.toTypedArray()
    }

    
    fun aggregate(monoSamples: FloatArray): FloatArray {
        val chromagram = compute(monoSamples)
        if (chromagram.isEmpty()) return FloatArray(12)
        val agg = FloatArray(12)
        for (frame in chromagram) {
            for (i in 0 until 12) agg[i] += frame[i]
        }
        val n = chromagram.size.toFloat()
        for (i in agg.indices) agg[i] /= n
        return agg
    }
}
