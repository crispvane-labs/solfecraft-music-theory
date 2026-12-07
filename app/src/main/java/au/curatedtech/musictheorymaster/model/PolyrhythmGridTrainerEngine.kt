package au.curatedtech.musictheorymaster.model

/**
 * Feature 185: Zero-Mic Polyrhythm 4:3 & 3:2 Pulse-Grid Trainer.
 * Deterministic LCM grid calculations (3:2 -> LCM 6; 4:3 -> LCM 12) with zero mic permission.
 */
data class PolyrhythmGridSpec(
    val ratioLabel: String,
    val lcmSteps: Int,
    val upperHits: List<Int>,
    val lowerHits: List<Int>
)

object PolyrhythmGridTrainerEngine {
    val threeAgainstTwo = PolyrhythmGridSpec("3:2", 6, listOf(0, 2, 4), listOf(0, 3))
    val fourAgainstThree = PolyrhythmGridSpec("4:3", 12, listOf(0, 3, 6, 9), listOf(0, 4, 8))

    fun canonicalSummaryToken(): String =
        "PolyGrid-3vs2_LCM${threeAgainstTwo.lcmSteps}-4vs3_LCM${fourAgainstThree.lcmSteps}-NoMic"
}
