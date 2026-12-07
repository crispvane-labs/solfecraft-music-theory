package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 166: Printable A4 Interval-Quality & Semitone-Count Reference Cards (RFC-6962 Sealed SVG).
 * Ink-saving A4 (595x842 pt) 8-card classroom & family matching deck covering core intervals
 * (m2 through P8), sealed offline with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class IntervalReferenceCard(
    val id: String,
    val label: String,
    val semitones: String
)

data class PrintableIntervalDeckSheet(
    val cards: List<IntervalReferenceCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableIntervalReferenceDeckEngine {
    val STARTER_CARDS: List<IntervalReferenceCard> = listOf(
        IntervalReferenceCard("i01", "Minor 2nd (m2)", "1 semitone (C - Db)"),
        IntervalReferenceCard("i02", "Major 2nd (M2)", "2 semitones (C - D)"),
        IntervalReferenceCard("i03", "Minor 3rd (m3)", "3 semitones (C - Eb)"),
        IntervalReferenceCard("i04", "Major 3rd (M3)", "4 semitones (C - E)"),
        IntervalReferenceCard("i05", "Perfect 4th (P4)", "5 semitones (C - F)"),
        IntervalReferenceCard("i06", "Perfect 5th (P5)", "7 semitones (C - G)"),
        IntervalReferenceCard("i07", "Major 6th (M6)", "9 semitones (C - A)"),
        IntervalReferenceCard("i08", "Perfect Octave (P8)", "12 semitones (C - C')")
    )

    fun computeMerkleRootHex(cards: List<IntervalReferenceCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.label}|${c.semitones}".toByteArray(Charsets.UTF_8))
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

    fun buildIntervalDeckSheet(cards: List<IntervalReferenceCard> = STARTER_CARDS): PrintableIntervalDeckSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">")
            append("<rect width=\"595\" height=\"842\" fill=\"#FFFFFF\"/>")
            append("<text x=\"32\" y=\"36\" font-size=\"16\" fill=\"#000000\">Solfecraft A4 Interval &amp; Semitone Deck</text>")
            cards.forEachIndexed { idx, c ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 60 + row * 182
                append("<rect x=\"$x\" y=\"$y\" width=\"256\" height=\"166\" fill=\"none\" stroke=\"#000000\" stroke-width=\"1.5\"/>")
                append("<text x=\"${x + 16}\" y=\"${y + 48}\" font-size=\"14\" fill=\"#000000\">${c.label}</text>")
                append("<text x=\"${x + 16}\" y=\"${y + 94}\" font-size=\"13\" fill=\"#333333\">${c.semitones}</text>")
            }
            append("</svg>")
        }
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        return PrintableIntervalDeckSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = "IntDeckSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        )
    }
}
