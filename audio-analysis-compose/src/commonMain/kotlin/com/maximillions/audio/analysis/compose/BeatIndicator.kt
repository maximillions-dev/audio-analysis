package com.maximillions.audio.analysis.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maximillions.audio.analysis.model.Beat


@Composable
fun BeatIndicator(
    bpm: Double,
    beats: List<Beat>,
    currentPositionSeconds: Double = 0.0,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    var isBeat by remember { mutableStateOf(false) }
    val animScale by animateFloatAsState(
        targetValue = if (isBeat) 1.0f else 0.6f,
        animationSpec = tween(durationMillis = 150),
        label = "beatScale",
    )

    // Check if current position is near a beat
    LaunchedEffect(currentPositionSeconds) {
        val nearBeat = beats.any { beat ->
            kotlin.math.abs(beat.positionSeconds - currentPositionSeconds) < 0.05
        }
        isBeat = nearBeat
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "BPM",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "%.1f".format(bpm),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Canvas(
            modifier = Modifier.size(48.dp * animScale),
        ) {
            val radius = size.minDimension / 2f
            drawCircle(
                color = if (isBeat) accentColor else accentColor.copy(alpha = 0.3f),
                radius = radius,
                center = Offset(size.width / 2f, size.height / 2f),
            )
        }
    }
}


@Composable
fun BeatTimeline(
    beats: List<Beat>,
    durationSeconds: Double,
    currentPositionSeconds: Double = 0.0,
    modifier: Modifier = Modifier,
    height: Dp = 32.dp,
    tickColor: Color = Color(0xFF6750A4),
    strongBeatColor: Color = Color(0xFFFFD600),
) {
    if (beats.isEmpty() || durationSeconds <= 0.0) return

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            val w = size.width
            val h = size.height

            for ((index, beat) in beats.withIndex()) {
                val x = (beat.positionSeconds / durationSeconds * w).toFloat()
                val isStrong = index % 4 == 0
                val tickH = if (isStrong) h else h * 0.5f
                drawLine(
                    color = if (isStrong) strongBeatColor else tickColor,
                    start = Offset(x, h - tickH),
                    end = Offset(x, h),
                    strokeWidth = if (isStrong) 3f else 1.5f,
                )
            }

            // Playhead
            val playheadX = (currentPositionSeconds / durationSeconds * w).toFloat()
            drawLine(
                color = Color.White,
                start = Offset(playheadX, 0f),
                end = Offset(playheadX, h),
                strokeWidth = 2f,
            )
        }
    }
}
