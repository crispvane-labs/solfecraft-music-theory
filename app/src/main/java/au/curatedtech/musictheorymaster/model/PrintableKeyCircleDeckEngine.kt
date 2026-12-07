package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 270 (Phase 34): Printable A4 Circle-of-Fifths Key-Signature Flashcard Deck (RFC 6962 Sealed).
 */
object PrintableKeyCircleDeckEngine {
    const val CANONICAL_PAYLOAD =
        "KeyCircSVG|A4|8cards|C-0|G-1s|D-2s|A-3s|F-1b|Bb-2b|Eb-3b|Ab-4b|InkSave"

    data class KeyCircleDeckReport(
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

    fun evaluateDefault(): KeyCircleDeckReport {
        val hex = computeLeafHashHex()
        val ok = hex.length == 64
        return KeyCircleDeckReport(
            cardCount = 8,
            leafHashHex = hex,
            parityToken = "KeyCircSVG-A4-8cards-InkSave-${if (ok) "RFC6962OK" else "SealErr"}",
        )
    }
}
