package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 110: Printable A4 Clef-Reading & Ledger-Line Practice Strips (RFC-6962 Sealed SVG).
 * Exports an ink-saving A4 (595x842 pt) 8-strip classroom & family sight-reading worksheet
 * covering treble and bass ledger lines (C4, A5, E2), sealed with an RFC-6962 SHA-256 Merkle root.
 */
data class LedgerStrip(
    val id: String,
    val clef: String,
    val targetNotes: String
)

data class PrintableLedgerSheet(
    val strips: List<LedgerStrip>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableLedgerLineStripsEngine {
    val STARTER_STRIPS: List<LedgerStrip> = listOf(
        LedgerStrip("s01", "Treble", "C4 - D4 - E4 - C4"),
        LedgerStrip("s02", "Treble", "A5 - B5 - C6 - A5"),
        LedgerStrip("s03", "Treble", "A3 - B3 - C4 - D4"),
        LedgerStrip("s04", "Treble", "G5 - A5 - B5 - G5"),
        LedgerStrip("s05", "Bass", "C4 - B3 - A3 - C4"),
        LedgerStrip("s06", "Bass", "E2 - D2 - C2 - E2"),
        LedgerStrip("s07", "Bass", "D4 - C4 - B3 - A3"),
        LedgerStrip("s08", "Grand", "E2 - C4 - A5 - C4")
    )

    fun computeMerkleRootHex(strips: List<LedgerStrip> = STARTER_STRIPS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = strips.map { s ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${s.id}|${s.clef}|${s.targetNotes}".toByteArray(Charsets.UTF_8))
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

    fun buildLedgerSheet(strips: List<LedgerStrip> = STARTER_STRIPS): PrintableLedgerSheet {
        val rootHex = computeMerkleRootHex(strips)
        val svg = buildString {
            appendLine("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\" width=\"595\" height=\"842\">")
            appendLine("  <rect width=\"595\" height=\"842\" fill=\"#ffffff\"/>")
            appendLine("  <text x=\"32\" y=\"38\" font-family=\"sans-serif\" font-size=\"14\" fill=\"#0f172a\">Solfecraft: Ledger-Line Sight-Reading Strips (A4 Ink-Save, 8 Strips)</text>")
            strips.forEachIndexed { idx, strip ->
                val y = 60 + idx * 92
                appendLine("  <rect x=\"32\" y=\"$y\" width=\"531\" height=\"78\" fill=\"none\" stroke=\"#0f172a\" stroke-width=\"1.2\" stroke-dasharray=\"4,3\"/>")
                appendLine("  <text x=\"48\" y=\"${y + 32}\" font-family=\"sans-serif\" font-size=\"12\" font-weight=\"bold\" fill=\"#0f172a\">${strip.clef} Clef — ${strip.id}</text>")
                appendLine("  <text x=\"48\" y=\"${y + 56}\" font-family=\"monospace\" font-size=\"12\" fill=\"#334155\">${strip.targetNotes}</text>")
            }
            appendLine("  <text x=\"32\" y=\"824\" font-family=\"monospace\" font-size=\"9\" fill=\"#334155\">RFC6962:${rootHex.take(16)}</text>")
            appendLine("</svg>")
        }.trim()
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "LedgerSVG-A4-${strips.size}strips-InkSave-$rfcTag"
        return PrintableLedgerSheet(
            strips = strips,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token
        )
    }
}
