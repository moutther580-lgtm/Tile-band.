import { SPEECH_PHRASES } from '../data/types';

export type SpeakingChangedCallback = (speaking: boolean) => void;

/**
 * Enforces TactileBand's locked speech policy:
 *  - exact Start Playing prompt
 *  - exact Exit Play Mode prompt
 *  - brief instrument name on Enter-then-number switch
 *  - one short Alt+info answer
 *  - Keyboard Check feedback inside Keyboard Check only
 * Zero automatic speech during playing.
 */
class WebSpeechController {
  private onSpeakingChanged: SpeakingChangedCallback | null = null;
  private active = false;

  setOnSpeakingChanged(cb: SpeakingChangedCallback | null): void {
    this.onSpeakingChanged = cb;
  }

  private setSpeaking(val: boolean): void {
    if (this.active !== val) {
      this.active = val;
      this.onSpeakingChanged?.(val);
    }
  }

  private speak(text: string, flush = true): void {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    try {
      const synth = window.speechSynthesis;
      if (flush) synth.cancel();
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.lang = 'en-US';
      utterance.rate = 1.0;
      utterance.onstart = () => this.setSpeaking(true);
      utterance.onend = () => this.setSpeaking(false);
      utterance.onerror = () => this.setSpeaking(false);
      synth.speak(utterance);
    } catch {
      this.setSpeaking(false);
    }
  }

  speakStartPlaying(): void {
    this.speak(SPEECH_PHRASES.START_PLAYING, true);
  }

  speakExitPlayMode(): void {
    this.speak(SPEECH_PHRASES.EXIT_PLAY_MODE, true);
  }

  speakInstrumentName(name: string): void {
    this.speak(name, true);
  }

  speakAltAnswer(text: string): void {
    this.speak(text, true);
  }

  speakKeyboardCheck(text: string): void {
    this.speak(text, true);
  }

  stop(): void {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    try {
      window.speechSynthesis.cancel();
    } catch {
      // ignore
    }
    this.setSpeaking(false);
  }
}

export const speechController = new WebSpeechController();
