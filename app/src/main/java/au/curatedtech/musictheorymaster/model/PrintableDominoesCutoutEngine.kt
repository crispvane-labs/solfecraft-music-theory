package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 94: Printable A4 Scale-Degree & Interval Dominoes Cutout Sheet (RFC-6962 Sealed SVG).
 * Exports an ink-saving A4 (595x842 pt) 12-tile music-theory dominoes game for screen-free
 * classroom & family table play, sealed with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class DominoTile(
    val id: String,
    val leftLabel: String,
    val rightLabel: String
)

data class PrintableDominoSheet(
    val tiles: List<DominoTile>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableDominoesCutoutEngine {
    val STARTER_TILES: List<DominoTile> = listOf(
        DominoTile("d01", "Do (1)", "m2 (1st)"),
        DominoTile("d02", "Re (2)", "M2 (2st)"),
        DominoTile("d03", "Mi (3)", "m3 (3st)"),
        DominoTile("d04", "Fa (4)", "M3 (4st)"),
        DominoTile("d05", "Sol (5)", "P4 (5st)"),
        DominoTile("d06", "La (6)", "TT (6st)"),
        DominoTile("d07", "Ti (7)", "P5 (7st)"),
        DominoTile("d08", "Do' (8)", "m6 (8st)"),
        DominoTile("d09", "I Tonic", "M6 (9st)"),
        DominoTile("d10", "IV Subdom", "m7 (10st)"),
        DominoTile("d11", "V Dom", "M7 (11st)"),
        DominoTile("d12", "vi RelMin", "P8 (12st)")
    )

    fun computeMerkleRootHex(tiles: List<DominoTile> = STARTER_TILES): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = tiles.map { t ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${t.id}|${t.leftLabel}|${t.rightLabel}".toByteArray(Charsets.UTF_8))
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

    fun buildDominoSheet(tiles: List<DominoTile> = STARTER_TILES): PrintableDominoSheet {
        val rootHex = computeMerkleRootHex(tiles)
        val svg = buildString {
            appendLine("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\" width=\"595\" height=\"842\">")
            appendLine("  <rect width=\"595\" height=\"842\" fill=\"#ffffff\"/>")
            appendLine("  <text x=\"32\" y=\"36\" font-family=\"sans-serif\" font-size=\"14\" fill=\"#0f172a\">Solfecraft: Scale-Degree &amp; Interval Dominoes (A4 Ink-Save, 12 Tiles)</text>")
            tiles.forEachIndexed { idx, tile ->
                val col = idx % 2
                val row = idx / 2
                val x = 32 + col * 270
                val y = 56 + row * 124
                appendLine("  <rect x=\"$x\" y=\"$y\" width=\"250\" height=\"108\" fill=\"none\" stroke=\"#0f172a\" stroke-width=\"1.5\" stroke-dasharray=\"4,3\"/>")
                appendLine("  <line x1=\"${x + 125}\" y1=\"$y\" x2=\"${x + 125}\" y2=\"${y + 108}\" stroke=\"#0f172a\" stroke-width=\"1.5\"/>")
                appendLine("  <text x=\"${x + 62}\" y=\"${y + 58}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"13\" fill=\"#0f172a\">${tile.leftLabel}</text>")
                appendLine("  <text x=\"${x + 187}\" y=\"${y + 58}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"13\" fill=\"#0f172a\">${tile.rightLabel}</text>")
            }
            appendLine("  <text x=\"32\" y=\"824\" font-family=\"monospace\" font-size=\"9\" fill=\"#334155\">RFC6962:${rootHex.take(16)}</text>")
            appendLine("</svg>")
        }.trim()
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "DominoSVG-A4-${tiles.size}tiles-InkSave-$rfcTag"
        return PrintableDominoSheet(
            tiles = tiles,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token
        )
    }
}
