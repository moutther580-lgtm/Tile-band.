package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * About & Credits — last item in the Home navigation drawer.
 * No navigation drawer button here (Home screen only). Zero emoji glyphs.
 */
@Composable
fun AboutCreditsScreen(
    state: AboutCreditsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLicences: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TactileTopBar(
            title = "About & Credits",
            titleSpokenLabel = "About and Credits",
            onBack = onBack,
            backContentDescription = "Back to Home",
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TactileBandLogo(size = 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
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
            }

            SectionHeading("About TactileBand")
            BodyText(
                "TactileBand is a free, offline, blind-first instrument app. Play harmonium, tabla, piano, and guitar by touch or with an external keyboard using the home row, A S D F and J K L semicolon.",
            )

            SectionHeading("Accessibility")
            BodyText(
                "Built for TalkBack and Jieshuo with large text and high-contrast options. Play Mode never speaks over your playing. Press Backspace to stop all sound, and Backspace twice to exit Play Mode.",
            )

            SectionHeading("Credits")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    if (state.credits.isEmpty()) {
                        BodyText("Credits will be added before release.")
                    } else {
                        state.credits.forEachIndexed { index, credit ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = MinTouchTarget)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "${credit.role}, ${credit.name}"
                                    }
                                    .padding(vertical = 8.dp),
                            ) {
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
                            if (index < state.credits.lastIndex) {
                                TactileDivider()
                            }
                        }
                    }
                }
            }

            SectionHeading("Sounds and Licences")
            BodyText(state.soundsAndLicencesText)
            Spacer(Modifier.height(8.dp))
            if (state.licencesAvailable) {
                OutlinedButton(
                    onClick = onOpenLicences,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = PrimaryActionHeight)
                        .semantics {
                            contentDescription = "Open-Source Licences, view full sound and library licence text"
                        },
                ) { Text("Open-Source Licences", fontWeight = FontWeight.SemiBold) }
            } else {
                BodyText("Licence information is included with the app package.")
            }

            SectionHeading("Privacy")
            BodyText(
                "TactileBand needs no account, no ads, and no internet permission. All settings stay on this device.",
            )

            if (state.contactLabel != null) {
                SectionHeading("Contact")
                BodyText(state.contactLabel)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
