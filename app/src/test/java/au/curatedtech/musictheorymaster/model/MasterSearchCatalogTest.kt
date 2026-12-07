package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterSearchCatalogTest {
    @Test
    fun emptyQuery_returnsEmptyListToKeepPathClean() {
        assertTrue(MasterSearchCatalog.search("").isEmpty())
        assertTrue(MasterSearchCatalog.search("   ").isEmpty())
    }

    @Test
    fun search_findsTabsSectionsFeaturesSettingsAndBundledAssets() {
        val metronome = MasterSearchCatalog.search("metronome")
        assertTrue(metronome.any { it.target == MasterSearchCatalog.MasterJumpTarget.TOOLS_METRONOME })

        val harmony = MasterSearchCatalog.search("harmony")
        assertEquals(MasterSearchCatalog.MasterJumpTarget.TAB_HARMONY, harmony.first().target)

        val reminder = MasterSearchCatalog.search("streak reminder")
        assertTrue(reminder.any { it.target == MasterSearchCatalog.MasterJumpTarget.PATH_STREAK_REMINDER })

        val bravura = MasterSearchCatalog.search("bravura")
        assertTrue(bravura.any { it.id == "tools-p5-smufl" && it.target == MasterSearchCatalog.MasterJumpTarget.TOOLS_ROADMAP_400 })

        val license = MasterSearchCatalog.search("license")
        assertTrue(license.any { it.id == "tools-p8-licenses" && it.target == MasterSearchCatalog.MasterJumpTarget.TOOLS_LICENSES })

        val rhythm = MasterSearchCatalog.search("9/8 aksak")
        assertTrue(rhythm.any { it.target == MasterSearchCatalog.MasterJumpTarget.LESSON_RHYTHM_DRILL })
    }

    @Test
    fun deepScrollTargets_routeToExpectedHarmonyAndToolsSections() {
        assertEquals(
            MasterSearchCatalog.MasterJumpTarget.HARMONY_CADENCES,
            MasterSearchCatalog.search("cadence").first().target,
        )
        assertEquals(
            MasterSearchCatalog.MasterJumpTarget.HARMONY_BLOG_WCAG,
            MasterSearchCatalog.search("apa7").first().target,
        )
        assertEquals(
            MasterSearchCatalog.MasterJumpTarget.TOOLS_MIDI,
            MasterSearchCatalog.search("usb midi").first().target,
        )
        assertEquals(
            MasterSearchCatalog.MasterJumpTarget.TOOLS_BACKUP_PRIVACY,
            MasterSearchCatalog.search("merkle vault").first().target,
        )
        assertEquals(
            MasterSearchCatalog.MasterJumpTarget.TOOLS_PROFILES_PIN,
            MasterSearchCatalog.search("pin lock").first().target,
        )
        assertTrue(MasterSearchCatalog.MasterJumpTarget.HARMONY_CHORDS.isHarmonyTarget)
        assertTrue(!MasterSearchCatalog.MasterJumpTarget.HARMONY_CHORDS.isToolsTarget)
        assertTrue(MasterSearchCatalog.MasterJumpTarget.TOOLS_METRONOME.isToolsTarget)
        assertTrue(!MasterSearchCatalog.MasterJumpTarget.TOOLS_METRONOME.isHarmonyTarget)
    }
}
