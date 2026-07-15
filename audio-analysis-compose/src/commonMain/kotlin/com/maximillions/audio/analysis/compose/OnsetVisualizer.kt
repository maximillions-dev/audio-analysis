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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun OnsetVisualizer(
    onsets: List<Double>,
    durationSeconds: Double,
    modifier: Modifier = Modifier,
    markerColor: Color = Color(0xFFFF5722),
    backgroundColor: Color = Color(0xFF1C1B1F),
    height: Dp = 40.dp,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            if (durationSeconds <= 0.0) return@Canvas
            val w = size.width
            val h = size.height

            for (onset in onsets) {
                val x = (onset / durationSeconds * w).toFloat()
                drawLine(
                    color = markerColor,
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.5f,
                )
            }
        }
    }
}
