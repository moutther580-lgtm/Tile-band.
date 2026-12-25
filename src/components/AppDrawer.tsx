import { X } from 'lucide-react';
import { DRAWER_ITEMS, DrawerDestination } from '../data/types';

interface AppDrawerProps {
  open: boolean;
  active: DrawerDestination;
  onClose: () => void;
  onSelect: (destination: DrawerDestination) => void;
}

export function AppDrawer({ open, active, onClose, onSelect }: AppDrawerProps) {
  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-end"
      role="dialog"
      aria-modal="true"
      aria-label="Navigation menu"
    >
      <div
        className="fixed inset-0 bg-black/45"
        onClick={onClose}
        aria-hidden="true"
      />
      <nav
        className="relative z-10 flex h-full w-full max-w-xs flex-col border-l p-4"
        style={{
          backgroundColor: 'var(--tb-surface)',
          color: 'var(--tb-on-surface)',
          borderColor: 'var(--tb-outline-subtle)',
        }}
      >
        <div className="mb-4 flex items-center justify-between border-b pb-3" style={{ borderColor: 'var(--tb-outline-subtle)' }}>
          <span className="text-lg font-bold">TactileBand</span>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close menu"
            className="inline-flex h-12 w-12 items-center justify-center rounded-xl"
            style={{ color: 'var(--tb-on-surface)' }}
          >
            <X size={24} aria-hidden="true" />
          </button>
        </div>

        <ul className="flex flex-1 flex-col gap-2">
          {DRAWER_ITEMS.map((item) => {
            const isActive = item.destination === active;
            return (
              <li key={item.destination}>
                <button
                  type="button"
                  onClick={() => {
                    onSelect(item.destination);
                    onClose();
                  }}
                  aria-current={isActive ? 'page' : undefined}
                  aria-label={item.spokenLabel}
                  className="flex min-h-[52px] w-full items-center rounded-xl border px-4 py-3 text-left text-base font-semibold transition-colors"
                  style={{
                    backgroundColor: isActive ? 'var(--tb-primary-container)' : 'transparent',
                    color: isActive ? 'var(--tb-on-primary-container)' : 'var(--tb-on-surface)',
                    borderColor: isActive ? 'var(--tb-primary)' : 'transparent',
                  }}
                >
                  {item.label}
                </button>
              </li>
            );
          })}
        </ul>

        <p className="pt-4 text-sm" style={{ color: 'var(--tb-on-surface-variant)' }}>
          Free · Offline-ready · No account needed
        </p>
      </nav>
    </div>
  );
}
