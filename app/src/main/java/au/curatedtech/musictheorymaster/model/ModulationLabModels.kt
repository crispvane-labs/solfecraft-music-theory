package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class ModulationType(
    val label: String,
    val shortLabel: String,
) {
    PivotChord("Diatonic Pivot Chord", "Pivot"),
    CommonTone("Common-Tone Chromatic", "Common Tone"),
    DirectPhrase("Direct / Phrase Shift", "Direct"),
    Sequential("Secondary Dominant Chain", "Sequential"),
}

data class ModulationChordStep(
    val romanOldKey: String,
    val romanNewKey: String?,
    val chordSymbol: String,
    val midiNotes: List<Int>,
    val isPivot: Boolean = false,
)

data class ModulationExample(
    val id: String,
    val title: String,
    val type: ModulationType,
    val fromKey: String,
    val toKey: String,
    val pivotExplanation: String,
    val steps: List<ModulationChordStep>,
)

data class ModulationQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val audioChords: List<List<Int>>,
)

object ModulationLabEngine {

    private val pcNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val majorScaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11)
    private val majorTriadRomans = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")
    private val majorTriadSuffixes = listOf("", "m", "m", "", "", "m", "°")
    private val majorTriadQualities = listOf(
        listOf(0, 4, 7),
        listOf(0, 3, 7),
        listOf(0, 3, 7),
        listOf(0, 4, 7),
        listOf(0, 4, 7),
        listOf(0, 3, 7),
        listOf(0, 3, 6),
    )

    val examples: List<ModulationExample> = listOf(
        ModulationExample(
            id = "mod_c_to_g_pivot",
            title = "C Major → G Major (Dominant Pivot vi = ii)",
            type = ModulationType.PivotChord,
            fromKey = "C Major",
            toKey = "G Major",
            pivotExplanation = "A minor acts as vi in C Major and reinterprets cleanly as ii in G Major, leading smoothly to V7 (D7) and I (G).",
            steps = listOf(
                ModulationChordStep("I", null, "C", listOf(48, 60, 64, 67)),
                ModulationChordStep("vi", "ii", "Am", listOf(45, 57, 60, 64), isPivot = true),
                ModulationChordStep("—", "V7", "D7", listOf(50, 57, 60, 66)),
                ModulationChordStep("—", "I", "G", listOf(43, 59, 62, 67)),
            ),
        ),
        ModulationExample(
            id = "mod_c_to_am_pivot",
            title = "C Major → A minor (Relative Pivot IV = VI)",
            type = ModulationType.PivotChord,
            fromKey = "C Major",
            toKey = "A minor",
            pivotExplanation = "F Major functions as IV in C Major and pivots into VI in A minor before E7 (V7/am) tonicizes A minor.",
            steps = listOf(
                ModulationChordStep("I", null, "C", listOf(48, 60, 64, 67)),
                ModulationChordStep("IV", "VI", "F", listOf(53, 57, 60, 65), isPivot = true),
                ModulationChordStep("V/vi", "V7", "E7", listOf(52, 56, 62, 64)),
                ModulationChordStep("—", "i", "Am", listOf(45, 57, 60, 64)),
            ),
        ),
        ModulationExample(
            id = "mod_c_to_e_commontone",
            title = "C Major → E Major (Common Tone E)",
            type = ModulationType.CommonTone,
            fromKey = "C Major",
            toKey = "E Major",
            pivotExplanation = "The soprano holds shared pitch E5 (3rd of C Major, root of E Major) while C–G glide outward to E–G♯–B.",
            steps = listOf(
                ModulationChordStep("I", null, "C", listOf(48, 60, 64, 72)),
                ModulationChordStep("III♯", "I", "E (held E)", listOf(52, 59, 64, 68), isPivot = true),
                ModulationChordStep("—", "V7", "B7", listOf(47, 57, 63, 66)),
                ModulationChordStep("—", "I", "E", listOf(52, 56, 59, 64)),
            ),
        ),
        ModulationExample(
            id = "mod_c_to_ab_commontone",
            title = "C Major → A♭ Major (Chromatic Mediant C)",
            type = ModulationType.CommonTone,
            fromKey = "C Major",
            toKey = "A♭ Major",
            pivotExplanation = "Romantic chromatic mediant modulation hinges on tonic pitch C becoming the major 3rd of A♭ Major.",
            steps = listOf(
                ModulationChordStep("I", null, "C", listOf(48, 60, 64, 67)),
                ModulationChordStep("♭VI", "I", "A♭ (held C)", listOf(56, 60, 63, 68), isPivot = true),
                ModulationChordStep("—", "V7", "E♭7", listOf(51, 58, 61, 67)),
                ModulationChordStep("—", "I", "A♭", listOf(44, 56, 60, 63)),
            ),
        ),
        ModulationExample(
            id = "mod_c_to_d_direct",
            title = "C Major → D Major (Truck-Driver Step Lift)",
            type = ModulationType.DirectPhrase,
            fromKey = "C Major",
            toKey = "D Major",
            pivotExplanation = "After ending cleanly on G (V in C), the new phrase steps abruptly into A7 → D for a bright chorus lift.",
            steps = listOf(
                ModulationChordStep("I", null, "C", listOf(48, 60, 64, 67)),
                ModulationChordStep("V", null, "G", listOf(43, 59, 62, 67)),
                ModulationChordStep("V7/II", "V7", "A7", listOf(45, 57, 61, 67), isPivot = true),
                ModulationChordStep("—", "I", "D", listOf(50, 57, 62, 66)),
            ),
        ),
        ModulationExample(
            id = "mod_c_to_f_to_bb_seq",
            title = "C → F → B♭ Sequential V7/IV Chain",
            type = ModulationType.Sequential,
            fromKey = "C Major",
            toKey = "B♭ Major",
            pivotExplanation = "Adding the flat 7th turns each tonic into the dominant of the next key around the Circle of Fifths.",
            steps = listOf(
                ModulationChordStep("I → V7/IV", "V7/V", "C7", listOf(48, 58, 64, 67), isPivot = true),
                ModulationChordStep("IV", "V7", "F7", listOf(53, 57, 60, 63), isPivot = true),
                ModulationChordStep("♭VII", "I", "B♭", listOf(46, 58, 62, 65)),
                ModulationChordStep("—", "V – I", "F → B♭", listOf(46, 53, 62, 65)),
            ),
        ),
    )

    val quizQuestions: List<ModulationQuizQuestion> = listOf(
        ModulationQuizQuestion(
            id = "mq_c_g_vi",
            prompt = "When modulating from C Major to G Major, how does A minor (A–C–E) function as a diatonic pivot chord?",
            options = listOf("vi in C = ii in G", "iii in C = vi in G", "IV in C = I in G", "ii in C = iii in G"),
            correctIndex = 0,
            explanation = "A minor is chord vi in C Major and supertonic ii in G Major, preparing D7 → G.",
            audioChords = listOf(listOf(48, 60, 64, 67), listOf(45, 57, 60, 64), listOf(50, 57, 60, 66), listOf(43, 59, 62, 67)),
        ),
        ModulationQuizQuestion(
            id = "mq_common_tone_ab",
            prompt = "In a common-tone shift from C Major to A♭ Major, which note remains unchanged in both triads?",
            options = listOf("E", "G", "C", "F"),
            correctIndex = 2,
            explanation = "C–E–G and A♭–C–E♭ share the single common tone C.",
            audioChords = listOf(listOf(48, 60, 64, 67), listOf(56, 60, 63, 68)),
        ),
        ModulationQuizQuestion(
            id = "mq_c_f_pivot",
            prompt = "Which chord converts C Major smoothly into the dominant of F Major via one lowered chromatic tone?",
            options = listOf("C7 (add B♭)", "Dm7", "F♯dim7", "Gmaj7"),
            correctIndex = 0,
            explanation = "Lower C's octave or add B♭ to build C7 (V7/F), pulling immediately to F Major.",
            audioChords = listOf(listOf(48, 60, 64, 67), listOf(48, 58, 64, 67), listOf(53, 57, 60, 65)),
        ),
        ModulationQuizQuestion(
            id = "mq_rel_minor_pivot",
            prompt = "Which modulation type changes directly to a new key between phrases with no shared pivot chord?",
            options = listOf("Pivot Chord", "Direct / Phrase Shift", "Common-Tone", "Sequential Canon"),
            correctIndex = 1,
            explanation = "A direct (phrase) modulation launches the next phrase straight in the new tonal center.",
            audioChords = listOf(listOf(43, 59, 62, 67), listOf(45, 57, 61, 67), listOf(50, 57, 62, 66)),
        ),
        ModulationQuizQuestion(
            id = "mq_closely_related",
            prompt = "How many shared diatonic triads do two adjacent Circle-of-Fifths major keys (e.g., C and G) share?",
            options = listOf("1 triad", "2 triads", "4 triads", "6 triads"),
            correctIndex = 2,
            explanation = "Adjacent major keys share 4 diatonic triads (for C & G: C, Em, G, Am).",
            audioChords = listOf(listOf(48, 60, 64, 67), listOf(52, 59, 64, 67), listOf(43, 59, 62, 67), listOf(45, 57, 60, 64)),
        ),
        ModulationQuizQuestion(
            id = "mq_seq_chain",
            prompt = "Hear this progression moving down the Circle of Fifths: D7 → G7 → C. What key arrives at the cadence?",
            options = listOf("F Major", "C Major", "G Major", "E♭ Major"),
            correctIndex = 1,
            explanation = "D7 (V7/V) resolves to G7 (V7), which resolves authentically to C Major.",
            audioChords = listOf(listOf(50, 57, 60, 66), listOf(43, 55, 59, 65), listOf(48, 60, 64, 67)),
        ),
    )

    fun findSharedPivotChords(fromKeyRootPc: Int, toKeyRootPc: Int): List<String> {
        val safeFrom = ((fromKeyRootPc % 12) + 12) % 12
        val safeTo = ((toKeyRootPc % 12) + 12) % 12

        fun triadsInMajor(rootPc: Int): List<Triple<String, String, Set<Int>>> =
            majorScaleIntervals.indices.map { deg ->
                val triadRoot = (rootPc + majorScaleIntervals[deg]) % 12
                val pcs = majorTriadQualities[deg].map { (triadRoot + it) % 12 }.toSet()
                val label = "${pcNames[triadRoot]}${majorTriadSuffixes[deg]}"
                Triple(majorTriadRomans[deg], label, pcs)
            }

        val fromTriads = triadsInMajor(safeFrom)
        val toTriads = triadsInMajor(safeTo)
        val matches = mutableListOf<String>()
        fromTriads.forEach { (rFrom, symFrom, pcsFrom) ->
            val match = toTriads.firstOrNull { (_, symTo, pcsTo) -> pcsFrom == pcsTo && abs(symFrom.hashCode() - symTo.hashCode()) >= 0 }
            if (match != null) {
                matches += "$rFrom ($symFrom) = ${match.first}"
            }
        }
        return matches
    }

    fun playbackChords(example: ModulationExample): List<List<Int>> =
        example.steps.take(12).map { step ->
            step.midiNotes.map { it.coerceIn(36, 84) }.ifEmpty { listOf(60) }
        }
}
