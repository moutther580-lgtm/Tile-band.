import { ReactNode } from 'react';

export function SectionHeading({ children }: { children: ReactNode }) {
  return (
    <h2
      className="mb-2 mt-6 text-lg font-bold tracking-tight first:mt-2"
      style={{ color: 'var(--tb-primary)' }}
    >
      {children}
    </h2>
  );
}

export function SubtleDivider() {
  return (
    <hr
      className="my-3 border-0 border-t"
      style={{ borderColor: 'var(--tb-outline-subtle)' }}
    />
  );
}

interface SwitchRowProps {
  label: string;
  description?: string;
  checked: boolean;
  disabled?: boolean;
  onChange: (checked: boolean) => void;
}

export function SwitchRow({
  label,
  description,
  checked,
  disabled = false,
  onChange,
}: SwitchRowProps) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      disabled={disabled}
      onClick={() => onChange(!checked)}
      className="flex min-h-[56px] w-full items-center justify-between gap-4 rounded-xl py-2.5 text-left transition-opacity disabled:opacity-50"
      style={{ color: 'var(--tb-on-surface)' }}
    >
      <span className="min-w-0 flex-1">
        <span className="block text-base font-semibold">{label}</span>
        {description ? (
          <span
            className="mt-0.5 block text-sm leading-snug"
            style={{ color: 'var(--tb-on-surface-variant)' }}
          >
            {description}
          </span>
        ) : null}
      </span>
      <span
        aria-hidden="true"
        className="relative inline-flex h-8 w-14 shrink-0 items-center rounded-full border-2 transition-colors"
        style={{
          backgroundColor: checked ? 'var(--tb-primary)' : 'var(--tb-surface-variant)',
          borderColor: checked ? 'var(--tb-primary)' : 'var(--tb-outline)',
        }}
      >
        <span
          className="inline-block h-5 w-5 rounded-full transition-transform"
          style={{
            backgroundColor: checked ? 'var(--tb-on-primary)' : 'var(--tb-outline)',
            transform: checked ? 'translateX(26px)' : 'translateX(3px)',
          }}
        />
      </span>
    </button>
  );
}

interface SliderRowProps {
  id: string;
  label: string;
  value: number;
  min?: number;
  max?: number;
  step?: number;
  unit?: string;
  onChange: (value: number) => void;
  onCommit?: () => void;
}

export function SliderRow({
  id,
  label,
  value,
  min = 0,
  max = 100,
  step = 1,
  unit = '%',
  onChange,
  onCommit,
}: SliderRowProps) {
  return (
    <div className="py-2.5">
      <div className="mb-2 flex items-center justify-between gap-2">
        <label
          htmlFor={id}
          className="text-base font-semibold"
          style={{ color: 'var(--tb-on-surface)' }}
        >
          {label}
        </label>
        <span
          className="text-sm font-semibold tabular-nums"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          {value}
          {unit}
        </span>
      </div>
      <input
        id={id}
        type="range"
        min={min}
        max={max}
        step={step}
        value={value}
        onChange={(e) => onChange(Number(e.target.value))}
        onPointerUp={onCommit}
        onKeyUp={onCommit}
        className="h-9 w-full cursor-pointer accent-[#5b3a8e]"
        style={{ accentColor: 'var(--tb-primary)' }}
      />
    </div>
  );
}

interface OptionGroupProps<T extends string | number> {
  label: string;
  description?: string;
  options: Array<{ value: T; label: string }>;
  selected: T;
  onSelect: (value: T) => void;
  columns?: number;
}

export function OptionGroup<T extends string | number>({
  label,
  description,
  options,
  selected,
  onSelect,
  columns,
}: OptionGroupProps<T>) {
  return (
    <fieldset className="py-2.5">
      <legend
        className="text-base font-semibold"
        style={{ color: 'var(--tb-on-surface)' }}
      >
        {label}
      </legend>
      {description ? (
        <p
          className="mt-0.5 text-sm leading-snug"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          {description}
        </p>
      ) : null}
      <div
        className="mt-2.5 grid gap-2"
        style={{
          gridTemplateColumns: columns
            ? `repeat(${columns}, minmax(0, 1fr))`
            : 'repeat(auto-fit, minmax(92px, 1fr))',
        }}
      >
        {options.map((opt) => {
          const isSelected = opt.value === selected;
          return (
            <button
              key={String(opt.value)}
              type="button"
              aria-pressed={isSelected}
              onClick={() => onSelect(opt.value)}
              className="min-h-[48px] rounded-xl border px-3 py-2 text-center text-sm font-semibold whitespace-nowrap truncate transition-colors"
              style={{
                backgroundColor: isSelected ? 'var(--tb-primary)' : 'var(--tb-surface)',
                color: isSelected ? 'var(--tb-on-primary)' : 'var(--tb-on-surface)',
                borderColor: isSelected ? 'var(--tb-primary)' : 'var(--tb-outline)',
              }}
            >
              {opt.label}
            </button>
          );
        })}
      </div>
    </fieldset>
  );
}

interface ActionRowProps {
  label: string;
  description?: string;
  destructive?: boolean;
  onClick: () => void;
}

export function ActionRow({
  label,
  description,
  destructive = false,
  onClick,
}: ActionRowProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex min-h-[56px] w-full flex-col justify-center rounded-xl py-2.5 text-left"
      style={{ color: destructive ? 'var(--tb-error)' : 'var(--tb-on-surface)' }}
    >
      <span className="text-base font-semibold">{label}</span>
      {description ? (
        <span
          className="mt-0.5 text-sm leading-snug"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          {description}
        </span>
      ) : null}
    </button>
  );
}

interface ConfirmDialogProps {
  title: string;
  body: string;
  confirmLabel: string;
  onCancel: () => void;
  onConfirm: () => void;
}

export function ConfirmDialog({
  title,
  body,
  confirmLabel,
  onCancel,
  onConfirm,
}: ConfirmDialogProps) {
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="alertdialog"
      aria-modal="true"
      aria-labelledby="tb-dialog-title"
      aria-describedby="tb-dialog-body"
    >
      <div className="fixed inset-0 bg-black/55" onClick={onCancel} aria-hidden="true" />
      <div
        className="relative z-10 w-full max-w-sm rounded-2xl border p-5"
        style={{
          backgroundColor: 'var(--tb-surface)',
          borderColor: 'var(--tb-outline)',
          color: 'var(--tb-on-surface)',
        }}
      >
        <h2 id="tb-dialog-title" className="text-xl font-bold">
          {title}
        </h2>
        <p
          id="tb-dialog-body"
          className="mt-2 text-sm leading-relaxed"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          {body}
        </p>
        <div className="mt-5 flex justify-end gap-3">
          <button
            type="button"
            onClick={onCancel}
            className="min-h-[48px] rounded-xl border px-4 py-2 text-base font-semibold"
            style={{
              borderColor: 'var(--tb-outline)',
              color: 'var(--tb-on-surface)',
            }}
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={onConfirm}
            className="min-h-[48px] rounded-xl px-4 py-2 text-base font-bold"
            style={{
              backgroundColor: 'var(--tb-error)',
              color: 'var(--tb-on-error)',
            }}
          >
            {confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
