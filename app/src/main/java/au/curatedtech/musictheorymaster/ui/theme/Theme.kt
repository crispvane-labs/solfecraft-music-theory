package au.curatedtech.musictheorymaster.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(
    val id: String,
    val label: String,
    val subtitle: String,
) {
    MidnightDark(
        id = "midnight_dark",
        label = "Midnight",
        subtitle = "Studio dark",
    ),
    SheetMusicLight(
        id = "sheet_light",
        label = "Sheet Paper",
        subtitle = "Ivory paper",
    ),
    HighContrastInk(
        id = "high_contrast",
        label = "High Contrast",
        subtitle = "Bold white ink",
    ),
    EInkPaper(
        id = "eink_paper",
        label = "E-Ink Paper",
        subtitle = "Boox / Bigme",
    ),
    DyslexiaPastel(
        id = "dyslexia_pastel",
        label = "Dyslexia Pastel",
        subtitle = "Anti-glare cream",
    ),
    ;

    companion object {
        fun byId(id: String?): AppThemeMode = entries.firstOrNull { it.id == id } ?: MidnightDark
    }
}

fun paletteForThemeMode(mode: AppThemeMode): CadencePalette = when (mode) {
    AppThemeMode.MidnightDark -> CadenceDarkPalette
    AppThemeMode.SheetMusicLight -> CadenceSheetMusicLightPalette
    AppThemeMode.HighContrastInk -> CadenceHighContrastPalette
    AppThemeMode.EInkPaper -> CadenceEInkPaperPalette
    AppThemeMode.DyslexiaPastel -> CadenceDyslexiaPastelPalette
}

fun colorSchemeForPalette(palette: CadencePalette): ColorScheme = if (palette.isLightTheme) {
    lightColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        inversePrimary = palette.inversePrimary,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = palette.tertiary,
        onTertiary = palette.onTertiary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onTertiaryContainer,
        background = palette.canvasBase,
        onBackground = palette.onSurface,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceContainerHighest,
        onSurfaceVariant = palette.onSurfaceVariant,
        surfaceTint = palette.primary,
        inverseSurface = palette.inverseSurface,
        inverseOnSurface = palette.inverseOnSurface,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
        surfaceDim = palette.surfaceDim,
        surfaceBright = palette.surfaceBright,
        surfaceContainerLowest = palette.surfaceContainerLowest,
        surfaceContainerLow = palette.surfaceContainerLow,
        surfaceContainer = palette.surfaceContainer,
        surfaceContainerHigh = palette.surfaceContainerHigh,
        surfaceContainerHighest = palette.surfaceContainerHighest,
    )
} else {
    darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.primaryContainer,
        onPrimaryContainer = palette.onPrimaryContainer,
        inversePrimary = palette.inversePrimary,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSecondaryContainer,
        tertiary = palette.tertiary,
        onTertiary = palette.onTertiary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onTertiaryContainer,
        background = palette.canvasBase,
        onBackground = palette.onSurface,
        surface = palette.surface,
        onSurface = palette.onSurface,
        surfaceVariant = palette.surfaceContainerHighest,
        onSurfaceVariant = palette.onSurfaceVariant,
        surfaceTint = palette.primary,
        inverseSurface = palette.inverseSurface,
        inverseOnSurface = palette.inverseOnSurface,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
        surfaceDim = palette.surfaceDim,
        surfaceBright = palette.surfaceBright,
        surfaceContainerLowest = palette.surfaceContainerLowest,
        surfaceContainerLow = palette.surfaceContainerLow,
        surfaceContainer = palette.surfaceContainer,
        surfaceContainerHigh = palette.surfaceContainerHigh,
        surfaceContainerHighest = palette.surfaceContainerHighest,
    )
}

val CadenceDarkColorScheme = colorSchemeForPalette(CadenceDarkPalette)

val CadenceShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun MusicTheoryMasterTheme(
    themeMode: AppThemeMode = AppThemeMode.MidnightDark,
    content: @Composable () -> Unit,
) {
    val palette = paletteForThemeMode(themeMode)
    if (cadenceActivePaletteState.value != palette) {
        cadenceActivePaletteState.value = palette
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view)?.let { controller ->
                controller.isAppearanceLightStatusBars = palette.isLightTheme
                controller.isAppearanceLightNavigationBars = palette.isLightTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorSchemeForPalette(palette),
        typography = CadenceTypography,
        shapes = CadenceShapes,
        content = content,
    )
}
