import { useEffect, useState } from 'react';
import { Play, Square } from 'lucide-react';
import { TopBar } from '../components/TopBar';
import {
  OptionGroup,
  SectionHeading,
  SliderRow,
  SubtleDivider,
  SwitchRow,
} from '../components/AccessibleControls';
import {
  GuitarPlayStyle,
  GuitarTuning,
  InstrumentId,
  InstrumentSetupState,
  KeyboardStatus,
  OctaveRange,
  ReverbAmount,
  RingLength,
  StrumDirection,
  TaalLoopId,
  TouchResponse,
} from '../data/types';
import { getInstrument, TAAL_LOOPS } from '../data/instruments';
import { BASE_NOTES, rootMidiFromSetup } from '../data/noteNames';
import { BankLoadStatus, webAudio } from '../audio/webAudioEngine';

interface SetupScreenProps {
  instrumentId: InstrumentId;
  setup: InstrumentSetupState;
  keyboardStatus: KeyboardStatus;
  bankStatus?: BankLoadStatus;
  onBack: () => void;
  onMenuClick: () => void;
  onChangeSetup: (patch: Partial<InstrumentSetupState>) => void;
  onStartPlaying: () => void;
  onRetryLoad: () => void;
}

export function SetupScreen({
  instrumentId,
  setup,
  keyboardStatus,
  bankStatus,
  onBack,
  onMenuClick,
  onChangeSetup,
  onStartPlaying,
  onRetryLoad,
}: SetupScreenProps) {
  const def = getInstrument(instrumentId);
  const [previewingDrone, setPreviewingDrone] = useState(false);
  const [previewingTaal, setPreviewingTaal] = useState(false);

  // Stop previews on unmount or instrument change
  useEffect(() => {
    return () => {
      webAudio.stopDrone();
      webAudio.stopTaalLoop();
    };
  }, [instrumentId]);

  const toggleDronePreview = () => {
    if (previewingDrone) {
      webAudio.stopDrone();
      setPreviewingDrone(false);
    } else {
      const root = rootMidiFromSetup(setup.baseNoteSa, setup.octave);
      void webAudio.startDrone(root);
      setPreviewingDrone(true);
    }
  };

  const toggleTaalPreview = () => {
    if (previewingTaal || setup.taalLoop === 'off') {
      webAudio.stopTaalLoop();
      setPreviewingTaal(false);
    } else {
      void webAudio.startTaalLoop(setup.taalLoop);
      setPreviewingTaal(true);
    }
  };

  const isLoading = Boolean(bankStatus?.loading);
  const hasLoadError = Boolean(bankStatus && !bankStatus.loading && bankStatus.loaded === 0 && bankStatus.failed > 0);
  const statusLabel =
    keyboardStatus === KeyboardStatus.CONNECTED ? 'Keyboard Connected' : 'Touch Mode';

  return (
    <div className="flex min-h-[100dvh] flex-col">
      <TopBar
        title={`${def.number} ${def.name} Setup`}
        titleSpokenLabel={`${def.name} setup`}
        onBack={onBack}
        onMenuClick={onMenuClick}
      />

      <div
        className="flex flex-wrap items-center justify-between gap-2 border-b px-4 py-2 text-sm font-medium"
        style={{
          backgroundColor: 'var(--tb-surface-variant)',
          borderColor: 'var(--tb-outline-subtle)',
          color: 'var(--tb-on-surface-variant)',
        }}
      >
        <span>{statusLabel}</span>
        <span>
          {isLoading
            ? `Loading ${bankStatus?.loaded ?? 0}/${bankStatus?.total ?? def.sampleFiles.length}`
            : bankStatus && bankStatus.loaded > 0
            ? `${bankStatus.loaded} samples ready`
            : 'Setup saved automatically'}
        </span>
      </div>

      <main className="mx-auto w-full max-w-xl flex-1 px-4 pb-28 pt-4">
        <p className="text-sm leading-relaxed" style={{ color: 'var(--tb-on-surface-variant)' }}>
          {def.description}
        </p>

        {hasLoadError ? (
          <div
            className="mt-4 rounded-xl border p-4"
            style={{ borderColor: 'var(--tb-error)', color: 'var(--tb-error)' }}
          >
            <p className="text-sm font-semibold">Could not load sounds for {def.name}.</p>
            <button
              type="button"
              onClick={onRetryLoad}
              className="mt-3 min-h-[48px] rounded-xl border px-4 py-2 text-sm font-bold"
              style={{ borderColor: 'var(--tb-error)', color: 'var(--tb-error)' }}
            >
              Retry loading sounds
            </button>
          </div>
        ) : null}

        <SectionHeading>Sound and Play</SectionHeading>

        <SliderRow
          id="setup-inst-vol"
          label="Instrument Volume"
          value={setup.instrumentVolume}
          onChange={(v) => {
            onChangeSetup({ instrumentVolume: v });
            webAudio.setInstrumentVolume(v / 100);
          }}
        />

        {def.latchable ? (
          <SwitchRow
            label="Latch Mode"
            description="Keep notes sounding after you lift your finger or key"
            checked={setup.latchMode}
            onChange={(checked) => onChangeSetup({ latchMode: checked })}
          />
        ) : null}

        <OptionGroup
          label="Reverb"
          options={[
            { value: ReverbAmount.OFF, label: 'Off' },
            { value: ReverbAmount.SMALL_ROOM, label: 'Small Room' },
            { value: ReverbAmount.HALL, label: 'Hall' },
          ]}
          selected={setup.reverb}
          onSelect={(reverb) => {
            onChangeSetup({ reverb });
            webAudio.applyReverb(reverb);
          }}
          columns={3}
        />

        <SubtleDivider />

        {/* Instrument-specific sections */}
        {instrumentId === 'harmonium' ? (
          <>
            <SectionHeading>Harmonium Settings</SectionHeading>
            <OptionGroup
              label="Base Note (Sa)"
              options={BASE_NOTES.map((n) => ({ value: n, label: n }))}
              selected={setup.baseNoteSa}
              onSelect={(baseNoteSa) => {
                onChangeSetup({ baseNoteSa });
                if (previewingDrone) {
                  webAudio.updateDronePitch(rootMidiFromSetup(baseNoteSa, setup.octave));
                }
              }}
              columns={4}
            />
            <OptionGroup
              label="Octave"
              options={[
                { value: OctaveRange.LOWER, label: 'Lower' },
                { value: OctaveRange.MIDDLE, label: 'Middle' },
                { value: OctaveRange.HIGHER, label: 'Higher' },
              ]}
              selected={setup.octave}
              onSelect={(octave) => onChangeSetup({ octave })}
              columns={3}
            />
            <SwitchRow
              label="Tanpura Drone"
              description="Play the Pa-Sa-Sa-Sa tanpura loop behind harmonium"
              checked={setup.drone}
              onChange={(drone) => onChangeSetup({ drone })}
            />
            <button
              type="button"
              onClick={toggleDronePreview}
              className="mt-1 inline-flex min-h-[48px] items-center gap-2 rounded-xl border px-4 py-2 text-sm font-semibold"
              style={{ borderColor: 'var(--tb-outline)', color: 'var(--tb-on-surface)' }}
            >
              {previewingDrone ? <Square size={16} aria-hidden="true" /> : <Play size={16} aria-hidden="true" />}
              {previewingDrone ? 'Stop Drone Preview' : 'Preview Tanpura Drone'}
            </button>
            <OptionGroup
              label="Bellows Sustain"
              options={[
                { value: RingLength.SHORT, label: 'Short' },
                { value: RingLength.MEDIUM, label: 'Medium' },
                { value: RingLength.LONG, label: 'Long' },
              ]}
              selected={setup.bellowsSustain}
              onSelect={(bellowsSustain) => onChangeSetup({ bellowsSustain })}
              columns={3}
            />
          </>
        ) : null}

        {instrumentId === 'tabla' ? (
          <>
            <SectionHeading>Tabla Settings</SectionHeading>
            <SwitchRow
              label="Left-Handed Tabla"
              description="Swap bayan and dayan sides for left-handed playing"
              checked={setup.leftHandedTabla}
              onChange={(leftHandedTabla) => onChangeSetup({ leftHandedTabla })}
            />
            <OptionGroup
              label="Taal Loop Accompaniment"
              description="Seamless real tabla loops available while you play"
              options={TAAL_LOOPS.map((t) => ({ value: t.id, label: t.id === 'off' ? 'Off' : t.label.split(' ')[0] }))}
              selected={setup.taalLoop}
              onSelect={(taalLoop: TaalLoopId) => {
                onChangeSetup({ taalLoop });
                if (previewingTaal) {
                  if (taalLoop === 'off') {
                    webAudio.stopTaalLoop();
                    setPreviewingTaal(false);
                  } else {
                    void webAudio.startTaalLoop(taalLoop);
                  }
                }
              }}
              columns={4}
            />
            {setup.taalLoop !== 'off' ? (
              <div className="mt-1 flex flex-wrap items-center gap-3">
                <button
                  type="button"
                  onClick={toggleTaalPreview}
                  className="inline-flex min-h-[48px] items-center gap-2 rounded-xl border px-4 py-2 text-sm font-semibold"
                  style={{ borderColor: 'var(--tb-outline)', color: 'var(--tb-on-surface)' }}
                >
                  {previewingTaal ? <Square size={16} aria-hidden="true" /> : <Play size={16} aria-hidden="true" />}
                  {previewingTaal ? 'Stop Loop Preview' : 'Preview Taal Loop'}
                </button>
                <span className="text-xs" style={{ color: 'var(--tb-on-surface-variant)' }}>
                  {TAAL_LOOPS.find((t) => t.id === setup.taalLoop)?.theka}
                </span>
              </div>
            ) : null}
            <SubtleDivider />
            <SwitchRow
              label="Metronome"
              description="Click track inside Play Mode"
              checked={setup.metronomeEnabled}
              onChange={(metronomeEnabled) => onChangeSetup({ metronomeEnabled })}
            />
            <SliderRow
              id="tabla-bpm"
              label="Tempo"
              value={setup.metronomeBpm}
              min={50}
              max={180}
              step={5}
              unit=" BPM"
              onChange={(metronomeBpm) => onChangeSetup({ metronomeBpm })}
            />
          </>
        ) : null}

        {instrumentId === 'piano' ? (
          <>
            <SectionHeading>Piano Settings</SectionHeading>
            <OptionGroup
              label="Base Note (Sa)"
              options={BASE_NOTES.map((n) => ({ value: n, label: n }))}
              selected={setup.baseNoteSa}
              onSelect={(baseNoteSa) => onChangeSetup({ baseNoteSa })}
              columns={4}
            />
            <OptionGroup
              label="Octave"
              options={[
                { value: OctaveRange.LOWER, label: 'Lower' },
                { value: OctaveRange.MIDDLE, label: 'Middle' },
                { value: OctaveRange.HIGHER, label: 'Higher' },
              ]}
              selected={setup.octave}
              onSelect={(octave) => onChangeSetup({ octave })}
              columns={3}
            />
            <OptionGroup
              label="Sustain Pedal Release"
              options={[
                { value: RingLength.SHORT, label: 'Short' },
                { value: RingLength.MEDIUM, label: 'Medium' },
                { value: RingLength.LONG, label: 'Long' },
              ]}
              selected={setup.pianoSustain}
              onSelect={(pianoSustain) => onChangeSetup({ pianoSustain })}
              columns={3}
            />
            <OptionGroup
              label="Touch Response"
              options={[
                { value: TouchResponse.SOFT, label: 'Soft' },
                { value: TouchResponse.NORMAL, label: 'Normal' },
                { value: TouchResponse.FIRM, label: 'Firm' },
              ]}
              selected={setup.touchResponse}
              onSelect={(touchResponse) => onChangeSetup({ touchResponse })}
              columns={3}
            />
          </>
        ) : null}

        {instrumentId === 'guitar' ? (
          <>
            <SectionHeading>Guitar Settings</SectionHeading>
            <OptionGroup
              label="Root Key"
              options={BASE_NOTES.map((n) => ({ value: n, label: n }))}
              selected={setup.baseNoteSa}
              onSelect={(baseNoteSa) => onChangeSetup({ baseNoteSa })}
              columns={4}
            />
            <OptionGroup
              label="Play Style"
              options={[
                { value: GuitarPlayStyle.CHORDS, label: 'Chords' },
                { value: GuitarPlayStyle.STRINGS, label: 'Strings' },
              ]}
              selected={setup.guitarPlayStyle}
              onSelect={(guitarPlayStyle) => onChangeSetup({ guitarPlayStyle })}
              columns={2}
            />
            <OptionGroup
              label="Tuning"
              options={[
                { value: GuitarTuning.STANDARD, label: 'Standard' },
                { value: GuitarTuning.DROP_D, label: 'Drop D' },
                { value: GuitarTuning.OPEN_G, label: 'Open G' },
              ]}
              selected={setup.guitarTuning}
              onSelect={(guitarTuning) => onChangeSetup({ guitarTuning })}
              columns={3}
            />
            <SliderRow
              id="guitar-capo"
              label="Capo Position"
              value={setup.capo}
              min={0}
              max={7}
              step={1}
              unit=" fret"
              onChange={(capo) => onChangeSetup({ capo })}
            />
            <OptionGroup
              label="Strum Direction"
              options={[
                { value: StrumDirection.DOWN, label: 'Down' },
                { value: StrumDirection.UP, label: 'Up' },
                { value: StrumDirection.ALTERNATE, label: 'Alternate' },
              ]}
              selected={setup.strumDirection}
              onSelect={(strumDirection) => onChangeSetup({ strumDirection })}
              columns={3}
            />
          </>
        ) : null}

        <p
          className="mt-6 text-sm"
          style={{ color: 'var(--tb-on-surface-variant)' }}
        >
          Wired headphones give the lowest delay. Bluetooth headphones can add delay.
        </p>
      </main>

      {/* Bottom sticky Start Playing primary bar (compact, mobile thumb reachable) */}
      <div
        className="sticky bottom-0 z-20 border-t px-4 py-3"
        style={{
          backgroundColor: 'var(--tb-surface)',
          borderColor: 'var(--tb-outline-subtle)',
        }}
      >
        <div className="mx-auto max-w-xl">
          <button
            type="button"
            onClick={() => {
              webAudio.stopDrone();
              webAudio.stopTaalLoop();
              onStartPlaying();
            }}
            className="min-h-[58px] w-full rounded-2xl px-6 py-3 text-lg font-bold transition-transform active:scale-[0.98]"
            style={{
              backgroundColor: 'var(--tb-primary)',
              color: 'var(--tb-on-primary)',
            }}
          >
            Start Playing {def.name}
          </button>
        </div>
      </div>
    </div>
  );
}
