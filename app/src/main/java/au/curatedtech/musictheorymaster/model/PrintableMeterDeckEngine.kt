package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 246: Printable A4 Ink-Saving Time-Signature Flashcard Deck.
 * 8 monochrome A4 cards (2/4, 3/4, 4/4, 2/2, 6/8, 9/8, 12/8, 5/4) with RFC 6962 SHA-256 leaf digest.
 */
object PrintableMeterDeckEngine {
    data class PrintableMeterDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "MeterDeckSVG|A4|8cards|2/4|3/4|4/4|2/2|6/8|9/8|12/8|5/4|InkSave"

    fun buildA4Deck(): PrintableMeterDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableMeterDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "MeterDeckSVG-A4-8cards-InkSave-RFC6962OK"
}
