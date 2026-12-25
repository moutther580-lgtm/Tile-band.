import {
  createDefaultSetups,
  DEFAULT_SETTINGS,
  InstrumentId,
  InstrumentSetupState,
  SettingsState,
} from './types';

const KEYS = {
  SETTINGS: 'tactileband.settings.v1',
  SETUPS: 'tactileband.setups.v1',
  ONBOARDING_DONE: 'tactileband.onboarding_done.v1',
};

export function loadSettings(): SettingsState {
  try {
    const raw = localStorage.getItem(KEYS.SETTINGS);
    if (!raw) return { ...DEFAULT_SETTINGS };
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return { ...DEFAULT_SETTINGS };
  }
}

export function saveSettings(settings: SettingsState): void {
  try {
    localStorage.setItem(KEYS.SETTINGS, JSON.stringify(settings));
  } catch {
    // Ignore storage errors (private mode / quota)
  }
}

export function loadSetups(): Record<InstrumentId, InstrumentSetupState> {
  const defaults = createDefaultSetups();
  try {
    const raw = localStorage.getItem(KEYS.SETUPS);
    if (!raw) return defaults;
    const parsed = JSON.parse(raw) as Partial<Record<InstrumentId, Partial<InstrumentSetupState>>>;
    return {
      harmonium: { ...defaults.harmonium, ...parsed.harmonium, instrumentId: 'harmonium' },
      tabla: { ...defaults.tabla, ...parsed.tabla, instrumentId: 'tabla' },
      piano: { ...defaults.piano, ...parsed.piano, instrumentId: 'piano' },
      guitar: { ...defaults.guitar, ...parsed.guitar, instrumentId: 'guitar' },
    };
  } catch {
    return defaults;
  }
}

export function saveSetups(setups: Record<InstrumentId, InstrumentSetupState>): void {
  try {
    localStorage.setItem(KEYS.SETUPS, JSON.stringify(setups));
  } catch {
    // Ignore storage errors
  }
}

export function loadOnboardingDone(): boolean {
  try {
    return localStorage.getItem(KEYS.ONBOARDING_DONE) === 'true';
  } catch {
    return false;
  }
}

export function saveOnboardingDone(done: boolean): void {
  try {
    localStorage.setItem(KEYS.ONBOARDING_DONE, done ? 'true' : 'false');
  } catch {
    // Ignore storage errors
  }
}
