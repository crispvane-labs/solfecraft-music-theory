package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class TagAccentType {
    Primary,
    Secondary,
    Tertiary,
}

enum class TriadQuality(
    val letter: String,
    val label: String,
    val formula: String,
    val intervalBadge: String,
    val thirdIntervalSymbol: String,
    val intervals: List<Int>,
    val moodQuote: String,
) {
    Major(
        letter = "A",
        label = "Major Triad",
        formula = "Root + M3 + m3",
        intervalBadge = "Major 3rd Interval",
        thirdIntervalSymbol = "M3",
        intervals = listOf(0, 4, 7),
        moodQuote = "\"Sounds bright, stable, resonant, and uplifting.\"",
    ),
    Minor(
        letter = "B",
        label = "Minor Triad",
        formula = "Root + m3 + M3",
        intervalBadge = "Minor 3rd Interval",
        thirdIntervalSymbol = "♭3",
        intervals = listOf(0, 3, 7),
        moodQuote = "\"Sounds melancholy, introspective, reflective, and slightly dark.\"",
    ),
    Diminished(
        letter = "C",
        label = "Diminished",
        formula = "Root + m3 + m3",
        intervalBadge = "Diminished 5th",
        thirdIntervalSymbol = "♭3",
        intervals = listOf(0, 3, 6),
        moodQuote = "\"Sounds tense, dramatic, suspended, and eager to resolve.\"",
    ),
    Augmented(
        letter = "D",
        label = "Augmented",
        formula = "Root + M3 + M3",
        intervalBadge = "Augmented 5th",
        thirdIntervalSymbol = "M3",
        intervals = listOf(0, 4, 8),
        moodQuote = "\"Sounds dreamy, mysterious, floating, and ambiguous.\"",
    ),
}

enum class SeventhQuality(
    val letter: String,
    val label: String,
    val formula: String,
    val intervalBadge: String,
    val thirdIntervalSymbol: String,
    val intervals: List<Int>,
    val moodQuote: String,
) {
    MajorSeventh(
        letter = "A",
        label = "Major 7th",
        formula = "Root + M3 + m3 + M3",
        intervalBadge = "Major 7th Interval",
        thirdIntervalSymbol = "M7",
        intervals = listOf(0, 4, 7, 11),
        moodQuote = "\"Sounds lush, warm, luminous, and softly jazz-resolved.\"",
    ),
    DominantSeventh(
        letter = "B",
        label = "Dominant 7th",
        formula = "Root + M3 + m3 + m3",
        intervalBadge = "Minor 7th + Tritone",
        thirdIntervalSymbol = "♭7",
        intervals = listOf(0, 4, 7, 10),
        moodQuote = "\"Sounds vibrant, bluesy, restless, and pulls strongly to I.\"",
    ),
    MinorSeventh(
        letter = "C",
        label = "Minor 7th",
        formula = "Root + m3 + M3 + m3",
        intervalBadge = "Minor 3rd + ♭7",
        thirdIntervalSymbol = "♭7",
        intervals = listOf(0, 3, 7, 10),
        moodQuote = "\"Sounds smooth, soulful, mellow, and effortlessly cool.\"",
    ),
    HalfDiminished(
        letter = "D",
        label = "Half-Dim 7th",
        formula = "Root + m3 + m3 + M3",
        intervalBadge = "Diminished 5th + ♭7",
        thirdIntervalSymbol = "♭5",
        intervals = listOf(0, 3, 6, 10),
        moodQuote = "\"Sounds bittersweet, Noir-tinged, and leads smoothly into V7.\"",
    ),
}

enum class EarDeckMode(val label: String, val badgeLabel: String) {
    Intervals(label = "Level 1 • Intervals", badgeLabel = "INTERVAL QUALITY"),
    MelodicRecall(label = "Melodic Recall", badgeLabel = "MELODIC MEMORY"),
    Triads(label = "Level 2 • Triads", badgeLabel = "TRIAD QUALITY"),
    SeventhChords(label = "Level 3 • 7th Chords", badgeLabel = "7TH CHORD QUALITY"),
    Inversions(label = "Chord Inversions", badgeLabel = "CHORD INVERSION"),
    Cadences(label = "Cadences (V–I)", badgeLabel = "CADENCE TYPE"),
    Solfege(label = "Scale Degrees (Do–Ti)", badgeLabel = "FUNCTIONAL EAR"),
    AdvancedEar(label = "Adv. Ear & Bass", badgeLabel = "ADVANCED EAR LAB"),
    JazzHarmony(label = "Jazz Voicings", badgeLabel = "JAZZ HARMONY"),
    MelodicDictation(label = "Staff Dictation", badgeLabel = "MELODIC DICTATION"),
    HarmonicDictation(label = "Chord Dictation", badgeLabel = "HARMONIC DICTATION"),
    RhythmicDictation(label = "Rhythm Ear", badgeLabel = "RHYTHMIC DICTATION"),
}

data class DiatonicChord(
    val roman: String,
    val name: String,
    val functionLabel: String,
    val accent: TagAccentType,
    val midiNotes: List<Int> = emptyList(),
)

data class CircleKeyInfo(
    val majorName: String,
    val shortMajor: String,
    val relativeMinor: String,
    val shortMinor: String,
    val keySignatureLabel: String,
    val diatonicChords: List<DiatonicChord>,
    val cadenceLabel: String,
    val tonicMidiNotes: List<Int>,
    val cadenceChordsMidi: List<List<Int>>,
)

enum class ScaleCategory(val label: String) {
    MajorMinor("Major/Minor"),
    Modes("Modes"),
    PentaBlues("Penta/Blues"),
}

data class ScaleFormulaItem(
    val name: String,
    val tag: String,
    val tagAccentType: TagAccentType,
    val pattern: String,
    val degrees: String,
    val category: ScaleCategory,
    val midiIntervals: List<Int>,
)

data class ChordQuizOption(
    val letter: String,
    val title: String,
    val formula: String,
    val notes: String,
    val intervalBadge: String,
    val highlightedPitchClasses: Set<String>,
    val thirdAccentNote: String,
    val thirdIntervalSymbol: String,
    val moodQuote: String,
    val isCorrect: Boolean,
)

data class EarQuizQuestion(
    val index: Int,
    val tonicLabel: String,
    val tonicMidi: Int,
    val targetQuality: TriadQuality? = null,
    val targetSeventhQuality: SeventhQuality? = null,
    val targetMidiNotes: List<Int>,
    val options: List<ChordQuizOption>,
)

data class PianoNote(
    val id: String,
    val displayLabel: String,
    val semitoneFromC: Int,
    val midiNote: Int,
    val isBlack: Boolean,
)

data class ScaleLessonStep(
    val stepNumber: Int,
    val fromNoteId: String,
    val targetNoteId: String,
    val intervalType: String,
    val semitones: Int,
    val completedNoteIds: List<String>,
    val promptOverride: String? = null,
)

data class LessonFormulaNode(
    val noteId: String,
    val displayLabel: String,
    val stepTag: String? = null,
)

data class TheoryLesson(
    val id: String,
    val unitTag: String,
    val title: String,
    val pathSubtitle: String,
    val formulaBadge: String,
    val defaultStepIndex: Int,
    val preferFlats: Boolean = false,
    val supportsTransposition: Boolean = false,
    val keyId: String = "C",
    val tonicMidi: Int = 60,
    val keySignatureLabel: String = "Treble Staff (4/4)",
    val formulaNodes: List<LessonFormulaNode>,
    val steps: List<ScaleLessonStep>,
    val fullPlaybackChordsMidi: List<List<Int>>,
)

data class TranspositionKey(
    val id: String,
    val shortLabel: String,
    val majorDisplayName: String,
    val minorDisplayName: String,
    val keySignatureSummary: String,
    val tonicMidi: Int,
    val preferFlatsMajor: Boolean,
    val preferFlatsMinor: Boolean,
    val majorScaleSpellings: List<String>,
    val minorScaleSpellings: List<String>,
)

data class PianoWindowSpec(
    val minWhiteMidi: Int,
    val maxWhiteMidi: Int,
)

data class ProgressionPreset(
    val id: String,
    val name: String,
    val tag: String,
    val chordIndices: List<Int>,
    val description: String,
)

object MusicTheoryCatalog {

    val pianoNotes: List<PianoNote> = listOf(
        PianoNote("C4", "C", 0, 60, isBlack = false),
        PianoNote("C#", "C#", 1, 61, isBlack = true),
        PianoNote("D", "D", 2, 62, isBlack = false),
        PianoNote("D#", "D#", 3, 63, isBlack = true),
        PianoNote("E", "E", 4, 64, isBlack = false),
        PianoNote("F", "F", 5, 65, isBlack = false),
        PianoNote("F#", "F#", 6, 66, isBlack = true),
        PianoNote("G", "G", 7, 67, isBlack = false),
        PianoNote("G#", "G#", 8, 68, isBlack = true),
        PianoNote("A", "A", 9, 69, isBlack = false),
        PianoNote("A#", "A#", 10, 70, isBlack = true),
        PianoNote("B", "B", 11, 71, isBlack = false),
        PianoNote("C5", "C", 12, 72, isBlack = false),
    )

    val speedReaderNoteIds: List<String> = pianoNotes.filter { !it.isBlack }.map { it.id }

    val cMajorScaleSteps: List<ScaleLessonStep> = listOf(
        ScaleLessonStep(1, "C4", "D", "Whole Step (W)", 2, listOf("C4")),
        ScaleLessonStep(2, "D", "E", "Whole Step (W)", 2, listOf("C4", "D")),
        ScaleLessonStep(3, "E", "F", "Half Step (H)", 1, listOf("C4", "D", "E")),
        ScaleLessonStep(4, "F", "G", "Whole Step (W)", 2, listOf("C4", "D", "E", "F")),
        ScaleLessonStep(5, "G", "A", "Whole Step (W)", 2, listOf("C4", "D", "E", "F", "G")),
        ScaleLessonStep(6, "A", "B", "Whole Step (W)", 2, listOf("C4", "D", "E", "F", "G", "A")),
        ScaleLessonStep(7, "B", "C5", "Half Step (H)", 1, listOf("C4", "D", "E", "F", "G", "A", "B")),
    )

    val cMajorFullScaleMidi: List<List<Int>> = listOf(60, 62, 64, 65, 67, 69, 71, 72).map { listOf(it) }

    val curriculumLessons: List<TheoryLesson> = listOf(
        TheoryLesson(
            id = "unit_1_staff",
            unitTag = "UNIT 1 • SIGHT READING",
            title = "Pitch & The Musical Staff",
            pathSubtitle = "Treble Clef Lines & Spaces • 5 Steps",
            formulaBadge = "E–G–B–D–F",
            defaultStepIndex = 0,
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "L1"),
                LessonFormulaNode("E", "E", "S1"),
                LessonFormulaNode("F", "F", "L2"),
                LessonFormulaNode("G", "G", "S2"),
                LessonFormulaNode("A", "A", "S3"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(
                    stepNumber = 1,
                    fromNoteId = "C4",
                    targetNoteId = "E",
                    intervalType = "Bottom Line (E4)",
                    semitones = 4,
                    completedNoteIds = listOf("C4"),
                    promptOverride = "Identify E4 on the bottom line of the treble staff from Middle C:",
                ),
                ScaleLessonStep(
                    stepNumber = 2,
                    fromNoteId = "E",
                    targetNoteId = "F",
                    intervalType = "First Space (F4)",
                    semitones = 1,
                    completedNoteIds = listOf("C4", "E"),
                    promptOverride = "Find F4 resting inside the first treble clef space:",
                ),
                ScaleLessonStep(
                    stepNumber = 3,
                    fromNoteId = "F",
                    targetNoteId = "G",
                    intervalType = "Clef Line (G4)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "E", "F"),
                    promptOverride = "Locate G4 on the second line circled by the treble clef curl:",
                ),
                ScaleLessonStep(
                    stepNumber = 4,
                    fromNoteId = "G",
                    targetNoteId = "A",
                    intervalType = "Second Space (A4)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "E", "F", "G"),
                    promptOverride = "Tap A4 in the second space (standard concert tuning pitch):",
                ),
                ScaleLessonStep(
                    stepNumber = 5,
                    fromNoteId = "A",
                    targetNoteId = "C5",
                    intervalType = "Third Space (C5)",
                    semitones = 3,
                    completedNoteIds = listOf("C4", "E", "F", "G", "A"),
                    promptOverride = "Leap up to C5 in the third space of the treble staff:",
                ),
            ),
            fullPlaybackChordsMidi = listOf(60, 64, 65, 67, 69, 72).map { listOf(it) },
        ),
        TheoryLesson(
            id = "unit_2_intervals",
            unitTag = "UNIT 2 • CHROMATIC STEPS",
            title = "Intervals: Half & Whole Steps",
            pathSubtitle = "White & Black Key Distances • 6 Steps",
            formulaBadge = "H = 1 • W = 2",
            defaultStepIndex = 0,
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "H"),
                LessonFormulaNode("C#", "C♯", "W"),
                LessonFormulaNode("D#", "D♯", "H"),
                LessonFormulaNode("E", "E", "H"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "W"),
                LessonFormulaNode("A", "A", null),
            ),
            steps = listOf(
                ScaleLessonStep(
                    stepNumber = 1,
                    fromNoteId = "C4",
                    targetNoteId = "C#",
                    intervalType = "Half Step (H)",
                    semitones = 1,
                    completedNoteIds = listOf("C4"),
                    promptOverride = "Select the note a Half Step (1 semitone) above C4:",
                ),
                ScaleLessonStep(
                    stepNumber = 2,
                    fromNoteId = "C#",
                    targetNoteId = "D#",
                    intervalType = "Whole Step (W)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "C#"),
                    promptOverride = "Move a Whole Step (2 semitones) from C♯ onto the next black key:",
                ),
                ScaleLessonStep(
                    stepNumber = 3,
                    fromNoteId = "D#",
                    targetNoteId = "E",
                    intervalType = "Half Step (H)",
                    semitones = 1,
                    completedNoteIds = listOf("C4", "C#", "D#"),
                    promptOverride = "Step up a Half Step (1 semitone) from D♯ onto natural E:",
                ),
                ScaleLessonStep(
                    stepNumber = 4,
                    fromNoteId = "E",
                    targetNoteId = "F",
                    intervalType = "Natural Half Step (H)",
                    semitones = 1,
                    completedNoteIds = listOf("C4", "C#", "D#", "E"),
                    promptOverride = "Find the natural Half Step above E (no black key between):",
                ),
                ScaleLessonStep(
                    stepNumber = 5,
                    fromNoteId = "F",
                    targetNoteId = "G",
                    intervalType = "Whole Step (W)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "C#", "D#", "E", "F"),
                    promptOverride = "Leap a Whole Step (2 semitones) above F, skipping F♯:",
                ),
                ScaleLessonStep(
                    stepNumber = 6,
                    fromNoteId = "G",
                    targetNoteId = "A",
                    intervalType = "Whole Step (W)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "C#", "D#", "E", "F", "G"),
                    promptOverride = "Complete the unit with a Whole Step (2 semitones) above G:",
                ),
            ),
            fullPlaybackChordsMidi = listOf(60, 61, 63, 64, 65, 67, 69).map { listOf(it) },
        ),
        TheoryLesson(
            id = "unit_3_major_scale",
            unitTag = "UNIT 3 • ACTIVE LESSON",
            title = "C Major Scale Formula",
            pathSubtitle = "7-Step Guided Formula • W-W-H-W-W-W-H",
            formulaBadge = "W-W-H-W-W-W-H",
            defaultStepIndex = 1,
            supportsTransposition = true,
            keySignatureLabel = "C Major (0♯/♭)",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "W"),
                LessonFormulaNode("E", "E", "H"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "W"),
                LessonFormulaNode("A", "A", "W"),
                LessonFormulaNode("B", "B", "H"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = cMajorScaleSteps,
            fullPlaybackChordsMidi = cMajorFullScaleMidi,
        ),
        TheoryLesson(
            id = "unit_4_minor_scale",
            unitTag = "UNIT 4 • NATURAL MINOR",
            title = "Natural Minor: C Minor Scale",
            pathSubtitle = "♭3, ♭6 & ♭7 Formula • W-H-W-W-H-W-W",
            formulaBadge = "W-H-W-W-H-W-W",
            defaultStepIndex = 0,
            preferFlats = true,
            supportsTransposition = true,
            keySignatureLabel = "C Minor (Aeolian)",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "H"),
                LessonFormulaNode("D#", "E♭", "W"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "H"),
                LessonFormulaNode("G#", "A♭", "W"),
                LessonFormulaNode("A#", "B♭", "W"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "D", "Whole Step (W)", 2, listOf("C4")),
                ScaleLessonStep(2, "D", "D#", "Half Step (H)", 1, listOf("C4", "D")),
                ScaleLessonStep(3, "D#", "F", "Whole Step (W)", 2, listOf("C4", "D", "D#")),
                ScaleLessonStep(4, "F", "G", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F")),
                ScaleLessonStep(5, "G", "G#", "Half Step (H)", 1, listOf("C4", "D", "D#", "F", "G")),
                ScaleLessonStep(6, "G#", "A#", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F", "G", "G#")),
                ScaleLessonStep(7, "A#", "C5", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F", "G", "G#", "A#")),
            ),
            fullPlaybackChordsMidi = listOf(60, 62, 63, 65, 67, 68, 70, 72).map { listOf(it) },
        ),
        TheoryLesson(
            id = "unit_5_seventh_chords",
            unitTag = "UNIT 5 • HARMONY STACKING",
            title = "Triads & Seventh Chords",
            pathSubtitle = "Build Cmaj7 (1–3–5–7) • 4 Steps",
            formulaBadge = "1–3–5–7 (Cmaj7)",
            defaultStepIndex = 0,
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C (1)", "M3"),
                LessonFormulaNode("E", "E (3)", "m3"),
                LessonFormulaNode("G", "G (5)", "M3"),
                LessonFormulaNode("B", "B (7)", "H"),
                LessonFormulaNode("C5", "C (8)", null),
            ),
            steps = listOf(
                ScaleLessonStep(
                    stepNumber = 1,
                    fromNoteId = "C4",
                    targetNoteId = "E",
                    intervalType = "Major 3rd (4 st)",
                    semitones = 4,
                    completedNoteIds = listOf("C4"),
                    promptOverride = "Stack a Major 3rd above C4 to establish the 3rd of Cmaj7:",
                ),
                ScaleLessonStep(
                    stepNumber = 2,
                    fromNoteId = "E",
                    targetNoteId = "G",
                    intervalType = "Minor 3rd (3 st)",
                    semitones = 3,
                    completedNoteIds = listOf("C4", "E"),
                    promptOverride = "Stack a Minor 3rd above E to complete the C Major Triad (5th):",
                ),
                ScaleLessonStep(
                    stepNumber = 3,
                    fromNoteId = "G",
                    targetNoteId = "B",
                    intervalType = "Major 3rd (4 st)",
                    semitones = 4,
                    completedNoteIds = listOf("C4", "E", "G"),
                    promptOverride = "Add a Major 3rd above G to complete the lush C Major 7th chord:",
                ),
                ScaleLessonStep(
                    stepNumber = 4,
                    fromNoteId = "B",
                    targetNoteId = "C5",
                    intervalType = "Half Step Resolve",
                    semitones = 1,
                    completedNoteIds = listOf("C4", "E", "G", "B"),
                    promptOverride = "Resolve the leading-tone B up a Half Step to octave C5:",
                ),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60),
                listOf(64),
                listOf(67),
                listOf(71),
                listOf(60, 64, 67, 71),
                listOf(60, 64, 67, 71, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_6_harmonic_minor",
            unitTag = "UNIT 6 • HARMONIC MINOR",
            title = "Harmonic Minor: Raised 7th",
            pathSubtitle = "C Harmonic Minor (♮7 Leading Tone) • 7 Steps",
            formulaBadge = "W–H–W–W–H–3H–H",
            defaultStepIndex = 0,
            preferFlats = true,
            keySignatureLabel = "C Harmonic Minor (♮7)",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "H"),
                LessonFormulaNode("D#", "E♭", "W"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "H"),
                LessonFormulaNode("G#", "A♭", "3H"),
                LessonFormulaNode("B", "B♮", "H"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "D", "Whole Step (W)", 2, listOf("C4")),
                ScaleLessonStep(2, "D", "D#", "Half Step (H)", 1, listOf("C4", "D")),
                ScaleLessonStep(3, "D#", "F", "Whole Step (W)", 2, listOf("C4", "D", "D#")),
                ScaleLessonStep(4, "F", "G", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F")),
                ScaleLessonStep(5, "G", "G#", "Half Step (H)", 1, listOf("C4", "D", "D#", "F", "G")),
                ScaleLessonStep(
                    stepNumber = 6,
                    fromNoteId = "G#",
                    targetNoteId = "B",
                    intervalType = "Aug 2nd (3H)",
                    semitones = 3,
                    completedNoteIds = listOf("C4", "D", "D#", "F", "G", "G#"),
                    promptOverride = "Leap an Augmented 2nd (3 half steps) from A♭ up to raised leading tone B♮:",
                ),
                ScaleLessonStep(7, "B", "C5", "Half Step (H)", 1, listOf("C4", "D", "D#", "F", "G", "G#", "B")),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60),
                listOf(62),
                listOf(63),
                listOf(65),
                listOf(67),
                listOf(68),
                listOf(71),
                listOf(72),
                listOf(60, 63, 67),
                listOf(55, 59, 62, 65),
                listOf(60, 63, 67, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_7_church_modes",
            unitTag = "UNIT 7 • CHURCH MODES",
            title = "Church Modes: C Dorian Mode",
            pathSubtitle = "Dorian Minor (♭3, ♮6, ♭7) • 7 Steps",
            formulaBadge = "W–H–W–W–W–H–W (♮6)",
            defaultStepIndex = 0,
            preferFlats = true,
            keySignatureLabel = "C Dorian Mode (♮6)",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "H"),
                LessonFormulaNode("D#", "E♭", "W"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "W"),
                LessonFormulaNode("A", "A♮", "H"),
                LessonFormulaNode("A#", "B♭", "W"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "D", "Whole Step (W)", 2, listOf("C4")),
                ScaleLessonStep(2, "D", "D#", "Half Step (H)", 1, listOf("C4", "D")),
                ScaleLessonStep(3, "D#", "F", "Whole Step (W)", 2, listOf("C4", "D", "D#")),
                ScaleLessonStep(4, "F", "G", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F")),
                ScaleLessonStep(
                    stepNumber = 5,
                    fromNoteId = "G",
                    targetNoteId = "A",
                    intervalType = "Whole Step (♮6)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "D", "D#", "F", "G"),
                    promptOverride = "Step up a Whole Step from G to bright Dorian natural 6th (A♮):",
                ),
                ScaleLessonStep(6, "A", "A#", "Half Step (H)", 1, listOf("C4", "D", "D#", "F", "G", "A")),
                ScaleLessonStep(7, "A#", "C5", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F", "G", "A", "A#")),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60),
                listOf(62),
                listOf(63),
                listOf(65),
                listOf(67),
                listOf(69),
                listOf(70),
                listOf(72),
                listOf(60, 63, 67, 70),
                listOf(65, 69, 72),
                listOf(60, 63, 67, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_8_dominant_sevenths",
            unitTag = "UNIT 8 • 7TH VOICINGS & VOICE LEADING",
            title = "Dominant 7th & Tritone Pull",
            pathSubtitle = "Build C7 (1–3–5–♭7) • 4 Steps",
            formulaBadge = "1–3–5–♭7 (C7)",
            defaultStepIndex = 0,
            preferFlats = true,
            keySignatureLabel = "C7 → F Voice Leading",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C (1)", "M3"),
                LessonFormulaNode("E", "E (3)", "m3"),
                LessonFormulaNode("G", "G (5)", "m3"),
                LessonFormulaNode("A#", "B♭ (♭7)", "W"),
                LessonFormulaNode("C5", "C (8)", null),
            ),
            steps = listOf(
                ScaleLessonStep(
                    stepNumber = 1,
                    fromNoteId = "C4",
                    targetNoteId = "E",
                    intervalType = "Major 3rd (4 st)",
                    semitones = 4,
                    completedNoteIds = listOf("C4"),
                    promptOverride = "Play E above C4 — this leading tone (3rd) wants to resolve up to F:",
                ),
                ScaleLessonStep(
                    stepNumber = 2,
                    fromNoteId = "E",
                    targetNoteId = "G",
                    intervalType = "Minor 3rd (3 st)",
                    semitones = 3,
                    completedNoteIds = listOf("C4", "E"),
                    promptOverride = "Stack a Minor 3rd above E to reach the 5th (G):",
                ),
                ScaleLessonStep(
                    stepNumber = 3,
                    fromNoteId = "G",
                    targetNoteId = "A#",
                    intervalType = "Minor 3rd (♭7)",
                    semitones = 3,
                    completedNoteIds = listOf("C4", "E", "G"),
                    promptOverride = "Add B♭ above G to form the E–B♭ tritone inside C7 (wants to resolve down to A):",
                ),
                ScaleLessonStep(
                    stepNumber = 4,
                    fromNoteId = "A#",
                    targetNoteId = "C5",
                    intervalType = "Whole Step Frame",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "E", "G", "A#"),
                    promptOverride = "Cap the Dominant 7th voicing at C5 before resolving C7 → F Major:",
                ),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60),
                listOf(64),
                listOf(67),
                listOf(70),
                listOf(60, 64, 67, 70),
                listOf(65, 69, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_9_melodic_minor",
            unitTag = "UNIT 9 • MELODIC MINOR",
            title = "Melodic Minor: Raised 6th & 7th",
            pathSubtitle = "C Ascending Melodic Minor (♮6, ♮7) • 7 Steps",
            formulaBadge = "W–H–W–W–W–W–H",
            defaultStepIndex = 0,
            preferFlats = true,
            keySignatureLabel = "C Melodic Minor (Asc.)",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "H"),
                LessonFormulaNode("D#", "E♭", "W"),
                LessonFormulaNode("F", "F", "W"),
                LessonFormulaNode("G", "G", "W"),
                LessonFormulaNode("A", "A♮", "W"),
                LessonFormulaNode("B", "B♮", "H"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "D", "Whole Step (W)", 2, listOf("C4")),
                ScaleLessonStep(2, "D", "D#", "Half Step (H)", 1, listOf("C4", "D")),
                ScaleLessonStep(3, "D#", "F", "Whole Step (W)", 2, listOf("C4", "D", "D#")),
                ScaleLessonStep(4, "F", "G", "Whole Step (W)", 2, listOf("C4", "D", "D#", "F")),
                ScaleLessonStep(
                    stepNumber = 5,
                    fromNoteId = "G",
                    targetNoteId = "A",
                    intervalType = "Raised ♮6 (W)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "D", "D#", "F", "G"),
                    promptOverride = "Raise the 6th degree to A♮ to avoid the Harmonic Minor Augmented 2nd gap:",
                ),
                ScaleLessonStep(
                    stepNumber = 6,
                    fromNoteId = "A",
                    targetNoteId = "B",
                    intervalType = "Leading ♮7 (W)",
                    semitones = 2,
                    completedNoteIds = listOf("C4", "D", "D#", "F", "G", "A"),
                    promptOverride = "Step up a Whole Step from A♮ to leading tone B♮:",
                ),
                ScaleLessonStep(7, "B", "C5", "Half Step (H)", 1, listOf("C4", "D", "D#", "F", "G", "A", "B")),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60),
                listOf(62),
                listOf(63),
                listOf(65),
                listOf(67),
                listOf(69),
                listOf(71),
                listOf(72),
                listOf(60, 63, 67, 71),
            ),
        ),
        TheoryLesson(
            id = "unit_10_cadences_voice_leading",
            unitTag = "UNIT 10 • CADENCE VOICE LEADING",
            title = "Cadences & Voice Leading",
            pathSubtitle = "Plagal, Half, Deceptive & V–I Roots • 6 Steps",
            formulaBadge = "IV – V – vi – vii° – I",
            defaultStepIndex = 0,
            preferFlats = false,
            keySignatureLabel = "Cadence Roots in C",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C (I)", "M3"),
                LessonFormulaNode("E", "E (3rd)", "H"),
                LessonFormulaNode("F", "F (IV)", "W"),
                LessonFormulaNode("G", "G (V)", "W"),
                LessonFormulaNode("A", "A (vi)", "W"),
                LessonFormulaNode("B", "B (vii°)", "H"),
                LessonFormulaNode("C5", "C (I)", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "E", "Major 3rd (4 st)", 4, listOf("C4"), "Play tonic 3rd E above C4:"),
                ScaleLessonStep(2, "E", "F", "Plagal IV Bass", 1, listOf("C4", "E"), "Step to F (IV) for Plagal Amen subdominant:"),
                ScaleLessonStep(3, "F", "G", "Half / Dominant V", 2, listOf("C4", "E", "F"), "Step up to G (V) to feel suspended Half Cadence tension:"),
                ScaleLessonStep(4, "G", "A", "Deceptive vi Goal", 2, listOf("C4", "E", "F", "G"), "Step from V (G) up to vi (A) for a Deceptive V→vi turn:"),
                ScaleLessonStep(5, "A", "B", "Leading Tone Ti", 2, listOf("C4", "E", "F", "G", "A"), "Locate leading tone B pushing toward C:"),
                ScaleLessonStep(6, "B", "C5", "Authentic Resolution", 1, listOf("C4", "E", "F", "G", "A", "B"), "Resolve leading tone B up 1 half step to C5:"),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60, 64, 67),
                listOf(60, 65, 69),
                listOf(55, 62, 67, 71),
                listOf(57, 64, 69, 72),
                listOf(55, 62, 65, 71),
                listOf(60, 64, 67, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_11_secondary_dominants",
            unitTag = "UNIT 11 • CHROMATIC HARMONY",
            title = "Tonicization: V/V & V/vi",
            pathSubtitle = "Chromatic Leading Tones F♯ & G♯ • 6 Steps",
            formulaBadge = "♯4 (V/V) & ♯5 (V/vi)",
            defaultStepIndex = 0,
            preferFlats = false,
            keySignatureLabel = "Secondary Dominants in C",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C", "W"),
                LessonFormulaNode("D", "D", "M3"),
                LessonFormulaNode("F#", "F♯ (V/V)", "H"),
                LessonFormulaNode("G", "G (V)", "H"),
                LessonFormulaNode("G#", "G♯ (V/vi)", "H"),
                LessonFormulaNode("A", "A (vi)", "m3"),
                LessonFormulaNode("C5", "C", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "D", "Root of V/V (D)", 2, listOf("C4"), "Start V/V by stepping to Supertonic D above C4:"),
                ScaleLessonStep(2, "D", "F#", "Chromatic 3rd (F♯)", 4, listOf("C4", "D"), "Raise F to F♯ above D — forming V/V (D7) Major 3rd:"),
                ScaleLessonStep(3, "F#", "G", "Tonicized V (G)", 1, listOf("C4", "D", "F#"), "Resolve leading tone F♯ smoothly up a half step to G:"),
                ScaleLessonStep(4, "G", "G#", "Chromatic G♯ (V/vi)", 1, listOf("C4", "D", "F#", "G"), "Inflect G up to G♯ — leading tone inside E7 (V/vi):"),
                ScaleLessonStep(5, "G#", "A", "Tonicized vi (Am)", 1, listOf("C4", "D", "F#", "G", "G#"), "Resolve G♯ directly up into A minor (vi):"),
                ScaleLessonStep(6, "A", "C5", "Relative Return (m3)", 3, listOf("C4", "D", "F#", "G", "G#", "A"), "Leap up a Minor 3rd from A to return home to C5:"),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60, 64, 67),
                listOf(62, 66, 69, 72),
                listOf(67, 71, 74),
                listOf(64, 68, 71, 74),
                listOf(57, 64, 69, 72),
                listOf(60, 64, 67, 72),
            ),
        ),
        TheoryLesson(
            id = "unit_12_pivot_modulation",
            unitTag = "UNIT 12 • MODULATION",
            title = "Pivot Chord Modulation (C → G)",
            pathSubtitle = "Reinterpret Am (vi = ii/G) then Cadence in G • 6 Steps",
            formulaBadge = "C: I → vi (=ii/G) → V7/G → G: I",
            defaultStepIndex = 0,
            preferFlats = false,
            keySignatureLabel = "Modulate C → G Major",
            formulaNodes = listOf(
                LessonFormulaNode("C4", "C (I)", "M3"),
                LessonFormulaNode("E", "E (Pivot)", "m3"),
                LessonFormulaNode("G", "G (New I)", "W"),
                LessonFormulaNode("A", "A (ii/G)", "m3"),
                LessonFormulaNode("F#", "F♯ (V/G)", "H"),
                LessonFormulaNode("G", "G (Tonic)", "P4"),
                LessonFormulaNode("C5", "C (Frame)", null),
            ),
            steps = listOf(
                ScaleLessonStep(1, "C4", "E", "Pivot Chord Tone E", 4, listOf("C4"), "Play shared tone E (3rd of C, 5th of pivot Am):"),
                ScaleLessonStep(2, "E", "G", "New Key Center G", 3, listOf("C4", "E"), "Locate target tonic pitch G above E:"),
                ScaleLessonStep(3, "G", "A", "Pivot Root A (vi=ii/G)", 2, listOf("C4", "E", "G"), "Step to A — pivot root functioning as ii in G Major:"),
                ScaleLessonStep(4, "A", "F#", "D7 Leading Tone F♯", 3, listOf("C4", "E", "G", "A"), "Drop a Minor 3rd to F♯ — establishing D7 (V7 of G):"),
                ScaleLessonStep(5, "F#", "G", "Modulated Cadence (G)", 1, listOf("C4", "E", "G", "A", "F#"), "Resolve F♯ up 1 half step to confirm the new key of G Major:"),
                ScaleLessonStep(6, "G", "C5", "Octave Closure (P4)", 5, listOf("C4", "E", "G", "A", "F#", "G"), "Ascend a Perfect 4th to C5 to complete the modulation etude:"),
            ),
            fullPlaybackChordsMidi = listOf(
                listOf(60, 64, 67),
                listOf(57, 60, 64),
                listOf(62, 66, 69, 72),
                listOf(55, 59, 62, 67),
            ),
        ),
    )

    private val sharpNoteIds = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    val transpositionKeys: List<TranspositionKey> = listOf(
        TranspositionKey(
            id = "C",
            shortLabel = "C",
            majorDisplayName = "C Major",
            minorDisplayName = "C Minor",
            keySignatureSummary = "0♯/♭",
            tonicMidi = 60,
            preferFlatsMajor = false,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("C", "D", "E", "F", "G", "A", "B", "C"),
            minorScaleSpellings = listOf("C", "D", "E♭", "F", "G", "A♭", "B♭", "C"),
        ),
        TranspositionKey(
            id = "G",
            shortLabel = "G",
            majorDisplayName = "G Major",
            minorDisplayName = "G Minor",
            keySignatureSummary = "1♯ (F♯)",
            tonicMidi = 67,
            preferFlatsMajor = false,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("G", "A", "B", "C", "D", "E", "F♯", "G"),
            minorScaleSpellings = listOf("G", "A", "B♭", "C", "D", "E♭", "F", "G"),
        ),
        TranspositionKey(
            id = "D",
            shortLabel = "D",
            majorDisplayName = "D Major",
            minorDisplayName = "D Minor",
            keySignatureSummary = "2♯ (F♯,C♯)",
            tonicMidi = 62,
            preferFlatsMajor = false,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("D", "E", "F♯", "G", "A", "B", "C♯", "D"),
            minorScaleSpellings = listOf("D", "E", "F", "G", "A", "B♭", "C", "D"),
        ),
        TranspositionKey(
            id = "A",
            shortLabel = "A",
            majorDisplayName = "A Major",
            minorDisplayName = "A Minor",
            keySignatureSummary = "3♯ (F♯,C♯,G♯)",
            tonicMidi = 69,
            preferFlatsMajor = false,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("A", "B", "C♯", "D", "E", "F♯", "G♯", "A"),
            minorScaleSpellings = listOf("A", "B", "C", "D", "E", "F", "G", "A"),
        ),
        TranspositionKey(
            id = "E",
            shortLabel = "E",
            majorDisplayName = "E Major",
            minorDisplayName = "E Minor",
            keySignatureSummary = "4♯ (F♯–D♯)",
            tonicMidi = 64,
            preferFlatsMajor = false,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("E", "F♯", "G♯", "A", "B", "C♯", "D♯", "E"),
            minorScaleSpellings = listOf("E", "F♯", "G", "A", "B", "C", "D", "E"),
        ),
        TranspositionKey(
            id = "B",
            shortLabel = "B",
            majorDisplayName = "B Major",
            minorDisplayName = "B Minor",
            keySignatureSummary = "5♯ (F♯–A♯)",
            tonicMidi = 59,
            preferFlatsMajor = false,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("B", "C♯", "D♯", "E", "F♯", "G♯", "A♯", "B"),
            minorScaleSpellings = listOf("B", "C♯", "D", "E", "F♯", "G", "A", "B"),
        ),
        TranspositionKey(
            id = "Fs",
            shortLabel = "F♯",
            majorDisplayName = "F♯ Major",
            minorDisplayName = "F♯ Minor",
            keySignatureSummary = "6♯ (F♯–E♯)",
            tonicMidi = 66,
            preferFlatsMajor = false,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("F♯", "G♯", "A♯", "B", "C♯", "D♯", "E♯", "F♯"),
            minorScaleSpellings = listOf("F♯", "G♯", "A", "B", "C♯", "D", "E", "F♯"),
        ),
        TranspositionKey(
            id = "Db",
            shortLabel = "D♭",
            majorDisplayName = "D♭ Major",
            minorDisplayName = "C♯ Minor",
            keySignatureSummary = "5♭ (B♭–G♭)",
            tonicMidi = 61,
            preferFlatsMajor = true,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("D♭", "E♭", "F", "G♭", "A♭", "B♭", "C", "D♭"),
            minorScaleSpellings = listOf("C♯", "D♯", "E", "F♯", "G♯", "A", "B", "C♯"),
        ),
        TranspositionKey(
            id = "Ab",
            shortLabel = "A♭",
            majorDisplayName = "A♭ Major",
            minorDisplayName = "G♯ Minor",
            keySignatureSummary = "4♭ (B♭–D♭)",
            tonicMidi = 68,
            preferFlatsMajor = true,
            preferFlatsMinor = false,
            majorScaleSpellings = listOf("A♭", "B♭", "C", "D♭", "E♭", "F", "G", "A♭"),
            minorScaleSpellings = listOf("G♯", "A♯", "B", "C♯", "D♯", "E", "F♯", "G♯"),
        ),
        TranspositionKey(
            id = "Eb",
            shortLabel = "E♭",
            majorDisplayName = "E♭ Major",
            minorDisplayName = "E♭ Minor",
            keySignatureSummary = "3♭ (B♭,E♭,A♭)",
            tonicMidi = 63,
            preferFlatsMajor = true,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("E♭", "F", "G", "A♭", "B♭", "C", "D", "E♭"),
            minorScaleSpellings = listOf("E♭", "F", "G♭", "A♭", "B♭", "C♭", "D♭", "E♭"),
        ),
        TranspositionKey(
            id = "Bb",
            shortLabel = "B♭",
            majorDisplayName = "B♭ Major",
            minorDisplayName = "B♭ Minor",
            keySignatureSummary = "2♭ (B♭,E♭)",
            tonicMidi = 58,
            preferFlatsMajor = true,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("B♭", "C", "D", "E♭", "F", "G", "A", "B♭"),
            minorScaleSpellings = listOf("B♭", "C", "D♭", "E♭", "F", "G♭", "A♭", "B♭"),
        ),
        TranspositionKey(
            id = "F",
            shortLabel = "F",
            majorDisplayName = "F Major",
            minorDisplayName = "F Minor",
            keySignatureSummary = "1♭ (B♭)",
            tonicMidi = 65,
            preferFlatsMajor = true,
            preferFlatsMinor = true,
            majorScaleSpellings = listOf("F", "G", "A", "B♭", "C", "D", "E", "F"),
            minorScaleSpellings = listOf("F", "G", "A♭", "B♭", "C", "D♭", "E♭", "F"),
        ),
    )

    fun transpositionKeyById(id: String): TranspositionKey =
        transpositionKeys.firstOrNull { it.id == id } ?: transpositionKeys.first()

    fun pianoWindowFor(tonicMidi: Int): PianoWindowSpec {
        val pc = ((tonicMidi % 12) + 12) % 12
        val isNatural = pc in setOf(0, 2, 4, 5, 7, 9, 11)
        return if (isNatural) {
            PianoWindowSpec(minWhiteMidi = tonicMidi, maxWhiteMidi = tonicMidi + 12)
        } else {
            PianoWindowSpec(minWhiteMidi = tonicMidi - 1, maxWhiteMidi = tonicMidi + 13)
        }
    }

    fun canonicalNoteId(midi: Int): String {
        pianoNotes.firstOrNull { it.midiNote == midi }?.let { return it.id }
        val pc = ((midi % 12) + 12) % 12
        val octave = (midi / 12) - 1
        return "${sharpNoteIds[pc]}$octave"
    }

    fun lessonById(id: String): TheoryLesson =
        curriculumLessons.firstOrNull { it.id == id } ?: curriculumLessons[2]

    fun lessonFor(
        lessonId: String,
        keyId: String = "C",
        clefMode: StaffClefMode = StaffClefMode.Treble,
    ): TheoryLesson {
        val base = lessonById(lessonId)
        val transposedBase = if (!base.supportsTransposition || keyId == "C") {
            base
        } else {
            val key = transpositionKeyById(keyId)
            val isMajor = base.id == "unit_3_major_scale"
            val intervals = if (isMajor) listOf(0, 2, 4, 5, 7, 9, 11, 12) else listOf(0, 2, 3, 5, 7, 8, 10, 12)
            val stepTags = if (isMajor) listOf("W", "W", "H", "W", "W", "W", "H") else listOf("W", "H", "W", "W", "H", "W", "W")
            val spellings = if (isMajor) key.majorScaleSpellings else key.minorScaleSpellings
            val preferFlats = if (isMajor) key.preferFlatsMajor else key.preferFlatsMinor
            val noteIds = intervals.map { canonicalNoteId(key.tonicMidi + it) }
            val nodes = noteIds.mapIndexed { idx, noteId ->
                LessonFormulaNode(
                    noteId = noteId,
                    displayLabel = spellings.getOrElse(idx) { displayNoteName(noteId, preferFlats) },
                    stepTag = stepTags.getOrNull(idx),
                )
            }
            val builtSteps = (0 until 7).map { idx ->
                val semitones = intervals[idx + 1] - intervals[idx]
                val intervalType = if (semitones == 1) "Half Step (H)" else "Whole Step (W)"
                ScaleLessonStep(
                    stepNumber = idx + 1,
                    fromNoteId = noteIds[idx],
                    targetNoteId = noteIds[idx + 1],
                    intervalType = intervalType,
                    semitones = semitones,
                    completedNoteIds = noteIds.subList(0, idx + 1),
                )
            }
            base.copy(
                unitTag = if (isMajor) "UNIT 3 • KEY OF ${key.shortLabel}" else "UNIT 4 • ${key.minorDisplayName.uppercase()}",
                title = if (isMajor) "${key.majorDisplayName} Scale Formula" else "Natural Minor: ${key.minorDisplayName} Scale",
                preferFlats = preferFlats,
                keyId = key.id,
                tonicMidi = key.tonicMidi,
                keySignatureLabel = if (isMajor) "${key.majorDisplayName} (${key.keySignatureSummary})" else "${key.minorDisplayName} (Aeolian)",
                formulaNodes = nodes,
                steps = builtSteps,
                fullPlaybackChordsMidi = intervals.map { listOf(key.tonicMidi + it) },
            )
        }

        return when (clefMode) {
            StaffClefMode.Treble -> transposedBase
            StaffClefMode.Alto, StaffClefMode.Tenor -> transposedBase.copy(
                keySignatureLabel = "${transposedBase.keySignatureLabel} • ${clefMode.label}",
            )
            StaffClefMode.GrandStaff -> transposedBase.copy(
                keySignatureLabel = "${transposedBase.keySignatureLabel} • Grand Staff",
            )
            StaffClefMode.Bass -> {
                val shiftedNodes = transposedBase.formulaNodes.map { node ->
                    node.copy(noteId = StaffNoteCatalog.shiftNoteIdByOctaves(node.noteId, -1))
                }
                val shiftedSteps = transposedBase.steps.map { step ->
                    val isBassStaffUnit = transposedBase.id == "unit_1_staff"
                    step.copy(
                        fromNoteId = StaffNoteCatalog.shiftNoteIdByOctaves(step.fromNoteId, -1),
                        targetNoteId = StaffNoteCatalog.shiftNoteIdByOctaves(step.targetNoteId, -1),
                        completedNoteIds = step.completedNoteIds.map { id ->
                            StaffNoteCatalog.shiftNoteIdByOctaves(id, -1)
                        },
                        intervalType = if (isBassStaffUnit) {
                            bassStaffIntervalType(step.stepNumber, step.intervalType)
                        } else {
                            step.intervalType
                        },
                        promptOverride = if (isBassStaffUnit) {
                            bassStaffPrompt(step.stepNumber, step.promptOverride)
                        } else {
                            step.promptOverride
                        },
                    )
                }
                val isBassStaffUnit = transposedBase.id == "unit_1_staff"
                transposedBase.copy(
                    pathSubtitle = if (isBassStaffUnit) "Bass Clef Lines & Spaces • 5 Steps" else transposedBase.pathSubtitle,
                    formulaBadge = if (isBassStaffUnit) "G–B–D–F–A" else transposedBase.formulaBadge,
                    tonicMidi = (transposedBase.tonicMidi - 12).coerceAtLeast(24),
                    keySignatureLabel = if (isBassStaffUnit) {
                        "Bass Staff (4/4)"
                    } else {
                        "${transposedBase.keySignatureLabel} • Bass Clef"
                    },
                    formulaNodes = shiftedNodes,
                    steps = shiftedSteps,
                    fullPlaybackChordsMidi = transposedBase.fullPlaybackChordsMidi.map { chord ->
                        chord.map { (it - 12).coerceAtLeast(24) }
                    },
                )
            }
        }
    }

    private fun bassStaffIntervalType(stepNumber: Int, fallback: String): String = when (stepNumber) {
        1 -> "Third Space (E3)"
        2 -> "Clef Line (F3)"
        3 -> "Top Space (G3)"
        4 -> "Top Line (A3)"
        5 -> "Middle C Ledger (C4)"
        else -> fallback
    }

    private fun bassStaffPrompt(stepNumber: Int, fallback: String?): String? = when (stepNumber) {
        1 -> "Identify E3 in the third space of the bass staff from C3:"
        2 -> "Locate F3 on the fourth line straddled by the bass clef dots:"
        3 -> "Find G3 resting in the top space of the bass staff:"
        4 -> "Tap A3 perched on the top line of the bass staff:"
        5 -> "Leap up to Middle C (C4) on the ledger line above the bass staff:"
        else -> fallback
    }

    fun midiForNoteId(noteId: String): Int {
        pianoNotes.firstOrNull { it.id == noteId }?.let { return it.midiNote }
        val lastChar = noteId.lastOrNull() ?: return 60
        val octave = lastChar.digitToIntOrNull() ?: return 60
        val pitchPrefix = noteId.dropLast(1)
        val semitone = sharpNoteIds.indexOf(pitchPrefix)
        if (semitone < 0) return 60
        return (octave + 1) * 12 + semitone
    }

    fun semitoneDistanceFrom(fromNoteId: String, toNoteId: String): Int =
        abs(midiForNoteId(toNoteId) - midiForNoteId(fromNoteId))

    fun semitoneDistanceFromD(noteId: String): Int =
        semitoneDistanceFrom("D", noteId)

    fun isTargetWholeStepFromD(noteId: String): Boolean = noteId == "E"

    fun displayNoteName(noteId: String, preferFlats: Boolean = false): String {
        val midi = midiForNoteId(noteId)
        return pitchDisplayName(midi, preferSharps = !preferFlats)
    }

    private fun buildDiatonicChords(
        tonicMidi: Int,
        i: String,
        ii: String,
        iii: String,
        iv: String,
        v7: String,
        vi: String,
        vii: String,
    ): List<DiatonicChord> = listOf(
        DiatonicChord("I", i, "TONIC", TagAccentType.Primary, listOf(tonicMidi, tonicMidi + 4, tonicMidi + 7)),
        DiatonicChord("ii", ii, "SUPERTON", TagAccentType.Secondary, listOf(tonicMidi + 2, tonicMidi + 5, tonicMidi + 9)),
        DiatonicChord("iii", iii, "MEDIANT", TagAccentType.Primary, listOf(tonicMidi + 4, tonicMidi + 7, tonicMidi + 11)),
        DiatonicChord("IV", iv, "SUBDOM", TagAccentType.Secondary, listOf(tonicMidi + 5, tonicMidi + 9, tonicMidi + 12)),
        DiatonicChord("V(7)", v7, "DOMINANT", TagAccentType.Tertiary, listOf(tonicMidi + 7, tonicMidi + 11, tonicMidi + 14, tonicMidi + 17)),
        DiatonicChord("vi", vi, "SUBMED", TagAccentType.Secondary, listOf(tonicMidi + 9, tonicMidi + 12, tonicMidi + 16)),
        DiatonicChord("vii°", vii, "LEADING TONE", TagAccentType.Primary, listOf(tonicMidi + 11, tonicMidi + 14, tonicMidi + 17)),
    )

    private fun buildCadenceChords(tonicMidi: Int): List<List<Int>> = listOf(
        listOf(tonicMidi, tonicMidi + 4, tonicMidi + 7),
        listOf(tonicMidi + 5, tonicMidi + 9, tonicMidi + 12),
        listOf(tonicMidi + 7, tonicMidi + 11, tonicMidi + 14, tonicMidi + 17),
        listOf(tonicMidi, tonicMidi + 4, tonicMidi + 7, tonicMidi + 12),
    )

    private fun makeCircleKey(
        majorName: String,
        shortMajor: String,
        relativeMinor: String,
        shortMinor: String,
        keySignatureLabel: String,
        tonicMidi: Int,
        chords: List<String>,
        cadenceLabel: String,
    ): CircleKeyInfo = CircleKeyInfo(
        majorName = majorName,
        shortMajor = shortMajor,
        relativeMinor = relativeMinor,
        shortMinor = shortMinor,
        keySignatureLabel = keySignatureLabel,
        diatonicChords = buildDiatonicChords(
            tonicMidi = tonicMidi,
            i = chords[0],
            ii = chords[1],
            iii = chords[2],
            iv = chords[3],
            v7 = chords[4],
            vi = chords[5],
            vii = chords[6],
        ),
        cadenceLabel = cadenceLabel,
        tonicMidiNotes = listOf(tonicMidi, tonicMidi + 4, tonicMidi + 7, tonicMidi + 12),
        cadenceChordsMidi = buildCadenceChords(tonicMidi),
    )

    val circleKeys: List<CircleKeyInfo> = listOf(
        makeCircleKey(
            "C Major", "C", "A Minor", "Am", "0 Sharps / Flats • Diatonic", 60,
            listOf("C", "Dm", "Em", "F", "G7", "Am", "Bdim"),
            "I – IV – V – I (C – F – G7 – C)",
        ),
        makeCircleKey(
            "G Major", "G", "E Minor", "Em", "1 Sharp (F♯) • Diatonic", 55,
            listOf("G", "Am", "Bm", "C", "D7", "Em", "F♯dim"),
            "I – IV – V – I (G – C – D7 – G)",
        ),
        makeCircleKey(
            "D Major", "D", "B Minor", "Bm", "2 Sharps (F♯, C♯) • Diatonic", 62,
            listOf("D", "Em", "F♯m", "G", "A7", "Bm", "C♯dim"),
            "I – IV – V – I (D – G – A7 – D)",
        ),
        makeCircleKey(
            "A Major", "A", "F♯ Minor", "F♯m", "3 Sharps (F♯, C♯, G♯) • Diatonic", 57,
            listOf("A", "Bm", "C♯m", "D", "E7", "F♯m", "G♯dim"),
            "I – IV – V – I (A – D – E7 – A)",
        ),
        makeCircleKey(
            "E Major", "E", "C♯ Minor", "C♯m", "4 Sharps (F♯, C♯, G♯, D♯) • Diatonic", 64,
            listOf("E", "F♯m", "G♯m", "A", "B7", "C♯m", "D♯dim"),
            "I – IV – V – I (E – A – B7 – E)",
        ),
        makeCircleKey(
            "B Major", "B", "G♯ Minor", "G♯m", "5 Sharps (F♯–A♯) • Diatonic", 59,
            listOf("B", "C♯m", "D♯m", "E", "F♯7", "G♯m", "A♯dim"),
            "I – IV – V – I (B – E – F♯7 – B)",
        ),
        makeCircleKey(
            "F♯ / G♭ Major", "F♯/G♭", "D♯ Minor", "D♯m", "6 Sharps / 6 Flats • Enharmonic", 66,
            listOf("F♯", "G♯m", "A♯m", "B", "C♯7", "D♯m", "E♯dim"),
            "I – IV – V – I (F♯ – B – C♯7 – F♯)",
        ),
        makeCircleKey(
            "D♭ Major", "D♭", "B♭ Minor", "B♭m", "5 Flats (B♭–G♭) • Diatonic", 61,
            listOf("D♭", "E♭m", "Fm", "G♭", "A♭7", "B♭m", "Cdim"),
            "I – IV – V – I (D♭ – G♭ – A♭7 – D♭)",
        ),
        makeCircleKey(
            "A♭ Major", "A♭", "F Minor", "Fm", "4 Flats (B♭, E♭, A♭, D♭) • Diatonic", 56,
            listOf("A♭", "B♭m", "Cm", "D♭", "E♭7", "Fm", "Gdim"),
            "I – IV – V – I (A♭ – D♭ – E♭7 – A♭)",
        ),
        makeCircleKey(
            "E♭ Major", "E♭", "C Minor", "Cm", "3 Flats (B♭, E♭, A♭) • Diatonic", 63,
            listOf("E♭", "Fm", "Gm", "A♭", "B♭7", "Cm", "Ddim"),
            "I – IV – V – I (E♭ – A♭ – B♭7 – E♭)",
        ),
        makeCircleKey(
            "B♭ Major", "B♭", "G Minor", "Gm", "2 Flats (B♭, E♭) • Diatonic", 58,
            listOf("B♭", "Cm", "Dm", "E♭", "F7", "Gm", "Adim"),
            "I – IV – V – I (B♭ – E♭ – F7 – B♭)",
        ),
        makeCircleKey(
            "F Major", "F", "D Minor", "Dm", "1 Flat (B♭) • Diatonic", 65,
            listOf("F", "Gm", "Am", "B♭", "C7", "Dm", "Edim"),
            "I – IV – V – I (F – B♭ – C7 – F)",
        ),
    )

    private val chromaticFlatNames = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")
    private val chromaticDisplayNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val sharpSpellingMap = mapOf(
        "Db" to "C♯",
        "Eb" to "D♯",
        "Gb" to "F♯",
        "Ab" to "G♯",
        "Bb" to "A♯",
    )

    private fun pitchKeyId(midi: Int): String = chromaticFlatNames[((midi % 12) + 12) % 12]

    private fun pitchDisplayName(midi: Int, preferSharps: Boolean): String {
        val idx = ((midi % 12) + 12) % 12
        val base = chromaticFlatNames[idx]
        return if (preferSharps) sharpSpellingMap[base] ?: base else chromaticDisplayNames[idx]
    }

    private fun buildQuizQuestion(
        index: Int,
        tonicLabel: String,
        tonicMidi: Int,
        targetQuality: TriadQuality,
    ): EarQuizQuestion {
        val preferSharps = tonicLabel in setOf("D", "A", "E", "G")
        val options = TriadQuality.entries.map { quality ->
            val midis = quality.intervals.map { tonicMidi + it }
            val noteNames = midis.mapIndexed { pos, m ->
                val useSharp = preferSharps || (quality == TriadQuality.Augmented && pos == 2)
                pitchDisplayName(m, preferSharps = useSharp)
            }
            ChordQuizOption(
                letter = quality.letter,
                title = "$tonicLabel ${quality.label}",
                formula = quality.formula,
                notes = noteNames.joinToString(" • "),
                intervalBadge = quality.intervalBadge,
                highlightedPitchClasses = midis.map { pitchKeyId(it) }.toSet(),
                thirdAccentNote = pitchKeyId(midis[1]),
                thirdIntervalSymbol = quality.thirdIntervalSymbol,
                moodQuote = quality.moodQuote,
                isCorrect = quality == targetQuality,
            )
        }
        return EarQuizQuestion(
            index = index,
            tonicLabel = tonicLabel,
            tonicMidi = tonicMidi,
            targetQuality = targetQuality,
            targetMidiNotes = targetQuality.intervals.map { tonicMidi + it },
            options = options,
        )
    }

    val earQuizDeck: List<EarQuizQuestion> = listOf(
        buildQuizQuestion(0, "C", 60, TriadQuality.Minor),
        buildQuizQuestion(1, "G", 55, TriadQuality.Major),
        buildQuizQuestion(2, "F", 65, TriadQuality.Diminished),
        buildQuizQuestion(3, "D", 62, TriadQuality.Augmented),
        buildQuizQuestion(4, "A", 57, TriadQuality.Minor),
        buildQuizQuestion(5, "E♭", 63, TriadQuality.Major),
        buildQuizQuestion(6, "B♭", 58, TriadQuality.Minor),
        buildQuizQuestion(7, "E", 64, TriadQuality.Diminished),
        buildQuizQuestion(8, "A♭", 56, TriadQuality.Augmented),
        buildQuizQuestion(9, "C", 60, TriadQuality.Major),
    )

    private fun buildSeventhQuizQuestion(
        index: Int,
        tonicLabel: String,
        tonicMidi: Int,
        targetQuality: SeventhQuality,
    ): EarQuizQuestion {
        val preferSharps = tonicLabel in setOf("D", "A", "E", "G", "B", "F♯")
        val options = SeventhQuality.entries.map { quality ->
            val midis = quality.intervals.map { tonicMidi + it }
            val noteNames = midis.mapIndexed { pos, m ->
                val useSharp = when (quality) {
                    SeventhQuality.MajorSeventh, SeventhQuality.DominantSeventh -> preferSharps
                    SeventhQuality.MinorSeventh -> tonicLabel in setOf("B", "F♯") && (pos == 0 || pos == 2)
                    SeventhQuality.HalfDiminished -> tonicLabel == "F♯" && pos == 0
                }
                pitchDisplayName(m, preferSharps = useSharp)
            }
            val accentMidi = when (quality) {
                SeventhQuality.MajorSeventh, SeventhQuality.DominantSeventh -> midis[3]
                SeventhQuality.MinorSeventh -> midis[1]
                SeventhQuality.HalfDiminished -> midis[2]
            }
            ChordQuizOption(
                letter = quality.letter,
                title = "$tonicLabel ${quality.label}",
                formula = quality.formula,
                notes = noteNames.joinToString(" • "),
                intervalBadge = quality.intervalBadge,
                highlightedPitchClasses = midis.map { pitchKeyId(it) }.toSet(),
                thirdAccentNote = pitchKeyId(accentMidi),
                thirdIntervalSymbol = quality.thirdIntervalSymbol,
                moodQuote = quality.moodQuote,
                isCorrect = quality == targetQuality,
            )
        }
        return EarQuizQuestion(
            index = index,
            tonicLabel = tonicLabel,
            tonicMidi = tonicMidi,
            targetSeventhQuality = targetQuality,
            targetMidiNotes = targetQuality.intervals.map { tonicMidi + it },
            options = options,
        )
    }

    val seventhEarQuizDeck: List<EarQuizQuestion> = listOf(
        buildSeventhQuizQuestion(0, "C", 60, SeventhQuality.MajorSeventh),
        buildSeventhQuizQuestion(1, "G", 55, SeventhQuality.DominantSeventh),
        buildSeventhQuizQuestion(2, "D", 62, SeventhQuality.MinorSeventh),
        buildSeventhQuizQuestion(3, "B", 59, SeventhQuality.HalfDiminished),
        buildSeventhQuizQuestion(4, "F", 65, SeventhQuality.MajorSeventh),
        buildSeventhQuizQuestion(5, "A", 57, SeventhQuality.MinorSeventh),
        buildSeventhQuizQuestion(6, "E♭", 63, SeventhQuality.DominantSeventh),
        buildSeventhQuizQuestion(7, "F♯", 66, SeventhQuality.HalfDiminished),
    )

    fun earQuizDeckFor(mode: EarDeckMode): List<EarQuizQuestion> =
        when (mode) {
            EarDeckMode.Triads -> earQuizDeck
            EarDeckMode.SeventhChords -> seventhEarQuizDeck
            else -> earQuizDeck
        }

    val chordQuizOptions: List<ChordQuizOption> = earQuizDeck.first().options

    val scaleFormulas: List<ScaleFormulaItem> = listOf(
        ScaleFormulaItem(
            name = "Natural Minor (Aeolian)",
            tag = "Modal vi",
            tagAccentType = TagAccentType.Secondary,
            pattern = "W - H - W - W - H - W - W",
            degrees = "1 2 ♭3 4 5 ♭6 ♭7",
            category = ScaleCategory.MajorMinor,
            midiIntervals = listOf(0, 2, 3, 5, 7, 8, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Major Pentatonic",
            tag = "Bright & Universal",
            tagAccentType = TagAccentType.Primary,
            pattern = "1 - 2 - 3 - 5 - 6",
            degrees = "No 4th or 7th Avoids",
            category = ScaleCategory.MajorMinor,
            midiIntervals = listOf(0, 2, 4, 7, 9, 12),
        ),
        ScaleFormulaItem(
            name = "Blues Scale",
            tag = "Tritone Tension",
            tagAccentType = TagAccentType.Tertiary,
            pattern = "1 - ♭3 - 4 - ♭5 - 5 - ♭7",
            degrees = "Blue note (♭5)",
            category = ScaleCategory.MajorMinor,
            midiIntervals = listOf(0, 3, 5, 6, 7, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Major Scale (Ionian)",
            tag = "Diatonic I",
            tagAccentType = TagAccentType.Primary,
            pattern = "W - W - H - W - W - W - H",
            degrees = "1 2 3 4 5 6 7",
            category = ScaleCategory.MajorMinor,
            midiIntervals = listOf(0, 2, 4, 5, 7, 9, 11, 12),
        ),
        ScaleFormulaItem(
            name = "Harmonic Minor",
            tag = "Raised 7th",
            tagAccentType = TagAccentType.Tertiary,
            pattern = "W - H - W - W - H - 3H - H",
            degrees = "1 2 ♭3 4 5 ♭6 7",
            category = ScaleCategory.MajorMinor,
            midiIntervals = listOf(0, 2, 3, 5, 7, 8, 11, 12),
        ),
        ScaleFormulaItem(
            name = "Dorian Mode",
            tag = "Modal ii",
            tagAccentType = TagAccentType.Secondary,
            pattern = "W - H - W - W - W - H - W",
            degrees = "1 2 ♭3 4 5 6 ♭7",
            category = ScaleCategory.Modes,
            midiIntervals = listOf(0, 2, 3, 5, 7, 9, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Phrygian Mode",
            tag = "Modal iii",
            tagAccentType = TagAccentType.Tertiary,
            pattern = "H - W - W - W - H - W - W",
            degrees = "1 ♭2 ♭3 4 5 ♭6 ♭7",
            category = ScaleCategory.Modes,
            midiIntervals = listOf(0, 1, 3, 5, 7, 8, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Lydian Mode",
            tag = "Modal IV",
            tagAccentType = TagAccentType.Primary,
            pattern = "W - W - W - H - W - W - H",
            degrees = "1 2 3 ♯4 5 6 7",
            category = ScaleCategory.Modes,
            midiIntervals = listOf(0, 2, 4, 6, 7, 9, 11, 12),
        ),
        ScaleFormulaItem(
            name = "Mixolydian Mode",
            tag = "Modal V",
            tagAccentType = TagAccentType.Secondary,
            pattern = "W - W - H - W - W - H - W",
            degrees = "1 2 3 4 5 6 ♭7",
            category = ScaleCategory.Modes,
            midiIntervals = listOf(0, 2, 4, 5, 7, 9, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Minor Pentatonic",
            tag = "5-Note Core",
            tagAccentType = TagAccentType.Secondary,
            pattern = "1 - ♭3 - 4 - 5 - ♭7",
            degrees = "Root Minor Frame",
            category = ScaleCategory.PentaBlues,
            midiIntervals = listOf(0, 3, 5, 7, 10, 12),
        ),
        ScaleFormulaItem(
            name = "Major Pentatonic",
            tag = "Bright & Universal",
            tagAccentType = TagAccentType.Primary,
            pattern = "1 - 2 - 3 - 5 - 6",
            degrees = "No 4th or 7th Avoids",
            category = ScaleCategory.PentaBlues,
            midiIntervals = listOf(0, 2, 4, 7, 9, 12),
        ),
        ScaleFormulaItem(
            name = "Blues Scale",
            tag = "Tritone Tension",
            tagAccentType = TagAccentType.Tertiary,
            pattern = "1 - ♭3 - 4 - ♭5 - 5 - ♭7",
            degrees = "Blue note (♭5)",
            category = ScaleCategory.PentaBlues,
            midiIntervals = listOf(0, 3, 5, 6, 7, 10, 12),
        ),
    )

    val progressionPresets: List<ProgressionPreset> = listOf(
        ProgressionPreset(
            id = "authentic",
            name = "I – IV – V – I",
            tag = "Classical",
            chordIndices = listOf(0, 3, 4, 0),
            description = "Authentic cadence resolution",
        ),
        ProgressionPreset(
            id = "jazz_251",
            name = "ii – V – I – vi",
            tag = "Jazz ii–V–I",
            chordIndices = listOf(1, 4, 0, 5),
            description = "Essential jazz turnaround",
        ),
        ProgressionPreset(
            id = "pop_axis",
            name = "I – V – vi – IV",
            tag = "Pop Axis",
            chordIndices = listOf(0, 4, 5, 3),
            description = "Modern anthem progression",
        ),
        ProgressionPreset(
            id = "fifties",
            name = "I – vi – IV – V",
            tag = "50s Ballad",
            chordIndices = listOf(0, 5, 3, 4),
            description = "Classic doo-wop harmony",
        ),
        ProgressionPreset(
            id = "canon",
            name = "I – V – vi – iii",
            tag = "Canon",
            chordIndices = listOf(0, 4, 5, 2),
            description = "Descending Baroque bass motion",
        ),
    )

    fun resolveProgressionChords(key: CircleKeyInfo, chordIndices: List<Int>): List<DiatonicChord> =
        chordIndices.map { idx -> key.diatonicChords[idx.coerceIn(0, key.diatonicChords.lastIndex)] }

    fun formulasFor(category: ScaleCategory, query: String): List<ScaleFormulaItem> {
        val base = scaleFormulas.filter { it.category == category }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return base
        return base.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.tag.contains(trimmed, ignoreCase = true) ||
                it.degrees.contains(trimmed, ignoreCase = true)
        }
    }
}
