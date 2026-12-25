import { ChevronRight } from 'lucide-react';
import { TopBar } from '../components/TopBar';
import { INSTRUMENTS } from '../data/instruments';
import { InstrumentId, KeyboardStatus } from '../data/types';
import { BankLoadStatus } from '../audio/webAudioEngine';

interface HomeScreenProps {
  keyboardStatus: KeyboardStatus;
  bankStatuses: Record<string, BankLoadStatus | undefined>;
  onMenuClick: () => void;
  onSelectInstrument: (id: InstrumentId) => void;
}

export function HomeScreen({
  keyboardStatus,
  bankStatuses,
  onMenuClick,
  onSelectInstrument,
}: HomeScreenProps) {
  const statusLabel =
    keyboardStatus === KeyboardStatus.CONNECTED ? 'Keyboard Connected' : 'Touch Mode';
  const statusSpoken =
    keyboardStatus === KeyboardStatus.CONNECTED
      ? 'Keyboard Connected'
      : 'Touch Mode, external keyboard not connected, touch playing is available';

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar title="TactileBand" onMenuClick={onMenuClick} />

      <div
        role="status"
        aria-live="polite"
        aria-label={statusSpoken}
        className="border-b px-4 py-2.5 text-sm font-semibold"
        style={{
          backgroundColor: 'var(--tb-surface-variant)',
          borderColor: 'var(--tb-outline-subtle)',
          color: 'var(--tb-on-surface-variant)',
        }}
      >
        {statusLabel}
      </div>

      <main className="mx-auto w-full max-w-xl flex-1 px-4 py-6">
        <h2
          className="mb-5 text-2xl font-bold tracking-tight"
          style={{ color: 'var(--tb-on-background)' }}
        >
          Select Instrument to Play
        </h2>

        <div className="flex flex-col gap-3">
          {INSTRUMENTS.map((instrument) => {
            const bank = bankStatuses[instrument.folder];
            let secondary: string | null = null;
            if (bank?.loading) {
              secondary = `Loading sounds (${bank.loaded}/${bank.total})`;
            } else if (bank && bank.failed > 0 && bank.loaded === 0) {
              secondary = 'Sound unavailable, tap for options';
            } else if (bank && bank.loaded > 0) {
              secondary = `${bank.loaded} samples ready`;
            }

            return (
              <button
                key={instrument.id}
                type="button"
                onClick={() => onSelectInstrument(instrument.id)}
                aria-label={`${instrument.number}, ${instrument.name}, opens ${instrument.name} setup${
                  secondary ? `, ${secondary}` : ''
                }`}
                className="flex min-h-[76px] w-full items-center gap-4 rounded-2xl border px-4 py-3 text-left transition-colors active:scale-[0.99]"
                style={{
                  backgroundColor: 'var(--tb-surface)',
                  borderColor: 'var(--tb-outline)',
                  color: 'var(--tb-on-surface)',
                }}
              >
                <span
                  className="text-3xl font-bold tabular-nums"
                  style={{ color: 'var(--tb-primary)', minWidth: '1.75rem' }}
                  aria-hidden="true"
                >
                  {instrument.number}
                </span>
                <span className="min-w-0 flex-1">
                  <span className="block text-xl font-semibold">
                    {instrument.number} {instrument.name}
                  </span>
                  <span
                    className="block truncate text-sm"
                    style={{ color: 'var(--tb-on-surface-variant)' }}
                  >
                    {secondary || instrument.description}
                  </span>
                </span>
                <ChevronRight size={22} style={{ color: 'var(--tb-on-surface-variant)' }} aria-hidden="true" />
              </button>
            );
          })}
        </div>

        <p
          className="mt-6 text-sm leading-relaxed"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          Tip: In Play Mode, press Enter then 1 to 4 to switch instrument.
        </p>
      </main>
    </div>
  );
}
