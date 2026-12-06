package au.curatedtech.musictheorymaster.model

/**
 * Feature 89: Zero-Mic Chorale Phrase-Breathing Pacer (Pre-1931 Public Domain).
 * Guides vocalists, recorder, and wind/piano students through 4-bar phrase-breathing marks
 * with calm visual pacing, zero microphone permission, and non-medical educational framing.
 */
data class ChoralePhrasePreset(
    val id: String,
    val title: String,
    val publicDomainYear: Int,
    val barCount: Int,
    val breathMarkBars: List<Int>,
    val midiNotes: List<Int>,
    val breathGuideText: String
)

data class PhraseBreathingPlan(
    val preset: ChoralePhrasePreset,
    val nonMedicalNotice: String,
    val parityToken: String
)

object ChoralePhraseBreathingEngine {
    const val NON_MEDICAL_NOTICE =
        "Educational musical phrasing pacer only — not medical, respiratory, or clinical advice. Breathe comfortably at any time."

    val PRESETS: List<ChoralePhrasePreset> = listOf(
        ChoralePhrasePreset(
            id = "tallis_canon_1567",
            title = "Tallis' Canon (1567, PD)",
            publicDomainYear = 1567,
            barCount = 4,
            breathMarkBars = listOf(2, 4),
            midiNotes = listOf(67, 67, 66, 67, 67, 69, 69, 71),
            breathGuideText = "Bar 1–2: smooth legato -> Bar 2 comma (gentle breath) -> Bar 3–4 -> Bar 4 release"
        ),
        ChoralePhrasePreset(
            id = "ode_to_joy_1824",
            title = "Ode to Joy (1824, PD)",
            publicDomainYear = 1824,
            barCount = 4,
            breathMarkBars = listOf(2, 4),
            midiNotes = listOf(64, 64, 65, 67, 67, 65, 64, 62),
            breathGuideText = "Bar 1–2: steady phrase -> Bar 2 comma -> Bar 3–4: gentle taper"
        )
    )

    fun buildPlan(presetIndex: Int = 0): PhraseBreathingPlan {
        val preset = PRESETS[presetIndex.coerceIn(0, PRESETS.lastIndex)]
        val token = "BreathPhrase-PD${preset.publicDomainYear}-${preset.barCount}bars-${preset.breathMarkBars.size}Breath-NonMed-NoMic"
        return PhraseBreathingPlan(
            preset = preset,
            nonMedicalNotice = NON_MEDICAL_NOTICE,
            parityToken = token
        )
    }
}
