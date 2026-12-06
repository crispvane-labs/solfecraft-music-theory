package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 126: Printable A4 Chord-Quality & Inversion Matching Deck (RFC-6962 Sealed SVG).
 * Exports an ink-saving A4 (595x842 pt) 8-card printable classroom & family matching deck
 * covering triad qualities (Maj, Min, Dim, Aug) and inversions (Root, 1st 6, 2nd 6/4),
 * sealed with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class ChordDeckCard(
    val id: String,
    val title: String,
    val detail: String
)

data class PrintableChordDeckSheet(
    val cards: List<ChordDeckCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableChordInversionDeckEngine {
    val STARTER_CARDS: List<ChordDeckCard> = listOf(
        ChordDeckCard("c01", "Major Triad", "0 - 4 - 7 (C-E-G)"),
        ChordDeckCard("c02", "Minor Triad", "0 - 3 - 7 (C-Eb-G)"),
        ChordDeckCard("c03", "Diminished Triad", "0 - 3 - 6 (C-Eb-Gb)"),
        ChordDeckCard("c04", "Augmented Triad", "0 - 4 - 8 (C-E-G#)"),
        ChordDeckCard("c05", "Root Position (5/3)", "Bass = Root (C-E-G)"),
        ChordDeckCard("c06", "1st Inversion (6)", "Bass = 3rd (E-G-C)"),
        ChordDeckCard("c07", "2nd Inversion (6/4)", "Bass = 5th (G-C-E)"),
        ChordDeckCard("c08", "Dominant 7th (V7)", "0 - 4 - 7 - 10 (G-B-D-F)")
    )

    fun computeMerkleRootHex(cards: List<ChordDeckCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.title}|${c.detail}".toByteArray(Charsets.UTF_8))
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

    fun buildChordDeckSheet(cards: List<ChordDeckCard> = STARTER_CARDS): PrintableChordDeckSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            appendLine("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\" width=\"595\" height=\"842\">")
            appendLine("  <rect width=\"595\" height=\"842\" fill=\"#ffffff\"/>")
            appendLine("  <text x=\"32\" y=\"38\" font-family=\"sans-serif\" font-size=\"14\" fill=\"#0f172a\">Solfecraft: Chord Quality &amp; Inversion Matching Deck (A4 Ink-Save, 8 Cards)</text>")
            cards.forEachIndexed { idx, card ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 60 + row * 182
                appendLine("  <rect x=\"$x\" y=\"$y\" width=\"250\" height=\"164\" fill=\"none\" stroke=\"#0f172a\" stroke-width=\"1.5\" stroke-dasharray=\"5,3\"/>")
                appendLine("  <text x=\"${x + 125}\" y=\"${y + 62}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"14\" font-weight=\"bold\" fill=\"#0f172a\">${card.title}</text>")
                appendLine("  <text x=\"${x + 125}\" y=\"${y + 102}\" text-anchor=\"middle\" font-family=\"monospace\" font-size=\"12\" fill=\"#334155\">${card.detail}</text>")
            }
            appendLine("  <text x=\"32\" y=\"824\" font-family=\"monospace\" font-size=\"9\" fill=\"#334155\">RFC6962:${rootHex.take(16)}</text>")
            appendLine("</svg>")
        }.trim()
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "ChordDeckSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        return PrintableChordDeckSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token
        )
    }
}
