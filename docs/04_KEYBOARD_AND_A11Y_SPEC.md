# TactileBand — Keyboard and Accessibility Specification

Document: `docs/04_KEYBOARD_AND_A11Y_SPEC.md`
Package: `com.tactileband.app`
Platform: Android, Kotlin, Jetpack Compose, Material 3
Audio: SoundPool in v1, Oboe later behind the same audio-engine interface
Status: Production specification for v1 implementation and testing

This is the complete specification for physical keyboard input, Play Mode,
screen-reader handling, and accessibility. It contains no app code and
defines behaviour precisely enough to implement and test without inventing
behaviour.

## 0. Precedence and consistency

TactileBand is a free, community, blind-first Android instrument app. The user
interface language is English. The v1 instruments, in fixed order, are
1 Harmonium, 2 Tabla, 3 Piano, and 4 Guitar. The design is extensible to
instruments 5 to 9 without renumbering or reordering the first four.

The app works fully offline. It has no monetization, no ads, no accounts, no
backend, and no `INTERNET` permission in v1. Nothing in this specification may
be implemented in a way that introduces any of those things. Keyboard
detection, key handling, speech, settings, Keyboard Check, and the Key Guide
are all local, on-device functions.

Where this document and an earlier draft mapping disagree, the locked
decisions in `CLAUDE.md` and the mappings in this document win. In particular,
implementers must not reintroduce older ideas such as Esc to exit Play Mode,
Z and X for octave, different Alt-key meanings, or different Tabla and Guitar
layouts from earlier drafts. Esc is a forbidden key for playing purposes
(Section 5.4). Exit is Backspace twice, system Back twice, or the on-screen
Exit button. Octave is Up and Down arrows. Root Sa is Left and Right arrows.
One mapping definition drives playing, touch labels, Keyboard Check, the Key
Guide, and tests, so those surfaces can never drift apart.

Drawer order is locked: Home, Settings, Keyboard Check, Key Guide, About &
Credits last; the hamburger is at the top-right of the Home top bar. Future
drawer items go above About & Credits, never below. Selecting an instrument
on Home opens its Setup screen, never sound directly; Start Playing on Setup
begins the Section 7 transition.

## 1. Principles

### 1.1 Blind-first, not blind-also

Blind and low-vision musicians using TalkBack or Jieshuo with an external
QWERTY keyboard are the design centre; visual convenience never outweighs
screen-reader or keyboard usability. Every screen outside Play Mode is fully
usable with TalkBack and, separately, Jieshuo before visual polish counts as
finished. Every playable action is reachable by physical keyboard and by
touch fallback; neither method may become the only way to do something
essential, and both feed identical events into the same engine.

### 1.2 The home row is the instrument

Playing centres on the home row: A S D F under the left hand, J K L ;
(semicolon) under the right. The raised F and J bumps are the landmarks,
with G and H as the gap between hands. Finding F and J by touch locates
every primary note, stroke, and chord without counting from the edge.

### 1.3 Speech serves transitions and questions, never commentary

Android TTS is a transition and on-demand tool, never a commentator. Zero
automatic TTS occurs while playing: no note or chord names, no arrow-key
announcements, no errors over music, no reminders. Speech occurs only at
Start Playing, at Exit, as a brief instrument name on Enter-then-number
switching, on Alt info keys, and inside Keyboard Check (Section 6).

### 1.4 The screen reader belongs to the user

TalkBack and Jieshuo are first-class outside Play Mode. The app never
toggles a screen reader, simulates its gestures, requests control over it,
or blocks and nags a user who keeps it on. It only prompts with the exact
Section 6.2 wording and waits. A user who never suspends it can still play
by touch, use every menu, and exit safely.

### 1.5 Truthful status, no dead ends, instant silence

Announced or displayed status — keyboard connection, screen reader state,
instrument, root, octave, latch, layout — must be true or stated as unknown,
never faked. From every screen, including Play Mode, the user can get back
Home by keyboard and touch and can stop all sound instantly: panic is one
action, never needs confirmation, and exit never happens on one accidental
press. Latency is a feature: samples preload before Play Mode and the key
path does no disk, network, or heavy work.

## 2. Accessibility outside Play Mode

### 2.1 Focus order and semantics

Every interactive element has a clear English label or content description
that says what it does, not what it looks like: "Exit Play Mode", never "red
button"; "Menu, opens navigation drawer", never "More" or "icon". The label
does not repeat the widget role when the screen reader announces the role
itself. Numbered instruments include their number in visible text and in the
spoken label, for example "1, Harmonium, opens Harmonium setup", matching the
Enter then 1 to 4 switching numbers used in Play Mode.

Swipe focus follows reading order: top bar, status line below it on Home,
main content in numbered order, bottom actions. Headings use heading
semantics on Home, Setup, Settings, Keyboard Check, Key Guide, and About &
Credits. Decorative images are not focusable. Dialogs trap focus until
dismissed; closing a dialog or drawer returns focus to its opener. Screen
changes move focus to the heading or first meaningful control, never to an
unlabelled container. The drawer closes with Back and marks the current
destination in text and semantics, not colour alone.

Adjustable controls (root, octave, volume, tempo) expose value, units, and
adjust actions; toggles expose on/off, selected options expose selected
state, and disabled controls expose disabled state plus the reason in the
label where it is not already visible nearby.

### 2.2 Announcements outside Play Mode

Important state changes outside Play Mode use semantics and polite live
regions, not app TTS over the screen reader, and never repeat what focus
movement already spoke. Assertive announcements are only for blocked
progress, such as a failed audio load. Inside Play Mode there are no
live-region announcements.

### 2.3 Touch, text, contrast, and motion

Touch targets are at least 48dp in both dimensions. Primary actions such as
Start Playing, Stop All Sound, and Exit Play Mode are at least 56dp high.
Home instrument rows are at least 72dp high, drawer rows at least 56dp, and
adjacent targets are separated by at least 8dp. Play Mode touch keys are
large, spaced to avoid accidental presses, and labelled with note, stroke, or
chord names. Where a full visual keyboard would make keys narrower than
48dp, the playable strip scrolls horizontally with snap points or shows a
reduced range with octave controls; a key's touch area is never narrower
than 48dp in the accessible layout. Exit and Stop buttons in Play Mode can
never be hidden, even when the user hides the touch fallback keys in
Settings.

Layout survives 200 percent font scaling without clipping essential text or
hiding the hamburger, status, instrument list, Start Playing, or Exit;
screens scroll when large text requires it. Body contrast meets WCAG AA
(4.5 to 1), large text and essential icons at least 3 to 1, high contrast at
least 7 to 1. Colour is never the only state indicator; pressed, selected,
latched, connected, warning, and error states pair with text, shape,
position, or semantics, and the focus outline is at least 3dp thick.
Animations are short, respect reduced motion, never flash, and never delay
Play Mode. Haptics confirm but never replace feedback, are rate-limited in
fast playing, and can be turned off. Low-vision support means large clear
type, strong contrast, generous spacing, and no essential information in
tiny text or images of text.

### 2.4 Keyboard navigation outside Play Mode

Outside Play Mode and Keyboard Check, arrows move focus or adjust controls,
Enter and Space activate, Tab moves focus where supported, and Back goes
back or closes the drawer. None of these is consumed for music or depended
on exclusively; swipe, double-tap, and touch reach everything. Screen-reader
quick-navigation keys are untouched. Keyboard Check (Section 11) is the one
exception, and Back and Done always work there.

## 3. Key event model

### 3.1 Physical position, never character

Keys are identified by physical position: the Android `KeyEvent.keyCode`
value for the key's position on a QWERTY keyboard, such as the physical A,
S, D, F, J, K, L, and semicolon keys. Mapping by typed character,
`unicodeChar`, text input, or the character a layout produces is forbidden.
A keyboard set to another language layout, a keyboard with different printed
legends, and a keyboard with Caps Lock or Shift active must all play by
finger position exactly as a US QWERTY keyboard does. The semicolon key is
the physical `;` key position to the right of L, whatever character it would
type. The same rule applies to comma, period, and slash in the lower-octave
row.

The scan code reported with the event describes the same physical position
at a lower level and is used only as a diagnostic in Keyboard Check and as a
fallback identity when a device reports an unknown key code for a key that
has a recognisable scan position. A scan code never overrides a known key
code, and a character never overrides either. If neither identity resolves
to a mapped position, the key is unmapped and Section 3.6 applies.

Only hardware keyboard events are musical input; the router verifies the
physical source first. The software keyboard never plays notes, v1 has no
text entry, and if the system shows one anyway, Exit and Stop remain
reachable by touch.

### 3.2 Down, up, and the held-key set

Every musical key has a key-down and a key-up meaning. Key-down starts the
note, stroke, chord selection, strum, or expression. Key-up ends or releases
it according to the instrument definition: Harmonium tones stop with a short
release, Piano notes fade, Tabla one-shot strokes need no key-up action
beyond state cleanup, and Guitar ringing is damped or left to ring according
to the Space expression state. Releasing one key never stops other held or
latched notes.

The router tracks every physical key currently down in a held-key set keyed
by physical identity, together with the exact musical event that key
started. Key-up releases the event the key actually started, even if the
instrument, root, octave, or layout changed while the key was held; release
never targets whatever the key would mean now. A key-up for a key that is
not tracked is ignored safely. A key-down for a key already tracked is a
duplicate and is ignored. Fast playing and multiple simultaneous keys —
Harmonium and Piano intervals and chords, two-hand Tabla, Guitar chord plus
strum — are normal input, never an error, and the handler never assumes one
key at a time.

If the keyboard disconnects, focus is lost, the app is backgrounded, or a
call arrives while keys are down, the router synthesises release for every
tracked key so no note sticks. Latched notes are the single exception
(Section 9.2). A watchdog compares tracked keys with active voices and
orders full silence on any mismatch; every watchdog intervention is a bug
to investigate, not normal operation.

### 3.3 Auto-repeat is ignored

If a key-down event reports `repeatCount > 0`, it is ignored completely: no
retriggered note, stroke, chord, strum, or action, and no state change. A
held key is one musical event. Holding a Harmonium key sustains one tone; it
does not machine-gun retrigger. Repeated Tabla strokes come from genuine
repeated presses, each a fresh key-down after a key-up, and each retriggers
cleanly as a new voice. This rule applies to every key in this document,
including Space, arrows, Enter, Backspace, and Alt info keys: holding
Backspace down is one panic, never a panic followed by an exit, and holding
an arrow key changes octave or root once, not continuously.

### 3.4 Modifiers

Alt is the information modifier. Alt plus I, S, O, T, L, R, or H asks a
question and speaks one short answer (Section 6.3). Left Alt and Right Alt
both work. No Alt combination ever triggers a note, stroke, chord, or strum,
and no note key ever triggers speech. Alt combinations other than the seven
info keys and the forbidden combinations in Section 5.4 do nothing in Play
Mode: no sound, no focus move, no speech.

Shift and Caps Lock change nothing: position, not character, is identity.
Ctrl and Meta combinations are forbidden for playing (Section 5.4) and pass
through untouched. AltGr (reported as Ctrl plus Alt) passes through and is
never mistaken for an Alt info key. Volume keys belong to the system and the
TalkBack suspend shortcut; the app never remaps or consumes them.

### 3.5 Routing by mode

One router is the only entry point for hardware keys; no screen or ViewModel
reads raw events. Each event is consumed as music, as a Play Mode control,
by Keyboard Check, or not consumed. Outside Play Mode and Keyboard Check
nothing is consumed for music; inside Play Mode only mapped and shared keys
are consumed and everything else passes through. The Play Mode flag is set
on entry and cleared on exit before navigation completes, so a held key
cannot fire into the next screen. Musical keys work regardless of focus.

### 3.6 Unmapped keys

Unmapped keys produce no sound, speech, or navigation, at most a haptic
tick. They never open settings, move focus, or build a hidden mode, and
numbers without Enter do nothing. Brushing keys while exploring by touch is
consequence-free.

## 4. Shared Play Mode controls

These controls work identically in every instrument, including future
instruments 5 to 9. They are part of the shared definition, not copied into
each instrument.

| Key | Action |
|---|---|
| Enter, then 1 | Switch to instrument 1, Harmonium |
| Enter, then 2 | Switch to instrument 2, Tabla |
| Enter, then 3 | Switch to instrument 3, Piano |
| Enter, then 4 | Switch to instrument 4, Guitar |
| Up arrow | Octave up |
| Down arrow | Octave down |
| Right arrow | Root note (Sa) up one semitone |
| Left arrow | Root note (Sa) down one semitone |
| Space (hold) | Expression, defined per instrument in Section 5 |
| Backspace once | Panic: stop all sound immediately |
| Backspace twice within 1 second | Exit Play Mode, with the exact Exit announcement |
| Alt+I, Alt+S, Alt+O, Alt+T, Alt+L, Alt+R, Alt+H | On-demand spoken information only (Section 6.3) |

### 4.1 Enter then number: instrument switching

Pressing Enter arms instrument switching for 3 seconds. The next number key
1 to 4 selects that instrument: the previous instrument's sound stops first,
including latched notes and expression state, the new instrument's samples
are already preloaded or load without blocking the key path, and the app
briefly speaks the new instrument's name, for example "Tabla". That brief
name is a user-caused transition announcement and is one of the few speech
events allowed in Play Mode. Selecting the instrument already playing stops
its sound, clears latch and expression, and speaks its name again, giving
the player a clean restart. Root, octave, volume, and latch-mode setting
carry across the switch; sounding notes never do.

Any other key cancels switching with no side effects and is consumed rather
than played, except Backspace, which still panics, and system keys, which
pass through. After 3 seconds the armed state expires silently. Enter then
5 to 9 (reserved) cancels silently in v1. Number row and numeric keypad both
work by position.

### 4.2 Arrows: octave and root Sa

Up and Down move the octave up and down. Left and Right move the root note
Sa down and up by one semitone. Changes apply immediately to the next note
played; notes already sounding keep the pitch they started with, and their
key-up still releases them correctly. All notes transpose together and the
sargam relationships never change: Sa is always on A, wherever Sa currently
sits.

Default Sa is middle C (C4), bounded between C3 and C5. A press beyond the
limit clamps, never wraps, and gives a double-tick earcon; a successful
change gives at most one tick. Arrows never speak — Alt+S and Alt+O answer
on demand. Root and octave show as large text in Play Mode and Setup and
persist in DataStore.

Tabla and Guitar share the stored root and octave: Tabla tuned strokes
follow root and ignore octave (Alt+O says so truthfully); Guitar chords
transpose with root and octave moves the voicing. Switching never resets
root or octave.

### 4.3 Space: one expression idea

Space is held, not toggled: expression lasts while it is down. Alone it
never sounds, speaks, or changes root, octave, or instrument. Its meaning is
one idea — more ring, bend, or sustain — defined per instrument in Section 5.
Panic, switch, interruption, and exit clear it, and a still-held Space does
not re-apply until released and pressed again.

### 4.4 Backspace: panic once, exit twice

First Backspace is panic: all sound including latched notes stops,
expression clears, and the held-key set empties so still-down keys do not
restart sound. Panic works even when silent and arms a 1-second exit window;
a second press inside it exits, after it a fresh panic. Holding counts once.
Stop equals one Backspace, Exit equals two, and system Back mirrors
Backspace exactly.

## 5. Instrument key maps

Maps are defined once as data. Playing, touch labels, Keyboard Check answers,
Key Guide content, and tests all read the same definition. Spellings are
fixed everywhere: Sa, Re, Ga, Ma, Pa, Dha, Ni, Ge, Ghe, Ke, Kat, Na, Ta, Tin,
Tun, Dha, Dhin, Te, Re, TiTa.

### 5.1 Harmonium (1) and Piano (3): shared melodic map

Home row, the shuddha swaras and white keys, left to right:

| Key | A | S | D | F | J | K | L | ; |
|---|---|---|---|---|---|---|---|---|
| Sargam | Sa | Re | Ga | Ma | Pa | Dha | Ni | Upper Sa |
| Note when Sa is C | C | D | E | F | G | A | B | C, upper octave |

F, with its tactile bump, is Ma under the left index finger. J, with its
tactile bump, is Pa under the right index finger. G and H, the gap between
the hands, are unmapped in the melodic map and do nothing. When the root
moves, every Western note name moves with Sa and the sargam row is unchanged;
for example with Sa at D, A plays D, S plays E, and J plays A.

Altered notes sit on the top letter row, physically above and between their
neighbouring home-row notes, like black keys:

| Key | W | E | T | U | I |
|---|---|---|---|---|---|
| Sargam | Komal Re | Komal Ga | Tivra Ma | Komal Dha | Komal Ni |
| Note when Sa is C | C sharp | D sharp | F sharp | G sharp | A sharp |

The lower octave sits on the bottom row, physically below the home row,
preserving the same left-hand, gap, right-hand geography:

| Key | Z | X | C | V | M | , | . | / |
|---|---|---|---|---|---|---|---|---|
| Sargam | Lower Sa | Lower Re | Lower Ga | Lower Ma | Lower Pa | Lower Dha | Lower Ni | Sa |
| Note when Sa is C | C, lower octave | D, lower | E, lower | F, lower | G, lower | A, lower | B, lower | C |

Z X C V mirror A S D F, N and B are the unmapped gap mirroring G and H, and
M, comma, period, slash mirror J K L ;. Slash plays Sa itself, the same
pitch as A; both release independently. The three rows give a continuous
lower Sa to upper Sa range without moving the hands. Q, R, Y, O, P, G, H, N,
and B are unmapped here.

Harmonium and Piano share the map, never samples, names, or numbering; a
map fix is tested on both. Harmonium sustains while held and stops with a
short release on key-up; Space held is bellows sustain, letting notes ring
briefly after release. Piano strikes on key-down and fades on key-up; Space
held is the sustain pedal. Re-pressing retriggers cleanly, and simultaneous
keys play together within hardware rollover (Section 9).

### 5.2 Tabla (2)

| Key | Stroke | Hand and character |
|---|---|---|
| F | Ge, also called Ghe | Left hand, bayan resonant bass |
| D | Ke, also called Kat | Left hand, bayan muted stroke |
| Space (hold) | Bayan bend | Expression: bends the bayan while held |
| J | Na, also called Ta | Right hand, dayan rim stroke |
| K | Tin | Right hand, dayan resonant stroke |
| L | Tun | Right hand, dayan open centre stroke |
| G | Dha | Combined stroke, Ge plus Na |
| H | Dhin | Combined stroke, Ge plus Tin |
| U | Te | Dayan figure stroke |
| I | Re | Dayan light figure stroke |
| O | TiTa | Dayan fast figure, single sampled figure |

Ge sits on the F bump, Na on the J bump, combined Dha and Dhin on centre G
and H as single-key events, and Te, Re, TiTa on the top row above the dayan
hand. Both hands play together within SoundPool polyphony, and rapid genuine
re-presses retrigger cleanly with older same-stroke voices faded quickly.

Space held is the bayan bend. Space alone plays no stroke. Holding Space
while pressing F plays the bent Ge/Ghe variant, and pressing Space while a
Ge is already ringing bends that ringing bayan voice without retriggering
it, by bent-variant sample or a controlled playback-rate change inside the
audio engine. Releasing Space returns the bayan to its normal character for
the next stroke and lets any bend settle back. The bend never affects dayan
strokes, never speaks, and clears on panic, switch, and exit like every
expression state. A, S, semicolon, and the remaining letter keys are
unmapped in right-handed Tabla.

Left-handed Tabla is a Settings and Setup toggle, stored in DataStore,
queryable with Alt+L, and shown correctly in Keyboard Check and the Key
Guide. It mirrors the physical map so the bayan hand moves to the right and
the dayan hand to the left, generated from the same stroke data with no
stroke lost or duplicated:

| Stroke | Right-handed key | Left-handed key |
|---|---|---|
| Ge / Ghe | F | J |
| Ke / Kat | D | K |
| Na / Ta | J | F |
| Tin | K | D |
| Tun | L | S |
| Dha | G | H |
| Dhin | H | G |
| Te | U | R |
| Re | I | E |
| TiTa | O | W |
| Bayan bend | Space (hold) | Space (hold) |

Changing the toggle takes effect on next entering Play Mode, never
mid-phrase, so hands are never remapped under the player. Touch pads reorder
to match, with the same stroke names.

### 5.3 Guitar (4)

Chord selection keys, relative to the current root key:

| Key | A | S | D | F | Q | W | E | R |
|---|---|---|---|---|---|---|---|---|
| Chord degree | vi | V | IV | I | vii° | bVII | iii | ii |
| Chord when root is C | A minor | G major | F major | C major | B diminished | B flat major | E minor | D minor |

Playing-style keys, under the right hand:

| Key | Action |
|---|---|
| J | Downstroke |
| K | Upstroke |
| L | Arpeggio |
| ; | Muted strum |

The tonic chord I sits on F, the left index bump, as the home chord. The
most-used chords vi, V, IV, and I run across the home row toward that anchor,
and vii°, bVII, iii, and ii sit on the top row above them. Pressing a chord
key arms that chord silently; it does not strum by itself. J, K, L, and
semicolon then play the armed chord as a downstroke, upstroke, arpeggio, or
muted strum. On entering Guitar, chord I is armed by default, so J plays
immediately. Chord changes are instant, take effect on the next strum, and
never leave the previous chord ringing unless Space let-ring is held. Chord
names are always reported relative to the current root truthfully, degree
plus actual chord name, in Keyboard Check, the Key Guide, and Alt answers.

Strums are scheduled by the audio engine from one command: downstroke low
to high, 12 milliseconds between strings; upstroke high to low, 12
milliseconds; arpeggio low to high, 90 milliseconds; muted strum a short
damped stroke. Genuine re-presses repeat a strum; auto-repeat never does.
Space held is let-ring across strums and chord changes; without it, a new
strum or chord damps previous ringing. Space alone never strums. Root and
octave arrows apply to the next strum; the armed degree never changes when
the root moves.

### 5.4 Forbidden keys

The app must not assign musical or essential actions to, and must safely
ignore for playing purposes, the following. They belong to the system and
the screen reader.

| Forbidden input | Rule |
|---|---|
| Alt+Tab | Never an info key, never consumed, never a note |
| Alt+Esc and Esc alone | Never exit, never consumed for playing |
| Home | Never intercepted; if the system takes the user away, sound stops safely |
| Power | Never intercepted |
| Caps Lock | Changes nothing; notes play by position regardless of its state |
| Meta key and Meta combinations | Pass through untouched; no note or action assigned |
| Ctrl key and Ctrl combinations | Pass through untouched; no note or action assigned |

Attempting to capture Home or Power is forbidden. If the system takes the
user away through Home, a call, an alarm, or a notification, the app stops
or safely pauses sound, clears held keys and expression, and returns
gracefully with no surprise sound and no repeated prompting. The Key Guide
and Keyboard Check both name these keys as system keys that TactileBand does
not use, so a player is never left guessing why they do nothing.

### 5.5 Touch fallback parity

Every key has a labelled touch equivalent with the same name, exposing the
equivalent physical key and latched state, for example "Sa, keyboard key A,
latched". Multi-touch supports at least five pads; sliding across melodic
pads triggers each once and lifting releases, matching key-down and key-up.
Touch fallback can be hidden in Settings, but Exit and Stop never can. With
the screen reader suspended, touch plays immediately; outside Play Mode it
follows normal screen-reader exploration, a difference onboarding and the
Key Guide explain.

## 6. Speech policy in and around Play Mode

### 6.1 The complete list of allowed speech

App TTS may speak only: the exact Start Playing prompt (Section 7.2); the
exact Exit announcement (Section 7.3); a brief instrument name when the user
switches instrument with Enter then a number; one short answer when the user
presses an Alt info key; and Keyboard Check feedback inside Keyboard Check
under Section 11. That list is complete. If a proposed announcement is not
on it, it does not speak.

### 6.2 Exact transition wording

On Start Playing, the app speaks exactly, once, in full, with no added words
before or after:

> "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack."

On exiting Play Mode, after stopping all sound, the app speaks exactly,
once, in full, with no added words:

> "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack."

These strings exist in code string resources, `CLAUDE.md`, onboarding, and
the Key Guide, and tests assert them character for character. Changing one
without the others is a defect. A short non-speech confirmation tone may mark
entry into Play Mode; speech beyond the exact prompt may not.

### 6.3 Alt info keys: on-demand only

Alt combinations are for asking, never for playing. Pressing one speaks one
short English answer and nothing else, starting within 300 milliseconds,
ducking instrument audio while it speaks. A new Alt request replaces any
pending or speaking answer; stale announcements never queue. Alt answers
never trigger a note and are never triggered by a note.

| Keys | Spoken answer | Example |
|---|---|---|
| Alt+I | Current instrument name and number | "Instrument 2, Tabla" |
| Alt+S | Current root note (Sa) and scale | "Root Sa is D" |
| Alt+O | Current octave | "Octave 4, Sa at D4" |
| Alt+T | Tempo-related state where the instrument has one, otherwise a truthful not-used answer | "Tempo is not used in Harmonium" |
| Alt+L | Current layout state, including left-handed Tabla and Latch Mode | "Right-handed layout. Latch Mode off" |
| Alt+R | Repeat the last on-demand announcement | Repeats the previous Alt answer word for word |
| Alt+H | Short help: essential keys for the current instrument | "Harmonium. A S D F, J K L semicolon play Sa to upper Sa. Space sustain. Backspace twice exits" |

Alt+T reports Tabla tempo and tala where defined, otherwise that tempo is
not used in the current instrument. Alt+L always includes Tabla handedness
where relevant plus latch state. Alt+R with nothing to repeat says so.
Alt+H is generated from the definition, under twenty seconds, and ends with
the exit method. Reassigning an Alt key needs founder approval and
same-change updates to `CLAUDE.md`, guide data, onboarding, and tests.

### 6.4 Zero auto-TTS and failure behaviour

Arrows, connection changes, warnings, latch changes, clamping, and errors
give at most an earcon or haptic tick and update status silently. Screen
reader speech from user exploration is allowed; the app adds none. System
TTS voice, rate, and pitch are respected, speech flushes on exit except the
exact announcement, and TTS failure never blocks playing — Setup shows a
calm text note and everything remains usable. The engine is released on
close.

## 7. Play Mode state machine

Play Mode is a distinct mode, not merely a screen, because it changes what
physical keys mean. Its states and transitions are fixed:

| State | Meaning | Entered by |
|---|---|---|
| Outside | Home, Settings, Setup, drawer, Keyboard Check, Key Guide, About & Credits; screen reader first-class | App start, exit, Back |
| Awaiting First Input | Play Mode screen shown, exact Start Playing prompt spoken, no note yet played | Start Playing on Setup |
| Playing | Notes, strokes, and chords play; zero auto-TTS | First mapped key, Enter, or touch on a playing pad |
| Switch Armed | Sub-state of Playing; Enter pressed, awaiting a number for 3 seconds | Enter while Playing |
| Panic Window | Sub-state of Playing; panic done, awaiting possible second Backspace for 1 second | First Backspace, Stop button, or system Back |
| Interrupted | Sound stopped, held keys cleared, waiting safely | Call, alarm, audio-focus loss, Home, backgrounding |
| Exiting | Sound stopped, exact Exit announcement speaking, returning to Setup | Second Backspace in window, Exit button |

The first mapped key or pad tap both enters Playing and plays; it is never
swallowed. Enter arms switching and enters Playing. Back before any playing
input returns to Setup with no Exit announcement or repeated prompting.
There is no time limit or reminder in Awaiting First Input. Switch Armed
(3 seconds) and Panic Window (1 second) are independent sub-states on a
monotonic clock. Playing a note inside the Panic Window does not cancel it;
panic, one note, then Backspace inside 1 second still exits.

Interrupted stops sound, clears held keys, latch, and expression, releases
the wake lock, and never resumes sound by itself; the player lands on Setup
(or Awaiting First Input if the app stayed foreground) and must act
deliberately before sound returns. Rotation and process death restore state
from DataStore and land Outside or on Setup, never Playing, never with
surprise sound. The wake lock is held only in Awaiting First Input and
Playing.

### 7.1 Entry flow

On Setup, with the screen reader on, the player reviews root, octave,
volume, keyboard status, handedness, and latch, may open Keyboard Check or
Key Guide, and presses Start Playing. Samples preload during Setup with
honest status. The app speaks the exact prompt once, shows Play Mode with
large instrument and root/octave text, status, touch pads, and exactly two
prominent buttons, Exit and Stop, and waits. Choices happen on Setup with
the screen reader on; music happens in Play Mode with it suspended.

### 7.2 Exit flow

Exit stops sound first, clears all Play Mode state, releases the wake lock,
speaks the exact announcement once, and lands on Setup with focus on its
heading. Stop never exits alone. No pop-up, dialog, toast, or announcement
interrupts Play Mode except Section 6 speech and genuine interruptions.

## 8. Screen-reader conflict handling: TalkBack and Jieshuo

### 8.1 The honest technical reality

Screen readers may intercept physical-keyboard input for quick navigation
before the app receives it, differently across TalkBack, Jieshuo, Android
versions, and keyboards. A key that plays Sa with the screen reader
suspended may jump to a heading with it active. TactileBand does not fight
for those keys. Outside Play Mode, screen-reader keyboard behaviour is
untouched; inside, the app consumes only keys it actually receives. Hence
the suspend prompt, and Keyboard Check to set expectations by experience.

### 8.2 TalkBack

The prompts name TalkBack's shortcut: hold both volume buttons for 3
seconds to suspend and resume. The app never simulates it, changes TalkBack
settings, or checks compliance. With TalkBack left on, pads remain
explorable by swipe and double-tap, Exit and Stop stay reachable, and keys
TalkBack passes through still play. Other suspend methods, or turning
TalkBack off in settings, are equally supported; the prompt is guidance, not
a gate.

### 8.3 Jieshuo

Jieshuo gets identical labels, roles, states, headings, focus order, and
live regions through standard semantics, with no special-case content. The
prompts name no Jieshuo shortcut because its suspend methods vary;
onboarding and the Key Guide say Jieshuo users suspend and resume by their
own method. The app never force-toggles or blocks Jieshuo, and touch, Exit,
and Stop remain available with it on. A full Jieshuo release pass is
separate from TalkBack; passing one never counts for the other.

### 8.4 Avoiding double speech

Outside Play Mode, announcements use live regions and app TTS stays silent
except Section 6 transitions and Keyboard Check. Inside, no live regions or
auto-TTS exist, so app and screen reader cannot compete. Alt answers replace
earlier speech, never queue. Transition prompts speak once and never repeat
on rotation, reconnection, or interruption return.

## 9. Ghosting, rollover, and Latch Mode

### 9.1 Hardware limits, stated honestly

Cheap keyboards scan keys in a matrix and can fail to report some
combinations of three or more simultaneous keys, or report a phantom key
that was not pressed. This is ghosting and limited rollover, and no app can
fix it in software: keys the hardware never reports cannot play, and the app
must never claim otherwise. Keyboards described as NKRO (N-key rollover)
report every key and are ideal. Many ordinary keyboards reliably report the
two-hand combinations in this specification because the maps spread fingers
across both hands and multiple rows, but some same-row, same-hand clusters
on some models will drop a note.

The design never requires a chord whose hardware limits the Key Guide has
not disclosed; primary playing needs one to four simultaneous keys, and
Keyboard Check's chord test shows each player what their keyboard reports.
Workarounds are practical: use the other hand's row, build the chord with
Latch Mode, or use USB-OTG, which generally reports more keys than low-cost
Bluetooth. A dropped key is never user error, never announced over music,
and never leaves a stuck note.

### 9.2 Latch Mode

Latch Mode is a setting chosen on Setup or in Settings, shown on the Play
Mode status line, and reported by Alt+L. It exists for chords beyond a
keyboard's rollover, for one-handed playing, and for players who cannot hold
several keys at once. With Latch Mode on, pressing a Harmonium or Piano note
key starts the note and it keeps sounding after the key is released;
pressing the same physical key again stops that note. Key-up is ignored for
latched notes. Each latched note keeps the pitch it started with even if
root or octave changes, and its toggle press still stops it. Latched state
is shown on the touch pad with a persistent outline and the word "latched"
in its label, never colour alone. Two short haptic pulses confirm latch on
and one longer pulse confirms latch off, if haptics are enabled.

Latch applies to sustained melodic notes and to Guitar ringing, where a
strummed chord keeps ringing until the same strum key is pressed again,
Space is released after let-ring, or panic. Tabla one-shot strokes are never
latched; each press is one stroke. Latched notes survive keyboard
disconnect, because the player may need to reconnect to stop them, and they
end on their toggle press, panic, instrument switch, interruption, or exit —
panic always ends everything, latched or not, instantly. Turning Latch Mode
off in Settings takes effect on next entering Play Mode and never strands a
sounding note: entering Play Mode always starts silent.

## 10. Latency guidance

Key press to sound must feel immediate. Samples are preloaded before Play
Mode, sample starts are trimmed of silence, levels are normalised across
instruments, and the key path is allocation-light with no disk, network,
logging spam, or recomposition storms. SoundPool is the v1 engine; Oboe may
replace it later behind the same interface only when measurement on real
devices proves SoundPool insufficient, reusing the same samples, maps, and
definitions.

Two different Bluetooth delays must never be confused. A Bluetooth keyboard
adds a small input delay that most players tolerate well. Bluetooth audio
output — Bluetooth headphones or speakers — typically adds 100 to 300
milliseconds between key press and heard sound, which makes fast playing
feel disconnected. The recommended setup is therefore a USB-OTG keyboard
with wired headphones, which gives the lowest and most consistent delay; a
Bluetooth keyboard with wired headphones is the next best. When audio output
is routed to Bluetooth, Setup shows the warning "Bluetooth audio, delay
possible, wired headphones recommended" as text with an icon, the Play Mode
status line reflects it silently, and Start Playing is never blocked by it.
The warning can be turned off in Settings without affecting any other status
text. If the audio route changes during play, sounding notes stop cleanly,
the status updates silently, and the player can play again immediately. No
latency warning ever speaks automatically in Play Mode.

Connection status uses two locked strings: "Keyboard Connected" and "Touch
Mode" (no keyboard detected, touch fully available, a normal state). Home
shows it below the top bar; Setup and Play Mode use the same wording.
Outside Play Mode, changes update immediately and may be announced politely;
inside, they update silently and held notes end cleanly unless latched.
Reconnection is automatic. With no keyboard, guidance is: check Bluetooth
pairing, try USB-OTG or another keyboard, or continue in Touch Mode.

## 11. Keyboard Check

Keyboard Check is a safe practice screen, reached from the drawer or from
Setup, where pressing any physical key shows and speaks which key was
detected and what it does in the current instrument, without entering Play
Mode and without needing to suspend the screen reader. It is the one place
where per-key feedback is expected, because the user explicitly opened it to
check keys. It never traps the user: system Back and a labelled Done button
always work, and forbidden and system keys pass through exactly as they do
in Play Mode.

Focus order: heading, locked connection status with guidance, current
instrument and layout, large last-key result area, Done button.
Pressing a mapped key plays its sound quietly at preview volume and reports,
for example, "F, Ma in Harmonium", "J, Na in Tabla", "F, chord I, C major in
Guitar", "Space, sustain in Piano", or "Backspace, panic, press twice to
exit Play Mode". Pressing an unmapped key reports its position and that it
does nothing in the current instrument. Pressing a forbidden key reports
that it is a system key TactileBand does not use, where the system lets the
app see it at all; Home and Power are never intercepted even here, and the
screen text says so. Alt info keys report what they would announce.
Auto-repeat is ignored here too, so holding a key reports it once, teaching
the real Play Mode behaviour.

Feedback uses one channel per press, never two: when a screen reader is
active, the result is exposed through a polite live region and readable
text; app TTS speaks the result only when no screen reader is detected or
the user has turned on the "Speak key names in Keyboard Check" toggle on
that screen. The result area also shows the detected key code name and scan
position in plain text for support purposes, after the plain-English result.

Keyboard Check includes three guided tests, each startable and stoppable by
touch and screen reader, each reporting pass or the exact keys missed:
Home Row Test, pressing A S D F J K L ; in order; Chord Test, holding A, F,
J, and ; together, then D, F, J, and K together, reporting which keys the
hardware actually reported so ghosting limits are known before playing; and
Controls Test, pressing Enter then the current instrument number, each arrow,
Space, Backspace once, and Alt+H. A test never requires suspending the
screen reader, never fails the user for a hardware limit, and ends with
practical guidance: which combinations work, whether Latch Mode or USB-OTG
would help, and how to return to Setup and start playing.

## 12. Key Guide content

The Key Guide is the complete screen-reader-friendly reference for every key
in this specification, reached from the drawer or from Setup, generated from
the same instrument definitions that drive playing so it can never drift
from reality. It is real structured text with headings, never an image of a
keyboard, and every section is reachable by heading navigation. Its section
order is fixed:

1. How playing works: home row, F and J bumps, hands, touch fallback, and
   the difference between touch with the screen reader on and touch in Play
   Mode.
2. Screen reader in Play Mode: the exact Start Playing and Exit prompts,
   TalkBack hold-both-volume-buttons guidance, Jieshuo by the user's own
   method, and the promise that the app never force-toggles a screen reader
   or blocks a user who keeps it on.
3. Shared controls: Enter then 1 to 4, arrows for octave and root Sa, Space
   expression, Backspace once for panic and twice within 1 second to exit,
   Stop and Exit buttons, and system Back behaviour.
4. Harmonium keys: home row, altered top row, lower-octave bottom row,
   Space bellows sustain, in the tables of Section 5.1.
5. Tabla keys: right-handed table, Space bayan bend, and the full
   left-handed mirror table of Section 5.2.
6. Piano keys: the shared melodic tables with Western note names and Space
   sustain pedal.
7. Guitar keys: chord degrees with chord names at the current root, J
   downstroke, K upstroke, L arpeggio, semicolon muted strum, and Space
   let-ring.
8. Alt info keys: I, S, O, T, L, R, and H with an example answer for each,
   and the rule that Alt never plays a note.
9. Keys TactileBand does not use: Alt+Tab, Alt+Esc, Esc, Home, Power, Caps
   Lock, Meta, and Ctrl combinations, and why.
10. Keyboard and sound setup: USB-OTG keyboard and wired headphones
    recommended, Bluetooth audio 100 to 300 millisecond delay warning,
    Keyboard Connected and Touch Mode meanings, ghosting and rollover in
    plain English, and Latch Mode as the workaround.
11. Getting unstuck: panic, exit, keyboard disconnect, stuck-note safety,
    and returning Home from everywhere.

Guide content that depends on state — current root chord names, left-handed
Tabla, latch state — reflects the player's actual settings. A map change
updates the guide, Keyboard Check, touch labels, onboarding mentions, tests,
and release notes in the same change; muscle memory is sacred and key-map
changes are announced loudly in release notes.

## 13. Extensibility: instruments 5 to 9

Instruments 5 to 9 are added as data plus samples plus guide content,
without rewriting the core engine, router, navigation, or speech policy.
Each instrument is one definition containing: its permanent number and name;
its key map by physical position; its touch layout and pad labels; its
sample set with recorded source and licence; its Space expression meaning;
its latch behaviour; its Alt+T and Alt+L answers; its Alt+H help text; its
Keyboard Check descriptions; and its Key Guide section. The shared controls
of Section 4, forbidden keys of Section 5.4, speech policy of Section 6,
state machine of Section 7, and screen-reader rules of Section 8 apply to a
new instrument unchanged. Enter then its number switches to it, its row is
appended to the Home numbered list after instrument 4, and About & Credits
remains last in the drawer.

Numbers are never reordered, renumbered, or reused: Harmonium is always 1,
Tabla 2, Piano 3, Guitar 4, and future instruments take 5 to 9 in the order
added, even if an instrument is later removed. A new instrument may share an
existing map family, as Piano shares Harmonium's, or define a new layout on
the same home-row geography, but it may not assign a forbidden key, may not
speak automatically while playing, may not require a screen-reader gesture,
and may not need core special-case branches. If adding an instrument seems
to need core changes, work stops and the extension is designed properly
first. Every new instrument ships with the full test set of Section 15
applied to its map, layout variants, and guide content.

## 14. Acceptance criteria

This specification is implemented correctly only when all of the following
hold on a real device, in aeroplane mode, with no account and no network:

- AC-01: Every screen outside Play Mode is fully usable with TalkBack and,
  separately, with Jieshuo, in the specified focus order, with meaningful
  English labels, headings, 48dp targets, 200 percent font scaling, and
  WCAG AA contrast. Drawer order is Home, Settings, Keyboard Check, Key
  Guide, About & Credits last, with the hamburger at the top-right of Home.
- AC-02: The app never force-toggles TalkBack or Jieshuo, never blocks a
  user who keeps either on, and speaks the Start Playing and Exit prompts
  exactly as written in Section 6.2, once each, with no added words.
- AC-03: Zero automatic TTS and zero live-region announcements occur while
  playing, across notes, arrows, connection changes, warnings, latch
  changes, and errors. Speech in Play Mode is limited to instrument-name
  transitions and Alt answers.
- AC-04: All maps in Section 5 play by physical position regardless of
  keyboard language layout, Shift, or Caps Lock; typed characters never
  determine notes. F and J bump anchors match the specified notes, strokes,
  and tonic chord.
- AC-05: `repeatCount > 0` never retriggers anything. Held keys sustain or
  ring as defined, key-up releases the event actually started, simultaneous
  keys play together within hardware rollover, and disconnect, backgrounding,
  and interruption never leave a stuck note.
- AC-06: Enter then 1 to 4 switches instruments with sound stopped first and
  the name spoken briefly; cancellation and 3-second expiry are silent and
  side-effect free; numbers alone do nothing; Enter then 5 to 9 does nothing
  in v1.
- AC-07: Arrows change octave and root immediately, clamp at C3 to C5 Sa
  limits with a limit tick, never wrap, and never speak. Space expression
  matches each instrument definition, is hold-to-activate, and never plays a
  sound alone.
- AC-08: One Backspace, Stop press, or system Back panics instantly,
  including latched notes; a second within 1 second exits with the exact
  announcement and focus on the Setup heading; a second after 1 second is a
  fresh panic. Holding Backspace never exits.
- AC-09: Alt+I, S, O, T, L, R, and H answer truthfully within 300
  milliseconds, replace rather than queue, and never play notes. Forbidden
  inputs in Section 5.4 never play, never exit, and pass through where the
  system owns them.
- AC-10: Left-handed Tabla mirrors every stroke with none lost or
  duplicated, persists across sessions, and is reflected in touch pads,
  Keyboard Check, Key Guide, and Alt+L.
- AC-11: Latch Mode builds chords one note at a time, toggles off on the
  same key, survives keyboard disconnect, shows latched state in text and
  semantics, and always yields to panic. Ghosting limits are disclosed in
  the Key Guide and measurable in Keyboard Check.
- AC-12: Bluetooth audio shows the 100 to 300 millisecond delay warning in
  Setup and silently in Play Mode without blocking play; USB-OTG plus wired
  headphones is the recommended setup in onboarding, Setup, and the Key
  Guide. Keyboard Connected and Touch Mode status is always truthful.
- AC-13: Keyboard Check identifies every mapped, unmapped, Alt, and
  reachable forbidden key by sound, text, and one speech channel; its Home
  Row, Chord, and Controls tests report exact results and practical
  guidance; Back and Done always work.
- AC-14: The Key Guide contains every section in Section 12, generated from
  the instrument definitions, reflecting current root, handedness, and latch
  state, and agrees key for key with actual playing behaviour.
- AC-15: Touch fallback covers every playable action with the same names and
  engine events as the keyboard, supports five simultaneous pads, and can be
  hidden without ever hiding Exit and Stop.
- AC-16: Instruments 5 to 9 can be added as definition, samples, credits,
  and tests only, with numbering, drawer order, shared controls, and speech
  policy unchanged.

## 15. Test hooks and required tests

Behaviour in this specification is tested at three layers, and test hooks
exist so timing, speech, and hardware behaviour can be verified without a
physical keyboard or a human listener in the loop. Hooks are test-only seams
behind the same interfaces production uses; they add no user-facing feature,
no network, and no data collection.

Unit tests, in pure Kotlin against the domain definitions and router logic,
cover: every map table in Section 5 including altered notes, lower octave,
Tabla mirror, and Guitar degrees at several roots; physical-position
identity under changed layout characters; `repeatCount > 0` ignoring for
notes, Space, arrows, Backspace, and Alt keys; held-key release after root,
octave, and instrument changes; Enter-then-number switching, cancellation,
3-second expiry, and reserved numbers 5 to 9; arrow clamping at both limits;
panic versus double-press exit at 999 and 1001 milliseconds; forbidden-key
ignoring; Alt answer text for every instrument and state; latch toggle,
disconnect survival, and panic clearing; and the exact Start Playing and
Exit strings asserted character for character, plus a policy test proving no
code path speaks automatically while playing.

The required test hooks are: a fake monotonic clock injected into the router
and state machine so the 1-second panic window, 3-second switch window, and
strum timings are tested deterministically; a fake speech controller that
records every utterance with its trigger, so tests assert exact wording,
count, and the absence of auto-TTS; a fake audio engine that records note,
stroke, chord, strum, bend, and silence commands in order, so tests assert
stop-before-switch, panic completeness, and release targeting without
hearing sound; a synthetic key-event source that feeds key-down and key-up
events with chosen key code, scan position, repeat count, modifiers, and
device source into the real router; a fake keyboard-presence and audio-route
source so Keyboard Connected, Touch Mode, disconnect-while-held, and
Bluetooth-audio warning states are testable; and stable semantics test tags
on the hamburger button, status line, numbered instrument rows, drawer items
in order, Start Playing, Exit, Stop, touch pads, and Keyboard Check result
area, so Compose UI tests assert order, labels, and focus without depending
on visual layout.

Compose UI tests cover screen and drawer order with About & Credits last,
hamburger top-right with status line below, numbered instruments, Setup to
Start Playing to Awaiting First Input to Playing to Exit flow, Exit and Stop
presence with touch fallback hidden, and Keyboard Check and Key Guide
reachability. Accessibility checks cover labels on all controls, focus
order, touch target sizes, large-font layout, and contrast in light and dark
themes.

Each release records a manual checklist: full TalkBack pass, separate full
Jieshuo pass, Bluetooth and USB-OTG keyboard playing, touch-only,
aeroplane-mode, low-cost phone, suspend and return, Bluetooth-audio warning,
call and alarm interruption, rotation and process-death recovery, fast
two-hand playing including ghosting-prone chords, and Latch Mode building.
Every bug fix adds a regression test or a written note naming the manual
check that replaces it. Failing tests are never weakened to make CI green.

TactileBand exists so blind musicians can play freely, independently, and
with dignity. The keyboard is the instrument, the screen reader is the
player's own, speech answers only when asked, and silence is always one
Backspace away.
