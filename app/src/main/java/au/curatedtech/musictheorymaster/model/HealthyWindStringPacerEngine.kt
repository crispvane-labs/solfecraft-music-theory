package au.curatedtech.musictheorymaster.model

data class WindStringPacerPlan(
    val presetId: String,
    val displayLabel: String,
    val playBars: Int,
    val restBars: Int,
    val ratioTag: String,
    val continuousEmbouchureCapMin: Int,
    val bpm: Int,
    val bowZonesTag: String,
    val nonMedicalDisclaimer: String,
    val cueFrequenciesHz: List<Double>,
    val parityToken: String,
)

/**
 * Feature 79: Young Brass, Woodwind & Bowed-String Rest-Ratio & Bow-Division Pacer.
 * Encourages balanced phrase-to-rest cycles and ergonomic bow-fraction habits for school-band
 * and Suzuki beginners under strict non-medical educational framing.
 */
object HealthyWindStringPacerEngine {
    const val NON_MEDICAL_DISCLAIMER =
        "Educational music-practice pacing only; not medical advice. Stop and rest whenever fatigued."

    fun buildPacerPlan(
        presetId: String = "BrassWindBeginner",
        playBars: Int = 4,
        restBars: Int = 4,
        embouchureCapMin: Int = 10,
        bpm: Int = 72,
    ): WindStringPacerPlan {
        val safePlay = playBars.coerceIn(1, 16)
        val safeRest = restBars.coerceIn(1, 16)
        val g = gcd(safePlay, safeRest)
        val ratioTag = "${safePlay / g}to${safeRest / g}"
        val safeCap = embouchureCapMin.coerceIn(5, 20)
        val safeBpm = bpm.coerceIn(52, 120)
        val bowZones = "WB_LH_UH"
        val displayLabel = when (presetId) {
            "BowedStringSuzuki" -> "Suzuki Bowed String (WB / LH / UH)"
            "WoodwindIntermediate" -> "Woodwind Phrase & Breath Pacer"
            else -> "Beginner Brass/Wind 1:1 Rest Pacer"
        }

        val parityToken = "WindStringSafe-Ratio$ratioTag-Cap${safeCap}m-Bow$bowZones-NonMed"

        return WindStringPacerPlan(
            presetId = presetId,
            displayLabel = displayLabel,
            playBars = safePlay,
            restBars = safeRest,
            ratioTag = ratioTag,
            continuousEmbouchureCapMin = safeCap,
            bpm = safeBpm,
            bowZonesTag = bowZones,
            nonMedicalDisclaimer = NON_MEDICAL_DISCLAIMER,
            cueFrequenciesHz = listOf(261.63, 329.63, 392.00, 523.25),
            parityToken = parityToken,
        )
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }
}
