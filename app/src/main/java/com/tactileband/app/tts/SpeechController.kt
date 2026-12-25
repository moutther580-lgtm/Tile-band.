package com.tactileband.app.tts

import kotlinx.coroutines.flow.StateFlow

/**
 * Speech policy (docs/04 Section 6): app TTS speaks ONLY
 *  - the exact Start Playing prompt,
 *  - the exact Exit announcement,
 *  - a brief instrument name on Enter-then-number switching,
 *  - one short answer to an Alt info key,
 *  - Keyboard Check feedback inside Keyboard Check.
 * Zero automatic TTS while playing. If it is not on that list, it does not speak.
 *
 * The app never toggles, suspends or simulates a screen reader; it only
 * prompts with the exact wording below and waits.
 */
object SpeechPhrases {
    /** Exact, character for character (docs/04 Section 6.2). Do not edit alone. */
    const val START_PLAYING: String =
        "Please turn off or suspend your screen reader now. " +
            "Hold both volume buttons for 3 seconds if you use TalkBack."

    /** Exact, character for character (docs/04 Section 6.2). Do not edit alone. */
    const val EXIT_PLAY_MODE: String =
        "Exited Play Mode. Please turn your screen reader back on. " +
            "Hold both volume buttons for 3 seconds for TalkBack."
}

interface SpeechController {
    /** True once the TTS engine initialised; false also when unavailable. Playing never blocks on it. */
    val isReady: StateFlow<Boolean>

    /** Called when speech starts/stops so instrument audio can duck for Alt answers. */
    var onSpeakingChanged: ((Boolean) -> Unit)?

    /** Speak the exact Start Playing prompt once, in full, nothing added. */
    fun speakStartPlaying()

    /** Speak the exact Exit announcement once, in full, nothing added. Flushes prior speech. */
    fun speakExitPlayMode()

    /** Brief instrument name on Enter-then-number switching, e.g. "Tabla". */
    fun speakInstrumentName(name: String)

    /** One short Alt info answer. Replaces any pending/speaking answer; never queues stale text. */
    fun speakAltAnswer(text: String)

    /** Keyboard Check feedback (only when that screen's speech channel is app TTS). */
    fun speakKeyboardCheck(text: String)

    /** Stop current speech immediately (panic/interruption/background). */
    fun stop()

    /** User speech rate 0.5..2.0, clamped; system voice is respected. */
    fun setSpeechRate(rate: Float)

    /** Release the engine. Safe to call twice. */
    fun shutdown()
}
