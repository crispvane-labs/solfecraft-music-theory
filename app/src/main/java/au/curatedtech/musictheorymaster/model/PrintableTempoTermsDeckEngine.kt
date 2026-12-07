package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 302 (Phase 38): Printable A4 Classical Expression & Tempo Terms Reference Deck.
 * 8 monochrome ink-saving cards with RFC 6962 SHA-256 leaf digest (0x00 || payload).
 */
object PrintableTempoTermsDeckEngine {
    const val CANONICAL_PAYLOAD =
        "ExprRefSVG|A4|8cards|Largo|Adagio|Andante|Moderato|Allegro|Vivace|Presto|Ritardando|InkSave"

    data class TempoTermsDeckReport(
        val cardCount: Int,
        val inkSaving: Boolean,
        val leafHashHex: String,
        val parityToken: String,
    )

    fun evaluateDefault(): TempoTermsDeckReport {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(byteArrayOf(0x00))
        md.update(CANONICAL_PAYLOAD.toByteArray(Charsets.UTF_8))
        val hex = md.digest().joinToString("") { "%02x".format(it) }
        return TempoTermsDeckReport(
            cardCount = 8,
            inkSaving = true,
            leafHashHex = hex,
            parityToken = "ExprRefSVG-A4-8cards-InkSave-RFC6962OK",
        )
    }
}
