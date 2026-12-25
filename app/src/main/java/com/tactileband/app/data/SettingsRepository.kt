package com.tactileband.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Persisted settings (docs/02 Section 14, docs/04 Sections 4.2, 5.2, 9.2).
 * DataStore Preferences only; nothing personal, no usage history.
 * Every read validates and clamps field by field: one bad value never
 * wipes the rest, and a corrupt file falls back to defaults.
 */
data class AppSettings(
    val onboardingCompleted: Boolean = false,
    /** Permanent instrument number 1-9 (1 Harmonium .. 4 Guitar). */
    val lastInstrumentNumber: Int = 1,
    val masterVolume: Float = 0.8f,
    /** Root Sa as MIDI note; default middle C (60), bounded C3..C5. Octave derives from it. */
    val rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
    val leftHandedTabla: Boolean = false,
    val latchMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val keepScreenOnInPlay: Boolean = false,
    val showTouchKeys: Boolean = true,
    val bluetoothAudioWarning: Boolean = true,
    val speakKeyNamesInKeyboardCheck: Boolean = false,
    /** App TTS rate, system voice respected; clamped 0.5..2.0. */
    val speechRate: Float = 1.0f,
    /** Tabla theka tempo for Alt+T; clamped 40..200 BPM. */
    val tablaTempoBpm: Int = 100,
    val tablaTala: String = "Keherwa",
)

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun update(transform: (AppSettings) -> AppSettings)
    suspend fun setOnboardingCompleted(value: Boolean)
    suspend fun setLastInstrumentNumber(number: Int)
    suspend fun setMasterVolume(value: Float)
    suspend fun setRootMidi(midi: Int)
    suspend fun setLeftHandedTabla(value: Boolean)
    suspend fun setLatchMode(value: Boolean)
    suspend fun setHapticsEnabled(value: Boolean)
    suspend fun setKeepScreenOnInPlay(value: Boolean)
    suspend fun setShowTouchKeys(value: Boolean)
    suspend fun setBluetoothAudioWarning(value: Boolean)
    suspend fun setSpeakKeyNamesInKeyboardCheck(value: Boolean)
    suspend fun setSpeechRate(value: Float)
    suspend fun setTablaTempo(bpm: Int, tala: String)
}

private val Context.tactileBandDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tactileband_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class DataStoreSettingsRepository(context: Context) : SettingsRepository {

    private val dataStore = context.applicationContext.tactileBandDataStore

    private object Keys {
        val ONBOARDING = booleanPreferencesKey("onboarding_completed")
        val LAST_INSTRUMENT = intPreferencesKey("last_instrument_number")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val ROOT_MIDI = intPreferencesKey("root_midi")
        val LEFT_HANDED_TABLA = booleanPreferencesKey("left_handed_tabla")
        val LATCH_MODE = booleanPreferencesKey("latch_mode")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on_in_play")
        val SHOW_TOUCH_KEYS = booleanPreferencesKey("show_touch_keys")
        val BLUETOOTH_WARNING = booleanPreferencesKey("bluetooth_audio_warning")
        val SPEAK_KEY_NAMES = booleanPreferencesKey("speak_key_names_in_keyboard_check")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val TABLA_TEMPO_BPM = intPreferencesKey("tabla_tempo_bpm")
        val TABLA_TALA = stringPreferencesKey("tabla_tala")
    }

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> prefs.toSettings() }

    private fun Preferences.toSettings(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            onboardingCompleted = this[Keys.ONBOARDING] ?: d.onboardingCompleted,
            lastInstrumentNumber = (this[Keys.LAST_INSTRUMENT] ?: d.lastInstrumentNumber)
                .coerceIn(1, 9),
            masterVolume = (this[Keys.MASTER_VOLUME] ?: d.masterVolume).coerceIn(0f, 1f),
            rootMidi = NoteNames.clampRoot(this[Keys.ROOT_MIDI] ?: d.rootMidi),
            leftHandedTabla = this[Keys.LEFT_HANDED_TABLA] ?: d.leftHandedTabla,
            latchMode = this[Keys.LATCH_MODE] ?: d.latchMode,
            hapticsEnabled = this[Keys.HAPTICS] ?: d.hapticsEnabled,
            keepScreenOnInPlay = this[Keys.KEEP_SCREEN_ON] ?: d.keepScreenOnInPlay,
            showTouchKeys = this[Keys.SHOW_TOUCH_KEYS] ?: d.showTouchKeys,
            bluetoothAudioWarning = this[Keys.BLUETOOTH_WARNING] ?: d.bluetoothAudioWarning,
            speakKeyNamesInKeyboardCheck = this[Keys.SPEAK_KEY_NAMES]
                ?: d.speakKeyNamesInKeyboardCheck,
            speechRate = (this[Keys.SPEECH_RATE] ?: d.speechRate).coerceIn(0.5f, 2.0f),
            tablaTempoBpm = (this[Keys.TABLA_TEMPO_BPM] ?: d.tablaTempoBpm).coerceIn(40, 200),
            tablaTala = this[Keys.TABLA_TALA]?.takeIf { it.isNotBlank() } ?: d.tablaTala,
        )
    }

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { prefs ->
            val next = transform(prefs.toSettings())
            prefs[Keys.ONBOARDING] = next.onboardingCompleted
            prefs[Keys.LAST_INSTRUMENT] = next.lastInstrumentNumber.coerceIn(1, 9)
            prefs[Keys.MASTER_VOLUME] = next.masterVolume.coerceIn(0f, 1f)
            prefs[Keys.ROOT_MIDI] = NoteNames.clampRoot(next.rootMidi)
            prefs[Keys.LEFT_HANDED_TABLA] = next.leftHandedTabla
            prefs[Keys.LATCH_MODE] = next.latchMode
            prefs[Keys.HAPTICS] = next.hapticsEnabled
            prefs[Keys.KEEP_SCREEN_ON] = next.keepScreenOnInPlay
            prefs[Keys.SHOW_TOUCH_KEYS] = next.showTouchKeys
            prefs[Keys.BLUETOOTH_WARNING] = next.bluetoothAudioWarning
            prefs[Keys.SPEAK_KEY_NAMES] = next.speakKeyNamesInKeyboardCheck
            prefs[Keys.SPEECH_RATE] = next.speechRate.coerceIn(0.5f, 2.0f)
            prefs[Keys.TABLA_TEMPO_BPM] = next.tablaTempoBpm.coerceIn(40, 200)
            prefs[Keys.TABLA_TALA] = next.tablaTala
        }
    }

    override suspend fun setOnboardingCompleted(value: Boolean) =
        update { it.copy(onboardingCompleted = value) }

    override suspend fun setLastInstrumentNumber(number: Int) =
        update { it.copy(lastInstrumentNumber = number) }

    override suspend fun setMasterVolume(value: Float) =
        update { it.copy(masterVolume = value) }

    override suspend fun setRootMidi(midi: Int) =
        update { it.copy(rootMidi = midi) }

    override suspend fun setLeftHandedTabla(value: Boolean) =
        update { it.copy(leftHandedTabla = value) }

    override suspend fun setLatchMode(value: Boolean) =
        update { it.copy(latchMode = value) }

    override suspend fun setHapticsEnabled(value: Boolean) =
        update { it.copy(hapticsEnabled = value) }

    override suspend fun setKeepScreenOnInPlay(value: Boolean) =
        update { it.copy(keepScreenOnInPlay = value) }

    override suspend fun setShowTouchKeys(value: Boolean) =
        update { it.copy(showTouchKeys = value) }

    override suspend fun setBluetoothAudioWarning(value: Boolean) =
        update { it.copy(bluetoothAudioWarning = value) }

    override suspend fun setSpeakKeyNamesInKeyboardCheck(value: Boolean) =
        update { it.copy(speakKeyNamesInKeyboardCheck = value) }

    override suspend fun setSpeechRate(value: Float) =
        update { it.copy(speechRate = value) }

    override suspend fun setTablaTempo(bpm: Int, tala: String) =
        update { it.copy(tablaTempoBpm = bpm, tablaTala = tala) }
}
