package com.tactileband.app.data

import android.view.KeyEvent

/**
 * Ordered, validated registry of instruments (docs/04 Sections 0 and 13).
 * Registry order is Home order: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar.
 * Instruments 5-9 are added by passing one more [InstrumentDefinition]
 * (plus samples) — no router, engine or navigation change.
 */
class InstrumentRegistry(definitions: List<InstrumentDefinition>) {

    /** Instruments sorted by permanent number. */
    val instruments: List<InstrumentDefinition> = definitions.sortedBy { it.number }

    init {
        require(instruments.isNotEmpty()) { "Registry needs at least one instrument" }
        require(instruments.map { it.number }.distinct().size == instruments.size) {
            "Instrument numbers must be unique"
        }
        require(instruments.map { it.id }.distinct().size == instruments.size) {
            "Instrument ids must be unique"
        }
        for (definition in instruments) {
            require(definition.number in 1..9) {
                "Instrument number ${definition.number} outside 1..9"
            }
            require(definition.keys.isNotEmpty()) { "${definition.id} has no playable keys" }
            require(definition.sampleFiles.isNotEmpty()) { "${definition.id} has no samples" }
            for (map in listOfNotNull(definition.keys, definition.leftHandedKeys)) {
                val codes = map.map { it.keyCode }
                require(codes.distinct().size == codes.size) {
                    "${definition.id} maps one physical key twice"
                }
                val forbidden = codes.intersect(FORBIDDEN_KEY_CODES)
                require(forbidden.isEmpty()) {
                    "${definition.id} binds forbidden system keys: $forbidden"
                }
                val shared = codes.intersect(SHARED_KEY_CODES)
                require(shared.isEmpty()) {
                    "${definition.id} binds shared Play Mode control keys: $shared"
                }
            }
            // A mirror must keep every stroke, none lost or duplicated.
            definition.leftHandedKeys?.let { mirrored ->
                require(mirrored.map { it.id }.toSet() == definition.keys.map { it.id }.toSet()) {
                    "${definition.id} left-handed map loses or duplicates a key"
                }
            }
        }
    }

    fun byNumber(number: Int): InstrumentDefinition? =
        instruments.firstOrNull { it.number == number }

    fun byId(id: String): InstrumentDefinition? =
        instruments.firstOrNull { it.id == id }

    /** Saved last-instrument fallback: unknown ids land on instrument 1. */
    fun byIdOrFirst(id: String?): InstrumentDefinition =
        (id?.let { byId(it) }) ?: instruments.first()

    companion object {
        /** Keys that belong to the system/screen reader, never bound (docs/04 5.4). */
        val FORBIDDEN_KEY_CODES: Set<Int> = setOf(
            KeyEvent.KEYCODE_ESCAPE,
            KeyEvent.KEYCODE_TAB,
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_POWER,
            KeyEvent.KEYCODE_CAPS_LOCK,
            KeyEvent.KEYCODE_CTRL_LEFT,
            KeyEvent.KEYCODE_CTRL_RIGHT,
            KeyEvent.KEYCODE_META_LEFT,
            KeyEvent.KEYCODE_META_RIGHT,
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_VOLUME_MUTE,
            KeyEvent.KEYCODE_APP_SWITCH,
        )

        /** Shared Play Mode controls, identical for every instrument (docs/04 Section 4). */
        val SHARED_KEY_CODES: Set<Int> = setOf(
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_SPACE,
            KeyEvent.KEYCODE_DEL, // Backspace: panic once, exit twice
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
        ) + (KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_9).toSet() +
            (KeyEvent.KEYCODE_NUMPAD_1..KeyEvent.KEYCODE_NUMPAD_9).toSet()

        /** The v1 registry. Future instruments 5-9 append here as data. */
        val Default: InstrumentRegistry = InstrumentRegistry(
            listOf(HarmoniumDefinition, TablaDefinition, PianoDefinition, GuitarDefinition)
        )
    }
}
