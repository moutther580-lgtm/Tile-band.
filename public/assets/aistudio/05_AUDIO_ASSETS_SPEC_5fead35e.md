# TactileBand — Audio Assets Specification

> Production specification for every sound that ships inside TactileBand:
> what the founder already has, how it is organised, prepared, licensed,
> credited, loaded, and checked, and how future instruments are added
> without breaking the app. No app code. Engine behaviour is stated as
> requirements and limits only; implementation follows
> `docs/02_ARCHITECTURE.md` Section 12.

---

## 1. Purpose and locked decisions

Sound is not decoration in TactileBand; sound is the product. A blind
player cannot glance at a screen to confirm a note, so every sample must
start immediately, speak at a predictable loudness, end cleanly, and be
identifiable by ear alone. This specification ensures the founder's
existing sound pack is bundled exactly once, in a layout the app,
manifest, credits screen, and a human auditor can all agree on; that no
sample ships without a recorded source and a licence clearly allowing
redistribution in a free app; that derived sounds are disclosed as
derived; that latency, polyphony, loudness, and size stay inside
`docs/01_PRD.md` AUD-01 to AUD-09 and `docs/02_ARCHITECTURE.md`
Sections 7.4, 12, and 21; and that instruments 5–9 can be added as data
plus samples plus credits, with no engine rewrite.

Locked decisions from `CLAUDE.md`, PRD Section 1, and Architecture
Section 1, which no asset idea may contradict:

- **Free, blind-first Android.** No monetization, ads, accounts,
  paywall, subscriptions, in-app purchases, in-app donation prompts,
  backend, analytics, or `INTERNET` permission in v1. Licensing must
  never depend on a server check, login, or paid tier.
- **Four v1 instruments, exact order:** 1 Harmonium, 2 Tabla, 3 Piano,
  4 Guitar. Numbers and order are never reused or rearranged; future
  instruments take 5–9 in order added.
- **Audio v1 is Android `SoundPool`.** Oboe via NDK is the upgrade path
  only, behind the same audio-engine interface, only when SoundPool is
  proven insufficient by measurement on real devices. Assets must work
  under SoundPool first and remain usable unchanged under Oboe.
- **Offline bundled samples only.** Nothing is downloaded, streamed, or
  unlocked. The app plays completely in aeroplane mode from first launch.
- **$0 workflow.** No paid sample library, audio software, conversion
  service, or hosting. Preparation uses free tools (ffmpeg, Python);
  builds run on GitHub Actions. The founder is mobile-only.
- **English UI**, readable by TalkBack and Jieshuo. About & Credits is
  last in the drawer and carries sample credits and licences (PRD FR-50,
  FR-51), with no donation, purchase, or advertising links.

Architecture candidates for 5–9 (Bansuri, Violin, Dholak, Tanpura drone,
Harmonica) are candidates only, not promises; Section 13 defines how any
would be added if the founder approves it.

---

## 2. Evidence base: the pack the founder already has

### 2.1 Verification method

Grounded in a read-only inspection of `tactileband-all-sounds.zip`
(13 MB stored; 200 entries including folders): the listing, root
`README.txt` and `manifest.json`, and each folder's `CREDITS.txt` and
`manifest-fragment.json` where present, read via `unzip -p`. Nothing was
modified or listened to for this document. Durations, licences, and
provenance below are exactly as recorded there; anything beyond them is
labelled an estimate or a requirement to verify.

### 2.2 Verified inventory

**184 audio files** (130 OGG Vorbis, 54 WAV), plus 6 text and 5 JSON
files; uncompressed entries total about 16.4 MiB.

| Folder | Audio | Contents as recorded | Size |
|---|---:|---|---:|
| `harmonium/` | 26 OGG | Chromatic C3–C#5, complete | about 3.06 MiB |
| `tabla/` | 52 WAV | Bols, labelled set, composites, 3 assembled taal loops, 1 generic loop | about 8.89 MiB |
| `piano/` | 49 OGG | Chromatic C2–C6, one real recording per note | about 2.75 MiB |
| `guitar/` | 54 OGG | 37 chromatic notes D2–D5 plus 17 chord files | about 1.45 MiB |
| `extra/` | 3 | Metronome click and accent (WAV), synthesised tanpura (OGG) | about 0.21 MiB |


### 2.3 Harmonium — 26 notes, C3 to C#5

Files `harmonium_C3.ogg` to `harmonium_Cs5.ogg` (`s` = sharp). OGG
Vorbis q6, converted with ffmpeg from an MP3 distribution copy, renamed
only, no pitch/content change for the 25 original notes; that format
change is stated in the credits as CC BY requires. Durations 7.2–12.1 s
(longest C3 12.147 s, shortest G#4 7.236 s), real recorded harmonium,
sustain-friendly.

Source/licence: "harmonium samples all keys and drones" by
**donyaquick**, Yale Euterpea Studio, Freesound **#330410**, reported
CC0 1.0 there; the distribution copy used is **tonejs-instruments** by
Nicholaus Brosowsky, whose README states samples are **CC BY 3.0**.
TactileBand follows the stricter reading: credit both, treat as
CC BY 3.0.

**F#4 is derived and always disclosed as derived.**
`harmonium_Fs4.ogg` (pack v1.1) was pitch-shifted up one semitone from
`harmonium_F4.ogg` (ffmpeg `asetrate` ×1.059463, `atempo` correction,
duration preserved, 11.482 s). It is not an original recording; the
manifest `derived` field, credits update note, and Section 11.3 credit
line all say so. No document or listing may call all 26 notes original
recordings. Carried-forward risk: E4 and G4 source MP3s had identical
size/duration but different MD5s and were not verified by ear; Section
14.4 requires a listening check that they are different pitches.

### 2.4 Guitar — 37 notes, 17 chords

Notes: 37 chromatic recordings D2–D5 (MIDI 38–74), one per note,
`guitar_D2.ogg` to `guitar_D5.ogg`. Low E2 included; D2/D#2 are extra
below-standard source notes. Nothing above D5 exists in the source,
hence the edge cap in Section 10. Preparation already applied: MP3 to
OGG Vorbis 44.1 kHz mono q5, silence trimmed, capped at 4 s, 0.35 s
fade-out, +1.5 dB gain, peaks about −1.5 dBFS.

Chords: C, D, E, F, G, A, B, Am, Bm, Dm, Em, Gm, C7, D7, E7, G7, A7 as
`guitar_chord_<name>.ogg`. **Not separate chord recordings:** each is a
down-strum mix rendered from the single notes, standard open/barre
voicings in the manifest fragment, strings staggered 28 ms low-to-high,
peak-normalised −1.5 dBFS. Credits, manifest, and in-app credit all
disclose this. Live triggering of voicing notes with the same stagger
is the documented alternative; Section 6.4 decides v1 behaviour.

Source/licence: **University of Iowa Electronic Music Studios**
(Musical Instrument Samples), distributed/edited by Nicholaus P.
Brosowsky in tonejs-instruments, **CC BY 3.0**. A verified CC0
alternative (FreePats Spanish Classical Guitar) was deliberately not
used, keeping one timbre and full D2–D5 range; it may only return as a
whole-instrument replacement with its own credits, never mixed
note-by-note.

### 2.5 Tabla — bols, composites, loops

All WAV, 44.1 kHz, 16-bit; bols mono, loops stereo. Four groups, never
blurred in credits or manifest:

1. **Main bols, CC0 1.0.** mmiron (formerly dio_333), "tabla bols"
   Freesound pack, mirrored in Sonic Pi bundled samples (CC0 per Sonic
   Pi licence file). Includes na/open/sharp, tun variants, te variants,
   re, tas variants, ke variants, ghe and ghe1–ghe8, dhec. Changes:
   FLAC to WAV, uniform −1.5 dB gain keeping relative dynamics, 1 ms
   fade-in, 6 ms fade-out. Attribution not required; mmiron/Sonic Pi
   credited as courtesy. `tabla_tun3.wav` came via 22.05 kHz conversion
   resampled to 44.1 kHz, recorded as lower fidelity; never the default
   tun voice.
2. **Labelled bols, CC BY 4.0.** ajaysm, "Tabla Strokes", 17 strokes,
   Freesound IDs 171897–171913 recorded per bol, files
   `tabla_<bol>_ajaysm.wav`, short/dry 0.08–0.33 s, converted from HQ
   MP3 previews (originals login-gated stereo WAV) to mono WAV with
   micro fades. Required attribution: "Tabla strokes by ajaysm,
   Freesound, CC BY 4.0", changes indicated. Credits record that the
   `re` page description says "kat" (uploader typo) and one licence
   page fetched truncated, same pack/author/date; both notes stay in
   repository credits.
3. **Derived composites, CC0 from group 1.** Layered dayan+bayan, the
   normal way these bols are played: dha = na+ghe1; dhin = tun1+ghe1
   (tin approximated by tun); dhun = tun2+ghe4; dhi = te1+ghe1.
   Aliases in manifest: ge/ga → ghe, ka → ke (or ka_ajaysm),
   ta → na_sharp, ti → te2 (or tit_ajaysm), tin → tin_ajaysm. The tin
   approximation is disclosed wherever dhin is called authentic;
   authenticated tin/dhin are the ajaysm files.
4. **Loops.** Keherwa 8 beats 100 BPM 4.8 s, Dadra 6 beats 100 BPM
   3.6 s, Teen Taal 16 beats 80 BPM 12.0 s (tin rendered with tun2):
   **assembled from group-1 CC0 bols, seamless tail-wrapped loops, not
   live recordings**; theka/sam/khali in the manifest fragment.
   Separately `tabla_loop_4bars_90bpm.wav`: real generic loop by
   **lezaarth**, Freesound 242591 via Sonic Pi, 4 bars 90 BPM 10.67 s
   stereo CC0, +6 dB applied. Taal not identified; never label it
   Keherwa, Dadra, or Teen Taal.

Excluded sources recorded in credits — modelled/redistribution-
restricted sets, legacy Sampling+ risk, unclear provenance, unproven
soundfont chains (Gleitz), all CC BY-NC/SA — become standing rules in
Section 12.

### 2.6 Piano — 49 notes, C2 to C6

`piano_C2.ogg` to `piano_C6.ogg`, chromatic upright piano, one real
recording per note. **No pitch-shifting or synthesis**; that sentence is
true of piano and must not be copied onto harmonium, guitar chords, or
tanpura. Preparation: C2–C6 selected; silence below −50 dBFS trimmed;
over 8 s capped at 8 s with 1 s fade-out; shorter notes 200 ms fade-out,
3 ms fade-in; peak-normalised −1 dBFS; mono MP3 44.1 kHz to mono OGG
q6 44.1 kHz.

Source/licence: **VSCO 2 Community Edition** (Versilian Studios, Sam
Gossner; sampled by Simon Dalzell, Ivy Audio), edited/distributed in
tonejs-instruments by Nicholaus P. Brosowsky. VSCO 2 itself is CC0 1.0;
the edited files used are **CC BY 3.0**, and TactileBand follows the
stricter terms. Salamander Grand Piano was checked, not used; no second
timbre or attribution burden.

### 2.7 Extra — metronome and tanpura

`metronome_click.wav`/`metronome_accent.wav`: **CC0 1.0**, elec_tick by
looppool, Freesound 13113, via Sonic Pi. FLAC to WAV 44.1 kHz 16-bit
mono, padded to 80 ms, micro fades; accent is the tick pitch-raised
×1.5, derived, still CC0. Courtesy credit kept.

`tanpura_C_pa_sa.ogg`: **synthesised for TactileBand, disclosed.**
24 s stereo OGG loop, Pa–Sa–Sa–low Sa, Sa=C4, Pa=G3, low Sa=C3,
harmonic pluck model (Python/NumPy). No third-party sample, no legal
attribution duty; "synthesised" disclosure is mandatory and it must
never be called a real recording. Recorded upgrade paths, neither in
the pack nor to be credited as if present: Sankalp Gulati Freesound
155272 CC BY 4.0 and luckylittleraven 416567 CC0, both login-gated.

### 2.8 Inconsistencies to fix before release

Release-blocking documentation fixes:

1. Root `manifest.json` `gaps` is stale: it says F#4 and tanpura are
   missing, but v1.1 added both (root README and credits confirm).
   Regenerate so gaps list only true gaps: guitar chords rendered
   (by design, disclosed), taal loops assembled (by design, disclosed),
   tin approximated in CC0 dhin/Teen Taal, no guitar above D5, tanpura
   synthesised. A stale gaps list makes the next agent re-source sounds
   the founder already has.
2. Root manifest `extra.files` omits the tanpura file its own
   `extra.tanpura` object describes. Regenerated manifest lists every
   audio file exactly once (Section 11.1).
3. `extra/CREDITS.txt` opens "STATUS: MISSING" for tanpura and corrects
   itself at the bottom. Rewrite so current truth comes first.
4. Harmonium E4/G4 unverified by ear (Section 2.3); Section 14.4 closes
   it, or the note is re-sourced/disclosed-derived under Section 10.
5. `tun3` fidelity and ajaysm preview conversion are accepted v1 limits
   only because defaults prefer higher-fidelity CC0 voices (Section 6.2).

---

## 3. Folder layout

```text
app/src/main/assets/sounds/
  manifest.json
  harmonium/  harmonium_C3.ogg ... harmonium_Cs5.ogg, CREDITS.txt
  tabla/      tabla_na.wav ... tabla_taal_keherwa_100bpm.wav, CREDITS.txt
  piano/      piano_C2.ogg ... piano_C6.ogg, CREDITS.txt
  guitar/     guitar_D2.ogg ... guitar_D5.ogg,
              guitar_chord_C.ogg ... guitar_chord_A7.ogg, CREDITS.txt
  extra/      metronome_click.wav, metronome_accent.wav,
              tanpura_C_pa_sa.ogg, CREDITS.txt
```

- Prefix is always `assets/sounds/<instrument>/`, same folder names as
  the founder's pack, so a file traces zip-to-app without a renaming
  table. No sounds in `res/raw` or loose in `assets/`; manifest,
  registry, and audit all resolve relative to `sounds/`. One home, one
  place to audit.
- Folder names lowercase ASCII singular, stable forever: `harmonium`,
  `tabla`, `piano`, `guitar`, `extra`. Once released, never renamed;
  saved setup and manifest refer to them.
- `extra/` holds only support sounds (metronome, drone). It is not a
  fifth instrument, never in the numbered Home list, and must not become
  a dumping ground. A sound belonging to an instrument lives there even
  if another instrument uses it; shared use is a manifest fact.
- Each folder's `CREDITS.txt` ships in the package and repository, so
  the licence record travels with the sounds offline. About & Credits
  shows the short lines (Section 11.3); bundled credits are the full
  record behind them.
- One `assets/sounds/manifest.json` is the machine-readable index
  (Section 11.1). Pack `manifest-fragment.json` files are preparation
  inputs, merged during preparation, not shipped runtime files; the app
  never reconciles five partial truths.
- Flat folders in v1 (largest is guitar, 54 files): auditable by screen
  reader and `unzip -l`. If a future instrument exceeds an estimated
  120 files, subfolders by type may be added for it only, manifest
  updated in the same change.
- Never in the tree: MP3 (Section 4), unlicensed/unclear audio even
  "temporarily" (a temporary file in a build is a shipped file), silent
  or zero-byte files, any file the manifest does not list, personal or
  voice recordings.

## 4. Naming and formats

### 4.1 Naming conventions

Names are an audit surface for screen-reader maintainers, sighted
contributors, and scripts alike.

- General: `<instrument>_<identity>.<ext>`, lowercase instrument,
  underscores, ASCII, no spaces. Extensions lowercase and truthful; a
  WAV renamed `.ogg` is a defect. Names stable once released; a rename
  is a manifest + credits + changelog change in one commit. No versions,
  dates, or quality tags in names; provenance lives in manifest/credits
  in full sentences.
- Pitched notes: `<instrument>_<Note><Octave>.ogg`, Note in
  `C Cs D Ds E F Fs G Gs A As B`, `s` = sharp (`harmonium_Cs5.ogg` =
  C#5). Never `#` (unsafe in paths), never `sharp`, never flats: one
  spelling per pitch class keeps sorting and manifest keys unambiguous.
  Spoken labels may say "C sharp"; file names stay `Cs`. Middle C is C4
  throughout (as in pack and tanpura Sa=C4); a one-octave naming error
  is a wrong note a blind player cannot see coming.
- Derived notes keep normal names (`harmonium_Fs4.ogg` is the F#4
  played); derived status lives in manifest/credits where it can be
  explained, not in a suffix players must decode.
- Chords: `guitar_chord_<Chord>.ogg` (minor `m`, dominant seventh `7`;
  future qualities extend the grammar only when shipped).
- Bols: `tabla_<bol>.wav` default voice; pack variant suffixes
  preserved (`_open`, `_sharp`, `ghe1`–`ghe8`, `_m`, `_ne`), and
  `_ajaysm` on every CC BY 4.0 file. That suffix is a licence marker:
  QA checks mechanically that it implies ajaysm attribution.
- Loops: `tabla_taal_<taal>_<bpm>bpm.wav`; generic loop keeps its honest
  `tabla_loop_4bars_90bpm.wav`. Loop names state recorded tempo because
  v1 cannot retime a WAV cleanly (Section 6.2).
- Support: `metronome_click.wav`, `metronome_accent.wav`,
  `tanpura_C_pa_sa.ogg` (Sa and pattern stated, so a second drone needs
  no rename). Future instruments reuse these patterns unchanged
  (`bansuri_C4.ogg` would be the form if approved).

### 4.2 Format table

| Class | Codec | Rate | Channels | Depth/quality | Why |
|---|---|---|---|---|---|
| Harmonium, piano notes | OGG Vorbis | 44.1 kHz | Mono | q6 as packed | Long sustains/decays, many notes |
| Guitar notes/chords | OGG Vorbis | 44.1 kHz | Mono | q5 as packed | Short plucks, rendered strums |
| Tabla bols, metronome | WAV PCM | 44.1 kHz | Mono | 16-bit | Zero-lead attack, no codec delay |
| Tabla loops | WAV PCM | 44.1 kHz | Stereo | 16-bit | Sample-exact seamless wrap |
| Tanpura | OGG Vorbis | 44.1 kHz | Stereo | As packed, 24 s | Long loop, small file |

- **One rate everywhere, 44,100 Hz.** Mixed rates force load-time
  resampling and differing loop arithmetic. Future 48 kHz sources are
  resampled in preparation, conversion recorded in credits (as `tun3`
  was resampled and disclosed).
- **Mono for notes/one-shots.** A single reed, string, or stroke has no
  stereo image worth double memory, and mono is identical in both ears
  for a player keeping one ear free for room/screen reader. Stereo only
  where width is part of the sound: loops, drone.
- **WAV where attack or loop point is the sound.** Bols/clicks must not
  be softened or delayed by codec framing; loops need last and first
  samples as neighbours with no encoder padding. Cost is size: tabla is
  the largest folder (about 8.89 MiB, loops about 5.23 MiB), budgeted
  honestly in Section 15.
- **OGG where duration dominates.** Qualities stay as packed;
  re-encoding lossy files only loses fidelity. Replacements start from
  their own originals, never from TactileBand's OGG.
- **16-bit PCM** matches the pack, SoundPool decoded expectations, and
  simple memory arithmetic. No MP3 (padding breaks zero-lead trimming),
  AAC (needless licensing/tooling questions at $0), or FLAC (larger
  than OGG for notes, no better than WAV for bols) in the shipped tree.
  Sources may arrive in any format.

### 4.3 SoundPool decoding reality

SoundPool decodes to PCM in memory at load. Two consequences shape this
specification:

1. **File size is not memory size.** A 10 s mono note decodes to an
   estimated 0.88 MB (44,100 × 2 bytes × 10 s). Harmonium totals
   248.1 s across 26 notes: an estimated 20.9 MiB decoded if all loaded
   at once. Hence per-instrument loading (Section 9.4) and the
   architecture caps: under 40 MB decoded per bank, under 150 MB
   process footprint.
2. **Very long single sounds are a risk.** Platform behaviour has
   historically limited decoded size per SoundPool sound; this
   specification adopts an estimated 1 MB decoded per sound as design
   ceiling until device-matrix measurement proves higher safe. Longest
   harmonium note C3 (12.147 s, estimated 1.07 MB decoded mono), stereo
   taal loops (Teen Taal 12.0 s, 2,116,844 bytes packed), and 24 s
   stereo tanpura approach or exceed it. Hence loop-ready harmonium
   derivatives (Section 7) and a dedicated loop player for long loops
   (Section 9.3). This is a measurement-gated limit, not a reason to
   abandon SoundPool v1; Oboe removes it later behind the same interface.

## 5. Trimming, fades, attack integrity

- **Zero-lead tabla/metronome.** A bol starting 40 ms after the press
  feels broken and destroys fast theka rhythm. Every bol/click begins
  at the attack: maximum 2 ms fade-in (pack already applies 1 ms in,
  6 ms out on CC0 bols, micro fades on ajaysm/metronome). Preparation
  fails any file whose first sample above −50 dBFS occurs after 5 ms.
  Fade-in only prevents a click from a non-zero first sample; if more
  than 2 ms is needed, the trim point moves, the stroke is not faded
  over. Metronome padding to 80 ms is trailing, never leading, so the
  click marks the scheduled beat.
- **Tails preserved.** Ringing tun/ghe keep natural decay (manifest:
  tun 2.339 s, ghe 2.391 s); trimming tails chokes fast repeats. Only
  tail edit allowed is the anti-click fade-out. Space is saved by
  format choices, never amputated resonance.
- **Pitched notes re-verified, not re-trimmed.** Piano/guitar arrive
  trimmed (Section 2); preparation checks first audible sample within
  10 ms, no end clicks, fade present where a cap cut a ringing note.
  Harmonium keeps its gentle reed attack (PRD FR-36): remove true
  silence only, never the swell. Loop work happens on sustain.
- **Never** change pitch, tempo, or bol identity by trimming; never
  remove a bayan bend to make ghe "cleaner"; never normalise away
  soft-versus-loud stroke differences. The CC0 set's uniform −1.5 dB
  family gain is the model. No file starts/ends with a DC step,
  full-amplitude truncation, or excess silence; QA measures all three.

## 6. Per-instrument behaviour

### 6.1 Harmonium (1)

Sample range C3–C#5 chromatic complete. Sa transpose/octave shift move
the layout across samples and, at edges, into Section 10 shift rules;
samples are never re-pitched on disk to fake range. Sustained class:
key down starts, held loops per Section 7, release fades; latch holds
under same rules. Optional Sa–Pa drone uses tanpura (Section 6.5) or
held Sa/Pa, Setup volume under manual playing (AUD-06), never louder
than melody at equal settings (Section 8.3).

### 6.2 Tabla (2)

Default voices prefer CC0 mmiron strokes (longer, resonant,
gain-matched family) where they exist; ajaysm CC BY 4.0 strokes are
authenticated alternatives and default only where CC0 has no true
equivalent (tin, tit, tak, kat, ne, dhe, dhen, and ka/ga where manifest
records ajaysm primary). Manifest per-bol `file` is the single truth;
UI never hard-codes bol file names. Variants (ghe1–ghe8, tun2, tas2)
allow round-robin so fast repeats do not machine-gun, without changing
bol identity; first press after entering Play Mode always plays the
default voice so learners hear the reference stroke. `tun3` excluded
from round-robin for fidelity.

Keherwa/Dadra/Teen Taal theka (FR-37) is sequenced by the app from
one-shots at the player's tempo using manifest theka patterns. The
assembled loop files are fixed-tempo references (100/100/80 BPM) and
may be offered as fixed accompaniment, but are not the tempo-adjustable
engine: a WAV loop cannot change tempo without artefacts. Generic loop
offered only under an honest name such as "Tabla loop, 90 BPM".
Left-handed setup mirrors mapping, not samples.

### 6.3 Piano (3)

Range C2–C6 chromatic. Percussive decay: press starts, release does not
chop; sustain pedal (Space, FR-38) rings after release, otherwise
release damps gently (Section 9.2) for staccato without clicks. Piano
is the pitch-honesty reference: extension beyond C2–C6 is new real
samples under Section 12 or disclosed shift under Section 10, never a
silent "88-key sampled piano" claim.

### 6.4 Guitar (4)

Note mode D2–D5, shared pitch layout (FR-39, FR-40), plucked decay
with baked 4 s cap/0.35 s fade. Chord mode v1 plays the 17 rendered
chord files: one voice instead of up to six, guaranteed 28 ms stagger
and −1.5 dBFS peak on every device, identical timing for every learner.
Live voicing triggering remains the documented fallback if up-strums or
partial strums are ever needed; then both paths must be loudness-matched
(Section 8) before both ship. Chords are disclosed as rendered; the
word "recorded" is never used for a guitar chord.

### 6.5 Support sounds

Metronome click = ordinary beats, accent (×1.5 derived CC0) = sam/bar
start, both scheduled by the tempo clock, never by looping WAV, so
tempo changes are exact; independent volume, default below instrument
(Section 8.3). Tanpura loops at Sa=C4; other Sa by rate-shift within
Section 10 limits, restarted at the new rate so Pa–Sa never smears
mid-cycle. Drone is for harmonium practice first; offered under other
pitched instruments only by deliberate Setup design.

---

## 7. Harmonium sustain looping and crossfade

A key held 20 s must sound 20 s; samples are 7.2–12.1 s. SoundPool loops
a whole sample but cannot loop a middle section or crossfade the seam;
looping whole files would replay the attack swell as pumping. Credits
already state the intent — loop a middle sustain section with crossfade
for key-hold — and this section makes it a preparation requirement.

For each of the 26 notes, preparation produces a loop-ready derivative
from the packed OGG with free tools:

1. Decode to PCM; identify attack swell and a stable sustain region.
2. Choose a sustain loop segment, estimated 2–4 s, phase-matched at the
   wrap; where phase matching alone is not clean, bake an equal-power
   crossfade, estimated 50–150 ms, across the seam into the file.
   Crossfade lives in the asset because SoundPool cannot do it live.
3. Derivative = attack plus one loop pass, head already sustain
   crossfaded from tail, so looping the whole derivative repeats only
   sustain, never the attack. Manifest records `loop_start_ms`,
   `loop_end_ms`, `crossfade_ms` per note anyway, so Oboe later loops
   the marked region natively and restores the attack as a one-shot head.
4. Re-encode OGG q6 mono 44.1 kHz, same file name, replacing the packed
   file in the shipped tree; packed original stays in the founder's
   archive as source. A change to a CC BY work, indicated in credits
   (Section 11.3 loop-preparation sentence is mandatory).
5. F#4 derivative is made from derived F#4 and records both facts:
   pitch-shifted from F4, and loop-prepared. Derivation chains are
   recorded in full, never collapsed into "edited".

Estimated decoded size per derivative: 0.35–0.71 MB (estimated 4–8 s
mono PCM), safely under the Section 4.3 ceiling, bank estimate well
below 20.9 MiB. Estimates are replaced by measured manifest values.

Release: looping voice stops with an estimated 80–150 ms fade — long
enough to avoid a click, short enough to feel like a reed closing.
Where SoundPool cannot fade one stream smoothly, engine ramps stream
volume in small steps (Architecture 12.2 anticipates this). Hard cut is
a defect (AUD-05). Same window for latch-off, Stop All Sound, Play Mode
exit, and focus loss: one consistent "sound ends" gesture.

Tanpura and taal loops are already seamless as packed; preparation
verifies by looping ten times listening for click/thump/tempo wobble,
and checking duration against beats/tempo exactly (Keherwa 8 at 100 BPM
= 4.8 s; Dadra 6 at 100 = 3.6 s; Teen Taal 16 at 80 = 12.0 s; generic
16 at 90 = estimated 10.67 s, manifest 10.674 s). A loop disagreeing
with its name is renamed or re-rendered, never shipped mislabelled.

## 8. Normalisation, loudness, headroom

Starting point as recorded: piano peak −1 dBFS each; guitar notes/chords
about −1.5 dBFS; CC0 tabla one uniform −1.5 dB gain, dynamics kept;
generic loop +6 dB; harmonium/ajaysm no recorded loudness target. Peaks
alone do not equal perceived loudness — harmonium sustain and tabla
stroke at equal peak do not sound equally loud — so a loudness pass sits
on top.

- Match each bank as a family first (harmonium notes agree; tabla keeps
  relative dynamics), then across instruments so switching instruments
  at one volume setting is not a jump or drop (AUD-04).
- Measure integrated loudness over audible portion plus true-peak
  ceiling. Working targets, estimates to confirm with blind testers then
  freeze in manifest as `loudness_lufs`/`gain_db` per file: estimated
  −16 LUFS sustained/melodic notes, estimated −14 LUFS short bols/clicks
  (brevity reads low). Method is non-negotiable: measure, record, one
  gain per file, re-measure, peaks at or below −1 dBFS after gain.
- No limiter/compressor/maximiser on assets. Dynamics are musical
  information, especially tabla. Headroom comes from gain staging.
- Harmonium derivatives are matched after loop preparation; crossfading
  can change sustain level.

Headroom/polyphony staging, starting estimates for device testing:
per-voice gain scales an estimated 1/√n (four voices about half gain
each, nine about a third), smoothly, so adding a note does not make
existing notes duck in steps; master default leaves an estimated 3 dB
above the loudest single note, player can still reach full device
volume, no hidden gain beyond normalisation (AUD-09); support sounds
under instrument at defaults — tanpura estimated 8 dB below melody,
theka estimated 4 dB below manual bols, metronome estimated 6 dB below
instrument — adjustable in Setup within bounds that cannot invert the
relationship at defaults. Full chords must not clip at default volume
on the device matrix; QA includes a worst-case chord test per
instrument. No shipped file peaks above −1 dBFS or exceeds family
loudness by more than an estimated 1.5 LU: one painfully loud note is a
safety defect blocking release. Key Guide warns on headphone volume in
plain English (AUD-09).

## 9. Polyphony, SoundPool limits, loading

### 9.1 Voice limits

One SoundPool app-wide, max streams in the range of 32 (Architecture
12.2); per-instrument limits keep usage musical. Estimates for device
testing; lowering for stability needs evidence, raising needs the same.

| Sound | Limit | Stealing rule |
|---|---:|---|
| Harmonium | 12 sustained | Never steal held/latched while released exists |
| Piano | 16 decaying | Oldest released first; pedal-held protected |
| Guitar notes | 12 decaying | Oldest same-pitch first |
| Guitar chords | 4 files | New chord fades oldest; no mud stacking |
| Tabla manual | 16 one-shot | Oldest quiet tail; never cut stroke under estimated 30 ms |
| Theka | 8 sequenced | Yields to manual bols |
| Metronome | 2 | Click/accent never overlap themselves |
| Tanpura | 1 loop | Restart at new Sa; never two drones |

Satisfies FR-35 (10 keyboard notes, 5 touch points, subject to rollover).

### 9.2 Stealing and note-off

Order per Architecture 12.3: released decaying first, oldest same-note,
oldest lowest-priority; held harmonium, drone, pedal piano protected
while stealable voices exist; stealing fades where engine allows.
Note-off per class, assets prepared for exactly this: harmonium fade
estimated 80–150 ms; piano unpedalled damping estimated 250 ms
(shortened decay, not chop); guitar baked fade finishes unless same
pitch retriggered; tabla ignores note-off — a stroke cannot be
un-struck. Auto-repeat never retriggers (FR-34).

### 9.3 One-shots versus long loops

SoundPool v1 handles notes, bols, chords, metronome: short, numerous,
latency-critical. Long loops differ: Teen Taal 12.0 s stereo, generic
10.67 s stereo, tanpura 24 s stereo, beyond the estimated 1 MB decoded
ceiling, needing gapless repetition not low-latency triggering. V1
therefore uses a dedicated loop player for taal reference loops and
tanpura, behind the same audio-engine interface, same bundled files and
folders. Not a competing engine: the honest division the interface
allows, changing no mapping, setup, or behaviour. If device measurement
proves SoundPool gapless here, the loop player retires behind the
interface without touching assets. Until proof exists, nobody ships a
truncating/gapping/clicking loop called seamless. Harmonium sustain
stays on SoundPool via Section 7 derivatives: the longest-held
instrument gets the lowest-latency path.

### 9.4 Loading and memory

Selected instrument loads during Play Mode preparation, never on a key
press; key path does no disk/network/decode work. Playable when bank
reports complete; partial failure still plays loaded notes and reports
missing ones honestly. Only current bank required in memory; previous
bank may stay for fast switching, unloaded under pressure. Never all
banks decoded at once: harmonium estimated 20.9 MiB whole-file (less
after loop prep), piano 49 notes up to 8 s an estimated 25–35 MiB if
fully loaded, caps under 40 MB per bank and 150 MB process. Estimates
become profiler measurements before release; if piano exceeds cap, load
playable octave window plus neighbours, do not shorten decays below
musical usefulness. Per-sample load tracking; missing/corrupt file is
logged silent note, never crash, never undisclosed substitution. Focus
loss, becoming-noisy, Bluetooth route change, calls, and Play Mode exit
silence cleanly with Section 7 fade and clear pressed state (FR-31,
FR-33). Every loop can stop; every sustain can fade.

### 9.5 Oboe upgrade, asset side

When measurement proves SoundPool insufficient, Oboe replaces it behind
the same interface (Architecture 12.4) as an asset non-event: same
folders, names, manifest, credits; same OGG/WAV decoded to PCM; manifest
loop points become native regions with harmonium attack head restored;
per-voice envelopes replace volume ramps; Section 8 targets carry over
and are re-verified. Both engines pass same contract tests and QA
checklist; SoundPool remains fallback. UI, mappings, definitions,
settings unchanged.

## 10. Pitch-shift rules

Shifting covers edges honestly; it does not fake a bigger library. Rate
shifting changes duration/timbre; a few semitones pass, an octave is a
chipmunk (AUD-03).

- Runtime rate-shift only within manifest-declared per-sample range:
  normally at most ±3 semitones melodic, never over ±6 shipped.
  SoundPool's 0.5–2.0 rate range is hardware capability, not musical
  permission. Coverage comes from root samples; every core chromatic
  note already has a real sample, so shifting serves edges, Sa extremes,
  and tanpura Sa only.
- Shifted note is still the player's note in Key Guide naming;
  disclosure lives once in credits/manifest, not per-note announcements.
- Harmonium: beyond C#5/below C3 shift nearest within ±3; beyond that
  layout clamps and Setup says so plainly. Baked F#4 (+1 semitone,
  duration preserved) models future offline derivation: nearest, one
  semitone, disclosed.
- Piano: edges within ±3, strictest listening check (timbre betrays
  shifting fastest); fail means clamp.
- Guitar: above D5 may shift D5 up within ±3 (to F5) if a layout asks,
  as credits/manifest record. Chord files never shifted to invent
  chords; new chords are rendered from notes or not shipped.
- Tabla bols never shifted to invent bols. Sole recorded exception:
  metronome accent ×1.5, a click not a bol. Any future bayan-bend
  effect needs its own specification.
- Tanpura Sa shift limited ±4 semitones from C, on restart; outside
  needs a second prepared/credited drone file.
- Offline derivations record in manifest and credits: source file(s),
  operation in plain terms, tool class, inherited licence. Derived
  files inherit strictest source licence; CC0+CC BY derivation is CC BY
  with both credits. No derivation launders a banned licence (Section 12).

---

## 11. Manifest and credits

### 11.1 manifest.json schema

`assets/sounds/manifest.json` is the single machine-readable truth;
registry, QA, and credits audit read it. Generated in preparation from
folder contents plus fragments, then checked in; hand-edits without
regeneration are caught by QA re-derivation.

```json
{
  "app": "TactileBand",
  "manifest_version": 2,
  "pack_version": "1.1",
  "generated_from": "tactileband-all-sounds.zip plus loop preparation",
  "instruments": {
    "harmonium": {"number": 1, "folder": "harmonium", "samples": []},
    "tabla":     {"number": 2, "folder": "tabla",     "samples": []},
    "piano":     {"number": 3, "folder": "piano",     "samples": []},
    "guitar":    {"number": 4, "folder": "guitar",    "samples": []}
  },
  "extra": {"folder": "extra", "samples": []},
  "gaps": []
}
```

Per-sample fields; required fields present and non-empty for every
shipped file or QA fails the build:

| Field | Required | Meaning |
|---|---|---|
| `id` | Yes | Stable, unique, never reused |
| `file` | Yes | Name in instrument folder, exactly as on disk |
| `kind` | Yes | `note`, `chord`, `bol`, `loop`, `click`, or `drone` |
| `note`, `midi` | Notes | Sharp spelling (`Fs4`), MIDI number (66) |
| `bol` / `chord` | Bols/chords | Bol or chord name |
| `voicing_notes` | Chords | Render source notes, low to high |
| `theka`, `beats`, `bpm`, `sam`, `khali` | Taal loops | Pattern and cycle facts |
| `duration_sec`, `bytes`, `sha256` | Yes | Measured; hash detects corruption/substitution |
| `format` | Yes | Codec, rate, channels, quality/bit depth |
| `peak_dbfs`, `loudness_lufs`, `gain_db` | Yes | Measured after preparation |
| `loop` | Looping | `loop_start_ms`, `loop_end_ms`, `crossfade_ms`, `seamless` |
| `pitch_shift_range_semitones` | Notes/drone | Declared range within Section 10 |
| `default_voice`, `variant_of` | Bols | Default file and variant parentage |
| `derived` | If derived | Plain-English record; absent means original recording |
| `license` | Yes | e.g. `CC-BY-3.0`, `CC-BY-4.0`, `CC0-1.0`, `TactileBand-synthesised` |
| `attribution` | If required/courtesy | Exact About & Credits sentence |
| `source` | Yes | Name and URL/ID as in credits |
| `changes` | If changed | Indicated changes, as CC BY requires |

Example with real pack values (measured fields filled in preparation):

```json
{
  "id": "harmonium_Fs4", "file": "harmonium_Fs4.ogg", "kind": "note",
  "note": "Fs4", "midi": 66, "duration_sec": 11.482, "bytes": 154857,
  "format": "ogg-vorbis q6, 44100 Hz, mono",
  "derived": "Pitch-shifted up one semitone from harmonium_F4.ogg (ffmpeg asetrate/atempo, duration preserved), then loop-prepared. Not an original recording.",
  "license": "CC-BY-3.0",
  "attribution": "Harmonium samples: donyaquick (Yale Euterpea Studio), Freesound 330410, via tonejs-instruments by Nicholaus Brosowsky, licensed CC BY 3.0. Converted from MP3 to OGG and loop-prepared for key hold. F sharp 4 was made by pitch-shifting F4.",
  "source": "Freesound 330410 via tonejs-instruments",
  "changes": "Format conversion, pitch-shift derivation, sustain loop preparation"
}
```

A tabla composite entry likewise carries `bol`, `default_voice`,
`derived` ("Layered from CC0 tun1 plus ghe1; tin approximated by tun;
authenticated dhin is tabla_dhin_ajaysm.wav"), `CC0-1.0`, courtesy
attribution, source, and changes. `gaps` lists only true current gaps
in plain English with disclosure status (Section 2.8 list); a filled
gap is removed in the change that fills it. Stale gaps are documentation
bugs with wrong-credit severity.

### 11.2 Three credit layers, one truth

1. Repository/bundled `CREDITS.txt`: full record — sources, URLs,
   Freesound IDs, verification notes, changes, exclusions, gaps.
2. Manifest `attribution`/`license`/`source`/`changes`/`derived`:
   machine-readable audit record.
3. About & Credits screen: short plain-English lines players hear
   (Section 11.3). Shortening allowed, meaning change never. Names,
   licences, and derivation disclosures agree across all three forever.

### 11.3 About & Credits: exact lines, screen-reader rules

Last in drawer; navigation screen fully TalkBack/Jieshuo accessible;
headings navigable, swipe focus in reading order, no image-only
information, no donation/purchase links (FR-51). Sound credits under a
"Sound credits" heading, one sub-heading per instrument in numbered
order, each credit its own focusable paragraph — credit by credit, not
one wall of text. Licence names read sensibly aloud; URLs shown as text
and as links labelled descriptively ("Creative Commons BY 3.0 licence",
never "click here"). File names not read out; derivation disclosures
are, in plain words. Exact v1 lines, changed only with manifest and
credits files in the same change:

> **Harmonium.** Harmonium samples: donyaquick (Yale Euterpea Studio),
> Freesound 330410, via tonejs-instruments by Nicholaus Brosowsky,
> licensed CC BY 3.0. Converted from MP3 to OGG and loop-prepared for
> key hold. F sharp 4 was made by pitch-shifting F4.

> **Tabla.** Tabla bols: mmiron, Freesound tabla bols pack, via Sonic
> Pi, CC0. Tabla strokes by ajaysm, Freesound, CC BY 4.0. Composite
> bols were layered from single strokes. Keherwa, Dadra, and Teen Taal
> loops were assembled from single bols. Generic tabla loop by
> lezaarth, Freesound 242591, CC0.

> **Piano.** Piano samples: VSCO 2 Community Edition upright piano
> (Versilian Studios, sampled by Simon Dalzell of Ivy Audio), edited
> and distributed in tonejs-instruments by Nicholaus P. Brosowsky,
> licensed under CC BY 3.0. Trimmed, faded, and converted to OGG.
> Every note is a real recording of that note.

> **Guitar.** Acoustic guitar samples: University of Iowa Electronic
> Music Studios (Musical Instrument Samples), distributed and edited
> by Nicholaus P. Brosowsky in tonejs-instruments, licensed under
> CC BY 3.0. Trimmed, faded, and converted to OGG. Chord sounds were
> rendered from the single-note recordings, not recorded separately.

> **Metronome and tanpura.** Metronome click: looppool, Freesound
> 13113, via Sonic Pi, CC0. The accent click was pitch-raised from the
> click. Tanpura drone: synthesised for TactileBand. It is not a real
> tanpura recording.

Licence names link to licence texts
(`https://creativecommons.org/licenses/by/3.0/`,
`https://creativecommons.org/licenses/by/4.0/`,
`https://creativecommons.org/publicdomain/zero/1.0/`). With no
`INTERNET` permission, tapping hands the URL to a browser if available,
else shows selectable text; the credit is complete on screen without
any link. Attribution never depends on a network the app promises not
to need.

### 11.4 Credit template for future sounds

Completed in full in folder credits, manifest, and About paragraph; no
optional fields, because existing pack credits prove each can be filled
at $0:

```text
<Instrument> sounds
Files: <count> <format>, <range or contents>
Source: <creator>, <pack/recording>, <URL or ID>
Licence: <identifier and URL>, verified <date> from <where>
Changes made: <conversion, trimming, fades, gain, looping, derivation>
Derived files: <each file and how made, or "none">
Attribution to show in app: "<exact About & Credits sentence>"
Gaps and honest notes: <missing notes, approximations, fidelity limits>
Excluded sources checked: <rejected what, and why>
```

## 12. Licence safety

### 12.1 Allowed

Only these, verified at the source and recorded with date/location:
**CC0 1.0** (courtesy credit kept anyway); **CC BY 3.0 / 4.0** (earlier
CC BY only with founder approval recorded), with attribution, licence
link, and changes indicated via Section 11; **documented public
domain**, not assumed from age/availability; **community contributions
with written permission** explicitly allowing redistribution in a free
app (AUD-02; verbal is not recorded); **project-synthesised/recorded**
sounds, disclosed, like tanpura. Current pack sits entirely here:
harmonium/guitar/piano CC BY 3.0 as distributed, ajaysm CC BY 4.0,
mmiron/lezaarth/metronome CC0, composites/loops derived from CC0,
tanpura project-synthesised.

### 12.2 Banned, including as derivation sources

- **CC BY-NC / NC-SA / NC-ND** and any non-commercial restriction:
  binds every future distributor/mirror/fork, with app-store/donation
  boundary ambiguity a $0 project cannot litigate.
- **CC BY-SA**: share-alike would constrain the founder's deliberately
  unmade code-licence choice.
- **CC BY-ND**: forbids the trimming/conversion/looping/layering this
  specification requires.
- **GPL/LGPL/AGPL sample content**, including soundfonts/synth models,
  so the pack always travels with the app. (Library code licensing is a
  separate question; sample copyleft is banned outright.)
- **Sampling+ / legacy Freesound licences** restricting redistribution;
  the tabla credits' exclusion is now a standing rule.
- **Unclear/unstated/unverifiable licences**: "free download" or
  "royalty-free" marketing without licence text, unproven soundfont
  chains (Gleitz exclusion), ripped libraries, other apps' recordings,
  "found it online".
- **No-redistribution-as-library/app terms**, even if private use is
  allowed. Bundling is redistribution.

### 12.3 Verification procedure

Record exact source, licence as stated there, date checked, and where
seen (licence file, pack page, README). Stricter distribution licence
wins: harmonium reported CC0 at Freesound but CC BY 3.0 as distributed,
piano CC0 at VSCO 2 but CC BY 3.0 as distributed — follow stricter,
credit both. Partial verification is written down (ajaysm truncated
page) and the founder decides with eyes open. "Probably fine" is not a
licence. Verification happens in preparation; results ship in-package.
No check requires account, payment, or network from the shipped app.

## 13. Adding instruments 5–9

A checklist, not a project; no step skipped for a "small" instrument.

1. Founder approval, next number 5–9, Home position. Numbers/folder
   names never reused, even after removal.
2. Source and licence first under Section 12; credit block drafted from
   verification, not reconstructed from memory.
3. `assets/sounds/<instrument>/`, Sections 3–4 naming/formats,
   `CREDITS.txt` from the first audio commit.
4. Preparation: trimming (Section 5), looping if sustained (Section 7),
   loudness against existing four (Section 8), shift declarations
   (Section 10). Noticeably louder/quieter than harmonium at same
   setting fails QA even if it sounds good alone.
5. Complete manifest entries, instrument number/folder, honest `gaps`;
   validator and registry tests then cover it automatically.
6. One registry definition (category, flags, layout, mapping, voice
   limits). No new screen/router/engine change; apparent need signals a
   missing behaviour flag and an architecture discussion first.
7. Key Guide, spoken labels, About & Credits paragraph, numbered order,
   Section 11.3 screen-reader rules, same change.
8. Own size budget (Section 15.3); total rechecked against ceiling.
   Cannot fit: reduce range/quality with founder approval, never exceed
   silently, never move to download.
9. Full Section 14 QA including blind-tester listening.
10. Release notes in plain English: addition, sources, licences,
    derivations. Existing settings/setup preserved (OFF-05).

No candidate samples are in the current pack.

---

## 14. Asset QA checklist

Pass/fail each item. Failure blocks release until passed or waived in
writing by the founder in the PRD. Automated checks in GitHub Actions at
$0; listening checks with blind testers on the device matrix.

### 14.1 Inventory and manifest (automated)

- [ ] Every file in `assets/sounds/` listed in manifest exactly once;
  every entry exists on disk; sizes and SHA-256 match.
- [ ] Names/extensions per Sections 3–4; no MP3/AAC/FLAC in tree.
- [ ] Required fields present; derived files have `derived`; every
  `_ajaysm` file is CC BY 4.0 with ajaysm attribution.
- [ ] `gaps` current and true (Section 2.8 fixes applied).
- [ ] Counts: harmonium 26, tabla 52, piano 49, guitar 54, extra 3,
  until a deliberate change updates this line and manifest together.

### 14.2 Format and signal (automated)

- [ ] All 44.1 kHz; channels/codec per Section 4.2.
- [ ] Peaks at or below −1 dBFS; loudness within estimated 1.5 LU of
  family target; peak/loudness/gain measured this run, not copied.
- [ ] Tabla/metronome first audible sample within 5 ms; pitched within
  10 ms; no excess leading silence.
- [ ] No start/end/loop-seam click by waveform; required fades present.
- [ ] Loop durations match beats/tempo; tanpura wraps without level step.
- [ ] Decoded bank sizes within Section 9.4 caps, estimates replaced by
  profiler figures before release.

### 14.3 Licence and credits audit (human, recorded)

- [ ] Every licence allowed (Section 12.1) with verification date/place.
- [ ] No banned/unclear/restricted source, including derivation sources.
- [ ] About lines, manifest attributions, credits files agree.
- [ ] Derivations disclosed everywhere described: harmonium F#4, guitar
  chords, tabla composites/assembled loops, metronome accent,
  synthesised tanpura. "Recorded"/"original" only where true.
- [ ] Generic tabla loop never labelled a named taal in UI, guide,
  manifest display text, or credits.

### 14.4 Listening (blind testers, device matrix)

- [ ] Harmonium E4/G4 confirmed different correct pitches by ear.
- [ ] Each harmonium note held 20 s: no pumping, loop click, level step;
  clean release on key up, latch off, Stop All, exit.
- [ ] Fast tabla repeats at theka tempo: zero-lead feel, no choking,
  subtle round-robin, default voice first.
- [ ] Piano/guitar maximum-voice chords at default volume: no clipping,
  no painful note, even neighbours.
- [ ] Instrument switching at one volume: no forced re-adjustment.
- [ ] Theka/drone/metronome under manual playing at defaults.
- [ ] Shifted edge notes both directions and tanpura Sa extremes: no
  artefacts a learner would mistake for the real instrument.
- [ ] Thirty-minute soak: theka, drone, chords, keyboard
  disconnect/reconnect, call interruption, lock/unlock; no stuck notes
  or loops, no crash.
- [ ] Aeroplane mode fresh install: all instruments, loops, drone,
  credits offline.

### 14.5 Credits accessibility

- [ ] About & Credits completed with TalkBack and separately Jieshuo:
  headings navigable, each credit its own paragraph, descriptive licence
  links, no image-only information, focus never lost.
- [ ] Lines read sensibly aloud, including licence names and F sharp 4
  disclosure, without file names/raw URLs interrupting sentences.

## 15. Size budget

Architecture and PRD ceiling: installed size under 80 MB v1 (NFR-13),
for low-storage phones and low bandwidth. Pack audio is about 16.4 MiB
entries (13 MB stored zip) before loop preparation, far inside the
ceiling even with code/resources/packaging. Headroom is a safety margin
for instruments 5–9 and quality, not bloat permission: every megabyte
is download time on community connections. Folder starts: harmonium
about 3.06 MiB, tabla about 8.89 MiB (over half the audio; loops about
5.23 MiB, deliberate WAV trade per Sections 4–5), piano about 2.75 MiB,
guitar about 1.45 MiB, extra about 0.21 MiB. If size ever binds, look
first at loop count/duration with the founder, never compress bols into
attack-softening formats.

V1 rules: total bundled audio under an estimated 25 MiB shipped (pack
plus harmonium derivatives, which replace not duplicate packed files,
fits with manifest/credits); no instrument folder over an estimated
10 MiB (tabla is the binding case); decoded caps under 40 MB per bank,
150 MB process, profiler-measured; APK/AAB sizes reported in release
notes from GitHub Actions so growth is visible to the founder on a phone.

Instruments 5–9: each at most an estimated 6 MiB bundled audio, total
installed still under 80 MB. Five at budget add an estimated 30 MiB,
absorbed by current headroom. Cannot fit at acceptable quality, in
order: reduce range, reduce quality within Section 4, shorten loops,
defer instrument. Silent ceiling breach and download offload are both
forbidden.

Estimates register: decoded memory, LUFS targets, voice limits, fade
windows, headroom offsets, future budgets, and the SoundPool per-sound
ceiling are labelled estimates for preparation/device testing. Each is
replaced by a measured value in manifest, QA record, or release notes
before the release depending on it; an unmeasured estimate surviving
into a shipped release is a documentation defect.

## 16. Preparation pipeline and provenance

Repeatable, $0, scriptable; founder mobile-only, builds on GitHub
Actions, no step requiring paid software/account/PC or founder visual
checking, reports in plain text with honest pass/fail:

1. **Intake:** source pack stored unchanged as provenance original;
   listing/credits/manifests read before conversion.
2. **Verification:** Section 12.3 licence check, credit block drafted;
   unverifiable material stops here.
3. **Preparation:** ffmpeg/Python convert, trim, fade, loop-prepare,
   gain-stage, measure per Sections 4–8; operations recorded in
   manifest `changes`/`derived`.
4. **Manifest generation:** from prepared tree, durations/sizes/hashes/
   peaks/loudness measured from shipped files.
5. **QA:** Section 14; automated failure blocks build, listening failure
   blocks release.
6. **Bundling:** prepared tree committed under `assets/sounds/` with
   credits; Actions builds APK/AAB, size reported.
7. **Provenance retention:** source archives, verification notes,
   preparation scripts kept in repository so any shipped file traces to
   source/licence years later. Deleting provenance to save space is
   forbidden; credits are part of the product.

## 17. Risks and definition of done

Carried risks: harmonium E4/G4 identity (listening check, disclosed
re-derivation if needed); SoundPool long-sound limits (derivatives, loop
player, measurement; Oboe later); tabla size concentration (accepted
for attack integrity, folder budget); preview-sourced ajaysm strokes
(disclosed, CC0 defaults preferred); synthesised tanpura realism
(disclosed, upgrade path recorded); licence drift at source pages
(verification dates/locations recorded, credits ship in-package, so
received licence stands).

Audio assets are done for v1 when evidenced, not merely intended:
tree/names/formats/counts match Sections 3, 4, 14.1; harmonium holds
without pumping/clicking, tabla speaks zero-lead, piano/guitar decay
naturally, loops/drone wrap seamlessly, nothing clips at default volume;
loudness even within/across instruments by measurement and blind-tester
listening; every licence allowed, verified, recorded, every derivation
disclosed, About/manifest/credits in agreement; manifest generated,
complete, hash-accurate, `gaps` truthful; size/memory budgets met by
measurement on device matrix, offline in aeroplane mode, TalkBack and
Jieshuo completing credits flow; instruments 5–9 addable by Section 13
without changing engine, layout, or licence rules.

---

*Document control: companion to `CLAUDE.md`, `docs/01_PRD.md`,
`docs/02_ARCHITECTURE.md`, `docs/03_UI_UX_SPEC.md`. Pack facts grounded
in `tactileband-all-sounds.zip` as inspected: 184 audio files; harmonium
26 notes C3–C#5, F#4 pitch-shifted and disclosed, CC BY 3.0
donyaquick/Yale Freesound 330410 via tonejs-instruments; guitar 37 notes
plus 17 chords rendered from notes and disclosed, University of Iowa
CC BY 3.0; tabla bols/loops CC0 and CC BY 4.0; piano 49 notes VSCO 2
CC BY 3.0 as distributed; metronome CC0; tanpura synthesised and
disclosed. Estimates labelled throughout, replaced by measurements
before release.*
