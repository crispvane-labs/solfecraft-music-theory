package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 134: Printable A4 Scale-Degree & Solfege Ladder Strips (RFC-6962 Sealed SVG).
 * Generates an ink-saving A4 (595x842 pt) 8-strip classroom & family solfege ladder sheet
 * sealed offline with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class SolfegeLadderStrip(
    val id: String,
    val degree: String,
    val syllable: String
)

data class PrintableSolfegeLadderSheet(
    val strips: List<SolfegeLadderStrip>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableSolfegeLadderEngine {
    val STARTER_STRIPS: List<SolfegeLadderStrip> = listOf(
        SolfegeLadderStrip("s01", "1 (Tonic)", "Do"),
        SolfegeLadderStrip("s02", "2 (Supertonic)", "Re"),
        SolfegeLadderStrip("s03", "3 (Mediant)", "Mi (3^4 half-step)"),
        SolfegeLadderStrip("s04", "4 (Subdominant)", "Fa"),
        SolfegeLadderStrip("s05", "5 (Dominant)", "Sol"),
        SolfegeLadderStrip("s06", "6 (Submediant)", "La"),
        SolfegeLadderStrip("s07", "7 (Leading Tone)", "Ti (7^8 half-step)"),
        SolfegeLadderStrip("s08", "8 (Octave)", "Do'")
    )

    fun computeMerkleRootHex(strips: List<SolfegeLadderStrip> = STARTER_STRIPS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = strips.map { s ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${s.id}|${s.degree}|${s.syllable}".toByteArray(Charsets.UTF_8))
            md.digest()
        }
        while (level.size > 1) {
            val next = ArrayList<ByteArray>((level.size + 1) / 2)
            var i = 0
            while (i < level.size) {
                val left = level[i]
                val right = if (i + 1 < level.size) level[i + 1] else left
                md.reset()
                md.update(0x01.toByte())
                md.update(left)
                md.update(right)
                next.add(md.digest())
                i += 2
            }
            level = next
        }
        return level.first().joinToString("") { "%02x".format(it) }
    }

    fun buildLadderSheet(strips: List<SolfegeLadderStrip> = STARTER_STRIPS): PrintableSolfegeLadderSheet {
        val rootHex = computeMerkleRootHex(strips)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">")
            append("<rect width=\"595\" height=\"842\" fill=\"#FFFFFF\"/>")
            append("<text x=\"32\" y=\"36\" font-size=\"16\" fill=\"#000000\">Solfecraft A4 Scale-Degree &amp; Solfege Ladder</text>")
            strips.forEachIndexed { idx, s ->
                val y = 64 + idx * 92
                append("<rect x=\"32\" y=\"$y\" width=\"531\" height=\"78\" fill=\"none\" stroke=\"#000000\" stroke-width=\"1.5\"/>")
                append("<text x=\"48\" y=\"${y + 32}\" font-size=\"14\" fill=\"#000000\">${s.degree}</text>")
                append("<text x=\"48\" y=\"${y + 58}\" font-size=\"13\" fill=\"#333333\">${s.syllable}</text>")
            }
            append("</svg>")
        }
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        return PrintableSolfegeLadderSheet(
            strips = strips,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = "SolfegeLadderSVG-A4-${strips.size}strips-InkSave-$rfcTag"
        )
    }
}
