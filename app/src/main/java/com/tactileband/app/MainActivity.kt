package com.tactileband.app

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.tactileband.app.audio.SoundPoolAudioEngine
import com.tactileband.app.data.*
import com.tactileband.app.input.KeyEventRouter
import com.tactileband.app.input.KeyboardCheckDescriber
import com.tactileband.app.input.PhysicalKey
import com.tactileband.app.tts.AndroidTtsSpeechController
import com.tactileband.app.ui.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var registry: InstrumentRegistry
    private lateinit var audio: SoundPoolAudioEngine
    private lateinit var speech: AndroidTtsSpeechController
    private lateinit var settingsRepo: DataStoreSettingsRepository
    private lateinit var router: KeyEventRouter

    private var exitCallback: (() -> Unit)? = null
    private var instrumentCallback: ((Int) -> Unit)? = null
    private var rootChangedCallback: ((Int) -> Unit)? = null
    private var keyboardCheckKeyCallback: ((KeyEvent) -> Boolean)? = null
    private var keyboardConnectedCallback: (() -> Unit)? = null
    private var inPlayModeUi = false
    private var inKeyboardCheckUi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        registry = InstrumentRegistry(
            listOf(HarmoniumDefinition, TablaDefinition, PianoDefinition, GuitarDefinition)
        )
        audio = SoundPoolAudioEngine(this)
        speech = AndroidTtsSpeechController(this)
        settingsRepo = DataStoreSettingsRepository(this)
        router = KeyEventRouter(registry, audio, speech)

        router.listener = object : KeyEventRouter.Listener {
            override fun onExitPlayMode(announced: Boolean) {
                inPlayModeUi = false
                applyKeepScreenOn(false)
                exitCallback?.invoke()
            }

            override fun onInstrumentSwitched(definition: InstrumentDefinition) {
                instrumentCallback?.invoke(definition.number)
                activityScope.launch {
                    settingsRepo.setLastInstrumentNumber(definition.number)
                }
            }

            override fun onRootChanged(rootMidi: Int) {
                rootChangedCallback?.invoke(rootMidi)
                activityScope.launch {
                    settingsRepo.setRootMidi(rootMidi)
                }
            }
        }

        setContent {
            var screen by remember { mutableStateOf("splash") }
            var drawer by remember { mutableStateOf(false) }
            var onboardingDone by remember { mutableStateOf(false) }
            var instrument by remember { mutableStateOf(Instrument.HARMONIUM) }
            var settings by remember { mutableStateOf(SettingsUiState()) }
            var setup by remember { mutableStateOf(InstrumentSetupUiState(instrument)) }
            var keyboardStatus by remember { mutableStateOf(KeyboardStatus.TOUCH_MODE) }
            var rootMidi by remember { mutableIntStateOf(NoteNames.DEFAULT_ROOT_MIDI) }
            var tablaTempoBpm by remember { mutableIntStateOf(100) }
            var tablaTala by remember { mutableStateOf("Keherwa") }
            var keyboardCheckState by remember { mutableStateOf(KeyboardCheckUiState()) }
            val routerState by router.state.collectAsState()

            // Load persisted settings from DataStore on startup.
            LaunchedEffect(Unit) {
                val saved = settingsRepo.settings.first()
                onboardingDone = saved.onboardingCompleted
                rootMidi = NoteNames.clampRoot(saved.rootMidi)
                tablaTempoBpm = saved.tablaTempoBpm
                tablaTala = saved.tablaTala
                Instrument.entries.firstOrNull { it.number == saved.lastInstrumentNumber }?.let {
                    instrument = it
                }
                settings = settings.copy(
                    masterVolume = (saved.masterVolume * 100f).toInt().coerceIn(0, 100),
                    leftHandedTabla = saved.leftHandedTabla,
                    latchMode = saved.latchMode,
                    vibrationFeedback = saved.hapticsEnabled,
                    keepScreenAwakeInPlayMode = saved.keepScreenOnInPlay,
                    wiredHeadphonesWarning = saved.bluetoothAudioWarning,
                    announcePressedKeysInKeyboardCheck = saved.speakKeyNamesInKeyboardCheck,
                )
                setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus)
            }

            fun persistSettings(next: SettingsUiState) {
                settings = next
                router.setMasterVolume(next.masterVolume / 100f)
                router.setLatchMode(next.latchMode)
                activityScope.launch {
                    settingsRepo.update {
                        it.copy(
                            masterVolume = (next.masterVolume / 100f).coerceIn(0f, 1f),
                            leftHandedTabla = next.leftHandedTabla,
                            latchMode = next.latchMode,
                            hapticsEnabled = next.vibrationFeedback,
                            keepScreenOnInPlay = next.keepScreenAwakeInPlayMode,
                            bluetoothAudioWarning = next.wiredHeadphonesWarning,
                            speakKeyNamesInKeyboardCheck = next.announcePressedKeysInKeyboardCheck,
                        )
                    }
                }
            }

            exitCallback = { screen = "setup" }
            instrumentCallback = { number ->
                Instrument.entries.firstOrNull { it.number == number }?.let {
                    instrument = it
                    setup = setupFromRoot(it, rootMidi, settings, keyboardStatus)
                }
            }
            rootChangedCallback = { nextRoot ->
                rootMidi = NoteNames.clampRoot(nextRoot)
                setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus)
            }
            keyboardConnectedCallback = {
                keyboardStatus = KeyboardStatus.CONNECTED
                settings = settings.copy(keyboardStatus = KeyboardStatus.CONNECTED)
                setup = setup.copy(keyboardStatus = KeyboardStatus.CONNECTED)
                keyboardCheckState = keyboardCheckState.copy(keyboardStatus = KeyboardStatus.CONNECTED)
            }
            keyboardCheckKeyCallback = { event ->
                val def = registry.byNumber(instrument.number) ?: HarmoniumDefinition
                val keyName = PhysicalKey.nameOf(event.keyCode)
                val normalized = if (keyName == "Semicolon") ";" else keyName.uppercase()
                if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    val desc = KeyboardCheckDescriber.describe(
                        keyCode = event.keyCode,
                        instrument = def,
                        rootMidi = rootMidi,
                        leftHandedTabla = settings.leftHandedTabla,
                        altPressed = event.isAltPressed,
                    )
                    val newTested = if (normalized in HOME_ROW_KEYS) {
                        keyboardCheckState.testedKeys + normalized
                    } else {
                        keyboardCheckState.testedKeys
                    }
                    val newPressed = if (normalized in HOME_ROW_KEYS) {
                        keyboardCheckState.pressedKeys + normalized
                    } else {
                        keyboardCheckState.pressedKeys
                    }
                    keyboardCheckState = keyboardCheckState.copy(
                        keyboardStatus = KeyboardStatus.CONNECTED,
                        testedKeys = newTested,
                        pressedKeys = newPressed,
                        lastKeyPressed = desc,
                    )
                    if (settings.announcePressedKeysInKeyboardCheck) {
                        speech.speakKeyboardCheck(desc)
                    }
                    true
                } else if (event.action == KeyEvent.ACTION_UP && normalized in HOME_ROW_KEYS) {
                    keyboardCheckState = keyboardCheckState.copy(
                        pressedKeys = keyboardCheckState.pressedKeys - normalized,
                    )
                    true
                } else {
                    false
                }
            }

            LaunchedEffect(screen) {
                inKeyboardCheckUi = (screen == "keyboard")
                if (screen != "play") {
                    applyKeepScreenOn(false)
                }
            }

            fun go(dest: DrawerDestination) {
                drawer = false
                if (inPlayModeUi) {
                    router.interrupt()
                    inPlayModeUi = false
                }
                screen = when (dest) {
                    DrawerDestination.HOME -> "home"
                    DrawerDestination.SETTINGS -> "settings"
                    DrawerDestination.KEYBOARD_CHECK -> "keyboard"
                    DrawerDestination.KEY_GUIDE -> "guide"
                    DrawerDestination.ABOUT_CREDITS -> "about"
                }
            }

            TactileBandTheme(
                darkTheme = false,
                highContrast = settings.highContrast,
                largeText = settings.largeText,
            ) {
                if (screen == "play") {
                    val currentRoot = routerState.rootMidi
                    val currentOct = NoteNames.octaveOf(currentRoot)
                    val rangeLabel = if (instrument == Instrument.TABLA || instrument == Instrument.GUITAR) {
                        null
                    } else {
                        "Octave $currentOct, ${NoteNames.displayName(currentRoot)} to ${NoteNames.displayName(currentRoot + 12)}"
                    }
                    PlayModeScreen(
                        state = PlayModeUiState(
                            instrument = instrument,
                            keys = defaultPlayKeys(instrument, settings.leftHandedTabla),
                            layout = defaultPlayLayout(instrument),
                            latchMode = routerState.latchMode,
                            statusLine = "${keyboardStatus.label} · Latch ${if (routerState.latchMode) "On" else "Off"} · Backspace twice to exit",
                            rangeLabel = rangeLabel,
                            canOctaveDown = currentRoot - 12 >= NoteNames.MIN_ROOT_MIDI,
                            canOctaveUp = currentRoot + 12 <= NoteNames.MAX_ROOT_MIDI,
                        ),
                        onKeyDown = { id ->
                            keyCodeFor(id, instrument, settings.leftHandedTabla)?.let { router.touchDown(it) }
                        },
                        onKeyUp = { id ->
                            keyCodeFor(id, instrument, settings.leftHandedTabla)?.let { router.touchUp(it) }
                        },
                        onKeyActivate = { id ->
                            keyCodeFor(id, instrument, settings.leftHandedTabla)?.let {
                                router.touchDown(it)
                                router.touchUp(it)
                            }
                        },
                        onExitPlayMode = { router.exitPlayMode() },
                        onStopAllSound = { router.onStopButton() },
                        onToggleLatch = {
                            val next = !routerState.latchMode
                            persistSettings(settings.copy(latchMode = next))
                        },
                        onOctaveDown = { router.shiftOctave(-1) },
                        onOctaveUp = { router.shiftOctave(1) },
                    )
                } else {
                    TactileBandModalDrawer(drawer, null, ::go, { drawer = false }) {
                        when (screen) {
                            "splash" -> SplashScreen(
                                onTap = { screen = if (onboardingDone) "home" else "onboarding" },
                            )
                            "onboarding" -> OnboardingScreen(
                                onSkip = {
                                    onboardingDone = true
                                    activityScope.launch { settingsRepo.setOnboardingCompleted(true) }
                                    screen = "home"
                                },
                                onGetStarted = {
                                    onboardingDone = true
                                    activityScope.launch { settingsRepo.setOnboardingCompleted(true) }
                                    screen = "home"
                                },
                            )
                            "settings" -> SettingsScreen(
                                state = settings,
                                onSettingsChange = ::persistSettings,
                                onBack = { screen = "home" },
                                onMenuClick = { drawer = true },
                                onShowOnboardingAgain = {
                                    onboardingDone = false
                                    activityScope.launch { settingsRepo.setOnboardingCompleted(false) }
                                    screen = "onboarding"
                                },
                                onResetInstrumentSetups = {
                                    rootMidi = NoteNames.DEFAULT_ROOT_MIDI
                                    setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus)
                                    activityScope.launch { settingsRepo.setRootMidi(rootMidi) }
                                },
                                onResetAllSettings = {
                                    val defaults = SettingsUiState(keyboardStatus = keyboardStatus)
                                    persistSettings(defaults)
                                },
                            )
                            "keyboard" -> KeyboardCheckScreen(
                                state = keyboardCheckState.copy(keyboardStatus = keyboardStatus),
                                onBack = { screen = "home" },
                                onMenuClick = { drawer = true },
                                onClear = {
                                    keyboardCheckState = KeyboardCheckUiState(keyboardStatus = keyboardStatus)
                                },
                                onDone = { screen = "home" },
                            )
                            "guide" -> KeyGuideScreen(
                                keyboardStatus = keyboardStatus,
                                leftHandedTabla = settings.leftHandedTabla,
                                onBack = { screen = "home" },
                                onMenuClick = { drawer = true },
                            )
                            "about" -> AboutCreditsScreen(
                                state = AboutCreditsUiState(
                                    credits = listOf(
                                        CreditUiState("Founder", "Moutar Rasool"),
                                        CreditUiState("Harmonium sounds", "donyaquick / Yale Euterpea, Freesound 330410, CC BY 3.0"),
                                        CreditUiState("Piano sounds", "VSCO 2 / Brosowsky, CC BY 3.0"),
                                        CreditUiState("Guitar sounds", "University of Iowa / Brosowsky, CC BY 3.0"),
                                        CreditUiState("Tabla sounds", "Freesound CC0 bols and ajaysm, CC BY 4.0"),
                                        CreditUiState("Tanpura and metronome", "looppool CC0 via Sonic Pi; synthesized tanpura for TactileBand"),
                                    ),
                                ),
                                onBack = { screen = "home" },
                                onMenuClick = { drawer = true },
                            )
                            "setup" -> SetupScreen(
                                state = setup,
                                onSetupChange = { next ->
                                    setup = next
                                    val nextRoot = rootMidiFromSetup(
                                        next.baseNoteSa,
                                        next.octave,
                                        if (instrument == Instrument.GUITAR) next.capo else 0,
                                    )
                                    rootMidi = nextRoot
                                    if (next.leftHandedTabla != settings.leftHandedTabla ||
                                        next.latchMode != settings.latchMode
                                    ) {
                                        persistSettings(
                                            settings.copy(
                                                leftHandedTabla = next.leftHandedTabla,
                                                latchMode = next.latchMode,
                                            )
                                        )
                                    }
                                    activityScope.launch { settingsRepo.setRootMidi(nextRoot) }
                                },
                                onStartPlaying = {
                                    registry.byNumber(instrument.number)?.let { def ->
                                        router.enterPlayMode(
                                            definition = def,
                                            rootMidi = rootMidi,
                                            leftHandedTabla = settings.leftHandedTabla,
                                            latchMode = settings.latchMode,
                                            masterVolume = settings.masterVolume / 100f,
                                            tablaTempoBpm = tablaTempoBpm,
                                            tablaTala = tablaTala,
                                        )
                                    }
                                    inPlayModeUi = true
                                    applyKeepScreenOn(settings.keepScreenAwakeInPlayMode)
                                    screen = "play"
                                },
                                onBack = { screen = "home" },
                                onMenuClick = { drawer = true },
                            )
                            else -> HomeScreen(
                                state = HomeUiState(keyboardStatus = keyboardStatus),
                                onMenuClick = { drawer = true },
                                onInstrumentSelected = { selected ->
                                    instrument = selected
                                    setup = setupFromRoot(selected, rootMidi, settings, keyboardStatus)
                                    registry.byNumber(selected.number)?.let { router.preload(it) }
                                    activityScope.launch {
                                        settingsRepo.setLastInstrumentNumber(selected.number)
                                    }
                                    screen = "setup"
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun applyKeepScreenOn(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun rootMidiFromSetup(baseNoteSa: String, octave: OctaveRange, capo: Int): Int {
        val names = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val pitchClass = names.indexOf(baseNoteSa).takeIf { it >= 0 } ?: 0
        val octNum = when (octave) {
            OctaveRange.LOWER -> 3
            OctaveRange.MIDDLE -> 4
            OctaveRange.HIGHER -> 5
        }
        return NoteNames.clampRoot((octNum + 1) * 12 + pitchClass + capo)
    }

    private fun setupFromRoot(
        instrument: Instrument,
        rootMidi: Int,
        settings: SettingsUiState,
        keyboardStatus: KeyboardStatus,
    ): InstrumentSetupUiState {
        val clamped = NoteNames.clampRoot(rootMidi)
        val oct = NoteNames.octaveOf(clamped)
        val octaveRange = when {
            oct <= 3 -> OctaveRange.LOWER
            oct >= 5 -> OctaveRange.HIGHER
            else -> OctaveRange.MIDDLE
        }
        return InstrumentSetupUiState(
            instrument = instrument,
            keyboardStatus = keyboardStatus,
            baseNoteSa = NoteNames.pitchClassName(clamped),
            octave = octaveRange,
            latchMode = settings.latchMode,
            leftHandedTabla = settings.leftHandedTabla,
        )
    }

    private fun keyCodeFor(
        id: String,
        instrument: Instrument,
        leftHandedTabla: Boolean,
    ): Int? {
        val label = defaultPlayKeys(instrument, leftHandedTabla)
            .firstOrNull { it.id == id }?.keyboardKey ?: id
        return when (label.uppercase()) {
            "A" -> KeyEvent.KEYCODE_A
            "S" -> KeyEvent.KEYCODE_S
            "D" -> KeyEvent.KEYCODE_D
            "F" -> KeyEvent.KEYCODE_F
            "G" -> KeyEvent.KEYCODE_G
            "H" -> KeyEvent.KEYCODE_H
            "J" -> KeyEvent.KEYCODE_J
            "K" -> KeyEvent.KEYCODE_K
            "L" -> KeyEvent.KEYCODE_L
            ";" -> KeyEvent.KEYCODE_SEMICOLON
            "W" -> KeyEvent.KEYCODE_W
            "E" -> KeyEvent.KEYCODE_E
            "T" -> KeyEvent.KEYCODE_T
            "U" -> KeyEvent.KEYCODE_U
            "I" -> KeyEvent.KEYCODE_I
            "O" -> KeyEvent.KEYCODE_O
            "Q" -> KeyEvent.KEYCODE_Q
            "R" -> KeyEvent.KEYCODE_R
            else -> null
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (PhysicalKey.isHardwareKeyboard(event)) {
            keyboardConnectedCallback?.invoke()
        }
        if (inKeyboardCheckUi && PhysicalKey.isHardwareKeyboard(event) &&
            !PhysicalKey.isForbidden(event.keyCode) &&
            event.keyCode != KeyEvent.KEYCODE_BACK
        ) {
            if (keyboardCheckKeyCallback?.invoke(event) == true) return true
        }
        if (::router.isInitialized && event.action == KeyEvent.ACTION_DOWN &&
            event.keyCode == KeyEvent.KEYCODE_BACK && inPlayModeUi && router.onSystemBack()
        ) return true
        return (::router.isInitialized && router.handleKeyEvent(event)) || super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        applyKeepScreenOn(false)
        if (::router.isInitialized && inPlayModeUi) {
            router.interrupt()
            inPlayModeUi = false
            exitCallback?.invoke()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        activityScope.cancel()
        if (::audio.isInitialized) audio.release()
        if (::speech.isInitialized) speech.shutdown()
    }
}
