package com.tactileband.app.input

import android.view.KeyEvent
import com.tactileband.app.data.InstrumentDefinition
import com.tactileband.app.data.NoteNames
import com.tactileband.app.data.SampleResolver

/**
 * Keyboard Check answers (docs/04 Section 11), generated from the same
 * instrument definitions that drive playing, so check, guide and play
 * can never disagree. Pure: the screen decides the one feedback channel
 * (live region vs app TTS) and any quiet preview sound.
 */
object KeyboardCheckDescriber {

    /**
     * Plain-English result for one physical key press, e.g.
     * "F, Ma in Harmonium", "J, Na in Tabla",
     * "F, chord I, C major in Guitar",
     * "Space, sustain pedal in Piano",
     * "Backspace, panic, press twice to exit Play Mode".
     */
    fun describe(
        keyCode: Int,
        instrument: InstrumentDefinition,
        rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
        leftHandedTabla: Boolean = false,
        altPressed: Boolean = false,
    ): String {
        val keyName = PhysicalKey.nameOf(keyCode)
        if (altPressed && keyCode in PhysicalKey.ALT_INFO_KEYS) {
            return "Alt plus $keyName, spoken information in Play Mode"
        }
        if (PhysicalKey.isForbidden(keyCode)) {
            return "$keyName, a system key TactileBand does not use"
        }
        when (keyCode) {
            KeyEvent.KEYCODE_SPACE ->
                return "Space, ${instrument.spaceLabel.lowercase()} in ${instrument.name}"
            KeyEvent.KEYCODE_DEL ->
                return "Backspace, panic, press twice to exit Play Mode"
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER ->
                return "Enter, then a number 1 to 4 switches instrument"
            KeyEvent.KEYCODE_DPAD_UP -> return "Up arrow, octave up"
            KeyEvent.KEYCODE_DPAD_DOWN -> return "Down arrow, octave down"
            KeyEvent.KEYCODE_DPAD_LEFT -> return "Left arrow, root Sa down one semitone"
            KeyEvent.KEYCODE_DPAD_RIGHT -> return "Right arrow, root Sa up one semitone"
        }
        PhysicalKey.digitOf(keyCode)?.let { digit ->
            return "$digit, after Enter switches to instrument $digit"
        }
        val playable = instrument.keyByCode(keyCode, leftHandedTabla)
            ?: return "$keyName, does nothing in ${instrument.name}"
        return when {
            playable.isChordArm ->
                "$keyName, chord ${playable.chordDegree}, " +
                    "${SampleResolver.spokenChordName(rootMidi, playable)} in ${instrument.name}"
            playable.isMelodic -> {
                val note = NoteNames.spokenName(rootMidi + (playable.semitoneOffset ?: 0))
                "$keyName, ${playable.spokenLabel}, $note in ${instrument.name}"
            }
            else -> "$keyName, ${playable.spokenLabel} in ${instrument.name}"
        }
    }
}
