import {
  InstrumentCategory,
  InstrumentDefinition,
  TaalLoopId,
} from './types';
import {
  chordSpokenName,
  INSTRUMENTS,
  keyByCode,
  TAAL_LOOPS,
} from './instruments';
import { octaveOf, spokenName, spokenPitchClass } from './noteNames';

export const FORBIDDEN_CODES = new Set<string>([
  'Escape',
  'Tab',
  'CapsLock',
  'MetaLeft',
  'MetaRight',
  'ControlLeft',
  'ControlRight',
  'OSLeft',
  'OSRight',
  'ContextMenu',
  'AudioVolumeUp',
  'AudioVolumeDown',
  'AudioVolumeMute',
]);

export const ALT_INFO_CODES = new Set<string>([
  'KeyI',
  'KeyS',
  'KeyO',
  'KeyT',
  'KeyL',
  'KeyR',
  'KeyH',
]);

export function physicalKeyName(code: string): string {
  if (code.startsWith('Key')) return code.slice(3);
  if (code.startsWith('Digit')) return code.slice(5);
  const map: Record<string, string> = {
    Semicolon: 'semicolon',
    Comma: 'comma',
    Period: 'period',
    Slash: 'slash',
    Space: 'Space',
    Backspace: 'Backspace',
    Enter: 'Enter',
    NumpadEnter: 'Enter',
    ArrowUp: 'Up arrow',
    ArrowDown: 'Down arrow',
    ArrowLeft: 'Left arrow',
    ArrowRight: 'Right arrow',
    Escape: 'Escape',
    Tab: 'Tab',
    CapsLock: 'Caps Lock',
    AltLeft: 'Alt',
    AltRight: 'Alt',
    ControlLeft: 'Control',
    ControlRight: 'Control',
    MetaLeft: 'Meta',
    MetaRight: 'Meta',
    ShiftLeft: 'Shift',
    ShiftRight: 'Shift',
  };
  return map[code] || code;
}

export function digitFromCode(code: string): number | null {
  if (code.startsWith('Digit') && code.length === 6) {
    const n = Number(code.slice(5));
    return Number.isInteger(n) ? n : null;
  }
  if (code.startsWith('Numpad') && code.length === 7) {
    const n = Number(code.slice(6));
    return Number.isInteger(n) ? n : null;
  }
  return null;
}

export function isForbiddenKey(code: string, ctrlOrMeta: boolean): boolean {
  if (FORBIDDEN_CODES.has(code)) return true;
  if (ctrlOrMeta && !code.startsWith('Alt')) return true;
  return false;
}

export function getAltInfoAnswer(
  code: string,
  context: {
    instrument: InstrumentDefinition;
    rootMidi: number;
    leftHandedTabla: boolean;
    latchMode: boolean;
    tablaTempoBpm: number;
    tablaTala: TaalLoopId;
    lastAnswer: string | null;
  }
): string | null {
  const { instrument } = context;
  switch (code) {
    case 'KeyI':
      return `Instrument ${instrument.number}, ${instrument.name}`;
    case 'KeyS':
      return `Root Sa is ${spokenPitchClass(context.rootMidi)}`;
    case 'KeyO':
      if (instrument.category === InstrumentCategory.PERCUSSION) {
        return `Octave is not used in ${instrument.name}. Root Sa is ${spokenName(context.rootMidi)}`;
      }
      return `Octave ${octaveOf(context.rootMidi)}, Sa at ${spokenName(context.rootMidi)}`;
    case 'KeyT':
      if (instrument.category === InstrumentCategory.PERCUSSION) {
        const taal = TAAL_LOOPS.find((t) => t.id === context.tablaTala);
        const taalName = taal && taal.id !== 'off' ? taal.label : 'no taal loop';
        return `${instrument.name} tempo ${context.tablaTempoBpm} beats per minute, ${taalName}`;
      }
      return instrument.tempoAnswer;
    case 'KeyL': {
      const parts: string[] = [];
      if (instrument.leftHandedKeys) {
        parts.push(context.leftHandedTabla ? 'Left-handed layout.' : 'Right-handed layout.');
      }
      parts.push(context.latchMode ? 'Latch Mode on' : 'Latch Mode off');
      return parts.join(' ');
    }
    case 'KeyR':
      return context.lastAnswer || 'Nothing to repeat yet';
    case 'KeyH':
      return instrument.helpText;
    default:
      return null;
  }
}

export function describeKeyboardCheckKey(
  code: string,
  instrument: InstrumentDefinition,
  rootMidi: number,
  leftHandedTabla: boolean,
  altPressed: boolean,
  ctrlOrMeta: boolean
): string {
  const keyName = physicalKeyName(code);
  if (altPressed && ALT_INFO_CODES.has(code)) {
    return `Alt plus ${keyName}, spoken information in Play Mode`;
  }
  if (isForbiddenKey(code, ctrlOrMeta)) {
    return `${keyName}, a system key TactileBand does not use`;
  }
  switch (code) {
    case 'Space':
      return `Space, ${instrument.spaceLabel.toLowerCase()} in ${instrument.name}`;
    case 'Backspace':
      return 'Backspace, panic, press twice to exit Play Mode';
    case 'Enter':
    case 'NumpadEnter':
      return 'Enter, then a number 1 to 4 switches instrument';
    case 'ArrowUp':
      return 'Up arrow, octave up';
    case 'ArrowDown':
      return 'Down arrow, octave down';
    case 'ArrowLeft':
      return 'Left arrow, root Sa down one semitone';
    case 'ArrowRight':
      return 'Right arrow, root Sa up one semitone';
  }
  const digit = digitFromCode(code);
  if (digit !== null && digit >= 1 && digit <= 9) {
    return `${digit}, after Enter switches to instrument ${digit}`;
  }
  const playable = keyByCode(instrument, code, leftHandedTabla);
  if (!playable) {
    return `${keyName}, does nothing in ${instrument.name}`;
  }
  if (playable.chordDegree) {
    return `${keyName}, chord ${playable.chordDegree}, ${chordSpokenName(rootMidi, playable)} in ${instrument.name}`;
  }
  if (playable.semitoneOffset !== undefined) {
    const note = spokenName(rootMidi + playable.semitoneOffset);
    return `${keyName}, ${playable.spokenLabel}, ${note} in ${instrument.name}`;
  }
  return `${keyName}, ${playable.spokenLabel} in ${instrument.name}`;
}

export interface KeyGuideSection {
  heading: string;
  lines: string[];
}

export function buildKeyGuideSections(
  rootMidi: number,
  leftHandedTabla: boolean,
  latchMode: boolean
): KeyGuideSection[] {
  const sections: KeyGuideSection[] = [];

  sections.push({
    heading: 'Shared controls',
    lines: [
      `Enter, then 1 to 4, switches instrument: ${INSTRUMENTS.map((i) => `${i.number} ${i.name}`).join(', ')}.`,
      'Up and Down arrows change octave. Left and Right arrows move root Sa by one semitone.',
      'Hold Space for expression: sustain, bayan bend, or let ring, depending on instrument.',
      'Backspace once stops all sound. Backspace twice within 1 second exits Play Mode.',
      'Alt plus I, S, O, T, L, R or H speaks information. Alt never plays a note.',
      `Latch Mode is currently ${latchMode ? 'on' : 'off'}.`,
      `Root Sa is currently ${spokenName(rootMidi)}.`,
    ],
  });

  for (const instrument of INSTRUMENTS) {
    const lines: string[] = [];
    const maps = instrument.leftHandedKeys
      ? [
          { title: 'Right-handed layout', keys: instrument.keys, current: !leftHandedTabla },
          { title: 'Left-handed layout', keys: instrument.leftHandedKeys, current: leftHandedTabla },
        ]
      : [{ title: '', keys: instrument.keys, current: true }];

    for (const map of maps) {
      if (map.title) {
        lines.push(`${map.title}${map.current ? ' (your current layout)' : ''}:`);
      }
      for (const k of map.keys) {
        if (k.chordDegree) {
          lines.push(`${k.keyLabel}: chord ${k.chordDegree}, ${chordSpokenName(rootMidi, k)}`);
        } else if (k.semitoneOffset !== undefined) {
          lines.push(`${k.keyLabel}: ${k.spokenLabel}, ${spokenName(rootMidi + k.semitoneOffset)}`);
        } else {
          lines.push(`${k.keyLabel}: ${k.spokenLabel}`);
        }
      }
    }
    lines.push(`Space, hold: ${instrument.spaceLabel}.`);
    sections.push({ heading: `${instrument.number}. ${instrument.name} keys`, lines });
  }

  sections.push({
    heading: 'Keys TactileBand does not use',
    lines: [
      'Alt plus Tab, Alt plus Escape, Escape, Home, Power, Caps Lock, Meta and Control combinations belong to the system and your screen reader. TactileBand never uses them for playing.',
      'Volume buttons belong to the system and the TalkBack suspend shortcut.',
    ],
  });

  return sections;
}
