package com.tactileband.app.ui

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Home: title left, hamburger top-right, status line directly below the top
 * bar, then the numbered instruments 1 Harmonium, 2 Tabla, 3 Piano, 4 Guitar.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onMenuClick: () -> Unit,
    onInstrumentSelected: (Instrument) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(title = "TactileBand", onMenuClick = onMenuClick)
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = "Select Instrument to Play",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .semantics { heading() },
            )
            Instrument.entries.forEach { instrument ->
                val loadState = state.instrumentLoadStates[instrument] ?: LoadState.READY
                val secondary = when (loadState) {
                    LoadState.READY -> null
                    LoadState.LOADING -> "Loading"
                    LoadState.ERROR, LoadState.NO_AUDIO -> "Sound unavailable, tap for options"
                }
                OutlinedButton(
                    onClick = { onInstrumentSelected(instrument) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .semantics {
                            contentDescription = buildString {
                                append("${instrument.number}, ${instrument.displayName}, ")
                                append("opens ${instrument.displayName} setup")
                                if (loadState == LoadState.LOADING) append(", loading")
                                if (secondary != null && loadState != LoadState.LOADING) {
                                    append(", ").append(secondary)
                                }
                            }
                        },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = instrument.number.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${instrument.number} ${instrument.displayName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (secondary != null) {
                                Text(
                                    text = secondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(text = "›", style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tip: In Play Mode, press Enter then 1 to 4 to switch instrument.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}
