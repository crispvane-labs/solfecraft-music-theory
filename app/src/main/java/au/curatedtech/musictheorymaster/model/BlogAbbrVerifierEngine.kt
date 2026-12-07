package au.curatedtech.musictheorymaster.model

/**
 * Feature 212: Blogger & Google Ads Semantic Abbreviation (<abbr title>) Verifier.
 * Verifies WCAG 2.2 SC 3.1.4 <abbr title="..."> expansions and single APA 7 Note.
 */
data class BlogAbbrAudit(
    val hasAbbrTitle: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogAbbrVerifierEngine {
    fun auditHtml(
        html: String = "<p><abbr title=\"Beats Per Minute\">BPM</abbr> guide.</p><figcaption><em>Note.</em> Tempo chart.</figcaption>"
    ): BlogAbbrAudit {
        val hasAbbr = Regex("<abbr title=\"[^\"]+\">[^<]+</abbr>").containsMatchIn(html)
        val note = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        return BlogAbbrAudit(hasAbbr, note, hasAbbr && note)
    }

    fun canonicalSummaryToken(): String {
        val r = auditHtml()
        val tag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-$tag"
    }
}
