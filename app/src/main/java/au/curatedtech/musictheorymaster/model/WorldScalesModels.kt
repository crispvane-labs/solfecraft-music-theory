package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer

data class WorldScaleEntry(
    val id: String,
    val name: String,
    val shortName: String,
    val region: String,
    val intervals: List<Int>,
    val stepFormula: String,
    val droneIntervalSt: Int,
    val characterNote: String,
)

data class WorldScaleQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val scaleId: String,
)

object WorldScalesEngine {

    private val pcNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val rootOptions: List<Pair<String, Int>> = listOf(
        "C4" to 60,
        "D4" to 62,
        "E4" to 64,
        "F4" to 65,
        "G4" to 67,
        "A4" to 69,
    )

    val catalog: List<WorldScaleEntry> = listOf(
        WorldScaleEntry(
            id = "hirajoshi",
            name = "Hirajoshi Pentatonic",
            shortName = "Hirajoshi",
            region = "Japan • Koto",
            intervals = listOf(0, 2, 3, 7, 8),
            stepFormula = "W – H – M3 – H – M3",
            droneIntervalSt = 7,
            characterNote = "Meditative 5-tone Japanese scale pairing minor 2nd tension above 1 and 5.",
        ),
        WorldScaleEntry(
            id = "in_sen",
            name = "In-Sen Pentatonic",
            shortName = "In-Sen",
            region = "Japan • Shakuhachi",
            intervals = listOf(0, 1, 5, 7, 10),
            stepFormula = "H – M3 – W – m3 – W",
            droneIntervalSt = 7,
            characterNote = "Evocative bamboo-flute hexatonic/pentatonic color opening with a haunting flat-2.",
        ),
        WorldScaleEntry(
            id = "kumoi",
            name = "Kumoi Pentatonic",
            shortName = "Kumoi",
            region = "Japan • Silk Strings",
            intervals = listOf(0, 2, 3, 7, 9),
            stepFormula = "W – H – M3 – W – m3",
            droneIntervalSt = 7,
            characterNote = "Replaces ♭6 of Hirajoshi with natural 6th, sounding Dorian-tinged.",
        ),
        WorldScaleEntry(
            id = "hijaz",
            name = "Maqam Hijaz (Phrygian Dom.)",
            shortName = "Hijaz",
            region = "Middle East",
            intervals = listOf(0, 1, 4, 5, 7, 8, 10),
            stepFormula = "H – A2 – H – W – H – W – W",
            droneIntervalSt = 7,
            characterNote = "Signature augmented-2nd leap (♭2 → ♮3) glowing with eastern warmth.",
        ),
        WorldScaleEntry(
            id = "hungarian_minor",
            name = "Hungarian / Gypsy Minor",
            shortName = "Hungarian Min",
            region = "Central Europe",
            intervals = listOf(0, 2, 3, 6, 7, 8, 11),
            stepFormula = "W – H – A2 – H – H – A2 – H",
            droneIntervalSt = 7,
            characterNote = "Dramatic twin augmented-2nd intervals (♭3→♯4 and ♭6→♮7) favored by Liszt & Bartók.",
        ),
        WorldScaleEntry(
            id = "pelog",
            name = "Pelog Pentatonic Selisir",
            shortName = "Pelog Selisir",
            region = "Indonesia • Gamelan",
            intervals = listOf(0, 1, 3, 7, 8),
            stepFormula = "H – W – M3 – H – M3",
            droneIntervalSt = 7,
            characterNote = "12-TET approximation of Javanese/Balinese Gamelan 5-note bronze metallophone mode.",
        ),
        WorldScaleEntry(
            id = "bhairav",
            name = "Raga Bhairav (Double Harm.)",
            shortName = "Raga Bhairav",
            region = "North India",
            intervals = listOf(0, 1, 4, 5, 7, 8, 11),
            stepFormula = "H – A2 – H – W – H – A2 – H",
            droneIntervalSt = 7,
            characterNote = "Majestic sunrise raga uniting flat-2 & flat-6 with natural 3rd & leading tone 7th.",
        ),
        WorldScaleEntry(
            id = "kalyani",
            name = "Raga Kalyani (Yaman / Lydian)",
            shortName = "Raga Kalyani",
            region = "South India",
            intervals = listOf(0, 2, 4, 6, 7, 9, 11),
            stepFormula = "W – W – W – H – W – W – H",
            droneIntervalSt = 7,
            characterNote = "Luminous evening raga defined by its soaring Prati Madhyamam (raised ♯4).",
        ),
        WorldScaleEntry(
            id = "whole_tone",
            name = "Whole-Tone Symmetrical",
            shortName = "Whole-Tone",
            region = "Impressionist",
            intervals = listOf(0, 2, 4, 6, 8, 10),
            stepFormula = "W – W – W – W – W – W",
            droneIntervalSt = 4,
            characterNote = "Equal-spaced 2-semitone steps with zero Perfect 5ths (Debussy dreaming mist).",
        ),
        WorldScaleEntry(
            id = "octatonic_hw",
            name = "Octatonic (Half–Whole)",
            shortName = "Octatonic H–W",
            region = "Modernist / Jazz",
            intervals = listOf(0, 1, 3, 4, 6, 7, 9, 10),
            stepFormula = "H – W – H – W – H – W – H – W",
            droneIntervalSt = 7,
            characterNote = "8-note symmetrical cycle powering Stravinsky chords and dominant ♭9♯9 jazz solos.",
        ),
    )

    val quizQuestions: List<WorldScaleQuizQuestion> = listOf(
        WorldScaleQuizQuestion(
            id = "wq_bhairav_a2",
            prompt = "Which scale (Double Harmonic Major / Raga Bhairav) features TWO augmented 2nds flanking 1–4–5?",
            options = listOf("Raga Bhairav", "Whole-Tone", "Kumoi Pentatonic", "Major Pentatonic"),
            correctIndex = 0,
            explanation = "Bhairav uses ♭2→♮3 and ♭6→♮7 (two glowing augmented-2nd steps).",
            scaleId = "bhairav",
        ),
        WorldScaleQuizQuestion(
            id = "wq_hirajoshi_intervals",
            prompt = "How many pitch classes per octave comprise the traditional Japanese Hirajoshi Koto tuning?",
            options = listOf("5 pitches (Pentatonic)", "7 pitches", "8 pitches", "12 pitches"),
            correctIndex = 0,
            explanation = "Hirajoshi spans 5 distinct pitch classes (e.g., C–D–E♭–G–A♭).",
            scaleId = "hirajoshi",
        ),
        WorldScaleQuizQuestion(
            id = "wq_whole_tone",
            prompt = "Why does the Whole-Tone scale sound weightless without tonal cadence gravity?",
            options = listOf(
                "It has zero half-steps and zero Perfect 5ths",
                "It has three leading tones",
                "It consists purely of minor 2nds",
                "It swaps Major for minor thirds",
            ),
            correctIndex = 0,
            explanation = "Uniform whole steps eliminate half-step leading tones and tonic–dominant fifths.",
            scaleId = "whole_tone",
        ),
        WorldScaleQuizQuestion(
            id = "wq_hungarian_minor",
            prompt = "Compared to Harmonic Minor, which degree is raised in Hungarian Minor to create a bright dramatic push to V?",
            options = listOf("Raised ♯4", "Lowered ♭2", "Lowered ♭5", "Raised ♯2"),
            correctIndex = 0,
            explanation = "Hungarian Minor takes Harmonic Minor (1–2–♭3–4–5–♭6–7) and raises the 4th degree to ♯4.",
            scaleId = "hungarian_minor",
        ),
        WorldScaleQuizQuestion(
            id = "wq_kalyani_mode",
            prompt = "Raga Kalyani / Yaman maps in Western modal theory to which bright mode?",
            options = listOf("Lydian (raised ♯4)", "Phrygian (♭2)", "Locrian (♭2, ♭5)", "Aeolian (♭3, ♭6, ♭7)"),
            correctIndex = 0,
            explanation = "Kalyani centers on Prati Madhyamam (raised ♯4), matching Western Lydian.",
            scaleId = "kalyani",
        ),
        WorldScaleQuizQuestion(
            id = "wq_octatonic_size",
            prompt = "How many unique notes per octave appear in the symmetrical Octatonic Half–Whole scale?",
            options = listOf("8 notes", "5 notes", "6 notes", "7 notes"),
            correctIndex = 0,
            explanation = "Alternating H–W steps fit exactly 8 pitch classes cleanly inside one 12-semitone octave.",
            scaleId = "octatonic_hw",
        ),
    )

    fun scaleById(id: String): WorldScaleEntry =
        catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun scaleMidis(
        rootMidi: Int,
        scale: WorldScaleEntry,
    ): List<Int> {
        val safeRoot = rootMidi.coerceIn(48, 72)
        return scale.intervals.map { (safeRoot + it).coerceIn(48, 88) } + (safeRoot + 12).coerceIn(48, 88)
    }

    fun scalePitchNames(
        rootMidi: Int,
        scale: WorldScaleEntry,
    ): List<String> {
        val rootPc = ((rootMidi % 12) + 12) % 12
        return scale.intervals.map { st ->
            pcNames[(rootPc + st) % 12]
        }
    }

    fun droneFrequenciesHz(
        rootMidi: Int,
        scale: WorldScaleEntry,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): List<Double> {
        val safeRoot = rootMidi.coerceIn(48, 72)
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val lowRoot = PianoSynthesizer.midiToFrequency((safeRoot - 12).coerceIn(36, 60), safeA4)
        val fifthVoice = PianoSynthesizer.midiToFrequency((safeRoot - 12 + scale.droneIntervalSt).coerceIn(36, 72), safeA4)
        return listOf(lowRoot.coerceIn(20.0, 8_000.0), fifthVoice.coerceIn(20.0, 8_000.0))
    }

    fun droneAndScaleFrequenciesHz(
        rootMidi: Int,
        scale: WorldScaleEntry,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): List<Double> {
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val drone = droneFrequenciesHz(rootMidi, scale, safeA4)
        val scaleFreqs = scaleMidis(rootMidi, scale).map { m ->
            PianoSynthesizer.midiToFrequency(m, safeA4).coerceIn(20.0, 8_000.0)
        }
        return (drone + scaleFreqs).take(PianoSynthesizer.MAX_CHORD_VOICES)
    }
}
