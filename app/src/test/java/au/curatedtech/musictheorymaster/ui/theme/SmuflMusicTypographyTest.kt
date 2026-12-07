package au.curatedtech.musictheorymaster.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmuflMusicTypographyTest {
    @Test
    fun smuflCodepoints_matchCanonicalStandardMusicFontLayout() {
        assertEquals("\uE050", SmuflMusicTypography.G_CLEF)
        assertEquals("\uE062", SmuflMusicTypography.F_CLEF)
        assertEquals("\uE05C", SmuflMusicTypography.C_CLEF)
        assertEquals("\uE262", SmuflMusicTypography.ACCIDENTAL_SHARP)
        assertEquals("\uE260", SmuflMusicTypography.ACCIDENTAL_FLAT)
        assertEquals("\uE261", SmuflMusicTypography.ACCIDENTAL_NATURAL)
        val strip = SmuflMusicTypography.sampleGlyphStrip()
        assertTrue(strip.contains(SmuflMusicTypography.G_CLEF))
        assertTrue(strip.contains(SmuflMusicTypography.DYNAMIC_FORTE))
    }

    @Test
    fun assetPaths_pointToBundledBravuraOflFonts() {
        assertEquals("fonts/Bravura.otf", SmuflMusicTypography.BRAVURA_ASSET_PATH)
        assertEquals("fonts/BravuraText.otf", SmuflMusicTypography.BRAVURA_TEXT_ASSET_PATH)
    }
}
