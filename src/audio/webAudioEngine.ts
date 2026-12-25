import { ReverbAmount, TaalLoopId } from '../data/types';
import { ResolvedSample, TAAL_LOOPS } from '../data/instruments';
import { rateForSemitones } from '../data/noteNames';

export type StrumStyle = 'down' | 'up' | 'arpeggio' | 'muted';

interface ActiveVoice {
  id: number;
  source: AudioBufferSourceNode;
  gain: GainNode;
  priority: number;
  stopTimer?: number;
  startedAt: number;
}

export interface BankLoadStatus {
  folder: string;
  total: number;
  loaded: number;
  failed: number;
  loading: boolean;
}

const STRUM_SPACING_MS: Record<StrumStyle, number> = {
  down: 18,
  up: 18,
  arpeggio: 90,
  muted: 14,
};

class WebAudioEngine {
  private ctx: AudioContext | null = null;
  private masterGain: GainNode | null = null;
  private instrumentGain: GainNode | null = null;
  private duckGain: GainNode | null = null;
  private dryGain: GainNode | null = null;
  private wetGain: GainNode | null = null;
  private convolver: ConvolverNode | null = null;
  private buffers = new Map<string, AudioBuffer>();
  private loadingPromises = new Map<string, Promise<AudioBuffer | null>>();
  private bankStatuses = new Map<string, BankLoadStatus>();
  private listeners = new Set<() => void>();
  private voices = new Map<number, ActiveVoice>();
  private scheduledTimers = new Set<number>();
  private nextVoiceId = 1;
  private masterVol = 0.8;
  private instrumentVol = 0.85;
  private reverbAmount: ReverbAmount = ReverbAmount.SMALL_ROOM;

  // Accompaniment nodes
  private droneSource: AudioBufferSourceNode | null = null;
  private droneGain: GainNode | null = null;
  private taalSource: AudioBufferSourceNode | null = null;
  private taalGain: GainNode | null = null;
  private metroTimer: number | null = null;
  private metroBeat = 0;

  subscribe(listener: () => void): () => void {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }

  private emit(): void {
    this.listeners.forEach((l) => l());
  }

  ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx({ latencyHint: 'interactive' });
      this.masterGain = this.ctx.createGain();
      this.instrumentGain = this.ctx.createGain();
      this.duckGain = this.ctx.createGain();
      this.dryGain = this.ctx.createGain();
      this.wetGain = this.ctx.createGain();
      this.convolver = this.ctx.createConvolver();

      this.masterGain.gain.value = this.masterVol;
      this.instrumentGain.gain.value = this.instrumentVol;
      this.duckGain.gain.value = 1.0;

      // Signal graph: voice -> instrumentGain -> duckGain -> [dry, convolver->wet] -> masterGain -> destination
      this.instrumentGain.connect(this.duckGain);
      this.duckGain.connect(this.dryGain);
      this.duckGain.connect(this.convolver);
      this.convolver.connect(this.wetGain);
      this.dryGain.connect(this.masterGain);
      this.wetGain.connect(this.masterGain);
      this.masterGain.connect(this.ctx.destination);

      this.applyReverb(this.reverbAmount);
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  private buildImpulseResponse(durationSec: number, decay: number): AudioBuffer | null {
    const ctx = this.ctx;
    if (!ctx) return null;
    const sampleRate = ctx.sampleRate;
    const length = Math.max(1, Math.floor(sampleRate * durationSec));
    const impulse = ctx.createBuffer(2, length, sampleRate);
    for (let ch = 0; ch < 2; ch++) {
      const channel = impulse.getChannelData(ch);
      for (let i = 0; i < length; i++) {
        channel[i] = (Math.random() * 2 - 1) * Math.pow(1 - i / length, decay);
      }
    }
    return impulse;
  }

  applyReverb(amount: ReverbAmount): void {
    this.reverbAmount = amount;
    if (!this.ctx || !this.dryGain || !this.wetGain || !this.convolver) return;
    if (amount === ReverbAmount.OFF) {
      this.dryGain.gain.setTargetAtTime(1.0, this.ctx.currentTime, 0.02);
      this.wetGain.gain.setTargetAtTime(0.0, this.ctx.currentTime, 0.02);
    } else if (amount === ReverbAmount.SMALL_ROOM) {
      this.convolver.buffer = this.buildImpulseResponse(1.1, 3.2);
      this.dryGain.gain.setTargetAtTime(0.92, this.ctx.currentTime, 0.02);
      this.wetGain.gain.setTargetAtTime(0.22, this.ctx.currentTime, 0.02);
    } else {
      this.convolver.buffer = this.buildImpulseResponse(2.4, 2.1);
      this.dryGain.gain.setTargetAtTime(0.84, this.ctx.currentTime, 0.02);
      this.wetGain.gain.setTargetAtTime(0.4, this.ctx.currentTime, 0.02);
    }
  }

  setMasterVolume(vol01: number): void {
    this.masterVol = Math.max(0, Math.min(1, vol01));
    if (this.ctx && this.masterGain) {
      this.masterGain.gain.setTargetAtTime(this.masterVol, this.ctx.currentTime, 0.015);
    }
  }

  setInstrumentVolume(vol01: number): void {
    this.instrumentVol = Math.max(0, Math.min(1, vol01));
    if (this.ctx && this.instrumentGain) {
      this.instrumentGain.gain.setTargetAtTime(this.instrumentVol, this.ctx.currentTime, 0.015);
    }
  }

  setSpeechDucked(ducked: boolean): void {
    if (this.ctx && this.duckGain) {
      this.duckGain.gain.setTargetAtTime(ducked ? 0.28 : 1.0, this.ctx.currentTime, 0.03);
    }
  }

  getBankStatus(folder: string): BankLoadStatus | undefined {
    return this.bankStatuses.get(folder);
  }

  private async fetchBuffer(folder: string, fileName: string): Promise<AudioBuffer | null> {
    const key = `${folder}/${fileName}`;
    const existing = this.buffers.get(key);
    if (existing) return existing;
    const inflight = this.loadingPromises.get(key);
    if (inflight) return inflight;

    const ctx = this.ensureContext();
    if (!ctx) return null;

    const promise = (async () => {
      try {
        const res = await fetch(`/sounds/${folder}/${fileName}`);
        if (!res.ok) return null;
        const data = await res.arrayBuffer();
        const decoded = await ctx.decodeAudioData(data.slice(0));
        this.buffers.set(key, decoded);
        return decoded;
      } catch {
        return null;
      } finally {
        this.loadingPromises.delete(key);
      }
    })();

    this.loadingPromises.set(key, promise);
    return promise;
  }

  async loadInstrument(folder: string, fileNames: string[]): Promise<BankLoadStatus> {
    const status: BankLoadStatus = {
      folder,
      total: fileNames.length,
      loaded: 0,
      failed: 0,
      loading: true,
    };
    this.bankStatuses.set(folder, status);
    this.emit();

    await Promise.all(
      fileNames.map(async (fileName) => {
        const buf = await this.fetchBuffer(folder, fileName);
        if (buf) status.loaded++;
        else status.failed++;
        this.bankStatuses.set(folder, { ...status });
      })
    );

    status.loading = false;
    this.bankStatuses.set(folder, { ...status });
    this.emit();
    return status;
  }

  playSample(
    sample: ResolvedSample,
    gain01 = 1.0,
    priority = 1,
    maxDurationMs?: number
  ): number {
    const ctx = this.ensureContext();
    if (!ctx || !this.instrumentGain) return -1;
    const key = `${sample.folder}/${sample.fileName}`;
    const buffer = this.buffers.get(key);
    if (!buffer) {
      // Lazy fetch so even an uncached note loads cleanly on next hit
      void this.fetchBuffer(sample.folder, sample.fileName);
      return -1;
    }

    // Voice cap to prevent clipping
    if (this.voices.size >= 24) {
      let oldest: ActiveVoice | undefined;
      for (const v of this.voices.values()) {
        if (!oldest || v.priority < oldest.priority || v.startedAt < oldest.startedAt) {
          oldest = v;
        }
      }
      if (oldest) this.stopVoice(oldest.id, 30);
    }

    const source = ctx.createBufferSource();
    source.buffer = buffer;
    source.loop = sample.loop;
    source.playbackRate.value = Math.max(0.5, Math.min(2.0, sample.rate));

    const gain = ctx.createGain();
    const targetGain = Math.max(0, Math.min(1, gain01));
    gain.gain.setValueAtTime(0.001, ctx.currentTime);
    gain.gain.linearRampToValueAtTime(targetGain, ctx.currentTime + 0.005);

    source.connect(gain);
    gain.connect(this.instrumentGain);

    const id = this.nextVoiceId++;
    const voice: ActiveVoice = {
      id,
      source,
      gain,
      priority,
      startedAt: performance.now(),
    };
    this.voices.set(id, voice);

    source.onended = () => {
      if (voice.stopTimer) window.clearTimeout(voice.stopTimer);
      this.voices.delete(id);
    };

    source.start();

    if (maxDurationMs && maxDurationMs > 0) {
      voice.stopTimer = window.setTimeout(() => this.stopVoice(id, 45), maxDurationMs);
    }

    return id;
  }

  strum(
    strings: ResolvedSample[],
    style: StrumStyle,
    gain01 = 0.72,
    priority = 2
  ): number[] {
    if (strings.length === 0) return [];
    const ordered = style === 'up' ? [...strings].reverse() : strings;
    const spacing = STRUM_SPACING_MS[style];
    const handles: number[] = [];

    ordered.forEach((sample, idx) => {
      const trigger = () => {
        const handle = this.playSample(
          sample,
          gain01,
          priority,
          style === 'muted' ? 110 : undefined
        );
        if (handle >= 0) handles.push(handle);
      };
      if (idx === 0) {
        trigger();
      } else {
        const timer = window.setTimeout(() => {
          this.scheduledTimers.delete(timer);
          trigger();
        }, spacing * idx);
        this.scheduledTimers.add(timer);
      }
    });

    return handles;
  }

  setRate(id: number, rate: number): void {
    const voice = this.voices.get(id);
    if (!voice || !this.ctx) return;
    voice.source.playbackRate.setTargetAtTime(
      Math.max(0.5, Math.min(2.0, rate)),
      this.ctx.currentTime,
      0.04
    );
  }

  stopVoice(id: number, fadeMs = 40): void {
    const voice = this.voices.get(id);
    if (!voice || !this.ctx) return;
    if (voice.stopTimer) window.clearTimeout(voice.stopTimer);
    const now = this.ctx.currentTime;
    try {
      voice.gain.gain.cancelScheduledValues(now);
      voice.gain.gain.setValueAtTime(Math.max(0.0001, voice.gain.gain.value), now);
      if (fadeMs > 0) {
        const end = now + fadeMs / 1000;
        voice.gain.gain.exponentialRampToValueAtTime(0.0001, end);
        voice.source.stop(end + 0.015);
      } else {
        voice.source.stop(now);
      }
    } catch {
      // Already stopped
    }
    this.voices.delete(id);
  }

  stopAllVoices(): void {
    this.scheduledTimers.forEach((t) => window.clearTimeout(t));
    this.scheduledTimers.clear();
    Array.from(this.voices.keys()).forEach((id) => this.stopVoice(id, 18));
  }

  stopEverything(): void {
    this.stopAllVoices();
    this.stopDrone();
    this.stopTaalLoop();
    this.stopMetronome();
  }

  // --- Welcome chord (gentle C major harmonium/piano preview) ---
  async playWelcomeChord(): Promise<void> {
    const ctx = this.ensureContext();
    if (!ctx) return;
    const notes = ['harmonium_C4.ogg', 'harmonium_E4.ogg', 'harmonium_G4.ogg'];
    const buffers = await Promise.all(notes.map((f) => this.fetchBuffer('harmonium', f)));
    buffers.forEach((buf, idx) => {
      if (!buf || !this.masterGain) return;
      const src = ctx.createBufferSource();
      src.buffer = buf;
      const g = ctx.createGain();
      const start = ctx.currentTime + idx * 0.09;
      g.gain.setValueAtTime(0.001, start);
      g.gain.linearRampToValueAtTime(0.24, start + 0.08);
      g.gain.exponentialRampToValueAtTime(0.0001, start + 1.9);
      src.connect(g);
      g.connect(this.masterGain);
      src.start(start);
      src.stop(start + 2.0);
    });
  }

  // --- Limit earcon (double-tick when octave/root hits C3..C5 clamp) ---
  playLimitTick(): void {
    const ctx = this.ensureContext();
    if (!ctx || !this.masterGain) return;
    [0, 0.075].forEach((offset) => {
      const osc = ctx.createOscillator();
      const g = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.value = 320;
      const start = ctx.currentTime + offset;
      g.gain.setValueAtTime(0.001, start);
      g.gain.linearRampToValueAtTime(0.12, start + 0.008);
      g.gain.exponentialRampToValueAtTime(0.0001, start + 0.045);
      osc.connect(g);
      g.connect(this.masterGain!);
      osc.start(start);
      osc.stop(start + 0.05);
    });
  }

  // --- Volume preview click ---
  async playPreviewClick(): Promise<void> {
    const buf = await this.fetchBuffer('extra', 'metronome_accent.wav');
    const ctx = this.ensureContext();
    if (!buf || !ctx || !this.masterGain) return;
    const src = ctx.createBufferSource();
    src.buffer = buf;
    const g = ctx.createGain();
    g.gain.value = 0.55;
    src.connect(g);
    g.connect(this.masterGain);
    src.start();
  }

  // --- Tanpura Drone (real synthesized loop, pitch-shifted to current Sa) ---
  async startDrone(rootMidi: number): Promise<void> {
    const ctx = this.ensureContext();
    if (!ctx || !this.masterGain) return;
    const buf = await this.fetchBuffer('extra', 'tanpura_C_pa_sa.ogg');
    if (!buf) return;
    this.stopDrone();

    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.loop = true;
    // tanpura_C_pa_sa.ogg is tuned to Sa = C4 (MIDI 60)
    const semitonesFromC4 = ((rootMidi - 60) % 12 + 12) % 12;
    const shift = semitonesFromC4 > 6 ? semitonesFromC4 - 12 : semitonesFromC4;
    src.playbackRate.value = rateForSemitones(shift);

    const g = ctx.createGain();
    g.gain.setValueAtTime(0.001, ctx.currentTime);
    g.gain.linearRampToValueAtTime(0.32, ctx.currentTime + 0.25);

    src.connect(g);
    g.connect(this.masterGain);
    src.start();
    this.droneSource = src;
    this.droneGain = g;
  }

  updateDronePitch(rootMidi: number): void {
    if (!this.droneSource || !this.ctx) return;
    const semitonesFromC4 = ((rootMidi - 60) % 12 + 12) % 12;
    const shift = semitonesFromC4 > 6 ? semitonesFromC4 - 12 : semitonesFromC4;
    this.droneSource.playbackRate.setTargetAtTime(rateForSemitones(shift), this.ctx.currentTime, 0.08);
  }

  stopDrone(): void {
    if (this.droneSource && this.droneGain && this.ctx) {
      const now = this.ctx.currentTime;
      try {
        this.droneGain.gain.cancelScheduledValues(now);
        this.droneGain.gain.setValueAtTime(Math.max(0.0001, this.droneGain.gain.value), now);
        this.droneGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.15);
        this.droneSource.stop(now + 0.17);
      } catch {
        // ignore
      }
    }
    this.droneSource = null;
    this.droneGain = null;
  }

  // --- Taal loop player ---
  async startTaalLoop(taalId: TaalLoopId): Promise<void> {
    if (taalId === 'off') {
      this.stopTaalLoop();
      return;
    }
    const def = TAAL_LOOPS.find((t) => t.id === taalId);
    if (!def || !def.fileName) return;
    const ctx = this.ensureContext();
    if (!ctx || !this.masterGain) return;
    const buf = await this.fetchBuffer('tabla', def.fileName);
    if (!buf) return;
    this.stopTaalLoop();

    const src = ctx.createBufferSource();
    src.buffer = buf;
    src.loop = true;
    const g = ctx.createGain();
    g.gain.setValueAtTime(0.001, ctx.currentTime);
    g.gain.linearRampToValueAtTime(0.45, ctx.currentTime + 0.08);
    src.connect(g);
    g.connect(this.masterGain);
    src.start();
    this.taalSource = src;
    this.taalGain = g;
  }

  stopTaalLoop(): void {
    if (this.taalSource && this.taalGain && this.ctx) {
      const now = this.ctx.currentTime;
      try {
        this.taalGain.gain.cancelScheduledValues(now);
        this.taalGain.gain.setValueAtTime(Math.max(0.0001, this.taalGain.gain.value), now);
        this.taalGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.08);
        this.taalSource.stop(now + 0.1);
      } catch {
        // ignore
      }
    }
    this.taalSource = null;
    this.taalGain = null;
  }

  // --- Metronome ---
  async startMetronome(bpm: number, beatsPerBar = 4): Promise<void> {
    this.stopMetronome();
    const safeBpm = Math.max(40, Math.min(200, bpm));
    const [accentBuf, clickBuf] = await Promise.all([
      this.fetchBuffer('extra', 'metronome_accent.wav'),
      this.fetchBuffer('extra', 'metronome_click.wav'),
    ]);
    if (!accentBuf || !clickBuf) return;

    const tick = () => {
      const ctx = this.ensureContext();
      if (!ctx || !this.masterGain) return;
      const isAccent = this.metroBeat % beatsPerBar === 0;
      const src = ctx.createBufferSource();
      src.buffer = isAccent ? accentBuf : clickBuf;
      const g = ctx.createGain();
      g.gain.value = isAccent ? 0.52 : 0.34;
      src.connect(g);
      g.connect(this.masterGain);
      src.start();
      this.metroBeat = (this.metroBeat + 1) % beatsPerBar;
    };

    this.metroBeat = 0;
    tick();
    this.metroTimer = window.setInterval(tick, Math.round(60000 / safeBpm));
  }

  stopMetronome(): void {
    if (this.metroTimer !== null) {
      window.clearInterval(this.metroTimer);
      this.metroTimer = null;
    }
    this.metroBeat = 0;
  }
}

export const webAudio = new WebAudioEngine();

export function vibrate(enabled: boolean, pattern: number | number[]): void {
  if (!enabled) return;
  if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
    try {
      navigator.vibrate(pattern);
    } catch {
      // ignore
    }
  }
}
