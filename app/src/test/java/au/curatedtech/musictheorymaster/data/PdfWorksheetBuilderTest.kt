package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfWorksheetBuilderTest {

    @Test
    fun buildsAllFourTemplatesWithSanitizedHeadersAndDeterministicQuiz() {
        WorksheetTemplate.entries.forEach { tpl ->
            val spec = PdfWorksheetBuilder.build(
                template = tpl,
                customHeader = "\u0000\u202E<script>My Sheet</script>\n\r" + "X".repeat(120),
                learnerName = "\u202EAda\nLovelace",
                generatedDateIso = "2026-12-03\u0000",
                seed = 7L,
            )
            assertTrue(spec.title.length <= 56)
            assertFalse(spec.title.contains('\u202E'))
            assertFalse(spec.studentName.contains('\n'))
            assertEquals("2026-12-03", spec.generatedDateLabel)
            if (tpl == WorksheetTemplate.KeyScaleQuizWithKey) {
                assertEquals(10, spec.quizPrompts.size)
                assertEquals(10, spec.quizPrompts.map { it.prompt }.toSet().size)
                assertTrue(spec.quizPrompts.all { it.answer.isNotBlank() })
            } else {
                assertTrue(spec.quizPrompts.isEmpty())
            }
        }
    }
}
