import { TopBar } from '../components/TopBar';
import { buildKeyGuideSections } from '../data/keyGuide';

interface KeyGuideScreenProps {
  rootMidi: number;
  leftHandedTabla: boolean;
  latchMode: boolean;
  onBack: () => void;
  onMenuClick: () => void;
}

export function KeyGuideScreen({
  rootMidi,
  leftHandedTabla,
  latchMode,
  onBack,
  onMenuClick,
}: KeyGuideScreenProps) {
  const sections = buildKeyGuideSections(rootMidi, leftHandedTabla, latchMode);

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar
        title="Key Guide (ASDF - JKL;)"
        titleSpokenLabel="Key Guide, A S D F, J K L semicolon"
        onBack={onBack}
        onMenuClick={onMenuClick}
      />

      <main className="mx-auto w-full max-w-2xl flex-1 px-4 py-5">
        <p className="text-sm leading-relaxed" style={{ color: 'var(--tb-on-surface-variant)' }}>
          Generated directly from your current instrument maps, root Sa, tabla handedness, and
          Latch Mode state.
        </p>

        {sections.map((section) => (
          <section key={section.heading} className="mt-6">
            <h2
              className="border-b pb-2 text-xl font-bold"
              style={{
                color: 'var(--tb-primary)',
                borderColor: 'var(--tb-outline-subtle)',
              }}
            >
              {section.heading}
            </h2>
            <ul className="mt-3 flex flex-col gap-2">
              {section.lines.map((line, idx) => (
                <li
                  key={idx}
                  className="text-base leading-relaxed"
                  style={{ color: 'var(--tb-on-surface)' }}
                >
                  {line}
                </li>
              ))}
            </ul>
          </section>
        ))}
      </main>
    </div>
  );
}
