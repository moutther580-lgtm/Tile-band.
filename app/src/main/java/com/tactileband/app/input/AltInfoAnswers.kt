package com.tactileband.app.input

import android.view.KeyEvent
import com.tactileband.app.data.InstrumentCategory
import com.tactileband.app.data.InstrumentDefinition
import com.tactileband.app.data.NoteNames

/**
 * Alt info answers (docs/04 Section 6.3): on-demand only, one short
 * truthful English answer per press. Alt never plays a note.
 * Pure functions of current state so they are unit-testable.
 */
object AltInfoAnswers {

    data class Context(
        val instrument: InstrumentDefinition,
        val rootMidi: Int,
        val leftHandedTabla: Boolean,
        val latchMode: Boolean,
        val tablaTempoBpm: Int = 100,
        val tablaTala: String = "Keherwa",
        val lastAnswer: String? = null,
    )

    /** Answer for an Alt+key press, or null if [keyCode] is not an info key. */
    fun answerFor(keyCode: Int, context: Context): String? {
        val instrument = context.instrument
        return when (keyCode) {
            // Alt+I: current instrument name and number.
            KeyEvent.KEYCODE_I -> "Instrument ${instrument.number}, ${instrument.name}"
            // Alt+S: current root note (Sa).
            KeyEvent.KEYCODE_S -> "Root Sa is ${NoteNames.spokenPitchClass(context.rootMidi)}"
            // Alt+O: current octave; tabla truthfully ignores octave.
            KeyEvent.KEYCODE_O ->
                if (instrument.category == InstrumentCategory.PERCUSSION) {
                    "Octave is not used in ${instrument.name}. " +
                        "Root Sa is ${NoteNames.spokenName(context.rootMidi)}"
                } else {
                    "Octave ${NoteNames.octaveOf(context.rootMidi)}, " +
                        "Sa at ${NoteNames.spokenName(context.rootMidi)}"
                }
            // Alt+T: tempo where the instrument has one, otherwise truthful not-used.
            KeyEvent.KEYCODE_T ->
                if (instrument.category == InstrumentCategory.PERCUSSION) {
                    "${instrument.name} tempo ${context.tablaTempoBpm} beats per minute, " +
                        "${context.tablaTala} tala"
                } else {
                    instrument.tempoAnswer
                }
            // Alt+L: layout state, including left-handed tabla and Latch Mode.
            KeyEvent.KEYCODE_L -> buildString {
                if (instrument.leftHandedKeys != null) {
                    append(if (context.leftHandedTabla) "Left-handed layout. " else "Right-handed layout. ")
                }
                append(if (context.latchMode) "Latch Mode on" else "Latch Mode off")
            }
            // Alt+R: repeat the last on-demand announcement word for word.
            KeyEvent.KEYCODE_R -> context.lastAnswer ?: "Nothing to repeat yet"
            // Alt+H: short help from the definition, ends with the exit method.
            KeyEvent.KEYCODE_H -> instrument.helpText
            else -> null
        }
    }
}
