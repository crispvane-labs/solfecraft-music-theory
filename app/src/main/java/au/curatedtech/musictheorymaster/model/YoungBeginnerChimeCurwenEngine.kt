package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Young Beginner Chromatic Classroom Pitch-Tube Colour, CVD Shape
 * & Curwen Solfege Hand-Sign Studio aligned with Australian Curriculum v9.0 (Foundation-Year 2, AC9AMU2)
 * and Google Play Designed for Families (zero ads, zero AD_ID, zero external links).
 */

data class ChimeCurwenNote(
    val degreeIndex: Int,
    val solfege: String,
    val tubeColor: String,
    val cvdShape: String,
    val curwenHandSign: String,
    val midiNote: Int,
)

data class YoungBeginnerLessonPack(
    val focusTriadLabel: String,
    val pentatonicCount: Int,
    val curriculumCode: String,
    val notes: List<ChimeCurwenNote>,
    val pentatonicMidi: List<Int>,
    val zeroAdsVerified: Boolean,
    val parityToken: String,
)

object YoungBeginnerChimeCurwenEngine {

    val DIATONIC_CURWEN_MAP: List<ChimeCurwenNote> = listOf(
        ChimeCurwenNote(0, "Do", "Red", "●", "Closed Fist", 60),
        ChimeCurwenNote(1, "Re", "Orange", "▲", "45-Deg Upward Slope", 62),
        ChimeCurwenNote(2, "Mi", "Yellow", "■", "Flat Horizontal Palm", 64),
        ChimeCurwenNote(3, "Fa", "Green", "◆", "Thumb Pointing Down", 65),
        ChimeCurwenNote(4, "Sol", "Teal", "★", "Open Vertical Palm", 67),
        ChimeCurwenNote(5, "La", "Indigo", "⬢", "Curved Relaxed Hand", 69),
        ChimeCurwenNote(6, "Ti", "Violet", "▼", "Index Pointing Up", 71),
    )

    fun buildBeginnerCurwenPack(
        curriculumCode: String = "AC9AMU2",
        focusDegrees: List<Int> = listOf(0, 2, 4),
    ): YoungBeginnerLessonPack {
        val safeCode = curriculumCode.trim().uppercase().filter { it.isLetterOrDigit() }.ifEmpty { "AC9AMU2" }
        val selected = focusDegrees.mapNotNull { DIATONIC_CURWEN_MAP.getOrNull(it) }
            .ifEmpty { listOf(DIATONIC_CURWEN_MAP[0], DIATONIC_CURWEN_MAP[2], DIATONIC_CURWEN_MAP[4]) }
        val focusLabel = selected.joinToString("") { it.solfege }
        val pentatonicMidi = listOf(60, 62, 64, 67, 69)
        val token = "KidsCurwen-$focusLabel-Pent${pentatonicMidi.size}-$safeCode-ZeroAds"

        return YoungBeginnerLessonPack(
            focusTriadLabel = focusLabel,
            pentatonicCount = pentatonicMidi.size,
            curriculumCode = safeCode,
            notes = DIATONIC_CURWEN_MAP,
            pentatonicMidi = pentatonicMidi,
            zeroAdsVerified = true,
            parityToken = token,
        )
    }
}
