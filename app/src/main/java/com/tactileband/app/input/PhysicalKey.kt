package com.tactileband.app.input

import android.view.InputDevice
import android.view.KeyEvent
import android.view.KeyCharacterMap

/**
 * Physical key identity (docs/04 Section 3).
 *
 * Keys are identified by physical position — the Android
 * [KeyEvent.keyCode] for that position on a QWERTY keyboard — never by
 * typed character, `unicodeChar`, or layout. Shift and Caps Lock change
 * nothing. The semicolon key is the physical key right of L, whatever
 * character it would type.
 */
object PhysicalKey {

    /** Alt info keys: Alt+I/S/O/T/L/R/H ask a question, never play a note. */
    val ALT_INFO_KEYS: Set<Int> = setOf(
        KeyEvent.KEYCODE_I,
        KeyEvent.KEYCODE_S,
        KeyEvent.KEYCODE_O,
        KeyEvent.KEYCODE_T,
        KeyEvent.KEYCODE_L,
        KeyEvent.KEYCODE_R,
        KeyEvent.KEYCODE_H,
    )

    /**
     * Forbidden inputs (docs/04 Section 5.4): never bound, never consumed
     * for playing, pass through to the system/screen reader.
     * Alt+Tab and Alt+Esc are covered by TAB/ESCAPE here; Ctrl and Meta
     * combinations are rejected by modifier check in the router.
     */
    val FORBIDDEN_KEYS: Set<Int> = setOf(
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
        KeyEvent.KEYCODE_NOTIFICATION,
    )

    fun isForbidden(keyCode: Int): Boolean = keyCode in FORBIDDEN_KEYS

    /** Number-row and numeric-keypad digits 1-9 by position; null otherwise. */
    fun digitOf(keyCode: Int): Int? = when (keyCode) {
        in KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_9 -> keyCode - KeyEvent.KEYCODE_1 + 1
        in KeyEvent.KEYCODE_NUMPAD_1..KeyEvent.KEYCODE_NUMPAD_9 ->
            keyCode - KeyEvent.KEYCODE_NUMPAD_1 + 1
        else -> null
    }

    /**
     * Only hardware keyboard events are musical input; the software
     * keyboard never plays notes. A virtual device id or a touchscreen
     * source is rejected; unknown-source hardware (some Bluetooth
     * keyboards) is accepted by device id.
     */
    fun isHardwareKeyboard(event: KeyEvent): Boolean {
        if (event.deviceId == KeyCharacterMap.VIRTUAL_KEYBOARD) return false
        val source = event.source
        if (source and InputDevice.SOURCE_TOUCHSCREEN == InputDevice.SOURCE_TOUCHSCREEN) {
            return false
        }
        return source and InputDevice.SOURCE_KEYBOARD == InputDevice.SOURCE_KEYBOARD ||
            event.deviceId >= 0
    }

    /** Plain-English physical key name for Keyboard Check and the Key Guide. */
    fun nameOf(keyCode: Int): String = when (keyCode) {
        KeyEvent.KEYCODE_SEMICOLON -> "Semicolon"
        KeyEvent.KEYCODE_COMMA -> "Comma"
        KeyEvent.KEYCODE_PERIOD -> "Period"
        KeyEvent.KEYCODE_SLASH -> "Slash"
        KeyEvent.KEYCODE_SPACE -> "Space"
        KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> "Enter"
        KeyEvent.KEYCODE_DEL -> "Backspace"
        KeyEvent.KEYCODE_FORWARD_DEL -> "Delete"
        KeyEvent.KEYCODE_DPAD_UP -> "Up arrow"
        KeyEvent.KEYCODE_DPAD_DOWN -> "Down arrow"
        KeyEvent.KEYCODE_DPAD_LEFT -> "Left arrow"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "Right arrow"
        KeyEvent.KEYCODE_ESCAPE -> "Escape"
        KeyEvent.KEYCODE_TAB -> "Tab"
        KeyEvent.KEYCODE_HOME -> "Home"
        KeyEvent.KEYCODE_POWER -> "Power"
        KeyEvent.KEYCODE_CAPS_LOCK -> "Caps Lock"
        KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT -> "Alt"
        KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT -> "Control"
        KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT -> "Meta"
        KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> "Shift"
        KeyEvent.KEYCODE_VOLUME_UP -> "Volume up"
        KeyEvent.KEYCODE_VOLUME_DOWN -> "Volume down"
        KeyEvent.KEYCODE_BACK -> "Back"
        else -> digitOf(keyCode)?.toString()
            ?: KeyEvent.keyCodeToString(keyCode)
                .removePrefix("KEYCODE_")
                .replace('_', ' ')
                .lowercase()
                .replaceFirstChar { it.uppercase() }
    }
}
