package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import java.util.Locale

enum class RoutineTargetScreen {
    SightReading,
    KeySignatures,
    Rhythm,
    EarLab,
    WeakSpots,
    TermsLab,
    Transposer,
}

data class PracticeBlock(
    val id: String,
    val title: String,
    val focusTip: String,
    val durationSeconds: Int,
    val target: RoutineTargetScreen,
)

data class PracticeRoutine(
    val id: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val blocks: List<PracticeBlock>,
) {
    val totalSeconds: Int
        get() = blocks.sumOf { it.durationSeconds.coerceAtLeast(1) }

    val totalMinutesLabel: String
        get() = "${(totalSeconds / 60).coerceAtLeast(1)} min"
}

object PracticeRoutineCatalog {

    val QuickWarmup5Min = PracticeRoutine(
        id = "routine_5m",
        title = "5-Min Daily Warmup",
        badge = "5 min",
        subtitle = "Fast streak builder across sight-reading and ear recognition.",
        blocks = listOf(
            PracticeBlock(
                id = "warmup_sight",
                title = "Speed Note Reading",
                focusTip = "Scan intervals from Middle C and anchor notes first.",
                durationSeconds = 120,
                target = RoutineTargetScreen.SightReading,
            ),
            PracticeBlock(
                id = "warmup_ear",
                title = "Triad & Interval Ear",
                focusTip = "Sing the major 3rd vs minor 3rd aloud before tapping.",
                durationSeconds = 180,
                target = RoutineTargetScreen.EarLab,
            ),
        ),
    )

    val BalancedSession10Min = PracticeRoutine(
        id = "routine_10m",
        title = "10-Min Balanced Core",
        badge = "10 min",
        subtitle = "Key signatures, subdivision groove, and chord listening.",
        blocks = listOf(
            PracticeBlock(
                id = "bal_keysig",
                title = "Key Signature Fluency",
                focusTip = "Spot the last sharp (+1 half step) or second-to-last flat.",
                durationSeconds = 180,
                target = RoutineTargetScreen.KeySignatures,
            ),
            PracticeBlock(
                id = "bal_rhythm",
                title = "Rhythm & Subdivision Tap",
                focusTip = "Subdivide eighth-note pulses quietly through rests.",
                durationSeconds = 180,
                target = RoutineTargetScreen.Rhythm,
            ),
            PracticeBlock(
                id = "bal_ear",
                title = "Harmony & Scale Degrees",
                focusTip = "Hear tendency tones (7 → 1 and 4 → 3) in cadence context.",
                durationSeconds = 240,
                target = RoutineTargetScreen.EarLab,
            ),
        ),
    )

    val GradeExamPrep15Min = PracticeRoutine(
        id = "routine_15m",
        title = "15-Min Grade Exam Prep",
        badge = "15 min",
        subtitle = "Full theory workout covering terms, weak spots, transposition & reading.",
        blocks = listOf(
            PracticeBlock(
                id = "exam_terms",
                title = "Terms, Dynamics & Ornaments",
                focusTip = "Audit tempo shifts and turn/trill execution demos.",
                durationSeconds = 180,
                target = RoutineTargetScreen.TermsLab,
            ),
            PracticeBlock(
                id = "exam_weakspots",
                title = "Due Weak-Spot Review",
                focusTip = "Clear due spaced-repetition items before taking mocks.",
                durationSeconds = 240,
                target = RoutineTargetScreen.WeakSpots,
            ),
            PracticeBlock(
                id = "exam_transpose",
                title = "Instrument Transposition",
                focusTip = "Check Concert ↔ Written direction and key signature offset.",
                durationSeconds = 240,
                target = RoutineTargetScreen.Transposer,
            ),
            PracticeBlock(
                id = "exam_sight",
                title = "Multi-Clef Sight Sprint",
                focusTip = "Switch clefs or toggle Alto/Tenor C-clef fluency.",
                durationSeconds = 240,
                target = RoutineTargetScreen.SightReading,
            ),
        ),
    )

    val allRoutines: List<PracticeRoutine> = listOf(
        QuickWarmup5Min,
        BalancedSession10Min,
        GradeExamPrep15Min,
    )

    fun byId(id: String?): PracticeRoutine =
        allRoutines.firstOrNull { it.id == id } ?: QuickWarmup5Min

    fun formatTimerMmSs(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

object ProgressReportExporter {

    private val formulaTriggerPrefixes = setOf('=', '+', '-', '@', '\t')

    /**
     * Neutralizes spreadsheet formula injection, control bytes, newlines, and BiDi override characters,
     * wrapping quoted/comma/escaped cells safely per RFC 4180.
     */
    fun sanitizeCsvCell(raw: String): String {
        val cleaned = buildString(raw.length) {
            raw.forEach { ch ->
                val isBidi = ch in '\u202A'..'\u202E' ||
                    ch in '\u2066'..'\u2069' ||
                    ch == '\u200E' ||
                    ch == '\u200F'
                when {
                    ch == '\u0000' || isBidi -> Unit
                    ch == '\r' || ch == '\n' -> if (isEmpty() || last() != ' ') append(' ')
                    Character.isISOControl(ch) && ch != '\t' -> Unit
                    else -> append(ch)
                }
            }
        }
        val trimmedStart = cleaned.trimStart()
        val hasDangerousLeading = cleaned.firstOrNull() == '\t' ||
            trimmedStart.firstOrNull() in formulaTriggerPrefixes
        val tabNormalized = cleaned.replace('\t', ' ')
        val neutralized = if (hasDangerousLeading) {
            "'$tabNormalized"
        } else {
            tabNormalized
        }
        val needsQuotes = neutralized.startsWith("'") ||
            neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized != neutralized.trim()
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    private fun cleanSummaryText(raw: String): String =
        LearnerProfileSanitizer.sanitizeSearchQuery(raw)
            .ifBlank { "Student" }

    fun exportMarkdownSummary(
        progress: UserProgress,
        generatedDateIso: String,
    ): String {
        val totalUnits = MusicTheoryCatalog.curriculumLessons.size.coerceAtLeast(1)
        val masteredUnits = progress.completedLessonIds.count { id ->
            MusicTheoryCatalog.curriculumLessons.any { it.id == id }
        }
        val learnerName = cleanSummaryText(progress.learnerDisplayName)
        val safeDate = generatedDateIso.ifBlank { "Unspecified" }
            .replace("\r", "")
            .replace("\n", "")
        val dueSpots = progress.dueWeakSpots.take(5)

        return buildString {
            appendLine("# Solfecraft: Music Theory — Progress Report")
            appendLine()
            appendLine("- **Learner:** $learnerName")
            appendLine("- **Generated:** $safeDate")
            appendLine("- **Total XP:** ${progress.xpTotal} (Today: ${progress.dailyXpEarned}/${progress.dailyTargetXp} XP)")
            appendLine("- **Daily Streak:** ${progress.streakDays} day(s)")
            appendLine("- **Curriculum Units Completed:** $masteredUnits/$totalUnits")
            appendLine("- **Ear Training Accuracy:** ${progress.earAccuracyPercent}% (${progress.earCorrect}/${progress.earTotal})")
            appendLine("- **Speed Reader Best:** ${progress.bestSpeedScore}/10 (${progress.bestSpeedAccuracy}%)")
            appendLine("- **Rhythm Best:** ${progress.bestRhythmAccuracy}% accuracy, ${progress.bestRhythmCombo}x combo (${progress.rhythmDrillsCompleted} drills)")
            appendLine("- **Preferences:** ${progress.staffClefMode.label} Clef • ${progress.themeMode.label} Theme • A4=${progress.concertA4Hz} Hz")
            appendLine()
            appendLine("## Mock Exam Best Scores (Grades 1–8)")
            for (grade in 1..8) {
                val best = progress.bestExamScores[grade]
                val status = if (best != null) "$best%" else "Not attempted"
                appendLine("- Grade $grade: $status")
            }
            appendLine()
            appendLine("## Top Due Weak Spots (${progress.dueWeakSpots.size} due / ${progress.weakSpotRecords.size} tracked)")
            if (dueSpots.isEmpty()) {
                appendLine("- None due right now.")
            } else {
                dueSpots.forEach { spot ->
                    appendLine("- [${spot.category.label}] ${spot.label} — ${spot.misses} miss(es) in ${spot.attempts} attempt(s)")
                }
            }
        }.trimEnd()
    }

    fun exportCsvReport(
        progress: UserProgress,
        generatedDateIso: String,
    ): String {
        val totalUnits = MusicTheoryCatalog.curriculumLessons.size.coerceAtLeast(1)
        val masteredUnits = progress.completedLessonIds.count { id ->
            MusicTheoryCatalog.curriculumLessons.any { it.id == id }
        }
        val rows = mutableListOf<List<String>>()
        rows += listOf("Section", "Metric", "Value", "Notes")
        rows += listOf("Overview", "Learner", progress.learnerDisplayName, "Generated $generatedDateIso")
        rows += listOf("Overview", "Total XP", progress.xpTotal.toString(), "Daily ${progress.dailyXpEarned}/${progress.dailyTargetXp}")
        rows += listOf("Overview", "Streak Days", progress.streakDays.toString(), "Consecutive practice days")
        rows += listOf("Overview", "Units Mastered", "$masteredUnits/$totalUnits", "${((masteredUnits * 100f) / totalUnits).toInt()}%")
        rows += listOf("Overview", "Ear Accuracy", "${progress.earAccuracyPercent}%", "${progress.earCorrect}/${progress.earTotal}")
        rows += listOf("Overview", "Speed Reader Best", "${progress.bestSpeedScore}/10", "${progress.bestSpeedAccuracy}% accuracy")
        rows += listOf("Overview", "Rhythm Best Accuracy", "${progress.bestRhythmAccuracy}%", "Best combo ${progress.bestRhythmCombo}x")
        rows += listOf("Overview", "Theme & Pitch", progress.themeMode.label, "A4=${progress.concertA4Hz} Hz")

        MusicTheoryCatalog.curriculumLessons.forEachIndexed { idx, lesson ->
            val status = when {
                lesson.id in progress.completedLessonIds -> "Completed"
                lesson.id == progress.activeLessonId -> "Active"
                else -> "Pending"
            }
            rows += listOf("Curriculum", "Unit ${idx + 1}", lesson.title, status)
        }

        for (grade in 1..8) {
            val score = progress.bestExamScores[grade]?.let { "$it%" } ?: "Not attempted"
            rows += listOf("Mock Exam", "Grade $grade", score, "")
        }

        progress.weakSpotRecords.forEach { spot ->
            rows += listOf(
                "Weak Spot",
                spot.category.label,
                spot.label,
                "${spot.misses} misses / ${spot.attempts} attempts",
            )
        }

        return rows.joinToString("\n") { cols ->
            cols.joinToString(",") { cell -> sanitizeCsvCell(cell) }
        }
    }
}
