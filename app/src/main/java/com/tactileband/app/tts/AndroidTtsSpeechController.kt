package com.tactileband.app.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

/**
 * Android TextToSpeech implementation of [SpeechController].
 *
 * - Initialises asynchronously; an utterance requested before init
 *   completes (typically the Start Playing prompt) is held as the single
 *   pending utterance and spoken on ready, never dropped, never queued
 *   behind stale text.
 * - Every speak flushes: a new Alt answer replaces the old one.
 * - English UI; falls back to the device default voice if English data
 *   is missing. TTS failure never blocks playing.
 */
class AndroidTtsSpeechController(context: Context) : SpeechController {

    private val _isReady = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    override var onSpeakingChanged: ((Boolean) -> Unit)? = null

    private val utteranceCounter = AtomicLong(0L)
    private var speechRate: Float = 1.0f
    private var pendingUtterance: String? = null
    private var shutDown: Boolean = false

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            configureLanguage()
            tts.setSpeechRate(speechRate)
            _isReady.value = true
            pendingUtterance?.let { text ->
                pendingUtterance = null
                speakNow(text)
            }
        } else {
            Log.w(TAG, "TextToSpeech init failed with status $status; app speech unavailable")
            pendingUtterance = null
        }
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakingChanged?.invoke(true)
            }

            override fun onDone(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }

            @Deprecated("Deprecated in Android")
            override fun onError(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onSpeakingChanged?.invoke(false)
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                onSpeakingChanged?.invoke(false)
            }
        })
    }

    override fun speakStartPlaying() = speak(SpeechPhrases.START_PLAYING)

    override fun speakExitPlayMode() = speak(SpeechPhrases.EXIT_PLAY_MODE)

    override fun speakInstrumentName(name: String) = speak(name)

    override fun speakAltAnswer(text: String) = speak(text)

    override fun speakKeyboardCheck(text: String) = speak(text)

    override fun stop() {
        pendingUtterance = null
        if (!shutDown) tts.stop()
        onSpeakingChanged?.invoke(false)
    }

    override fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 2.0f)
        if (_isReady.value && !shutDown) tts.setSpeechRate(speechRate)
    }

    override fun shutdown() {
        if (shutDown) return
        shutDown = true
        pendingUtterance = null
        tts.stop()
        tts.shutdown()
        _isReady.value = false
    }

    private fun speak(text: String) {
        if (shutDown || text.isBlank()) return
        if (!_isReady.value) {
            // Hold only the newest utterance until the engine is ready.
            pendingUtterance = text
            return
        }
        speakNow(text)
    }

    private fun speakNow(text: String) {
        val id = "tactileband-${utteranceCounter.incrementAndGet()}"
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        // QUEUE_FLUSH: replace, never queue stale announcements.
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, id)
    }

    private fun configureLanguage() {
        val result = tts.setLanguage(Locale.ENGLISH)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "English TTS voice unavailable; using device default voice")
            tts.language = Locale.getDefault()
        }
    }

    companion object {
        private const val TAG = "TactileBandTts"
    }
}
