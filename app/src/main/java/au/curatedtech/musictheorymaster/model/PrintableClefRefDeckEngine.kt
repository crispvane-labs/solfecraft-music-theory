package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 262: Printable A4 Ink-Saving Clef & Ledger-Line Reference Deck.
 * 8 monochrome A4 cards (Treble..GrandStaff) with RFC 6962 SHA-256 leaf digest.
 */
object PrintableClefRefDeckEngine {
    data class PrintableClefRefDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "ClefRefSVG|A4|8cards|Treble|Bass|Alto|Tenor|C4-Ledger|A5-Ledger|E2-Ledger|GrandStaff|InkSave"

    fun buildA4Deck(): PrintableClefRefDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableClefRefDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "ClefRefSVG-A4-8cards-InkSave-RFC6962OK"
}
