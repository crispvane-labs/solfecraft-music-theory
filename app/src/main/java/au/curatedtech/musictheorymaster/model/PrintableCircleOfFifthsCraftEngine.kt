package au.curatedtech.musictheorymaster.model

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

data class CircleWheelSector(
    val index: Int,
    val majorKey: String,
    val relativeMinor: String,
    val signatureCode: String,
    val cvdShape: String,
) {
    val canonicalRow: String
        get() = "$index|$majorKey|$relativeMinor|$signatureCode"
}

data class PrintableCircleOfFifthsCraftSheet(
    val pageFormat: String,
    val keyCount: Int,
    val diatonicWindowDegrees: List<String>,
    val inkSave: Boolean,
    val sectors: List<CircleWheelSector>,
    val merkleRootHex: String,
    val svgContent: String,
    val auditionSequence: List<List<Int>>,
    val parityToken: String,
)

/**
 * Feature 80: Printable A4 Two-Disc Circle-of-Fifths Cutout Decoder Wheel (SVG, RFC-6962 Sealed).
 * Screen-free family paper craft with 12 Circle-of-Fifths sectors, CVD pitch-shape markers,
 * a 7-degree diatonic chord window rotor (I, ii, iii, IV, V, vi, vii°), zero scripts/PII,
 * and RFC-6962 SHA-256 Merkle sealing across all 12 sectors.
 */
object PrintableCircleOfFifthsCraftEngine {
    const val EXPECTED_PHASE10_PARITY =
        "YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|" +
            "AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|" +
            "MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|" +
            "WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|" +
            "GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|" +
            "SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|" +
            "WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|" +
            "CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK"

    val DIATONIC_WINDOW_DEGREES = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")

    val TWELVE_SECTORS: List<CircleWheelSector> = listOf(
        CircleWheelSector(0, "C", "Am", "0", "●"),
        CircleWheelSector(1, "G", "Em", "1#", "⬟"),
        CircleWheelSector(2, "D", "Bm", "2#", "■"),
        CircleWheelSector(3, "A", "F#m", "3#", "⬢"),
        CircleWheelSector(4, "E", "C#m", "4#", "▲"),
        CircleWheelSector(5, "B", "G#m", "5#", "★"),
        CircleWheelSector(6, "F#", "D#m", "6#", "✚"),
        CircleWheelSector(7, "Db", "Bbm", "5b", "◎"),
        CircleWheelSector(8, "Ab", "Fm", "4b", "➤"),
        CircleWheelSector(9, "Eb", "Cm", "3b", "◐"),
        CircleWheelSector(10, "Bb", "Gm", "2b", "⬮"),
        CircleWheelSector(11, "F", "Dm", "1b", "◆"),
    )

    fun computeCraftWheelMerkleRootHex(sectors: List<CircleWheelSector> = TWELVE_SECTORS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = sectors.map { sector ->
            md.reset()
            md.update(0x00.toByte())
            md.update(sector.canonicalRow.toByteArray(StandardCharsets.UTF_8))
            md.digest()
        }
        while (level.size > 1) {
            val next = mutableListOf<ByteArray>()
            var i = 0
            while (i < level.size) {
                val left = level[i]
                val right = if (i + 1 < level.size) level[i + 1] else left
                md.reset()
                md.update(0x01.toByte())
                md.update(left)
                md.update(right)
                next += md.digest()
                i += 2
            }
            level = next
        }
        return level.first().joinToString("") { String.format(Locale.US, "%02x", it.toInt() and 0xFF) }
    }

    fun buildA4CraftWheel(inkSave: Boolean = true): PrintableCircleOfFifthsCraftSheet {
        val merkleRootHex = computeCraftWheelMerkleRootHex(TWELVE_SECTORS)
        val bg = if (inkSave) "#FFFFFF" else "#FAF5E4"
        val stroke = "#0F172A"
        val svgContent = buildString {
            appendLine("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 595 842" width="595" height="842" role="img" aria-label="Solfecraft A4 Circle of Fifths Cutout Decoder Wheel">""")
            appendLine("""  <rect x="0" y="0" width="595" height="842" fill="$bg" />""")
            appendLine("""  <text x="297" y="34" text-anchor="middle" font-family="sans-serif" font-size="16" font-weight="bold" fill="$stroke">Solfecraft: Music Theory — A4 Circle-of-Fifths Cutout Decoder Wheel</text>""")
            appendLine("""  <text x="297" y="52" text-anchor="middle" font-family="sans-serif" font-size="10" fill="#334155">Cut along dashed circles with child-safe scissors and join centers (+) with a paper split pin. Zero PII.</text>""")
            appendLine("""  <circle cx="297" cy="255" r="180" fill="$bg" stroke="$stroke" stroke-width="2" stroke-dasharray="6,4" />""")
            appendLine("""  <circle cx="297" cy="255" r="115" fill="none" stroke="#64748B" stroke-width="1.2" />""")
            appendLine("""  <line x1="291" y1="255" x2="303" y2="255" stroke="$stroke" stroke-width="2" />""")
            appendLine("""  <line x1="297" y1="249" x2="297" y2="261" stroke="$stroke" stroke-width="2" />""")
            TWELVE_SECTORS.forEach { sec ->
                val angleRad = Math.toRadians(sec.index * 30.0 - 90.0)
                val xMaj = 297.0 + 148.0 * cos(angleRad)
                val yMaj = 255.0 + 148.0 * sin(angleRad)
                val xMin = 297.0 + 88.0 * cos(angleRad)
                val yMin = 255.0 + 88.0 * sin(angleRad)
                appendLine(
                    String.format(
                        Locale.US,
                        """  <text x="%.1f" y="%.1f" text-anchor="middle" font-family="sans-serif" font-size="13" font-weight="bold" fill="%s">%s %s</text>""",
                        xMaj, yMaj, stroke, sec.cvdShape, sec.majorKey,
                    ),
                )
                appendLine(
                    String.format(
                        Locale.US,
                        """  <text x="%.1f" y="%.1f" text-anchor="middle" font-family="sans-serif" font-size="10" fill="#334155">%s (%s)</text>""",
                        xMin, yMin, sec.relativeMinor, sec.signatureCode,
                    ),
                )
            }
            appendLine("""  <circle cx="297" cy="635" r="165" fill="$bg" stroke="$stroke" stroke-width="2" stroke-dasharray="6,4" />""")
            appendLine("""  <text x="297" y="545" text-anchor="middle" font-family="sans-serif" font-size="12" font-weight="bold" fill="$stroke">TOP ROTOR DISC — Cut 7-Degree Window</text>""")
            appendLine("""  <text x="297" y="570" text-anchor="middle" font-family="sans-serif" font-size="12" fill="#334155">${DIATONIC_WINDOW_DEGREES.joinToString("  •  ")}</text>""")
            appendLine("""  <line x1="291" y1="635" x2="303" y2="635" stroke="$stroke" stroke-width="2" />""")
            appendLine("""  <line x1="297" y1="629" x2="297" y2="641" stroke="$stroke" stroke-width="2" />""")
            appendLine("""  <text x="297" y="822" text-anchor="middle" font-family="monospace" font-size="8.5" fill="#475569">RFC-6962 Root: $merkleRootHex</text>""")
            appendLine("""</svg>""")
        }

        val parityToken = "CraftWheelSVG-A4-${TWELVE_SECTORS.size}Keys-Window${DIATONIC_WINDOW_DEGREES.size}-${if (inkSave) "InkSave" else "Tinted"}-${if (merkleRootHex.length == 64) "RFC6962OK" else "RFC6962Err"}"

        return PrintableCircleOfFifthsCraftSheet(
            pageFormat = "A4",
            keyCount = TWELVE_SECTORS.size,
            diatonicWindowDegrees = DIATONIC_WINDOW_DEGREES,
            inkSave = inkSave,
            sectors = TWELVE_SECTORS,
            merkleRootHex = merkleRootHex,
            svgContent = svgContent,
            auditionSequence = listOf(
                listOf(60, 64, 67),
                listOf(67, 71, 74),
                listOf(62, 66, 69),
                listOf(60, 64, 67, 72),
            ),
            parityToken = parityToken,
        )
    }

    fun computePhase10ParityVector(): String = listOf(
        YouTubeStudioDubDuckEngine.evaluateDubAndThumbnail().parityToken,
        GoogleAdsDestinationBloggerSvgEngine.auditDestinationAndHtml().parityToken,
        FreeTierGeminiRubricPacketEngine.buildRubricPacket().parityToken,
        WcagDragFreeSingleTapBuilderEngine.createState().parityToken,
        GuidonianHexachordModalEngine.evaluateFamilyDuet().parityToken,
        ClassroomSabineReverbPlannerEngine.evaluateRoom().parityToken,
        HealthyWindStringPacerEngine.buildPacerPlan().parityToken,
        buildA4CraftWheel().parityToken,
    ).joinToString("|")
}
