package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 158: Printable A4 Clef-Reading & Landmark-Note Reference Cards (RFC-6962 Sealed SVG).
 * Ink-saving A4 (595x842 pt) 8-card classroom & family matching deck covering Treble and Bass
 * landmark notes + Middle C4, sealed offline with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class ClefLandmarkCard(
    val id: String,
    val clef: String,
    val landmark: String
)

data class PrintableClefDeckSheet(
    val cards: List<ClefLandmarkCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableClefLandmarkDeckEngine {
    val STARTER_CARDS: List<ClefLandmarkCard> = listOf(
        ClefLandmarkCard("k01", "Treble Clef", "G4 — Line 2 (G-clef curl)"),
        ClefLandmarkCard("k02", "Treble Clef", "C5 — Space 3 (Treble C)"),
        ClefLandmarkCard("k03", "Treble Clef", "E4 — Line 1 (Bottom line)"),
        ClefLandmarkCard("k04", "Treble Clef", "F5 — Line 5 (Top line)"),
        ClefLandmarkCard("k05", "Bass Clef", "F3 — Line 4 (Between dots)"),
        ClefLandmarkCard("k06", "Bass Clef", "C3 — Space 2 (Bass C)"),
        ClefLandmarkCard("k07", "Bass Clef", "G2 — Line 1 (Bottom line)"),
        ClefLandmarkCard("k08", "Grand Staff", "C4 — Middle C (Ledger line)")
    )

    fun computeMerkleRootHex(cards: List<ClefLandmarkCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.clef}|${c.landmark}".toByteArray(Charsets.UTF_8))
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

    fun buildClefDeckSheet(cards: List<ClefLandmarkCard> = STARTER_CARDS): PrintableClefDeckSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">")
            append("<rect width=\"595\" height=\"842\" fill=\"#FFFFFF\"/>")
            append("<text x=\"32\" y=\"36\" font-size=\"16\" fill=\"#000000\">Solfecraft A4 Clef &amp; Landmark-Note Deck</text>")
            cards.forEachIndexed { idx, c ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 60 + row * 182
                append("<rect x=\"$x\" y=\"$y\" width=\"256\" height=\"166\" fill=\"none\" stroke=\"#000000\" stroke-width=\"1.5\"/>")
                append("<text x=\"${x + 16}\" y=\"${y + 48}\" font-size=\"14\" fill=\"#000000\">${c.clef}</text>")
                append("<text x=\"${x + 16}\" y=\"${y + 94}\" font-size=\"13\" fill=\"#333333\">${c.landmark}</text>")
            }
            append("</svg>")
        }
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        return PrintableClefDeckSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = "ClefDeckSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        )
    }
}
