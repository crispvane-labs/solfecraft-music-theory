package au.curatedtech.musictheorymaster.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

data class CadencePalette(
    val canvasBase: Color,
    val surface: Color,
    val surfaceDim: Color,
    val surfaceContainerLowest: Color,
    val surfaceRecessed: Color,
    val cardSurface: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceFloating: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val surfaceBright: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val outline: Color,
    val outlineVariant: Color,
    val staveLine: Color,
    val cardBorder: Color,
    val subtleHairline: Color,
    val primary: Color,
    val electricViolet: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
    val secondary: Color,
    val luminousCyan: Color,
    val secondaryContainer: Color,
    val onSecondary: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val amberGold: Color,
    val tertiaryContainer: Color,
    val onTertiary: Color,
    val onTertiaryContainer: Color,
    val emerald: Color,
    val onEmerald: Color,
    val error: Color,
    val errorVivid: Color,
    val errorContainer: Color,
    val onError: Color,
    val onErrorContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val selectedTint: Color,
    val doneTint: Color,
    val staveBadgeFill: Color,
    val isLightTheme: Boolean,
)

val CadenceDarkPalette = CadencePalette(
    canvasBase = Color(0xFF0C0F17),
    surface = Color(0xFF10131B),
    surfaceDim = Color(0xFF10131B),
    surfaceContainerLowest = Color(0xFF0B0E16),
    surfaceRecessed = Color(0xFF121620),
    cardSurface = Color(0xFF161B26),
    surfaceContainerLow = Color(0xFF181B24),
    surfaceContainer = Color(0xFF1D1F28),
    surfaceFloating = Color(0xFF1E2536),
    surfaceContainerHigh = Color(0xFF272A33),
    surfaceContainerHighest = Color(0xFF32353E),
    surfaceBright = Color(0xFF363942),
    onSurface = Color(0xFFE0E2EE),
    onSurfaceVariant = Color(0xFFCBC3D7),
    inverseSurface = Color(0xFFE0E2EE),
    inverseOnSurface = Color(0xFF2D3039),
    outline = Color(0xFF958EA0),
    outlineVariant = Color(0xFF494454),
    staveLine = Color(0xFF94A3B8),
    cardBorder = Color(0x14FFFFFF),
    subtleHairline = Color(0x0AFFFFFF),
    primary = Color(0xFFD0BCFF),
    electricViolet = Color(0xFF8B5CF6),
    primaryContainer = Color(0xFFA078FF),
    onPrimary = Color(0xFF3C0091),
    onPrimaryContainer = Color(0xFF340080),
    inversePrimary = Color(0xFF6D3BD7),
    secondary = Color(0xFF4CD7F6),
    luminousCyan = Color(0xFF06B6D4),
    secondaryContainer = Color(0xFF03B5D3),
    onSecondary = Color(0xFF003640),
    onSecondaryContainer = Color(0xFF00424E),
    tertiary = Color(0xFFFFB95F),
    amberGold = Color(0xFFF59E0B),
    tertiaryContainer = Color(0xFFCA8100),
    onTertiary = Color(0xFF472A00),
    onTertiaryContainer = Color(0xFF3E2400),
    emerald = Color(0xFF10B981),
    onEmerald = Color(0xFF022C22),
    error = Color(0xFFFFB4AB),
    errorVivid = Color(0xFFEF4444),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
    heroStart = Color(0xFF211C38),
    heroEnd = Color(0xFF141D2B),
    selectedTint = Color(0xFF241E3E),
    doneTint = Color(0xFF132C38),
    staveBadgeFill = Color(0xFF152030),
    isLightTheme = false,
)

val CadenceSheetMusicLightPalette = CadencePalette(
    canvasBase = Color(0xFFF7F4EC),
    surface = Color(0xFFFAF8F2),
    surfaceDim = Color(0xFFF0ECE1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceRecessed = Color(0xFFEEEADF),
    cardSurface = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDFCF8),
    surfaceContainer = Color(0xFFF3EFE4),
    surfaceFloating = Color(0xFFE9E4D6),
    surfaceContainerHigh = Color(0xFFE2DDD0),
    surfaceContainerHighest = Color(0xFFDAD4C5),
    surfaceBright = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171923),
    onSurfaceVariant = Color(0xFF474E5E),
    inverseSurface = Color(0xFF1F2430),
    inverseOnSurface = Color(0xFFF7F4EC),
    outline = Color(0xFF5D6274),
    outlineVariant = Color(0xFFB8B2A4),
    staveLine = Color(0xFF334155),
    cardBorder = Color(0x24171923),
    subtleHairline = Color(0x14171923),
    primary = Color(0xFF5B21B6),
    electricViolet = Color(0xFF4C1D95),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF2E1065),
    inversePrimary = Color(0xFFD0BCFF),
    secondary = Color(0xFF0E7490),
    luminousCyan = Color(0xFF0E7490),
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF083344),
    tertiary = Color(0xFFB45309),
    amberGold = Color(0xFFB45309),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF451A03),
    emerald = Color(0xFF047857),
    onEmerald = Color(0xFFFFFFFF),
    error = Color(0xFFB91C1C),
    errorVivid = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF7F1D1D),
    heroStart = Color(0xFFECE6F8),
    heroEnd = Color(0xFFE2F1F5),
    selectedTint = Color(0xFFEDE9FE),
    doneTint = Color(0xFFD1FAE5),
    staveBadgeFill = Color(0xFFE8EEF5),
    isLightTheme = true,
)

val CadenceHighContrastPalette = CadencePalette(
    canvasBase = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFF1F5F9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceRecessed = Color(0xFFF1F5F9),
    cardSurface = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceFloating = Color(0xFFE2E8F0),
    surfaceContainerHigh = Color(0xFFCBD5E1),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    surfaceBright = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    onSurfaceVariant = Color(0xFF1E293B),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF0F172A),
    outlineVariant = Color(0xFF475569),
    staveLine = Color(0xFF000000),
    cardBorder = Color(0x88000000),
    subtleHairline = Color(0x40000000),
    primary = Color(0xFF3B0764),
    electricViolet = Color(0xFF3B0764),
    primaryContainer = Color(0xFFE9D5FF),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF1E0038),
    inversePrimary = Color(0xFFE9D5FF),
    secondary = Color(0xFF0C4A6E),
    luminousCyan = Color(0xFF0C4A6E),
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = Color(0xFF7C2D12),
    amberGold = Color(0xFF7C2D12),
    tertiaryContainer = Color(0xFFFFEDD5),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF431407),
    emerald = Color(0xFF064E3B),
    onEmerald = Color(0xFFFFFFFF),
    error = Color(0xFF7F1D1D),
    errorVivid = Color(0xFF991B1B),
    errorContainer = Color(0xFFFEE2E2),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF450A0A),
    heroStart = Color(0xFFF3E8FF),
    heroEnd = Color(0xFFE0F2FE),
    selectedTint = Color(0xFFE9D5FF),
    doneTint = Color(0xFFD1FAE5),
    staveBadgeFill = Color(0xFFE2E8F0),
    isLightTheme = true,
)

val CadenceEInkPaperPalette = CadencePalette(
    canvasBase = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFF2F2F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceRecessed = Color(0xFFEFEFEF),
    cardSurface = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFEFEFEF),
    surfaceFloating = Color(0xFFE0E0E0),
    surfaceContainerHigh = Color(0xFFD6D6D6),
    surfaceContainerHighest = Color(0xFFCCCCCC),
    surfaceBright = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    onSurfaceVariant = Color(0xFF1A1A1A),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFFFFFFF),
    outline = Color(0xFF000000),
    outlineVariant = Color(0xFF404040),
    staveLine = Color(0xFF000000),
    cardBorder = Color(0xFF000000),
    subtleHairline = Color(0xFF404040),
    primary = Color(0xFF000000),
    electricViolet = Color(0xFF1A1A1A),
    primaryContainer = Color(0xFFE0E0E0),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF000000),
    inversePrimary = Color(0xFFE0E0E0),
    secondary = Color(0xFF1A1A1A),
    luminousCyan = Color(0xFF262626),
    secondaryContainer = Color(0xFFE6E6E6),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF262626),
    amberGold = Color(0xFF262626),
    tertiaryContainer = Color(0xFFE6E6E6),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF000000),
    emerald = Color(0xFF000000),
    onEmerald = Color(0xFFFFFFFF),
    error = Color(0xFF000000),
    errorVivid = Color(0xFF000000),
    errorContainer = Color(0xFFE0E0E0),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF000000),
    heroStart = Color(0xFFF2F2F2),
    heroEnd = Color(0xFFE8E8E8),
    selectedTint = Color(0xFFE0E0E0),
    doneTint = Color(0xFFD6D6D6),
    staveBadgeFill = Color(0xFFEFEFEF),
    isLightTheme = true,
)

val CadenceDyslexiaPastelPalette = CadencePalette(
    canvasBase = Color(0xFFFAF5E4),
    surface = Color(0xFFFFFDF5),
    surfaceDim = Color(0xFFF3EDD9),
    surfaceContainerLowest = Color(0xFFFFFEF9),
    surfaceRecessed = Color(0xFFF1EBD6),
    cardSurface = Color(0xFFFFFDF5),
    surfaceContainerLow = Color(0xFFF8F3E1),
    surfaceContainer = Color(0xFFF1EBD6),
    surfaceFloating = Color(0xFFEAE3CB),
    surfaceContainerHigh = Color(0xFFE0D7BC),
    surfaceContainerHighest = Color(0xFFD5CCB0),
    surfaceBright = Color(0xFFFFFEF9),
    onSurface = Color(0xFF1C232B),
    onSurfaceVariant = Color(0xFF333D47),
    inverseSurface = Color(0xFF1C232B),
    inverseOnSurface = Color(0xFFFAF5E4),
    outline = Color(0xFF47525E),
    outlineVariant = Color(0xFF9C947D),
    staveLine = Color(0xFF2B3540),
    cardBorder = Color(0xFFC9BFA1),
    subtleHairline = Color(0xFFD8D0B8),
    primary = Color(0xFF234B7A),
    electricViolet = Color(0xFF2E5C8F),
    primaryContainer = Color(0xFFD5E4F5),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF102A49),
    inversePrimary = Color(0xFFB5CFF0),
    secondary = Color(0xFF1D5E52),
    luminousCyan = Color(0xFF1D5E52),
    secondaryContainer = Color(0xFFD2EBE5),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF0A332B),
    tertiary = Color(0xFF7A4414),
    amberGold = Color(0xFF7A4414),
    tertiaryContainer = Color(0xFFF7E1CC),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF3D1E04),
    emerald = Color(0xFF1A5E42),
    onEmerald = Color(0xFFFFFFFF),
    error = Color(0xFF8F1D24),
    errorVivid = Color(0xFF8F1D24),
    errorContainer = Color(0xFFFADADA),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF4A080C),
    heroStart = Color(0xFFF2EBDA),
    heroEnd = Color(0xFFE4EDE7),
    selectedTint = Color(0xFFE3ECF5),
    doneTint = Color(0xFFDDEEE7),
    staveBadgeFill = Color(0xFFEAE3CB),
    isLightTheme = true,
)

internal val cadenceActivePaletteState = mutableStateOf(CadenceDarkPalette)

// Elevation & tonal stacking surfaces (reactive to selected theme palette)
val CadenceCanvasBase: Color get() = cadenceActivePaletteState.value.canvasBase
val CadenceSurface: Color get() = cadenceActivePaletteState.value.surface
val CadenceSurfaceDim: Color get() = cadenceActivePaletteState.value.surfaceDim
val CadenceSurfaceContainerLowest: Color get() = cadenceActivePaletteState.value.surfaceContainerLowest
val CadenceSurfaceRecessed: Color get() = cadenceActivePaletteState.value.surfaceRecessed
val CadenceCardSurface: Color get() = cadenceActivePaletteState.value.cardSurface
val CadenceSurfaceContainerLow: Color get() = cadenceActivePaletteState.value.surfaceContainerLow
val CadenceSurfaceContainer: Color get() = cadenceActivePaletteState.value.surfaceContainer
val CadenceSurfaceFloating: Color get() = cadenceActivePaletteState.value.surfaceFloating
val CadenceSurfaceContainerHigh: Color get() = cadenceActivePaletteState.value.surfaceContainerHigh
val CadenceSurfaceContainerHighest: Color get() = cadenceActivePaletteState.value.surfaceContainerHighest
val CadenceSurfaceBright: Color get() = cadenceActivePaletteState.value.surfaceBright

// Content, borders, and musical stave ink
val CadenceOnSurface: Color get() = cadenceActivePaletteState.value.onSurface
val CadenceOnSurfaceVariant: Color get() = cadenceActivePaletteState.value.onSurfaceVariant
val CadenceInverseSurface: Color get() = cadenceActivePaletteState.value.inverseSurface
val CadenceInverseOnSurface: Color get() = cadenceActivePaletteState.value.inverseOnSurface
val CadenceOutline: Color get() = cadenceActivePaletteState.value.outline
val CadenceOutlineVariant: Color get() = cadenceActivePaletteState.value.outlineVariant
val CadenceStaveLine: Color get() = cadenceActivePaletteState.value.staveLine
val CadenceCardBorder: Color get() = cadenceActivePaletteState.value.cardBorder
val CadenceSubtleHairline: Color get() = cadenceActivePaletteState.value.subtleHairline

// Primary: Violet / Tonic
val CadencePrimary: Color get() = cadenceActivePaletteState.value.primary
val CadenceElectricViolet: Color get() = cadenceActivePaletteState.value.electricViolet
val CadencePrimaryContainer: Color get() = cadenceActivePaletteState.value.primaryContainer
val CadenceOnPrimary: Color get() = cadenceActivePaletteState.value.onPrimary
val CadenceOnPrimaryContainer: Color get() = cadenceActivePaletteState.value.onPrimaryContainer
val CadenceInversePrimary: Color get() = cadenceActivePaletteState.value.inversePrimary

// Secondary: Cyan / Subdominant & Discovery
val CadenceSecondary: Color get() = cadenceActivePaletteState.value.secondary
val CadenceLuminousCyan: Color get() = cadenceActivePaletteState.value.luminousCyan
val CadenceSecondaryContainer: Color get() = cadenceActivePaletteState.value.secondaryContainer
val CadenceOnSecondary: Color get() = cadenceActivePaletteState.value.onSecondary
val CadenceOnSecondaryContainer: Color get() = cadenceActivePaletteState.value.onSecondaryContainer

// Tertiary: Amber Gold / Dominant & Streak
val CadenceTertiary: Color get() = cadenceActivePaletteState.value.tertiary
val CadenceAmberGold: Color get() = cadenceActivePaletteState.value.amberGold
val CadenceTertiaryContainer: Color get() = cadenceActivePaletteState.value.tertiaryContainer
val CadenceOnTertiary: Color get() = cadenceActivePaletteState.value.onTertiary
val CadenceOnTertiaryContainer: Color get() = cadenceActivePaletteState.value.onTertiaryContainer

// Semantic feedback & panel tints
val CadenceEmerald: Color get() = cadenceActivePaletteState.value.emerald
val CadenceOnEmerald: Color get() = cadenceActivePaletteState.value.onEmerald
val CadenceError: Color get() = cadenceActivePaletteState.value.error
val CadenceErrorVivid: Color get() = cadenceActivePaletteState.value.errorVivid
val CadenceErrorContainer: Color get() = cadenceActivePaletteState.value.errorContainer
val CadenceOnError: Color get() = cadenceActivePaletteState.value.onError
val CadenceOnErrorContainer: Color get() = cadenceActivePaletteState.value.onErrorContainer
val CadenceHeroStart: Color get() = cadenceActivePaletteState.value.heroStart
val CadenceHeroEnd: Color get() = cadenceActivePaletteState.value.heroEnd
val CadenceSelectedTint: Color get() = cadenceActivePaletteState.value.selectedTint
val CadenceDoneTint: Color get() = cadenceActivePaletteState.value.doneTint
val CadenceStaveBadgeFill: Color get() = cadenceActivePaletteState.value.staveBadgeFill
val CadenceIsLightTheme: Boolean get() = cadenceActivePaletteState.value.isLightTheme
