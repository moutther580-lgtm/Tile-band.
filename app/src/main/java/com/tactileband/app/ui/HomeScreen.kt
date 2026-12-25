package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun instrumentSummary(instrument: Instrument): String = when (instrument) {
    Instrument.HARMONIUM -> "Sustained reed organ, Sa to upper Sa"
    Instrument.TABLA -> "Bayan and dayan bols, left-handed option"
    Instrument.PIANO -> "Acoustic upright piano, full sargam map"
    Instrument.GUITAR -> "Chords and strumming styles with capo"
}

/**
 * Clean native vector icon for each instrument on the Home screen.
 * Drawn with Compose Canvas so it scales crisply and respects theme contrast.
 */
@Composable
private fun InstrumentGlyph(
    instrument: Instrument,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.08f
        when (instrument) {
            Instrument.HARMONIUM -> {
                // Bellows frame + 4 reed keys
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.22f),
                    size = Size(w * 0.84f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = stroke),
                )
                for (i in 1..3) {
                    val x = w * (0.08f + 0.21f * i)
                    drawLine(
                        color = tint,
                        start = Offset(x, h * 0.24f),
                        end = Offset(x, h * 0.76f),
                        strokeWidth = stroke * 0.75f,
                    )
                }
                // Top short stops
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.12f),
                    size = Size(w * 0.12f, h * 0.1f),
                )
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.66f, h * 0.12f),
                    size = Size(w * 0.12f, h * 0.1f),
                )
            }
            Instrument.TABLA -> {
                // Bayan (left, slightly larger) and Dayan (right) with syahi dots
                val bayanCenter = Offset(w * 0.34f, h * 0.54f)
                val bayanR = w * 0.24f
                drawCircle(
                    color = tint,
                    radius = bayanR,
                    center = bayanCenter,
                    style = Stroke(width = stroke),
                )
                drawCircle(
                    color = tint,
                    radius = bayanR * 0.38f,
                    center = Offset(bayanCenter.x - w * 0.03f, bayanCenter.y + h * 0.02f),
                )
                val dayanCenter = Offset(w * 0.72f, h * 0.46f)
                val dayanR = w * 0.18f
                drawCircle(
                    color = tint,
                    radius = dayanR,
                    center = dayanCenter,
                    style = Stroke(width = stroke),
                )
                drawCircle(
                    color = tint,
                    radius = dayanR * 0.42f,
                    center = dayanCenter,
                )
            }
            Instrument.PIANO -> {
                // White keyboard outline with two vertical dividers and two black keys
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.2f),
                    size = Size(w * 0.84f, h * 0.6f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = Stroke(width = stroke),
                )
                val k1 = w * 0.36f
                val k2 = w * 0.64f
                drawLine(tint, Offset(k1, h * 0.22f), Offset(k1, h * 0.78f), stroke * 0.7f)
                drawLine(tint, Offset(k2, h * 0.22f), Offset(k2, h * 0.78f), stroke * 0.7f)
                drawRect(
                    color = tint,
                    topLeft = Offset(k1 - w * 0.07f, h * 0.22f),
                    size = Size(w * 0.14f, h * 0.3f),
                )
                drawRect(
                    color = tint,
                    topLeft = Offset(k2 - w * 0.07f, h * 0.22f),
                    size = Size(w * 0.14f, h * 0.3f),
                )
            }
            Instrument.GUITAR -> {
                // Acoustic body outline, soundhole, and angled neck
                drawCircle(
                    color = tint,
                    radius = w * 0.28f,
                    center = Offset(w * 0.38f, h * 0.62f),
                    style = Stroke(width = stroke),
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.09f,
                    center = Offset(w * 0.38f, h * 0.62f),
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.56f, h * 0.44f),
                    end = Offset(w * 0.88f, h * 0.14f),
                    strokeWidth = stroke * 1.15f,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.8f, h * 0.1f),
                    end = Offset(w * 0.92f, h * 0.22f),
                    strokeWidth = stroke,
                )
            }
        }
    }
}

/**
 * Home: app name top-left, "Open navigation drawer" button top-right (Home
 * only), honest status line directly below, then instruments in the locked
 * order (Harmonium, Tabla, Piano, Guitar). Visible 1-4 number boxes were
 * removed with founder approval (CLAUDE.md Section 6.3); Enter + 1-4
 * keyboard switching remains active and is mentioned in accessibility text.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onMenuClick: () -> Unit,
    onInstrumentSelected: (Instrument) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TactileTopBar(title = "TactileBand", onMenuClick = onMenuClick)
        KeyboardStatusLine(status = state.keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Instruments",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .semantics { heading() },
            )
            Instrument.entries.forEach { instrument ->
                val loadState = state.instrumentLoadStates[instrument] ?: LoadState.READY
                val secondary = when (loadState) {
                    LoadState.READY -> instrumentSummary(instrument)
                    LoadState.LOADING -> "Loading sounds"
                    LoadState.ERROR, LoadState.NO_AUDIO -> "Sound unavailable, open setup to retry"
                }
                Surface(
                    onClick = { onInstrumentSelected(instrument) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp)
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            contentDescription = buildString {
                                append("${instrument.displayName}. ")
                                append(secondary)
                                append(". Opens setup. Play Mode switch: Enter then ${instrument.number}")
                            }
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            InstrumentGlyph(
                                instrument = instrument,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = instrument.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = secondary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (loadState == LoadState.ERROR || loadState == LoadState.NO_AUDIO) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        VectorIcon(
                            kind = TopBarIcon.CHEVRON_RIGHT,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            NoticeCard(
                text = "In Play Mode, press Enter then 1 to 4 to switch instruments without leaving the screen.",
            )
        }
    }
}
