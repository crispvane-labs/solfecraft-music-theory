package au.curatedtech.musictheorymaster.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PinnedToolsLauncherWidgetTest {

    private fun mainFile(relativePath: String): File {
        val candidates = listOf(
            File("src/main/$relativePath"),
            File("app/src/main/$relativePath"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate main file: $relativePath")
    }

    @Test
    fun resolveUsesDefaultFallbacksWhenNoFeaturesArePinned() {
        val snapshot = PinnedWidgetShortcutsEngine.resolve(emptyList())
        assertEquals(0, snapshot.userPinnedCount)
        assertEquals(3, snapshot.shortcuts.size)
        assertTrue(snapshot.shortcuts.none { it.isUserPinned })
        assertEquals("tools-circle-of-fifths", snapshot.shortcuts[0].pinKey)
        assertEquals("tab-harmony", snapshot.shortcuts[1].pinKey)
        assertEquals("lesson-mode-speed-reader", snapshot.shortcuts[2].pinKey)
    }

    @Test
    fun resolvePrioritizesUserPinnedFeaturesAndBackfillsRemainingSlots() {
        val snapshot = PinnedWidgetShortcutsEngine.resolve(
            listOf("tools-diatonic-chords", "invalid;DROP TABLE", "tab-tools"),
        )
        assertEquals(2, snapshot.userPinnedCount)
        assertEquals("2 pinned", snapshot.statusBadge)
        assertEquals(3, snapshot.shortcuts.size)
        assertEquals("tools-diatonic-chords", snapshot.shortcuts[0].pinKey)
        assertTrue(snapshot.shortcuts[0].isUserPinned)
        assertEquals("tab-tools", snapshot.shortcuts[1].pinKey)
        assertTrue(snapshot.shortcuts[1].isUserPinned)
        assertEquals("tools-circle-of-fifths", snapshot.shortcuts[2].pinKey)
        assertFalse(snapshot.shortcuts[2].isUserPinned)
    }

    @Test
    fun parsePinKeyOrNullAcceptsKnownCatalogKeysAndRejectsInjection() {
        assertEquals("tools-circle-of-fifths", WidgetDeepLinkTarget.parsePinKeyOrNull("tools-circle-of-fifths"))
        assertEquals("tab-harmony", WidgetDeepLinkTarget.parsePinKeyOrNull("  tab-harmony  "))
        assertNull(WidgetDeepLinkTarget.parsePinKeyOrNull(null))
        assertNull(WidgetDeepLinkTarget.parsePinKeyOrNull(""))
        assertNull(WidgetDeepLinkTarget.parsePinKeyOrNull("nonexistent-id"))
        assertNull(WidgetDeepLinkTarget.parsePinKeyOrNull("../etc/passwd"))
        assertNull(WidgetDeepLinkTarget.parsePinKeyOrNull("tools-circle-of-fifths; DROP TABLE"))
    }

    @Test
    fun manifestAndWidgetResourcesUseSolfecraftAndSupportHomeAndLockScreen() {
        val manifest = mainFile("AndroidManifest.xml").readText()
        val stringsXml = mainFile("res/values/strings.xml").readText()
        val infoXml = mainFile("res/xml/widget_pinned_tools_launcher_info.xml").readText()
        val layoutXml = mainFile("res/layout/widget_pinned_tools_launcher.xml").readText()

        assertTrue(manifest.contains(".widget.PinnedToolsLauncherWidgetProvider"))
        assertTrue(stringsXml.contains("Solfecraft • Pinned Tools &amp; Search"))
        assertTrue(infoXml.contains("android:widgetCategory=\"home_screen|keyguard\""))
        assertTrue(layoutXml.contains("@+id/widget_pinned_search_btn"))
        assertTrue(layoutXml.contains("@+id/widget_pinned_slot_1"))
        assertTrue(layoutXml.contains("@+id/widget_pinned_slot_2"))
        assertTrue(layoutXml.contains("@+id/widget_pinned_slot_3"))
        assertFalse(layoutXml.contains("Music Theory Master", ignoreCase = true))
    }
}
