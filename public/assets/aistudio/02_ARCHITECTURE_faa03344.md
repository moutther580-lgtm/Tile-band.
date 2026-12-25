# TactileBand — Production Android Architecture

**Document:** 02_ARCHITECTURE.md
**Status:** Locked for v1 implementation
**Platform:** Native Android
**Primary audience:** Blind and low-vision musicians using a physical Bluetooth or USB keyboard, with fully usable touch and screen-reader alternatives
**Product principle:** Open the app, choose an instrument, enter Play Mode, and play immediately — offline, without an account, advertising, or unnecessary setup.

---

## 1. Locked Decisions

These decisions are not open for reinterpretation during v1 implementation. A change requires an explicit architecture revision because each one protects accessibility, latency, privacy, or maintainability.

| Area | Locked decision | Reason |
|---|---|---|
| Language | Kotlin | First-class Android support, null safety, coroutines, and modern tooling. |
| UI toolkit | Jetpack Compose with Material 3 | Declarative UI, strong accessibility semantics, one codebase for all screens. |
| App structure | Single Activity, Compose Navigation | Predictable Back behaviour, one physical-key entry point, simple lifecycle control. |
| Audio v1 | Android SoundPool behind an internal audio-engine interface | Low-latency polyphonic sample playback with minimal native complexity for v1. |
| Audio future | Oboe behind the same interface | Allows a native low-latency engine later without rewriting UI, input, or instrument logic. |
| Speech | Dedicated Text-to-Speech controller | Central control of language, rate, interruption, and double-speech prevention. |
| Persistence | Jetpack DataStore Preferences | Small settings set, asynchronous, corruption-aware, no database needed in v1. |
| Network | None | The app is fully offline. No backend, account, login, cloud sync, ads, analytics, or trackers. |
| Instruments | Data-driven registry | Instruments 1–4 ship in v1; instruments 5–9 must be addable mainly through data, samples, and mapping definitions. |
| Physical input | Central KeyEvent router using scan code first, key code as fallback | Layout-independent musical playing and consistent repeat, release, and stuck-note handling. |
| Accessibility | TalkBack and Jieshuo are respected; the app never forces, disables, suspends, or toggles a screen reader | The user controls their accessibility service at all times. |
| Play safety | Play Mode is explicit and escapable | Musical keys are captured only inside Play Mode; normal navigation remains normal everywhere else. |

### 1.1 Explicit non-goals for v1

- No user accounts, sign-in, profiles, subscriptions, in-app purchases, advertisements, or social features.
- No server, API client, cloud storage, remote configuration, crash-reporting SDK, or analytics SDK.
- No recording, MIDI export, sheet-music display, song library, or online sample downloads.
- No custom AccessibilityService. TactileBand must not request accessibility-service permission.
- No attempt to detect and bypass a screen reader. Detection, where Android exposes it, is used only to avoid double speech and to show correct guidance.
- No second audio path in the UI. Compose screens never call SoundPool, Oboe, or TextToSpeech directly.

---

## 2. System Overview

TactileBand is a single-module native Android application with strict internal package boundaries. A single Gradle module is deliberate for v1: it keeps build, signing, and release simple for a small team while package rules preserve the option to extract modules later. The boundary rules in Section 4 are treated as if they were module boundaries and are checked in code review and by architecture tests where practical.

The runtime flow is:

1. The single Activity receives lifecycle events and physical key events.
2. Physical key events pass first to the KeyEvent router, which decides whether the current screen may consume them as music, navigation, or neither.
3. The router converts accepted musical key-down and key-up events into instrument-neutral note intents.
4. The Play ViewModel resolves those intents through the active instrument definition and mapping.
5. The audio engine plays, sustains, bends, or stops voices through the SoundPool implementation.
6. Compose renders immutable state from ViewModels. Touch pads produce exactly the same note intents as physical keys.
7. The TTS controller speaks only deliberate announcements, never a stream of note names during fast playing unless the user has explicitly enabled note speech.
8. DataStore persists settings and last-used choices. It never stores audio, personal data, or usage history.

There is no dependency from data definitions to Compose, from the audio engine to navigation, or from the input router to a concrete instrument. Those separations are what make instruments 5–9 and the Oboe migration feasible.

---

## 3. Package Structure

Root package: **com.tactileband.app**

```text
com.tactileband.app
├── TactileBandApplication.kt
├── MainActivity.kt
├── audio
│   ├── AudioEngine.kt
│   ├── AudioEngineFactory.kt
│   ├── SoundPoolAudioEngine.kt
│   ├── SampleBank.kt
│   ├── VoiceAllocator.kt
│   ├── AudioFocusController.kt
│   └── oboe
│       └── OboeAudioEngine.kt          (future, not in v1)
├── input
│   ├── KeyEventRouter.kt
│   ├── PhysicalKey.kt
│   ├── KeyMapping.kt
│   ├── NoteIntent.kt
│   └── StuckNoteWatchdog.kt
├── tts
│   ├── SpeechController.kt
│   ├── AndroidTtsSpeechController.kt
│   └── SpeechPolicy.kt
├── data
│   ├── InstrumentRegistry.kt
│   ├── InstrumentDefinition.kt
│   ├── SampleManifest.kt
│   ├── SettingsRepository.kt
│   ├── DataStoreSettingsRepository.kt
│   └── definitions
│       ├── HarmoniumDefinition.kt
│       ├── PianoDefinition.kt
│       ├── TablaDefinition.kt
│       └── GuitarDefinition.kt
└── ui
    ├── TactileBandApp.kt
    ├── navigation
    │   ├── TactileBandNavHost.kt
    │   └── Routes.kt
    ├── theme
    │   ├── Theme.kt
    │   ├── Color.kt
    │   └── Type.kt
    ├── home
    │   ├── HomeScreen.kt
    │   └── HomeViewModel.kt
    ├── play
    │   ├── PlayScreen.kt
    │   ├── PlayViewModel.kt
    │   └── PlayUiState.kt
    ├── settings
    │   ├── SettingsScreen.kt
    │   └── SettingsViewModel.kt
    ├── help
    │   ├── HelpScreen.kt
    │   └── KeyboardGuideScreen.kt
    └── components
        ├── InstrumentCard.kt
        ├── NotePad.kt
        └── AccessibleToggle.kt
```

### 3.1 Placement rules

- **MainActivity** owns only Android entry-point duties: creating the Compose content, forwarding physical key events to the router, and forwarding lifecycle silencing events. It contains no instrument, mapping, or audio logic.
- **audio** owns playback, voices, sample loading, audio focus, and engine lifecycle. It knows sample identifiers and playback parameters, not screen names or keyboard layouts.
- **input** owns physical-key identity, routing policy, repeat suppression, and note-intent creation. It knows whether Play Mode is active, not how a sample sounds.
- **tts** owns speech initialisation, queue policy, language, rate, and shutdown. It does not decide what the product should announce; callers supply an announcement with a priority.
- **data** owns instrument definitions, sample manifests, mappings as data, the registry, and settings persistence. Definitions are declarative and contain no Compose or Android view references.
- **ui** owns screens, ViewModels, navigation, theme, and reusable components. UI calls interfaces and repositories; it never touches SoundPool or TextToSpeech directly.

---

## 4. Module and Package Boundaries

### 4.1 Dependency direction

Dependencies flow inward toward stable contracts:

- UI depends on data contracts, input contracts, audio contracts, and speech contracts.
- Input depends on instrument and mapping definitions from data, and emits note intents. Input does not depend on the audio implementation.
- The Play ViewModel is the coordinator: it receives note intents, resolves them against the active instrument, and issues commands to the audio-engine interface.
- Audio implementations depend on sample manifests and Android media APIs. They do not depend on UI, navigation, TTS, or settings screens.
- Data definitions depend on nothing except basic value types shared within data and input. They must remain unit-testable on the JVM.
- TTS depends on Android speech APIs and settings values passed to it. It does not read DataStore directly.

Circular dependencies are prohibited. If two packages appear to need each other, the shared concept moves into the more stable package as a small contract, or coordination moves up into a ViewModel.

### 4.2 Future module extraction triggers

The single-module layout is revisited only when one of these becomes true:

- Oboe native code needs its own build and test cycle, justifying a separate native audio module.
- A second app or a desktop companion needs the instrument definitions.
- Build times or team size make package-level discipline insufficient.
- Recording or a song library introduces a real database and file-management layer.

Until then, adding Gradle modules is treated as cost without benefit.

### 4.3 Dependency injection

V1 uses manual constructor injection from the Application class or a small composition root. This avoids annotation-processing complexity and keeps object creation visible. The composition root creates exactly one audio engine, one speech controller, one settings repository, one instrument registry, and one key-event router for the process. ViewModels receive interfaces through factories. No service locator is used inside screens, and no global mutable singleton holds UI state.

---

## 5. UI Screens — Exact Order

The screen order below is locked. It is both the first-run flow and the navigation hierarchy. New screens may not be inserted into this order in v1; additional content belongs inside an existing screen or in a later architecture revision.

| Order | Screen | Purpose | Entry | Exit |
|---|---|---|---|---|
| 1 | Splash Screen | TactileBand logo and short soft welcome chord, 1.5-2 seconds maximum, muteable in Settings. No login. | App start | Automatically to Onboarding on first launch, otherwise to Home. |
| 2 | First-Time Onboarding (3 pages) | Welcome; Connect Your Keyboard with F and J bumps; Safe Play Mode with Backspace x2 exit and wired-headphones tip. Previous, Next, Skip always available, Get Started on page 3. | First launch only, or Reset Tutorial in Settings | Skip or Get Started to Home. |
| 3 | Home Screen | Top bar TactileBand with Hamburger Menu button at TOP-RIGHT; dedicated status line directly below top bar: Keyboard: Connected / Touch Mode; heading Select Instrument to Play; large numbered list 1. Harmonium 2. Tabla 3. Piano 4. Guitar. | Splash, Onboarding, drawer Home, exit from Play Mode | Selecting an instrument goes to Instrument Setup; hamburger opens drawer. |
| 4 | Hamburger Menu / Navigation Drawer | Exact order locked: Home, Settings, Keyboard Check, Key Guide (ASDF - JKL;), About & Credits at the very end. | Hamburger button top-right on Home | Selecting an item navigates; closing returns to Home. |
| 5 | Settings Screen | Audio & Feedback; Keyboard & Playing; Display & Accessibility groups exactly as specified in docs/03_UI_UX_SPEC.md. | Drawer Settings | Back returns to Home. |
| 6 | Keyboard Check / Key Guide / About & Credits | Keyboard Check tests F, J, Up Arrow. Key Guide lists mappings. About & Credits lists sample attributions and privacy note, at drawer end. | Drawer items 3, 4, 5 | Back returns to Home. |
| 7 | Instrument Setup Screen | Per-instrument setup remembering last-used values; prominent Start Playing button triggers screen-reader pause TTS prompt. | Selecting instrument on Home | Start Playing to Play Mode; Back to Home. |
| 8 | Play Mode Screen | Visual touchable instrument keys/pads, touch and physical keyboard play immediately, top Exit Play Mode and Stop All Sound, bottom status line, zero auto-TTS, Alt+I/S/O/T/L/R/H on-demand reading. | Start Playing on Setup | Exit Play Mode button or Backspace twice within 1 second returns to Menu/Home with TTS reminder; Backspace once is panic stop. |

### 5.1 Navigation rules

- Navigation is a single Compose Navigation graph hosted by the single Activity.
- Routes are type-safe destination definitions carrying only simple arguments, principally the instrument identifier for Play Mode. Whole instrument objects are never passed through navigation; the registry resolves the identifier.
- Home is the start destination after Splash and Onboarding handling. Back from Home exits the app through normal Android behaviour.
- Play Mode is never the start destination, even when the user last played an instrument. The app may highlight the last instrument on Home but must not drop the user into a key-capturing screen without an explicit selection.
- Entering Play Mode requires explicit Start Playing on Instrument Setup after selecting an instrument on Home. Leaving Play Mode always silences audio first, then navigates.
- Deep links are not supported in v1. No external app can open TactileBand directly into Play Mode.
- Configuration changes such as rotation or font-scale change must not restart playback, lose the selected instrument, or replay announcements. State lives in ViewModels and saved state, not in composables.

---

## 6. State Management — Unidirectional Data Flow

### 6.1 Pattern

Every screen follows unidirectional data flow:

1. The screen renders one immutable UI-state object.
2. User actions, physical-key intents, and lifecycle events are sent to the ViewModel as explicit events or method calls with clear names.
3. The ViewModel updates state through a single state holder exposed as a read-only StateFlow.
4. One-off effects — navigation requests, a single announcement, a transient error message — are delivered through a separate effect stream so they are not replayed after rotation.
5. Side effects such as audio commands, speech, and persistence happen in the ViewModel or in the controllers it calls, never inside composables.

Composables are stateless wherever practical. A composable may hold purely visual ephemeral state such as whether a sheet is expanded, but musical state, settings, and navigation truth never live in a composable.

### 6.2 State ownership

| State | Owner | Lifetime |
|---|---|---|
| Current destination | Navigation controller | Activity |
| Instrument list and last-used instrument | Home ViewModel, backed by settings repository | Screen |
| Active instrument, pressed notes, octave/transpose, sustain state, loading and error state | Play ViewModel | Play session |
| Physical keys currently down | KeyEvent router, mirrored as pressed-note state in Play ViewModel | Play session |
| Global settings | Settings repository as a Flow; each ViewModel maps it to its own UI state | Process, persisted |
| Speech readiness and queue | Speech controller | Process |
| Loaded samples and active voices | Audio engine | Process, released on shutdown |

### 6.3 Pressed-note state

Pressed notes are stored as a set of stable note identifiers, not as a list of key events. This makes duplicate key-down events harmless, makes touch and physical input converge, and gives the UI a simple truth for highlighting pads and for accessibility state descriptions. A note is added on accepted key-down or touch-down and removed on the matching key-up, touch-up, cancellation, or any silencing event.

### 6.4 Error and loading states

Loading is explicit per instrument: samples for the selected instrument load on entry to Play Mode, and pads remain disabled with a spoken and visible loading indication until the bank is ready or has failed. Failure produces a recoverable error state with Retry and Back to Home, never a crash and never a silent dead screen.

---

## 7. Instrument Registry and Plugin Pattern

### 7.1 Data-driven definition

An instrument is data, not a screen. Each registry entry declares, in one definition object:

- Stable identifier, never reused or renamed after release, because settings and last-used state refer to it.
- Display name and short description, supplied through string resources so Urdu and English localisation does not require code changes.
- Category: melodic sustained, melodic percussive, percussion, or chord/strum. Category drives default release behaviour and which controls Play Mode shows.
- Sample manifest: the list of samples, each with a stable sample identifier, bundled resource reference, root note or bol name, loop points where relevant, default gain, and optional pitch-shift range.
- Note layout: the ordered playable notes or pads, each with a display label, an optional sargam label, a spoken label, and the sample it triggers.
- Default physical-key mapping, expressed as physical-key identifiers mapped to note identifiers.
- Behaviour flags: sustain support, octave shift support, transpose or base-note support, strum support, drone support, and whether key release stops the sound or lets it decay.
- Voice limits: maximum simultaneous voices for the instrument and the voice-stealing priority policy.
- Optional spoken tutorial lines for Onboarding and Help, again as string resources.

Play Mode renders pads, controls, and labels entirely from this definition. There is no Harmonium screen, Piano screen, Tabla screen, or Guitar screen in code. If a future instrument needs a control that cannot be expressed by existing behaviour flags, the flag set is extended deliberately and all existing instruments keep working with the new flag defaulted off.

### 7.2 Registry

The registry is an ordered, immutable list built at startup from the definition objects. Registry order is Home order. The registry validates itself in debug builds and unit tests: identifiers are unique, every mapped note exists, every note references an existing sample, no physical key maps to two notes in the same instrument, and every instrument has at least one playable note. A definition that fails validation is excluded with a logged error in release builds rather than crashing the app, and the remaining instruments stay playable.

### 7.3 Adding instruments 5–9

The architecture reserves room for at least five further instruments without structural change. Candidate additions include Bansuri, Violin, Dholak, Tanpura drone, and Harmonica, but the final choice is a product decision. Adding any of them requires only:

1. Bundling and licensing the samples.
2. Writing one definition object with manifest, layout, mapping, and behaviour flags.
3. Adding localised name, description, and spoken labels.
4. Registering the definition in the intended Home position.
5. Adding mapping and manifest tests, which the generic registry tests then cover automatically.

No navigation change, no new screen, no router change, and no audio-engine change are permitted as part of adding an instrument. If one seems necessary, that signals a missing behaviour flag and triggers an architecture discussion first.

### 7.4 Sample asset rules

- Samples are bundled in the app package. Nothing is downloaded.
- Each sample is trimmed, normalised to a consistent loudness target, and free of clicks at start and loop points.
- Sustained instruments use seamless loops or sufficiently long samples with defined loop points; percussive instruments use one-shot samples.
- Pitch shifting by playback rate is allowed only within the declared range per sample, typically a few semitones, to avoid chipmunk or muddy artefacts. Chromatic coverage comes from enough root samples, not extreme shifting.
- File naming encodes instrument and note or bol so the manifest can be audited by a human.
- Every sample's licence and source are recorded in the About screen data and in the repository. Samples without a clear licence do not ship.

---

## 8. Default Mappings

Mappings are defaults stored as data. They are designed around the tactile home row of a standard keyboard so a blind player can find position by touch, using the raised marks on the F and J keys as anchors. All mappings obey three rules: the same physical key always means the same relative position across melodic instruments, control keys are consistent across instruments, and no mapping uses a key that Android reserves for the system.

### 8.1 Shared control keys, all instruments

| Physical key | Action in Play Mode |
|---|---|
| Escape or system Back | Exit Play Mode, silencing all notes first |
| Z | Octave down, or transpose down where octave does not apply |
| X | Octave up, or transpose up where octave does not apply |
| C | Previous instrument, only if enabled in Settings; off by default to prevent accidents |
| V | Next instrument, only if enabled in Settings; off by default |
| Space | Instrument-specific hold action: sustain for Piano, bellows/drone hold for Harmonium where supported, strum down for Guitar, bass accent for Tabla |
| Arrow keys | Not musical. Left and Right adjust octave or transpose as an alternative to Z and X; Up and Down adjust volume. Arrows remain available to screen readers outside Play Mode. |

Volume keys, Power, Home, and Recent Apps are never captured. They belong to the system and the user.

### 8.2 Piano and Harmonium — shared chromatic layout

Piano and Harmonium share one physical layout so muscle memory transfers. The home row plays the white keys and the number-row-adjacent letter row plays the black keys, mirroring a real keyboard's geography: black keys sit between and behind white keys.

| Physical key | Piano note | Harmonium label with Sa at C |
|---|---|---|
| A | C | Sa |
| W | C sharp | komal Re |
| S | D | Re |
| E | D sharp | komal Ga |
| D | E | Ga |
| F | F | Ma |
| T | F sharp | tivra Ma |
| G | G | Pa |
| Y | G sharp | komal Dha |
| H | A | Dha |
| U | A sharp | komal Ni |
| J | B | Ni |
| K | C, next octave | Sa, upper |
| O | C sharp, next octave | komal Re, upper |
| L | D, next octave | Re, upper |
| P | D sharp, next octave | komal Ga, upper |
| Semicolon | E, next octave | Ga, upper |

Reading the table by rows: white keys run A, S, D, F, G, H, J, K, L, Semicolon for C through E of the next octave. Black keys run W, E, T, Y, U, O, P in the gaps, exactly where fingers expect them. The F and J tactile marks sit under Ma and Ni, giving the player two fixed landmarks per octave.

Behaviour differences come from the instrument definition, not the mapping:

- **Piano:** key-down strikes the note; key-up releases it with a short natural fade. Space holds the sustain pedal, keeping released notes sounding until Space is released or Play Mode exits.
- **Harmonium:** key-down starts the reed tone with a soft attack; the tone sustains for as long as the key is held and stops with a short release on key-up, imitating bellows pressure. Base Sa is selectable in Instrument Setup, and all sargam labels and spoken names follow the selected Sa. An optional Sa–Pa drone toggle is provided in Instrument Setup, off by default.

### 8.3 Tabla — bol layout

Tabla is percussion: each key is a bol, played on key-down, with no sustain and no key-up action except state cleanup. Dayan strokes sit under the right hand, bayan strokes under the left, and combined bols sit in the centre, mirroring the physical instrument.

| Physical key | Bol | Hand |
|---|---|---|
| A | Ge, bayan bass bend | Left |
| S | Ke, bayan flat | Left |
| D | Ka, bayan edge | Left |
| F | Dha, combined Ge plus Na | Both |
| G | Dhin, combined Ge plus Tin | Both |
| H | Na, dayan edge | Right |
| J | Tin, dayan resonant | Right |
| K | Ta, dayan flat | Right |
| L | Ti, dayan centre | Right |
| Semicolon | Tun, dayan open | Right |
| Space | Deep Ge accent | Left |

Rapid repeated strokes on the same key are musical and must retrigger cleanly; each stroke is a new voice, and older voices of the same bol are faded quickly to prevent muddy stacking. Z and X adjust dayan tuning in small steps where samples permit, otherwise they are announced as unavailable for Tabla rather than silently doing nothing.

### 8.4 Guitar — chord and string layout

Guitar supports two playing styles from one mapping. Number keys select and strum chords; home-row keys play individual strings of the currently selected chord voicing.

| Physical key | Action |
|---|---|
| 1 to 8 | Select and strum chord: C, D minor, E minor, F, G, A minor, B diminished, C upper voicing |
| Space or Down arrow | Strum down across the selected chord |
| Up arrow | Strum up across the selected chord |
| A, S, D, F, G, H | Individual strings low to high: E, A, D, G, B, high E, fretted to the selected chord |
| J | Muted strum or palm mute |
| K | Harmonic or open-string accent |
| Z and X | Capo down and up, transposing all chords |

A strum is a scheduled sequence of string voices with a few milliseconds between strings, direction-aware, produced by the audio engine from a single strum command. The UI and router never schedule individual string timings. Chord changes while strings ring let the previous chord decay naturally unless the mute key is used.

### 8.5 Mapping integrity rules

- Mappings reference physical keys, not characters, so a keyboard set to another language layout still plays by position.
- A mapping may leave keys unassigned. Unassigned musical-area keys in Play Mode produce no sound and, at most, a subtle haptic tick if haptics are enabled. They never trigger navigation or settings.
- Modifier combinations with Ctrl, Alt, or Meta are never musical notes. They pass through to the system or screen reader untouched, preserving shortcuts and accessibility commands.
- User remapping is out of scope for v1, but because mappings are data, a future remapping screen writes mapping overrides to DataStore without touching the router.

---

## 9. Physical KeyEvent Router

### 9.1 Responsibility and position

The router is the single entry point for hardware key events. The Activity forwards every key-down and key-up event to the router before Compose or the view hierarchy sees it, and the router returns a clear decision: consumed as music, consumed as a Play Mode control, or not consumed so normal Android and accessibility handling proceeds. No screen, composable, or ViewModel reads raw Android key events directly.

### 9.2 Key identity: scan code first

A physical key is identified primarily by its scan code, which represents the key's position on the keyboard, and secondarily by its Android key code. Position-based identity is essential for a tactile instrument: the player finds keys by touch, and the note must follow the finger position even if the keyboard's language layout would produce a different character. When a device reports a scan code of zero or an unknown scan code, the router falls back to key code identity. The mapping table stores both identifiers for each position so either path resolves to the same note.

### 9.3 Routing policy

- **Outside Play Mode:** the router consumes nothing except where Android itself requires handling. Arrow keys, Tab, Enter, Space, letters, and screen-reader quick-navigation keys behave exactly as in any well-built Android app.
- **Inside Play Mode:** keys present in the active instrument mapping, plus the shared control keys, are consumed as music or controls. All other keys pass through, including volume, system, and modifier combinations.
- **Entering and leaving:** the router's Play Mode flag is set by the Play ViewModel on entry and cleared on exit, before navigation completes, so a key held during transition cannot fire into the next screen.
- **Focus independence:** musical keys work regardless of which composable holds accessibility or input focus inside Play Mode. The player never has to hunt for a focused pad before playing.

### 9.4 Repeat, rollover, and release handling

- Key repeat is ignored for notes: a key-down event whose repeat count is greater than zero produces no new note, no retrigger, and no state change. Holding a harmonium key sustains one tone; it does not machine-gun retrigger.
- Tabla is the deliberate exception at the musical level, not the router level: repeated tabla strokes come from genuine repeated presses, each a fresh key-down after a key-up. Auto-repeat still never retriggers a bol.
- Multi-key rollover is fully supported. Chords of many simultaneous keys each produce their own note intent. The router tracks every key currently down in a set keyed by physical identity.
- Key-up always releases the matching note, even if the instrument, octave, or mapping changed while the key was held. The router remembers which note each physical key started, so release targets the started note, not whatever the key would mean now.
- A key-up for a key that is not tracked is ignored safely. A key-down for a key already tracked is ignored as a duplicate.
- If the keyboard disconnects, the window loses focus, or the app is backgrounded while keys are down, the router synthesises release for every tracked key and clears its set. No note may stick because its key-up was never delivered.

### 9.5 Stuck-note watchdog

A lightweight watchdog in the input layer reviews tracked keys and active voices. If a voice has sounded far beyond any plausible hold while its key is no longer tracked, or if router state and audio state disagree after a lifecycle event, the watchdog orders a full silence and clears pressed state. The watchdog is a safety net; normal release paths must make it unnecessary, and every watchdog intervention is treated as a bug to investigate, not as normal operation.

### 9.6 Touch parity

Touch pads, screen-reader activation of pads, and physical keys all converge on the same note-intent type. A pad press-and-hold behaves like a key hold for sustained instruments; a pad tap behaves like a quick press and release. This parity is tested: any note playable by keyboard is playable by touch and by screen reader, with the same label and the same sound.

---

## 10. TalkBack and Jieshuo Safety

This section is a hard product rule, not a preference.

### 10.1 The never-force rule

TactileBand never disables, suspends, pauses, toggles, or attempts to toggle TalkBack, Jieshuo, or any other accessibility service. It does not request an AccessibilityService, does not use accessibility APIs to intercept other apps, does not simulate accessibility gestures, and does not instruct the user that they must turn their screen reader off to use the app. The user's screen reader is their primary interface to the phone; the app works around it, never against it.

### 10.2 The honest technical reality

Screen readers may intercept some physical-keyboard input for quick navigation and commands before or instead of the app receiving it, and behaviour differs between TalkBack, Jieshuo, Android versions, and keyboard models. TactileBand handles this honestly:

- Outside Play Mode, screen-reader keyboard behaviour is completely untouched. Navigation by keyboard works as the user expects.
- Inside Play Mode, the app consumes the musical keys it receives. Keys the screen reader intercepts first simply do not reach the app, and the app does not fight for them.
- Onboarding and Help explain, in plain Urdu and English, that if some keys do not play while the screen reader is active, the user may choose to use their screen reader's own suspend or pass-through feature, entirely under their control, or may play using touch pads, which always work with the screen reader.
- The Keyboard Check step lets the user press keys and hear which ones arrive, so expectations are set by experience, not by a promise the app cannot keep.

### 10.3 Avoiding double speech

The app's own TTS and the screen reader must never talk over each other.

- If a screen reader is active and the user has not explicitly chosen app speech, announcements go through standard Android accessibility announcements and live regions, and the app TTS stays silent.
- If the user explicitly enables app speech in Settings, announcements use the TTS controller and accessibility live-region announcements for the same events are suppressed.
- Note-name speech during playing is off by default and, when enabled, is rate-limited so fast playing does not build an unusable speech queue.
- Entering Play Mode announces the instrument name and how to exit, once. Exiting announces the return to Home, once. Nothing repeats on rotation or recomposition.

### 10.4 Compose accessibility requirements

- Every interactive element has a clear content description or visible label, a minimum 48dp touch target, and a logical focus order matching the visual and reading order.
- Note pads expose their note name, sargam label where relevant, and pressed state to accessibility services. Pad grids are navigable in playing order.
- State changes that matter — instrument loaded, loading failed, octave changed, drone on or off — are announced politely. Rapid note presses are not announced.
- No information is conveyed by colour alone. Pressed state uses shape, label, or elevation change in addition to colour.
- The app respects system font scale, display size, dark theme, and reduced-motion settings. Layouts are tested at large font scales without clipped controls.
- Focus is never trapped. A screen-reader user can always reach Exit Play Mode, Instrument Setup, and system Back.

---

## 11. Play Mode Design

Play Mode is a distinct mode, not merely a screen, because it changes what physical keys mean. Its contract:

1. **Explicit entry.** The user selects an instrument on Home. The app announces the instrument, loads its samples, and states how to exit.
2. **Immediate playability.** Once loaded, every mapped key and pad plays with no further setup, login, or permission prompt.
3. **Visible and spoken state.** Instrument name, octave or capo position, base Sa where relevant, sustain or drone state, and loading or error state are visible and available to the screen reader.
4. **Safe exit.** Exit control, system Back, and Escape all silence audio, clear pressed state, release audio focus appropriately, and return to Home.
5. **No traps.** Dialogs do not appear during play. Errors that occur mid-play silence safely and present a recoverable message after exit or as a non-modal banner with an accessible action.
6. **Screen behaviour.** If the user enables keep-screen-on for Play Mode in Settings, the screen stays awake only while Play Mode is active. The setting is off by default to protect battery, and the choice is the user's.

Play Mode state is session state. Leaving and re-entering an instrument starts clean: no held notes, default octave unless the user saved a preference, sustain off, drone off unless saved. Clean starts prevent surprising sound.

---

## 12. Audio Engine Abstraction

### 12.1 Interface contract

The audio engine is accessed only through an interface in the audio package. The contract is described here by operation; exact Kotlin signatures are an implementation detail that must preserve these semantics.

| Operation | Inputs | Behaviour | Failure handling |
|---|---|---|---|
| Prepare instrument | Instrument definition and sample manifest | Loads and decodes the sample bank asynchronously, reports readiness or failure through a callback or Flow | Failure leaves the engine silent and reports which instrument failed; retry is safe |
| Note on | Sample identifier, velocity or gain, pitch-shift rate, loop flag, priority | Starts a voice and returns a voice handle; steals the lowest-priority oldest voice if the limit is reached | Unknown sample is a no-op with a logged error, never a crash |
| Note off | Voice handle, release style | Stops the voice with the instrument's release fade, or lets it decay for percussive instruments | Releasing an already-finished voice is a safe no-op |
| Strum | Ordered string samples, direction, spacing, gain | Schedules string voices with musical spacing as one atomic command | Partial failure plays the strings that loaded |
| Set master volume | Normalised volume value | Applies smoothly without clicks or zipper noise | Out-of-range values are clamped |
| Silence all | Reason, for diagnostics | Stops every voice immediately with a short anti-click fade and clears voice state | Always succeeds; safe to call repeatedly and from lifecycle events |
| Release | None | Frees all native and pool resources; engine must be re-prepared before reuse | Safe to call when already released |

The interface exposes readiness and error as observable state so the Play ViewModel can drive loading UI without polling. It does not expose SoundPool stream identifiers, native pointers, or any implementation type to callers. Voice handles are opaque.

### 12.2 SoundPool implementation, v1

- One SoundPool instance serves the whole app, created with music-stream audio attributes so volume follows the media volume and behaves correctly with headphones and Bluetooth audio.
- Maximum streams is set generously for polyphony, in the range of 32, while per-instrument voice limits in the definitions keep actual usage musical and prevent CPU overload.
- Samples for the selected instrument are loaded on entry to Play Mode; the previously used instrument's bank may be kept loaded for fast switching if memory allows, and is unloaded under memory pressure.
- Loading completion is tracked per sample. Play Mode becomes playable when the bank reports complete; a bank that partially fails still plays its loaded notes and reports the missing ones in the error state.
- Pitch shifting uses playback rate within each sample's declared range. Looping is used for sustained harmonium and drone samples with prepared loop points.
- Release fades are short and click-free within SoundPool's capabilities. Where SoundPool cannot fade a single stream smoothly, samples are prepared with natural release tails and stop behaviour is chosen per instrument category to avoid audible clicks.
- All SoundPool calls happen from a controlled dispatcher or are internally synchronised. The key-press path never blocks on file input/output, decoding, or lock contention with loading.

### 12.3 Voice allocation

The voice allocator tracks active voices with their instrument, note, start time, priority, and sustain state. When a new note needs a voice and the limit is reached, it steals in this order: already-released decaying voices first, then the oldest voice of the same note, then the oldest lowest-priority voice. Sustained harmonium notes under held keys and the drone are protected from stealing while any stealable voice exists. Voice stealing fades rather than hard-cuts wherever the engine allows.

### 12.4 Oboe migration path

Oboe is the planned upgrade when SoundPool's limits — release-fade control, effects, sample-accurate strumming, or latency on low-end devices — become the binding constraint. The migration is designed now so it stays a contained change:

1. Implement the same audio-engine interface in the audio/oboe package using Oboe over AAudio with an OpenSL ES fallback for older devices.
2. Move sample storage to decoded PCM in native memory, with a lock-free command queue from Kotlin to the audio callback. The callback never allocates, locks, logs, or calls back into Kotlin.
3. Add native mixing, per-voice envelopes, and optional reverb only after parity with SoundPool behaviour is proven.
4. Run both engines against the same contract test suite: note on/off, voice stealing, strum timing, silence-all, lifecycle release, and error cases.
5. Select the engine through the factory, initially behind an internal setting for testing, then as the default once device-matrix results justify it. SoundPool remains the fallback for devices where the native path misbehaves.
6. UI, input, mappings, definitions, and settings do not change at any step. If they appear to need change, the interface contract is revised deliberately first.

### 12.5 Audio focus and routing

- The app requests transient audio focus suitable for a musical instrument when entering Play Mode and abandons it on exit.
- Permanent focus loss silences all notes. Transient loss, such as a notification or call waiting tone, ducks or pauses according to the user's setting, defaulting to silence for calls.
- Becoming-noisy events, such as wired headphones being unplugged, silence all notes immediately so sound never blasts unexpectedly from the speaker.
- Bluetooth audio route changes clear pressed state and silence, because latency characteristics change and held notes cannot be trusted across the switch.

---

## 13. TTS Controller

### 13.1 Contract

Speech is accessed only through a speech-controller interface in the tts package, with operations to initialise, speak an announcement with a priority, stop current speech, apply language and rate settings, report readiness, and shut down. Callers pass message text already localised through string resources, or a string-resource reference with arguments. The controller never builds product sentences itself.

### 13.2 Policy

- **Priorities:** critical announcements, such as an error that blocks playing, interrupt current speech. Normal announcements, such as entering Play Mode, queue after or replace stale normal announcements. Note-name speech is lowest priority and is dropped if a newer note arrives.
- **No queue build-up:** the controller keeps at most one pending normal announcement. Stale announcements are discarded, because hearing where you were three screens ago is worse than silence.
- **Language:** Urdu and English are supported, following the app language setting, with graceful fallback to the device default voice if the requested language is unavailable. The fallback is announced once in Settings, not on every utterance.
- **Rate:** user-adjustable within a safe range, applied to new utterances without restarting the engine.
- **Music ducking:** speech does not duck the instrument by default, because the user is playing. Critical announcements may briefly lower music volume if the user enables that setting.
- **Lifecycle:** speech stops on leaving Play Mode if it concerns play, stops entirely when the app is backgrounded, and the engine shuts down with the process composition root. Speech never continues from a backgrounded app.
- **Unavailable TTS:** if no speech engine is available, the controller reports unavailable, the app relies on accessibility announcements and visible text, and Settings explains the situation. The app remains fully playable.

### 13.3 Relationship to screen readers

The speech policy in Section 10.3 is enforced in one place: a speech-policy component decides, per announcement, whether it goes to app TTS, to an accessibility announcement, or to visible text only, based on screen-reader activity and the user's explicit speech setting. Screens and ViewModels do not make this decision individually, which prevents inconsistent double speech.

---

## 14. Persistence with DataStore

### 14.1 Choice

Preferences DataStore is the only persistence mechanism in v1. The settings set is small, flat, and non-relational, so a database would add migration and testing cost without benefit. If recording, user mappings with history, or a song library arrive later, Room is introduced then for that data, and DataStore remains for settings.

### 14.2 Schema

| Key | Type | Default | Validation and notes |
|---|---|---|---|
| schema_version | Integer | 1 | Checked on startup; drives migrations in Section 14.3 |
| onboarding_completed | Boolean | false | Set when Onboarding is finished or skipped |
| last_instrument_id | String | harmonium | Must match a registry identifier; unknown values fall back to the first instrument |
| master_volume | Float | 0.8 | Clamped to 0.0–1.0 on read and write |
| speech_enabled | Boolean | false | Explicit user choice; screen-reader announcements are used when false |
| speech_language | String | system | One of system, Urdu, English; unknown values fall back to system |
| speech_rate | Float | 1.0 | Clamped to a safe range, 0.5–2.0 |
| note_name_speech | Boolean | false | Off by default; rate-limited when on |
| haptics_enabled | Boolean | true | Subtle tick on pad press and unassigned key |
| keep_screen_on_in_play | Boolean | false | Applies only inside Play Mode |
| instrument_switch_keys_enabled | Boolean | false | Enables C and V instrument switching in Play Mode |
| harmonium_base_sa | String | C | One of the twelve pitch classes; invalid values fall back to C |
| harmonium_drone_enabled | Boolean | false | Restored on entering Harmonium only |
| piano_sustain_default | Boolean | false | Sustain still requires Space unless this is on |
| guitar_capo | Integer | 0 | Clamped to 0–7 |
| per_instrument_octave | Map-like encoded string | Empty | Octave offset per instrument identifier, each clamped to its definition's range |

### 14.3 Rules

- The repository exposes settings as a Flow of one immutable settings object and offers specific update operations. Screens never write raw keys.
- Every read validates and clamps. Corrupt or out-of-range values fall back to defaults field by field; one bad value never wipes all settings.
- DataStore corruption handling replaces a corrupt file with defaults and records a diagnostic. The app starts normally.
- Migrations are additive where possible. Renaming or repurposing a key requires a schema-version bump and a migration that preserves the user's value.
- Writes are asynchronous and debounced for slider-like settings such as volume, so dragging a control does not thrash storage.
- Nothing personal is stored: no names, no contacts, no usage history, no timestamps of playing sessions. Settings are excluded from cloud backup rules only if a future setting becomes sensitive; current settings are safe to back up, and the backup configuration states this deliberately.

---

## 15. Threading and Latency

### 15.1 Threading model

| Work | Where it runs | Rules |
|---|---|---|
| Compose UI, navigation, accessibility semantics | Main thread | No file input/output, no decoding, no blocking calls |
| Key-event routing and note-intent creation | Main thread, in the Activity dispatch path | Must be allocation-light and effectively instantaneous; it only looks up mappings and emits intents |
| ViewModel state updates | Main-confined StateFlow updates | State objects are immutable; updates are atomic |
| Sample loading and decoding | IO dispatcher, with SoundPool's internal loading | Never blocks first frame of Play Mode; readiness is reported asynchronously |
| Settings reads and writes | DataStore's IO handling | Collected as Flow; writes are fire-and-forget with error handling |
| TTS calls | Controller-internal handling, initialised off the critical path | Speech never delays a note |
| Future Oboe callback | Real-time audio thread | No allocation, locking, logging, or Kotlin calls in the callback |

Coroutines are structured: each ViewModel owns its scope through the Android lifecycle, the composition root owns process-level scopes, and no fire-and-forget global scope is used. Cancellation of Play Mode cancels loading and announcement work for that session.

### 15.2 Latency budget

Latency is the product. A tactile instrument that lags feels broken, especially to a player who cannot see a visual response.

| Segment | Budget | Notes |
|---|---|---|
| Physical key press to Android key event | Outside app control | Bluetooth keyboard and device dependent; measured in testing, not promised |
| Key event to note intent | Under 1 millisecond | Hash-map lookup and set update only |
| Note intent to audio-engine command | Under 1 millisecond | Direct call through ViewModel; no queue hop on the play path |
| Engine command to audible sound, SoundPool | Target under 30 milliseconds on a mid-range device | Measured per device in the test matrix; Oboe path targets under 15 milliseconds |
| Touch pad press to audible sound | Same engine budget | Touch path shares the note-intent pipeline |
| Octave or transpose change announcement | Under 300 milliseconds | Speech is off the note path |

The play path performs no disk access, no string formatting for logging, no reflection, and no synchronisation that can contend with loading. Debug latency instrumentation, measuring key-down timestamp to engine command, is available in debug builds and removed or disabled in release.

### 15.3 Bluetooth realities

Bluetooth keyboards and Bluetooth audio each add latency outside the app's control, and combined they can be noticeable. Help content states this plainly and recommends wired headphones or the device speaker for the tightest response, and a wired USB keyboard where available. The app never compensates by delaying visuals or speech to match audio; the fastest honest response is the goal.

---

## 16. Lifecycle and Silencing

Silence is the safe state. Every ambiguous transition silences first and asks questions later.

| Event | Required behaviour |
|---|---|
| Leaving Play Mode by any route | Silence all, clear pressed keys, stop play-related speech, release sustain and drone |
| App backgrounded, Home pressed, or recent-apps switch | Silence all, clear pressed keys, stop speech, keep settings and navigation state for return |
| Screen turns off | Silence all and clear pressed state |
| Incoming or outgoing phone call | Silence all on audio-focus loss; do not auto-resume notes after the call |
| Audio focus permanent loss to another app | Silence all; require a fresh key press to play again |
| Headphones unplugged, becoming-noisy | Silence all immediately |
| Bluetooth keyboard disconnects | Synthesise release for all tracked keys, silence sustained notes, announce disconnection politely if in Play Mode |
| Bluetooth audio route changes | Silence all and clear pressed state |
| Activity destroyed or process ending | Silence, release audio engine and TTS in order, no leaked streams |
| Configuration change, rotation, font-scale change | Preserve instrument, octave, and settings; do not replay announcements; held notes may be silenced for safety but state remains coherent |
| Low-memory warning | Unload non-active instrument banks; active instrument keeps playing if possible, otherwise silences with a recoverable message |

Returning to the app never resumes sound on its own. The user presses a key, and only then does the instrument sound. This rule has no exceptions.

---

## 17. Error Handling

### 17.1 Principles

- Playing must degrade, not collapse. A missing sample disables one note, not the instrument. A failed instrument disables that instrument, not the app. A failed TTS engine disables app speech, not playing.
- Errors are spoken and shown in plain language with a recovery action. Error codes and stack traces never reach the user.
- No error dialog appears while notes are sounding. Silence first, then inform.
- Retrying is always safe: preparing an instrument twice, releasing twice, silencing twice, and stopping speech twice are all harmless.

### 17.2 Error taxonomy

| Category | Example | User experience | Recovery |
|---|---|---|---|
| Sample bank load failure | Corrupt or missing sample | Play Mode shows and speaks that the instrument could not load, with Retry and Back | Retry reloads; other instruments remain available |
| Partial sample failure | One note missing | Instrument plays; affected pad is marked unavailable | Automatic on next app update; logged for diagnosis |
| Audio engine failure | SoundPool creation fails | Clear message that sound is unavailable on this device | Retry, or exit gracefully; app navigation still works |
| TTS unavailable | No speech engine installed | Settings explains; accessibility announcements carry messages | User installs or enables a speech engine; app rechecks on return |
| Settings corruption | DataStore file unreadable | App starts with default settings, brief notice in Settings | Automatic; user re-applies preferences |
| Keyboard disconnect | Bluetooth keyboard sleeps or drops | Notes silence; polite announcement; touch pads keep working | Reconnect keyboard; playing resumes on next key press |
| Unknown instrument identifier | Settings from a newer version | Falls back to first instrument | Automatic |
| Unexpected exception in play path | Defect | Silence all, return to a stable screen, plain apology message | User re-enters Play Mode; defect fixed in update |

### 17.3 Logging and diagnostics

Release builds log sparingly to the system log with no personal data. There is no remote crash reporting in v1 because there is no backend and no consent flow for data collection. A future opt-in diagnostics feature would require a privacy revision first. Debug builds may log mapping resolution, voice counts, and latency measurements.

---

## 18. Testing Architecture

### 18.1 Layers

| Layer | What is tested | Approach |
|---|---|---|
| Unit, JVM | Registry validation, mapping integrity, router repeat and rollover logic, voice-stealing policy, settings validation and clamping, speech-policy decisions, state reducers | Fast tests with fake audio engine, fake speech controller, and in-memory settings; run on every commit |
| Contract | Audio-engine interface semantics | One suite run against SoundPool implementation and, later, the Oboe implementation, guaranteeing migration parity |
| Compose UI | Screen rendering from state, focus order, content descriptions, pad pressed state, navigation order, error and loading states | Compose testing with semantics assertions; screenshot tests for large font and dark theme |
| Instrumented, device | Real SoundPool loading, physical key-event injection, lifecycle silencing, audio-focus behaviour, DataStore persistence across process death | Emulator for breadth, real devices for audio and Bluetooth truth |
| Accessibility | TalkBack and Jieshuo walkthrough of every screen, keyboard-only navigation outside Play Mode, touch-pad playing with screen reader | Manual scripted passes on real devices plus automated accessibility checks in UI tests |
| Latency | Key-down to engine command, engine command to audible output on reference devices | Debug instrumentation and, where possible, external measurement; tracked per release |
| Soak | Rapid playing, many simultaneous keys, repeated enter/exit of Play Mode, keyboard connect/disconnect cycles | Automated event injection plus manual playing sessions; watch for stuck notes, voice leaks, and memory growth |

### 18.2 Specific mandatory tests

- Repeat key-down events never retrigger a note on any instrument, including Tabla.
- Releasing a key after an octave change stops the originally started note.
- Disconnecting the keyboard with keys held leaves no sounding note.
- Backgrounding, calling, and unplugging headphones each silence within the lifecycle handling, verified on a real device.
- Every mapping references existing notes, every note references an existing sample, and no key maps twice in one instrument.
- Settings survive process death, corrupt values fall back field by field, and unknown instrument identifiers fall back safely.
- With a screen reader active and app speech off, announcements are delivered once, through accessibility, with no app TTS output.
- Play Mode cannot be entered except by explicit instrument selection, and every exit route silences before navigating.

### 18.3 Device matrix

Testing covers at minimum: a low-end Android device representative of the target market, a mid-range device, a current flagship, one device with TalkBack, one with Jieshuo where obtainable, a Bluetooth keyboard, a USB keyboard, wired headphones, and Bluetooth audio. Minimum supported Android version is set deliberately to balance SoundPool and Compose support against device reach in the target market, and the matrix includes that minimum version.

---

## 19. CI with GitHub Actions

Continuous integration runs on GitHub Actions. It builds and verifies; it does not deploy to users automatically in v1.

- **Triggers:** every push and pull request to the main branch, plus manual dispatch for release builds.
- **Verify job:** checks out the repository, sets up the pinned JDK and Android SDK, restores the Gradle cache, runs lint and static analysis, runs unit tests including registry and mapping tests, and assembles a debug build. Failure blocks merge.
- **Instrumented job:** runs Compose UI and instrumented tests on an emulator for pull requests affecting UI, input, or audio, and on a schedule for the full suite, balancing speed against coverage.
- **Accessibility checks:** automated accessibility assertions run inside the UI test suite; manual TalkBack and Jieshuo passes remain a release checklist item because automation cannot judge spoken experience.
- **Release job:** on a version tag, builds the signed Android App Bundle using signing secrets stored in GitHub Actions secrets, never in the repository. The bundle and mapping files are stored as workflow artifacts for manual upload to Play Console.
- **Dependency hygiene:** dependency versions are pinned through the Gradle version catalog, updates arrive as reviewable pull requests, and the build fails on known-vulnerable dependencies where tooling supports it.
- **Reproducibility:** Gradle wrapper version, JDK version, and Android Gradle Plugin version are pinned in the repository so CI and local builds agree.

No CI job has access to user data, because the app collects none. Release signing keys are the only secrets, and their handling follows the store-listing runbook.

---

## 20. Security and Privacy

- **No network:** the app declares no Internet permission. This is verifiable by users and by Play Store data-safety review, and it is a headline privacy feature.
- **No accounts or identifiers:** no sign-in, no advertising identifier access, no device fingerprinting, no analytics, no trackers, no third-party SDKs that phone home.
- **Minimal permissions:** v1 requests no dangerous permissions. Optional haptics use the normal vibrate permission only if required by the chosen implementation, declared and explained. Microphone, contacts, location, storage, and accessibility-service permissions are never requested.
- **Exported components:** only the launcher Activity is exported. No deep links, no exported providers, no broadcast receivers beyond system lifecycle and audio events handled internally.
- **Data at rest:** settings contain preferences only. Backup rules are declared explicitly. Nothing sensitive exists to encrypt, and no custom cryptography is introduced.
- **Supply chain:** dependencies are few, pinned, and from reputable sources. Sample licences are documented. The release bundle is signed with a protected key, and Play App Signing is used where available.
- **Play Data Safety:** the declaration states no data collected and no data shared, which is accurate because of the offline design. Any future feature that changes this requires a privacy and architecture revision before implementation.

---

## 21. Performance Budgets

Budgets are release gates. Exceeding one requires either optimisation or an explicit, recorded decision.

| Metric | Budget | Measurement |
|---|---|---|
| Cold start to Home, mid-range device | Under 2 seconds | Startup tracing on reference device |
| Home to playable Play Mode, samples loading | Under 1.5 seconds for the selected instrument | Instrumented timing from selection to ready state |
| Key event to engine command | Under 1 millisecond | Debug latency instrumentation |
| Engine command to audible sound, SoundPool | Target under 30 milliseconds | Device-matrix measurement per release |
| Frame rendering in Play Mode | 60 frames per second sustained, no jank during rapid playing | Frame metrics during soak test |
| Memory, playing one instrument | Under 150 MB total process footprint on mid-range device | Profiler during soak test |
| Sample memory per instrument bank | Under 40 MB decoded | Manifest audit plus profiler |
| Installed size | Under 80 MB for v1 with four instruments | Bundle analysis; sample compression reviewed per instrument |
| Battery | No measurable drain when backgrounded; no wakelocks held outside optional keep-screen-on in Play Mode | Battery historian spot-check per release |
| Simultaneous voices | Per-instrument limits enforced; hard ceiling at SoundPool stream limit | Voice-allocator tests and soak test |

Sample quality is balanced against size deliberately: mono or joint-stereo compressed samples where the instrument allows, consistent sample rate across the bank, and no silent padding. Instruments 5–9 each bring a size budget so growth stays controlled.

---

## 22. Future Evolution

In priority order, each item building on the contracts above without breaking them:

1. **Oboe engine** behind the existing interface, per Section 12.4, when latency or envelope control demands it.
2. **Instruments 5–9** through the registry, per Section 7.3.
3. **User key remapping**, writing mapping overrides to DataStore, with conflict validation reusing registry rules.
4. **Recording and playback** of performances, introducing Room and file management only at that point, with explicit storage and sharing consent.
5. **Practice features**, such as guided sargam exercises, built as new content inside Play Mode and Help rather than new top-level screens, unless an architecture revision reorders navigation.
6. **MIDI keyboard input** as an additional input source emitting the same note intents, leaving the router and audio paths unchanged.

Each future item must preserve the locked rules: offline-first, no forced screen-reader behaviour, explicit Play Mode, silence on every ambiguous transition, and data-driven instruments.

---

## 23. Definition of Done for v1 Architecture

The implementation conforms to this architecture when:

- All four instruments play by physical keyboard, touch, and screen reader, through one note-intent pipeline.
- The screen order in Section 5 is exactly what the user experiences.
- No code path lets UI touch SoundPool or TextToSpeech directly.
- No permission, network call, account, advertisement, or tracker exists in the release build.
- TalkBack and Jieshuo are never toggled, fought, or talked over.
- Every silencing event in Section 16 is demonstrated on a real device.
- Registry, mapping, router, and settings tests pass in CI on every commit.
- Performance budgets in Section 21 are measured and met, or exceptions are recorded with reasons.

TactileBand succeeds when a blind musician can open the app, pick the harmonium, and play — with their screen reader respected, their keyboard under their fingers, and nothing between them and the music.
