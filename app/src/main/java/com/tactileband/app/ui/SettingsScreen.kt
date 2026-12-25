package com.tactileband.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private enum class ResetKind { INSTRUMENT_SETUPS, ALL_SETTINGS }

/**
 * Settings: locked groups Audio, Accessibility, Keyboard, Play and
 * Instruments, General, in exact item order. Every change applies and saves
 * immediately via [onSettingsChange]; there is no Save button.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSettingsChange: (SettingsUiState) -> Unit,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onShowOnboardingAgain: () -> Unit,
    onResetInstrumentSetups: () -> Unit,
    onResetAllSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onMasterVolumePreview: () -> Unit = {},
) {
    var pendingReset by remember { mutableStateOf<ResetKind?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(title = "Settings", onBack = onBack, onMenuClick = onMenuClick)
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            // Group 1 — Audio
            SectionHeading("Audio", Modifier.padding(horizontal = 16.dp))
            VolumeSliderRow(
                label = "Master Volume",
                description = "Overall playing volume",
                valuePercent = state.masterVolume,
                onValueChange = { onSettingsChange(state.copy(masterVolume = it)) },
                onValueChangeFinished = onMasterVolumePreview,
            )
            SwitchRow(
                label = "Mute Welcome Chord",
                description = "Silence the chord on the opening screen",
                checked = state.muteWelcomeChord,
                onCheckedChange = { onSettingsChange(state.copy(muteWelcomeChord = it)) },
            )
            SwitchRow(
                label = "Low-Latency Mode",
                description = if (state.lowLatencyAvailable) {
                    "Reduce delay between key press and sound"
                } else {
                    "Reduce delay between key press and sound. Not available on this device"
                },
                checked = state.lowLatencyMode && state.lowLatencyAvailable,
                enabled = state.lowLatencyAvailable,
                onCheckedChange = { onSettingsChange(state.copy(lowLatencyMode = it)) },
            )
            SwitchRow(
                label = "Wired Headphones Warning",
                description = "Warn when Bluetooth audio may add delay",
                checked = state.wiredHeadphonesWarning,
                onCheckedChange = { onSettingsChange(state.copy(wiredHeadphonesWarning = it)) },
            )
            if (state.bluetoothAudioConnected && state.wiredHeadphonesWarning) {
                Text(
                    text = "⚠ Bluetooth audio connected. Delay is possible; wired headphones are recommended.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            TactileDivider(Modifier.padding(top = 8.dp))

            // Group 2 — Accessibility
            SectionHeading("Accessibility", Modifier.padding(horizontal = 16.dp))
            SwitchRow(
                "Large Text", "Make text larger throughout the app", state.largeText,
                { onSettingsChange(state.copy(largeText = it)) },
            )
            SwitchRow(
                "High Contrast", "Stronger text and border contrast", state.highContrast,
                { onSettingsChange(state.copy(highContrast = it)) },
            )
            SwitchRow(
                "Reduce Motion", "Reduce screen animation", state.reduceMotion,
                { onSettingsChange(state.copy(reduceMotion = it)) },
            )
            SwitchRow(
                "Vibration Feedback", "Vibrate briefly for keys, latch, and stop",
                state.vibrationFeedback,
                { onSettingsChange(state.copy(vibrationFeedback = it)) },
            )
            SwitchRow(
                "Focus Highlight", "Show a strong outline on the focused item",
                state.focusHighlight,
                { onSettingsChange(state.copy(focusHighlight = it)) },
            )
            SwitchRow(
                "Keep Screen Awake in Play Mode",
                "Prevent the screen turning off while playing",
                state.keepScreenAwakeInPlayMode,
                { onSettingsChange(state.copy(keepScreenAwakeInPlayMode = it)) },
            )
            TactileDivider(Modifier.padding(top = 8.dp))

            // Group 3 — Keyboard
            SectionHeading("Keyboard", Modifier.padding(horizontal = 16.dp))
            SwitchRow(
                label = "Alt Shortcuts",
                description = "Alt shortcuts in Play Mode: Alt+I, Alt+S, Alt+O, Alt+T, Alt+L, Alt+R, Alt+H",
                checked = state.altShortcuts,
                onCheckedChange = { onSettingsChange(state.copy(altShortcuts = it)) },
                extraSpokenNote = if (!state.altShortcuts) {
                    "Backspace stops all sound. Backspace twice exits Play Mode"
                } else {
                    null
                },
            )
            if (!state.altShortcuts) {
                Text(
                    text = "Backspace stops all sound. Backspace twice exits Play Mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            SwitchRow(
                "Key Repeat", "Repeat notes while a key is held", state.keyRepeat,
                { onSettingsChange(state.copy(keyRepeat = it)) },
            )
            SwitchRow(
                "Announce Pressed Keys in Keyboard Check",
                "Speak each key during Keyboard Check only",
                state.announcePressedKeysInKeyboardCheck,
                { onSettingsChange(state.copy(announcePressedKeysInKeyboardCheck = it)) },
            )
            TactileDivider(Modifier.padding(top = 8.dp))

            // Group 4 — Play and Instruments
            SectionHeading("Play and Instruments", Modifier.padding(horizontal = 16.dp))
            SwitchRow(
                "Left-Handed Tabla", "Swap tabla sides for left-handed playing",
                state.leftHandedTabla,
                { onSettingsChange(state.copy(leftHandedTabla = it)) },
            )
            SwitchRow(
                "Latch Mode", "Notes continue after key or touch release", state.latchMode,
                { onSettingsChange(state.copy(latchMode = it)) },
            )
            OptionSelector(
                label = "Touch Sensitivity",
                description = "How firmly touch keys and pads respond",
                options = TouchSensitivity.entries,
                selected = state.touchSensitivity,
                optionLabel = { it.label },
                onSelected = { onSettingsChange(state.copy(touchSensitivity = it)) },
            )
            ActionRow(
                label = "Reset Instrument Setups",
                description = "Restore all four instrument setups to defaults",
                onClick = { pendingReset = ResetKind.INSTRUMENT_SETUPS },
            )
            TactileDivider(Modifier.padding(top = 8.dp))

            // Group 5 — General
            SectionHeading("General", Modifier.padding(horizontal = 16.dp))
            ActionRow(
                label = "Show Onboarding Again",
                description = "Replay the three welcome pages",
                onClick = onShowOnboardingAgain,
            )
            ActionRow(
                label = "Reset All Settings",
                description = "Restore every setting on this screen to defaults",
                onClick = { pendingReset = ResetKind.ALL_SETTINGS },
                destructive = true,
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    when (pendingReset) {
        ResetKind.INSTRUMENT_SETUPS -> ResetConfirmationDialog(
            title = "Reset Instrument Setups?",
            body = "Harmonium, Tabla, Piano, and Guitar setups will return to defaults. Settings will not change.",
            confirmLabel = "Reset",
            onCancel = { pendingReset = null },
            onConfirm = {
                pendingReset = null
                onResetInstrumentSetups()
            },
        )
        ResetKind.ALL_SETTINGS -> ResetConfirmationDialog(
            title = "Reset All Settings?",
            body = "Every setting on this screen will return to its default. Instrument setups will not change.",
            confirmLabel = "Reset All",
            onCancel = { pendingReset = null },
            onConfirm = {
                pendingReset = null
                onResetAllSettings()
            },
        )
        null -> Unit
    }
}

@Composable
private fun ResetConfirmationDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = MinTouchTarget)
                    .semantics { contentDescription = "$confirmLabel, $body" },
            ) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.heightIn(min = MinTouchTarget),
            ) { Text("Cancel") }
        },
    )
}
