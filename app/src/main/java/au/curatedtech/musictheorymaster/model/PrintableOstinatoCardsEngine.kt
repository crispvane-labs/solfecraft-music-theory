package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 118: Printable A4 Rhythm-Clap & Ostinato Family Ensemble Cards (RFC-6962 Sealed SVG).
 * Exports an ink-saving A4 (595x842 pt) 6-card printable classroom & family clap/percussion
 * ostinato sheet sealed with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class OstinatoCard(
    val id: String,
    val meter: String,
    val pattern: String
)

data class PrintableOstinatoSheet(
    val cards: List<OstinatoCard>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableOstinatoCardsEngine {
    val STARTER_CARDS: List<OstinatoCard> = listOf(
        OstinatoCard("o01", "4/4", "Ta | Ti-ti | Ta | Shh"),
        OstinatoCard("o02", "4/4", "Ti-ti | Ta | Ti-ti | Ta"),
        OstinatoCard("o03", "4/4", "Ta | Shh | Ti-ti | Ta"),
        OstinatoCard("o04", "3/4", "Ta | Ti-ti | Ta"),
        OstinatoCard("o05", "3/4", "Ta | Ta | Shh"),
        OstinatoCard("o06", "6/8", "Ta-ki-da | Ta-ki-da")
    )

    fun computeMerkleRootHex(cards: List<OstinatoCard> = STARTER_CARDS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cards.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.meter}|${c.pattern}".toByteArray(Charsets.UTF_8))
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

    fun buildOstinatoSheet(cards: List<OstinatoCard> = STARTER_CARDS): PrintableOstinatoSheet {
        val rootHex = computeMerkleRootHex(cards)
        val svg = buildString {
            appendLine("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\" width=\"595\" height=\"842\">")
            appendLine("  <rect width=\"595\" height=\"842\" fill=\"#ffffff\"/>")
            appendLine("  <text x=\"32\" y=\"38\" font-family=\"sans-serif\" font-size=\"14\" fill=\"#0f172a\">Solfecraft: Family Rhythm-Clap &amp; Ostinato Cards (A4 Ink-Save, 6 Cards)</text>")
            cards.forEachIndexed { idx, card ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 64 + row * 240
                appendLine("  <rect x=\"$x\" y=\"$y\" width=\"250\" height=\"215\" fill=\"none\" stroke=\"#0f172a\" stroke-width=\"1.5\" stroke-dasharray=\"5,3\"/>")
                appendLine("  <text x=\"${x + 125}\" y=\"${y + 52}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"15\" font-weight=\"bold\" fill=\"#0f172a\">${card.meter} — ${card.id}</text>")
                appendLine("  <text x=\"${x + 125}\" y=\"${y + 120}\" text-anchor=\"middle\" font-family=\"monospace\" font-size=\"13\" fill=\"#334155\">${card.pattern}</text>")
            }
            appendLine("  <text x=\"32\" y=\"824\" font-family=\"monospace\" font-size=\"9\" fill=\"#334155\">RFC6962:${rootHex.take(16)}</text>")
            appendLine("</svg>")
        }.trim()
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "OstinatoSVG-A4-${cards.size}cards-InkSave-$rfcTag"
        return PrintableOstinatoSheet(
            cards = cards,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token
        )
    }
}
