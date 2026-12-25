package com.tactileband.app.data

/**
 * Key Guide lines generated from the instrument definitions
 * (docs/04 Section 12), reflecting current root, handedness and latch
 * state, so the guide agrees key for key with playing behaviour.
 * The UI renders these as structured text with headings, never an image.
 */
object KeyGuideContent {

    data class Section(val heading: String, val lines: List<String>)

    fun sections(
        registry: InstrumentRegistry,
        rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
        leftHandedTabla: Boolean = false,
        latchMode: Boolean = false,
    ): List<Section> {
        val sections = ArrayList<Section>()
        sections += Section(
            "Shared controls",
            listOf(
                "Enter, then 1 to 4, switches instrument: " +
                    registry.instruments.joinToString(", ") { "${it.number} ${it.name}" } + ".",
                "Up and Down arrows change octave. Left and Right arrows move root Sa by one semitone.",
                "Hold Space for expression: sustain, bayan bend, or let ring, depending on instrument.",
                "Backspace once stops all sound. Backspace twice within 1 second exits Play Mode.",
                "Alt plus I, S, O, T, L, R or H speaks information. Alt never plays a note.",
                "Latch Mode is currently ${if (latchMode) "on" else "off"}.",
                "Root Sa is currently ${NoteNames.spokenName(rootMidi)}.",
            ),
        )
        for (instrument in registry.instruments) {
            val lines = ArrayList<String>()
            val maps = if (instrument.leftHandedKeys != null) {
                listOf(
                    "Right-handed layout" to instrument.keys,
                    "Left-handed layout" to instrument.leftHandedKeys,
                )
            } else {
                listOf("" to instrument.keys)
            }
            for ((mapName, keys) in maps) {
                if (mapName.isNotEmpty()) {
                    val current = (mapName.startsWith("Left") == leftHandedTabla)
                    lines += mapName + if (current) " (your current layout):" else ":"
                }
                for (key in keys) {
                    lines += when {
                        key.isChordArm ->
                            "${key.keyLabel}: chord ${key.chordDegree}, " +
                                SampleResolver.spokenChordName(rootMidi, key)
                        key.isMelodic ->
                            "${key.keyLabel}: ${key.spokenLabel}, " +
                                NoteNames.spokenName(rootMidi + (key.semitoneOffset ?: 0))
                        else -> "${key.keyLabel}: ${key.spokenLabel}"
                    }
                }
            }
            lines += "Space, hold: ${instrument.spaceLabel}."
            sections += Section("${instrument.number}. ${instrument.name} keys", lines)
        }
        sections += Section(
            "Keys TactileBand does not use",
            listOf(
                "Alt plus Tab, Alt plus Escape, Escape, Home, Power, Caps Lock, " +
                    "Meta and Control combinations belong to the system and your " +
                    "screen reader. TactileBand never uses them for playing.",
                "Volume buttons belong to the system and the TalkBack suspend shortcut.",
            ),
        )
        return sections
    }
}
