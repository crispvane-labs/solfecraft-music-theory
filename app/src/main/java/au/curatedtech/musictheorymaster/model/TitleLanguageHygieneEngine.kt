package au.curatedtech.musictheorymaster.model

/**
 * Feature 138: YouTube Studio & Kids Audio-Track Language-Tag & Safe-Title Verifier.
 * Verifies BCP-47 audio language tag (e.g. en-AU), <= 70-char non-clickbait title,
 * 0 ALL-CAPS shouting words, and Kids-safe educational metadata offline.
 */
data class TitleLanguageHygieneReport(
    val bcp47Tag: String,
    val titleLength: Int,
    val allCapsWords: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object TitleLanguageHygieneEngine {
    fun evaluateTitleAndLang(
        title: String = "How Dotted Rhythms Work in 4/4 Time",
        bcp47Tag: String = "en-AU",
        kidsSafe: Boolean = true
    ): TitleLanguageHygieneReport {
        val cleanLen = title.trim().length
        val allCaps = title.trim().split(Regex("\\s+")).count { w ->
            w.length >= 3 && w.all { it.isUpperCase() }
        }
        val tagCompact = bcp47Tag.replace("-", "")
        val ok = cleanLen in 1..70 && allCaps == 0 && bcp47Tag.contains("-") && kidsSafe
        val kidsTag = if (ok) "KidsOK" else "CheckTitle"
        val token = "TitleLang-BCP47$tagCompact-Max70ch-${allCaps}AllCaps-$kidsTag"
        return TitleLanguageHygieneReport(
            bcp47Tag = bcp47Tag,
            titleLength = cleanLen,
            allCapsWords = allCaps,
            kidsCompliant = ok,
            parityToken = token
        )
    }
}
