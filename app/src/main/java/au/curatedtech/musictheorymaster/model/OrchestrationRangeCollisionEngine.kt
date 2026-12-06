package au.curatedtech.musictheorymaster.model

/**
 * Feature 83: Classical Orchestration & Family Ensemble Range-Collision Checker.
 * Uses Helmholtz (1863) low-interval clarity limits and voice-crossing checks.
 * Educational orchestration guidance only (non-medical).
 */

data class EnsemblePartVoicing(
    val partName: String,
    val midiNote: Int,
    val comfortMinMidi: Int,
    val comfortMaxMidi: Int,
)

data class OrchestrationCollisionReport(
    val parts: List<EnsemblePartVoicing>,
    val voiceCrossingCount: Int,
    val lowIntervalLimitOk: Boolean,
    val outOfComfortCount: Int,
    val nonMedicalNote: String,
    val parityToken: String,
)

object OrchestrationRangeCollisionEngine {

    const val NON_MEDICAL_NOTE = "Educational orchestration range guidance only; not medical advice."

    fun defaultFamilyQuartet(): List<EnsemblePartVoicing> = listOf(
        EnsemblePartVoicing("Treble / Flute", 72, 60, 84),
        EnsemblePartVoicing("Alto / Clarinet", 64, 55, 76),
        EnsemblePartVoicing("Tenor / Horn", 55, 48, 69),
        EnsemblePartVoicing("Bass / Cello", 48, 36, 60),
    )

    fun evaluateVoicing(parts: List<EnsemblePartVoicing> = defaultFamilyQuartet()): OrchestrationCollisionReport {
        val safeParts = if (parts.size >= 2) parts else defaultFamilyQuartet()
        var crossings = 0
        for (i in 0 until safeParts.lastIndex) {
            if (safeParts[i].midiNote < safeParts[i + 1].midiNote) {
                crossings += 1
            }
        }
        val bass = safeParts.last().midiNote
        val tenor = safeParts[safeParts.lastIndex - 1].midiNote
        val lowIntervalSemitones = tenor - bass
        // Helmholtz low-interval clarity: below C3 (MIDI 48), avoid close thirds/seconds (< 7 semitones)
        val lowLimitOk = if (bass < 48) lowIntervalSemitones >= 7 else lowIntervalSemitones >= 4
        val outOfComfort = safeParts.count { it.midiNote !in it.comfortMinMidi..it.comfortMaxMidi }
        val limTag = if (lowLimitOk) "LowLimOK" else "LowLimMuddy"
        val token = "OrchCheck-${safeParts.size}parts-$limTag-${crossings}Cross-NonMed"

        return OrchestrationCollisionReport(
            parts = safeParts,
            voiceCrossingCount = crossings,
            lowIntervalLimitOk = lowLimitOk,
            outOfComfortCount = outOfComfort,
            nonMedicalNote = NON_MEDICAL_NOTE,
            parityToken = token,
        )
    }
}
