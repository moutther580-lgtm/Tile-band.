package com.tactileband.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.input.InputManager
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tactileband.app.audio.BankState
import com.tactileband.app.audio.CompanionPlayer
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
    private lateinit var companion: CompanionPlayer
    private lateinit var speech: AndroidTtsSpeechController
    private lateinit var settingsRepo: DataStoreSettingsRepository
    private lateinit var router: KeyEventRouter
    private lateinit var inputManager: InputManager
    private lateinit var audioManager: AudioManager

    private var exitCallback: (() -> Unit)? = null
    private var instrumentCallback: ((Int) -> Unit)? = null
    private var rootChangedCallback: ((Int) -> Unit)? = null
    private var keyboardCheckKeyCallback: ((KeyEvent) -> Boolean)? = null
    private var keyboardStatusCallback: ((KeyboardStatus) -> Unit)? = null
    private var bluetoothStatusCallback: ((Boolean) -> Unit)? = null
    private var inPlayModeUi = false
    private var inKeyboardCheckUi = false
    private var hapticsEnabled = true
    private var tanpuraDroneEnabled = false
    private var currentTanpuraTuning = CompanionPlayer.TanpuraTuning.PA_SA
    private var audioFocusRequest: AudioFocusRequest? = null
    private var noisyReceiverRegistered = false

    private val inputDeviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshKeyboardStatus()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshKeyboardStatus()
        override fun onInputDeviceChanged(deviceId: Int) = refreshKeyboardStatus()
    }

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                if (::companion.isInitialized) companion.stopAll()
                if (::router.isInitialized && inPlayModeUi) {
                    router.stopAllSound()
                }
                refreshBluetoothStatus()
            }
        }
    }

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        if (!::router.isInitialized || !::audio.isInitialized) return@OnAudioFocusChangeListener
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            -> {
                audio.setSpeechDucked(false)
                if (::companion.isInitialized) {
                    companion.setSpeechDucked(false)
                    companion.stopAll()
                }
                if (inPlayModeUi) {
                    router.interrupt()
                    inPlayModeUi = false
                    applyKeepScreenOn(false)
                    abandonAudioFocus()
                    exitCallback?.invoke()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                audio.setSpeechDucked(true)
                if (::companion.isInitialized) companion.setSpeechDucked(true)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                audio.setSpeechDucked(false)
                if (::companion.isInitialized) companion.setSpeechDucked(false)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        inputManager = getSystemService(Context.INPUT_SERVICE) as InputManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        registry = InstrumentRegistry(
            listOf(HarmoniumDefinition, TablaDefinition, PianoDefinition, GuitarDefinition)
        )
        audio = SoundPoolAudioEngine(this)
        companion = CompanionPlayer(this)
        speech = AndroidTtsSpeechController(this)
        settingsRepo = DataStoreSettingsRepository(this)
        router = KeyEventRouter(registry, audio, speech)
        // Re-apply after KeyEventRouter init so both main audio and companion duck while TTS speaks.
        speech.onSpeakingChanged = { speaking ->
            audio.setSpeechDucked(speaking)
            companion.setSpeechDucked(speaking)
        }

        inputManager.registerInputDeviceListener(inputDeviceListener, Handler(Looper.getMainLooper()))
        registerNoisyReceiver()

        router.listener = object : KeyEventRouter.Listener {
            override fun onExitPlayMode(announced: Boolean) {
                companion.stopAll()
                inPlayModeUi = false
                applyKeepScreenOn(false)
                abandonAudioFocus()
                exitCallback?.invoke()
            }

            override fun onPanic() {
                companion.stopAll()
                performHapticTick(strong = true)
            }

            override fun onLimitReached() {
                performHapticTick(strong = true)
            }

            override fun onNotePlayed() {
                performHapticTick(strong = false)
            }

            override fun onInstrumentSwitched(definition: InstrumentDefinition) {
                instrumentCallback?.invoke(definition.number)
                activityScope.launch {
                    settingsRepo.setLastInstrumentNumber(definition.number)
                }
            }

            override fun onRootChanged(rootMidi: Int) {
                rootChangedCallback?.invoke(rootMidi)
                if (inPlayModeUi && tanpuraDroneEnabled) {
                    companion.startTanpura(rootMidi, currentTanpuraTuning)
                }
                activityScope.launch {
                    settingsRepo.setRootMidi(rootMidi)
                }
            }
        }

        val initialKeyboardStatus = if (PhysicalKey.hasExternalKeyboard(inputManager)) {
            KeyboardStatus.CONNECTED
        } else {
            KeyboardStatus.TOUCH_MODE
        }
        val initialBluetooth = isBluetoothAudioConnected()

        setContent {
            var screen by remember { mutableStateOf("splash") }
            var previousScreen by remember { mutableStateOf("home") }
            var drawer by remember { mutableStateOf(false) }
            var showLicencesDialog by remember { mutableStateOf(false) }
            var onboardingDone by remember { mutableStateOf(false) }
            var instrument by remember { mutableStateOf(Instrument.HARMONIUM) }
            var settings by remember {
                mutableStateOf(
                    SettingsUiState(
                        keyboardStatus = initialKeyboardStatus,
                        bluetoothAudioConnected = initialBluetooth,
                    )
                )
            }
            var setup by remember {
                mutableStateOf(
                    InstrumentSetupUiState(
                        instrument = instrument,
                        keyboardStatus = initialKeyboardStatus,
                    )
                )
            }
            var keyboardStatus by remember { mutableStateOf(initialKeyboardStatus) }
            var bluetoothConnected by remember { mutableStateOf(initialBluetooth) }
            var rootMidi by remember { mutableIntStateOf(NoteNames.DEFAULT_ROOT_MIDI) }
            var tablaTempoBpm by remember { mutableIntStateOf(100) }
            var tablaTala by remember { mutableStateOf("Keherwa") }
            var keyboardCheckState by remember {
                mutableStateOf(KeyboardCheckUiState(keyboardStatus = initialKeyboardStatus))
            }
            val routerState by router.state.collectAsState()
            val bankState by audio.bankState.collectAsState()
            val licenceText = remember { loadLicenceTextFromAssets() }

            fun bluetoothWarningMessage(): String? {
                return if (bluetoothConnected && settings.wiredHeadphonesWarning) {
                    "Bluetooth audio connected. Delay is possible; wired headphones are recommended."
                } else {
                    null
                }
            }

            fun loadStateFor(inst: Instrument, bank: BankState): LoadState {
                val def = registry.byNumber(inst.number) ?: return LoadState.READY
                if (bank.instrumentFolder != def.folder) return LoadState.READY
                return when {
                    bank.isLoading -> LoadState.LOADING
                    bank.failedSamples.isNotEmpty() -> LoadState.ERROR
                    else -> LoadState.READY
                }
            }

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
                    keyboardStatus = keyboardStatus,
                    bluetoothAudioConnected = bluetoothConnected,
                    masterVolume = (saved.masterVolume * 100f).toInt().coerceIn(0, 100),
                    leftHandedTabla = saved.leftHandedTabla,
                    latchMode = saved.latchMode,
                    vibrationFeedback = saved.hapticsEnabled,
                    keepScreenAwakeInPlayMode = saved.keepScreenOnInPlay,
                    wiredHeadphonesWarning = saved.bluetoothAudioWarning,
                    announcePressedKeysInKeyboardCheck = saved.speakKeyNamesInKeyboardCheck,
                )
                hapticsEnabled = saved.hapticsEnabled
                setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus, setup)
                    .copy(audioRouteMessage = bluetoothWarningMessage())
            }

            fun persistSettings(next: SettingsUiState) {
                settings = next.copy(
                    keyboardStatus = keyboardStatus,
                    bluetoothAudioConnected = bluetoothConnected,
                )
                hapticsEnabled = next.vibrationFeedback
                router.setMasterVolume(
                    (next.masterVolume / 100f) * (setup.instrumentVolume / 100f)
                )
                router.setLatchMode(next.latchMode)
                router.setAltShortcutsEnabled(next.altShortcuts)
                setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus, setup)
                    .copy(
                        audioRouteMessage = if (bluetoothConnected && settings.wiredHeadphonesWarning) {
                            "Bluetooth audio connected. Delay is possible; wired headphones are recommended."
                        } else {
                            null
                        },
                        loadState = loadStateFor(instrument, bankState),
                    )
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
                    setup = setupFromRoot(it, rootMidi, settings, keyboardStatus, setup)
                        .copy(audioRouteMessage = bluetoothWarningMessage())
                }
            }
            rootChangedCallback = { nextRoot ->
                rootMidi = NoteNames.clampRoot(nextRoot)
                setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus, setup)
                    .copy(audioRouteMessage = bluetoothWarningMessage())
            }
            keyboardStatusCallback = { nextStatus ->
                if (keyboardStatus != nextStatus) {
                    keyboardStatus = nextStatus
                    settings = settings.copy(keyboardStatus = nextStatus)
                    setup = setup.copy(keyboardStatus = nextStatus)
                    keyboardCheckState = keyboardCheckState.copy(keyboardStatus = nextStatus)
                    if (nextStatus == KeyboardStatus.TOUCH_MODE && inPlayModeUi) {
                        router.onKeyboardDisconnected()
                    }
                }
            }
            bluetoothStatusCallback = { connected ->
                bluetoothConnected = connected
                settings = settings.copy(bluetoothAudioConnected = connected)
                setup = setup.copy(audioRouteMessage = bluetoothWarningMessage())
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
                        keyboardStatus = keyboardStatus,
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
                if (screen != "home") drawer = false
                if (screen != "play") {
                    applyKeepScreenOn(false)
                }
                refreshKeyboardStatus()
                refreshBluetoothStatus()
            }

            fun navigateTo(dest: DrawerDestination) {
                drawer = false
                if (inPlayModeUi) {
                    companion.stopAll()
                    router.interrupt()
                    inPlayModeUi = false
                    abandonAudioFocus()
                }
                previousScreen = "home"
                screen = when (dest) {
                    DrawerDestination.HOME -> "home"
                    DrawerDestination.SETTINGS -> "settings"
                    DrawerDestination.KEYBOARD_CHECK -> "keyboard"
                    DrawerDestination.KEY_GUIDE -> "guide"
                    DrawerDestination.ABOUT_CREDITS -> "about"
                }
            }

            TactileBandTheme(
                darkTheme = isSystemInDarkTheme(),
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
                    val playKeys = defaultPlayKeys(instrument, settings.leftHandedTabla).map { key ->
                        val code = keyCodeFor(key.id, instrument, settings.leftHandedTabla)
                        key.copy(
                            isActive = code != null && code in routerState.pressedKeyCodes,
                            isLatched = code != null && code in routerState.latchedKeyCodes,
                        )
                    }
                    val statusParts = buildList {
                        add(keyboardStatus.label)
                        add("Latch ${if (routerState.latchMode) "On" else "Off"}")
                        if (bluetoothConnected && settings.wiredHeadphonesWarning) {
                            add("Bluetooth audio")
                        }
                        add("Backspace twice to exit")
                    }
                    PlayModeScreen(
                        state = PlayModeUiState(
                            instrument = instrument,
                            keys = playKeys,
                            layout = defaultPlayLayout(instrument),
                            latchMode = routerState.latchMode,
                            statusLine = statusParts.joinToString(" · "),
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
                        onStopAllSound = {
                            companion.stopAll()
                            router.onStopButton()
                        },
                        onToggleLatch = {
                            val next = !routerState.latchMode
                            persistSettings(settings.copy(latchMode = next))
                        },
                        onOctaveDown = { router.shiftOctave(-1) },
                        onOctaveUp = { router.shiftOctave(1) },
                    )
                } else {
                    val currentDrawerDest = if (screen == "home") DrawerDestination.HOME else null
                    TactileBandModalDrawer(
                        isOpen = drawer && screen == "home",
                        gesturesEnabled = (screen == "home"),
                        currentDestination = currentDrawerDest,
                        onDestinationSelected = ::navigateTo,
                        onClose = { drawer = false },
                    ) {
                        when (screen) {
                            "splash" -> SplashScreen(
                                onTap = { screen = if (onboardingDone) "home" else "onboarding" },
                            )
                            "onboarding" -> OnboardingScreen(
                                selectedInstrument = instrument,
                                onInstrumentSelected = { selected ->
                                    instrument = selected
                                    setup = setupFromRoot(selected, rootMidi, settings, keyboardStatus, setup)
                                        .copy(audioRouteMessage = bluetoothWarningMessage())
                                    activityScope.launch {
                                        settingsRepo.setLastInstrumentNumber(selected.number)
                                    }
                                },
                                onOpenKeyboardCheck = {
                                    previousScreen = "onboarding"
                                    screen = "keyboard"
                                },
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
                                onShowOnboardingAgain = {
                                    onboardingDone = false
                                    activityScope.launch { settingsRepo.setOnboardingCompleted(false) }
                                    screen = "onboarding"
                                },
                                onResetInstrumentSetups = {
                                    rootMidi = NoteNames.DEFAULT_ROOT_MIDI
                                    setup = setupFromRoot(instrument, rootMidi, settings, keyboardStatus)
                                        .copy(audioRouteMessage = bluetoothWarningMessage())
                                    activityScope.launch { settingsRepo.setRootMidi(rootMidi) }
                                },
                                onResetAllSettings = {
                                    val defaults = SettingsUiState(
                                        keyboardStatus = keyboardStatus,
                                        bluetoothAudioConnected = bluetoothConnected,
                                    )
                                    persistSettings(defaults)
                                },
                            )
                            "keyboard" -> KeyboardCheckScreen(
                                state = keyboardCheckState.copy(keyboardStatus = keyboardStatus),
                                onBack = { screen = previousScreen },
                                onClear = {
                                    keyboardCheckState = KeyboardCheckUiState(keyboardStatus = keyboardStatus)
                                },
                                onDone = { screen = previousScreen },
                            )
                            "guide" -> KeyGuideScreen(
                                registry = registry,
                                rootMidi = rootMidi,
                                keyboardStatus = keyboardStatus,
                                leftHandedTabla = settings.leftHandedTabla,
                                latchMode = settings.latchMode,
                                onBack = { screen = previousScreen },
                            )
                            "about" -> AboutCreditsScreen(
                                state = AboutCreditsUiState(
                                    credits = listOf(
                                        CreditUiState("Founder", "Moutar Rasool"),
                                        CreditUiState("Harmonium sounds", "donyaquick / Yale Euterpea (Freesound 330410, CC BY 3.0) and cabled_mess (Freesound, CC0 1.0); Ds5-C6 pitch-shifted from octave below"),
                                        CreditUiState("Piano sounds", "VSCO 2 / Brosowsky, CC BY 3.0"),
                                        CreditUiState("Guitar sounds", "University of Iowa / Brosowsky, CC BY 3.0"),
                                        CreditUiState("Tabla sounds", "mmiron / Sonic Pi CC0 bols, ajaysm (CC BY 4.0), and afleetingspeck bayan keherwa (CC0 1.0)"),
                                        CreditUiState("Tanpura drones", "Sankalp Gulati (sankalp), Freesound 155272 and 155274, CC BY 4.0"),
                                        CreditUiState("Metronome clicks", "looppool, Freesound 13113 via Sonic Pi, CC0 1.0"),
                                    ),
                                    licencesAvailable = true,
                                ),
                                onOpenLicences = { showLicencesDialog = true },
                                onBack = { screen = "home" },
                            )
                            "setup" -> SetupScreen(
                                state = setup.copy(
                                    loadState = loadStateFor(instrument, bankState),
                                    audioRouteMessage = bluetoothWarningMessage(),
                                ),
                                onSetupChange = { next ->
                                    setup = next
                                    tanpuraDroneEnabled = next.drone
                                    currentTanpuraTuning = toCompanionTanpura(next.tanpuraTuning)
                                    companion.tanpuraVolume =
                                        (settings.masterVolume / 100f) * (next.tanpuraVolume / 100f)
                                    companion.tablaLoopVolume =
                                        (settings.masterVolume / 100f) * (next.tablaLoopVolume / 100f)
                                    router.setMasterVolume(
                                        (settings.masterVolume / 100f) * (next.instrumentVolume / 100f)
                                    )
                                    router.setHarmoniumCoupler(next.coupler)
                                    router.setReleaseTailMultiplier(releaseTailMultiplierFor(next))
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
                                onOpenKeyboardCheck = {
                                    previousScreen = "setup"
                                    screen = "keyboard"
                                },
                                onOpenKeyGuide = {
                                    previousScreen = "setup"
                                    screen = "guide"
                                },
                                onRetry = {
                                    registry.byNumber(instrument.number)?.let { router.preload(it) }
                                },
                                onStartPlaying = {
                                    requestAudioFocus()
                                    tanpuraDroneEnabled = setup.drone
                                    currentTanpuraTuning = toCompanionTanpura(setup.tanpuraTuning)
                                    companion.tanpuraVolume =
                                        (settings.masterVolume / 100f) * (setup.tanpuraVolume / 100f)
                                    companion.tablaLoopVolume =
                                        (settings.masterVolume / 100f) * (setup.tablaLoopVolume / 100f)
                                    registry.byNumber(instrument.number)?.let { def ->
                                        router.enterPlayMode(
                                            definition = def,
                                            rootMidi = rootMidi,
                                            leftHandedTabla = settings.leftHandedTabla,
                                            latchMode = settings.latchMode,
                                            masterVolume = (settings.masterVolume / 100f) *
                                                (setup.instrumentVolume / 100f),
                                            tablaTempoBpm = tablaTempoBpm,
                                            tablaTala = setup.tablaLoop.label.takeIf {
                                                setup.tablaLoop != TablaLoopOption.OFF
                                            } ?: tablaTala,
                                            harmoniumCoupler = setup.coupler,
                                            releaseTailMultiplier = releaseTailMultiplierFor(setup),
                                            altShortcutsEnabled = settings.altShortcuts,
                                        )
                                    }
                                    if (setup.drone) companion.startTanpura(rootMidi, currentTanpuraTuning)
                                    val taal = toCompanionTaal(setup.tablaLoop)
                                    if (taal != CompanionPlayer.TaalLoop.OFF) {
                                        companion.startTablaLoop(taal)
                                    }
                                    inPlayModeUi = true
                                    applyKeepScreenOn(settings.keepScreenAwakeInPlayMode)
                                    screen = "play"
                                },
                                onBack = { screen = "home" },
                            )
                            else -> HomeScreen(
                                state = HomeUiState(
                                    keyboardStatus = keyboardStatus,
                                    instrumentLoadStates = Instrument.entries.associateWith { inst ->
                                        loadStateFor(inst, bankState)
                                    },
                                ),
                                onMenuClick = { drawer = true },
                                onInstrumentSelected = { selected ->
                                    instrument = selected
                                    setup = setupFromRoot(selected, rootMidi, settings, keyboardStatus, setup)
                                        .copy(audioRouteMessage = bluetoothWarningMessage())
                                    registry.byNumber(selected.number)?.let { router.preload(it) }
                                    activityScope.launch {
                                        settingsRepo.setLastInstrumentNumber(selected.number)
                                    }
                                    previousScreen = "home"
                                    screen = "setup"
                                },
                            )
                        }
                    }
                }

                if (showLicencesDialog) {
                    AlertDialog(
                        onDismissRequest = { showLicencesDialog = false },
                        title = { Text("Sound and Open-Source Licences") },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text(
                                    text = licenceText,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = { showLicencesDialog = false },
                                modifier = Modifier.heightIn(min = MinTouchTarget),
                            ) {
                                Text("Close")
                            }
                        },
                    )
                }
            }
        }
    }

    private fun refreshKeyboardStatus() {
        if (!::inputManager.isInitialized) return
        val connected = PhysicalKey.hasExternalKeyboard(inputManager)
        keyboardStatusCallback?.invoke(
            if (connected) KeyboardStatus.CONNECTED else KeyboardStatus.TOUCH_MODE
        )
    }

    private fun isBluetoothAudioConnected(): Boolean {
        if (!::audioManager.isInitialized) return false
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return outputs.any { device ->
            when (device.type) {
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                -> true
                else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
                } else {
                    false
                }
            }
        }
    }

    private fun refreshBluetoothStatus() {
        bluetoothStatusCallback?.invoke(isBluetoothAudioConnected())
    }

    private fun requestAudioFocus() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener(audioFocusListener)
            .build()
        audioFocusRequest = req
        audioManager.requestAudioFocus(req)
    }

    private fun abandonAudioFocus() {
        audioFocusRequest?.let { req ->
            audioManager.abandonAudioFocusRequest(req)
            audioFocusRequest = null
        }
    }

    private fun registerNoisyReceiver() {
        if (noisyReceiverRegistered) return
        val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(becomingNoisyReceiver, filter)
        }
        noisyReceiverRegistered = true
    }

    private fun loadLicenceTextFromAssets(): String {
        val sections = listOf(
            "Bundled Sound Credits" to "sounds/README.txt",
            "Harmonium" to "sounds/harmonium/CREDITS.txt",
            "Tabla" to "sounds/tabla/CREDITS.txt",
            "Piano" to "sounds/piano/CREDITS.txt",
            "Guitar" to "sounds/guitar/CREDITS.txt",
            "Tanpura and Metronome" to "sounds/extra/CREDITS.txt",
        )
        return buildString {
            appendLine("Libraries: AndroidX Compose, Material 3, Activity Compose, DataStore Preferences, Kotlin Coroutines (Apache 2.0).")
            appendLine()
            sections.forEach { (title, path) ->
                val text = try {
                    assets.open(path).bufferedReader().use { it.readText().trim() }
                } catch (_: Exception) {
                    null
                }
                if (!text.isNullOrBlank()) {
                    appendLine("--- $title ---")
                    appendLine(text)
                    appendLine()
                }
            }
        }.trim()
    }

    private fun applyKeepScreenOn(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun performHapticTick(strong: Boolean) {
        if (!hapticsEnabled) return
        try {
            val constant = if (strong) {
                HapticFeedbackConstants.LONG_PRESS
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            window.decorView.performHapticFeedback(constant)
        } catch (_: Exception) {
        }
    }

    private fun releaseTailMultiplierFor(setup: InstrumentSetupUiState): Float {
        val sustain = when (setup.instrument) {
            Instrument.HARMONIUM -> setup.bellowsSustain
            Instrument.PIANO -> setup.pianoSustain
            else -> RingLength.MEDIUM
        }
        val sustainFactor = when (sustain) {
            RingLength.SHORT -> 0.65f
            RingLength.MEDIUM -> 1.0f
            RingLength.LONG -> 1.8f
        }
        val reverbFactor = when (setup.reverb) {
            ReverbAmount.OFF -> 0.8f
            ReverbAmount.SMALL_ROOM -> 1.0f
            ReverbAmount.HALL -> 1.45f
        }
        return (sustainFactor * reverbFactor).coerceIn(0.4f, 3.0f)
    }

    private fun toCompanionTanpura(option: TanpuraTuningOption): CompanionPlayer.TanpuraTuning = when (option) {
        TanpuraTuningOption.PA_SA -> CompanionPlayer.TanpuraTuning.PA_SA
        TanpuraTuningOption.MA_SA -> CompanionPlayer.TanpuraTuning.MA_SA
    }

    private fun toCompanionTaal(option: TablaLoopOption): CompanionPlayer.TaalLoop = when (option) {
        TablaLoopOption.OFF -> CompanionPlayer.TaalLoop.OFF
        TablaLoopOption.KEHERWA -> CompanionPlayer.TaalLoop.KEHERWA
        TablaLoopOption.DADRA -> CompanionPlayer.TaalLoop.DADRA
        TablaLoopOption.TEENTAAL -> CompanionPlayer.TaalLoop.TEENTAAL
        TablaLoopOption.JHAPTAAL -> CompanionPlayer.TaalLoop.JHAPTAAL
        TablaLoopOption.RUPAK -> CompanionPlayer.TaalLoop.RUPAK
        TablaLoopOption.EKTAAL -> CompanionPlayer.TaalLoop.EKTAAL
    }

    private fun rootMidiFromSetup(baseNoteSa: String, octave: OctaveRange, capo: Int): Int {
        val names = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val normalized = baseNoteSa.replace(" sharp", "#")
        val pitchClass = names.indexOf(normalized).takeIf { it >= 0 } ?: 0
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
        existing: InstrumentSetupUiState? = null,
    ): InstrumentSetupUiState {
        val clamped = NoteNames.clampRoot(rootMidi)
        val oct = NoteNames.octaveOf(clamped)
        val octaveRange = when {
            oct <= 3 -> OctaveRange.LOWER
            oct >= 5 -> OctaveRange.HIGHER
            else -> OctaveRange.MIDDLE
        }
        val base = existing ?: InstrumentSetupUiState(
            instrument = instrument,
            keyboardStatus = keyboardStatus,
        )
        return base.copy(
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
        val isExternalKey = PhysicalKey.isHardwareKeyboard(event)
        if (inKeyboardCheckUi && isExternalKey && event.keyCode != KeyEvent.KEYCODE_BACK) {
            if (keyboardCheckKeyCallback?.invoke(event) == true) return true
        }
        if (::router.isInitialized && event.action == KeyEvent.ACTION_DOWN &&
            event.keyCode == KeyEvent.KEYCODE_BACK && inPlayModeUi && router.onSystemBack()
        ) return true
        return (isExternalKey && ::router.isInitialized && router.handleKeyEvent(event)) ||
            super.dispatchKeyEvent(event)
    }

    override fun onResume() {
        super.onResume()
        refreshKeyboardStatus()
        refreshBluetoothStatus()
    }

    override fun onPause() {
        super.onPause()
        applyKeepScreenOn(false)
        if (::companion.isInitialized) companion.stopAll()
        if (::router.isInitialized && inPlayModeUi) {
            router.interrupt()
            inPlayModeUi = false
            abandonAudioFocus()
            exitCallback?.invoke()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::inputManager.isInitialized) {
            inputManager.unregisterInputDeviceListener(inputDeviceListener)
        }
        if (noisyReceiverRegistered) {
            try {
                unregisterReceiver(becomingNoisyReceiver)
            } catch (_: Exception) {
            }
            noisyReceiverRegistered = false
        }
        abandonAudioFocus()
        activityScope.cancel()
        if (::companion.isInitialized) companion.release()
        if (::audio.isInitialized) audio.release()
        if (::speech.isInitialized) speech.shutdown()
    }
}
