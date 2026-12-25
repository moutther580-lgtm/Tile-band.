import { useState } from 'react';
import { TopBar } from '../components/TopBar';
import {
  ActionRow,
  ConfirmDialog,
  OptionGroup,
  SectionHeading,
  SliderRow,
  SubtleDivider,
  SwitchRow,
} from '../components/AccessibleControls';
import { KeyboardStatus, SettingsState, TouchSensitivity } from '../data/types';
import { webAudio } from '../audio/webAudioEngine';

interface SettingsScreenProps {
  settings: SettingsState;
  keyboardStatus: KeyboardStatus;
  onBack: () => void;
  onMenuClick: () => void;
  onChangeSettings: (patch: Partial<SettingsState>) => void;
  onResetInstrumentSetups: () => void;
  onResetAllSettings: () => void;
  onShowOnboardingAgain: () => void;
}

export function SettingsScreen({
  settings,
  keyboardStatus,
  onBack,
  onMenuClick,
  onChangeSettings,
  onResetInstrumentSetups,
  onResetAllSettings,
  onShowOnboardingAgain,
}: SettingsScreenProps) {
  const [pendingReset, setPendingReset] = useState<'setups' | 'settings' | null>(null);
  const statusLabel =
    keyboardStatus === KeyboardStatus.CONNECTED ? 'Keyboard Connected' : 'Touch Mode';

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar title="Settings" onBack={onBack} onMenuClick={onMenuClick} />

      <div
        className="border-b px-4 py-2.5 text-sm font-semibold"
        style={{
          backgroundColor: 'var(--tb-surface-variant)',
          borderColor: 'var(--tb-outline-subtle)',
          color: 'var(--tb-on-surface-variant)',
        }}
      >
        {statusLabel}
      </div>

      <main className="mx-auto w-full max-w-xl flex-1 px-4 pb-10 pt-2">
        {/* Group 1 — Audio */}
        <SectionHeading>Audio</SectionHeading>
        <SliderRow
          id="master-volume"
          label="Master Volume"
          value={settings.masterVolume}
          onChange={(masterVolume) => {
            onChangeSettings({ masterVolume });
            webAudio.setMasterVolume(masterVolume / 100);
          }}
          onCommit={() => {
            void webAudio.playPreviewClick();
          }}
        />
        <SwitchRow
          label="Mute Welcome Chord"
          description="Silence the chord on the opening screen"
          checked={settings.muteWelcomeChord}
          onChange={(muteWelcomeChord) => onChangeSettings({ muteWelcomeChord })}
        />
        <SwitchRow
          label="Low-Latency Mode"
          description="Reduce delay between key press and sound"
          checked={settings.lowLatencyMode}
          onChange={(lowLatencyMode) => onChangeSettings({ lowLatencyMode })}
        />
        <SwitchRow
          label="Wired Headphones Warning"
          description="Remind players when Bluetooth audio may add delay"
          checked={settings.wiredHeadphonesWarning}
          onChange={(wiredHeadphonesWarning) => onChangeSettings({ wiredHeadphonesWarning })}
        />

        <SubtleDivider />

        {/* Group 2 — Accessibility */}
        <SectionHeading>Accessibility</SectionHeading>
        <SwitchRow
          label="Dark Theme"
          description="Use dark surfaces for low-light environments"
          checked={settings.darkTheme}
          onChange={(darkTheme) => onChangeSettings({ darkTheme })}
        />
        <SwitchRow
          label="Large Text"
          description="Make text larger throughout the app"
          checked={settings.largeText}
          onChange={(largeText) => onChangeSettings({ largeText })}
        />
        <SwitchRow
          label="High Contrast"
          description="Stronger text and border contrast"
          checked={settings.highContrast}
          onChange={(highContrast) => onChangeSettings({ highContrast })}
        />
        <SwitchRow
          label="Reduce Motion"
          description="Reduce screen animation"
          checked={settings.reduceMotion}
          onChange={(reduceMotion) => onChangeSettings({ reduceMotion })}
        />
        <SwitchRow
          label="Vibration Feedback"
          description="Vibrate briefly for keys, latch, and stop"
          checked={settings.vibrationFeedback}
          onChange={(vibrationFeedback) => onChangeSettings({ vibrationFeedback })}
        />
        <SwitchRow
          label="Focus Highlight"
          description="Show a strong outline on the focused item"
          checked={settings.focusHighlight}
          onChange={(focusHighlight) => onChangeSettings({ focusHighlight })}
        />
        <SwitchRow
          label="Keep Screen Awake in Play Mode"
          description="Prevent the screen turning off while playing"
          checked={settings.keepScreenAwakeInPlayMode}
          onChange={(keepScreenAwakeInPlayMode) => onChangeSettings({ keepScreenAwakeInPlayMode })}
        />

        <SubtleDivider />

        {/* Group 3 — Keyboard */}
        <SectionHeading>Keyboard</SectionHeading>
        <SwitchRow
          label="Alt Shortcuts"
          description="Alt shortcuts in Play Mode: Alt+I, Alt+S, Alt+O, Alt+T, Alt+L, Alt+R, Alt+H"
          checked={settings.altShortcuts}
          onChange={(altShortcuts) => onChangeSettings({ altShortcuts })}
        />
        {!settings.altShortcuts ? (
          <p className="py-1 text-sm" style={{ color: 'var(--tb-on-surface-variant)' }}>
            Backspace stops all sound. Backspace twice exits Play Mode.
          </p>
        ) : null}
        <SwitchRow
          label="Key Repeat"
          description="Repeat notes while a key is held"
          checked={settings.keyRepeat}
          onChange={(keyRepeat) => onChangeSettings({ keyRepeat })}
        />
        <SwitchRow
          label="Announce Pressed Keys in Keyboard Check"
          description="Speak each key during Keyboard Check only"
          checked={settings.announcePressedKeysInKeyboardCheck}
          onChange={(announcePressedKeysInKeyboardCheck) =>
            onChangeSettings({ announcePressedKeysInKeyboardCheck })
          }
        />

        <SubtleDivider />

        {/* Group 4 — Play and Instruments */}
        <SectionHeading>Play and Instruments</SectionHeading>
        <SwitchRow
          label="Left-Handed Tabla"
          description="Swap tabla sides for left-handed playing"
          checked={settings.leftHandedTabla}
          onChange={(leftHandedTabla) => onChangeSettings({ leftHandedTabla })}
        />
        <SwitchRow
          label="Latch Mode"
          description="Notes continue after key or touch release"
          checked={settings.latchMode}
          onChange={(latchMode) => onChangeSettings({ latchMode })}
        />
        <OptionGroup
          label="Touch Sensitivity"
          description="How firmly touch keys and pads respond"
          options={[
            { value: TouchSensitivity.LOW, label: 'Low' },
            { value: TouchSensitivity.MEDIUM, label: 'Medium' },
            { value: TouchSensitivity.HIGH, label: 'High' },
          ]}
          selected={settings.touchSensitivity}
          onSelect={(touchSensitivity) => onChangeSettings({ touchSensitivity })}
          columns={3}
        />
        <ActionRow
          label="Reset Instrument Setups"
          description="Restore all four instrument setups to defaults"
          onClick={() => setPendingReset('setups')}
        />

        <SubtleDivider />

        {/* Group 5 — General */}
        <SectionHeading>General</SectionHeading>
        <ActionRow
          label="Show Onboarding Again"
          description="Replay the three welcome pages"
          onClick={onShowOnboardingAgain}
        />
        <ActionRow
          label="Reset All Settings"
          description="Restore every setting on this screen to defaults"
          destructive
          onClick={() => setPendingReset('settings')}
        />
      </main>

      {pendingReset === 'setups' ? (
        <ConfirmDialog
          title="Reset Instrument Setups?"
          body="Harmonium, Tabla, Piano, and Guitar setups will return to defaults. Settings will not change."
          confirmLabel="Reset"
          onCancel={() => setPendingReset(null)}
          onConfirm={() => {
            setPendingReset(null);
            onResetInstrumentSetups();
          }}
        />
      ) : null}

      {pendingReset === 'settings' ? (
        <ConfirmDialog
          title="Reset All Settings?"
          body="Every setting on this screen will return to its default. Instrument setups will not change."
          confirmLabel="Reset All"
          onCancel={() => setPendingReset(null)}
          onConfirm={() => {
            setPendingReset(null);
            onResetAllSettings();
          }}
        />
      ) : null}
    </div>
  );
}
