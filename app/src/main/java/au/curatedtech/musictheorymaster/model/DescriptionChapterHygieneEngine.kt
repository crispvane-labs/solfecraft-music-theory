package au.curatedtech.musictheorymaster.model

/**
 * Feature 122: YouTube Studio & Kids Description & Chapter-Link Hygiene Guard.
 * Offline validator checking tutorial descriptions start at 00:00, include >= 3 timestamped
 * chapters spaced >= 10s apart, zero spam tags/clickbait, and Kids-safe compliance.
 */
data class DescriptionHygieneReport(
    val startsAtZero: Boolean,
    val chapterCount: Int,
    val minSpacingSec: Int,
    val spamCount: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object DescriptionChapterHygieneEngine {
    fun evaluateDescription(
        chaptersSec: List<Int> = listOf(0, 15, 35),
        spamCount: Int = 0,
        kidsSafe: Boolean = true
    ): DescriptionHygieneReport {
        val sorted = chaptersSec.distinct().sorted()
        val startsZero = sorted.firstOrNull() == 0
        val minGap = if (sorted.size >= 2) {
            sorted.zipWithNext { a, b -> b - a }.minOrNull() ?: 0
        } else 0
        val safeSpam = spamCount.coerceAtLeast(0)
        val ok = startsZero && sorted.size >= 3 && minGap >= 10 && safeSpam == 0 && kidsSafe
        val kidsTag = if (ok) "KidsOK" else "CheckDesc"
        val token = "DescCheck-00_00-${sorted.size}ch10s-${safeSpam}Spam-$kidsTag"
        return DescriptionHygieneReport(
            startsAtZero = startsZero,
            chapterCount = sorted.size,
            minSpacingSec = minGap,
            spamCount = safeSpam,
            kidsCompliant = ok,
            parityToken = token
        )
    }
}
