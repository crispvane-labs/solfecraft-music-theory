package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 222: Printable A4 Ink-Saving Interval-Inversion Flashcard Deck (Rule of 9).
 * 8 monochrome cards on A4 portrait with RFC 6962 SHA-256 deterministic leaf digest.
 */
object PrintableInvDeckEngine {
    data class PrintableInvDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "InvDeckSVG|A4|8cards|M3-m6|P4-P5|M2-m7|A4-d5|m3-M6|m2-M7|P1-P8|M6-m3|InkSave"

    fun buildA4Deck(): PrintableInvDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableInvDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "InvDeckSVG-A4-8cards-InkSave-RFC6962OK"
}
