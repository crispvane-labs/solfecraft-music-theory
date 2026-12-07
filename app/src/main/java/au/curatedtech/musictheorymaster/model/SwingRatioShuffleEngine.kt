package au.curatedtech.musictheorymaster.model

/**
 * Feature 177: Zero-Mic Swing-Ratio & Shuffle-Feel Trainer.
 * Contrasts Straight (50/50 = 1:1) and Triplet Swing (67/33 = 2:1) eighth-note subdivision feels.
 */
data class SwingFeelSpec(
    val label: String,
    val firstEighthPercent: Int,
    val secondEighthPercent: Int
)

object SwingRatioShuffleEngine {
    val straight = SwingFeelSpec("Straight (1:1)", 50, 50)
    val tripletSwing = SwingFeelSpec("Triplet Swing (2:1)", 67, 33)

    fun canonicalSummaryToken(): String =
        "SwingLab-Straight${straight.firstEighthPercent}pct-Triplet${tripletSwing.firstEighthPercent}pct-NoMic"
}
