# TactileBand — Product Requirements Document (PRD)

| Field | Detail |
|---|---|
| Product | TactileBand |
| Document | 01_PRD.md — Production-grade Product Requirements Document |
| Version | 1.0 |
| Status | Locked for v1 build, except the founder-only open decisions in Section 20 |
| Date | 25 December 2026 |
| Platform | Android only for v1 |
| Audience | Blind-first, international, English-language v1 |
| Business model | Free community product. No monetization. |
| Founder constraint | $0 budget, mobile-only development workflow, builds through GitHub Actions |

---

## 1. Locked Decisions

The following decisions are locked for v1. They must not be changed by a designer, developer, contributor, or AI agent without explicit founder approval recorded in a new version of this PRD.

| # | Locked decision |
|---|---|
| L-01 | TactileBand is a **free community, blind-first, all-in-one Android music instrument app**. |
| L-02 | V1 contains exactly four instruments: **Harmonium, Tabla, Piano, and Guitar**. |
| L-03 | The primary playing method is an **external QWERTY keyboard**, centred on the tactile home row: **ASDF** under the left hand and **JKL;** under the right hand, with G and H as the bridge between the hands. |
| L-04 | A **touch fallback** is required for users without an external keyboard. Touch must never be the only way to play. |
| L-05 | The app must work with **TalkBack and Jieshuo** for all navigation outside Play Mode. |
| L-06 | V1 language is **English, for an international audience**. No region-locked content, pricing, or assumptions. |
| L-07 | There is **no monetization, no advertising, no accounts, no paywall, and no backend** in v1. |
| L-08 | Technology: **Kotlin with Jetpack Compose**. Audio starts with **SoundPool** and has a defined migration path to **Oboe** when latency or polyphony requires it. |
| L-09 | App text-to-speech (TTS) is used **only on transitions and on explicit user demand** through Alt+I / Alt+S / Alt+O / Alt+T / Alt+L / Alt+R / Alt+H. |
| L-10 | There is **zero auto-TTS while playing**. Pressing a note, bol, or chord must never cause speech. |
| L-11 | The app must **never force-toggle a screen reader**. It may only instruct the user; the user suspends and resumes TalkBack or Jieshuo themselves. |
| L-12 | The Start and Exit TTS phrases in Section 10.4 and Section 10.5 must be used **exactly, word for word**. |
| L-13 | Home has a **hamburger button at the top-right**, a **status area below the header**, and a **numbered instrument list below the status area**. |
| L-14 | The navigation drawer order is exactly: **Home, Settings, Keyboard Check, Key Guide, About & Credits**. |
| L-15 | Per-instrument **Setup is remembered** between sessions. |
| L-16 | The founder has a **$0 budget** and works **mobile-only**. Builds, tests, and release artifacts run through **GitHub Actions**. No step in the v1 plan may require a paid tool, a paid service, or a desktop computer. |

### 1.1 Exact locked TTS phrases

Start Play Mode phrase, spoken exactly:

> "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."

Exit Play Mode phrase, spoken exactly:

> "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."

These phrases must not be shortened, reworded, localised, or "improved" in v1. Any change requires a PRD version change approved by the founder.

---

## 2. Vision

### 2.1 Vision statement

TactileBand lets a blind musician pick up an ordinary external QWERTY keyboard, rest their fingers on the home row they already know from typing, and immediately play harmonium, tabla, piano, or guitar — free, offline, with no account, no ads, and no visual setup — on an Android phone they already own.

### 2.2 Problem

1. Most music apps are visual first. Keys, pads, and sliders are drawn for eyes, labelled poorly or not at all for screen readers, and unusable at playing speed.
2. Screen readers and instruments fight each other. With TalkBack or Jieshuo running, key presses and touches are intercepted for navigation; with the screen reader off, most apps give the blind user no orientation, no confirmation, and no safe way back.
3. Real instruments are expensive, heavy, and hard to maintain. A harmonium, tabla pair, piano, and guitar together are out of reach for many blind learners, especially students.
4. Existing keyboard-instrument apps assume a sighted user with a desktop computer, a paid licence, an account, or an internet connection.
5. South Asian instruments (harmonium, tabla, sargam) and Western instruments (piano, guitar) almost never live in one accessible app, so a learner who moves between qawwali, bhajan, church, school, or band music must learn several inaccessible tools.

### 2.3 Solution in one paragraph

TactileBand turns the tactile home row of any external QWERTY keyboard into a musical keyboard. ASDF and JKL; are the anchors the fingers already find by the raised bumps on F and J. The same pitch layout plays harmonium, piano, and guitar notes, so learning transfers between instruments; tabla maps the same fingers to bols. Navigation is fully screen-reader accessible. When the user enters Play Mode, the app speaks one clear instruction, the user suspends their own screen reader, and from then on every key press is music only — no speech, no interruptions — until the user exits and the app speaks one clear instruction to turn the screen reader back on. Touch zones mirror the keyboard for users without one. Everything works offline, free, with no account.

### 2.4 Product principles

1. **Blind-first, not blind-also.** If a flow only works visually, it does not ship.
2. **Fingers before eyes.** The home row is the interface. The screen supports the keyboard, never the reverse.
3. **Silence while playing.** Music is the feedback. Speech happens only at transitions or when the user explicitly asks for it with an Alt shortcut.
4. **The user controls their screen reader.** The app instructs; it never toggles, suspends, or resumes TalkBack or Jieshuo itself.
5. **Free means free.** No ads, no paywall, no "pro" tier, no account wall, no data collection as a hidden price.
6. **Offline is the default.** A village, a bus, a power cut, or no data plan must not stop practice.
7. **One layout, four instruments.** Skill learned on one instrument must transfer to the others.
8. **Honest limits.** Where Android, Bluetooth, or a cheap keyboard adds latency or drops keys, the app says so plainly instead of pretending.

---

## 3. Personas

### 3.1 Primary persona — Blind harmonium learner

- Blind since birth or early childhood; fluent TalkBack user on a mid-range Android phone.
- Learns harmonium and sargam (Sa Re Ga Ma Pa Dha Ni) for devotional, folk, or film music; may also sing.
- Cannot afford or maintain a physical harmonium; has, or can borrow, a low-cost Bluetooth or USB keyboard.
- Needs: instant Sa-based layout, drone support, transpose to their singing pitch, zero speech while playing, a safe and predictable way in and out of Play Mode.
- Success for them: "I pressed A and heard Sa. I played a full song without anyone's help."

### 3.2 Primary persona — Blind multi-instrument student

- Blind school or college student, possibly a Jieshuo user, learning piano or guitar for school, church, or a band, and curious about tabla rhythm.
- Types on a QWERTY keyboard daily, so ASDF/JKL; is already muscle memory.
- Needs: Western note names alongside sargam, chords on guitar, tabla theka patterns to practise against, English interface that works in any country.
- Success for them: "The same fingers play piano in class and harmonium at home."

### 3.3 Secondary persona — Low-vision musician

- Uses magnification, large text, high contrast, and sometimes TalkBack; may play by touch on a large screen.
- Needs: large touch targets, 200% font scaling without breakage, contrast that does not rely on colour alone, visible focus and pressed states.
- Success for them: "I can see which key is pressed and read every label."

### 3.4 Secondary persona — Sighted teacher, family member, or friend

- Sets up the phone and keyboard with the blind musician, demonstrates, or plays along.
- Needs: a clear visual layout that matches what the blind user hears, a Key Guide they can read aloud, Keyboard Check to prove a keyboard works.
- Success for them: "I can see exactly what they hear, and I never have to take the phone away to fix a screen."

### 3.5 Secondary persona — Blind musician without an external keyboard

- Has only the phone touchscreen today; a keyboard may come later.
- Needs: touch fallback with large zones, multi-touch chords, haptic confirmation, and the same Play Mode safety flow.
- Success for them: "I could start today, and my touch practice transfers to the keyboard later."

### 3.6 Non-personas for v1

- Professional studio producers needing MIDI recording, DAW features, or sample libraries.
- Users needing notation editing, sheet-music scanning, or exam syllabus content.
- Anyone requiring an account, cloud sync, or social features. These are explicitly out of scope (Section 6.3).

---

## 4. Goals and Non-Goals

### 4.1 Goals

| # | Goal |
|---|---|
| G-01 | A blind user can go from opening the app to hearing their first correct note, unaided, in under two minutes on first run and under 30 seconds on later runs. |
| G-02 | All four instruments are genuinely playable at musical speed from the external QWERTY home row, including chords and fast repeated notes within the limits of the keyboard hardware. |
| G-03 | Every non-playing screen is fully operable with TalkBack and with Jieshuo, in a logical focus order, with no unlabelled controls. |
| G-04 | Entering and exiting Play Mode is safe, predictable, and reversible at all times, with the exact locked TTS phrases and no forced screen-reader toggling. |
| G-05 | The app is 100% usable offline, free, and account-free, forever, for every v1 feature. |
| G-06 | Touch fallback is a real playing method, not a demo: large zones, multi-touch, same pitches and bols as the keyboard. |
| G-07 | The whole product can be built, tested, and released by a $0, mobile-only founder using GitHub Actions and community testers. |
| G-08 | Setup choices are remembered per instrument, so a musician's Sa, octave, tempo, and volumes are exactly as they left them. |

### 4.2 Non-goals

| # | Non-goal |
|---|---|
| NG-01 | No monetization of any kind: no ads, in-app purchases, subscriptions, paywall, paid tiers, or donation prompts inside the app. |
| NG-02 | No accounts, sign-in, profiles, cloud sync, or backend servers. |
| NG-03 | No recording studio, DAW, MIDI export, sheet music, or song library in v1. |
| NG-04 | No automatic screen-reader control. The app never turns TalkBack or Jieshuo on or off. |
| NG-05 | No speech during playing except the user's explicit Alt-shortcut requests. |
| NG-06 | No iOS, desktop, or web version in v1. |
| NG-07 | No social network, chat, leaderboard, or sharing feed. |
| NG-08 | No claim of being a replacement for a physical instrument or a teacher. TactileBand is a practice and performance companion. |

---

## 5. Scope

### 5.1 In scope for v1

1. Splash screen.
2. First-run onboarding (skippable, replayable from About & Credits or Settings).
3. Home screen: title, hamburger top-right, status area, numbered list of four instruments.
4. Navigation drawer in the exact locked order: Home, Settings, Keyboard Check, Key Guide, About & Credits.
5. Four playable instruments: Harmonium, Tabla, Piano, Guitar (note mode and chord mode).
6. External QWERTY keyboard playing: Bluetooth and USB (OTG/wired), home-row centred mapping in Section 11.
7. Touch fallback playing for all four instruments, multi-touch.
8. Per-instrument Setup screens with remembered settings.
9. Global Settings screen.
10. Keyboard Check screen.
11. Key Guide screen covering all instruments and all shortcuts.
12. About & Credits screen, including licences, privacy statement, and version.
13. Play Mode with the exact Start/Exit TTS flow, Alt-shortcut on-demand speech, and zero auto-TTS while playing.
14. TalkBack and Jieshuo support for all navigation.
15. Full offline operation; no internet permission required for core use.
16. GitHub Actions build, test, lint, and signed release artifact pipeline operable from a mobile phone.

### 5.2 Out of scope for v1 (candidates for later versions, not promised)

1. Recording, playback of performances, and audio export.
2. Song lessons, notation, sargam tutorials, or practice exercises.
3. Additional instruments (tanpura as a standalone instrument, bansuri, violin, drums, etc.). A simple drone inside Harmonium is in scope; a standalone tanpura app section is not.
4. MIDI keyboard input, MIDI output, and external audio interfaces.
5. Other languages and right-to-left layouts. V1 is English international; the architecture must not hard-code strings in a way that blocks later localisation.
6. iOS or other platforms.
7. Cloud backup, sync, accounts, or any backend.
8. Monetization of any kind, including optional donations inside the app.

### 5.3 Explicitly never in scope without a new PRD

1. Advertising or data sale.
2. Paywalling any of the four v1 instruments.
3. Force-toggling the user's screen reader.
4. Auto-TTS note announcements while playing.

---

## 6. User Stories

### 6.1 Discovery and first run

- US-01: As a blind user opening TactileBand for the first time, I want a short spoken and readable onboarding that tells me I need an external QWERTY keyboard for the best experience, that touch also works, and how Play Mode and my screen reader work together, so that I am not surprised or stranded later.
- US-02: As a returning user, I want onboarding to never block me again, and to be replayable only when I ask for it.
- US-03: As a low-vision user, I want large text, strong contrast, and visible focus from the first screen, without hunting through settings.

### 6.2 Home and navigation

- US-04: As a TalkBack or Jieshuo user, I want Home to present a short numbered list — 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar — so I can choose by swipe, by touch, or by pressing the number key.
- US-05: As any user, I want a status area on Home that tells me whether an external keyboard is connected and which instrument I played last, so I know I am ready before I start.
- US-06: As any user, I want the hamburger menu at the top-right to always contain Home, Settings, Keyboard Check, Key Guide, and About & Credits in that order, so the menu is predictable every time.

### 6.3 Setup and Play Mode

- US-07: As a harmonium player, I want to set my Sa (root pitch), octave, volume, and drone in Setup, and have the app remember them next time.
- US-08: As a tabla player, I want to choose a tala and tempo in Setup, hear the tempo confirmed, and have it remembered.
- US-09: As a blind player, I want entering Play Mode to speak one clear instruction about suspending my screen reader, and then leave me in silence with my instrument until I choose to exit.
- US-10: As a blind player, I want exiting Play Mode to be one obvious action (Esc, or the large on-screen Exit control) that speaks one clear instruction to turn my screen reader back on and returns focus to where I was.
- US-11: As a player who forgets a setting mid-song, I want Alt shortcuts that tell me, only when I ask, my instrument, scale/Sa, octave, tempo/drone state, last note, or a short help summary.
- US-12: As a player, I want note presses to never trigger speech, so my music is never talked over.

### 6.4 Playing

- US-13: As a harmonium player, I want A S D F G H J K L ; to play Sa Re Ga Ma Pa Dha Ni Sa' Re' Ga' with sustained reed sound while I hold the key, and the row above for komal and tivra notes.
- US-14: As a piano player, I want the same fingers to play the same pitches with piano sound, sustain pedal on Space, and chords when I press several keys together.
- US-15: As a guitar player, I want a note mode using the same layout, and a chord mode where home-row keys play full chords I can strum.
- US-16: As a tabla player, I want home-row keys to play clear bols (Ge, Ke, Na, Tin, Tun, Ta, Ti, Dha, Dhin) and a theka pattern I can start, stop, and change tempo.
- US-17: As a touch-only user, I want large touch zones in the same left-to-right order as the keyboard, with multi-touch for chords, so I can play without a keyboard today.
- US-18: As any player, I want fast repeated notes and held notes to behave musically: no stuck notes, no machine-gun retriggering from key repeat, and clean release.

### 6.5 Support screens

- US-19: As a user with a new or borrowed keyboard, I want Keyboard Check to confirm each key I press by name, so I know the keyboard, its layout, and its connection are good before I perform.
- US-20: As a learner, I want a Key Guide I can read with my screen reader, instrument by instrument, including every Alt shortcut.
- US-21: As a community user, I want About & Credits to tell me honestly that the app is free, collects no data, works offline, and who made the sounds and software it uses.
- US-22: As a user who changed phones or lent my phone to someone, I want Settings to let me adjust speech rate, haptics, touch layout, and reset everything to defaults without an account.


---

## 7. Functional Requirements

Requirements are numbered and testable. "Must" means required for v1 release. Each requirement should map to at least one automated test, manual test case, or acceptance check in Section 15.

### 7.1 App launch and onboarding

- FR-01: The app must show a Splash screen with the TactileBand name and a simple, high-contrast mark for no longer than needed to initialise audio and settings, with a hard maximum of 2 seconds before Home or Onboarding is usable.
- FR-02: On first run only, the app must present Onboarding after Splash. On later runs it must go directly to Home.
- FR-03: Onboarding must be skippable at every step, completable with TalkBack, Jieshuo, touch, and external keyboard (arrow keys + Enter, and number keys where choices are numbered).
- FR-04: Onboarding must explain, in plain English: (a) external QWERTY keyboard recommended, touch fallback available; (b) ASDF/JKL; home-row idea; (c) Play Mode requires the user to suspend their own screen reader and the app will never do it for them; (d) how to exit Play Mode; (e) the app is free, offline, and needs no account.
- FR-05: Onboarding completion or skipping must be remembered. Onboarding must be replayable from Settings and from About & Credits.
- FR-06: The app must never request an account, email, phone number, or payment at any point, including onboarding.

### 7.2 Home

- FR-07: Home must show, top to bottom: app title and hamburger button at the **top-right**; a **status area below the header**; a **numbered instrument list below the status area**.
- FR-08: The numbered list must be exactly: 1. Harmonium, 2. Tabla, 3. Piano, 4. Guitar. Each item must show and announce its number, name, and a one-line description (for example, "1. Harmonium. Sa Re Ga Ma on the home row.").
- FR-09: The status area must announce and display: external keyboard connected or not connected; last-played instrument if any; and, if no keyboard is connected, a plain hint that touch playing is available and a keyboard can be connected at any time.
- FR-10: Selecting an instrument by touch, screen-reader activation, number key 1–4, or arrow keys + Enter must open that instrument's Setup screen.
- FR-11: Home must remain fully usable if no keyboard is connected, if TTS is unavailable, and if the device is offline or in aeroplane mode.

### 7.3 Navigation drawer

- FR-12: The hamburger button must open a navigation drawer from any main screen (Home, Settings, Keyboard Check, Key Guide, About & Credits, and Setup).
- FR-13: Drawer items must appear in exactly this order: **Home, Settings, Keyboard Check, Key Guide, About & Credits**. No additional items in v1.
- FR-14: The drawer must be fully operable with TalkBack and Jieshuo: each item labelled, current screen indicated in text (not colour alone), focus moves into the drawer on open and returns to the hamburger button on close.
- FR-15: The drawer must not be available inside Play Mode. In Play Mode, Esc (or the on-screen Exit control) is the way out.

### 7.4 Settings (global)

- FR-16: Settings must include: app TTS speech rate; app TTS pitch; app TTS volume relative to instrument volume; haptic feedback on/off; touch zone labels shown/hidden; touch layout size (standard/large); audio latency mode (Low latency / Balanced, with a plain-English explanation); keep-screen-awake during Play Mode on/off (default on); replay onboarding; reset all settings and setups to defaults (with confirmation).
- FR-17: Every Settings change must take effect immediately, be remembered, and be confirmable by ear (for example, a "Test speech" button that speaks a short sample sentence on demand).
- FR-18: Settings must contain no account, payment, advertising, or tracking controls, because none exist.

### 7.5 Setup (per instrument, remembered)

- FR-19: Each instrument must have a Setup screen reached from Home, containing only settings relevant to that instrument, plus a large **Start Play Mode** button and a **Key Guide for this instrument** link.
- FR-20: Setup choices must be saved automatically per instrument and restored exactly on next visit and after app restart, with no account and no network.
- FR-21: Harmonium Setup: Sa/root pitch (C to B, default C), octave, volume, drone (tanpura-style Sa–Pa) on/off and drone volume, reverb amount, sustain behaviour.
- FR-22: Tabla Setup: tala selection (Keherva 8-beat, Dadra 6-beat, Teen Taal 16-beat), tempo in BPM (60–180, default 100), theka volume, bol volume, Sa/root pitch for tuned bols.
- FR-23: Piano Setup: octave, volume, reverb amount, sustain pedal behaviour (Space held / Space toggles).
- FR-24: Guitar Setup: mode (Note / Chord), octave for note mode, volume, reverb amount, chord set root key for chord mode.
- FR-25: Setup screens must announce current values as adjustable controls with clear labels and values (for example, "Sa, C. Adjustable."), operable by screen reader, touch, and keyboard arrows.
- FR-26: Changing Sa, octave, tala, or tempo in Setup may play a short preview sound only when the user activates a clearly labelled Preview button. Changing a value must not unexpectedly blast sound.

### 7.6 Play Mode (general)

- FR-27: Play Mode is a dedicated full-screen state for one instrument. Entering it follows the exact flow in Section 10.4; exiting follows Section 10.5.
- FR-28: In Play Mode, external keyboard key presses must play notes, bols, or chords according to Section 11, with no screen-reader interception assumed and no app speech except on-demand Alt shortcuts.
- FR-29: In Play Mode, touch zones for the current instrument must be active simultaneously with the keyboard, so a user can mix both.
- FR-30: Play Mode must show, for sighted and low-vision users: instrument name, current Sa/octave or tala/tempo, a visual pressed-state for each key/zone, and a large Exit control. Visual state must never be the only feedback.
- FR-31: Pressing Esc on the external keyboard, activating the on-screen Exit control, or using the system Back action must exit Play Mode safely, stop all sounding notes and patterns, and speak the exact Exit phrase.
- FR-32: If the external keyboard disconnects during Play Mode, playing by touch must continue without a crash or stuck notes, and reconnecting the keyboard must resume keyboard playing without restarting the app.
- FR-33: If a phone call, alarm, or other app takes audio focus, TactileBand must stop or duck sound cleanly, never leave a stuck note, and return to a predictable state afterwards.
- FR-34: Key repeat from holding a key must not retrigger notes. One physical press equals one note-on; release equals note-off (for sustained instruments).
- FR-35: The app must handle at least 10 simultaneous keyboard notes and at least 5 simultaneous touch points, subject to hardware limits, without crashing or dropping the whole chord. Hardware rollover limits must be documented honestly in Key Guide.

### 7.7 Instruments

- FR-36: **Harmonium** must produce a sustained reed-like tone for as long as a key or touch zone is held, with gentle attack and release, polyphonic chords, optional Sa–Pa drone, transpose by Sa, and octave shift.
- FR-37: **Tabla** must produce distinct, named bols for each mapped key (Section 11.4), support fast repeated bols, and provide start/stop theka patterns for Keherva, Dadra, and Teen Taal at adjustable tempo.
- FR-38: **Piano** must produce a decaying piano tone per press, support chords, octave shift, and a sustain pedal (Space) that lets notes ring after release.
- FR-39: **Guitar Note mode** must produce a plucked string tone per press using the shared pitch layout. **Guitar Chord mode** must play full strummed chords from home-row keys (Section 11.5), with a strum control and major/minor variation.
- FR-40: All pitched instruments must share the same pitch layout (Section 11.2) so muscle memory transfers. Tabla is the only exception, because bols are not pitches.
- FR-41: Every instrument must have a master volume control reachable in Setup and adjustable in Play Mode with the device volume keys and with the keyboard volume shortcuts in Section 11.6.

### 7.8 Keyboard Check

- FR-42: Keyboard Check must report whether an external keyboard is currently connected, and update live when one connects or disconnects.
- FR-43: In Keyboard Check, pressing any key must display and make available to the screen reader the key name (for example, "A", "Semicolon", "Space", "Escape", "Alt plus H"), and confirm the home-row anchors ASDF and JKL; individually as they are pressed.
- FR-44: Keyboard Check must include a guided check: "Press A, S, D, F" then "Press J, K, L, semicolon", marking each as done in text, with a clear pass message when all eight are received.
- FR-45: Keyboard Check must warn in plain English if key events suggest a non-QWERTY layout, and explain that TactileBand v1 expects QWERTY letter positions.
- FR-46: Keyboard Check must not play instrument sounds and must not require entering Play Mode or suspending the screen reader. It is a navigation screen, fully screen-reader accessible. Where a screen reader intercepts a key, the screen must say so honestly and suggest the touch alternative for checking connection status.

### 7.9 Key Guide

- FR-47: Key Guide must contain, as screen-reader-navigable headings and lists: the shared pitch layout, each instrument's mapping, tabla bols, guitar chords, all Alt shortcuts, octave/volume/tempo controls, Play Mode entry and exit, and hardware limits (rollover, Bluetooth latency).
- FR-48: Key Guide content must match the implemented mappings exactly. It is generated or checked against the same mapping definitions the instruments use, so guide and behaviour cannot drift apart.
- FR-49: Key Guide must be reachable from the drawer and from each instrument's Setup screen (opening at that instrument's section).

### 7.10 About & Credits

- FR-50: About & Credits must state: what TactileBand is; that it is free with no ads, accounts, paywall, or backend; that it works offline and collects no personal data; app version; founder/community credit line (wording is a founder-only decision, Section 20); licences and credits for every sample, soundfont, font, and library used; replay onboarding; and how to report a problem (route is a founder-only decision, Section 20).
- FR-51: About & Credits must not contain donation, purchase, or advertising links.

### 7.11 Speech (app TTS)

- FR-52: App TTS must speak only: (a) the exact Start phrase on entering Play Mode; (b) the exact Exit phrase on exiting Play Mode; (c) answers to explicit Alt+I/S/O/T/L/R/H requests; (d) the Settings "Test speech" sample when activated; (e) onboarding narration only if the user explicitly enables it and the screen reader is not already speaking the same content. Default: rely on the user's screen reader for navigation; do not double-speak.
- FR-53: Note, bol, chord, tempo-change, and pattern events must never trigger TTS.
- FR-54: Alt-shortcut speech must duck instrument audio briefly rather than stopping a held note permanently, and must be cancellable by pressing Esc or another Alt shortcut.
- FR-55: If device TTS is unavailable or fails, the app must still function: Start/Exit instructions must also be shown as large on-screen text, and Play Mode entry/exit must remain possible by touch and keyboard.

### 7.12 Data and privacy behaviour

- FR-56: The app must store only local preferences (settings, per-instrument setup, onboarding state, last instrument) on the device.
- FR-57: The app must not collect, transmit, or sell personal data, usage analytics, or recordings. V1 contains no analytics SDK and no advertising SDK.
- FR-58: The app must not require the internet permission for any v1 feature. If a future feature ever needs it, that requires a new PRD version.
- FR-59: Uninstalling the app must remove its local data through normal Android behaviour; there is no server copy to delete because there is no server.

---

## 8. Non-Functional Requirements

### 8.1 Performance and audio latency

- NFR-01: Key-down to audible sound latency target: **under 30 ms** on a mid-range Android device with a wired/USB keyboard; **under 50 ms at the 95th percentile** is the v1 acceptance ceiling. Bluetooth keyboard and Bluetooth headphone latency is additional, hardware-dependent, and must be disclosed in Key Guide with a recommendation for wired/USB for performance.
- NFR-02: SoundPool is the v1 audio engine. All samples for the current instrument must be preloaded before Play Mode becomes playable; entering Play Mode must not stutter while samples load. If SoundPool cannot meet NFR-01 or polyphony needs on target devices, migrate the audio engine to Oboe behind the same instrument interface, without changing mappings, UI, or user data.
- NFR-03: Polyphony: at least 16 simultaneous voices across notes, drone, and theka, with oldest-voice stealing that never cuts the most recent note.
- NFR-04: Audio quality: samples at 44.1 kHz or 48 kHz, normalised loudness across instruments so switching instruments does not cause a volume jump, no clipping at maximum volume with a full chord.
- NFR-05: Cold start to usable Home: under 3 seconds on a mid-range device. Splash must never be a fake delay.
- NFR-06: The app must not drain battery abnormally: no background services, no wake locks except optional keep-screen-awake in Play Mode, and audio stops when Play Mode exits or the app is backgrounded.

### 8.2 Reliability

- NFR-07: Crash-free sessions target: at least 99.5% in community testing before release. No known crash in Play Mode entry, exit, keyboard connect/disconnect, or rotation.
- NFR-08: No stuck notes under any tested condition: key release, keyboard disconnect, touch cancel, audio-focus loss, screen lock, or app backgrounding must all silence or correctly release voices.
- NFR-09: Settings and setup data must survive app updates and device restarts, and corrupted preference data must fall back to defaults rather than crash.

### 8.3 Compatibility

- NFR-10: Android version support: minimum Android 8.0 (API 26) unless the founder decides otherwise (Section 20); target the current Android release at build time.
- NFR-11: Must work on phones and tablets, portrait and landscape, with external Bluetooth keyboards, USB-OTG wired keyboards, and no keyboard (touch only).
- NFR-12: Must work with TalkBack and Jieshuo. A release is blocked if a core flow (onboarding, Home, drawer, Setup, Start, Exit, Settings, Keyboard Check, Key Guide, About & Credits) cannot be completed with either screen reader.
- NFR-13: Install size target: under 80 MB including all samples, so the app fits low-storage phones and can be shared as an APK file in low-bandwidth conditions.

### 8.4 Accessibility (summary; full requirements in Section 12)

- NFR-14: All touch targets at least 48 dp, with Play Mode touch zones and the Exit control substantially larger.
- NFR-15: Text must scale to 200% system font size without clipping essential content or hiding controls.
- NFR-16: Colour contrast at least WCAG AA (4.5:1 for normal text) in the default theme; meaning never conveyed by colour alone.

### 8.5 Maintainability and founder workflow

- NFR-17: Kotlin + Jetpack Compose, single-module or small multi-module structure that a contributor can understand from the README alone.
- NFR-18: Every push and pull request builds and runs unit tests and lint through GitHub Actions at $0 cost. A signed release APK/AAB artifact is produced by GitHub Actions only; no local desktop build is required at any step.
- NFR-19: No paid dependency, service, font, sample, or tool may be introduced. Every third-party asset must have a licence compatible with free community distribution, recorded in About & Credits.
- NFR-20: All user-facing strings live in string resources (English v1), never hard-coded in UI logic, to keep later localisation possible.

### 8.6 Security and privacy

- NFR-21: No accounts, no backend, no analytics, no ads SDK, no unnecessary permissions. Expected permissions are limited to vibration (haptics, optional) and, only if required by the platform for Bluetooth keyboard status, the minimum Bluetooth-related permission with a plain-English explanation. The app must not request microphone, contacts, location, storage, or internet permission in v1.
- NFR-22: Release signing keys are stored only as GitHub Actions secrets under founder control, never committed to the repository.

---

## 9. Information Architecture and Screen Flow

### 9.1 Screen list

1. Splash
2. Onboarding (first run; replayable)
3. Home
4. Navigation Drawer (overlay; exact order: Home, Settings, Keyboard Check, Key Guide, About & Credits)
5. Settings
6. Setup — Harmonium / Tabla / Piano / Guitar (one pattern, four contents)
7. Play Mode — Harmonium / Tabla / Piano / Guitar (one pattern, four contents)
8. Keyboard Check
9. Key Guide
10. About & Credits

### 9.2 Primary flow

Splash → (first run) Onboarding → Home → choose instrument from numbered list → Setup (remembered) → Start Play Mode → user suspends screen reader → Play Mode (music only, Alt shortcuts on demand) → Esc / Exit → exact Exit phrase → back to Setup or Home with focus restored → user resumes screen reader.

### 9.3 Secondary flows

- Home → hamburger (top-right) → Drawer → Settings / Keyboard Check / Key Guide / About & Credits → Back → Home with focus restored.
- Setup → Key Guide for this instrument → Back → Setup.
- Settings → Replay onboarding → Onboarding → Home.
- Any main screen → hamburger → Drawer → Home.

### 9.4 Navigation rules

- Back always goes to the previous screen and restores screen-reader focus to the control that opened it, except in Play Mode where Back exits Play Mode with the exact Exit phrase.
- No screen may trap the user: every screen has a labelled way back that works with screen reader, touch, and keyboard.
- Deep links, notifications, and widgets are out of scope for v1.


---

## 10. Screen Specifications and Acceptance Criteria

Acceptance criteria are written so a tester with TalkBack or Jieshuo, a keyboard, and a phone can pass or fail each screen without guessing.

### 10.1 Splash

- Shows TactileBand name and mark, high contrast, no animation that delays entry; respects reduced-motion settings.
- Acceptance: (a) Splash is visible for at most 2 seconds; (b) screen reader announces "TactileBand" once, without repeating; (c) first run proceeds to Onboarding, later runs to Home; (d) no account, ad, or permission prompt appears.

### 10.2 Onboarding

- Short sequence (target: 4–5 steps): Welcome and free/offline promise; keyboard recommended, touch fallback; home-row ASDF/JKL; idea; Play Mode and screen-reader suspension explained honestly, including that the app never toggles the screen reader; exit method and Alt+H help.
- Each step: heading, short plain-English text, Next button, Skip button. Final step: "Start" button to Home.
- Acceptance: (a) completable start-to-finish with TalkBack alone, with Jieshuo alone, with touch alone, and with keyboard alone; (b) Skip works on every step and lands on Home; (c) onboarding never reappears uninvited after completion or skipping; (d) replay from Settings and About & Credits works; (e) no step asks for personal data, payment, or permissions.

### 10.3 Home

- Header: "TactileBand" title; hamburger button top-right, labelled "Menu".
- Status area below header: keyboard connected/not connected; last instrument if any; touch hint if no keyboard.
- Numbered list below status: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar, each with number, name, one-line description.
- Acceptance: (a) focus order is title, Menu, status, then items 1–4 in order; (b) number keys 1–4, arrows + Enter, touch, and screen-reader activation all open the correct Setup; (c) status updates within 2 seconds of keyboard connect/disconnect; (d) Home is fully usable with no keyboard, offline, and at 200% font size; (e) drawer order from Home is exactly Home, Settings, Keyboard Check, Key Guide, About & Credits.

### 10.4 Setup and Start Play Mode transition

- Setup shows the instrument name as heading, its remembered controls (Section 7.5), a Preview button where relevant, a Key Guide link, and a large Start Play Mode button.
- Start flow, exactly:
  1. User activates **Start Play Mode**.
  2. The app shows a large-text instruction screen and speaks, exactly: "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."
  3. The screen offers two large controls: **"I am ready — enter Play Mode"** and **Cancel**. The user suspends TalkBack or Jieshuo themselves, then activates Ready by touch or by pressing Enter on the external keyboard.
  4. Play Mode begins. From this moment there is zero auto-TTS. Only Alt-shortcut requests speak.
- The app must never force-toggle, suspend, or resume the screen reader at any point in this flow. It may detect and display whether a screen reader appears active, as advice only, and must still allow entry (for touch-only and low-vision users who keep their screen reader on).
- Acceptance: (a) the spoken Start phrase matches Section 1.1 word for word; (b) the same instruction is visible as large text; (c) Cancel returns to Setup with focus on Start Play Mode and no speech beyond normal screen-reader navigation; (d) Ready works by touch and by Enter; (e) after entry, pressing notes produces music and no speech; (f) setup values shown are exactly the remembered values from the last session.

### 10.5 Play Mode and Exit transition

- Play Mode shows instrument name, Sa/octave or tala/tempo, visual key/zone states, and a large Exit control. Touch zones and keyboard are both live.
- Exit flow, exactly:
  1. User presses **Esc**, activates the on-screen **Exit** control, or uses system Back.
  2. All notes, drone, and theka patterns stop cleanly.
  3. The app speaks, exactly: "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."
  4. The app returns to the instrument's Setup screen (or Home if Setup was not the entry point) and restores focus to Start Play Mode.
  5. The user resumes TalkBack or Jieshuo themselves.
- Acceptance: (a) the spoken Exit phrase matches Section 1.1 word for word; (b) Esc, Exit control, and Back all work; (c) no note or pattern continues after exit; (d) focus lands predictably and the screen reader, once resumed by the user, reads the correct screen; (e) re-entering Play Mode immediately works with the same setup.

### 10.6 Settings

- Contains the global controls in FR-16, each labelled with name, current value, and plain-English explanation where needed.
- Acceptance: (a) every control is operable with TalkBack, Jieshuo, touch, and keyboard; (b) changes apply immediately and survive restart; (c) "Test speech" speaks one short sample sentence on demand and nothing else; (d) reset asks for confirmation, then restores defaults and confirms in text; (e) no account, payment, ad, or tracking item exists anywhere on the screen.

### 10.7 Keyboard Check

- Shows connection status, last key pressed by name, and the guided ASDF then JKL; check with per-key done state in text.
- Acceptance: (a) connecting/disconnecting a keyboard updates status within 2 seconds; (b) each of A, S, D, F, J, K, L, and semicolon is recognised and marked done in text; (c) a clear pass message appears when all eight are done; (d) non-QWERTY layout suspicion produces the plain-English warning; (e) no instrument sound plays; (f) the screen is completable with TalkBack and Jieshuo, with honest messaging where the screen reader intercepts keys.

### 10.8 Key Guide

- Headings per instrument plus shared layout, Alt shortcuts, controls, Play Mode entry/exit, and hardware limits. Lists, not images of text. No information conveyed only in a picture or table image.
- Acceptance: (a) every mapping in Section 11 appears accurately; (b) headings navigation with TalkBack and Jieshuo reaches each instrument; (c) opening Key Guide from an instrument's Setup lands on that instrument's section; (d) a tester following only the Key Guide can play a scale on each pitched instrument and the basic bols on tabla.

### 10.9 About & Credits

- States the free/offline/no-data promise, version, credits and licences, replay onboarding, and problem-report route.
- Acceptance: (a) version shown matches the installed build; (b) every sample/font/library credit present; (c) no donation, purchase, or ad link; (d) fully readable with TalkBack and Jieshuo in logical order.

### 10.10 Drawer

- Acceptance: (a) order is exactly Home, Settings, Keyboard Check, Key Guide, About & Credits on every screen; (b) current screen is indicated in text; (c) focus enters the drawer on open and returns to the hamburger button on close; (d) drawer is unavailable in Play Mode.

---

## 11. Keyboard Mappings (Canonical for v1)

These mappings are the single source of truth. Instruments, Key Guide, Keyboard Check, onboarding, and tests must all agree with this section. Letter positions assume a QWERTY layout. The tactile anchors are **F** and **J** (raised bumps): left fingers rest on **A S D F**, right fingers on **J K L ;**, with G and H bridging the middle.

### 11.1 Layout philosophy

1. One shared pitch layout for Harmonium, Piano, and Guitar Note mode.
2. Home row = natural notes (shuddha swaras / white keys), left to right, low to high.
3. Number-row-adjacent top letter row (QWERTY row) = sharps/flats (komal/tivra / black keys), positioned above and between their neighbouring naturals, as on a real keyboard.
4. Bottom row is reserved for controls (octave, sustain support, tempo), never for primary notes, so fingers never lose the home row during a song.
5. Tabla uses the same finger positions for bols, ordered from bass/left-hand sounds to treble/right-hand sounds to combined bols.

### 11.2 Shared pitch layout — Harmonium, Piano, Guitar Note mode

Default Sa = C4 (middle C) before transpose/octave shift. Sargam names assume Sa = C; when Sa is transposed, sargam moves with Sa and Western names move accordingly.

Home row (natural notes):

| Key | Finger anchor | Note (Sa = C) | Sargam |
|---|---|---|---|
| A | Left little finger | C4 | Sa |
| S | Left ring finger | D4 | Re |
| D | Left middle finger | E4 | Ga |
| F | Left index (bump) | F4 | Ma |
| G | Left index stretch | G4 | Pa |
| H | Right index stretch | A4 | Dha |
| J | Right index (bump) | B4 | Ni |
| K | Right middle finger | C5 | Sa' (upper Sa) |
| L | Right ring finger | D5 | Re' |
| ; | Right little finger | E5 | Ga' |
| ' | Right little stretch | F5 | Ma' |

Top row (sharps/flats — komal/tivra):

| Key | Note (Sa = C) | Sargam |
|---|---|---|
| W | C#4 | Komal Re |
| E | D#4 | Komal Ga |
| T | F#4 | Tivra Ma |
| Y | G#4 | Komal Dha |
| U | A#4 | Komal Ni |
| O | C#5 | Komal Re' |
| P | D#5 | Komal Ga' |

Rules:

- Range in one position: C4–F5 plus sharps, before octave shift. Octave shift (Section 11.6) moves the whole layout by one octave, range C2–C7 equivalent across shifts, limited by sample availability; the app must clamp and announce (on demand only) at limits rather than play a wrong pitch silently.
- Transpose by Sa changes the pitch of A (Sa) in semitone steps; the relative layout never changes.
- Holding a key sustains harmonium; piano and guitar decay naturally; re-pressing retriggers cleanly.
- Chords: any combination the hardware rollover allows. The app must never require a chord the Key Guide has not disclosed hardware limits for.

### 11.3 Harmonium-specific controls

| Control | Action |
|---|---|
| Home/top rows | Notes as in Section 11.2, sustained while held |
| Space (hold) | Sustain: notes keep sounding briefly after release (bellows effect) |
| Tab | Toggle Sa–Pa drone on/off (announced only via Alt+T on demand; a soft drone start/stop sound is the immediate feedback) |
| Z / X | Octave down / up |
| , / . | Sa transpose down / up one semitone (setup also offers this; in Play Mode it must not speak) |
| Esc | Exit Play Mode |

### 11.4 Tabla mapping

Home row (primary bols, left/bass to right/treble to combined):

| Key | Bol | Description |
|---|---|---|
| A | Ge | Bayan (left drum) resonant bass |
| S | Ke / Ka | Bayan muted stroke |
| D | Na | Dayan (right drum) rim stroke |
| F | Tin | Dayan resonant stroke |
| G | Tun | Dayan open centre stroke |
| H | Ta | Dayan sharp stroke |
| J | Ti | Dayan light stroke |
| K | Dha | Ge + Na combined |
| L | Dhin | Ge + Tin combined |
| ; | Kat | Muted combined stroke |
| ' | Tra | Fast combined figure (single sampled figure) |

Top row (secondary bols and figures):

| Key | Bol |
|---|---|
| W | Ge with pitch bend (bayan pressure) |
| E | Re (light dayan figure) |
| T | Ti-Re figure |
| Y | Dhi (soft combined) |
| U | Na with emphasis |
| O | Dha with emphasis |
| P | Ti-Ta figure |

Tabla pattern controls:

| Control | Action |
|---|---|
| Space | Start / stop theka pattern (Keherva, Dadra, or Teen Taal as set in Setup) |
| [ / ] | Previous / next tala |
| - / = | Tempo down / up by 2 BPM (range 60–180) |
| , / . | Tuned-bol Sa down / up one semitone |
| Esc | Exit Play Mode |

Manual bols must remain playable while a theka pattern runs, mixed at the Setup volumes. Pattern timing must stay steady (drift under 10 ms over one minute) even while the user plays manual bols.

### 11.5 Guitar mapping

Note mode: identical pitch layout to Section 11.2, plucked string sound, natural decay, re-press retriggers.

Chord mode (root key set in Setup; default C major):

| Key | Chord (root = C) | Function |
|---|---|---|
| A | C major | I |
| S | D minor | ii |
| D | E minor | iii |
| F | F major | IV |
| G | G major | V |
| H | A minor | vi |
| J | B diminished | vii° |
| K | C major (higher voicing) | I' |
| L | D minor (higher voicing) | ii' |
| ; | E minor (higher voicing) | iii' |

Chord-mode rules:

- Pressing a chord key strums the chord downward once and lets it ring.
- Shift + chord key plays the major/minor opposite quality where musically sensible (for example, Shift+A = C minor, Shift+S = D major); the exact table must be listed in Key Guide.
- Space re-strums the last chord downward; Shift+Space strums upward.
- Enter mutes/stops ringing strings (palm mute).
- Z / X shift chord voicing octave where samples allow; , / . transpose root key by semitone.

### 11.6 Shared Play Mode controls (all instruments)

| Control | Action |
|---|---|
| Esc | Exit Play Mode (exact Exit phrase) |
| Z / X | Octave down / up (pitched instruments) |
| - / = | Instrument volume down / up (tabla: tempo, per Section 11.4; volume then via device keys) |
| Device volume keys | Device/media volume, always respected |
| Arrow Left / Right | Previous / next preset value for the instrument's main parameter (Sa for harmonium, tala for tabla, octave for piano, mode/root for guitar) — silent, confirmable via Alt shortcuts |
| Alt+I | Speak instrument info on demand: instrument, mode, Sa/root, octave or tala/tempo |
| Alt+S | Speak scale/Sa info on demand: current Sa (or root key / tuned Sa) and scale reference |
| Alt+O | Speak octave info on demand (pitched instruments; on tabla, speak tuned Sa and tempo) |
| Alt+T | Speak tempo/drone state on demand: tabla tempo and tala; harmonium drone on/off; piano/guitar sustain state |
| Alt+L | Speak last note/bol/chord played, by name (sargam and Western where applicable) |
| Alt+R | Repeat the last app TTS message |
| Alt+H | Speak short help for the current instrument: home-row summary, exit key, and where the full Key Guide lives |

Alt-shortcut rules:

- Alt shortcuts are the only speech allowed during Play Mode, and only because the user explicitly requested them.
- Speech must start within 300 ms of the shortcut, duck instrument audio, and be interruptible by Esc or another Alt shortcut.
- Alt shortcuts must never trigger a note, and note keys must never trigger speech.
- If Alt combinations are intercepted by a particular keyboard or screen reader state, Key Guide must disclose it and the touch alternative (long-press on the instrument title area in Play Mode requests Alt+H help) must still work.

### 11.7 Touch fallback mapping

- Touch zones mirror the keyboard left-to-right order: home-row notes/bols/chords as large zones in one or two rows depending on orientation and the large-layout setting; sharps/komal notes as a raised second row visually and spatially between naturals.
- Zone labels (note name, sargam, bol, or chord, plus the equivalent keyboard letter) can be shown or hidden in Settings; labels are for low-vision and sighted users and must never be required to play.
- Multi-touch: at least 5 simultaneous zones. Sliding a finger across zones (glissando) triggers each new zone once; lifting releases sustained notes.
- Haptic tick on zone press is optional (Settings), off by default if it adds latency, and must never delay sound.
- In Play Mode with the screen reader suspended, touch plays immediately. Outside Play Mode, touch follows normal screen-reader exploration and activation; the app must explain this difference in onboarding and Key Guide.
- The Exit control in Play Mode is a large, fixed-position target that cannot be triggered accidentally by normal playing zones, and requires a deliberate press.

### 11.8 Navigation keyboard controls (outside Play Mode)

| Control | Action |
|---|---|
| Arrow keys | Move focus/selection |
| Enter / Space | Activate focused control (Space only where it does not conflict with text entry; v1 has no text entry) |
| 1–4 on Home | Open Harmonium / Tabla / Piano / Guitar Setup |
| Esc / Back | Go back; close drawer if open |
| Tab / Shift+Tab | Move focus forward/backward where the platform supports it |

Navigation keys must work alongside TalkBack/Jieshuo where the screen reader passes them through, and the app must never depend on them exclusively.

---

## 12. Accessibility Requirements

- ACC-01: Every interactive element has a clear, concise accessibility label in English. No element is announced as "button" alone, "unlabelled", or by an icon name.
- ACC-02: Headings use heading semantics so TalkBack/Jieshuo heading navigation works on Home, Setup, Settings, Keyboard Check, Key Guide, and About & Credits.
- ACC-03: Focus order matches visual and logical order on every screen; focus is never lost to nowhere after navigation, drawer open/close, dialog dismissal, or Play Mode entry/exit.
- ACC-04: Adjustable controls (Sa, octave, tempo, volumes, speech rate) expose value and adjust actions to the screen reader, with spoken values that include units (for example, "Tempo, 100 BPM").
- ACC-05: Status changes that matter outside Play Mode (keyboard connected/disconnected, Keyboard Check pass) are announced politely through accessibility live regions, never by app TTS talking over the screen reader.
- ACC-06: Inside Play Mode there are no live-region announcements and no auto-TTS. Speech is Alt-shortcut on demand only.
- ACC-07: The app never force-toggles TalkBack or Jieshuo, never requests accessibility-service control over the user's screen reader, and never punishes the user for keeping the screen reader on (touch and visual use must still work).
- ACC-08: Colour contrast meets WCAG AA in the default theme; pressed, selected, and current states are shown with text, shape, or position in addition to colour.
- ACC-09: Layout survives 200% font scaling and display-size changes without hiding the hamburger button, status, numbered list, Start button, or Exit control.
- ACC-10: Touch targets are at least 48 dp; Play Mode zones and Exit are substantially larger; no essential action requires a precise gesture, multi-finger gesture, or timing trick outside Play Mode.
- ACC-11: Motion is minimal, respects system reduced-motion/animator settings, and never conveys essential information.
- ACC-12: Haptics are optional, adjustable, and never the only feedback for any event.
- ACC-13: All information in images is also available as text. There are no image-only instructions, mappings, or credits.
- ACC-14: Testing must include complete task flows with TalkBack and separately with Jieshuo, performed or reviewed by blind testers, before release. Sighted-only accessibility sign-off is not sufficient.
- ACC-15: Error and warning messages are plain English, specific, and actionable (what happened, what to do next), and are reachable by screen reader focus.


---

## 13. Audio Requirements

- AUD-01: Engine v1: SoundPool with preloaded samples per instrument; defined migration to Oboe if latency (NFR-01), polyphony (NFR-03), or timing steadiness (Section 11.4) cannot be met. The migration must not change mappings, setup data, or user behaviour.
- AUD-02: Sample sourcing at $0: only public-domain, CC0, permissively licensed, or community-contributed-with-written-permission samples. Every sample's source and licence is recorded in About & Credits and in the repository. No ripped commercial soundfont, no unknown-origin samples.
- AUD-03: Each pitched instrument covers at least two full octaves of chromatic samples or pitch-shifted equivalents without audible chipmunk artefacts across the playable range; tabla bols are individually sampled or synthesised figures, clearly distinguishable by ear.
- AUD-04: Loudness is normalised across instruments and across notes within an instrument; no note is painfully louder than its neighbours; full chords do not clip.
- AUD-05: Harmonium release, piano decay, guitar decay, and tabla resonance sound natural and end cleanly; no clicks, pops, or abrupt cutoffs in normal playing.
- AUD-06: Drone and theka loops are seamless, steady in tempo, and mixed under manual playing at Setup-controlled volumes.
- AUD-07: Audio focus is handled politely: duck or pause for calls/alarms/navigation prompts according to Android guidance; never fight another app for output; resume predictably.
- AUD-08: Wired/USB audio and keyboards are recommended for lowest latency in Key Guide; Bluetooth latency is disclosed honestly with typical ranges, never hidden.
- AUD-09: Maximum volume is safe: the app respects device volume, adds no hidden gain beyond normalisation, and warns in Key Guide about headphone volume in plain English.

---

## 14. Offline, Privacy, and Distribution Requirements

- OFF-01: Every v1 feature works with aeroplane mode on, from first launch, forever. There is no licence check, activation, or expiry.
- OFF-02: No backend, no account, no analytics, no ads, no tracking identifiers.
- OFF-03: The only stored data is local preferences (FR-56). The privacy statement in About & Credits must say exactly this in plain English.
- OFF-04: Distribution for v1 must be possible at $0: signed APK through GitHub Releases and direct file sharing. Any app-store listing that requires a fee is a founder-only decision (Section 20) and must not block the free release.
- OFF-05: Updates must preserve settings and per-instrument setup. A user who never updates keeps a fully working instrument.

---

## 15. Testing and Release Criteria

### 15.1 Automated testing (GitHub Actions, $0)

- Unit tests: mapping tables (every key in Section 11), transpose/octave clamping, tempo bounds, setup persistence, drawer order, numbered list order, exact Start/Exit phrase strings.
- Lint and static analysis on every push and pull request.
- Build: debug and signed release artifacts produced by GitHub Actions; the founder can trigger and download them from a mobile phone.
- The exact Start/Exit phrases are protected by tests that fail if a single word changes.

### 15.2 Manual and community testing

- Device matrix: at least one low-end, one mid-range, and one recent Android phone; one tablet if available through community testers.
- Keyboard matrix: Bluetooth keyboard, USB-OTG wired keyboard, and no keyboard (touch only).
- Screen readers: full core flows with TalkBack and separately with Jieshuo, including onboarding, Home, drawer, Setup, Start, Play, Exit, Settings, Keyboard Check, Key Guide, About & Credits.
- Blind tester requirement: at least three blind testers (mix of TalkBack/Jieshuo if possible) complete: first-run onboarding, first note, one full song or pattern per instrument they use, Play Mode exit and screen-reader resume, without sighted rescue. Issues they raise are release-blocking until fixed or explicitly accepted by the founder.
- Latency check: key-down to sound measured or carefully estimated on target devices against NFR-01; results recorded in release notes honestly.
- Soak check: 30 minutes continuous playing including theka, drone, chords, keyboard disconnect/reconnect, incoming-call interruption, and screen lock/unlock, with no stuck notes or crash.

### 15.3 Release criteria (all must pass)

1. All Must requirements (FR, NFR, ACC, AUD, OFF) implemented or explicitly waived in writing by the founder in a PRD update.
2. Exact Start/Exit phrases verified by automated test and by ear.
3. Zero auto-TTS while playing verified: full songs on all four instruments produce no speech without Alt shortcuts.
4. TalkBack and Jieshuo core flows pass; blind tester sign-off obtained.
5. Offline verified in aeroplane mode from a fresh install.
6. No ads, accounts, paywall, backend calls, analytics, or unnecessary permissions in the release build.
7. Licences for all samples, fonts, and libraries recorded in About & Credits.
8. Signed release artifact produced by GitHub Actions and installable on a clean device.
9. Key Guide matches implemented mappings exactly (FR-48).

---

## 16. Risks and Mitigations

| # | Risk | Impact | Mitigation |
|---|---|---|---|
| R-01 | Screen reader intercepts keyboard/touch input in Play Mode if user does not suspend it | Notes do not play; user feels stranded | Exact Start instruction, Ready confirmation step, touch fallback, honest onboarding, Alt+H help, Esc/Exit always available, never force-toggle |
| R-02 | User suspends screen reader and cannot resume it | Loss of independence; fear of the app | Exact Exit phrase, predictable focus return, onboarding teaches resume gesture, Exit reachable by Esc, large touch target, and Back |
| R-03 | Bluetooth keyboard/headphone latency makes playing feel unresponsive | Poor musical experience, bad reviews | Latency targets (NFR-01), SoundPool preload, Oboe migration path, wired/USB recommendation, honest disclosure |
| R-04 | Cheap keyboards have low rollover; chords drop notes | Frustration, "app is broken" reports | Document hardware limits in Key Guide, Keyboard Check, design chords within common rollover, touch multi-touch alternative |
| R-05 | Non-QWERTY layouts produce wrong notes | Confusion for international users | Keyboard Check layout warning, QWERTY expectation stated in onboarding and store/release text, string-resource architecture for future layouts |
| R-06 | Sample licensing problems | Legal risk, forced removal | $0 permissive/CC0/community samples only, licence recorded per sample, no unknown-origin audio (AUD-02) |
| R-07 | APK size too large for low-storage phones/low bandwidth | Users cannot install | 80 MB target (NFR-13), compressed samples, per-instrument preload, GitHub Release + direct sharing |
| R-08 | Founder is mobile-only with $0 budget | Build/release bottlenecks | GitHub Actions for all builds/tests/releases, no paid tools, community testers, mobile-friendly issue templates |
| R-09 | App-store fees or policies block distribution | Delayed reach | Free GitHub Release/APK distribution first; store listing is a separate founder decision, never a v1 blocker |
| R-10 | Jieshuo behaviour differs from TalkBack in focus or key handling | A whole user community is excluded | Jieshuo in release criteria, separate test pass, blind Jieshuo tester sought in community |
| R-11 | TTS unavailable or wrong language voice on device | Start/Exit instructions not heard | Large-text instruction screens, touch/keyboard completion, screen-reader-first navigation, no dependence on TTS for playing |
| R-12 | Scope creep (recording, lessons, accounts, monetization) | V1 never ships; free promise erodes | Locked decisions, non-goals, out-of-scope list; new features require PRD version change |
| R-13 | Audio-focus, call, or disconnect leaves stuck notes | Loud, frightening, battery drain | NFR-08 stuck-note requirements, soak testing, clean release on every interruption path |
| R-14 | Community expectations of a physical-instrument replacement | Disappointment | Honest positioning (NG-08): practice/performance companion, real limits stated plainly |

---

## 17. Success Metrics (Non-Revenue)

TactileBand has no revenue, so success is measured in musicians playing, independently, and returning. V1 contains no analytics SDK, so metrics come from community feedback, GitHub issues/releases, tester reports, and voluntary surveys — never from hidden tracking.

| # | Metric | Target for v1 | Source |
|---|---|---|---|
| M-01 | Time to first note, first run, unaided | Under 2 minutes for blind testers | Tester sessions |
| M-02 | Time to first note, returning user | Under 30 seconds | Tester sessions |
| M-03 | Play Mode entry success without sighted help | At least 90% of blind testers | Tester sessions |
| M-04 | Play Mode exit + screen-reader resume success | 100% of blind testers | Tester sessions (release-blocking) |
| M-05 | Core-flow task completion with TalkBack and with Jieshuo | 100% of release flows | Accessibility test pass |
| M-06 | Crash-free sessions in community testing | At least 99.5% | Tester reports, issue tracker |
| M-07 | Key-down to sound latency, wired keyboard, mid-range device | Under 30 ms goal; under 50 ms p95 ceiling | Latency check |
| M-08 | Instruments actually played per active user | At least 2 of 4 for a majority of surveyed users | Voluntary survey |
| M-09 | Return practice: users playing again within 7 days | Majority of surveyed users | Voluntary survey |
| M-10 | Community health: issues answered, tester thanks, sample/translation offers | Growing, founder-reviewed monthly | GitHub, community channels |
| M-11 | Downloads/installs of free release | Tracked for reach only, never monetised | GitHub Release counts |
| M-12 | "I played a full song unaided" reports | Collected with permission as the headline success story | Community feedback |

Explicitly not metrics: revenue, ad impressions, conversion, time-in-app maximisation, data collected. If a metric would require tracking users, it is not collected.

---

## 18. Technical Approach (Requirements Level, No Code)

- Language/UI: Kotlin, Jetpack Compose, Material 3, single-activity architecture with Compose navigation.
- Persistence: local preferences only (for example, DataStore), per-instrument setup and global settings, no database of user content in v1.
- Audio: SoundPool first, preloaded per instrument; Oboe migration path behind a shared audio-engine interface if NFR-01/NFR-03 require it.
- Speech: Android TextToSpeech for transition and Alt-shortcut speech only; screen reader remains responsible for navigation speech.
- Input: Android key events for external keyboards (key-down/key-up, repeat suppression, modifier handling for Alt shortcuts), Compose touch handling for multi-touch zones, live keyboard connect/disconnect detection.
- Accessibility: Compose semantics — labels, headings, adjustable values, live regions outside Play Mode, focus management on every transition.
- Build/release: GitHub Actions workflows for build, unit test, lint, and signed release artifact; secrets only in GitHub Actions secret storage; founder operates everything from a mobile phone at $0.
- Assets: samples and fonts with recorded permissive licences; string resources for all user text (English v1).
- Permissions: minimum possible (Section 8.6); no internet, microphone, contacts, location, or storage permission in v1.

This PRD intentionally contains no code. Implementation detail belongs in architecture and task documents that must trace back to the requirement numbers here.

---

## 19. Assumptions

- A-01: Target users have, or can borrow/buy cheaply, an Android phone (Android 8.0+) and, for the best experience, a Bluetooth or USB QWERTY keyboard. Touch fallback covers those who do not yet.
- A-02: Users can suspend and resume their own screen reader (TalkBack volume-key shortcut where enabled, or Jieshuo equivalent) after onboarding instruction. The app never does it for them.
- A-03: Device TTS with an English voice is available on most target devices; where it is not, large-text instructions and screen-reader navigation carry the flow (FR-55).
- A-04: Permissively licensed or community-contributed samples of sufficient quality exist at $0 for all four instruments. If a specific instrument's samples cannot be sourced legally, that instrument's sound quality — never its licence honesty — is the thing that gives.
- A-05: GitHub Actions free tier remains sufficient for build/test/release at this project's scale, and the founder can operate GitHub from a mobile phone.
- A-06: Community blind testers with TalkBack and, ideally, Jieshuo can be recruited through blind-community channels at no cost.
- A-07: English is an acceptable v1 language for the international blind-musician audience, with localisation possible later through string resources.
- A-08: Sargam and Western note names together serve the international audience; neither naming system alone is assumed to be universal.

---

## 20. Open Decisions (Founder-Only)

The following must be decided by the founder personally. Contributors and AI agents may present options and consequences, but must not decide, default silently, or ship around them.

| # | Decision | Why it is founder-only | Needed by |
|---|---|---|---|
| D-01 | Final app name confirmation and icon artwork (trademark check, community meaning) | Identity of the free community product | Before public release |
| D-02 | Founder/community credit line wording in About & Credits | Personal and community recognition | Before public release |
| D-03 | Problem-report route (GitHub Issues, email, community channel) and who reads it | Founder's time and contact exposure | Before public release |
| D-04 | Sample sources per instrument and final licence sign-off | Legal responsibility at $0 | Before audio freeze |
| D-05 | Minimum Android version confirmation (PRD proposes Android 8.0 / API 26) | Reach vs. maintenance burden | Before build freeze |
| D-06 | Distribution: GitHub Release/APK only for v1, or also an app store despite possible fees | $0 constraint vs. reach | Before public release |
| D-07 | Release signing key custody and backup plan | Loss means users cannot update | Before first signed release |
| D-08 | Default Sa (PRD proposes C), default tala/tempo, default guitar mode | Musical identity of first-run experience | Before audio freeze |
| D-09 | Whether Guitar Chord mode ships in v1 or moves to v1.1 if samples/time are short | Scope protection | Before build freeze |
| D-10 | Privacy statement final wording (must match OFF-03 behaviour exactly) | Trust promise to the community | Before public release |
| D-11 | Any future change to locked decisions L-01 to L-16, including the exact Start/Exit phrases | These are the product's promises | Any time, by PRD version change only |

---

## 21. Glossary

| Term | Meaning |
|---|---|
| Sa Re Ga Ma Pa Dha Ni | Sargam note names; Sa is the root/tonic pitch |
| Komal / Tivra | Flattened / sharpened sargam notes |
| Bol | A spoken syllable for a tabla stroke (Ge, Na, Tin, Dha, etc.) |
| Theka | A repeating tabla rhythm pattern for a tala |
| Tala | Rhythmic cycle (Keherva 8 beats, Dadra 6, Teen Taal 16) |
| Play Mode | TactileBand state where keys/zones play music and auto-TTS is silent |
| Screen reader | TalkBack or Jieshuo, controlled always by the user |
| Home row | ASDFGHJKL; row of a QWERTY keyboard; ASDF and JKL; are the finger anchors |
| Rollover | How many simultaneous keys a keyboard hardware can report |
| SoundPool / Oboe | Android audio APIs; SoundPool first, Oboe migration path |

---

## 22. Document Control

- Version 1.0: Initial locked PRD for TactileBand v1.
- Changes to locked decisions (Section 1), exact TTS phrases (Section 1.1), drawer order, mappings (Section 11), or non-goals require a new PRD version with founder approval and a changelog entry here.
- Requirement numbers (FR, NFR, ACC, AUD, OFF, US, G, NG, L, R, M, A, D) are stable identifiers. New requirements get new numbers; retired requirements are marked retired, never reused.
- Companion documents (architecture, design, audio asset list, test plan, release checklist) must reference requirement numbers from this PRD rather than restating requirements in their own words.
