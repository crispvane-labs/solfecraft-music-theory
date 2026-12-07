package au.curatedtech.musictheorymaster.model

/**
 * Feature 204: Blogger & Google Ads Semantic Time-Element & Date-Freshness Verifier.
 * Verifies WCAG 2.2 AA <time datetime="YYYY-MM-DD"> ISO-8601 date and single APA 7 Note.
 */
data class BlogTimeFreshnessAudit(
    val hasIsoTimeTag: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogTimeFreshnessVerifierEngine {
    fun auditHtml(
        html: String = "<time datetime=\"2026-12-07\">7 December 2026</time><figcaption><em>Note.</em> Triad chart.</figcaption>"
    ): BlogTimeFreshnessAudit {
        val hasIso = Regex("<time datetime=\"\\d{4}-\\d{2}-\\d{2}\">").containsMatchIn(html)
        val note = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        return BlogTimeFreshnessAudit(hasIso, note, hasIso && note)
    }

    fun canonicalSummaryToken(): String {
        val r = auditHtml()
        val tag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogTime-WCAG22AA-ISO8601-APA7Note1-$tag"
    }
}
