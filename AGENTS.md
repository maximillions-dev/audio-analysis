# Audio Analysis Library — Developer Notes

## Project Structure

```
audio-analysis/
├── gradle/libs.versions.toml       # Version catalog
├── build.gradle.kts                # Root build
├── settings.gradle.kts             # Module includes
├── audio-analysis-core/            # Pure KMP: all algorithms
├── audio-analysis-wav/             # Pure KMP: WAV decoder
├── audio-analysis-compose/         # KMP + Compose Multiplatform: visualizations
```

## Key Design Decisions

1. **All algorithms are pure Kotlin/common** — no platform expects, no JNI. The FFT, autocorrelation, Mel filter bank, DCT, etc. are hand-written.
2. **`FloatArray` everywhere** — avoids boxing overhead. Analysis works on normalized samples in [-1, 1].
3. **`AudioAnalyzer` facade** — one class to run the full suite. Individual analyzers remain usable standalone.
4. **WAV decoder handles all PCM formats** (8/16/24/32-bit) in ~200 lines of pure Kotlin.
5. **Compose components accept raw data** (not the full result object) — they can be used with any data source.

## Code Style

- Minimal comments — code expresses intent.
- No external dependencies beyond Kotlin stdlib + coroutines + Compose.
- Factory/companion `by lazy` for pre-computed tables (FFT twiddles, Mel filters).
- Windowing functions in a separate `util` package.

## Commit Convention

- `feat:` new analysis feature or visualization
- `fix:` bug fix
- `docs:` README / AGENTS.md changes
- `chore:` build, config, CI

## Targets

`audio-analysis-core` and `audio-analysis-wav` target all KMP backends including Wasm.
`audio-analysis-compose` targets Desktop, Android, and iOS (Compose MP targets).
