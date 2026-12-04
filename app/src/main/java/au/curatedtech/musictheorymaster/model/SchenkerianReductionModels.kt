package au.curatedtech.musictheorymaster.model

enum class ReductionLevel(val label: String, val shortLabel: String) {
    Foreground("Foreground (Surface)", "Foreground"),
    Middleground("Middleground (Voice-Leading)", "Middleground"),
    Background("Background (Ursatz)", "Background"),
}

data class StructuralEvent(
    val trebleMidi: Int,
    val bassMidi: Int,
    val caretLabel: String,
    val romanLabel: String,
    val isUrlinie: Boolean,
)

data class SchenkerianExcerpt(
    val id: String,
    val shortLabel: String,
    val title: String,
    val composer: String,
    val keyLabel: String,
    val urlineSummary: String,
    val foreground: List<StructuralEvent>,
    val middleground: List<StructuralEvent>,
    val background: List<StructuralEvent>,
)

data class SchenkerianQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Schenkerian multi-level structural reduction engine (`Foreground -> Middleground -> Background`).
 * Enforces pitch register bounds (`36..92`) and sequence step caps (`<= 32`).
 */
object SchenkerianReductionEngine {

    const val MAX_EVENTS = 32

    val excerpts: List<SchenkerianExcerpt> = listOf(
        SchenkerianExcerpt(
            id = "mozart_k545",
            shortLabel = "Mozart K.545",
            title = "Sonata Facile in C Major, K. 545 (mm. 1–4)",
            composer = "W.A. Mozart",
            keyLabel = "C Major",
            urlineSummary = "^5 (G5) → ^4 (F5) → ^3 (E5) → ^2 (D5) → ^1 (C5) over I–V–I Bass",
            foreground = listOf(
                StructuralEvent(72, 48, "^1", "I", false),
                StructuralEvent(76, 48, "^3", "I", false),
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(71, 43, "^7", "V7", false),
                StructuralEvent(72, 48, "^1", "I", false),
                StructuralEvent(74, 43, "^2", "V", false),
                StructuralEvent(72, 48, "^1", "I", false),
                StructuralEvent(77, 41, "^4", "IV6", true),
                StructuralEvent(76, 48, "^3", "I6", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            middleground = listOf(
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(77, 41, "^4", "IV", true),
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            background = listOf(
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
        ),
        SchenkerianExcerpt(
            id = "bach_prelude_c",
            shortLabel = "Bach WTC C",
            title = "Well-Tempered Clavier Book I, Prelude in C",
            composer = "J.S. Bach",
            keyLabel = "C Major",
            urlineSummary = "^3 (E5) prolongs over I–ii7–V7–I Bass Arpeggiation before ^2 → ^1",
            foreground = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(77, 50, "^4", "ii4/2", false),
                StructuralEvent(74, 43, "^2", "V6/5", false),
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(77, 53, "^4", "IV", false),
                StructuralEvent(74, 43, "^2", "V7", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            middleground = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(77, 50, "^4", "ii", false),
                StructuralEvent(74, 43, "^2", "V7", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            background = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
        ),
        SchenkerianExcerpt(
            id = "beethoven_ode",
            shortLabel = "Beethoven 9th",
            title = "Symphony No. 9, Ode to Joy Theme",
            composer = "L. van Beethoven",
            keyLabel = "D Major (in C)",
            urlineSummary = "3-Line Ursatz (^3 – ^2 – ^1) with Neighbor-Note ^4 Over I–V–I",
            foreground = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(76, 48, "^3", "I", false),
                StructuralEvent(77, 43, "^4", "V7", false),
                StructuralEvent(79, 48, "^5", "I", false),
                StructuralEvent(79, 48, "^5", "I", false),
                StructuralEvent(77, 43, "^4", "V4/3", false),
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            middleground = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(77, 43, "^4", "V7", false),
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            background = listOf(
                StructuralEvent(76, 48, "^3", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
        ),
        SchenkerianExcerpt(
            id = "chopin_prelude7",
            shortLabel = "Chopin Op.28/7",
            title = "Prelude in A Major, Op. 28 No. 7 (Transposed)",
            composer = "F. Chopin",
            keyLabel = "C Major Frame",
            urlineSummary = "5-Line Descending Kopfton ^5 → ^4 → ^3 → ^2 → ^1 Across V–I Cadence",
            foreground = listOf(
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(81, 48, "^6", "I", false),
                StructuralEvent(77, 50, "^4", "ii7", true),
                StructuralEvent(76, 57, "^3", "vi", true),
                StructuralEvent(74, 43, "^2", "V7", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            middleground = listOf(
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(77, 50, "^4", "ii", true),
                StructuralEvent(74, 43, "^2", "V7", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
            background = listOf(
                StructuralEvent(79, 48, "^5", "I", true),
                StructuralEvent(74, 43, "^2", "V", true),
                StructuralEvent(72, 48, "^1", "I", true),
            ),
        ),
    )

    val quizQuestions: List<SchenkerianQuizQuestion> = listOf(
        SchenkerianQuizQuestion(
            id = "sk_q1",
            prompt = "In Schenkerian analysis, what does the 'Ursatz' (fundamental structure) combine?",
            options = listOf(
                "A descending Urlinie (^3–^2–^1, ^5–^1, or ^8–^1) with the I–V–I Bassbrechung",
                "Only surface sixteenth-note ornaments with dynamics",
                "Twelve-tone serial rows inverted upside down",
                "A chord progression with zero tonic harmony",
            ),
            correctIndex = 0,
            explanation = "The Ursatz unites the descending fundamental melodic line (Urlinie) and the tonic–dominant–tonic bass arpeggiation.",
        ),
        SchenkerianQuizQuestion(
            id = "sk_q2",
            prompt = "Which structural level sits closest to the actual printed score notes?",
            options = listOf("Foreground", "Deep Background", "Ursatz Matrix", "Tonal Zero-Ground"),
            correctIndex = 0,
            explanation = "The Foreground shows note-to-note diminutions, passing tones, and surface arpeggiations.",
        ),
        SchenkerianQuizQuestion(
            id = "sk_q3",
            prompt = "In Bach's C Major Prelude, moving to ^4 (F) above ii4/2 and returning to ^3 (E) above I demonstrates what technique?",
            options = listOf(
                "Upper-neighbor prolongation of the Kopfton ^3",
                "Atonal pitch-class inversion",
                "Deceptive modulation into F♯ Major",
                "Direct parallel fifths",
            ),
            correctIndex = 0,
            explanation = "The ^3–^4–^3 figure elaborates and prolongs primary tone ^3 before the final ^2–^1 descent.",
        ),
        SchenkerianQuizQuestion(
            id = "sk_q4",
            prompt = "Which scale degree always closes a complete classical Urlinie over tonic harmony?",
            options = listOf("^1 (Tonic)", "^7 (Leading Tone)", "^4 (Subdominant)", "^6 (Submediant)"),
            correctIndex = 0,
            explanation = "Every Schenkerian Urlinie achieves closure only upon arriving at ^1 supported by the final I in the bass.",
        ),
        SchenkerianQuizQuestion(
            id = "sk_q5",
            prompt = "Why does Schenkerian Background remove surface neighbor tones and incomplete harmonies?",
            options = listOf(
                "To expose long-range contrapuntal voice-leading spanning entire sections",
                "Because composers forgot to write barlines",
                "To replace bass instruments with snare drums",
                "Because passing notes never occur in Baroque music",
            ),
            correctIndex = 0,
            explanation = "Reduction peels away nested diminutions layer by layer to reveal how a piece composes out a single triad across time.",
        ),
    )

    fun eventsFor(
        excerpt: SchenkerianExcerpt,
        level: ReductionLevel,
    ): List<StructuralEvent> {
        val raw = when (level) {
            ReductionLevel.Foreground -> excerpt.foreground
            ReductionLevel.Middleground -> excerpt.middleground
            ReductionLevel.Background -> excerpt.background
        }
        return raw.take(MAX_EVENTS).map { ev ->
            ev.copy(
                trebleMidi = ev.trebleMidi.coerceIn(48, 92),
                bassMidi = ev.bassMidi.coerceIn(36, 72),
            )
        }
    }

    fun playbackSequence(
        excerpt: SchenkerianExcerpt,
        level: ReductionLevel,
    ): List<List<Int>> = eventsFor(excerpt, level).map { ev ->
        listOf(ev.bassMidi, ev.trebleMidi)
    }

    fun compareAllLevelsSequence(excerpt: SchenkerianExcerpt): List<List<Int>> {
        val fg = playbackSequence(excerpt, ReductionLevel.Foreground)
        val bg = playbackSequence(excerpt, ReductionLevel.Background)
        return (fg + bg).take(MAX_EVENTS)
    }
}
