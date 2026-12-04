package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Sanitized Zero-PII Gemini, NotebookLM & Antigravity Study-Brief Exporter (`MTM_STUDY_BRIEF_V1`).
 * Scrubs emails, local filesystem paths, URLs, and phone numbers locally with zero network calls.
 */

data class SanitizedStudyBrief(
    val formatVersion: String,
    val topicCount: Int,
    val piiRedactedCount: Int,
    val markdownBrief: String,
    val parityToken: String,
)

object SanitizedAiStudyPromptEngine {

    const val FORMAT_VERSION = "MTM_STUDY_BRIEF_V1"

    private val piiRegex = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/[^\\s,;]+|/home/[^\\s,;]+|[A-Za-z]:\\\\[^\\s,;]+|https?://[^\\s,;]+|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE,
    )

    fun starterWeakTopics(): List<String> = listOf(
        "Phrygian bII vs Neapolitan N6",
        "Half-diminished viiø7 vs iiø7",
    )

    fun redactPii(raw: String): Pair<String, Int> {
        var count = 0
        val clean = piiRegex.replace(raw) {
            count += 1
            "[REDACTED_PII]"
        }
        return clean to count
    }

    fun buildStudyBrief(
        weakTopics: List<String> = starterWeakTopics(),
        learnerNote: String = "Review N6 voice leading for student@example.com",
    ): SanitizedStudyBrief {
        var totalRedactions = 0
        val cleanTopics = weakTopics.take(8).map { t ->
            val (c, n) = redactPii(t.trim())
            totalRedactions += n
            c
        }.filter { it.isNotEmpty() }

        val (cleanNote, noteRedactions) = redactPii(learnerNote.trim())
        totalRedactions += noteRedactions

        val md = buildString {
            appendLine("# $FORMAT_VERSION — Offline Socratic Music Theory Study Brief")
            appendLine("- **Privacy Gate:** Zero-PII local export ($totalRedactions sensitive token(s) redacted)")
            appendLine("- **Compatible Assistants (Manual Paste/Open Only):** Google Gemini, NotebookLM, Google Antigravity")
            appendLine("- **Focus Weak-Spot Topics (${cleanTopics.size}):**")
            cleanTopics.forEachIndexed { idx, topic ->
                appendLine("  ${idx + 1}. $topic")
            }
            appendLine("- **Sanitized Practice Note:** $cleanNote")
            appendLine("- **Prompt Instruction:** Ask Socratic ear-training and voice-leading diagnostic questions without giving away answers first.")
        }

        val token = "$FORMAT_VERSION-${cleanTopics.size}t-Redacted$totalRedactions"
        return SanitizedStudyBrief(
            formatVersion = FORMAT_VERSION,
            topicCount = cleanTopics.size,
            piiRedactedCount = totalRedactions,
            markdownBrief = md,
            parityToken = token,
        )
    }
}
