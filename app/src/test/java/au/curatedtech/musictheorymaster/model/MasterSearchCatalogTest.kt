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
        assertTrue(metronome.any { it.target == MasterSearchCatalog.MasterJumpTarget.TAB_TOOLS })

        val harmony = MasterSearchCatalog.search("harmony")
        assertEquals(MasterSearchCatalog.MasterJumpTarget.TAB_HARMONY, harmony.first().target)

        val reminder = MasterSearchCatalog.search("streak reminder")
        assertTrue(reminder.any { it.target == MasterSearchCatalog.MasterJumpTarget.PATH_STREAK_REMINDER })

        val bravura = MasterSearchCatalog.search("bravura")
        assertTrue(bravura.any { it.id == "tools-p5-smufl" })

        val license = MasterSearchCatalog.search("license")
        assertTrue(license.any { it.id == "tools-p8-licenses" })

        val rhythm = MasterSearchCatalog.search("9/8 aksak")
        assertTrue(rhythm.any { it.target == MasterSearchCatalog.MasterJumpTarget.LESSON_RHYTHM_DRILL })
    }
}
