import { useEffect } from 'react';
import {
  ChevronDown,
  ChevronUp,
  LogOut,
  Square,
  Volume2,
} from 'lucide-react';
import {
  InstrumentId,
  KeyboardStatus,
  PlayableKey,
  PlayState,
  TaalLoopId,
} from '../data/types';
import {
  chordDisplayName,
  getInstrument,
  INSTRUMENTS,
  keysFor,
  TAAL_LOOPS,
} from '../data/instruments';
import { displayName, octaveOf, spokenName } from '../data/noteNames';
import { keyRouter } from '../input/keyRouter';

interface PlayModeScreenProps {
  playState: PlayState;
  keyboardStatus: KeyboardStatus;
  keepScreenAwake: boolean;
  onExit: () => void;
}

export function PlayModeScreen({
  playState,
  keyboardStatus,
  keepScreenAwake,
  onExit,
}: PlayModeScreenProps) {
  const def = getInstrument(playState.instrumentId);
  const allKeys = keysFor(def, playState.leftHandedTabla);

  // Screen Wake Lock when enabled in Settings
  useEffect(() => {
    if (!keepScreenAwake) return;
    let wakeLock: { release: () => Promise<void> } | null = null;
    const nav = navigator as unknown as {
      wakeLock?: { request: (type: 'screen') => Promise<{ release: () => Promise<void> }> };
    };
    nav.wakeLock
      ?.request('screen')
      .then((lock) => {
        wakeLock = lock;
      })
      .catch(() => {});
    return () => {
      wakeLock?.release().catch(() => {});
    };
  }, [keepScreenAwake]);

  const isPressed = (code: string) => playState.pressedCodes.includes(code);
  const isLatched = (code: string) => playState.latchedCodes.includes(code);

  const statusParts = [
    keyboardStatus === KeyboardStatus.CONNECTED ? 'Keyboard Connected' : 'Touch Mode',
    playState.latchMode ? 'Latch On' : 'Latch Off',
    def.id === 'tabla'
      ? playState.leftHandedTabla
        ? 'Left-handed'
        : 'Right-handed'
      : `Sa ${displayName(playState.rootMidi)}`,
  ];

  const renderKeyButton = (k: PlayableKey, extraClass = '') => {
    const active = isPressed(k.code);
    const latched = isLatched(k.code);
    const isArmedChord =
      Boolean(k.chordDegree) && playState.armedChordDegree === k.chordDegree;

    const noteHint =
      k.semitoneOffset !== undefined
        ? displayName(playState.rootMidi + k.semitoneOffset)
        : k.chordDegree
        ? chordDisplayName(playState.rootMidi, k)
        : k.side === 'bayan'
        ? 'bayan'
        : k.side === 'dayan'
        ? 'dayan'
        : k.side === 'both'
        ? 'both'
        : undefined;

    const ariaLabel = k.chordDegree
      ? `Chord ${k.chordDegree}, ${chordDisplayName(playState.rootMidi, k)}, key ${k.keyLabel}${
          isArmedChord ? ', selected' : ''
        }`
      : k.semitoneOffset !== undefined
      ? `${k.spokenLabel}, ${spokenName(playState.rootMidi + k.semitoneOffset)}, key ${
          k.keyLabel === ';' ? 'semicolon' : k.keyLabel
        }${latched ? ', latched' : ''}`
      : `${k.spokenLabel}, key ${k.keyLabel === ';' ? 'semicolon' : k.keyLabel}`;

    const isDarkShort = Boolean(k.isShortKey);
    const bg = active
      ? 'var(--tb-primary)'
      : latched || isArmedChord
      ? 'var(--tb-secondary-container)'
      : isDarkShort
      ? 'var(--tb-key-short)'
      : 'var(--tb-key-white)';
    const fg = active
      ? 'var(--tb-on-primary)'
      : latched || isArmedChord
      ? 'var(--tb-on-secondary-container)'
      : isDarkShort
      ? 'var(--tb-key-short-text)'
      : 'var(--tb-on-surface)';
    const borderColor = active
      ? 'var(--tb-primary)'
      : latched || isArmedChord
      ? 'var(--tb-secondary)'
      : 'var(--tb-outline)';

    return (
      <button
        key={k.id}
        type="button"
        aria-label={ariaLabel}
        aria-pressed={active || latched || isArmedChord}
        onPointerDown={(e) => {
          e.preventDefault();
          e.currentTarget.setPointerCapture?.(e.pointerId);
          keyRouter.touchDown(k.code);
        }}
        onPointerUp={(e) => {
          e.preventDefault();
          keyRouter.touchUp(k.code);
        }}
        onPointerCancel={() => keyRouter.touchUp(k.code)}
        onContextMenu={(e) => e.preventDefault()}
        className={`tb-play-key flex flex-col items-center justify-between rounded-2xl border-2 px-2 py-2.5 text-center transition-transform active:scale-[0.97] ${extraClass}`}
        style={{ backgroundColor: bg, color: fg, borderColor }}
      >
        <span className="text-xs font-bold opacity-80">{k.keyLabel}</span>
        <span className="text-base font-bold leading-tight">{k.label}</span>
        <span className="text-[11px] font-medium opacity-75">
          {isArmedChord ? 'Armed' : latched ? 'Latched' : noteHint || '\u00A0'}
        </span>
      </button>
    );
  };

  return (
    <div
      className="flex min-h-[100dvh] flex-col"
      style={{ backgroundColor: 'var(--tb-background)', color: 'var(--tb-on-background)' }}
    >
      {/* Compact Play Mode top bar: Exit + Instrument Title + Stop All Sound */}
      <header
        className="flex items-center justify-between gap-2 border-b px-3 py-2"
        style={{
          backgroundColor: 'var(--tb-surface)',
          borderColor: 'var(--tb-outline-subtle)',
          minHeight: '58px',
        }}
      >
        <button
          type="button"
          onClick={onExit}
          aria-label="Exit Play Mode"
          className="inline-flex min-h-[48px] shrink-0 items-center gap-1.5 rounded-xl border px-3 py-2 text-sm font-bold whitespace-nowrap"
          style={{ borderColor: 'var(--tb-outline)', color: 'var(--tb-on-surface)' }}
        >
          <LogOut size={18} aria-hidden="true" />
          Exit
        </button>

        <div className="min-w-0 flex-1 text-center">
          <h1 className="truncate text-lg font-bold">
            {def.number} {def.name}
          </h1>
          <p
            className="truncate text-xs font-medium"
            style={{ color: 'var(--tb-on-surface-variant)' }}
          >
            {statusParts.join(' · ')}
          </p>
        </div>

        <button
          type="button"
          onClick={() => keyRouter.stopAllSound(true)}
          aria-label="Stop All Sound. Press Backspace twice within 1 second to exit Play Mode."
          className="inline-flex min-h-[48px] shrink-0 items-center gap-1.5 rounded-xl px-3 py-2 text-sm font-bold whitespace-nowrap"
          style={{ backgroundColor: 'var(--tb-error)', color: 'var(--tb-on-error)' }}
        >
          <Square size={16} aria-hidden="true" />
          Stop
        </button>
      </header>

      {/* Transient non-speech visual cues when Enter switch or Backspace panic window is active */}
      {playState.switchArmed ? (
        <div
          className="border-b px-4 py-2 text-center text-sm font-bold"
          style={{
            backgroundColor: 'var(--tb-primary-container)',
            color: 'var(--tb-on-primary-container)',
            borderColor: 'var(--tb-primary)',
          }}
        >
          Press 1 Harmonium · 2 Tabla · 3 Piano · 4 Guitar
        </div>
      ) : playState.panicArmed ? (
        <div
          className="border-b px-4 py-2 text-center text-sm font-bold"
          style={{
            backgroundColor: 'var(--tb-surface-variant)',
            color: 'var(--tb-error)',
            borderColor: 'var(--tb-outline)',
          }}
        >
          All sound stopped. Press Backspace again within 1s to exit.
        </div>
      ) : null}

      {/* Main playing surface */}
      <main className="mx-auto flex w-full max-w-4xl flex-1 flex-col justify-between gap-4 px-3 py-4">
        {/* Compact quick instrument switcher + range/expression strip */}
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-1.5 overflow-x-auto" aria-label="Quick instrument switch">
            {INSTRUMENTS.map((inst) => {
              const active = inst.id === def.id;
              return (
                <button
                  key={inst.id}
                  type="button"
                  aria-pressed={active}
                  onClick={() => keyRouter.switchInstrumentById(inst.id)}
                  className="min-h-[42px] shrink-0 rounded-xl border px-3 py-1.5 text-sm font-semibold whitespace-nowrap"
                  style={{
                    backgroundColor: active ? 'var(--tb-primary)' : 'transparent',
                    color: active ? 'var(--tb-on-primary)' : 'var(--tb-on-surface)',
                    borderColor: active ? 'var(--tb-primary)' : 'var(--tb-outline-subtle)',
                  }}
                >
                  {inst.number} {inst.name}
                </button>
              );
            })}
          </div>

          {def.id !== 'tabla' ? (
            <div className="flex items-center gap-2">
              <button
                type="button"
                aria-label="Octave down"
                onClick={() => keyRouter.changeRoot(-12)}
                className="inline-flex h-11 w-11 items-center justify-center rounded-xl border"
                style={{ borderColor: 'var(--tb-outline)', color: 'var(--tb-on-surface)' }}
              >
                <ChevronDown size={20} aria-hidden="true" />
              </button>
              <span
                className="min-w-[68px] text-center text-sm font-bold tabular-nums"
                style={{ color: 'var(--tb-on-surface)' }}
              >
                Oct {octaveOf(playState.rootMidi)} · {displayName(playState.rootMidi)}
              </span>
              <button
                type="button"
                aria-label="Octave up"
                onClick={() => keyRouter.changeRoot(12)}
                className="inline-flex h-11 w-11 items-center justify-center rounded-xl border"
                style={{ borderColor: 'var(--tb-outline)', color: 'var(--tb-on-surface)' }}
              >
                <ChevronUp size={20} aria-hidden="true" />
              </button>
            </div>
          ) : null}
        </div>

        {/* Instrument-specific playing layout */}
        {def.id === 'harmonium' || def.id === 'piano' ? (
          <div className="flex flex-1 flex-col justify-center gap-3">
            {/* Top altered notes row: W E T U I */}
            <div>
              <p className="mb-1.5 text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                {def.id === 'harmonium' ? 'Altered swaras (W E T U I)' : 'Black keys (W E T U I)'}
              </p>
              <div className="grid grid-cols-5 gap-2">
                {allKeys
                  .filter((k) => k.row === 'top')
                  .map((k) => renderKeyButton(k, 'min-h-[78px]'))}
              </div>
            </div>

            {/* Home row: A S D F | J K L ; */}
            <div>
              <p className="mb-1.5 text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                Home row (A S D F — J K L ;)
              </p>
              <div className="grid grid-cols-4 gap-2 sm:grid-cols-8">
                {allKeys
                  .filter((k) => k.row === 'home')
                  .map((k) => renderKeyButton(k, 'min-h-[108px] sm:min-h-[132px]'))}
              </div>
            </div>

            {/* Lower octave row: Z X C V | M , . / */}
            <div>
              <p className="mb-1.5 text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                Lower octave (Z X C V — M , . /)
              </p>
              <div className="grid grid-cols-4 gap-2 sm:grid-cols-8">
                {allKeys
                  .filter((k) => k.row === 'bottom')
                  .map((k) => renderKeyButton(k, 'min-h-[74px]'))}
              </div>
            </div>
          </div>
        ) : null}

        {def.id === 'tabla' ? (
          <div className="flex flex-1 flex-col justify-center gap-3">
            <p className="text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
              {playState.leftHandedTabla
                ? 'Left-handed mirrored layout — Dayan left, Bayan right'
                : 'Bayan (left hand: D, F) · Both hands (G, H) · Dayan (right hand: J, K, L, U, I, O)'}
            </p>
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-5">
              {allKeys.map((k) => renderKeyButton(k, 'min-h-[96px]'))}
            </div>
          </div>
        ) : null}

        {def.id === 'guitar' ? (
          <div className="flex flex-1 flex-col justify-center gap-4">
            <div>
              <p className="mb-1.5 text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                Step 1 — Arm a chord silently (top row Q W E R, home row A S D F)
              </p>
              <div className="grid grid-cols-4 gap-2">
                {allKeys
                  .filter((k) => k.row === 'top')
                  .map((k) => renderKeyButton(k, 'min-h-[76px]'))}
              </div>
              <div className="mt-2 grid grid-cols-4 gap-2">
                {allKeys
                  .filter((k) => k.row === 'home')
                  .map((k) => renderKeyButton(k, 'min-h-[82px]'))}
              </div>
            </div>

            <div>
              <p className="mb-1.5 text-xs font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                Step 2 — Strum the armed chord (J K L ;)
              </p>
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-4">
                {allKeys
                  .filter((k) => k.row === 'strum')
                  .map((k) => renderKeyButton(k, 'min-h-[96px]'))}
              </div>
            </div>
          </div>
        ) : null}

        {/* Bottom tactile controls: Expression (Space) + Latch + Accompaniment */}
        <div
          className="flex flex-col gap-2.5 rounded-2xl border p-3"
          style={{
            backgroundColor: 'var(--tb-surface)',
            borderColor: 'var(--tb-outline-subtle)',
          }}
        >
          <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
            <button
              type="button"
              aria-pressed={playState.expressionHeld}
              onPointerDown={(e) => {
                e.preventDefault();
                e.currentTarget.setPointerCapture?.(e.pointerId);
                keyRouter.setExpressionHeld(true);
              }}
              onPointerUp={(e) => {
                e.preventDefault();
                keyRouter.setExpressionHeld(false);
              }}
              onPointerCancel={() => keyRouter.setExpressionHeld(false)}
              className="tb-play-key col-span-2 min-h-[54px] rounded-xl border-2 px-4 py-2 text-base font-bold sm:col-span-1"
              style={{
                backgroundColor: playState.expressionHeld
                  ? 'var(--tb-secondary)'
                  : 'var(--tb-surface-variant)',
                color: playState.expressionHeld
                  ? 'var(--tb-on-secondary)'
                  : 'var(--tb-on-surface)',
                borderColor: playState.expressionHeld
                  ? 'var(--tb-secondary)'
                  : 'var(--tb-outline)',
              }}
            >
              Space: {def.spaceLabel}
            </button>

            {def.latchable ? (
              <button
                type="button"
                aria-pressed={playState.latchMode}
                onClick={() => keyRouter.setLatchMode(!playState.latchMode)}
                className="min-h-[54px] rounded-xl border px-3 py-2 text-sm font-bold"
                style={{
                  backgroundColor: playState.latchMode
                    ? 'var(--tb-primary-container)'
                    : 'transparent',
                  color: playState.latchMode
                    ? 'var(--tb-on-primary-container)'
                    : 'var(--tb-on-surface)',
                  borderColor: playState.latchMode
                    ? 'var(--tb-primary)'
                    : 'var(--tb-outline)',
                }}
              >
                Latch {playState.latchMode ? 'On' : 'Off'}
              </button>
            ) : (
              <button
                type="button"
                aria-pressed={playState.metronomeActive}
                onClick={() => keyRouter.toggleMetronome()}
                className="min-h-[54px] rounded-xl border px-3 py-2 text-sm font-bold"
                style={{
                  backgroundColor: playState.metronomeActive
                    ? 'var(--tb-primary-container)'
                    : 'transparent',
                  color: playState.metronomeActive
                    ? 'var(--tb-on-primary-container)'
                    : 'var(--tb-on-surface)',
                  borderColor: playState.metronomeActive
                    ? 'var(--tb-primary)'
                    : 'var(--tb-outline)',
                }}
              >
                Metronome {playState.metronomeActive ? `${playState.metronomeBpm}` : 'Off'}
              </button>
            )}

            {def.id === 'harmonium' ? (
              <button
                type="button"
                aria-pressed={playState.droneActive}
                onClick={() => keyRouter.toggleDrone()}
                className="inline-flex min-h-[54px] items-center justify-center gap-1.5 rounded-xl border px-3 py-2 text-sm font-bold"
                style={{
                  backgroundColor: playState.droneActive
                    ? 'var(--tb-primary-container)'
                    : 'transparent',
                  color: playState.droneActive
                    ? 'var(--tb-on-primary-container)'
                    : 'var(--tb-on-surface)',
                  borderColor: playState.droneActive
                    ? 'var(--tb-primary)'
                    : 'var(--tb-outline)',
                }}
              >
                <Volume2 size={16} aria-hidden="true" />
                Drone {playState.droneActive ? 'On' : 'Off'}
              </button>
            ) : def.id === 'tabla' ? (
              <select
                aria-label="Taal loop accompaniment"
                value={playState.taalLoop}
                onChange={(e) => keyRouter.setTaalLoop(e.target.value as TaalLoopId)}
                className="min-h-[54px] rounded-xl border px-3 py-2 text-sm font-bold"
                style={{
                  backgroundColor: 'var(--tb-surface)',
                  color: 'var(--tb-on-surface)',
                  borderColor: 'var(--tb-outline)',
                }}
              >
                {TAAL_LOOPS.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.id === 'off' ? 'Taal: Off' : t.label}
                  </option>
                ))}
              </select>
            ) : (
              <button
                type="button"
                aria-pressed={playState.metronomeActive}
                onClick={() => keyRouter.toggleMetronome()}
                className="min-h-[54px] rounded-xl border px-3 py-2 text-sm font-bold"
                style={{
                  backgroundColor: playState.metronomeActive
                    ? 'var(--tb-primary-container)'
                    : 'transparent',
                  color: playState.metronomeActive
                    ? 'var(--tb-on-primary-container)'
                    : 'var(--tb-on-surface)',
                  borderColor: playState.metronomeActive
                    ? 'var(--tb-primary)'
                    : 'var(--tb-outline)',
                }}
              >
                Metronome {playState.metronomeActive ? `${playState.metronomeBpm}` : 'Off'}
              </button>
            )}
          </div>

          <p className="text-xs" style={{ color: 'var(--tb-on-surface-variant)' }}>
            Alt+I/S/O/T/L/R/H speaks info on demand · Backspace stops all · Backspace twice exits
          </p>
        </div>
      </main>
    </div>
  );
}
