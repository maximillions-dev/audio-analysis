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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun EnergyVisualizer(
    rmsEnergy: FloatArray,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF03DAC6),
    fillColor: Color = Color(0xFF03DAC6).copy(alpha = 0.15f),
    backgroundColor: Color = Color(0xFF1C1B1F),
    height: Dp = 80.dp,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            drawEnergyEnvelope(rmsEnergy, color, fillColor)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEnergyEnvelope(
    energy: FloatArray,
    color: Color,
    fillColor: Color,
) {
    if (energy.isEmpty()) return

    val w = size.width
    val h = size.height
    val maxEnergy = energy.maxOrNull()?.coerceAtLeast(1e-6f) ?: 1f
    val stepX = w / energy.size.toFloat()

    // Fill path
    val fillPath = Path().apply {
        moveTo(0f, h)
        for (i in energy.indices) {
            val x = i * stepX
            val y = h - (energy[i] / maxEnergy) * h
            lineTo(x, y)
        }
        lineTo(w, h)
        close()
    }
    drawPath(fillPath, fillColor)

    // Line path
    val linePath = Path().apply {
        moveTo(0f, h - (energy[0] / maxEnergy) * h)
        for (i in 1 until energy.size) {
            val x = i * stepX
            val y = h - (energy[i] / maxEnergy) * h
            lineTo(x, y)
        }
    }
    drawPath(linePath, color, style = Stroke(width = 2f))
}
