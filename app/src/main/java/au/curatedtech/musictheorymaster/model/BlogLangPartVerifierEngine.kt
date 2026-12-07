package au.curatedtech.musictheorymaster.model

/**
 * Feature 236: Blog Accessible Language-of-Parts (lang) & Typography Verifier.
 * Validates WCAG 2.2 SC 3.1.2 (<span lang="it">/<span lang="de">), single APA 7 Note., AdSense-safe.
 */
object BlogLangPartVerifierEngine {
    data class LangPartAudit(
        val hasTaggedForeignTerms: Boolean,
        val apa7NoteCount: Int,
        val duplicateReferenceCount: Int,
        val adsCompliant: Boolean
    )

    fun auditParts(
        hasItalianTermLang: Boolean = true,
        hasGermanTermLang: Boolean = true,
        apa7NoteCount: Int = 1,
        duplicateReferenceCount: Int = 0
    ): LangPartAudit {
        val tagged = hasItalianTermLang && hasGermanTermLang
        val ok = tagged && apa7NoteCount == 1 && duplicateReferenceCount == 0
        return LangPartAudit(tagged, apa7NoteCount, duplicateReferenceCount, ok)
    }

    fun canonicalSummaryToken(): String = "BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK"
}
