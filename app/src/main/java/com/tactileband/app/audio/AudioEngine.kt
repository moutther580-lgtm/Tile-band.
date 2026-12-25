package com.tactileband.app.audio

import kotlinx.coroutines.flow.StateFlow

/**
 * Audio-engine contract (docs/02_ARCHITECTURE.md Section 12).
 * SoundPool implements this in v1; Oboe may replace it later behind the
 * same interface. Callers never see SoundPool stream ids.
 *
 * Samples live in `assets/sounds/<instrumentFolder>/<fileName>`.
 * The key-press path ([play], [stop], [stopAll]) never does disk work:
 * banks are loaded ahead of time with [loadInstrument].
 */

/** Opaque handle for one sounding (or scheduled) voice. */
@JvmInline
value class VoiceHandle(val id: Long) {
    companion object { val NONE = VoiceHandle(-1L) }
}

/** One sample to play, resolved by the data layer from a key map. */
data class SampleRequest(
    val instrumentFolder: String,
    val fileName: String,
    /** Playback rate; 1.0 = recorded pitch. Musical shifting stays within a few semitones. */
    val rate: Float = 1.0f,
    /** Loop the whole sample (harmonium sustain derivatives are loop-prepared). */
    val loop: Boolean = false,
    /** Per-voice gain 0..1, multiplied by master volume. */
    val gain: Float = 1.0f,
    /** Higher wins when voices must be stolen. Held/latched notes use high priority. */
    val priority: Int = 1,
    /** Short anti-click fade-in ramp in milliseconds (0 = instant attack). */
    val fadeInMs: Long = 0L,
)

enum class StrumStyle(val spacingMs: Long) {
    DOWNSTROKE(12L),   // low to high
    UPSTROKE(12L),     // high to low; caller passes strings already reversed
    ARPEGGIO(90L),     // low to high
    MUTED(12L),        // short damped stroke, auto-stopped by the engine
}

/** Loading state of one instrument bank. Partial failure still plays loaded notes. */
data class BankState(
    val instrumentFolder: String? = null,
    val totalSamples: Int = 0,
    val loadedSamples: Int = 0,
    val failedSamples: List<String> = emptyList(),
    val isLoading: Boolean = false,
) {
    val isReady: Boolean get() = instrumentFolder != null && !isLoading && loadedSamples > 0
    val isComplete: Boolean get() = isReady && failedSamples.isEmpty()
}

interface AudioEngine {
    val bankState: StateFlow<BankState>

    /** Master volume 0..1, clamped. Applies to sounding voices immediately. */
    var masterVolume: Float

    /**
     * Load (decode) every file of one instrument bank from
     * `assets/sounds/<instrumentFolder>/`. Safe to call repeatedly and for
     * the next instrument while the current one plays; already-loaded
     * samples are kept. Missing/corrupt files are recorded in [bankState],
     * never crash.
     */
    fun loadInstrument(instrumentFolder: String, fileNames: Collection<String>)

    fun isLoaded(instrumentFolder: String, fileName: String): Boolean

    /**
     * Start one voice. Returns [VoiceHandle.NONE] if the sample is not
     * loaded (a silent note, never a crash). Unknown samples are a no-op.
     */
    fun play(request: SampleRequest): VoiceHandle

    /**
     * Schedule a strum as one atomic command: [strings] in playing order,
     * [StrumStyle.spacingMs] apart. [StrumStyle.MUTED] voices are damped
     * automatically shortly after they start.
     */
    fun strum(strings: List<SampleRequest>, style: StrumStyle): List<VoiceHandle>

    /** Stop one voice, with a short anti-click fade when [fadeMs] > 0. Safe no-op if finished. */
    fun stop(handle: VoiceHandle, fadeMs: Long = 0L)

    /** Panic: stop every voice and cancel every scheduled strum immediately. Always succeeds. */
    fun stopAll()

    /** Change a sounding voice's playback rate (tabla bayan bend). Clamped to SoundPool range. */
    fun setRate(handle: VoiceHandle, rate: Float)

    /** Duck instrument audio while an Alt info answer speaks; restore with false. */
    fun setSpeechDucked(ducked: Boolean)

    /** Unload samples from other instrument folders to keep RAM low on budget phones. */
    fun unloadOtherBanks(keepFolder: String) {}

    /** Free all native/pool resources. Engine must be re-created (or re-loaded) before reuse. */
    fun release()
}
