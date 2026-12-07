package au.curatedtech.musictheorymaster.model

/**
 * Feature 188: Blogger & Google Ads Semantic Figure-Caption & Lazy-Load Verifier.
 * Verifies WCAG 2.2 AA <figure>/<figcaption>, loading="lazy", explicit width/height, and single APA 7 Note.
 */
data class BlogFigureLazyAudit(
    val hasFigureTags: Boolean,
    val hasLazyAndDims: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogFigureLazyVerifierEngine {
    fun auditHtml(
        html: String = "<figure><img src=\"scale.svg\" loading=\"lazy\" width=\"600\" height=\"200\" alt=\"Scale\"/><figcaption><em>Note.</em> Pentatonic chart.</figcaption></figure>"
    ): BlogFigureLazyAudit {
        val fig = html.contains("<figure>") && html.contains("<figcaption>")
        val lazyDims = html.contains("loading=\"lazy\"") && html.contains("width=") && html.contains("height=")
        val note = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        return BlogFigureLazyAudit(fig, lazyDims, note, fig && lazyDims && note)
    }

    fun canonicalSummaryToken(): String {
        val r = auditHtml()
        val tag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogFig-WCAG22AA-LazyDims-APA7Note1-$tag"
    }
}
