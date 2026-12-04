package au.curatedtech.musictheorymaster.model

enum class CvdPreset(val id: String, val label: String) {
    StandardChroma("standard", "Standard Chroma"),
    Protanopia("protanopia", "Protanopia"),
    Deuteranopia("deuteranopia", "Deuteranopia"),
    Tritanopia("tritanopia", "Tritanopia"),
    Achromatopsia("achromatopsia", "Achromatopsia"),
}

enum class NoteheadShape(val symbol: String, val spokenName: String) {
    Circle("●", "Circle"),
    Square("■", "Square"),
    TriangleUp("▲", "Triangle"),
    Diamond("◆", "Diamond"),
    Pentagon("⬟", "Pentagon"),
    Hexagon("⬢", "Hexagon"),
    Star("★", "Star"),
    HalfMoon("◐", "Half Moon"),
    Plus("✚", "Cross"),
    Chevron("➤", "Chevron"),
    Oval("⬮", "Oval"),
    Ring("◎", "Ring"),
}

data class DualCodedPitchSpec(
    val pitchClass: Int,
    val pitchInitial: String,
    val shape: NoteheadShape,
    val shapeSymbol: String,
    val colorHex: Long,
)

data class SensoryCalmProfile(
    val enabled: Boolean = false,
    val untimedDrills: Boolean = true,
    val muteErrorBuzzers: Boolean = true,
    val softenAudioEnvelope: Boolean = true,
    val hideCountdownAndStreaks: Boolean = true,
    val microSessionMinutes: Int = 3,
)

data class MicroSessionStage(
    val stepNumber: Int,
    val title: String,
    val durationSeconds: Int,
    val guidance: String,
)

object SensoryCalmAccessibilityEngine {

    private val pitchInitials = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

    private val shapeOrder = listOf(
        NoteheadShape.Circle,
        NoteheadShape.Ring,
        NoteheadShape.Square,
        NoteheadShape.HalfMoon,
        NoteheadShape.TriangleUp,
        NoteheadShape.Diamond,
        NoteheadShape.Plus,
        NoteheadShape.Pentagon,
        NoteheadShape.Chevron,
        NoteheadShape.Hexagon,
        NoteheadShape.Oval,
        NoteheadShape.Star,
    )

    private val standardHex = listOf(
        0xFFE6194B, 0xFFF58231, 0xFFFFE119, 0xFFBFEF45,
        0xFF3CB44B, 0xFF42D4F4, 0xFF4363D8, 0xFF911EB4,
        0xFFF032E6, 0xFFA9A9A9, 0xFF800000, 0xFF000075,
    )

    // Okabe-Ito derived high-separability palettes avoiding red/green conflation
    private val protanDeutanHex = listOf(
        0xFF0072B2, 0xFF56B4E9, 0xFFE69F00, 0xFFF0E442,
        0xFF009E73, 0xFFCC79A7, 0xFF004D40, 0xFF1E88E5,
        0xFFD81B60, 0xFFFFC107, 0xFF332288, 0xFF88CCEE,
    )

    private val tritanHex = listOf(
        0xFFD55E00, 0xFFCC79A7, 0xFF009E73, 0xFF56B4E9,
        0xFF882255, 0xFF44AA99, 0xFF117733, 0xFF332288,
        0xFFAA4499, 0xFF88CCEE, 0xFF999933, 0xFF661100,
    )

    private val achromatoHex = listOf(
        0xFF000000, 0xFF222222, 0xFF3A3A3A, 0xFF525252,
        0xFF686868, 0xFF7E7E7E, 0xFF1A1A1A, 0xFF4A4A4A,
        0xFF606060, 0xFF303030, 0xFF747474, 0xFF111111,
    )

    fun envelopeGainMultiplier(profile: SensoryCalmProfile): Float =
        if (profile.enabled && profile.softenAudioEnvelope) 0.65f else 1.0f

    fun shouldPlayErrorBuzzer(profile: SensoryCalmProfile): Boolean =
        !(profile.enabled && profile.muteErrorBuzzers)

    fun shouldShowPressureUi(profile: SensoryCalmProfile): Boolean =
        !(profile.enabled && profile.hideCountdownAndStreaks)

    fun buildThreeMinuteCalmScaffold(): List<MicroSessionStage> = listOf(
        MicroSessionStage(
            stepNumber = 1,
            title = "Warm-Up Listening",
            durationSeconds = 60,
            guidance = "Hear one tonic cadence slowly at 65% softened envelope volume.",
        ),
        MicroSessionStage(
            stepNumber = 2,
            title = "Untimed Pattern Exploration",
            durationSeconds = 60,
            guidance = "Compare intervals or chords freely with zero countdowns or penalty buzzers.",
        ),
        MicroSessionStage(
            stepNumber = 3,
            title = "Calm Retention Check",
            durationSeconds = 60,
            guidance = "Confirm one gentle takeaway item before resting.",
        ),
    )

    fun paletteForCvd(preset: CvdPreset): List<DualCodedPitchSpec> {
        val hexes = when (preset) {
            CvdPreset.StandardChroma -> standardHex
            CvdPreset.Protanopia, CvdPreset.Deuteranopia -> protanDeutanHex
            CvdPreset.Tritanopia -> tritanHex
            CvdPreset.Achromatopsia -> achromatoHex
        }
        return (0 until 12).map { pc ->
            val shape = shapeOrder[pc]
            DualCodedPitchSpec(
                pitchClass = pc,
                pitchInitial = pitchInitials[pc],
                shape = shape,
                shapeSymbol = shape.symbol,
                colorHex = hexes[pc],
            )
        }
    }
}
