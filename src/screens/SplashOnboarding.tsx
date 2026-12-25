import { useState } from 'react';
import { Music2 } from 'lucide-react';

interface SplashScreenProps {
  onContinue: () => void;
}

export function SplashScreen({ onContinue }: SplashScreenProps) {
  return (
    <main
      className="flex min-h-[100dvh] flex-col items-center justify-center px-6 py-10 text-center"
      style={{ backgroundColor: 'var(--tb-background)', color: 'var(--tb-on-background)' }}
    >
      <div
        className="mb-6 flex h-24 w-24 items-center justify-center rounded-full border-2"
        style={{
          backgroundColor: 'var(--tb-primary-container)',
          borderColor: 'var(--tb-primary)',
          color: 'var(--tb-on-primary-container)',
        }}
        aria-hidden="true"
      >
        <Music2 size={44} />
      </div>
      <h1 className="text-4xl font-bold tracking-tight" style={{ textWrap: 'balance' }}>
        TactileBand
      </h1>
      <p
        className="mt-3 max-w-sm text-base leading-relaxed"
        style={{ color: 'var(--tb-on-surface-variant)' }}
      >
        Harmonium, Tabla, Piano, and Guitar — blind-first by touch or keyboard home row.
      </p>
      <button
        type="button"
        onClick={onContinue}
        className="mt-10 min-h-[56px] w-full max-w-xs rounded-2xl px-6 py-3.5 text-lg font-bold transition-transform active:scale-[0.98]"
        style={{
          backgroundColor: 'var(--tb-primary)',
          color: 'var(--tb-on-primary)',
        }}
      >
        Continue
      </button>
    </main>
  );
}

const ONBOARDING_PAGES = [
  {
    heading: 'Welcome to TactileBand',
    paragraphs: [
      'Play harmonium, tabla, piano, and guitar by touch or with a keyboard. No account is needed.',
      'Choose an instrument, adjust its setup, then press Start Playing.',
      '1 Harmonium. 2 Tabla. 3 Piano. 4 Guitar.',
    ],
  },
  {
    heading: 'Play by Touch or Keyboard',
    paragraphs: [
      'Tap the keys or pads on screen, or connect a keyboard and use the home row: A S D F and J K L semicolon.',
      'Your left hand plays A S D F. Your right hand plays J K L semicolon.',
      'Keyboard Connected means a keyboard is ready. Touch Mode means touch playing is ready.',
    ],
  },
  {
    heading: 'Stay in Control of Sound',
    paragraphs: [
      'Latch Mode keeps notes sounding after you release a key. Stop All Sound silences everything at once. Exit Play Mode returns you to setup.',
      'For the least delay, use wired headphones. Bluetooth headphones can add delay.',
      'TactileBand does not speak over your playing. Press Alt+R in Play Mode if you want the status read aloud. Press Backspace twice to exit Play Mode.',
    ],
  },
] as const;

interface OnboardingScreenProps {
  onComplete: () => void;
}

export function OnboardingScreen({ onComplete }: OnboardingScreenProps) {
  const [page, setPage] = useState(0);
  const current = ONBOARDING_PAGES[page];

  return (
    <main
      className="mx-auto flex min-h-[100dvh] w-full max-w-xl flex-col px-5 py-4"
      style={{ backgroundColor: 'var(--tb-background)', color: 'var(--tb-on-background)' }}
    >
      <div className="flex min-h-[48px] items-center justify-end">
        {page < 2 ? (
          <button
            type="button"
            onClick={onComplete}
            aria-label="Skip, go to Home"
            className="min-h-[48px] rounded-xl px-4 py-2 text-base font-semibold"
            style={{ color: 'var(--tb-primary)' }}
          >
            Skip
          </button>
        ) : null}
      </div>

      <section className="flex-1 py-4" aria-live="polite">
        <h1
          className="text-3xl font-bold leading-tight tracking-tight"
          aria-label={`Page ${page + 1} of 3, ${current.heading}`}
        >
          {current.heading}
        </h1>
        <div className="mt-6 flex flex-col gap-4">
          {current.paragraphs.map((text, idx) => (
            <p
              key={idx}
              className="text-base leading-relaxed"
              style={{ color: 'var(--tb-on-surface)' }}
            >
              {text}
            </p>
          ))}
        </div>
      </section>

      <div className="pb-4 pt-2">
        <p
          className="mb-4 text-center text-sm font-semibold tabular-nums"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          Page {page + 1} of 3
        </p>
        <div className="flex items-center gap-3">
          {page > 0 ? (
            <button
              type="button"
              onClick={() => setPage((p) => p - 1)}
              aria-label={`Previous, page ${page} of 3`}
              className="min-h-[56px] flex-1 rounded-2xl border px-5 py-3 text-base font-bold"
              style={{
                borderColor: 'var(--tb-outline)',
                color: 'var(--tb-on-surface)',
                backgroundColor: 'transparent',
              }}
            >
              Previous
            </button>
          ) : (
            <div className="flex-1" />
          )}

          {page < 2 ? (
            <button
              type="button"
              onClick={() => setPage((p) => p + 1)}
              aria-label={`Next, page ${page + 2} of 3`}
              className="min-h-[56px] flex-1 rounded-2xl px-5 py-3 text-base font-bold"
              style={{
                backgroundColor: 'var(--tb-primary)',
                color: 'var(--tb-on-primary)',
              }}
            >
              Next
            </button>
          ) : (
            <button
              type="button"
              onClick={onComplete}
              aria-label="Get Started, go to Home"
              className="min-h-[56px] flex-1 rounded-2xl px-5 py-3 text-base font-bold"
              style={{
                backgroundColor: 'var(--tb-primary)',
                color: 'var(--tb-on-primary)',
              }}
            >
              Get Started
            </button>
          )}
        </div>
      </div>
    </main>
  );
}
