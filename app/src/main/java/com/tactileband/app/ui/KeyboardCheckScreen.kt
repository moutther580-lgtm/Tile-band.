package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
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
 * Keyboard Check: safe test screen where pressing any external key shows and
 * optionally speaks what it does. No navigation drawer button here (Home
 * screen only). Zero emoji glyphs.
 */
@Composable
fun KeyboardCheckScreen(
    state: KeyboardCheckUiState,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onContinueInTouchMode: () -> Unit = onDone,
) {
    val testedCount = HOME_ROW_KEYS.count { it in state.testedKeys }
    val disconnected = state.keyboardStatus == KeyboardStatus.TOUCH_MODE

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TactileTopBar(title = "Keyboard Check", onBack = onBack, backContentDescription = "Back to Home")
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            if (disconnected && testedCount == 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "No external keyboard detected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(Modifier.height(8.dp))
                        BodyText(
                            "Connect a Bluetooth or USB-OTG keyboard, then press any key. " +
                                "You can also play everything using touch controls.",
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onContinueInTouchMode,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = PrimaryActionHeight),
                        ) { Text("Continue in Touch Mode") }
                    }
                }
                Spacer(Modifier.height(16.dp))
            } else {
                BodyText(
                    "Press A S D F and J K L semicolon on your external keyboard. " +
                        "Each key updates below when it is detected.",
                )
                if (disconnected) {
                    Spacer(Modifier.height(6.dp))
                    NoticeCard("Keyboard disconnected. Your tested results are kept.")
                }
                Spacer(Modifier.height(10.dp))
            }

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
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "Last key pressed: ${lastKey ?: "None"}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription = if (lastKey == null) {
                                    "Last key pressed, none yet"
                                } else {
                                    "Last key pressed, $lastKey"
                                }
                            },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tested $testedCount of 8 home-row keys",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (testedCount == 8) {
                NoticeCard(
                    text = "All 8 home-row keys are working. You are ready to play.",
                    modifier = Modifier
                        .padding(vertical = 6.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = PrimaryActionHeight)
                        .semantics { contentDescription = "Clear, reset tested keys" },
                ) { Text("Clear") }
                Button(
                    onClick = onDone,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = PrimaryActionHeight)
                        .semantics { contentDescription = "Done, return to Home" },
                ) { Text("Done") }
            }
            Spacer(Modifier.height(16.dp))
            BodyText(
                "Backspace stops all sound. Backspace twice exits Play Mode. " +
                    "Full shortcuts are listed in Key Guide.",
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
    val shape = RoundedCornerShape(12.dp)
    val spokenKey = if (key == ";") "semicolon" else key
    val description = when {
        pressedNow -> "Key $spokenKey, pressed now"
        tested -> "Key $spokenKey, working"
        else -> "Key $spokenKey, not tested yet"
    }
    Box(
        modifier = modifier
            .sizeIn(minWidth = MinTouchTarget, minHeight = 76.dp)
            .clip(shape)
            .background(
                when {
                    pressedNow -> MaterialTheme.colorScheme.primary
                    tested -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                },
            )
            .border(
                width = if (pressedNow || tested) 2.dp else 1.dp,
                color = when {
                    pressedNow -> MaterialTheme.colorScheme.primary
                    tested -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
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
                color = when {
                    pressedNow -> MaterialTheme.colorScheme.onPrimary
                    tested -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
            )
            Text(
                text = when {
                    pressedNow -> "Pressed"
                    tested -> "Working"
                    else -> "Untested"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    pressedNow -> MaterialTheme.colorScheme.onPrimary
                    tested -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}
