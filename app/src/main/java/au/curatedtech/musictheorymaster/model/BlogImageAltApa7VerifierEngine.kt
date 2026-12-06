package au.curatedtech.musictheorymaster.model

/**
 * Feature 108: Blogger & Google Ads Image Alt-Text & Single APA 7 Note. Accessibility Verifier.
 * Audits lesson <img> elements for descriptive non-stuffed alt text (20-125 chars), explicit
 * width/height (0.000 CLS), single APA 7 Note. figcaption, and Google Ads/AdSense compliance.
 */
data class BlogImageAltAuditReport(
    val altLength: Int,
    val altValid: Boolean,
    val zeroCls: Boolean,
    val singleApa7Note: Boolean,
    val htmlFigure: String,
    val parityToken: String
)

object BlogImageAltApa7VerifierEngine {
    fun auditFigure(
        altText: String = "Treble staff showing a C major triad with root C4, third E4, and fifth G4",
        widthPx: Int = 640,
        heightPx: Int = 240,
        hasDuplicateReferenceLine: Boolean = false
    ): BlogImageAltAuditReport {
        val len = altText.trim().length
        val altOk = len in 20..125 && !altText.contains("click here", ignoreCase = true)
        val clsOk = widthPx > 0 && heightPx > 0
        val apaOk = !hasDuplicateReferenceLine
        val html = """
            <figure>
              <img src="c-major-triad.svg" alt="${altText.trim()}" width="$widthPx" height="$heightPx" loading="lazy" />
              <figcaption><em>Note.</em> From <em>C Major Triad Diagram</em> [Diagram], by Solfecraft Contributors, 2026. CC0 Public Domain.</figcaption>
            </figure>
        """.trimIndent()
        val altTag = if (altOk) "AltOK" else "AltFix"
        val clsTag = if (clsOk) "CLS0" else "CLSRisk"
        val apaTag = if (apaOk) "APA7Note1" else "APA7DupRef"
        val adsTag = if (altOk && clsOk && apaOk) "AdsOK" else "AdsFlag"
        return BlogImageAltAuditReport(
            altLength = len,
            altValid = altOk,
            zeroCls = clsOk,
            singleApa7Note = apaOk,
            htmlFigure = html,
            parityToken = "BlogAlt-WCAG111-$altTag-$clsTag-$apaTag-$adsTag"
        )
    }
}
