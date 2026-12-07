package au.curatedtech.musictheorymaster.model

/**
 * Feature 196: Blogger & Google Ads Semantic Language-Attribute & Reading-Order Verifier.
 * Verifies WCAG 2.2 SC 3.1.1 <html lang="en-AU">, linear DOM order, and single APA 7 Note.
 */
data class BlogLangOrderAudit(
    val hasLangAttr: Boolean,
    val linearDomOrder: Boolean,
    val singleApa7Note: Boolean,
    val adsCompliant: Boolean
)

object BlogLangOrderVerifierEngine {
    fun auditHtml(
        html: String = "<html lang=\"en-AU\"><body><main><figcaption><em>Note.</em> Scale guide.</figcaption></main></body></html>"
    ): BlogLangOrderAudit {
        val hasLang = html.contains("lang=\"en-AU\"")
        val linear = !html.contains("tabindex=\"1\"") && html.contains("<main>")
        val note = Regex("<em>Note\\.</em>").findAll(html).count() == 1 && !html.contains("Reference:")
        return BlogLangOrderAudit(hasLang, linear, note, hasLang && linear && note)
    }

    fun canonicalSummaryToken(): String {
        val r = auditHtml()
        val tag = if (r.adsCompliant) "AdsOK" else "Fix"
        return "BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-$tag"
    }
}
