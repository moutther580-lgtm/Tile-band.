package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val NOTE_NAMES = listOf(
    "C", "C sharp", "D", "D sharp", "E", "F",
    "F sharp", "G", "G sharp", "A", "A sharp", "B",
)

/**
 * Instrument Setup for one instrument. No navigation drawer button here
 * (Home screen only). Changes save immediately via [onSetupChange].
 */
@Composable
fun SetupScreen(
    state: InstrumentSetupUiState,
    onSetupChange: (InstrumentSetupUiState) -> Unit,
    onStartPlaying: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenKeyboardCheck: () -> Unit = {},
    onOpenKeyGuide: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val instrument = state.instrument
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TactileTopBar(
            title = "${instrument.displayName} Setup",
            onBack = onBack,
            backContentDescription = "Back to Home",
        )
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            if (state.audioRouteMessage != null) {
                NoticeCard(
                    text = state.audioRouteMessage,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            when (instrument) {
                Instrument.HARMONIUM -> HarmoniumControls(state, onSetupChange)
                Instrument.TABLA -> TablaControls(state, onSetupChange)
                Instrument.PIANO -> PianoControls(state, onSetupChange)
                Instrument.GUITAR -> GuitarControls(state, onSetupChange)
            }
            TactileDivider(Modifier.padding(vertical = 8.dp))
            VolumeSliderRow(
                label = "${instrument.displayName} Volume",
                description = "Volume for ${instrument.displayName} only",
                valuePercent = state.instrumentVolume,
                onValueChange = { onSetupChange(state.copy(instrumentVolume = it)) },
            )
            SwitchRow(
                label = "Latch Mode",
                description = when (instrument) {
                    Instrument.TABLA ->
                        "Notes continue after release. Latch holds ringing bols such as Tun and Ge"
                    Instrument.PIANO ->
                        "Notes continue after release. Latch works like holding the sustain pedal"
                    Instrument.GUITAR ->
                        "Notes continue after release. Latch lets chords ring after release"
                    Instrument.HARMONIUM -> "Notes continue after release"
                },
                checked = state.latchMode,
                onCheckedChange = { onSetupChange(state.copy(latchMode = it)) },
            )
            TactileDivider(Modifier.padding(vertical = 8.dp))
            SectionHeading(
                text = "Background Companion",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            SwitchRow(
                label = "Tanpura Drone",
                description = "Plays a soft Sa-Pa tanpura loop tuned to your selected root note",
                checked = state.drone,
                onCheckedChange = { onSetupChange(state.copy(drone = it)) },
            )
            if (state.drone) {
                OptionSelector(
                    label = "Tanpura Tuning",
                    description = "Choose Pa-Sa or Ma-Sa real acoustic tanpura drone",
                    options = TanpuraTuningOption.entries,
                    selected = state.tanpuraTuning,
                    optionLabel = { it.label },
                    onSelected = { onSetupChange(state.copy(tanpuraTuning = it)) },
                )
                VolumeSliderRow(
                    label = "Tanpura Volume",
                    description = "Separate volume for the background tanpura drone",
                    valuePercent = state.tanpuraVolume,
                    onValueChange = { onSetupChange(state.copy(tanpuraVolume = it)) },
                )
            }
            OptionSelector(
                label = "Tabla Loop",
                description = "Background rhythmic loop for practice and riyaz",
                options = TablaLoopOption.entries,
                selected = state.tablaLoop,
                optionLabel = { it.label },
                onSelected = { onSetupChange(state.copy(tablaLoop = it)) },
            )
            if (state.tablaLoop != TablaLoopOption.OFF) {
                VolumeSliderRow(
                    label = "Tabla Loop Volume",
                    description = "Separate volume for the background tabla loop",
                    valuePercent = state.tablaLoopVolume,
                    onValueChange = { onSetupChange(state.copy(tablaLoopVolume = it)) },
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenKeyboardCheck,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Open Keyboard Check" },
                ) { Text("Keyboard Check") }
                OutlinedButton(
                    onClick = onOpenKeyGuide,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Open Key Guide" },
                ) { Text("Key Guide") }
            }
            Text(
                text = state.savedMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            when (state.loadState) {
                LoadState.LOADING -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Loading ${instrument.displayName} sounds"
                            liveRegion = LiveRegionMode.Polite
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Loading ${instrument.displayName} sounds",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                LoadState.ERROR -> SetupErrorPanel(
                    heading = "Sound could not load",
                    body = "Some ${instrument.displayName} sounds did not load. " +
                        "Tap Retry to try again, or go back and choose another instrument.",
                    onRetry = onRetry,
                    onBackToHome = onBack,
                )
                LoadState.NO_AUDIO -> SetupErrorPanel(
                    heading = "No sound output",
                    body = "Connect headphones or a speaker, then try again.",
                    onRetry = onRetry,
                    onBackToHome = onBack,
                )
                LoadState.READY -> Unit
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = onStartPlaying,
                enabled = state.loadState == LoadState.READY,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = PrimaryActionHeight)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics {
                        contentDescription = when (state.loadState) {
                            LoadState.READY -> "Start Playing ${instrument.displayName}"
                            LoadState.LOADING ->
                                "Start Playing ${instrument.displayName}, sounds loading, please wait"
                            LoadState.ERROR, LoadState.NO_AUDIO ->
                                "Start Playing ${instrument.displayName}, unavailable, " +
                                    "sound failed to load, use Retry above"
                        }
                    },
            ) {
                Text(
                    text = "Start Playing",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SetupErrorPanel(
    heading: String,
    body: String,
    onRetry: () -> Unit,
    onBackToHome: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.semantics {
                    heading()
                    contentDescription = heading
                    liveRegion = LiveRegionMode.Assertive
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = PrimaryActionHeight),
                ) { Text("Retry") }
                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .semantics { contentDescription = "Back to Home" },
                ) { Text("Back to Home") }
            }
        }
    }
}

@Composable
private fun NoteStepper(
    label: String,
    description: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val normalized = value.replace("#", " sharp")
    val index = NOTE_NAMES.indexOf(normalized).coerceAtLeast(0)
    StepperRow(
        label = label,
        description = description,
        valueLabel = NOTE_NAMES[index],
        canDecrease = index > 0,
        canIncrease = index < NOTE_NAMES.lastIndex,
        onDecrease = { onValueChange(NOTE_NAMES[index - 1]) },
        onIncrease = { onValueChange(NOTE_NAMES[index + 1]) },
    )
}

@Composable
private fun HarmoniumControls(
    state: InstrumentSetupUiState,
    onChange: (InstrumentSetupUiState) -> Unit,
) {
    NoteStepper(
        label = "Base Note, Sa",
        description = "The note Sa is tuned to",
        value = state.baseNoteSa,
        onValueChange = { onChange(state.copy(baseNoteSa = it)) },
    )
    OptionSelector(
        label = "Octave",
        description = "Which octave the keys play",
        options = OctaveRange.entries,
        selected = state.octave,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(octave = it)) },
    )
    OptionSelector(
        label = "Bellows Sustain",
        description = "How long notes ring after release",
        options = RingLength.entries,
        selected = state.bellowsSustain,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(bellowsSustain = it)) },
    )
    SwitchRow(
        label = "Harmonium Coupler",
        description = "Adds a subtle upper-octave reed layer for a fuller tone",
        checked = state.coupler,
        onCheckedChange = { onChange(state.copy(coupler = it)) },
    )
    ReverbSelector(state, onChange)
}

@Composable
private fun TablaControls(
    state: InstrumentSetupUiState,
    onChange: (InstrumentSetupUiState) -> Unit,
) {
    SwitchRow(
        label = "Left-Handed Tabla",
        description = "Swap tabla sides for left-handed playing",
        checked = state.leftHandedTabla,
        onCheckedChange = { onChange(state.copy(leftHandedTabla = it)) },
    )
    val layoutSummary = if (state.leftHandedTabla) {
        "Left-handed layout active. Left hand plays dayan (D Tin, F Na, S Tun, R Te, E Re, W TiTa). Right hand plays bayan (J Ge, K Ke). Combined: G Dhin, H Dha."
    } else {
        "Right-handed layout active. Left hand plays bayan (D Ke, F Ge). Right hand plays dayan (J Na, K Tin, L Tun, U Te, I Re, O TiTa). Combined: G Dha, H Dhin."
    }
    NoticeCard(
        text = layoutSummary,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = layoutSummary },
    )
    NoteStepper(
        label = "Tuning, Dayan Pitch",
        description = "Pitch of the dayan drum",
        value = state.tablaTuning,
        onValueChange = { onChange(state.copy(tablaTuning = it)) },
    )
    ReverbSelector(state, onChange)
}

@Composable
private fun PianoControls(
    state: InstrumentSetupUiState,
    onChange: (InstrumentSetupUiState) -> Unit,
) {
    OptionSelector(
        label = "Octave",
        description = when (state.octave) {
            OctaveRange.LOWER -> "Lower, C3 to C4"
            OctaveRange.MIDDLE -> "Middle, C4 to C5"
            OctaveRange.HIGHER -> "Higher, C5 to C6"
        },
        options = OctaveRange.entries,
        selected = state.octave,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(octave = it)) },
    )
    OptionSelector(
        label = "Sustain",
        description = "How long notes ring after release",
        options = RingLength.entries,
        selected = state.pianoSustain,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(pianoSustain = it)) },
    )
    OptionSelector(
        label = "Touch Response",
        description = "How touch strength affects loudness",
        options = TouchResponse.entries,
        selected = state.touchResponse,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(touchResponse = it)) },
    )
    ReverbSelector(state, onChange)
}

@Composable
private fun GuitarControls(
    state: InstrumentSetupUiState,
    onChange: (InstrumentSetupUiState) -> Unit,
) {
    OptionSelector(
        label = "Play Style",
        description = "Play single strings or ready-made chords",
        options = GuitarPlayStyle.entries,
        selected = state.guitarPlayStyle,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(guitarPlayStyle = it)) },
    )
    OptionSelector(
        label = "Tuning",
        description = "Guitar tuning",
        options = GuitarTuning.entries,
        selected = state.guitarTuning,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(guitarTuning = it)) },
    )
    StepperRow(
        label = "Capo position",
        description = "Capo raises the pitch of every string and chord",
        valueLabel = if (state.capo == 0) "None" else state.capo.toString(),
        canDecrease = state.capo > 0,
        canIncrease = state.capo < 5,
        onDecrease = { onChange(state.copy(capo = state.capo - 1)) },
        onIncrease = { onChange(state.copy(capo = state.capo + 1)) },
    )
    OptionSelector(
        label = "Strum Direction",
        description = "Direction for chord pads",
        options = StrumDirection.entries,
        selected = state.strumDirection,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(strumDirection = it)) },
    )
    ReverbSelector(state, onChange)
}

@Composable
private fun ReverbSelector(
    state: InstrumentSetupUiState,
    onChange: (InstrumentSetupUiState) -> Unit,
) {
    OptionSelector(
        label = "Reverb",
        description = "Room echo added to the sound",
        options = ReverbAmount.entries,
        selected = state.reverb,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(reverb = it)) },
    )
}
