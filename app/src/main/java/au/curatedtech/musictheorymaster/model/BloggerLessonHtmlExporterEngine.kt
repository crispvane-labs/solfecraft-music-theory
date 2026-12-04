package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Blogger.com & Google AdSense-Safe Semantic Lesson HTML + Single APA 7 Figure Exporter.
 * Enforces responsive clamp() sans-serif typography, standalone Idea N: sections with #94a3b8 dividers,
 * single APA 7 Note. figure attribution (zero duplicate Reference: lines), and zero <script>/<iframe> tags.
 */

data class BloggerLessonIdea(
    val heading: String,
    val bodyParagraph: String,
)

data class BloggerApa7Figure(
    val imageAlt: String,
    val title: String,
    val author: String,
    val year: Int,
    val source: String,
    val license: String,
)

data class BloggerLessonHtmlReport(
    val html: String,
    val ideaCount: Int,
    val apa7NoteCount: Int,
    val duplicateReferenceCount: Int,
    val scriptFreeVerified: Boolean,
    val parityToken: String,
)

object BloggerLessonHtmlExporterEngine {

    private const val FONT_STACK = "-apple-system, BlinkMacSystemFont, \"Segoe UI\", Roboto, Helvetica, Arial, sans-serif"
    private val forbiddenHtmlRe = Regex("(<script|<iframe|javascript:|onerror=|onload=)", RegexOption.IGNORE_CASE)

    fun starterIdeas(): List<BloggerLessonIdea> = listOf(
        BloggerLessonIdea(
            heading = "Idea 1: Voice-Leading the ii7–V7–Imaj7 Cadence",
            bodyParagraph = "Resolve the seventh of the supertonic chord down by semitone to the third of the dominant seventh for smooth inner-voice motion.",
        ),
        BloggerLessonIdea(
            heading = "Idea 2: Hearing Guide-Tone Motion at Slow Tempo",
            bodyParagraph = "Loop bars at 75% tempo while sustaining only thirds and sevenths to lock harmonic gravity into ear memory.",
        ),
    )

    fun starterFigure(): BloggerApa7Figure = BloggerApa7Figure(
        imageAlt = "Guide-tone resolution diagram showing F resolving to E across ii7 to V7",
        title = "Guide-Tone Voice Leading Chart",
        author = "Open Music Theory Archive",
        year = 2026,
        source = "Offline Study Diagram",
        license = "CC0 1.0 Public Domain",
    )

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun buildSemanticLessonHtml(
        ideas: List<BloggerLessonIdea> = starterIdeas(),
        figure: BloggerApa7Figure? = starterFigure(),
    ): BloggerLessonHtmlReport {
        val sb = StringBuilder()
        sb.append("<article style=\"font-family:$FONT_STACK;color:#1f2937;font-size:clamp(16px, 0.95rem + 0.35vw, 18.5px);line-height:1.75;font-weight:400;\">\n")
        ideas.forEachIndexed { idx, idea ->
            if (idx > 0) {
                sb.append("  <hr style=\"width:100%;height:2px;border:0;background-color:#94a3b8;margin:28px 0;\" />\n")
            }
            sb.append("  <h2 style=\"font-size:clamp(19px, 1.05rem + 0.45vw, 22px);line-height:1.38;font-weight:700;color:#0f172a;margin:0 0 12px 0;\">")
            sb.append(escapeHtml(idea.heading.trim()))
            sb.append("</h2>\n")
            sb.append("  <p style=\"margin:0 0 16px 0;font-weight:400;\">")
            sb.append(escapeHtml(idea.bodyParagraph.trim()))
            sb.append("</p>\n")
        }
        val noteCount = if (figure != null) {
            sb.append("  <figure style=\"margin:24px 0;\">\n")
            sb.append("    <figcaption style=\"font-size:clamp(13.5px, 0.8rem + 0.15vw, 15px);line-height:1.5;color:#475569;\">")
            sb.append("<em>Note.</em> From <em>${escapeHtml(figure.title)}</em> [Diagram], by ${escapeHtml(figure.author)}, ${figure.year}, ${escapeHtml(figure.source)}. ${escapeHtml(figure.license)}.")
            sb.append("</figcaption>\n")
            sb.append("  </figure>\n")
            1
        } else {
            0
        }
        sb.append("</article>\n")
        val html = sb.toString()
        val scriptFree = !forbiddenHtmlRe.containsMatchIn(html)
        val dupRefCount = Regex("\\bReference:", RegexOption.IGNORE_CASE).findAll(html).count()
        val token = "BlogHTML-${ideas.size}ideas-APA7Note$noteCount-Ref$dupRefCount"
        return BloggerLessonHtmlReport(
            html = html,
            ideaCount = ideas.size,
            apa7NoteCount = noteCount,
            duplicateReferenceCount = dupRefCount,
            scriptFreeVerified = scriptFree,
            parityToken = token,
        )
    }
}
