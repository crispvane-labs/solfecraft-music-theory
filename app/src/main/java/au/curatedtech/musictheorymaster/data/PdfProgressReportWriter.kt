package au.curatedtech.musictheorymaster.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import java.io.OutputStream
import java.security.MessageDigest

data class GradeCertificateData(
    val learnerName: String,
    val generatedDateLabel: String,
    val highestGradeLabel: String,
    val highestGradeScore: Int?,
    val totalXp: Int,
    val streakDays: Int,
    val completedLessonsCount: Int,
    val totalLessonsCount: Int,
    val earAccuracyPercent: Int,
    val speedBestScore: Int,
    val rhythmBestAccuracy: Int,
    val gradeRows: List<Pair<Int, Int?>>,
    val focusRecommendations: List<String>,
    val verificationFingerprint: String,
)

object PdfCertificateBuilder {

    const val MAX_FIELD_LEN = 64
    private const val PASS_MARK_PERCENT = 66

    fun sanitizeText(
        raw: String,
        maxLength: Int = MAX_FIELD_LEN,
        fallback: String = "Music Theory Student",
    ): String {
        val cleaned = buildString {
            raw.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                val isControl = code < 0x20 || code == 0x7F
                when {
                    isBidi -> Unit
                    ch == '\n' || ch == '\r' || ch == '\t' -> append(' ')
                    isControl -> Unit
                    else -> append(ch)
                }
            }
        }
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxLength.coerceAtLeast(1))
        return cleaned.ifEmpty { fallback }
    }

    fun gradeTierLabel(score: Int?): String = when {
        score == null -> "Not yet taken"
        score >= 87 -> "Distinction ($score%)"
        score >= 80 -> "Merit ($score%)"
        score >= PASS_MARK_PERCENT -> "Pass ($score%)"
        else -> "In Progress ($score%)"
    }

    fun build(
        progress: UserProgress,
        generatedDateIso: String,
    ): GradeCertificateData {
        val safeLearner = sanitizeText(
            raw = LearnerProfileSanitizer.sanitizeLearnerName(progress.learnerDisplayName),
            maxLength = MAX_FIELD_LEN,
            fallback = "Music Theory Student",
        )
        val safeDate = sanitizeText(generatedDateIso, maxLength = 24, fallback = "Unspecified")

        val gradeRows = (1..8).map { grade ->
            val cleanScore = progress.bestExamScores[grade]?.coerceIn(0, 100)
            grade to cleanScore
        }
        val highestPassed = gradeRows.lastOrNull { (_, score) -> score != null && score >= PASS_MARK_PERCENT }
        val highestBest = gradeRows.lastOrNull { (_, score) -> score != null }
        val chosen = highestPassed ?: highestBest

        val highestLabel = when {
            chosen == null -> "Foundations Track"
            chosen.second != null && chosen.second!! >= PASS_MARK_PERCENT ->
                "Grade ${chosen.first} Readiness (${gradeTierLabel(chosen.second)})"
            else -> "Grade ${chosen.first} In Progress (${chosen.second}%)"
        }

        val totalUnits = MusicTheoryCatalog.curriculumLessons.size.coerceAtLeast(1)
        val completedUnits = progress.completedLessonIds.count { id ->
            MusicTheoryCatalog.curriculumLessons.any { it.id == id }
        }

        val recommendations = progress.dueWeakSpots
            .take(3)
            .map { spot ->
                val cat = sanitizeText(spot.category.label, 24, "Topic")
                val lbl = sanitizeText(spot.label, 48, "Practice item")
                "$cat: $lbl (${spot.misses.coerceAtLeast(0)} misses)"
            }
            .ifEmpty {
                listOf("All tracked due weak spots cleared — continue timed Grades 6–8 mock exams.")
            }

        val canonicalForHash = buildString {
            append(safeLearner).append('|')
            append(safeDate).append('|')
            append(progress.xpTotal.coerceAtLeast(0)).append('|')
            append(progress.streakDays.coerceAtLeast(0)).append('|')
            append(completedUnits).append('/').append(totalUnits).append('|')
            gradeRows.forEach { (g, s) -> append(g).append(':').append(s ?: -1).append(';') }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonicalForHash.toByteArray(Charsets.UTF_8))
        val fingerprint = digest.take(8).joinToString("") { b ->
            ((b.toInt() and 0xFF) + 0x100).toString(16).substring(1).uppercase()
        }

        return GradeCertificateData(
            learnerName = safeLearner,
            generatedDateLabel = safeDate,
            highestGradeLabel = highestLabel,
            highestGradeScore = chosen?.second,
            totalXp = progress.xpTotal.coerceAtLeast(0),
            streakDays = progress.streakDays.coerceAtLeast(0),
            completedLessonsCount = completedUnits,
            totalLessonsCount = totalUnits,
            earAccuracyPercent = progress.earAccuracyPercent.coerceIn(0, 100),
            speedBestScore = progress.bestSpeedScore.coerceIn(0, 10),
            rhythmBestAccuracy = progress.bestRhythmAccuracy.coerceIn(0, 100),
            gradeRows = gradeRows,
            focusRecommendations = recommendations,
            verificationFingerprint = fingerprint,
        )
    }
}

object PdfProgressReportWriter {

    private const val PAGE_WIDTH = 595 // A4 width in PostScript points
    private const val PAGE_HEIGHT = 842 // A4 height in PostScript points

    fun writePdf(
        certificate: GradeCertificateData,
        outputStream: OutputStream,
    ) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val navyInk = Color.rgb(15, 23, 42)
            val indigoAccent = Color.rgb(79, 70, 229)
            val goldAccent = Color.rgb(180, 130, 24)
            val slateText = Color.rgb(51, 65, 85)
            val softBg = Color.rgb(248, 250, 252)
            val borderGray = Color.rgb(203, 213, 225)
            val emeraldInk = Color.rgb(5, 150, 105)

            // Certificate outer & inner ornamental frames
            val outerBorderPaint = Paint().apply {
                color = navyInk
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            val innerBorderPaint = Paint().apply {
                color = goldAccent
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            canvas.drawRect(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f, outerBorderPaint)
            canvas.drawRect(30f, 30f, PAGE_WIDTH - 30f, PAGE_HEIGHT - 30f, innerBorderPaint)

            // Header Banner
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyInk
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 20f
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = indigoAccent
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 11f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = slateText
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 11f
            }
            val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyInk
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 12f
            }

            canvas.drawText("MUSIC THEORY MASTER • OFFICIAL CERTIFICATE", 52f, 68f, subtitlePaint)
            canvas.drawText("Practice Report & Grade Readiness Record", 52f, 94f, headerPaint)
            canvas.drawLine(52f, 108f, PAGE_WIDTH - 52f, 108f, innerBorderPaint)

            // Learner & Standing Box
            val cardPaint = Paint().apply {
                color = softBg
                style = Paint.Style.FILL
            }
            val cardStroke = Paint().apply {
                color = borderGray
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val summaryRect = RectF(52f, 126f, PAGE_WIDTH - 52f, 246f)
            canvas.drawRoundRect(summaryRect, 8f, 8f, cardPaint)
            canvas.drawRoundRect(summaryRect, 8f, 8f, cardStroke)

            canvas.drawText("Learner: ${certificate.learnerName}", 68f, 152f, boldBodyPaint)
            canvas.drawText("Issued: ${certificate.generatedDateLabel}", 390f, 152f, bodyPaint)
            canvas.drawText("Milestone Standing: ${certificate.highestGradeLabel}", 68f, 176f, boldBodyPaint.apply { color = emeraldInk })
            boldBodyPaint.color = navyInk

            canvas.drawText(
                "Total XP: ${certificate.totalXp}   •   Daily Streak: ${certificate.streakDays} day(s)   •   Units Mastered: ${certificate.completedLessonsCount}/${certificate.totalLessonsCount}",
                68f,
                204f,
                bodyPaint,
            )
            canvas.drawText(
                "Ear Training Accuracy: ${certificate.earAccuracyPercent}%   •   Speed Reader Best: ${certificate.speedBestScore}/10   •   Rhythm Best: ${certificate.rhythmBestAccuracy}%",
                68f,
                226f,
                bodyPaint,
            )

            // Grades 1-8 Table
            canvas.drawText("MOCK EXAM READINESS BY GRADE (GRADES 1–8)", 52f, 282f, subtitlePaint)
            val tableTop = 296f
            val rowH = 38f
            val colWidth = (PAGE_WIDTH - 104f) / 2f

            certificate.gradeRows.forEachIndexed { idx, (grade, score) ->
                val col = idx / 4
                val row = idx % 4
                val rx = 52f + col * colWidth
                val ry = tableTop + row * rowH
                val cellRect = RectF(rx, ry, rx + colWidth - 8f, ry + rowH - 6f)
                canvas.drawRoundRect(cellRect, 6f, 6f, cardPaint)
                canvas.drawRoundRect(cellRect, 6f, 6f, cardStroke)
                canvas.drawText("Grade $grade", rx + 12f, ry + 20f, boldBodyPaint)
                val tierText = PdfCertificateBuilder.gradeTierLabel(score)
                val tierPaint = Paint(bodyPaint).apply {
                    color = if (score != null && score >= 66) emeraldInk else slateText
                }
                canvas.drawText(tierText, rx + 96f, ry + 20f, tierPaint)
            }

            // Focus Areas
            val focusTop = tableTop + 4 * rowH + 28f
            canvas.drawText("PRIORITY PRACTICE FOCUS AREAS", 52f, focusTop, subtitlePaint)
            certificate.focusRecommendations.forEachIndexed { idx, line ->
                canvas.drawText("• $line", 56f, focusTop + 22f + idx * 20f, bodyPaint)
            }

            // Offline SHA-256 Verification Footer
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = slateText
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                textSize = 9.5f
            }
            canvas.drawLine(52f, PAGE_HEIGHT - 84f, PAGE_WIDTH - 52f, PAGE_HEIGHT - 84f, cardStroke)
            canvas.drawText(
                "100% Offline Verification SHA-256 Fingerprint: ${certificate.verificationFingerprint}",
                52f,
                PAGE_HEIGHT - 64f,
                footerPaint,
            )
            canvas.drawText(
                "Generated on-device by Solfecraft: Music Theory (No cloud transmission or tracking).",
                52f,
                PAGE_HEIGHT - 48f,
                footerPaint,
            )

            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }
}
