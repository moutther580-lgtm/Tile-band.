package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Minimum touch target everywhere; primary actions use 56dp. */
val MinTouchTarget = 48.dp
val PrimaryActionHeight = 56.dp

/**
 * Top bar. Focus order: Back (if present), title heading, hamburger menu at
 * the top-right (if present). Icons are drawn with text/bars so the UI needs
 * no icon library; every control carries an explicit spoken label.
 */
@Composable
fun TactileTopBar(
    title: String,
    modifier: Modifier = Modifier,
    titleSpokenLabel: String = title,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    onMenuClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PrimaryActionHeight)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconTextButton(
                symbol = "←",
                contentDescription = backContentDescription,
                onClick = onBack,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .semantics {
                    heading()
                    contentDescription = titleSpokenLabel
                },
        )
        if (onMenuClick != null) {
            IconTextButton(
                symbol = "☰",
                contentDescription = "Menu, opens navigation drawer",
                onClick = onMenuClick,
            )
        }
    }
}

/** 48dp square button showing a symbol, spoken via [contentDescription]. */
@Composable
fun IconTextButton(
    symbol: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .size(MinTouchTarget)
            .semantics { this.contentDescription = contentDescription },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Text(text = symbol, style = MaterialTheme.typography.titleLarge)
    }
}

/** Keyboard Connected / Touch Mode status line, directly below the top bar. */
@Composable
fun KeyboardStatusLine(
    status: KeyboardStatus,
    modifier: Modifier = Modifier,
    announcePolitely: Boolean = true,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = MinTouchTarget)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = status.spokenLabel
                    if (announcePolitely) liveRegion = LiveRegionMode.Polite
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (status == KeyboardStatus.CONNECTED) "⌨" else "☝",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier, spokenLabel: String = text) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp)
            .semantics {
                heading()
                contentDescription = spokenLabel
            },
    )
}

@Composable
fun BodyText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    )
}

@Composable
fun TactileDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    )
}

/**
 * One focus stop: label + description + switch, with switch role and state.
 * Minimum 56dp high.
 */
@Composable
fun SwitchRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    extraSpokenNote: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PrimaryActionHeight)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = buildString {
                    append(label)
                    if (description.isNotEmpty()) append(", ").append(description)
                    if (extraSpokenNote != null) append(". ").append(extraSpokenNote)
                    if (!enabled) append(", not available")
                }
                stateDescription = if (checked) "On" else "Off"
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (checked) "On" else "Off",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** Slider row announced as a percentage, adjustable in steps of 5. */
@Composable
fun VolumeSliderRow(
    label: String,
    description: String,
    valuePercent: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .semantics(mergeDescendants = true) {
                    contentDescription = "$label, $description, $valuePercent percent"
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "$valuePercent%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Slider(
            value = valuePercent.toFloat(),
            onValueChange = { onValueChange((it / 5f).toInt() * 5) },
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..100f,
            steps = 19,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .semantics {
                    contentDescription = "$label slider"
                    stateDescription = "$valuePercent percent"
                },
        )
    }
}

/**
 * Segmented choice built from 48dp buttons. Selected option is marked with a
 * check, bold text, filled container and selected state — never colour alone.
 */
@Composable
fun <T> OptionSelector(
    label: String,
    description: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics {
                contentDescription = if (description.isEmpty()) {
                    "$label, ${optionLabel(selected)} selected"
                } else {
                    "$label, $description, ${optionLabel(selected)} selected"
                }
            },
        )
        if (description.isNotEmpty()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        // Wrap manually in rows of up to three so large text never squeezes targets.
        options.chunked(3).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowOptions.forEach { option ->
                    val isSelected = option == selected
                    val text = optionLabel(option)
                    if (isSelected) {
                        Button(
                            onClick = { onSelected(option) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = MinTouchTarget)
                                .widthIn(min = MinTouchTarget)
                                .semantics {
                                    contentDescription = "$label, $text"
                                    stateDescription = "Selected"
                                },
                        ) { Text("✓ $text") }
                    } else {
                        OutlinedButton(
                            onClick = { onSelected(option) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = MinTouchTarget)
                                .widthIn(min = MinTouchTarget)
                                .semantics {
                                    contentDescription = "$label, $text"
                                    stateDescription = "Not selected"
                                },
                        ) { Text(text) }
                    }
                }
                repeat(3 - rowOptions.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Stepper: Previous / current value / Next, each target at least 48dp. */
@Composable
fun StepperRow(
    label: String,
    description: String,
    valueLabel: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        if (description.isNotEmpty()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onDecrease,
                enabled = canDecrease,
                modifier = Modifier
                    .heightIn(min = MinTouchTarget)
                    .semantics {
                        contentDescription = "Decrease $label" +
                            if (!canDecrease) ", unavailable, already at lowest value" else ""
                    },
            ) { Text("− Previous") }
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "$label, $valueLabel" },
            )
            OutlinedButton(
                onClick = onIncrease,
                enabled = canIncrease,
                modifier = Modifier
                    .heightIn(min = MinTouchTarget)
                    .semantics {
                        contentDescription = "Increase $label" +
                            if (!canIncrease) ", unavailable, already at highest value" else ""
                    },
            ) { Text("Next +") }
        }
    }
}

/** Full-width action row (e.g. Reset, Show Onboarding Again), 56dp minimum. */
@Composable
fun ActionRow(
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(
            1.dp,
            if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PrimaryActionHeight)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .semantics { contentDescription = "$label, $description" },
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (destructive) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
