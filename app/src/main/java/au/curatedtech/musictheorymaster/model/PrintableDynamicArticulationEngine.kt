package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 142: Printable A4 Dynamic & Articulation Symbol Cards (RFC-6962 Sealed SVG).
 * Generates an ink-saving A4 (595x842 pt) 8-card printable classroom & family matching deck
 * covering dynamics (pp, p, mp, mf, f, ff) and articulations (staccato, legato),
 * sealed offline with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class DynamicArticulationCard(
    val id: String,
    val symbol: String,
    val meaning: String
)

data class PrintableDynamicArticulationSheet(
    val cards: List<DynamicArticulationCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableDynamicArticulationEngine {
    val STARTER_CARDS: List<DynamicArticulationCard> = listOf(
        DynamicArticulationCard("d01", "pp (pianissimo)", "Very soft"),
        DynamicArticulationCard("d02", "p (piano)", "Soft"),
        DynamicArticulationCard("d03", "mp (mezzo-piano)", "Moderately soft"),
        DynamicArticulationCard("d04", "mf (mezzo-forte)", "Moderately loud"),
        DynamicArticulationCard("d05", "f (forte)", "Loud"),
        DynamicArticulationCard("d06", "ff (fortissimo)", "Very loud"),
        DynamicArticulationCard("d07", "Staccato (dot)", "Short and detached"),
        DynamicArticulationCard("d08", "Legato (slur)", "Smooth and connected")
    )

    fun computeMerkleRootHex(cards: List<DynamicArticulationCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.symbol}|${c.meaning}".toByteArray(Charsets.UTF_8))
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

    fun buildDynamicCardsSheet(cards: List<DynamicArticulationCard> = STARTER_CARDS): PrintableDynamicArticulationSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">")
            append("<rect width=\"595\" height=\"842\" fill=\"#FFFFFF\"/>")
            append("<text x=\"32\" y=\"36\" font-size=\"16\" fill=\"#000000\">Solfecraft A4 Dynamics &amp; Articulation Deck</text>")
            cards.forEachIndexed { idx, c ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 60 + row * 182
                append("<rect x=\"$x\" y=\"$y\" width=\"256\" height=\"166\" fill=\"none\" stroke=\"#000000\" stroke-width=\"1.5\"/>")
                append("<text x=\"${x + 16}\" y=\"${y + 48}\" font-size=\"14\" fill=\"#000000\">${c.symbol}</text>")
                append("<text x=\"${x + 16}\" y=\"${y + 94}\" font-size=\"13\" fill=\"#333333\">${c.meaning}</text>")
            }
            append("</svg>")
        }
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        return PrintableDynamicArticulationSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = "DynArtSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        )
    }
}
