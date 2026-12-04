package au.curatedtech.musictheorymaster.model

data class TimpaniKettle(
    val sizeInches: Int,
    val label: String,
    val lowMidi: Int,
    val highMidi: Int,
)

enum class TimpaniTuningPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val targetPitchesMidi: List<Int>,
    val description: String,
) {
    ClassicalTonicDom(
        id = "timp_classical_td",
        label = "Classical C–G Pair",
        shortLabel = "C–G Pair",
        targetPitchesMidi = listOf(43, 48, 52, 55), // G2, C3, E3, G3 -> wait: let's check kettle 26" & 23"!
        description = "Mozart & Haydn tonic-dominant baseline extended cleanly across 4 standard timpani drums.",
    ),
    BeethovenNinth(
        id = "timp_beethoven_9",
        label = "Beethoven 9th (F–B♭–D–F)",
        shortLabel = "Beethoven 9th",
        targetPitchesMidi = listOf(41, 46, 50, 53), // F2, Bb2, D3, F3
        description = "Dramatic Scherzo octave timpani setup spanning F2–B♭2–D3–F3 comfortably in sweet-spot tension.",
    ),
    RomanticChromatic(
        id = "timp_romantic_chrom",
        label = "Romantic (E–A–C♯–E)",
        shortLabel = "Romantic E–A",
        targetPitchesMidi = listOf(40, 45, 49, 52), // E2, A2, C#3, E3
        description = "Nineteenth-century 4-kettle A-major voicing exploiting pedal flexibility across middle heads.",
    ),
    OutOfRangeConflict(
        id = "timp_range_conflict",
        label = "Out-of-Range & Pedal Trap",
        shortLabel = "Conflict Trap",
        targetPitchesMidi = listOf(36, 42, 46, 59), // C2 (below 32" D2!), B3 (above 23" A3!)
        description = "Stress-test showing impossible pitches outside standard 32\"/23\" head limits that require piccolo/contrabass kettles or re-scoring.",
    ),
}

data class TimpaniAssignment(
    val kettle: TimpaniKettle,
    val assignedMidi: Int,
    val noteLabel: String,
    val inRange: Boolean,
    val tensionNote: String,
)

data class TimpaniPlanReport(
    val preset: TimpaniTuningPreset,
    val assignments: List<TimpaniAssignment>,
    val allPlayable: Boolean,
    val pedalChangesNeeded: Int,
    val advisory: String,
    val overtoneRatios: List<Pair<String, Float>>,
)

enum class MalletInstrumentSpec(
    val id: String,
    val shortLabel: String,
    val label: String,
    val transposeSemitones: Int,
    val transpositionLabel: String,
    val minWrittenMidi: Int,
    val maxWrittenMidi: Int,
    val acousticNote: String,
) {
    Glockenspiel(
        id = "mallet_glock",
        shortLabel = "Glockenspiel",
        label = "Orchestral Glockenspiel",
        transposeSemitones = 24,
        transpositionLabel = "Sounds +2 Octaves (+24 st)",
        minWrittenMidi = 55, // G3 written -> G5 sounding
        maxWrittenMidi = 84,
        acousticNote = "High steel bars pierce full orchestra brass tuttis effortlessly; always sounds 2 octaves above notation.",
    ),
    Xylophone(
        id = "mallet_xylo",
        shortLabel = "Xylophone",
        label = "Concert Xylophone",
        transposeSemitones = 12,
        transpositionLabel = "Sounds +1 Octave (+12 st)",
        minWrittenMidi = 53,
        maxWrittenMidi = 96,
        acousticNote = "Tuned 3rd/quint overtone bars give sharp wooden bite; written on treble staff sounding one octave higher.",
    ),
    Celesta(
        id = "mallet_celesta",
        shortLabel = "Celesta",
        label = "Celesta",
        transposeSemitones = 12,
        transpositionLabel = "Sounds +1 Octave (+12 st)",
        minWrittenMidi = 48,
        maxWrittenMidi = 96,
        acousticNote = "Piano-action hammers strike steel bars over wood resonators (Tchaikovsky, Bartók); sounds +1 octave above grand staff.",
    ),
    Marimba(
        id = "mallet_marimba",
        shortLabel = "Marimba",
        label = "Concert Marimba (5-Oct)",
        transposeSemitones = 0,
        transpositionLabel = "Concert Pitch (0 st)",
        minWrittenMidi = 36,
        maxWrittenMidi = 96,
        acousticNote = "Arch-tuned wood bars emphasize fundamental + 4th partial (2 octaves up) with deep warm resonator tubes.",
    ),
    Vibraphone(
        id = "mallet_vibe",
        shortLabel = "Vibraphone",
        label = "Vibraphone",
        transposeSemitones = 0,
        transpositionLabel = "Concert Pitch (0 st)",
        minWrittenMidi = 53,
        maxWrittenMidi = 89,
        acousticNote = "Aluminum bars with sustain damper pedal and rotating fan discs producing slow/fast amplitude vibrato.",
    ),
    TubularBells(
        id = "mallet_chimes",
        shortLabel = "Chimes",
        label = "Tubular Bells (Chimes)",
        transposeSemitones = 0,
        transpositionLabel = "Concert Pitch (0 st)",
        minWrittenMidi = 60,
        maxWrittenMidi = 79,
        acousticNote = "Suspended brass tubes whose perceived bell strike tone forms a virtual pitch from inharmonic partials.",
    ),
}

data class MalletInspectResult(
    val spec: MalletInstrumentSpec,
    val writtenMidi: Int,
    val soundingMidi: Int,
    val writtenLabel: String,
    val soundingLabel: String,
    val demoSequence: List<List<Int>>,
)

data class PercussionQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object PercussionTimpaniEngine {

    const val MIN_TIMPANI_MIDI = 36
    const val MAX_TIMPANI_MIDI = 60
    const val MIN_MALLET_MIDI = 36
    const val MAX_MALLET_MIDI = 108

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val kettles: List<TimpaniKettle> = listOf(
        TimpaniKettle(32, "32\" Bass", 38, 45),     // D2..A2
        TimpaniKettle(29, "29\" Tenor", 41, 48),    // F2..C3
        TimpaniKettle(26, "26\" Alto", 46, 53),     // Bb2..F3
        TimpaniKettle(23, "23\" Soprano", 50, 57),  // D3..A3
    )

    val membraneOvertoneRatios: List<Pair<String, Float>> = listOf(
        "1.00 Fund." to 1.00f,
        "1.50 P5" to 0.72f,
        "1.98 ~8ve" to 0.56f,
        "2.44 ~M10" to 0.36f,
        "2.91 ~12th" to 0.22f,
    )

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return "${sharpNames[safe % 12]}$oct"
    }

    fun evaluateTimpaniPlan(preset: TimpaniTuningPreset): TimpaniPlanReport {
        val normalized = when (preset) {
            TimpaniTuningPreset.ClassicalTonicDom -> listOf(40, 43, 48, 55) // E2, G2, C3, G3
            else -> preset.targetPitchesMidi
        }
        return evaluateCustomTimpani(preset, normalized)
    }

    fun evaluateCustomTimpani(preset: TimpaniTuningPreset, pitchesMidi: List<Int>): TimpaniPlanReport {
        val padded = (0 until 4).map { idx ->
            (pitchesMidi.getOrNull(idx) ?: kettles[idx].lowMidi).coerceIn(MIN_TIMPANI_MIDI, MAX_TIMPANI_MIDI)
        }
        val assignments = kettles.mapIndexed { idx, kettle ->
            val p = padded[idx]
            val ok = p in kettle.lowMidi..kettle.highMidi
            val tension = when {
                p < kettle.lowMidi -> "Too slack (below ${noteLabel(kettle.lowMidi)})"
                p > kettle.highMidi -> "Head over-tensioned (above ${noteLabel(kettle.highMidi)})"
                p == kettle.lowMidi -> "Flabby bottom edge"
                p == kettle.highMidi -> "Bright top edge"
                else -> "Sweet-spot center"
            }
            TimpaniAssignment(
                kettle = kettle,
                assignedMidi = p,
                noteLabel = noteLabel(p),
                inRange = ok,
                tensionNote = tension,
            )
        }
        val conflictCount = assignments.count { !it.inRange }
        val allPlayable = conflictCount == 0
        val pedalChanges = if (preset == TimpaniTuningPreset.OutOfRangeConflict) 3 else 0
        val advisory = if (allPlayable) {
            "All 4 heads sit within comfortable calfskin/Mylar tension (${assignments.joinToString(" • ") { it.noteLabel }})."
        } else {
            "$conflictCount drum(s) exceed standard kettle limits — substitute a 20\" piccolo / 34\" bass drum or transpose octave."
        }
        return TimpaniPlanReport(
            preset = preset,
            assignments = assignments,
            allPlayable = allPlayable,
            pedalChangesNeeded = pedalChanges,
            advisory = advisory,
            overtoneRatios = membraneOvertoneRatios,
        )
    }

    fun inspectMallet(spec: MalletInstrumentSpec, writtenMidi: Int = 60): MalletInspectResult {
        val clampedWritten = writtenMidi.coerceIn(spec.minWrittenMidi, spec.maxWrittenMidi)
        val sounding = (clampedWritten + spec.transposeSemitones).coerceIn(MIN_MALLET_MIDI, MAX_MALLET_MIDI)
        return MalletInspectResult(
            spec = spec,
            writtenMidi = clampedWritten,
            soundingMidi = sounding,
            writtenLabel = noteLabel(clampedWritten),
            soundingLabel = noteLabel(sounding),
            demoSequence = listOf(listOf(clampedWritten), listOf(sounding)),
        )
    }

    val quizQuestions: List<PercussionQuizQuestion> = listOf(
        PercussionQuizQuestion(
            id = "perc_q1",
            prompt = "A circular drumhead naturally radiates Bessel modes near 1 : 1.50 : 1.98 : 2.44 instead of integer 1:2:3. Why do modern kettledrums still project a clear pitch?",
            options = listOf(
                "The enclosed hemispherical copper/fiberglass bowl + air mass lowers the fundamental and aligns preferred modes toward a musical 5th (1.50) and ~octave (1.98)",
                "A hidden electronic pitch pipe inside the pedal plays a sine wave",
                "Drumsticks strike only the exact dead-center geometric node",
                "Heads are square instead of circular",
            ),
            correctIndex = 0,
            explanation = "Air loading inside the bowl shifts radial modes toward a clear harmonic series anchored on the primary edge stroke (~1/4 radius).",
        ),
        PercussionQuizQuestion(
            id = "perc_q2",
            prompt = "Orchestrating for an orchestral Glockenspiel, writing Middle C (C4) results in which actual concert pitch?",
            options = listOf(
                "C6 (two octaves higher, +24 semitones)",
                "C5 (one octave higher, +12 semitones)",
                "C4 at unison concert pitch",
                "B♭3 (a major 2nd lower)",
            ),
            correctIndex = 0,
            explanation = "The orchestral glockenspiel is a 2-octave transposing instrument (+24 st), slicing effortlessly above strings and woodwinds.",
        ),
        PercussionQuizQuestion(
            id = "perc_q3",
            prompt = "Which pitched percussion pair both sound ONE octave (+12 semitones) higher than written?",
            options = listOf(
                "Xylophone and Celesta",
                "Marimba and Vibraphone",
                "Timpani and Concert Bass Drum",
                "Glockenspiel and Marimba",
            ),
            correctIndex = 0,
            explanation = "Xylophone and Celesta read comfortably inside treble/grand staves while sounding an octave higher (+12 st); Marimba and Vibraphone sound at concert pitch.",
        ),
        PercussionQuizQuestion(
            id = "perc_q4",
            prompt = "Why do orchestrators avoid writing C2 cleanly on a standard 32-inch bass timpani kettle?",
            options = listOf(
                "Standard 32\" bowls reach safely down to D2; C2 goes slack and loses pitch focus unless extended 34\"+ kettles are specified",
                "C2 cannot be represented on bass clef",
                "Pedals only ascend in whole-tone increments",
                "All 4 kettles must stay tuned strictly to identical unison pitches",
            ),
            correctIndex = 0,
            explanation = "A 32\" drum bottoms out securely around D2; pressing below D2 drops head tension into an unfocused thud.",
        ),
        PercussionQuizQuestion(
            id = "perc_q5",
            prompt = "How does a Vibraphone create its signature shimmering vibrato effect?",
            options = listOf(
                "Motor-driven rotating discs positioned inside the top of each vertical resonator tube periodically open and close resonance",
                "Bending metal bars physically with a whammy lever",
                "Rapidly toggling between wooden and brass mallets every beat",
                "Sliding the keyboard across rollers during crescendos",
            ),
            correctIndex = 0,
            explanation = "Butterfly discs inside the resonator tubes rotate at adjustable RPM to modulate acoustic resonance cleanly.",
        ),
        PercussionQuizQuestion(
            id = "perc_q6",
            prompt = "What distinguishes Xylophone overtone tuning from concert Marimba bar tuning?",
            options = listOf(
                "Concert xylophones tune the second overtone a 12th (+19 st) above fundamental for bright bite, whereas marimbas tune a 4th partial (double octave, +24 st) for warm round sustain",
                "Marimba bars are made exclusively of cast iron",
                "Xylophones play solely unpitched white noise",
                "Neither instrument uses under-bar resonator tubes",
            ),
            correctIndex = 0,
            explanation = "Cutting deeper arches beneath rosewood/padauk bars aligns the xylophone's bright quint partial vs the marimba's pure double-octave resonance.",
        ),
    )
}
