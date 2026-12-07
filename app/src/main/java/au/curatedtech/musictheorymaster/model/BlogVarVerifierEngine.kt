package au.curatedtech.musictheorymaster.model

/**
 * Feature 284 (Phase 36): Blog Inline <var> Formula Variable & APA 7 Verifier.
 * Verifies WCAG 2.2 SC 1.3.1 <var> semantics, single APA 7 <figcaption> Note., and AdSense safety.
 */
object BlogVarVerifierEngine {
    data class BlogVarReport(
        val hasVarTag: Boolean,
        val singleApa7Note: Boolean,
        val adsSafe: Boolean,
        val parityToken: String,
    )

    fun auditHtml(html: String): BlogVarReport {
        val hasVar = html.contains("<var>", ignoreCase = true) && html.contains("</var>", ignoreCase = true)
        val noteCount = Regex("<em>\\s*Note\\.\\s*</em>", RegexOption.IGNORE_CASE).findAll(html).count()
        val hasRefDup = html.contains("Reference:", ignoreCase = true)
        val singleNote = noteCount == 1 && !hasRefDup
        val adsSafe = !html.contains("<script", ignoreCase = true)
        return BlogVarReport(
            hasVarTag = hasVar,
            singleApa7Note = singleNote,
            adsSafe = adsSafe,
            parityToken = if (hasVar && singleNote && adsSafe) "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK" else "BlogVar-Fail",
        )
    }

    fun evaluateDefault(): BlogVarReport = auditHtml(
        "<article><p>Beat rate <var>f</var> = |8<var>f</var><sub>2</sub> - 9<var>f</var><sub>1</sub>|.</p><figure><figcaption><em>Note.</em> Acoustic formula.</figcaption></figure></article>",
    )
}
