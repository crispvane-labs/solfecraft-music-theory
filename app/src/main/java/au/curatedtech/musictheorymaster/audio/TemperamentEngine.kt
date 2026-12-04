package au.curatedtech.musictheorymaster.audio

import kotlin.math.pow

enum class HistoricalTemperament(
    val id: String,
    val label: String,
    val shortLabel: String,
    val era: String,
    val summary: String,
    val centOffsets: DoubleArray,
) {
    Equal12Tet(
        id = "12tet",
        label = "12-Tone Equal (12-TET)",
        shortLabel = "12-TET",
        era = "Modern Standard",
        summary = "Every semitone is exactly 100 cents. Major thirds beat noticeably (+13.7¢ sharp vs. pure 5:4), while every key sounds equally in tune.",
        centOffsets = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
    ),
    JustIntonation5Limit(
        id = "just_5limit",
        label = "5-Limit Just Intonation",
        shortLabel = "5-Limit Just",
        era = "Pure Harmonic Ratios",
        summary = "Tuned to pure integer ratios relative to tonic (5:4 third = -13.7¢, 3:2 fifth = +2.0¢). Tonic triads lock completely beat-free.",
        centOffsets = doubleArrayOf(0.0, 11.73, 3.91, 15.64, -13.69, -1.96, -9.78, 1.96, 13.69, -15.64, 17.60, -11.73),
    ),
    Pythagorean(
        id = "pythagorean",
        label = "Pythagorean (Pure 3:2 Fifths)",
        shortLabel = "Pythagorean",
        era = "Medieval Organum",
        summary = "Stacks beat-free 3:2 perfect fifths around the circle, pushing major thirds bright and sharp (81:64, +7.8¢).",
        centOffsets = doubleArrayOf(0.0, -9.78, 3.91, -5.87, 7.82, -1.96, 11.73, 1.96, -7.82, 5.87, -3.91, 9.78),
    ),
    QuarterCommaMeantone(
        id = "meantone_qc",
        label = "Quarter-Comma Meantone",
        shortLabel = "Meantone",
        era = "Renaissance Keyboard",
        summary = "Tempers fifths slightly narrow (-5.4¢) to achieve pure beatless 5:4 major thirds (-13.7¢) in common keys, leaving a howling G♯–E♭ Wolf fifth.",
        centOffsets = doubleArrayOf(0.0, -24.0, -6.84, 10.26, -13.69, 3.42, -20.53, -3.42, -27.37, -10.26, 6.84, -17.11),
    ),
    WerckmeisterIII(
        id = "werckmeister_3",
        label = "Werckmeister III (Well-Temp.)",
        shortLabel = "Werckmeister III",
        era = "Baroque (J.S. Bach)",
        summary = "Well-temperament narrows 4 fifths by 1/4 Pythagorean comma so every key signature works without a Wolf while preserving distinct Baroque key colors.",
        centOffsets = doubleArrayOf(0.0, -9.78, -7.82, -5.87, -9.78, -1.96, -11.73, -3.91, -7.82, -11.73, -3.91, -7.82),
    ),
}

data class IntonationQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val freqsA: List<Double>,
    val freqsB: List<Double>,
)

object TemperamentEngine {

    val noteLabels = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun centOffsetFor(
        midiNote: Int,
        temperament: HistoricalTemperament,
        rootPitchClass: Int = 0,
    ): Double {
        val pc = ((midiNote % 12) + 12) % 12
        val safeRoot = ((rootPitchClass % 12) + 12) % 12
        val degree = (pc - safeRoot + 12) % 12
        return temperament.centOffsets[degree]
    }

    fun frequencyHz(
        midiNote: Int,
        temperament: HistoricalTemperament,
        rootPitchClass: Int = 0,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
        extraCents: Double = 0.0,
    ): Double {
        val safeMidi = midiNote.coerceIn(0, 127)
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val safeExtra = if (extraCents.isFinite()) extraCents.coerceIn(-100.0, 100.0) else 0.0
        val equalHz = PianoSynthesizer.midiToFrequency(safeMidi, concertA4Hz = safeA4)
        val offsetCents = centOffsetFor(safeMidi, temperament, rootPitchClass) + safeExtra
        return (equalHz * 2.0.pow(offsetCents / 1200.0)).coerceIn(20.0, 8_000.0)
    }

    fun triadFrequenciesHz(
        rootMidi: Int,
        minor: Boolean,
        temperament: HistoricalTemperament,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): List<Double> {
        val rootPc = ((rootMidi % 12) + 12) % 12
        val intervals = if (minor) listOf(0, 3, 7) else listOf(0, 4, 7)
        return intervals.map { step ->
            frequencyHz(
                midiNote = (rootMidi + step).coerceIn(36, 96),
                temperament = temperament,
                rootPitchClass = rootPc,
                concertA4Hz = concertA4Hz,
            )
        }
    }

    val intonationQuiz: List<IntonationQuizQuestion> = listOf(
        IntonationQuizQuestion(
            id = "inq_just_third",
            prompt = "Compared to modern 12-TET piano tuning, how much lower is a pure Just 5:4 major third?",
            options = listOf(
                "About 13.7 cents flat (eliminating acoustic beating)",
                "About 14 cents sharp",
                "Exactly 0 cents (identical)",
                "50 cents flat (quarter-tone)",
            ),
            correctIndex = 0,
            explanation = "Pure 5:4 = 386.31¢ versus 12-TET 400.00¢ — about 13.7 cents flatter, so string quartets and barbershop choirs flatten major 3rds.",
            freqsA = triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.Equal12Tet),
            freqsB = triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.JustIntonation5Limit),
        ),
        IntonationQuizQuestion(
            id = "inq_pythagorean_third",
            prompt = "In Pythagorean tuning built purely from 3:2 fifths, how does a major third (ditone 81:64) sound?",
            options = listOf(
                "Very wide/sharp (+7.8¢ vs 12-TET, +21.5¢ above pure 5:4)",
                "Pure and completely beatless",
                "Half a semitone narrower than 12-TET",
                "Identical to Quarter-Comma Meantone",
            ),
            correctIndex = 0,
            explanation = "Four 3:2 fifths overshoot the pure 5:4 third by a syntonic comma (~21.5¢), creating strong melodic tension.",
            freqsA = triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.Pythagorean),
            freqsB = triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.JustIntonation5Limit),
        ),
        IntonationQuizQuestion(
            id = "inq_wolf_fifth",
            prompt = "What flaw gives Quarter-Comma Meantone its infamous 'Wolf' interval when modulating to remote keys like A♭ or F♯ Major?",
            options = listOf(
                "Eleven narrowed fifths force the remaining G♯–E♭ fifth ~36 cents too wide",
                "Every octave stretches to 1220 cents",
                "Major thirds are sharper than Pythagorean",
                "It eliminates all fifths except tritone substitutions",
            ),
            correctIndex = 0,
            explanation = "Because 11 fifths are narrowed by 1/4 syntonic comma, the leftover G♯–E♭ fifth absorbs the excess and beats violently.",
            freqsA = listOf(
                frequencyHz(68, HistoricalTemperament.QuarterCommaMeantone, 0),
                frequencyHz(75, HistoricalTemperament.QuarterCommaMeantone, 0),
            ),
            freqsB = listOf(
                frequencyHz(60, HistoricalTemperament.QuarterCommaMeantone, 0),
                frequencyHz(67, HistoricalTemperament.QuarterCommaMeantone, 0),
            ),
        ),
        IntonationQuizQuestion(
            id = "inq_werckmeister",
            prompt = "Why could J.S. Bach write preludes & fugues in all 24 keys under Well-Temperament (e.g., Werckmeister III)?",
            options = listOf(
                "No Wolf fifth exists, yet C Major keeps sweeter 3rds than remote keys",
                "All 12 keys were equalized identically like 12-TET",
                "Only C, G, F, and D were playable",
                "Every fourth was tuned as a tritone",
            ),
            correctIndex = 0,
            explanation = "Well-temperaments divide the comma asymmetrically across a few fifths so all keys work while preserving distinct Affect/key colors.",
            freqsA = triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.WerckmeisterIII),
            freqsB = triadFrequenciesHz(66, minor = false, temperament = HistoricalTemperament.WerckmeisterIII),
        ),
        IntonationQuizQuestion(
            id = "inq_minor_just",
            prompt = "Why do brass and vocal ensembles tune a pure minor 3rd (6:5) slightly HIGHER (+15.6¢ above 12-TET)?",
            options = listOf(
                "315.6¢ (6:5) locks into the 15th/12th/10th overtones beat-free",
                "To make the triad sound like a diminished chord",
                "Because minor 3rds equal 2:1 octaves",
                "12-TET minor 3rds are sharp by 40 cents",
            ),
            correctIndex = 0,
            explanation = "In 12-TET, minor 3rds (300¢) are ~15.6 cents narrower than pure 6:5 (315.6¢), so ensembles gently raise them to lock cleanly.",
            freqsA = triadFrequenciesHz(60, minor = true, temperament = HistoricalTemperament.Equal12Tet),
            freqsB = triadFrequenciesHz(60, minor = true, temperament = HistoricalTemperament.JustIntonation5Limit),
        ),
        IntonationQuizQuestion(
            id = "inq_baroque_a415",
            prompt = "What is the pitch relationship between Historical Baroque A4 = 415 Hz and modern Concert A4 = 440 Hz?",
            options = listOf(
                "Almost exactly one modern equal semitone lower (~101 cents flat)",
                "A full whole tone sharper",
                "One octave lower",
                "Quarter-tone higher",
            ),
            correctIndex = 0,
            explanation = "440 × 2^(-1/12) ≈ 415.30 Hz — Baroque pitch sits roughly one half-step below modern A=440.",
            freqsA = listOf(415.0),
            freqsB = listOf(440.0),
        ),
    )
}
