package au.curatedtech.musictheorymaster.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import kotlin.random.Random

enum class WorksheetTemplate(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    BlankTreble(
        id = "treble_staff",
        label = "Blank Treble Manuscript (10 Staves)",
        shortLabel = "Blank Treble",
        description = "Clean A4 portrait 10-stave sheet for melodies and counterpoint exercises.",
    ),
    BlankGrandStaff(
        id = "grand_staff",
        label = "Piano / SATB Grand Staff (5 Systems)",
        shortLabel = "Grand Staff",
        description = "Five braced treble + bass systems ready for 4-part voice leading or piano sketches.",
    ),
    GuitarTabStaff(
        id = "guitar_tab",
        label = "Guitar Standard + 6-Line TAB (5 Systems)",
        shortLabel = "Guitar TAB",
        description = "Five paired 5-line notation staves above 6-string guitar tablature lines.",
    ),
    KeyScaleQuizWithKey(
        id = "key_scale_quiz",
        label = "Key & Scale Quiz + Answer Key (2 Pages)",
        shortLabel = "Quiz + Key",
        description = "10 randomized Grade 1–5 questions on Page 1 plus a detached Page 2 Answer Key.",
    ),
}

data class WorksheetQuizPrompt(
    val index: Int,
    val prompt: String,
    val answer: String,
)

data class PrintableWorksheetSpec(
    val template: WorksheetTemplate,
    val title: String,
    val studentName: String,
    val generatedDateLabel: String,
    val quizPrompts: List<WorksheetQuizPrompt>,
)

object PdfWorksheetBuilder {

    private val questionBank: List<Pair<String, String>> = listOf(
        "Name the key signature with 2 sharps (F♯, C♯) in Major:" to "D Major (relative: B minor)",
        "Name the key signature with 3 flats (B♭, E♭, A♭) in Major:" to "E♭ Major (relative: C minor)",
        "Write the 7th note (leading tone) of G Harmonic Minor:" to "F♯",
        "List the pitches of an A♭ Major triad (root–3rd–5th):" to "A♭ – C – E♭",
        "How many sharps appear in E Major?" to "4 sharps (F♯, C♯, G♯, D♯)",
        "What is the relative minor of B♭ Major?" to "G minor",
        "Name the interval from D4 up to B♭4:" to "Minor 6th (8 semitones)",
        "How many eighth notes fill one bar of 6/8 meter?" to "6 eighth notes (2 dotted-quarter beats)",
        "Identify the chord quality of B – D – F:" to "B diminished triad",
        "In C Major, what Roman numeral is the triad D – F – A?" to "ii (Supertonic minor)",
        "What does 'subito piano' (sub. p) tell the performer?" to "Play suddenly soft",
        "List the pitches of a G7 dominant seventh chord:" to "G – B – D – F",
        "What clef puts Middle C (C4) on the 3rd (middle) line?" to "Alto Clef",
        "Name the cadence resolving V → vi (in place of I):" to "Deceptive (Interrupted) Cadence",
    )

    fun build(
        template: WorksheetTemplate,
        customHeader: String = "",
        learnerName: String = "",
        generatedDateIso: String = "2026-12-03",
        seed: Long = 1L,
    ): PrintableWorksheetSpec {
        val safeTitle = PdfCertificateBuilder.sanitizeText(
            raw = customHeader,
            maxLength = 56,
            fallback = template.label,
        )
        val safeStudent = PdfCertificateBuilder.sanitizeText(
            raw = LearnerProfileSanitizer.sanitizeLearnerName(learnerName),
            maxLength = PdfCertificateBuilder.MAX_FIELD_LEN,
            fallback = "Student",
        )
        val safeDate = PdfCertificateBuilder.sanitizeText(generatedDateIso, maxLength = 24, fallback = "Unspecified")

        val prompts = if (template == WorksheetTemplate.KeyScaleQuizWithKey) {
            val rng = Random(seed * 4999L + 17L)
            questionBank.shuffled(rng).take(10).mapIndexed { idx, (q, a) ->
                WorksheetQuizPrompt(index = idx + 1, prompt = q, answer = a)
            }
        } else {
            emptyList()
        }

        return PrintableWorksheetSpec(
            template = template,
            title = safeTitle,
            studentName = safeStudent,
            generatedDateLabel = safeDate,
            quizPrompts = prompts,
        )
    }
}

object PdfWorksheetWriter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun writePdf(
        spec: PrintableWorksheetSpec,
        outputStream: OutputStream,
    ) {
        val document = PdfDocument()
        try {
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 18f
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(79, 70, 229)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 10f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(51, 65, 85)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 11f
            }
            val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 11f
            }
            val staffPaint = Paint().apply {
                color = Color.rgb(71, 85, 105)
                strokeWidth = 0.85f
                style = Paint.Style.STROKE
            }
            val bracePaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                strokeWidth = 1.6f
                style = Paint.Style.STROKE
            }

            fun drawHeader(canvas: android.graphics.Canvas, subtitle: String, heading: String) {
                canvas.drawText("MUSIC THEORY MASTER • $subtitle", 48f, 48f, subPaint)
                canvas.drawText(heading, 48f, 68f, titlePaint)
                canvas.drawText("Name: ${spec.studentName}   •   Date: ${spec.generatedDateLabel}", 48f, 88f, bodyPaint)
                canvas.drawLine(48f, 98f, PAGE_WIDTH - 48f, 98f, bracePaint)
            }

            fun drawFooter(canvas: android.graphics.Canvas, pageLabel: String) {
                canvas.drawText(
                    "$pageLabel • Generated 100% offline by Solfecraft: Music Theory",
                    48f,
                    PAGE_HEIGHT - 28f,
                    bodyPaint,
                )
            }

            fun drawLines(canvas: android.graphics.Canvas, topY: Float, lineCount: Int, gap: Float, leftBadge: String?) {
                val leftX = 48f
                val rightX = PAGE_WIDTH - 48f
                for (i in 0 until lineCount) {
                    val y = topY + i * gap
                    canvas.drawLine(leftX, y, rightX, y, staffPaint)
                }
                val bottomY = topY + (lineCount - 1) * gap
                canvas.drawLine(leftX, topY, leftX, bottomY, bracePaint)
                canvas.drawLine(rightX, topY, rightX, bottomY, bracePaint)
                if (!leftBadge.isNullOrEmpty()) {
                    canvas.drawText(leftBadge, leftX + 6f, topY + (bottomY - topY) * 0.62f, subPaint)
                }
            }

            val page1 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
            val c1 = page1.canvas
            drawHeader(c1, "PRINTABLE WORKSHEET", spec.title)

            when (spec.template) {
                WorksheetTemplate.BlankTreble -> {
                    val startY = 128f
                    val systemSpacing = 68f
                    for (sys in 0 until 10) {
                        drawLines(c1, startY + sys * systemSpacing, lineCount = 5, gap = 7f, leftBadge = "G")
                    }
                }
                WorksheetTemplate.BlankGrandStaff -> {
                    val startY = 126f
                    val systemSpacing = 136f
                    for (sys in 0 until 5) {
                        val top = startY + sys * systemSpacing
                        drawLines(c1, top, lineCount = 5, gap = 6.5f, leftBadge = "G")
                        drawLines(c1, top + 58f, lineCount = 5, gap = 6.5f, leftBadge = "F")
                        c1.drawLine(44f, top, 44f, top + 58f + 26f, bracePaint)
                    }
                }
                WorksheetTemplate.GuitarTabStaff -> {
                    val startY = 126f
                    val systemSpacing = 136f
                    for (sys in 0 until 5) {
                        val top = startY + sys * systemSpacing
                        drawLines(c1, top, lineCount = 5, gap = 6.5f, leftBadge = "G")
                        drawLines(c1, top + 52f, lineCount = 6, gap = 7.2f, leftBadge = "TAB")
                    }
                }
                WorksheetTemplate.KeyScaleQuizWithKey -> {
                    var y = 128f
                    spec.quizPrompts.forEach { q ->
                        c1.drawText("${q.index}. ${q.prompt}", 48f, y, boldBodyPaint)
                        c1.drawLine(64f, y + 22f, PAGE_WIDTH - 48f, y + 22f, staffPaint)
                        y += 66f
                    }
                }
            }
            drawFooter(c1, if (spec.quizPrompts.isNotEmpty()) "Page 1 of 2 (Worksheet)" else "Page 1 of 1")
            document.finishPage(page1)

            if (spec.quizPrompts.isNotEmpty()) {
                val page2 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create())
                val c2 = page2.canvas
                drawHeader(c2, "TEACHER ANSWER KEY", "${spec.title} — Solutions")
                var y = 136f
                spec.quizPrompts.forEach { q ->
                    c2.drawText("${q.index}. ${q.prompt}", 48f, y, bodyPaint)
                    c2.drawText("Answer: ${q.answer}", 64f, y + 18f, boldBodyPaint)
                    y += 58f
                }
                drawFooter(c2, "Page 2 of 2 (Answer Key)")
                document.finishPage(page2)
            }

            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }
}
