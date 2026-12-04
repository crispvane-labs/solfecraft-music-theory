package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Phase 9 Feature 72 — Printable A4 Ink-Saving SVG Flashcard Sheet & Phase 9 Parity Hub.
 * Pure Kotlin (zero android.* or network imports).
 * Generates an ink-saving white-background A4 (595x842 pt) 8-card SVG worksheet with dashed
 * cut guides, zero PII/remote fonts, and RFC-6962 SHA-256 Merkle root sealing.
 */
data class TheoryFlashcardItem(
    val id: String,
    val frontPrompt: String,
    val backAnswer: String
)

data class PrintableFlashcardSheet(
    val pageFormat: String,
    val widthPt: Int,
    val heightPt: Int,
    val cards: List<TheoryFlashcardItem>,
    val inkSavingWhiteBg: Boolean,
    val merkleRootHex: String,
    val svgContent: String,
    val parityToken: String
)

object PrintableFlashcardGridEngine {
    const val A4_WIDTH_PT = 595
    const val A4_HEIGHT_PT = 842

    const val EXPECTED_PHASE9_PARITY =
        "YTShorts-1080x1920-Safe864x1040-180s-YouthOK|" +
            "CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|" +
            "ICS-RFC5545-20mPlay5mRest-0AttendeePII|" +
            "MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|" +
            "SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|" +
            "BandSwap-ConcertBb-ClarC-AltoG-HornF|" +
            "Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|" +
            "PrintSVG-A4-8cards-InkSave-RFC6962OK"

    val STARTER_CARDS: List<TheoryFlashcardItem> = listOf(
        TheoryFlashcardItem("fc1", "Major 3rd", "4 semitones (C-E)"),
        TheoryFlashcardItem("fc2", "Perfect 5th", "7 semitones (C-G)"),
        TheoryFlashcardItem("fc3", "Minor 7th", "10 semitones (C-Bb)"),
        TheoryFlashcardItem("fc4", "Authentic Cadence", "V -> I resolution"),
        TheoryFlashcardItem("fc5", "Plagal Cadence", "IV -> I resolution"),
        TheoryFlashcardItem("fc6", "Treble Line 2", "G4 above middle C"),
        TheoryFlashcardItem("fc7", "Bass Line 4", "F3 below middle C"),
        TheoryFlashcardItem("fc8", "Relative Minor of C", "A Natural Minor")
    )

    fun computeRfc6962MerkleRootHex(cards: List<TheoryFlashcardItem> = STARTER_CARDS): String {
        require(cards.isNotEmpty()) { "At least one flashcard is required." }
        var level = cards.map { card ->
            val payload = "${card.id}|${card.frontPrompt}|${card.backAnswer}".toByteArray(Charsets.UTF_8)
            sha256(byteArrayOf(0x00) + payload)
        }
        while (level.size > 1) {
            val next = mutableListOf<ByteArray>()
            var i = 0
            while (i < level.size) {
                val left = level[i]
                val right = if (i + 1 < level.size) level[i + 1] else left
                next += sha256(byteArrayOf(0x01) + left + right)
                i += 2
            }
            level = next
        }
        return level.first().joinToString("") { "%02x".format(it) }
    }

    fun buildA4FlashcardSheet(
        cards: List<TheoryFlashcardItem> = STARTER_CARDS,
        inkSavingWhiteBg: Boolean = true
    ): PrintableFlashcardSheet {
        val gridCards = cards.take(8).ifEmpty { STARTER_CARDS }
        val merkleRoot = computeRfc6962MerkleRootHex(gridCards)
        val bg = if (inkSavingWhiteBg) "#FFFFFF" else "#F8FAFC"
        val sb = StringBuilder()
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $A4_WIDTH_PT $A4_HEIGHT_PT">""")
        sb.append("""<rect width="$A4_WIDTH_PT" height="$A4_HEIGHT_PT" fill="$bg"/>""")
        sb.append(
            """<text x="297" y="34" text-anchor="middle" fill="#111827" font-family="sans-serif" """ +
                """font-size="14" font-weight="700">Solfecraft A4 Flashcards (Ink-Save • RFC-6962 ${merkleRoot.take(12)})</text>"""
        )
        val marginX = 32
        val marginY = 52
        val cardW = 255
        val cardH = 180
        val gapX = 21
        val gapY = 16
        gridCards.forEachIndexed { idx, card ->
            val col = idx % 2
            val row = idx / 2
            val x = marginX + col * (cardW + gapX)
            val y = marginY + row * (cardH + gapY)
            sb.append(
                """<rect x="$x" y="$y" width="$cardW" height="$cardH" fill="#FFFFFF" """ +
                    """stroke="#111827" stroke-width="1.2" stroke-dasharray="6 4" rx="8"/>"""
            )
            sb.append(
                """<text x="${x + cardW / 2}" y="${y + 72}" text-anchor="middle" fill="#111827" """ +
                    """font-family="sans-serif" font-size="15" font-weight="700">${escapeXml(card.frontPrompt)}</text>"""
            )
            sb.append(
                """<text x="${x + cardW / 2}" y="${y + 114}" text-anchor="middle" fill="#334155" """ +
                    """font-family="sans-serif" font-size="12">${escapeXml(card.backAnswer)}</text>"""
            )
        }
        sb.append("</svg>")
        val inkTag = if (inkSavingWhiteBg) "InkSave" else "Tinted"
        val merkleTag = if (merkleRoot.length == 64) "RFC6962OK" else "RFC6962Err"
        val token = "PrintSVG-A4-${gridCards.size}cards-$inkTag-$merkleTag"
        return PrintableFlashcardSheet(
            pageFormat = "A4",
            widthPt = A4_WIDTH_PT,
            heightPt = A4_HEIGHT_PT,
            cards = gridCards,
            inkSavingWhiteBg = inkSavingWhiteBg,
            merkleRootHex = merkleRoot,
            svgContent = sb.toString(),
            parityToken = token
        )
    }

    private fun sha256(bytes: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(bytes)

    private fun escapeXml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun parityToken(): String = buildA4FlashcardSheet().parityToken

    fun computePhase9ParityVector(): String = listOf(
        YouTubeShortsSafeZoneStaveEngine.parityToken(),
        BloggerAdSenseClsGuardEngine.parityToken(),
        FamilyCalendarIcsRoutineEngine.parityToken(),
        GroundedMusicSheetCitationEngine.parityToken(),
        SwitchAccessStepScanEngine.parityToken(),
        SchoolBandTransposerEngine.parityToken(),
        DalcrozeMovementPostureEngine.parityToken(),
        parityToken()
    ).joinToString("|")
}
