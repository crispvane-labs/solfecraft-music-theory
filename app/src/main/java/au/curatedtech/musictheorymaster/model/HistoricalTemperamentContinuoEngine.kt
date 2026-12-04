package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Historical Temperaments (16th-18th c.) & Baroque Figured-Bass Continuo Workbench.
 * Exact integer tenth-cent tables guarantee bit-identical cross-runtime parity.
 */

enum class HistoricalTemperament(
    val code: String,
    val displayName: String,
    val tenthCentsFromC: List<Int>,
) {
    WERCKMEISTER_III(
        code = "WerckIII",
        displayName = "Werckmeister III (1691)",
        tenthCentsFromC = listOf(0, 902, 1922, 2941, 3902, 4980, 5883, 6961, 7922, 8883, 9961, 10922),
    ),
    QUARTER_COMMA_MEANTONE(
        code = "MeantoneQC",
        displayName = "Quarter-Comma Meantone (1523)",
        tenthCentsFromC = listOf(0, 760, 1932, 3103, 3863, 5034, 5795, 6966, 7726, 8897, 10068, 10829),
    ),
    KIRNBERGER_III(
        code = "KirnIII",
        displayName = "Kirnberger III (1779)",
        tenthCentsFromC = listOf(0, 902, 1932, 2941, 3863, 4980, 5902, 6966, 7922, 8897, 9961, 10883),
    ),
    VALLOTTI(
        code = "Vallotti",
        displayName = "Vallotti Well-Temperament (1754)",
        tenthCentsFromC = listOf(0, 941, 1961, 2980, 3922, 5020, 5922, 6980, 7961, 8941, 10000, 10902),
    ),
    PYTHAGOREAN(
        code = "Pythag",
        displayName = "Pythagorean 3:2 Fifths",
        tenthCentsFromC = listOf(0, 1137, 2039, 2941, 4078, 4980, 6117, 7020, 8157, 9059, 9961, 11098),
    ),
}

data class ContinuoRealizationResult(
    val temperament: HistoricalTemperament,
    val concertA4Hz: Int,
    val fifthCgCentsRounded: Int,
    val figureSymbol: String,
    val realizedMidiNotes: List<Int>,
    val parityToken: String,
)

object HistoricalTemperamentContinuoEngine {

    private val figuredIntervals = mapOf(
        "5/3" to listOf(0, 4, 7),
        "6" to listOf(0, 3, 8),
        "6/4" to listOf(0, 5, 9),
        "6/5" to listOf(0, 3, 7, 8),
        "4/3" to listOf(0, 3, 5, 9),
        "4/2" to listOf(0, 2, 6, 9),
    )

    fun realizeContinuo(
        temperament: HistoricalTemperament = HistoricalTemperament.WERCKMEISTER_III,
        concertA4Hz: Int = 415,
        bassMidi: Int = 52, // E3
        figureSymbol: String = "6/5",
    ): ContinuoRealizationResult {
        val safeA4 = concertA4Hz.coerceIn(392, 466)
        val fifthCents = (temperament.tenthCentsFromC[7] + 5) / 10
        val intervals = figuredIntervals[figureSymbol] ?: figuredIntervals.getValue("6/5")
        val midiNotes = intervals.map { (bassMidi + it).coerceIn(21, 108) }
        val figCode = figureSymbol.replace("/", "")
        val token = "${temperament.code}-A$safeA4-${fifthCents}c-FB$figCode:${midiNotes.joinToString(",")}"
        return ContinuoRealizationResult(
            temperament = temperament,
            concertA4Hz = safeA4,
            fifthCgCentsRounded = fifthCents,
            figureSymbol = figureSymbol,
            realizedMidiNotes = midiNotes,
            parityToken = token,
        )
    }
}
