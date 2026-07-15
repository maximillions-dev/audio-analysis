package com.maximillions.audio.analysis.model


data class AudioBuffer(
    val samples: FloatArray,
    val sampleRate: Int,
    val channels: Int,
) {
    val durationSeconds: Double get() = totalSamples.toDouble() / sampleRate
    val totalSamples: Int get() = samples.size

    
    fun channel(channelIndex: Int): FloatArray {
        val frameCount = totalSamples / channels
        val out = FloatArray(frameCount)
        var src = channelIndex
        for (i in out.indices) {
            out[i] = samples[src]
            src += channels
        }
        return out
    }

    
    fun mixToMono(): FloatArray {
        val frameCount = totalSamples / channels
        val mono = FloatArray(frameCount)
        for (f in 0 until frameCount) {
            var sum = 0f
            for (c in 0 until channels) {
                sum += samples[f * channels + c]
            }
            mono[f] = sum / channels
        }
        return mono
    }

    
    fun window(offset: Int, size: Int): FloatArray {
        val mono = mixToMono()
        val end = minOf(offset + size, mono.size)
        return mono.copyOfRange(offset, end)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioBuffer) return false
        return samples.contentEquals(other.samples) &&
                sampleRate == other.sampleRate &&
                channels == other.channels
    }

    override fun hashCode(): Int {
        var result = samples.contentHashCode()
        result = 31 * result + sampleRate
        result = 31 * result + channels
        return result
    }
}
