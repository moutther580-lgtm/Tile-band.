import {
  ChordQuality,
  InstrumentCategory,
  InstrumentDefinition,
  InstrumentId,
  PlayableKey,
  TaalLoopId,
} from './types';
import {
  fileNamePart,
  pitchClassName,
  rateForSemitones,
  spokenPitchClass,
} from './noteNames';

export const BEND_RATE = 1.08;

export interface ResolvedSample {
  folder: string;
  fileName: string;
  rate: number;
  loop: boolean;
}

export interface TaalLoopDefinition {
  id: TaalLoopId;
  label: string;
  spokenLabel: string;
  fileName?: string;
  bpm?: number;
  beats?: number;
  theka?: string;
}

export const TAAL_LOOPS: TaalLoopDefinition[] = [
  { id: 'off', label: 'Off', spokenLabel: 'Taal loop off' },
  {
    id: 'keherwa',
    label: 'Keherwa (8 beats)',
    spokenLabel: 'Keherwa taal, 8 beats, 100 beats per minute',
    fileName: 'tabla_taal_keherwa_100bpm.ogg',
    bpm: 100,
    beats: 8,
    theka: 'Dha Ge Na Ti | Na Ke Dhi Na',
  },
  {
    id: 'dadra',
    label: 'Dadra (6 beats)',
    spokenLabel: 'Dadra taal, 6 beats, 100 beats per minute',
    fileName: 'tabla_taal_dadra_100bpm.ogg',
    bpm: 100,
    beats: 6,
    theka: 'Dha Dhi Na | Dha Tu Na',
  },
  {
    id: 'teen_taal',
    label: 'Teen Taal (16 beats)',
    spokenLabel: 'Teen Taal, 16 beats, 80 beats per minute',
    fileName: 'tabla_taal_teen_taal_80bpm.ogg',
    bpm: 80,
    beats: 16,
    theka: 'Dha Dhin Dhin Dha | Dha Dhin Dhin Dha | Dha Tin Tin Ta | Ta Dhin Dhin Dha',
  },
];

function melodic(
  code: string,
  keyLabel: string,
  id: string,
  label: string,
  offset: number,
  row: 'top' | 'home' | 'bottom',
  isShortKey = false
): PlayableKey {
  return {
    code,
    keyLabel,
    id,
    label,
    spokenLabel: label,
    semitoneOffset: offset,
    row,
    isShortKey,
  };
}

function melodicKeys(isPiano = false): PlayableKey[] {
  const sargamHome: Array<[string, string, string, string, number]> = isPiano
    ? [
        ['KeyA', 'A', 'c', 'C', 0],
        ['KeyS', 'S', 'd', 'D', 2],
        ['KeyD', 'D', 'e', 'E', 4],
        ['KeyF', 'F', 'f', 'F', 5],
        ['KeyJ', 'J', 'g', 'G', 7],
        ['KeyK', 'K', 'a', 'A', 9],
        ['KeyL', 'L', 'b', 'B', 11],
        ['Semicolon', ';', 'upper_c', 'Upper C', 12],
      ]
    : [
        ['KeyA', 'A', 'sa', 'Sa', 0],
        ['KeyS', 'S', 're', 'Re', 2],
        ['KeyD', 'D', 'ga', 'Ga', 4],
        ['KeyF', 'F', 'ma', 'Ma', 5],
        ['KeyJ', 'J', 'pa', 'Pa', 7],
        ['KeyK', 'K', 'dha', 'Dha', 9],
        ['KeyL', 'L', 'ni', 'Ni', 11],
        ['Semicolon', ';', 'upper_sa', 'Upper Sa', 12],
      ];

  const topKeys: Array<[string, string, string, string, number]> = isPiano
    ? [
        ['KeyW', 'W', 'c_sharp', 'C#', 1],
        ['KeyE', 'E', 'd_sharp', 'D#', 3],
        ['KeyT', 'T', 'f_sharp', 'F#', 6],
        ['KeyU', 'U', 'g_sharp', 'G#', 8],
        ['KeyI', 'I', 'a_sharp', 'A#', 10],
      ]
    : [
        ['KeyW', 'W', 'komal_re', 're', 1],
        ['KeyE', 'E', 'komal_ga', 'ga', 3],
        ['KeyT', 'T', 'tivra_ma', 'ma', 6],
        ['KeyU', 'U', 'komal_dha', 'dha', 8],
        ['KeyI', 'I', 'komal_ni', 'ni', 10],
      ];

  const topSpoken: Record<string, string> = isPiano
    ? {
        c_sharp: 'C sharp, D flat',
        d_sharp: 'D sharp, E flat',
        f_sharp: 'F sharp, G flat',
        g_sharp: 'G sharp, A flat',
        a_sharp: 'A sharp, B flat',
      }
    : {
        komal_re: 'Komal Re',
        komal_ga: 'Komal Ga',
        tivra_ma: 'Tivra Ma',
        komal_dha: 'Komal Dha',
        komal_ni: 'Komal Ni',
      };

  const lowerRow: Array<[string, string, string, string, number]> = isPiano
    ? [
        ['KeyZ', 'Z', 'lower_c', 'C⁻', -12],
        ['KeyX', 'X', 'lower_d', 'D⁻', -10],
        ['KeyC', 'C', 'lower_e', 'E⁻', -8],
        ['KeyV', 'V', 'lower_f', 'F⁻', -7],
        ['KeyM', 'M', 'lower_g', 'G⁻', -5],
        ['Comma', ',', 'lower_a', 'A⁻', -3],
        ['Period', '.', 'lower_b', 'B⁻', -1],
        ['Slash', '/', 'c_slash', 'C', 0],
      ]
    : [
        ['KeyZ', 'Z', 'lower_sa', 'Lower Sa', -12],
        ['KeyX', 'X', 'lower_re', 'Lower Re', -10],
        ['KeyC', 'C', 'lower_ga', 'Lower Ga', -8],
        ['KeyV', 'V', 'lower_ma', 'Lower Ma', -7],
        ['KeyM', 'M', 'lower_pa', 'Lower Pa', -5],
        ['Comma', ',', 'lower_dha', 'Lower Dha', -3],
        ['Period', '.', 'lower_ni', 'Lower Ni', -1],
        ['Slash', '/', 'sa_slash', 'Sa', 0],
      ];

  return [
    ...lowerRow.map(([code, keyLabel, id, label, offset]) =>
      melodic(code, keyLabel, id, label, offset, 'bottom')
    ),
    ...sargamHome.map(([code, keyLabel, id, label, offset]) =>
      melodic(code, keyLabel, id, label, offset, 'home')
    ),
    ...topKeys.map(([code, keyLabel, id, label, offset]) => ({
      ...melodic(code, keyLabel, id, label, offset, 'top', true),
      spokenLabel: topSpoken[id] || label,
    })),
  ];
}

function noteFiles(prefix: string, lowestMidi: number, highestMidi: number): string[] {
  const files: string[] = [];
  for (let m = lowestMidi; m <= highestMidi; m++) {
    files.push(`${prefix}${fileNamePart(m)}.ogg`);
  }
  return files;
}

function bol(
  code: string,
  keyLabel: string,
  id: string,
  label: string,
  spokenLabel: string,
  sampleFile: string,
  side: 'bayan' | 'dayan' | 'both',
  bendable = false
): PlayableKey {
  return {
    code,
    keyLabel,
    id,
    label,
    spokenLabel,
    sampleFile,
    side,
    bendable,
    row: side === 'both' ? 'center' : 'home',
  };
}

function tablaKeysRightHanded(): PlayableKey[] {
  return [
    bol('KeyD', 'D', 'ke', 'Ke', 'Ke, also called Kat', 'tabla_ke.wav', 'bayan'),
    bol('KeyF', 'F', 'ge', 'Ge', 'Ge, also called Ghe', 'tabla_ghe.wav', 'bayan', true),
    bol('KeyG', 'G', 'dha', 'Dha', 'Dha', 'tabla_dha.wav', 'both'),
    bol('KeyH', 'H', 'dhin', 'Dhin', 'Dhin', 'tabla_dhin_ajaysm.wav', 'both'),
    bol('KeyJ', 'J', 'na', 'Na', 'Na, also called Ta', 'tabla_na.wav', 'dayan'),
    bol('KeyK', 'K', 'tin', 'Tin', 'Tin', 'tabla_tin_ajaysm.wav', 'dayan'),
    bol('KeyL', 'L', 'tun', 'Tun', 'Tun', 'tabla_tun.wav', 'dayan'),
    bol('KeyU', 'U', 'te', 'Te', 'Te', 'tabla_te.wav', 'dayan'),
    bol('KeyI', 'I', 're', 'Re', 'Re', 'tabla_re.wav', 'dayan'),
    bol('KeyO', 'O', 'tita', 'TiTa', 'TiTa', 'tabla_tit_ajaysm.wav', 'dayan'),
  ];
}

const TABLA_MIRROR: Record<string, [string, string]> = {
  KeyF: ['KeyJ', 'J'],
  KeyD: ['KeyK', 'K'],
  KeyJ: ['KeyF', 'F'],
  KeyK: ['KeyD', 'D'],
  KeyL: ['KeyS', 'S'],
  KeyG: ['KeyH', 'H'],
  KeyH: ['KeyG', 'G'],
  KeyU: ['KeyR', 'R'],
  KeyI: ['KeyE', 'E'],
  KeyO: ['KeyW', 'W'],
};

function tablaKeysLeftHanded(): PlayableKey[] {
  return tablaKeysRightHanded().map((key) => {
    const mapped = TABLA_MIRROR[key.code];
    if (!mapped) return key;
    return { ...key, code: mapped[0], keyLabel: mapped[1] };
  });
}

function chordArm(
  code: string,
  keyLabel: string,
  degree: string,
  rootOffset: number,
  quality: ChordQuality,
  row: 'top' | 'home'
): PlayableKey {
  return {
    code,
    keyLabel,
    id: `chord_${degree.replace('°', 'dim').replace('b', 'flat')}`,
    label: degree,
    spokenLabel: `Chord ${degree}`,
    chordDegree: degree,
    chordRootOffset: rootOffset,
    chordQuality: quality,
    row,
    side: 'chord',
  };
}

function strumKey(
  code: string,
  keyLabel: string,
  id: string,
  label: string,
  strum: 'down' | 'up' | 'arpeggio' | 'muted'
): PlayableKey {
  return {
    code,
    keyLabel,
    id,
    label,
    spokenLabel: label,
    strum,
    row: 'strum',
    side: 'strum',
  };
}

export const HARMONIUM_DEFINITION: InstrumentDefinition = {
  number: 1,
  id: 'harmonium',
  name: 'Harmonium',
  folder: 'harmonium',
  category: InstrumentCategory.MELODIC_SUSTAINED,
  description: 'Sustained reed organ. Hold keys to hold notes, Sa to upper Sa on the home row.',
  keys: melodicKeys(false),
  spaceLabel: 'Bellows sustain',
  helpText:
    'Harmonium. A S D F, J K L semicolon play Sa to upper Sa. ' +
    'W E T U I play the altered notes. Z X C V and M comma period slash play the lower octave. ' +
    'Space sustain. Backspace twice exits',
  tempoAnswer: 'Tempo is not used in Harmonium',
  latchable: true,
  sampleFiles: noteFiles('harmonium_', 48, 73),
  lowestSampleMidi: 48,
  highestSampleMidi: 73,
  noteFilePrefix: 'harmonium_',
  maxVoices: 12,
};

export const TABLA_DEFINITION: InstrumentDefinition = {
  number: 2,
  id: 'tabla',
  name: 'Tabla',
  folder: 'tabla',
  category: InstrumentCategory.PERCUSSION,
  description: 'Bayan under the left hand, dayan under the right. Space bends the bayan.',
  keys: tablaKeysRightHanded(),
  leftHandedKeys: tablaKeysLeftHanded(),
  spaceLabel: 'Bayan bend',
  helpText:
    'Tabla. F Ge, D Ke, J Na, K Tin, L Tun. G Dha, H Dhin. ' +
    'U Te, I Re, O TiTa. Space bends the bayan. Backspace twice exits',
  tempoAnswer: 'Tabla tempo is set in Setup',
  latchable: false,
  sampleFiles: Array.from(
    new Set(tablaKeysRightHanded().map((k) => k.sampleFile).filter(Boolean) as string[])
  ),
  maxVoices: 16,
};

export const PIANO_DEFINITION: InstrumentDefinition = {
  number: 3,
  id: 'piano',
  name: 'Piano',
  folder: 'piano',
  category: InstrumentCategory.MELODIC_PERCUSSIVE,
  description: 'Upright piano. Same keys as harmonium, Space is the sustain pedal.',
  keys: melodicKeys(true),
  spaceLabel: 'Sustain pedal',
  helpText:
    'Piano. A S D F, J K L semicolon play Sa to upper Sa. ' +
    'W E T U I play the altered notes. Z X C V and M comma period slash play the lower octave. ' +
    'Space sustain pedal. Backspace twice exits',
  tempoAnswer: 'Tempo is not used in Piano',
  latchable: true,
  sampleFiles: noteFiles('piano_', 36, 84),
  lowestSampleMidi: 36,
  highestSampleMidi: 84,
  noteFilePrefix: 'piano_',
  maxVoices: 16,
};

export const GUITAR_DEFINITION: InstrumentDefinition = {
  number: 4,
  id: 'guitar',
  name: 'Guitar',
  folder: 'guitar',
  category: InstrumentCategory.CHORD_STRUM,
  description: 'Chord keys arm a chord silently, J K L semicolon strum it. Space lets it ring.',
  keys: [
    chordArm('KeyA', 'A', 'vi', 9, ChordQuality.MINOR, 'home'),
    chordArm('KeyS', 'S', 'V', 7, ChordQuality.MAJOR, 'home'),
    chordArm('KeyD', 'D', 'IV', 5, ChordQuality.MAJOR, 'home'),
    chordArm('KeyF', 'F', 'I', 0, ChordQuality.MAJOR, 'home'),
    chordArm('KeyQ', 'Q', 'vii°', 11, ChordQuality.DIMINISHED, 'top'),
    chordArm('KeyW', 'W', 'bVII', -2, ChordQuality.MAJOR, 'top'),
    chordArm('KeyE', 'E', 'iii', 4, ChordQuality.MINOR, 'top'),
    chordArm('KeyR', 'R', 'ii', 2, ChordQuality.MINOR, 'top'),
    strumKey('KeyJ', 'J', 'strum_down', 'Downstroke', 'down'),
    strumKey('KeyK', 'K', 'strum_up', 'Upstroke', 'up'),
    strumKey('KeyL', 'L', 'strum_arpeggio', 'Arpeggio', 'arpeggio'),
    strumKey('Semicolon', ';', 'strum_muted', 'Muted strum', 'muted'),
  ],
  spaceLabel: 'Let ring',
  helpText:
    'Guitar. A S D F arm chords vi, V, IV, I. Q W E R arm vii diminished, flat VII, iii, ii. ' +
    'J downstroke, K upstroke, L arpeggio, semicolon muted strum. Space let ring. Backspace twice exits',
  tempoAnswer: 'Tempo is not used in Guitar',
  latchable: true,
  sampleFiles: noteFiles('guitar_', 38, 74),
  lowestSampleMidi: 38,
  highestSampleMidi: 74,
  noteFilePrefix: 'guitar_',
  maxVoices: 12,
};

export const INSTRUMENTS: InstrumentDefinition[] = [
  HARMONIUM_DEFINITION,
  TABLA_DEFINITION,
  PIANO_DEFINITION,
  GUITAR_DEFINITION,
];

export function getInstrument(id: InstrumentId): InstrumentDefinition {
  return INSTRUMENTS.find((i) => i.id === id) || HARMONIUM_DEFINITION;
}

export function getInstrumentByNumber(num: number): InstrumentDefinition | undefined {
  return INSTRUMENTS.find((i) => i.number === num);
}

export function keysFor(def: InstrumentDefinition, leftHanded: boolean): PlayableKey[] {
  return leftHanded && def.leftHandedKeys ? def.leftHandedKeys : def.keys;
}

export function keyByCode(
  def: InstrumentDefinition,
  code: string,
  leftHanded: boolean
): PlayableKey | undefined {
  return keysFor(def, leftHanded).find((k) => k.code === code);
}

export function defaultChord(def: InstrumentDefinition): PlayableKey | undefined {
  return def.keys.find((k) => k.chordDegree === 'I') || def.keys.find((k) => k.chordDegree);
}

export function resolveMelodicSample(
  def: InstrumentDefinition,
  rootMidi: number,
  semitoneOffset: number
): ResolvedSample {
  const wanted = rootMidi + semitoneOffset;
  const low = def.lowestSampleMidi ?? wanted;
  const high = def.highestSampleMidi ?? wanted;
  const nearest = Math.max(low, Math.min(high, wanted));
  const shift = Math.max(-12, Math.min(12, wanted - nearest));
  const prefix = def.noteFilePrefix ?? `${def.folder}_`;
  return {
    folder: def.folder,
    fileName: `${prefix}${fileNamePart(nearest)}.ogg`,
    rate: rateForSemitones(shift),
    loop: false,
  };
}

export function resolveBolSample(
  def: InstrumentDefinition,
  key: PlayableKey,
  bent: boolean
): ResolvedSample {
  return {
    folder: def.folder,
    fileName: key.sampleFile!,
    rate: bent && key.bendable ? BEND_RATE : 1.0,
    loop: false,
  };
}

export function resolveGuitarChordStrings(
  def: InstrumentDefinition,
  rootMidi: number,
  chordKey: PlayableKey
): ResolvedSample[] {
  const quality = chordKey.chordQuality ?? ChordQuality.MAJOR;
  const fifth = quality === ChordQuality.DIMINISHED ? 6 : 7;
  const third = quality === ChordQuality.MAJOR ? 4 : 3;
  const intervals = [0, fifth, 12, 12 + third, 12 + fifth, 24];
  let chordRoot = rootMidi - 12 + (chordKey.chordRootOffset ?? 0);
  const low = def.lowestSampleMidi ?? 38;
  const high = def.highestSampleMidi ?? 74;
  while (chordRoot < low) chordRoot += 12;
  while (chordRoot + intervals[intervals.length - 1] > high && chordRoot - 12 >= low) {
    chordRoot -= 12;
  }
  return intervals.map((interval) => {
    const wanted = chordRoot + interval;
    const nearest = Math.max(low, Math.min(high, wanted));
    const shift = Math.max(-3, Math.min(3, wanted - nearest));
    return {
      folder: def.folder,
      fileName: `guitar_${fileNamePart(nearest)}.ogg`,
      rate: rateForSemitones(shift),
      loop: false,
    };
  });
}

export function chordDisplayName(rootMidi: number, chordKey: PlayableKey): string {
  const root = rootMidi + (chordKey.chordRootOffset ?? 0);
  const quality = chordKey.chordQuality ?? ChordQuality.MAJOR;
  const suffix =
    quality === ChordQuality.MAJOR
      ? 'major'
      : quality === ChordQuality.MINOR
      ? 'minor'
      : 'diminished';
  return `${pitchClassName(root)} ${suffix}`;
}

export function chordSpokenName(rootMidi: number, chordKey: PlayableKey): string {
  const root = rootMidi + (chordKey.chordRootOffset ?? 0);
  const quality = chordKey.chordQuality ?? ChordQuality.MAJOR;
  const suffix =
    quality === ChordQuality.MAJOR
      ? 'major'
      : quality === ChordQuality.MINOR
      ? 'minor'
      : 'diminished';
  return `${spokenPitchClass(root)} ${suffix}`;
}

export const CREDITS_LIST: Array<{ role: string; name: string }> = [
  {
    role: 'Harmonium samples (CC BY 3.0)',
    name: 'donyaquick (Yale Euterpea Studio), Freesound #330410, via tonejs-instruments by Nicholaus Brosowsky',
  },
  {
    role: 'Piano samples (CC BY 3.0)',
    name: 'VSCO 2 Community Edition upright piano (Versilian Studios / Simon Dalzell, Ivy Audio), via tonejs-instruments by Nicholaus P. Brosowsky',
  },
  {
    role: 'Acoustic guitar samples (CC BY 3.0)',
    name: 'University of Iowa Electronic Music Studios (Musical Instrument Samples), via tonejs-instruments by Nicholaus P. Brosowsky',
  },
  {
    role: 'Tabla strokes — labelled set (CC BY 4.0)',
    name: 'ajaysm, Freesound ("Tabla Strokes" pack)',
  },
  {
    role: 'Tabla bols & taal loops (CC0 1.0)',
    name: 'mmiron (Freesound #8162) & lezaarth (Freesound #242591), via Sonic Pi',
  },
  {
    role: 'Metronome ticks & tanpura drone',
    name: 'looppool (Freesound #13113, CC0) via Sonic Pi; synthesized Pa-Sa-Sa-Sa tanpura created for TactileBand',
  },
];

export const OPEN_SOURCE_LICENCES_TEXT = [
  'Creative Commons Attribution 3.0 Unported (CC BY 3.0)',
  'Used for Harmonium, Piano, and Acoustic Guitar sample distributions from tonejs-instruments (https://github.com/nbrosowsky/tonejs-instruments). Changes made: format conversion (MP3 to OGG Vorbis), silence trim, fade-in/out, peak normalization, and harmonium F#4 derived by 1-semitone pitch shift.',
  '',
  'Creative Commons Attribution 4.0 International (CC BY 4.0)',
  'Used for tabla_*_ajaysm.wav strokes by ajaysm on Freesound (https://freesound.org/people/ajaysm/packs/10737/). Changes made: format conversion, mono mixdown, and micro fades.',
  '',
  'Creative Commons Zero 1.0 Public Domain (CC0 1.0)',
  'Used for main tabla bols (mmiron / Sonic Pi), taal loops (assembled from CC0 bols and converted to OGG Vorbis), and metronome click samples (looppool / Sonic Pi).',
  '',
  'Synthesized tanpura drone (tanpura_C_pa_sa.ogg)',
  'Generated with a harmonic pluck model for TactileBand; no third-party audio used.',
].join('\n');
