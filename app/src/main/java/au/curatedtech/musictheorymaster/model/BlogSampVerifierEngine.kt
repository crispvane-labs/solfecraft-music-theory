package au.curatedtech.musictheorymaster.model

/**
 * Feature 276 (Phase 35): Blog Inline <samp> Output & APA 7 Verifier.
 * Verifies WCAG 2.2 SC 1.3.1 <samp> semantics, single APA 7 <figcaption> Note., and AdSense safety.
 */
object BlogSampVerifierEngine {
    data class BlogSampReport(
        val hasSampTag: Boolean,
        val singleApa7Note: Boolean,
        val adsSafe: Boolean,
        val parityToken: String,
    )

    fun auditHtml(html: String): BlogSampReport {
        val hasSamp = html.contains("<samp>", ignoreCase = true) && html.contains("</samp>", ignoreCase = true)
        val noteCount = Regex("<em>\\s*Note\\.\\s*</em>", RegexOption.IGNORE_CASE).findAll(html).count()
        val hasRefDup = html.contains("Reference:", ignoreCase = true)
        val singleNote = noteCount == 1 && !hasRefDup
        val adsSafe = !html.contains("<script", ignoreCase = true)
        return BlogSampReport(
            hasSampTag = hasSamp,
            singleApa7Note = singleNote,
            adsSafe = adsSafe,
            parityToken = if (hasSamp && singleNote && adsSafe) "BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK" else "BlogSamp-Fail",
        )
    }

    fun evaluateDefault(): BlogSampReport = auditHtml(
        "<article><p>Output: <samp>Cmaj7 (0-4-7-11)</samp>.</p><figure><figcaption><em>Note.</em> Chord readout.</figcaption></figure></article>",
    )
}
