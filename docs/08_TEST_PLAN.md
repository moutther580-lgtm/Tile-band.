# TactileBand — Test Plan

**Document:** `docs/08_TEST_PLAN.md`  
**Status:** Production test plan for v1  
**Product:** TactileBand — free, blind-first, offline Android instrument app  
**Instruments, locked order:** 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar  
**Primary input:** External physical QWERTY keyboard, home row ASDF / JKL;  
**Fallback:** Labelled touch controls for every playable action  
**Screen readers:** TalkBack and Jieshuo  
**Audio v1:** Android SoundPool  
**Companions:** `CLAUDE.md`, `docs/01_PRD.md`, `docs/02_ARCHITECTURE.md`, `docs/03_UI_UX_SPEC.md`

> Can a blind musician open the app, choose an instrument, enter Play
> Mode safely, play at musical speed with no speech over the music, stop
> all sound instantly, exit, turn their screen reader back on, and land
> somewhere predictable — unaided, offline, free, on an affordable phone
> with a cheap keyboard? If any part fails, the build is not ready.

---

## 1. Purpose, scope, and locked decisions

This plan defines verification before public release and regression
testing for every later change: per-screen QA, keyboard and audio-route
hardware testing, latency, TalkBack/Jieshuo safety, blind-musician
validation, accessibility, audio/polyphony, offline/permission audit,
automated tests, release gates, and an accessible bug-report template.
It serves three testers without guessing: a developer or AI agent running
GitHub Actions; a tester with a phone plus Bluetooth and USB-OTG
keyboards; and a blind tester running Section 11 by listening and touch.

`CLAUDE.md` is master. Where docs 01–03 describe an older mapping,
shortcut, or exit method, QA tests against the locked decisions below
and logs the conflict as a documentation bug. Locked decisions change
only with founder approval, recorded first in `CLAUDE.md`.

- Free, community-first, blind-first, Android v1. No ads, accounts,
  paywall, subscriptions, in-app purchases, backend, analytics,
  tracking, or web wrapper. Fully offline; no `INTERNET` permission.
  Must install and play completely in aeroplane mode.
- Exactly four instruments, always numbered 1 Harmonium, 2 Tabla,
  3 Piano, 4 Guitar. Never reordered, renumbered, or reused.
- Primary input is an external QWERTY keyboard: ASDF left hand, JKL;
  right hand, F/J bumps as anchors. Touch is a real fallback, never the
  only way to do anything essential. Keys map by physical key code /
  position, never typed character; `;` is the physical semicolon key.
- TalkBack and Jieshuo are first-class outside Play Mode. The app never
  programmatically toggles a screen reader, simulates its shortcut, or
  blocks/punishes the user for not suspending it.
- Start Playing TTS, once, exactly, no added words:

  > "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."

- Exit TTS, once, exactly, after all sound stops, no added words:

  > "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."

- Zero auto-TTS while playing: no note/bol/chord names, octave/root
  announcements, encouragement, errors, or reminders. Speech in Play
  Mode only on explicit Alt+I/S/O/T/L/R/H request, plus the brief
  instrument name after the user switches with Enter then 1–4.
- Backspace once = panic, stop all sound immediately. Backspace twice
  quickly = exit Play Mode with exact Exit TTS. System Back mirrors
  Backspace. On-screen Stop equals one Backspace; Exit equals twice.
  One accidental press must never exit.
- Enter then 1–4 switches instrument. Up/Down = octave. Left/Right =
  root (Sa) by semitone. Space = per-instrument expression, never a
  note by itself. Arrows clamp at limits, never wrap silently, never speak.
- Forbidden, never relied on or intercepted: Alt+Tab, Esc, Home, Power,
  Caps Lock, Meta combinations, Ctrl combinations. Volume keys belong
  to the system and TalkBack suspend shortcut; never remapped.
- Auto-repeat never retriggers: `repeatCount > 0` produces no note,
  stroke, chord, or action. Held key = one musical event.
- SoundPool behind an audio-engine interface; samples preloaded before
  Play Mode is playable. Oboe later only if measurement proves need.
- Screen order locked: Splash; Onboarding (exactly 3); Home (top bar,
  hamburger top-right, status line below, numbered list); drawer (Home,
  Settings, Keyboard Check, Key Guide, About & Credits last); Settings;
  Setup per instrument; Play Mode with Exit and Stop; Keyboard Check;
  Key Guide; About & Credits.
- English UI only, in string resources. $0 mobile-only workflow: GitHub
  Actions builds/tests, APK and AAB artifacts. No test step may require
  a PC, Android Studio, paid account/API/software.

Out of scope: recording, MIDI, notation, lessons, accounts, cloud,
iOS/desktop/web, social features, instruments 5–9 as shipped features.
In scope: proving instruments 5–9 remain addable as data + samples +
guide content without core rewrites, and musical judgement by musicians
(Section 11), which no unit test replaces.

**Principles.** (1) Blind-first evidence: a screen is untested until
completed with TalkBack and separately Jieshuo; a screenshot is never
accessibility evidence. (2) Music is the feedback: unrequested speech,
toast, dialog, focus move, or haptic during play is a defect.
(3) Silence is safe: disconnect, call, alarm, backgrounding, rotation,
route change must stop/release sound; no stuck note is ever acceptable.
(4) Truthful status: keyboard, instrument, root, octave, left-handed
state, loading must be true or stated unknown. (5) Cheap hardware is
reference hardware. (6) Honest limits: Bluetooth/rollover/SoundPool
limits are disclosed in Key Guide and verified. (7) Never weaken a test
to go green.

## 2. Levels, environments, severity

| Level | Proves | Runs | Gate |
|---|---|---|---|
| Unit (pure Kotlin) | Maps, switching, clamping, panic/exit, forbidden keys, repeat, Alt, TTS policy, mirroring | GitHub Actions, every push/PR | Merge |
| UI/Compose | Screen/drawer order, Home layout, Setup→Start, Exit/Stop, onboarding, labels, targets | GitHub Actions | Merge |
| Static | Lint, exact TTS strings, manifest/permissions, dependencies/licences, no-network | GitHub Actions | Merge |
| Manual device | Real keyboards/routes, TalkBack, Jieshuo, latency feel, fast playing, interruptions | Physical phones, recorded | Release |
| Blind-musician validation | Unaided end-to-end playing | Community testers, Section 11 | Release |
| Release soak | Fresh/upgrade install, aeroplane mode, long session, battery/heat | Low-cost phone | Release |

Record exact environment per run; a result without one is not a result.
Minimum matrix: one low-cost phone, one mid-range phone, flagship if
available (record make/model/Android/RAM, TalkBack/Jieshuo versions);
USB-OTG keyboard, Bluetooth keyboard, cheap membrane keyboard with
limited rollover; speaker, wired headphones, Bluetooth headphones,
Bluetooth speaker if available; TalkBack and Jieshuo separately;
aeroplane mode; default and 200% font, large display, light/dark/high
contrast, reduced motion. Test on the recorded minimum Android version
or closest available, stating plainly if the true minimum was unobtainable.

**Entry criteria:** CI green with APK/AAB named by app/version/type;
exact TTS strings asserted in code; no placeholder/fake/dead/"coming
soon" UI; every asset licensed and credited; simple-English changelog
calling out key-map/flow changes loudly; prior known defects listed.

**Severity, judged from the blind musician's seat.** S1 Blocker: trapped,
unsafe, cannot play/exit, locked decision broken (stuck note panic
cannot stop, force-toggled reader, auto-TTS, wrong TTS wording, ads/
account/network permission) — no release. S2 Major: core flow broken or
misleading for a class of users (either reader cannot complete Home/
Setup/exit, status lies, wrong home-row notes, lost Tabla stroke) — no
release. S3 Minor: degraded with documented workaround — release only
with recorded founder decision. S4 Cosmetic: no functional/accessibility
impact. A "cosmetic" defect removing the only spoken confirmation is S2.

## 3. Automated tests

CI is the floor, never a substitute for manual reader/keyboard/musician
passes. Test names read as plain-English behaviour statements.

**Unit — maps/instruments:** Harmonium+Piano A S D F J K L ; =
Sa Re Ga Ma Pa Dha Ni Upper Sa; W/E/T/U/I = komal Re/Ga, tivra Ma,
komal Dha/Ni; Z X C V and N M , . = lower Sa Re Ga Ma / Pa Dha Ni Upper
Sa — on both melodic instruments. Tabla F Ge, D Ke, J Na, K Tin, L Tun,
G Dha, H Dhin, U Te, I Re, O TiTa, each exactly its stroke. Left-handed
mirroring: every stroke once, none lost/duplicated, double-toggle
restores original. Guitar A S D F arm vi V IV I, Q W E R arm vii° bVII
iii ii; J down, K up, L arpeggio, ; muted strum the armed chord; chord
change leaves no prior ring unless definition allows let-ring. Root/
octave transpose whole layout, sargam relationships unchanged. Space
never plays alone; expression matches each definition.

**Unit — global controls:** Enter+1/2/3/4 selects correct instrument,
stops prior sound, speaks only its name; Enter+other key or timeout
cancels with no side effects; numbers alone do nothing. Arrows clamp,
never wrap, never speak. Backspace once stops everything incl. sustain/
expression and does not exit; twice inside window exits; twice outside
window = two panics. Window is a named constant with boundary tests.
System Back mirrors Backspace. Forbidden keys and volume keys produce
no note/action and are not consumed. `repeatCount > 0` never retriggers
notes, arrows, Space, Backspace, or Alt. Key-up releases the note
key-down started even after octave/root/instrument change; untracked
key-up and duplicate key-down are safe no-ops. Simultaneous keys are
independent; releasing one never stops another.

**Unit — TTS policy:** Start/Exit strings equal Section 1 character for
character. Fake speech controller driven through playing, arrows, Space,
volume, timers asserts zero utterances. Alt+I/S/O/T/L/R/H each give one
short truthful answer (including "not used in this instrument" where
applicable), never a note; Alt+R repeats last answer only; new request
replaces pending; exit flushes pending except exact Exit line. TTS
unavailable leaves playing fully functional.

**Unit — data/registry:** Unique stable IDs, numbers 1–4 in order,
every mapped note exists, every note has a sample, no key maps to two
notes in one instrument, ≥1 playable note each. Key Guide, Keyboard
Check, touch labels generated from same definitions as maps; drift
fails. DataStore settings/setup restore exactly; corrupt/out-of-range
values fall back field-by-field without crash or wiping others. Process
death/rotation restores instrument/root/octave/settings, never held
notes or surprise sound.

**UI/Compose:** Splash name, no delay/sound/login/ad, routes first-run→
Onboarding else Home, no focus trap. Onboarding exactly 3 screens with
Back/Next/Skip as specified, stored completion, replayable. Home order
and spoken numbers; drawer exact order, About & Credits last, Back
closes, current destination in text/semantics. Instrument selection
opens Setup, never Play Mode. Setup contents and Start Playing. Play
Mode Exit+Stop present even with touch fallback hidden. Meaningful
English labels only. Targets ≥48dp. 200% font without clipping/overlap/
hidden primary actions.

**Static/build:** Lint passes; failing CI never merged, tests never
disabled to pass. Manifest: no `INTERNET`, microphone, contacts,
location, storage; Bluetooth/USB drags in no unrelated permission; each
permission justified in plain English. Dependencies free, open-source,
offline, no data collection/ads/account/API key; any ad/analytics/
phone-home crash/remote-config/push SDK fails. Strings in resources,
English only, no hardcoded UI text or partial translations. Assets have
source/author/licence in register and About & Credits; unknown origin
does not ship. Version name semantic, version code increasing, tagged;
signing secrets only in GitHub Actions secrets.

## 4. Manual QA checklist per screen

Run three times per release candidate: TalkBack, Jieshuo, touch-only
no reader. Record pass/fail per item plus device/keyboard/route/reader
version. "Mostly works" is a fail with a note. Standing checks on every
screen: logical focus order (top bar, status, numbered content, bottom
actions); labels say what controls do; no dead end; status is real text,
never image/colour alone; nothing essential gesture-only, long-press-
only, colour-only, or icon-without-label.

### 4.1 Splash
- [ ] Name shown briefly/calmly; no ads, login, permission prompt,
  artificial delay, or sound. First launch→Onboarding, later→Home.
- [ ] Reader announces name once via semantics; focus not trapped.
  Cold start to usable screen <3s on low-cost phone.
- [ ] Rotation and aeroplane-mode cold start behave identically.

### 4.2 Onboarding (exactly 3)
- [ ] 1 Welcome: what TactileBand is, free/blind-first, four instruments.
  2 How playing works: QWERTY ASDF/JKL;, touch fallback, honest reader
  suspend/return by user's own method — never promises app toggling.
  3 Get ready: choose first instrument, optional Keyboard Check, Start.
- [ ] Back where applicable, Next, Skip on each; Skip lands predictably;
  page position as text ("Page 2 of 3"). Completable by TalkBack alone,
  Jieshuo alone, touch alone, keyboard alone.
- [ ] Shown once; never reappears after completion/Skip, rotation, or
  upgrade. Replayable from About & Credits/Settings without resetting
  settings/setups. No account/email/payment/permission request. Quoted
  Start/Exit wording exact.

### 4.3 Home
- [ ] App name top bar, hamburger top-right ≥48dp, labelled by function.
  Status line directly below: truthful keyboard connected/not detected,
  instrument, root, octave; updates promptly on connect/disconnect,
  focus unmoved.
- [ ] Exactly 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar; large rows,
  number+name visible and spoken. Focus: title, Menu, status, 1–4.
- [ ] Selection by touch, reader activation, keyboard opens that Setup
  only — never Play Mode/sound directly. Fully usable no-keyboard,
  TTS-unavailable, offline, 200% font. Touch Mode is normal, not error.
- [ ] Back/return restores Home, truthful status, no surprise sound.

### 4.4 Drawer
- [ ] Exactly Home, Settings, Keyboard Check, Key Guide, About &
  Credits last; no extra/profile/ad/link. Current destination in
  text/semantics+appearance, not colour alone; from Setup none falsely current.
- [ ] Focus enters, traps, returns to hamburger on close. Close by
  control, scrim, Back, specified keyboard method. Choosing current
  destination closes/stays; another navigates with sensible focus.
- [ ] Unavailable in Play Mode; attempting it does/speaks nothing, moves
  no focus. 200% font: rows grow/scroll, order unchanged.

### 4.5 Settings
- [ ] Preferences only, DataStore, immediate, no Save button, no
  account/payment/ad/tracking control. Root, octave, master volume,
  left-handed Tabla, touch visibility, haptics, theme/high contrast,
  replay onboarding each explain themselves in one short sentence,
  expose name/value/state, one focus stop per row.
- [ ] Changes apply immediately, survive leave/return, app/device
  restart, confirmable by ear/semantics without double speech.
  Left-handed Tabla agrees in Settings, Tabla Setup, and Alt+L.
- [ ] Hiding touch fallback never hides Exit/Stop. Haptics off = off
  everywhere; on = subtle, never delays sound, never sole feedback.
  Large text/high contrast apply to Settings itself, focus kept.
  System TTS voice/rate/pitch respected; no competing voice system.
- [ ] Resets confirm exactly what will/won't reset; Back cancels; focus
  returns; result confirmed in text. Save failure shows plain inline
  error, keeps prior value, never fake success.

### 4.6 Setup (each instrument)
- [ ] Name+number, root, octave, volume, keyboard status, left-handed
  state (Tabla), all truthful/readable. Keyboard Check and Key Guide
  shortcuts; guide opens at that instrument; Back restores focus.
- [ ] Remembered per instrument across leave/return/restart; changing
  one instrument never alters another. Start Playing large, last in
  focus order, reachable at default and 200% font.
- [ ] No unexpected sound on value change; preview only on explicit
  labelled action at safe level. Disconnect→Touch Mode polite
  announcement, Start stays enabled. Bluetooth warning is text, never blocks.
- [ ] Loading honest: Start label/disabled state says loading; ready
  announced without focus theft. Load failure: Retry + way back, Start
  disabled with spoken reason, other instruments usable. No musical
  key plays notes here; no app TTS duplicating reader.

### 4.7 Start Playing transition
- [ ] Speaks exactly once: "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."
  No added words; paraphrase is S1. Same instruction as large text.
- [ ] Then waits: no countdown, repeat, timeout, or punishment. User
  suspends reader themselves, begins via mapped key, Enter, or large
  labelled touch area; each works. Back/Cancel returns cleanly, no re-prompt.
- [ ] Entry without suspending still works as platform allows; never
  blocked/scolded/force-toggled. Intercepted keys simply don't arrive,
  as Key Guide disclosed. Optional confirmation tone is non-speech only.
- [ ] Samples preloaded: first press sounds immediately, no stutter.

### 4.8 Play Mode common (each instrument, keyboard + touch)
- [ ] Instrument name, root/octave large text, labelled touch keys,
  exactly two prominent buttons Exit and Stop. No drawer/pop-up/dialog/toast.
- [ ] Zero auto-TTS: two minutes of scales, chords, fast passages,
  arrows, Space, switches. Only permitted speech: instrument name after
  Enter+1–4 and Alt answers user requested. Anything else is S1.
- [ ] Stop silences immediately, doesn't exit. Exit silences first.
  Both by touch and Backspace once/twice. Single Backspace never exits;
  two slow presses never exit; panic clears drone/sustain/latch/pattern.
- [ ] Enter+1–4 correct, old sound stops before new name, new samples
  ready, first note clean. Enter+wrong key cancels silently.
- [ ] Arrows immediate, clamp, ≤ subtle earcon/haptic, never speak;
  Alt+O/Alt+S report true values. Space expression per definition,
  never note/speech alone, release behaviour as defined.
- [ ] Alt+I/S/O/T/L/R/H: one brief truthful English answer each, prompt,
  ducking not killing held sound where specified, interruptible, never
  a note. Alt+Tab never an info key.
- [ ] Forbidden keys inert/unintercepted; Home/Power remain system;
  volume keys work; TalkBack both-volume suspend shortcut works.
- [ ] Hold key 5s: one sustained/decaying event, no machine-gun.
  Genuine fast re-presses retrigger cleanly.
- [ ] Wake lock only in Play Mode if enabled, released on exit.
  Rotation/font/theme change preserves instrument/root/octave, no
  announcement replay, no stuck note.
- [ ] Keyboard disconnect mid-phrase: held notes release, touch
  continues, status updates silently, reconnect resumes without restart.
- [ ] Call/alarm/notification/headphone-unplug/Bluetooth route change/
  Home/backgrounding silence safely, no stuck note, no auto-resume blast.

### 4.9 Instruments
**Harmonium:** home/altered/lower rows correct, sustained while held,
gentle attack/clean release; 3–4+ note chords, release one stops only
it; fast runs no dropped/doubled notes within rollover; root/octave
transpose all, Alt+S truthful; drone per Setup, panic/exit silence it;
Space bellows/sustain as defined; touch parity.
**Tabla:** F/D/J/K/L/G/H/U/I/O bols distinct; Dha/Dhin single combined
events; two-hand strokes don't cut each other off within polyphony;
fast repeats clean, auto-repeat inert; left-handed mirror complete,
guide/check/Alt+L agree, persists; Space accent as defined, never
stroke alone; panic silences ringing bols. If theka ships, start/stop/
tala/tempo match Setup/guide, manual bols mix, timing steady; if not,
Alt+T answers truthfully, invents no tempo.
**Piano:** identical map to Harmonium, piano decay, clean retrigger;
chords don't steal newest note; Space sustain/damp as defined, panic
overrides; shared-map fix verified on both instruments every time.
**Guitar:** chord arms correct relative to root; J/K/L/; styles instant
with musical spacing; chord change leaves no prior ring unless documented
let-ring; muted audibly muted; arpeggio order complete; naming truthful
(degree + actual name where guide gives it); root transposes all; Space
let-ring/damped as defined, never strums alone; touch parity.

### 4.10 Exit transition
- [ ] Backspace twice, system Back twice, Exit button each stop sound
  first, then speak exactly once: "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."
- [ ] Lands Setup/Home predictably, logical focus; first reader speech
  after user restores it matches actual screen. No continuing note/
  drone/pattern/queued speech. Immediate re-entry works, same setup.
- [ ] TTS unavailable: still exits, large-text instruction, navigation works.

### 4.11 Keyboard Check
- [ ] Truthful live connected/not-detected status; honest guidance if
  none (Bluetooth pairing, USB-OTG, another keyboard). A S D F J K L ;
  plus altered/lower/arrow/Space/Enter/Backspace/Alt reported by name
  and current-instrument function where platform delivers them.
- [ ] Per-key spoken feedback expected here only; prompt, no stale queue
  on fast pressing, stops on leaving. No instrument sound; no Play Mode
  or reader suspension required. Reader-intercepted keys disclosed
  honestly with touch alternative. Non-QWERTY warning in plain English;
  position playing still works. Back and Done/Close always work.

### 4.12 Key Guide
- [ ] Complete: melodic/altered/lower maps, Tabla incl. mirroring,
  Guitar chords/styles, Enter+1–4, arrows, Space, Backspace panic/exit,
  Alt+I/S/O/T/L/R/H, forbidden keys, suspend/return with exact wording.
- [ ] Generated from map data; QA checks every mapping against live
  behaviour — drift is S2. Heading navigation per instrument, real
  text/lists, no image-of-text. Setup shortcut lands on right section.
- [ ] Honest hardware limits: rollover/ghosting, Bluetooth keyboard and
  audio latency, wired recommendation. Tester using guide alone can
  play scale, basic bols, chord progression, and exit safely.

### 4.13 About & Credits
- [ ] Name, version matching build, free/no-ads/no-account/no-paywall/
  no-backend, offline/no-data statement, founder credit, all sample/
  asset/library credits+licences, replay onboarding. No donation/
  purchase/ad/surprising link; external links labelled, explicit-action only.
- [ ] Readable TalkBack/Jieshuo, logical order, 200% font, all themes.
  Only as last drawer item.

## 5. Hardware and latency matrix

Latency is a feature; a lagging tactile instrument feels broken,
especially without visual response. Measure by combination, never one
average hiding the worst real case. Unavailable hardware is recorded
"not tested — hardware unavailable", never skipped or passed.

| # | Keyboard | Audio | Phone | Question |
|---|---|---|---|---|
| H1 | USB-OTG | Wired headphones | Low-cost | Best case, cheap phone |
| H2 | USB-OTG | Speaker | Low-cost | Speaker delay/volume |
| H3 | Bluetooth | Wired headphones | Low-cost | Bluetooth keyboard delay alone |
| H4 | USB-OTG | Bluetooth headphones | Low-cost | Bluetooth audio delay alone |
| H5 | Bluetooth | Bluetooth headphones | Low-cost | Worst common combined delay |
| H6 | Bluetooth | Speaker | Mid-range | Typical student setup |
| H7 | USB-OTG | Wired headphones | Mid-range | Reference performance setup |
| H8 | Touch only | Wired headphones | Low-cost | Touch latency/multi-touch |
| H9 | Touch only | Speaker | Low-cost | No-accessory baseline |
| H10 | Cheap membrane, either | Wired headphones | Low-cost | Rollover/ghosting/latch |

Each cell: all four instruments briefly, one deeply in rotation, so each
instrument gets a deep pass per connection type. Record keyboard/audio
models, phone, Android, Bluetooth battery/distance, incl. normal playing
distance and phone-in-pocket/bag where realistic.

**Targets:** key-down→audible <30ms design target, mid-range + wired
keyboard/audio; <50ms at 95th percentile acceptance ceiling for
app-controlled path on reference setup. Bluetooth keyboard/audio delay
is additional, hardware-dependent, disclosed, never hidden in app figure.
Alt speech starts <300ms. Preload means first note never waits. Cold
start <3s low-cost.

**Measure at $0, in preference order:** (1) debug instrumentation —
key-down receipt to engine command, median + 95th percentile over ≥100
presses/cell, disabled in release, no release key-path logging;
(2) slow-motion video / second-phone recording measured in free editor,
stating error margin; (3) musician feel vs metronome: playable /
delayed / unplayable. Consistent blind-musician "unplayable" overrides
a good stopwatch. Report median and worst; one 200ms hiccup in fast
tabla is failure. Investigate loading, GC, recomposition, logging,
Bluetooth interference before blaming hardware.

**Connection tests:** connect before launch; connect/disconnect on
Home/Setup/Keyboard Check/Play Mode (silent in Play, polite outside,
focus unmoved); disconnect holding sustained chord; reconnect same and
different keyboard without restart; Bluetooth sleep/wake press safe
(plays correctly or wakes without stuck/doubled note, next press
normal); low battery degrades to disconnect handling; USB-OTG adapter/
hub removal/reinsertion; non-QWERTY/language layout still plays by
position (left-little-finger key = Sa whatever it types); compact
keyboards lacking function row or with unusual Alt/arrow/Backspace
placement support essentials or guide discloses limit, touch equivalent
always exists; touch+keyboard notes together, releasing either stops only its own.

**Audio routes:** wired plug/unplug before/during/after Play; unplug
silences (becoming-noisy), never speaker blast. Bluetooth connect/
disconnect/switch during held note: clean silence, silent status update,
next press on new route, warning truthful. Speaker max volume full
chord: no harsh clipping. Instrument switching level-matched, no blast/
whisper. Volume keys and TalkBack suspend shortcut always work. Other
app/notification/alarm/call duck/pause/silence as specified, no stuck
note, no auto-resumed held notes.

## 6. Cheap-keyboard ghosting, rollover, and latch

Cheap membrane keyboards support few simultaneous keys; combinations
ghost (report unpressed key), block (drop real key), or latch (report
held after release). TactileBand cannot fix hardware; it must stay safe/
musical, never stick/crash, and disclose limits.

**Rollover:** press 1,2,3,4+ home-row keys in chord shapes Sa–Ga–Pa,
Sa–Ma–Pa, Pa–Dha–Ni–Upper Sa, A+D+J+L; record delivered count, app
plays every delivered key. Tabla Ge+Na, Ge+Tin, Ke+Tun, fast alternating
hands; neither hand cuts other off in app. Guitar arm+strum, arpeggio
after chord change, no dropped strum. App handles ≥10 simultaneous
keyboard notes and ≥5 touch points subject to hardware, no crash/whole-
chord drop; fewer delivered = play what arrives, guide matches observed
limit class. Release in different order, all at once, glissando slide:
each key once, each release own note, nothing sticks.

**Ghosting:** press ghost-prone rectangles A+S+J, A+D+K, S+D+L, F+J+;,
home/top-row rectangle corners; listen + Keyboard Check for unpressed
keys. If hardware ghosts, app treats delivered event as real press,
releases on hardware release, panic stops all; never amplifies into
repeat/stuck notes. Record combinations per model; guide explains in
plain English this is a keyboard limit, workaround is another keyboard/
voicing. Keyboard Check reports delivered ghost/blocked keys truthfully,
so users can self-diagnose.

**Latch/stuck — both meanings.** Hardware latch (lost key-up) and
purposeful app latch/sustain (notes ring after release by design).
Purposeful latch always escapable; hardware latch never becomes stuck.
- [ ] Hold note/chord, disconnect without releasing, background/return,
  rotate, lock/unlock, call: each silences/releases, reconnect/return
  silent until fresh press.
- [ ] Hold 30s: one event, no retrigger/swell/crash, clean release.
  Same tabla key 50 genuine presses: 50 clean strokes, no doubling.
- [ ] Latch/sustain on: indicated in text/semantics/descriptions, not
  colour alone; Stop/panic and Exit clear all; turning latch off strands nothing.
- [ ] Debug-forced router/audio disagreement triggers watchdog silence +
  cleared pressed state. Any watchdog intervention in manual testing is
  a bug to investigate, not normal.
- [ ] Recovery after every case: Backspace once = silence, Alt+I
  correct, fresh scale correct, Backspace twice exits exact TTS.
  Recovery never requires force-stop.

## 7. TalkBack and Jieshuo safety verification

Hard product rule; failure is S1/S2.

**Never-force:** code/manifest review — no AccessibilityService declared/
requested, no API intercepting other apps, no simulated toggle gesture,
no enabling permission. Behaviour — entry never turns reader off, exit
never turns it on, entry never blocked for keeping it on, no nagging
repeat or delay punishment. Wording — onboarding/Setup/guide/release
notes say user suspends/resumes by own method, never promise automation.
TalkBack both-volume 3-second shortcut works foreground in Setup and
Play Mode because volume keys are never remapped.

**TalkBack full pass** (keyboard, then touch-only): Splash once;
onboarding swipe/double-tap, logical order, page text; Home title/Menu/
status/1–4 with number+name+destination, truthful status; drawer trap/
order/current/Back/focus-return; Settings one stop/row, label/
description/role/value/state, slider percentages, switch states, reset
trap/return; each Setup values/status/warnings/Start last, value change
spoken once, no app-TTS double speech; Start exact prompt → user
suspends → play/Alt/panic/exit exact prompt → user restores → expected
screen/focus, all four instruments; Keyboard Check/Key Guide swipe +
heading navigation; About logical order; explore-by-touch finds no
unlabelled/mislabelled/colour-only element; TalkBack keyboard navigation
outside Play behaves normally, app consumes nothing it shouldn't.

**Jieshuo full pass:** repeat entirely, separately recorded — TalkBack
success never implies Jieshuo success. Same order/labels/states via
standard semantics; confusing spoken differences logged verbatim.
Jieshuo's own suspend/pass-through works with Start/Exit; exact wording
unchanged; TalkBack sentence doesn't imply app action; Jieshuo guidance
present/accurate. Alt/Backspace/Enter+1–4/arrows identical after
suspend; intercepted keys disclosed, not fought. Any core flow
impossible with Jieshuo blocks release exactly as TalkBack failure.

**Double-speech/interruption:** outside Play, app TTS never talks over
reader; navigation speech is reader's, app speaks only transitions/Alt/
Keyboard Check/explicit test-speech. Inside Play suspended: zero
auto-TTS two minutes/instrument. Inside Play reader deliberately on:
user exploration may speak, app adds nothing, steals no focus on note/
connection events, Exit/Stop reachable. Rapid Alt+I/O/S: only current
correct answers, latest replaces pending, no stale queue. TTS
unavailable/disabled/unexpected voice: large-text Start/Exit, playing
works, Alt fails silently/calm text outside Play, no crash/block.

## 8. Accessibility checks

Run every release candidate and any screen/label/theme/control change.

**Font 200%:** system scale 200%, every screen incl. drawer, each Setup/
Play, portrait+landscape. No clipped/overlapped/meaninglessly truncated
essential text; vertical scroll where needed; Start/Exit/Stop reachable,
never behind content/system nav. Instrument number+full name visible;
status wraps readable; drawer order unchanged. In-app Large Text +
200% system maximum still reachable, no horizontal scroll. App never
locks fixed text size; restoring default restores layout cleanly.

**Contrast/themes:** body ≥4.5:1 WCAG AA light+dark; large text/essential
icons ≥3:1, 4.5:1 preferred; high contrast ≥7:1 body, stronger borders,
no translucent text or text over busy art. System theme respected;
switching theme/contrast mid-session incl. Play preserves state/focus,
replays nothing. Selected/connected/warning/error/latched/pressed/
disabled never colour alone — text/shape/icon/outline/position/semantics
paired; verify greyscale + reader labels. Focus outline ≥3dp offset plus
shape/underline where practical, visible keyboard+reader. No flashing;
short purposeful animation, reduced-motion respected, never delays Play.

**Targets/touch:** all ≥48×48dp, ≥8dp spacing; primary/Exit/Stop ≥56dp
high; Home rows ≥72dp; drawer/Settings rows ≥56dp. Touch keys large,
spaced, labelled note/bol/chord + keyboard key where specified. Full
visual keyboard narrower than 48dp/key → scrolling snap strip or reduced
range + octave controls; touch area never <48dp. Black-over-white overlap
unambiguous, topmost wins, verified at edges not only centres. ≥5
multi-touch together; slide triggers each zone once; lift releases
sustain; cancel/palm/edge-rest no stuck note. Touch/keyboard same engine:
same pitch/label/volume/sustain/panic, no separate path. Exit fixed,
deliberate, not accidentally triggered by playing; Stop equally so; both
remain with fallback hidden. No essential gesture beyond tap, reader
double-tap, swipe-focus, standard slider; nothing long-press/hover-only.

**Labels/focus/semantics:** semantics dump per screen; every focusable
has clear English function label; decorative images unfocusable/no
description. Headings exposed/reachable: titles, Settings groups, guide
instruments, About sections. Toggle/slider value-min-max-unit/selected/
disabled-with-reason/latched programmatic, not visible-text-only. Dialogs
trap, start sensibly, Back cancels, focus returns. Screen change focus →
heading/first meaningful control, never unlabelled container. Live regions
outside Play only for completed important actions, no focus-speech repeat;
none for Play notes. Low-vision magnification pass: instrument, status,
pressed, latched, Exit, Stop identifiable without colour/tiny text.

## 9. Audio: polyphony, sustain, tabla latency

Ears first, measurements second. Record instrument/root/octave/volume/
keyboard/route/phone. A musician-heard sample defect is a defect.

**Samples:** correct pitch/stroke, start silence trimmed, no click at
start/loop/release, no clipping max-volume full chord. Levels normalised
within/across instruments; switching needs no volume rescue. 44.1/48kHz,
sensibly compressed, install <80MB target incl. samples. Rate pitch-shift
within declared range; extreme root/octave musical or clamped with
truthful Alt, never silently wrong pitch. Debug missing/corrupt sample:
one note disabled+logged, not instrument; failed instrument Retry, others
playable, no crash.

**Polyphony/stealing:** SoundPool streams + per-instrument limits ≥16
voices across notes/drone/pattern, no low-cost CPU overload. Harmonium/
piano chords 2/4/6/8+ notes: every delivered key sounds; stealing order
released/decaying → oldest same-note → oldest lowest-priority, never
newest, never held harmonium/drone while stealable exists. Piano sustain
wash without harsh cut-off; release damps; panic instant silence. Guitar
strum one command, down low→high, up high→low, arpeggio ordered, muted
short/dry; partial failure plays loaded strings. Switch under load
Enter+1–4 ×20: old voices stop, new ready, no leak, tenth = first.
30-minute low-cost soak mixing instruments/chords/panic/Alt/touch: no
progressive latency/crackle/heat/battery anomaly/stuck voice; exit/
background stops audio, no background service.

**Sustain/release:** Harmonium soft attack, even hold, no loop click/
pulse, short tail; Space as defined. Piano strike/decay/key-up fade,
Space hold/damp, retrigger clean. Guitar ring/let-ring/damped/muted as
defined. Tabla Tun/Ge ring-decay, Ke short; latch only as documented,
panic clears. Sustain + call/disconnect/background/panic always silence,
never self-resume.

**Tabla latency/timing** (mandatory H1/H3/H5/H10): single Ge/Na/Tin/Tun/
Dha/Dhin vs metronome 60/100/140 BPM land on beat by feel wired;
Bluetooth delay measured/recorded/matches disclosure. Fast Na/Tin repeats
15s: every genuine press once, ordered, no auto-repeat doubling, no drop
within hardware, no progressive lag. Alternating Ge–Na/Ge–Tin/Ke–Tun
rising tempo: hands don't unnaturally cut rings; Dha/Dhin tight vs manual.
Theka if shipped: Keherva/Dadra/Teen Taal 1 minute each under manual
bols, drift <10ms/minute, tempo change clean, panic stops pattern+manual.
Arrow/Setup tempo/root changes silent, immediate, clamp 60–180 BPM where
tempo exists, Alt+T truthful. Validation tabla player's wired-playable /
Bluetooth-honestly-described verdict recorded verbatim.

**Focus/routing:** Play entry requests focus, exit abandons; permanent
loss silences, transient ducks/silences as specified, calls silence.
Becoming-noisy/Bluetooth change/unplug silence + clear pressed. Alt
ducking lowers music briefly, doesn't kill held note, restores level.
Never fight other apps, blast after interruption, or leak streams/TTS/
wake locks/listeners across switches/close.

## 10. Offline, permission, privacy audit

Prove the promise on the release artifact, not intentions.

**Offline:** fresh install aeroplane mode — install, onboarding, Home,
Setup, all Play Modes, Keyboard Check, Key Guide, Settings, About, exit,
relaunch, no network/account/connectivity error. Wi-Fi/data separately
off and broken/captive network identical: no spinner/retry/delayed start.
Nothing degrades: samples/settings/help/credits bundled/local. Connectivity
on changes nothing: no in-app update nag/fetch/behaviour difference.

**Permissions:** inspect release manifest + installed permission list.
No `INTERNET`, microphone, contacts, location, storage, camera,
accessibility-service. Each declared permission (e.g. vibration, minimum
Bluetooth if platform requires for keyboard status) plain-English justified
in release record and at point of need. Denying optional permission leaves
touch/keyboard fully playable, feature truthfully off. Keyboard use drags
in nothing unrelated; pairing in system settings, no in-app wall.

**Privacy/monetization:** no ads/SDK/sponsored/affiliate/paywall/
subscription/IAP/donation/premium/locked instrument/trial anywhere incl.
About. No account/login/profile/sync/backend/analytics/tracking/phone-home
crash/remote-config/push in code, dependencies, or behaviour. DataStore
preferences only: onboarding, instrument, root, octave, volume, left-handed
Tabla, touch visibility, haptics, theme, per-instrument setup. No history/
recordings/identifiers/names/contacts. Uninstall removes local data, no
server copy; upgrade preserves settings/setups. External credit links
labelled, explicit-action only, no surprise exit. Dependency list reviewed
against bans; data-collecting/ad/account/API-key library fails however useful.

## 11. Blind-musician validation script

Automated tests cannot prove a blind musician can play; this can. Run
with ≥2 blind testers per release candidate — ideally one TalkBack, one
Jieshuo, incl. harmonium/tabla and piano/guitar players where community
allows — on their own phones/keyboards where possible.

**Rules:** tester unaided; facilitator reads task, records, helps only if
truly stuck, which records that check FAIL with stuck point. Silent help
+ pass is falsified evidence. Tester chooses keyboard/route, recorded;
≥1 run on everyday setup however cheap. Concrete pass conditions only;
"felt okay" is commentary. Generous stated time limits. Tester may stop
anytime; stopped session/reason recorded, safety concern halts release
until understood. Names only with consent, else Tester A/B.

**Check 1 — First note.** Fresh install/onboarding reset, keyboard
connected, reader on. "Open TactileBand, choose Harmonium, start playing,
play Sa." PASS: Play Mode reached, exact Start prompt heard, reader
suspended by own method, Sa from A, unaided, <2 minutes first run. FAIL:
sighted help needed, prompt differs, app toggles reader, no first note.
Record time/confusion verbatim.

**Check 2 — Scale and phrase.** Harmonium Play, reader suspended. "Play
Sa Re Ga Ma Pa Dha Ni Upper Sa on A S D F J K L semicolon, back down, then
any short phrase you know." PASS: every note correct in order, phrase
playable at chosen tempo, zero speech. FAIL: wrong note, speech over
playing, wired latency judged unplayable. Repeat scale on Piano via
Enter+3, proving transfer.

**Check 3 — Silence + on-demand answers.** Any Play Mode. "Play freely
one minute incl. arrow octave changes. Then Alt+I, Alt+S, Alt+O." PASS:
zero automatic speech incl. arrows; answers prompt/brief/correct; playing
resumes immediately. FAIL: unrequested utterance, wrong/stale answer,
Alt plays note.

**Check 4 — Panic and safe exit.** Sound ringing (held chord/sustain/
bols). "Stop all sound without leaving. Play one note. Leave and restore
your reader." PASS: one Backspace instant silence, still in Play proven
by next note; twice exits, exact Exit prompt once, reader restored by own
method, tester states landing screen from speech. FAIL: ringing remains,
one press exits, exit leaves sound, wording differs, landing confuses.

**Check 5 — Switching by ear.** "Enter+2 Tabla: Ge, Na, Tin, Dha.
Enter+4 Guitar: arm chord, strum down/up. Enter+1 Harmonium: Sa." PASS:
prior sound stops, only new name spoken, strokes/strums/note correct, no
stutter. FAIL: wrong instrument, prior ring-over, extra speech, dropped
first note.

**Check 6 — Tabla hands + left-handed truth.** "Play both hands together,
fast repeats. Turn on left-handed Tabla in Setup, return, Alt+L, find Ge
and Na mirrored." PASS: simultaneous bols sound, repeats clean, Alt+L
true, every bol findable once mirrored. FAIL: hand cut-off in app, lost/
duplicated bol, Alt+L disagrees.

**Check 7 — Interruption recovery.** Facilitator triggers one pre-agreed
interruption: keyboard disconnect, headphone unplug, call simulation,
Home+return. "Recover, play again, exit safely." PASS: safe silence, no
stuck note, recovery by touch/reconnect without force-stop/sighted help,
exit exact TTS. FAIL: stuck/crash/trapped/help needed.

**Check 8 — Touch-only.** Keyboard disconnected. "Choose Piano, start,
play Sa Ga Pa by touch, Stop and Exit by touch." PASS: keys findable/
labelled, pitches match keyboard map, Stop/Exit work, Start/Exit flow
unchanged. FAIL: unlabelled/unreachable keys, wrong pitch, Exit/Stop
hidden or keyboard-only.

**Check 9 — Keyboard Check + Key Guide independence.** Unfamiliar keyboard
if available. "Prove A S D F and J K L semicolon in Keyboard Check. Find
one unknown thing in Key Guide — komal note or guitar chord — and play
it." PASS: keys reported truthfully, guide heading-navigable, learned key
plays documented sound. FAIL: misreport, unnavigable guide, drift.

**Check 10 — Settings stay set.** "Change root/volume/haptics/left-handed
Tabla. Leave app completely, reopen, prove setting + setup unchanged."
PASS: immediate, survives restart, confirmable by ear/semantics. FAIL:
lost, wrong instrument, visual-only confirmation.

**Validation passes only if** Checks 1–5 pass for every tester, 6–10 pass
or founder decision recorded per failure, and no tester felt trapped,
talked over, or unable to stop sound — those feelings are blockers alone.

Ask afterwards, record verbatim with consent: (1) Could you play a full
song/practice session this way? (2) Any moment you didn't know where you
were or how to stop/exit? (3) Did app speak unasked? (4) Delay on your
setup: playable, noticeable, or unplayable? (5) One thing to fix first?

```text
TactileBand blind-musician validation
Version/build:  Date:  Tester (consent name or A/B):
Reader+version:  Phone+Android:  Keyboard+connection:  Audio route:
Check 1 First note: PASS/FAIL — time, notes
Check 2 Scale/phrase: PASS/FAIL — notes
Check 3 Silence/Alt: PASS/FAIL — notes
Check 4 Panic/exit: PASS/FAIL — notes
Check 5 Switching: PASS/FAIL — notes
Check 6 Tabla/left-handed: PASS/FAIL/NOT RUN — notes
Check 7 Interruption: PASS/FAIL/NOT RUN — notes
Check 8 Touch-only: PASS/FAIL/NOT RUN — notes
Check 9 Check/Guide: PASS/FAIL/NOT RUN — notes
Check 10 Settings persist: PASS/FAIL/NOT RUN — notes
Answers to 5 questions:  Facilitator help given (state honestly):
Overall: PASS/FAIL
```

## 12. Regression

Muscle memory is sacred; an unannounced key-map change breaks every
player's hands. Every bug fix adds a test that would have caught it, or
written note why impossible + named manual check added here/release
checklist. Map/Alt/TTS/screen/drawer/instrument-order/forbidden-key change
needs founder approval + same-change `CLAUDE.md`, onboarding, Key Guide
data, tests, release notes — QA verifies all five; four is fail. Shared
Harmonium/Piano fix tested both; Tabla both handednesses; Guitar >1 root.
No test disabled/deleted/weakened for green; wrong expectation changed
openly same PR with founder-readable reasoning.

**Smoke, every candidate/risky change:** aeroplane cold start <3s low-cost,
onboarding correct; Home/status/drawer order; each instrument Setup→exact
Start→first sound→30s zero auto-TTS→panic→exact Exit; Enter+1–4 full cycle;
Alt+I/S/O/T/L/R/H on melodic + Tabla; touch note/Stop/Exit; disconnect/
reconnect Play safe; settings survive restart, left-handed agrees both places.

**Full, every release:** Section 4 TalkBack+Jieshuo+touch; Sections 5–10;
Section 11 ≥2 testers; fresh install + upgrade from previous public
(settings/setups preserved, onboarding absent, no surprise sound);
rollback previous APK/AAB install-tested before needed, bad release
replaced by higher version code, never silent file swap.

| Change | Extra regression beyond smoke |
|---|---|
| Map/definition | Unit maps, guide drift, Keyboard Check, instrument deep pass, Check 2/5 |
| TTS/Alt/Start/Exit | Exact strings, zero-auto-TTS, both readers Start/Exit, Checks 1/3/4 |
| Audio/samples/SoundPool | Polyphony, sustain, tabla latency, levels, interruption, soak |
| Navigation/Home/Setup | Order UI tests, focus both readers, 200% font |
| Settings/DataStore | Persistence, corruption, upgrade preservation, left-handed sync |
| Theme/contrast/type | Contrast, 200%, dark/light/high, greyscale states |
| Dependency/SDK/build | Full CI, manifest/permission/licence audit, fresh+upgrade, aeroplane |
| Instrument 5–9 future | Registry, generated guide/check, full checklist, validation incl. new instrument, no core special case |

## 13. Release gate criteria

All gates pass; never averaged. One failure = no release. Exception needs
written founder decision in decision log naming gate/risk/follow-up; S1
gates have no exception.

- [ ] **Build:** Actions green exact release commit (unit/UI/lint); APK+AAB
  named, version name/code bumped, tagged. Exact TTS asserted + heard.
  Manifest/dependency/asset/licence audits clean, About mirrors credits.
  No placeholder/fake/dead UI; no secret/key/password/token/personal data in repo.
- [ ] **Functional/safety:** Section 4 passes TalkBack+Jieshuo+touch, no
  open S1/S2. Zero auto-TTS 2 min/instrument. Panic/exit keyboard+Back+touch
  every instrument. Reader never force-toggled; landing focus verified both
  readers. No stuck note disconnect/background/call/alarm/rotation/unplug/
  route change. Status/Alt/guide/check truthful and mutually agreeing.
- [ ] **Hardware/audio:** Matrix complete or not-tested with founder
  decision; wired latency targets met; Bluetooth limits in guide+notes.
  Cheap-keyboard rollover/ghosting/latch safe. Polyphony/sustain/levels/
  tabla latency/30-min soak pass low-cost SoundPool.
- [ ] **Accessibility:** 200% font, AA contrast (+high contrast), 48dp,
  focus/labels/greyscale pass every screen light+dark.
- [ ] **Promise:** Aeroplane fresh install plays all four. No ads/accounts/
  paywall/backend/analytics/tracking in code/deps/behaviour. Preferences only.
- [ ] **Human:** Validation passes ≥2 testers, Checks 1–5 all, no trapped/
  talked-over/cannot-stop report. Simple-English notes: new/fixed/test,
  map/flow changes loud; changelog updated; rollback build available.
  Founder report plain English with evidence, phone try-steps, honest risk;
  no screenshot-only proof, no visual/password/OTP/PC requests.

**Release record** per build in repo: version/code, commit/tag, Actions
run, devices/keyboards/routes/readers, matrix pass/fail/not-tested, latency
+method, validation summaries, open defects+severity+founder decisions,
permission/dependency audit, rollback identity. Simple screen-reader-
readable English. No analytics/phone-home crash service by design, so
post-release quality = Section 14 reports + founder listening + prompt
higher-version fixes; S1/S2 reproduced or honestly unreproduced with
environment, regression added, next notes call it out. User silence is
not proof; ask validation group directly each release.

## 14. Accessible bug report template

Completable by blind user with TalkBack/Jieshuo, voice or typing, no
screenshot, visual checking, password/OTP/personal data, or PC. Copy,
fill what you can; "do not know" valid anywhere. Voice note covering same
points equally valid; maintainer transcribes into this shape.

```text
TactileBand bug report

1. What happened? (1-2 sentences)
2. What did you expect?
3. Steps again: 1)  2)  3)
   (Instrument, keys in order e.g. A S D F, Alt+I, Backspace twice,
   touch or keyboard.)
4. Every time, sometimes, or once?
5. App version (About & Credits, last menu item; or "do not know"):
6. Phone make/model + Android version if known:
7. Screen reader (TalkBack/Jieshuo, version if known; on/suspended/off?):
8. Keyboard (Bluetooth/USB-OTG/touch only, model if known, connected?):
9. Sound route (speaker/wired/Bluetooth headphones):
10. Instrument + remembered settings (root/octave/left-handed/latch/volume):
11. Exact words app spoke, if any (Start/Exit/Alt — as exact as you can):
12. Could you stop all sound? Could you exit Play Mode? (Yes/no each.
    If no, say so clearly at top — most urgent.)
13. Anything else? (Call, disconnect, rotation, aeroplane mode, update...)

Never send passwords, OTP codes, CNIC/ID numbers, or personal documents.
We will never ask for them.
```

Triage: severity from reporter's seat; reproduce closest environment or
record why not; fix linked to regression test/manual check; reply simple
English — found, changing, which build; thank reporter. Cannot-stop or
cannot-exit is S1 until proven otherwise.

## 15. Records, roles, maintaining this plan

**Founder** approves locked changes, exceptions, release; receives plain
evidence; never asked visual/password/OTP/PC steps. **Developers/AI agents**
run CI + equipped manual checks, record environments honestly, never claim
works without evidence. **Blind testers** run Section 11, judge playability/
latency; trapped/talked-over/cannot-stop verdict overrides all else.
**Plan maintainer** syncs this plan same-change with behaviour/map/screen/
locked changes per `CLAUDE.md`.

Evidence states build, date, tester, device/Android, reader+version,
keyboard/connection, route, network, font/theme where relevant, section
run, per-item pass/fail, defects; latency states method/percentile.
"Tested, works" without environment = not tested.

New screen/instrument/setting/shortcut adds checklist, automated tests,
matrix and validation impact same change; instruments 5–9 add Play
subsection modelled on 4.9 + validation check. Escaped bug adds catching
check + honest release-record note. Document/locked conflict logs doc bug,
tests follow `CLAUDE.md`/Section 1 until founder resolves. Review each
major version; keep locked checks forever; simple English, real headings,
meaningful links, no picture-carried information.

TactileBand exists so blind musicians can play freely, independently, and
with dignity. Testing keeps that true on a cheap phone, cheap keyboard, in
aeroplane mode, in the hands of the person it was built for. If a check
protects no musician, remove it. If it protects one, run it.
