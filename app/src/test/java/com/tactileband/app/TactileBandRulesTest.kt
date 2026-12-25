package com.tactileband.app

import android.view.KeyEvent
import com.tactileband.app.data.GuitarDefinition
import com.tactileband.app.data.HarmoniumDefinition
import com.tactileband.app.data.InstrumentRegistry
import com.tactileband.app.data.KeyGuideContent
import com.tactileband.app.data.NoteNames
import com.tactileband.app.data.PianoDefinition
import com.tactileband.app.data.SampleResolver
import com.tactileband.app.data.TablaDefinition
import com.tactileband.app.input.PhysicalKey
import com.tactileband.app.tts.SpeechPhrases
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure Kotlin unit tests locking down TactileBand's core rules:
 * exact TTS strings, instrument ordering, key maps, left-handed tabla mirror,
 * forbidden keys, root clamping, and KeyGuideContent generation.
 */
class TactileBandRulesTest {

    private val registry = InstrumentRegistry(
        listOf(HarmoniumDefinition, TablaDefinition, PianoDefinition, GuitarDefinition)
    )

    @Test
    fun exactTtsStringsMatchLockedSpec() {
        assertEquals(
            "Please turn off or suspend your screen reader now. Hold both volume buttons for 3 seconds if you use TalkBack.",
            SpeechPhrases.START_PLAYING,
        )
        assertEquals(
            "Exited Play Mode. Please turn your screen reader back on. Hold both volume buttons for 3 seconds for TalkBack.",
            SpeechPhrases.EXIT_PLAY_MODE,
        )
    }

    @Test
    fun instrumentOrderAndNumbersAreLocked() {
        val list = registry.instruments
        assertEquals(4, list.size)
        assertEquals(1, list[0].number)
        assertEquals("Harmonium", list[0].name)
        assertEquals(2, list[1].number)
        assertEquals("Tabla", list[1].name)
        assertEquals(3, list[2].number)
        assertEquals("Piano", list[2].name)
        assertEquals(4, list[3].number)
        assertEquals("Guitar", list[3].name)
    }

    @Test
    fun harmoniumAndPianoShareMelodicMapWithNBGap() {
        val hCodes = HarmoniumDefinition.keys.map { it.keyCode }.toSet()
        val pCodes = PianoDefinition.keys.map { it.keyCode }.toSet()
        assertEquals(hCodes, pCodes)

        val required = setOf(
            KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_F,
            KeyEvent.KEYCODE_J, KeyEvent.KEYCODE_K, KeyEvent.KEYCODE_L, KeyEvent.KEYCODE_SEMICOLON,
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_T, KeyEvent.KEYCODE_U, KeyEvent.KEYCODE_I,
            KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X, KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_V,
            KeyEvent.KEYCODE_M, KeyEvent.KEYCODE_COMMA, KeyEvent.KEYCODE_PERIOD, KeyEvent.KEYCODE_SLASH,
        )
        assertTrue(hCodes.containsAll(required))
        assertFalse(hCodes.contains(KeyEvent.KEYCODE_G))
        assertFalse(hCodes.contains(KeyEvent.KEYCODE_H))
        assertFalse(hCodes.contains(KeyEvent.KEYCODE_N))
        assertFalse(hCodes.contains(KeyEvent.KEYCODE_B))
    }

    @Test
    fun tablaLeftHandedMirrorPreservesEveryStrokeWithoutDuplicates() {
        val rightKeys = TablaDefinition.keys
        val leftKeys = TablaDefinition.leftHandedKeys
        assertNotNull(leftKeys)
        assertEquals(10, rightKeys.size)
        assertEquals(rightKeys.size, leftKeys!!.size)

        val rightIds = rightKeys.map { it.id }.toSet()
        val leftIds = leftKeys.map { it.id }.toSet()
        assertEquals(rightIds, leftIds)

        val leftCodes = leftKeys.map { it.keyCode }.toSet()
        assertEquals(leftKeys.size, leftCodes.size)
    }

    @Test
    fun guitarHasEightChordArmsAndFourStrumKeys() {
        val chordKeys = GuitarDefinition.keys.filter { it.isChordArm }.map { it.keyCode }.toSet()
        val expectedChords = setOf(
            KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_F,
            KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_R,
        )
        assertEquals(expectedChords, chordKeys)

        val strumKeys = GuitarDefinition.keys.filter { !it.isChordArm }.map { it.keyCode }.toSet()
        val expectedStrums = setOf(
            KeyEvent.KEYCODE_J, KeyEvent.KEYCODE_K, KeyEvent.KEYCODE_L, KeyEvent.KEYCODE_SEMICOLON,
        )
        assertEquals(expectedStrums, strumKeys)
    }

    @Test
    fun forbiddenSystemKeysAreProtected() {
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_ESCAPE))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_TAB))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_HOME))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_POWER))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_CAPS_LOCK))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_CTRL_LEFT))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_META_LEFT))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_VOLUME_UP))
        assertTrue(PhysicalKey.isForbidden(KeyEvent.KEYCODE_VOLUME_DOWN))
        assertFalse(PhysicalKey.isForbidden(KeyEvent.KEYCODE_DEL))
        assertFalse(PhysicalKey.isForbidden(KeyEvent.KEYCODE_A))
    }

    @Test
    fun rootClampingNeverExceedsBounds() {
        assertEquals(NoteNames.MIN_ROOT_MIDI, NoteNames.clampRoot(0))
        assertEquals(NoteNames.MAX_ROOT_MIDI, NoteNames.clampRoot(127))
        assertEquals(NoteNames.DEFAULT_ROOT_MIDI, NoteNames.clampRoot(NoteNames.DEFAULT_ROOT_MIDI))
    }

    @Test
    fun keyGuideContentIncludesAllInstrumentsAndCurrentLayout() {
        val sections = KeyGuideContent.sections(
            registry = registry,
            rootMidi = NoteNames.DEFAULT_ROOT_MIDI,
            leftHandedTabla = true,
            latchMode = true,
        )
        val headings = sections.map { it.heading }
        assertTrue(headings.any { it.contains("Harmonium") })
        assertTrue(headings.any { it.contains("Tabla") })
        assertTrue(headings.any { it.contains("Piano") })
        assertTrue(headings.any { it.contains("Guitar") })

        val tablaSection = sections.first { it.heading.contains("Tabla") }
        assertTrue(tablaSection.lines.any { it.contains("Left-handed layout (your current layout)") })

        val shared = sections.first { it.heading == "Shared controls" }
        assertTrue(shared.lines.any { it.contains("Latch Mode is currently on.") })
    }

    @Test
    fun tablaRoundRobinRotatesAcrossAlternateTakes() {
        val multiTakeIds = listOf("ge", "ke", "na", "tun", "dha", "dhin", "te")
        multiTakeIds.forEach { id ->
            val key = TablaDefinition.keys.first { it.id == id }
            assertTrue("Expected alternates for $id", key.allBolSamples.size >= 3)
            val first = SampleResolver.bol(TablaDefinition, key, bent = false, roundRobinIndex = 0)
            val second = SampleResolver.bol(TablaDefinition, key, bent = false, roundRobinIndex = 1)
            val third = SampleResolver.bol(TablaDefinition, key, bent = false, roundRobinIndex = 2)
            assertFalse("Round-robin repeated on $id", first.fileName == second.fileName)
            assertTrue(first.fileName in TablaDefinition.sampleFiles)
            assertTrue(second.fileName in TablaDefinition.sampleFiles)
            assertTrue(third.fileName in TablaDefinition.sampleFiles)
        }
    }

    @Test
    fun tablaSampleFilesIncludeAllAlternates() {
        val expected = TablaDefinition.keys.flatMap { it.allBolSamples }.toSet()
        val actual = TablaDefinition.sampleFiles.toSet()
        assertTrue(actual.containsAll(expected))
    }

    @Test
    fun harmoniumCouplerUpperOctaveResolvesValidSampleAndRate() {
        assertEquals(49, HarmoniumDefinition.sampleFiles.size)
        assertEquals(36, HarmoniumDefinition.lowestSampleMidi)
        assertEquals(84, HarmoniumDefinition.highestSampleMidi)

        val base = SampleResolver.melodicNote(HarmoniumDefinition, NoteNames.DEFAULT_ROOT_MIDI, 0)
        val upper = SampleResolver.melodicNote(HarmoniumDefinition, NoteNames.DEFAULT_ROOT_MIDI, 12)
        assertEquals("harmonium_C4.ogg", base.fileName)
        assertEquals("harmonium_C5.ogg", upper.fileName)
        assertTrue(upper.rate in 0.5f..2.0f)

        val edgeUpper = SampleResolver.melodicNote(HarmoniumDefinition, NoteNames.MAX_ROOT_MIDI, 12)
        assertEquals("harmonium_C6.ogg", edgeUpper.fileName)
        assertTrue(edgeUpper.fileName in HarmoniumDefinition.sampleFiles)
        assertTrue(edgeUpper.rate in 0.5f..2.0f)
    }
}
