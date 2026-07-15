package com.maximillions.audio.analysis.wav

import com.maximillions.audio.analysis.model.AudioBuffer


class WavDecoder {

    
    fun decode(wavBytes: ByteArray): AudioBuffer {
        var offset = 0

        // RIFF header
        require(wavBytes.size >= 44) { "WAV file too small: ${wavBytes.size} bytes" }
        require(wavBytes[0].toInt() == 0x52 && wavBytes[1].toInt() == 0x49 && // "RIFF"
                wavBytes[2].toInt() == 0x46 && wavBytes[3].toInt() == 0x46) {
            "Not a RIFF file"
        }

        // Skip file size (bytes 4-7)
        // WAV identifier
        require(wavBytes[8].toInt() == 0x57 && wavBytes[9].toInt() == 0x41 && // "WAVE"
                wavBytes[10].toInt() == 0x56 && wavBytes[11].toInt() == 0x45) {
            "Not a WAVE file"
        }
        offset = 12

        // Find fmt chunk
        var channels = 0
        var sampleRate = 0
        var bitsPerSample = 0
        var dataOffset = 0
        var dataSize = 0

        while (offset < wavBytes.size - 8) {
            val b0 = wavBytes[offset].toInt() and 0xFF
            val b1 = wavBytes[offset + 1].toInt() and 0xFF
            val b2 = wavBytes[offset + 2].toInt() and 0xFF
            val b3 = wavBytes[offset + 3].toInt() and 0xFF
            val chunkId = buildString {
                append(b0.toChar()); append(b1.toChar()); append(b2.toChar()); append(b3.toChar())
            }
            val chunkSize = readLeInt32(wavBytes, offset + 4)
            offset += 8

            when (chunkId) {
                "fmt " -> {
                    require(chunkSize >= 16) { "fmt chunk too small" }
                    val audioFormat = readLeUint16(wavBytes, offset)
                    require(audioFormat == 1) { "Unsupported audio format: $audioFormat (only PCM supported)" }
                    channels = readLeUint16(wavBytes, offset + 2)
                    sampleRate = readLeInt32(wavBytes, offset + 4)
                    // Skip byte rate (offset + 8) and block align (offset + 12)
                    bitsPerSample = readLeUint16(wavBytes, offset + 14)
                    offset += chunkSize
                }
                "data" -> {
                    dataOffset = offset
                    dataSize = chunkSize
                    offset += chunkSize
                }
                else -> {
                    offset += chunkSize // skip unknown chunks
                }
            }
        }

        require(channels > 0 && sampleRate > 0 && bitsPerSample > 0) {
            "Incomplete WAV header"
        }
        require(dataSize > 0) { "No data chunk found" }

        // Number of samples (all channels included)
        val bytesPerSample = bitsPerSample / 8
        val totalSamples = dataSize / bytesPerSample
        val floatSamples = FloatArray(totalSamples)

        when (bitsPerSample) {
            8 -> {
                // Unsigned 8-bit
                for (i in 0 until totalSamples) {
                    val b = wavBytes[dataOffset + i].toInt() and 0xFF
                    floatSamples[i] = (b - 128) / 128f
                }
            }
            16 -> {
                // Signed 16-bit little-endian
                for (i in 0 until totalSamples) {
                    val lo = wavBytes[dataOffset + i * 2].toInt() and 0xFF
                    val hi = wavBytes[dataOffset + i * 2 + 1].toInt() and 0xFF
                    val sample = (hi shl 8) or lo
                    floatSamples[i] = sample.toShort().toFloat() / 32768f
                }
            }
            24 -> {
                // Signed 24-bit little-endian (stored in 3 bytes).
                // Place in upper 24 bits of 32-bit int for correct sign extension.
                for (i in 0 until totalSamples) {
                    val b0 = wavBytes[dataOffset + i * 3].toInt() and 0xFF
                    val b1 = wavBytes[dataOffset + i * 3 + 1].toInt() and 0xFF
                    val b2 = wavBytes[dataOffset + i * 3 + 2].toInt() and 0xFF
                    val sample = (b2 shl 24) or (b1 shl 16) or (b0 shl 8)
                    floatSamples[i] = sample / 2147483648f // 2^31
                }
            }
            32 -> {
                // Signed 32-bit little-endian
                for (i in 0 until totalSamples) {
                    val b0 = wavBytes[dataOffset + i * 4].toInt() and 0xFF
                    val b1 = wavBytes[dataOffset + i * 4 + 1].toInt() and 0xFF
                    val b2 = wavBytes[dataOffset + i * 4 + 2].toInt() and 0xFF
                    val b3 = wavBytes[dataOffset + i * 4 + 3].toInt() and 0xFF
                    val sample = (b3 shl 24) or (b2 shl 16) or (b1 shl 8) or b0
                    floatSamples[i] = sample / 2147483648f // 2^31
                }
            }
            else -> throw IllegalArgumentException(
                "Unsupported bits per sample: $bitsPerSample"
            )
        }

        return AudioBuffer(floatSamples, sampleRate, channels)
    }

    private fun readLeUint16(data: ByteArray, offset: Int): Int {
        val lo = data[offset].toInt() and 0xFF
        val hi = data[offset + 1].toInt() and 0xFF
        return (hi shl 8) or lo
    }

    private fun readLeInt32(data: ByteArray, offset: Int): Int {
        val b0 = data[offset].toInt() and 0xFF
        val b1 = data[offset + 1].toInt() and 0xFF
        val b2 = data[offset + 2].toInt() and 0xFF
        val b3 = data[offset + 3].toInt() and 0xFF
        return (b3 shl 24) or (b2 shl 16) or (b1 shl 8) or b0
    }
}
