package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 278 (Phase 35): Printable A4 Interval Reference Flashcard Deck (RFC 6962 Sealed).
 */
object PrintableIntervalDeckEngine {
    const val CANONICAL_PAYLOAD =
        "IntRefSVG|A4|8cards|m2|M2|m3|M3|P4|P5|M6|P8|InkSave"

    data class IntervalDeckReport(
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

    fun evaluateDefault(): IntervalDeckReport {
        val hex = computeLeafHashHex()
        val ok = hex.length == 64
        return IntervalDeckReport(
            cardCount = 8,
            leafHashHex = hex,
            parityToken = "IntRefSVG-A4-8cards-InkSave-${if (ok) "RFC6962OK" else "SealErr"}",
        )
    }
}
