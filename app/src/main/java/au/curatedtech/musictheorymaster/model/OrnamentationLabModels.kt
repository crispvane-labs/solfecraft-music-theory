package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.roundToInt

data class OrnamentSpec(
    val id: String,
    val symbol: String,
    val shortLabel: String,
    val title: String,
    val eraTag: String,
    val writtenNoteDesc: String,
    val realizedDesc: String,
    val performanceTip: String,
)

data class OrnamentQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val ornamentId: String,
)

object OrnamentationLabEngine {

    const val MAX_EVENTS = 24

    val catalog: List<OrnamentSpec> = listOf(
        OrnamentSpec(
            id = "baroque_trill",
            symbol = "tr (Bar.)",
            shortLabel = "Baroque Trill",
            title = "Baroque Trill (Upper-Auxiliary Start)",
            eraTag = "Baroque • Bach",
            writtenNoteDesc = "Quarter note G4 with `tr` sign",
            realizedDesc = "A4 – G4 – A4 – G4 – A4 – G4 – F♯4 – G4 (upper note lands on beat)",
            performanceTip = "In Baroque counterpoint, trills begin on the beat from the upper neighbor to heighten harmonic suspension.",
        ),
        OrnamentSpec(
            id = "classical_trill",
            symbol = "tr (Cls.)",
            shortLabel = "Main-Note Trill",
            title = "Classical / Romantic Trill (Main-Note Start)",
            eraTag = "Classical • Mozart",
            writtenNoteDesc = "Quarter note G4 with `tr` mark",
            realizedDesc = "G4 – A4 – G4 – A4 – G4 – A4 – G4 (principal note anchors beat)",
            performanceTip = "19th-century and late-Classical style often opens directly on the written pitch to keep melody transparent.",
        ),
        OrnamentSpec(
            id = "upper_mordent",
            symbol = "~",
            shortLabel = "Upper Mordent",
            title = "Upper Mordent (Inverted Mordent / Pralltriller)",
            eraTag = "Baroque / Classical",
            writtenNoteDesc = "G4 with single short wavy line",
            realizedDesc = "Fast G4 → A4 → G4 (sustained) flick on the beat",
            performanceTip = "A single crisp alternation to the upper diatonic neighbor before holding the written pitch.",
        ),
        OrnamentSpec(
            id = "lower_mordent",
            symbol = "𝆓",
            shortLabel = "Lower Mordent",
            title = "Lower Mordent (Slashed Wavy Line)",
            eraTag = "Baroque • Keyboard",
            writtenNoteDesc = "G4 with wavy line crossed by vertical stroke",
            realizedDesc = "G4 → F♯4 → G4 (sustained) incisive dip",
            performanceTip = "The vertical slash drops cleanly to the lower neighbor (frequently chromatic leading-tone) on the beat.",
        ),
        OrnamentSpec(
            id = "turn",
            symbol = "∽",
            shortLabel = "Turn",
            title = "Turn (Gruppetto)",
            eraTag = "Classical • Vocal/Piano",
            writtenNoteDesc = "Horizontal S-curve above G4",
            realizedDesc = "4-note figure: Upper (A4) → Main (G4) → Lower (F♯4) → Main (G4)",
            performanceTip = "Wraps gracefully above and below the principal note; smooth legato phrasing shapes its peak.",
        ),
        OrnamentSpec(
            id = "appoggiatura",
            symbol = "♪ G4",
            shortLabel = "Appoggiatura",
            title = "Appoggiatura (Unslashed Leaning Note)",
            eraTag = "Classical • Expressive",
            writtenNoteDesc = "Small unslashed eighth A4 preceding quarter G4",
            realizedDesc = "Stressed A4 takes HALF the beat value, resolving gently to G4",
            performanceTip = "Notice the missing slash: hold and lean into the dissonant cue note on the beat before resolving.",
        ),
        OrnamentSpec(
            id = "acciaccatura",
            symbol = "♪̸ G4",
            shortLabel = "Acciaccatura",
            title = "Acciaccatura (Slashed Grace Note)",
            eraTag = "Classical / Romantic",
            writtenNoteDesc = "Small slashed eighth A4 before quarter G4",
            realizedDesc = "Razor-quick A4 snap (55ms) launching accented G4",
            performanceTip = "The diagonal slash signals an unaccented crisp 'crushed' flick right onto the strong main tone.",
        ),
        OrnamentSpec(
            id = "arpeggiando_artic",
            symbol = "⏦ / •",
            shortLabel = "Roll & Stacc.",
            title = "Arpeggiando, Tenuto & Staccatissimo",
            eraTag = "Expressive Touch",
            writtenNoteDesc = "Wavy chord roll, tenuto line (–), wedge staccato (▼)",
            realizedDesc = "Bottom-up rolled chord → full sustained hold → detached spark",
            performanceTip = "Compares continuous rolled sustain vs. crisp note separation by exact release timing.",
        ),
    )

    val quizQuestions: List<OrnamentQuizQuestion> = listOf(
        OrnamentQuizQuestion(
            id = "oq_baroque_start",
            prompt = "How does a standard Baroque keyboard trill (e.g., J.S. Bach) typically begin?",
            options = listOf(
                "On the beat with the upper auxiliary note",
                "Before the beat starting a fourth below",
                "With two rests separating each oscillation",
                "Always slowly on the written bass note only",
            ),
            correctIndex = 0,
            explanation = "Baroque trills open directly on the beat from the upper auxiliary note to highlight dissonant suspension.",
            ornamentId = "baroque_trill",
        ),
        OrnamentQuizQuestion(
            id = "oq_appoggiatura_value",
            prompt = "When an unslashed appoggiatura precedes a simple-meter quarter note, how much value does it generally take?",
            options = listOf(
                "Approximately half of the main note, falling squarely on the beat",
                "Zero beats (always played infinitely fast before the barline)",
                "Double the measure length",
                "Only after the main note releases",
            ),
            correctIndex = 0,
            explanation = "An unslashed appoggiatura leans into the beat and steals half the main note's duration (or 2/3 of a dotted note).",
            ornamentId = "appoggiatura",
        ),
        OrnamentQuizQuestion(
            id = "oq_acciaccatura_slash",
            prompt = "Which notation detail distinguishes an Acciaccatura ('crushed' grace note) from an Appoggiatura?",
            options = listOf(
                "A diagonal slash drawn across its stem and flag",
                "Two fermatas printed above the clef",
                "Writing it in red ink only",
                "Doubling the notehead in both staves",
            ),
            correctIndex = 0,
            explanation = "The diagonal stroke marks an Acciaccatura, executed as quickly as possible rather than leaning heavily on the beat.",
            ornamentId = "acciaccatura",
        ),
        OrnamentQuizQuestion(
            id = "oq_lower_mordent",
            prompt = "Hear this rapid 3-note ornament alternating down to the lower auxiliary and holding the main note. Which is it?",
            options = listOf("Lower Mordent", "4-note Turn", "Classical Trill", "Arpeggiando Chord"),
            correctIndex = 0,
            explanation = "A Lower Mordent plays Main → Lower Neighbor → Main quickly on the beat.",
            ornamentId = "lower_mordent",
        ),
        OrnamentQuizQuestion(
            id = "oq_turn_order",
            prompt = "In a standard uninverted 4-note Turn (Gruppetto) on G4, which pitch order is performed?",
            options = listOf(
                "Upper (A) → Main (G) → Lower (F♯) → Main (G)",
                "Lower (F♯) → Lower (E) → Main (G) → Upper (B)",
                "Main (G) → Fifth (D) → Octave (G5)",
                "Repeated unison G notes only",
            ),
            correctIndex = 0,
            explanation = "The standard S-curve Turn circles clockwise: upper auxiliary → main → lower auxiliary → main.",
            ornamentId = "turn",
        ),
        OrnamentQuizQuestion(
            id = "oq_classical_trill",
            prompt = "If a performer wants maximum melodic clarity on the tonic pitch at a trill's entrance, which realization fits best?",
            options = listOf(
                "Classical Main-Note Trill start",
                "Triple Lower Mordent",
                "Silent staccatissimo rest",
                "Sustained drone chord without oscillation",
            ),
            correctIndex = 0,
            explanation = "Starting directly on the main principal note anchors the written melody immediately on the downbeat.",
            ornamentId = "classical_trill",
        ),
    )

    fun specById(id: String): OrnamentSpec =
        catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun realizeEvents(
        spec: OrnamentSpec,
        rootMidi: Int = 67,
        tempoMultiplier: Double = 1.0,
    ): List<ExpressiveNoteEvent> {
        val safeRoot = rootMidi.coerceIn(48, 76)
        val safeMult = if (tempoMultiplier.isFinite()) tempoMultiplier.coerceIn(0.45, 1.5) else 1.0
        val upper = (safeRoot + 2).coerceIn(48, 84)
        val lower = (safeRoot - 1).coerceIn(46, 82)

        fun dur(baseMs: Int): Int = (baseMs.toDouble() / safeMult).roundToInt().coerceIn(45, 1_800)

        val events = when (spec.id) {
            "baroque_trill" -> listOf(
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 1.05),
                ExpressiveNoteEvent(listOf(safeRoot), dur(90), dur(8), 0.90),
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 0.95),
                ExpressiveNoteEvent(listOf(safeRoot), dur(90), dur(8), 0.90),
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 0.95),
                ExpressiveNoteEvent(listOf(safeRoot), dur(90), dur(8), 0.90),
                ExpressiveNoteEvent(listOf(lower), dur(90), dur(8), 0.88),
                ExpressiveNoteEvent(listOf(safeRoot), dur(380), 0, 1.05),
            )
            "classical_trill" -> listOf(
                ExpressiveNoteEvent(listOf(safeRoot), dur(100), dur(8), 1.05),
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 0.92),
                ExpressiveNoteEvent(listOf(safeRoot), dur(90), dur(8), 0.95),
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 0.92),
                ExpressiveNoteEvent(listOf(safeRoot), dur(90), dur(8), 0.95),
                ExpressiveNoteEvent(listOf(upper), dur(90), dur(8), 0.90),
                ExpressiveNoteEvent(listOf(safeRoot), dur(380), 0, 1.02),
            )
            "upper_mordent" -> listOf(
                ExpressiveNoteEvent(listOf(safeRoot), dur(85), dur(5), 1.05),
                ExpressiveNoteEvent(listOf(upper), dur(85), dur(5), 0.95),
                ExpressiveNoteEvent(listOf(safeRoot), dur(540), 0, 1.02),
            )
            "lower_mordent" -> listOf(
                ExpressiveNoteEvent(listOf(safeRoot), dur(85), dur(5), 1.05),
                ExpressiveNoteEvent(listOf(lower), dur(85), dur(5), 0.95),
                ExpressiveNoteEvent(listOf(safeRoot), dur(540), 0, 1.02),
            )
            "turn" -> listOf(
                ExpressiveNoteEvent(listOf(upper), dur(120), dur(8), 0.98),
                ExpressiveNoteEvent(listOf(safeRoot), dur(120), dur(8), 0.94),
                ExpressiveNoteEvent(listOf(lower), dur(120), dur(8), 0.92),
                ExpressiveNoteEvent(listOf(safeRoot), dur(440), 0, 1.04),
            )
            "appoggiatura" -> listOf(
                ExpressiveNoteEvent(listOf(upper), dur(360), dur(8), 1.12),
                ExpressiveNoteEvent(listOf(safeRoot), dur(420), 0, 0.84),
            )
            "acciaccatura" -> listOf(
                ExpressiveNoteEvent(listOf(upper), dur(55), dur(0), 0.85),
                ExpressiveNoteEvent(listOf(safeRoot), dur(520), 0, 1.10),
            )
            else -> listOf(
                ExpressiveNoteEvent(listOf(60), dur(95), 0, 0.85),
                ExpressiveNoteEvent(listOf(64), dur(95), 0, 0.90),
                ExpressiveNoteEvent(listOf(67), dur(95), 0, 0.95),
                ExpressiveNoteEvent(listOf(72), dur(420), dur(60), 1.05),
                ExpressiveNoteEvent(listOf(60, 64, 67, 72), dur(420), dur(70), 0.95),
                ExpressiveNoteEvent(listOf(60, 64, 67, 72), dur(95), dur(140), 1.15),
                ExpressiveNoteEvent(listOf(60, 64, 67, 72), dur(95), 0, 1.15),
            )
        }
        return events.take(MAX_EVENTS)
    }
}
