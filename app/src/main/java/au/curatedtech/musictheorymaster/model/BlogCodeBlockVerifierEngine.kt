package au.curatedtech.musictheorymaster.model

/**
 * Feature 172: Blogger & Google Ads Semantic Code-Snippet & Pre-Scroll Verifier.
 * Verifies WCAG 2.2 AA <pre><code> horizontal scroll, >=4.5:1 contrast, and single APA 7 Note.
 */
data class BlogCodeBlockAuditResult(
    val hasPreCode: Boolean,
    val hasScrollX: Boolean,
    val contrastOk: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogCodeBlockVerifierEngine {
    fun auditSnippet(
        html: String = "<pre style=\"overflow-x:auto\"><code>C-E-G</code></pre><figcaption><em>Note.</em> Triad example.</figcaption>",
        contrastRatio: Double = 7.2
    ): BlogCodeBlockAuditResult {
        val hasPre = html.contains("<pre") && html.contains("<code")
        val hasScroll = html.contains("overflow-x:auto")
        val contrastOk = contrastRatio >= 4.5
        val singleNote = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        val adsOk = hasPre && hasScroll && contrastOk && singleNote
        return BlogCodeBlockAuditResult(hasPre, hasScroll, contrastOk, singleNote, adsOk)
    }

    fun canonicalSummaryToken(): String {
        val r = auditSnippet()
        val adsTag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-$adsTag"
    }
}
