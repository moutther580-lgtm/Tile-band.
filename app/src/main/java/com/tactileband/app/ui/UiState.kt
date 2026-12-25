package com.tactileband.app.ui

/**
 * Plain UI state for TactileBand. The parent (MainActivity / view-model layer)
 * owns persistence, audio and physical-keyboard handling and passes these
 * values in; screens report changes back through lambdas only.
 * No accounts, advertising or monetisation state exists anywhere in the UI.
 */

/** Instruments in the locked Home order: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar. */
enum class Instrument(val number: Int, val displayName: String) {
    HARMONIUM(1, "Harmonium"),
    TABLA(2, "Tabla"),
    PIANO(3, "Piano"),
    GUITAR(4, "Guitar"),
}

/** Drawer destinations in the locked order. About & Credits is always last. */
enum class DrawerDestination(val label: String, val spokenLabel: String) {
    HOME("Home", "Home"),
    SETTINGS("Settings", "Settings"),
    KEYBOARD_CHECK("Keyboard Check", "Keyboard Check, test your keyboard keys"),
    KEY_GUIDE("Key Guide (ASDF - JKL;)", "Key Guide, A S D F, J K L semicolon"),
    ABOUT_CREDITS("About & Credits", "About and Credits"),
}

/** Locked status wording shown on Home, Settings, Setup and info screens. */
enum class KeyboardStatus(val label: String, val spokenLabel: String) {
    CONNECTED("Keyboard Connected", "Keyboard Connected"),
    TOUCH_MODE(
        "Touch Mode",
        "Touch Mode, external keyboard not connected, touch playing is available",
    ),
}

enum class LoadState { READY, LOADING, ERROR, NO_AUDIO }

enum class TouchSensitivity(val label: String) { LOW("Low"), MEDIUM("Medium"), HIGH("High") }

enum class OctaveRange(val label: String) { LOWER("Lower"), MIDDLE("Middle"), HIGHER("Higher") }

enum class RingLength(val label: String) { SHORT("Short"), MEDIUM("Medium"), LONG("Long") }

enum class ReverbAmount(val label: String) {
    OFF("Off"), SMALL_ROOM("Small Room"), HALL("Hall")
}

enum class GuitarPlayStyle(val label: String) { STRINGS("Strings"), CHORDS("Chords") }

enum class GuitarTuning(val label: String) {
    STANDARD("Standard"), DROP_D("Drop D"), OPEN_G("Open G")
}

enum class StrumDirection(val label: String) {
    DOWN("Down"), UP("Up"), ALTERNATE("Alternate")
}

enum class TouchResponse(val label: String) { SOFT("Soft"), NORMAL("Normal"), FIRM("Firm") }

enum class TablaLoopOption(val label: String) {
    OFF("Off"),
    KEHERWA("Keherwa"),
    DADRA("Dadra"),
    TEENTAAL("Teentaal"),
    JHAPTAAL("Jhaptaal"),
    RUPAK("Rupak"),
    EKTAAL("Ektaal"),
}

enum class TanpuraTuningOption(val label: String) {
    PA_SA("Pa-Sa"),
    MA_SA("Ma-Sa"),
}

/** Settings screen state. Defaults follow the locked UI specification. */
data class SettingsUiState(
    val keyboardStatus: KeyboardStatus = KeyboardStatus.TOUCH_MODE,
    // Audio
    val masterVolume: Int = 80,
    val muteWelcomeChord: Boolean = false,
    val lowLatencyMode: Boolean = true,
    val lowLatencyAvailable: Boolean = true,
    val wiredHeadphonesWarning: Boolean = true,
    val bluetoothAudioConnected: Boolean = false,
    // Accessibility
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val vibrationFeedback: Boolean = true,
    val focusHighlight: Boolean = true,
    val keepScreenAwakeInPlayMode: Boolean = true,
    // Keyboard
    val altShortcuts: Boolean = true,
    val keyRepeat: Boolean = false,
    val announcePressedKeysInKeyboardCheck: Boolean = true,
    // Play and instruments
    val leftHandedTabla: Boolean = false,
    val latchMode: Boolean = false,
    val touchSensitivity: TouchSensitivity = TouchSensitivity.MEDIUM,
)

/** Per-instrument setup. Fields not used by an instrument are ignored by its screen. */
data class InstrumentSetupUiState(
    val instrument: Instrument,
    val keyboardStatus: KeyboardStatus = KeyboardStatus.TOUCH_MODE,
    val loadState: LoadState = LoadState.READY,
    /** e.g. Bluetooth latency warning; null hides the audio-route line. */
    val audioRouteMessage: String? = null,
    val savedMessage: String = "Setup saved automatically",
    val instrumentVolume: Int = 80,
    val latchMode: Boolean = false,
    // Harmonium
    val baseNoteSa: String = "C",
    val octave: OctaveRange = OctaveRange.MIDDLE,
    val drone: Boolean = false,
    val coupler: Boolean = false,
    val bellowsSustain: RingLength = RingLength.MEDIUM,
    // Background companion loops (Riyaz) and separate mixer volumes
    val tanpuraTuning: TanpuraTuningOption = TanpuraTuningOption.PA_SA,
    val tablaLoop: TablaLoopOption = TablaLoopOption.OFF,
    val tanpuraVolume: Int = 45,
    val tablaLoopVolume: Int = 50,
    // Tabla (leftHandedTabla is the same setting as in Settings; keep in sync)
    val leftHandedTabla: Boolean = false,
    val tablaTuning: String = "C",
    // Piano
    val pianoSustain: RingLength = RingLength.MEDIUM,
    val touchResponse: TouchResponse = TouchResponse.NORMAL,
    // Guitar
    val guitarPlayStyle: GuitarPlayStyle = GuitarPlayStyle.STRINGS,
    val guitarTuning: GuitarTuning = GuitarTuning.STANDARD,
    val capo: Int = 0,
    val strumDirection: StrumDirection = StrumDirection.ALTERNATE,
    // Shared
    val reverb: ReverbAmount = ReverbAmount.SMALL_ROOM,
)

data class HomeUiState(
    val keyboardStatus: KeyboardStatus = KeyboardStatus.TOUCH_MODE,
    /** Secondary loading/error state per instrument row; missing means ready. */
    val instrumentLoadStates: Map<Instrument, LoadState> = emptyMap(),
)

/** One touch key / pad in Play Mode. */
data class PlayKeyUiState(
    val id: String,
    /** Visible label, e.g. "Sa", "Tun", "C sharp". */
    val label: String,
    /** Physical keyboard key label, e.g. "A" or ";"; null = touch only. */
    val keyboardKey: String? = null,
    /** Spoken description without latched state, e.g. "Sa, keyboard key A". */
    val spokenLabel: String,
    val isActive: Boolean = false,
    val isLatched: Boolean = false,
    /** Shorter/raised visual key (chromatic notes on harmonium and piano). */
    val isShortKey: Boolean = false,
) {
    val contentDescription: String
        get() = if (isLatched) "$spokenLabel, latched" else spokenLabel
}

enum class PlayLayout { KEYBOARD_STRIP, PAD_GRID, STRING_ROWS }

data class PlayModeUiState(
    val instrument: Instrument,
    val keys: List<PlayKeyUiState>,
    val layout: PlayLayout,
    val latchMode: Boolean = false,
    /** Bottom status line, e.g. "Touch Mode · Latch Off · Wired headphones". */
    val statusLine: String = "Touch Mode · Latch Off",
    /** e.g. "Middle octave, C4 to C5"; null hides range controls (tabla, guitar). */
    val rangeLabel: String? = null,
    val canOctaveDown: Boolean = true,
    val canOctaveUp: Boolean = true,
    /** Non-null replaces the playing area with the sound-failure panel. */
    val errorMessage: String? = null,
)

data class KeyboardCheckUiState(
    val keyboardStatus: KeyboardStatus = KeyboardStatus.TOUCH_MODE,
    /** Home-row keys proven working: any of "A","S","D","F","J","K","L",";". */
    val testedKeys: Set<String> = emptySet(),
    /** Home-row keys held down right now. */
    val pressedKeys: Set<String> = emptySet(),
    /** e.g. "D", "Space, not a playing key", "Alt+R, read all status". */
    val lastKeyPressed: String? = null,
)

data class CreditUiState(val role: String, val name: String)

data class AboutCreditsUiState(
    val versionName: String = "1.0",
    val credits: List<CreditUiState> = emptyList(),
    val soundsAndLicencesText: String =
        "Instrument sounds are included with the app. Licence details are listed in Open-Source Licences.",
    val licencesAvailable: Boolean = true,
    /** Null omits the contact row entirely (never show a placeholder). */
    val contactLabel: String? = null,
)

/** The eight home-row playing keys, left hand then right hand. */
val HOME_ROW_KEYS: List<String> = listOf("A", "S", "D", "F", "J", "K", "L", ";")

fun spokenKeyboardKey(key: String): String = if (key == ";") "semicolon" else key

/**
 * Default touch keys per instrument, following the locked home-row mapping
 * (A S D F — J K L ;). Parent may pass its own list instead, e.g. to reflect
 * capo-transposed chord names.
 */
fun defaultPlayKeys(
    instrument: Instrument,
    leftHandedTabla: Boolean = false,
    guitarPlayStyle: GuitarPlayStyle = GuitarPlayStyle.STRINGS,
): List<PlayKeyUiState> = when (instrument) {
    Instrument.HARMONIUM -> listOf(
        key("sa", "Sa", "A"), key("re-flat", "re", "W", short = true),
        key("re", "Re", "S"), key("ga-flat", "ga", "E", short = true),
        key("ga", "Ga", "D"), key("ma", "Ma", "F"),
        key("ma-sharp", "ma", "T", short = true), key("pa", "Pa", "J"),
        key("dha-flat", "dha", "U", short = true), key("dha", "Dha", "K"),
        key("ni-flat", "ni", "I", short = true), key("ni", "Ni", "L"),
        PlayKeyUiState("sa-upper", "Sa (upper)", ";", "Sa upper, keyboard key semicolon"),
    )
    Instrument.PIANO -> listOf(
        key("c", "C", "A"),
        PlayKeyUiState("c-sharp", "C#", "W", "C sharp, D flat, keyboard key W", isShortKey = true),
        key("d", "D", "S"),
        PlayKeyUiState("d-sharp", "D#", "E", "D sharp, E flat, keyboard key E", isShortKey = true),
        key("e", "E", "D"), key("f", "F", "F"),
        PlayKeyUiState("f-sharp", "F#", "T", "F sharp, G flat, keyboard key T", isShortKey = true),
        key("g", "G", "J"),
        PlayKeyUiState("g-sharp", "G#", "U", "G sharp, A flat, keyboard key U", isShortKey = true),
        key("a", "A", "K"),
        PlayKeyUiState("a-sharp", "A#", "I", "A sharp, B flat, keyboard key I", isShortKey = true),
        key("b", "B", "L"),
        PlayKeyUiState("c-upper", "C (upper)", ";", "C upper, keyboard key semicolon"),
    )
    Instrument.TABLA -> {
        val suffix = if (leftHandedTabla) ", left-handed layout" else ""
        // Engine map (single source in InstrumentDefinitions): F Ge, D Ke,
        // G Dha, H Dhin, J Na, K Tin, L Tun, U Te, I Re, O TiTa.
        // Left-handed mirrors left/right hands.
        if (!leftHandedTabla) listOf(
            tablaKey("Ke", "bayan", "D", suffix), tablaKey("Ge", "bayan", "F", suffix),
            tablaKey("Dha", "both hands", "G", suffix), tablaKey("Dhin", "both hands", "H", suffix),
            tablaKey("Na", "dayan", "J", suffix), tablaKey("Tin", "dayan", "K", suffix),
            tablaKey("Tun", "dayan", "L", suffix), tablaKey("Te", "dayan", "U", suffix),
            tablaKey("Re", "dayan", "I", suffix), tablaKey("TiTa", "dayan", "O", suffix),
        ) else listOf(
            // Mirror of engine TABLA_MIRROR: Ge J, Ke K, Na F, Tin D, Tun S,
            // Dha H, Dhin G, Te R, Re E, TiTa W.
            tablaKey("Tin", "dayan", "D", suffix), tablaKey("Na", "dayan", "F", suffix),
            tablaKey("Dhin", "both hands", "G", suffix), tablaKey("Dha", "both hands", "H", suffix),
            tablaKey("Ge", "bayan", "J", suffix), tablaKey("Ke", "bayan", "K", suffix),
            tablaKey("Tun", "dayan", "S", suffix), tablaKey("Te", "dayan", "R", suffix),
            tablaKey("Re", "dayan", "E", suffix), tablaKey("TiTa", "dayan", "W", suffix),
        )
    }
    Instrument.GUITAR -> listOf(
        chord("vi", "A", "Chord six, select then strum"),
        chord("V", "S", "Chord five, select then strum"),
        chord("IV", "D", "Chord four, select then strum"),
        chord("I", "F", "Chord one, select then strum"),
        chord("vii dim", "Q", "Chord seven diminished, select then strum"),
        chord("bVII", "W", "Flat seven chord, select then strum"),
        chord("iii", "E", "Chord three, select then strum"),
        chord("ii", "R", "Chord two, select then strum"),
        PlayKeyUiState("strum-down", "Downstroke", "J", "Downstroke, keyboard key J"),
        PlayKeyUiState("strum-up", "Upstroke", "K", "Upstroke, keyboard key K"),
        PlayKeyUiState("arpeggio", "Arpeggio", "L", "Arpeggio, keyboard key L"),
        PlayKeyUiState("muted", "Muted strum", ";", "Muted strum, keyboard key semicolon"),
    )
}

fun defaultPlayLayout(
    instrument: Instrument,
    guitarPlayStyle: GuitarPlayStyle = GuitarPlayStyle.STRINGS,
): PlayLayout = when (instrument) {
    Instrument.HARMONIUM, Instrument.PIANO -> PlayLayout.KEYBOARD_STRIP
    Instrument.TABLA -> PlayLayout.PAD_GRID
    Instrument.GUITAR -> PlayLayout.PAD_GRID
}

private fun key(id: String, label: String, keyboardKey: String?, short: Boolean = false) =
    PlayKeyUiState(
        id = id,
        label = label,
        keyboardKey = keyboardKey,
        spokenLabel = if (keyboardKey != null) {
            "$label, keyboard key ${spokenKeyboardKey(keyboardKey)}"
        } else {
            "$label, touch only in home-row layout"
        },
        isShortKey = short,
    )

private fun tablaKey(bol: String, side: String, keyboardKey: String, suffix: String) =
    PlayKeyUiState(
        id = "tabla-${bol.lowercase()}",
        label = bol,
        keyboardKey = keyboardKey,
        spokenLabel = "$bol, $side, keyboard key ${spokenKeyboardKey(keyboardKey)}$suffix",
    )

private fun chord(label: String, keyboardKey: String, spoken: String) =
    PlayKeyUiState(
        id = "chord-${label.lowercase()}",
        label = label,
        keyboardKey = keyboardKey,
        spokenLabel = "$spoken, keyboard key ${spokenKeyboardKey(keyboardKey)}",
    )
