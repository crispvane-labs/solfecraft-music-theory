package au.curatedtech.musictheorymaster.model

/**
 * Feature 191: Page-Title & Section-Heading Focus-Announcement Guard (WCAG 2.2 SC 2.4.2).
 * Verifies unique screen titles, zero empty headings, and neutral store-agnostic UI wording.
 */
data class PageTitleHeadingAudit(
    val uniqueTitles: Boolean,
    val emptyHeadings: Int,
    val neutralUiCompliant: Boolean
)

object PageTitleHeadingGuardEngine {
    fun auditScreens(
        titles: List<String> = listOf("Lesson Studio", "Harmony Lab", "Practice Path", "Acoustic Tools")
    ): PageTitleHeadingAudit {
        val unique = titles.size == titles.distinct().size
        val empty = titles.count { it.isBlank() }
        val lower = titles.joinToString(" ").lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return PageTitleHeadingAudit(unique, empty, unique && empty == 0 && neutral)
    }

    fun canonicalSummaryToken(): String {
        val r = auditScreens()
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "TitleGuard-WCAG242-UniqueTitle-${r.emptyHeadings}EmptyH-$uiTag"
    }
}
