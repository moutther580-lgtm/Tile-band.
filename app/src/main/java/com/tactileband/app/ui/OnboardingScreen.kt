package com.tactileband.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class OnboardingPage(val heading: String, val paragraphs: List<String>)

private val PAGES = listOf(
    OnboardingPage(
        heading = "Welcome to TactileBand",
        paragraphs = listOf(
            "Play harmonium, tabla, piano, and guitar by touch or with a keyboard. No account is needed.",
            "Choose an instrument, adjust its setup, then press Start Playing.",
            "1 Harmonium. 2 Tabla. 3 Piano. 4 Guitar.",
        ),
    ),
    OnboardingPage(
        heading = "Play by Touch or Keyboard",
        paragraphs = listOf(
            "Tap the keys or pads on screen, or connect a keyboard and use the home row: A S D F and J K L semicolon.",
            "Your left hand plays A S D F. Your right hand plays J K L semicolon.",
            "Keyboard Connected means a keyboard is ready. Touch Mode means touch playing is ready.",
        ),
    ),
    OnboardingPage(
        heading = "Stay in Control of Sound",
        paragraphs = listOf(
            "Latch Mode keeps notes sounding after you release a key. Stop All Sound silences everything at once. Exit Play Mode returns you to setup.",
            "For the least delay, use wired headphones. Bluetooth headphones can add delay.",
            "TactileBand does not speak over your playing. Press Alt+R in Play Mode if you want the status read aloud. Press Backspace twice to exit Play Mode.",
        ),
    ),
)

/**
 * Exactly three pages. Page 1: Skip + Next. Page 2: Previous + Skip + Next.
 * Page 3: Previous + Get Started. Skip sits top-right; bottom controls are
 * at least 56dp high. Alt+N / Alt+P handling belongs to the parent, which can
 * drive [initialPage] or simply rely on these buttons.
 */
@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
) {
    var page by rememberSaveable { mutableIntStateOf(initialPage.coerceIn(0, 2)) }
    val current = PAGES[page]

    fun goTo(next: Int) {
        page = next.coerceIn(0, 2)
        onPageChanged(page)
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Skip, top-right, pages 1 and 2 only.
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget)) {
            if (page < 2) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .heightIn(min = MinTouchTarget)
                        .widthIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Skip, go to Home" },
                ) { Text("Skip") }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = current.heading,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .semantics {
                        heading()
                        contentDescription = "Page ${page + 1} of 3, ${current.heading}"
                        liveRegion = LiveRegionMode.Polite
                    },
            )
            current.paragraphs.forEach { paragraph ->
                BodyText(paragraph)
                Spacer(Modifier.height(8.dp))
            }
        }
        Text(
            text = "Page ${page + 1} of 3",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 12.dp)
                .semantics { contentDescription = "Page ${page + 1} of 3" },
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            if (page > 0) {
                OutlinedButton(
                    onClick = { goTo(page - 1) },
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = MinTouchTarget)
                        .semantics {
                            contentDescription = "Previous, page $page of 3"
                        },
                ) { Text("Previous") }
            }
            Spacer(Modifier.weight(1f))
            if (page < 2) {
                Button(
                    onClick = { goTo(page + 1) },
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = MinTouchTarget)
                        .semantics {
                            contentDescription = "Next, page ${page + 2} of 3"
                        },
                ) { Text("Next") }
            } else {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .heightIn(min = PrimaryActionHeight)
                        .widthIn(min = MinTouchTarget)
                        .semantics { contentDescription = "Get Started, go to Home" },
                ) { Text("Get Started") }
            }
        }
    }
}
