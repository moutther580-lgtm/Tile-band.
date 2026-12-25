package com.tactileband.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Log
import com.tactileband.app.data.NoteNames

/**
 * Background companion loops for practice (riyaz):
 * - Tanpura drone (`assets/sounds/extra/tanpura_C_pa_sa.ogg`), pitch-adjusted
 *   to the selected Sa root note (MIDI 60 = C4 recorded pitch).
 * - Tabla taal loop (`Keherwa`, `Dadra`, `Teentaal`) from bundled WAV loops.
 *
 * Uses MediaPlayer with dedicated separate volume levels so main instrument,
 * tanpura, and tabla loop can be mixed independently. Always stops cleanly on
 * Panic, Exit, AudioFocus loss, headphone unplug, and app close.
 */
class CompanionPlayer(context: Context) {

    enum class TanpuraTuning(val label: String, val assetPath: String) {
        PA_SA("Pa-Sa", "sounds/extra/tanpura_C_pa_sa.ogg"),
        MA_SA("Ma-Sa", "sounds/extra/tanpura_C_ma_sa.ogg"),
    }

    enum class TaalLoop(val label: String, val assetPath: String?) {
        OFF("Off", null),
        KEHERWA("Keherwa", "sounds/tabla/tabla_taal_keherwa_100bpm.ogg"),
        DADRA("Dadra", "sounds/tabla/tabla_taal_dadra_100bpm.ogg"),
        TEENTAAL("Teentaal", "sounds/tabla/tabla_taal_teen_taal_80bpm.ogg"),
        JHAPTAAL("Jhaptaal", "sounds/tabla/tabla_taal_jhaptaal_90bpm.ogg"),
        RUPAK("Rupak", "sounds/tabla/tabla_taal_rupak_90bpm.ogg"),
        EKTAAL("Ektaal", "sounds/tabla/tabla_taal_ektaal_80bpm.ogg"),
    }

    private val appContext = context.applicationContext
    private var tanpuraPlayer: MediaPlayer? = null
    private var tablaPlayer: MediaPlayer? = null

    @Volatile
    var tanpuraVolume: Float = 0.45f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyVolumes()
        }

    @Volatile
    var tablaLoopVolume: Float = 0.50f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyVolumes()
        }

    @Volatile
    private var ducked: Boolean = false

    fun setSpeechDucked(isDucked: Boolean) {
        if (ducked == isDucked) return
        ducked = isDucked
        applyVolumes()
    }

    fun startTanpura(rootMidi: Int, tuning: TanpuraTuning = TanpuraTuning.PA_SA) {
        stopTanpura()
        val player = createLoopingPlayer(tuning.assetPath) ?: return
        try {
            val semitonesFromC = Math.floorMod(rootMidi, 12).let { pc ->
                if (pc > 6) pc - 12 else pc
            }
            val pitch = NoteNames.rateForSemitones(semitonesFromC.toDouble()).coerceIn(0.65f, 1.5f)
            player.playbackParams = PlaybackParams().setPitch(pitch).setSpeed(1.0f)
        } catch (e: Exception) {
            Log.w(TAG, "Tanpura pitch adjustment skipped; playing default C", e)
        }
        tanpuraPlayer = player
        applyVolumes()
        try {
            player.start()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start tanpura drone", e)
            stopTanpura()
        }
    }

    fun stopTanpura() {
        val player = tanpuraPlayer ?: return
        tanpuraPlayer = null
        try {
            if (player.isPlaying) player.stop()
        } catch (_: Exception) {
        }
        try {
            player.release()
        } catch (_: Exception) {
        }
    }

    fun startTablaLoop(taal: TaalLoop) {
        stopTablaLoop()
        val assetPath = taal.assetPath ?: return
        val player = createLoopingPlayer(assetPath) ?: return
        tablaPlayer = player
        applyVolumes()
        try {
            player.start()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start tabla loop ${taal.label}", e)
            stopTablaLoop()
        }
    }

    fun stopTablaLoop() {
        val player = tablaPlayer ?: return
        tablaPlayer = null
        try {
            if (player.isPlaying) player.stop()
        } catch (_: Exception) {
        }
        try {
            player.release()
        } catch (_: Exception) {
        }
    }

    fun stopAll() {
        stopTanpura()
        stopTablaLoop()
    }

    fun release() {
        stopAll()
    }

    private fun applyVolumes() {
        val duck = if (ducked) DUCK_FACTOR else 1f
        val tVol = (tanpuraVolume * duck).coerceIn(0f, 1f)
        val bVol = (tablaLoopVolume * duck).coerceIn(0f, 1f)
        try {
            tanpuraPlayer?.setVolume(tVol, tVol)
        } catch (_: Exception) {
        }
        try {
            tablaPlayer?.setVolume(bVol, bVol)
        } catch (_: Exception) {
        }
    }

    private fun createLoopingPlayer(assetPath: String): MediaPlayer? {
        return try {
            val afd = appContext.assets.openFd(assetPath)
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not prepare companion loop: $assetPath", e)
            null
        }
    }

    companion object {
        private const val TAG = "TactileBandCompanion"
        private const val DUCK_FACTOR = 0.35f
    }
}
