# TactileBand — UI/UX and Accessibility Specification

**Document:** `03_UI_UX_SPEC.md`
**Status:** Locked UI specification for design and implementation
**UI language:** English
**Primary input methods:** Touch, external physical keyboard, TalkBack, and Jieshuo
**Scope:** This document specifies screens, layout, focus order, content descriptions, actions, states, and acceptance criteria. It contains no implementation code.

---

## 1. Product experience summary

TactileBand lets a user choose and play four instruments:

1. Harmonium
2. Tabla
3. Piano
4. Guitar

The experience must work equally well for:

- A blind user using TalkBack or Jieshuo.
- A low-vision user using large text and high contrast.
- A sighted touch user.
- A user playing with an external physical keyboard.
- A user who has no external keyboard and plays entirely by touch.

The app must never require sight to complete a task. Every visual state that matters must also be available through a content description, a status line that can be focused, a distinct haptic pattern, or an explicit user-requested announcement.

### 1.1 Locked navigation model

The locked top-level structure is:

- Splash
- Onboarding, first run only unless reopened from Settings
- Home
- Navigation drawer
- Settings
- Instrument Setup, one variant per instrument
- Play Mode, one variant per instrument
- Keyboard Check
- Key Guide (ASDF - JKL;)
- About & Credits

The drawer contains exactly these items, in exactly this order:

1. Home
2. Settings
3. Keyboard Check
4. Key Guide (ASDF - JKL;)
5. About & Credits

No additional drawer item may be added. About & Credits is always last.

Home always presents the instruments in exactly this numbered order:

1. Harmonium
2. Tabla
3. Piano
4. Guitar

### 1.2 Non-negotiable rules

1. **English UI.** All visible labels, content descriptions, errors, and announcements in this specification are English.
2. **Zero auto-TTS in Play Mode.** The app must not speak note names, pad names, status changes, warnings, or instructions automatically while the user is playing. User-initiated screen-reader focus and the explicit Alt+T status request are the only speech routes in Play Mode.
3. **No focus stealing during play.** Keyboard connection changes, Bluetooth warnings, sample events, and note events must not move accessibility focus while Play Mode is active.
4. **Touch always works.** A disconnected external keyboard never blocks instrument selection, setup, or playing.
5. **Keyboard playing is first-class.** The home-row layout ASDF - JKL; is the primary playing layout and must be taught consistently in Onboarding, Keyboard Check, Key Guide (ASDF - JKL;), Setup, and Play Mode.
6. **Setup is remembered.** Each instrument remembers its own setup separately. Returning to an instrument restores its last setup without asking the user to save.
7. **Stop is always reachable.** Stop All Sound is always present in Play Mode, always in the same place, and always available through Alt+S.
8. **Exit is always reachable.** Exit Play Mode is always present in Play Mode, always in the same place, and always available through Alt+E.
9. **No colour-only meaning.** Selected, latched, connected, warning, error, and active-note states must use text, shape, icon, outline, position, or haptics in addition to colour.
10. **No dead controls.** A control that cannot currently act is either absent, replaced by an explanatory status, or disabled with a reason available in its content description.

---

## 2. Global accessibility and visual standards

### 2.1 TalkBack and Jieshuo behaviour

The following rules apply to both TalkBack and Jieshuo. Where the two screen readers differ, the app must still expose the same labels, roles, states, headings, and actions through standard accessibility semantics.

#### Focus order

- Sequential swipe focus follows the reading order defined for each screen.
- Reading order is top to bottom, then left to right, except where this specification gives an explicit order for safety or task completion.
- Headings are reachable by heading navigation.
- Decorative images are not focusable and have no content description.
- A screen title is exposed as a heading. It may receive initial accessibility focus when the screen opens, unless the screen specification says otherwise.
- Dialogs trap accessibility focus inside the dialog until dismissed.
- Closing a dialog or drawer returns focus to the control that opened it.
- Changing screens moves focus to the new screen heading or to the first meaningful control specified for that screen. Focus must never be lost to an unlabelled container.
- Live regions are used sparingly outside Play Mode and never for note events in Play Mode.

#### Content descriptions

Content descriptions must follow this pattern:

> Label, state if any, consequence or hint if not obvious.

Examples:

- "Menu, opens navigation drawer"
- "Keyboard Connected"
- "Touch Mode, external keyboard not connected, touch playing is available"
- "1, Harmonium, opens Harmonium setup"
- "Latch Mode, on, notes continue after key release"
- "Stop All Sound, stops every playing and latched note"
- "Exit Play Mode, returns to Harmonium setup"

Rules:

- Do not include the widget role in the label when the screen reader will announce the role itself. For example, use "Menu" with a button role, not "Menu button" as the label.
- Do not use vague labels such as "More", "Item", "Icon", "Tap here", or "OK" when a specific label is possible.
- Numbered Home instruments include their number in both the visible text and the content description.
- Toggle state is exposed programmatically as on or off, not only written in text.
- Slider value, minimum, maximum, and unit are exposed programmatically.
- Selected segmented options expose a selected state.
- Disabled controls expose a disabled state and, where the reason is not already visible nearby, include the reason in the content description.
- Key and pad content descriptions name the note or bol, the physical keyboard key, and the latch state when latched. Example: "Sa, keyboard key A, latched".
- Error text is associated with the control or region it describes.

#### Announcements outside Play Mode

- Short, polite announcements are allowed for completed user actions outside Play Mode, such as "Settings saved", "Keyboard connected", or "Instrument setup reset".
- Announcements must not repeat information the screen reader is already speaking because focus moved.
- Error announcements are assertive only when the user cannot continue, such as a failed audio load after pressing Start Playing.
- Onboarding page changes announce the page title and position, for example "Page 2 of 3, Play by Touch or Keyboard".

#### Announcements inside Play Mode

- **Zero auto-TTS.** No automatic speech of any kind is generated by the app in Play Mode.
- Pressing a note or pad does not speak its name.
- Keyboard connection or disconnection does not speak automatically.
- Bluetooth or latency warnings do not speak automatically.
- Latch changes do not speak automatically.
- The bottom status line can be focused by swiping to it, and Alt+T explicitly requests that the current status be announced. This is user-initiated speech, not auto-TTS.
- If the user swipes focus onto a key or pad, the screen reader may speak that element's content description. That is standard user-initiated exploration and is allowed.
- Double-tapping a focused key or pad plays it without any additional spoken confirmation.

### 2.2 Touch targets and spacing

- Minimum touch target: **48dp × 48dp** for every interactive element.
- Primary actions such as Start Playing, Get Started, Next, Stop All Sound, and Exit Play Mode: minimum **56dp** height.
- Home instrument rows: minimum **72dp** height.
- Drawer rows: minimum **56dp** height.
- Settings rows: minimum **56dp** height; slider rows minimum **72dp** height including label and value.
- Minimum spacing between adjacent targets: **8dp**.
- The hamburger menu target is at least 48dp × 48dp even if the icon itself is smaller.
- Piano and harmonium keys must remain individually reachable. Where a full visual keyboard would make keys narrower than 48dp, the playable strip scrolls horizontally with snap points, or shows a reduced range with octave controls. A key's touch area must never be narrower than 48dp in the accessible layout.
- Black piano/harmonium keys may visually overlay white keys, but their expanded touch areas must not overlap in a way that makes the wrong note likely. The topmost key in the overlap region wins, and this must be verified by touch testing.
- Tabla pads and guitar string/chord pads are large targets, minimum 72dp in their shorter dimension where screen space allows, and never below 48dp.
- No essential action may require a gesture more complex than tap, double-tap with screen reader, swipe to move focus, or a standard slider adjustment.

### 2.3 Text, contrast, and visual design

- The UI must remain fully usable at system font scale up to **200%** without clipped essential text, overlapping controls, or hidden primary actions. Screens scroll vertically when large text requires it.
- In-app Large Text adds further scaling on top of the system setting and must not break layout at the maximum combined size.
- Body text contrast: at least **4.5:1** against its background.
- Large text and essential icons: at least **3:1**, with 4.5:1 preferred.
- High Contrast mode: body text at least **7:1**, stronger borders, no translucent text, no text over photography or busy artwork.
- Focus indicator: a visible outline at least 3dp thick, offset from the element, plus a shape or underline change where practical. Focus must never be shown by colour change alone.
- Selected state: filled background plus a check mark, bold text, or border change. Never colour alone.
- Latched state: persistent outline, a "Latched" text or symbol indicator on the key/pad, and the word "latched" in the content description.
- Warning state: warning icon plus text. Never amber colour alone.
- Error state: error icon plus text. Never red colour alone.
- Connected state: text always says Keyboard Connected or Touch Mode. An icon may support the text but never replaces it.
- Motion: page transitions are short fades or slides. Reduce Motion replaces slides with fades or instant changes and disables decorative animation, including on Splash.
- The app supports light and dark appearance following the system, with High Contrast available as an explicit override in Settings.

### 2.4 Haptics

Haptics support, but never replace, text and speech access.

- Note or pad press: short, light confirmation tick, if Vibration Feedback is on.
- Latch on: two short pulses.
- Latch off: one longer pulse.
- Stop All Sound: one firm pulse.
- Exit Play Mode: one firm pulse.
- Error that blocks progress: three short pulses.
- Keyboard connected outside Play Mode: two short pulses. Inside Play Mode, no haptic is used for connection changes, to avoid confusing the player mid-phrase.
- Haptics must never be so strong or frequent that fast playing becomes uncomfortable. Repeated note haptics are rate-limited.

### 2.5 Physical keyboard model

#### Playing layout

The primary playing layout is the home row:

> A S D F — J K L ;

The left hand covers A S D F. The right hand covers J K L ;. The gap between F and J mirrors the natural hand separation and the keyboard's tactile markers.

- Key down starts the note or pad sound.
- Key up ends the note, unless Latch Mode is on.
- Holding a key must not machine-gun repeated notes. Key Repeat is off by default.
- Pressing several keys together plays them together where the instrument supports polyphony.
- Releasing one key must not stop other held or latched notes.
- Alt combinations never trigger notes.
- Function keys, arrow keys, and typing keys outside the mapped set do not trigger notes.

#### Alt shortcuts

Alt shortcuts work when a physical keyboard is connected. Alt+S and Alt+E remain available even if Alt Shortcuts are turned off in Settings, because they are safety controls.

| Shortcut | Action | Where it works |
|---|---|---|
| Alt+M | Open or close navigation drawer | Home, Settings, Setup, Keyboard Check, Key Guide, About & Credits |
| Alt+H | Go to Home | Outside Play Mode |
| Alt+1 | Open Harmonium setup | Home |
| Alt+2 | Open Tabla setup | Home |
| Alt+3 | Open Piano setup | Home |
| Alt+4 | Open Guitar setup | Home |
| Alt+O | Open Settings | Outside Play Mode |
| Alt+K | Open Keyboard Check | Outside Play Mode |
| Alt+G | Open Key Guide (ASDF - JKL;) | Outside Play Mode |
| Alt+N | Next | Onboarding |
| Alt+P | Previous | Onboarding |
| Alt+E | Exit Play Mode | Play Mode |
| Alt+S | Stop All Sound | Play Mode; also stops any preview sound elsewhere |
| Alt+L | Toggle Latch Mode | Setup and Play Mode |
| Alt+T | Announce current bottom status | Play Mode, explicit request only |
| Alt+Left / Alt+Right | Previous / next octave or range | Harmonium, Piano, and Guitar Play Mode where range controls exist |
| Esc | Close drawer or dialog; in Play Mode, same as Exit Play Mode only after Stop All Sound has been pressed once or when no sound is playing | Everywhere, as defined per screen |
| Back | Standard back behaviour per screen | Everywhere |

Rules:

- Alt shortcuts must be tested with TalkBack and Jieshuo running to confirm the screen reader does not swallow or reinterpret them.
- If a shortcut cannot work on the current screen, it does nothing. It must not play a note, move focus unexpectedly, or speak automatically in Play Mode.
- Shortcuts are listed in Key Guide (ASDF - JKL;) and summarised in Onboarding page 2.

### 2.6 Audio route and latency warnings

- Wired headphones are the recommended listening route for playing.
- When audio output is routed to Bluetooth, a latency warning is shown in Setup and reflected in the Play Mode bottom status, for example: "Bluetooth audio, delay possible, wired headphones recommended".
- The warning is advisory. It never blocks Start Playing.
- The warning appears as text with an icon. It is not colour-only and not speech-only.
- In Play Mode the warning updates the bottom status silently. It does not steal focus and does not speak.
- If the audio route changes during play, currently sounding notes are stopped cleanly rather than left hanging, the bottom status updates, and the user can play again immediately.
- The Wired Headphones Warning setting can turn this warning off. Turning it off must not affect any other status text.
- If no audio output is available, Setup shows an error state and Start Playing is disabled with the reason in its content description. Touch exploration of the setup remains available.

### 2.7 Keyboard connected and disconnected states

Two status strings are locked:

- **Keyboard Connected**
- **Touch Mode**

Rules:

- Home shows one of these strings in the status line directly below the top bar.
- Setup and Play Mode show the same status wording in their status areas.
- Touch Mode means no external keyboard is currently detected and touch playing is fully available. It is a normal state, not an error.
- Connection and disconnection update the status line immediately.
- Outside Play Mode, connection change may be announced politely and confirmed with haptics.
- Inside Play Mode, connection change updates the bottom status silently, with no speech, no focus move, and no haptic.
- If the keyboard disconnects while notes are held from that keyboard, those notes end cleanly unless latched. Latched notes continue until Stop All Sound or Exit Play Mode.
- Reconnection is automatic. The user is never asked to restart the app or re-pair inside TactileBand.

### 2.8 Error and empty-state principles

- Every error says what happened, what it means for the user, and what to do next, in plain English.
- Every error offers at least one working action: Retry, Go Back, Open Settings, Open Keyboard Check, or Continue in Touch Mode.
- Empty states explain why the area is empty and how to fill it. They are never blank screens.
- Errors never use codes alone. A technical detail may be included after the plain-English explanation for support purposes.
- Destructive actions, such as Reset All Settings, require confirmation naming exactly what will be reset.
- No error state traps the user. Back always works unless a modal confirmation is open, in which case Back cancels the confirmation.

---

## 3. Screen 1 — Splash

### 3.1 Purpose

Identify the app, play a short welcome chord, and route the user to Onboarding on first run or Home on later runs.

### 3.2 Layout, top to bottom

1. Centred TactileBand logo.
2. App name text: "TactileBand".
3. Short tagline text: "Play by touch or keyboard".
4. No buttons, no menu, no advertising, no loading spinner unless loading exceeds the splash duration.

### 3.3 Behaviour

- Duration: **1.5 to 2 seconds**, then automatic transition.
- A welcome chord plays once during the splash, starting shortly after the logo appears.
- The welcome chord is **muteable** in four ways:
  - System media volume or mute is respected.
  - The Mute Welcome Chord setting in Settings silences it permanently.
  - Tapping anywhere on the splash silences the chord immediately.
  - Pressing any physical keyboard key silences the chord immediately.
- Silencing the chord does not skip the remaining splash time unless the user taps a second time or presses a key a second time, which moves on immediately. This prevents an accidental first touch from skipping orientation.
- Reduce Motion: logo and name appear without animation.
- First run: transition to Onboarding page 1.
- Later runs: transition to Home.
- If instrument sounds are still loading after 2 seconds, the splash remains with a visible "Loading instruments" status and a progress indicator until Home is safe to use. The welcome chord does not repeat.

### 3.4 Focus order and content descriptions

1. Logo and app name as one heading element: content description "TactileBand".
2. Tagline: "Play by touch or keyboard".

- The splash does not trap focus. If the screen reader lands on the heading, it speaks the app name once. The app adds no spoken welcome message of its own.
- The whole splash surface has the content description "TactileBand splash, double-tap to silence welcome chord" only when a screen reader is running and the chord is playing. After the chord ends or is silenced, this hint is removed.

### 3.5 States

- **Normal:** Logo, name, tagline, welcome chord.
- **Muted:** Same layout, no chord. No visual difference is required, because mute is a user preference, not an error.
- **Loading beyond 2 seconds:** "Loading instruments" status appears below the tagline and is announced politely once.
- **Load failure:** Splash transitions to Home with an error banner, or shows a full-screen error with Retry and Continue in Touch Mode if no instrument can load. The user is never left on an endless splash.

### 3.6 Acceptance criteria

- Splash lasts between 1.5 and 2 seconds in the normal case.
- Welcome chord plays once, is silenced instantly by tap, key press, system mute, or the Mute Welcome Chord setting.
- First run opens Onboarding; later runs open Home.
- TalkBack and Jieshuo each announce "TactileBand" once and do not repeat it.
- Reduce Motion removes splash animation.
- A load failure never leaves the user stuck without an action.

---

## 4. Screen 2 — Onboarding

### 4.1 Purpose

Teach the three ideas a new user needs before playing: choose an instrument, play by touch or home-row keyboard, and control sound safely with latch, Stop All Sound, and Exit Play Mode. Onboarding is three pages exactly.

### 4.2 Locked controls

Across the flow, the only navigation controls are:

- Previous
- Next
- Skip
- Get Started

Distribution by page:

- **Page 1:** Skip, Next. Previous is not shown, because there is no earlier page.
- **Page 2:** Previous, Skip, Next.
- **Page 3:** Previous, Get Started. Skip is not shown, because Get Started is the completion action.

Control placement is consistent on every page:

- Skip at top-right, minimum 48dp target.
- Previous at bottom-left, minimum 56dp height.
- Next or Get Started at bottom-right, minimum 56dp height, visually primary.
- Page indicator "Page 1 of 3" as text, centred above the bottom controls. Dots may accompany the text but never replace it.

### 4.3 Page content

#### Page 1 — Welcome to TactileBand

- Heading: "Welcome to TactileBand"
- Body: "Play harmonium, tabla, piano, and guitar by touch or with a keyboard. No account is needed."
- Visual: four instrument symbols in a row, decorative, not focusable.
- Body also states: "Choose an instrument, adjust its setup, then press Start Playing."

#### Page 2 — Play by Touch or Keyboard

- Heading: "Play by Touch or Keyboard"
- Body: "Tap the keys or pads on screen, or connect a keyboard and use the home row: A S D F and J K L semicolon."
- Body also states: "Your left hand plays A S D F. Your right hand plays J K L semicolon."
- Visual: home-row key caps showing A S D F and J K L ;, decorative for screen readers because the body text already carries the information.
- Status example shown as text: "Keyboard Connected means a keyboard is ready. Touch Mode means touch playing is ready."

#### Page 3 — Stay in Control of Sound

- Heading: "Stay in Control of Sound"
- Body: "Latch Mode keeps notes sounding after you release a key. Stop All Sound silences everything at once. Exit Play Mode returns you to setup."
- Body also states: "For the least delay, use wired headphones. Bluetooth headphones can add delay."
- Body also states: "TactileBand does not speak over your playing. Press Alt+T in Play Mode if you want the status read aloud."

### 4.4 Focus order

On each page, sequential focus order is:

1. Skip, where present.
2. Page heading.
3. Body text, as one or more readable paragraphs in order.
4. Page indicator text: "Page 1 of 3" and equivalents.
5. Previous, where present.
6. Next or Get Started.

When a page changes through Next or Previous, focus moves to the new page heading and the page position is announced, for example "Page 2 of 3, Play by Touch or Keyboard". When the user swipes through controls manually, no extra announcement interrupts.

### 4.5 Content descriptions

- Skip: "Skip, go to Home"
- Previous: "Previous, page 1 of 3" — the destination page number is included and updates per page.
- Next: "Next, page 2 of 3" — the destination page number is included and updates per page.
- Get Started: "Get Started, go to Home"
- Page indicator: "Page 2 of 3"

### 4.6 Actions and behaviour

- Next moves forward one page.
- Previous moves back one page.
- Skip leaves Onboarding immediately and opens Home. Onboarding is marked complete and does not reappear automatically.
- Get Started leaves Onboarding and opens Home. Onboarding is marked complete.
- Swipe left and right may change pages for touch users, but buttons remain the primary and screen-reader route. Swipe must not conflict with screen-reader swipe focus; when a screen reader is running, page change happens through buttons only.
- Back on page 1 exits Onboarding to Home only if Onboarding was reopened from Settings; on true first run, Back on page 1 does nothing harmful and the user remains on page 1 with Skip available. Back on pages 2 and 3 behaves as Previous.
- Alt+N and Alt+P move forward and back when a physical keyboard is connected.
- Reopening Onboarding from Settings, through Show Onboarding Again, returns to the previous screen after Skip or Get Started, rather than forcing Home. The control labels do not change.

### 4.7 States

- **Normal:** As specified above.
- **Large text:** Body text scrolls; Skip, Previous, Next, and Get Started remain reachable without horizontal scrolling.
- **Keyboard connected during Onboarding:** No layout change. Alt+N and Alt+P become available. No announcement interrupts reading.
- **Error:** Onboarding has no loadable content and therefore no error state. If completion cannot be saved, the user still proceeds to Home and Onboarding may reappear next launch; this is not shown as an error.

### 4.8 Acceptance criteria

- Exactly three pages, with the locked headings and control labels.
- Previous, Next, Skip, and Get Started appear only where specified.
- Focus order matches section 4.4 in TalkBack and Jieshuo.
- Skip and Get Started both reach Home and suppress automatic Onboarding on later launches.
- Page position is available as text and announced on page change.
- All controls meet 48dp minimum, with bottom controls at least 56dp high.
- Layout survives 200% font scale plus in-app Large Text.

---

## 5. Screen 3 — Home

### 5.1 Purpose

Show connection status and let the user choose one of the four instruments. Home is the centre of the app; every other screen returns here directly or through the drawer.

### 5.2 Layout, top to bottom

1. **Top bar**
   - Left: "TactileBand" title text.
   - Right: hamburger menu button, **top-right corner**, minimum 48dp × 48dp.
2. **Status line**, directly below the top bar:
   - "Keyboard Connected" when an external keyboard is detected.
   - "Touch Mode" when no external keyboard is detected.
   - Supporting icon beside the text; text is always present.
3. **Heading:** "Select Instrument to Play"
4. **Instrument list**, numbered, full-width rows, minimum 72dp height each:
   - "1 Harmonium"
   - "2 Tabla"
   - "3 Piano"
   - "4 Guitar"
   - Each row shows its number, instrument name, and a forward chevron or equivalent affordance. A small instrument icon may appear but is decorative.
5. Optional footer hint, only when it fits without scrolling at default text size: "Tip: Press Alt+1 to Alt+4 with a keyboard." The hint is readable text, never the only way to learn the shortcut, because Key Guide (ASDF - JKL;) also lists it.

### 5.3 Focus order

1. "TactileBand" title heading.
2. Menu button, top-right.
3. Status line: "Keyboard Connected" or "Touch Mode, external keyboard not connected, touch playing is available".
4. Heading: "Select Instrument to Play".
5. "1, Harmonium, opens Harmonium setup"
6. "2, Tabla, opens Tabla setup"
7. "3, Piano, opens Piano setup"
8. "4, Guitar, opens Guitar setup"
9. Footer tip text, where present.

### 5.4 Content descriptions

- Title: "TactileBand", heading role.
- Menu: "Menu, opens navigation drawer"
- Status, connected: "Keyboard Connected"
- Status, disconnected: "Touch Mode, external keyboard not connected, touch playing is available"
- Heading: "Select Instrument to Play", heading role.
- Instrument rows: "1, Harmonium, opens Harmonium setup" and equivalents for 2 Tabla, 3 Piano, 4 Guitar.

### 5.5 Actions

- Menu opens the navigation drawer.
- Tapping an instrument row, or double-tapping it with a screen reader, opens that instrument's Setup screen.
- Alt+1, Alt+2, Alt+3, and Alt+4 open Harmonium, Tabla, Piano, and Guitar setup respectively.
- Alt+M opens the drawer.
- Back on Home does not leave the app unexpectedly; standard system behaviour applies, and returning to the app restores Home with the current status line.

### 5.6 States

- **Keyboard Connected:** Status line shows Keyboard Connected. All actions unchanged.
- **Touch Mode:** Status line shows Touch Mode. All actions unchanged. This is not an error and shows no warning colour.
- **Status change while on Home:** Status line updates in place. A polite announcement says "Keyboard connected" or "Touch Mode, keyboard disconnected". Focus does not move.
- **Instrument sounds loading:** Rows remain visible. A row whose sounds are still loading shows "Loading" as secondary text and its content description adds "loading". The row can still be opened; Setup handles the loading state. Rows are never silently unresponsive.
- **Instrument load failure:** The affected row shows "Sound unavailable, tap for options" as secondary text. Opening it leads to Setup with an error state offering Retry. Other instruments remain usable.
- **Empty state:** Home has no empty state; the four instruments are always listed.

### 5.7 Acceptance criteria

- Top bar shows TactileBand on the left and the hamburger menu at the top-right.
- Status line sits directly below the top bar and shows exactly Keyboard Connected or Touch Mode.
- Heading reads exactly "Select Instrument to Play".
- Instruments appear numbered 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar, in that order, with matching content descriptions.
- Focus order matches section 5.3 in TalkBack and Jieshuo.
- Alt+1 to Alt+4 open the correct setups; Alt+M opens the drawer.
- Disconnecting the keyboard changes only the status line and announcement; no dialog appears and focus does not move.

---

## 6. Screen 4 — Navigation drawer

### 6.1 Purpose

Provide the app's five top-level destinations from any non-playing screen.

### 6.2 Layout

- Slides in from the left over a dimmed scrim, or appears as a modal panel with Reduce Motion.
- Top of drawer: "TactileBand" title text and a Close button at the drawer's top-right, minimum 48dp.
- Below the title, exactly five rows, minimum 56dp height each, in exactly this order:
  1. Home
  2. Settings
  3. Keyboard Check
  4. Key Guide (ASDF - JKL;)
  5. About & Credits
- The current destination row is marked selected with filled background, bold text, and a selected state. About & Credits is always the last row.
- No profile section, no version footer, no extra links, and no advertising inside the drawer.

### 6.3 Focus order

When the drawer opens, focus moves into the drawer and is trapped there:

1. "TactileBand" drawer title heading.
2. Close button.
3. Home
4. Settings
5. Keyboard Check
6. Key Guide (ASDF - JKL;)
7. About & Credits

Initial focus lands on the current destination row, so the user hears where they are, for example "Home, selected". Sequential swiping then follows the order above from that point, wrapping within the drawer.

### 6.4 Content descriptions

- Close: "Close menu"
- Home: "Home" plus selected state where applicable.
- Settings: "Settings" plus selected state where applicable.
- Keyboard Check: "Keyboard Check, test your keyboard keys" plus selected state where applicable.
- Key Guide (ASDF - JKL;): "Key Guide, A S D F, J K L semicolon" plus selected state where applicable. The visible label remains exactly "Key Guide (ASDF - JKL;)".
- About & Credits: "About and Credits" plus selected state where applicable. The visible label remains exactly "About & Credits".

### 6.5 Actions

- Tapping a row closes the drawer and opens that destination. Choosing the current destination closes the drawer and stays on the current screen.
- Close button, scrim tap, Back, Esc, and Alt+M all close the drawer without changing screens.
- Closing the drawer returns accessibility focus to the hamburger menu button that opened it.
- The drawer is not available in Play Mode. Alt+M in Play Mode does nothing. The user exits Play Mode first, which prevents accidental navigation mid-performance.

### 6.6 States

- **Normal:** Five rows, current destination selected.
- **Opened from Setup:** No destination is marked selected, because Setup is not a drawer destination. Initial focus lands on Home.
- **Large text:** Rows grow in height; the drawer scrolls vertically if needed. Row order never changes.
- **Error or empty state:** None. The five destinations always exist.

### 6.7 Acceptance criteria

- Drawer contains exactly Home, Settings, Keyboard Check, Key Guide (ASDF - JKL;), About & Credits, in that order, with About & Credits last.
- Focus is trapped in the drawer and returns to the hamburger button on close.
- Current destination is identifiable by text, appearance, and selected state, not colour alone.
- Drawer cannot be opened from Play Mode.

---

## 7. Screen 5 — Settings

### 7.1 Purpose

Control audio, accessibility, keyboard behaviour, instrument behaviour, and reset options. Settings changes apply immediately and are saved automatically. There is no Save button.

### 7.2 Layout, top to bottom

1. Top bar: Back button at top-left, "Settings" title, hamburger menu at top-right.
2. Status line below the top bar: Keyboard Connected or Touch Mode, matching Home wording.
3. Grouped setting rows under group headings, in the exact group and item order defined in section 7.3.
4. Each row shows: label, current value or switch, and a short description where the label alone is not self-explanatory.

### 7.3 Locked groups and items

The groups and items below are exact. Items must not be renamed, reordered within a group, or moved between groups without revising this specification.

#### Group 1 — Audio

| Item | Control | Default | Description shown |
|---|---|---|---|
| Master Volume | Slider, 0 to 100 | 80 | "Overall playing volume" |
| Mute Welcome Chord | Switch | Off | "Silence the chord on the opening screen" |
| Low-Latency Mode | Switch | On | "Reduce delay between key press and sound" |
| Wired Headphones Warning | Switch | On | "Warn when Bluetooth audio may add delay" |

#### Group 2 — Accessibility

| Item | Control | Default | Description shown |
|---|---|---|---|
| Large Text | Switch | Off | "Make text larger throughout the app" |
| High Contrast | Switch | Off | "Stronger text and border contrast" |
| Reduce Motion | Switch | Follows system at first run | "Reduce screen animation" |
| Vibration Feedback | Switch | On | "Vibrate briefly for keys, latch, and stop" |
| Focus Highlight | Switch | On | "Show a strong outline on the focused item" |
| Keep Screen Awake in Play Mode | Switch | On | "Prevent the screen turning off while playing" |

#### Group 3 — Keyboard

| Item | Control | Default | Description shown |
|---|---|---|---|
| Alt Shortcuts | Switch | On | "Alt key shortcuts; Alt+S and Alt+E always work" |
| Key Repeat | Switch | Off | "Repeat notes while a key is held" |
| Announce Pressed Keys in Keyboard Check | Switch | On | "Speak each key during Keyboard Check only" |

#### Group 4 — Play and Instruments

| Item | Control | Default | Description shown |
|---|---|---|---|
| Left-Handed Tabla | Switch | Off | "Swap tabla sides for left-handed playing" |
| Latch Mode | Switch | Off | "Notes continue after key or touch release" |
| Touch Sensitivity | Segmented: Low, Medium, High | Medium | "How firmly touch keys and pads respond" |
| Reset Instrument Setups | Button | Not applicable | "Restore all four instrument setups to defaults" |

#### Group 5 — General

| Item | Control | Default | Description shown |
|---|---|---|---|
| Show Onboarding Again | Button | Not applicable | "Replay the three welcome pages" |
| Reset All Settings | Button, destructive styling with text label | Not applicable | "Restore every setting on this screen to defaults" |

Notes:

- Latch Mode here is the global default. Each instrument's Setup can override it for that instrument, and Alt+L toggles it in Setup and Play Mode. The Setup value is what Play Mode uses.
- Left-Handed Tabla here and in Tabla Setup are the same setting shown in two places. Changing it in either place updates both immediately.
- Reset Instrument Setups does not change Settings. Reset All Settings does not erase instrument setups unless the confirmation explicitly says so; the locked behaviour is that it resets only this screen's settings.

### 7.4 Focus order

1. Back button.
2. "Settings" title heading.
3. Menu button, top-right.
4. Status line.
5. Group heading "Audio", then Master Volume, Mute Welcome Chord, Low-Latency Mode, Wired Headphones Warning.
6. Group heading "Accessibility", then Large Text, High Contrast, Reduce Motion, Vibration Feedback, Focus Highlight, Keep Screen Awake in Play Mode.
7. Group heading "Keyboard", then Alt Shortcuts, Key Repeat, Announce Pressed Keys in Keyboard Check.
8. Group heading "Play and Instruments", then Left-Handed Tabla, Latch Mode, Touch Sensitivity, Reset Instrument Setups.
9. Group heading "General", then Show Onboarding Again, Reset All Settings.

Group headings are reachable by heading navigation. Each setting row is one focus stop; the label, description, and control are not separate stops.

### 7.5 Content descriptions

- Back: "Back"
- Menu: "Menu, opens navigation drawer"
- Status: as on Home.
- Switch row: label plus description, with switch role and on/off state. Example: "Mute Welcome Chord, silence the chord on the opening screen", switch, off.
- Master Volume: "Master Volume, overall playing volume", slider, value announced as a percentage, adjustable in steps of 5.
- Touch Sensitivity: "Touch Sensitivity, how firmly touch keys and pads respond", with Low, Medium, High as selectable options exposing selected state.
- Reset Instrument Setups: "Reset Instrument Setups, restore all four instrument setups to defaults"
- Show Onboarding Again: "Show Onboarding Again, replay the three welcome pages"
- Reset All Settings: "Reset All Settings, restore every setting on this screen to defaults"

### 7.6 Actions and behaviour

- Every change applies immediately and is saved automatically. A polite announcement confirms significant changes only where the screen reader does not already announce the new state, for example after a reset completes.
- Master Volume changes are previewed with a short soft tone at the new volume when the slider adjustment finishes, not continuously while dragging.
- Large Text and High Contrast apply to Settings itself immediately, without losing the user's focus position.
- Turning Alt Shortcuts off shows a brief inline note under the row: "Alt+S Stop All Sound and Alt+E Exit Play Mode still work." The note is readable text and part of the row's content description while visible.
- Reset Instrument Setups opens a confirmation dialog: title "Reset Instrument Setups?", body "Harmonium, Tabla, Piano, and Guitar setups will return to defaults. Settings will not change.", actions Cancel and Reset.
- Reset All Settings opens a confirmation dialog: title "Reset All Settings?", body "Every setting on this screen will return to its default. Instrument setups will not change.", actions Cancel and Reset All.
- Confirmation dialogs trap focus, start focus on the dialog title or body, then Cancel, then the destructive action. Back, Esc, and scrim tap cancel. Focus returns to the invoking button afterwards.
- Show Onboarding Again opens Onboarding page 1. Skip or Get Started returns to Settings.
- Back returns to the previous screen. Menu opens the drawer.

### 7.7 States

- **Normal:** All groups and items as specified.
- **Low-Latency Mode unavailable on device:** Switch is disabled, description adds "Not available on this device", and the content description includes that reason. The row remains in place so the layout is stable.
- **Bluetooth audio connected and warning enabled:** An inline warning appears under Wired Headphones Warning: "Bluetooth audio connected. Delay is possible; wired headphones are recommended." It is text with an icon, readable in focus order directly after that row.
- **Large text:** Settings scrolls vertically. Group order and item order never change. Switches and values remain aligned and reachable.
- **Save failure:** If a change cannot be saved, the row shows inline error text "Could not save. Try again." and the change is announced. The previous value remains in effect. The user is never shown a success state for a change that did not save.

### 7.8 Acceptance criteria

- Groups and items match section 7.3 exactly, in order, with the specified controls and defaults.
- Changes apply and save immediately with no Save button.
- Left-Handed Tabla stays in sync between Settings and Tabla Setup.
- Reset actions require confirmation naming what will and will not change.
- Focus order matches section 7.4; each row is one focus stop.
- Large Text and High Contrast take effect on Settings itself without focus loss.

---

## 8. Screen 6 — Instrument Setup

### 8.1 Purpose

Let the user adjust one instrument before playing, confirm input and audio status, and press Start Playing. Setup is remembered per instrument.

### 8.2 Common layout, top to bottom

Every instrument's Setup screen follows this structure:

1. Top bar: Back button at top-left, instrument name as title, for example "Harmonium Setup", hamburger menu at top-right.
2. Status line below the top bar: Keyboard Connected or Touch Mode.
3. Audio route line, only when relevant: Bluetooth latency warning, or "Wired headphones connected" confirmation. When neither applies, this line is absent rather than empty.
4. Heading: "[Instrument] Setup", if the top-bar title is not already exposed as the heading. The heading text appears once, not twice.
5. Instrument-specific controls, in the order defined in sections 8.4 to 8.7.
6. Common controls:
   - Instrument Volume slider, 0 to 100, remembered per instrument.
   - Latch Mode switch, remembered per instrument, initialised from the global Settings value on first use.
7. Saved indicator text: "Setup saved automatically" as quiet supporting text. It updates to "Saved" briefly after a change. It is not a button.
8. **Start Playing** primary button, full width, minimum 56dp height, fixed at the bottom of the screen above the system navigation area so it remains reachable without scrolling at default text size. At large text sizes it remains pinned or is the final element in scroll order; it must never be hidden behind other content.

### 8.3 Common behaviour

- Setup is remembered per instrument, separately for Harmonium, Tabla, Piano, and Guitar.
- Every change saves automatically and immediately. There is no Save button and no unsaved-changes prompt.
- Leaving Setup and returning restores the last values exactly.
- Start Playing opens Play Mode for that instrument with the current setup applied.
- Back returns to Home. Menu opens the drawer. Choosing a drawer destination leaves Setup; the setup remains saved.
- Alt+L toggles Latch Mode on this screen.
- Alt+M opens the drawer. Alt+H returns Home. Alt+S stops any preview sound.
- Preview sounds, where a control offers them, play only on explicit user action such as adjusting tuning. Controls never play sound merely by receiving accessibility focus.
- If the keyboard disconnects on this screen, the status line changes to Touch Mode with a polite announcement. Start Playing remains enabled.
- If Bluetooth audio is connected and the warning is enabled, the latency warning line appears. Start Playing remains enabled.

### 8.4 Harmonium Setup controls

In order:

1. **Base Note (Sa)** — segmented or stepper control covering a sensible Sa range, default Sa at C. Content description: "Base Note, Sa", with current value. Changing it plays a short Sa preview on explicit adjustment.
2. **Octave** — stepper: Lower, Middle, Higher, default Middle. Content description includes current value.
3. **Drone** — switch, default Off. Description: "Sa drone while playing".
4. **Bellows Sustain** — segmented: Short, Medium, Long, default Medium. Description: "How long notes ring after release".
5. **Reverb** — segmented: Off, Small Room, Hall, default Small Room.
6. Instrument Volume slider.
7. Latch Mode switch.

### 8.5 Tabla Setup controls

In order:

1. **Left-Handed Tabla** — switch, default Off, synchronised with Settings. Description: "Swap tabla sides for left-handed playing". When turned on, an inline note appears: "Dayan moves to the left hand keys A S D F. Bayan moves to J K L semicolon." The note is readable in focus order after the switch.
2. **Tuning (Dayan Pitch)** — stepper with named pitches, default matched to Sa at C. Changing it plays a short dayan preview on explicit adjustment.
3. **Pad Layout Preview** — non-interactive visual showing the eight pads with bol names and keyboard keys, reflecting left-handed state. For screen readers it is one focusable summary element, for example: "Pad layout, right-handed. Left hand: Ka, Ke, Ge, Ghe. Right hand: Na, Tin, Tun, Ti." The full mapping remains available in Key Guide (ASDF - JKL;).
4. **Reverb** — segmented: Off, Small Room, Hall, default Small Room.
5. Instrument Volume slider.
6. Latch Mode switch. Description adds: "Latch holds ringing bols such as Tun and Ge".

### 8.6 Piano Setup controls

In order:

1. **Octave** — stepper: Lower, Middle, Higher, default Middle, with the note range in the content description, for example "Octave, Middle, C4 to C5".
2. **Sustain** — segmented: Short, Medium, Long, default Medium. Description: "How long notes ring after release".
3. **Touch Response** — segmented: Soft, Normal, Firm, default Normal. Description: "How touch strength affects loudness".
4. **Reverb** — segmented: Off, Small Room, Hall, default Small Room.
5. Instrument Volume slider.
6. Latch Mode switch. Description adds: "Latch works like holding the sustain pedal".

### 8.7 Guitar Setup controls

In order:

1. **Play Style** — segmented: Strings, Chords, default Strings. Description: "Play single strings or ready-made chords".
2. **Tuning** — segmented or stepper: Standard, Drop D, Open G, default Standard. Changing it plays a short open-string preview on explicit adjustment.
3. **Capo** — stepper: None, 1, 2, 3, 4, 5, default None. Content description: "Capo position", with current value.
4. **Strum Direction** — segmented: Down, Up, Alternate, default Alternate. Applies to chord pads.
5. **Reverb** — segmented: Off, Small Room, Hall, default Small Room.
6. Instrument Volume slider.
7. Latch Mode switch. Description adds: "Latch lets chords ring after release".

### 8.8 Focus order

1. Back button.
2. "[Instrument] Setup" heading.
3. Menu button, top-right.
4. Status line.
5. Audio route or latency warning line, where present.
6. Instrument-specific controls in their defined order, including any inline note directly after the control it explains.
7. Instrument Volume slider.
8. Latch Mode switch.
9. "Setup saved automatically" supporting text.
10. Start Playing button.

Start Playing is last in swipe order and visually pinned at the bottom. A screen-reader user who wants to play immediately can use heading or control navigation, and the Onboarding and Key Guide explain that Start Playing is the final control on Setup.

### 8.9 Content descriptions

- Back: "Back to Home"
- Menu: "Menu, opens navigation drawer"
- Status: as on Home.
- Bluetooth warning: "Bluetooth audio connected, delay is possible, wired headphones recommended for least delay"
- Start Playing, ready: "Start Playing [Instrument]"
- Start Playing, loading: "Start Playing [Instrument], sounds loading, please wait", disabled state exposed.
- Start Playing, audio error: "Start Playing [Instrument], unavailable, sound failed to load, use Retry above", disabled state exposed.
- Instrument Volume: "[Instrument] Volume", slider, percentage value, steps of 5.
- Latch Mode: "Latch Mode, notes continue after release", switch state exposed, plus the instrument-specific addition where defined.

### 8.10 States

- **Normal:** Controls at remembered values, Start Playing enabled.
- **Sounds loading:** Start Playing disabled with loading content description. A visible "Loading [Instrument] sounds" status appears above Start Playing. Controls remain adjustable; changes save and apply when loading completes. When loading finishes, Start Playing enables and a polite announcement says "[Instrument] ready". Focus does not move.
- **Sound load failure:** Error panel above Start Playing: error icon, heading "Sound could not load", body "The [Instrument] sounds did not load. Check your volume and try again, or choose another instrument.", actions Retry and Back to Home. Start Playing disabled with reason. Retry reloads; success removes the panel and announces "[Instrument] ready".
- **No audio output:** Error panel: heading "No sound output", body "Connect headphones or a speaker, then try again.", actions Retry and Back to Home. Start Playing disabled with reason.
- **Keyboard disconnected:** Touch Mode status. No error panel. Start Playing enabled.
- **Bluetooth audio:** Latency warning line. Start Playing enabled.
- **First visit:** Defaults from sections 8.4 to 8.7 apply, with Latch Mode initialised from Settings.

### 8.11 Acceptance criteria

- Each instrument has its own Setup with the controls defined above, in order.
- Setup values persist per instrument across leaving, returning, and app restart.
- Start Playing is always present, at least 56dp high, last in focus order, and opens the correct Play Mode.
- Loading, load-failure, and no-output states disable Start Playing with a spoken reason and offer Retry or Back to Home.
- Touch Mode and Bluetooth warning never block Start Playing.
- Left-Handed Tabla in Tabla Setup and Settings always agree.

---

## 9. Screen 7 — Play Mode

### 9.1 Purpose

Play the selected instrument by touch or physical keyboard, with immediate sound, clear visual feedback, safe stop and exit controls, and zero auto-TTS.

### 9.2 Common layout, top to bottom

1. **Top bar**
   - Left: instrument name, for example "Harmonium".
   - Right: **Exit Play Mode** button, minimum 56dp height, always in the top-right.
2. **Playing area**, occupying most of the screen:
   - Visual keys or pads for the instrument, as defined in sections 9.5 to 9.8.
   - Each key or pad shows its note or bol name and its physical keyboard key label, for example "Sa · A".
   - Active keys and pads show a pressed state. Latched keys and pads show a persistent latched indicator.
3. **Range controls**, where the instrument has them, directly below the playing area: Octave Down, current range text, Octave Up. Each button minimum 48dp.
4. **Latch indicator row**: "Latch Mode: On" or "Latch Mode: Off" as text, with a Latch toggle button minimum 48dp high. The toggle and indicator are the same row; the button label is "Latch Mode" with on/off state.
5. **Stop All Sound** button, full width, minimum 56dp height, visually distinct by icon, border, and label, never by colour alone.
6. **Bottom status line**, at the very bottom, one or two lines of text, for example:
   - "Keyboard Connected · Latch Off · Wired headphones"
   - "Touch Mode · Latch On · Bluetooth audio, delay possible"

The bottom status line is the single source of truth for connection, latch, and audio route in Play Mode. It updates silently.

### 9.3 Focus order

Sequential swipe order is:

1. Instrument name heading.
2. Exit Play Mode button.
3. Keys or pads in playing order, left to right, top row before bottom row where two rows exist.
4. Octave Down, current range text, Octave Up, where present.
5. Latch Mode toggle.
6. Stop All Sound button.
7. Bottom status line.

Focus order must not change when notes play, latch state changes, the keyboard connects or disconnects, or the audio route changes. The element the user is focused on keeps focus through all of these events.

### 9.4 Common behaviour

- **Zero auto-TTS.** Nothing is spoken automatically. See section 2.1.
- Touch press starts sound immediately. Touch release ends sound unless latched.
- Physical key down starts sound immediately. Key up ends sound unless latched.
- Multi-touch and multi-key playing work together. A note started by touch can be stopped by Stop All Sound; a note started by keyboard ends on key up unless latched.
- Double-tapping a focused key or pad with a screen reader plays it. With Latch Mode off, a double-tap plays a natural full-length note for that instrument rather than an unnaturally short blip, because the user cannot hold a double-tap. With Latch Mode on, double-tap toggles the note's latched state.
- Sliding a finger across touch keys, where the instrument supports it, plays each key entered. Screen-reader exploration swipe must never trigger notes; only double-tap activation does.
- **Stop All Sound** immediately silences every playing and latched note, clears all latched indicators, and confirms with haptics. It does not exit Play Mode, change setup, or move focus. Alt+S does the same.
- **Exit Play Mode** stops all sound, then returns to that instrument's Setup screen with focus on the Setup heading. Alt+E does the same. No confirmation dialog is shown; exiting is safe because setup is already saved.
- Back in Play Mode behaves as Exit Play Mode. Esc behaves as Exit Play Mode when no sound is playing; if sound is playing, the first Esc acts as Stop All Sound and a second Esc exits. This two-step Esc prevents accidental exit mid-phrase from a stray key press, while Back and Alt+E remain single-step exits.
- Latch toggle button and Alt+L toggle Latch Mode. Turning Latch Mode off does not instantly cut latched notes; latched notes end on their next release, toggle, Stop All Sound, or Exit Play Mode. The bottom status updates silently and haptics confirm the change.
- Keep Screen Awake in Play Mode, when enabled in Settings, prevents screen timeout during play. It releases when Play Mode exits.
- Incoming interruptions, such as a phone call or another app taking audio focus, stop all sound cleanly. On return, Play Mode is still showing, bottom status reflects reality, and no note is left hanging.
- The drawer cannot be opened in Play Mode. Alt+M, Alt+H, Alt+1 to Alt+4, Alt+O, Alt+K, and Alt+G do nothing in Play Mode.

### 9.5 Harmonium Play Mode

- Playing area: a harmonium-style keyboard strip showing one octave plus the upper Sa, thirteen keys in the default range: Sa, re, Re, ga, Ga, Ma, ma, Pa, dha, Dha, ni, Ni, Sa (upper). Natural notes are full-height keys; sharp/flat notes are shorter raised keys, visually distinct by height and shading, each labelled with sargam name and keyboard key.
- Home-row mapping for the eight primary notes:
  - A = Sa, S = Re, D = Ga, F = Ma, J = Pa, K = Dha, L = Ni, ; = Sa (upper).
- The remaining chromatic notes are touch-playable and reachable by screen-reader focus. Their content descriptions name the note and state "touch only in home-row layout" where no home-row key is assigned.
- Range controls: Octave Down, current range text such as "Middle octave, Sa at C", Octave Up. Alt+Left and Alt+Right change octave.
- Drone, if enabled in Setup, starts on entering Play Mode and stops on Stop All Sound or Exit Play Mode. Stop All Sound also stops the drone; pressing any note after Stop All Sound restarts the drone if it is enabled in Setup. The bottom status includes "Drone On" while the drone sounds.
- Key content description example: "Sa, keyboard key A". Latched example: "Pa, keyboard key J, latched".

### 9.6 Tabla Play Mode

- Playing area: eight large pads in two groups of four, mirroring two hands.
  - Right-handed default: left group is bayan, right group is dayan.
  - Left-Handed Tabla on: groups swap sides, left group is dayan, right group is bayan.
- Right-handed home-row mapping:
  - Left hand, bayan: A = Ka, S = Ke, D = Ge, F = Ghe.
  - Right hand, dayan: J = Na, K = Tin, L = Tun, ; = Ti.
- Left-handed mapping follows the dominant hand:
  - Left hand, dayan: A = Na, S = Tin, D = Tun, F = Ti.
  - Right hand, bayan: J = Ka, K = Ke, L = Ge, ; = Ghe.
- Each pad shows bol name and keyboard key, for example "Tun · L" in right-handed mode.
- Pads are minimum 72dp in their shorter dimension where space allows, separated by at least 8dp, with a wider gap between the two hand groups.
- Ringing bols, such as Tun and Ge, can latch. Short bols end naturally even if the key is held. Latch state shows on the pad and in its content description.
- No range controls. The latch row, Stop All Sound, and bottom status follow the common layout.
- Bottom status includes handedness, for example "Keyboard Connected · Right-handed tabla · Latch Off".
- Pad content description example: "Tun, dayan, keyboard key L". Left-handed example: "Tun, dayan, keyboard key D, left-handed layout".

### 9.7 Piano Play Mode

- Playing area: piano keyboard strip showing one octave plus the top C, thirteen keys, white keys full height and black keys shorter and raised, each white key labelled with note name and keyboard key where mapped.
- Home-row mapping for the eight white-key notes:
  - A = C, S = D, D = E, F = F, J = G, K = A, L = B, ; = C (upper).
- Black keys are touch-playable and screen-reader reachable, labelled with both enharmonic names where helpful, for example "C sharp, D flat, touch only in home-row layout".
- Range controls: Octave Down, current range text such as "Middle octave, C4 to C5", Octave Up. Alt+Left and Alt+Right change octave.
- Sustain setting from Setup controls ring length. Latch Mode acts as a held sustain pedal: notes keep ringing after release until Stop All Sound, Exit Play Mode, or the note is toggled off.
- Key content description example: "E, keyboard key D". Latched example: "G, keyboard key J, latched".

### 9.8 Guitar Play Mode

- Playing area depends on Play Style from Setup.
- **Strings style:** six horizontal string rows, low E to high E top to bottom in standard orientation, each row a large target minimum 56dp high, labelled with string name and keyboard key:
  - A = Low E string, S = A string, D = D string, F = G string, J = B string, K = High E string.
  - L and ; play the open-string strum down and strum up respectively, labelled "Strum Down · L" and "Strum Up · ;".
  - Tapping or pressing a string plucks it at the current capo position. Tuning and capo from Setup apply and are named in the bottom status, for example "Standard tuning · Capo None".
- **Chords style:** eight chord pads in two rows of four, labelled with chord name and keyboard key:
  - A = C, S = G, D = Am, F = F, J = D, K = Em, L = A, ; = E, transposed by capo position where applicable, with the sounding chord name shown on the pad.
  - Pressing a chord pad strums the chord in the Strum Direction from Setup. Alternate direction reverses on each successive strum.
- Range controls: none. Capo and tuning changes require returning to Setup, which keeps Play Mode simple and predictable.
- Latch lets strings and chords ring after release.
- String content description example: "D string, keyboard key D". Chord pad example: "A minor chord, keyboard key D".

### 9.9 Content descriptions

- Instrument heading: "[Instrument]", heading role.
- Exit Play Mode: "Exit Play Mode, return to [Instrument] setup"
- Keys and pads: as defined per instrument, always including keyboard key where mapped and latched state where latched.
- Octave Down: "Octave Down"
- Octave Up: "Octave Up"
- Range text: read exactly as shown, for example "Middle octave, C4 to C5".
- Latch Mode toggle: "Latch Mode, notes continue after release", switch state exposed.
- Stop All Sound: "Stop All Sound, stops every playing and latched note"
- Bottom status: read exactly as shown, for example "Touch Mode, Latch On, Bluetooth audio, delay possible". Punctuation in the content description uses commas for natural speech even where the visual line uses separator dots.

### 9.10 States

- **Normal, keyboard connected:** Bottom status begins "Keyboard Connected".
- **Touch Mode:** Bottom status begins "Touch Mode". Touch playing fully available. No dialog, no warning styling.
- **Keyboard disconnects mid-play:** Held keyboard notes end unless latched. Bottom status updates silently. Focus unchanged. No speech.
- **Keyboard reconnects mid-play:** Bottom status updates silently. Home-row playing resumes immediately. Focus unchanged. No speech.
- **Bluetooth audio:** Bottom status includes "Bluetooth audio, delay possible" when the warning setting is on. Playing continues.
- **Audio route change mid-play:** Sound stops cleanly, latched indicators clear, bottom status updates silently, playing can resume immediately.
- **Latch on with latched notes:** Latched keys or pads show persistent indicators. Stop All Sound clears them.
- **Sound engine failure mid-play:** Playing area is replaced by an error panel: heading "Sound stopped", body "The [Instrument] sound stopped unexpectedly. Your setup is saved.", actions Retry and Exit Play Mode. Focus moves to the error heading, because playing is no longer possible; this is the only Play Mode state allowed to move focus. Retry restores the playing area with focus on the instrument heading.
- **Empty state:** Play Mode has no empty state. Keys or pads are always present once Setup has loaded sounds successfully.

### 9.11 Acceptance criteria

- Exit Play Mode is top-right, Stop All Sound is full width above the bottom status line, and the bottom status line is at the very bottom, on every instrument.
- Zero auto-TTS is verified with TalkBack and Jieshuo: playing notes, toggling latch, connecting and disconnecting the keyboard, and switching audio route produce no automatic speech.
- Alt+T announces the current bottom status on explicit request only.
- Alt+S stops all sound including latched notes and drone. Alt+E exits to Setup. Alt+L toggles latch.
- Touch, multi-touch, physical keys, and multi-key chords all play with no perceptible interface delay beyond audio latency.
- Key and pad targets meet section 2.2, including the 48dp minimum width rule for keyboard strips.
- Left-Handed Tabla swaps pad sides and hand mapping exactly as defined in section 9.6.
- Focus never moves during play except in the sound-engine failure state.
- Back exits Play Mode; Esc follows the two-step rule.

---

## 10. Screen 8 — Keyboard Check

### 10.1 Purpose

Let the user confirm that an external keyboard is connected and that each home-row key registers, before relying on it in Play Mode.

### 10.2 Layout, top to bottom

1. Top bar: Back button at top-left, "Keyboard Check" title, hamburger menu at top-right.
2. Status line below the top bar: Keyboard Connected or Touch Mode.
3. Instruction text: "Press A S D F and J K L semicolon on your keyboard. Each key lights up here when it works."
4. Key display: eight large key caps in home-row order, A S D F, gap, J K L ;, each at least 56dp square where space allows, wrapping to two rows of four on narrow screens or at large text sizes.
5. Last key readout text: "Last key pressed: None" initially, then "Last key pressed: D" and equivalents.
6. Tested summary text: "Tested 0 of 8 keys", updating as distinct home-row keys are pressed.
7. Buttons row: Clear, minimum 48dp high; Done, minimum 56dp high, primary.
8. Note text: "Alt+S stops sound. Alt+E exits Play Mode. Full shortcuts are in Key Guide (ASDF - JKL;)."

### 10.3 Focus order

1. Back button.
2. "Keyboard Check" heading.
3. Menu button, top-right.
4. Status line.
5. Instruction text.
6. Key caps A, S, D, F, J, K, L, ; in that order. Each is a readable status element, not a button, because pressing the on-screen cap is not the test.
7. Last key readout.
8. Tested summary.
9. Clear button.
10. Done button.
11. Note text.

### 10.4 Content descriptions

- Back: "Back"
- Menu: "Menu, opens navigation drawer"
- Status: as on Home.
- Key cap, untested: "Key A, not tested yet"
- Key cap, tested: "Key A, working"
- Key cap, currently held: "Key A, pressed now"
- Last key readout: "Last key pressed, D" or "Last key pressed, none yet"
- Tested summary: "Tested 5 of 8 keys"
- Clear: "Clear, reset tested keys"
- Done: "Done, return to previous screen"

### 10.5 Actions and behaviour

- Pressing a physical home-row key highlights its cap while held, marks it working, updates Last key pressed and Tested summary, and gives a light haptic tick if Vibration Feedback is on.
- If Announce Pressed Keys in Keyboard Check is on, each pressed key is announced, for example "D". This announcement exists only on this screen, because hearing the key is the purpose of the test. It never applies in Play Mode.
- Pressing a non-home-row key updates Last key pressed with that key's name, for example "Last key pressed: Space, not a playing key", and does not change the tested count.
- Alt combinations are recognised as shortcuts and reported as such, for example "Last key pressed: Alt+S, Stop All Sound shortcut", without triggering the shortcut's Play Mode action on this screen. Alt+M, Alt+H, Alt+O, Alt+K, and Alt+G still perform their navigation actions.
- Clear resets all caps to untested, Last key pressed to None, and Tested summary to 0 of 8.
- Done returns to the previous screen. Back does the same.
- No instrument sound plays on this screen. An optional soft click may confirm a key press if Master Volume is above zero; it must be quiet and must stop with Alt+S.

### 10.6 States

- **Keyboard Connected, nothing tested:** Instruction, untested caps, "Last key pressed: None", "Tested 0 of 8 keys".
- **Testing in progress:** Caps mark working as keys are pressed. Summary counts distinct keys.
- **All keys working:** Summary reads "Tested 8 of 8 keys". A success line appears: "All home-row keys are working. You are ready to play." It is announced politely once.
- **Keyboard disconnected, empty state:** Status line shows Touch Mode. Instruction is replaced by an empty-state panel: heading "No keyboard connected", body "Connect a Bluetooth or USB keyboard, then press a key. You can also play by touch without a keyboard.", action button "Continue in Touch Mode" returning to the previous screen. Key caps remain visible but dimmed with "not tested yet" descriptions, so the user can still learn the layout. If a keyboard connects while this panel shows, the panel is replaced by the normal instruction and a polite announcement says "Keyboard connected".
- **Keyboard disconnects mid-test:** Status changes to Touch Mode, tested results are kept, and a line appears: "Keyboard disconnected. Tested results are kept." Reconnection resumes testing without clearing results.

### 10.7 Acceptance criteria

- All eight home-row keys can be tested, with visual, haptic, and optional spoken confirmation.
- Tested count and last key are always available as text.
- Disconnected state is a clear empty state with a Continue in Touch Mode action, never a blank or error-only screen.
- Spoken key announcements occur only on this screen and only when the setting is on.
- Clear and Done work by touch, screen reader, and keyboard focus activation.

---

## 11. Screen 9 — Key Guide (ASDF - JKL;)

### 11.1 Purpose

Provide the complete, readable reference for home-row mappings per instrument and for Alt shortcuts.

### 11.2 Layout, top to bottom

1. Top bar: Back button at top-left, "Key Guide (ASDF - JKL;)" title, hamburger menu at top-right.
2. Status line below the top bar: Keyboard Connected or Touch Mode.
3. Intro text: "Your left hand plays A S D F. Your right hand plays J K L semicolon. The same keys work in every instrument."
4. Section heading "Harmonium", followed by eight mapping rows.
5. Section heading "Tabla", followed by eight mapping rows reflecting the current Left-Handed Tabla setting, with a handedness note.
6. Section heading "Piano", followed by eight mapping rows.
7. Section heading "Guitar", followed by string-style and chord-style mapping rows.
8. Section heading "Alt Shortcuts", followed by shortcut rows.
9. Section heading "Playing Tips", followed by short tip paragraphs:
   - "Use wired headphones for the least delay."
   - "Press Alt+S to stop all sound. Press Alt+E to exit Play Mode."
   - "Turn on Latch Mode to let notes ring after you release a key."
   - "Press Alt+T in Play Mode to hear the status. TactileBand never speaks over your playing."

Each mapping row shows keyboard key first, then result, for example "A — Sa" and "L — Tun, dayan". Rows are minimum 48dp high.

### 11.3 Mapping content

#### Harmonium

- A — Sa
- S — Re
- D — Ga
- F — Ma
- J — Pa
- K — Dha
- L — Ni
- ; — Sa (upper)

Note below the section: "Sharp and flat notes between these are played by touch."

#### Tabla, right-handed

- A — Ka, bayan
- S — Ke, bayan
- D — Ge, bayan
- F — Ghe, bayan
- J — Na, dayan
- K — Tin, dayan
- L — Tun, dayan
- ; — Ti, dayan

#### Tabla, left-handed

Shown instead when Left-Handed Tabla is on, preceded by the note "Left-handed tabla layout is on. Dayan is under your left hand."

- A — Na, dayan
- S — Tin, dayan
- D — Tun, dayan
- F — Ti, dayan
- J — Ka, bayan
- K — Ke, bayan
- L — Ge, bayan
- ; — Ghe, bayan

#### Piano

- A — C
- S — D
- D — E
- F — F
- J — G
- K — A
- L — B
- ; — C (upper)

Note below the section: "Black keys are played by touch."

#### Guitar, Strings style

- A — Low E string
- S — A string
- D — D string
- F — G string
- J — B string
- K — High E string
- L — Strum Down
- ; — Strum Up

#### Guitar, Chords style

- A — C chord
- S — G chord
- D — A minor chord
- F — F chord
- J — D chord
- K — E minor chord
- L — A chord
- ; — E chord

Note below the Guitar section: "Capo position changes the sounding pitch. The pad always shows the sounding chord name."

#### Alt Shortcuts

Rows list every shortcut from section 2.5 with its action and where it works, in the same order as that table.

### 11.4 Focus order

1. Back button.
2. "Key Guide (ASDF - JKL;)" heading, content description "Key Guide, A S D F, J K L semicolon".
3. Menu button, top-right.
4. Status line.
5. Intro text.
6. Each section heading in order, followed by its rows in order. Each mapping row is one focus stop.
7. Playing Tips paragraphs in order.

Section headings are reachable by heading navigation so a screen-reader user can jump straight to one instrument.

### 11.5 Content descriptions

- Mapping row: spoken naturally, for example "Key A, Sa" and "Key L, Tun, dayan". The semicolon key is spoken as "semicolon key", for example "Semicolon key, Sa upper".
- Shortcut row: for example "Alt plus S, Stop All Sound, in Play Mode".
- Handedness note: read exactly as shown.
- Back and Menu: as on other screens.

### 11.6 Actions and behaviour

- The guide is read-only. Rows do not play sounds and are not buttons.
- Back returns to the previous screen. Menu opens the drawer.
- If Left-Handed Tabla changes in Settings while the guide exists in the back stack, returning to the guide shows the updated Tabla section.
- The guide scrolls vertically. At large text sizes, rows grow and wrap; key and result never overlap.

### 11.7 States

- **Normal:** All sections as specified.
- **Touch Mode:** Guide remains fully readable. Intro adds: "You are in Touch Mode. These keys apply when a keyboard is connected." This is information, not an error.
- **Left-handed tabla on:** Tabla section shows the left-handed mapping and note.
- **Empty or error state:** None. The guide content is built in and always available offline.

### 11.8 Acceptance criteria

- Title and drawer label read exactly "Key Guide (ASDF - JKL;)".
- Every mapping matches Play Mode behaviour for the current handedness and play style.
- Heading navigation reaches each instrument section.
- Semicolon is spoken as "semicolon", never as punctuation silence.
- Guide is fully usable offline and in Touch Mode.

---

## 12. Screen 10 — About & Credits

### 12.1 Purpose

Explain what TactileBand is, state its accessibility commitment, credit contributors and sound sources, and provide version and licence information.

### 12.2 Layout, top to bottom

1. Top bar: Back button at top-left, "About & Credits" title, hamburger menu at top-right.
2. Logo and app name "TactileBand", with version text "Version [version number]".
3. Section heading "About TactileBand", body: "TactileBand lets you play harmonium, tabla, piano, and guitar by touch or with a keyboard home row, A S D F and J K L semicolon. It is designed to be fully usable with TalkBack and Jieshuo, with large text and high contrast."
4. Section heading "Accessibility", body: "Every screen works without sight. Play Mode never speaks over your playing. Press Alt+T to hear the status, Alt+S to stop all sound, and Alt+E to exit Play Mode. Wired headphones give the least delay."
5. Section heading "Credits", followed by credit rows. Each row names a role and the credited person or source, for example instrument sound recording, sound design, development, accessibility testing, and community feedback. Final names and sources must be filled in before release; placeholder text must not ship.
6. Section heading "Sounds and Licences", body naming the licence or permission basis for each instrument sound set, with an "Open-Source Licences" button opening a readable licence list screen or dialog.
7. Section heading "Privacy", body: "TactileBand needs no account. Your settings and instrument setups stay on this device." This text must be updated before release if any data collection is ever added; it must never claim privacy behaviour the app does not have.
8. Contact row: "Contact" label with the support contact method filled in before release. If no contact channel exists at release, this row is omitted rather than showing a placeholder.

### 12.3 Focus order

1. Back button.
2. "About and Credits" heading. Visible text remains "About & Credits".
3. Menu button, top-right.
4. Logo and app name element: "TactileBand", with version text as the next stop: "Version [version number]".
5. Section headings and bodies in layout order. Each body paragraph is one focus stop.
6. Credit rows in order, one stop each: "Instrument sounds, [credited source]" and equivalents.
7. Open-Source Licences button.
8. Privacy body.
9. Contact row, where present.

### 12.4 Content descriptions

- Back: "Back"
- Menu: "Menu, opens navigation drawer"
- Open-Source Licences: "Open-Source Licences, view licence texts"
- Credit rows: role first, then name, spoken naturally.
- Version: "Version [version number]"

### 12.5 Actions and behaviour

- Back returns to the previous screen. Menu opens the drawer.
- Open-Source Licences opens a scrollable, screen-reader-readable list. Back returns to About & Credits with focus restored to the button.
- No external links open without the destination being named in the control label, for example "Visit TactileBand website, opens browser". No such link is required by this specification.

### 12.6 States

- **Normal:** All sections as specified.
- **Licence list unavailable:** The button is replaced by text "Licence information is included with the app package." A dead button is never shown.
- **Empty state:** Credits must never be empty at release. During development, an empty credits section shows "Credits will be added before release" and this state must fail release acceptance.

### 12.7 Acceptance criteria

- About & Credits is reachable only as the last drawer item and shows the sections in order.
- Version number matches the installed build.
- No placeholder credit, contact, or privacy text ships.
- Licence texts are readable with TalkBack and Jieshuo.

---

## 13. Dialogs and transient surfaces

### 13.1 Confirmation dialogs

Used for Reset Instrument Setups and Reset All Settings.

- Layout: title, body naming exactly what changes and what does not, Cancel button, destructive action button.
- Focus order: title or body first, then Cancel, then destructive action.
- Focus is trapped. Back, Esc, and scrim tap cancel.
- On close, focus returns to the invoking control.
- Destructive button is identified by its text label, not colour alone.
- Minimum button height 48dp; 56dp preferred.

### 13.2 Error panels

Used in Setup and Play Mode sound failures.

- Layout: error icon, heading, plain-English body, primary recovery action, secondary exit action.
- The heading is reachable by heading navigation.
- Recovery action is at least 56dp high.
- Error text is never truncated at large text sizes; the panel scrolls with the screen.

### 13.3 Banners and inline warnings

- Bluetooth latency warning and keyboard status changes use inline text, not modal dialogs, everywhere except where this specification defines an error panel.
- Banners never cover Start Playing, Stop All Sound, or Exit Play Mode.
- Banners are dismissible only where dismissal is meaningful. The Bluetooth warning is controlled by the Wired Headphones Warning setting rather than a per-banner dismiss button, so its behaviour is predictable.

### 13.4 Toasts and snackbars

- Visual toasts may confirm actions such as "Settings saved" or "Setup reset", but the same information must be available through polite announcement or persistent text.
- Toasts never carry unique essential information, never contain the only copy of an error, and never appear in Play Mode.

---

## 14. Global state matrix

| Situation | Home | Setup | Play Mode | Keyboard Check |
|---|---|---|---|---|
| Keyboard connected | Status: Keyboard Connected | Status: Keyboard Connected | Bottom status: Keyboard Connected, silent update | Testing enabled |
| Keyboard disconnected | Status: Touch Mode | Status: Touch Mode, Start Playing enabled | Bottom status: Touch Mode, silent update, touch playing continues | Empty state with Continue in Touch Mode |
| Bluetooth audio, warning on | No warning on Home | Latency warning line, Start Playing enabled | Bottom status includes delay warning, silent | No warning |
| Bluetooth audio, warning off | No warning | No warning line | No delay text in bottom status | No warning |
| Sounds loading | Row shows Loading | Start Playing disabled with reason | Not reachable until loaded | Not applicable |
| Sound load failure | Row shows Sound unavailable | Error panel with Retry | Error panel if failure occurs mid-play | Not applicable |
| Latch on | Not shown | Latch switch on, remembered | Latch row and bottom status show On, latched indicators visible | Not applicable |
| Left-handed tabla on | Not shown | Tabla Setup note and preview update | Pads and mapping swapped, bottom status names it | Not applicable |

---

## 15. Acceptance test checklist

### 15.1 Locked UI

- [ ] Splash shows logo and TactileBand name, plays one welcome chord, lasts 1.5 to 2 seconds, and the chord is muteable by tap, key press, system mute, and setting.
- [ ] Onboarding has exactly three pages with Previous, Next, Skip, and Get Started distributed as specified.
- [ ] Home top bar shows TactileBand with hamburger menu at top-right.
- [ ] Home status line directly below the top bar shows Keyboard Connected or Touch Mode.
- [ ] Home heading reads "Select Instrument to Play".
- [ ] Home lists 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar in order.
- [ ] Drawer contains exactly Home, Settings, Keyboard Check, Key Guide (ASDF - JKL;), About & Credits, in order, About & Credits last.
- [ ] Settings groups and items match section 7.3 exactly.
- [ ] Each instrument Setup remembers its values and offers Start Playing.
- [ ] Play Mode shows visual keys or pads, Exit Play Mode, Stop All Sound, and bottom status on every instrument.

### 15.2 Screen reader testing

Test every screen with TalkBack and again with Jieshuo:

- [ ] Focus order matches this specification on every screen.
- [ ] Headings are reachable by heading navigation.
- [ ] Every control has a specific content description with correct role and state.
- [ ] Drawer and dialog focus is trapped and restored correctly.
- [ ] Onboarding announces page position on page change.
- [ ] Keyboard Check announces pressed keys only when the setting is on.
- [ ] Play Mode produces zero auto-TTS during playing, latch toggling, keyboard connection changes, and audio route changes.
- [ ] Alt+T announces bottom status on request.
- [ ] Semicolon is spoken as "semicolon" in Key Guide (ASDF - JKL;) and pad descriptions.

### 15.3 Touch and visual testing

- [ ] Every interactive target is at least 48dp × 48dp; primary actions at least 56dp high.
- [ ] Home rows are at least 72dp high; drawer and settings rows at least 56dp high.
- [ ] Layout works at 200% system font scale plus in-app Large Text with no clipped essential text.
- [ ] Contrast meets section 2.3 in light, dark, and High Contrast appearances.
- [ ] Focus indicator is visible and not colour-only.
- [ ] Selected, latched, warning, error, and connected states are identifiable without colour.
- [ ] Reduce Motion removes slide animation, including Splash and drawer.

### 15.4 Keyboard testing

- [ ] ASDF - JKL; mappings match sections 9.5 to 9.8 for every instrument and tabla handedness.
- [ ] Alt shortcuts match section 2.5, including Alt+S and Alt+E working when Alt Shortcuts are off.
- [ ] Held keys do not repeat notes when Key Repeat is off.
- [ ] Multi-key playing works; releasing one key does not stop others.
- [ ] Disconnecting mid-play ends held notes cleanly, keeps latched notes, updates bottom status silently, and does not move focus.
- [ ] Reconnection resumes playing without restart.
- [ ] Keyboard Check detects all eight home-row keys and reports non-playing keys correctly.

### 15.5 Audio and latency testing

- [ ] Wired headphones produce the lowest-delay path with no warning shown.
- [ ] Bluetooth audio shows the latency warning in Setup and Play Mode bottom status when the setting is on, and nowhere when it is off.
- [ ] Audio route change mid-play stops sound cleanly with no hanging notes.
- [ ] Stop All Sound silences held, latched, and drone sound immediately.
- [ ] Exit Play Mode stops all sound and returns to the correct Setup.
- [ ] Sound load failure and no-output states offer Retry and a working exit.

### 15.6 Persistence testing

- [ ] Each instrument's setup survives leaving Setup, switching instruments, and restarting the app.
- [ ] Settings survive restart and apply immediately.
- [ ] Left-Handed Tabla agrees between Settings, Tabla Setup, Tabla Play Mode, and Key Guide (ASDF - JKL;).
- [ ] Reset Instrument Setups and Reset All Settings reset only what their confirmations promise.
- [ ] Onboarding appears on first run only, and again only through Show Onboarding Again.

---

## 16. Out of scope for this specification

The following are not part of the locked UI and must not be added to the screens above without a specification revision:

- Accounts, sign-in, or cloud sync.
- Additional instruments beyond Harmonium, Tabla, Piano, and Guitar.
- Additional drawer destinations.
- Recording, sharing, lessons, songs library, or in-app purchases.
- Automatic spoken note names or spoken status in Play Mode, in any form.
- Advertising on Splash, Home, Setup, or Play Mode.

---

*End of specification.*
