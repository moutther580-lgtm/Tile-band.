import { ArrowLeft, Menu } from 'lucide-react';

interface TopBarProps {
  title: string;
  titleSpokenLabel?: string;
  onBack?: () => void;
  onMenuClick: () => void;
}

export function TopBar({ title, titleSpokenLabel, onBack, onMenuClick }: TopBarProps) {
  return (
    <header
      className="sticky top-0 z-30 flex items-center gap-2 border-b px-3 py-2"
      style={{
        backgroundColor: 'var(--tb-surface)',
        borderColor: 'var(--tb-outline-subtle)',
        minHeight: '56px',
      }}
    >
      {onBack ? (
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="inline-flex h-12 w-12 shrink-0 items-center justify-center rounded-xl transition-colors active:scale-95"
          style={{ color: 'var(--tb-on-surface)' }}
        >
          <ArrowLeft size={22} aria-hidden="true" />
        </button>
      ) : null}

      <h1
        aria-label={titleSpokenLabel || title}
        className="min-w-0 flex-1 truncate px-1 text-xl font-bold tracking-tight"
        style={{ color: 'var(--tb-on-surface)' }}
      >
        {title}
      </h1>

      <button
        type="button"
        onClick={onMenuClick}
        aria-label="Open menu"
        className="inline-flex h-12 w-12 shrink-0 items-center justify-center rounded-xl transition-colors active:scale-95"
        style={{ color: 'var(--tb-on-surface)' }}
      >
        <Menu size={24} aria-hidden="true" />
      </button>
    </header>
  );
}
