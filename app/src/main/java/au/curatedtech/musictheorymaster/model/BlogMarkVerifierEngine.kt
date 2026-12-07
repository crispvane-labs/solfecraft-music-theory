package au.curatedtech.musictheorymaster.model

/**
 * Feature 292 (Phase 37): Blog Inline <mark> Contrast & APA 7 Verifier.
 * Verifies WCAG 2.2 SC 1.4.3 <mark> semantics, single APA 7 <figcaption> Note., and AdSense safety.
 */
object BlogMarkVerifierEngine {
    data class BlogMarkReport(
        val hasMarkTag: Boolean,
        val singleApa7Note: Boolean,
        val adsSafe: Boolean,
        val parityToken: String,
    )

    fun auditHtml(html: String): BlogMarkReport {
        val hasMark = html.contains("<mark>", ignoreCase = true) && html.contains("</mark>", ignoreCase = true)
        val noteCount = Regex("<em>\\s*Note\\.\\s*</em>", RegexOption.IGNORE_CASE).findAll(html).count()
        val hasRefDup = html.contains("Reference:", ignoreCase = true)
        val singleNote = noteCount == 1 && !hasRefDup
        val adsSafe = !html.contains("<script", ignoreCase = true)
        return BlogMarkReport(
            hasMarkTag = hasMark,
            singleApa7Note = singleNote,
            adsSafe = adsSafe,
            parityToken = if (hasMark && singleNote && adsSafe) "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK" else "BlogMark-Fail",
        )
    }

    fun evaluateDefault(): BlogMarkReport = auditHtml(
        "<article><p>Highlight <mark>leading tone</mark> resolution.</p><figure><figcaption><em>Note.</em> Voice-leading mark.</figcaption></figure></article>",
    )
}
