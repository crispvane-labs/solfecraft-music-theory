package au.curatedtech.musictheorymaster.model

enum class InstrumentFamily(val label: String) {
    All("All"),
    Woodwinds("Woodwinds"),
    Brass("Brass"),
    Strings("Strings"),
    Voices("Voices"),
}

data class OrchestralInstrumentSpec(
    val id: String,
    val name: String,
    val family: InstrumentFamily,
    val clefLabel: String,
    val transpositionLabel: String,
    val soundingOffsetSemitones: Int,
    val concertLowMidi: Int,
    val concertHighMidi: Int,
    val sweetSpotLowMidi: Int,
    val sweetSpotHighMidi: Int,
    val orchestrationTip: String,
) {
    val writtenLowMidi: Int
        get() = (concertLowMidi - soundingOffsetSemitones).coerceIn(21, 108)

    val writtenHighMidi: Int
        get() = (concertHighMidi - soundingOffsetSemitones).coerceIn(21, 108)
}

data class ScoreReadingQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val auditionMidis: List<Int>,
)

object OrchestralInstrumentCatalog {

    val instruments: List<OrchestralInstrumentSpec> = listOf(
        // Woodwinds
        OrchestralInstrumentSpec(
            id = "inst_piccolo",
            name = "Piccolo",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Treble (8va)",
            transpositionLabel = "Sounds 8va (+12 st)",
            soundingOffsetSemitones = 12,
            concertLowMidi = 74, // D5
            concertHighMidi = 108, // C8
            sweetSpotLowMidi = 79, // G5
            sweetSpotHighMidi = 103, // G7
            orchestrationTip = "Notated an octave lower than concert pitch. Below written G4 sounds breathy; upper octave cuts cleanly over full brass.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_flute",
            name = "Concert Flute",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Treble",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 60, // C4
            concertHighMidi = 96, // C7
            sweetSpotLowMidi = 67, // G4
            sweetSpotHighMidi = 91, // G6
            orchestrationTip = "Low C4–F4 is warm and intimate (easily covered by strings); brilliant above A5.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_oboe",
            name = "Oboe",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Treble",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 58, // Bb3
            concertHighMidi = 91, // G6
            sweetSpotLowMidi = 65, // F4
            sweetSpotHighMidi = 84, // C6
            orchestrationTip = "Penetrating conical double-reed timbre; the orchestral tuning A4 (440 Hz) soloist.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_bb_clarinet",
            name = "B♭ Clarinet",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Treble",
            transpositionLabel = "In B♭ (-2 st)",
            soundingOffsetSemitones = -2,
            concertLowMidi = 50, // D3 (written E3)
            concertHighMidi = 89, // F6 (written G6)
            sweetSpotLowMidi = 53, // F3
            sweetSpotHighMidi = 84, // C6
            orchestrationTip = "Rich chalumeau low register blends into cellos; written score sits a major 2nd higher than concert pitch.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_alto_sax",
            name = "E♭ Alto Saxophone",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Treble",
            transpositionLabel = "In E♭ (-9 st)",
            soundingOffsetSemitones = -9,
            concertLowMidi = 49, // Db3 (written Bb3)
            concertHighMidi = 80, // Ab5 (written F6)
            sweetSpotLowMidi = 53, // F3
            sweetSpotHighMidi = 75, // Eb5
            orchestrationTip = "Sounds a major 6th lower than written (add 3 sharps / subtract 3 flats relative to concert key).",
        ),
        OrchestralInstrumentSpec(
            id = "inst_bassoon",
            name = "Bassoon",
            family = InstrumentFamily.Woodwinds,
            clefLabel = "Bass / Tenor",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 34, // Bb1
            concertHighMidi = 74, // D5
            sweetSpotLowMidi = 41, // F2
            sweetSpotHighMidi = 67, // G4
            orchestrationTip = "Uses Bass clef primarily and Tenor clef above F4; doubles cellos or Horn bass lines seamlessly.",
        ),
        // Brass
        OrchestralInstrumentSpec(
            id = "inst_horn_f",
            name = "F French Horn",
            family = InstrumentFamily.Brass,
            clefLabel = "Treble",
            transpositionLabel = "In F (-7 st)",
            soundingOffsetSemitones = -7,
            concertLowMidi = 35, // B1 (written F#2)
            concertHighMidi = 77, // F5 (written C6)
            sweetSpotLowMidi = 53, // F3
            sweetSpotHighMidi = 70, // Bb4
            orchestrationTip = "Sounds a perfect 5th lower than written; bridges woodwinds and brass effortlessly.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_bb_trumpet",
            name = "B♭ Trumpet",
            family = InstrumentFamily.Brass,
            clefLabel = "Treble",
            transpositionLabel = "In B♭ (-2 st)",
            soundingOffsetSemitones = -2,
            concertLowMidi = 52, // E3 (written F#3)
            concertHighMidi = 82, // Bb5 (written C6)
            sweetSpotLowMidi = 58, // Bb3
            sweetSpotHighMidi = 77, // F5
            orchestrationTip = "Articulate heroics in middle-high range; avoid muddy unison clustering below C4.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_tenor_trombone",
            name = "Tenor Trombone",
            family = InstrumentFamily.Brass,
            clefLabel = "Bass / Tenor",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 40, // E2
            concertHighMidi = 70, // Bb4
            sweetSpotLowMidi = 46, // Bb2
            sweetSpotHighMidi = 65, // F4
            orchestrationTip = "Seven slide positions allow pure microtonal intonation; uses Tenor or Alto clef in symphonic scores.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_tuba",
            name = "Bass Tuba",
            family = InstrumentFamily.Brass,
            clefLabel = "Bass",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 26, // D1
            concertHighMidi = 65, // F4
            sweetSpotLowMidi = 29, // F1
            sweetSpotHighMidi = 58, // Bb3
            orchestrationTip = "Notated at concert pitch regardless of CC/BB♭/F tuba tubing; anchors orchestral brass chords.",
        ),
        // Strings
        OrchestralInstrumentSpec(
            id = "inst_violin",
            name = "Violin",
            family = InstrumentFamily.Strings,
            clefLabel = "Treble",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 55, // G3
            concertHighMidi = 100, // E7
            sweetSpotLowMidi = 55, // G3
            sweetSpotHighMidi = 88, // E6
            orchestrationTip = "Open strings G3–D4–A4–E5 resonate brightest; double stops work best in 3rds, 6ths, and octaves.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_viola",
            name = "Viola",
            family = InstrumentFamily.Strings,
            clefLabel = "Alto (C3)",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 48, // C3
            concertHighMidi = 88, // E6
            sweetSpotLowMidi = 48, // C3
            sweetSpotHighMidi = 81, // A5
            orchestrationTip = "Middle line in Alto Clef equals C4; switches to Treble clef for extended high passages.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_cello",
            name = "Violoncello (Cello)",
            family = InstrumentFamily.Strings,
            clefLabel = "Bass / Tenor / Treble",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 36, // C2
            concertHighMidi = 81, // A5
            sweetSpotLowMidi = 36, // C2
            sweetSpotHighMidi = 67, // G4
            orchestrationTip = "Rich tenor singing register on the A3 string; Bass clef for foundational lines, Tenor clef above G3.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_double_bass",
            name = "Double Bass",
            family = InstrumentFamily.Strings,
            clefLabel = "Bass (8vb)",
            transpositionLabel = "Sounds 8vb (-12 st)",
            soundingOffsetSemitones = -12,
            concertLowMidi = 28, // E1 (written E2)
            concertHighMidi = 55, // G3 (written G4)
            sweetSpotLowMidi = 33, // A1
            sweetSpotHighMidi = 50, // D3
            orchestrationTip = "Sounds one octave lower than notated to minimize ledger lines; doubles cello an octave below.",
        ),
        // Voices
        OrchestralInstrumentSpec(
            id = "inst_soprano_voice",
            name = "Soprano Voice",
            family = InstrumentFamily.Voices,
            clefLabel = "Treble",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 60, // C4
            concertHighMidi = 84, // C6
            sweetSpotLowMidi = 64, // E4
            sweetSpotHighMidi = 79, // G5
            orchestrationTip = "Keep choral soprano melody between F4 and F5 for effortless vowel clarity and minimal fatigue.",
        ),
        OrchestralInstrumentSpec(
            id = "inst_bass_voice",
            name = "Bass Voice",
            family = InstrumentFamily.Voices,
            clefLabel = "Bass",
            transpositionLabel = "Concert C (0 st)",
            soundingOffsetSemitones = 0,
            concertLowMidi = 40, // E2
            concertHighMidi = 64, // E4
            sweetSpotLowMidi = 43, // G2
            sweetSpotHighMidi = 60, // C4
            orchestrationTip = "Keep SATB choral basses anchored between G2 and C4; cross into Tenor register only sparingly.",
        ),
    )

    fun writtenToConcert(writtenMidi: Int, soundingOffsetSemitones: Int): Int =
        writtenMidi + soundingOffsetSemitones

    fun concertToWritten(concertMidi: Int, soundingOffsetSemitones: Int): Int =
        concertMidi - soundingOffsetSemitones

    val scoreReadingQuestions: List<ScoreReadingQuizQuestion> = listOf(
        ScoreReadingQuizQuestion(
            id = "sr_horn_f",
            prompt = "A French Horn in F sees written C5 in its part. What concert pitch actually sounds?",
            options = listOf("F4 (a perfect 5th lower)", "G5 (a perfect 5th higher)", "B♭4 (a major 2nd lower)", "C5 (concert unison)"),
            correctIndex = 0,
            explanation = "Horn in F sounds a perfect 5th (-7 semitones) below written notation: C5 → F4.",
            auditionMidis = listOf(72, 65),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_bb_clarinet",
            prompt = "Concert A4 (440 Hz) needs to be scored for B♭ Clarinet. What written note should you place on the clarinet part?",
            options = listOf("B4 (a major 2nd higher)", "G4 (a major 2nd lower)", "F♯5 (a major 6th higher)", "A4 (concert pitch)"),
            correctIndex = 0,
            explanation = "B♭ instruments sound a major 2nd lower than written, so to sound concert A4 you must write B4 (+2 semitones).",
            auditionMidis = listOf(69, 71),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_alto_sax",
            prompt = "An E♭ Alto Saxophone reads written G4. Which concert pitch sounds?",
            options = listOf("B♭3 (a major 6th lower)", "E5 (a major 6th higher)", "F4 (a major 2nd lower)", "G3 (an octave lower)"),
            correctIndex = 0,
            explanation = "Alto Saxophone sounds a major 6th (-9 semitones) lower than written: G4 minus 9 semitones = B♭3.",
            auditionMidis = listOf(67, 58),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_piccolo_8va",
            prompt = "A Piccolo plays written C5. Where does the pitch actually sound?",
            options = listOf("C6 (one octave higher than written)", "C4 (one octave lower)", "C5 (exact concert pitch)", "G5 (a fifth higher)"),
            correctIndex = 0,
            explanation = "Piccolo is an octave-transposing instrument (+12 semitones), sounding an octave above the treble staff.",
            auditionMidis = listOf(72, 84),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_double_bass",
            prompt = "If Bassoon and Double Bass both play written C3 on the bass staff, what happens harmonically?",
            options = listOf(
                "Double Bass sounds C2, reinforcing Bassoon an octave lower",
                "Both sound exact unison C3",
                "Double Bass sounds C4 above Bassoon",
                "Double Bass transposes down to F2",
            ),
            correctIndex = 0,
            explanation = "Double Bass sounds an octave (-12 st) below written pitch; pairing written unisons creates rich octave doubling.",
            auditionMidis = listOf(48, 36),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_viola_clef",
            prompt = "In orchestral full scores, which clef places middle C4 squarely on the 3rd (middle) staff line for the Viola?",
            options = listOf("Alto Clef (C3)", "Tenor Clef (C4)", "Bass Clef (F4)", "Treble Clef (G2)"),
            correctIndex = 0,
            explanation = "The C-clef centered on the middle line is Alto Clef — ideal for the Viola's C3–E6 range.",
            auditionMidis = listOf(48, 60, 69),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_cello_open",
            prompt = "What is the lowest sounding pitch on a standard 4-string Violoncello (Cello)?",
            options = listOf("C2 (two ledger lines below Bass staff)", "E1", "G3", "C3"),
            correctIndex = 0,
            explanation = "Cello open strings from bottom to top are C2 – G2 – D3 – A3.",
            auditionMidis = listOf(36, 43, 50, 57),
        ),
        ScoreReadingQuizQuestion(
            id = "sr_score_key_sig",
            prompt = "An orchestra plays a symphony movement in C Concert Major (0 sharps/flats). How many flats/sharps appear in the F Horn part?",
            options = listOf("1 sharp (G Major)", "2 flats (B♭ Major)", "3 sharps (A Major)", "1 flat (F Major)"),
            correctIndex = 0,
            explanation = "Sounding C Concert Major puts the F Horn's written key a fifth higher (+7 st) in G Written Major (1 sharp).",
            auditionMidis = listOf(60, 67, 72),
        ),
    )
}
