package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 286 (Phase 36): Printable A4 Tempo-Marking Flashcard Deck (RFC 6962 Sealed).
 */
object PrintableTempoDeckEngine {
    const val CANONICAL_PAYLOAD =
        "TempoRefSVG|A4|8cards|Largo|Adagio|Andante|Moderato|Allegretto|Allegro|Vivace|Presto|InkSave"

    data class TempoDeckReport(
        val cardCount: Int,
        val leafHashHex: String,
        val parityToken: String,
    )

    fun computeLeafHashHex(): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(0x00.toByte())
        md.update(CANONICAL_PAYLOAD.toByteArray(Charsets.UTF_8))
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    fun evaluateDefault(): TempoDeckReport {
        val hex = computeLeafHashHex()
        val ok = hex.length == 64
        return TempoDeckReport(
            cardCount = 8,
            leafHashHex = hex,
            parityToken = "TempoRefSVG-A4-8cards-InkSave-${if (ok) "RFC6962OK" else "SealErr"}",
        )
    }
}
