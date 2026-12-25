package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Guided 3-step TalkBack-style onboarding tutorial.
 * Step 1: Welcome — what TactileBand is, free, offline, four instruments.
 * Step 2: How playing works — home row anchors (F and J bumps), touch
 *         fallback, interactive safe practice buttons, and honest screen-reader
 *         suspend/return explanation.
 * Step 3: Get ready — choose your starting instrument, optional Keyboard Check,
 *         and Start.
 */
@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    selectedInstrument: Instrument = Instrument.HARMONIUM,
    onInstrumentSelected: (Instrument) -> Unit = {},
    onOpenKeyboardCheck: () -> Unit = {},
    onPageChanged: (Int) -> Unit = {},
) {
    var page by rememberSaveable { mutableIntStateOf(initialPage.coerceIn(0, 2)) }
    var practicedKeys by rememberSaveable { mutableStateOf(false) }
    var practiceMessage by rememberSaveable {
        mutableStateOf("Try tapping either anchor button below to practice.")
    }

    fun goTo(next: Int) {
        page = next.coerceIn(0, 2)
        onPageChanged(page)
    }

    val title = when (page) {
        0 -> "Welcome to TactileBand"
        1 -> "How playing works"
        else -> "Get ready to play"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // Top row: step counter on left, Skip on right (steps 1 and 2).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Step ${page + 1} of 3",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = "Tutorial step ${page + 1} of 3"
                    },
            )
            if (page < 2) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = MinTouchTarget)
                        .widthIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Skip tutorial, go to Home" },
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Visual progress bar paired with text step indicator above.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (index <= page) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .semantics {
                        heading()
                        contentDescription = "Step ${page + 1} of 3, $title"
                        liveRegion = LiveRegionMode.Polite
                    },
            )

            when (page) {
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TactileBandLogo(size = 64.dp)
                        Spacer(Modifier.width(16.dp))
                        Text(
                            text = "Free, offline, and designed first for blind and low-vision musicians.",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    TutorialCard(
                        heading = "Four instruments included",
                        body = "1 Harmonium, 2 Tabla, 3 Piano, and 4 Guitar. Everything works offline with no account, no ads, and no internet needed.",
                    )
                    Spacer(Modifier.height(12.dp))
                    TutorialCard(
                        heading = "Simple three-step flow",
                        body = "Pick an instrument on Home, adjust its setup while your screen reader is on, then press Start Playing.",
                    )
                }

                1 -> {
                    TutorialCard(
                        heading = "Find the tactile bumps on F and J",
                        body = "With a Bluetooth or USB keyboard, place your left hand on A S D F and your right hand on J K L semicolon. The small raised bumps on F and J guide both hands.",
                    )
                    Spacer(Modifier.height(12.dp))
                    TutorialCard(
                        heading = "No keyboard? Touch works too",
                        body = "If no keyboard is connected, the status line truthfully says Touch Mode. Every note, stroke, and chord also has a large touch button in Play Mode.",
                    )
                    Spacer(Modifier.height(12.dp))
                    TutorialCard(
                        heading = "Suspending your screen reader",
                        body = "When you start Play Mode, TactileBand asks you to suspend TalkBack or Jieshuo using your own shortcut, such as holding both volume buttons for 3 seconds. Press Backspace twice to exit and turn your screen reader back on.",
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Try the home-row anchor keys",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                practicedKeys = true
                                practiceMessage = "Left-hand anchor pressed. In Harmonium and Piano, F plays Ma. In Tabla, F plays Ge."
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = PrimaryActionHeight)
                                .semantics {
                                    contentDescription = "Practice left hand anchor key F"
                                },
                        ) {
                            Text("Left anchor: F", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                practicedKeys = true
                                practiceMessage = "Right-hand anchor pressed. In Harmonium and Piano, J plays Pa. In Tabla, J plays Na."
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = PrimaryActionHeight)
                                .semantics {
                                    contentDescription = "Practice right hand anchor key J"
                                },
                        ) {
                            Text("Right anchor: J", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    NoticeCard(
                        text = practiceMessage,
                        modifier = Modifier.semantics {
                            if (practicedKeys) liveRegion = LiveRegionMode.Polite
                        },
                    )
                }

                else -> {
                    BodyText("Choose the first instrument you want ready when you reach Home. You can switch anytime.")
                    Spacer(Modifier.height(8.dp))
                    Instrument.entries.forEach { inst ->
                        val isSelected = inst == selectedInstrument
                        Surface(
                            onClick = { onInstrumentSelected(inst) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = PrimaryActionHeight)
                                .semantics(mergeDescendants = true) {
                                    role = Role.RadioButton
                                    contentDescription = "${inst.number}, ${inst.displayName}"
                                    stateDescription = if (isSelected) "Selected" else "Not selected"
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${inst.number}. ${inst.displayName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = if (isSelected) "Selected" else "",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenKeyboardCheck,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = PrimaryActionHeight)
                            .semantics {
                                contentDescription = "Open Keyboard Check to test an external keyboard"
                            },
                    ) {
                        Text("Check external keyboard (optional)")
                    }
                    Spacer(Modifier.height(10.dp))
                    BodyText("Tip: You can replay this tutorial anytime from Settings.")
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Bottom navigation controls (always at least 56dp high).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (page > 0) {
                OutlinedButton(
                    onClick = { goTo(page - 1) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = 112.dp)
                        .semantics {
                            contentDescription = "Back to step $page of 3"
                        },
                ) {
                    Text("Back", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.weight(1f))
            if (page < 2) {
                Button(
                    onClick = { goTo(page + 1) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = 128.dp)
                        .semantics {
                            contentDescription = "Next, step ${page + 2} of 3"
                        },
                ) {
                    Text("Next", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onGetStarted,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = 148.dp)
                        .semantics { contentDescription = "Start, finish tutorial and go to Home" },
                ) {
                    Text("Start", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TutorialCard(heading: String, body: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
