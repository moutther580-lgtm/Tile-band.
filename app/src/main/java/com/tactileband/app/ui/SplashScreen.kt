package com.tactileband.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Splash: logo, app name, tagline. No buttons, menu or advertising.
 * Timing (1.5–2s), the welcome chord and routing are the parent's job;
 * [onTap] lets the parent silence the chord on first tap and skip on second.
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
                    "TactileBand splash, double-tap to silence welcome chord"
                } else {
                    "TactileBand splash"
                }
            }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "♪",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { contentDescription = "" },
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "TactileBand",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics {
                heading()
                contentDescription = "TactileBand"
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Play by touch or keyboard",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (isLoading) {
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(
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
