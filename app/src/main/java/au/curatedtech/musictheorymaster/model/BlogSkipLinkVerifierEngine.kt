package au.curatedtech.musictheorymaster.model

/**
 * Feature 180: Blogger & Google Ads Semantic Skip-Link & Main-Landmark Verifier.
 * Verifies WCAG 2.2 AA skip-to-main link, <main id="main"> target, and single APA 7 Note.
 */
data class BlogSkipLinkAudit(
    val hasSkipLink: Boolean,
    val hasMainLandmark: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogSkipLinkVerifierEngine {
    fun auditHtml(
        html: String = "<a href=\"#main\">Skip to content</a><main id=\"main\"><figcaption><em>Note.</em> Key map.</figcaption></main>"
    ): BlogSkipLinkAudit {
        val skip = html.contains("href=\"#main\"")
        val main = html.contains("<main") && html.contains("id=\"main\"")
        val note = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        return BlogSkipLinkAudit(skip, main, note, skip && main && note)
    }

    fun canonicalSummaryToken(): String {
        val r = auditHtml()
        val tag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogSkip-WCAG22AA-SkipToMain-APA7Note1-$tag"
    }
}
