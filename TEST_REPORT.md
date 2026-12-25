# TactileBand Test Report (2026-12-25)

4 audit agents: Kotlin compile static, spec compliance, audio assets, build/CI.
VM has no Java/Android SDK, so no local compile/APK. First GitHub Actions run is proof.

## Fixed
- Wrong Alt guide (Alt+S stop / Alt+E exit) replaced with locked Alt+I/S/O/T/L/R/H + Backspace rules in Key Guide, Settings, Keyboard Check, About, Onboarding, Home tip.
- Tabla touch pads now match engine: D Ke, F Ge, G Dha, H Dhin, J Na, K Tin, L Tun, U Te, I Re, O TiTa; left-handed mirror matches engine TABLA_MIRROR.
- Guitar touch pads now match engine: A/S/D/F + Q/W/E/R chord select, J down, K up, L arpeggio, ; muted.
- Harmonium/Piano chromatic touch keys now play via W/E/T/U/I (were dead).
- Stop button now onStopButton (panic + arms exit window), system Back wired to onSystemBack, onPause interrupts sound, instrument switch syncs UI, latch toggle syncs router, panic stops speech.
- Harmonium pitch: shift cap 3 -> 12 semitones, all wanted MIDI 36-84 now exact pitch.
- Harmonium loop off (samples not loop-prepared; looping replayed attack).
- Failed sample loads retry on re-entry.
- CI uses ./gradlew (was unpinned gradle), builds debug APK + release AAB (unsigned until signing secrets), permissions/concurrency/timeout.
- Explicit foundation/runtime/datastore deps, removed unused ui-tooling-preview.
- App icon (adaptive), supportsRtl, allowBackup false, keystore-safe .gitignore.
- CC-BY credits now shown in About screen (donyaquick, VSCO2/Brosowsky, Univ Iowa, ajaysm).
- manifest.json stale gaps removed (Fs4 + tanpura exist), extra.files includes tanpura.

## Verified
- 28 Kotlin files, brace/paren balanced, no compile errors found statically.
- All 122 code-referenced audio files exist, case-exact.
- Exact Start/Exit TTS strings, drawer order, home order, zero auto-TTS playing.

## Remaining (honest)
- No local compile (no JDK/SDK in VM); GitHub Actions first run may show small errors.
- Settings/DataStore, onboarding-once, setup root/octave/tempo/drone wiring, Keyboard Check live events: not yet wired in MainActivity.
- Drone/metronome/taal loops/guitar chord files ship but not played yet (62 files).
- Signed AAB needs keystore secrets; targetSdk 34 must upgrade to 35+ before Play submission.
- Docs 01-03 still contradict CLAUDE.md (roadmap T02 reconciliation pending); code follows CLAUDE.md/docs04.
- SoundPool voice pruning, harmonium_C3 decoded size, play-before-loaded: verify on device.
