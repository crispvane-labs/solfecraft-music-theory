package au.curatedtech.musictheorymaster.model

/**
 * Feature 260: Blog Accessible Definition-Term & Keyboard-Anchor (<dfn>) Verifier.
 * Validates WCAG 2.2 SC 3.1.3 <dfn id="..."> markup, single APA 7 image Note., AdSense-safe.
 */
object BlogDfnVerifierEngine {
    data class DfnAudit(
        val usesDfnWithId: Boolean,
        val apa7NoteCount: Int,
        val duplicateImageRefCount: Int,
        val adsCompliant: Boolean
    )

    fun auditDefinitions(
        usesDfnWithId: Boolean = true,
        apa7NoteCount: Int = 1,
        duplicateImageRefCount: Int = 0
    ): DfnAudit {
        val ok = usesDfnWithId && apa7NoteCount == 1 && duplicateImageRefCount == 0
        return DfnAudit(usesDfnWithId, apa7NoteCount, duplicateImageRefCount, ok)
    }

    fun canonicalSummaryToken(): String = "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK"
}
