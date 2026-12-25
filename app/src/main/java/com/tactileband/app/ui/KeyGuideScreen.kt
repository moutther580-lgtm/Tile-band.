package com.tactileband.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tactileband.app.data.InstrumentRegistry
import com.tactileband.app.data.KeyGuideContent
import com.tactileband.app.data.NoteNames

/**
 * Key Guide (ASDF - JKL;): generated directly from [KeyGuideContent] and
 * [InstrumentRegistry] so the guide can never drift from real playing maps.
 * No navigation drawer button here (Home screen only).
 */
@Composable
fun KeyGuideScreen(
    registry: InstrumentRegistry,
    rootMidi: Int = NoteNames.DEFAULT_ROOT_MIDI,
    keyboardStatus: KeyboardStatus,
    leftHandedTabla: Boolean,
    latchMode: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = remember(registry, rootMidi, leftHandedTabla, latchMode) {
        KeyGuideContent.sections(
            registry = registry,
            rootMidi = rootMidi,
            leftHandedTabla = leftHandedTabla,
            latchMode = latchMode,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TactileTopBar(
            title = "Key Guide",
            titleSpokenLabel = "Key Guide, A S D F, J K L semicolon",
            onBack = onBack,
            backContentDescription = "Back to Home",
        )
        KeyboardStatusLine(status = keyboardStatus)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (keyboardStatus == KeyboardStatus.TOUCH_MODE) {
                NoticeCard(
                    text = "You are in Touch Mode. These keyboard maps apply when an external Bluetooth or USB keyboard is connected.",
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
            sections.forEach { section ->
                SectionHeading(section.heading)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        section.lines.forEachIndexed { index, line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (line.endsWith(":")) FontWeight.Bold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp)
                                    .semantics { },
                            )
                            if (index < section.lines.lastIndex) {
                                TactileDivider()
                            }
                        }
                    }
                }
            }
            SectionHeading("Screen Reader Return")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    BodyText(
                        "When you start Play Mode, TactileBand asks you to suspend TalkBack or Jieshuo (hold both volume buttons for 3 seconds for TalkBack). " +
                            "When you exit Play Mode with Backspace twice or the Exit button, TactileBand stops all sound and reminds you to turn your screen reader back on.",
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
