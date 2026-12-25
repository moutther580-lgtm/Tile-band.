import {
  InstrumentCategory,
  InstrumentDefinition,
  InstrumentId,
  PlayableKey,
  PlayState,
  RingLength,
  SettingsState,
  TaalLoopId,
} from '../data/types';
import {
  BEND_RATE,
  defaultChord,
  getInstrument,
  getInstrumentByNumber,
  keyByCode,
  resolveBolSample,
  resolveGuitarChordStrings,
  resolveMelodicSample,
} from '../data/instruments';
import {
  ALT_INFO_CODES,
  digitFromCode,
  getAltInfoAnswer,
  isForbiddenKey,
} from '../data/keyGuide';
import { clampRoot, DEFAULT_ROOT_MIDI } from '../data/noteNames';
import { vibrate, webAudio } from '../audio/webAudioEngine';
import { speechController } from '../tts/speechController';

interface HeldVoice {
  code: string;
  handles: number[];
  bendable: boolean;
  letRing: boolean;
}

export interface RouterCallbacks {
  onExitPlayMode?: () => void;
  onInstrumentSwitched?: (def: InstrumentDefinition) => void;
  onRootChanged?: (rootMidi: number) => void;
  onLimitReached?: () => void;
}

const SWITCH_WINDOW_MS = 3000;
const PANIC_WINDOW_MS = 1000;

export class TactileKeyRouter {
  private listeners = new Set<(state: PlayState) => void>();
  private callbacks: RouterCallbacks = {};
  private instrument: InstrumentDefinition = getInstrument('harmonium');
  private inPlayMode = false;
  private rootMidi = DEFAULT_ROOT_MIDI;
  private leftHandedTabla = false;
  private latchMode = false;
  private altShortcuts = true;
  private keyRepeat = false;
  private vibrationEnabled = true;
  private sustainLength: RingLength = RingLength.MEDIUM;
  private expressionHeld = false;
  private switchArmedUntil = 0;
  private panicArmedUntil = 0;
  private panicTimer: number | null = null;
  private switchTimer: number | null = null;
  private lastAltAnswer: string | null = null;
  private lastSpokenLine: string | null = null;
  private armedChord: PlayableKey | undefined = undefined;
  private droneActive = false;
  private taalLoop: TaalLoopId = 'off';
  private metronomeActive = false;
  private metronomeBpm = 100;

  private held = new Map<string, HeldVoice>();
  private latched = new Map<string, HeldVoice>();
  private sustained: HeldVoice[] = [];
  private guitarRinging: HeldVoice[] = [];
  private bendVoices: HeldVoice[] = [];

  constructor() {
    speechController.setOnSpeakingChanged((speaking) => {
      webAudio.setSpeechDucked(speaking);
    });
  }

  setCallbacks(cb: RouterCallbacks): void {
    this.callbacks = cb;
  }

  subscribe(listener: (state: PlayState) => void): () => void {
    this.listeners.add(listener);
    listener(this.snapshot());
    return () => this.listeners.delete(listener);
  }

  syncSettings(settings: SettingsState): void {
    this.altShortcuts = settings.altShortcuts;
    this.keyRepeat = settings.keyRepeat;
    this.vibrationEnabled = settings.vibrationFeedback;
    webAudio.setMasterVolume(settings.masterVolume / 100);
  }

  snapshot(): PlayState {
    return {
      inPlayMode: this.inPlayMode,
      instrumentId: this.instrument.id,
      rootMidi: this.rootMidi,
      expressionHeld: this.expressionHeld,
      switchArmed: performance.now() < this.switchArmedUntil,
      leftHandedTabla: this.leftHandedTabla,
      latchMode: this.latchMode,
      pressedCodes: Array.from(this.held.keys()),
      latchedCodes: Array.from(this.latched.keys()),
      armedChordDegree: this.armedChord?.chordDegree ?? null,
      panicArmed: performance.now() < this.panicArmedUntil,
      lastSpokenLine: this.lastSpokenLine,
      droneActive: this.droneActive,
      taalLoop: this.taalLoop,
      metronomeActive: this.metronomeActive,
      metronomeBpm: this.metronomeBpm,
    };
  }

  private publish(): void {
    const snap = this.snapshot();
    this.listeners.forEach((l) => l(snap));
  }

  private releaseFadeMs(): number {
    if (this.sustainLength === RingLength.SHORT) return 110;
    if (this.sustainLength === RingLength.LONG) return 680;
    return 260;
  }

  enterPlayMode(options: {
    instrumentId: InstrumentId;
    rootMidi: number;
    leftHandedTabla: boolean;
    latchMode: boolean;
    masterVolume: number;
    instrumentVolume: number;
    sustainLength: RingLength;
    drone: boolean;
    taalLoop: TaalLoopId;
    metronomeEnabled: boolean;
    metronomeBpm: number;
  }): void {
    this.silenceAll(false);
    this.instrument = getInstrument(options.instrumentId);
    this.rootMidi = clampRoot(options.rootMidi);
    this.leftHandedTabla = options.leftHandedTabla;
    this.latchMode = options.latchMode;
    this.sustainLength = options.sustainLength;
    this.armedChord = defaultChord(this.instrument);
    this.droneActive = options.drone;
    this.taalLoop = options.taalLoop;
    this.metronomeActive = options.metronomeEnabled;
    this.metronomeBpm = options.metronomeBpm;
    this.inPlayMode = true;
    this.lastSpokenLine = null;
    this.lastAltAnswer = null;

    webAudio.ensureContext();
    webAudio.setMasterVolume(options.masterVolume / 100);
    webAudio.setInstrumentVolume(options.instrumentVolume / 100);
    void webAudio.loadInstrument(this.instrument.folder, this.instrument.sampleFiles);

    if (options.drone && this.instrument.id === 'harmonium') {
      void webAudio.startDrone(this.rootMidi);
    }
    if (options.taalLoop !== 'off' && this.instrument.id === 'tabla') {
      void webAudio.startTaalLoop(options.taalLoop);
    }
    if (options.metronomeEnabled) {
      void webAudio.startMetronome(options.metronomeBpm);
    }

    this.publish();
    speechController.speakStartPlaying();
  }

  exitPlayMode(): void {
    if (!this.inPlayMode) return;
    this.silenceAll(true);
    this.inPlayMode = false;
    this.publish();
    speechController.speakExitPlayMode();
    this.callbacks.onExitPlayMode?.();
  }

  interrupt(): void {
    this.silenceAll(true);
    this.inPlayMode = false;
    speechController.stop();
    this.publish();
  }

  stopAllSound(armExitWindow = false): void {
    this.silenceAll(false);
    speechController.stop();
    vibrate(this.vibrationEnabled, [30, 30, 30]);
    if (armExitWindow) {
      this.armPanicWindow();
    }
    this.publish();
  }

  setLatchMode(enabled: boolean): void {
    this.latchMode = enabled;
    if (!enabled) {
      // Stop currently latched voices cleanly
      this.latched.forEach((v) => v.handles.forEach((h) => webAudio.stopVoice(h, 120)));
      this.latched.clear();
    }
    vibrate(this.vibrationEnabled, enabled ? [20, 20] : 15);
    this.publish();
  }

  toggleDrone(): void {
    this.droneActive = !this.droneActive;
    if (this.droneActive) {
      void webAudio.startDrone(this.rootMidi);
    } else {
      webAudio.stopDrone();
    }
    this.publish();
  }

  setTaalLoop(taal: TaalLoopId): void {
    this.taalLoop = taal;
    if (taal === 'off') {
      webAudio.stopTaalLoop();
    } else {
      void webAudio.startTaalLoop(taal);
    }
    this.publish();
  }

  toggleMetronome(): void {
    this.metronomeActive = !this.metronomeActive;
    if (this.metronomeActive) {
      void webAudio.startMetronome(this.metronomeBpm);
    } else {
      webAudio.stopMetronome();
    }
    this.publish();
  }

  setMetronomeBpm(bpm: number): void {
    this.metronomeBpm = Math.max(40, Math.min(200, bpm));
    if (this.metronomeActive) {
      void webAudio.startMetronome(this.metronomeBpm);
    }
    this.publish();
  }

  setExpressionHeld(held: boolean): void {
    if (!this.inPlayMode || held === this.expressionHeld) return;
    this.expressionHeld = held;
    if (held) {
      this.onExpressionDown();
    } else {
      this.onExpressionUp();
    }
    this.publish();
  }

  changeRoot(deltaSemitones: number): void {
    const next = clampRoot(this.rootMidi + deltaSemitones);
    if (next === this.rootMidi) {
      webAudio.playLimitTick();
      vibrate(this.vibrationEnabled, [25, 40, 25]);
      this.callbacks.onLimitReached?.();
      return;
    }
    this.rootMidi = next;
    if (this.droneActive) webAudio.updateDronePitch(next);
    vibrate(this.vibrationEnabled, 12);
    this.publish();
    this.callbacks.onRootChanged?.(next);
  }

  switchInstrumentById(id: InstrumentId): void {
    const next = getInstrument(id);
    this.switchInstrument(next);
  }

  private switchInstrument(next: InstrumentDefinition): void {
    this.silenceAll(false);
    this.instrument = next;
    this.armedChord = defaultChord(next);
    void webAudio.loadInstrument(next.folder, next.sampleFiles);
    vibrate(this.vibrationEnabled, 25);
    this.publish();
    speechController.speakInstrumentName(next.name);
    this.callbacks.onInstrumentSwitched?.(next);
  }

  private armPanicWindow(): void {
    this.panicArmedUntil = performance.now() + PANIC_WINDOW_MS;
    if (this.panicTimer) window.clearTimeout(this.panicTimer);
    this.panicTimer = window.setTimeout(() => {
      this.panicArmedUntil = 0;
      this.publish();
    }, PANIC_WINDOW_MS + 20);
  }

  private armSwitchWindow(): void {
    this.switchArmedUntil = performance.now() + SWITCH_WINDOW_MS;
    if (this.switchTimer) window.clearTimeout(this.switchTimer);
    this.switchTimer = window.setTimeout(() => {
      this.switchArmedUntil = 0;
      this.publish();
    }, SWITCH_WINDOW_MS + 20);
  }

  private cancelSwitchWindow(): void {
    this.switchArmedUntil = 0;
    if (this.switchTimer) window.clearTimeout(this.switchTimer);
    this.switchTimer = null;
  }

  private panicOrExit(): void {
    if (performance.now() < this.panicArmedUntil) {
      this.panicArmedUntil = 0;
      if (this.panicTimer) window.clearTimeout(this.panicTimer);
      this.exitPlayMode();
      return;
    }
    this.stopAllSound(true);
  }

  handleKeyDown(e: KeyboardEvent): boolean {
    if (!this.inPlayMode) return false;
    const code = e.code;

    // Never capture forbidden/system keys
    if (isForbiddenKey(code, e.ctrlKey || e.metaKey)) return false;

    // Alt shortcuts speak info only — never play a note
    if (e.altKey) {
      if (this.altShortcuts && ALT_INFO_CODES.has(code) && !e.repeat) {
        e.preventDefault();
        this.speakAltAnswer(code);
        return true;
      }
      return false;
    }

    // Ignore key repeats unless user enabled Key Repeat
    if (e.repeat && !this.keyRepeat) {
      if (
        code === 'Space' ||
        code === 'Backspace' ||
        code === 'Enter' ||
        keyByCode(this.instrument, code, this.leftHandedTabla)
      ) {
        e.preventDefault();
        return true;
      }
      return false;
    }

    // Armed instrument switch: Enter then 1..4
    if (performance.now() < this.switchArmedUntil) {
      const digit = digitFromCode(code);
      if (digit !== null) {
        e.preventDefault();
        this.cancelSwitchWindow();
        const next = getInstrumentByNumber(digit);
        if (next) this.switchInstrument(next);
        else this.publish();
        return true;
      }
      if (code === 'Enter' || code === 'NumpadEnter') {
        e.preventDefault();
        this.cancelSwitchWindow();
        this.publish();
        return true;
      }
      this.cancelSwitchWindow();
    }

    // Shared controls
    if (code === 'Enter' || code === 'NumpadEnter') {
      e.preventDefault();
      this.armSwitchWindow();
      this.publish();
      return true;
    }
    if (code === 'Backspace') {
      e.preventDefault();
      this.panicOrExit();
      return true;
    }
    if (code === 'Space') {
      e.preventDefault();
      if (!this.expressionHeld) {
        this.expressionHeld = true;
        this.onExpressionDown();
        this.publish();
      }
      return true;
    }
    if (code === 'ArrowUp') {
      e.preventDefault();
      this.changeRoot(12);
      return true;
    }
    if (code === 'ArrowDown') {
      e.preventDefault();
      this.changeRoot(-12);
      return true;
    }
    if (code === 'ArrowRight') {
      e.preventDefault();
      this.changeRoot(1);
      return true;
    }
    if (code === 'ArrowLeft') {
      e.preventDefault();
      this.changeRoot(-1);
      return true;
    }

    const playable = keyByCode(this.instrument, code, this.leftHandedTabla);
    if (!playable) return false;

    e.preventDefault();
    this.touchDown(code);
    return true;
  }

  handleKeyUp(e: KeyboardEvent): boolean {
    if (!this.inPlayMode) return false;
    const code = e.code;

    if (code === 'Space') {
      e.preventDefault();
      if (this.expressionHeld) {
        this.expressionHeld = false;
        this.onExpressionUp();
        this.publish();
      }
      return true;
    }

    const playable = keyByCode(this.instrument, code, this.leftHandedTabla);
    if (!playable && !this.held.has(code)) return false;

    e.preventDefault();
    this.touchUp(code);
    return true;
  }

  touchDown(code: string): void {
    if (!this.inPlayMode) return;
    webAudio.ensureContext();
    const playable = keyByCode(this.instrument, code, this.leftHandedTabla);
    if (!playable) return;

    // Guitar chord arming (silent selection)
    if (playable.chordDegree) {
      this.armedChord = playable;
      this.held.set(code, { code, handles: [], bendable: false, letRing: false });
      vibrate(this.vibrationEnabled, 10);
      this.publish();
      return;
    }

    // Latch Mode toggle for melodic keys
    if (this.latchMode && this.instrument.latchable && playable.semitoneOffset !== undefined) {
      const existing = this.latched.get(code);
      if (existing) {
        existing.handles.forEach((h) => webAudio.stopVoice(h, 120));
        this.latched.delete(code);
        vibrate(this.vibrationEnabled, 10);
        this.publish();
        return;
      }
    }

    // Stop prior held voice on same key (re-trigger cleanly)
    const prior = this.held.get(code);
    if (prior) {
      prior.handles.forEach((h) => webAudio.stopVoice(h, 40));
      this.held.delete(code);
    }

    let handles: number[] = [];
    let bendable = false;

    if (playable.semitoneOffset !== undefined) {
      const sample = resolveMelodicSample(
        this.instrument,
        this.rootMidi,
        playable.semitoneOffset
      );
      const gain = this.instrument.id === 'harmonium' ? 0.65 : 0.85;
      const h = webAudio.playSample(sample, gain, 2);
      if (h >= 0) handles = [h];
    } else if (playable.sampleFile) {
      const sample = resolveBolSample(this.instrument, playable, this.expressionHeld);
      const h = webAudio.playSample(sample, 0.9, 2);
      if (h >= 0) {
        handles = [h];
        bendable = Boolean(playable.bendable);
      }
    } else if (playable.strum) {
      const chord = this.armedChord || defaultChord(this.instrument);
      if (chord) {
        const strings = resolveGuitarChordStrings(this.instrument, this.rootMidi, chord);
        handles = webAudio.strum(strings, playable.strum, 0.62, 2);
      }
    }

    const voice: HeldVoice = {
      code,
      handles,
      bendable,
      letRing: this.expressionHeld && this.instrument.category === InstrumentCategory.CHORD_STRUM,
    };

    this.held.set(code, voice);
    if (this.instrument.category === InstrumentCategory.PERCUSSION && bendable) {
      this.bendVoices.push(voice);
    }
    if (this.instrument.category === InstrumentCategory.CHORD_STRUM) {
      this.guitarRinging.push(voice);
    }
    if (this.latchMode && this.instrument.latchable && !playable.strum) {
      this.latched.set(code, voice);
    }

    vibrate(this.vibrationEnabled, 12);
    this.publish();
  }

  touchUp(code: string): void {
    const voice = this.held.get(code);
    if (!voice) return;
    this.held.delete(code);

    if (this.latched.has(code)) {
      this.publish();
      return;
    }

    if (
      this.instrument.category === InstrumentCategory.MELODIC_SUSTAINED ||
      this.instrument.category === InstrumentCategory.MELODIC_PERCUSSIVE
    ) {
      if (this.expressionHeld) {
        this.sustained.push(voice);
      } else {
        const fade = this.releaseFadeMs();
        voice.handles.forEach((h) => webAudio.stopVoice(h, fade));
      }
    } else if (this.instrument.category === InstrumentCategory.CHORD_STRUM) {
      if (this.expressionHeld) {
        voice.letRing = true;
      }
      // Guitar strings naturally decay or ring on Space
    }
    this.publish();
  }

  private onExpressionDown(): void {
    if (this.instrument.category === InstrumentCategory.PERCUSSION) {
      this.bendVoices.forEach((v) =>
        v.handles.forEach((h) => webAudio.setRate(h, BEND_RATE))
      );
    }
    if (this.instrument.category === InstrumentCategory.CHORD_STRUM) {
      this.guitarRinging.forEach((v) => {
        v.letRing = true;
      });
    }
  }

  private onExpressionUp(): void {
    if (
      this.instrument.category === InstrumentCategory.MELODIC_SUSTAINED ||
      this.instrument.category === InstrumentCategory.MELODIC_PERCUSSIVE
    ) {
      const fade = this.releaseFadeMs();
      this.sustained.forEach((v) => v.handles.forEach((h) => webAudio.stopVoice(h, fade)));
      this.sustained = [];
    } else if (this.instrument.category === InstrumentCategory.PERCUSSION) {
      this.bendVoices.forEach((v) => v.handles.forEach((h) => webAudio.setRate(h, 1.0)));
    } else if (this.instrument.category === InstrumentCategory.CHORD_STRUM) {
      const ending = this.guitarRinging.filter((v) => v.letRing);
      ending.forEach((v) => v.handles.forEach((h) => webAudio.stopVoice(h, 150)));
      this.guitarRinging = this.guitarRinging.filter((v) => !v.letRing);
    }
  }

  private speakAltAnswer(code: string): void {
    const answer = getAltInfoAnswer(code, {
      instrument: this.instrument,
      rootMidi: this.rootMidi,
      leftHandedTabla: this.leftHandedTabla,
      latchMode: this.latchMode,
      tablaTempoBpm: this.metronomeBpm,
      tablaTala: this.taalLoop,
      lastAnswer: this.lastAltAnswer,
    });
    if (!answer) return;
    if (code !== 'KeyR') this.lastAltAnswer = answer;
    this.lastSpokenLine = answer;
    speechController.speakAltAnswer(answer);
    this.publish();
  }

  private silenceAll(stopAccompaniment: boolean): void {
    if (stopAccompaniment) {
      webAudio.stopEverything();
      this.droneActive = false;
      this.taalLoop = 'off';
      this.metronomeActive = false;
    } else {
      webAudio.stopAllVoices();
    }
    this.held.clear();
    this.latched.clear();
    this.sustained = [];
    this.guitarRinging = [];
    this.bendVoices = [];
    this.expressionHeld = false;
    this.cancelSwitchWindow();
  }
}

export const keyRouter = new TactileKeyRouter();
