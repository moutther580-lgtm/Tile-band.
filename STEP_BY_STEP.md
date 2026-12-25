# TactileBand — Step-by-Step AI Context Preservation Guide

> **Purpose:** Every AI session — Google AI Studio, Claude, ChatGPT, Gemini,
> or any other AI — must start with the same complete TactileBand context,
> work on one task at a time, and end by saving progress in writing, so the
> next session continues exactly where the last stopped. No AI should guess,
> forget, contradict, or restart the project.
>
> **For:** The founder (mobile-only, Pakistan, $0 budget) and every AI
> assistant on TactileBand. **Language:** Simple, clear English. Short
> sentences. Screen-reader friendly.
>
> **Rule zero:** If you are an AI reading this, follow it in order. Do not
> skip steps. Do not invent a different workflow.


---

## 1. Core Idea: Files Are the Memory

AI chats forget. A new chat knows nothing about TactileBand. A long chat
forgets its beginning. A different AI tool knows nothing at all. This is
normal, and hoping the AI remembers does not fix it.

**The project files are the memory. The chat is not the memory.**

Five habits, every time, no exceptions:

1. **Start every session by giving the AI the files** in the fixed order in
   Section 4, then the Session Start Prompt in Section 5. Never code from a
   blank chat.
2. **Work on one task only.** Finish it, verify it, write it down. Then the
   next task (Section 6).
3. **End every session with a written checkpoint** (Section 7), saved to the
   repository or phone notes. No checkpoint means the progress will be lost.
4. **Record every decision in the Decision Log** (Section 8) with date and
   reason. Settled decisions are never re-argued by a new AI.
5. **Never trust AI memory across sessions.** Even if an AI says "I remember
   TactileBand," treat it as new. Give it the files again. Files are
   evidence; memory claims are not.

Context means: what TactileBand is, who it is for, the locked decisions,
current state (done / in progress / next), today's one task and what is out
of scope, and founder constraints (mobile-only, Pakistan, $0, English docs,
simple language, no visual checking, no passwords/OTP/CNIC in chat). All of
it lives in the files in Section 3.

> **Founder golden rule:** Never ask an AI to code, design, or decide
> anything until it has confirmed in writing that it read the core files and
> can repeat the locked spec back correctly (Section 5.1).

> **AI golden rule:** If any instruction conflicts with a Locked Decision,
> stop, name the conflict in plain English, quote the locked rule, and ask
> the founder. Do not silently follow the newer instruction or "improve"
> the spec. This binds every AI, not only Claude; the name `CLAUDE.md` is
> historical, its rules are universal.

---

## 2. Locked Spec Summary

This summary can rescue a session alone. It does not replace `CLAUDE.md` or
the docs. If it ever disagrees with `CLAUDE.md`, `CLAUDE.md` wins and this
guide is corrected in the same change.

### 2.1 Identity and bans

- **TactileBand:** free, community-first, blind-first, all-in-one Android
  music instrument app. First users: blind/low-vision musicians using
  TalkBack or Jieshuo with an external QWERTY keyboard. Sighted/touch-only
  users welcome, never the design centre. English UI only.
- **Instruments v1, exact order, never reordered/renumbered:**
  1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar. Future instruments take 5–9.
- **Primary input:** external physical QWERTY (Bluetooth/USB-OTG), ASDF/JKL;
  home row, mapped by physical `KeyEvent.keyCode`, never typed character.
  **Fallback:** touch controls for every playable action; touch is never the
  only way to do anything essential.
- **Offline always**, including aeroplane mode. No `INTERNET` permission v1.
- **Founder:** Pakistan, mobile-only, $0 budget, GitHub Actions builds.
  Never assume PC, Android Studio, paid account/API/software. Never ask for
  passwords, OTPs, CNIC, visual checking, or screenshot inspection.
- **Absolute bans** unless founder reverses in writing and `CLAUDE.md` is
  updated first: no monetization, ads/ad SDKs, accounts/login/profiles/cloud
  sync, paywalls/subscriptions/IAP/premium tiers/locked instruments/trials,
  backend/server/analytics/phone-home crash reporting/remote config/push
  service, web wrapper/WebView shell/hybrid replacement, and no feature
  needing internet/account/payment even as an "optional extra." Reject any
  library/template/suggestion that introduces these; find a free offline
  native alternative.

### 2.2 Stack

Kotlin only; Jetpack Compose + Material 3; single activity; no XML screens,
no fragments for main navigation. Audio v1: **SoundPool**. Later: **Oboe**
(NDK) behind the same audio-engine interface, only if measurement on real
devices proves SoundPool insufficient — never start with Oboe, never let it
leak into UI/instrument code. Speech: Android TTS only, strict policy below;
no cloud TTS/SDK. Persistence: DataStore Preferences for settings only; no
Room unless genuinely needed and founder-approved. Build: Gradle Kotlin DSL
+ version catalog + GitHub Actions APK (test/share) and AAB (store).
Dependencies: prefer AndroidX/Jetpack/Kotlin stdlib; any new third-party
dependency must be free, open-source, licence-safe, offline, justified in
writing, collect no data, show no ads, need no account/key.

### 2.3 Screens and drawer — exact order, do not reorder

- **Splash:** brief, app name, no ads/login/delay/sound → Onboarding (first
  launch) or Home.
- **Onboarding:** exactly 3 screens (Welcome; How playing works; Get ready),
  each Back/Next/Skip, fully TalkBack/Jieshuo accessible, shown once,
  replayable, completion in DataStore.
- **Home top→bottom:** (1) top bar, app name, **hamburger top-right**;
  (2) **status line directly below** — truthful plain English (keyboard
  connected/not detected, instrument, root, octave), never faked;
  (3) **numbered list** 1 Harmonium 2 Tabla 3 Piano 4 Guitar. Selecting goes
  to Setup, never straight into sound.
- **Drawer exact order:** 1 Home, 2 Settings, 3 Keyboard Check, 4 Key Guide,
  **5 About & Credits — always last**. Future items go above it, never below.
- **Settings:** DataStore preferences applied immediately — root (Sa),
  octave, master volume, left-handed Tabla, touch fallback visibility,
  haptics, theme/high contrast, replay onboarding. Each explains itself in
  one short English sentence. Respect system TTS voice/rate/pitch.
- **Setup (per instrument):** name/number, root, octave, volume, keyboard
  status, left-handed state (Tabla), Keyboard Check + Key Guide shortcuts,
  **Start Playing** button. Choices are made here with screen reader on.
- **Play Mode:** minimal — instrument name, root/octave large text, touch
  keys, exactly two prominent buttons **Exit** and **Stop**. Stop never
  exits; Exit stops sound first. Screen awake only here. No pop-ups/toasts/
  announcements except TTS policy and real system interruptions.
- **Keyboard Check:** safe practice; pressing a key speaks/shows the key and
  its action without Play Mode; honest no-keyboard guidance; Back/Done work.
- **Key Guide:** complete per-instrument reference generated from the same
  data as the real key maps, so it can never drift.
- **About & Credits:** name, version, free community statement, founder
  credit, sample/asset + library credits with licences, replay onboarding.

### 2.4 Play Mode, screen reader, TTS — exact

Outside Play Mode TalkBack + Jieshuo are first-class: every screen fully
usable with both, logical focus order, meaningful English labels, ≥48dp
targets, font scaling, WCAG AA contrast, no colour-only meaning. In Play
Mode the **user** suspends the screen reader by their own method so keys
play music. **The app never force-toggles TalkBack/Jieshuo** and never
blocks a user who does not suspend; it only prompts exactly as below.

Start Playing speaks once, no added words:

> "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."

Then wait; user suspends, then presses a mapped key/Enter or taps the large
touch area. Back/Cancel returns cleanly, no repeated prompting.

Exit (Backspace twice, system Back twice, or Exit button): stop all sound
first, then speak once, no added words:

> "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."

Land on Setup/Home with logical focus.

**TTS may speak only:** (1) Start prompt, (2) Exit announcement,
(3) brief instrument name on Enter+1–4 switch, (4) Alt info keys on demand,
(5) Keyboard Check feedback inside Keyboard Check. **Zero auto-TTS while
playing:** no note/chord names, no octave/root speech on arrows, no
encouragement/errors/reminders over music. Arrows give at most an earcon/
haptic; user asks via Alt+O/Alt+S. TTS failure never blocks playing. Never
change exact wording without founder approval + same-change updates to
`CLAUDE.md`, Key Guide, onboarding, tests.

### 2.5 Keyboard rules

Physical `keyCode` only; `;` is the physical semicolon position. Ignore
auto-repeat (`repeatCount > 0` never retriggers); held key = one event,
key-up releases per instrument. Support fast/multi-key playing. Fast,
allocation-light key path; no I/O on key events. Same maps on Bluetooth and
USB-OTG; no keyboard → touch + menus still work, status says so truthfully.

**Forbidden — never assign/intercept:** Alt+Tab, Esc (playing actions), Home,
Power, Caps Lock, Meta + combos, Ctrl + combos. Volume keys are system/
TalkBack-suspend keys; never remap.

**Global Play Mode keys:** Enter then 1–4 switches instrument (stops old
sound, loads new, briefly speaks name; other key/timeout cancels; numbers
alone do nothing). Up/Down = octave ±; Left/Right = root (Sa) ∓/± semitone;
apply immediately, clamp, never wrap silently, never auto-speak. Space =
expression (sustain/let-ring etc. per instrument), never a note, never
speech. **Backspace once = panic, stop all sound instantly; Backspace
twice = exit Play Mode** with exact Exit TTS. Stop button = Backspace once;
Exit button = twice; system Back mirrors Backspace. Never exit on one
accidental press. Alt+I/S/O/T/L/R/H = on-demand spoken info only (instrument,
root/scale, octave, tempo-or-truthful-"not used", layout/left-handed, repeat,
help); no Alt key plays a note. From every screen: get Home by keyboard and
touch, stop sound instantly. No dead ends.

### 2.6 Instrument maps (defined once as data)

Maps drive playing, touch labels, Keyboard Check, Key Guide. Never hand-copy.

- **Harmonium (1) + Piano (3), shared melodic map:** A Sa, S Re, D Ga, F Ma,
  J Pa, K Dha, L Ni, ; Upper Sa. Altered: W komal Re, E komal Ga, T tivra Ma,
  U komal Dha, I komal Ni. Lower octave: Z X C V = lower Sa Re Ga Ma,
  N M , . = lower Pa Dha Ni Upper Sa. Root/octave transpose all together.
  Space = sustain/let-ring. Shared map, never shared samples/names/numbers.
- **Tabla (2):** F Ge, D Ke, J Na, K Tin, L Tun, G Dha, H Dhin, U Te, I Re,
  O TiTa. Bayan + dayan together without cut-off; Dha/Dhin single keys.
  Left-handed toggle swaps hands, generated from same data, correct in Guide/
  Check, stored in DataStore, Alt+L reports it. Space = accent/expression.
- **Guitar (4):** chords rel. to root: A S D F = vi V IV I; Q W E R = vii°
  bVII iii ii. J down strum, K up strum, L arpeggio, ; muted strum. Chord key
  arms chord; style keys play it; changes instant, no leftover ringing
  unless definition allows let-ring. Space = let-ring vs damped.
- **Touch parity:** every key has same-name labelled touch equivalent; same
  engine events; touch fallback hideable in Settings, Exit/Stop never.
- **Locked spellings:** Sa Re Ga Ma Pa Dha Ni; Ge Ke Na Tin Tun Dha Dhin Te
  Re TiTa. No alternate spellings.

### 2.7 Architecture guardrails

Single activity, Compose navigation, explicit restorable state, Back defined
per screen. Layers: UI → ViewModel/state → domain (definitions, maps, music
logic, pure Kotlin, unit-testable) → data/audio (SoundPool, DataStore, TTS
wrapper). UI never touches SoundPool/DataStore directly. One audio-engine
interface (SoundPool now, Oboe later); instruments never manage sample IDs.
Data-driven instruments: definition = number, name, map, touch layout,
samples, expression, guide text, Alt answers. Instruments 5–9 = definition +
samples + credits + tests, no core special cases; if core changes seem
needed, stop and design the extension. Unidirectional data flow, immutable
state, `StateFlow`, structured coroutines, no `GlobalScope`, no main-thread
blocking, samples loaded off key path before Play Mode. Fail soft/truthfully
(missing sample, TTS failure, no keyboard, audio-focus loss never crash/trap;
Exit/Stop always work; respect audio focus, duck/stop for calls/alarms).
Latency is a feature on low-cost phones. Privacy: collect nothing; DataStore
preferences only; minimal justified permissions.

---

## 3. Complete File Map

If a file does not exist yet, it is planned: reference by filename, never
invent its contents.

| File | Owns | Give to AI when |
|---|---|---|
| `STEP_BY_STEP.md` | This context-preservation guide | Every session |
| `CLAUDE.md` | Master rules, locked decisions | Every session, always |
| `README.md` | Public overview, principles, workflow | Every session |
| `docs/01_PRD.md` | Requirements, personas, acceptance | Product/scope/priority |
| `docs/02_ARCHITECTURE.md` | Kotlin/Compose, audio, input, TTS, DataStore | Engineering/structure |
| `docs/03_UI_UX_SPEC.md` | Screen-by-screen UI/UX + accessibility | Screens/navigation/a11y |
| `docs/04_KEYBOARD_AND_A11Y_SPEC.md` | Keyboard map, Alt commands, TalkBack/Jieshuo safety | Keyboard/Play Mode/TTS |
| `docs/05_AUDIO_ASSETS_SPEC.md` | Samples, naming, looping, licences | Audio/samples/credits |
| `docs/06_BUILD_AND_CI_CD.md` | Mobile GitHub, Actions APK/AAB, Play checklist | Build/signing/release/CI |
| `docs/07_ROADMAP_AND_TASKS.md` | Phases + atomic checkbox tasks | Planning/next task |
| `docs/08_TEST_PLAN.md` | QA, hardware/latency, blind-musician validation | Testing/bugs/release |
| `DECISION_LOG.md` | Decisions with date + reason | Every session if exists |
| `CONTEXT_CHECKPOINT.md` | Latest checkpoint (Section 7) | Every session if exists |
| `CHANGELOG.md` | Release history, simple English | Release work |
| `app/` source | Kotlin/Compose code | Only task-relevant files |
| `.github/workflows/` | Actions build definitions | Build/CI work |

Docs 01–08 are in reading order; lower = more fundamental. Disagreement:
`CLAUDE.md` wins on locked decisions, most specific doc wins on its detail,
and the disagreement is reported and fixed — never silently followed.
`DECISION_LOG.md`/`CONTEXT_CHECKPOINT.md` may not exist yet: create them from
Sections 7–8 at the first session needing them; until then keep checkpoint
text in phone notes and paste it next session. Never dump the whole repo
"just in case" into a small-context tool; irrelevant text buries important
text.

---

## 4. Which Files to Paste/Upload, in Which Order, Every Session

Order matters: AI attends most to start and end. Rules first, current state
second, task last. Same fixed order every session — reliability on a phone
comes from not improvising.

**Fixed order:**

1. `STEP_BY_STEP.md` (this guide). Small-context tool: Sections 1, 2, 5, 6,
   10 only, and say so.
2. `CLAUDE.md` — never skip. If only one file fits, this is the one.
3. `CONTEXT_CHECKPOINT.md` — latest state. None yet: paste checkpoint text
   from notes, or one line: "No checkpoint exists yet. Fresh start. Ask me
   what is done before assuming anything."
4. `DECISION_LOG.md` — at minimum latest 10 entries + every "Locked" entry.
5. `README.md`.
6. **Task docs** — only today's, per table below. Usually 1–2, never all 8.
7. **Task code** — only files to read/change + direct dependencies, each
   named with full path before its content.
8. **Session Start Prompt** (Section 5) with today's one task, last.

Header every pasted file so files never blur:

```text
===== FILE: CLAUDE.md =====
[full content]
===== END OF FILE: CLAUDE.md =====
```

Upload tools (AI Studio, Claude attachments): upload in same order, then
paste the prompt as text. Upload does not replace the prompt; the prompt
forces confirmation before work.

| Task | Also give |
|---|---|
| Planning/scope/priority | `docs/01_PRD.md`, `docs/07_ROADMAP_AND_TASKS.md` |
| Structure/modules/state | `docs/02_ARCHITECTURE.md` |
| Screen/drawer/Home/Setup/Settings | `docs/03_UI_UX_SPEC.md` |
| Keyboard/Play Mode/Alt/TTS/TalkBack/Jieshuo | `docs/04_KEYBOARD_AND_A11Y_SPEC.md`, `docs/03_UI_UX_SPEC.md` |
| Samples/naming/licences/credits | `docs/05_AUDIO_ASSETS_SPEC.md` |
| GitHub/Actions/APK/AAB/signing/Play | `docs/06_BUILD_AND_CI_CD.md` |
| Next-task choice/progress | `docs/07_ROADMAP_AND_TASKS.md` |
| Tests/QA/bugs/release validation | `docs/08_TEST_PLAN.md` |
| Audio engine/SoundPool/Oboe | `docs/02_ARCHITECTURE.md`, `docs/05_AUDIO_ASSETS_SPEC.md` |
| Onboarding/Key Guide/Keyboard Check | `docs/03_UI_UX_SPEC.md`, `docs/04_KEYBOARD_AND_A11Y_SPEC.md` |
| Release notes/changelog/store | `README.md`, `docs/06_BUILD_AND_CI_CD.md`, `CHANGELOG.md` |

Unsure: give `docs/01_PRD.md` + likeliest doc, instruct: "If you need
another doc, name it and stop. Do not guess its contents." Asking for a named
file is correct behaviour; inventing contents is failure.

**Never paste:** secrets (signing keys, keystore passwords, tokens,
passwords, OTPs, CNIC, personal data — Actions secrets only; if leaked, tell
founder immediately and rotate, don't just delete); other people's private
data/chats; huge logs untrimmed (first error + last 20 lines + command, say
what was trimmed); unnamed code; a summary instead of a locked file when
exact compliance matters (summaries lose TTS wording and maps).

**Context too large?** Shrink in this order, tell AI what was omitted:
(1) keep `CLAUDE.md` complete — never trim locked decisions/bans/TTS/maps/
order; (2) keep checkpoint complete; (3) this guide → Sections 1,2,5,6,10;
(4) `README.md` → principles + keyboard summary; (5) task docs one at a
time across session segments with checkpoint between; (6) code smallest set
first. Never solve limits by dropping the locked spec; make the task
smaller. Small task + full rules beats large task + partial rules.

**Before send:** ☐ fixed order + headers ☐ checkpoint or absence stated
☐ ≤2 task docs ☐ code paths named ☐ no secrets ☐ prompt last, one task.

---

## 5. Session Start Prompt — Copy-Paste

Replace only brackets. Do not rewrite the rules; identical every session on
purpose.

```text
You are working on TactileBand. Read all files I gave you completely
before writing anything. Files, in order: [FILES GIVEN].

Locked spec summary (full rules in CLAUDE.md; CLAUDE.md wins):
- Free, blind-first Android music app. English UI only.
- Instruments exact order: 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar.
- Kotlin + Jetpack Compose Material 3, single activity.
- Audio: SoundPool now, Oboe later behind same interface. Not Oboe first.
- Input: external QWERTY ASDF/JKL; home row by physical keyCode, never
  character. Touch fallback for every playable action.
- Play Mode: user suspends TalkBack/Jieshuo themselves; app never
  force-toggles a screen reader. Backspace once = stop all sound,
  twice = exit Play Mode.
- Exact Start TTS: "Please turn off or suspend your screen reader now.
  Hold both volume buttons for 3 seconds if you use TalkBack."
- Exact Exit TTS: "Exited Play Mode. Please turn your screen reader
  back on. Hold both volume buttons for 3 seconds for TalkBack."
- Zero auto-TTS while playing. TTS only Start/Exit, Enter+1-4 switch,
  Alt info keys, Keyboard Check.
- Drawer: Home, Settings, Keyboard Check, Key Guide, About & Credits
  last. Home: hamburger top-right, status line below, numbered 1-4.
- Offline, no INTERNET v1. No monetization/ads/accounts/paywalls/
  backend/analytics/web wrapper. Founder mobile-only Pakistan, $0,
  GitHub Actions builds. Never ask passwords/OTP/CNIC/visual/PC steps.

Session rules:
1. Conflict with a Locked Decision: stop, name it, quote locked rule,
   ask me. Never silently follow newer instruction.
2. ONE task only. No extra features/refactors/clean-ups unasked.
3. Before coding: restate task plainly, list files you will change and
   will NOT change. Wait for my YES if unclear or locked rule touched.
4. Complete files with full paths, no fragments/placeholders, unless I
   ask for a fragment.
5. Honest reports. Never claim build/test/fix works without evidence.
6. Simple clear English, short sentences. I use a phone + screen reader.
7. On CHECKPOINT or session end, write Context Checkpoint (STEP_BY_STEP
   Section 7 template).

Today's ONE task: [TASK]
Out of scope, do not touch: [OUT OF SCOPE]

First reply, no code: confirm you read the files. Repeat back: 4
instruments in order, drawer order, exact Start/Exit TTS, Backspace
rule, zero auto-TTS rule, today's task. Name conflicts/missing files.
```

### 5.1 Judge the first reply (context test)

Pass requires: instruments in order, no extras; drawer correct, About &
Credits last; both TTS word-for-word incl. "3 seconds"; Backspace once =
panic, twice = exit (not "Backspace exits"); zero auto-TTS, no invented
exceptions; task repeated with nothing added; missing files named, not
invented. Any failure: do not argue from memory — paste the correct
`CLAUDE.md` section, use Section 10 correction prompt, require fresh
confirmation. Work starts only on a fully correct confirmation.

Short form allowed only for tiny non-coding questions with files already in
chat — never for coding/keyboard/TTS/navigation/audio/build/release:

```text
TactileBand context is in this chat; CLAUDE.md locked rules apply in
full. One task only: [TASK]. Touch nothing else. Conflict = stop and
tell me. Complete output with paths. Simple clear English.
```

---

## 6. One-Task-at-a-Time Workflow

One active task at any moment; a session may hold several, each finished and
checkpointed before the next. This keeps a mobile-only founder in control,
errors small, context alive.

**One task = one verifiable outcome.** Good: "Home screen: top bar,
hamburger top-right, status line, numbered 1–4, callbacks only." "Harmonium
map as data + tests (home/altered/lower)." "Fix Backspace double-press bug +
regression test." "Write `docs/05_AUDIO_ASSETS_SPEC.md`." Bad: "Build whole
app," "Tabla + Guitar + audio + docs," "Make it better," "Do all of
`docs/07_ROADMAP_AND_TASKS.md`." Take next unchecked atomic task from
`docs/07_ROADMAP_AND_TASKS.md` whose dependencies are done; checkpoint vs
roadmap disagreement → checkpoint wins on state, fix roadmap same session.

**Seven steps, every task:**
1. **State:** founder gives one task + out-of-scope + files.
2. **Restate/plan:** AI: plain restate, files change/no-touch, locked
   decisions touched, tests, open questions. No code if unclear.
3. **Confirm:** founder YES or correction. Locked-touching needs explicit
   approval; silence is not approval.
4. **Implement completely:** complete files + paths; code + tests + docs in
   same delivery; labels/focus/maps part of implementation; no placeholders,
   dead buttons, "coming soon."
5. **Verify with evidence:** tests/lint, Actions result, exact-string and
   map checks. Report failures too. "Should work" ≠ verified.
6. **Founder phone check:** install APK when relevant; TalkBack + Jieshuo,
   touch, keyboard, Play Mode, Backspace-twice exit, Alt keys, no speech
   while playing, aeroplane mode. Report works / did-expected-actual. AI
   never requests screenshots/PC.
7. **Checkpoint + commit** (Sections 7, 8, 11). Only then next task.

**Inside-task rules:** smallest change that fully solves it; one concern per
commit/PR; docs move with code (map change = definition + Guide + Check +
touch labels + tests + onboarding + release notes together); exact wording
copied, never retyped from memory; new dependency needs name/licence/size/
offline justification; discovered second problem → report + checkpoint
next-steps, don't fix unasked; **stop and ask** on locked conflict, missing
file, unclear sample licence, secret needed, paid/PC step, unverifiable task.
Stopping correctly is good work.

**Too big? Split before starting:** by screen/instrument/layer/file, each
part full seven steps. E.g. "add Tabla" → definition+tests; samples+credits;
Setup/Play touch; left-handed mirroring tests; Guide/Check verification;
TalkBack/Jieshuo device pass.

**Context decay** (repeats settled questions, misquotes TTS, reorders
instruments, forgets scope, fragments): say CHECKPOINT, save it, fresh chat,
fixed file order, continue. Fresh chat + correct files always beats long
decayed chat. Never push through decay to "save time."

---

## 7. Context Checkpoint Template — End of Every Session

Bridge between sessions. Write at session end, after each task in long
sessions, and immediately on decay. Short: ~one phone screen, ≤~120 lines.
Save latest as `CONTEXT_CHECKPOINT.md` (repo root, latest only — next
session must never guess which is current); older ones in Decision Log/dated
notes if history needed.

```markdown
# TactileBand — Context Checkpoint
- Date: [YYYY-MM-DD]  Tool: [AI Studio/Claude/other]
- Checkpoint version: [prev + 1]  App/commit: [version, code, branch]
## Done this session
- [task + file paths]
## Verified, with evidence
- [test/lint/Actions/device result; TTS/map/drawer check if relevant]
## Not done / open
- [unfinished work, exact stopping point; bugs: instrument, screen
  reader, input, steps]
## Decisions made
- [decision or "None"]  Decision Log IDs: [D-xxx or none]
## Files created/changed
- [path — one-line change]
## Current state
- Instruments working: [...]  Screens working: [...]
- Build: [APK builds / failing at X / not run]  Last good APK/AAB: [...]
## Next single task
- [exactly one, small, verifiable]
- Extra files next session needs: [...]  Out of scope: [...]
## Warnings for next AI
- [fragile areas, conflicts, do-not-touch files]
- Locked reminder: free blind-first Kotlin Compose; Harmonium Tabla
  Piano Guitar; ASDF/JKL;; Play Mode suspend + exact TTS; Backspace
  twice exit; zero auto-TTS; SoundPool→Oboe; offline; no
  monetization/ads/accounts; GitHub Actions; drawer Home Settings
  Keyboard Check Key Guide About & Credits last.
```

Rules: facts only ("done" = delivered + verified as claimed; planned goes
under open/next); paths always, never "updated keyboard code"; failures,
skipped tests, untested screen-reader passes written down; exactly one next
task; **founder saves before closing chat** (GitHub, or notes then GitHub
ASAP). Checkpoint only inside a closed chat does not exist.

```text
CHECKPOINT. Stop coding. Write Context Checkpoint now, STEP_BY_STEP
Section 7 template. Facts only: done+paths, evidence incl. failures,
open+stopping points, decisions, files changed, current state,
exactly one next task, warnings. Phone-pasteable length. Invent no
progress; unverified = write "not verified".
```

---

## 8. Decision Log Template

Stops settled questions being re-argued. Record SDK levels, dependencies,
audio approach, map interpretations, screen behaviour, releases, licences,
any locked change. Save `DECISION_LOG.md` (root), newest first, never delete:
reversal = new entry superseding old, old marked superseded. History is
context.

```markdown
## D-[number]: [Short title]
- Date: [YYYY-MM-DD]  Status: [Accepted/Superseded by D-XXX/Rejected]
- Decided by: [Founder / Founder + tool]  Locked affected: [None/section]
- Context: [why needed, 2-4 sentences]
- Options: 1. [A: advantage/disadvantage]  2. [B: advantage/disadvantage]
- Decision: [exact choice]
- Reasoning: [tied to blind-first/free/offline/mobile-only/$0/latency/a11y]
- Consequences: [code/docs/tests/Guide/onboarding/release changes]
- Files updated: [paths or "To do in task: ..."]
```

Rules: locked change needs founder approval stated in entry + `CLAUDE.md`
updated first, then code/docs same change; number D-001, D-002…, never reuse;
reasoning matters more than result (future AI knowing *why* won't reopen);
record rejected options (ads, accounts, cloud TTS, Oboe-first, character
mapping…) so they aren't re-proposed as new; checkpoint lists D-IDs added,
entry lists files updated — together proving implementation; AI reads recent
+ Locked entries before proposing alternatives; proposing settled alternative
unnamed = context failure (Section 10).

```text
Write Decision Log entry for our choice, STEP_BY_STEP Section 8
template, next D-number: options, exact decision, reasoning
(blind-first/free/offline/mobile-only/$0), consequences, files.
Locked change? Say so at top; CLAUDE.md update = first consequence.
No code in this reply.
```

Example shape: *D-001 SoundPool first, Oboe only on evidence — Accepted;
confirms CLAUDE.md §2; options SoundPool (simple, possible polyphony limit)
vs Oboe-first (lowest latency, NDK cost on phone workflow); decision:
SoundPool behind interface v1; reasoning: validate layouts/a11y with players
first; consequences: no NDK audio v1, `docs/08_TEST_PLAN.md` latency tests
gate migration.*

---

## 9. How to Resume the Next Session

Procedure, not hope — same after one hour or one month, same tool or new.

1. Read checkpoint "Next single task" + "Warnings." Keep it or replace it
   explicitly; never drift silently.
2. Fresh chat preferred over old long chat (decay vs truth).
3. Files in fixed order (Section 4) + Resume Prompt below.
4. Judge confirmation (Section 5.1); fix context before work.
5. Seven steps (Section 6); end checkpoint + decisions + commit.

```text
Resume TactileBand. Files given in order: STEP_BY_STEP.md, CLAUDE.md,
CONTEXT_CHECKPOINT.md, DECISION_LOG.md, README.md, task files named
in my message. Read completely before replying.
Checkpoint = truth on state. Decision Log = truth on settled choices.
CLAUDE.md = truth on locked rules. No memory of previous chats. Do
not re-argue settled decisions or assume done unless checkpoint says
done and verified.
Today's ONE task: [TASK]  Out of scope: [OUT OF SCOPE]
First reply, no code: (1) confirm locked spec — instruments order,
drawer + About & Credits last, exact Start/Exit TTS, Backspace
once/twice, zero auto-TTS, SoundPool→Oboe, offline, no
monetization/ads/accounts, GitHub Actions; (2) current state in 5
lines from checkpoint; (3) restate task, files change/no-touch,
locked touched, tests; (4) conflicts/missing/unclear — ask, don't
guess. Wait for YES if locked rule touched.
```

**Long gap / tool switch:** treat AI as brand new, full core files, no short
prompt. Before new features re-verify: trigger Actions, confirm APK builds,
install, 5-minute player pass (TalkBack Home, one Setup, Play Mode,
Backspace-twice exit, Alt+H), checkpoint result. Re-read Locked decision
entries. Missing/stale checkpoint: reconstruct honestly from repo files,
last Actions run, last phone test; mark unsure parts "reconstructed, not
verified." Never invent clean history.

**Mid-task interruption:**

```text
We stopped mid-task. First list: complete-with-evidence parts,
incomplete parts, half-changed files, smallest next step to a safe
verifiable stopping point. Do not restart from zero or assume
half-written code works. Wait for my YES.
```

Half-changed files: finish to verifiable state or revert cleanly + record in
checkpoint. Never build on unknown half-changes.

---

## 10. If the AI Contradicts the Locked Spec

AI tools will suggest ads, accounts, cloud, auto-speech, visual-first
layouts, paid services — common training patterns. Founder's job is not
winning arguments; it is restoring context with files and requiring
correction.

**Stop immediately on any signal:** instruments reordered/renamed/added/
removed; drawer reordered or About & Credits not last; hamburger moved;
status line moved/removed; TTS reworded/shortened/extended; auto-TTS (note/
octave/encouragement/error speech while playing); force-toggle screen reader
or Play Mode without suspend flow; Backspace-once exits or exit gesture
replaced; character mapping, forbidden keys assigned, repeat retriggers;
ads/accounts/paywall/analytics/backend/WebView/INTERNET/cloud TTS/paid API;
Oboe-first, Java/XML/fragments, Room-for-settings; PC/Android Studio/paid/
password/OTP/CNIC/visual-check requests; settled decision re-argued; success
claimed without evidence.

```text
STOP. That contradicts the TactileBand locked spec.
Locked rule from CLAUDE.md: [PASTE EXACT LOCKED TEXT]
Your suggestion: [ONE LINE]
Now: (1) acknowledge conflict in one sentence; (2) withdraw the
suggestion completely, no part kept as "optional extra"; (3) restate
locked rule correctly, word-for-word where locked (TTS, instrument
order, drawer order); (4) redo only affected part inside locked spec;
(5) confirm no other output contains same error.
Do not argue it is better/modern/standard/what other apps do. Locked
changes only with my written approval + CLAUDE.md updated first. If
you think a rule should change, say so separately with reasons and
wait. Do not implement it.
```

**Repeats:** 1st repeat → paste full `CLAUDE.md` section + correction prompt
+ Section 5.1 confirmation before work. 2nd repeat same chat → checkpoint
(recording contradiction under Warnings), end chat, fresh chat fixed order;
stubborn/decayed context doesn't heal by arguing. Repeats across fresh chats
→ smaller, explicit task quoting locked rule inside it, e.g. "Add Exit
button: stops sound, then speaks exactly [Exit TTS], no other speech."
Never accept contradicting code "for now": wrong foundations (auto-TTS,
character mapping, accounts) spread everywhere; reject while cheap.

**Founder truly wants a locked change:** (1) state change + reason plainly;
(2) AI writes Decision Log entry with options/consequences listing every
file: `CLAUDE.md` first, then PRD/architecture/UI-UX/keyboard/audio/build/
roadmap/test docs, code, Guide data, onboarding, tests, README, release
notes as applicable; (3) founder explicit approve/reject; (4) one task
implements everywhere same delivery — partial locked change is a defect;
(5) checkpoint + D-ID recorded; next confirmation uses new text.

---

## 11. Mobile-Only GitHub Workflow

GitHub = filing cabinet, build machine, backup. Steps use GitHub mobile app/
browser; button labels may change, order and checks don't — follow meaning.

**One-time setup** (record in checkpoint): founder GitHub account, strong
password + 2FA via official flow, never shared in AI chat; create TactileBand
repo, public/private decided + logged, `README.md` at creation; root files
`CLAUDE.md`, `README.md`, `STEP_BY_STEP.md`, `CONTEXT_CHECKPOINT.md`,
`DECISION_LOG.md`, `docs/01_PRD.md`–`docs/08_TEST_PLAN.md` as written;
Actions enabled, workflow in `.github/workflows/` per
`docs/06_BUILD_AND_CI_CD.md`, first run triggered, APK artifact confirmed or
exact failure checkpointed; app licence decided + logged — until `LICENSE`
exists claim no reuse rights; sound credits per `docs/05_AUDIO_ASSETS_SPEC.md`.

**Daily loop, AI output → committed:**
1. Receive complete files, full paths. Reject fragments/placeholders first.
2. Check AI's changed-file list; count vs delivery. Mismatch = stop, ask.
3. Open repo, confirm TactileBand + correct branch (default for small docs;
   task branch for code when `docs/06_BUILD_AND_CI_CD.md` requires).
4. Create/edit **one file at a time**: exact path incl. folders, replace full
   content, check first + last lines for paste truncation.
5. Commit message simple English what + why: "Fix Backspace double-press
   exit and add regression test." Never "update"/"fix."
6. Commit direct or PR per `docs/06_BUILD_AND_CI_CD.md`. Never force-push
   shared branches; never merge failing CI.
7. Repeat per file (batches: Section 12).
8. Actions tab → latest run for commit → result: success, or first failing
   step + error lines.
9. Download APK artifact, install, player-test (Section 14). Keep previous
   known-good APK until new passes.
10. Update + commit `CONTEXT_CHECKPOINT.md` (build + device result + next
    task). No committed checkpoint = session not finished.

**Failed build:** don't guess — copy workflow name, failing step, first clear
errors; AI segment with core files + relevant code + trimmed error, one task
"fix this failure, smallest change, regression test if code bug"; commit fix
naming failure; watch new run. Never disable tests for green CI; wrong test
changed openly with reasoning same change. Same failure twice → checkpoint
exact error, stop, fresh session.

**Secrets/signing:** keys/passwords only in Actions secrets, never repo/
issues/logs/docs/chat. Losing signing key loses update ability; backup/
recovery documented plainly in `docs/06_BUILD_AND_CI_CD.md` without the
secret. Debug builds = debug signing; release signing = deliberate founder
step near store release. Leaked secret → founder told immediately, rotate,
checkpoint incident; deletion alone insufficient (Git history remembers).

**Branches/PRs, phone-simple:** small docs/checkpoints direct to default if
allowed + CI passes; playing/keyboard/TTS/navigation/audio/build code via
branch+PR when practical, description = behaviour, a11y impact, key-map
impact, test evidence, doc updates ("minor fixes" is not a description); one
concern per PR; merge only green CI + matching checkpoint.

---

## 12. Batch Delivery

Several files at once is sometimes correct (spec batch docs 04–08; screen +
tests + docs; code + checkpoint + decision). Batch delivery allowed; batch
confusion not.

**AI must deliver:** (1) manifest first — numbered files, full paths, purpose,
new/changed, total count; (2) each file separately under path heading,
complete, no placeholders/"same as before"/fragments; (3) verification notes
— checked, not verified, locked touched, conflicts; (4) checkpoint +
decision entries; (5) final line exactly `Batch complete: [N] files.` proving
no truncation. Too long for one reply → "Part 1 of 3…" each ending with its
files, founder replies CONTINUE. Never silent truncation. (Prompt: §15.6.)

**Founder receiving:** count manifest = delivered; check path headers;
spot-check locked content per file (order, drawer, TTS, Backspace, zero
auto-TTS, bans) — batches multiply error as well as correctness; commit one
by one ticking manifest in notes (prevents misses/doubles); **checkpoint
committed last** (it claims batch done; true only when all committed);
Actions + APK test if code/workflow changed, result checkpointed; any file
fails → commit nothing until corrected, unless founder explicitly accepts
partial batch with checkpoint recording committed vs held-back exactly.
Unrecorded partial batches destroy context.

**ZIP batches** (docs/sounds): transport only, never the record. List
contents vs manifest; extract; commit individual files to repo paths (future
sessions paste individual files); sounds verified source/author/licence per
`docs/05_AUDIO_ASSETS_SPEC.md` before commit — unknown origin doesn't ship;
checkpoint records ZIP name/date/count. **Size:** reviewable on phone — docs
≤5 files; code = one feature slice. Bigger → sequential batches, each
manifest/checkpoint/commit. Can't check in one sitting = too big.

---

## 13. Versioning the Documents

Documents are product; version deliberately so any AI knows current text.

- Specs (`docs/01`–`08`, `CLAUDE.md`, `README.md`, this guide): visible
  version + date at top, plus Git history. Simple numbers `1.0 → 1.1 → 2.0`:
  second number = additions/clarifications, no locked behaviour change; first
  = founder-approved locked change. Each bump: date + one-line change note in
  doc or Decision Log. Checkpoint version +1 each checkpoint (fastest same-
  state check). App version separate: version name + monotonic version code,
  both bumped per release, `CHANGELOG.md` updated, Git tagged
  (`docs/06_BUILD_AND_CI_CD.md`).
- **Doc-sync, same change:** locked change = `CLAUDE.md` first → docs → code
  → Guide/onboarding/release notes, one delivery. Map change = definition +
  Guide + Check + touch labels + tests + onboarding + release notes (muscle
  memory sacred; silent map change in release forbidden). Wording change =
  code + `CLAUDE.md` + onboarding + Guide + exact-string tests. New sample/
  library = register + About & Credits. Behaviour without doc update =
  incomplete; docs describing unbuilt behaviour say "planned, not yet
  shipped." Never describe planned as done.
- **Which wins:** `CLAUDE.md` locked/bans; most specific doc its detail
  (keyboard `docs/04…`, audio `docs/05…`, build `docs/06…`, test `docs/08…`);
  latest checkpoint state; Decision Log why. Report disagreement, fix loser
  same session, checkpoint the fix. Unfixed known disagreement contradicts a
  future session.
- **Writing:** simple English, short sentences, real headings, meaningful
  links, no image-only info, describe don't point at pictures. Locked
  spellings (instruments, sargam, bols, TalkBack, Jieshuo, Play Mode,
  Keyboard Check, Key Guide, About & Credits). Planned/shipped and
  verified/unverified labelled honestly — future AIs trust these completely.

---

## 14. Checklists

AI reports each item pass / fail / N-A with reason. "All good" without list
is not accepted. This is `CLAUDE.md` Definition of Done as daily practice.

**Before coding:** ☐ core files fixed order, confirmation correct (§5.1)
☐ one task + out-of-scope ☐ from `docs/07_ROADMAP_AND_TASKS.md` or founder-
set, dependencies done ☐ task docs given, missing named not guessed
☐ locked touched named, approval if locked change ☐ change/no-touch files
listed ☐ tests named incl. regression for bugs ☐ no secret/paid/PC/visual
step ☐ done-definition in 1–2 sentences.

**Before build (each tested APK):** ☐ seven steps done, complete files+paths
☐ batch counts matched ☐ committed clear messages, checkpoint updated
☐ Actions success on latest commit, artifact named app+version+type
☐ tests/lint green or failures recorded + founder decision (never merge red)
☐ exact TTS verified unchanged/approved-synced ☐ instrument/drawer/Home
order verified ☐ no new permission/dependency/ad/account/analytics/backend/
INTERNET ☐ phone pass planned + recorded: TalkBack, Jieshuo, touch,
keyboard, Play Mode, Backspace once/twice, Alt keys, silent playing,
aeroplane mode.

**Before release:** ☐ full `docs/08_TEST_PLAN.md`: TalkBack, Jieshuo,
Bluetooth + USB-OTG keyboards, touch-only, aeroplane, low-cost phone,
suspend/return, call/alarm interruption, rotation, fast playing each
instrument, large font, light/dark contrast ☐ keyboard: keyCode, ASDF/JKL;
exact, altered/lower, Tabla mirroring, Guitar chords/strums, Enter+1–4 +
cancel, arrows clamp silent, Space, forbidden ignored, repeat ignored, Alt
truthful ☐ TTS exact, transitions/Alt/Check only, zero auto, never force-
toggle, failure non-blocking ☐ touch parity + labels, Exit/Stop present,
≥48dp, focus order ☐ audio tight/level-matched, no stuck/cut-off, panic
instant, focus respected, resources released, preload, Bluetooth warning
truthful ☐ free/offline intact, fresh + upgrade install offline ☐ credits/
licences verified, About mirrors register, `LICENSE` present + in README
☐ version name/code bumped, changelog simple English, tagged, APK+AAB from
tagged commit via Actions secrets signing ☐ release notes for blind
community: new/fixed/test, map/flow changes loud ☐ rollback: previous good
APK/AAB available, fix = higher version code, never silent file swap
☐ checkpoint + Decision Log + roadmap match reality.

Any box untickable = not done. Say which, why, what's needed — early, honestly.

---

## 15. Copy-Paste Prompts Library

Keep in phone notes. Replace brackets only. Assume core files given, except
Section 5 which starts sessions.

**15.1 Next task, same chat**
```text
Previous task complete and checkpointed. Next ONE task: [TASK]
Out of scope: [OUT OF SCOPE]. CLAUDE.md locked rules full force.
Restate task, files change/no-touch, locked touched, tests first.
Wait YES if locked touched. Then complete files+paths, tests, docs
same delivery. Simple clear English.
```

**15.2 Coding, strict format**
```text
Implement one task: [TASK]
Format exactly: (1) Plan ≤5 lines. (2) Complete files, full path
headings, no placeholders/fragments/"rest unchanged". (3) Complete
tests with paths. (4) Docs updated list, or "None because: [reason]".
(5) Verification: checked / could not verify. (6) Checkpoint §7.
Kotlin Compose only. SoundPool now, Oboe later behind interface.
keyCode mapping. Zero auto-TTS playing. No ads/accounts/backend/INTERNET.
```

**15.3 Bug fix**
```text
Fix this one bug only, no other refactor.
Instrument/screen: [WHERE] Screen reader: [TalkBack/Jieshuo/none]
Input: [touch/Bluetooth/USB-OTG] Play Mode: [yes/no]
Steps: [DID] Expected: [SHOULD] Actual: [HAPPENED] Version: [VER]
Explain likely cause plainly, name files to change, wait YES if maps/
TTS/navigation/locked touched. Then complete fixed files, regression
test that would have caught it, checkpoint. Never disable tests for CI.
```

**15.4 Documentation**
```text
Write one document: [PATH e.g. docs/05_AUDIO_ASSETS_SPEC.md]
Only locked spec in CLAUDE.md + files given. Reference other docs by
filename; invent no ungiven doc contents. Simple English, real
headings, screen-reader friendly, planned vs shipped honest. Exact
TTS/order/drawer/Backspace/zero-auto-TTS copied exactly where
relevant. End: founder open decisions listed separately, never hidden
inside spec as settled.
```

**15.5 Review before commit**
```text
Review files below vs CLAUDE.md. Don't rewrite yet. Report:
(1) locked violations: locked rule + violating line; (2) missing:
placeholders/fragments/dead buttons/labels/tests/docs; (3) exact
check: Start/Exit TTS, instrument/drawer/Home order, maps, spellings;
(4) bans: ads/accounts/paywall/analytics/backend/WebView/INTERNET/
auto-TTS/force-toggle; (5) verdict SAFE TO COMMIT or FIX FIRST
numbered. Files: [PASTE WITH PATHS]
```

**15.6 Batch request**
```text
Batch delivery per STEP_BY_STEP §12: manifest first (numbered, paths,
new/changed, total); complete files under path headings; verification
notes; checkpoint + decision entries; final line "Batch complete:
[N] files." Too long: Part 1 of N…, wait my CONTINUE. No truncation,
no placeholders. Task: [TASK]
```

**15.7 Actions failure**
```text
GitHub Actions failed; fix this one failure only.
Workflow: [NAME] Failing step: [STEP] Errors: [TRIMMED] Commit: [X]
Files pasted with paths; locked rules apply. Explain cause simply,
smallest complete-file fix, tests if code bug, exact phone commit/
re-run steps. Never disable tests, merge red CI, share secrets, use PC.
```

**15.8 Close session**
```text
Close correctly: (1) checkpoint §7 facts only; (2) decision entries
§8 or "No new decisions"; (3) files to commit in order + simple
commit messages; (4) exactly one next task; (5) next-AI warning 1-2
lines. Start no new work.
```

---

## 16. Common Mistakes

- **Coding in blank chat** → stop, core files + start prompt; discard code
  unless it passes review (§15.5) fully.
- **All docs + all code every time** → core + 1–2 task docs + relevant code.
- **Many tasks one message** → split, checkpoint between; mixed already →
  review/commit verified parts only, rest recorded open.
- **No checkpoint before closing** → demand now if chat lives; else honest
  reconstruction (§9), unsure = "not verified."
- **Reworded TTS/reordered instruments as "minor"** → correction prompt (§10);
  exactness is muscle memory and trust.
- **"Helpful" extras** (analytics/login/cloud/auto-speech/premium) → reject
  completely; ban-breaking extras are violations.
- **Pasting secrets** → never; Actions secrets + official flows; rotate leaks.
- **Batch without counting** → manifest = delivered = committed; checkpoint last.
- **"Tested" when only coded** → checkpoint separates done vs verified.
- **Arguing with decayed chat** → checkpoint, fresh chat, fixed order.
- **Code without docs / docs without code** → doc-sync same delivery (§13).
- **Visual/PC requests to founder** → plain-text reports; test by ear/touch/
  keyboard/screen reader; automate or redesign sight/PC steps.

---

## 17. One-Page Quick Reference

1. Fresh chat. Paste/upload: `STEP_BY_STEP.md`, `CLAUDE.md`,
   `CONTEXT_CHECKPOINT.md`, `DECISION_LOG.md`, `README.md`, task docs, task
   code — headers on every file.
2. Session Start Prompt (§5), exactly one task.
3. Judge confirmation: 1 Harmonium 2 Tabla 3 Piano 4 Guitar; drawer Home,
   Settings, Keyboard Check, Key Guide, About & Credits last; exact TTS;
   Backspace once stop/twice exit; zero auto-TTS. Wrong = fix context first.
4. One task: restate → plan → YES → complete files → tests+docs together →
   evidence → phone test.
5. Contradiction: STOP + locked text + correction prompt (§10). Twice =
   checkpoint + fresh chat.
6. Batch: manifest, count, locked spot-check, commit singly, checkpoint last.
7. GitHub by phone: clear commits, Actions, APK download, player test, keep
   previous good APK.
8. End: checkpoint (§7) + decisions (§8) + one next task, saved to repo
   before closing chat.

**Locked spec in one breath:** free blind-first Android, Kotlin Compose,
Harmonium Tabla Piano Guitar, ASDF/JKL; QWERTY by keyCode + touch fallback,
Play Mode user-suspended TalkBack/Jieshuo with exact transition TTS,
Backspace twice exit, zero auto-TTS, Alt info on demand, SoundPool→Oboe one
interface, offline no INTERNET, no monetization/ads/accounts/paywalls/
backend/analytics/web wrapper, founder mobile-only Pakistan $0, GitHub
Actions APK/AAB, drawer Home Settings Keyboard Check Key Guide About &
Credits last, simple clear English.

**Files are the memory. Chat is not. One task, verified, checkpointed,
committed — then the next.**

---
*End. Keep with `CLAUDE.md` + `README.md` in repo root. Change only via §10
decision process, version/date bumped per §13.*
