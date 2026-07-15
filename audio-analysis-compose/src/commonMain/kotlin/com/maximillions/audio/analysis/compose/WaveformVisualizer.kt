package com.maximillions.audio.analysis.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun WaveformVisualizer(
    waveform: FloatArray,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF6750A4),
    backgroundColor: Color = Color(0xFF1C1B1F),
    height: Dp = 120.dp,
    lineWidth: Float = 2f,
    showCenterLine: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawWaveform(waveform, color, lineWidth, showCenterLine)
        }
    }
}


@Composable
fun FilledWaveformVisualizer(
    waveform: FloatArray,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF6750A4).copy(alpha = 0.4f),
    fillColor: Color = Color(0xFF6750A4).copy(alpha = 0.15f),
    backgroundColor: Color = Color(0xFF1C1B1F),
    height: Dp = 120.dp,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawFilledWaveform(waveform, color, fillColor)
        }
    }
}

private fun DrawScope.drawWaveform(
    waveform: FloatArray,
    color: Color,
    lineWidth: Float,
    showCenterLine: Boolean,
) {
    if (waveform.isEmpty()) return

    val w = size.width
    val h = size.height
    val centerY = h / 2f
    val stepX = w / waveform.size.toFloat()

    if (showCenterLine) {
        drawLine(
            color = color.copy(alpha = 0.2f),
            start = Offset(0f, centerY),
            end = Offset(w, centerY),
            strokeWidth = 1f,
        )
    }

    val path = Path().apply {
        moveTo(0f, centerY - waveform[0] * centerY)
        for (i in 1 until waveform.size) {
            val x = i * stepX
            val y = centerY - waveform[i] * centerY
            lineTo(x, y)
        }
    }

    drawPath(
        path = path,
        color = color,
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = lineWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

private fun DrawScope.drawFilledWaveform(
    waveform: FloatArray,
    lineColor: Color,
    fillColor: Color,
) {
    if (waveform.isEmpty()) return

    val w = size.width
    val h = size.height
    val centerY = h / 2f
    val stepX = w / waveform.size.toFloat()

    val path = Path().apply {
        moveTo(0f, centerY)
        for (i in waveform.indices) {
            val x = i * stepX
            val y = centerY - waveform[i] * centerY
            lineTo(x, y)
        }
        lineTo(w, centerY)
        close()
    }

    // Fill
    drawPath(path = path, color = fillColor)
    // Outline
    drawPath(
        path = path,
        color = lineColor,
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.5f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}
