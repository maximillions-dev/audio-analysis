package com.maximillions.audio.analysis.model


enum class Mode { MAJOR, MINOR }

data class MusicalKey(
    val tonic: PitchClass,
    val mode: Mode,
) {
    enum class PitchClass(val displayName: String) {
        C("C"), C_SHARP("C#"), D("D"), D_SHARP("D#"),
        E("E"), F("F"), F_SHARP("F#"), G("G"),
        G_SHARP("G#"), A("A"), A_SHARP("A#"), B("B");

        companion object {
            fun fromSemitone(semitone: Int): PitchClass =
                entries[((semitone % 12) + 12) % 12]
        }
    }

    companion object {
        
        val majorProfile = floatArrayOf(
            6.35f, 2.23f, 3.48f, 2.33f, 4.38f, 4.09f,
            2.52f, 5.19f, 2.39f, 3.66f, 2.29f, 2.88f,
        )
        val minorProfile = floatArrayOf(
            6.33f, 2.68f, 3.52f, 5.38f, 2.60f, 3.53f,
            2.54f, 4.75f, 3.98f, 2.69f, 3.34f, 3.17f,
        )
    }

    override fun toString(): String = "${tonic.displayName} $mode"
}
