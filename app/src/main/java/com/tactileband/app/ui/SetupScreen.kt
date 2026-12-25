package com.tactileband.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
 * Instrument Setup for one instrument. Changes save immediately through
 * [onSetupChange]. Start Playing is full-width, at least 56dp high, pinned at
 * the bottom and last in focus order. Touch Mode and Bluetooth warnings never
 * block it; loading / load failure / no audio output disable it with a spoken
 * reason and offer Retry and Back to Home.
 */
@Composable
fun SetupScreen(
    state: InstrumentSetupUiState,
    onSetupChange: (InstrumentSetupUiState) -> Unit,
    onStartPlaying: () -> Unit,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
) {
    val instrument = state.instrument
    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(
            title = "${instrument.displayName} Setup",
            onBack = onBack,
            backContentDescription = "Back to Home",
            onMenuClick = onMenuClick,
        )
        KeyboardStatusLine(status = state.keyboardStatus)
        if (state.audioRouteMessage != null) {
            Text(
                text = state.audioRouteMessage,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            when (instrument) {
                Instrument.HARMONIUM -> HarmoniumControls(state, onSetupChange)
                Instrument.TABLA -> TablaControls(state, onSetupChange)
                Instrument.PIANO -> PianoControls(state, onSetupChange)
                Instrument.GUITAR -> GuitarControls(state, onSetupChange)
            }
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
            Text(
                text = state.savedMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when (state.loadState) {
                LoadState.LOADING -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Loading ${instrument.displayName} sounds"
                            liveRegion = LiveRegionMode.Polite
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading ${instrument.displayName} sounds",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
                LoadState.ERROR -> SetupErrorPanel(
                    heading = "Sound could not load",
                    body = "The ${instrument.displayName} sounds did not load. " +
                        "Check your volume and try again, or choose another instrument.",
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
        Button(
            onClick = onStartPlaying,
            enabled = state.loadState == LoadState.READY,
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

@Composable
private fun SetupErrorPanel(
    heading: String,
    body: String,
    onRetry: () -> Unit,
    onBackToHome: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "⚠ $heading",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics {
                    heading()
                    contentDescription = heading
                    liveRegion = LiveRegionMode.Assertive
                },
            )
            Spacer(Modifier.height(8.dp))
            BodyText(body)
            Spacer(Modifier.height(12.dp))
            Row {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = PrimaryActionHeight),
                ) { Text("Retry") }
                Spacer(Modifier.padding(horizontal = 8.dp))
                OutlinedButton(
                    onClick = onBackToHome,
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
    val index = NOTE_NAMES.indexOf(value).coerceAtLeast(0)
    StepperRow(
        label = label,
        description = description,
        valueLabel = value,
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
    SwitchRow(
        label = "Drone",
        description = "Sa drone while playing",
        checked = state.drone,
        onCheckedChange = { onChange(state.copy(drone = it)) },
    )
    OptionSelector(
        label = "Bellows Sustain",
        description = "How long notes ring after release",
        options = RingLength.entries,
        selected = state.bellowsSustain,
        optionLabel = { it.label },
        onSelected = { onChange(state.copy(bellowsSustain = it)) },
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
    if (state.leftHandedTabla) {
        Text(
            text = "Dayan moves to the left hand keys A S D F. Bayan moves to J K L semicolon.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
    NoteStepper(
        label = "Tuning, Dayan Pitch",
        description = "Pitch of the dayan drum",
        value = state.tablaTuning,
        onValueChange = { onChange(state.copy(tablaTuning = it)) },
    )
    val layoutSummary = if (state.leftHandedTabla) {
        "Pad layout, left-handed. Left hand: Na, Tin, Tun, Ti. Right hand: Ka, Ke, Ge, Ghe."
    } else {
        "Pad layout, right-handed. Left hand: Ka, Ke, Ge, Ghe. Right hand: Na, Tin, Tun, Ti."
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = layoutSummary },
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Pad Layout Preview",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(text = layoutSummary, style = MaterialTheme.typography.bodyMedium)
        }
    }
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
