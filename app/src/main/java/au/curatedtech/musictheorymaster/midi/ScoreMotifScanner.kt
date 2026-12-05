package au.curatedtech.musictheorymaster.midi

import kotlin.math.roundToInt

enum class MotifDemoPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val notesMidi: List<Int>,
    val note: String,
) {
    InventionSequencePreset(
        id = "inv_seq",
        shortLabel = "Seq. Lift",
        label = "Real Sequential Subject (+2st)",
        notesMidi = listOf(60, 62, 64, 65, 62, 64, 66, 67, 64, 66, 68, 69, 67, 64, 60),
        note = "Three literal 4-note (+2, +2, +1) cells shifting +2/+2 semitones sequentially upward.",
    ),
    InvertedMirrorThemePreset(
        id = "inv_mirror",
        shortLabel = "Mirror Inv.",
        label = "Triadic Mirror Inversion Theme",
        notesMidi = listOf(60, 64, 67, 71, 72, 68, 65, 61, 60, 64, 67, 60),
        note = "Ascending major-7th arpeggio answered by exact symmetrical pitch-inversion echo.",
    ),
    OstinatoCellPreset(
        id = "ostinato",
        shortLabel = "Ostinato Cell",
        label = "Minimalist Ostinato & Shift",
        notesMidi = listOf(62, 65, 69, 67, 62, 65, 69, 67, 64, 67, 71, 69, 62, 65, 69, 67),
        note = "Tight 4-note cell repeated identically and transposed cleanly up a tone.",
    ),
}

data class MotifMatchFinding(
    val kind: String,
    val patternLabel: String,
    val occurrenceCount: Int,
    val detail: String,
    val sampleMidis: List<Int>,
)

data class ScoreMotifReport(
    val sourceTitle: String,
    val formatLabel: String,
    val noteCount: Int,
    val parsonsCode: String,
    val contourSummary: String,
    val melodicVarietyPct: Int,
    val findings: List<MotifMatchFinding>,
    val auditionSequence: List<List<Int>>,
)

sealed interface ScoreMotifResult {
    data class Success(val report: ScoreMotifReport) : ScoreMotifResult
    data class Failure(val reason: String) : ScoreMotifResult
}

/**
 * Offline melodic contour & motif recurrence scanner (`<= 64 KB`, zero PII).
 * Reuses `SafeScoreImporter.importAuto` (enforcing bounded SMF VLQ parsing and XXE DOCTYPE/ENTITY refusal).
 */
object ScoreMotifScanner {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    private const val MAX_PARSONS_DISPLAY = 32
    private val NOTE_NAMES = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteName(midi: Int): String {
        val clamped = midi.coerceIn(21, 108)
        return "${NOTE_NAMES[((clamped % 12) + 12) % 12]}${(clamped / 12) - 1}"
    }

    fun scanPreset(preset: MotifDemoPreset): ScoreMotifResult =
        analyzeMelody(
            sourceTitle = preset.label,
            formatLabel = "Built-In Theme",
            melodyMidi = preset.notesMidi,
        )

    fun scanBytes(bytes: ByteArray): ScoreMotifResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreMotifResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB cap.")
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreMotifResult.Failure(imported.reason)
            is ScoreImportResult.Success -> {
                val topVoice = imported.score.chordsMidi.mapNotNull { ch -> ch.maxOrNull()?.coerceIn(21, 108) }
                analyzeMelody(
                    sourceTitle = imported.score.title,
                    formatLabel = imported.score.formatLabel,
                    melodyMidi = topVoice,
                )
            }
        }
    }

    fun scanText(rawText: String): ScoreMotifResult = scanBytes(rawText.toByteArray(Charsets.UTF_8))

    fun computeParsonsCode(melodyMidi: List<Int>): String {
        if (melodyMidi.isEmpty()) return ""
        val sb = StringBuilder("*")
        for (i in 1 until melodyMidi.size) {
            val delta = melodyMidi[i] - melodyMidi[i - 1]
            sb.append(
                when {
                    delta > 0 -> 'U'
                    delta < 0 -> 'D'
                    else -> 'R'
                },
            )
        }
        val raw = sb.toString()
        return if (raw.length > MAX_PARSONS_DISPLAY) raw.take(MAX_PARSONS_DISPLAY - 1) + "…" else raw
    }

    private fun analyzeMelody(
        sourceTitle: String,
        formatLabel: String,
        melodyMidi: List<Int>,
    ): ScoreMotifResult {
        val notes = melodyMidi.take(SafeScoreImporter.MAX_MEASURES * 4).map { it.coerceIn(21, 108) }
        if (notes.size < 4) {
            return ScoreMotifResult.Failure("At least 4 melodic events are needed for Parsons contour & motif scanning.")
        }

        val parsons = computeParsonsCode(notes)
        val intervals = notes.zipWithNext { a, b -> b - a }
        val ups = intervals.count { it > 0 }
        val downs = intervals.count { it < 0 }
        val repeats = intervals.count { it == 0 }
        val contourSummary = "$ups↑ Up · $downs↓ Down · $repeats→ Repeat"

        val windows2 = intervals.windowed(size = 2, step = 1)
        val varietyPct = if (windows2.isEmpty()) {
            100
        } else {
            ((windows2.toSet().size.toDouble() / windows2.size.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        }

        val findings = mutableListOf<MotifMatchFinding>()
        if (intervals.size >= 3) {
            val windows3 = intervals.windowed(size = 3, step = 1)
            val grouped = linkedMapOf<List<Int>, MutableList<Int>>()
            windows3.forEachIndexed { idx, w ->
                grouped.getOrPut(w) { mutableListOf() }.add(idx)
            }

            grouped.entries
                .filter { it.value.size >= 2 }
                .sortedByDescending { it.value.size }
                .take(2)
                .forEach { (cell, idxs) ->
                    val startIdx = idxs.first()
                    val snippet = notes.subList(startIdx, (startIdx + 4).coerceAtMost(notes.size))
                    val isTransposed = idxs.any { pos -> notes[pos] != notes[startIdx] }
                    findings += MotifMatchFinding(
                        kind = if (isTransposed) "Transposed Sequence" else "Exact Motif Repeat",
                        patternLabel = cell.joinToString(", ") { if (it > 0) "+$it" else "$it" } + " st",
                        occurrenceCount = idxs.size,
                        detail = "Appears ${idxs.size}× starting at notes ${idxs.joinToString(", ") { "#${it + 1}" }} (${snippet.joinToString("–") { noteName(it) }}).",
                        sampleMidis = snippet,
                    )
                }

            val mirrorSeen = mutableSetOf<List<Int>>()
            for (i in windows3.indices) {
                val cell = windows3[i]
                if (cell.any { it != 0 }) {
                    val inv = cell.map { -it }
                    val invMatches = grouped[inv]
                    if (invMatches != null && !mirrorSeen.contains(cell) && !mirrorSeen.contains(inv)) {
                        mirrorSeen += cell
                        val snippet = notes.subList(i, (i + 4).coerceAtMost(notes.size))
                        findings += MotifMatchFinding(
                            kind = "Mirror Inversion Echo",
                            patternLabel = "${cell.joinToString(",")} ↔ ${inv.joinToString(",")}",
                            occurrenceCount = 1 + invMatches.size,
                            detail = "Pitch contour mirrors exact opposite directions at note #${invMatches.first() + 1}.",
                            sampleMidis = snippet,
                        )
                    }
                }
            }
        }

        if (findings.isEmpty()) {
            findings += MotifMatchFinding(
                kind = "Through-Composed Line",
                patternLabel = "Unique 4-note cells",
                occurrenceCount = 1,
                detail = "No verbatim 3-interval motif loops detected ($varietyPct% melodic cell variety across ${notes.size} notes).",
                sampleMidis = notes.take(4),
            )
        }

        val topAudition = findings.first().sampleMidis.map { listOf(it) }
        return ScoreMotifResult.Success(
            ScoreMotifReport(
                sourceTitle = sourceTitle.take(48),
                formatLabel = formatLabel,
                noteCount = notes.size,
                parsonsCode = parsons,
                contourSummary = contourSummary,
                melodicVarietyPct = varietyPct,
                findings = findings,
                auditionSequence = if (topAudition.isNotEmpty()) topAudition else notes.take(4).map { listOf(it) },
            ),
        )
    }

    fun exportSummaryText(report: ScoreMotifReport): String = buildString {
        appendLine("Solfecraft: Music Theory — Offline Score Motif & Parsons Report")
        appendLine("Title: ${report.sourceTitle} (${report.formatLabel})")
        appendLine("Notes Scanned: ${report.noteCount}")
        appendLine("Parsons Code: ${report.parsonsCode}")
        appendLine("Contour Breakdown: ${report.contourSummary}")
        appendLine("Cell Variety: ${report.melodicVarietyPct}%")
        appendLine()
        appendLine("Detected Motifs & Imitation Patterns:")
        report.findings.forEach { f ->
            appendLine("- [${f.kind}] ${f.patternLabel} (${f.occurrenceCount}x): ${f.detail}")
        }
    }
}
