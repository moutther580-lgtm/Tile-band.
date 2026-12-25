# TactileBand — Decision Log

Records settled architectural, product, and rule decisions so future sessions never re-argue them. Newest first.

## D-005: Separate Play Store Signing Workflow (Zero Secrets in Repo)
- Date: 2026-12-25  Status: Accepted
- Decided by: Founder + AI
- Locked affected: None (confirms CLAUDE.md Section 14)
- Context: Normal CI builds produce unsigned AABs and debug APKs on every push; Play Store requires signed AABs.
- Decision: Keep `.github/workflows/build-android.yml` fast and unsigned for every push/PR, and use `.github/workflows/release-playstore.yml` on `v*` tags / manual dispatch driven strictly by GitHub Actions secrets.
- Reasoning: Prevents accidental signing leaks and keeps regular development green while the founder is still preparing the upload keystore.
- Files updated: `app/build.gradle.kts`, `.github/workflows/build-android.yml`, `.github/workflows/release-playstore.yml`

## D-004: Pro-Audio Realism on SoundPool Before Oboe
- Date: 2026-12-25  Status: Accepted
- Decided by: Founder + AI
- Locked affected: None (confirms CLAUDE.md Section 2)
- Context: Founder requested real-instrument feel (coupler, tanpura drone, tabla loops, separate mixer, round-robin, click-free fade-in, velocity accents, reverb).
- Decision: Implement Harmonium Coupler, Tabla round-robin from bundled alternate takes, `CompanionPlayer` (MediaPlayer looping Tanpura/Tabla), separate mixer volumes, 4 ms fade-in, release tail scaling, and Shift accent on top of SoundPool. Defer true convolution reverb until future Oboe/AudioTrack upgrade (never attach `PresetReverb(0, 0)` to global session 0, which echoes TalkBack).
- Reasoning: Zero extra permissions, zero new dependencies, safe with TalkBack/Jieshuo.
- Files updated: `InstrumentDefinition.kt`, `InstrumentDefinitions.kt`, `AudioEngine.kt`, `SoundPoolAudioEngine.kt`, `CompanionPlayer.kt`, `KeyEventRouter.kt`, `UiState.kt`, `SetupScreen.kt`, `MainActivity.kt`, `TactileBandRulesTest.kt`

## D-003: Replace Visible Home 1–4 Number Boxes with Native Instrument Icons
- Date: 2026-12-25  Status: Accepted
- Decided by: Founder (explicit approval)
- Locked affected: CLAUDE.md Section 6.3, 13, 18
- Context: Visible large 1, 2, 3, 4 number boxes on the Home screen looked clunky and non-native.
- Options: 1. Keep large 1–4 boxes. 2. Remove visible boxes/prefixes and show clean native Canvas instrument glyphs while keeping locked order and `Enter + 1–4` switching in TalkBack descriptions.
- Decision: Option 2.
- Reasoning: Cleaner native app look for sighted/low-vision users while preserving exact muscle memory, instrument order, and spoken shortcut hints for blind players.
- Files updated: `CLAUDE.md`, `app/src/main/java/com/tactileband/app/ui/HomeScreen.kt`, `app/src/main/java/com/tactileband/app/data/InstrumentDefinition.kt`

## D-002: Zero Permissions & Offline-First Forever
- Date: 2026-12-25  Status: Accepted
- Decided by: Founder
- Locked affected: CLAUDE.md Section 1.1 & 15
- Decision: Maintain zero permissions in `AndroidManifest.xml` (no `INTERNET`, no `VIBRATE`, no microphone). Use `window.decorView.performHapticFeedback(...)` for subtle optional haptics. No admin panel or backend server required — Google Play Console and GitHub serve as release and crash management.
- Reasoning: $0 budget, maximum privacy, full aeroplane-mode functionality.

## D-001: SoundPool First, Oboe Only on Device Evidence
- Date: 2026-12-25  Status: Accepted
- Decided by: Founder
- Locked affected: CLAUDE.md Section 2
- Decision: Use Android `SoundPool` behind `AudioEngine` interface in v1. Migrate to Oboe only after real low-cost device measurement proves SoundPool insufficient.
