export type InstrumentId = 'harmonium' | 'tabla' | 'piano' | 'guitar';

export enum InstrumentCategory {
  MELODIC_SUSTAINED = 'MELODIC_SUSTAINED',
  MELODIC_PERCUSSIVE = 'MELODIC_PERCUSSIVE',
  PERCUSSION = 'PERCUSSION',
  CHORD_STRUM = 'CHORD_STRUM',
}

export enum ChordQuality {
  MAJOR = 'MAJOR',
  MINOR = 'MINOR',
  DIMINISHED = 'DIMINISHED',
}

export enum Screen {
  SPLASH = 'SPLASH',
  ONBOARDING = 'ONBOARDING',
  HOME = 'HOME',
  SETUP = 'SETUP',
  PLAY = 'PLAY',
  SETTINGS = 'SETTINGS',
  KEYBOARD_CHECK = 'KEYBOARD_CHECK',
  KEY_GUIDE = 'KEY_GUIDE',
  ABOUT_CREDITS = 'ABOUT_CREDITS',
}

export enum DrawerDestination {
  HOME = 'HOME',
  SETTINGS = 'SETTINGS',
  KEYBOARD_CHECK = 'KEYBOARD_CHECK',
  KEY_GUIDE = 'KEY_GUIDE',
  ABOUT_CREDITS = 'ABOUT_CREDITS',
}

export enum KeyboardStatus {
  CONNECTED = 'CONNECTED',
  TOUCH_MODE = 'TOUCH_MODE',
}

export enum LoadState {
  READY = 'READY',
  LOADING = 'LOADING',
  ERROR = 'ERROR',
}

export enum TouchSensitivity {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
}

export enum OctaveRange {
  LOWER = 'LOWER',
  MIDDLE = 'MIDDLE',
  HIGHER = 'HIGHER',
}

export enum RingLength {
  SHORT = 'SHORT',
  MEDIUM = 'MEDIUM',
  LONG = 'LONG',
}

export enum ReverbAmount {
  OFF = 'OFF',
  SMALL_ROOM = 'SMALL_ROOM',
  HALL = 'HALL',
}

export enum GuitarPlayStyle {
  STRINGS = 'STRINGS',
  CHORDS = 'CHORDS',
}

export enum GuitarTuning {
  STANDARD = 'STANDARD',
  DROP_D = 'DROP_D',
  OPEN_G = 'OPEN_G',
}

export enum StrumDirection {
  DOWN = 'DOWN',
  UP = 'UP',
  ALTERNATE = 'ALTERNATE',
}

export enum TouchResponse {
  SOFT = 'SOFT',
  NORMAL = 'NORMAL',
  FIRM = 'FIRM',
}

export type TaalLoopId = 'off' | 'keherwa' | 'dadra' | 'teen_taal';

export interface PlayableKey {
  code: string;
  keyLabel: string;
  id: string;
  label: string;
  spokenLabel: string;
  semitoneOffset?: number;
  sampleFile?: string;
  bendable?: boolean;
  chordDegree?: string;
  chordRootOffset?: number;
  chordQuality?: ChordQuality;
  strum?: 'down' | 'up' | 'arpeggio' | 'muted';
  row?: 'top' | 'home' | 'bottom' | 'center' | 'strum';
  side?: 'bayan' | 'dayan' | 'both' | 'chord' | 'strum';
  isShortKey?: boolean;
}

export interface InstrumentDefinition {
  number: number;
  id: InstrumentId;
  name: string;
  folder: string;
  category: InstrumentCategory;
  description: string;
  keys: PlayableKey[];
  leftHandedKeys?: PlayableKey[];
  spaceLabel: string;
  helpText: string;
  tempoAnswer: string;
  latchable: boolean;
  sampleFiles: string[];
  lowestSampleMidi?: number;
  highestSampleMidi?: number;
  noteFilePrefix?: string;
  maxVoices: number;
}

export interface SettingsState {
  // Audio
  masterVolume: number;
  muteWelcomeChord: boolean;
  lowLatencyMode: boolean;
  wiredHeadphonesWarning: boolean;
  // Accessibility
  darkTheme: boolean;
  largeText: boolean;
  highContrast: boolean;
  reduceMotion: boolean;
  vibrationFeedback: boolean;
  focusHighlight: boolean;
  keepScreenAwakeInPlayMode: boolean;
  // Keyboard
  altShortcuts: boolean;
  keyRepeat: boolean;
  announcePressedKeysInKeyboardCheck: boolean;
  // Play and instruments
  leftHandedTabla: boolean;
  latchMode: boolean;
  touchSensitivity: TouchSensitivity;
}

export interface InstrumentSetupState {
  instrumentId: InstrumentId;
  instrumentVolume: number;
  latchMode: boolean;
  // Harmonium / Piano / Guitar root & range
  baseNoteSa: string;
  octave: OctaveRange;
  // Harmonium
  drone: boolean;
  bellowsSustain: RingLength;
  // Tabla
  leftHandedTabla: boolean;
  tablaTuning: string;
  taalLoop: TaalLoopId;
  metronomeEnabled: boolean;
  metronomeBpm: number;
  // Piano
  pianoSustain: RingLength;
  touchResponse: TouchResponse;
  // Guitar
  guitarPlayStyle: GuitarPlayStyle;
  guitarTuning: GuitarTuning;
  capo: number;
  strumDirection: StrumDirection;
  // Shared
  reverb: ReverbAmount;
}

export interface PlayState {
  inPlayMode: boolean;
  instrumentId: InstrumentId;
  rootMidi: number;
  expressionHeld: boolean;
  switchArmed: boolean;
  leftHandedTabla: boolean;
  latchMode: boolean;
  pressedCodes: string[];
  latchedCodes: string[];
  armedChordDegree: string | null;
  panicArmed: boolean;
  lastSpokenLine: string | null;
  droneActive: boolean;
  taalLoop: TaalLoopId;
  metronomeActive: boolean;
  metronomeBpm: number;
}

export const SPEECH_PHRASES = {
  START_PLAYING:
    'Please turn off or suspend your screen reader now. ' +
    'Hold both volume buttons for 3 seconds if you use TalkBack.',
  EXIT_PLAY_MODE:
    'Exited Play Mode. Please turn your screen reader back on. ' +
    'Hold both volume buttons for 3 seconds for TalkBack.',
} as const;

export const HOME_ROW_CODES = [
  'KeyA',
  'KeyS',
  'KeyD',
  'KeyF',
  'KeyJ',
  'KeyK',
  'KeyL',
  'Semicolon',
] as const;

export const HOME_ROW_LABELS: Record<string, string> = {
  KeyA: 'A',
  KeyS: 'S',
  KeyD: 'D',
  KeyF: 'F',
  KeyJ: 'J',
  KeyK: 'K',
  KeyL: 'L',
  Semicolon: ';',
};

export const DRAWER_ITEMS: Array<{
  destination: DrawerDestination;
  label: string;
  spokenLabel: string;
}> = [
  { destination: DrawerDestination.HOME, label: 'Home', spokenLabel: 'Home' },
  { destination: DrawerDestination.SETTINGS, label: 'Settings', spokenLabel: 'Settings' },
  {
    destination: DrawerDestination.KEYBOARD_CHECK,
    label: 'Keyboard Check',
    spokenLabel: 'Keyboard Check, test your keyboard keys',
  },
  {
    destination: DrawerDestination.KEY_GUIDE,
    label: 'Key Guide (ASDF - JKL;)',
    spokenLabel: 'Key Guide, A S D F, J K L semicolon',
  },
  {
    destination: DrawerDestination.ABOUT_CREDITS,
    label: 'About & Credits',
    spokenLabel: 'About and Credits',
  },
];

export const DEFAULT_SETTINGS: SettingsState = {
  masterVolume: 80,
  muteWelcomeChord: false,
  lowLatencyMode: true,
  wiredHeadphonesWarning: true,
  darkTheme: false,
  largeText: false,
  highContrast: false,
  reduceMotion: false,
  vibrationFeedback: true,
  focusHighlight: true,
  keepScreenAwakeInPlayMode: true,
  altShortcuts: true,
  keyRepeat: false,
  announcePressedKeysInKeyboardCheck: true,
  leftHandedTabla: false,
  latchMode: false,
  touchSensitivity: TouchSensitivity.MEDIUM,
};

export function createDefaultSetup(instrumentId: InstrumentId): InstrumentSetupState {
  return {
    instrumentId,
    instrumentVolume: 85,
    latchMode: false,
    baseNoteSa: 'C',
    octave: OctaveRange.MIDDLE,
    drone: false,
    bellowsSustain: RingLength.MEDIUM,
    leftHandedTabla: false,
    tablaTuning: 'C',
    taalLoop: 'off',
    metronomeEnabled: false,
    metronomeBpm: 100,
    pianoSustain: RingLength.MEDIUM,
    touchResponse: TouchResponse.NORMAL,
    guitarPlayStyle: GuitarPlayStyle.CHORDS,
    guitarTuning: GuitarTuning.STANDARD,
    capo: 0,
    strumDirection: StrumDirection.ALTERNATE,
    reverb: ReverbAmount.SMALL_ROOM,
  };
}

export function createDefaultSetups(): Record<InstrumentId, InstrumentSetupState> {
  return {
    harmonium: createDefaultSetup('harmonium'),
    tabla: createDefaultSetup('tabla'),
    piano: createDefaultSetup('piano'),
    guitar: createDefaultSetup('guitar'),
  };
}
