package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 102: Printable A4 Key-Signature & Relative-Minor Memory Bingo Board (RFC-6962 Sealed SVG).
 * Exports an ink-saving A4 (595x842 pt) 4x4 (16-cell) classroom & family Music Theory Bingo board
 * sealed with a deterministic RFC-6962 SHA-256 Merkle root.
 */
data class BingoCell(
    val id: String,
    val label: String,
    val hint: String
)

data class PrintableBingoBoard(
    val cells: List<BingoCell>,
    val svgContent: String,
    val merkleRootHex: String,
    val parityToken: String
)

object PrintableKeySignatureBingoEngine {
    val STARTER_CELLS: List<BingoCell> = listOf(
        BingoCell("b01", "C Major", "0 #/b • Am"),
        BingoCell("b02", "G Major", "1# • Em"),
        BingoCell("b03", "D Major", "2# • Bm"),
        BingoCell("b04", "A Major", "3# • F#m"),
        BingoCell("b05", "E Major", "4# • C#m"),
        BingoCell("b06", "F Major", "1b • Dm"),
        BingoCell("b07", "Bb Major", "2b • Gm"),
        BingoCell("b08", "Eb Major", "3b • Cm"),
        BingoCell("b09", "Ab Major", "4b • Fm"),
        BingoCell("b10", "A Minor", "0 #/b • Rel C"),
        BingoCell("b11", "E Minor", "1# • Rel G"),
        BingoCell("b12", "D Minor", "1b • Rel F"),
        BingoCell("b13", "P5 Interval", "7 semitones"),
        BingoCell("b14", "M3 Interval", "4 semitones"),
        BingoCell("b15", "V -> I", "Authentic Cad."),
        BingoCell("b16", "IV -> I", "Plagal Cad.")
    )

    fun computeMerkleRootHex(cells: List<BingoCell> = STARTER_CELLS): String {
        val md = MessageDigest.getInstance("SHA-256")
        var level = cells.map { c ->
            md.reset()
            md.update(0x00.toByte())
            md.update("${c.id}|${c.label}|${c.hint}".toByteArray(Charsets.UTF_8))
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

    fun buildBingoBoard(cells: List<BingoCell> = STARTER_CELLS): PrintableBingoBoard {
        val rootHex = computeMerkleRootHex(cells)
        val svg = buildString {
            appendLine("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\" width=\"595\" height=\"842\">")
            appendLine("  <rect width=\"595\" height=\"842\" fill=\"#ffffff\"/>")
            appendLine("  <text x=\"32\" y=\"42\" font-family=\"sans-serif\" font-size=\"15\" fill=\"#0f172a\">Solfecraft: Key-Signature &amp; Relative-Minor Bingo (A4 Ink-Save, 4x4)</text>")
            cells.take(16).forEachIndexed { idx, cell ->
                val col = idx % 4
                val row = idx / 4
                val x = 32 + col * 132
                val y = 70 + row * 165
                appendLine("  <rect x=\"$x\" y=\"$y\" width=\"124\" height=\"150\" fill=\"none\" stroke=\"#0f172a\" stroke-width=\"1.5\"/>")
                appendLine("  <text x=\"${x + 62}\" y=\"${y + 68}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"13\" font-weight=\"bold\" fill=\"#0f172a\">${cell.label}</text>")
                appendLine("  <text x=\"${x + 62}\" y=\"${y + 92}\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"11\" fill=\"#334155\">${cell.hint}</text>")
            }
            appendLine("  <text x=\"32\" y=\"824\" font-family=\"monospace\" font-size=\"9\" fill=\"#334155\">RFC6962:${rootHex.take(16)}</text>")
            appendLine("</svg>")
        }.trim()
        val rfcTag = if (rootHex.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "BingoSVG-A4-4x4_${cells.size}cells-InkSave-$rfcTag"
        return PrintableBingoBoard(
            cells = cells,
            svgContent = svg,
            merkleRootHex = rootHex,
            parityToken = token
        )
    }
}
