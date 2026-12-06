package au.curatedtech.musictheorymaster.model

/**
 * Feature 91: Piano & Keyboard Hand-Span Ergonomics Voicing Checker.
 * Evaluates right-hand or left-hand chord spans against adjustable semitone reach limits
 * (e.g., 7-semitone child/small-hand span vs. 12-semitone octave) and suggests close-position
 * re-voicings with zero camera/biometric capture and non-medical educational framing.
 */
data class HandSpanVoicingReport(
    val inputMidi: List<Int>,
    val maxSpanSemitones: Int,
    val originalSpanSemitones: Int,
    val revoicedMidi: List<Int>,
    val revoicedSpanSemitones: Int,
    val strainCount: Int,
    val guidance: String,
    val parityToken: String
)

object HandSpanVoicingErgonomicsEngine {
    fun evaluateVoicing(
        midiNotes: List<Int> = listOf(60, 64, 67, 72),
        maxSpanSemitones: Int = 7,
        profileTag: String = "Child7st"
    ): HandSpanVoicingReport {
        val sorted = midiNotes.distinct().sorted()
        val limit = maxSpanSemitones.coerceIn(5, 14)
        val origSpan = if (sorted.size >= 2) sorted.last() - sorted.first() else 0
        val revoiced = if (origSpan <= limit || sorted.size < 2) {
            sorted
        } else {
            val base = sorted.first()
            sorted.map { n ->
                var v = n
                while (v - base > limit && v - 12 >= base) {
                    v -= 12
                }
                v
            }.distinct().sorted()
        }
        val finalSpan = if (revoiced.size >= 2) revoiced.last() - revoiced.first() else 0
        val strainCount = if (finalSpan > limit) 1 else 0
        val revoiceTag = if (strainCount == 0) "RevoiceOK" else "RollSuggested"
        val guidance = if (strainCount == 0) {
            "Fits comfortably within $limit semitones (final span: $finalSpan st). Educational ergonomics guide only."
        } else {
            "Span ($finalSpan st) exceeds $limit st — use a gentle rolled arpeggio or split across two hands."
        }
        val token = "HandSpan-$profileTag-$revoiceTag-${strainCount}Strain-NonMed"
        return HandSpanVoicingReport(
            inputMidi = sorted,
            maxSpanSemitones = limit,
            originalSpanSemitones = origSpan,
            revoicedMidi = revoiced,
            revoicedSpanSemitones = finalSpan,
            strainCount = strainCount,
            guidance = guidance,
            parityToken = token
        )
    }
}
