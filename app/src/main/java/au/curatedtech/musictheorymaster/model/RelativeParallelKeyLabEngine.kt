package au.curatedtech.musictheorymaster.model

/**
 * Feature 179: Offline Relative-Major & Parallel-Minor Key-Pair Lab.
 * Maps C Major to its Relative Minor (A Minor, 0 accidentals) and Parallel Minor (C Minor, 3 flats).
 */
data class KeyPairMapping(
    val majorKey: String,
    val relativeMinor: String,
    val relativeAccidentals: Int,
    val parallelMinor: String,
    val parallelFlats: Int
)

object RelativeParallelKeyLabEngine {
    val cMajorPair = KeyPairMapping("C Major", "A Minor", 0, "C Minor", 3)

    fun canonicalSummaryToken(): String =
        "KeyPairLab-CMaj-RelAMin${cMajorPair.relativeAccidentals}Acc-ParCMin${cMajorPair.parallelFlats}b-Offline"
}
