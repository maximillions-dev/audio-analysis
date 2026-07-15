# Audio Analysis

Kotlin Multiplatform library for audio analysis: BPM detection, spectral
analysis, key detection, MFCC, and Compose Multiplatform visualizations.

Runs on JVM, Android, iOS, macOS, Linux, Windows, and Web. Pure Kotlin
with no platform-specific dependencies in the core modules.

## Modules

| Module | Description |
|--------|-------------|
| `audio-analysis-core` | BPM, FFT, onset detection, energy, spectral features, chroma, key detection, MFCC, beat grid, waveform. |
| `audio-analysis-wav` | WAV decoder for 8/16/24/32-bit PCM. |
| `audio-analysis-compose` | Compose Multiplatform components for waveform, spectrum, BPM, energy, onsets. |

## Quick start

```kotlin
val decoder = WavDecoder()
val audio: AudioBuffer = decoder.decode(wavBytes)

val analyzer = AudioAnalyzer()
val result = analyzer.analyze(audio)

println("BPM: ${result.bpm} (conf: %.0f%%)".format(result.bpmConfidence * 100))
println("Key: ${result.musicalKey}")
println("Beats: ${result.beats.size}")
println("Onsets: ${result.onsets.size}")
```

## Core analysis (`audio-analysis-core`)

| Class | Output |
|-------|--------|
| `AudioAnalyzer` | Facade that runs the full pipeline in one call |
| `FFT` | Real FFT (Cooley-Tukey radix-2), magnitude and power spectrum |
| `SpectralAnalyzer` | Per-frame magnitude spectra, spectral centroid, spectral bandwidth |
| `BPMDetector` | Tempo from onset-envelope autocorrelation with confidence score |
| `OnsetDetector` | Note onsets from spectral flux with adaptive peak picking |
| `EnergyAnalyzer` | RMS energy and peak amplitude envelope |
| `ZeroCrossingRate` | ZCR per frame and global average |
| `ChromaFeatures` | 12-bin chromagram (pitch-class profile) |
| `KeyDetector` | Key detection via Krumhansl-Kessler template correlation |
| `MFCC` | Mel-Frequency Cepstral Coefficients |
| `BeatGrid` | Beat positions from BPM and onset strength |
| `WaveformGenerator` | Downsampled waveform peaks for display |

## WAV decoder (`audio-analysis-wav`)

`WavDecoder` reads 8, 16, 24, and 32-bit PCM files, mono or stereo, at
any sample rate. Pure Kotlin, no JNI or platform bindings.

## Compose visualizations (`audio-analysis-compose`)

| Composable | Description |
|-----------|-------------|
| `WaveformVisualizer` | Line-based waveform |
| `FilledWaveformVisualizer` | Filled centered waveform |
| `SpectrumVisualizer` | Frequency bars with optional log scale |
| `SpectrogramVisualizer` | Colorized spectrogram over time |
| `BeatIndicator` | BPM display with pulsing indicator |
| `BeatTimeline` | Beat ticks with playhead position |
| `EnergyVisualizer` | RMS energy envelope |
| `OnsetVisualizer` | Onset markers as vertical lines |

## Usage examples

### Standalone BPM detection

```kotlin
val detector = BPMDetector()
val result = detector.detect(monoSamples, sampleRate)
println("BPM: ${result.bpm} (confidence: ${result.confidence})")
```

### Chroma and key detection

```kotlin
val chroma = ChromaFeatures()
val chromaVector = chroma.aggregate(monoSamples)

val keyDetector = KeyDetector()
val key = keyDetector.detect(chromaVector)
println("Key: $key")
```

### MFCC for timbre analysis

```kotlin
val mfcc = MFCC(numCoefficients = 13)
val mfccVectors = mfcc.compute(monoSamples)
val meanMfcc = mfcc.aggregate(monoSamples)
```

### Compose UI

```kotlin
WaveformVisualizer(
    waveform = result.waveform,
    color = Color(0xFF6750A4),
    height = 120.dp,
)

SpectrumVisualizer(
    magnitudes = result.spectral.magnitudes.lastOrNull() ?: floatArrayOf(),
    barColor = Color(0xFF4CAF50),
)

BeatIndicator(
    bpm = result.bpm,
    beats = result.beats,
    currentPositionSeconds = playbackPosition,
)
```

## Adding to a project

```kotlin
// settings.gradle.kts
include(":audio-analysis-core")
include(":audio-analysis-wav")
include(":audio-analysis-compose")

// build.gradle.kts
dependencies {
    implementation(project(":audio-analysis-core"))
    implementation(project(":audio-analysis-wav"))
    implementation(project(":audio-analysis-compose"))
}
```

Maven Central publication is planned but not yet set up. For now, use
Gradle project dependencies or publish locally.

## Requirements

- Kotlin 2.0+
- Gradle 8.5+
- JDK 17+
- Compose Multiplatform 1.7+ (for the compose module only)

## Targets

`audio-analysis-core` and `audio-analysis-wav`:
- Android (API 24+)
- JVM (JDK 17+)
- iOS (x64, arm64, simulator)
- macOS (x64, arm64)
- Linux (x64)
- Windows (x64)
- JS (IR, browser + Node.js)
- Wasm (JS)

`audio-analysis-compose`:
- Android, JVM/Desktop, iOS, macOS

## License

GNU General Public License v3.0 or later.

See [LICENSE](LICENSE) for the full text.
