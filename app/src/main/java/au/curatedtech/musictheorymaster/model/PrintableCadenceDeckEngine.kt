package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 198: Printable A4 Cadence & Chord-Progression Reference Deck (CadenceDeckSVG-A4).
 * Generates an ink-saving A4 (595x842 pt) 8-card SVG deck sealed with RFC-6962 SHA-256 leaf digest.
 */
data class PrintableCadenceDeckResult(
    val cardCount: Int,
    val svgMarkup: String,
    val rfc6962LeafHex: String
)

object PrintableCadenceDeckEngine {
    val cadenceCards: List<String> = listOf(
        "I - IV - V - I (Classical)",
        "ii - V - I (Jazz Turnaround)",
        "I - V - vi - IV (Pop Loop)",
        "I - vi - IV - V (50s Loop)",
        "PAC (V -> I Root)",
        "IAC (V -> I Inverted)",
        "HC (Ends on V)",
        "DC (V -> vi Surprise)"
    )

    fun buildA4Deck(): PrintableCadenceDeckResult {
        val body = cadenceCards.mapIndexed { idx, label ->
            val col = idx % 2
            val row = idx / 2
            val x = 32 + col * 270
            val y = 40 + row * 190
            "<rect x=\"$x\" y=\"$y\" width=\"250\" height=\"170\" fill=\"#FFFFFF\" stroke=\"#111827\" stroke-width=\"1.5\"/>" +
                "<text x=\"${x + 14}\" y=\"${y + 34}\" font-family=\"sans-serif\" font-size=\"13\" fill=\"#111827\">$label</text>"
        }.joinToString("")
        val svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">$body</svg>"
        val md = MessageDigest.getInstance("SHA-256")
        md.update(byteArrayOf(0x00))
        md.update(svg.toByteArray(Charsets.UTF_8))
        val hex = md.digest().joinToString("") { "%02x".format(it) }
        return PrintableCadenceDeckResult(cadenceCards.size, svg, hex)
    }

    fun canonicalSummaryToken(): String {
        val deck = buildA4Deck()
        val seal = if (deck.rfc6962LeafHex.length == 64) "RFC6962OK" else "SealErr"
        return "CadenceDeckSVG-A4-${deck.cardCount}cards-InkSave-$seal"
    }
}
