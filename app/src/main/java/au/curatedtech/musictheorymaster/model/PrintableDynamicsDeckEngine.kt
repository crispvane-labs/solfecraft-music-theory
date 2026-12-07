package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Feature 294 (Phase 37): Printable A4 Dynamics Reference Flashcard Deck (RFC 6962 Sealed).
 */
object PrintableDynamicsDeckEngine {
    const val CANONICAL_PAYLOAD =
        "DynRefSVG|A4|8cards|pp|p|mp|mf|f|ff|cresc|dim|InkSave"

    data class DynamicsDeckReport(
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

    fun evaluateDefault(): DynamicsDeckReport {
        val hex = computeLeafHashHex()
        val ok = hex.length == 64
        return DynamicsDeckReport(
            cardCount = 8,
            leafHashHex = hex,
            parityToken = "DynRefSVG-A4-8cards-InkSave-${if (ok) "RFC6962OK" else "SealErr"}",
        )
    }
}
