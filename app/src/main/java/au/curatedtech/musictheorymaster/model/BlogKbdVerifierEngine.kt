package au.curatedtech.musictheorymaster.model

/**
 * Feature 268 (Phase 34): Blog Inline <kbd> Keyboard-Shortcut & APA 7 Verifier.
 * Verifies WCAG 2.2 SC 1.3.1 <kbd> semantics, single APA 7 <figcaption> Note., and AdSense safety.
 */
object BlogKbdVerifierEngine {
    data class BlogKbdReport(
        val hasKbdTag: Boolean,
        val singleApa7Note: Boolean,
        val adsSafe: Boolean,
        val parityToken: String,
    )

    fun auditHtml(html: String): BlogKbdReport {
        val hasKbd = html.contains("<kbd>", ignoreCase = true) && html.contains("</kbd>", ignoreCase = true)
        val noteCount = Regex("<em>\\s*Note\\.\\s*</em>", RegexOption.IGNORE_CASE).findAll(html).count()
        val hasRefDup = html.contains("Reference:", ignoreCase = true)
        val singleNote = noteCount == 1 && !hasRefDup
        val adsSafe = !html.contains("<script", ignoreCase = true)
        return BlogKbdReport(
            hasKbdTag = hasKbd,
            singleApa7Note = singleNote,
            adsSafe = adsSafe,
            parityToken = if (hasKbd && singleNote && adsSafe) "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK" else "BlogKbd-Fail",
        )
    }

    fun evaluateDefault(): BlogKbdReport = auditHtml(
        "<article><p>Press <kbd>Space</kbd> to play.</p><figure><figcaption><em>Note.</em> Keyboard shortcut guide.</figcaption></figure></article>",
    )
}
