package com.tactileband.app.data

import android.view.KeyEvent

/**
 * The four v1 instrument definitions, maps exactly as locked in
 * docs/04_KEYBOARD_AND_A11Y_SPEC.md Section 5.
 *
 * Home row A S D F (left hand) and J K L ; (right hand) is the instrument;
 * F and J carry the tactile bumps. G/H are the gap in melodic maps.
 * Forbidden keys (Esc, Tab, Home, Power, Caps Lock, Ctrl, Meta, volume)
 * are bound nowhere; the registry validates that.
 */

private fun melodic(keyCode: Int, keyLabel: String, id: String, label: String, offset: Int) =
    PlayableKey(keyCode, keyLabel, id, label, label, semitoneOffset = offset)

/**
 * Shared harmonium/piano melodic map (docs/04 Section 5.1).
 * Home row shuddha swaras, top row altered notes like black keys,
 * bottom row lower octave mirroring the same geography.
 * Q R Y O P G H N B are unmapped here.
 */
private fun melodicKeys(): List<PlayableKey> = listOf(
    // Lower octave, bottom row: Z X C V | M , . /  (N B = gap)
    melodic(KeyEvent.KEYCODE_Z, "Z", "lower_sa", "Lower Sa", -12),
    melodic(KeyEvent.KEYCODE_X, "X", "lower_re", "Lower Re", -10),
    melodic(KeyEvent.KEYCODE_C, "C", "lower_ga", "Lower Ga", -8),
    melodic(KeyEvent.KEYCODE_V, "V", "lower_ma", "Lower Ma", -7),
    melodic(KeyEvent.KEYCODE_M, "M", "lower_pa", "Lower Pa", -5),
    melodic(KeyEvent.KEYCODE_COMMA, ",", "lower_dha", "Lower Dha", -3),
    melodic(KeyEvent.KEYCODE_PERIOD, ".", "lower_ni", "Lower Ni", -1),
    melodic(KeyEvent.KEYCODE_SLASH, "/", "sa_slash", "Sa", 0),
    // Home row: A S D F | J K L ;
    melodic(KeyEvent.KEYCODE_A, "A", "sa", "Sa", 0),
    melodic(KeyEvent.KEYCODE_S, "S", "re", "Re", 2),
    melodic(KeyEvent.KEYCODE_D, "D", "ga", "Ga", 4),
    melodic(KeyEvent.KEYCODE_F, "F", "ma", "Ma", 5),
    melodic(KeyEvent.KEYCODE_J, "J", "pa", "Pa", 7),
    melodic(KeyEvent.KEYCODE_K, "K", "dha", "Dha", 9),
    melodic(KeyEvent.KEYCODE_L, "L", "ni", "Ni", 11),
    melodic(KeyEvent.KEYCODE_SEMICOLON, ";", "upper_sa", "Upper Sa", 12),
    // Altered notes, top row: W E T U I
    melodic(KeyEvent.KEYCODE_W, "W", "komal_re", "Komal Re", 1),
    melodic(KeyEvent.KEYCODE_E, "E", "komal_ga", "Komal Ga", 3),
    melodic(KeyEvent.KEYCODE_T, "T", "tivra_ma", "Tivra Ma", 6),
    melodic(KeyEvent.KEYCODE_U, "U", "komal_dha", "Komal Dha", 8),
    melodic(KeyEvent.KEYCODE_I, "I", "komal_ni", "Komal Ni", 10),
)

private fun noteFiles(prefix: String, lowestMidi: Int, highestMidi: Int): List<String> =
    (lowestMidi..highestMidi).map { prefix + NoteNames.fileNamePart(it) + ".ogg" }

val HarmoniumDefinition = InstrumentDefinition(
    number = 1,
    id = "harmonium",
    name = "Harmonium",
    folder = "harmonium",
    category = InstrumentCategory.MELODIC_SUSTAINED,
    description = "Sustained reed organ. Hold keys to hold notes, Sa to upper Sa on the home row.",
    keys = melodicKeys(),
    spaceLabel = "Bellows sustain",
    helpText = "Harmonium. A S D F, J K L semicolon play Sa to upper Sa. " +
        "W E T U I play the altered notes. Z X C V and M comma period slash play the lower octave. " +
        "Space sustain. Backspace twice exits",
    tempoAnswer = "Tempo is not used in Harmonium",
    latchable = true,
    // Bundled v5: harmonium_C2.ogg .. harmonium_C6.ogg (49 notes; C2-D5 real CC0/CC-BY, Ds5-C6 disclosed +12 shift).
    sampleFiles = noteFiles("harmonium_", 36, 84),
    lowestSampleMidi = 36,
    highestSampleMidi = 84,
    noteFilePrefix = "harmonium_",
    maxVoices = 12,
)

val PianoDefinition = InstrumentDefinition(
    number = 3,
    id = "piano",
    name = "Piano",
    folder = "piano",
    category = InstrumentCategory.MELODIC_PERCUSSIVE,
    description = "Upright piano. Same keys as harmonium, Space is the sustain pedal.",
    keys = melodicKeys(),
    spaceLabel = "Sustain pedal",
    helpText = "Piano. A S D F, J K L semicolon play Sa to upper Sa. " +
        "W E T U I play the altered notes. Z X C V and M comma period slash play the lower octave. " +
        "Space sustain pedal. Backspace twice exits",
    tempoAnswer = "Tempo is not used in Piano",
    latchable = true,
    // Bundled: piano_C2.ogg .. piano_C6.ogg (49 notes).
    sampleFiles = noteFiles("piano_", 36, 84),
    lowestSampleMidi = 36,
    highestSampleMidi = 84,
    noteFilePrefix = "piano_",
    maxVoices = 16,
)

// --- Tabla (docs/04 Section 5.2) ----------------------------------------

private fun bol(
    keyCode: Int, keyLabel: String, id: String, label: String,
    spoken: String, file: String, alternates: List<String> = emptyList(),
    bendable: Boolean = false,
) = PlayableKey(
    keyCode, keyLabel, id, label, spoken,
    sampleFile = file,
    alternateSampleFiles = alternates,
    bendable = bendable,
)

/** Right-handed tabla. Ge on the F bump, Na on the J bump. A, S, ; unmapped. */
private fun tablaKeysRightHanded(): List<PlayableKey> = listOf(
    bol(
        KeyEvent.KEYCODE_F, "F", "ge", "Ge", "Ge, also called Ghe", "tabla_ghe.wav",
        alternates = listOf("tabla_ghe2.wav", "tabla_ghe4.wav", "tabla_ghe6.wav"),
        bendable = true,
    ),
    bol(
        KeyEvent.KEYCODE_D, "D", "ke", "Ke", "Ke, also called Kat", "tabla_ke.wav",
        alternates = listOf("tabla_ke2.wav", "tabla_ke3.wav"),
    ),
    bol(
        KeyEvent.KEYCODE_J, "J", "na", "Na", "Na, also called Ta", "tabla_na.wav",
        alternates = listOf("tabla_na_open.wav", "tabla_na_sharp.wav"),
    ),
    bol(KeyEvent.KEYCODE_K, "K", "tin", "Tin", "Tin", "tabla_tin_ajaysm.wav"),
    bol(
        KeyEvent.KEYCODE_L, "L", "tun", "Tun", "Tun", "tabla_tun.wav",
        alternates = listOf("tabla_tun2.wav", "tabla_tun_ajaysm.wav"),
    ),
    bol(
        KeyEvent.KEYCODE_G, "G", "dha", "Dha", "Dha", "tabla_dha.wav",
        alternates = listOf(
            "tabla_dha_ajaysm.wav",
            "round-robin/tabla_dha_rr2.wav",
            "round-robin/tabla_dha_rr3.wav",
        ),
    ),
    bol(
        KeyEvent.KEYCODE_H, "H", "dhin", "Dhin", "Dhin", "tabla_dhin_ajaysm.wav",
        alternates = listOf(
            "tabla_dhin.wav",
            "round-robin/tabla_dhin_rr2.wav",
            "round-robin/tabla_dhin_rr3.wav",
        ),
    ),
    bol(
        KeyEvent.KEYCODE_U, "U", "te", "Te", "Te", "tabla_te.wav",
        alternates = listOf("tabla_te2.wav", "tabla_te_m.wav", "tabla_te_ne.wav"),
    ),
    bol(
        KeyEvent.KEYCODE_I, "I", "re", "Re", "Re", "tabla_re.wav",
        alternates = listOf("tabla_re_ajaysm.wav"),
    ),
    bol(KeyEvent.KEYCODE_O, "O", "tita", "TiTa", "TiTa", "tabla_tit_ajaysm.wav"),
)

/**
 * Left-handed mirror, generated from the same stroke data (docs/04 5.2):
 * Ge F->J, Ke D->K, Na J->F, Tin K->D, Tun L->S, Dha G->H, Dhin H->G,
 * Te U->R, Re I->E, TiTa O->W. Space bend unchanged.
 */
private val TABLA_MIRROR: Map<Int, Pair<Int, String>> = mapOf(
    KeyEvent.KEYCODE_F to (KeyEvent.KEYCODE_J to "J"),
    KeyEvent.KEYCODE_D to (KeyEvent.KEYCODE_K to "K"),
    KeyEvent.KEYCODE_J to (KeyEvent.KEYCODE_F to "F"),
    KeyEvent.KEYCODE_K to (KeyEvent.KEYCODE_D to "D"),
    KeyEvent.KEYCODE_L to (KeyEvent.KEYCODE_S to "S"),
    KeyEvent.KEYCODE_G to (KeyEvent.KEYCODE_H to "H"),
    KeyEvent.KEYCODE_H to (KeyEvent.KEYCODE_G to "G"),
    KeyEvent.KEYCODE_U to (KeyEvent.KEYCODE_R to "R"),
    KeyEvent.KEYCODE_I to (KeyEvent.KEYCODE_E to "E"),
    KeyEvent.KEYCODE_O to (KeyEvent.KEYCODE_W to "W"),
)

private fun tablaKeysLeftHanded(): List<PlayableKey> =
    tablaKeysRightHanded().map { key ->
        val (code, label) = TABLA_MIRROR.getValue(key.keyCode)
        key.copy(keyCode = code, keyLabel = label)
    }

val TablaDefinition = InstrumentDefinition(
    number = 2,
    id = "tabla",
    name = "Tabla",
    folder = "tabla",
    category = InstrumentCategory.PERCUSSION,
    description = "Bayan under the left hand, dayan under the right. Space bends the bayan.",
    keys = tablaKeysRightHanded(),
    leftHandedKeys = tablaKeysLeftHanded(),
    spaceLabel = "Bayan bend",
    helpText = "Tabla. F Ge, D Ke, J Na, K Tin, L Tun. G Dha, H Dhin. " +
        "U Te, I Re, O TiTa. Space bends the bayan. Backspace twice exits",
    tempoAnswer = "Tabla tempo is set in Setup", // live answer built by Alt info
    latchable = false,
    sampleFiles = tablaKeysRightHanded().flatMap { it.allBolSamples }.distinct(),
    maxVoices = 16,
)

// --- Guitar (docs/04 Section 5.3) ---------------------------------------

private fun chordArm(
    keyCode: Int, keyLabel: String, degree: String, rootOffset: Int, quality: ChordQuality,
) = PlayableKey(
    keyCode = keyCode, keyLabel = keyLabel,
    id = "chord_" + degree.replace("°", "dim").replace("b", "flat"),
    label = degree, spokenLabel = "Chord $degree",
    chordDegree = degree, chordRootOffset = rootOffset, chordQuality = quality,
)

private fun strumKey(keyCode: Int, keyLabel: String, id: String, label: String, strum: String) =
    PlayableKey(keyCode, keyLabel, id, label, label, strum = strum)

/**
 * Chord keys relative to the current root; tonic I on the F bump.
 * A vi, S V, D IV, F I, Q vii°, W bVII, E iii, R ii.
 * Strums: J down, K up, L arpeggio, ; muted. Chord I armed by default.
 */
private fun guitarKeys(): List<PlayableKey> = listOf(
    chordArm(KeyEvent.KEYCODE_A, "A", "vi", 9, ChordQuality.MINOR),
    chordArm(KeyEvent.KEYCODE_S, "S", "V", 7, ChordQuality.MAJOR),
    chordArm(KeyEvent.KEYCODE_D, "D", "IV", 5, ChordQuality.MAJOR),
    chordArm(KeyEvent.KEYCODE_F, "F", "I", 0, ChordQuality.MAJOR),
    chordArm(KeyEvent.KEYCODE_Q, "Q", "vii°", 11, ChordQuality.DIMINISHED),
    chordArm(KeyEvent.KEYCODE_W, "W", "bVII", -2, ChordQuality.MAJOR),
    chordArm(KeyEvent.KEYCODE_E, "E", "iii", 4, ChordQuality.MINOR),
    chordArm(KeyEvent.KEYCODE_R, "R", "ii", 2, ChordQuality.MINOR),
    strumKey(KeyEvent.KEYCODE_J, "J", "strum_down", "Downstroke", "down"),
    strumKey(KeyEvent.KEYCODE_K, "K", "strum_up", "Upstroke", "up"),
    strumKey(KeyEvent.KEYCODE_L, "L", "strum_arpeggio", "Arpeggio", "arpeggio"),
    strumKey(KeyEvent.KEYCODE_SEMICOLON, ";", "strum_muted", "Muted strum", "muted"),
)

val GuitarDefinition = InstrumentDefinition(
    number = 4,
    id = "guitar",
    name = "Guitar",
    folder = "guitar",
    category = InstrumentCategory.CHORD_STRUM,
    description = "Chord keys arm a chord silently, J K L semicolon strum it. Space lets it ring.",
    keys = guitarKeys(),
    spaceLabel = "Let ring",
    helpText = "Guitar. A S D F arm chords vi, V, IV, I. Q W E R arm vii diminished, flat VII, iii, ii. " +
        "J downstroke, K upstroke, L arpeggio, semicolon muted strum. Space let ring. Backspace twice exits",
    tempoAnswer = "Tempo is not used in Guitar",
    latchable = true,
    // Bundled single notes guitar_D2.ogg .. guitar_D5.ogg; strums voice these.
    sampleFiles = noteFiles("guitar_", 38, 74),
    lowestSampleMidi = 38,
    highestSampleMidi = 74,
    noteFilePrefix = "guitar_",
    maxVoices = 12,
)
