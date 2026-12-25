package com.tactileband.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Play Mode. Exit Play Mode is always top-right (56dp), Stop All Sound is
 * always full-width above the bottom status line, and the status line is at
 * the very bottom. This screen never announces anything by itself: status
 * updates silently, and speech happens only through screen-reader focus or
 * the parent's explicit Alt+T handling. No drawer is available here.
 *
 * Touch: press starts a note ([onKeyDown]), release ends it ([onKeyUp]).
 * Screen-reader double-tap activation calls [onKeyActivate], which the parent
 * plays as a full-length note, or toggles the latch when Latch Mode is on.
 */
@Composable
fun PlayModeScreen(
    state: PlayModeUiState,
    onKeyDown: (String) -> Unit,
    onKeyUp: (String) -> Unit,
    onKeyActivate: (String) -> Unit,
    onExitPlayMode: () -> Unit,
    onStopAllSound: () -> Unit,
    onToggleLatch: () -> Unit,
    modifier: Modifier = Modifier,
    onOctaveDown: () -> Unit = {},
    onOctaveUp: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val instrument = state.instrument
    Column(modifier = modifier.fillMaxSize()) {
        // Top bar: instrument heading left, Exit always top-right.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = instrument.displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            OutlinedButton(
                onClick = onExitPlayMode,
                modifier = Modifier
                    .heightIn(min = PrimaryActionHeight)
                    .widthIn(min = MinTouchTarget)
                    .semantics {
                        contentDescription =
                            "Exit Play Mode, return to ${instrument.displayName} setup"
                    },
            ) { Text("✕ Exit Play Mode") }
        }

        if (state.errorMessage != null) {
            PlayErrorPanel(
                instrument = instrument,
                message = state.errorMessage,
                onRetry = onRetry,
                onExitPlayMode = onExitPlayMode,
                modifier = Modifier.weight(1f),
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                when (state.layout) {
                    PlayLayout.KEYBOARD_STRIP -> KeyboardStrip(
                        keys = state.keys,
                        onKeyDown = onKeyDown,
                        onKeyUp = onKeyUp,
                        onKeyActivate = onKeyActivate,
                    )
                    PlayLayout.PAD_GRID -> PadGrid(
                        keys = state.keys,
                        onKeyDown = onKeyDown,
                        onKeyUp = onKeyUp,
                        onKeyActivate = onKeyActivate,
                    )
                    PlayLayout.STRING_ROWS -> StringRows(
                        keys = state.keys,
                        onKeyDown = onKeyDown,
                        onKeyUp = onKeyUp,
                        onKeyActivate = onKeyActivate,
                    )
                }
            }
        }

        if (state.rangeLabel != null && state.errorMessage == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOctaveDown,
                    enabled = state.canOctaveDown,
                    modifier = Modifier
                        .heightIn(min = MinTouchTarget)
                        .semantics {
                            contentDescription = "Octave Down" +
                                if (!state.canOctaveDown) ", unavailable, lowest octave" else ""
                        },
                ) { Text("− Octave Down") }
                Text(
                    text = state.rangeLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = onOctaveUp,
                    enabled = state.canOctaveUp,
                    modifier = Modifier
                        .heightIn(min = MinTouchTarget)
                        .semantics {
                            contentDescription = "Octave Up" +
                                if (!state.canOctaveUp) ", unavailable, highest octave" else ""
                        },
                ) { Text("Octave Up +") }
            }
        }

        // Latch row: indicator text and toggle are the same row.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (state.latchMode) "Latch Mode: On" else "Latch Mode: Off",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onToggleLatch,
                modifier = Modifier
                    .heightIn(min = MinTouchTarget)
                    .semantics {
                        contentDescription = "Latch Mode, notes continue after release"
                        role = Role.Switch
                        stateDescription = if (state.latchMode) "On" else "Off"
                    },
            ) {
                Text(if (state.latchMode) "✓ Latch Mode On" else "Latch Mode Off")
            }
        }

        Button(
            onClick = onStopAllSound,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PrimaryActionHeight)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics {
                    contentDescription = "Stop All Sound, stops every playing and latched note"
                },
        ) {
            Text(
                text = "■ Stop All Sound",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        // Bottom status line: silent updates only, focusable on request.
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = state.statusLine,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics {
                        contentDescription = state.statusLine.replace(" · ", ", ")
                    },
            )
        }
    }
}

@Composable
private fun PlayErrorPanel(
    instrument: Instrument,
    message: String,
    onRetry: () -> Unit,
    onExitPlayMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Sound stopped",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.dp))
        BodyText(
            message.ifBlank {
                "The ${instrument.displayName} sound stopped unexpectedly. Your setup is saved."
            },
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PrimaryActionHeight),
        ) { Text("Retry") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onExitPlayMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PrimaryActionHeight)
                .semantics {
                    contentDescription =
                        "Exit Play Mode, return to ${instrument.displayName} setup"
                },
        ) { Text("Exit Play Mode") }
    }
}

/** Harmonium / piano strip. Keys are at least 56dp wide and scroll sideways. */
@Composable
private fun KeyboardStrip(
    keys: List<PlayKeyUiState>,
    onKeyDown: (String) -> Unit,
    onKeyUp: (String) -> Unit,
    onKeyActivate: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        keys.forEach { key ->
            PlayKey(
                key = key,
                onKeyDown = onKeyDown,
                onKeyUp = onKeyUp,
                onKeyActivate = onKeyActivate,
                modifier = Modifier
                    .width(56.dp)
                    .height(if (key.isShortKey) 180.dp else 260.dp),
            )
        }
    }
}

/** Tabla pads / guitar chord pads: two rows of four, large targets. */
@Composable
private fun PadGrid(
    keys: List<PlayKeyUiState>,
    onKeyDown: (String) -> Unit,
    onKeyUp: (String) -> Unit,
    onKeyActivate: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        keys.chunked(4).forEach { rowKeys ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowKeys.forEach { key ->
                    PlayKey(
                        key = key,
                        onKeyDown = onKeyDown,
                        onKeyUp = onKeyUp,
                        onKeyActivate = onKeyActivate,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .widthIn(min = MinTouchTarget),
                    )
                }
            }
        }
    }
}

/** Guitar strings: full-width rows, at least 56dp high. */
@Composable
private fun StringRows(
    keys: List<PlayKeyUiState>,
    onKeyDown: (String) -> Unit,
    onKeyUp: (String) -> Unit,
    onKeyActivate: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        keys.forEach { key ->
            PlayKey(
                key = key,
                onKeyDown = onKeyDown,
                onKeyUp = onKeyUp,
                onKeyActivate = onKeyActivate,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = PrimaryActionHeight),
            )
        }
    }
}

@Composable
private fun PlayKey(
    key: PlayKeyUiState,
    onKeyDown: (String) -> Unit,
    onKeyUp: (String) -> Unit,
    onKeyActivate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    val container = when {
        key.isActive -> MaterialTheme.colorScheme.primary
        key.isLatched -> MaterialTheme.colorScheme.primaryContainer
        key.isShortKey -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val content = when {
        key.isActive -> MaterialTheme.colorScheme.onPrimary
        key.isLatched -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(container)
            .border(
                width = if (key.isLatched || key.isActive) 3.dp else 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = shape,
            )
            .pointerInput(key.id) {
                detectTapGestures(
                    onPress = {
                        onKeyDown(key.id)
                        tryAwaitRelease()
                        onKeyUp(key.id)
                    },
                )
            }
            .semantics(mergeDescendants = true) {
                contentDescription = key.contentDescription
                role = Role.Button
                stateDescription = when {
                    key.isLatched -> "Latched"
                    key.isActive -> "Playing"
                    else -> "Not playing"
                }
                onClick(label = "Play ${key.label}") {
                    onKeyActivate(key.id)
                    true
                }
            }
            .padding(6.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (key.isLatched) {
                Text(
                    text = "● Latched",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = content,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = key.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content,
                textAlign = TextAlign.Center,
            )
            if (key.keyboardKey != null) {
                Text(
                    text = "· ${key.keyboardKey}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
