# TactileBand

**A free, blind-first, all-in-one musical instrument app for Android: Harmonium, Tabla, Piano, and Guitar in one place, playable by touch or by an external QWERTY keyboard.**

TactileBand is built first for blind and low-vision musicians, and welcomes everyone. It is designed to be played, not just looked at: every instrument works with touch, with an external keyboard using the home row (**A S D F G H J K L ;**), and alongside the screen reader the player already uses, such as TalkBack or Jieshuo.

> **Project status:** TactileBand is in active development. There is no public release yet. This README describes the locked product decisions and the intended first release, so that contributors, testers, and the founder are all building the same app. Anything described as planned is not yet shipped, and no download link should be trusted until the founder publishes one in this repository.

## Table of contents

- [Overview](#overview)
- [Locked product principles](#locked-product-principles)
- [Features](#features)
- [Instruments](#instruments)
- [Keyboard summary](#keyboard-summary)
- [Touch playing](#touch-playing)
- [Accessibility](#accessibility)
- [Audio engine and sound assets](#audio-engine-and-sound-assets)
- [Project structure and documentation map](#project-structure-and-documentation-map)
- [Quick start: the mobile-only founder workflow](#quick-start-the-mobile-only-founder-workflow)
- [Building with GitHub Actions](#building-with-github-actions)
- [Roadmap summary](#roadmap-summary)
- [Contributing](#contributing)
- [Support and community](#support-and-community)
- [Privacy](#privacy)
- [License](#license)

## Overview

Many music apps assume the player can see a piano roll, read tiny labels, and tap precise points on glass. TactileBand starts from the opposite assumption: the player's hands, ears, keyboard, and screen reader are the interface.

One Android app contains four instruments that are commonly played together in South Asian and general music practice:

1. **Harmonium** — the melodic and drone foundation.
2. **Tabla** — rhythmic bols for practice and accompaniment.
3. **Piano** — a familiar chromatic keyboard layout.
4. **Guitar** — chords and strumming for accompaniment.

The app is **free**, works **fully offline** after installation, and contains **no advertising, no in-app purchases, no user accounts, and no backend server**. There is nothing to sign up for and nothing to pay for. The interface language is **English**.

TactileBand is founded in Pakistan and developed on a **zero budget, mobile-only workflow**: the founder directs the project from a phone, and builds are produced in the cloud with GitHub Actions rather than on a local computer. That constraint is a design feature, not an apology — it keeps the project honest, lightweight, and reproducible by anyone with a phone and a GitHub account.

## Locked product principles

These decisions are settled. Contributors should treat them as fixed unless the founder explicitly reopens one. They are also recorded for AI assistants and developers in `CLAUDE.md` at the root of the repository.

| Principle | What it means in practice |
| --- | --- |
| Blind-first, not blind-only | Screen-reader and keyboard use are designed first; sighted players get the same app, not a separate one. |
| Free, forever | No price, no ads, no monetization, no paywalled instruments or sounds. |
| No accounts, no backend | No sign-up, no login, no server, no analytics-driven design. The app works offline. |
| Touch **and** external keyboard | Every note playable by touch is also playable from a QWERTY keyboard home row. |
| TalkBack and Jieshuo friendly | The app cooperates with the player's screen reader; it never fights it. |
| Speech only when it helps | Text-to-speech is used for transitions and on-demand help only — never automatically while playing. |
| The player controls their screen reader | The app never force-toggles a screen reader on or off. |
| English interface | All labels, help, and documentation are in English. |
| Zero-budget, mobile-only development | Founder in Pakistan, working from a phone; builds via GitHub Actions. |

## Features

Planned for the first release, in priority order:

- **Four instruments in one app** — Harmonium, Tabla, Piano, and Guitar, switchable without leaving the playing screen.
- **External QWERTY keyboard playing** — home-row keys **A S D F G H J K L ;** as the core playing surface, with the row above for sharps, variants, and secondary sounds (see [Keyboard summary](#keyboard-summary)).
- **Full touch playing** — large, clearly labelled touch targets for every note, bol, and chord, usable with or without a screen reader.
- **Play Mode** — a dedicated mode in which keyboard keys play notes immediately instead of moving screen-reader focus, with a clear spoken entry and exit. Exit Play Mode by pressing **Backspace twice**.
- **On-demand spoken help** — the player can ask at any time which instrument is active, what a key does, or how to leave Play Mode. Help is spoken only when requested.
- **Zero auto-speech while playing** — pressing a note never triggers a spoken note name. The music is the feedback.
- **Offline by design** — all sounds ship inside the app. No streaming, no downloads, no network permission needed for playing.
- **Low-latency audio** — built on Android SoundPool first, with a planned migration path to Oboe if latency or polyphony demands it (see [Audio engine](#audio-engine-and-sound-assets)).
- **No ads, no accounts, no tracking** — nothing interrupts practice and no personal data leaves the device.

Features that are **not** planned, and should not be proposed without a founder decision: subscriptions, advertising, user accounts, cloud sync, social feeds, online lessons marketplace, or any backend service.

## Instruments

### Harmonium

The harmonium is the heart of TactileBand. The home row plays the ascending scale left to right, so a player who knows sargam (Sa Re Ga Ma Pa Dha Ni Sa) can find the notes by position and by ear. The row above provides the komal and tivra variants (sharps and flats). Sustained notes ring while the key or touch target is held, as on a real harmonium, and release cleanly when let go. A drone-friendly layout means the tonic is always under a known finger.

### Tabla

The tabla layout separates the two drums across the hands: the left-hand keys play bayan (bass) bols and the right-hand keys play dayan (treble) bols, mirroring how the drums sit in front of a player. Core bols such as Dha, Dhin, Na, Tin, Ta, and Ge are each on their own key and touch target, so theka patterns can be practised slowly and then at tempo. Combined strokes are played by pressing the two hands' keys together, just as on real drums.

### Piano

The piano uses the same home-row positions as the harmonium, mapped chromatically: home row for the white keys, the row above for the black keys, in the pattern familiar from desktop music software. A player who learns one melodic instrument in TactileBand already knows where the notes are on the other.

### Guitar

The guitar is chord-first, because that is how most accompaniment is played. Keys and touch targets select common open chords, and a dedicated strum action plays the chord with a natural downward strum; repeating the strum keeps rhythm. The goal is sing-along accompaniment that a blind player can run entirely by ear and by key position, without hunting for fret positions on glass.

Exact note, bol, and chord assignments for each instrument are specified in the documentation under `docs/` (see the [documentation map](#project-structure-and-documentation-map)). If this README's summary and the detailed keyboard document ever disagree, the detailed document wins and this README should be corrected.

## Keyboard summary

TactileBand is designed for a standard external QWERTY keyboard connected by Bluetooth or USB. The home row is the main playing surface because the fingers can rest on it and find every key by touch, using the raised bumps on **F** and **J** as landmarks.

### Core layout (all instruments)

| Keys | Role |
| --- | --- |
| **A S D F G H J K L ;** | Main playing row, left to right: ascending notes, bols, or chords depending on the instrument |
| **Q W E R T Y U I O P** | Secondary row: sharps/flats on melodic instruments, variant bols on tabla, chord variations on guitar |
| **Space** | Strum on guitar; sustain or repeat action where the instrument defines one |
| **Backspace, pressed twice** | Exit Play Mode |
| **On-demand help key** (defined in the keyboard document) | Speak current instrument, mode, and key help — only when pressed |

### Per-instrument summary

| Instrument | Home row (A–;) | Upper row (Q–P) | Notes |
| --- | --- | --- | --- |
| Harmonium | Ascending scale, Sa upwards | Komal/tivra variants | Hold to sustain, release to stop |
| Tabla | Bayan bols under the left hand, dayan bols under the right | Variant and combined bols | Press both hands together for combined strokes |
| Piano | White keys, ascending | Black keys | Same positions as harmonium |
| Guitar | Chord selection, left to right | Chord variations | Space strums the selected chord |

### Play Mode

Play Mode exists because a keyboard cannot do two jobs at once: the same key cannot both move screen-reader focus and play a note. When the player enters Play Mode:

- Keys play sounds immediately, with no focus movement and no spoken note names.
- Entering and leaving Play Mode is announced once, by speech, so the player always knows which mode they are in. These transition announcements are the only automatic speech in the app.
- **Pressing Backspace twice exits Play Mode** and returns the keyboard to normal screen-reader navigation. A single Backspace press does not exit, so an accidental tap cannot throw the player out of a performance.
- The app never turns the screen reader itself on or off. Play Mode changes only how TactileBand interprets keys inside its own screen; the player's TalkBack or Jieshuo settings are theirs alone.

## Touch playing

Touch is a first-class way to play, not a fallback. Each instrument presents large targets in a stable order that matches the keyboard layout left to right, so muscle memory transfers between touch and keys. Targets are labelled for screen readers with the note, bol, or chord name; exploring by touch with a screen reader announces the label without sounding the note, and the note sounds on activation, following standard Android accessibility behavior. Nothing important is communicated by colour alone, and layout does not depend on reading small text.

## Accessibility

Accessibility is the product, not a checklist added at the end.

- **Screen readers:** Designed for, and to be tested with, TalkBack and Jieshuo. All controls have meaningful labels, a logical focus order, and headings where they help navigation.
- **Never force-toggle:** TactileBand will never programmatically enable, disable, or restart the player's screen reader, and will never ask the player to turn it off to use the app.
- **Speech discipline:** Text-to-speech speaks only (a) mode transitions, such as entering or leaving Play Mode or switching instrument, and (b) help the player explicitly requests. While notes are being played, there is **zero automatic speech**. Note names are never announced per key press.
- **Keyboard first-class:** Every playing action is reachable from an external keyboard; no gesture is the only way to do anything essential.
- **Touch targets:** Large, spaced, and stable in position across sessions.
- **Display settings respected:** The app follows system font scaling and contrast settings, avoids colour-only meaning, and keeps animation minimal and non-essential.
- **Hearing the result:** Because feedback is musical, sounds are distinct, immediate, and consistent; the same key always makes the same sound on the same instrument.

Accessibility bugs are treated as release-blocking. A feature that a blind player cannot operate is not finished, however well it works on screen.

## Audio engine and sound assets

TactileBand is written in **Kotlin** with **Jetpack Compose** for the interface.

Audio is delivered in two stages:

1. **SoundPool first.** Android's SoundPool is simple, reliable, works fully offline with bundled samples, and is more than fast enough to validate the instruments, layouts, and accessibility model with real players.
2. **Oboe when needed.** If testing shows latency, polyphony, or sustain behavior that SoundPool cannot deliver, the audio layer migrates to Oboe (Google's low-latency audio library) behind the same internal interface, so instruments and layouts do not change when the engine does.

### Sound asset credits

Every sound in TactileBand must have a known origin and a license that permits free redistribution inside the app. Before any public release:

- Each sample's source, author, and license will be recorded in a credits file in this repository.
- Attribution required by a license will be included in the app and in this repository.
- No sample with unclear rights will ship, however good it sounds.

Until that credits file exists, **no claim is made about the origin or licensing of any sound**, and contributors must not add audio files without providing source and license information with the contribution. If you recorded sounds yourself and wish to donate them, say so explicitly in your contribution so the founder can record the permission.

## Project structure and documentation map

The repository is organised so that a person working entirely from a phone can find everything quickly:

| Path | Purpose |
| --- | --- |
| `README.md` | This file: the public overview of the project. |
| `CLAUDE.md` | Working rules and locked decisions for AI assistants and developers. Read before changing anything. |
| `docs/01_PRD.md` | Product Requirements Document: vision, personas, requirements, acceptance criteria. |
| `docs/02_ARCHITECTURE.md` | Native Android architecture: Kotlin, Jetpack Compose, audio, input, TTS, DataStore. |
| `docs/03_UI_UX_SPEC.md` | Screen-by-screen UI/UX and accessibility specification. |
| `docs/04_KEYBOARD_AND_A11Y_SPEC.md` | Physical keyboard mapping, Alt reading commands, TalkBack/Jieshuo safety. |
| `docs/05_AUDIO_ASSETS_SPEC.md` | Audio samples, folder layout, naming, looping, licence attribution. |
| `docs/06_BUILD_AND_CI_CD.md` | Mobile-only GitHub setup, GitHub Actions APK/AAB, Play Store checklist. |
| `docs/07_ROADMAP_AND_TASKS.md` | Phased roadmap and atomic checkbox tasks for AI coding tools. |
| `docs/08_TEST_PLAN.md` | QA, hardware/latency matrix, TalkBack/Jieshuo and blind-musician validation. |
| `app/` | The Android application source (Kotlin / Jetpack Compose). |
| `.github/workflows/` | GitHub Actions build definitions. |

Documentation is written before features are built. If a behavior is not described in `docs/`, it is not yet decided, and the founder should decide it before it is coded.

## Quick start: the mobile-only founder workflow

TactileBand is directed from a phone, with no local computer and no budget. The whole loop — decide, document, build, test, release — is designed to work that way:

1. **Decide and document.** Product decisions are written into the relevant file under `docs/` (or `CLAUDE.md` for locked rules), using the GitHub mobile app or mobile browser. If it is not written down, it does not exist.
2. **Trigger a build.** Start the build workflow from the GitHub mobile app or browser (see [Building with GitHub Actions](#building-with-github-actions)). No local Android Studio, no local SDK.
3. **Download the APK.** When the workflow finishes, download the APK artifact to the phone and install it for testing. (The AAB is produced for store release when the project is ready.)
4. **Test like a player.** Test with TalkBack and with Jieshuo, by touch and with an external keyboard: enter Play Mode, play each instrument, exit with Backspace twice, and request spoken help. Check that no speech interrupts playing.
5. **Report plainly.** Note what works and what does not, in the issue tracker or the relevant document. Accessibility failures block release.
6. **Repeat.** Fix in documentation first, then in code, then rebuild. Small, verified steps beat large untested ones.

Contributors with a computer are welcome to build locally in the usual Android way, but no step of the project may *require* a computer: anything the founder cannot do from a phone must be automated in GitHub Actions or redesigned.

## Building with GitHub Actions

All official builds are produced by **GitHub Actions**, conceptually as follows:

- A workflow run checks out the repository, sets up the Android build environment in the cloud, and builds the app from the committed source. Nothing is built from uncommitted or local-only files.
- Each successful run produces two artifacts: an **APK** for direct installation and testing on a phone, and an **AAB** (Android App Bundle) for eventual store distribution.
- Builds are triggered manually by the founder (and automatically on changes, if and when that is enabled), so a release is always a deliberate act.
- Release signing keys, when the project reaches store release, will be stored only as encrypted GitHub Actions secrets — never in the repository, never in chat, and never shared. Debug/testing builds use standard debug signing.
- The built app itself needs no network: GitHub Actions is how the app is *made*, not something the app *uses*. Once installed, TactileBand plays fully offline.

Exact workflow definitions live in `.github/workflows/`, and the step-by-step release procedure is documented in `docs/06_BUILD_AND_CI_CD.md`.

## Roadmap summary

The roadmap is ordered by player value, not by technical novelty. Detailed planning and the release checklist live in `docs/07_ROADMAP_AND_TASKS.md` and `docs/08_TEST_PLAN.md`.

1. **Foundation** — Documentation (`docs/01`–`08`, `CLAUDE.md`), project skeleton in Kotlin and Jetpack Compose, GitHub Actions build producing an installable APK.
2. **First instrument** — Harmonium with touch and home-row keyboard playing, Play Mode with Backspace-twice exit, transition and on-demand speech only. Tested with TalkBack and Jieshuo.
3. **Full band** — Tabla, Piano, and Guitar added on the same control and accessibility model; instrument switching with spoken confirmation.
4. **Audio quality** — Sample set finalized with full credits; Oboe migration if SoundPool latency or polyphony falls short in real playing.
5. **Player testing** — Structured testing with blind and low-vision musicians; accessibility fixes before any new features.
6. **Release** — Signed AAB, store listing with honest accessibility description, and a direct APK for players who prefer it. Still free, still no ads, still no accounts.

Dates are deliberately not promised here. The founder publishes progress in the repository as each stage is verified.

## Contributing

Contributions are welcome, especially from blind and low-vision musicians, Android developers, and people who record or design instrument sounds.

Before contributing:

1. Read this README, `CLAUDE.md`, and the relevant document in `docs/`. The locked principles above are not up for silent revision in a pull request.
2. Open an issue describing the change and the player problem it solves, before writing code for anything non-trivial.
3. Keep the app free, offline, account-free, and ad-free. Proposals that add monetization, tracking, or a backend will be declined unless the founder has explicitly reopened that decision.
4. Test accessibility, not just visuals: operate your change with TalkBack or Jieshuo, by touch and by external keyboard, and say in your pull request how you tested it.
5. Respect the speech rules: no automatic speech while playing, no per-note announcements, and never force-toggle a screen reader.
6. For sound contributions, include the source, author, and license of every sample, or an explicit statement that you recorded it and donate it for free use in TactileBand.
7. Write documentation and interface text in clear, plain English.

Bug reports are most useful when they state: the instrument and mode (including whether Play Mode was active), the screen reader used (TalkBack, Jieshuo, or none), input method (touch or external keyboard), what you did, what you expected to hear, and what actually happened.

## Support and community

TactileBand is a small, founder-led, zero-budget project, so support is community-based and best-effort:

- **Questions, ideas, and bug reports** belong in this repository's issue tracker once the repository is public. Search existing issues before opening a new one.
- **Accessibility reports** from blind and low-vision players are the most valuable feedback the project can receive and will be prioritised.
- **Announcements** (first release, download links, testing invitations) will be made by the founder in this repository. Until then, there is no official download, group, or channel — please do not trust links claiming otherwise.
- **No paid support, no donations required.** The app is free; helping another player learn it is the best contribution.

Community conduct is simple: be respectful, describe problems precisely, assume good faith, and remember that many participants are reading by screen reader — write clearly, avoid image-only information, and describe any image you share.

## Privacy

TactileBand collects no personal data. There are no accounts, no analytics, no advertising identifiers, and no backend to send anything to. Playing the app requires no network connection and no permissions beyond what Android needs to play sound and read the keyboard you connect. If a future version ever needs a permission, the reason will be documented in `docs/` and in the release notes before it ships.

## License

> **License: to be chosen by the founder.**
>
> No license has been selected for TactileBand yet, and this placeholder is deliberate. Until the founder adds a `LICENSE` file to this repository, do not assume permission to copy, modify, or redistribute the code or sound assets beyond viewing this repository and submitting contributions for the founder's review. When a license is chosen, this section will name it and link to the full text, and sound-asset credits will be recorded as described under [Sound asset credits](#sound-asset-credits).

---

*TactileBand — four instruments, one keyboard, no barriers. Free for every player, blind-first by design.*
