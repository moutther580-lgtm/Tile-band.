import { OctaveRange } from './types';

const FILE_NAMES = ['C', 'Cs', 'D', 'Ds', 'E', 'F', 'Fs', 'G', 'Gs', 'A', 'As', 'B'] as const;
const DISPLAY_NAMES = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'] as const;
const SPOKEN_NAMES = [
  'C',
  'C sharp',
  'D',
  'D sharp',
  'E',
  'F',
  'F sharp',
  'G',
  'G sharp',
  'A',
  'A sharp',
  'B',
] as const;

export const BASE_NOTES = DISPLAY_NAMES;

export const MIN_ROOT_MIDI = 48; // C3
export const MAX_ROOT_MIDI = 72; // C5
export const DEFAULT_ROOT_MIDI = 60; // C4 (Middle C)

function floorMod(n: number, m: number): number {
  return ((n % m) + m) % m;
}

export function octaveOf(midi: number): number {
  return Math.floor(midi / 12) - 1;
}

export function fileNamePart(midi: number): string {
  return `${FILE_NAMES[floorMod(midi, 12)]}${octaveOf(midi)}`;
}

export function displayName(midi: number): string {
  return `${DISPLAY_NAMES[floorMod(midi, 12)]}${octaveOf(midi)}`;
}

export function spokenName(midi: number): string {
  return `${SPOKEN_NAMES[floorMod(midi, 12)]}${octaveOf(midi)}`;
}

export function pitchClassName(midi: number): string {
  return DISPLAY_NAMES[floorMod(midi, 12)];
}

export function spokenPitchClass(midi: number): string {
  return SPOKEN_NAMES[floorMod(midi, 12)];
}

export function clampRoot(midi: number): number {
  return Math.max(MIN_ROOT_MIDI, Math.min(MAX_ROOT_MIDI, midi));
}

export function rateForSemitones(semitones: number): number {
  return Math.pow(2, semitones / 12);
}

export function rootMidiFromSetup(baseNoteSa: string, octave: OctaveRange, capo = 0): number {
  const index = DISPLAY_NAMES.indexOf(baseNoteSa as (typeof DISPLAY_NAMES)[number]);
  const pitchClass = index >= 0 ? index : 0;
  const baseOctave =
    octave === OctaveRange.LOWER ? 3 : octave === OctaveRange.HIGHER ? 5 : 4;
  return clampRoot((baseOctave + 1) * 12 + pitchClass + capo);
}

export function setupFromRootMidi(rootMidi: number): { baseNoteSa: string; octave: OctaveRange } {
  const clamped = clampRoot(rootMidi);
  const oct = octaveOf(clamped);
  const baseNoteSa = pitchClassName(clamped);
  const octave =
    oct <= 3 ? OctaveRange.LOWER : oct >= 5 ? OctaveRange.HIGHER : OctaveRange.MIDDLE;
  return { baseNoteSa, octave };
}
