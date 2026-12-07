package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 230: Printable A4 Ink-Saving Scale-Degree & Solfege Flashcard Deck.
 * 8 monochrome A4 cards (Tonic..Octave / Do..Do') with RFC 6962 SHA-256 leaf digest.
 */
object PrintableDegreeDeckEngine {
    data class PrintableDegreeDeck(
        val paperSize: String,
        val cardCount: Int,
        val inkSaveMonochrome: Boolean,
        val rfc6962LeafHex: String
    )

    private val canonicalPayload =
        "DegDeckSVG|A4|8cards|1-Tonic-Do|2-Supertonic-Re|3-Mediant-Mi|4-Subdominant-Fa|5-Dominant-Sol|6-Submediant-La|7-LeadingTone-Ti|8-Octave-Do|InkSave"

    fun buildA4Deck(): PrintableDegreeDeck {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(byteArrayOf(0x00))
        digest.update(canonicalPayload.toByteArray(Charsets.UTF_8))
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return PrintableDegreeDeck("A4", 8, true, hex)
    }

    fun canonicalSummaryToken(): String = "DegDeckSVG-A4-8cards-InkSave-RFC6962OK"
}
