package com.maximillions.audio.analysis.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.maximillions.audio.analysis.compose.BeatIndicator
import com.maximillions.audio.analysis.compose.BeatTimeline
import com.maximillions.audio.analysis.compose.EnergyVisualizer
import com.maximillions.audio.analysis.compose.FilledWaveformVisualizer
import com.maximillions.audio.analysis.compose.OnsetVisualizer
import com.maximillions.audio.analysis.compose.SpectrumVisualizer
import com.maximillions.audio.analysis.compose.WaveformVisualizer
import com.maximillions.audio.analysis.core.AudioAnalyzer
import com.maximillions.audio.analysis.core.ChromaFeatures
import com.maximillions.audio.analysis.core.KeyDetector
import com.maximillions.audio.analysis.core.MFCC
import com.maximillions.audio.analysis.model.AudioAnalysisResult
import com.maximillions.audio.analysis.model.AudioBuffer
import kotlin.math.PI
import kotlin.math.sin

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Audio Analysis Demo",
        state = rememberWindowState(width = 800.dp, height = 1100.dp),
    ) {
        DemoApp()
    }
}

@Composable
fun DemoApp() {
    var result by remember { mutableStateOf<AudioAnalysisResult?>(null) }

    LaunchedEffect(Unit) {
        result = analyzeSyntheticAudio()
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            surface = Color(0xFF1C1B1F),
            onSurface = Color(0xFFE6E1E5),
            onSurfaceVariant = Color(0xFFCAC4D0),
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            val scroll = rememberScrollState()
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Audio Analysis Demo",
                    style = MaterialTheme.typography.headlineSmall,
                )

                result?.let { r ->
                    // BPM + Beat card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF2B2930),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                BeatIndicator(
                                    bpm = r.bpm,
                                    beats = r.beats,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = buildString {
                                        append("Duration: ${"%.1f".format(r.durationSeconds)}s\n")
                                        append("Confidence: ${"%.0f".format(r.bpmConfidence * 100)}%\n")
                                        append("Key: ${r.musicalKey ?: "N/A"}\n")
                                        append("ZCR: ${"%.3f".format(r.averageZeroCrossingRate)}")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            BeatTimeline(
                                beats = r.beats,
                                durationSeconds = r.durationSeconds,
                            )
                        }
                    }

                    // Waveform
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Waveform",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            WaveformVisualizer(
                                waveform = r.waveform,
                                color = Color(0xFF6750A4),
                                height = 100.dp,
                            )
                        }
                    }

                    FilledWaveformVisualizer(
                        waveform = r.waveform,
                        color = Color(0xFF6750A4),
                        height = 80.dp,
                    )

                    // Spectrum (last frame)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Frequency Spectrum",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            SpectrumVisualizer(
                                magnitudes = r.spectral.magnitudes.lastOrNull() ?: floatArrayOf(),
                                barColor = Color(0xFF4CAF50),
                                height = 100.dp,
                            )
                        }
                    }

                    // Energy
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Energy Envelope (RMS)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            EnergyVisualizer(
                                rmsEnergy = r.energy.rms,
                                height = 80.dp,
                            )
                        }
                    }

                    // Onsets
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Onsets (${r.onsets.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            OnsetVisualizer(
                                onsets = r.onsets,
                                durationSeconds = r.durationSeconds,
                                height = 32.dp,
                            )
                        }
                    }

                    // Analysis stats
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Analysis Details",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = buildString {
                                    appendLine("BPM: ${"%.1f".format(r.bpm)}")
                                    appendLine("Beats: ${r.beats.size}")
                                    appendLine("Onsets: ${r.onsets.size}")
                                    appendLine("Frames (spectral): ${r.spectral.frameCount}")
                                    appendLine("Frames (energy): ${r.energy.rms.size}")
                                    appendLine("Avg centroid: ${"%.1f".format(r.spectral.centroids.average())} Hz")
                                    appendLine("Avg bandwidth: ${"%.1f".format(r.spectral.bandwidth.average())} Hz")
                                    appendLine("Chroma bins: ${r.chroma.joinToString { "%.2f".format(it) }}")
                                    appendLine("MFCC coeffs: ${r.mfcc.joinToString { "%.2f".format(it) }}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } ?: Text(
                    "Analyzing...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}


private fun analyzeSyntheticAudio(): AudioAnalysisResult {
    val sampleRate = 44100
    val duration = 4.0
    val totalSamples = (sampleRate * duration).toInt()
    val samples = FloatArray(totalSamples)

    for (i in samples.indices) {
        val t = i.toDouble() / sampleRate
        // Bass drum on every beat at 120 BPM
        val beatInterval = 60.0 / 120.0
        val beatPhase = (t % beatInterval) / beatInterval

        // Kick drum: decaying sine at 60 Hz on each beat
        val kick = if (beatPhase < 0.1) {
            val env = 1.0 - beatPhase / 0.1
            sin(2.0 * PI * 60.0 * t) * env * 0.6
        } else 0.0

        // Hi-hat: filtered noise bursts on off-beats (eighth notes)
        val offBeatPhase = ((t + beatInterval / 2) % beatInterval) / beatInterval
        val hihat = if (offBeatPhase < 0.05) {
            (Math.random() * 2.0 - 1.0) * (1.0 - offBeatPhase / 0.05) * 0.3
        } else 0.0

        // Bass line: simple arpeggio
        val bassFreq = listOf(110.0, 130.81, 146.83, 130.81)[(t / beatInterval).toInt() % 4]
        val bass = sin(2.0 * PI * bassFreq * t) * 0.2

        // Pad: sustained major chord
        val chordFreqs = listOf(261.63, 329.63, 392.0) // C4, E4, G4
        val pad = chordFreqs.sumOf { freq ->
            sin(2.0 * PI * freq * t) * 0.08
        }.toFloat()

        samples[i] = (kick + hihat + bass + pad).toFloat()
    }

    val buffer = AudioBuffer(samples, sampleRate, 1)
    val analyzer = AudioAnalyzer()
    return analyzer.analyze(buffer)
}
