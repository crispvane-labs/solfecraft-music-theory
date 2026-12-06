package au.curatedtech.musictheorymaster.model

import java.util.Locale

data class GoogleAdsBloggerSvgReport(
    val htmlSnippet: String,
    val svgWidthPx: Int,
    val svgHeightPx: Int,
    val adBufferPx: Int,
    val hasClampSans: Boolean,
    val apa7NoteCount: Int,
    val duplicateRefCount: Int,
    val adsDestinationSafe: Boolean,
    val issues: List<String>,
    val cadenceSequence: List<List<Int>>,
    val parityToken: String,
)

/**
 * Feature 74: Blog, Ad-Safe & Destination Policy + Inline SVG Stave Builder.
 * Emits responsive clamp() system sans-serif HTML for custom HTTPS domains with zero scripts,
 * Idea N: headers, #94a3b8 2px dividers, inline 600x160 vector stave, single APA 7 Note. figcaption
 * (zero duplicate Reference: lines), >=24px TFAT buffer, and destination misrepresentation audit.
 */
object GoogleAdsDestinationBloggerSvgEngine {
    const val SVG_WIDTH = 600
    const val SVG_HEIGHT = 160

    private val EMAIL_RE = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,12}")
    private val PHONE_RE = Regex("(?:\\+?\\d[\\d\\s\\-()]{7,18}\\d)")
    private val PROHIBITED_ADS_CLAIMS = listOf(
        "guaranteed mastery",
        "instant genius",
        "100% miracle",
        "click this ad",
        "free money",
        "secret hack",
    )

    fun buildCompliantPostSnippet(
        idea1Body: String = "Practice identifying the C major tonic triad (C4, E4, and G4) slowly by ear before arpeggiating up and down.",
        idea2Body: String = "Compare the root position spacing on the treble stave against first inversion to hear how bass motion changes colour.",
        customDomainUrl: String = "https://example.com/",
        publisherLabel: String = "Solfecraft Contributors",
    ): String {
        val safe1 = sanitizeBody(idea1Body)
        val safe2 = sanitizeBody(idea2Body)
        val safeDomain = customDomainUrl.trim().takeIf { it.startsWith("https://") && !it.lowercase(Locale.US).contains(".blogspot.") }
            ?: "https://example.com/"
        val safePublisher = sanitizeBody(publisherLabel).ifEmpty { "Solfecraft Contributors" }
        return buildString {
            appendLine("""<article style="font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; color: #1f2937; padding: 24px 0;">""")
            appendLine("""  <h2 style="font-size: clamp(19px, 1.05rem + 0.45vw, 22px); line-height: 1.38; font-weight: 700; color: #0f172a;">Idea 1:</h2>""")
            appendLine("""  <p style="font-size: clamp(16px, 0.95rem + 0.35vw, 18.5px); line-height: 1.75; font-weight: 400; color: #1f2937;">$safe1</p>""")
            appendLine("""  <figure style="margin: 28px 0; text-align: center;">""")
            appendLine("""    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 160" width="600" height="160" role="img" aria-label="C Major Tonic Triad Stave" style="max-width: 100%; height: auto; background: #ffffff; border: 1px solid #cbd5e1; border-radius: 8px;">""")
            appendLine("""      <line x1="40" y1="40" x2="560" y2="40" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <line x1="40" y1="56" x2="560" y2="56" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <line x1="40" y1="72" x2="560" y2="72" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <line x1="40" y1="88" x2="560" y2="88" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <line x1="40" y1="104" x2="560" y2="104" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <line x1="175" y1="120" x2="215" y2="120" stroke="#334155" stroke-width="2" />""")
            appendLine("""      <ellipse cx="195" cy="120" rx="10" ry="7" fill="#0f172a" />""")
            appendLine("""      <ellipse cx="300" cy="104" rx="10" ry="7" fill="#0f172a" />""")
            appendLine("""      <ellipse cx="405" cy="88" rx="10" ry="7" fill="#0f172a" />""")
            appendLine("""      <text x="195" y="146" text-anchor="middle" font-size="14" fill="#0f172a">C4</text>""")
            appendLine("""      <text x="300" y="146" text-anchor="middle" font-size="14" fill="#0f172a">E4</text>""")
            appendLine("""      <text x="405" y="146" text-anchor="middle" font-size="14" fill="#0f172a">G4</text>""")
            appendLine("""    </svg>""")
            appendLine("""    <figcaption style="font-size: clamp(13.5px, 0.8rem + 0.15vw, 15px); line-height: 1.5; color: #334155; margin-top: 8px;"><em>Note.</em> From <em>C Major Tonic Triad Stave</em> [Diagram], by $safePublisher, 2026 ($safeDomain). CC BY 4.0.</figcaption>""")
            appendLine("""  </figure>""")
            appendLine("""  <div role="separator" style="width: 100%; height: 2px; background-color: #94a3b8; margin: 28px 0;"></div>""")
            appendLine("""  <h2 style="font-size: clamp(19px, 1.05rem + 0.45vw, 22px); line-height: 1.38; font-weight: 700; color: #0f172a;">Idea 2:</h2>""")
            appendLine("""  <p style="font-size: clamp(16px, 0.95rem + 0.35vw, 18.5px); line-height: 1.75; font-weight: 400; color: #1f2937;">$safe2</p>""")
            appendLine("""</article>""")
        }
    }

    fun auditDestinationAndHtml(
        html: String = buildCompliantPostSnippet(),
        adBufferPx: Int = 24,
    ): GoogleAdsBloggerSvgReport {
        val issues = mutableListOf<String>()
        val lower = html.lowercase(Locale.US)

        if (adBufferPx < 24) {
            issues += "AdSense TFAT spacing buffer ($adBufferPx px) is below 24 px minimum."
        }
        if (lower.contains("<script") || lower.contains("<iframe") || lower.contains("javascript:")) {
            issues += "Blocked disallowed active script or iframe element."
        }
        if (lower.contains("window.open") || lower.contains("http-equiv=\"refresh\"") || lower.contains("position:fixed") || lower.contains("position: fixed")) {
            issues += "Blocked Google Ads destination redirect, pop-under, or sticky overlay."
        }
        if (lower.contains(".blogspot.")) {
            issues += "Use a verified HTTPS custom domain instead of a retired Blogspot subdomain."
        }
        val matchedClaims = PROHIBITED_ADS_CLAIMS.filter { lower.contains(it) }
        if (matchedClaims.isNotEmpty()) {
            issues += "Blocked Google Ads misrepresentation claim(s): ${matchedClaims.joinToString(", ")}."
        }
        val visibleText = html.replace(Regex("<[^>]+>"), " ")
        if (EMAIL_RE.containsMatchIn(visibleText) || PHONE_RE.containsMatchIn(visibleText)) {
            issues += "Blocked unintended PII email or phone number in public post HTML."
        }
        if (Regex("<p[^>]*>[^<]*<(b|strong)\\b", RegexOption.IGNORE_CASE).containsMatchIn(html)) {
            issues += "Body paragraphs must not use bold formatting."
        }

        val hasClampSans = lower.contains("clamp(") && lower.contains("sans-serif")
        if (!hasClampSans) {
            issues += "Missing responsive clamp() sans-serif typography."
        }
        val hasSvgDim = lower.contains("viewbox=\"0 0 600 160\"") && lower.contains("width=\"600\"") && lower.contains("height=\"160\"")
        if (!hasSvgDim) {
            issues += "Missing explicit 600x160 inline SVG dimensions for 0.000 CLS."
        }

        val apa7NoteCount = Regex("<em>\\s*Note\\.\\s*</em>", RegexOption.IGNORE_CASE).findAll(html).count()
        val duplicateRefCount = Regex("\\bReference\\s*:", RegexOption.IGNORE_CASE).findAll(html).count()
        if (apa7NoteCount != 1) {
            issues += "Expected exactly 1 APA 7 Note. image attribution (found $apa7NoteCount)."
        }
        if (duplicateRefCount > 0) {
            issues += "Found $duplicateRefCount duplicate Reference: image line(s)."
        }

        val adsSafe = issues.isEmpty()
        val parityToken = "${if (adsSafe) "AdsDestOK" else "AdsDestBlock"}-BlogSVG-${SVG_WIDTH}x${SVG_HEIGHT}-${if (hasClampSans) "ClampSans" else "RawFont"}-APA7Note$apa7NoteCount-Ref$duplicateRefCount"

        return GoogleAdsBloggerSvgReport(
            htmlSnippet = html,
            svgWidthPx = SVG_WIDTH,
            svgHeightPx = SVG_HEIGHT,
            adBufferPx = adBufferPx,
            hasClampSans = hasClampSans,
            apa7NoteCount = apa7NoteCount,
            duplicateRefCount = duplicateRefCount,
            adsDestinationSafe = adsSafe,
            issues = issues,
            cadenceSequence = listOf(
                listOf(60, 64, 67),
                listOf(65, 69, 72),
                listOf(67, 71, 74),
                listOf(60, 64, 67),
            ),
            parityToken = parityToken,
        )
    }

    private fun sanitizeBody(raw: String): String =
        raw.replace(EMAIL_RE, "")
            .replace(PHONE_RE, "")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .trim()
}
