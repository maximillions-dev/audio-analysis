package com.maximillions.audio.analysis.util

enum class WindowFunction {
    RECTANGULAR, HANN, HAMMING, BLACKMAN, BLACKMAN_HARRIS;

    fun apply(size: Int, buffer: FloatArray? = null): FloatArray {
        val w = buffer ?: FloatArray(size)
        for (n in 0 until size) {
            w[n] = when (this) {
                RECTANGULAR -> 1f
                HANN -> (0.5f - 0.5f * kotlin.math.cos(TWO_PI * n / (size - 1)).toFloat())
                HAMMING -> (0.54f - 0.46f * kotlin.math.cos(TWO_PI * n / (size - 1)).toFloat())
                BLACKMAN -> {
                    val a0 = 0.42f; val a1 = 0.5f; val a2 = 0.08f
                    (a0 - a1 * kotlin.math.cos(TWO_PI * n / (size - 1)).toFloat()
                        + a2 * kotlin.math.cos(2.0 * TWO_PI * n / (size - 1)).toFloat())
                }
                BLACKMAN_HARRIS -> {
                    val a0 = 0.35875f; val a1 = 0.48829f; val a2 = 0.14128f; val a3 = 0.01168f
                    (a0 - a1 * kotlin.math.cos(TWO_PI * n / (size - 1)).toFloat()
                        + a2 * kotlin.math.cos(2.0 * TWO_PI * n / (size - 1)).toFloat()
                        - a3 * kotlin.math.cos(3.0 * TWO_PI * n / (size - 1)).toFloat())
                }
            }
        }
        if (buffer != null) {
            for (n in 0 until size) buffer[n] = w[n]
        }
        return w
    }

    companion object {
        private const val TWO_PI = 2.0 * kotlin.math.PI
    }
}
