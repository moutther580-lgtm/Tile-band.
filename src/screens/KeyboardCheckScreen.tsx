import { useEffect, useRef, useState } from 'react';
import { TopBar } from '../components/TopBar';
import { OptionGroup } from '../components/AccessibleControls';
import {
  HOME_ROW_CODES,
  HOME_ROW_LABELS,
  InstrumentId,
  KeyboardStatus,
} from '../data/types';
import {
  getInstrument,
  INSTRUMENTS,
  keyByCode,
  resolveBolSample,
  resolveGuitarChordStrings,
  resolveMelodicSample,
  defaultChord,
} from '../data/instruments';
import { describeKeyboardCheckKey } from '../data/keyGuide';
import { speechController } from '../tts/speechController';
import { vibrate, webAudio } from '../audio/webAudioEngine';

interface KeyboardCheckScreenProps {
  keyboardStatus: KeyboardStatus;
  activeInstrumentId: InstrumentId;
  rootMidi: number;
  leftHandedTabla: boolean;
  announcePressedKeys: boolean;
  vibrationEnabled: boolean;
  onBack: () => void;
  onMenuClick: () => void;
  onSelectInstrument: (id: InstrumentId) => void;
}

export function KeyboardCheckScreen({
  keyboardStatus,
  activeInstrumentId,
  rootMidi,
  leftHandedTabla,
  announcePressedKeys,
  vibrationEnabled,
  onBack,
  onMenuClick,
  onSelectInstrument,
}: KeyboardCheckScreenProps) {
  const [testedCodes, setTestedCodes] = useState<Set<string>>(() => new Set());
  const [pressedCodes, setPressedCodes] = useState<Set<string>>(() => new Set());
  const [lastDescription, setLastDescription] = useState<string>(
    'Press any key on your keyboard, or tap a home-row key below to test.'
  );
  const [previewSound, setPreviewSound] = useState<boolean>(true);

  const def = getInstrument(activeInstrumentId);

  useEffect(() => {
    void webAudio.loadInstrument(def.folder, def.sampleFiles);
  }, [def.folder, def.sampleFiles]);

  const handleTestKey = (
    code: string,
    altKey = false,
    ctrlOrMeta = false,
    playAudio = true
  ) => {
    const description = describeKeyboardCheckKey(
      code,
      def,
      rootMidi,
      leftHandedTabla,
      altKey,
      ctrlOrMeta
    );
    setLastDescription(description);
    if ((HOME_ROW_CODES as readonly string[]).includes(code)) {
      setTestedCodes((prev) => {
        const next = new Set(prev);
        next.add(code);
        return next;
      });
    }
    if (announcePressedKeys) {
      speechController.speakKeyboardCheck(description);
    }
    vibrate(vibrationEnabled, 12);

    if (playAudio && previewSound && !altKey && !ctrlOrMeta) {
      const playable = keyByCode(def, code, leftHandedTabla);
      if (playable) {
        if (playable.semitoneOffset !== undefined) {
          const sample = resolveMelodicSample(def, rootMidi, playable.semitoneOffset);
          webAudio.playSample(sample, 0.35, 1, 420);
        } else if (playable.sampleFile) {
          const sample = resolveBolSample(def, playable, false);
          webAudio.playSample(sample, 0.45, 1);
        } else if (playable.chordDegree) {
          const strings = resolveGuitarChordStrings(def, rootMidi, playable);
          webAudio.strum(strings, 'down', 0.28, 1);
        } else if (playable.strum) {
          const chord = defaultChord(def);
          if (chord) {
            const strings = resolveGuitarChordStrings(def, rootMidi, chord);
            webAudio.strum(strings, playable.strum, 0.28, 1);
          }
        }
      }
    }
  };

  const handleTestKeyRef = useRef(handleTestKey);
  handleTestKeyRef.current = handleTestKey;

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.repeat) return;
      if (e.code === 'Tab' || e.code === 'Escape') return;
      e.preventDefault();
      setPressedCodes((prev) => {
        const next = new Set(prev);
        next.add(e.code);
        return next;
      });
      handleTestKeyRef.current(e.code, e.altKey, e.ctrlKey || e.metaKey, true);
    };
    const onKeyUp = (e: KeyboardEvent) => {
      setPressedCodes((prev) => {
        const next = new Set(prev);
        next.delete(e.code);
        return next;
      });
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
      speechController.stop();
    };
  }, []);

  const statusLabel =
    keyboardStatus === KeyboardStatus.CONNECTED ? 'Keyboard Connected' : 'Touch Mode';

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar title="Keyboard Check" onBack={onBack} onMenuClick={onMenuClick} />

      <div
        className="flex items-center justify-between border-b px-4 py-2.5 text-sm font-semibold"
        style={{
          backgroundColor: 'var(--tb-surface-variant)',
          borderColor: 'var(--tb-outline-subtle)',
          color: 'var(--tb-on-surface-variant)',
        }}
      >
        <span>{statusLabel}</span>
        <span className="tabular-nums">{testedCodes.size} of 8 home-row keys tested</span>
      </div>

      <main className="mx-auto w-full max-w-xl flex-1 px-4 py-5">
        <OptionGroup
          label="Check keys for instrument"
          options={INSTRUMENTS.map((i) => ({ value: i.id, label: i.name }))}
          selected={activeInstrumentId}
          onSelect={onSelectInstrument}
          columns={4}
        />

        <div
          role="status"
          aria-live="polite"
          className="mt-4 rounded-2xl border p-4"
          style={{
            backgroundColor: 'var(--tb-surface)',
            borderColor: 'var(--tb-outline)',
            color: 'var(--tb-on-surface)',
          }}
        >
          <p className="text-xs font-semibold" style={{ color: 'var(--tb-on-surface-variant)' }}>
            Last key pressed
          </p>
          <p className="mt-1.5 text-lg font-bold leading-snug">{lastDescription}</p>
        </div>

        <h2 className="mb-2 mt-6 text-lg font-bold" style={{ color: 'var(--tb-primary)' }}>
          Home-row keys (A S D F — J K L ;)
        </h2>
        <div className="grid grid-cols-4 gap-2.5 sm:grid-cols-8">
          {HOME_ROW_CODES.map((code) => {
            const label = HOME_ROW_LABELS[code];
            const isTested = testedCodes.has(code);
            const isHeld = pressedCodes.has(code);
            return (
              <button
                key={code}
                type="button"
                aria-label={`${label === ';' ? 'semicolon' : label}, ${
                  isTested ? 'tested working' : 'not yet tested'
                }`}
                onClick={() => handleTestKey(code, false, false, true)}
                className="flex min-h-[72px] flex-col items-center justify-center rounded-xl border-2 text-center transition-colors"
                style={{
                  backgroundColor: isHeld
                    ? 'var(--tb-primary)'
                    : isTested
                    ? 'var(--tb-secondary-container)'
                    : 'var(--tb-surface)',
                  color: isHeld
                    ? 'var(--tb-on-primary)'
                    : isTested
                    ? 'var(--tb-on-secondary-container)'
                    : 'var(--tb-on-surface)',
                  borderColor: isHeld
                    ? 'var(--tb-primary)'
                    : isTested
                    ? 'var(--tb-secondary)'
                    : 'var(--tb-outline)',
                }}
              >
                <span className="text-xl font-bold">{label}</span>
                <span className="mt-0.5 text-[11px] font-semibold">
                  {isHeld ? 'Held' : isTested ? 'OK' : 'Test'}
                </span>
              </button>
            );
          })}
        </div>

        <div className="mt-6 flex flex-wrap gap-3">
          <button
            type="button"
            aria-pressed={previewSound}
            onClick={() => setPreviewSound((p) => !p)}
            className="min-h-[48px] rounded-xl border px-4 py-2 text-sm font-semibold"
            style={{
              backgroundColor: previewSound ? 'var(--tb-primary-container)' : 'transparent',
              color: previewSound ? 'var(--tb-on-primary-container)' : 'var(--tb-on-surface)',
              borderColor: previewSound ? 'var(--tb-primary)' : 'var(--tb-outline)',
            }}
          >
            Preview Sound: {previewSound ? 'On' : 'Off'}
          </button>

          <button
            type="button"
            onClick={() => {
              setTestedCodes(new Set());
              setLastDescription('Checklist reset. Press any key to test again.');
            }}
            className="min-h-[48px] rounded-xl border px-4 py-2 text-sm font-semibold"
            style={{
              borderColor: 'var(--tb-outline)',
              color: 'var(--tb-on-surface)',
            }}
          >
            Reset Tested Keys
          </button>
        </div>

        <p
          className="mt-5 text-sm leading-relaxed"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          Tab, Escape, Control, and Meta keys pass straight through to your system and screen
          reader.
        </p>
      </main>
    </div>
  );
}
