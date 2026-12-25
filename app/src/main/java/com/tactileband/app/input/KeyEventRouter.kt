package com.tactileband.app.input

import android.os.SystemClock
import android.view.KeyEvent
import com.tactileband.app.audio.AudioEngine
import com.tactileband.app.audio.SampleRequest
import com.tactileband.app.audio.StrumStyle
import com.tactileband.app.audio.VoiceHandle
import com.tactileband.app.data.InstrumentCategory
import com.tactileband.app.data.InstrumentDefinition
import com.tactileband.app.data.InstrumentRegistry
import com.tactileband.app.data.NoteNames
import com.tactileband.app.data.PlayableKey
import com.tactileband.app.data.SampleResolver
import com.tactileband.app.tts.SpeechController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Immutable Play Mode state for the UI. Sounding truth lives in the router. */
data class PlayState(
    val inPlayMode: Boolean = false,
    val instrumentNumber: Int = 1,
    val instrumentName: String = "",
    val rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
    val expressionHeld: Boolean = false,
    val switchArmed: Boolean = false,
    val leftHandedTabla: Boolean = false,
    val latchMode: Boolean = false,
    /** Physical key codes currently down (keyboard or touch pad). */
    val pressedKeyCodes: Set<Int> = emptySet(),
    /** Physical key codes whose note/chord is latched on. */
    val latchedKeyCodes: Set<Int> = emptySet(),
    /** Guitar armed chord degree, e.g. "I". Null for other instruments. */
    val armedChordDegree: String? = null,
)

/**
 * The single entry point for hardware keys (docs/04 Sections 3-5).
 *
 * The Activity forwards every key event here first:
 * `override fun dispatchKeyEvent(e: KeyEvent) = router.handleKeyEvent(e) || super.dispatchKeyEvent(e)`
 *
 * Outside Play Mode nothing is consumed. Inside, only mapped and shared
 * keys are consumed; forbidden/system keys (Esc, Tab, Home, Power,
 * Caps Lock, Ctrl/Meta combos, volume) always pass through untouched.
 *
 * Shared controls, every instrument: Enter then 1-4 (5-9 when added)
 * switches instrument; Up/Down octave; Left/Right root Sa semitone;
 * Space hold = expression; Backspace once = panic, twice within
 * 1 second = exit; Alt+I/S/O/T/L/R/H = spoken info only.
 * `repeatCount > 0` is ignored completely for every key.
 *
 * Touch pads call [touchDown]/[touchUp] with the same key codes and get
 * identical behaviour. No screen or ViewModel reads raw events.
 */
class KeyEventRouter(
    private val registry: InstrumentRegistry,
    private val audio: AudioEngine,
    private val speech: SpeechController,
    /** Monotonic clock, injectable so panic/switch windows are testable. */
    private val clockMs: () -> Long = { SystemClock.uptimeMillis() },
) {
    interface Listener {
        /** Exit finished; sound already stopped. [announced] = exact Exit phrase was spoken. */
        fun onExitPlayMode(announced: Boolean) {}
        fun onInstrumentSwitched(definition: InstrumentDefinition) {}
        fun onPanic() {}
        /** Persist root/octave (DataStore) — arrows never speak. */
        fun onRootChanged(rootMidi: Int) {}
        /** Root/octave hit the C3..C5 clamp: double-tick earcon/haptic, no speech. */
        fun onLimitReached() {}
        fun onUnmappedKey(keyCode: Int) {}
        /** Called on each musical note/stroke/strum start for optional subtle haptics. */
        fun onNotePlayed() {}
    }

    var listener: Listener? = null

    private val _state = MutableStateFlow(PlayState())
    val state: StateFlow<PlayState> = _state.asStateFlow()

    private var instrument: InstrumentDefinition = registry.instruments.first()
    private var inPlayMode = false
    private var hasPlayedInput = false
    private var rootMidi = NoteNames.DEFAULT_ROOT_MIDI
    private var leftHandedTabla = false
    private var latchMode = false
    private var tablaTempoBpm = 100
    private var tablaTala = "Keherwa"
    private var harmoniumCoupler = false
    private var releaseTailMultiplier = 1.0f
    private var altShortcutsEnabled = true

    private var expressionHeld = false
    private var switchArmedUntilMs = 0L
    private var panicWindowUntilMs = 0L
    private var lastAltAnswer: String? = null
    private var armedChord: PlayableKey? = null
    private val roundRobinCounters = HashMap<String, Int>()

    private class HeldVoice(
        val keyCode: Int,
        val playableId: String,
        val handles: List<VoiceHandle>,
        val bendable: Boolean = false,
        var letRing: Boolean = false,
    )

    /** Keys physically down now, with the exact event each started. */
    private val held = HashMap<Int, HeldVoice>()
    /** Latched notes/chords still sounding after key-up (toggle to stop). */
    private val latched = HashMap<Int, HeldVoice>()
    /** Melodic notes released while Space sustain was held. */
    private val sustained = ArrayList<HeldVoice>()
    /** Guitar strum voices currently ringing. */
    private val guitarRinging = ArrayList<HeldVoice>()
    /** Tabla Ge voices a Space bend can still bend. */
    private val bendVoices = ArrayList<HeldVoice>()

    init {
        // Duck instrument audio while an Alt answer speaks.
        speech.onSpeakingChanged = { speaking -> audio.setSpeechDucked(speaking) }
    }

    // --- Play Mode lifecycle ----------------------------------------------

    /** Preload an instrument bank during Setup, before Play Mode. */
    fun preload(definition: InstrumentDefinition) =
        audio.loadInstrument(definition.folder, definition.sampleFiles)

    /**
     * Enter Play Mode: preload, show state, speak the exact Start Playing
     * prompt once. The UI must not speak it again. Left-handed tabla and
     * Latch Mode are captured here and change only on next entry.
     */
    fun enterPlayMode(
        definition: InstrumentDefinition,
        rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
        leftHandedTabla: Boolean = false,
        latchMode: Boolean = false,
        masterVolume: Float = 0.8f,
        tablaTempoBpm: Int = 100,
        tablaTala: String = "Keherwa",
        harmoniumCoupler: Boolean = false,
        releaseTailMultiplier: Float = 1.0f,
        altShortcutsEnabled: Boolean = true,
    ) {
        silenceAll()
        instrument = definition
        this.rootMidi = NoteNames.clampRoot(rootMidi)
        this.leftHandedTabla = leftHandedTabla
        this.latchMode = latchMode
        this.tablaTempoBpm = tablaTempoBpm
        this.tablaTala = tablaTala
        this.harmoniumCoupler = harmoniumCoupler
        this.releaseTailMultiplier = releaseTailMultiplier.coerceIn(0.4f, 3.0f)
        this.altShortcutsEnabled = altShortcutsEnabled
        armedChord = defaultChord(definition)
        hasPlayedInput = false
        inPlayMode = true
        audio.masterVolume = masterVolume
        audio.unloadOtherBanks(definition.folder)
        preload(definition)
        publish()
        speech.speakStartPlaying()
    }

    /** Exit button: stop sound first, speak the exact Exit announcement, leave Play Mode. */
    fun stopAllSound() { silenceAll(); publish() }

    fun exitPlayMode() {
        if (!inPlayMode) return
        silenceAll()
        inPlayMode = false
        publish()
        speech.speakExitPlayMode()
        listener?.onExitPlayMode(announced = true)
    }

    /**
     * Call, Home, backgrounding, audio-focus loss, headphone unplug:
     * silence everything, clear held/latched/expression, no speech,
     * never resume sound by itself. UI navigates to Setup.
     */
    fun interrupt() {
        silenceAll()
        inPlayMode = false
        speech.stop()
        publish()
    }

    /** Keyboard disconnected: release held keys; latched notes survive (docs/04 9.2). */
    fun onKeyboardDisconnected() {
        for ((keyCode, voice) in held.toMap()) {
            if (!latched.containsKey(keyCode)) releaseVoice(voice, fromDisconnect = true)
        }
        held.clear()
        // Sustain-pedal voices have no key to release them now: stop them.
        sustained.forEach { voice ->
            voice.handles.forEach { audio.stop(it, fadeMs = releaseFadeMs()) }
        }
        sustained.clear()
        expressionHeld = false
        publish()
    }

    fun setLatchMode(enabled: Boolean) { latchMode = enabled; publish() }

    fun setMasterVolume(volume: Float) {
        audio.masterVolume = volume
    }

    fun setHarmoniumCoupler(enabled: Boolean) {
        harmoniumCoupler = enabled
    }

    fun setReleaseTailMultiplier(multiplier: Float) {
        releaseTailMultiplier = multiplier.coerceIn(0.4f, 3.0f)
    }

    fun setAltShortcutsEnabled(enabled: Boolean) {
        altShortcutsEnabled = enabled
    }

    fun shiftOctave(deltaOctaves: Int) {
        changeRoot(deltaOctaves * 12)
    }

    // --- Entry points -------------------------------------------------------

    /** Returns true when consumed. Forward from Activity.dispatchKeyEvent. */
    fun handleKeyEvent(event: KeyEvent): Boolean {
        if (!inPlayMode) return false
        if (!PhysicalKey.isHardwareKeyboard(event)) return false
        val keyCode = event.keyCode
        // Ctrl/Meta combos and AltGr (Ctrl+Alt) pass through untouched.
        if (event.isCtrlPressed || event.isMetaPressed) return false
        if (PhysicalKey.isForbidden(keyCode)) return false

        val alt = event.isAltPressed &&
            keyCode != KeyEvent.KEYCODE_ALT_LEFT && keyCode != KeyEvent.KEYCODE_ALT_RIGHT
        val accent = event.isShiftPressed

        return when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount > 0) {
                    // Auto-repeat ignored completely: no retrigger, no state change.
                    wouldConsume(keyCode, alt)
                } else {
                    handleKeyDown(keyCode, alt, accent)
                }
            }
            KeyEvent.ACTION_UP -> handleKeyUp(keyCode, alt)
            else -> false
        }
    }

    /** Touch pad parity: same key codes, same engine events. */
    fun touchDown(keyCode: Int): Boolean =
        inPlayMode && !PhysicalKey.isForbidden(keyCode) && handleKeyDown(keyCode, alt = false)

    fun touchUp(keyCode: Int): Boolean =
        inPlayMode && handleKeyUp(keyCode, alt = false)

    /** Stop All Sound button = one Backspace (panic, arms the exit window). */
    fun onStopButton() {
        if (inPlayMode) panicOrExit()
    }

    /**
     * System Back mirrors Backspace, except before any playing input it
     * returns to Setup with no Exit announcement (docs/04 Section 7).
     * Returns true when consumed.
     */
    fun onSystemBack(): Boolean {
        if (!inPlayMode) return false
        if (!hasPlayedInput) {
            silenceAll()
            inPlayMode = false
            publish()
            listener?.onExitPlayMode(announced = false)
            return true
        }
        panicOrExit()
        return true
    }

    // --- Key down -----------------------------------------------------------

    private fun handleKeyDown(keyCode: Int, alt: Boolean, accent: Boolean = false): Boolean {
        // Alt is the information modifier: answers only, never a note.
        if (alt) {
            if (switchArmed()) cancelSwitch()
            if (altShortcutsEnabled && keyCode in PhysicalKey.ALT_INFO_KEYS) speakAltAnswer(keyCode)
            // Other Alt combos do nothing: no sound, no focus move, no speech.
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_ALT_LEFT || keyCode == KeyEvent.KEYCODE_ALT_RIGHT) {
            return true // swallow Alt itself so focus does not move
        }

        // Switch-armed: a digit selects; Backspace still panics; any other
        // key cancels silently and is consumed rather than played.
        if (switchArmed()) {
            val digit = PhysicalKey.digitOf(keyCode)
            when {
                digit != null -> {
                    cancelSwitch()
                    registry.byNumber(digit)?.let { switchInstrument(it) }
                    // Enter then 5-9 with no such instrument cancels silently.
                    return true
                }
                keyCode == KeyEvent.KEYCODE_DEL -> {
                    cancelSwitch()
                    panicOrExit()
                    return true
                }
                else -> {
                    cancelSwitch()
                    return true
                }
            }
        }

        return when (keyCode) {
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                hasPlayedInput = true
                switchArmedUntilMs = clockMs() + SWITCH_WINDOW_MS
                publish()
                true
            }
            KeyEvent.KEYCODE_DEL -> { // Backspace
                panicOrExit()
                true
            }
            KeyEvent.KEYCODE_DPAD_UP -> { changeRoot(+12); true }
            KeyEvent.KEYCODE_DPAD_DOWN -> { changeRoot(-12); true }
            KeyEvent.KEYCODE_DPAD_RIGHT -> { changeRoot(+1); true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { changeRoot(-1); true }
            KeyEvent.KEYCODE_SPACE -> {
                if (!expressionHeld) {
                    expressionHeld = true
                    hasPlayedInput = true
                    onExpressionDown()
                    publish()
                }
                true
            }
            else -> {
                val playable = instrument.keyByCode(keyCode, leftHandedTabla)
                if (playable == null) {
                    // Unmapped: no sound, speech or navigation. Numbers
                    // without Enter do nothing. Pass through per docs/04 3.5.
                    listener?.onUnmappedKey(keyCode)
                    false
                } else {
                    if (held.containsKey(keyCode)) return true // duplicate down
                    hasPlayedInput = true
                    playKey(playable, accent)
                    publish()
                    true
                }
            }
        }
    }

    private fun handleKeyUp(keyCode: Int, alt: Boolean): Boolean {
        if (alt || keyCode == KeyEvent.KEYCODE_ALT_LEFT || keyCode == KeyEvent.KEYCODE_ALT_RIGHT) {
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_SPACE) {
            if (expressionHeld) {
                expressionHeld = false
                onExpressionUp()
                publish()
            }
            return true
        }
        val voice = held.remove(keyCode)
        if (voice != null) {
            // Release the event this key actually started, even if root,
            // octave or instrument changed while it was held.
            if (!latched.containsKey(keyCode)) releaseVoice(voice)
            publish()
            return true
        }
        // Swallow key-ups of mapped/shared keys so they cannot activate UI.
        return wouldConsume(keyCode, alt = false)
    }

    private fun wouldConsume(keyCode: Int, alt: Boolean): Boolean {
        if (PhysicalKey.isForbidden(keyCode)) return false
        if (alt) return true
        return keyCode in SHARED_CODES || instrument.keyByCode(keyCode, leftHandedTabla) != null
    }

    // --- Playing --------------------------------------------------------------

    private fun playKey(playable: PlayableKey, accent: Boolean = false) {
        when {
            playable.isMelodic -> playMelodic(playable, accent)
            playable.isBol -> playBol(playable, accent)
            playable.isChordArm -> armChord(playable)
            playable.isStrum -> playStrum(playable, accent)
        }
    }

    private fun playMelodic(playable: PlayableKey, accent: Boolean) {
        if (latchMode && instrument.latchable && latched.containsKey(playable.keyCode)) {
            val voice = latched.remove(playable.keyCode)!!
            voice.handles.forEach { audio.stop(it, fadeMs = releaseFadeMs()) }
            held[playable.keyCode] = HeldVoice(playable.keyCode, playable.id, emptyList())
            return
        }
        val offset = playable.semitoneOffset!!
        val fadeIn = if (instrument.category == InstrumentCategory.MELODIC_SUSTAINED) 4L else 0L
        val velocityGain = if (accent) 1.0f else 0.86f
        val resolved = SampleResolver.melodicNote(instrument, rootMidi, offset)
        val handles = ArrayList<VoiceHandle>(2)
        val primaryHandle = audio.play(
            SampleRequest(
                instrumentFolder = resolved.folder,
                fileName = resolved.fileName,
                rate = resolved.rate,
                loop = resolved.loop,
                gain = velocityGain,
                priority = 2,
                fadeInMs = fadeIn,
            )
        )
        handles.add(primaryHandle)
        // Harmonium Coupler: adds a subtle upper-octave reed layer for rich full tone.
        if (harmoniumCoupler && instrument.category == InstrumentCategory.MELODIC_SUSTAINED) {
            val upper = SampleResolver.melodicNote(instrument, rootMidi, offset + 12)
            val couplerHandle = audio.play(
                SampleRequest(
                    instrumentFolder = upper.folder,
                    fileName = upper.fileName,
                    rate = upper.rate,
                    loop = upper.loop,
                    gain = velocityGain * 0.36f,
                    priority = 1,
                    fadeInMs = fadeIn,
                )
            )
            if (couplerHandle != VoiceHandle.NONE) handles.add(couplerHandle)
        }
        val voice = HeldVoice(playable.keyCode, playable.id, handles)
        held[playable.keyCode] = voice
        if (latchMode && instrument.latchable) latched[playable.keyCode] = voice
        listener?.onNotePlayed()
    }

    private fun playBol(playable: PlayableKey, accent: Boolean) {
        // Real round-robin across alternate takes of the same bol so repeats feel human.
        val takeIndex = roundRobinCounters[playable.id] ?: 0
        roundRobinCounters[playable.id] = takeIndex + 1
        val resolved = SampleResolver.bol(
            instrument, playable, bent = expressionHeld, roundRobinIndex = takeIndex,
        )
        val velocityGain = if (accent) 1.0f else 0.86f
        val handle = audio.play(
            SampleRequest(
                resolved.folder,
                resolved.fileName,
                rate = resolved.rate,
                gain = velocityGain,
            )
        )
        val voice = HeldVoice(playable.keyCode, playable.id, listOf(handle), bendable = playable.bendable)
        held[playable.keyCode] = voice
        if (playable.bendable) {
            bendVoices.add(voice)
            if (bendVoices.size > 32) bendVoices.removeAt(0)
        }
        listener?.onNotePlayed()
    }

    private fun armChord(playable: PlayableKey) {
        armedChord = playable
        held[playable.keyCode] = HeldVoice(playable.keyCode, playable.id, emptyList())
        // Chord change damps previous ringing unless Space let-ring is held.
        if (!expressionHeld) dampGuitarRinging()
        listener?.onNotePlayed()
    }

    private fun playStrum(playable: PlayableKey, accent: Boolean) {
        if (latchMode && instrument.latchable && latched.containsKey(playable.keyCode)) {
            val voice = latched.remove(playable.keyCode)!!
            voice.handles.forEach { audio.stop(it, fadeMs = 120L) }
            guitarRinging.remove(voice)
            held[playable.keyCode] = HeldVoice(playable.keyCode, playable.id, emptyList())
            return
        }
        val chord = armedChord ?: defaultChord(instrument) ?: return
        armedChord = chord
        if (!expressionHeld && !latchMode) dampGuitarRinging()

        val strings = SampleResolver.guitarChordStrings(instrument, rootMidi, chord)
        val style = when (playable.strum) {
            "up" -> StrumStyle.UPSTROKE
            "arpeggio" -> StrumStyle.ARPEGGIO
            "muted" -> StrumStyle.MUTED
            else -> StrumStyle.DOWNSTROKE
        }
        val ordered = if (style == StrumStyle.UPSTROKE) strings.reversed() else strings
        val stringGain = if (accent) 0.62f else 0.50f
        val requests = ordered.map { s ->
            SampleRequest(s.folder, s.fileName, rate = s.rate, gain = stringGain, priority = 1)
        }
        val handles = audio.strum(requests, style)
        val voice = HeldVoice(playable.keyCode, playable.id, handles)
        voice.letRing = expressionHeld
        held[playable.keyCode] = voice
        guitarRinging.add(voice)
        if (latchMode && instrument.latchable) latched[playable.keyCode] = voice
        listener?.onNotePlayed()
    }

    private fun releaseVoice(voice: HeldVoice, fromDisconnect: Boolean = false) {
        when (instrument.category) {
            InstrumentCategory.MELODIC_SUSTAINED,
            InstrumentCategory.MELODIC_PERCUSSIVE -> {
                if (expressionHeld && !fromDisconnect) {
                    sustained.add(voice) // Space sustain/pedal: ring until Space lifts
                } else {
                    voice.handles.forEach { audio.stop(it, fadeMs = releaseFadeMs()) }
                }
            }
            InstrumentCategory.PERCUSSION -> Unit // a stroke cannot be un-struck
            InstrumentCategory.CHORD_STRUM -> Unit // strum rings/decays; damped by next strum/chord
        }
    }

    private fun releaseFadeMs(): Long {
        val base = when (instrument.category) {
            InstrumentCategory.MELODIC_SUSTAINED -> 130L // reed closing
            InstrumentCategory.MELODIC_PERCUSSIVE -> 260L // piano damping, not a chop
            else -> 80L
        }
        return (base * releaseTailMultiplier).toLong().coerceIn(40L, 1200L)
    }

    private fun dampGuitarRinging() {
        for (voice in guitarRinging) {
            if (!latched.containsValue(voice)) {
                voice.handles.forEach { audio.stop(it, fadeMs = 80L) }
            }
        }
        guitarRinging.removeAll { !latched.containsValue(it) }
    }

    // --- Space expression ------------------------------------------------------

    private fun onExpressionDown() {
        if (instrument.category == InstrumentCategory.PERCUSSION) {
            // Bend a Ge already ringing, without retriggering it.
            for (voice in bendVoices) {
                voice.handles.forEach { audio.setRate(it, SampleResolver.BEND_RATE) }
            }
        }
        if (instrument.category == InstrumentCategory.CHORD_STRUM) {
            guitarRinging.forEach { it.letRing = true }
        }
    }

    private fun onExpressionUp() {
        when (instrument.category) {
            InstrumentCategory.MELODIC_SUSTAINED,
            InstrumentCategory.MELODIC_PERCUSSIVE -> {
                for (voice in sustained) {
                    voice.handles.forEach { audio.stop(it, fadeMs = releaseFadeMs()) }
                }
                sustained.clear()
            }
            InstrumentCategory.PERCUSSION -> {
                for (voice in bendVoices) {
                    voice.handles.forEach { audio.setRate(it, 1.0f) }
                }
            }
            InstrumentCategory.CHORD_STRUM -> {
                // Let-ring ends when Space lifts (docs/04 Sections 4.3, 9.2).
                val ending = guitarRinging.filter { it.letRing }
                for (voice in ending) {
                    voice.handles.forEach { audio.stop(it, fadeMs = 150L) }
                    latched.entries.removeAll { it.value === voice }
                }
                guitarRinging.removeAll(ending.toSet())
            }
        }
    }

    // --- Shared controls ---------------------------------------------------------

    private fun changeRoot(deltaSemitones: Int) {
        hasPlayedInput = true
        val next = NoteNames.clampRoot(rootMidi + deltaSemitones)
        if (next == rootMidi) {
            listener?.onLimitReached() // clamp, never wrap, never speak
            return
        }
        rootMidi = next // applies to the next note; sounding notes keep their pitch
        publish()
        listener?.onRootChanged(rootMidi)
    }

    private fun switchArmed(): Boolean = clockMs() < switchArmedUntilMs

    private fun cancelSwitch() {
        switchArmedUntilMs = 0L
        publish()
    }

    private fun switchInstrument(next: InstrumentDefinition) {
        silenceAll() // previous sound stops first, including latched/expression
        instrument = next
        armedChord = defaultChord(next)
        hasPlayedInput = true
        audio.unloadOtherBanks(next.folder)
        preload(next)
        publish()
        speech.speakInstrumentName(next.name) // brief name, allowed transition speech
        listener?.onInstrumentSwitched(next)
    }

    /** First Backspace/Stop/Back = panic; second within 1 second = exit. */
    private fun panicOrExit() {
        val now = clockMs()
        if (now < panicWindowUntilMs) {
            panicWindowUntilMs = 0L
            exitPlayMode()
            return
        }
        silenceAll()
        speech.stop()
        panicWindowUntilMs = now + PANIC_WINDOW_MS
        publish()
        listener?.onPanic()
    }

    private fun speakAltAnswer(keyCode: Int) {
        val answer = AltInfoAnswers.answerFor(
            keyCode,
            AltInfoAnswers.Context(
                instrument = instrument,
                rootMidi = rootMidi,
                leftHandedTabla = leftHandedTabla,
                latchMode = latchMode,
                tablaTempoBpm = tablaTempoBpm,
                tablaTala = tablaTala,
                lastAnswer = lastAltAnswer,
            ),
        ) ?: return
        if (keyCode != KeyEvent.KEYCODE_R) lastAltAnswer = answer
        speech.speakAltAnswer(answer)
    }

    private fun silenceAll() {
        audio.stopAll()
        held.clear()
        latched.clear()
        sustained.clear()
        guitarRinging.clear()
        bendVoices.clear()
        expressionHeld = false
        switchArmedUntilMs = 0L
        // A still-held key does not restart sound: its repeats are ignored
        // and its key-up finds nothing tracked.
    }

    private fun defaultChord(definition: InstrumentDefinition): PlayableKey? =
        definition.keys.firstOrNull { it.chordDegree == "I" }
            ?: definition.keys.firstOrNull { it.isChordArm }

    private fun publish() {
        _state.value = PlayState(
            inPlayMode = inPlayMode,
            instrumentNumber = instrument.number,
            instrumentName = instrument.name,
            rootMidi = rootMidi,
            expressionHeld = expressionHeld,
            switchArmed = switchArmed(),
            leftHandedTabla = leftHandedTabla,
            latchMode = latchMode,
            pressedKeyCodes = held.keys.toSet(),
            latchedKeyCodes = latched.keys.toSet(),
            armedChordDegree = armedChord?.chordDegree,
        )
    }

    companion object {
        const val SWITCH_WINDOW_MS = 3_000L
        const val PANIC_WINDOW_MS = 1_000L

        private val SHARED_CODES: Set<Int> = setOf(
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DEL,
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
        )
    }
}
