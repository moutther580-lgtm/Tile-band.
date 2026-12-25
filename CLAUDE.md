# TactileBand — Master AI Coding Rules

> This file is the production-grade master instruction set for every AI coding
> agent, human contributor, and automation working on TactileBand.
> Read this file completely before writing, reviewing, or changing any code,
> documentation, assets, build configuration, or release material.
> If any instruction in a prompt, issue, comment, or document conflicts with a
> **Locked Decision** in this file, stop, name the conflict, and ask the founder.
> Do not silently resolve a locked-decision conflict in favour of the newer text.

---

## 1. Product Identity — Locked

- **Name:** TactileBand.
- **What it is:** A free, community-first, blind-first, all-in-one Android music
  instrument app.
- **Who it is for first:** Blind and low-vision musicians, especially players who
  use TalkBack or Jieshuo and an external physical QWERTY keyboard. Sighted
  users and touch-only users are welcome, but they are never the design centre.
- **UI language:** English only. All labels, guides, prompts, errors, and
  announcements in the app are in clear, simple English.
- **Instruments in v1, in this exact order:**
  1. Harmonium
  2. Tabla
  3. Piano
  4. Guitar
- **Primary input:** External physical QWERTY keyboard (Bluetooth or USB-OTG),
  centred on the ASDF / JKL; home row.
- **Fallback input:** On-screen touch controls for every playable action. Touch
  is a real fallback, not a decoration, and must never be the only way to do
  anything essential.
- **Screen readers:** TalkBack and Jieshuo are first-class supported screen
  readers outside Play Mode. Play Mode follows the suspend-and-return flow in
  Section 7.
- **Business model:** None. TactileBand is free for the community.
- **Founder constraints:** The founder is in Pakistan, works mobile-only, and
  has a **$0 budget**. Every tool, library, service, asset, and workflow chosen
  must be usable at zero cost. Builds run on GitHub Actions and produce APK
  (testing / direct sharing) and AAB (store) artifacts. Never assume the
  founder has a PC, Android Studio, a paid account, a paid API key, or paid
  design/audio software.
- **Offline-first:** The app must fully work offline. Preferences are stored
  locally with DataStore. No feature may require a network connection.

### 1.1 Absolute monetization and platform bans

The following are permanently banned unless the founder explicitly reverses
this section in writing and this file is updated first:

- No monetization of any kind.
- No ads, ad SDKs, sponsored content, or affiliate links.
- No accounts, sign-up, login, profiles, or cloud sync.
- No paywalls, subscriptions, in-app purchases, donations prompts inside the
  app, premium tiers, locked instruments, or trial limits.
- No backend, server, database service, analytics service, crash-reporting
  service that phones home, remote config, or push-notification service.
- No web wrapper: no WebView-based app shell, no bundled website pretending to
  be the app, no hybrid framework replacing the native app.
- No `INTERNET` permission in v1. Adding any network permission requires a
  founder decision recorded in the decision log before code changes.

If a library, template, tutorial, or AI suggestion introduces any of the above,
reject that part and find a free, offline, native alternative.

---

## 2. Technology Stack — Locked

- **Language:** Kotlin only for app code. No Java source files except where a
  third-party sample is being ported, and then convert it to Kotlin.
- **UI:** Jetpack Compose with Material 3. No XML layouts for screens. No
  fragments for main navigation; use a single-activity Compose architecture.
- **Audio v1:** Android `SoundPool` for low-latency sample playback.
- **Audio upgrade path:** Oboe (via NDK) later, behind the same audio-engine
  interface, only when SoundPool is proven insufficient by measurement on real
  devices. Do not start with Oboe. Do not let Oboe leak into UI or instrument
  code when it arrives.
- **Speech:** Android Text-to-Speech (`android.speech.tts.TextToSpeech`) only,
  under the strict policy in Section 7. No cloud TTS, no bundled voice model,
  no third-party speech SDK.
- **Persistence:** Jetpack DataStore (Preferences) for local settings only.
  No Room database unless a future feature genuinely needs structured local
  data and the founder approves it; settings never justify Room.
- **Build:** Gradle with the Kotlin DSL, version catalog for dependencies,
  GitHub Actions for CI builds of APK and AAB.
- **Dependency rule:** Prefer AndroidX / Jetpack and Kotlin standard libraries.
  Every new third-party dependency must be free, open-source with a licence
  compatible with a free community app, actively maintained, offline-capable,
  and justified in the pull request description. No dependency may collect
  user data, show ads, or require an account or API key.
- **SDK levels:** `targetSdk` tracks the current Google Play requirement.
  `minSdk` is chosen deliberately to include affordable phones common in the
  blind community, recorded in the decision log with reasoning, and never
  raised casually. Changing either is a founder-visible decision.

---

## 3. Hard Constraints

These are non-negotiable. A change that breaks any of them is not done,
however good it looks.

1. **Blind-first:** Every screen must be fully usable with TalkBack and with
   Jieshuo, in a logical focus order, with meaningful labels, before any
   visual polish is considered finished.
2. **Keyboard-first playing:** Every note, stroke, chord, and play control must
   be reachable from the physical keyboard map in Section 8. No playable
   action may exist only on touch.
3. **Physical key codes, not characters:** Map `KeyEvent.keyCode` values
   (for example the physical A, S, D, F, J, K, L, and semicolon keys). Never
   map by typed character, `unicodeChar`, or text input, so keyboard layout
   and language settings cannot break playing.
4. **No auto-TTS while playing:** Speech never interrupts playing. See
   Section 7 for the complete policy.
5. **Never force-toggle a screen reader:** The app must never programmatically
   turn TalkBack or Jieshuo on or off, and must never block the user for not
   suspending it. It may only prompt, exactly as specified, and let the user
   decide.
6. **Free and offline forever:** Section 1.1 bans are absolute. The app must
   install and play completely with aeroplane mode on.
7. **Latency is a feature:** Key press to sound must feel immediate on a
   low-cost phone. Preload samples before Play Mode, keep the key-handling
   path allocation-light, and never do disk, network, or heavy work on a key
   event.
8. **No dead ends:** From every screen, including Play Mode, the user can get
   back Home by keyboard and by touch, and can always stop all sound
   instantly.
9. **Truthful status:** Anything the app announces or displays about keyboard
   connection, screen reader state, instrument, root note, or octave must be
   actually true, or clearly stated as unknown. Never fake a status.
10. **Data-driven instruments:** Instruments 5–9 must be addable as data plus
    samples plus guide content, without rewriting the core engine. See
    Section 10.
11. **$0 workflow:** No step in building, testing, signing, or releasing may
    require paid software or services. GitHub Actions is the build machine.
12. **English UI:** No mixed-language UI strings in v1. Keep strings in string
    resources so a future translation is possible, but ship English only and
    do not ship partial translations.

---

## 4. DO NOT List

Do not, under any circumstances:

- Do not add ads, accounts, paywalls, subscriptions, in-app purchases,
  analytics, tracking, a backend, or a web wrapper. (Section 1.1.)
- Do not auto-speak with TTS during playing, on a timer, on key presses, on
  note changes, or on octave/root changes.
- Do not force, simulate, or attempt to toggle TalkBack or Jieshuo.
- Do not change the exact Start Playing or Exit TTS wording in Section 7
  without founder approval and a same-change update to this file, the in-app
  Key Guide, and onboarding.
- Do not map keys by character, and do not require a specific keyboard layout,
  brand, or language.
- Do not rely on forbidden keys (Section 8.2), and do not try to intercept
  Home, Power, or other system keys.
- Do not retrigger notes from key auto-repeat. Ignore `repeatCount > 0`.
- Do not reorder, renumber, or reuse instrument numbers. Harmonium is always
  1, Tabla 2, Piano 3, Guitar 4. Future instruments take 5–9 in order added.
- Do not reorder the screens, drawer items, or Home instrument list defined
  in Section 6 without founder approval.
- Do not put About & Credits anywhere except last in the drawer.
- Do not hide essential actions behind gestures only, long-press only,
  colour only, icon only without a label, or hover.
- Do not use colour as the only indicator of state. Pair colour with text,
  shape, position, or semantics.
- Do not ship unlicensed, ripped, or unclear-origin samples, images, fonts,
  or icons. Every asset needs a recorded source and licence (Section 12).
- Do not commit secrets: signing keys, keystore passwords, tokens, or
  personal data never enter the repository, issues, logs, or chat.
- Do not ask the founder for passwords, OTPs, CNIC, visual checking, manual
  screenshot inspection, or PC-only steps. The founder is mobile-only; the
  agent does the checking and reports in plain text.
- Do not claim a build, test, or fix works without evidence from CI, tests,
  or a device check described in the report.
- Do not merge failing CI, and do not disable a failing test to make CI pass.
- Do not add a feature that needs the internet, an account, or payment, even
  as an "optional extra", without reversing Section 1.1 first.
- Do not copy code, text, samples, or designs from another app without a
  licence that clearly allows it, recorded in the credits.
- Do not leave placeholder text, fake buttons, dead menu items, or "coming
  soon" screens in a release build.
- Do not store anything about the user beyond local preferences in DataStore.
  No usage history, no recordings uploaded anywhere, no identifiers.

---

## 5. Accessibility Rules

- Every interactive element has a clear English `contentDescription` or
  visible text label that says what it does, not what it looks like.
  ("Exit Play Mode", not "red button".)
- Focus order follows reading order: top bar, status line, main content in
  numbered order, then bottom actions. Test the full order with TalkBack
  swipe navigation and with Jieshuo.
- Touch targets are at least 48dp. Touch fallback keys are large, spaced to
  avoid accidental presses, and labelled with note/stroke/chord names.
- Support system font scaling without clipping or overlap. Test at large
  font sizes. Never lock the app to a fixed text size.
- Meet WCAG AA contrast for text and essential controls in light and dark
  themes. Respect the system theme; offer a high-contrast option in Settings
  if the theme system allows it without complexity.
- State changes that matter outside Play Mode (keyboard connected, setting
  saved, instrument selected) are exposed through accessibility semantics /
  live regions for the screen reader — not through app TTS — when the screen
  reader is running.
- Haptics may confirm actions but must never be the only feedback, must be
  subtle, and must have an off switch in Settings.
- Animations are short, purposeful, and respect reduced-motion settings.
  No flashing content. No animation may delay reaching Play Mode.
- The status line on Home (Section 6) is real text readable by screen
  readers, never an image of text and never colour alone.
- Low-vision support is part of blind-first: large clear type, strong
  contrast, generous spacing, and no essential information in tiny text.

---

## 6. Screen Map and UI Order — Locked

Screens appear and are navigated in exactly this structure. Do not reorder.

### 6.1 Splash

- Brief, calm, shows the TactileBand name. No ads, no login, no artificial
  delay, no sound. Moves automatically to Onboarding (first launch) or Home.
- Must not trap screen reader focus; announce the app name through semantics
  only.

### 6.2 Onboarding — exactly 3 screens

1. Welcome: what TactileBand is, free and blind-first, four instruments.
2. How playing works: external QWERTY keyboard home row, touch fallback, and
   the honest explanation that the screen reader is suspended during Play
   Mode and turned back on after, using the user's own method.
3. Get ready: choose a first instrument, optional Keyboard Check, and Start.

- Each screen has Back (where applicable), Next, and Skip. Onboarding is
  fully TalkBack/Jieshuo accessible, shown once, and replayable from
  About & Credits or Settings. Completion is stored in DataStore.

### 6.3 Home

Exact order, top to bottom:

1. **Top bar:** App name, with the **hamburger (drawer) button at the
   top-right**.
2. **Status line directly below the top bar:** Plain-English live status,
   for example keyboard connected or not detected, current instrument, root
   note, and octave. Truthful only (Hard Constraint 9).
3. **Instrument list (locked order):** Harmonium, Tabla, Piano, Guitar,
   in that order, each a large labelled card/button with a clean native
   instrument icon (no visible 1–4 number boxes or numeric title prefixes).
   *Founder decision (2026-12-25):* visible 1–4 boxes removed for a clean
   native look; permanent instrument numbering and `Enter + 1–4` switching
   remain intact and are stated in accessibility descriptions and the
   on-screen hint.

- Selecting an instrument goes to Setup for that instrument (Section 6.6),
  never straight into sound without the Start Playing flow.

### 6.4 Navigation Drawer

Exact item order:

1. Home
2. Settings
3. Keyboard Check
4. Key Guide
5. About & Credits — **always last**

- Future items, if ever approved, go above About & Credits, never below it.
- The drawer is fully screen-reader accessible, closes with Back, and the
  current destination is indicated in text/semantics, not colour alone.

### 6.5 Settings

- Persistent preferences only, stored in DataStore, applied immediately:
  root note (Sa), octave, master volume, left-handed Tabla toggle, touch
  fallback visibility, haptics on/off, theme/high contrast, and replay
  onboarding.
- Respect the system TTS voice, rate, and pitch. Do not build a competing
  voice-settings system in v1; at most, link the user to system TTS settings
  with clear wording.
- Every setting explains itself in one short English sentence. No setting
  may require an account, payment, or network.

### 6.6 Setup (per instrument, before playing)

- Shows instrument name and number, root note, octave, volume, keyboard
  status, and left-handed state where relevant (Tabla).
- Offers Keyboard Check and Key Guide shortcuts for that instrument.
- Contains the **Start Playing** button, which triggers the exact TTS prompt
  and flow in Section 7.1.
- Setup is where choices are made with the screen reader on. Play Mode is
  where music is made with it suspended. Keep that boundary clean.

### 6.7 Play Mode

- Minimal screen: instrument name, root/octave status as large text, touch
  fallback keys, and exactly two prominent control buttons: **Exit** and
  **Stop** (stop all sound immediately).
- Exit and Stop are reachable by touch and by keyboard (Section 8). Stop
  never exits; Exit always stops sound first.
- Keep the screen awake only while in Play Mode; release the wake lock on
  exit. Do not keep the screen on anywhere else by default.
- No pop-ups, dialogs, toasts, or announcements may interrupt Play Mode
  except the TTS policy in Section 7 and genuine system interruptions
  (calls, alarms), which must pause/stop sound safely.

### 6.8 Keyboard Check

- A safe practice screen where pressing any physical key speaks/shows which
  key was detected and what it does in the current instrument, without
  needing Play Mode. This is the one place where per-key feedback is
  expected, because the user explicitly opened it to check keys.
- Shows whether an external keyboard is detected, and honest guidance if
  none is found (Bluetooth pairing, USB-OTG, try another keyboard).
- Never traps the user: Back and a labelled Done/Close button always work.

### 6.9 Key Guide

- Complete, screen-reader-friendly reference for every key in Section 8,
  per instrument, generated from the same data that drives the actual key
  maps so the guide can never drift from reality.
- Includes the forbidden keys, the Enter + 1–4 switching, Alt info keys,
  Backspace panic/exit, and the screen reader suspend/return instructions.

### 6.10 About & Credits

- App name, version, free community-first statement, founder credit,
  sample/asset credits with licences, open-source library credits, and a
  way to replay onboarding. Last in the drawer, always.

---

## 7. Text-to-Speech Policy — Locked

Android TTS is a transition and on-demand information tool. It is never a
commentator on playing.

### 7.1 Start Playing prompt — exact wording

When the user activates **Start Playing**, the app speaks exactly:

> "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."

- Speak it once, in full, with no added words before or after.
- Then wait. The user suspends TalkBack/Jieshuo by their own method, then
  begins by pressing a mapped instrument key or Enter on the physical
  keyboard, or by tapping the large labelled touch area. The app never
  force-toggles the screen reader and never punishes the user for taking
  time.
- If the user instead presses Back or taps Cancel/Back on Setup, return to
  Setup/Home cleanly with no repeated prompting.
- A short non-speech confirmation tone may mark entry into Play Mode.
  Speech beyond the exact prompt may not.

### 7.2 Exit announcement — exact wording

On exiting Play Mode (Backspace twice, system Back twice, or the Exit
button), stop all sound first, then speak exactly:

> "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."

- Speak it once, in full, with no added words.
- Land the user on a predictable screen (Setup or Home) with focus in a
  logical place so that when the screen reader returns, navigation makes
  sense immediately.

### 7.3 When TTS may speak — complete list

TTS may speak only:

1. The Start Playing prompt (7.1) — a transition.
2. The Exit announcement (7.2) — a transition.
3. A brief instrument-name announcement when the user switches instrument
   with Enter + 1–4 — a transition the user explicitly caused.
4. On-demand information when the user presses an Alt info key (Section 8.4).
5. Keyboard Check feedback, only inside Keyboard Check, which the user
   explicitly opened for that purpose.

### 7.4 Zero auto-TTS while playing

- **Zero** automatic TTS during playing: no note names, no chord names, no
  octave/root announcements on arrow keys, no encouragement, no errors
  spoken over music, no periodic reminders.
- Arrow-key octave/root changes give at most a subtle non-speech earcon or
  haptic tick. The user asks with Alt+O / Alt+S if they want it spoken.
- If TTS is unavailable or fails, playing must still work perfectly. TTS
  failure is never a blocking error; show a calm text note in Setup and
  continue.
- Never queue up stale announcements. A new on-demand request replaces any
  pending one. Flush speech on exit from Play Mode except the exact Exit
  announcement.
- Respect the user's system TTS voice, language (English), rate, and pitch.
  Release the TTS engine cleanly when the app closes; never leak it.

---

## 8. Physical Keyboard Rules — Locked

### 8.1 General key handling

- Handle physical keys from `KeyEvent.keyCode` only. Ignore typed characters
  for mapping. The semicolon key is the physical `;` key position.
- **Ignore key auto-repeat:** if `repeatCount > 0`, do not retrigger a note,
  stroke, chord, or action. A held key is one musical event; where an
  instrument sustains, key-up ends or releases it according to that
  instrument's definition.
- Support fast playing and multiple simultaneous keys (chords, two-hand
  Tabla, Harmonium/Piano intervals) within the keyboard's rollover limits.
  Never assume one key at a time.
- Key handling must be fast and allocation-light. No I/O, no logging spam,
  no recomposition storms on every key event.
- The same maps work on Bluetooth and USB-OTG keyboards. If no keyboard is
  detected, touch fallback and all menus still work, and the status line
  says so truthfully.

### 8.2 Forbidden keys — never rely on, never intercept

The app must not assign musical or essential actions to, and must safely
ignore for playing purposes:

- Alt+Tab
- Esc
- Home
- Power
- Caps Lock
- Meta (Windows/Command) key and Meta combinations
- Ctrl key and Ctrl combinations

These belong to the system and the screen reader. Attempting to capture
Home or Power is forbidden. If the system takes the user away (Home, call,
notification), stop or safely pause sound and return gracefully.

### 8.3 Global Play Mode keys

| Key | Action |
|---|---|
| Enter, then 1–4 | Switch instrument: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar |
| Up / Down arrows | Octave up / octave down |
| Left / Right arrows | Root note (Sa) down / up by semitone |
| Space | Expression (per instrument, Section 9) |
| Backspace (once) | Panic: stop all sound immediately |
| Backspace (twice) | Exit Play Mode, with the exact Exit TTS (7.2) |
| Alt + I / S / O / T / L / R / H | On-demand spoken information (8.4) |

Rules:

- **Enter then 1–4:** Enter arms instrument switching; the next number key
  1–4 selects that instrument, stops the previous instrument's sound,
  loads/preloads the new one, and briefly speaks its name. Any other key,
  or a short timeout, cancels the armed state with no side effects. Numbers
  alone, without Enter first, do nothing musical.
- **Arrows:** Octave and root changes apply immediately, clamp at sensible
  musical limits (never wrap silently), and never auto-speak (Section 7.4).
  The limits and current values are queryable with Alt+O / Alt+S and shown
  as text in Play Mode and Setup.
- **Space — expression:** One consistent idea across instruments: while
  held or toggled as defined per instrument in Section 9, Space changes
  expression (for example sustain/let-ring behaviour). It never triggers a
  note by itself, never speaks, and its exact per-instrument behaviour is
  documented in the Key Guide from the instrument data.
- **Backspace panic/exit:** First press stops every sounding note, stroke,
  and chord instantly and clears sustain/expression state. A second press
  shortly after (the double-press window defined in the instrument/engine
  spec and covered by tests) exits Play Mode. The on-screen **Stop** button
  equals one Backspace; the on-screen **Exit** button equals Backspace
  twice. System Back in Play Mode mirrors Backspace: once for panic, twice
  to exit. Never exit on a single accidental press, and never make panic
  hard to reach.
- Volume keys belong to the system and to the TalkBack suspend shortcut.
  The app never remaps them.

### 8.4 Alt info keys — on-demand TTS only

Alt combinations are for asking, never for playing. Pressing one speaks one
short English answer and nothing else. No Alt key ever triggers a note.

| Keys | Spoken answer |
|---|---|
| Alt+I | Current instrument name and number |
| Alt+S | Current root note (Sa) / scale |
| Alt+O | Current octave |
| Alt+T | Current tempo-related state where the instrument has one; otherwise a truthful "not used in this instrument" style answer defined in the Key Guide |
| Alt+L | Current layout state, including left-handed Tabla on/off where relevant |
| Alt+R | Repeat the last on-demand announcement |
| Alt+H | Short help: the essential keys for the current instrument |

- Meanings are locked to the Key Guide. Reassigning any Alt key requires
  founder approval plus same-change updates to this file, the Key Guide
  data, onboarding if mentioned, and tests.
- Answers are short, factual, and in English. If a value does not apply to
  the current instrument, say so truthfully instead of inventing one.
- Alt+Tab remains forbidden and must never be treated as an info key.

---

## 9. Instrument Key Maps — Locked

Maps are defined once as data (Section 10) and drive playing, touch
fallback labels, Keyboard Check, and the Key Guide. Never hand-copy a map
into a second place.

### 9.1 Harmonium (1) and Piano (3) — shared melodic map

Home row, left to right:

| Key | A | S | D | F | J | K | L | ; |
|---|---|---|---|---|---|---|---|---|
| Note | Sa | Re | Ga | Ma | Pa | Dha | Ni | Upper Sa |

- **Top row altered notes:** W = komal Re, E = komal Ga, T = tivra Ma,
  U = komal Dha, I = komal Ni. These sit physically between/above their
  neighbouring home-row notes, like black keys.
- **Bottom row lower octave:** Z X C V play lower Sa Re Ga Ma, N and B are
  an unmapped gap mirroring G and H, and M , . / play lower Pa Dha Ni and Sa,
  physically below the home row.
- Root note (Sa) and octave follow Section 8.3 arrows and Settings. All
  notes transpose together; the sargam relationships never change.
- **Space expression:** Sustain/let-ring behaviour as defined in the
  instrument data (Harmonium: bellows/sustain character; Piano: sustain
  pedal character), documented in the Key Guide. Releasing Space returns
  to normal damped behaviour unless the instrument definition says toggle.
- Harmonium and Piano share the map but never share samples, names, or
  numbering. A fix to the shared map must be tested on both.

### 9.2 Tabla (2)

| Key | Stroke |
|---|---|
| F | Ge |
| D | Ke |
| J | Na |
| K | Tin |
| L | Tun |
| G | Dha |
| H | Dhin |
| U | Te |
| I | Re |
| O | TiTa |

- Left-hand strokes (bayan side) and right-hand strokes (dayan side) must
  be playable together without one cutting off the other, within SoundPool
  polyphony limits. Combined strokes (Dha, Dhin) are single keys as mapped.
- **Left-handed toggle:** A Settings and Setup option that swaps the hand
  roles for left-handed players. The mirrored map is generated from the
  same stroke data, shown correctly in the Key Guide and Keyboard Check,
  and covered by tests proving no stroke is lost or duplicated. The toggle
  state is stored in DataStore and queryable with Alt+L.
- **Space expression:** Accent/expression behaviour as defined in the
  instrument data (for example emphasised bayan character), documented in
  the Key Guide. Space alone never plays a stroke.

### 9.3 Guitar (4)

Chord keys (relative to the current root/key):

| Keys | Chords |
|---|---|
| A S D F | vi, V, IV, I |
| Q W E R | vii°, bVII, iii, ii |

Playing-style keys:

| Key | Action |
|---|---|
| J | Down strum |
| K | Up strum |
| L | Arpeggio |
| ; | Muted strum |

- Selecting a chord key arms that chord; J/K/L/; play it in that style.
  Chord changes must be instant and must not leave the previous chord
  ringing unless the instrument definition explicitly allows let-ring.
- Chord names are always spoken/shown relative to the current root
  truthfully (degree plus actual chord name where the guide provides it).
- **Space expression:** Let-ring/sustain versus damped behaviour as defined
  in the instrument data, documented in the Key Guide. Space alone never
  strums.

### 9.4 Touch fallback parity

- Every key above has a labelled touch equivalent in Play Mode with the
  same name (Sa, Ge, Tin, chord degree, Down strum, and so on).
- Touch and keyboard feed the exact same instrument engine events. There
  is no separate touch-only sound path to drift out of sync.
- Touch fallback can be hidden in Settings for keyboard players who want a
  clean screen, but Exit and Stop buttons can never be hidden.

---

## 10. Architecture Guardrails

- **Single activity, Compose navigation.** Screens: Splash, Onboarding,
  Home, Settings, Keyboard Check, Key Guide, About & Credits, Setup,
  Play Mode. Navigation state is explicit and restorable; Back behaviour
  is defined per screen and tested.
- **Layering:** UI (Compose) → ViewModel/state holders → domain (instrument
  definitions, key maps, music logic) → data/audio (SoundPool engine,
  DataStore, TTS wrapper). UI never touches SoundPool or DataStore
  directly. Domain logic is pure Kotlin and unit-testable without Android.
- **Audio engine interface:** All playback goes through one audio-engine
  abstraction. SoundPool implements it in v1; Oboe may implement it later.
  Instruments request notes/strokes/chords; they never manage sample IDs,
  streams, or native handles themselves.
- **Data-driven instruments:** Each instrument is an `InstrumentDefinition`
  style data entry: number, name, key map, touch layout, sample set,
  expression behaviour, guide text, and Alt-info answers. Adding
  instruments 5–9 means adding a definition, samples, credits, and tests —
  not editing the core engine, navigation, or key handler with new
  special-case branches. If adding an instrument seems to need core changes,
  stop and design the extension properly.
- **No hardcoded maps in UI:** Key maps, guide content, Keyboard Check
  answers, and touch labels all read from the instrument definitions.
  One source of truth, always.
- **State:** Unidirectional data flow. Immutable UI state, events up,
  state down. Use `StateFlow` in ViewModels. Survive rotation and process
  death gracefully; restore instrument, root, octave, and settings from
  DataStore. Playing state never restores into surprise sound.
- **Concurrency:** Kotlin coroutines with structured concurrency. No
  `GlobalScope`. No blocking the main thread. Sample loading happens off
  the key-event path, before or during Setup, with honest loading status.
- **Dependency injection:** Keep it simple and free. Manual construction /
  a small app container is preferred over a heavy DI framework until real
  complexity justifies one, recorded in the decision log.
- **Errors:** Fail soft and truthfully. Missing sample, TTS failure, no
  keyboard, or audio-focus loss must never crash the app or trap the user.
  Show/speak a short English explanation outside Play Mode and keep Exit
  and Stop working always.
- **Audio focus:** Request and respect audio focus. Duck or stop for calls
  and alarms. Never fight another app for sound, and never resume blasting
  after an interruption without user action.
- **Resource hygiene:** Release SoundPool streams, TTS, wake locks, and
  listeners on exit/close. No leaks across instrument switches. Switching
  instruments stops the old sound before the new instrument speaks its name.
- **Package structure:** Organise by feature with shared core packages
  (for example app, home, onboarding, settings, setup, play, keyboardcheck,
  keyguide, about, instruments, audio, speech, data). Keep files focused;
  a file that does everything is a design bug.

---

## 11. Coding Standards

- Kotlin official style, formatted with the project's formatter/linter
  (ktlint or equivalent, free and CI-enforced). Code that fails lint does
  not merge.
- Clear English names. Instruments, notes, and strokes use the spellings in
  Section 9 everywhere: Sa, Re, Ga, Ma, Pa, Dha, Ni, Ge, Ke, Na, Tin, Tun,
  Dha, Dhin, Te, Re, TiTa. Do not invent alternate spellings in code, UI,
  or docs.
- Small, focused functions and composables. State hoisting: composables
  receive state and callbacks; they do not own business logic.
- No magic numbers for keys, notes, or timings. Key codes, maps, limits,
  and windows live in named definitions with tests.
- All user-visible strings in string resources, in simple English. No
  hardcoded UI text in composables. No string concatenation that breaks
  screen reader reading; use proper formatting.
- Null safety and exhaustive `when` over sealed types. Avoid `!!`; justify
  any unavoidable use in a comment.
- Comments explain why, not what. Locked-decision code (TTS wording, key
  maps, forbidden keys, screen order) carries a short comment pointing to
  the relevant section of this file.
- No dead code, no commented-out experiments, no TODO without an issue or
  decision-log entry. No placeholder implementations in release builds.
- Accessibility is written with the UI, not added later: semantics, labels,
  focus order, and touch target sizes are part of every composable's
  definition of done.
- Keep dependencies minimal (Section 2). Removing a dependency is always
  welcome; adding one needs justification, licence check, and size impact.
- Performance budget: smooth on low-cost phones, small APK, fast cold
  start, samples preloaded before Play Mode, no work on the key path that
  can wait. Measure before optimising; never guess about latency.

## 12. Audio Samples and Assets

- Every sample, image, font, and icon has a recorded source, author, and
  licence in the credits/asset register before it enters the app. Unknown
  origin means it does not ship.
- Prefer samples recorded or created for TactileBand, or clearly
  free-licensed community samples. Credit creators in About & Credits.
- Consistent naming by instrument, note/stroke/chord, root, and octave so
  the data-driven loader needs no special cases.
- Normalise levels across instruments so switching never blasts or whispers.
  Trim silence at sample starts for tight key response. Avoid clipping.
- Keep total asset size respectful of low-storage phones and mobile data in
  Pakistan. Compress sensibly without audible damage; document choices.
- SoundPool limits (max streams, sample size) are respected by design:
  preload the current instrument, release the previous one, and test fast
  two-hand playing for cut-offs and stuck notes.
- The Oboe upgrade, when it comes, reuses the same samples and definitions.
  It is an engine swap, never a rewrite of instruments.

## 13. Testing Requirements

No change is done without the tests its risk deserves. CI runs on every
push and pull request via GitHub Actions.

- **Unit tests (pure Kotlin):** key maps for all four instruments, altered
  and lower-octave notes, Tabla left-handed mirroring, Guitar chord degrees,
  Enter + 1–4 switching and cancellation, arrow octave/root clamping,
  Backspace panic versus double-press exit, forbidden-key ignoring,
  `repeatCount > 0` ignoring, Alt info answers, and TTS policy (exact
  strings, no auto-TTS paths).
- **UI/Compose tests:** screen order, drawer order with About & Credits
  last, Home top bar with hamburger top-right and status line below,
  instruments in locked order (clean icons, no visible 1–4 boxes),
  Setup to Start Playing flow, Play Mode Exit and
  Stop presence, onboarding 3 screens with Skip/Back/Next.
- **Accessibility checks:** labels on all controls, focus order, touch
  target sizes, large-font layout, contrast in light/dark themes.
- **Manual device checklist (recorded per release):** TalkBack full pass,
  Jieshuo full pass, Bluetooth keyboard pass, USB-OTG keyboard pass if
  available, touch-only pass, aeroplane-mode pass, low-cost phone pass,
  screen reader suspend/return flow, call/alarm interruption, rotation,
  and fast playing on each instrument.
- **Regression rule:** Every bug fix adds a test that would have caught the
  bug, or a written note explaining why a test is impossible and what
  manual check replaces it.
- Never disable, delete, or weaken a test to make CI green. Fix the code
  or, if the test encodes a wrong expectation, change it openly in the
  same pull request with reasoning.

## 14. Build, Signing, and Release — $0, Mobile-Only, GitHub Actions

- GitHub Actions builds debug APK for testing and release APK/AAB for
  sharing/store on every relevant push, pull request, and release tag.
  The founder never needs a PC or Android Studio.
- Build artifacts are named with app name, version, and build type, and
  are easy for the founder to download and share from a phone.
- Signing keys and passwords live only in GitHub Actions secrets, never in
  the repository. Losing the signing key means losing update ability, so
  backup responsibility and recovery steps are documented for the founder
  in plain English, without ever writing the secret itself in docs.
- Versioning: semantic-style version name plus a monotonically increasing
  version code. Every release bumps both, updates the changelog, and is
  tagged in Git.
- Release notes are written in simple English for the blind community:
  what is new, what is fixed, what to test, and any key-map or flow change
  called out loudly. Key-map changes in a release without loud notes are
  forbidden; muscle memory is sacred.
- Before any public release: full Section 13 checklist, exact TTS wording
  verified, aeroplane-mode test, fresh-install test, upgrade-install test,
  and About & Credits licences verified.
- Rollback plan: previous known-good APK/AAB remains available; a bad
  release is replaced by a fixed build with a higher version code, never
  by silently swapping files.

## 15. Privacy and Safety

- Collect nothing. No accounts, no analytics, no identifiers, no location,
  no contacts, no microphone use in v1, no recordings leaving the device.
- DataStore holds only preferences: onboarding completion, instrument,
  root, octave, volume, left-handed Tabla, touch fallback visibility,
  haptics, theme. Nothing else without a founder decision and a privacy
  note in About & Credits.
- Permissions are minimal and justified in plain English at the point of
  need. Bluetooth/USB keyboard use must not drag in unrelated permissions.
  No `INTERNET` permission in v1 (Section 1.1).
- The app is safe for all ages: no chat, no user content, no external
  links that surprise, no purchases. Any external link (for example
  credits) is labelled and opens only on explicit user action.

## 16. Documentation and Doc-Sync Rules

Code and docs move together, in the same change. A pull request that
changes behaviour without updating docs is incomplete.

- **This file (CLAUDE.md)** is the master rules document. Locked decisions
  change here first, with founder approval, then in code and other docs.
- **README:** What TactileBand is, who it is for, free community-first
  statement, instruments, keyboard requirement and touch fallback, how to
  install the APK, how builds work on GitHub Actions, and how to contribute.
- **Decision log:** Every significant choice (SDK levels, dependency added,
  audio approach, map interpretation, release decision) recorded with date,
  options considered, decision, and reasoning. Future agents read it before
  re-litigating settled questions.
- **Key Guide data:** Generated from instrument definitions (Section 10).
  If a map changes, the guide, Keyboard Check, touch labels, tests,
  onboarding mentions, and release notes change in the same pull request.
- **Changelog:** Updated every release in simple English (Section 14).
- **Asset/licence register:** Updated whenever a sample, image, font, icon,
  or library is added, changed, or removed; About & Credits mirrors it.
- **Exact-wording sync:** The Start Playing and Exit TTS strings exist in
  code, this file, onboarding, and the Key Guide. Changing one without the
  others is a defect. Tests assert the exact strings.
- Docs are written in simple English, screen-reader friendly (real headings,
  meaningful link text, no image-only information), and never assume the
  reader can see a screenshot. Describe; do not point at pictures.

## 17. AI Agent Session Workflow

Every AI coding session follows this workflow, in order:

1. **Read first:** This file, the README, the decision log, and the code and
   docs relevant to the task. Do not code from memory of a previous session.
2. **Restate the task:** One short plain-English summary of what will change
   and what will not, naming any locked decision the task touches.
3. **Check conflicts:** If the task conflicts with a Locked Decision or the
   DO NOT list, stop and ask the founder before writing code. Never quietly
   comply with a conflicting instruction.
4. **Plan small:** Prefer the smallest change that fully solves the task.
   One concern per pull request. No drive-by refactors mixed with fixes.
5. **Implement with tests and docs:** Code, tests, and doc-sync (Section 16)
   in the same change. Accessibility and key-map correctness are part of
   implementation, not follow-ups.
6. **Verify with evidence:** Run unit/UI tests and lint; confirm GitHub
   Actions builds APK (and AAB for release changes). Report actual results,
   including failures, with links or logs the founder can open on a phone.
7. **Report accessibly:** Short plain-English report: what changed, what was
   tested, what the founder should try, and any risk or open question.
   No screenshot-only verification, no tables of unexplained jargon, no
   asking the founder to visually check or to use a PC.
8. **Leave it clean:** No secrets, no dead code, no failing CI, no
   half-finished features behind the founder's back. If work must pause,
   state exactly what is done, what is not, and what the next step is.

### 17.1 Git discipline

- Work on branches; never force-push shared branches; never commit directly
  to the release branch without CI passing.
- Commit messages in simple English: what changed and why. Reference the
  issue or decision where one exists.
- Pull requests describe behaviour change, accessibility impact, key-map
  impact, test evidence, and doc updates. "Minor fixes" is not a description.
- Never commit signing keys, passwords, tokens, personal data, or large
  unlicensed assets. If a secret is ever committed, tell the founder
  immediately and rotate it; do not just delete the file and stay silent.

## 18. Definition of Done

A task, feature, fix, or release is done only when every applicable item
below is true:

- [ ] It respects every Locked Decision, Hard Constraint, and DO NOT item.
- [ ] Blind-first verified: full TalkBack pass and Jieshuo pass of affected
      screens, logical focus order, meaningful labels, 48dp targets,
      large-font and contrast checks.
- [ ] Keyboard-first verified: physical keyCode mapping, home-row maps
      exact per Section 9, forbidden keys ignored, `repeatCount > 0`
      ignored, Enter + 1–4, arrows, Space expression, Backspace panic/exit,
      and Alt info keys all behave as specified.
- [ ] TTS policy verified: exact Start Playing and Exit wording, speech
      only on transitions and Alt on-demand requests, zero auto-TTS while
      playing, screen reader never force-toggled.
- [ ] Touch fallback parity: every affected playable action works by touch
      with correct labels; Exit and Stop always present in Play Mode.
- [ ] Screen order intact: Splash, Onboarding (3), Home (top bar, hamburger
      top-right, status line below, instruments in locked order), Drawer (Home,
      Settings, Keyboard Check, Key Guide, About & Credits last), Settings,
      Setup, Play Mode (Exit + Stop).
- [ ] Free/offline intact: no ads, accounts, paywalls, backend, web wrapper,
      analytics, or new permissions; works in aeroplane mode.
- [ ] Audio correct: SoundPool playback tight and level-matched, no stuck
      or cut-off notes in fast playing, panic stops everything instantly,
      audio focus respected, resources released.
- [ ] Data-driven: instrument changes are definition/sample/guide changes,
      not core-engine special cases; instruments 5–9 remain addable as data.
- [ ] Tests added or updated and passing; lint passing; GitHub Actions
      APK build passing (AAB too for release changes).
- [ ] Docs synced in the same change: README, decision log, Key Guide data,
      changelog, asset/licence register, and this file if a rule changed.
- [ ] No secrets, no placeholder content, no dead code, no unlicensed assets.
- [ ] Founder report sent in short plain English with evidence, what to
      try on the phone, and any open risk or question stated honestly.

If any box cannot be ticked, the work is not done. Say which box, why, and
what is needed — honestly and early. TactileBand exists so blind musicians
can play freely, independently, and with dignity. Every line of code either
serves that, or it does not belong here.
