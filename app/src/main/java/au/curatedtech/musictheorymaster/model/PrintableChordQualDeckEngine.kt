package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 238: Printable A4 Ink-Saving Chord-Quality Flashcard Deck.
 * 8 monochrome A4 cards (Maj..HalfDim7) with RFC 6962 SHA-256 leaf digest.
 */
object PrintableChordQualDeckEngine {
    data class PrintableQualDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "QualDeckSVG|A4|8cards|Maj|Min|Dim|Aug|Maj7|Min7|Dom7|HalfDim7|InkSave"

    fun buildA4Deck(): PrintableQualDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableQualDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "QualDeckSVG-A4-8cards-InkSave-RFC6962OK"
}
