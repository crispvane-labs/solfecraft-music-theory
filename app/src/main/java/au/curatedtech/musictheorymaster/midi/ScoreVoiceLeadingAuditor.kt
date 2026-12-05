package au.curatedtech.musictheorymaster.midi

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class VoiceLeadingAuditPreset(
    val id: String,
    val chipLabel: String,
) {
    CleanChorale("clean_chorale", "Audit: Clean Chorale"),
    ParallelFifths("parallel_fifths", "Audit: Parallel 5ths"),
    SpacingAndCrossing("spacing_crossing", "Audit: Crossing & Space"),
    UnresolvedLeadingTone("unresolved_lt", "Audit: Unresolved LT"),
}

enum class AuditIssueSeverity(val label: String) {
    Error("Violation"),
    Warning("Warning"),
}

data class ScoreVoiceLeadingIssue(
    val barFrom: Int,
    val barTo: Int,
    val ruleName: String,
    val detail: String,
    val severity: AuditIssueSeverity,
)

data class ScoreVoiceLeadingReport(
    val formatLabel: String,
    val title: String,
    val barCount: Int,
    val detectedKeyLabel: String,
    val totalTaxicabSemitones: Int,
    val avgMotionPerTransition: Double,
    val cleanScorePercent: Int,
    val issues: List<ScoreVoiceLeadingIssue>,
    val chordsMidi: List<List<Int>>,
    val integritySummary: String,
)

sealed interface ScoreVoiceLeadingAuditResult {
    data class Success(val report: ScoreVoiceLeadingReport) : ScoreVoiceLeadingAuditResult
    data class Failure(val reason: String) : ScoreVoiceLeadingAuditResult
}

/**
 * Offline voice-leading, parallel 5ths/8ves, spacing, voice-crossing, and unresolved
 * leading-tone auditor powered exclusively by bounded [SafeScoreImporter] decoding.
 */
object ScoreVoiceLeadingAuditor {

    const val MAX_AUDIT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_REPORTED_ISSUES = 24
    private const val MAX_TITLE_CHARS = 64

    fun presetBytes(preset: VoiceLeadingAuditPreset): ByteArray = when (preset) {
        VoiceLeadingAuditPreset.CleanChorale -> StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(
                listOf(48, 60, 64, 67),
                listOf(53, 60, 65, 69),
                listOf(55, 59, 62, 65),
                listOf(48, 60, 64, 67),
            ),
            bpm = 84,
            beatsPerChord = 2,
            velocity = 84,
            trackName = "Clean C Major Chorale",
        )
        VoiceLeadingAuditPreset.ParallelFifths -> buildMusicXmlFromChords(
            title = "Parallel Fifths & Octaves Demo",
            bpm = 88,
            chords = listOf(
                listOf(48, 55, 60, 64),
                listOf(50, 57, 62, 65),
                listOf(52, 59, 64, 67),
                listOf(48, 55, 60, 64),
            ),
        ).toByteArray(Charsets.UTF_8)
        VoiceLeadingAuditPreset.SpacingAndCrossing -> StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(
                listOf(48, 55, 60, 76),
                listOf(53, 57, 58, 59),
                listOf(55, 59, 62, 65),
                listOf(48, 60, 64, 67),
            ),
            bpm = 84,
            beatsPerChord = 2,
            velocity = 84,
            trackName = "Upper Spacing & Crossing Study",
        )
        VoiceLeadingAuditPreset.UnresolvedLeadingTone -> buildMusicXmlFromChords(
            title = "Unresolved Outer Leading Tone",
            bpm = 86,
            chords = listOf(
                listOf(48, 60, 64, 67),
                listOf(53, 60, 65, 69),
                listOf(55, 62, 65, 71),
                listOf(48, 60, 64, 67),
            ),
        ).toByteArray(Charsets.UTF_8)
    }

    fun auditPreset(preset: VoiceLeadingAuditPreset): ScoreVoiceLeadingAuditResult =
        auditBytes(presetBytes(preset))

    fun auditText(rawText: String): ScoreVoiceLeadingAuditResult {
        if (rawText.isBlank()) {
            return ScoreVoiceLeadingAuditResult.Failure("Score input is empty.")
        }
        return auditBytes(rawText.toByteArray(Charsets.UTF_8))
    }

    fun auditBytes(bytes: ByteArray): ScoreVoiceLeadingAuditResult {
        if (bytes.isEmpty()) {
            return ScoreVoiceLeadingAuditResult.Failure("Score payload is empty (0 bytes).")
        }
        if (bytes.size > MAX_AUDIT_BYTES) {
            return ScoreVoiceLeadingAuditResult.Failure(
                "Score exceeds ${MAX_AUDIT_BYTES / 1024} KB safety limit (${bytes.size} bytes).",
            )
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreVoiceLeadingAuditResult.Failure(imported.reason)
            is ScoreImportResult.Success -> auditImportedScore(imported.score, bytes.size)
        }
    }

    fun auditImportedScore(
        score: ImportedScore,
        sourceByteSize: Int = 0,
    ): ScoreVoiceLeadingAuditResult {
        val structural = when (val s = ScoreStructuralAnalyzer.analyzeImportedScore(score, sourceByteSize)) {
            is ScoreAnalysisResult.Failure -> return ScoreVoiceLeadingAuditResult.Failure(s.reason)
            is ScoreAnalysisResult.Success -> s.report
        }

        val bars = structural.chordsMidi
        val primaryKey = structural.topKeys.firstOrNull()
        val leadingTonePc = if (primaryKey != null) (primaryKey.rootPitchClass + 11) % 12 else -1
        val tonicPc = primaryKey?.rootPitchClass ?: -1

        val issues = mutableListOf<ScoreVoiceLeadingIssue>()
        var totalTaxicab = 0
        var transitions = 0

        // Check static upper-voice spacing per bar (adjacent voices above bass > 12 semitones)
        bars.forEachIndexed { idx, chord ->
            if (chord.size >= 3 && issues.size < MAX_REPORTED_ISSUES) {
                for (v in 1 until chord.size - 1) {
                    val gap = chord[v + 1] - chord[v]
                    if (gap > 12) {
                        issues.add(
                            ScoreVoiceLeadingIssue(
                                barFrom = idx + 1,
                                barTo = idx + 1,
                                ruleName = "Upper-Voice Spacing (>12 st)",
                                detail = "Bar ${idx + 1}: Adjacent upper voices separated by $gap semitones.",
                                severity = AuditIssueSeverity.Warning,
                            ),
                        )
                    }
                }
            }
        }

        // Check pairwise bar-to-bar voice-leading motion
        for (i in 0 until bars.size - 1) {
            val prev = bars[i]
            val curr = bars[i + 1]
            val commonVoices = minOf(prev.size, curr.size)
            if (commonVoices >= 2) {
                transitions += 1
                for (v in 0 until commonVoices) {
                    totalTaxicab += abs(curr[v] - prev[v])
                }

                // Parallel 5ths & Parallel 8ves across voice pairs
                for (v1 in 0 until commonVoices - 1) {
                    for (v2 in v1 + 1 until commonVoices) {
                        val d1 = curr[v1] - prev[v1]
                        val d2 = curr[v2] - prev[v2]
                        if (d1 != 0 && d2 != 0 && ((d1 > 0 && d2 > 0) || (d1 < 0 && d2 < 0))) {
                            val prevIntMod = ((prev[v2] - prev[v1]) % 12 + 12) % 12
                            val currIntMod = ((curr[v2] - curr[v1]) % 12 + 12) % 12
                            if (prevIntMod == 7 && currIntMod == 7 && issues.size < MAX_REPORTED_ISSUES) {
                                issues.add(
                                    ScoreVoiceLeadingIssue(
                                        barFrom = i + 1,
                                        barTo = i + 2,
                                        ruleName = "Parallel 5th",
                                        detail = "Bars ${i + 1}→${i + 2}: Voices ${v1 + 1} & ${v2 + 1} move identically in P5.",
                                        severity = AuditIssueSeverity.Error,
                                    ),
                                )
                            } else if (prevIntMod == 0 && currIntMod == 0 && issues.size < MAX_REPORTED_ISSUES) {
                                issues.add(
                                    ScoreVoiceLeadingIssue(
                                        barFrom = i + 1,
                                        barTo = i + 2,
                                        ruleName = "Parallel Octave",
                                        detail = "Bars ${i + 1}→${i + 2}: Voices ${v1 + 1} & ${v2 + 1} lock in parallel P8/unison.",
                                        severity = AuditIssueSeverity.Error,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Voice overlap / crossing between adjacent upper voices
                if (prev.size >= 2 && curr.size >= 2 && issues.size < MAX_REPORTED_ISSUES) {
                    val prevBelowTop = prev[prev.size - 2]
                    val currTop = curr.last()
                    if (currTop < prevBelowTop) {
                        issues.add(
                            ScoreVoiceLeadingIssue(
                                barFrom = i + 1,
                                barTo = i + 2,
                                ruleName = "Voice Crossing / Overlap",
                                detail = "Bars ${i + 1}→${i + 2}: Top voice drops below prior inner voice.",
                                severity = AuditIssueSeverity.Warning,
                            ),
                        )
                    }
                }

                // Unresolved leading tone in outer soprano voice into tonic chord
                if (leadingTonePc >= 0 && curr.any { ((it % 12) + 12) % 12 == tonicPc } && issues.size < MAX_REPORTED_ISSUES) {
                    val prevTop = prev.last()
                    val currTop = curr.last()
                    val prevTopPc = ((prevTop % 12) + 12) % 12
                    if (prevTopPc == leadingTonePc && currTop != prevTop + 1) {
                        issues.add(
                            ScoreVoiceLeadingIssue(
                                barFrom = i + 1,
                                barTo = i + 2,
                                ruleName = "Unresolved Leading Tone",
                                detail = "Bars ${i + 1}→${i + 2}: Outer soprano ^7 fails to step up by semitone to ^1.",
                                severity = AuditIssueSeverity.Warning,
                            ),
                        )
                    }
                }
            }
        }

        val errCount = issues.count { it.severity == AuditIssueSeverity.Error }
        val warnCount = issues.count { it.severity == AuditIssueSeverity.Warning }
        val cleanScore = (100 - errCount * 22 - warnCount * 12).coerceIn(0, 100)
        val avgMotion = if (transitions > 0) {
            ((totalTaxicab.toDouble() / transitions) * 10.0).roundToInt() / 10.0
        } else {
            0.0
        }
        val cleanTitle = sanitizeTitle(score.title, "Audited Score")
        val sizeDesc = if (sourceByteSize > 0) "$sourceByteSize B" else "in-memory"

        return ScoreVoiceLeadingAuditResult.Success(
            ScoreVoiceLeadingReport(
                formatLabel = structural.formatLabel,
                title = cleanTitle,
                barCount = bars.size,
                detectedKeyLabel = primaryKey?.keyLabel ?: "Chromatic",
                totalTaxicabSemitones = totalTaxicab,
                avgMotionPerTransition = avgMotion,
                cleanScorePercent = cleanScore,
                issues = issues.take(MAX_REPORTED_ISSUES),
                chordsMidi = bars,
                integritySummary = "Voice-leading audit OK ($sizeDesc · $transitions transitions · XXE/VLQ bounded)",
            ),
        )
    }

    fun formatAvgMotion(avg: Double): String {
        val safe = if (avg.isFinite()) avg.coerceIn(0.0, 999.0) else 0.0
        return String.format(Locale.US, "%.1f", safe)
    }

    fun formatPlaintextAudit(report: ScoreVoiceLeadingReport): String = buildString {
        appendLine("Solfecraft: Music Theory — Offline Voice-Leading Audit")
        appendLine("Score: ${report.title} (${report.formatLabel}, ${report.barCount} bars, Key: ${report.detectedKeyLabel})")
        appendLine("Score: ${report.cleanScorePercent}% Clean · Total Motion: ${report.totalTaxicabSemitones} st (avg ${formatAvgMotion(report.avgMotionPerTransition)} st/transition)")
        if (report.issues.isEmpty()) {
            appendLine("Findings: Zero parallel 5ths/8ves, crossings, or spacing errors detected.")
        } else {
            report.issues.forEach { issue ->
                appendLine("- [${issue.severity.label}] ${issue.ruleName}: ${issue.detail}")
            }
        }
        appendLine("Audit: ${report.integritySummary}")
    }.trim()

    private fun sanitizeTitle(raw: String, fallback: String): String {
        val clean = buildString {
            raw.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (!isBidi && code >= 0x20) append(ch)
            }
        }.replace(Regex("\\s+"), " ").trim().take(MAX_TITLE_CHARS)
        return clean.ifEmpty { fallback }
    }

    private fun buildMusicXmlFromChords(
        title: String,
        bpm: Int,
        chords: List<List<Int>>,
    ): String {
        val steps = arrayOf("C", "C", "D", "D", "E", "F", "F", "G", "G", "A", "A", "B")
        val alters = intArrayOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
        return buildString {
            append("""<?xml version="1.0" encoding="UTF-8"?>""")
            append("\n<score-partwise version=\"4.0\">")
            append("\n  <work><work-title>").append(title).append("</work-title></work>")
            append("\n  <part-list><score-part id=\"P1\"><part-name>SATB</part-name></score-part></part-list>")
            append("\n  <part id=\"P1\">")
            chords.forEachIndexed { idx, chord ->
                append("\n    <measure number=\"").append(idx + 1).append("\">")
                if (idx == 0) append("\n      <sound tempo=\"").append(bpm).append("\"/>")
                chord.sorted().forEachIndexed { noteIdx, midi ->
                    val pc = ((midi % 12) + 12) % 12
                    val octave = (midi / 12) - 1
                    append("\n      <note>")
                    if (noteIdx > 0) append("<chord/>")
                    append("<pitch><step>").append(steps[pc]).append("</step>")
                    if (alters[pc] != 0) append("<alter>").append(alters[pc]).append("</alter>")
                    append("<octave>").append(octave).append("</octave></pitch>")
                    append("<duration>4</duration></note>")
                }
                append("\n    </measure>")
            }
            append("\n  </part>\n</score-partwise>")
        }
    }
}
