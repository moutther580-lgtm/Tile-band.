package com.tactileband.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Splash: brief, calm, silent opening screen with the TactileBand logo,
 * name, and plain-English tagline. No ads, no login, no sounds, no emojis.
 */
@Composable
fun SplashScreen(
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    welcomeChordPlaying: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(role = Role.Button, onClick = onTap)
            .semantics {
                contentDescription = if (welcomeChordPlaying) {
                    "TactileBand, double-tap to continue"
                } else {
                    "TactileBand, double-tap to continue"
                }
            }
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TactileBandLogo(
            size = 112.dp,
            spokenDescription = "",
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = "TactileBand",
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics {
                heading()
                contentDescription = "TactileBand"
            },
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Accessible musical instruments by keyboard or touch",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = "Tap anywhere to begin",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        if (isLoading) {
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { contentDescription = "Loading instruments" },
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Loading instruments",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}
