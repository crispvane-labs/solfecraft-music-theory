package au.curatedtech.musictheorymaster.model

import java.util.Locale

/**
 * Phase 9 Feature 66 — Blogger / AdSense Zero-CLS & TFAT Layout Guard.
 * Pure Kotlin (zero android.* or network imports).
 * Enforces explicit aspect-ratio/dimensions (0.000 CLS), >=24px ad-clearance buffers
 * against Two-Factor Accidental Tap (TFAT) violations, and single APA 7 Note. figure citations.
 */
data class ClsGuardReport(
    val predictedCls: Double,
    val adBufferPx: Int,
    val tfatSafe: Boolean,
    val apa7NoteCount: Int,
    val duplicateRefCount: Int,
    val hasExplicitDimensions: Boolean,
    val hasUnsafeOverlay: Boolean,
    val issues: List<String>,
    val parityToken: String
)

object BloggerAdSenseClsGuardEngine {
    const val MIN_AD_BUFFER_PX = 24
    private val SCRIPT_OR_HANDLER_REGEX = Regex("(?i)(<script\\b|\\bon[a-z]+\\s*=|javascript:)")
    private val FIXED_OVERLAY_REGEX = Regex("(?i)position\\s*:\\s*(fixed|sticky)")
    private val ASPECT_RATIO_REGEX = Regex("(?i)aspect-ratio\\s*:\\s*\\d+\\s*/\\s*\\d+")
    private val WIDTH_ATTR_REGEX = Regex("(?i)\\bwidth\\s*=\\s*\"\\d+\"")
    private val HEIGHT_ATTR_REGEX = Regex("(?i)\\bheight\\s*=\\s*\"\\d+\"")
    private val APA7_NOTE_REGEX = Regex("(?i)<figcaption\\b[^>]*>.*?<em>Note\\.</em>.*?</figcaption>", RegexOption.DOT_MATCHES_ALL)
    private val DUPLICATE_REF_REGEX = Regex("(?i)\\bReference\\s*:")

    fun buildZeroClsFigureHtml(
        title: String = "Circle of Fifths Diagram",
        author: String = "Solfecraft Contributors",
        year: Int = 2026,
        source: String = "Solfecraft Offline Studio",
        license: String = "MIT License",
        widthPx: Int = 800,
        heightPx: Int = 450,
        adBufferPx: Int = MIN_AD_BUFFER_PX
    ): String {
        val safeBuf = adBufferPx.coerceAtLeast(MIN_AD_BUFFER_PX)
        val safeW = widthPx.coerceIn(320, 1920)
        val safeH = heightPx.coerceIn(180, 1080)
        val escTitle = escapeHtml(title)
        val escAuthor = escapeHtml(author)
        val escSource = escapeHtml(source)
        val escLicense = escapeHtml(license)
        return """
            <figure style="margin: ${safeBuf}px 0; max-width: 100%; aspect-ratio: $safeW / $safeH;">
              <img src="data:image/svg+xml;utf8,%3Csvg%20xmlns='http://www.w3.org/2000/svg'%20viewBox='0%200%20$safeW%20$safeH'/%3E" alt="$escTitle" width="$safeW" height="$safeH" loading="lazy" style="width: 100%; height: auto; display: block;" />
              <figcaption style="font-size: clamp(13.5px, 0.8rem + 0.15vw, 15px); line-height: 1.5; color: #334155;"><em>Note.</em> From <em>$escTitle</em> [Diagram], by $escAuthor, $year, $escSource. $escLicense.</figcaption>
            </figure>
        """.trimIndent()
    }

    fun auditHtml(html: String, adBufferPx: Int = MIN_AD_BUFFER_PX): ClsGuardReport {
        val issues = mutableListOf<String>()
        val hasDimensions = ASPECT_RATIO_REGEX.containsMatchIn(html) ||
            (WIDTH_ATTR_REGEX.containsMatchIn(html) && HEIGHT_ATTR_REGEX.containsMatchIn(html))
        val hasUnsafeOverlay = FIXED_OVERLAY_REGEX.containsMatchIn(html)
        val hasScripts = SCRIPT_OR_HANDLER_REGEX.containsMatchIn(html)
        val apa7Count = APA7_NOTE_REGEX.findAll(html).count()
        val dupRefCount = DUPLICATE_REF_REGEX.findAll(html).count()

        if (!hasDimensions) {
            issues += "Missing explicit width/height or CSS aspect-ratio; risks Cumulative Layout Shift (CLS > 0)."
        }
        if (adBufferPx < MIN_AD_BUFFER_PX) {
            issues += "Interactive/figure vertical buffer (${adBufferPx}px) is below 24px TFAT safe clearance."
        }
        if (hasUnsafeOverlay) {
            issues += "Detected fixed/sticky overlay CSS; risks obstructing AdSense slots or triggering TFAT."
        }
        if (hasScripts) {
            issues += "Executable script or inline event handler rejected by strict zero-script sanitizer."
        }
        if (apa7Count != 1) {
            issues += "Expected exactly 1 APA 7 Note. figcaption; found $apa7Count."
        }
        if (dupRefCount > 0) {
            issues += "Duplicate Reference: line detected for image figure (violates single APA 7 Note. policy)."
        }

        val predictedCls = if (hasDimensions && !hasUnsafeOverlay) 0.000 else 0.180
        val tfatSafe = adBufferPx >= MIN_AD_BUFFER_PX && !hasUnsafeOverlay && !hasScripts
        val clsStr = String.format(Locale.US, "%.3f", predictedCls)
        val tfatTag = if (tfatSafe) "TFATSafe" else "TFATRisk"
        val token = "CLSGuard-$clsStr-Buf${adBufferPx}px-$tfatTag-APA7Note$apa7Count"

        return ClsGuardReport(
            predictedCls = predictedCls,
            adBufferPx = adBufferPx,
            tfatSafe = tfatSafe,
            apa7NoteCount = apa7Count,
            duplicateRefCount = dupRefCount,
            hasExplicitDimensions = hasDimensions,
            hasUnsafeOverlay = hasUnsafeOverlay,
            issues = issues,
            parityToken = token
        )
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun parityToken(): String = auditHtml(buildZeroClsFigureHtml(), MIN_AD_BUFFER_PX).parityToken
}
