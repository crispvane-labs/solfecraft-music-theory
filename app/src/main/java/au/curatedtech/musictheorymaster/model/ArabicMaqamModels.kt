package au.curatedtech.musictheorymaster.model

import kotlin.math.pow

data class MaqamDegree(
    val stepIndex: Int,
    val degreeName: String,
    val noteHintC: String,
    val cents24Edo: Int,
    val cents12Tet: Int,
    val isQuarterTone: Boolean,
)

data class ArabicMaqamSpec(
    val id: String,
    val name: String,
    val shortLabel: String,
    val lowerJins: String,
    val upperJins: String,
    val ghammazDegree: String,
    val characterNote: String,
    val degrees: List<MaqamDegree>,
) {
    val quarterToneCount: Int
        get() = degrees.count { it.isQuarterTone }
}

data class MaqamQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ArabicMaqamEngine {

    const val MIN_HZ = 130.0
    const val MAX_HZ = 1200.0
    const val MIN_A4_HZ = 415
    const val MAX_A4_HZ = 466

    val catalog: List<ArabicMaqamSpec> = listOf(
        ArabicMaqamSpec(
            id = "maqam_rast",
            name = "Maqam Rast",
            shortLabel = "Rast",
            lowerJins = "Jins Rast on C (0–200–350–500¢)",
            upperJins = "Jins Rast on G (700–900–1050–1200¢)",
            ghammazDegree = "Nawa (G, 700¢)",
            characterNote = "Proud regal pillar of Arabic music; its neutral 3rd (E𝄳, 350¢) and neutral 7th (B𝄳, 1050¢) lie cleanly halfway between minor and major.",
            degrees = listOf(
                MaqamDegree(0, "Rast", "C", 0, 0, false),
                MaqamDegree(1, "Dukah", "D", 200, 200, false),
                MaqamDegree(2, "Sikah", "E𝄳", 350, 400, true),
                MaqamDegree(3, "Jaharkah", "F", 500, 500, false),
                MaqamDegree(4, "Nawa", "G", 700, 700, false),
                MaqamDegree(5, "Husayni", "A", 900, 900, false),
                MaqamDegree(6, "Awj", "B𝄳", 1050, 1100, true),
                MaqamDegree(7, "Kirdan", "C'", 1200, 1200, false),
            ),
        ),
        ArabicMaqamSpec(
            id = "maqam_bayati",
            name = "Maqam Bayati",
            shortLabel = "Bayati",
            lowerJins = "Jins Bayati on D (0–150–300–500¢)",
            upperJins = "Jins Nahawand on G (500–700–800–1000–1200¢)",
            ghammazDegree = "Nawa (G, 500¢ / ^4)",
            characterNote = "Warm, intimate, soulful maqam anchored by the neutral 2nd (150¢) inside Jins Bayati—flattened compared to European Dorian.",
            degrees = listOf(
                MaqamDegree(0, "Dukah", "D", 0, 0, false),
                MaqamDegree(1, "Sikah", "E𝄳", 150, 200, true),
                MaqamDegree(2, "Jaharkah", "F", 300, 300, false),
                MaqamDegree(3, "Nawa", "G", 500, 500, false),
                MaqamDegree(4, "Husayni", "A", 700, 700, false),
                MaqamDegree(5, "Ajam", "B♭", 800, 800, false),
                MaqamDegree(6, "Muhayyar", "C", 1000, 1000, false),
                MaqamDegree(7, "Kirdan", "D'", 1200, 1200, false),
            ),
        ),
        ArabicMaqamSpec(
            id = "maqam_hijaz",
            name = "Maqam Hijaz",
            shortLabel = "Hijaz",
            lowerJins = "Jins Hijaz on D (0–100–400–500¢)",
            upperJins = "Jins Rast on G (500–700–850–1000–1200¢)",
            ghammazDegree = "Nawa (G, 500¢ / ^4)",
            characterNote = "Captivating desert/call-to-prayer sonority combining a dramatic 300¢ augmented-2nd leap with an upper neutral Rast quarter-tone 6th.",
            degrees = listOf(
                MaqamDegree(0, "Dukah", "D", 0, 0, false),
                MaqamDegree(1, "Zirgulah", "E♭", 100, 100, false),
                MaqamDegree(2, "Hijaz", "F♯", 400, 400, false),
                MaqamDegree(3, "Nawa", "G", 500, 500, false),
                MaqamDegree(4, "Husayni", "A", 700, 700, false),
                MaqamDegree(5, "Awj / Ira", "B𝄳", 850, 900, true),
                MaqamDegree(6, "Muhayyar", "C", 1000, 1000, false),
                MaqamDegree(7, "Kirdan", "D'", 1200, 1200, false),
            ),
        ),
        ArabicMaqamSpec(
            id = "maqam_saba",
            name = "Maqam Saba",
            shortLabel = "Saba",
            lowerJins = "Jins Saba on D (0–150–300–400¢)",
            upperJins = "Jins Hijaz on F (300–400–700–800–1200¢)",
            ghammazDegree = "Jaharkah (F, 300¢ / ^3)",
            characterNote = "Deeply poignant, asymmetrical maqam whose signature diminished-4th lower Jins (D–E𝄳–F–G♭) breaks clean octave symmetry!",
            degrees = listOf(
                MaqamDegree(0, "Dukah", "D", 0, 0, false),
                MaqamDegree(1, "Sikah", "E𝄳", 150, 200, true),
                MaqamDegree(2, "Jaharkah", "F", 300, 300, false),
                MaqamDegree(3, "Hijaz", "G♭", 400, 400, false),
                MaqamDegree(4, "Husayni", "A", 700, 700, false),
                MaqamDegree(5, "Ajam", "B♭", 800, 800, false),
                MaqamDegree(6, "Shahnaz", "D♭", 1100, 1100, false),
                MaqamDegree(7, "Jawab", "D'", 1200, 1200, false),
            ),
        ),
        ArabicMaqamSpec(
            id = "maqam_nahawand",
            name = "Maqam Nahawand",
            shortLabel = "Nahawand",
            lowerJins = "Jins Nahawand on C (0–200–300–500¢)",
            upperJins = "Jins Hijaz on G (700–800–1100–1200¢)",
            ghammazDegree = "Nawa (G, 700¢ / ^5)",
            characterNote = "Zero quarter-tones—bridges Western harmonic minor seamlessly via Jins Nahawand below and Hijaz/Kurd above.",
            degrees = listOf(
                MaqamDegree(0, "Rast", "C", 0, 0, false),
                MaqamDegree(1, "Dukah", "D", 200, 200, false),
                MaqamDegree(2, "Kurd", "E♭", 300, 300, false),
                MaqamDegree(3, "Jaharkah", "F", 500, 500, false),
                MaqamDegree(4, "Nawa", "G", 700, 700, false),
                MaqamDegree(5, "Hisar", "A♭", 800, 800, false),
                MaqamDegree(6, "Mahur", "B", 1100, 1100, false),
                MaqamDegree(7, "Kirdan", "C'", 1200, 1200, false),
            ),
        ),
        ArabicMaqamSpec(
            id = "maqam_kurd",
            name = "Maqam Kurd",
            shortLabel = "Kurd",
            lowerJins = "Jins Kurd on D (0–100–300–500¢)",
            upperJins = "Jins Nahawand on G (500–700–800–1000–1200¢)",
            ghammazDegree = "Nawa (G, 500¢ / ^4)",
            characterNote = "Phrygian-colored modern Arabic lyricism with zero quarter-tones—widely beloved across classic Cairo & Levantine film songs.",
            degrees = listOf(
                MaqamDegree(0, "Dukah", "D", 0, 0, false),
                MaqamDegree(1, "Kurd", "E♭", 100, 100, false),
                MaqamDegree(2, "Jaharkah", "F", 300, 300, false),
                MaqamDegree(3, "Nawa", "G", 500, 500, false),
                MaqamDegree(4, "Husayni", "A", 700, 700, false),
                MaqamDegree(5, "Ajam", "B♭", 800, 800, false),
                MaqamDegree(6, "Muhayyar", "C", 1000, 1000, false),
                MaqamDegree(7, "Kirdan", "D'", 1200, 1200, false),
            ),
        ),
    )

    fun frequenciesHz(
        spec: ArabicMaqamSpec,
        rootMidi: Int = 60,
        concertA4Hz: Int = 440,
        quarterToneMode: Boolean = true,
    ): List<Double> {
        val safeA4 = concertA4Hz.coerceIn(MIN_A4_HZ, MAX_A4_HZ).toDouble()
        val safeRoot = rootMidi.coerceIn(48, 72)
        val rootHz = safeA4 * 2.0.pow((safeRoot - 69) / 12.0)
        return spec.degrees.map { deg ->
            val cents = if (quarterToneMode) deg.cents24Edo else deg.cents12Tet
            (rootHz * 2.0.pow(cents / 1200.0)).coerceIn(MIN_HZ, MAX_HZ)
        }
    }

    fun sayrContourHz(
        spec: ArabicMaqamSpec,
        rootMidi: Int = 60,
        concertA4Hz: Int = 440,
        quarterToneMode: Boolean = true,
    ): List<Double> {
        val scale = frequenciesHz(spec, rootMidi, concertA4Hz, quarterToneMode)
        if (scale.size < 5) return scale
        // Lower jins exploration -> ghammaz arrival -> descent to resting gharar tonic
        return listOf(
            scale[0],
            scale[1],
            scale[2],
            scale[3],
            scale[4],
            scale[3],
            scale[2],
            scale[1],
            scale[0],
        )
    }

    val quizQuestions: List<MaqamQuizQuestion> = listOf(
        MaqamQuizQuestion(
            id = "maqam_q1",
            prompt = "In modern Arabic maqam theory, what is a *Jins* (plural *Ajnas*)?",
            options = listOf(
                "A fundamental 3-, 4-, or 5-note melodic building block (tetrachord/trichord) whose lower & upper pairing constructs a full Maqam",
                "A strict drum solo played only on darbuka",
                "A Western 12-tone serial row",
                "A type of brass mute",
            ),
            correctIndex = 0,
            explanation = "Every Maqam is assembled by joining a lower tonic *Jins* and an upper secondary *Jins* at the *Ghammaz* pivot tone.",
        ),
        MaqamQuizQuestion(
            id = "maqam_q2",
            prompt = "Where does the signature half-flat *Sikah* (E𝄳) sit in Maqam Rast (24-EDO tuning)?",
            options = listOf(
                "350 cents above the tonic—cleanly halfway between a minor 3rd (300¢) and Major 3rd (400¢)",
                "50 cents below the octave (1150¢)",
                "On an exact Western Major 3rd (400¢)",
                "Two octaves above the tonic",
            ),
            correctIndex = 0,
            explanation = "24-EDO divides each semitone (100¢) in two 50¢ quarter-tones, putting the neutral 3rd squarely at 350¢.",
        ),
        MaqamQuizQuestion(
            id = "maqam_q3",
            prompt = "Which interval makes Maqam Bayati's opening three degrees unmistakably distinct from Western Dorian minor?",
            options = listOf(
                "The 2nd scale degree is lowered 50¢ to a Neutral 2nd (150¢) rather than a full 200¢ whole step",
                "The 5th degree is replaced by a tritone",
                "There is no 4th degree",
                "It leaps straight by Major 6th from beat 1",
            ),
            correctIndex = 0,
            explanation = "D – E𝄳 (150¢) – F (300¢) – G (500¢) creates Bayati's iconic warm quarter-tone inflection.",
        ),
        MaqamQuizQuestion(
            id = "maqam_q4",
            prompt = "How can your ear tell Maqam Saba's lower Jins apart from almost every symmetrical Western or Arabic mode?",
            options = listOf(
                "Jins Saba frames a compressed Diminished 4th (0–150–300–400¢), folding G♭ directly down atop a Bayati start",
                "It uses solely major whole steps (0–200–400–600¢)",
                "It climbs purely in pentatonic fourths",
                "It repeats the exact same pitch 4 times",
            ),
            correctIndex = 0,
            explanation = "Shrinking degree ^4 to 400¢ above D gives Maqam Saba its haunting, tender emotional tension.",
        ),
        MaqamQuizQuestion(
            id = "maqam_q5",
            prompt = "Which prominent Maqam pair uses ZERO quarter-tones, mapping directly onto 12-TET pitch classes?",
            options = listOf(
                "Maqam Nahawand (minor + harmonic upper) and Maqam Kurd (Phrygian lower)",
                "Maqam Rast and Maqam Bayati",
                "Maqam Saba and Maqam Sikah",
                "Maqam Huzam and Maqam Rast",
            ),
            correctIndex = 0,
            explanation = "Nahawand and Kurd use standard semitones/whole tones, while Rast, Bayati, and Saba feature neutral quarter-tone degrees.",
        ),
        MaqamQuizQuestion(
            id = "maqam_q6",
            prompt = "In Arabic modal performance, what does the term *Sayr* describe?",
            options = listOf(
                "The traditional melodic pathway: opening in the lower Jins, pivoting to the Ghammaz, peaking in upper registers, and cadencing home",
                "Turning off all resonators on a marimba",
                "Accelerating BPM strictly geometrically",
                "Playing chords exclusively in root position",
            ),
            correctIndex = 0,
            explanation = "A Maqam is far more than a static scale—its *Sayr* defines where phrases dwell, modulate, and resolve home.",
        ),
    )
}
