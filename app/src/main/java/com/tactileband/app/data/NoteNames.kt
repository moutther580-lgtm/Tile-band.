package com.tactileband.app.data

import kotlin.math.pow

/** Pitch helpers. Middle C is C4 (MIDI 60) everywhere in TactileBand. */
object NoteNames {
    /** File-name spelling: `s` = sharp, e.g. `Cs4` (docs/05 Section 4.1). */
    private val FILE_NAMES = arrayOf("C", "Cs", "D", "Ds", "E", "F", "Fs", "G", "Gs", "A", "As", "B")
    private val DISPLAY_NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val SPOKEN_NAMES = arrayOf(
        "C", "C sharp", "D", "D sharp", "E", "F",
        "F sharp", "G", "G sharp", "A", "A sharp", "B",
    )

    const val MIN_ROOT_MIDI = 48 // Sa lowest: C3
    const val MAX_ROOT_MIDI = 72 // Sa highest: C5
    const val DEFAULT_ROOT_MIDI = 60 // Sa = middle C, C4

    fun fileNamePart(midi: Int): String = FILE_NAMES[Math.floorMod(midi, 12)] + octaveOf(midi)
    fun displayName(midi: Int): String = DISPLAY_NAMES[Math.floorMod(midi, 12)] + octaveOf(midi)
    fun spokenName(midi: Int): String = SPOKEN_NAMES[Math.floorMod(midi, 12)] + octaveOf(midi)
    fun pitchClassName(midi: Int): String = DISPLAY_NAMES[Math.floorMod(midi, 12)]
    fun spokenPitchClass(midi: Int): String = SPOKEN_NAMES[Math.floorMod(midi, 12)]
    fun octaveOf(midi: Int): Int = Math.floorDiv(midi, 12) - 1

    fun clampRoot(midi: Int): Int = midi.coerceIn(MIN_ROOT_MIDI, MAX_ROOT_MIDI)

    /** Playback rate that shifts a sample by [semitones] (may be fractional). */
    fun rateForSemitones(semitones: Double): Float = 2.0.pow(semitones / 12.0).toFloat()
}
