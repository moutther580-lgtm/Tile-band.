import { useState } from 'react';
import { Music2, X } from 'lucide-react';
import { TopBar } from '../components/TopBar';
import { SectionHeading, SubtleDivider } from '../components/AccessibleControls';
import { CREDITS_LIST, OPEN_SOURCE_LICENCES_TEXT } from '../data/instruments';

interface AboutCreditsScreenProps {
  onBack: () => void;
  onMenuClick: () => void;
}

export function AboutCreditsScreen({ onBack, onMenuClick }: AboutCreditsScreenProps) {
  const [showLicences, setShowLicences] = useState(false);

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar
        title="About & Credits"
        titleSpokenLabel="About and Credits"
        onBack={onBack}
        onMenuClick={onMenuClick}
      />

      <main className="mx-auto w-full max-w-xl flex-1 px-4 pb-10 pt-4">
        <div className="flex items-center gap-4 py-3">
          <div
            className="flex h-16 w-16 shrink-0 items-center justify-center rounded-full border-2"
            style={{
              backgroundColor: 'var(--tb-primary-container)',
              borderColor: 'var(--tb-primary)',
              color: 'var(--tb-on-primary-container)',
            }}
            aria-hidden="true"
          >
            <Music2 size={30} />
          </div>
          <div>
            <h2 className="text-2xl font-bold">TactileBand</h2>
            <p className="text-sm" style={{ color: 'var(--tb-on-surface-variant)' }}>
              Version 1.0 · Accessible Interactive Build
            </p>
          </div>
        </div>

        <SectionHeading>About TactileBand</SectionHeading>
        <p className="text-base leading-relaxed" style={{ color: 'var(--tb-on-surface)' }}>
          TactileBand lets you play harmonium, tabla, piano, and guitar by touch or with a keyboard
          home row, A S D F and J K L semicolon. It is designed to be fully usable with TalkBack,
          Jieshuo, and web screen readers, with large text and high contrast.
        </p>

        <SectionHeading>Accessibility</SectionHeading>
        <p className="text-base leading-relaxed" style={{ color: 'var(--tb-on-surface)' }}>
          Every screen works without sight. Play Mode never speaks over your playing. Press Alt+R to
          hear the status, Backspace to stop all sound, and Backspace twice to exit Play Mode. Wired
          headphones give the least delay.
        </p>

        <SectionHeading>Sound Credits</SectionHeading>
        <div className="flex flex-col">
          {CREDITS_LIST.map((credit, idx) => (
            <div key={credit.role}>
              <div className="py-2.5">
                <p className="text-sm font-medium" style={{ color: 'var(--tb-on-surface-variant)' }}>
                  {credit.role}
                </p>
                <p className="mt-0.5 text-base font-semibold" style={{ color: 'var(--tb-on-surface)' }}>
                  {credit.name}
                </p>
              </div>
              {idx < CREDITS_LIST.length - 1 ? <SubtleDivider /> : null}
            </div>
          ))}
        </div>

        <SectionHeading>Sounds and Licences</SectionHeading>
        <p className="text-base leading-relaxed" style={{ color: 'var(--tb-on-surface)' }}>
          All 128 instrument recordings, tanpura drone, taal loops, and metronome clicks come
          directly from the TactileBand project archive.
        </p>
        <button
          type="button"
          onClick={() => setShowLicences(true)}
          className="mt-3 min-h-[52px] w-full rounded-xl border px-4 py-2.5 text-base font-semibold"
          style={{
            borderColor: 'var(--tb-outline)',
            color: 'var(--tb-on-surface)',
          }}
        >
          Open-Source Licences
        </button>

        <SectionHeading>Privacy</SectionHeading>
        <p className="text-base leading-relaxed" style={{ color: 'var(--tb-on-surface)' }}>
          TactileBand needs no account, has no ads, and collects no personal data. Your settings and
          instrument setups stay locally on this device.
        </p>
      </main>

      {showLicences ? (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="Open-Source Licences"
        >
          <div
            className="fixed inset-0 bg-black/55"
            onClick={() => setShowLicences(false)}
            aria-hidden="true"
          />
          <div
            className="relative z-10 flex max-h-[82vh] w-full max-w-lg flex-col rounded-2xl border p-5"
            style={{
              backgroundColor: 'var(--tb-surface)',
              borderColor: 'var(--tb-outline)',
              color: 'var(--tb-on-surface)',
            }}
          >
            <div className="mb-3 flex items-center justify-between border-b pb-3" style={{ borderColor: 'var(--tb-outline-subtle)' }}>
              <h2 className="text-xl font-bold">Open-Source Licences</h2>
              <button
                type="button"
                aria-label="Close licences"
                onClick={() => setShowLicences(false)}
                className="inline-flex h-11 w-11 items-center justify-center rounded-xl"
                style={{ color: 'var(--tb-on-surface)' }}
              >
                <X size={22} aria-hidden="true" />
              </button>
            </div>
            <div
              className="overflow-y-auto whitespace-pre-wrap text-sm leading-relaxed"
              style={{ color: 'var(--tb-on-surface-variant)' }}
            >
              {OPEN_SOURCE_LICENCES_TEXT}
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}
