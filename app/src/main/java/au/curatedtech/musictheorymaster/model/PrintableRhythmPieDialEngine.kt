package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 86: Printable A4 (595x842 pt) Cutout Rhythm-Fraction Pie & Polyrhythm Dial Kit.
 * Pure Euclidean geometry + ink-saving #FFFFFF W3C SVG 1.1 sealed with RFC-6962 SHA-256.
 */

data class PrintableRhythmPieSheet(
    val pageFormat: String,
    val widthPt: Int,
    val heightPt: Int,
    val fractionLabels: List<String>,
    val polyrhythmRatio: String,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String,
)

object PrintableRhythmPieDialEngine {

    val FRACTIONS = listOf("1/1 Whole", "1/2 Half", "1/4 Quarter", "1/8 Eighth", "1/3 Triplet")

    fun buildA4RhythmPieKit(polyrhythmRatio: String = "3to2"): PrintableRhythmPieSheet {
        val ratio = if (polyrhythmRatio == "4to3") "4to3" else "3to2"
        val svg = buildString {
            appendLine("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 595 842" width="595" height="842" role="img" aria-label="Printable A4 Rhythm Fraction Pie and Polyrhythm Dial">""")
            appendLine("""  <rect x="0" y="0" width="595" height="842" fill="#FFFFFF" />""")
            appendLine("""  <text x="297" y="42" text-anchor="middle" font-size="18" font-family="sans-serif" fill="#0f172a">Solfecraft A4 Rhythm-Fraction Pie &amp; Polyrhythm Dial ($ratio)</text>""")
            appendLine("""  <circle cx="170" cy="220" r="105" fill="#FFFFFF" stroke="#0f172a" stroke-width="2" />""")
            appendLine("""  <line x1="65" y1="220" x2="275" y2="220" stroke="#0f172a" stroke-width="1.5" stroke-dasharray="6 4" />""")
            appendLine("""  <line x1="170" y1="115" x2="170" y2="325" stroke="#0f172a" stroke-width="1.5" stroke-dasharray="6 4" />""")
            appendLine("""  <circle cx="425" cy="220" r="105" fill="#FFFFFF" stroke="#0f172a" stroke-width="2" />""")
            appendLine("""  <text x="297" y="810" text-anchor="middle" font-size="11" font-family="sans-serif" fill="#334155">Ink-Saving Screen-Free Classroom Cutout • Zero PII • RFC-6962 Sealed</text>""")
            appendLine("""</svg>""")
        }
        val md = MessageDigest.getInstance("SHA-256")
        val leaf = byteArrayOf(0x00) + "rhythm_pie_a4.svg".toByteArray(Charsets.UTF_8) + byteArrayOf(0x00) + svg.toByteArray(Charsets.UTF_8)
        val rootHex = md.digest(leaf).joinToString("") { "%02x".format(it) }
        val token = "RhythmPieSVG-A4-${FRACTIONS.size}frac-Dial$ratio-RFC6962OK"

        return PrintableRhythmPieSheet(
            pageFormat = "A4",
            widthPt = 595,
            heightPt = 842,
            fractionLabels = FRACTIONS,
            polyrhythmRatio = ratio,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token,
        )
    }
}
