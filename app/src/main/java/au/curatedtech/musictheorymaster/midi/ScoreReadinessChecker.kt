package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import kotlin.math.abs
import kotlin.math.roundToInt

enum class EnsembleRangeTarget(
    val id: String,
    val label: String,
    val minMidi: Int,
    val maxMidi: Int,
) {
    PianoSolo("piano", "Piano", 21, 108),
    SatbChoir("satb", "SATB Choir", 40, 79),
    StringQuartet("string_4tet", "String Quartet", 36, 93),
    WoodwindQuartet("wind_4tet", "Woodwind 4tet", 46, 88),
}

enum class ReadinessDemoPreset(
    val id: String,
    val label: String,
    val title: String,
    val bpm: Int,
    val chords: List<List<Int>>,
) {
    BachChoraleReadiness(
        id = "chorale",
        label = "Chorale Density",
        title = "SATB Bach Chorale Extract",
        bpm = 84,
        chords = listOf(
            listOf(48, 60, 64, 67),
            listOf(55, 59, 62, 67),
            listOf(57, 60, 64, 69),
            listOf(53, 57, 60, 65),
            listOf(55, 59, 62, 67),
            listOf(48, 60, 64, 72),
        ),
    ),
    StaticDroneReadiness(
        id = "drone",
        label = "Static Drone",
        title = "Sustained Pedal Ostinato",
        bpm = 96,
        chords = listOf(
            listOf(48, 60, 67),
            listOf(48, 60, 67),
            listOf(48, 60, 67),
            listOf(48, 60, 69),
        ),
    ),
    WidePianoEtudeReadiness(
        id = "wide_piano",
        label = "Wide Etude",
        title = "Grand Piano Arpeggio Spread",
        bpm = 120,
        chords = listOf(
            listOf(31, 43, 55, 67, 79, 91),
            listOf(33, 45, 57, 69, 81, 93),
            listOf(31, 47, 59, 71, 83, 95),
            listOf(36, 48, 60, 72, 84, 96),
        ),
    ),
}

data class EnsembleFitResult(
    val target: EnsembleRangeTarget,
    val fitsCleanly: Boolean,
    val outOfRangeCount: Int,
    val summaryNote: String,
)

data class ScoreReadinessReport(
    val sourceTitle: String,
    val formatLabel: String,
    val bpm: Int,
    val measureCount: Int,
    val harmonicChangeCount: Int,
    val harmonicRhythmPercent: Int,
    val avgPolyphony: Double,
    val stepwiseMotionPercent: Int,
    val lowestNoteName: String,
    val highestNoteName: String,
    val lowestMidi: Int,
    val highestMidi: Int,
    val ensembleFits: List<EnsembleFitResult>,
    val auditionChords: List<List<Int>>,
    val summaryLine: String,
)

sealed interface ScoreReadinessResult {
    data class Success(val report: ScoreReadinessReport) : ScoreReadinessResult
    data class Failure(val reason: String) : ScoreReadinessResult
}

/**
 * Offline harmonic-rhythm, polyphony density, melodic stepwise ratio, and ensemble range readiness profiler.
 * Decodes all external files strictly via [SafeScoreImporter] (<= 64 KB, <= 32 measures, XXE blocked).
 */
object ScoreReadinessChecker {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    private val PITCH_NAMES = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteName(midi: Int): String {
        val clamped = midi.coerceIn(21, 108)
        return "${PITCH_NAMES[((clamped % 12) + 12) % 12]}${(clamped / 12) - 1}"
    }

    fun inspectPreset(preset: ReadinessDemoPreset): ScoreReadinessResult = analyzeChords(
        title = preset.title,
        formatLabel = "Built-In Profile",
        bpm = preset.bpm,
        rawChords = preset.chords,
    )

    fun inspectBytes(bytes: ByteArray): ScoreReadinessResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreReadinessResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB limit.")
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreReadinessResult.Failure(imported.reason)
            is ScoreImportResult.Success -> analyzeChords(
                title = imported.score.title,
                formatLabel = imported.score.formatLabel,
                bpm = imported.score.bpm,
                rawChords = imported.score.chordsMidi,
            )
        }
    }

    fun inspectText(rawText: String): ScoreReadinessResult = inspectBytes(rawText.toByteArray(Charsets.UTF_8))

    private fun analyzeChords(
        title: String,
        formatLabel: String,
        bpm: Int,
        rawChords: List<List<Int>>,
    ): ScoreReadinessResult {
        val cleanChords = rawChords
            .take(SafeScoreImporter.MAX_MEASURES)
            .map { ch -> ch.map { it.coerceIn(21, 108) }.distinct().sorted().take(SafeScoreImporter.MAX_NOTES_PER_CHORD) }
            .filter { it.isNotEmpty() }
        if (cleanChords.isEmpty()) {
            return ScoreReadinessResult.Failure("No valid pitched events detected inside score.")
        }

        val pcSets = cleanChords.map { ch -> ch.map { ((it % 12) + 12) % 12 }.toSet() }
        var harmonicChanges = 1
        for (i in 1 until pcSets.size) {
            if (pcSets[i] != pcSets[i - 1]) harmonicChanges += 1
        }
        val harmonicRatePct = ((harmonicChanges.toDouble() / cleanChords.size.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        val avgPoly = ((cleanChords.sumOf { it.size }.toDouble() / cleanChords.size.toDouble()) * 10.0).roundToInt() / 10.0

        val sopranoLine = cleanChords.map { it.last() }
        val stepMoves = sopranoLine.zipWithNext { a, b -> abs(b - a) }
        val stepCount = stepMoves.count { it <= 2 }
        val stepPct = if (stepMoves.isEmpty()) 100 else ((stepCount.toDouble() / stepMoves.size.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)

        val allNotes = cleanChords.flatten()
        val low = allNotes.minOrNull() ?: 60
        val high = allNotes.maxOrNull() ?: 60

        val ensembleFits = EnsembleRangeTarget.entries.map { target ->
            val oob = allNotes.count { it !in target.minMidi..target.maxMidi }
            val fits = oob == 0
            val note = if (fits) {
                "Fits ${target.label}"
            } else {
                "$oob note(s) outside ${noteName(target.minMidi)}–${noteName(target.maxMidi)}"
            }
            EnsembleFitResult(target, fits, oob, note)
        }

        val cleanTitle = LearnerProfileSanitizer.sanitizeSearchQuery(title).ifBlank { "Score Profile" }
        val safeBpm = bpm.coerceIn(40, 240)
        val summary = "HR $harmonicRatePct% ($harmonicChanges/${cleanChords.size}) · Avg $avgPoly v · Stepwise $stepPct%"

        return ScoreReadinessResult.Success(
            ScoreReadinessReport(
                sourceTitle = cleanTitle,
                formatLabel = formatLabel,
                bpm = safeBpm,
                measureCount = cleanChords.size,
                harmonicChangeCount = harmonicChanges,
                harmonicRhythmPercent = harmonicRatePct,
                avgPolyphony = avgPoly,
                stepwiseMotionPercent = stepPct,
                lowestNoteName = noteName(low),
                highestNoteName = noteName(high),
                lowestMidi = low,
                highestMidi = high,
                ensembleFits = ensembleFits,
                auditionChords = cleanChords,
                summaryLine = summary,
            ),
        )
    }

    fun exportSummaryText(report: ScoreReadinessReport): String = buildString {
        appendLine("MUSIC THEORY MASTER — OFFLINE SCORE READINESS REPORT")
        appendLine("Title: ${LearnerProfileSanitizer.sanitizeSearchQuery(report.sourceTitle)}")
        appendLine("Format: ${report.formatLabel} | Tempo: ${report.bpm} BPM | Events: ${report.measureCount}")
        appendLine("Range: ${report.lowestNoteName}–${report.highestNoteName}")
        appendLine("Harmonic Rhythm: ${report.harmonicRhythmPercent}% (${report.harmonicChangeCount} changes)")
        appendLine("Avg Polyphony: ${report.avgPolyphony} voices | Top-Voice Stepwise: ${report.stepwiseMotionPercent}%")
        appendLine("Ensemble Match:")
        report.ensembleFits.forEach { fit ->
            appendLine("- ${fit.target.label}: ${if (fit.fitsCleanly) "PASS" else "CAUTION"} (${fit.summaryNote})")
        }
    }
}
