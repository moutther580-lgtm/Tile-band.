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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class MappingRow(val key: String, val result: String, val spoken: String)

private fun rows(vararg pairs: Pair<String, String>): List<MappingRow> =
    pairs.map { (key, result) ->
        MappingRow(
            key = key,
            result = result,
            spoken = if (key == ";") "Semicolon key, $result" else "Key $key, $result",
        )
    }

private val HARMONIUM_ROWS = rows(
    "A" to "Sa", "S" to "Re", "D" to "Ga", "F" to "Ma",
    "J" to "Pa", "K" to "Dha", "L" to "Ni", ";" to "Sa (upper)",
)
private val TABLA_RIGHT_HANDED = rows(
    "D" to "Ke, bayan", "F" to "Ge, bayan", "G" to "Dha", "H" to "Dhin",
    "J" to "Na, dayan", "K" to "Tin, dayan", "L" to "Tun, dayan",
    "U" to "Te, dayan", "I" to "Re, dayan", "O" to "TiTa, dayan",
)
private val TABLA_LEFT_HANDED = rows(
    "D" to "Tin, dayan", "F" to "Na, dayan", "G" to "Dhin", "H" to "Dha",
    "J" to "Ge, bayan", "K" to "Ke, bayan", "S" to "Tun, dayan",
    "R" to "Te, dayan", "E" to "Re, dayan", "W" to "TiTa, dayan",
)
private val PIANO_ROWS = rows(
    "A" to "C", "S" to "D", "D" to "E", "F" to "F",
    "J" to "G", "K" to "A", "L" to "B", ";" to "C (upper)",
)
private val GUITAR_STRING_ROWS = rows(
    "A" to "Select chord vi", "S" to "Select chord V", "D" to "Select chord IV",
    "F" to "Select chord I", "Q" to "Select chord vii diminished",
    "W" to "Select flat VII chord", "E" to "Select chord iii", "R" to "Select chord ii",
    "J" to "Downstroke", "K" to "Upstroke", "L" to "Arpeggio", ";" to "Muted strum",
)
private val GUITAR_CHORD_ROWS = GUITAR_STRING_ROWS

private val SHORTCUT_ROWS = listOf(
    MappingRow("Alt+I", "Hear current instrument", "Alt plus I, hear current instrument, in Play Mode"),
    MappingRow("Alt+S", "Hear root Sa", "Alt plus S, hear root Sa, in Play Mode"),
    MappingRow("Alt+O", "Hear current octave", "Alt plus O, hear current octave, in Play Mode"),
    MappingRow("Alt+T", "Hear tempo or drone status", "Alt plus T, hear tempo or drone status, in Play Mode"),
    MappingRow("Alt+L", "Hear layout and Latch Mode state", "Alt plus L, hear layout and Latch Mode state, in Play Mode"),
    MappingRow("Alt+R", "Repeat last spoken announcement", "Alt plus R, repeat last spoken announcement, in Play Mode"),
    MappingRow("Alt+H", "Hear short help", "Alt plus H, hear short help, in Play Mode"),
    MappingRow("Enter then 1-4", "Switch instrument", "Enter then 1 to 4, switch instrument, in Play Mode"),
    MappingRow("Backspace", "Stop all sound", "Backspace once, stop all sound, in Play Mode"),
    MappingRow("Backspace twice", "Exit Play Mode", "Backspace twice within one second, exit Play Mode"),
)

/**
 * Key Guide (ASDF - JKL;): read-only reference. Rows do not play sounds and
 * are not buttons. The Tabla section follows the Left-Handed Tabla setting.
 */
@Composable
fun KeyGuideScreen(
    keyboardStatus: KeyboardStatus,
    leftHandedTabla: Boolean,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        TactileTopBar(
            title = "Key Guide (ASDF - JKL;)",
            titleSpokenLabel = "Key Guide, A S D F, J K L semicolon",
            onBack = onBack,
            onMenuClick = onMenuClick,
        )
        KeyboardStatusLine(status = keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            BodyText(
                "Your left hand plays A S D F. Your right hand plays J K L semicolon. " +
                    "The same keys work in every instrument.",
            )
            if (keyboardStatus == KeyboardStatus.TOUCH_MODE) {
                BodyText(
                    "You are in Touch Mode. These keys apply when a keyboard is connected.",
                )
            }

            SectionHeading("Harmonium")
            MappingRows(HARMONIUM_ROWS)
            BodyText("Sharp and flat notes are played on W, E, T, U, I and by touch.")

            SectionHeading("Tabla")
            if (leftHandedTabla) {
                BodyText("Left-handed tabla layout is on. Dayan is under your left hand.")
                MappingRows(TABLA_LEFT_HANDED)
            } else {
                MappingRows(TABLA_RIGHT_HANDED)
            }

            SectionHeading("Piano")
            MappingRows(PIANO_ROWS)
            BodyText("Black keys are played on W, E, T, U, I and by touch.")

            SectionHeading("Guitar")
            Text(
                text = "Strings style",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            MappingRows(GUITAR_STRING_ROWS)
            Text(
                text = "Chords style",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            MappingRows(GUITAR_CHORD_ROWS)
            BodyText(
                "Capo position changes the sounding pitch. " +
                    "The pad always shows the sounding chord name.",
            )

            SectionHeading("Alt Shortcuts")
            MappingRows(SHORTCUT_ROWS)

            SectionHeading("Playing Tips")
            BodyText("Use wired headphones for the least delay.")
            BodyText("Press Backspace to stop all sound. Press Backspace twice to exit Play Mode.")
            BodyText("Turn on Latch Mode to let notes ring after you release a key.")
            BodyText(
                "Press Alt+R in Play Mode to repeat the last announcement. " +
                    "TactileBand never speaks over your playing.",
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MappingRows(rows: List<MappingRow>) {
    rows.forEach { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouchTarget)
                .semantics(mergeDescendants = true) { contentDescription = row.spoken }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = row.key,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(96.dp),
            )
            Text(
                text = "— ${row.result}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        }
        TactileDivider()
    }
}
