package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer

enum class TermCategory(
    val id: String,
    val label: String,
) {
    Tempo(id = "tempo", label = "Tempo"),
    Dynamics(id = "dynamics", label = "Dynamics"),
    Articulation(id = "articulation", label = "Articulation"),
    Expression(id = "expression", label = "Expression"),
    Ornaments(id = "ornaments", label = "Ornaments"),
    Form(id = "form", label = "Form & Signs");

    companion object {
        fun byId(id: String): TermCategory =
            entries.firstOrNull { it.id == id } ?: Tempo
    }
}

data class MusicalTermEntry(
    val id: String,
    val term: String,
    val language: String,
    val category: TermCategory,
    val grade: Int,
    val shortMeaning: String,
    val examNote: String,
    val symbolHint: String = "",
    val demoEvents: List<ExpressiveNoteEvent> = emptyList(),
) {
    val hasAudioDemo: Boolean
        get() = demoEvents.isNotEmpty()
}

data class TermQuizQuestion(
    val index: Int,
    val termEntry: MusicalTermEntry,
    val choices: List<String>,
    val correctChoice: String,
)

object MusicalTermsCatalog {

    private fun noteSteps(
        midis: List<Int>,
        durationMs: Int,
        gapMs: Int = 25,
        gainScale: Double = 1.0,
    ): List<ExpressiveNoteEvent> = midis.map { m ->
        ExpressiveNoteEvent(midiNotes = listOf(m), durationMs = durationMs, gapMs = gapMs, gainScale = gainScale)
    }

    val allTerms: List<MusicalTermEntry> = listOf(
        // Tempo (18)
        MusicalTermEntry(
            id = "largo",
            term = "Largo",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 2,
            shortMeaning = "Broad, very slow and stately (~40–60 BPM)",
            examNote = "Broader and slower than Adagio; maintain steady subdivisions.",
            demoEvents = noteSteps(listOf(60, 64, 67, 72), durationMs = 760, gapMs = 40),
        ),
        MusicalTermEntry(
            id = "lento",
            term = "Lento",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 2,
            shortMeaning = "Slow (~45–60 BPM)",
            examNote = "Commonly tested alongside Largo and Adagio in Grades 1–2.",
            demoEvents = noteSteps(listOf(60, 62, 64, 65), durationMs = 680, gapMs = 35),
        ),
        MusicalTermEntry(
            id = "adagio",
            term = "Adagio",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Slow, leisurely, at ease (~66–76 BPM)",
            examNote = "Standard slow movement tempo; keep eighth-note pulse smooth.",
            demoEvents = noteSteps(listOf(64, 62, 60, 67), durationMs = 580, gapMs = 20),
        ),
        MusicalTermEntry(
            id = "andante",
            term = "Andante",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "At a walking pace (~76–108 BPM)",
            examNote = "Literally 'walking'; medium-slow flowing speed.",
            demoEvents = noteSteps(listOf(60, 62, 64, 67, 64), durationMs = 420, gapMs = 25),
        ),
        MusicalTermEntry(
            id = "andantino",
            term = "Andantino",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 3,
            shortMeaning = "Slightly faster (or lighter) than Andante",
            examNote = "Grades 3–5 nuance: classically treated as a little faster than Andante.",
        ),
        MusicalTermEntry(
            id = "moderato",
            term = "Moderato",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "At a moderate speed (~108–120 BPM)",
            examNote = "Balanced middle ground between Andante and Allegro.",
            demoEvents = noteSteps(listOf(60, 64, 67, 64, 60), durationMs = 330, gapMs = 20),
        ),
        MusicalTermEntry(
            id = "allegretto",
            term = "Allegretto",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 2,
            shortMeaning = "Fairly quick, light (slower than Allegro)",
            examNote = "Diminutive of Allegro — cheerful and crisp without rushing.",
        ),
        MusicalTermEntry(
            id = "allegro",
            term = "Allegro",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Fast, lively and bright (~120–156 BPM)",
            examNote = "One of the very first Grade 1 tempo markings to master.",
            demoEvents = noteSteps(listOf(60, 64, 67, 72, 67, 64, 60), durationMs = 210, gapMs = 15),
        ),
        MusicalTermEntry(
            id = "vivace",
            term = "Vivace",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 2,
            shortMeaning = "Lively, brisk and spirited (~156–176 BPM)",
            examNote = "Faster and more energetic than standard Allegro.",
        ),
        MusicalTermEntry(
            id = "presto",
            term = "Presto",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 2,
            shortMeaning = "Very fast (~168–200 BPM)",
            examNote = "High velocity tempo; feel larger hyperbeats (1 per bar).",
            demoEvents = noteSteps(listOf(60, 62, 64, 65, 67, 69, 71, 72), durationMs = 115, gapMs = 10),
        ),
        MusicalTermEntry(
            id = "prestissimo",
            term = "Prestissimo",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 4,
            shortMeaning = "As fast as possible",
            examNote = "Superlative of Presto; faster than any other Italian marking.",
        ),
        MusicalTermEntry(
            id = "accelerando",
            term = "Accelerando (accel.)",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Gradually getting faster",
            examNote = "Often cancelled later by 'a tempo'.",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60), 460, 20),
                ExpressiveNoteEvent(listOf(62), 360, 20),
                ExpressiveNoteEvent(listOf(64), 270, 15),
                ExpressiveNoteEvent(listOf(65), 190, 15),
                ExpressiveNoteEvent(listOf(67), 140, 10),
                ExpressiveNoteEvent(listOf(72), 380, 20),
            ),
        ),
        MusicalTermEntry(
            id = "ritardando",
            term = "Ritardando (rit.)",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Gradually getting slower",
            examNote = "Interchangeable with rallentando for exam meanings (unlike ritenuto).",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(72), 180, 15),
                ExpressiveNoteEvent(listOf(71), 240, 20),
                ExpressiveNoteEvent(listOf(69), 340, 25),
                ExpressiveNoteEvent(listOf(67), 460, 30),
                ExpressiveNoteEvent(listOf(64), 680, 30),
            ),
        ),
        MusicalTermEntry(
            id = "rallentando",
            term = "Rallentando (rall.)",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Gradually slowing down",
            examNote = "Do not confuse with 'ritenuto' (immediately held back).",
        ),
        MusicalTermEntry(
            id = "ritenuto",
            term = "Ritenuto (riten.)",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 3,
            shortMeaning = "Held back immediately (suddenly slower)",
            examNote = "Exam trap: ritardando is gradual; ritenuto is immediate.",
        ),
        MusicalTermEntry(
            id = "a_tempo",
            term = "A tempo",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 1,
            shortMeaning = "Return to the original speed",
            examNote = "Follows rit., rall., accel., or rubato passages.",
        ),
        MusicalTermEntry(
            id = "stringendo",
            term = "Stringendo",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 4,
            shortMeaning = "Quickening urgent speed (often with crescendo)",
            examNote = "Literally 'tightening/squeezing' the tempo forward.",
        ),
        MusicalTermEntry(
            id = "allargando",
            term = "Allargando",
            language = "Italian",
            category = TermCategory.Tempo,
            grade = 4,
            shortMeaning = "Broadening: getting slower and louder",
            examNote = "Frequent near grand romantic climaxes.",
        ),

        // Dynamics (12)
        MusicalTermEntry(
            id = "pianissimo",
            term = "Pianissimo (pp)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Very quiet / very soft",
            examNote = "Softer than piano (p).",
            symbolHint = "pp",
            demoEvents = noteSteps(listOf(60, 64, 67), durationMs = 360, gapMs = 20, gainScale = 0.25),
        ),
        MusicalTermEntry(
            id = "piano",
            term = "Piano (p)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Quiet / soft",
            examNote = "Fundamental Grade 1 dynamic level.",
            symbolHint = "p",
            demoEvents = noteSteps(listOf(60, 64, 67), durationMs = 360, gapMs = 20, gainScale = 0.45),
        ),
        MusicalTermEntry(
            id = "mezzo_piano",
            term = "Mezzo piano (mp)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Moderately quiet",
            examNote = "Softer than mf, louder than p.",
            symbolHint = "mp",
        ),
        MusicalTermEntry(
            id = "mezzo_forte",
            term = "Mezzo forte (mf)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Moderately loud",
            examNote = "Default conversational projection level.",
            symbolHint = "mf",
        ),
        MusicalTermEntry(
            id = "forte",
            term = "Forte (f)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Loud / strong",
            examNote = "Clear full tone without forcing.",
            symbolHint = "f",
            demoEvents = noteSteps(listOf(60, 64, 67), durationMs = 360, gapMs = 20, gainScale = 1.15),
        ),
        MusicalTermEntry(
            id = "fortissimo",
            term = "Fortissimo (ff)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Very loud",
            examNote = "Louder than f; paired opposite to pp.",
            symbolHint = "ff",
            demoEvents = noteSteps(listOf(60, 64, 67), durationMs = 360, gapMs = 20, gainScale = 1.35),
        ),
        MusicalTermEntry(
            id = "crescendo",
            term = "Crescendo (cresc.)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Gradually getting louder",
            examNote = "Also notated as an opening hairpin '<'.",
            symbolHint = "<",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60), 280, 15, 0.25),
                ExpressiveNoteEvent(listOf(62), 280, 15, 0.45),
                ExpressiveNoteEvent(listOf(64), 280, 15, 0.72),
                ExpressiveNoteEvent(listOf(65), 280, 15, 1.00),
                ExpressiveNoteEvent(listOf(67, 72), 520, 20, 1.35),
            ),
        ),
        MusicalTermEntry(
            id = "diminuendo",
            term = "Diminuendo (dim.)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 1,
            shortMeaning = "Gradually getting quieter",
            examNote = "Synonym: decrescendo (decresc.), closing hairpin '>'.",
            symbolHint = ">",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(72), 280, 15, 1.35),
                ExpressiveNoteEvent(listOf(71), 280, 15, 1.00),
                ExpressiveNoteEvent(listOf(69), 280, 15, 0.70),
                ExpressiveNoteEvent(listOf(67), 280, 15, 0.45),
                ExpressiveNoteEvent(listOf(64, 60), 560, 20, 0.22),
            ),
        ),
        MusicalTermEntry(
            id = "sforzando",
            term = "Sforzando (sfz)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 3,
            shortMeaning = "Sudden sharp, forced accent on one note/chord",
            examNote = "Applies immediately to a single chord or beat.",
            symbolHint = "sfz",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60), 280, 20, 0.45),
                ExpressiveNoteEvent(listOf(64), 280, 20, 0.45),
                ExpressiveNoteEvent(listOf(60, 64, 67, 72), 540, 20, 1.35),
                ExpressiveNoteEvent(listOf(64), 300, 20, 0.45),
            ),
        ),
        MusicalTermEntry(
            id = "fortepiano",
            term = "Forte-piano (fp)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 3,
            shortMeaning = "Loud on attack, then immediately soft",
            examNote = "Classic Haydn/Beethoven dramatic surprise effect.",
            symbolHint = "fp",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60, 64, 67), 160, 0, 1.35),
                ExpressiveNoteEvent(listOf(60, 64, 67), 650, 20, 0.30),
            ),
        ),
        MusicalTermEntry(
            id = "morendo",
            term = "Morendo",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 4,
            shortMeaning = "Dying away (softer and slower)",
            examNote = "Similar to perdendosi or smorzando at movement endings.",
        ),
        MusicalTermEntry(
            id = "smorzando",
            term = "Smorzando (smorz.)",
            language = "Italian",
            category = TermCategory.Dynamics,
            grade = 5,
            shortMeaning = "Dying away smoothly in volume and pace",
            examNote = "Common Grade 5 Italian score-reading question.",
        ),

        // Articulation (10)
        MusicalTermEntry(
            id = "staccato",
            term = "Staccato (stacc.)",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 1,
            shortMeaning = "Short, detached and crisp",
            examNote = "A dot placed above or below the note head.",
            symbolHint = "•",
            demoEvents = noteSteps(listOf(60, 62, 64, 65, 67), durationMs = 110, gapMs = 180, gainScale = 1.0),
        ),
        MusicalTermEntry(
            id = "staccatissimo",
            term = "Staccatissimo",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 3,
            shortMeaning = "Extremely short and detached",
            examNote = "Marked with a sharp wedge triangle above/below the notehead.",
            symbolHint = "▼",
            demoEvents = noteSteps(listOf(60, 64, 67, 72), durationMs = 65, gapMs = 220, gainScale = 1.15),
        ),
        MusicalTermEntry(
            id = "legato",
            term = "Legato",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 1,
            shortMeaning = "Smoothly connected without gaps",
            examNote = "Usually shown with a curved phrase slur over the notes.",
            symbolHint = "⌒",
            demoEvents = noteSteps(listOf(60, 62, 64, 65, 67), durationMs = 340, gapMs = 0, gainScale = 0.88),
        ),
        MusicalTermEntry(
            id = "tenuto",
            term = "Tenuto (ten.)",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 2,
            shortMeaning = "Held for its full written value with gentle weight",
            examNote = "Horizontal dash '-' over or under the notehead.",
            symbolHint = "—",
            demoEvents = noteSteps(listOf(60, 64, 67), durationMs = 560, gapMs = 5, gainScale = 1.0),
        ),
        MusicalTermEntry(
            id = "marcato",
            term = "Marcato (marc.)",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 3,
            shortMeaning = "Strongly marked and accented on every note",
            examNote = "Marked with a pointed housetop wedge '^'.",
            symbolHint = "^",
            demoEvents = noteSteps(listOf(60, 64, 67, 72), durationMs = 220, gapMs = 60, gainScale = 1.30),
        ),
        MusicalTermEntry(
            id = "accent",
            term = "Accent (>)",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 1,
            shortMeaning = "Emphasize the note attack stronger than neighbors",
            examNote = "Small horizontal wedge placed directly over or under notehead.",
            symbolHint = ">",
        ),
        MusicalTermEntry(
            id = "portato",
            term = "Portato / Mezzo-staccato",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 4,
            shortMeaning = "Softly separated pulses under a slur (tenuto + staccato)",
            examNote = "Slurred dots or dashes creating lyrical articulation.",
        ),
        MusicalTermEntry(
            id = "pizzicato",
            term = "Pizzicato (pizz.)",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 3,
            shortMeaning = "Plucked string rather than bowed",
            examNote = "Essential orchestral string direction; cancelled by 'arco'.",
        ),
        MusicalTermEntry(
            id = "arco",
            term = "Arco",
            language = "Italian",
            category = TermCategory.Articulation,
            grade = 3,
            shortMeaning = "Play with the bow again (after pizzicato)",
            examNote = "Restores standard string bowing.",
        ),
        MusicalTermEntry(
            id = "slur",
            term = "Slur vs. Tie",
            language = "Notation",
            category = TermCategory.Articulation,
            grade = 1,
            shortMeaning = "Slur connects DIFFERENT pitches smoothly; Tie joins SAME pitch",
            examNote = "Classic Grade 1 exam distinction between curved lines.",
            symbolHint = "⌒",
        ),

        // Expression (11)
        MusicalTermEntry(
            id = "dolce",
            term = "Dolce",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 2,
            shortMeaning = "Sweetly and gently",
            examNote = "Frequent lyrical character marking on melodies.",
            demoEvents = noteSteps(listOf(64, 67, 72, 71, 67), durationMs = 430, gapMs = 0, gainScale = 0.65),
        ),
        MusicalTermEntry(
            id = "cantabile",
            term = "Cantabile",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 1,
            shortMeaning = "In a singing style",
            examNote = "Shape the melody with vocal phrasing and sustained tone.",
        ),
        MusicalTermEntry(
            id = "espressivo",
            term = "Espressivo (espress.)",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 2,
            shortMeaning = "Expressively, with deep feeling",
            examNote = "Encourages shaped phrasing and subtle dynamic shading.",
        ),
        MusicalTermEntry(
            id = "leggiero",
            term = "Leggiero",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 3,
            shortMeaning = "Lightly and delicately",
            examNote = "Clean finger clarity without heavy arm weight.",
        ),
        MusicalTermEntry(
            id = "maestoso",
            term = "Maestoso",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 2,
            shortMeaning = "Majestically, dignified and noble",
            examNote = "Often combines bold dotted rhythms and broad tone.",
        ),
        MusicalTermEntry(
            id = "pesante",
            term = "Pesante",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 4,
            shortMeaning = "Heavy and weighty",
            examNote = "Opposite of leggiero.",
        ),
        MusicalTermEntry(
            id = "con_brio",
            term = "Con brio",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 3,
            shortMeaning = "With vigor, sparkle and spirit",
            examNote = "Famous Beethoven marking ('Allegro con brio').",
        ),
        MusicalTermEntry(
            id = "agitato",
            term = "Agitato",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 3,
            shortMeaning = "Agitated, restless and urgent",
            examNote = "Pairs often with Minor keys or syncopated accompaniments.",
        ),
        MusicalTermEntry(
            id = "tranquillo",
            term = "Tranquillo",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 2,
            shortMeaning = "Calmly, peacefully",
            examNote = "Lower urgency; smooth phrase endings.",
        ),
        MusicalTermEntry(
            id = "animato",
            term = "Animato",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 3,
            shortMeaning = "Animated, lively",
            examNote = "Also implies slightly pressing energy forward.",
        ),
        MusicalTermEntry(
            id = "subito",
            term = "Subito (sub.)",
            language = "Italian",
            category = TermCategory.Expression,
            grade = 3,
            shortMeaning = "Suddenly (e.g., subito piano)",
            examNote = "Immediate contrast without transition.",
        ),

        // Ornaments (8)
        MusicalTermEntry(
            id = "trill",
            term = "Trill (tr)",
            language = "Ornament",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Rapid alternation between principal note and step above",
            examNote = "Baroque trills often begin on upper auxiliary; Romantic on main note.",
            symbolHint = "tr",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(64), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(65), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(64), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(65), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(64), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(65), 85, 0, 0.95),
                ExpressiveNoteEvent(listOf(64), 480, 20, 0.95),
            ),
        ),
        MusicalTermEntry(
            id = "upper_mordent",
            term = "Upper Mordent",
            language = "Ornament",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Fast three-note figure: main note → upper note → main note",
            examNote = "Short squiggle WITHOUT a vertical slash.",
            symbolHint = "∿",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(67), 90, 0, 1.0),
                ExpressiveNoteEvent(listOf(69), 90, 0, 0.95),
                ExpressiveNoteEvent(listOf(67), 560, 20, 0.98),
            ),
        ),
        MusicalTermEntry(
            id = "lower_mordent",
            term = "Lower Mordent",
            language = "Ornament",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Fast three-note figure: main note → lower note → main note",
            examNote = "Short squiggle WITH a vertical slash down through it.",
            symbolHint = "∿|",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(67), 90, 0, 1.0),
                ExpressiveNoteEvent(listOf(66), 90, 0, 0.95),
                ExpressiveNoteEvent(listOf(67), 560, 20, 0.98),
            ),
        ),
        MusicalTermEntry(
            id = "turn",
            term = "Turn (Gruppetto)",
            language = "Ornament",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "4-note figure: upper → main → lower → main",
            examNote = "Horizontal S-curve above the note or between two notes.",
            symbolHint = "∽",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(69), 130, 0, 0.95),
                ExpressiveNoteEvent(listOf(67), 130, 0, 0.95),
                ExpressiveNoteEvent(listOf(65), 130, 0, 0.95),
                ExpressiveNoteEvent(listOf(67), 520, 20, 1.0),
            ),
        ),
        MusicalTermEntry(
            id = "appoggiatura",
            term = "Appoggiatura",
            language = "Italian",
            category = TermCategory.Ornaments,
            grade = 5,
            shortMeaning = "'Leaning' grace note without slash — takes half the main note value ON beat",
            examNote = "Always clashes expressively on the beat before resolving.",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(69), 340, 0, 1.05),
                ExpressiveNoteEvent(listOf(67), 380, 20, 0.85),
            ),
        ),
        MusicalTermEntry(
            id = "acciaccatura",
            term = "Acciaccatura (Crushed Note)",
            language = "Italian",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Small grace note WITH diagonal slash — played as fast as possible",
            examNote = "'Crushed' quickly into the principal note.",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(66), 55, 0, 0.90),
                ExpressiveNoteEvent(listOf(67), 600, 20, 1.05),
            ),
        ),
        MusicalTermEntry(
            id = "glissando",
            term = "Glissando (gliss.)",
            language = "Italian",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Rapid continuous slide across notes between two pitches",
            examNote = "Shown by a wavy or straight diagonal line connecting noteheads.",
        ),
        MusicalTermEntry(
            id = "arpeggiando",
            term = "Arpeggiando (Spread Chord)",
            language = "Italian",
            category = TermCategory.Ornaments,
            grade = 4,
            shortMeaning = "Roll the chord notes quickly from bottom to top",
            examNote = "Vertical wavy line beside a chord.",
            symbolHint = "⌇",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60), 95, 0, 0.95),
                ExpressiveNoteEvent(listOf(64), 95, 0, 0.95),
                ExpressiveNoteEvent(listOf(67), 95, 0, 0.95),
                ExpressiveNoteEvent(listOf(72), 540, 20, 1.0),
            ),
        ),

        // Form & Signs (7)
        MusicalTermEntry(
            id = "da_capo",
            term = "Da Capo (D.C. al Fine)",
            language = "Italian",
            category = TermCategory.Form,
            grade = 1,
            shortMeaning = "Return to the very beginning ('the head') and stop at Fine",
            examNote = "Grade 1 roadmap staple; compare with Dal Segno (D.S.).",
        ),
        MusicalTermEntry(
            id = "dal_segno",
            term = "Dal Segno (D.S. al Coda)",
            language = "Italian",
            category = TermCategory.Form,
            grade = 2,
            shortMeaning = "Jump back to the Segno sign (𝄋) then follow Coda jump",
            examNote = "Segno is distinct from Da Capo (beginning).",
            symbolHint = "𝄋",
        ),
        MusicalTermEntry(
            id = "fermata",
            term = "Fermata (Pause)",
            language = "Italian",
            category = TermCategory.Form,
            grade = 1,
            shortMeaning = "Hold the note or rest longer than its normal beat value",
            examNote = "Eye-shaped arc with dot underneath.",
            symbolHint = "𝄐",
            demoEvents = listOf(
                ExpressiveNoteEvent(listOf(60), 260, 20, 0.9),
                ExpressiveNoteEvent(listOf(64), 260, 20, 0.9),
                ExpressiveNoteEvent(listOf(67), 1150, 20, 1.0),
            ),
        ),
        MusicalTermEntry(
            id = "fine",
            term = "Fine",
            language = "Italian",
            category = TermCategory.Form,
            grade = 1,
            shortMeaning = "The end (where playback stops after D.C. or D.S.)",
            examNote = "Ignored on the very first pass; obeyed after the repeat.",
        ),
        MusicalTermEntry(
            id = "simile",
            term = "Simile (sim.)",
            language = "Italian",
            category = TermCategory.Form,
            grade = 3,
            shortMeaning = "Continue performing in the same manner",
            examNote = "Saves printing repetitive pedalling, staccato, or articulation marks.",
        ),
        MusicalTermEntry(
            id = "attacca",
            term = "Attacca",
            language = "Italian",
            category = TermCategory.Form,
            grade = 5,
            shortMeaning = "Proceed straight into the next movement without a break",
            examNote = "Found at the final barline before a continuous transition.",
        ),
        MusicalTermEntry(
            id = "tacet",
            term = "Tacet",
            language = "Latin",
            category = TermCategory.Form,
            grade = 5,
            shortMeaning = "'Silent' — player does not perform during that movement/section",
            examNote = "Standard orchestral & chamber part instruction.",
        ),
    )

    fun termById(id: String): MusicalTermEntry =
        allTerms.firstOrNull { it.id == id } ?: allTerms.first()

    fun search(
        query: String,
        category: TermCategory? = null,
        maxGrade: Int = 5,
    ): List<MusicalTermEntry> {
        val safeGrade = maxGrade.coerceIn(1, 5)
        val cleanQuery = LearnerProfileSanitizer.sanitizeSearchQuery(query).lowercase()
        return allTerms.filter { entry ->
            entry.grade <= safeGrade &&
                (category == null || entry.category == category) &&
                (
                    cleanQuery.isEmpty() ||
                        entry.term.lowercase().contains(cleanQuery) ||
                        entry.shortMeaning.lowercase().contains(cleanQuery) ||
                        entry.category.label.lowercase().contains(cleanQuery)
                    )
        }
    }

    fun buildFlashcardDeck(
        maxGrade: Int = 5,
        count: Int = 10,
        seed: Int = 0,
    ): List<TermQuizQuestion> {
        val safeGrade = maxGrade.coerceIn(1, 5)
        val safeSeed = seed.coerceAtLeast(0)
        val pool = allTerms.filter { it.grade <= safeGrade }.ifEmpty { allTerms }
        val safeCount = count.coerceIn(1, pool.size)
        val step = 3
        val selected = (0 until safeCount).map { idx ->
            pool[(idx * step + safeSeed) % pool.size]
        }.distinctBy { it.id }.let { unique ->
            if (unique.size < safeCount) {
                (unique + pool.filter { cand -> unique.none { it.id == cand.id } }).take(safeCount)
            } else {
                unique
            }
        }
        return selected.mapIndexed { qIdx, entry ->
            val distractors = allTerms
                .filter { it.id != entry.id && it.shortMeaning != entry.shortMeaning }
                .sortedBy { if (it.category == entry.category) 0 else 1 }
                .let { ordered ->
                    val offset = (qIdx + safeSeed) % ordered.size.coerceAtLeast(1)
                    ordered.indices.map { k -> ordered[(k + offset) % ordered.size] }
                }
                .map { it.shortMeaning }
                .distinct()
                .take(3)
            val combined = (listOf(entry.shortMeaning) + distractors).distinct()
            val shift = (qIdx + safeSeed) % combined.size
            val rotated = combined.indices.map { i -> combined[(i + shift) % combined.size] }
            TermQuizQuestion(
                index = qIdx,
                termEntry = entry,
                choices = rotated,
                correctChoice = entry.shortMeaning,
            )
        }
    }
}
