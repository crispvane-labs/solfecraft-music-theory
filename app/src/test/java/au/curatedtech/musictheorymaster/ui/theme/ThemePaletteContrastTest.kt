package au.curatedtech.musictheorymaster.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ThemePaletteContrastTest {

    @Test
    fun allPalettesMeetWcagContrastThresholds() {
        val darkRatio = contrastRatio(CadenceDarkPalette.onSurface, CadenceDarkPalette.canvasBase)
        assertTrue("Dark onSurface/canvasBase contrast=$darkRatio", darkRatio >= 7.0)
        assertTrue(contrastRatio(CadenceDarkPalette.onSurfaceVariant, CadenceDarkPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceDarkPalette.staveLine, CadenceDarkPalette.surfaceRecessed) >= 4.5)
        assertFalse(CadenceDarkPalette.isLightTheme)

        // Sheet-Music Light (Warm Ivory Paper + Deep Ink)
        assertTrue(CadenceSheetMusicLightPalette.isLightTheme)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.onSurface, CadenceSheetMusicLightPalette.canvasBase) >= 7.0)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.onSurface, CadenceSheetMusicLightPalette.cardSurface) >= 7.0)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.onSurfaceVariant, CadenceSheetMusicLightPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.staveLine, CadenceSheetMusicLightPalette.surfaceRecessed) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.primary, CadenceSheetMusicLightPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.primary, CadenceSheetMusicLightPalette.onPrimary) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.secondary, CadenceSheetMusicLightPalette.onSecondary) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.emerald, CadenceSheetMusicLightPalette.onEmerald) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.error, CadenceSheetMusicLightPalette.onError) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.amberGold, CadenceSheetMusicLightPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceSheetMusicLightPalette.errorVivid, CadenceSheetMusicLightPalette.cardSurface) >= 4.5)

        // High-Contrast Ink (Pure White + AAA Black Ink)
        assertTrue(CadenceHighContrastPalette.isLightTheme)
        assertTrue(contrastRatio(CadenceHighContrastPalette.onSurface, CadenceHighContrastPalette.canvasBase) >= 15.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.onSurfaceVariant, CadenceHighContrastPalette.cardSurface) >= 7.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.staveLine, CadenceHighContrastPalette.surfaceRecessed) >= 10.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.primary, CadenceHighContrastPalette.onPrimary) >= 7.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.secondary, CadenceHighContrastPalette.onSecondary) >= 7.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.emerald, CadenceHighContrastPalette.onEmerald) >= 7.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.errorVivid, CadenceHighContrastPalette.cardSurface) >= 7.0)
        assertTrue(contrastRatio(CadenceHighContrastPalette.amberGold, CadenceHighContrastPalette.cardSurface) >= 7.0)

        // Dyslexia Pastel (Anti-Glare Warm Cream + High-Legibility Slate Ink)
        assertTrue(CadenceDyslexiaPastelPalette.isLightTheme)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.onSurface, CadenceDyslexiaPastelPalette.canvasBase) >= 7.0)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.onSurface, CadenceDyslexiaPastelPalette.cardSurface) >= 7.0)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.onSurfaceVariant, CadenceDyslexiaPastelPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.staveLine, CadenceDyslexiaPastelPalette.surfaceRecessed) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.primary, CadenceDyslexiaPastelPalette.onPrimary) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.secondary, CadenceDyslexiaPastelPalette.onSecondary) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.emerald, CadenceDyslexiaPastelPalette.onEmerald) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.errorVivid, CadenceDyslexiaPastelPalette.cardSurface) >= 4.5)
        assertTrue(contrastRatio(CadenceDyslexiaPastelPalette.amberGold, CadenceDyslexiaPastelPalette.cardSurface) >= 4.5)
    }

    @Test
    fun appThemeModeAllowlistClampsInvalidIdsToMidnightDark() {
        assertEquals(AppThemeMode.MidnightDark, AppThemeMode.byId("midnight_dark"))
        assertEquals(AppThemeMode.SheetMusicLight, AppThemeMode.byId("sheet_light"))
        assertEquals(AppThemeMode.HighContrastInk, AppThemeMode.byId("high_contrast"))
        assertEquals(AppThemeMode.EInkPaper, AppThemeMode.byId("eink_paper"))
        assertEquals(AppThemeMode.DyslexiaPastel, AppThemeMode.byId("dyslexia_pastel"))
        assertEquals(AppThemeMode.MidnightDark, AppThemeMode.byId(null))
        assertEquals(AppThemeMode.MidnightDark, AppThemeMode.byId("../evil"))
        assertEquals(AppThemeMode.MidnightDark, AppThemeMode.byId("javascript:alert(1)"))
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = relativeLuminance(a)
        val l2 = relativeLuminance(b)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(v: Float): Double = if (v <= 0.03928f) {
            v / 12.92
        } else {
            ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }
}
