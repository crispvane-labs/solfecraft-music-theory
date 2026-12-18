package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortcutKeysEngineTest {

    @Test
    fun vanillaDefaultHasZeroAssignedShortcutKeys() {
        assertTrue(ShortcutKeysEngine.DEFAULT_BINDINGS.isEmpty())
        val freshProgress = UserProgress()
        assertTrue(freshProgress.shortcutKeyBindings.isEmpty())
        assertNull(ShortcutKeysEngine.matchAction(freshProgress.shortcutKeyBindings, "Alt+1"))
        assertNull(ShortcutKeysEngine.matchAction(freshProgress.shortcutKeyBindings, "Esc"))
        assertNull(ShortcutKeysEngine.matchAction(freshProgress.shortcutKeyBindings, "Space"))
    }

    @Test
    fun shortcutActionsAlphabeticalListIsSortedAndCoversAllAreas() {
        val alpha = ShortcutAction.alphabetical
        assertEquals(ShortcutAction.entries.size, alpha.size)
        val labels = alpha.map { it.label.lowercase() }
        assertEquals(labels.sorted(), labels)

        val areasCovered = alpha.map { it.area }.toSet()
        assertEquals(ShortcutArea.entries.toSet(), areasCovered)
    }

    @Test
    fun normalizeComboHandlesCanonicalOrderAndRejectsInvalidInput() {
        assertEquals("Alt+1", ShortcutKeysEngine.normalizeCombo("alt+1"))
        assertEquals("Ctrl+Shift+M", ShortcutKeysEngine.normalizeCombo("shift + ctrl + m"))
        assertEquals("Ctrl+Alt+Shift+F12", ShortcutKeysEngine.normalizeCombo("shift+option+control+f12"))
        assertEquals("Esc", ShortcutKeysEngine.normalizeCombo("escape"))
        assertEquals("Space", ShortcutKeysEngine.normalizeCombo("spacebar"))

        assertNull(ShortcutKeysEngine.normalizeCombo(""))
        assertNull(ShortcutKeysEngine.normalizeCombo("   "))
        assertNull(ShortcutKeysEngine.normalizeCombo("Ctrl+Alt"))
        assertNull(ShortcutKeysEngine.normalizeCombo("A+B"))
        assertNull(ShortcutKeysEngine.normalizeCombo("Ctrl+Alt+Shift+A+B"))
        assertNull(ShortcutKeysEngine.normalizeCombo("Ctrl+;DROP TABLE"))
        assertNull(ShortcutKeysEngine.normalizeCombo("A".repeat(40)))
    }

    @Test
    fun assignBindingReassignsConflictsAndSupportsUnassign() {
        var bindings = ShortcutKeysEngine.DEFAULT_BINDINGS
        bindings = ShortcutKeysEngine.assignBinding(bindings, ShortcutAction.PATH_TAB.id, "alt+1")
        assertEquals("Alt+1", bindings[ShortcutAction.PATH_TAB.id])
        assertEquals(ShortcutAction.PATH_TAB, ShortcutKeysEngine.matchAction(bindings, "Alt+1"))

        val conflict = ShortcutKeysEngine.findConflict(bindings, ShortcutAction.LESSON_TAB.id, "ALT+1")
        assertEquals(ShortcutAction.PATH_TAB, conflict)

        // Assigning Alt+1 to Lesson Tab removes it from Path Tab cleanly
        bindings = ShortcutKeysEngine.assignBinding(bindings, ShortcutAction.LESSON_TAB.id, "Alt+1")
        assertNull(bindings[ShortcutAction.PATH_TAB.id])
        assertEquals("Alt+1", bindings[ShortcutAction.LESSON_TAB.id])
        assertEquals(ShortcutAction.LESSON_TAB, ShortcutKeysEngine.matchAction(bindings, "Alt+1"))

        // Unassigning restores empty map
        bindings = ShortcutKeysEngine.assignBinding(bindings, ShortcutAction.LESSON_TAB.id, null)
        assertTrue(bindings.isEmpty())
    }

    @Test
    fun encodeDecodeRoundTripAndMalformedResilience() {
        val initial = mapOf(
            ShortcutAction.METRONOME_TOGGLE.id to "ctrl+m",
            ShortcutAction.STOP_ALL_AUDIO.id to "escape",
            ShortcutAction.HELP_SHORTCUT_KEYS.id to "f1",
            "unknown_action" to "Alt+9",
            ShortcutAction.PATH_TAB.id to "INVALID+KEY+!!!",
        )
        val encoded = ShortcutKeysEngine.encode(initial)
        val decoded = ShortcutKeysEngine.decode(encoded)

        assertEquals(3, decoded.size)
        assertEquals("Ctrl+M", decoded[ShortcutAction.METRONOME_TOGGLE.id])
        assertEquals("Esc", decoded[ShortcutAction.STOP_ALL_AUDIO.id])
        assertEquals("F1", decoded[ShortcutAction.HELP_SHORTCUT_KEYS.id])
        assertNull(decoded["unknown_action"])
        assertNull(decoded[ShortcutAction.PATH_TAB.id])

        assertTrue(ShortcutKeysEngine.decode(null).isEmpty())
        assertTrue(ShortcutKeysEngine.decode("").isEmpty())
        assertTrue(ShortcutKeysEngine.decode("malformed|===|bad=bad").isEmpty())
    }

    @Test
    fun backupCodecRoundTripsShortcutBindingsAndDefaultsEmptyWhenAbsent() {
        val original = UserProgress(
            shortcutKeyBindings = mapOf(
                ShortcutAction.HARMONY_TAB.id to "Alt+3",
                ShortcutAction.TONIC_DRONE_TOGGLE.id to "Ctrl+D",
            ),
        )
        val json = ProgressBackupCodec.encode(original)
        val imported = ProgressBackupCodec.decodeAndValidate(json, requireValidChecksum = true)
        assertTrue(imported is BackupImportResult.Success)
        val restored = (imported as BackupImportResult.Success).progress
        assertEquals(original.shortcutKeyBindings, restored.shortcutKeyBindings)

        // Legacy backup without shortcutKeyBindings field defaults to emptyMap()
        val legacyJson = ProgressBackupCodec.encode(UserProgress())
            .lines()
            .filterNot { it.contains("\"shortcutKeyBindings\"") || it.contains("\"integritySha256\"") }
            .joinToString("\n")
            .replace(",\n}", "\n}")
        val legacyResult = ProgressBackupCodec.decodeAndValidate(legacyJson, requireValidChecksum = false)
        assertTrue(legacyResult is BackupImportResult.Success)
        val legacyProgress = (legacyResult as BackupImportResult.Success).progress
        assertNotNull(legacyProgress.shortcutKeyBindings)
        assertTrue(legacyProgress.shortcutKeyBindings.isEmpty())
    }
}
