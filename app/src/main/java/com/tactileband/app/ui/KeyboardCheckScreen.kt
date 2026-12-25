package com.tactileband.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Keyboard Check. Physical key events are captured by the parent, which feeds
 * [KeyboardCheckUiState] back in. On-screen caps are readable status elements,
 * not buttons, because pressing them is not the test.
 */
@Composable
fun KeyboardCheckScreen(
    state: KeyboardCheckUiState,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onContinueInTouchMode: () -> Unit = onDone,
) {
    val testedCount = HOME_ROW_KEYS.count { it in state.testedKeys }
    val disconnected = state.keyboardStatus == KeyboardStatus.TOUCH_MODE

    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(title = "Keyboard Check", onBack = onBack, onMenuClick = onMenuClick)
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (disconnected && testedCount == 0) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "No keyboard connected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(Modifier.height(8.dp))
                        BodyText(
                            "Connect a Bluetooth or USB keyboard, then press a key. " +
                                "You can also play by touch without a keyboard.",
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onContinueInTouchMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = PrimaryActionHeight),
                        ) { Text("Continue in Touch Mode") }
                    }
                }
                Spacer(Modifier.height(16.dp))
            } else {
                BodyText(
                    "Press A S D F and J K L semicolon on your keyboard. " +
                        "Each key lights up here when it works.",
                )
                if (disconnected) {
                    Text(
                        text = "Keyboard disconnected. Tested results are kept.",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // Eight key caps in home-row order, two rows of four.
            HOME_ROW_KEYS.chunked(4).forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowKeys.forEach { key ->
                        KeyCap(
                            key = key,
                            tested = key in state.testedKeys,
                            pressedNow = key in state.pressedKeys,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            val lastKey = state.lastKeyPressed
            Text(
                text = "Last key pressed: ${lastKey ?: "None"}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .padding(vertical = 8.dp)
                    .semantics {
                        contentDescription = if (lastKey == null) {
                            "Last key pressed, none yet"
                        } else {
                            "Last key pressed, $lastKey"
                        }
                    },
            )
            Text(
                text = "Tested $testedCount of 8 keys",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .padding(vertical = 4.dp),
            )
            if (testedCount == 8) {
                Text(
                    text = "All home-row keys are working. You are ready to play.",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Clear, reset tested keys" },
                ) { Text("Clear") }
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = PrimaryActionHeight)
                        .semantics { contentDescription = "Done, return to previous screen" },
                ) { Text("Done") }
            }
            Spacer(Modifier.height(16.dp))
            BodyText(
                "Backspace stops sound. Backspace twice exits Play Mode. " +
                    "Full shortcuts are in Key Guide (ASDF - JKL;).",
            )
        }
    }
}

@Composable
private fun KeyCap(
    key: String,
    tested: Boolean,
    pressedNow: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    val spokenKey = if (key == ";") "semicolon" else key
    val description = when {
        pressedNow -> "Key $spokenKey, pressed now"
        tested -> "Key $spokenKey, working"
        else -> "Key $spokenKey, not tested yet"
    }
    Box(
        modifier = modifier
            .sizeIn(minWidth = MinTouchTarget, minHeight = 72.dp)
            .clip(shape)
            .background(
                when {
                    pressedNow -> MaterialTheme.colorScheme.primary
                    tested -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
            )
            .border(
                width = if (pressedNow || tested) 3.dp else 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = shape,
            )
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = key,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (pressedNow) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
            )
            Text(
                text = when {
                    pressedNow -> "Pressed"
                    tested -> "✓ Working"
                    else -> "Not tested"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (pressedNow) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}
