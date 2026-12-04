package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin International Exam Boards syllabus tracks covering:
 * - Trinity College London (word setting, modes, creative composition)
 * - RCM Canada Levels 5-8 co-requisite theory/history (English & French terms)
 * - AMEB Grades 1-6 (Theory of Music vs. Musicianship / Music Craft scopes)
 */

enum class GlobalExamBoard(val label: String, val badge: String) {
    Trinity("Trinity London", "Mode & Scansion"),
    Rcm("RCM EN / FR", "Levels 5–8"),
    Ameb("AMEB Grades 1–6", "Theory vs Musicianship"),
}

data class RcmBilingualTerm(
    val english: String,
    val french: String,
    val definition: String,
)

data class AmebTrackComparison(
    val syllabusName: String,
    val primaryFocus: String,
    val writtenSharePct: Int,
    val auralAnalyticalSharePct: Int,
)

data class GlobalBoardDrill(
    val id: String,
    val board: GlobalExamBoard,
    val prompt: String,
    val answerSummary: String,
    val midiCue: List<Int>,
)

object GlobalExamBoardsEngine {

    val rcmEnglishToFrenchTerms: Map<String, String> = linkedMapOf(
        "sharp" to "dièse",
        "flat" to "bémol",
        "natural" to "bécarre",
        "dominant" to "dominante",
        "leading tone" to "note sensible",
        "time signature" to "chiffre indicateur",
        "tie" to "liaison de tenue",
        "slur" to "coulé",
    )

    val rcmBilingualGlossary: List<RcmBilingualTerm> = listOf(
        RcmBilingualTerm("sharp", "dièse", "Raises a written pitch by one chromatic semitone."),
        RcmBilingualTerm("flat", "bémol", "Lowers a written pitch by one chromatic semitone."),
        RcmBilingualTerm("natural", "bécarre", "Cancels a prior sharp or flat within the bar."),
        RcmBilingualTerm("leading tone", "note sensible", "Scale degree 7 resolving up by half step to tonic."),
        RcmBilingualTerm("time signature", "chiffre indicateur", "Dual-number meter sign placed after the key signature."),
    )

    val amebComparisons: List<AmebTrackComparison> = listOf(
        AmebTrackComparison(
            syllabusName = "AMEB Theory of Music (Grades 1–6)",
            primaryFocus = "Written notation, four-part SATB harmony, counterpoint, form & Italian/English terms",
            writtenSharePct = 100,
            auralAnalyticalSharePct = 0,
        ),
        AmebTrackComparison(
            syllabusName = "AMEB Musicianship / Music Craft",
            primaryFocus = "Integrated listening, melodic/rhythmic transcription, stylistic analysis & practical keyboard",
            writtenSharePct = 55,
            auralAnalyticalSharePct = 45,
        ),
    )

    val sampleDrills: List<GlobalBoardDrill> = listOf(
        GlobalBoardDrill(
            id = "trinity_dorian_scansion",
            board = GlobalExamBoard.Trinity,
            prompt = "Trinity Grade 5: Pair stressed iambic syllables ('be-HOLD') on downbeats using D Dorian.",
            answerSummary = "Place weak pickup 'be-' on beat 4 and stressed '-HOLD' on beat 1 over D Dorian (raised 6th B natural).",
            midiCue = listOf(62, 64, 65, 69, 71, 69),
        ),
        GlobalBoardDrill(
            id = "rcm_level6_bilingual",
            board = GlobalExamBoard.Rcm,
            prompt = "RCM Level 6 Co-requisite: Identify French equivalent of 'sharp' and Baroque sequence form.",
            answerSummary = "sharp = dièse; falling-5ths sequences drive ritornello transitions.",
            midiCue = listOf(60, 61, 63, 66, 68),
        ),
        GlobalBoardDrill(
            id = "ameb_g4_scope",
            board = GlobalExamBoard.Ameb,
            prompt = "AMEB Grade 4: Compare Theory of Music cadence realization vs Musicianship aural recognition.",
            answerSummary = "Theory grades written voice-leading rules; Musicianship adds active aural & repertoire context.",
            midiCue = listOf(60, 65, 67, 60),
        ),
    )

    fun rcmFrenchTerm(englishTerm: String): String {
        val key = englishTerm.trim().lowercase()
        return rcmEnglishToFrenchTerms[key] ?: englishTerm.trim()
    }
}
