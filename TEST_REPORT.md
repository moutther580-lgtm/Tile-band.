# TactileBand Test Report (Updated 2026-12-25)

No JDK/Android SDK is installed inside the AI Studio sandbox, so APK/AAB compilation and JUnit execution run on GitHub Actions (`./gradlew testDebugUnitTest assembleDebug bundleRelease --stacktrace`).

## Verified Statically (Current Working Tree)
- 31 Kotlin files parsed cleanly: zero bracket, parenthesis, or quote balance issues.
- Zero duplicate top-level Kotlin type names (50 top-level types checked).
- Zero emojis or stray non-ASCII symbols in UI Kotlin files.
- Zero `uses-permission` entries in `app/src/main/AndroidManifest.xml` (no `INTERNET`, no `VIBRATE`, no microphone).
- All 6 XML resource files valid.
- All 25 Tabla round-robin sample files referenced in `InstrumentDefinitions.kt` exist on disk.
- All 4 CompanionPlayer loop files (Tanpura drone, Keherwa, Dadra, Teentaal) exist on disk and are uncompressed (`noCompress += listOf("ogg", "wav")`).
- `Open navigation drawer` appears strictly on `HomeScreen` (with `Components.kt` default helper).
- Exact Start Playing and Exit TTS phrases verified and locked in unit tests.
- `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Java 17, AGP 8.5.2, Kotlin 2.0.20, Compose BOM 2024.09.00.
- Gradle wrapper JAR (`gradle-wrapper.jar`) and LF line endings on `gradlew` and workflow YAML files verified.

## Wired Since Earlier Audit
- DataStore settings persistence, 3-step onboarding completion, live Keyboard Check events, Key Guide dynamic content, Open-Source Licences dialog, AudioFocus, Bluetooth latency warning, and `ACTION_AUDIO_BECOMING_NOISY`.
- Strict external QWERTY keyboard detection (phone volume/power/back buttons no longer trigger false "Keyboard Connected").
- Harmonium Coupler, Tabla round-robin, Background Tanpura Drone + Tabla loops with separate volume mixer, 4 ms click-free fade-in, Shift velocity accent, release tail scaling, bank unloading, and zero-permission haptics.
- Clean native Canvas instrument icons on Home (visible 1–4 boxes removed per `DECISION_LOG.md` D-003).
- Pure Kotlin unit tests (`app/src/test/java/com/tactileband/app/TactileBandRulesTest.kt`).
- Play Store Privacy Policy (`docs/PRIVACY_POLICY.md`), Staged Launch Roadmap (`docs/LAUNCH_AND_UPDATE_ROADMAP.md`), `CHANGELOG.md`, `DECISION_LOG.md`, issue/PR templates, and `.github/workflows/release-playstore.yml`.

## Open / Next Checks (Honest)
- Push latest tree to GitHub Actions to run `testDebugUnitTest` and verify fresh APK + AAB build.
- Replace synthesized Tanpura loop with a recorded CC0/CC-BY acoustic tanpura once uploaded (original Freesound WAV downloads require OAuth login, not just an API key).
- Record & Playback (local-only) planned for v1.2.
- True per-instrument Room Reverb planned for future Oboe/AudioTrack engine upgrade (never global session 0 `PresetReverb`).
- Real device pass required before Play Store release: TalkBack, Jieshuo, Bluetooth/USB-OTG keyboard, aeroplane mode, low-cost phone latency.
