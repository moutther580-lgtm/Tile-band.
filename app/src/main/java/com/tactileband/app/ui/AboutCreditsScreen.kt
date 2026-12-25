package com.tactileband.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * About & Credits — reachable only as the last drawer item. No accounts, no
 * advertising, no placeholder contact row: [AboutCreditsUiState.contactLabel]
 * is omitted entirely when null.
 */
@Composable
fun AboutCreditsScreen(
    state: AboutCreditsUiState,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLicences: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(
            title = "About & Credits",
            titleSpokenLabel = "About and Credits",
            onBack = onBack,
            onMenuClick = onMenuClick,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .semantics { contentDescription = "TactileBand" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "♪",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Column(Modifier.padding(start = 16.dp)) {
                    Text(
                        text = "TactileBand",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Version ${state.versionName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics {
                            contentDescription = "Version ${state.versionName}"
                        },
                    )
                }
            }

            SectionHeading("About TactileBand")
            BodyText(
                "TactileBand lets you play harmonium, tabla, piano, and guitar by touch " +
                    "or with a keyboard home row, A S D F and J K L semicolon. It is designed " +
                    "to be fully usable with TalkBack and Jieshuo, with large text and high contrast.",
            )

            SectionHeading("Accessibility")
            BodyText(
                "Every screen works without sight. Play Mode never speaks over your playing. " +
                    "Press Alt+R to hear the status, Backspace to stop all sound, and Backspace twice to exit " +
                    "Play Mode. Wired headphones give the least delay.",
            )

            SectionHeading("Credits")
            if (state.credits.isEmpty()) {
                // Development state only; must be filled before release.
                BodyText("Credits will be added before release")
            } else {
                state.credits.forEach { credit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = MinTouchTarget)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "${credit.role}, ${credit.name}"
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = credit.role,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = credit.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    TactileDivider()
                }
            }

            SectionHeading("Sounds and Licences")
            BodyText(state.soundsAndLicencesText)
            Spacer(Modifier.height(8.dp))
            if (state.licencesAvailable) {
                OutlinedButton(
                    onClick = onOpenLicences,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = PrimaryActionHeight)
                        .semantics {
                            contentDescription = "Open-Source Licences, view licence texts"
                        },
                ) { Text("Open-Source Licences") }
            } else {
                BodyText("Licence information is included with the app package.")
            }

            SectionHeading("Privacy")
            BodyText(
                "TactileBand needs no account. Your settings and instrument setups stay on this device.",
            )

            if (state.contactLabel != null) {
                SectionHeading("Contact")
                BodyText(state.contactLabel)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
