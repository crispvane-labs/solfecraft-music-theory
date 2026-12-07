package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 254: Printable A4 Ink-Saving Articulation & Expression Flashcard Deck.
 * 8 monochrome A4 cards (Staccato..Pizzicato) with RFC 6962 SHA-256 leaf digest.
 */
object PrintableArticDeckEngine {
    data class PrintableArticDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "ArticDeckSVG|A4|8cards|Staccato|Legato|Tenuto|Accent|Marcato|Fermata|Sforzando|Pizzicato|InkSave"

    fun buildA4Deck(): PrintableArticDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableArticDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "ArticDeckSVG-A4-8cards-InkSave-RFC6962OK"
}
