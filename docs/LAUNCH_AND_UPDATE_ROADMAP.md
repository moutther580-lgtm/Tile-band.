# TactileBand Launch, Update Schedule & Zero-Budget Marketing Roadmap

This guide defines how to ship TactileBand slowly, safely, and sustainably on Google Play with a $0 marketing budget — without dumping every feature into one risky update.

---

## 1. Staged Release Schedule (Never Ship Everything at Once)

### Release v1.0 — Core Foundation (Launch Build)
- Four instruments in locked order: Harmonium, Tabla, Piano, Guitar
- Clean native Home screen icons (no 1–4 number boxes; Enter + 1–4 switching intact)
- External QWERTY keyboard + full touch fallback parity
- Strict TalkBack / Jieshuo onboarding (3 steps), Keyboard Check, Key Guide, About & Credits
- Zero permissions, offline-first, exact Start/Exit TTS wording
- **Goal:** Rock-solid stability, zero stuck notes, glowing TalkBack/Jieshuo reviews

### Release v1.1 — Riyaz & Pro Audio Realism (2–4 weeks after v1.0)
- Harmonium Coupler (+12 octave reed layer)
- Tabla Round-Robin alternate takes
- Background Tanpura Drone (auto-tuned to Sa) + Tabla Loops (Keherwa, Dadra, Teentaal)
- Separate Volume Mixer (Main instrument, Tanpura, Tabla loop)
- Click-free 4 ms fade-in + configurable release tail + Shift velocity accent
- **Goal:** Give early testers a real reason to celebrate, review, and share the update

### Release v1.2 — Practice & Sharing (4–6 weeks after v1.1)
- Local-only Record & Playback (saved on device, optional Android Share sheet)
- Real CC-BY/original Tanpura recording replacing synthesized drone
- Additional Tabla loops (Jhaptaal, Rupak, Ektaal) and metronome pulse
- **Goal:** Viral organic growth — blind musicians recording short clips and sharing them in WhatsApp groups

### Release v1.3 — Pro Low-Latency Audio Upgrade (when measured on low-cost phones)
- Swap audio backend behind `AudioEngine` interface to Oboe / native AudioTrack
- True per-instrument Room Reverb (never session 0 global reverb)
- **Goal:** Flagship studio-grade feel while keeping old key maps and muscle memory 100% untouched

### Release v2.0+ — Instrument Expansion (Data-Driven)
- Add instruments 5–9 (for example Bansuri, Sitar, Cajon, Synth Pad) as pure data + samples + credits
- Keep Harmonium=1, Tabla=2, Piano=3, Guitar=4 permanently locked

---

## 2. Google Play Console Testing & Staged Rollout Rules

### Before Production Access (New Personal Developer Accounts)
- Personal Play accounts created on or after November 13, 2023 must run a **Closed Test with at least 12 testers opted in continuously for 14 consecutive days** before Production unlocks.
- Recruit **15–18 testers** (buffer in case someone uninstalls early so count never drops below 12).
- Keep testers engaged during the 14 days with 1–2 small bug-fix builds and gather written feedback for the Production Access questionnaire.

### Safe Staged Rollout Ladder (Every Update After Launch)
Never push a new version straight to 100% of users:
1. **Internal Testing (1–2 days):** Founder phone check (TalkBack, Jieshuo, Bluetooth/USB keyboard, aeroplane mode, Panic/Exit).
2. **Production 5% (24–48 hours):** Check Android Vitals (Crash rate, ANR rate) and early feedback.
3. **Production 20% (48 hours):** Verify audio stability across more Android devices and RAM sizes.
4. **Production 50% (2–3 days):** Catch rare device/Bluetooth issues.
5. **Production 100%:** Full release only when metrics stay clean.
- Note: Pressing **Halt** stops new updates only; it does not downgrade existing installs. Always fix by bumping `versionCode` and releasing a hotfix.

---

## 3. Zero-Budget Marketing Strategy (Blind & Music Communities)

1. **WhatsApp & Telegram Forwardable Groups (Highest impact in Pakistan / India):**
   Ask moderators of blind tech & music groups to share one short, plain-text, copy-pasteable message with a direct link and no spammy emojis.
2. **Blind Android Users Podcast & Community:**
   Submit TactileBand for an app spotlight / community feedback review — their audience uses TalkBack and Jieshuo daily.
3. **Reddit (`r/Blind` and `r/Accessibility`):**
   Post transparently as an indie founder asking for honest TalkBack / keyboard feedback — never hard-sell. Clearly state: free, zero ads, offline, zero permissions, physical QWERTY home row.
4. **Blind Bargains:**
   Send a concise, screen-reader-friendly pitch email focusing on the free accessible music gap TactileBand fills.
5. **AppleVis (Non-Apple forum only):**
   Mention clearly it is an Android app for cross-platform users testing or owning Android devices.
6. **YouTube Short Audio Demos (Voice + Real Playing):**
   Record 30–60 second phone demos showing someone playing Harmonium/Tabla on a Bluetooth keyboard with TalkBack suspend-and-return. Real sound sells better than any graphic.
7. **Play Store ASO (App Store Optimization):**
   Include honest searchable keywords in your English listing: *accessible music app*, *TalkBack friendly*, *blind musicians*, *harmonium*, *tabla*, *piano*, *guitar*, *offline*, *physical keyboard*.

### Ready-to-Forward Community Message Template

> TactileBand is a free, offline Android music instrument app built for blind and low-vision musicians. It works with TalkBack and Jieshuo, supports external Bluetooth or USB QWERTY keyboards (using the ASDF and JKL; home row), and includes full touch controls. Play Harmonium, Tabla, Piano, and Guitar with no ads, no accounts, and no internet required. We are looking for honest feedback and testers to help make it better.

---

## 4. Pre-Launch Checklist (When Ready for Play Store)

- [ ] One-time $25 Google Play Developer Console account registered
- [ ] Release upload keystore created and backed up safely (stored ONLY in GitHub Secrets)
- [ ] Signed AAB built by GitHub Actions with `testDebugUnitTest` green
- [ ] `docs/PRIVACY_POLICY.md` published free via GitHub Pages URL
- [ ] Play Console Data Safety form filled ("No data collected")
- [ ] Content Rating set (Everyone) + Feature graphic + accessible alt text on screenshots
- [ ] 15+ testers recruited for 14 consecutive days of Closed Testing
- [ ] First real device checklist completed (TalkBack, Jieshuo, Bluetooth/USB keyboard, aeroplane mode)
