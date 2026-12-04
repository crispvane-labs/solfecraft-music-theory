package au.curatedtech.musictheorymaster.model

/**
 * Phase 9 Feature 65 — YouTube Shorts 9:16 Safe-Zone Stave Previewer.
 * Pure Kotlin (zero android.* or network imports).
 * Validates 1080x1920 vertical Shorts safe-zone insets (864x1040), <=180s duration cap,
 * and youth-safe zero-PII / zero-clickbait caption overlays.
 */
data class ShortsSafeZoneSpec(
    val canvasWidthPx: Int = 1080,
    val canvasHeightPx: Int = 1920,
    val leftInsetPx: Int = 48,
    val rightInsetPx: Int = 168,
    val topInsetPx: Int = 240,
    val bottomInsetPx: Int = 640,
    val safeWidthPx: Int = 864,
    val safeHeightPx: Int = 1040,
    val durationSec: Int = 180,
    val youthSafe: Boolean = true,
    val warnings: List<String> = emptyList(),
    val auditionSequence: List<List<Int>> = emptyList(),
    val previewSvg: String = "",
    val parityToken: String = ""
)

object YouTubeShortsSafeZoneStaveEngine {
    const val CANVAS_WIDTH_PX = 1080
    const val CANVAS_HEIGHT_PX = 1920
    const val SAFE_LEFT_PX = 48
    const val SAFE_RIGHT_PX = 168
    const val SAFE_TOP_PX = 240
    const val SAFE_BOTTOM_PX = 640
    const val MAX_SHORTS_DURATION_SEC = 180

    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,12}")
    private val URL_REGEX = Regex("(?i)https?://\\S+")
    private val BLOCKED_YOUTH_PHRASES = listOf(
        "link in bio",
        "dm me",
        "click below",
        "buy now",
        "whatsapp",
        "telegram"
    )

    fun evaluateLayout(
        canvasWidthPx: Int = CANVAS_WIDTH_PX,
        canvasHeightPx: Int = CANVAS_HEIGHT_PX,
        durationSec: Int = MAX_SHORTS_DURATION_SEC,
        midiNotes: List<Int> = listOf(60, 64, 67, 72),
        overlayTitle: String = "C Major Arpeggio"
    ): ShortsSafeZoneSpec {
        val warnings = mutableListOf<String>()
        val safeW = (canvasWidthPx - SAFE_LEFT_PX - SAFE_RIGHT_PX).coerceAtLeast(0)
        val safeH = (canvasHeightPx - SAFE_TOP_PX - SAFE_BOTTOM_PX).coerceAtLeast(0)
        val clampedDuration = durationSec.coerceIn(1, MAX_SHORTS_DURATION_SEC)
        if (durationSec > MAX_SHORTS_DURATION_SEC) {
            warnings += "Duration exceeds 180s Shorts limit; trimmed to 180s."
        }
        if (canvasWidthPx * 16 != canvasHeightPx * 9) {
            warnings += "Canvas is not exact 9:16 aspect ratio."
        }
        if (safeW < 800 || safeH < 1000) {
            warnings += "Safe stave viewport too narrow for legible notation."
        }
        val cleanTitle = overlayTitle.trim().take(48)
        val lower = cleanTitle.lowercase()
        var youthSafe = true
        if (EMAIL_REGEX.containsMatchIn(cleanTitle) || URL_REGEX.containsMatchIn(cleanTitle)) {
            youthSafe = false
            warnings += "Removed contact/URL token from youth-safe Shorts overlay."
        }
        if (BLOCKED_YOUTH_PHRASES.any { it in lower }) {
            youthSafe = false
            warnings += "Blocked off-platform CTA phrase for Made-for-Kids compliance."
        }
        val safeNotes = midiNotes.filter { it in 48..84 }.ifEmpty { listOf(60, 64, 67, 72) }
        val svg = buildVerticalStaveSvg(
            canvasWidthPx = canvasWidthPx,
            canvasHeightPx = canvasHeightPx,
            safeW = safeW,
            safeH = safeH,
            title = if (youthSafe) cleanTitle else "Theory Motif",
            midiNotes = safeNotes
        )
        val youthTag = if (youthSafe) "YouthOK" else "YouthBlocked"
        val token = "YTShorts-${canvasWidthPx}x${canvasHeightPx}-Safe${safeW}x${safeH}-${clampedDuration}s-$youthTag"
        return ShortsSafeZoneSpec(
            canvasWidthPx = canvasWidthPx,
            canvasHeightPx = canvasHeightPx,
            leftInsetPx = SAFE_LEFT_PX,
            rightInsetPx = SAFE_RIGHT_PX,
            topInsetPx = SAFE_TOP_PX,
            bottomInsetPx = SAFE_BOTTOM_PX,
            safeWidthPx = safeW,
            safeHeightPx = safeH,
            durationSec = clampedDuration,
            youthSafe = youthSafe,
            warnings = warnings,
            auditionSequence = safeNotes.map { listOf(it) },
            previewSvg = svg,
            parityToken = token
        )
    }

    private fun buildVerticalStaveSvg(
        canvasWidthPx: Int,
        canvasHeightPx: Int,
        safeW: Int,
        safeH: Int,
        title: String,
        midiNotes: List<Int>
    ): String {
        val escapedTitle = title
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
        val sb = StringBuilder()
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $canvasWidthPx $canvasHeightPx">""")
        sb.append("""<rect width="$canvasWidthPx" height="$canvasHeightPx" fill="#0F172A"/>""")
        sb.append(
            """<rect x="$SAFE_LEFT_PX" y="$SAFE_TOP_PX" width="$safeW" height="$safeH" """ +
                """fill="#1E293B" stroke="#38BDF8" stroke-dasharray="10 6" stroke-width="3" rx="20"/>"""
        )
        sb.append(
            """<text x="${SAFE_LEFT_PX + safeW / 2}" y="${SAFE_TOP_PX + 80}" text-anchor="middle" """ +
                """fill="#F8FAFC" font-family="sans-serif" font-size="36" font-weight="700">$escapedTitle</text>"""
        )
        val staveTop = SAFE_TOP_PX + 360
        for (line in 0 until 5) {
            val y = staveTop + line * 32
            sb.append(
                """<line x1="${SAFE_LEFT_PX + 48}" y1="$y" x2="${SAFE_LEFT_PX + safeW - 48}" y2="$y" """ +
                    """stroke="#E2E8F0" stroke-width="3"/>"""
            )
        }
        val spacing = (safeW - 180) / midiNotes.size.coerceAtLeast(1)
        midiNotes.forEachIndexed { idx, midi ->
            val cx = SAFE_LEFT_PX + 110 + idx * spacing
            val cy = (staveTop + 128 - (midi - 60) * 10).coerceIn(staveTop - 40, staveTop + 180)
            sb.append("""<ellipse cx="$cx" cy="$cy" rx="18" ry="13" fill="#38BDF8"/>""")
        }
        sb.append("</svg>")
        return sb.toString()
    }

    fun parityToken(): String = evaluateLayout().parityToken
}
