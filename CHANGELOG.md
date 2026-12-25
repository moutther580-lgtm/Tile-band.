# TactileBand Changelog

All notable changes are recorded here in plain, screen-reader-friendly English.

## Unreleased (Preparing v1.0 / v1.1 Staging)

### Added
- Integrated TactileBand Sounds v5 pack: full 49-note Harmonium (`C2–C6`), real acoustic Tanpura drones (`Pa-Sa` and `Ma-Sa` by Sankalp Gulati, CC BY 4.0), 6 compact OGG Tabla loops (`Keherwa`, `Dadra`, `Teentaal`, `Jhaptaal`, `Rupak`, `Ektaal`), new Tabla `round-robin/` alternate takes for `Dha` and `Dhin`, and prepared `sustain-loop/` + `velocity/` assets for future engine upgrades.
- Added Tanpura Tuning selector (`Pa-Sa` / `Ma-Sa`) in Setup when Tanpura Drone is enabled.
- Harmonium Coupler toggle (subtle upper-octave reed layer for fuller tone).
- Background Companion practice section in Setup: Tanpura Drone (auto-tuned to root Sa) and Tabla loops (Keherwa, Dadra, Teentaal, Jhaptaal, Rupak, Ektaal) with separate volume mixer sliders.
- Real Tabla round-robin switching across bundled alternate takes (Ge, Ke, Na, Tun, Dha, Dhin, Te, Re).
- Click-free 4 ms fade-in for sustained melodic voices, Shift accent velocity layer, configurable release tail scaling, and bank unloading when switching instruments.
- Zero-permission haptic feedback ticks gated by the vibration setting.
- Dedicated Play Store release workflow (`.github/workflows/release-playstore.yml`), privacy policy (`docs/PRIVACY_POLICY.md`), staged rollout and zero-budget marketing roadmap (`docs/LAUNCH_AND_UPDATE_ROADMAP.md`), decision log, issue templates, and PR template.
- Pure Kotlin unit tests (`TactileBandRulesTest.kt`) covering TTS strings, key maps, Tabla left-handed mirror, round-robin takes, Harmonium C2–C6 coupler resolution, forbidden keys, and Key Guide output.

### Changed
- Replaced visible Home screen `1, 2, 3, 4` number boxes and numeric title prefixes with clean native vector instrument icons (founder-approved update recorded in `CLAUDE.md` Section 6.3 and `DECISION_LOG.md` D-003). Instrument order and `Enter + 1–4` Play Mode switching remain unchanged.
- Upgraded visual theme (light, dark, high-contrast), adaptive launcher icon, and 3-step TalkBack-style onboarding tutorial.
- Navigation drawer is strictly Home-only with exact `Open navigation drawer` label.
- Removed all emojis and stray Unicode symbols from UI code.

### Fixed
- Fixed false "Keyboard Connected" status caused by built-in phone buttons (volume, power, back, virtual keyboards).
- Normalized sharp note names (`#` and `sharp`) between `SetupScreen` and `MainActivity` so tuning to C sharp / F sharp retunes both instruments and the Tanpura drone accurately.
- Wired `AudioFocus`, Bluetooth audio warning, headphone unplug silence (`ACTION_AUDIO_BECOMING_NOISY`), speech ducking for both main audio and companion loops, and `altShortcuts` setting enforcement.
- Fixed stale `extra/CREDITS.txt` header and `CLAUDE.md` Section 9.1 lower-octave map typo (`M , . /` with `N B` gap).
