package com.tactileband.app.data

import android.view.KeyEvent

/**
 * Data-driven instrument definitions (docs/04 Sections 5 and 13).
 *
 * One definition drives playing, touch-pad labels, Keyboard Check,
 * the Key Guide and tests, so those surfaces can never drift apart.
 * Instruments 5-9 are added as one more definition plus samples;
 * numbers are never reordered, renumbered or reused.
 *
 * Keys are Android [KeyEvent.keyCode] values for the physical QWERTY
 * position, never typed characters (docs/04 Section 3.1).
 */

enum class InstrumentCategory {
    MELODIC_SUSTAINED,  // harmonium: holds while key held, Space = bellows sustain
    MELODIC_PERCUSSIVE, // piano: strikes, fades on release, Space = sustain pedal
    PERCUSSION,         // tabla: one-shot bols, Space = bayan bend
    CHORD_STRUM,        // guitar: chord keys arm, strum keys play, Space = let-ring
}

enum class ChordQuality(val spokenSuffix: String, val thirdSemitones: Int) {
    MAJOR("major", 4),
    MINOR("minor", 3),
    DIMINISHED("diminished", 3),
}

/**
 * One playable physical key.
 *
 * Exactly one of [semitoneOffset] (melodic note relative to Sa),
 * [sampleFile] (tabla bol), [chordDegree] (guitar chord arm) or
 * [strum] (guitar strum) is set.
 */
data class PlayableKey(
    val keyCode: Int,
    /** Short physical key name for labels, e.g. "A", ";", ",". */
    val keyLabel: String,
    /** Stable id inside the instrument, e.g. "sa", "ge", "chord_I", "strum_down". */
    val id: String,
    /** Display label, e.g. "Sa", "Ge", "I", "Downstroke". */
    val label: String,
    /** Spoken label for Keyboard Check / touch, e.g. "Upper Sa", "Ge, also called Ghe". */
    val spokenLabel: String,
    /** Melodic: semitones from Sa (root). Slash key = 0, same pitch as A. */
    val semitoneOffset: Int? = null,
    /** Percussion: default sample file inside the instrument folder. */
    val sampleFile: String? = null,
    /** Percussion: optional alternate takes of the same stroke for round-robin realism. */
    val alternateSampleFiles: List<String> = emptyList(),
    /** Percussion: true for bayan strokes the Space bend affects (Ge). */
    val bendable: Boolean = false,
    /** Guitar chord arm: degree label, e.g. "I", "vi", "bVII", "vii°". */
    val chordDegree: String? = null,
    /** Guitar chord arm: chord root semitones from Sa (bVII = -2, i.e. 10 mod 12). */
    val chordRootOffset: Int? = null,
    val chordQuality: ChordQuality? = null,
    /** Guitar strum: "down", "up", "arpeggio" or "muted". */
    val strum: String? = null,
) {
    val isMelodic: Boolean get() = semitoneOffset != null
    val isBol: Boolean get() = sampleFile != null
    val isChordArm: Boolean get() = chordDegree != null
    val isStrum: Boolean get() = strum != null
    /** All distinct sample files for this bol (primary first, then alternates). */
    val allBolSamples: List<String>
        get() = listOfNotNull(sampleFile).plus(alternateSampleFiles).distinct()
}

data class InstrumentDefinition(
    /** Permanent number 1-9. 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar. */
    val number: Int,
    /** Stable id, never reused: "harmonium", "tabla", "piano", "guitar". */
    val id: String,
    val name: String,
    /** Folder under assets/sounds/, e.g. "harmonium". */
    val folder: String,
    val category: InstrumentCategory,
    val description: String,
    /** Right-handed (or only) key map, in touch-pad reading order. */
    val keys: List<PlayableKey>,
    /** Left-handed mirror map (tabla only); null means same as [keys]. */
    val leftHandedKeys: List<PlayableKey>? = null,
    /** What holding Space does, e.g. "Sustain pedal". Space alone never sounds. */
    val spaceLabel: String,
    /** Alt+H help, generated from this definition's map; ends with exit method. */
    val helpText: String,
    /** Alt+T answer when the instrument has no tempo (tabla answers live). */
    val tempoAnswer: String,
    /** Latch Mode applies (melodic notes and guitar ringing; never tabla bols). */
    val latchable: Boolean,
    /** Every sample file to preload from assets/sounds/<folder>/. */
    val sampleFiles: List<String>,
    /** Melodic sample range actually bundled, for edge pitch-shifting. */
    val lowestSampleMidi: Int? = null,
    val highestSampleMidi: Int? = null,
    /** Sample file prefix for melodic notes, e.g. "harmonium_" + "C4.ogg". */
    val noteFilePrefix: String? = null,
    val maxVoices: Int = 16,
) {
    fun keysFor(leftHanded: Boolean): List<PlayableKey> =
        if (leftHanded && leftHandedKeys != null) leftHandedKeys else keys

    fun keyByCode(keyCode: Int, leftHanded: Boolean = false): PlayableKey? =
        keysFor(leftHanded).firstOrNull { it.keyCode == keyCode }

    /** "1, Harmonium" — spoken label form used by Alt+I. */
    val numberedName: String get() = "$number, $name"
}

/** A sample resolved for playback, independent of the audio implementation. */
data class ResolvedSample(
    val folder: String,
    val fileName: String,
    val rate: Float = 1.0f,
    val loop: Boolean = false,
)

/**
 * Resolves playable keys to bundled sample files.
 * Melodic notes pick the real recording for the pitch; at the bundled
 * range edge the nearest sample is rate-shifted at most a few semitones
 * (docs/05 Section 10), never an octave.
 */
object SampleResolver {

    fun melodicNote(definition: InstrumentDefinition, rootMidi: Int, semitoneOffset: Int): ResolvedSample {
        val wanted = rootMidi + semitoneOffset
        val low = definition.lowestSampleMidi ?: wanted
        val high = definition.highestSampleMidi ?: wanted
        val nearest = wanted.coerceIn(low, high)
        val shift = (wanted - nearest).coerceIn(-12, 12) // full range: rate 0.5..2.0, never wrong pitch
        val prefix = definition.noteFilePrefix ?: (definition.folder + "_")
        return ResolvedSample(
            folder = definition.folder,
            fileName = prefix + NoteNames.fileNamePart(nearest) + ".ogg",
            rate = NoteNames.rateForSemitones(shift.toDouble()),
            loop = false, // samples are full attack/decay, not loop-prepared; looping replays attack
        )
    }

    fun bol(
        definition: InstrumentDefinition,
        key: PlayableKey,
        bent: Boolean,
        roundRobinIndex: Int = 0,
    ): ResolvedSample {
        val pool = key.allBolSamples
        require(pool.isNotEmpty()) { "Bol key ${key.id} has no sample file" }
        val chosen = pool[Math.floorMod(roundRobinIndex, pool.size)]
        return ResolvedSample(
            folder = definition.folder,
            fileName = chosen,
            // Bayan bend: controlled playback-rate rise inside the engine.
            rate = if (bent && key.bendable) BEND_RATE else 1.0f,
        )
    }

    /**
     * Guitar chord voicing as single-note samples, low to high, so every
     * root and every degree (including vii°) plays truthfully; chord
     * files in the pack cover only some roots/qualities.
     * Voicing: root, fifth, octave, third, fifth, octave above the tonic
     * area, shifted by whole octaves to stay inside the bundled D2-D5.
     */
    fun guitarChordStrings(
        definition: InstrumentDefinition,
        rootMidi: Int,
        chordKey: PlayableKey,
    ): List<ResolvedSample> {
        val quality = chordKey.chordQuality ?: ChordQuality.MAJOR
        val fifth = if (quality == ChordQuality.DIMINISHED) 6 else 7
        val intervals = listOf(0, fifth, 12, 12 + quality.thirdSemitones, 12 + fifth, 24)
        var chordRoot = rootMidi - 12 + (chordKey.chordRootOffset ?: 0) // tonic around C3
        val low = definition.lowestSampleMidi ?: 38
        val high = definition.highestSampleMidi ?: 74
        while (chordRoot < low) chordRoot += 12
        while (chordRoot + intervals.last() > high && chordRoot - 12 >= low) chordRoot -= 12
        return intervals.map { interval ->
            val wanted = chordRoot + interval
            val nearest = wanted.coerceIn(low, high)
            ResolvedSample(
                folder = definition.folder,
                fileName = "guitar_" + NoteNames.fileNamePart(nearest) + ".ogg",
                rate = NoteNames.rateForSemitones((wanted - nearest).coerceIn(-3, 3).toDouble()),
            )
        }
    }

    /** Truthful chord name at the current root, e.g. "C major", "B diminished". */
    fun chordName(rootMidi: Int, chordKey: PlayableKey): String {
        val root = rootMidi + (chordKey.chordRootOffset ?: 0)
        val quality = chordKey.chordQuality ?: ChordQuality.MAJOR
        return "${NoteNames.pitchClassName(root)} ${quality.spokenSuffix}"
    }

    fun spokenChordName(rootMidi: Int, chordKey: PlayableKey): String {
        val root = rootMidi + (chordKey.chordRootOffset ?: 0)
        val quality = chordKey.chordQuality ?: ChordQuality.MAJOR
        return "${NoteNames.spokenPitchClass(root)} ${quality.spokenSuffix}"
    }

    const val BEND_RATE = 1.08f
}
