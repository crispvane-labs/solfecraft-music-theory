package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Feature 217: Zero-Mic Triplet & Tuplet Feel Subdivider.
 * Compares straight eighth (50/50), eighth-note triplet (33.3% x 3), and shuffle (66.7/33.3) ratios.
 */
object TripletFeelEngine {
    data class SubdivisionProfile(
        val label: String,
        val ratioLabel: String,
        val firstPct: Int,
        val stepMsAt120Bpm: Int
    )

    val straight = SubdivisionProfile("Straight 8ths", "1:1", 50, 250)
    val triplet = SubdivisionProfile("Triplet 8ths", "3:2", 33, (500.0 / 3.0).roundToInt())
    val shuffle = SubdivisionProfile("Shuffle 8ths", "2:1", 67, (1000.0 / 3.0).roundToInt())

    fun canonicalSummaryToken(): String =
        "TripFeel-Straight${straight.firstPct}-Trip${triplet.firstPct}-Shuf${shuffle.firstPct}-NoMic"
}
