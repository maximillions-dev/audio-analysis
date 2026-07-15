package com.maximillions.audio.analysis.core


class FFT(val size: Int) {

    init {
        require(size > 0 && size and (size - 1) == 0) { "FFT size must be a power of two, got $size" }
    }

    private val halfSize = size / 2
    private val cosTable = FloatArray(halfSize) { kotlin.math.cos(-2.0 * PI * it / size).toFloat() }
    private val sinTable = FloatArray(halfSize) { kotlin.math.sin(-2.0 * PI * it / size).toFloat() }

    
    fun realForward(real: FloatArray) {
        require(real.size == size) { "Input size ${real.size} != FFT size $size" }
        val imag = FloatArray(size)
        fft(real, imag)
        // Re-pack: index 0 = DC, index 1..halfSize-1 = real/imag pairs, index halfSize = Nyquist
        val out = FloatArray(size)
        out[0] = real[0] // DC real
        out[halfSize] = real[halfSize] // Nyquist real
        for (i in 1 until halfSize) {
            out[i] = real[i] // real part
            out[size - i] = imag[i] // imag part stored in symmetric position
        }
        real.copyFrom(out)
    }

    
    fun magnitudeSpectrum(real: FloatArray): FloatArray {
        require(real.size == size)
        val imag = FloatArray(size)
        val re = real.copyOf()
        fft(re, imag)
        val mag = FloatArray(halfSize + 1)
        for (i in 0..halfSize) {
            val r = re[i]
            val im = imag[i]
            mag[i] = kotlin.math.sqrt(r * r + im * im).toFloat()
        }
        return mag
    }

    
    fun powerSpectrum(real: FloatArray): FloatArray {
        val mag = magnitudeSpectrum(real)
        for (i in mag.indices) mag[i] = mag[i] * mag[i]
        return mag
    }

    // ---- private ----

    private fun fft(real: FloatArray, imag: FloatArray) {
        // Bit-reversal permutation
        var j = 0
        for (i in 0 until size - 1) {
            if (i < j) {
                real.swap(i, j); imag.swap(i, j)
            }
            var k = halfSize
            while (k <= j) { j -= k; k /= 2 }
            j += k
        }

        // Cooley-Tukey butterfly
        var step = 1
        while (step < size) {
            val halfStep = step
            step *= 2
            var tablePos = 0
            for (i in 0 until halfStep) {
                val cos = cosTable[tablePos]
                val sin = sinTable[tablePos]
                tablePos += size / step

                for (even in i until size step step) {
                    val odd = even + halfStep
                    val re = real[odd] * cos - imag[odd] * sin
                    val im = real[odd] * sin + imag[odd] * cos
                    real[odd] = real[even] - re
                    imag[odd] = imag[even] - im
                    real[even] += re
                    imag[even] += im
                }
            }
        }
    }

    private companion object {
        private const val PI = kotlin.math.PI

        private fun FloatArray.swap(i: Int, j: Int) {
            val t = this[i]; this[i] = this[j]; this[j] = t
        }

        private fun FloatArray.copyFrom(src: FloatArray) {
            for (i in indices) this[i] = src[i]
        }
    }
}
