package com.tactileband.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

/**
 * SoundPool implementation of [AudioEngine] (v1).
 *
 * Loads samples from `assets/sounds/<instrumentFolder>/<fileName>`.
 * IMPORTANT for the build: assets must stay uncompressed so
 * [android.content.res.AssetManager.openFd] works, i.e. in the app module
 * `androidResources { noCompress += listOf("ogg", "wav") }`.
 *
 * One SoundPool app-wide, 32 streams. All public methods are safe to call
 * from the main thread (the key path); loading is asynchronous inside
 * SoundPool and reported through [bankState].
 */
class SoundPoolAudioEngine(context: Context) : AudioEngine {

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val nextVoiceId = AtomicLong(1L)

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .build()

    private data class Voice(
        val handle: VoiceHandle,
        var streamId: Int = 0,          // 0 until a scheduled strum string actually starts
        val gain: Float,
        val priority: Int,
        val startedAtMs: Long = System.currentTimeMillis(),
        var pending: Runnable? = null,  // scheduled strum start
        var autoStop: Runnable? = null, // muted-strum damping
        var fade: Runnable? = null,
        var fadeIn: Runnable? = null,   // anti-click fade-in ramp
    )

    // sampleKey "folder/file" -> SoundPool soundId (0 = failed to load)
    private val soundIds = HashMap<String, Int>()
    private val pendingLoads = HashMap<Int, String>() // soundId -> sampleKey
    private val voices = HashMap<Long, Voice>()

    private var currentFolder: String? = null
    private var bankFiles: Set<String> = emptySet()
    private val failed = LinkedHashSet<String>()

    private val _bankState = MutableStateFlow(BankState())
    override val bankState: StateFlow<BankState> = _bankState.asStateFlow()

    @Volatile
    override var masterVolume: Float = 0.8f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyVolumes()
        }

    @Volatile
    private var speechDucked: Boolean = false

    @Volatile
    private var released: Boolean = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            val key = synchronized(this) { pendingLoads.remove(sampleId) }
            if (key != null) {
                synchronized(this) {
                    if (status != 0) {
                        soundIds[key] = 0
                        failed.add(key.substringAfter('/'))
                    }
                    publishBankStateLocked()
                }
            }
        }
    }

    override fun loadInstrument(instrumentFolder: String, fileNames: Collection<String>) {
        if (released) return
        synchronized(this) {
            currentFolder = instrumentFolder
            bankFiles = fileNames.toSet()
            // Keep failures of other banks out of this bank's report.
            failed.retainAll(bankFiles)
            for (file in bankFiles) {
                val key = "$instrumentFolder/$file"
                if ((soundIds[key] ?: 0) != 0) continue // retry previously failed loads
                val soundId = try {
                    appContext.assets.openFd("sounds/$key").use { afd ->
                        soundPool.load(afd, 1)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Sample missing or compressed in assets: sounds/$key", e)
                    0
                }
                soundIds[key] = soundId
                if (soundId == 0) failed.add(file) else pendingLoads[soundId] = key
            }
            publishBankStateLocked()
        }
    }

    override fun isLoaded(instrumentFolder: String, fileName: String): Boolean =
        synchronized(this) {
            val id = soundIds["$instrumentFolder/$fileName"] ?: 0
            id != 0 && !pendingLoads.containsKey(id)
        }

    override fun play(request: SampleRequest): VoiceHandle {
        if (released) return VoiceHandle.NONE
        val handle = VoiceHandle(nextVoiceId.getAndIncrement())
        val voice = Voice(handle, gain = request.gain.coerceIn(0f, 1f), priority = request.priority)
        synchronized(this) { voices[handle.id] = voice }
        if (!startVoice(voice, request)) {
            synchronized(this) { voices.remove(handle.id) }
            return VoiceHandle.NONE
        }
        return handle
    }

    override fun strum(strings: List<SampleRequest>, style: StrumStyle): List<VoiceHandle> {
        if (released || strings.isEmpty()) return emptyList()
        val handles = ArrayList<VoiceHandle>(strings.size)
        strings.forEachIndexed { index, request ->
            val handle = VoiceHandle(nextVoiceId.getAndIncrement())
            val voice = Voice(handle, gain = request.gain.coerceIn(0f, 1f), priority = request.priority)
            synchronized(this) { voices[handle.id] = voice }
            handles.add(handle)
            val start = Runnable {
                synchronized(this) { voice.pending = null }
                if (!startVoice(voice, request)) {
                    synchronized(this) { voices.remove(handle.id) }
                } else if (style == StrumStyle.MUTED) {
                    val damp = Runnable { stop(handle, fadeMs = 40L) }
                    synchronized(this) { voice.autoStop = damp }
                    handler.postDelayed(damp, MUTED_RING_MS)
                }
            }
            if (index == 0) {
                start.run()
            } else {
                synchronized(this) { voice.pending = start }
                handler.postDelayed(start, style.spacingMs * index)
            }
        }
        return handles
    }

    override fun stop(handle: VoiceHandle, fadeMs: Long) {
        val voice = synchronized(this) { voices[handle.id] } ?: return
        cancelScheduled(voice)
        val streamId = voice.streamId
        if (streamId == 0 || fadeMs <= 0L) {
            if (streamId != 0) soundPool.stop(streamId)
            synchronized(this) { voices.remove(handle.id) }
            return
        }
        // Short volume ramp: SoundPool has no per-stream fade.
        val steps = 6
        val stepMs = (fadeMs / steps).coerceAtLeast(5L)
        var step = 0
        val ramp = object : Runnable {
            override fun run() {
                step++
                if (step >= steps) {
                    soundPool.stop(streamId)
                    synchronized(this@SoundPoolAudioEngine) { voices.remove(handle.id) }
                } else {
                    val v = effectiveVolume(voice.gain) * (1f - step.toFloat() / steps)
                    soundPool.setVolume(streamId, v, v)
                    handler.postDelayed(this, stepMs)
                }
            }
        }
        synchronized(this) { voice.fade = ramp }
        handler.postDelayed(ramp, stepMs)
    }

    override fun stopAll() {
        val snapshot = synchronized(this) {
            val all = voices.values.toList()
            voices.clear()
            all
        }
        for (voice in snapshot) {
            cancelScheduled(voice)
            voice.fade?.let { handler.removeCallbacks(it) }
            voice.fadeIn?.let { handler.removeCallbacks(it) }
            if (voice.streamId != 0) soundPool.stop(voice.streamId)
        }
    }

    override fun setRate(handle: VoiceHandle, rate: Float) {
        val voice = synchronized(this) { voices[handle.id] } ?: return
        if (voice.streamId != 0) {
            soundPool.setRate(voice.streamId, rate.coerceIn(0.5f, 2.0f))
        }
    }

    override fun setSpeechDucked(ducked: Boolean) {
        if (speechDucked == ducked) return
        speechDucked = ducked
        applyVolumes()
    }

    override fun release() {
        if (released) return
        released = true
        stopAll()
        handler.removeCallbacksAndMessages(null)
        soundPool.release()
        synchronized(this) {
            soundIds.clear()
            pendingLoads.clear()
        }
        _bankState.value = BankState()
    }

    // --- internals -------------------------------------------------------

    private fun startVoice(voice: Voice, request: SampleRequest): Boolean {
        val soundId = synchronized(this) {
            val id = soundIds["${request.instrumentFolder}/${request.fileName}"] ?: 0
            if (id == 0 || pendingLoads.containsKey(id)) 0 else id
        }
        if (soundId == 0) return false
        val targetVolume = effectiveVolume(request.gain)
        val initialVolume = if (request.fadeInMs > 0L) targetVolume * 0.08f else targetVolume
        val streamId = soundPool.play(
            soundId, initialVolume, initialVolume, request.priority,
            if (request.loop) -1 else 0,
            request.rate.coerceIn(0.5f, 2.0f),
        )
        if (streamId == 0) return false
        synchronized(this) { voice.streamId = streamId }
        if (request.fadeInMs > 0L) {
            val steps = 3
            val stepMs = (request.fadeInMs / steps).coerceAtLeast(1L)
            var step = 0
            val rampIn = object : Runnable {
                override fun run() {
                    if (released) return
                    step++
                    val active = synchronized(this@SoundPoolAudioEngine) {
                        voices[voice.handle.id]?.streamId == streamId && voice.fade == null
                    }
                    if (!active) return
                    if (step >= steps) {
                        val v = effectiveVolume(voice.gain)
                        soundPool.setVolume(streamId, v, v)
                        synchronized(this@SoundPoolAudioEngine) { voice.fadeIn = null }
                    } else {
                        val fraction = step.toFloat() / steps
                        val v = effectiveVolume(voice.gain) * (0.08f + 0.92f * fraction)
                        soundPool.setVolume(streamId, v, v)
                        handler.postDelayed(this, stepMs)
                    }
                }
            }
            synchronized(this) { voice.fadeIn = rampIn }
            handler.postDelayed(rampIn, stepMs)
        }
        return true
    }

    override fun unloadOtherBanks(keepFolder: String) {
        if (released) return
        synchronized(this) {
            val prefix = "$keepFolder/"
            val toRemove = soundIds.keys.filter { !it.startsWith(prefix) }
            for (key in toRemove) {
                val id = soundIds.remove(key) ?: 0
                if (id != 0) {
                    pendingLoads.remove(id)
                    try {
                        soundPool.unload(id)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    private fun effectiveVolume(gain: Float): Float {
        val duck = if (speechDucked) DUCK_FACTOR else 1f
        return (masterVolume * gain.coerceIn(0f, 1f) * duck).coerceIn(0f, 1f)
    }

    private fun applyVolumes() {
        if (released) return
        val snapshot = synchronized(this) { voices.values.toList() }
        for (voice in snapshot) {
            if (voice.streamId != 0 && voice.fade == null) {
                val v = effectiveVolume(voice.gain)
                soundPool.setVolume(voice.streamId, v, v)
            }
        }
    }

    private fun cancelScheduled(voice: Voice) {
        voice.pending?.let { handler.removeCallbacks(it) }
        voice.autoStop?.let { handler.removeCallbacks(it) }
        voice.fadeIn?.let { handler.removeCallbacks(it) }
        synchronized(this) {
            voice.pending = null
            voice.autoStop = null
            voice.fadeIn = null
        }
    }

    private fun publishBankStateLocked() {
        val folder = currentFolder
        if (folder == null) {
            _bankState.value = BankState()
            return
        }
        var loaded = 0
        var loading = 0
        for (file in bankFiles) {
            val id = soundIds["$folder/$file"] ?: 0
            when {
                id == 0 -> Unit // failed, counted below
                pendingLoads.containsKey(id) -> loading++
                else -> loaded++
            }
        }
        _bankState.value = BankState(
            instrumentFolder = folder,
            totalSamples = bankFiles.size,
            loadedSamples = loaded,
            failedSamples = failed.filter { it in bankFiles }.sorted(),
            isLoading = loading > 0,
        )
    }

    companion object {
        private const val TAG = "TactileBandAudio"
        private const val MAX_STREAMS = 32
        private const val MUTED_RING_MS = 90L
        private const val DUCK_FACTOR = 0.3f
    }
}
