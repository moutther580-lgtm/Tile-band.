import { useEffect, useState } from 'react';
import {
  createDefaultSetups,
  DEFAULT_SETTINGS,
  DrawerDestination,
  InstrumentId,
  InstrumentSetupState,
  KeyboardStatus,
  PlayState,
  Screen,
  SettingsState,
} from './data/types';
import { getInstrument } from './data/instruments';
import { rootMidiFromSetup, setupFromRootMidi } from './data/noteNames';
import {
  loadOnboardingDone,
  loadSettings,
  loadSetups,
  saveOnboardingDone,
  saveSettings,
  saveSetups,
} from './data/storage';
import { BankLoadStatus, webAudio } from './audio/webAudioEngine';
import { keyRouter } from './input/keyRouter';
import { AppDrawer } from './components/AppDrawer';
import { OnboardingScreen, SplashScreen } from './screens/SplashOnboarding';
import { HomeScreen } from './screens/HomeScreen';
import { SetupScreen } from './screens/SetupScreen';
import { PlayModeScreen } from './screens/PlayModeScreen';
import { KeyboardCheckScreen } from './screens/KeyboardCheckScreen';
import { KeyGuideScreen } from './screens/KeyGuideScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { AboutCreditsScreen } from './screens/AboutCreditsScreen';

export default function App() {
  const [settings, setSettings] = useState<SettingsState>(() => loadSettings());
  const [setups, setSetups] = useState<Record<InstrumentId, InstrumentSetupState>>(() =>
    loadSetups()
  );
  const [onboardingDone, setOnboardingDone] = useState<boolean>(() => loadOnboardingDone());
  const [screen, setScreen] = useState<Screen>(Screen.SPLASH);
  const [selectedInstrument, setSelectedInstrument] = useState<InstrumentId>('harmonium');
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [keyboardStatus, setKeyboardStatus] = useState<KeyboardStatus>(KeyboardStatus.TOUCH_MODE);
  const [playState, setPlayState] = useState<PlayState>(() => keyRouter.snapshot());
  const [bankStatuses, setBankStatuses] = useState<Record<string, BankLoadStatus | undefined>>({});

  // Sync theme, large text, high contrast, reduced motion, and focus highlight on <html>
  useEffect(() => {
    const html = document.documentElement;
    html.classList.toggle('dark', settings.darkTheme);
    html.classList.toggle('hc', settings.highContrast);
    html.classList.toggle('large-text', settings.largeText);
    html.classList.toggle('reduce-motion', settings.reduceMotion);
    html.classList.toggle('focus-strong', settings.focusHighlight);
    html.classList.toggle('focus-normal', !settings.focusHighlight);
  }, [
    settings.darkTheme,
    settings.highContrast,
    settings.largeText,
    settings.reduceMotion,
    settings.focusHighlight,
  ]);

  // Persist settings and sync router
  useEffect(() => {
    saveSettings(settings);
    keyRouter.syncSettings(settings);
  }, [settings]);

  // Persist setups
  useEffect(() => {
    saveSetups(setups);
  }, [setups]);

  // Subscribe to bank load statuses
  useEffect(() => {
    return webAudio.subscribe(() => {
      setBankStatuses({
        harmonium: webAudio.getBankStatus('harmonium'),
        tabla: webAudio.getBankStatus('tabla'),
        piano: webAudio.getBankStatus('piano'),
        guitar: webAudio.getBankStatus('guitar'),
      });
    });
  }, []);

  // Subscribe to PlayState & router callbacks
  useEffect(() => {
    keyRouter.setCallbacks({
      onExitPlayMode: () => {
        setScreen(Screen.SETUP);
      },
      onInstrumentSwitched: (def) => {
        setSelectedInstrument(def.id);
      },
      onRootChanged: (nextRootMidi) => {
        const { baseNoteSa, octave } = setupFromRootMidi(nextRootMidi);
        setSetups((prev) => ({
          ...prev,
          [selectedInstrument]: {
            ...prev[selectedInstrument],
            baseNoteSa,
            octave,
          },
        }));
      },
    });
    return keyRouter.subscribe(setPlayState);
  }, [selectedInstrument]);

  // Detect real physical keyboard activity (never guesses)
  useEffect(() => {
    const detectKeyboard = () => setKeyboardStatus(KeyboardStatus.CONNECTED);
    window.addEventListener('keydown', detectKeyboard, { once: false });
    return () => window.removeEventListener('keydown', detectKeyboard);
  }, []);

  // Forward hardware key events to TactileKeyRouter during Play Mode
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (screen === Screen.PLAY) {
        keyRouter.handleKeyDown(e);
      }
    };
    const onKeyUp = (e: KeyboardEvent) => {
      if (screen === Screen.PLAY) {
        keyRouter.handleKeyUp(e);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, [screen]);

  // Silence audio if page backgrounds / hides
  useEffect(() => {
    const onVisibility = () => {
      if (document.hidden && screen === Screen.PLAY) {
        keyRouter.interrupt();
        setScreen(Screen.SETUP);
      }
    };
    document.addEventListener('visibilitychange', onVisibility);
    return () => document.removeEventListener('visibilitychange', onVisibility);
  }, [screen]);

  const updateSettings = (patch: Partial<SettingsState>) => {
    setSettings((prev) => {
      const next = { ...prev, ...patch };
      // Keep Left-Handed Tabla synced between Settings and Tabla Setup
      if (patch.leftHandedTabla !== undefined) {
        setSetups((s) => ({
          ...s,
          tabla: { ...s.tabla, leftHandedTabla: patch.leftHandedTabla! },
        }));
      }
      if (patch.latchMode !== undefined) {
        setSetups((s) => ({
          ...s,
          harmonium: { ...s.harmonium, latchMode: patch.latchMode! },
          piano: { ...s.piano, latchMode: patch.latchMode! },
          guitar: { ...s.guitar, latchMode: patch.latchMode! },
        }));
      }
      return next;
    });
  };

  const updateSetup = (instrumentId: InstrumentId, patch: Partial<InstrumentSetupState>) => {
    setSetups((prev) => ({
      ...prev,
      [instrumentId]: { ...prev[instrumentId], ...patch },
    }));
    if (patch.leftHandedTabla !== undefined) {
      setSettings((s) => ({ ...s, leftHandedTabla: patch.leftHandedTabla! }));
    }
  };

  const openInstrumentSetup = (id: InstrumentId) => {
    setSelectedInstrument(id);
    setScreen(Screen.SETUP);
    const def = getInstrument(id);
    webAudio.applyReverb(setups[id].reverb);
    void webAudio.loadInstrument(def.folder, def.sampleFiles);
  };

  const startPlayMode = () => {
    const setup = setups[selectedInstrument];
    const capo = selectedInstrument === 'guitar' ? setup.capo : 0;
    const rootMidi = rootMidiFromSetup(setup.baseNoteSa, setup.octave, capo);
    const sustainLength =
      selectedInstrument === 'piano' ? setup.pianoSustain : setup.bellowsSustain;
    webAudio.applyReverb(setup.reverb);
    keyRouter.enterPlayMode({
      instrumentId: selectedInstrument,
      rootMidi,
      leftHandedTabla: settings.leftHandedTabla || setup.leftHandedTabla,
      latchMode: setup.latchMode,
      masterVolume: settings.masterVolume,
      instrumentVolume: setup.instrumentVolume,
      sustainLength,
      drone: setup.drone,
      taalLoop: setup.taalLoop,
      metronomeEnabled: setup.metronomeEnabled,
      metronomeBpm: setup.metronomeBpm,
    });
    setScreen(Screen.PLAY);
  };

  const handleDrawerSelect = (destination: DrawerDestination) => {
    if (screen === Screen.PLAY) keyRouter.interrupt();
    switch (destination) {
      case DrawerDestination.HOME:
        setScreen(Screen.HOME);
        break;
      case DrawerDestination.SETTINGS:
        setScreen(Screen.SETTINGS);
        break;
      case DrawerDestination.KEYBOARD_CHECK:
        setScreen(Screen.KEYBOARD_CHECK);
        break;
      case DrawerDestination.KEY_GUIDE:
        setScreen(Screen.KEY_GUIDE);
        break;
      case DrawerDestination.ABOUT_CREDITS:
        setScreen(Screen.ABOUT_CREDITS);
        break;
    }
  };

  const activeDrawer: DrawerDestination =
    screen === Screen.SETTINGS
      ? DrawerDestination.SETTINGS
      : screen === Screen.KEYBOARD_CHECK
      ? DrawerDestination.KEYBOARD_CHECK
      : screen === Screen.KEY_GUIDE
      ? DrawerDestination.KEY_GUIDE
      : screen === Screen.ABOUT_CREDITS
      ? DrawerDestination.ABOUT_CREDITS
      : DrawerDestination.HOME;

  const currentSetup = setups[selectedInstrument];
  const currentRootMidi = rootMidiFromSetup(
    currentSetup.baseNoteSa,
    currentSetup.octave,
    selectedInstrument === 'guitar' ? currentSetup.capo : 0
  );

  return (
    <div
      className="min-h-[100dvh]"
      style={{
        backgroundColor: 'var(--tb-background)',
        color: 'var(--tb-on-background)',
      }}
    >
      {screen === Screen.SPLASH ? (
        <SplashScreen
          onContinue={() => {
            webAudio.ensureContext();
            if (!settings.muteWelcomeChord) {
              void webAudio.playWelcomeChord();
            }
            setScreen(onboardingDone ? Screen.HOME : Screen.ONBOARDING);
          }}
        />
      ) : null}

      {screen === Screen.ONBOARDING ? (
        <OnboardingScreen
          onComplete={() => {
            setOnboardingDone(true);
            saveOnboardingDone(true);
            setScreen(Screen.HOME);
          }}
        />
      ) : null}

      {screen === Screen.HOME ? (
        <HomeScreen
          keyboardStatus={keyboardStatus}
          bankStatuses={bankStatuses}
          onMenuClick={() => setDrawerOpen(true)}
          onSelectInstrument={openInstrumentSetup}
        />
      ) : null}

      {screen === Screen.SETUP ? (
        <SetupScreen
          instrumentId={selectedInstrument}
          setup={currentSetup}
          keyboardStatus={keyboardStatus}
          bankStatus={bankStatuses[selectedInstrument]}
          onBack={() => setScreen(Screen.HOME)}
          onMenuClick={() => setDrawerOpen(true)}
          onChangeSetup={(patch) => updateSetup(selectedInstrument, patch)}
          onStartPlaying={startPlayMode}
          onRetryLoad={() => {
            const def = getInstrument(selectedInstrument);
            void webAudio.loadInstrument(def.folder, def.sampleFiles);
          }}
        />
      ) : null}

      {screen === Screen.PLAY ? (
        <PlayModeScreen
          playState={playState}
          keyboardStatus={keyboardStatus}
          keepScreenAwake={settings.keepScreenAwakeInPlayMode}
          onExit={() => keyRouter.exitPlayMode()}
        />
      ) : null}

      {screen === Screen.SETTINGS ? (
        <SettingsScreen
          settings={settings}
          keyboardStatus={keyboardStatus}
          onBack={() => setScreen(Screen.HOME)}
          onMenuClick={() => setDrawerOpen(true)}
          onChangeSettings={updateSettings}
          onResetInstrumentSetups={() => setSetups(createDefaultSetups())}
          onResetAllSettings={() => setSettings({ ...DEFAULT_SETTINGS })}
          onShowOnboardingAgain={() => {
            setOnboardingDone(false);
            saveOnboardingDone(false);
            setScreen(Screen.ONBOARDING);
          }}
        />
      ) : null}

      {screen === Screen.KEYBOARD_CHECK ? (
        <KeyboardCheckScreen
          keyboardStatus={keyboardStatus}
          activeInstrumentId={selectedInstrument}
          rootMidi={currentRootMidi}
          leftHandedTabla={settings.leftHandedTabla}
          announcePressedKeys={settings.announcePressedKeysInKeyboardCheck}
          vibrationEnabled={settings.vibrationFeedback}
          onBack={() => setScreen(Screen.HOME)}
          onMenuClick={() => setDrawerOpen(true)}
          onSelectInstrument={setSelectedInstrument}
        />
      ) : null}

      {screen === Screen.KEY_GUIDE ? (
        <KeyGuideScreen
          rootMidi={currentRootMidi}
          leftHandedTabla={settings.leftHandedTabla}
          latchMode={currentSetup.latchMode || settings.latchMode}
          onBack={() => setScreen(Screen.HOME)}
          onMenuClick={() => setDrawerOpen(true)}
        />
      ) : null}

      {screen === Screen.ABOUT_CREDITS ? (
        <AboutCreditsScreen
          onBack={() => setScreen(Screen.HOME)}
          onMenuClick={() => setDrawerOpen(true)}
        />
      ) : null}

      <AppDrawer
        open={drawerOpen}
        active={activeDrawer}
        onClose={() => setDrawerOpen(false)}
        onSelect={handleDrawerSelect}
      />
    </div>
  );
}
