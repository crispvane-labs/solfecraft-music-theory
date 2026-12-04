package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Guided Active Transcription Workbook Engine.
 * Pairs A-B audio loop bars with transcribed bass, guide-tone pairs, and Roman numerals.
 */

data class TranscriptionBarEntry(
    val barNumber: Int,
    val startMs: Int,
    val endMs: Int,
    val bassMidi: Int,
    val guideTonesMidi: List<Int>,
    val romanNumeral: String,
)

data class TranscriptionWorkbookAudit(
    val keyLabel: String,
    val verifiedBars: Int,
    val totalBars: Int,
    val romanChain: String,
    val parityToken: String,
)

object ActiveTranscriptionWorkbookEngine {

    fun starterTurnaroundBars(): List<TranscriptionBarEntry> = listOf(
        TranscriptionBarEntry(1, 0, 2000, 62, listOf(65, 72), "ii7"),
        TranscriptionBarEntry(2, 2000, 4000, 67, listOf(65, 71), "V7"),
        TranscriptionBarEntry(3, 4000, 6000, 60, listOf(64, 71), "Imaj7"),
    )

    fun auditWorkbook(
        keyLabel: String = "C Major",
        bars: List<TranscriptionBarEntry> = starterTurnaroundBars(),
    ): TranscriptionWorkbookAudit {
        val valid = bars.count { entry ->
            entry.endMs > entry.startMs &&
                entry.bassMidi in 24..96 &&
                entry.guideTonesMidi.isNotEmpty() &&
                entry.romanNumeral.isNotBlank()
        }
        val chain = bars.joinToString("-") { it.romanNumeral }
        return TranscriptionWorkbookAudit(
            keyLabel = keyLabel,
            verifiedBars = valid,
            totalBars = bars.size,
            romanChain = chain,
            parityToken = "Trans-${valid}bars-$chain",
        )
    }

    fun auditionChords(bars: List<TranscriptionBarEntry> = starterTurnaroundBars()): List<List<Int>> =
        bars.map { listOf(it.bassMidi - 12, it.bassMidi) + it.guideTonesMidi }
}
