# TactileBand — Roadmap and Atomic Task List

**Status:** Locked v1 execution plan, empty repository to Play Store.
**Companions:** `CLAUDE.md` (master rules), `docs/01_PRD.md`,
`docs/02_ARCHITECTURE.md`, `docs/03_UI_UX_SPEC.md`.
**Rule of use:** checkbox tasks **strictly in order, ONE at a time**; never
start the next until the previous acceptance passes with evidence.

---

## 1. Locked specification snapshot

Every task serves only this specification:

- **Free, blind-first, community-first Android app.** No ads, accounts,
  paywall, subscriptions, in-app purchases, backend, analytics, web wrapper,
  or `INTERNET` permission in v1. English UI only, in string resources.
- **Kotlin + Jetpack Compose (Material 3)**, single activity, Compose
  navigation. No XML screen layouts or navigation fragments.
- Instruments, always in this order: **1 Harmonium, 2 Tabla, 3 Piano,
  4 Guitar**. Future instruments take 5–9.
- Primary input: **external physical QWERTY keyboard** (Bluetooth/USB-OTG),
  home row **ASDF / JKL;**. Touch fallback for every playable action, never
  the only way to play. Keys map by physical `KeyEvent.keyCode`, never typed
  character; `repeatCount > 0` never retriggers. Forbidden keys (Alt+Tab,
  Esc, Home, Power, Caps Lock, Meta, Ctrl combinations) are never relied on
  or intercepted.
- **Play Mode:** Start Playing speaks the exact prompt below; the user
  suspends TalkBack/Jieshuo by their own method — the app never force-toggles
  a screen reader. **Backspace once** = panic (stop all sound); **Backspace
  twice** = exit. System Back mirrors Backspace; on-screen Stop/Exit equal
  Backspace once/twice. Enter then 1–4 switches instrument; Up/Down arrows
  change octave; Left/Right change root (Sa); Space is per-instrument
  expression, never a note alone.
- Exact Start TTS: "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."
- Exact Exit TTS: "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."
- **Zero auto-TTS while playing.** Speech only on Start/Exit transitions,
  brief instrument name after Enter + 1–4, Alt+I/S/O/T/L/R/H on demand, and
  inside Keyboard Check.
- Audio v1 is **SoundPool** behind one engine interface; **Oboe** only later,
  on measured need, behind the same interface. Persistence is **offline
  DataStore (Preferences)** for settings only; no Room for settings.
- Founder is **mobile-only, $0 budget**: builds, tests, signing, and artifacts
  run on **GitHub Actions** (APK for testing/sharing, AAB for store). No PC,
  paid account, API key, or paid software may be required.
- Drawer order locked: **Home, Settings, Keyboard Check, Key Guide,
  About & Credits — always last**. Home: top bar, hamburger **top-right**,
  truthful status line below, numbered instruments 1–4; selecting one opens
  Setup, never straight into sound.
- Instruments are **data-driven** (definition + samples + credits), so 5–9
  need no core-engine, navigation, or key-handler rewrite.

### 1.1 Known conflicts — read before coding

Docs 01–03 disagree with `CLAUDE.md` in places: Esc as Play Mode exit,
different melodic/Tabla/Guitar maps, different Alt meanings (including Alt+S
as Stop, Alt+E as Exit), splash welcome chord, app TTS rate/pitch settings,
scan-code-first key identity. **`CLAUDE.md` wins every conflict.** T02
reconciles docs 01–03 before feature code. Until then, implement nothing that
exists only in docs 01–03. A genuine product choice inside a conflict goes to
the founder; never silently pick the newer or easier text.

## 2. How to use this roadmap

### 2.1 The one-task rule

1. Pick the first unticked task (the list is sequential; dependencies are
   therefore already done).
2. Give the AI tool **that task's prompt only**, plus this document,
   `CLAUDE.md`, and the spec sections the task names.
3. It implements only that task — code, tests, doc-sync — on one branch, one
   pull request.
4. Verify the **acceptance check** with evidence: CI run, test output, or a
   described device check. "It should work" is not evidence.
5. Only then tick the checkbox, update `docs/PROGRESS.md`, merge, and start
   the next task. A failed task stays unticked and is fixed first.

Never run two code tasks in parallel (named non-code prep, e.g. T52
recruiting, may run alongside).

### 2.2 Universal prompt wrapper

Each task prompt is shorthand, wrapped every time in this standing instruction:

> Read `CLAUDE.md` completely, then §§1–2 of this roadmap, then the spec
> sections the task names. Restate the task in one plain-English paragraph
> and name any locked decision it touches. On conflict with a locked
> decision, stop and ask the founder. Implement **only this task** — no
> drive-by refactors, extra features, or placeholders. Write its tests,
> update its docs, run lint and tests, confirm the GitHub Actions APK build.
> Report: what changed, evidence for the acceptance check, what the founder
> should try on the phone, open risks. Never ask for passwords, OTPs, visual
> checking, or PC steps. Stop when done; do not start the next task.

### 2.3 Branch and evidence discipline

- One branch/pull request per task: `task/Txx-short-name`; commit messages in
  simple English with the task ID.
- Pull requests state behaviour change, accessibility impact, key-map impact,
  test evidence, doc updates. "Minor fixes" is not a description.
- Never merge failing CI or weaken a test to go green. Never commit secrets,
  signing keys, tokens, personal data, or unlicensed assets.
- Every merge leaves the app installable, last milestone working; paused
  work is recorded in `docs/PROGRESS.md` with its next step.
- **Order, not dates:** a mobile-only founder using AI tools and community
  testers cannot honestly promise calendar dates. Progress = ticked tasks and
  passed milestones. An oversized task is split into lettered sub-tasks
  (T26a, T26b) in this document first, each with goal, files, dependencies,
  acceptance, and prompt.

## 3. Milestones — MVP to Play Store

| Milestone | After | Proof |
|---|---|---|
| M0 Spec frozen | T03 | One consistent spec; no conflicting maps, exits, Alt meanings. |
| M1 Installable skeleton | T12 | Actions APK installs; drawer/Home/Setup/Play shell navigate accessibly. |
| M2 MVP vertical slice | T27 | Harmonium end to end: Setup → exact Start prompt → home-row playing, zero auto-TTS → Backspace panic/exit → exact Exit prompt. One instrument, fully honest — the riskiest ideas proven first. |
| M3 Four-instrument alpha | T39 | All four playable by keyboard and touch; trusted testers only. |
| M4 Feature-complete beta | T46 | Settings/setup persist offline; onboarding and About complete. |
| M5 Accessibility RC | T51 | TalkBack + Jieshuo passes, large-font/contrast, latency, interruptions. |
| M6 Blind-tester sign-off | T55 | ≥3 blind musicians complete core flows unaided; blockers fixed. |
| M7 Public free release | T57 | Signed APK on GitHub Releases; aeroplane-mode verified. |
| M8 Play Store release | T60 | AAB via Play testing tracks to production — only if the founder approves any store cost (T58). |

Play developer registration has historically carried a one-time fee, so under
the $0 rule the GitHub Release (M7) is the guaranteed launch and never waits
for the store. T58–T60 run when the founder personally accepts any fee/account
requirement, or a free route exists. No agent spends money or promises a
store date for the founder.

## 4. Phase map

Phase 0 Repository/documents (T01–T06) → Phase 1 Skeleton/navigation
(T07–T12) → Phase 2 Audio/speech engines (T13–T17) → Phase 3 Keyboard
router/Play Mode contract (T18–T23) → Phase 4 Harmonium (T24–T27, MVP) →
Phase 5 Tabla (T28–T32) → Phase 6 Piano (T33–T35) → Phase 7 Guitar
(T36–T39) → Phase 8 Settings/persistence (T40–T43) → Phase 9
Onboarding/About (T44–T46) → Phase 10 Accessibility hardening (T47–T51) →
Phase 11 Blind-musician testing (T52–T55) → Phase 12 Release (T56–T60) →
post-v1 conditional (T61–T62).

---

## 5. Atomic tasks

Each task: goal, files it may touch (a boundary — extras need a stated PR
reason), dependencies, acceptance check, and AI prompt (§2.2 wrapper).

### Phase 0 — Repository and documents

- [ ] **T01 — Create the repository and its ground rules**
  - Goal: A public-or-private GitHub repository the founder can operate from a
    phone, containing `CLAUDE.md`, `docs/01–03`, this roadmap, a README, a
    `.gitignore` that excludes keystores, secrets, and build output, and a
    licence decision recorded but not assumed.
  - Files: `README.md`, `.gitignore`, `CLAUDE.md`, `docs/*`,
    `LICENSE` only if the founder has chosen one.
  - Dependencies: None.
  - Acceptance: Repository opens on a phone browser; README states what
    TactileBand is, who it is for first, that it is free and offline, the four
    instruments, the keyboard requirement with touch fallback, and that builds
    run on GitHub Actions. No secret or keystore file exists in history.
  - Prompt: "Do T01 only (§2.2 wrapper)."

- [ ] **T02 — Reconcile docs 01–03 to CLAUDE.md**
  - Goal: One consistent specification. Every conflict named in section 1.1 —
    Play Mode exit, melodic/Tabla/Guitar maps, Alt meanings, splash sound,
    TTS settings, key identity, onboarding content, drawer labels — is
    resolved in favour of `CLAUDE.md`, or escalated to the founder as a real
    product choice with options and consequences.
  - Files: `docs/01_PRD.md`, `docs/02_ARCHITECTURE.md`,
    `docs/03_UI_UX_SPEC.md`, and `CLAUDE.md` only with founder approval.
  - Dependencies: T01.
  - Acceptance: A conflict table in the pull request lists every
    disagreement found, how it was resolved, and which document changed.
    Searching the docs finds no Esc-to-exit, no Alt+S-as-Stop, and no second
    key map. Exact Start/Exit phrases are identical everywhere they appear.
  - Prompt: "Do T02 only (§2.2 wrapper)."

- [ ] **T03 — Decision log, asset register, changelog, progress file**
  - Goal: The four living records exist before code does: `docs/DECISIONS.md`
    (date, options, decision, reasoning), `docs/ASSETS_AND_LICENCES.md`
    (every sample, image, font, icon, library: source, author, licence),
    `CHANGELOG.md` in simple English, and `docs/PROGRESS.md` naming the
    current task and milestone.
  - Files: `docs/DECISIONS.md`, `docs/ASSETS_AND_LICENCES.md`,
    `CHANGELOG.md`, `docs/PROGRESS.md`.
  - Dependencies: T02.
  - Acceptance: Decision log already records the T02 resolutions, the
    proposed `minSdk` with reasoning for affordable phones, and the $0
    distribution decision (GitHub Release first, Play Store conditional).
    Asset register states "unknown origin means it does not ship".
  - Prompt: "Do T03 only (§2.2 wrapper)."

- [ ] **T04 — Gradle project skeleton, Kotlin and Compose only**
  - Goal: A minimal single-module Android project: Kotlin DSL build files,
    version catalog, single `MainActivity`, Compose Material 3, application ID
    and SDK levels from the decision log, no `INTERNET` permission, no
    third-party dependency beyond AndroidX/Jetpack and Kotlin standard library.
  - Files: `settings.gradle.kts`, `build.gradle.kts`,
    `gradle/libs.versions.toml`, `app/build.gradle.kts`,
    `app/src/main/AndroidManifest.xml`, `MainActivity.kt`, theme files.
  - Dependencies: T03.
  - Acceptance: Project structure matches `CLAUDE.md` section 10 package
    plan; manifest permissions are listed in the pull request and contain no
    network, microphone, contacts, location, or storage permission; no Java
    source files; no XML screen layouts.
  - Prompt: "Do T04 only (§2.2 wrapper)."

- [ ] **T05 — GitHub Actions debug APK pipeline**
  - Goal: Every push and pull request builds a debug APK on GitHub Actions and
    uploads it as a clearly named artifact (app name, version, build type)
    that the founder can download and install from a phone.
  - Files: `.github/workflows/build.yml`, `README.md` build section.
  - Dependencies: T04.
  - Acceptance: A real Actions run is green, the artifact downloads on a
    phone, and the APK installs and opens to the skeleton screen. The report
    includes the run link and plain-English install steps.
  - Prompt: "Do T05 only (§2.2 wrapper)."

- [ ] **T06 — Lint and test harness with architecture guards**
  - Goal: ktlint (or equivalent free formatter/linter), unit tests, and
    Compose UI tests run in CI on every push. Seed guard tests assert: drawer
    order data, instrument order 1–4, exact Start/Exit TTS strings, forbidden
    keys list, and that no `INTERNET` permission is declared.
  - Files: `.github/workflows/build.yml`, lint configuration,
    `app/src/test/**`, `app/src/androidTest/**`.
  - Dependencies: T05.
  - Acceptance: CI runs lint plus tests and fails if any seed guard is
    deliberately broken in a throwaway check, then passes on the real code.
    Test names read as plain English sentences about locked decisions.
  - Prompt: "Do T06 only (§2.2 wrapper)."

### Phase 1 — App skeleton and navigation

- [ ] **T07 — Theme, strings, and accessible shared components**
  - Goal: Material 3 light/dark theme respecting the system, WCAG AA contrast,
    large-font-safe typography, all user text in string resources, and shared
    components (top bar with hamburger top-right, status line, large labelled
    row, primary button) with semantics, 48dp minimum targets, and focus order
    built in from the start.
  - Files: `ui/theme/*`, `ui/components/*`, `res/values/strings.xml`.
  - Dependencies: T06.
  - Acceptance: Components render in previews at large font without
    clipping; every interactive component has a meaningful English label; no
    hardcoded UI text in composables; contrast values are stated in the
    report.
  - Prompt: "Do T07 only (§2.2 wrapper)."

- [ ] **T08 — Navigation graph, Home, and the locked drawer**
  - Goal: Single-activity Compose navigation with explicit routes; Home in the
    exact order (top bar, hamburger top-right, status line below, numbered
    list 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar); drawer in the exact order
    Home, Settings, Keyboard Check, Key Guide, About & Credits last, with the
    current destination indicated in text/semantics and Back closing it.
  - Files: `ui/navigation/*`, `ui/home/*`, `ui/drawer/*`, string
    resources, UI tests.
  - Dependencies: T07.
  - Acceptance: UI tests assert Home order, hamburger position, status
    line presence, numbered instruments, and drawer order with About &
    Credits last. Status text is truthful placeholder wording (for example
    keyboard state unknown until T43) and never faked.
  - Prompt: "Do T08 only (§2.2 wrapper)."

- [ ] **T09 — Real shell screens: Settings, Keyboard Check, Key Guide, About**
  - Goal: Four drawer destinations as real, screen-reader-navigable screens
    (headings, focus order, Back) with honest interim text; no dead buttons
    or fake controls. Replaced by T22, T23, T41, T46.
  - Files: `ui/settings/*`, `ui/keyboardcheck/*`, `ui/keyguide/*`,
    `ui/about/*`, string resources, UI tests.
  - Dependencies: T08.
  - Acceptance: Each screen is reachable from the drawer, readable in
    logical order, and returns predictably. A test asserts About & Credits is
    reachable only as the last drawer item.
  - Prompt: "Do T09 only (§2.2 wrapper)."

- [ ] **T10 — Per-instrument Setup shell**
  - Goal: Selecting an instrument opens its Setup screen showing instrument
    name and number, root note, octave, volume, keyboard status, left-handed
    state for Tabla, Keyboard Check and Key Guide shortcuts, and the Start
    Playing button. Values are in-memory state for now; persistence arrives
    in Phase 8 without changing this screen's structure.
  - Files: `ui/setup/*`, navigation routes, string resources, UI
    tests.
  - Dependencies: T09.
  - Acceptance: All four instruments open their own Setup with correct
    name/number; Start Playing is present and labelled; Back returns Home;
    focus order is top bar, status, controls in order, Start Playing last.
  - Prompt: "Do T10 only (§2.2 wrapper)."

- [ ] **T11 — Play Mode shell with Exit and Stop**
  - Goal: The minimal Play Mode screen: instrument name, root/octave as large
    text, a touch-fallback area placeholder, and exactly two prominent
    buttons, Exit and Stop, reachable by touch, with Stop never exiting and
    Exit always stopping sound first (sound arrives in Phase 2). Screen stays
    awake only in Play Mode.
  - Files: `ui/play/*`, navigation routes, string resources, UI tests.
  - Dependencies: T10.
  - Acceptance: UI tests assert Exit and Stop exist, are large and
    labelled, and behave as specified against a fake sound state. No drawer,
    pop-up, dialog, or toast can interrupt Play Mode.
  - Prompt: "Do T11 only (§2.2 wrapper)."

- [ ] **T12 — Splash and first-run routing**
  - Goal: A brief, calm Splash showing the TactileBand name, no ads, no login,
    no artificial delay, no sound, no focus trap; it routes to Onboarding on
    first launch and Home afterwards, reading the completion flag through a
    small interface that Phase 8 later backs with DataStore.
  - Files: `ui/splash/*`, navigation graph, `data/*` flag interface,
    UI tests.
  - Dependencies: T11.
  - Acceptance: First launch reaches the onboarding route, later
    launches reach Home, and Splash never delays beyond initialisation. The
    M1 milestone APK installs from GitHub Actions and navigates accessibly.
  - Prompt: "Do T12 only (§2.2 wrapper)."

### Phase 2 — Audio and speech engines

- [ ] **T13 — Audio-engine interface and test fake**
  - Goal: One audio-engine abstraction covering prepare/load an instrument,
    note/stroke/chord on and off, expression, stop-all (panic), master
    volume, readiness/error state, and release. A fake implementation records
    commands for unit tests. No SoundPool code yet, and no UI or instrument
    code may depend on implementation types.
  - Files: `audio/AudioEngine.kt`, `audio/*` contract types,
    `app/src/test/**` fake and contract tests.
  - Dependencies: T12.
  - Acceptance: Contract tests describe load success/failure, panic
    stopping everything, release being safe to repeat, and unknown-sample
    requests failing soft. The interface contains no Android UI, navigation,
    or SoundPool types.
  - Prompt: "Do T13 only (§2.2 wrapper)."

- [ ] **T14 — SoundPool implementation with preload and release**
  - Goal: SoundPool implements the T13 interface: music-stream audio
    attributes, generous stream count within design limits, asynchronous
    preload of the current instrument before Play Mode, honest loading state,
    per-sample load tracking, and clean release with no leaked streams across
    instrument switches.
  - Files: `audio/SoundPoolAudioEngine.kt`, `audio/SampleBank.kt`,
    composition root, tests.
  - Dependencies: T13.
  - Acceptance: A bundled test tone (licensed, registered in the asset
    register) loads, plays, and stops on a real device or emulator check
    described in the report; partial load failure still plays loaded notes
    and reports the missing ones; repeated prepare/release does not crash.
  - Prompt: "Do T14 only (§2.2 wrapper)."

- [ ] **T15 — Voice allocation, panic, and audio focus**
  - Goal: Polyphony with musical voice stealing (released voices first, then
    oldest; never cut the most recent note or a held sustained note while a
    stealable voice exists), instant panic that clears sustain/expression
    state, audio-focus request/respect, and silence on calls, alarms,
    headphone unplug, and backgrounding. Sound never resumes by itself.
  - Files: `audio/VoiceAllocator.kt`, `audio/AudioFocusController.kt`,
    lifecycle wiring in `MainActivity.kt`, tests.
  - Dependencies: T14.
  - Acceptance: Unit tests cover stealing order and panic; a described
    device check covers call interruption and headphone unplug with no stuck
    note and no surprise resume.
  - Prompt: "Do T15 only (§2.2 wrapper)."

- [ ] **T16 — Sample manifest, loader validation, and naming rules**
  - Goal: Data-driven sample manifests: stable sample IDs, instrument,
    note/stroke/chord, root, octave, gain, loop behaviour, and licence
    reference. Startup/debug validation proves every mapped note has a
    sample, IDs are unique, and no key maps twice in one instrument.
  - Files: `data/SampleManifest.kt`, `data/InstrumentDefinition.kt`,
    `data/InstrumentRegistry.kt`, validation tests.
  - Dependencies: T15.
  - Acceptance: Validation tests fail on a duplicate ID, a missing
    sample, and a double-mapped key, and pass on a small valid fixture
    instrument. Adding a fixture instrument needs data only, no engine change.
  - Prompt: "Do T16 only (§2.2 wrapper)."

- [ ] **T17 — TTS controller and locked speech policy**
  - Goal: An Android TextToSpeech wrapper that can speak only the allowed
    categories: exact Start prompt, exact Exit announcement, brief
    instrument-name after Enter + 1–4, Alt info answers, and Keyboard Check
    feedback. It respects system voice, rate, and pitch, replaces stale
    announcements, flushes on exit except the Exit phrase, fails soft when
    TTS is unavailable, and releases cleanly.
  - Files: `tts/*`, string resources for the exact phrases, policy
    unit tests.
  - Dependencies: T16.
  - Acceptance: Tests assert both exact phrases character for character
    and that no API exists for note-name or timer speech. TTS-unavailable
    simulation leaves the app fully usable with a calm text note in Setup.
  - Prompt: "Do T17 only (§2.2 wrapper)."

### Phase 3 — Keyboard router and Play Mode contract

- [ ] **T18 — Physical key identity, forbidden keys, repeat suppression**
  - Goal: A pure-Kotlin key layer mapping physical `KeyEvent.keyCode` values
    (including the semicolon key position) to named physical keys, ignoring
    typed characters, ignoring `repeatCount > 0`, and safely ignoring every
    forbidden key and combination. No musical mapping yet.
  - Files: `input/PhysicalKey.kt`, `input/KeyMapping.kt`, unit tests.
  - Dependencies: T17.
  - Acceptance: Tests cover home-row keys, semicolon, arrows, Space,
    Enter, Backspace, Alt combinations, every forbidden key, character-layout
    independence, and repeat suppression.
  - Prompt: "Do T18 only (§2.2 wrapper)."

- [ ] **T19 — Key-event router and global Play Mode keys**
  - Goal: Single router for Activity key events. Outside Play Mode: nothing
    musical consumed. Inside: instrument-neutral intents, Enter-then-1–4
    switching (cancel/timeout), arrow octave/root with clamping and no
    speech, Space expression, Backspace once panic / twice exit, rollover,
    key-up releasing the originally started note, synthesised release on
    disconnect/focus-loss/backgrounding.
  - Files: `input/KeyEventRouter.kt`, `input/NoteIntent.kt`,
    `input/StuckNoteWatchdog.kt`, `MainActivity.kt` forwarding, unit tests.
  - Dependencies: T18.
  - Acceptance: Tests cover switching and cancellation, clamping
    without wrap, panic versus double-press exit timing, held-key release
    after an octave change, duplicate key-down, unknown key-up, and
    disconnect cleanup. Key handling does no I/O and minimal allocation.
  - Prompt: "Do T19 only (§2.2 wrapper)."

- [ ] **T20 — Alt info keys, on-demand speech only**
  - Goal: Alt+I/S/O/T/L/R/H speak one short factual English answer each —
    instrument, root/Sa, octave, tempo-related state or a truthful
    not-used answer, layout including left-handed Tabla, repeat last
    announcement, and short help. No Alt key ever plays a note; Alt+Tab stays
    forbidden.
  - Files: `input/*` Alt handling, `tts/*` answer plumbing, string
    resources, unit tests.
  - Dependencies: T19.
  - Acceptance: Tests prove each Alt answer's content for a fixture
    state, that Alt keys emit no note intent, and that playing keys emit no
    speech request. Answers come from instrument-definition data, not
    hardcoded branches.
  - Prompt: "Do T20 only (§2.2 wrapper)."

- [ ] **T21 — Start Playing and Exit flow, end to end**
  - Goal: The locked transition contract: Start Playing speaks the exact
    prompt once, then waits without punishing delay; playing begins on a
    mapped key, Enter, or the large labelled touch area; Back/Cancel returns
    cleanly; a short non-speech tone may mark entry. Exit by Backspace twice,
    system Back twice, or the Exit button stops sound first, speaks the exact
    Exit phrase once, and lands on Setup or Home with logical focus.
  - Files: `ui/setup/*`, `ui/play/*`, `input/*`, `tts/*`, UI and unit
    tests.
  - Dependencies: T20.
  - Acceptance: A described TalkBack device check walks the full flow:
    prompt heard once, screen reader suspended by the user, silence while
    "playing" the fixture, panic, exit phrase once, focus predictable after
    the screen reader returns. The app never force-toggles anything.
  - Prompt: "Do T21 only (§2.2 wrapper)."

- [ ] **T22 — Keyboard Check screen**
  - Goal: A safe practice screen, usable with the screen reader on, where
    pressing a physical key shows and speaks which key was detected and what
    it does in the current instrument, with honest keyboard-detected status
    and guidance if none is found (Bluetooth pairing, USB-OTG, try another
    keyboard). Back and a labelled Done/Close always work; no instrument
    sound plays here.
  - Files: `ui/keyboardcheck/*`, `input/*` check mode, string
    resources, tests.
  - Dependencies: T21.
  - Acceptance: Home-row keys ASDF and JKL; are each recognised and
    named; forbidden and unmapped keys are explained truthfully; the user can
    never be trapped. Per-key speech happens only inside this screen.
  - Prompt: "Do T22 only (§2.2 wrapper)."

- [ ] **T23 — Key Guide generated from instrument data**
  - Goal: The complete screen-reader-friendly Key Guide — every key per
    instrument, forbidden keys, Enter + 1–4, arrows, Space, Backspace
    panic/exit, Alt info keys, and screen-reader suspend/return instructions
    — generated from the same definitions that drive playing, so it cannot
    drift from reality.
  - Files: `ui/keyguide/*`, `data/*` guide model, string resources,
    tests.
  - Dependencies: T22.
  - Acceptance: A test proves guide entries equal the fixture
    definition's map entry for entry; headings navigation reaches each
    instrument section; opening the guide from Setup lands on that
    instrument's section.
  - Prompt: "Do T23 only (§2.2 wrapper)."

### Phase 4 — Harmonium (instrument 1, MVP)

- [ ] **T24 — Harmonium definition and shared melodic map**
  - Goal: The Harmonium `InstrumentDefinition`: number 1, home row A S D F
    J K L ; playing Sa Re Ga Ma Pa Dha Ni upper Sa, top-row altered notes
    W komal Re, E komal Ga, T tivra Ma, U komal Dha, I komal Ni, bottom-row
    lower octave Z X C V and N M , ., expression behaviour, guide text, and
    Alt-info answers — all as data.
  - Files: `data/definitions/HarmoniumDefinition.kt`, shared melodic
    map data, map unit tests.
  - Dependencies: T23.
  - Acceptance: Tests assert every key, altered note, and lower-octave
    note exactly as `CLAUDE.md` section 9.1, and that transposing Sa moves all
    notes together with sargam relationships unchanged.
  - Prompt: "Do T24 only (§2.2 wrapper)."

- [ ] **T25 — Harmonium samples: licence, import, normalisation**
  - Goal: Harmonium samples with recorded source, author, and licence in the
    asset register before they enter the app; consistent naming by instrument,
    note, root, and octave; trimmed starts for tight response; normalised
    levels; sensible compression for low-storage phones.
  - Files: `app/src/main/assets/` or `res/raw/` sample files, sample
    manifest data, `docs/ASSETS_AND_LICENCES.md`, About credits data.
  - Dependencies: T24.
  - Acceptance: Every sample file has a register entry; unknown-origin
    audio is absent; manifest validation (T16) passes for the full Harmonium
    range; total added size is reported against the small-APK budget.
  - Prompt: "Do T25 only (§2.2 wrapper)."

- [ ] **T26 — Harmonium playing: sustained notes and touch parity**
  - Goal: Key-down starts the reed tone, key-up releases it, chords and
    intervals sound together, fast playing has no stuck or cut-off notes, and
    labelled touch keys (Sa, Re, Ga, and so on) feed the exact same engine
    events as physical keys. Touch fallback can be hidden in Settings later;
    Exit and Stop can never be hidden.
  - Files: `ui/play/*` touch keys, Play ViewModel, `audio/*` wiring,
    tests.
  - Dependencies: T25.
  - Acceptance: Device check plays a scale, a chord, and
    fast repeated notes by keyboard and by touch, with zero speech while
    playing and instant panic. Latency feel is reported honestly.
  - Prompt: "Do T26 only (§2.2 wrapper)."

- [ ] **T27 — Harmonium drone, root, octave, and Space expression**
  - Goal: Sa–Pa drone behaviour as defined in the instrument data, root and
    octave changes by arrows and Setup with clamping, and Space
    bellows/sustain expression that never triggers a note or speech alone.
    Alt+S and Alt+O answer the current values truthfully on demand.
  - Files: Harmonium definition data, Play ViewModel, Setup controls,
    tests.
  - Dependencies: T26.
  - Acceptance: The full MVP flow passes on a phone: Home → Harmonium
    Setup → exact Start prompt → suspend screen reader → play a song fragment
    with drone and octave change → Backspace panic → Backspace twice → exact
    Exit phrase → resume screen reader on a predictable screen. This is
    milestone M2; record it in `docs/PROGRESS.md`.
  - Prompt: "Do T27 only (§2.2 wrapper)."

### Phase 5 — Tabla (instrument 2)

- [ ] **T28 — Tabla definition and bol map**
  - Goal: The Tabla `InstrumentDefinition`: number 2, F Ge, D Ke, J Na, K Tin,
    L Tun, G Dha, H Dhin, U Te, I Re, O TiTa, with bayan/dayan hand roles,
    combined strokes as single keys, Space accent behaviour, guide text, and
    Alt-info answers, all as data with the locked spellings.
  - Files: `data/definitions/TablaDefinition.kt`, map unit tests.
  - Dependencies: T27.
  - Acceptance: Tests assert every bol key exactly as `CLAUDE.md`
    section 9.2, that combined strokes are single keys, and that no stroke is
    duplicated or missing.
  - Prompt: "Do T28 only (§2.2 wrapper)."

- [ ] **T29 — Tabla samples: licence, import, normalisation**
  - Goal: Distinct, clearly distinguishable bol samples with register entries,
    trimmed attacks for fast strokes, and levels matched to Harmonium so
    switching instruments never blasts or whispers.
  - Files: sample assets, Tabla manifest data,
    `docs/ASSETS_AND_LICENCES.md`, About credits data.
  - Dependencies: T28.
  - Acceptance: Every bol has a licensed sample; manifest validation
    passes; a listening check confirms each bol is identifiable by ear and
    level-matched against Harmonium.
  - Prompt: "Do T29 only (§2.2 wrapper)."

- [ ] **T30 — Tabla playing: two hands and touch parity**
  - Goal: Left- and right-hand strokes playable together without cutting each
    other off within SoundPool polyphony, fast repeated strokes retriggering
    only on genuine re-presses, Space accent expression, and labelled touch
    pads feeding the same engine events.
  - Files: Play ViewModel wiring, `ui/play/*` pads, tests.
  - Dependencies: T29.
  - Acceptance: Device check plays alternating and combined
    bols at speed by keyboard and touch, with no cut-offs, no stuck sound,
    zero speech, and instant panic.
  - Prompt: "Do T30 only (§2.2 wrapper)."

- [ ] **T31 — Left-handed Tabla mirroring**
  - Goal: The left-handed toggle in Settings and Setup swaps hand roles by
    generating the mirrored map from the same stroke data; Key Guide and
    Keyboard Check show the mirrored map correctly; the state persists (Phase
    8 storage, in-memory until then) and Alt+L reports it truthfully.
  - Files: Tabla definition mirroring logic, Setup/Settings toggle
    wiring, guide/check data flow, tests.
  - Dependencies: T30.
  - Acceptance: Tests prove mirroring loses and duplicates no stroke,
    applying it twice returns the original map, and guide/check output matches
    the active map in both modes.
  - Prompt: "Do T31 only (§2.2 wrapper)."

- [ ] **T32 — Tabla pattern and tempo behaviour, as reconciled**
  - Goal: Implement the pattern/tempo behaviour T02 confirmed (theka, tala,
    tempo, Space/Alt+T) as definition data plus engine scheduling, manual
    bols playable over a steady pattern — or, if T02 locked no pattern,
    record that and remove pattern promises from guide/onboarding.
  - Files: Tabla definition data, `audio/*` scheduling if required,
    Setup controls, tests, guide data.
  - Dependencies: T31.
  - Acceptance: Either patterns start, stop, and hold tempo within the
    reconciled tolerance while manual bols play, with panic stopping
    everything; or the no-pattern decision is documented and no screen
    promises a pattern. Alt+T answers truthfully in both cases.
  - Prompt: "Do T32 only (§2.2 wrapper)."

### Phase 6 — Piano (instrument 3)

- [ ] **T33 — Piano definition on the shared melodic map**
  - Goal: The Piano `InstrumentDefinition`: number 3, the identical shared
    map as Harmonium (home row, altered top row, lower-octave bottom row),
    piano decay behaviour, Space sustain-pedal expression, guide text, and
    Alt-info answers. Shared map, separate samples, names, and numbering.
  - Files: `data/definitions/PianoDefinition.kt`, map unit tests.
  - Dependencies: T32.
  - Acceptance: Tests assert Piano and Harmonium maps are identical key
    for key, and that a shared-map change would fail tests for both
    instruments.
  - Prompt: "Do T33 only (§2.2 wrapper)."

- [ ] **T34 — Piano samples: licence, import, normalisation**
  - Goal: Piano samples across the playable range with register entries,
    natural decay tails, trimmed attacks, and levels matched to Harmonium and
    Tabla.
  - Files: sample assets, Piano manifest data,
    `docs/ASSETS_AND_LICENCES.md`, About credits data.
  - Dependencies: T33.
  - Acceptance: Manifest validation passes for the full range; every
    sample is licensed and registered; full chords at maximum volume do not
    clip in a listening check.
  - Prompt: "Do T34 only (§2.2 wrapper)."

- [ ] **T35 — Piano playing: decay, sustain pedal, touch parity**
  - Goal: Key-down strikes with natural decay, Space sustain lets released
    notes ring until Space is released or panic/exit, chords sound together,
    and labelled touch keys feed the same engine events.
  - Files: Play ViewModel wiring, `ui/play/*` keys, tests.
  - Dependencies: T34.
  - Acceptance: Device check plays chords with and without
    sustain, fast repeated notes, and touch playing, with zero speech, no
    stuck notes after sustain release, and instant panic.
  - Prompt: "Do T35 only (§2.2 wrapper)."

### Phase 7 — Guitar (instrument 4)

- [ ] **T36 — Guitar definition: chord degrees and style keys**
  - Goal: The Guitar `InstrumentDefinition`: number 4, chord keys A S D F =
    vi, V, IV, I and Q W E R = vii°, bVII, iii, ii relative to the current
    root, style keys J down strum, K up strum, L arpeggio, ; muted strum,
    Space let-ring/damped expression, guide text with degree plus actual
    chord name, and Alt-info answers.
  - Files: `data/definitions/GuitarDefinition.kt`, chord-degree unit
    tests.
  - Dependencies: T35.
  - Acceptance: Tests assert every chord degree and style key exactly
    as `CLAUDE.md` section 9.3, and that chord names transpose truthfully
    with the root.
  - Prompt: "Do T36 only (§2.2 wrapper)."

- [ ] **T37 — Guitar samples and strum scheduling**
  - Goal: Licensed guitar string/chord samples with register entries and
    matched levels, plus engine-level strum scheduling: a strum is one atomic
    command producing direction-aware string voices with musical spacing;
    UI and router never schedule individual string timings.
  - Files: sample assets, Guitar manifest data, `audio/*` strum
    command, `docs/ASSETS_AND_LICENCES.md`, tests.
  - Dependencies: T36.
  - Acceptance: Manifest validation passes; strum timing and direction
    are covered by tests against the fake engine; partial sample failure
    plays the strings that loaded instead of crashing.
  - Prompt: "Do T37 only (§2.2 wrapper)."

- [ ] **T38 — Guitar playing: chord select, styles, touch parity**
  - Goal: Selecting a chord key arms that chord instantly without the previous
    chord ringing on (unless the definition allows let-ring), J/K/L/; play it
    in that style, Space expression behaves as defined and never strums
    alone, and labelled touch controls (chord degrees, Down strum, and so on)
    feed the same engine events.
  - Files: Play ViewModel wiring, `ui/play/*` controls, tests.
  - Dependencies: T37.
  - Acceptance: Device check changes chords mid-song,
    strums in all four styles, and plays by touch, with zero speech and
    instant panic. All four instruments are now playable: milestone M3.
  - Prompt: "Do T38 only (§2.2 wrapper)."

- [ ] **T39 — Instrument switching polish: Enter + 1–4 across all four**
  - Goal: Switching between any two instruments stops the old sound before the
    new instrument's brief name announcement, preloads the new bank without
    stutter, restores that instrument's root/octave/layout state, and never
    leaks streams or speech. Numbers without Enter still do nothing musical.
  - Files: `input/*`, Play ViewModel, `audio/*` bank switching,
    `tts/*` announcement, tests.
  - Dependencies: T38.
  - Acceptance: Tests and a device check cover all twelve switch
    directions, switching while notes are held, cancelling an armed switch,
    and rapid repeated switching with no stuck sound or queued speech.
  - Prompt: "Do T39 only (§2.2 wrapper)."

### Phase 8 — Settings and persistence

- [ ] **T40 — DataStore schema and settings repository**
  - Goal: Jetpack DataStore (Preferences) as the only persistence: onboarding
    completion, last instrument, per-instrument root/octave/volume and setup
    values, left-handed Tabla, touch-fallback visibility, haptics, theme/high
    contrast, and schema version. Reads validate and clamp field by field;
    corruption falls back to defaults without crashing; nothing personal is
    stored.
  - Files: `data/SettingsRepository.kt`,
    `data/DataStoreSettingsRepository.kt`, repository tests.
  - Dependencies: T39.
  - Acceptance: Tests cover defaults, round-trip save/load, clamping,
    unknown instrument ID fallback, and corrupt-file recovery. No Room, no
    network, no identifiers in stored data.
  - Prompt: "Do T40 only (§2.2 wrapper)."

- [ ] **T41 — Global Settings screen, applied immediately**
  - Goal: The real Settings screen replacing the T09 shell: root note (Sa),
    octave, master volume, left-handed Tabla, touch-fallback visibility,
    haptics on/off, theme/high contrast, and replay onboarding, each with a
    one-sentence English explanation, applied immediately and persisted. No
    competing voice-settings system; at most a clearly worded link to system
    TTS settings.
  - Files: `ui/settings/*`, string resources, UI tests.
  - Dependencies: T40.
  - Acceptance: Every setting changes behaviour immediately, survives
    app restart, and is operable by TalkBack, Jieshuo, touch, and keyboard.
    Left-handed Tabla here and in Tabla Setup always agree.
  - Prompt: "Do T41 only (§2.2 wrapper)."

- [ ] **T42 — Per-instrument Setup persistence**
  - Goal: Each instrument's Setup values are remembered separately and
    restored exactly on return and after restart, including after an app
    update. Playing state never restores into surprise sound; Play Mode always
    starts clean.
  - Files: `ui/setup/*`, `data/*` per-instrument keys, Play ViewModel
    initialisation, tests.
  - Dependencies: T41.
  - Acceptance: Tests and a device check set different root/octave/
    volume per instrument, restart the app, and find each Setup exactly as
    left, with no sound until Start Playing is used.
  - Prompt: "Do T42 only (§2.2 wrapper)."

- [ ] **T43 — Truthful status, keyboard detection, and reset**
  - Goal: The Home status line and Setup/Play status report real keyboard
    connection state, current instrument, root, and octave, or clearly say
    unknown; connection changes update status without stealing focus or
    speaking in Play Mode. Reset-to-defaults exists with a confirmation that
    names exactly what will reset.
  - Files: `input/*` device detection, `ui/home/*`, `ui/settings/*`,
    string resources, tests.
  - Dependencies: T42.
  - Acceptance: Connecting and disconnecting Bluetooth and USB-OTG
    keyboards updates status truthfully in a device check; Touch
    Mode remains fully playable; reset restores defaults and confirms in
    text.
  - Prompt: "Do T43 only (§2.2 wrapper)."

### Phase 9 — Onboarding and About

- [ ] **T44 — Onboarding, exactly three screens**
  - Goal: Screen 1 Welcome (free, blind-first, four instruments); screen 2 How
    playing works (home-row keyboard, touch fallback, honest screen-reader
    suspend/return explanation using the user's own method); screen 3 Get
    ready (choose a first instrument, optional Keyboard Check, Start). Each
    screen has Back where applicable, Next, and Skip; completion is stored.
  - Files: `ui/onboarding/*`, navigation, string resources, UI tests.
  - Dependencies: T43.
  - Acceptance: Onboarding completes start to finish with TalkBack,
    with Jieshuo, with touch, and with keyboard; Skip works on every screen;
    it never reappears uninvited; no screen asks for personal data, payment,
    or permissions.
  - Prompt: "Do T44 only (§2.2 wrapper)."

- [ ] **T45 — Replay onboarding and first-instrument handoff**
  - Goal: Onboarding is replayable from About & Credits and Settings and
    returns to the invoking screen afterwards; choosing a first instrument in
    onboarding lands on that instrument's Setup; first-run and returning-user
    routes are both covered by tests.
  - Files: `ui/onboarding/*`, `ui/settings/*`, `ui/about/*`,
    navigation, tests.
  - Dependencies: T44.
  - Acceptance: Replay from both entry points works and returns
    correctly; first run reaches a first note unaided in the device check;
    returning users go straight to Home.
  - Prompt: "Do T45 only (§2.2 wrapper)."

- [ ] **T46 — About & Credits, complete and last**
  - Goal: App name, version matching the installed build, free
    community-first statement, founder credit in founder-approved wording,
    every sample/asset credit with licence mirroring the asset register,
    open-source library credits, privacy statement that matches actual
    behaviour exactly, replay onboarding, and the founder-approved
    problem-report route. No donation, purchase, or advertising links.
  - Files: `ui/about/*`, credits data, string resources, tests.
  - Dependencies: T45.
  - Acceptance: Credits are generated from or checked against the asset
    register so nothing is missing; version is truthful; the screen is fully
    readable in logical order; drawer position remains last. Milestone M4.
  - Prompt: "Do T46 only (§2.2 wrapper)."

### Phase 10 — Accessibility and robustness hardening

- [ ] **T47 — TalkBack full pass and fixes**
  - Goal: Every screen and flow — Splash, Onboarding, Home, drawer, Settings,
    Setup, Start/Exit, Play Mode touch, Keyboard Check, Key Guide, About —
    completed with TalkBack alone: logical focus order, meaningful labels,
    heading navigation, no unlabelled controls, no focus traps, predictable
    focus after every transition.
  - Files: whichever `ui/*` files the pass implicates, semantics and
    string resources, accessibility tests, `docs/PROGRESS.md` findings.
  - Dependencies: T46.
  - Acceptance: A recorded checklist pass with each flow marked pass or
    fixed-and-rechecked. Any flow that cannot be completed with TalkBack
    blocks the milestone until fixed.
  - Prompt: "Do T47 only (§2.2 wrapper)."

- [ ] **T48 — Jieshuo full pass and fixes**
  - Goal: The same complete pass with Jieshuo, whose focus and key behaviour
    may differ from TalkBack. Differences are fixed in the app's semantics and
    routing, never by telling Jieshuo users to switch screen readers.
  - Files: implicated `ui/*` and `input/*` files, tests,
    `docs/PROGRESS.md` findings.
  - Dependencies: T47.
  - Acceptance: Recorded Jieshuo checklist pass for all core flows,
    including Play Mode entry, exit, and screen-reader resume. A core flow
    that fails with Jieshuo blocks release.
  - Prompt: "Do T48 only (§2.2 wrapper)."

- [ ] **T49 — Low-vision, large-font, contrast, motion, and haptics**
  - Goal: Layout survives 200% system font scaling plus in-app large text
    without clipping or hiding the hamburger, status, numbered list, Start,
    Exit, or Stop; WCAG AA contrast in light and dark themes with the
    high-contrast option; reduced-motion respected; haptics subtle, optional,
    and never the only feedback; colour never the only state indicator.
  - Files: `ui/theme/*`, implicated screens, settings wiring, tests.
  - Dependencies: T48.
  - Acceptance: Screenshots are not evidence for the founder; instead
    the report lists measured contrast ratios, font-scale checks per screen,
    and automated layout assertions. No essential text is tiny or clipped.
  - Prompt: "Do T49 only (§2.2 wrapper)."

- [ ] **T50 — Latency and low-cost-phone performance**
  - Goal: Key-press-to-sound feels immediate on a low-cost phone: samples
    preloaded before Play Mode, allocation-light key path, no recomposition
    storms, fast cold start, small APK. Latency is measured or carefully
    estimated per device and recorded honestly, including Bluetooth keyboard
    and headphone delay disclosure.
  - Files: `audio/*`, `input/*`, Play ViewModel, build configuration,
    `docs/PROGRESS.md` measurements.
  - Dependencies: T49.
  - Acceptance: Recorded measurements on at least one low-cost and one
    mid-range device; cold start and APK size reported; any optimisation is
    justified by a measurement, not a guess. This data decides whether Oboe
    (T61) is ever needed.
  - Prompt: "Do T50 only (§2.2 wrapper)."

- [ ] **T51 — Interruptions, lifecycle, and stuck-note hardening**
  - Goal: Calls, alarms, notifications, keyboard disconnect/reconnect, audio
    route changes, rotation, screen lock, backgrounding, process death, and
    low memory all silence safely, clear held keys, preserve settings, and
    return predictably. Returning never resumes sound without a fresh press.
  - Files: `MainActivity.kt`, `audio/*`, `input/*`, ViewModels, tests.
  - Dependencies: T50.
  - Acceptance: A recorded interruption checklist plus a 30-minute soak
    of continuous playing across instruments with disconnects and a call,
    ending with no stuck note, no crash, and no surprise sound. Milestone M5.
  - Prompt: "Do T51 only (§2.2 wrapper)."

### Phase 11 — Testing with blind musicians

- [ ] **T52 — Blind tester programme: recruit, consent, test script**
  - Goal: At least three blind testers, mixing TalkBack and Jieshuo if
    possible, recruited through blind-community channels at $0, with clear
    consent, no payment promises, and a plain-English script: first-run
    onboarding, first note, one song or pattern per instrument they use, Play
    Mode exit and screen-reader resume, Keyboard Check, and Settings change —
    all unaided, with time-to-first-note observed.
  - Files: `docs/TESTING_WITH_BLIND_MUSICIANS.md`, issue templates,
    `docs/PROGRESS.md`. No app code.
  - Dependencies: T51 (recruiting may start earlier; it changes no code).
  - Acceptance: Tester count, screen readers, devices, and keyboards
    are recorded without personal data beyond what testers consent to share;
    the script states that issues raised are release-blocking until fixed or
    explicitly accepted by the founder.
  - Prompt: "Do T52 only (§2.2 wrapper)."

- [ ] **T53 — Alpha distribution and feedback triage**
  - Goal: A signed-or-debug alpha APK shared directly with the T52 testers
    through GitHub Releases or direct file sharing, with simple-English notes
    on what to test, known limits (rollover, Bluetooth latency), and how to
    report problems. Feedback is triaged into release-blocking, fix-before-
    release, and later, in the open.
  - Files: release notes, GitHub release, issue tracker labels,
    `docs/PROGRESS.md`. App code only if a blocker is found, as its own task.
  - Dependencies: T52.
  - Acceptance: Every tester installs and opens the alpha unaided or the
    exact barrier is recorded; every report is triaged with a named owner
    task; no tester is asked for passwords, OTPs, or visual checking.
  - Prompt: "Do T53 only (§2.2 wrapper)."

- [ ] **T54 — Beta fixes with regression tests**
  - Goal: Release-blocking and fix-before-release issues from T53 are fixed
    one at a time, each as its own lettered sub-task with a regression test
    that would have caught the bug, or a written note explaining why a test is
    impossible and what manual check replaces it. Key-map or flow changes are
    called out loudly in notes; muscle memory is sacred.
  - Files: only the files each sub-task names, plus tests and docs.
  - Dependencies: T53.
  - Acceptance: Testers re-check their own reported issues on a beta
    build; no release-blocking issue remains open without founder acceptance
    recorded in the decision log.
  - Prompt: "Do T54 only (§2.2 wrapper)."

- [ ] **T55 — Release-candidate freeze and final checklist**
  - Goal: Feature freeze. The full pre-release checklist passes: exact TTS
    wording by test and by ear, zero auto-TTS across full songs on all four
    instruments, TalkBack and Jieshuo core flows, blind-tester sign-off,
    aeroplane-mode fresh install, upgrade install preserving setup, no
    ads/accounts/backend/analytics/permissions creep, licences verified, Key
    Guide matching behaviour.
  - Files: `docs/PROGRESS.md`, `CHANGELOG.md`, checklist record. Code
    only for checklist failures, as new sub-tasks.
  - Dependencies: T54.
  - Acceptance: Every checklist item is ticked with evidence or the
    release stops. This is milestone M6; nothing ships on a promise.
  - Prompt: "Do T55 only (§2.2 wrapper)."

### Phase 12 — Release: GitHub first, then Play Store

- [ ] **T56 — Signing keys, secrets, and backup plan**
  - Goal: A release signing key generated and stored only in GitHub Actions
    secrets, never in the repository, issues, logs, or chat, with a
    plain-English backup and recovery plan the founder controls. Losing the
    key means losing update ability, so custody is a founder decision recorded
    in the decision log.
  - Files: GitHub Actions secrets configuration, signing configuration
    in `app/build.gradle.kts` reading from environment, `docs/DECISIONS.md`.
  - Dependencies: T55.
  - Acceptance: A signed build is produced by Actions; searching the
    repository and its history finds no key, password, or token; the founder
    confirms the backup plan in their own words.
  - Prompt: "Do T56 only (§2.2 wrapper)."

- [ ] **T57 — Release workflow: signed APK and AAB, versioning, changelog**
  - Goal: A tag-triggered GitHub Actions release producing a signed APK for
    direct sharing and a signed AAB for the store, named with app name,
    version, and build type, with semantic version name, increasing version
    code, simple-English release notes, and the previous known-good build kept
    available for rollback.
  - Files: `.github/workflows/release.yml`, version configuration,
    `CHANGELOG.md`, GitHub release.
  - Dependencies: T56.
  - Acceptance: The founder downloads and installs the signed APK from a
    phone; fresh install and upgrade install both work offline; release notes
    state what is new, what is fixed, what to test, and any key change
    loudly. Milestone M7: the free public release exists.
  - Prompt: "Do T57 only (§2.2 wrapper)."

- [ ] **T58 — Play Store readiness and the founder cost decision**
  - Goal: Everything the store needs, prepared at $0: listing text in simple
    English, icon and graphics with recorded licences, privacy policy matching
    actual behaviour (collects nothing, offline, no accounts), data-safety
    answers, content rating answers, target-API compliance, and AAB
    validation. Separately, the founder personally decides whether any Play
    Console fee or account requirement is acceptable under the $0 rule.
  - Files: `docs/PLAY_STORE_LISTING.md`, store asset files, privacy
    policy text, `docs/DECISIONS.md`.
  - Dependencies: T57.
  - Acceptance: Listing and declarations are truthful against the
    shipped build — no feature, permission, or data claim the app does not
    have. The cost decision is recorded as the founder's own; no agent spends
    money or creates a paid account.
  - Prompt: "Do T58 only (§2.2 wrapper)."

- [ ] **T59 — Play closed and open testing tracks**
  - Goal: The AAB goes to a closed testing track with the blind tester group
    first, then open testing if closed testing is clean. Store-delivered
    installs are checked for the same flows as the APK: onboarding, first
    note, Play Mode exit and resume, offline use, upgrade preserving setup.
  - Files: Play Console track configuration, release notes,
    `docs/PROGRESS.md` findings. Code only via new fix tasks.
  - Dependencies: T58, including the founder's recorded decision to proceed.
  - Acceptance: Testers install from the store track unaided; any
    store-only failure (signing, API level, declaration) is fixed through the
    normal one-task loop and a higher version code, never a silent file swap.
  - Prompt: "Do T59 only (§2.2 wrapper)."

- [ ] **T60 — Play production rollout, rollback readiness, post-release care**
  - Goal: Staged production rollout with the previous known-good APK/AAB kept
    available, a rollback plan (fixed build, higher version code), simple-
    English announcement to the community, and a post-release routine:
    read problem reports, triage, protect muscle memory in every update, and
    never add monetization, accounts, analytics, or network features without
    reversing the locked decisions first.
  - Files: Play Console rollout configuration, `CHANGELOG.md`,
    announcement text, `docs/PROGRESS.md`, decision log.
  - Dependencies: T59.
  - Acceptance: Production build installs and plays offline; rollback
    steps are written and rehearsed on paper; announcement states the app is
    free, what it does, keyboard and touch options, and honest limits.
    Milestone M8.
  - Prompt: "Do T60 only (§2.2 wrapper)."

### Post-v1, conditional — never blocks v1

- [ ] **T61 — Oboe evaluation, only on measured need**
  - Goal: If T50 measurements prove SoundPool insufficient on real devices,
    implement Oboe behind the same audio-engine interface, run both engines
    against the same contract tests, keep SoundPool as fallback, and change
    no UI, mapping, definition, or settings. If measurements do not prove the
    need, record that and do nothing.
  - Files: `audio/oboe/*`, native build configuration, engine factory,
    contract tests, decision log.
  - Dependencies: T60 and T50 evidence.
  - Acceptance: Side-by-side latency and behaviour results on the device
    matrix justify the switch, or the decision log records why SoundPool
    stays. Instruments and guide are untouched either way.
  - Prompt: "Do T61 only (§2.2 wrapper)."

- [ ] **T62 — Instruments 5–9 data-only proof**
  - Goal: Add one founder-chosen fifth instrument as definition data, samples,
    credits, guide content, and tests only — proving the registry promise.
    Drawer order, numbering rules, and About & Credits last remain intact;
    existing muscle memory does not move.
  - Files: one new `data/definitions/*Definition.kt`, sample assets,
    asset register, About credits, tests.
  - Dependencies: T60 and a founder decision naming the instrument.
  - Acceptance: The diff touches no core engine, navigation, or key-
    handler code. If it seems to need core changes, work stops and the
    extension is designed properly first.
  - Prompt: "Do T62 only (§2.2 wrapper)."

---

## 6. Risks and mitigations

| Risk | Mitigation in this roadmap |
|---|---|
| Docs 01–03 conflict with `CLAUDE.md` (wrong exit/maps/Alt meanings) | T02 reconciliation before feature code; `CLAUDE.md` wins; genuine choices escalated to founder. |
| Screen reader intercepts Play Mode keys | Exact Start prompt, user-controlled suspend, touch fallback always live, Backspace panic/exit, honest onboarding (T21, T44). |
| User cannot resume screen reader | Exact Exit phrase, predictable focus, resume taught in onboarding/guide, three exit routes (T21). |
| Bluetooth latency feels broken | Preload, light key path, measured latency (T50), honest wired recommendation, Oboe only on evidence (T61). |
| Cheap-keyboard rollover drops chords | Limits in Key Guide; Keyboard Check proves the user's keyboard; multi-touch alternative (T22–T23). |
| Non-QWERTY layouts | Physical `keyCode` mapping; layout honesty in check/guide (T18, T22). |
| Unlicensed samples | Register before import; unknown origin never ships; credits mirror register (T03, T25, T29, T34, T37, T46). |
| APK too large for low-storage phones | Compression discipline; size reported per instrument; budget checked T50. |
| Mobile-only, $0 founder | GitHub Actions for everything; GitHub Release before Play; no paid step without founder decision (T05, T57–T58). |
| Jieshuo differs from TalkBack | Separate Jieshuo pass/testers; release blocks on core-flow failure (T48, T52). |
| TTS missing/wrong voice | Large-text instructions; touch/keyboard completion; playing never depends on TTS (T17, T21). |
| Stuck notes after calls/disconnects | Panic, synthesised release, watchdog, interruption soak (T15, T19, T51). |
| Scope creep (recording, accounts, monetization) | Locked decisions + one-task rule; new features need founder decision and spec change first. |
| AI does several tasks or invents behaviour | §2.2 wrapper, files boundary, acceptance evidence, stop-and-ask on conflict. |
| Signing key lost | Secrets-only storage, founder-owned backup, decision recorded (T56). |
| Play fee/policy blocks distribution | Free GitHub Release is the guaranteed M7 launch; store conditional (T58–T60). |

## 7. Definition of done

**Per task** — tick its checkbox only when all hold:

- [ ] Only that task implemented; files match its boundary or extras justified.
- [ ] Acceptance passed with evidence (CI, tests, described device check).
- [ ] Needed tests added/updated and passing; lint and Actions APK green
      (AAB too for release tasks).
- [ ] Accessibility in the change: labels, focus order, 48dp targets,
      large-font safety. Locked key-map/TTS/drawer/screen order intact,
      proven by guard tests.
- [ ] Docs synced: spec, decision log, asset register, changelog, Key Guide
      data, `docs/PROGRESS.md` as applicable.
- [ ] No secrets, placeholders, dead code/controls, unlicensed assets.
- [ ] Founder report sent: change, evidence, phone steps, risks. Nothing
      asked of the founder that needs sight, passwords, OTPs, or a PC.

**Per phase/milestone:** all tasks ticked in order; milestone proof shown on a
real Actions-built phone install, not tests alone; discovered limits written
honestly in guide/notes/decision log; `docs/PROGRESS.md` names next task and
milestone.

**Per release:** T55 checklist passed with evidence (exact TTS, zero auto-TTS,
TalkBack + Jieshuo, blind-tester sign-off, aeroplane-mode fresh/upgrade
installs); free/offline promise intact with no new permission; version bumped,
simple-English notes with key changes loud, rollback build available; credits
verified against the asset register.

Any unticked box means not done — say which, why, what is needed, early.

## 8. Context-preservation rules

AI tools forget; context therefore lives in the repository, not in chat.

1. **Read before writing:** `CLAUDE.md`, §§1–2 here, `docs/PROGRESS.md`,
   relevant decision-log entries and spec sections. Never code from memory
   of a previous session.
2. **Repository is the memory:** decisions in `docs/DECISIONS.md`, asset
   origins in `docs/ASSETS_AND_LICENCES.md`, state in `docs/PROGRESS.md`,
   user changes in `CHANGELOG.md`. Chat-only statements are not decisions.
3. **One task, one branch, one PR**, whose description permanently records
   behaviour, accessibility and key-map impact, evidence, doc updates.
4. **Tick honestly:** only after acceptance evidence exists.
5. **Conflicts stop work:** name and quote both sources, ask the founder,
   record the resolution, sync every affected document in the same change.
6. **Exact-wording sync:** Start/Exit phrases in code, `CLAUDE.md`,
   onboarding, and Key Guide change together or not at all; tests assert them.
7. **One map source:** playing, guide, Keyboard Check, and touch labels read
   instrument definitions. Hand-copied maps are deleted on sight.
8. **Handoff:** a session ending mid-task updates `docs/PROGRESS.md` (template
   below); the next session trusts it over chat history.
9. **Founder reports:** short plain English — change, evidence, phone steps,
   risks/questions. No jargon tables, screenshot-only proof, or requests for
   sight/passwords/OTPs/PC work.
10. **No silent scope change:** features, dependencies, permissions, SDK
    levels, and anything touching money, accounts, network, or screen-reader
    control need a recorded founder decision before code.
11. **Stable names:** instrument numbers, locked note/bol spellings (Sa, Re,
    Ga, Ma, Pa, Dha, Ni, Ge, Ke, Na, Tin, Tun, Dhin, Te, TiTa), and task IDs
    are never reused; retired items are marked retired.
12. **Leave it clean:** no failing CI on shared branches, hidden half-features,
    secrets in repo, or progress claims beyond the evidence.

### 8.1 Handoff template for `docs/PROGRESS.md`

```text
Current milestone: M_ (name)
Current task: T__ — not started / in progress / awaiting founder
Last completed: T__ — evidence: CI link, tests, device check
Next task: T__
Open founder questions: none / numbered, with options
Known risks: short plain-English lines
Exact next step: one sentence a new session can act on
```

## 9. What success looks like

A blind musician, alone with an Android phone and ordinary external keyboard,
chooses Harmonium, Tabla, Piano, or Guitar, hears one clear instruction,
suspends their own screen reader, plays a full song with no speech over the
music, exits with Backspace twice, hears one clear instruction, resumes their
screen reader, and lands where they expect — free, offline, no account, no
ads, built and released mobile-only at $0 via GitHub Actions, on Play Store
when the founder decides that step is right. Every task above makes that
moment ordinary, repeatable, and safe.
