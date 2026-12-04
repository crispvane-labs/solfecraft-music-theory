package au.curatedtech.musictheorymaster.model

enum class MusicalFormAccent {
    Primary,
    Secondary,
    Gold,
    Emerald,
}

data class FormSectionBlock(
    val label: String,
    val keyArea: String,
    val measureSpan: Int,
    val cadence: String,
    val accent: MusicalFormAccent,
    val chordMidi: List<Int>,
)

data class MusicalFormSpec(
    val id: String,
    val title: String,
    val era: String,
    val summary: String,
    val sections: List<FormSectionBlock>,
    val blueprintChords: List<List<Int>>,
) {
    val totalBars: Int
        get() = sections.sumOf { it.measureSpan }
}

data class FormQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val previewChords: List<List<Int>>,
)

object MusicalFormCatalog {

    val forms: List<MusicalFormSpec> = listOf(
        MusicalFormSpec(
            id = "form_binary",
            title = "Simple Binary (A – B)",
            era = "Baroque Suite / Dance",
            summary = "Two repeated halves (||: A :||: B :||). Part A modulates to V (or III in minor); Part B begins in the secondary key and returns cleanly to I.",
            sections = listOf(
                FormSectionBlock("A", "I → V", 8, "HC / PAC in V", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("B", "V → I", 8, "PAC in I", MusicalFormAccent.Secondary, listOf(62, 66, 69, 74)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(62, 66, 69, 74),
                listOf(67, 71, 74, 79),
                listOf(60, 64, 67, 72),
            ),
        ),
        MusicalFormSpec(
            id = "form_rounded_binary",
            title = "Rounded Binary (A – B – A')",
            era = "Baroque / Early Classical",
            summary = "B contains a digression followed by a shortened tonic return of the A opening motif (||: A :||: B + A' :||), foreshadowing Sonata form.",
            sections = listOf(
                FormSectionBlock("A", "I → V", 8, "PAC in V", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("B", "V / vi → V7", 4, "HC on V", MusicalFormAccent.Gold, listOf(57, 64, 69, 72)),
                FormSectionBlock("A'", "I", 4, "PAC in I", MusicalFormAccent.Emerald, listOf(60, 64, 67, 72)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(55, 62, 67, 71),
                listOf(57, 64, 69, 72),
                listOf(55, 65, 71, 74),
                listOf(60, 64, 67, 72),
            ),
        ),
        MusicalFormSpec(
            id = "form_ternary",
            title = "Ternary (A – B – A)",
            era = "Minuet & Trio / Romantic",
            summary = "Three self-contained sections. Both outer A sections close completely on I (PAC), framing a contrasting central B episode in a new key/texture.",
            sections = listOf(
                FormSectionBlock("A", "I", 8, "PAC in I", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("B", "IV / vi", 8, "Closed in contrast", MusicalFormAccent.Gold, listOf(53, 60, 65, 69)),
                FormSectionBlock("A", "I", 8, "PAC in I", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(53, 60, 65, 69),
                listOf(55, 62, 67, 71),
                listOf(60, 64, 67, 72),
            ),
        ),
        MusicalFormSpec(
            id = "form_rondo",
            title = "Five-Part Rondo (A – B – A – C – A)",
            era = "Classical Finale",
            summary = "A recurring principal refrain (A) in the tonic alternates with contrasting episodes (B in V, C in vi/iv) before a final tonic refrain.",
            sections = listOf(
                FormSectionBlock("A", "I", 4, "PAC", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("B", "V", 4, "PAC in V", MusicalFormAccent.Secondary, listOf(55, 59, 62, 67)),
                FormSectionBlock("A", "I", 4, "PAC", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("C", "vi", 4, "HC", MusicalFormAccent.Gold, listOf(57, 60, 64, 69)),
                FormSectionBlock("A", "I", 4, "PAC", MusicalFormAccent.Emerald, listOf(60, 64, 67, 72)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(55, 59, 62, 67),
                listOf(60, 64, 67, 72),
                listOf(57, 60, 64, 69),
                listOf(60, 64, 67, 72),
            ),
        ),
        MusicalFormSpec(
            id = "form_sonata",
            title = "Sonata-Allegro (Exp – Dev – Recap)",
            era = "Classical First Movement",
            summary = "Exposition presents Theme 1 (I) and Theme 2 (V). Development fragments motifs through distant keys. Recapitulation resolves Theme 2 into the tonic (I).",
            sections = listOf(
                FormSectionBlock("Exposition", "I → V", 8, "PAC in V", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("Development", "Modulatory", 6, "V7 / HC", MusicalFormAccent.Gold, listOf(58, 62, 65, 68)),
                FormSectionBlock("Recap", "I → I", 8, "PAC in I", MusicalFormAccent.Emerald, listOf(60, 64, 67, 72)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(55, 59, 62, 67),
                listOf(57, 61, 64, 69),
                listOf(55, 65, 71, 74),
                listOf(60, 64, 67, 72),
            ),
        ),
        MusicalFormSpec(
            id = "form_variations",
            title = "Theme & Variations (A – A1 – A2 – A3)",
            era = "Baroque / Classical / Romantic",
            summary = "A self-contained theme states a fixed harmonic and bar structure, followed by successive variations altering rhythm, texture, accompaniment, or mode.",
            sections = listOf(
                FormSectionBlock("Theme", "I", 4, "PAC", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("Var. 1", "I (Figured)", 4, "PAC", MusicalFormAccent.Secondary, listOf(60, 64, 67, 76)),
                FormSectionBlock("Var. 2", "i (Minore)", 4, "PAC in i", MusicalFormAccent.Gold, listOf(60, 63, 67, 72)),
                FormSectionBlock("Var. 3", "I (Finale)", 4, "PAC", MusicalFormAccent.Emerald, listOf(60, 64, 67, 79)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(60, 64, 67, 76),
                listOf(60, 63, 67, 72),
                listOf(60, 64, 67, 79),
            ),
        ),
        MusicalFormSpec(
            id = "form_blues",
            title = "12-Bar Blues (I7 – IV7 – V7)",
            era = "Blues & Jazz Standard",
            summary = "Three 4-bar phrases (A-A-B call and response) built over I7 (bars 1–4), IV7 → I7 (bars 5–8), and V7 → IV7 → I7 turnaround (bars 9–12).",
            sections = listOf(
                FormSectionBlock("Bars 1–4", "I7", 4, "Question", MusicalFormAccent.Primary, listOf(48, 55, 58, 64)),
                FormSectionBlock("Bars 5–8", "IV7 → I7", 4, "Call", MusicalFormAccent.Secondary, listOf(53, 57, 60, 63)),
                FormSectionBlock("Bars 9–12", "V7→IV7→I7", 4, "Turnaround", MusicalFormAccent.Gold, listOf(55, 59, 62, 65)),
            ),
            blueprintChords = listOf(
                listOf(48, 55, 58, 64),
                listOf(53, 57, 60, 63),
                listOf(48, 55, 58, 64),
                listOf(55, 59, 62, 65),
                listOf(53, 57, 60, 63),
                listOf(48, 55, 58, 64),
            ),
        ),
        MusicalFormSpec(
            id = "form_period_sentence",
            title = "Parallel Period vs. Sentence (8 Bars)",
            era = "Phrase Architecture",
            summary = "A Period pairs an Antecedent (HC/IAC) with a stronger Consequent (PAC). A Sentence follows Presentation (2+2 basic idea) → Continuation (fragmentation + 4-bar cadence).",
            sections = listOf(
                FormSectionBlock("Antecedent / Basic Idea", "I → V", 4, "HC / IAC", MusicalFormAccent.Primary, listOf(60, 64, 67, 72)),
                FormSectionBlock("Consequent / Continuation", "V → I", 4, "PAC", MusicalFormAccent.Emerald, listOf(55, 65, 71, 74)),
            ),
            blueprintChords = listOf(
                listOf(60, 64, 67, 72),
                listOf(55, 59, 62, 67),
                listOf(60, 64, 67, 72),
                listOf(55, 65, 71, 74),
                listOf(60, 64, 67, 72),
            ),
        ),
    )

    val quizQuestions: List<FormQuizQuestion> = listOf(
        FormQuizQuestion(
            id = "fq_sonata_recap",
            prompt = "In classical Sonata-Allegro form, how does the Recapitulation resolve the tonal tension of the Exposition's second theme?",
            options = listOf(
                "By restating the second theme in the tonic key (I)",
                "By modulating the second theme further sharp to V/V",
                "By omitting the first theme entirely",
                "By ending on a half cadence before a Coda",
            ),
            correctIndex = 0,
            explanation = "Sonata principle: themes first heard in a contrasting key (V or III) return in the tonic (I) during the Recapitulation.",
            previewChords = listOf(listOf(60, 64, 67), listOf(55, 59, 62), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_rounded_vs_ternary",
            prompt = "What distinguishes Rounded Binary (A – B – A') from full Ternary (A – B – A)?",
            options = listOf(
                "In Rounded Binary, B and A' share the second repeat and A ends harmonically open (or on V)",
                "Ternary has only two repeated sections",
                "Rounded Binary never brings back the opening motif",
                "Ternary must stay in one key throughout B",
            ),
            correctIndex = 0,
            explanation = "Rounded Binary encloses B+A' inside a single structural half (||: A :||: B A' :||), whereas Ternary features three independent closed sections.",
            previewChords = listOf(listOf(60, 64, 67), listOf(57, 60, 64), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_period_cadence",
            prompt = "An 8-bar Parallel Period consists of two 4-bar phrases beginning similarly. What cadence pair defines a Period?",
            options = listOf(
                "Antecedent closes with a weaker cadence (HC/IAC); Consequent closes with PAC",
                "Antecedent closes with PAC; Consequent ends on a deceptive cadence",
                "Both phrases must end with half cadences",
                "Antecedent has no cadence; Consequent modulates to IV",
            ),
            correctIndex = 0,
            explanation = "A Period creates an antecedent-consequent question/answer balance through cadence strength: weaker (HC or IAC) followed by conclusive PAC.",
            previewChords = listOf(listOf(60, 64, 67), listOf(55, 59, 62), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_sentence_structure",
            prompt = "How is an 8-bar Classical Sentence partitioned by bar lengths?",
            options = listOf(
                "2 + 2 (Presentation) followed by 4 (Continuation + Cadence)",
                "4 + 4 antecedent and consequent phrases",
                "3 + 3 + 2 asymmetric dance meter",
                "1 + 1 + 6 drone extension",
            ),
            correctIndex = 0,
            explanation = "A Sentence states a 2-bar basic idea, repeats/varies it for 2 bars (Presentation), then drives forward via fragmentation for 4 bars (Continuation).",
            previewChords = listOf(listOf(60, 64, 67), listOf(62, 65, 69), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_rondo_plan",
            prompt = "Which layout represents a standard Five-Part Classical Rondo?",
            options = listOf("A – B – A – C – A", "A – A – B – B – C", "A – B – C – D – E", "A – B – C – B – A"),
            correctIndex = 0,
            explanation = "A Five-Part Rondo alternates a tonic refrain (A) with two distinct contrasting episodes (B and C): A–B–A–C–A.",
            previewChords = listOf(listOf(60, 64, 67), listOf(55, 59, 62), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_minor_exposition",
            prompt = "When a Sonata Exposition is in C Minor (i), which contrasting key does classical style most commonly target for Theme 2?",
            options = listOf(
                "E♭ Major (III, relative major)",
                "F# Major (#IV)",
                "C# Minor (#i)",
                "A Major (VI#)",
            ),
            correctIndex = 0,
            explanation = "Minor-key Expositions classically modulate to the relative major (III) or minor dominant (v).",
            previewChords = listOf(listOf(60, 63, 67), listOf(63, 67, 70)),
        ),
        FormQuizQuestion(
            id = "fq_retransition",
            prompt = "In Sonata or Rounded Binary form, what chord typically stands on the 'standing on the dominant' right before the Recapitulation?",
            options = listOf(
                "Dominant seventh (V7) of the home tonic",
                "Tonic six-four without resolution",
                "Submediant minor (vi)",
                "Neapolitan sixth in the remote key",
            ),
            correctIndex = 0,
            explanation = "The retransition locks onto the home key's dominant (V or V7) to create irresistible harmonic expectation for the tonic return.",
            previewChords = listOf(listOf(55, 59, 62, 65), listOf(60, 64, 67)),
        ),
        FormQuizQuestion(
            id = "fq_variation_minore",
            prompt = "What does the traditional label 'Minore' signify inside a Theme & Variations movement?",
            options = listOf(
                "A variation shifted from major to parallel minor (or vice versa)",
                "Playing only the bass line tacet",
                "Cutting the phrase length in half",
                "Doubling the tempo into a presto coda",
            ),
            correctIndex = 0,
            explanation = "Modal shift to the parallel minor ('minore') provides dramatic contrast while keeping the underlying harmonic framework intact.",
            previewChords = listOf(listOf(60, 64, 67), listOf(60, 63, 67)),
        ),
        FormQuizQuestion(
            id = "fq_blues_turnaround",
            prompt = "In a standard 12-bar blues in Major, which chords drive bars 9–10 before returning to I7?",
            options = listOf("V7 in bar 9 → IV7 in bar 10", "iii7 in bar 9 → vi7 in bar 10", "I7 in bar 9 → I7 in bar 10", "ii7 in bar 9 → bVI7 in bar 10"),
            correctIndex = 0,
            explanation = "Classic 12-bar blues cadence peaks at V7 (bar 9), steps down to IV7 (bar 10), and settles back onto I7 (bar 11–12).",
            previewChords = listOf(listOf(55, 59, 62, 65), listOf(53, 57, 60, 63), listOf(48, 55, 58, 64)),
        ),
        FormQuizQuestion(
            id = "fq_baroque_binary_key",
            prompt = "At the end of Part A in a Major-key Baroque Simple Binary dance suite, which cadence is most typical?",
            options = listOf(
                "Modulated PAC in the dominant key (V)",
                "Unmodulated PAC in IV",
                "Plagal cadence in bII",
                "Phrygian cadence in vi",
            ),
            correctIndex = 0,
            explanation = "Major Baroque binary movements drive Part A to establish the dominant (V) with a double-bar repeat before Part B journeys back to I.",
            previewChords = listOf(listOf(60, 64, 67), listOf(62, 66, 69), listOf(55, 59, 62, 67)),
        ),
    )
}
