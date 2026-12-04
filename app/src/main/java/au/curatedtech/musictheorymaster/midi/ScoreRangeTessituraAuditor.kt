package au.curatedtech.musictheorymaster.midi

import kotlin.math.abs

enum class VoiceRangeTarget(
    val id: String,
    val label: String,
    val shortLabel: String,
    val comfortLowMidi: Int,
    val comfortHighMidi: Int,
    val outerLowMidi: Int,
    val outerHighMidi: Int,
) {
    SopranoVoice("range_soprano", "Soprano Voice", "Soprano", 64, 77, 60, 81),
    AltoVoice("range_alto", "Alto Voice", "Alto", 57, 69, 53, 74),
    TenorVoice("range_tenor", "Tenor Voice", "Tenor", 52, 65, 48, 69),
    BassVoice("range_bass", "Bass Voice", "Bass", 45, 57, 40, 62),
    SoloViolin("range_violin", "Solo Violin", "Violin", 55, 84, 55, 93),
}

enum class RangeDemoPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val melodyMidi: List<Int>,
    val summary: String,
) {
    ChoralSopranoClean(
        id = "range_soprano_clean",
        shortLabel = "Cantabile Line",
        label = "Idiomatic Cantabile Vocal Phrase",
        melodyMidi = listOf(67, 69, 71, 72, 74, 72, 71, 69, 67, 65, 64, 67),
        summary = "Moves smoothly inside comfortable middle-upper vocal tessitura with natural stepwise lyric contours.",
    ),
    ExtremeLeapTrap(
        id = "range_leap_trap",
        shortLabel = "10th / TT Leaps",
        label = "Awkward Disjunct Leap & Ceiling Test",
        melodyMidi = listOf(60, 76, 63, 69, 84, 62, 68, 72),
        summary = "Introduces compound (>8ve) vocal jumps, vocal tritone leaps, and pitches pressing above soprano ceiling.",
    ),
    AltoLowTessitura(
        id = "range_alto_low",
        shortLabel = "Low Register",
        label = "Low Warm Contrabass / Alto Line",
        melodyMidi = listOf(55, 57, 59, 60, 57, 55, 53, 52, 55),
        summary = "Settles cleanly around F3–C4—effortless for Alto/Baritone but too low for Soprano projection.",
    ),
}

data class RangeLeapAlert(
    val stepIndex: Int,
    val fromLabel: String,
    val toLabel: String,
    val semitones: Int,
    val kindLabel: String,
)

data class ScoreRangeAuditReport(
    val sourceTitle: String,
    val formatLabel: String,
    val target: VoiceRangeTarget,
    val noteCount: Int,
    val lowestLabel: String,
    val highestLabel: String,
    val semitoneSpan: Int,
    val comfortTessituraPct: Int,
    val outOfOuterCount: Int,
    val leapAlerts: List<RangeLeapAlert>,
    val singabilityBadge: String,
    val auditionExtremesChords: List<List<Int>>,
    val textReport: String,
)

sealed interface ScoreRangeAuditResult {
    data class Success(val report: ScoreRangeAuditReport) : ScoreRangeAuditResult
    data class Failure(val reason: String) : ScoreRangeAuditResult
}

/**
 * Offline Score Range, Tessitura & Singability Auditor (`<= 64 KB`, XXE-safe `SafeScoreImporter`, zero PII).
 */
object ScoreRangeTessituraAuditor {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_NOTES = 256

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return "${sharpNames[safe % 12]}$oct"
    }

    fun auditPreset(preset: RangeDemoPreset, target: VoiceRangeTarget): ScoreRangeAuditResult =
        analyzeNotes(
            sourceTitle = preset.label,
            formatLabel = "Built-In Tessitura Sample",
            rawNotes = preset.melodyMidi,
            target = target,
        )

    fun auditBytes(bytes: ByteArray, target: VoiceRangeTarget): ScoreRangeAuditResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreRangeAuditResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB cap.")
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreRangeAuditResult.Failure(imported.reason)
            is ScoreImportResult.Success -> {
                val topVoice = imported.score.chordsMidi.mapNotNull { it.maxOrNull()?.coerceIn(21, 108) }
                analyzeNotes(
                    sourceTitle = imported.score.title,
                    formatLabel = imported.score.formatLabel,
                    rawNotes = topVoice,
                    target = target,
                )
            }
        }
    }

    fun auditText(rawText: String, target: VoiceRangeTarget): ScoreRangeAuditResult =
        auditBytes(rawText.toByteArray(Charsets.UTF_8), target)

    private fun analyzeNotes(
        sourceTitle: String,
        formatLabel: String,
        rawNotes: List<Int>,
        target: VoiceRangeTarget,
    ): ScoreRangeAuditResult {
        val notes = rawNotes.take(MAX_NOTES).map { it.coerceIn(21, 108) }
        if (notes.size < 3) {
            return ScoreRangeAuditResult.Failure("At least 3 melodic notes are required for tessitura auditing.")
        }

        val lowMidi = notes.min()
        val highMidi = notes.max()
        val span = highMidi - lowMidi
        val inComfort = notes.count { it in target.comfortLowMidi..target.comfortHighMidi }
        val comfortPct = (inComfort * 100) / notes.size
        val outOfOuter = notes.count { it !in target.outerLowMidi..target.outerHighMidi }

        val leaps = mutableListOf<RangeLeapAlert>()
        for (i in 1 until notes.size) {
            val delta = notes[i] - notes[i - 1]
            val absDelta = abs(delta)
            val kind = when {
                absDelta > 12 -> "Compound Leap (>8ve)"
                absDelta == 6 -> "Tritone Vocal Trap"
                absDelta in 10..11 -> "Seventh Leap"
                else -> null
            }
            if (kind != null) {
                leaps.add(
                    RangeLeapAlert(
                        stepIndex = i + 1,
                        fromLabel = noteLabel(notes[i - 1]),
                        toLabel = noteLabel(notes[i]),
                        semitones = absDelta,
                        kindLabel = kind,
                    ),
                )
            }
        }

        val badge = when {
            outOfOuter > 0 || leaps.size >= 2 -> "Range / Leap Alert"
            comfortPct >= 70 && leaps.isEmpty() -> "Idiomatic (${comfortPct}%)"
            else -> "Moderately Demanding"
        }

        val medianMidi = notes.sorted()[notes.size / 2]
        val extremeSeq = listOf(lowMidi, medianMidi, highMidi, lowMidi).map { listOf(it) }

        val reportTxt = buildString {
            appendLine("Score Range & Tessitura Report (Offline Zero-PII)")
            appendLine("Score: $sourceTitle ($formatLabel)")
            appendLine("Target Voice/Instrument: ${target.label}")
            appendLine("Comfort Window: ${noteLabel(target.comfortLowMidi)}–${noteLabel(target.comfortHighMidi)}")
            appendLine("Outer Limits: ${noteLabel(target.outerLowMidi)}–${noteLabel(target.outerHighMidi)}")
            appendLine("Observed Range: ${noteLabel(lowMidi)}–${noteLabel(highMidi)} ($span semitones)")
            appendLine("Tessitura Fit: $comfortPct% inside comfort | Out-of-range notes: $outOfOuter")
            appendLine("Leap Warnings (${leaps.size}):")
            if (leaps.isEmpty()) {
                appendLine("  - Clean conjunct / singable melodic steps.")
            } else {
                leaps.forEach { lp ->
                    appendLine("  - Note #${lp.stepIndex}: ${lp.fromLabel}→${lp.toLabel} (${lp.semitones}st) [${lp.kindLabel}]")
                }
            }
        }

        return ScoreRangeAuditResult.Success(
            ScoreRangeAuditReport(
                sourceTitle = sourceTitle,
                formatLabel = formatLabel,
                target = target,
                noteCount = notes.size,
                lowestLabel = noteLabel(lowMidi),
                highestLabel = noteLabel(highMidi),
                semitoneSpan = span,
                comfortTessituraPct = comfortPct,
                outOfOuterCount = outOfOuter,
                leapAlerts = leaps,
                singabilityBadge = badge,
                auditionExtremesChords = extremeSeq,
                textReport = reportTxt,
            ),
        )
    }
}
