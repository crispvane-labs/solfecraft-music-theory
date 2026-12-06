package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 150: Printable A4 Tempo-Marking & BPM Reference Cards (RFC-6962 Sealed SVG).
 * Ink-saving A4 (595x842 pt) 8-card classroom & family matching deck covering classical
 * tempo markings (Largo through Presto) with standard BPM ranges, sealed with RFC-6962 SHA-256.
 */
data class TempoReferenceCard(
    val id: String,
    val marking: String,
    val bpmRange: String
)

data class PrintableTempoDeckSheet(
    val cards: List<TempoReferenceCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableTempoReferenceDeckEngine {
    val STARTER_CARDS: List<TempoReferenceCard> = listOf(
        TempoReferenceCard("t01", "Largo", "40 - 60 BPM (Broad & slow)"),
        TempoReferenceCard("t02", "Adagio", "66 - 76 BPM (Slow & expressive)"),
        TempoReferenceCard("t03", "Andante", "76 - 108 BPM (Walking pace)"),
        TempoReferenceCard("t04", "Moderato", "108 - 120 BPM (Moderate)"),
        TempoReferenceCard("t05", "Allegretto", "112 - 120 BPM (Moderately fast)"),
        TempoReferenceCard("t06", "Allegro", "120 - 156 BPM (Fast & bright)"),
        TempoReferenceCard("t07", "Vivace", "156 - 176 BPM (Lively & fast)"),
        TempoReferenceCard("t08", "Presto", "168 - 200 BPM (Very fast)")
    )

    fun computeMerkleRootHex(cards: List<TempoReferenceCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.marking}|${c.bpmRange}".toByteArray(Charsets.UTF_8))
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

    fun buildTempoDeckSheet(cards: List<TempoReferenceCard> = STARTER_CARDS): PrintableTempoDeckSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">")
            append("<rect width=\"595\" height=\"842\" fill=\"#FFFFFF\"/>")
            append("<text x=\"32\" y=\"36\" font-size=\"16\" fill=\"#000000\">Solfecraft A4 Tempo-Marking &amp; BPM Deck</text>")
            cards.forEachIndexed { idx, c ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 60 + row * 182
                append("<rect x=\"$x\" y=\"$y\" width=\"256\" height=\"166\" fill=\"none\" stroke=\"#000000\" stroke-width=\"1.5\"/>")
                append("<text x=\"${x + 16}\" y=\"${y + 48}\" font-size=\"14\" fill=\"#000000\">${c.marking}</text>")
                append("<text x=\"${x + 16}\" y=\"${y + 94}\" font-size=\"13\" fill=\"#333333\">${c.bpmRange}</text>")
            }
            append("</svg>")
        }
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        return PrintableTempoDeckSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = "TempoDeckSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        )
    }
}
