package com.maximillions.audio.analysis.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ln


@Composable
fun SpectrumVisualizer(
    magnitudes: FloatArray,
    modifier: Modifier = Modifier,
    barColor: Color = Color(0xFF4CAF50),
    backgroundColor: Color = Color(0xFF1C1B1F),
    height: Dp = 120.dp,
    maxBars: Int = 128,
    logarithmicScale: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawSpectrumBars(magnitudes, barColor, maxBars, logarithmicScale)
        }
    }
}


@Composable
fun SpectrogramVisualizer(
    magnitudeFrames: Array<FloatArray>,
    modifier: Modifier = Modifier,
    lowColor: Color = Color(0xFF1A237E),
    midColor: Color = Color(0xFF4CAF50),
    highColor: Color = Color(0xFFFFD600),
    backgroundColor: Color = Color(0xFF0D0D0D),
    height: Dp = 160.dp,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawSpectrogram(magnitudeFrames, lowColor, midColor, highColor)
        }
    }
}

private fun DrawScope.drawSpectrumBars(
    magnitudes: FloatArray,
    color: Color,
    maxBars: Int,
    logarithmic: Boolean,
) {
    if (magnitudes.isEmpty()) return

    val w = size.width
    val h = size.height

    // Down-sample to maxBars
    val barCount = minOf(magnitudes.size, maxBars)
    val step = magnitudes.size.toFloat() / barCount

    // Find max for normalization
    var maxVal = 0f
    for (i in 0 until barCount) {
        val center = (i * step).toInt().coerceAtMost(magnitudes.size - 1)
        if (magnitudes[center] > maxVal) maxVal = magnitudes[center]
    }
    if (maxVal <= 0f) maxVal = 1f

    val barWidth = (w / barCount) * 0.8f
    val gap = (w / barCount) * 0.2f

    for (i in 0 until barCount) {
        val center = (i * step).toInt().coerceAtMost(magnitudes.size - 1)
        var value = magnitudes[center] / maxVal
        if (logarithmic && value > 0f) {
            value = (ln(1f + value * 9f) / ln(10f)).coerceIn(0f, 1f)
        }
        val barHeight = value * h
        val x = i * (barWidth + gap) + gap / 2f
        drawRect(
            color = color,
            topLeft = Offset(x, h - barHeight),
            size = Size(barWidth, barHeight),
        )
    }
}

private fun DrawScope.drawSpectrogram(
    frames: Array<FloatArray>,
    lowColor: Color,
    midColor: Color,
    highColor: Color,
) {
    if (frames.isEmpty() || frames[0].isEmpty()) return

    val w = size.width
    val h = size.height
    val frameCount = frames.size
    val binCount = frames[0].size
    val tileW = w / frameCount.toFloat()
    val tileH = h / binCount.toFloat()

    // Calculate global max for normalization
    var maxMag = 0f
    for (frame in frames) {
        for (m in frame) {
            if (m > maxMag) maxMag = m
        }
    }
    if (maxMag <= 0f) maxMag = 1f

    for (t in frames.indices) {
        for (freq in frames[t].indices) {
            val normalized = (frames[t][freq] / maxMag).coerceIn(0f, 1f)
            val color = when {
                normalized < 0.33f -> lowColor.let { c ->
                    val t = normalized / 0.33f
                    lerpColor(Color(0xFF0D0D0D), c, t)
                }
                normalized < 0.66f -> {
                    val t = (normalized - 0.33f) / 0.33f
                    lerpColor(lowColor, midColor, t)
                }
                else -> {
                    val t = (normalized - 0.66f) / 0.34f
                    lerpColor(midColor, highColor, t)
                }
            }
            drawRect(
                color = color,
                topLeft = Offset(t * tileW, h - (freq + 1) * tileH),
                size = Size(tileW + 1f, tileH + 1f),
            )
        }
    }
}

private fun lerpColor(from: Color, to: Color, t: Float): Color {
    return Color(
        red = from.red + (to.red - from.red) * t,
        green = from.green + (to.green - from.green) * t,
        blue = from.blue + (to.blue - from.blue) * t,
        alpha = 1f,
    )
}
