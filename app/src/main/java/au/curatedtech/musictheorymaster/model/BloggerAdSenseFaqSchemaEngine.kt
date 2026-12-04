package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Blogger.com, Google AdSense & Google Ads Family-Safe JSON-LD
 * (schema.org LearningResource + FAQPage) Generator and Editorial Copy Auditor.
 * Uses "@context": "schema.org" (zero embedded URLs/scripts) and enforces single APA 7 image Note. compliance.
 */

data class LessonFaqPair(
    val question: String,
    val answer: String,
)

data class BloggerSchemaSafetyReport(
    val jsonLd: String,
    val isFamilyFriendly: Boolean,
    val adSenseCopySafe: Boolean,
    val clickbaitCount: Int,
    val duplicateImageRefCount: Int,
    val parityToken: String,
)

object BloggerAdSenseFaqSchemaEngine {

    private val clickbaitPattern = Regex(
        """(\bguaranteed\b|\b100%\s+instant\b|\bclick\s+this\s+ad\b|\bshocking\b|\bget\s+rich\b)""",
        RegexOption.IGNORE_CASE,
    )
    private val unsafePolicyPattern = Regex(
        """(<script|<iframe|javascript:|position\s*:\s*fixed|\bcasino\b|\bgambling\b)""",
        RegexOption.IGNORE_CASE,
    )

    val DEFAULT_FAQS = listOf(
        LessonFaqPair(
            "What notes form a C Major pentatonic scale?",
            "C, D, E, G, and A form the five-note C Major pentatonic scale.",
        ),
        LessonFaqPair(
            "How many APA 7 image attributions should a lesson include?",
            "Include exactly one APA 7 Note. inside figcaption with zero duplicate Reference lines for the image.",
        ),
    )

    private fun escapeJson(raw: String): String = buildString(raw.length + 8) {
        for (ch in raw) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '<' -> append("\\u003c")
                '>' -> append("\\u003e")
                else -> append(ch)
            }
        }
    }

    fun auditAndBuildSchema(
        headline: String = "Pentatonic Classroom Ear Training Guide",
        bodyExcerpt: String = "Clear step-by-step solfege and triad intervals for family and classroom study.",
        faqs: List<LessonFaqPair> = DEFAULT_FAQS,
        duplicateImageRefCount: Int = 0,
    ): BloggerSchemaSafetyReport {
        val combined = "$headline\n$bodyExcerpt\n" + faqs.joinToString("\n") { "${it.question} ${it.answer}" }
        val clickbaitMatches = clickbaitPattern.findAll(combined).count()
        val unsafeHits = unsafePolicyPattern.findAll(combined).count()
        val safeDupCount = duplicateImageRefCount.coerceAtLeast(0)
        val familyFriendly = unsafeHits == 0
        val adSenseSafe = familyFriendly && clickbaitMatches == 0 && safeDupCount == 0

        val faqJson = faqs.joinToString(",\n") { pair ->
            """    {
      "@type": "Question",
      "name": "${escapeJson(pair.question)}",
      "acceptedAnswer": {
        "@type": "Answer",
        "text": "${escapeJson(pair.answer)}"
      }
    }"""
        }

        val jsonLd = """{
  "@context": "schema.org",
  "@type": "LearningResource",
  "name": "${escapeJson(headline)}",
  "educationalUse": "Music Theory Practice",
  "isFamilyFriendly": $familyFriendly,
  "mainEntity": {
    "@type": "FAQPage",
    "mainEntity": [
$faqJson
    ]
  }
}"""

        val famTag = if (familyFriendly) "FamilyTrue" else "FamilyReview"
        val adsTag = if (adSenseSafe) "AdSenseSafe" else "AdSenseReview"
        val token = "SchemaLD-$famTag-$adsTag-${clickbaitMatches}Clickbait"

        return BloggerSchemaSafetyReport(
            jsonLd = jsonLd,
            isFamilyFriendly = familyFriendly,
            adSenseCopySafe = adSenseSafe,
            clickbaitCount = clickbaitMatches,
            duplicateImageRefCount = safeDupCount,
            parityToken = token,
        )
    }
}
