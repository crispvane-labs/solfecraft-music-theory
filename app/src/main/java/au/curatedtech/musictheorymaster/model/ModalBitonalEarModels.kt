package au.curatedtech.musictheorymaster.model

enum class ModalCadenceKind(
    val id: String,
    val label: String,
    val romanLabel: String,
    val chordOffsets: List<List<Int>>,
    val summary: String,
) {
    Phrygian(
        id = "phrygian",
        label = "Phrygian ♭II–i",
        romanLabel = "i – ♭II6 – i",
        chordOffsets = listOf(listOf(0, 3, 7), listOf(1, 5, 8), listOf(0, 3, 7)),
        summary = "Spanish/Renaissance downward half-step cadential slide from major ♭II into minor i.",
    ),
    Lydian(
        id = "lydian",
        label = "Lydian II–I",
        romanLabel = "I – II – I",
        chordOffsets = listOf(listOf(0, 4, 7), listOf(2, 6, 9), listOf(0, 4, 7)),
        summary = "Radiant film-score lift pairing major tonic I with bright major II (#4).",
    ),
    Dorian(
        id = "dorian",
        label = "Dorian IV–i",
        romanLabel = "i – IV – i",
        chordOffsets = listOf(listOf(0, 3, 7), listOf(5, 9, 12), listOf(0, 3, 7)),
        summary = "Raised natural 6th transforms expected minor iv into sunny major IV inside a minor key.",
    ),
    Mixolydian(
        id = "mixolydian",
        label = "Mixolydian ♭VII–I",
        romanLabel = "I – ♭VII – I",
        chordOffsets = listOf(listOf(0, 4, 7), listOf(-2, 2, 5), listOf(0, 4, 7)),
        summary = "Rock and Celtic cadence substituting flattened subtonic ♭VII for traditional dominant V.",
    ),
    Aeolian(
        id = "aeolian",
        label = "Aeolian ♭VI–♭VII–i",
        romanLabel = "♭VI – ♭VII – i",
        chordOffsets = listOf(listOf(-4, 0, 3), listOf(-2, 2, 5), listOf(0, 3, 7)),
        summary = "Heroic rising backdoor cadence stepping whole tones through ♭VI and ♭VII to i.",
    ),
    MinorPlagal(
        id = "minor_plagal",
        label = "Minor Plagal iv–I",
        romanLabel = "I – iv – I",
        chordOffsets = listOf(listOf(0, 4, 7), listOf(5, 8, 12), listOf(0, 4, 7)),
        summary = "Bittersweet chromatic borrowed iv collapsing dark ♭6 onto peaceful major I.",
    ),
}

enum class BitonalPairKind(
    val id: String,
    val label: String,
    val formula: String,
    val lhOffsets: List<Int>,
    val rhOffsets: List<Int>,
    val summary: String,
) {
    PetrushkaTritone(
        id = "petrushka",
        label = "Tritone (F♯ / C)",
        formula = "Petrushka 6st",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(6, 10, 13),
        summary = "Stravinsky's tritone polarity splitting a major triad against its antipodal F♯ major.",
    ),
    SemitoneClash(
        id = "semitone",
        label = "Semitone (D♭ / C)",
        formula = "Minor 2nd clash",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(1, 5, 8),
        summary = "Razor-sharp half-step polytonality rubbing D♭–F–A♭ above grounded C–E–G.",
    ),
    WholeStepShimmer(
        id = "whole_step",
        label = "Whole Step (D / C)",
        formula = "Lydian M2 stack",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(2, 6, 9),
        summary = "Upper D major creates glittering 9–♯11–13 polychord luminosity over C major.",
    ),
    MinorThirdSplit(
        id = "minor_3rd",
        label = "Split-3rd (E♭ / C)",
        formula = "Cross-relation 3rd",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(3, 7, 10),
        summary = "Simultaneous E♮ and E♭ produce characteristic twentieth-century major/minor tension.",
    ),
    MajorThirdHexatonic(
        id = "major_3rd",
        label = "Hexatonic (E / C)",
        formula = "Bi-triadic M3",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(4, 8, 11),
        summary = "Builds an iridescent Cmaj7(♯5) polytonal haze from two triads a major 3rd apart.",
    ),
    FifthOpen(
        id = "fifth",
        label = "Fifth Stack (G / C)",
        formula = "Diatonic P5 stack",
        lhOffsets = listOf(0, 4, 7),
        rhOffsets = listOf(7, 11, 14),
        summary = "Stable folk/cinematic polychord merging G–B–D with C–E–G.",
    ),
}

enum class ModalBitonalTrack {
    ModalCadences,
    BitonalPairs,
}

data class ModalBitonalQuizQuestion(
    val id: String,
    val track: ModalBitonalTrack,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val audioSequenceFactory: (Int) -> List<List<Int>>,
)

object ModalBitonalEarEngine {

    val keyTranspositions: List<Pair<String, Int>> = listOf(
        "C" to 60,
        "D" to 62,
        "F" to 53,
        "G" to 55,
        "A" to 57,
    )

    val modalQuestions: List<ModalBitonalQuizQuestion> = listOf(
        ModalBitonalQuizQuestion(
            id = "mb_m1",
            track = ModalBitonalTrack.ModalCadences,
            prompt = "Hear the 3-chord cadence: which lowered chord immediately slides half-step into minor i?",
            options = listOf("Phrygian ♭II–i", "Dorian IV–i", "Lydian II–I", "Minor Plagal iv–I"),
            correctIndex = 0,
            explanation = "Phrygian ♭II–i highlights the half-step descending tug of Neapolitan/Phrygian ♭II into tonic.",
            audioSequenceFactory = { root -> cadenceMidi(ModalCadenceKind.Phrygian, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_m2",
            track = ModalBitonalTrack.ModalCadences,
            prompt = "Listen to the bright raised #4 shimmer before the final tonic: which modal cadence is sounding?",
            options = listOf("Lydian II–I", "Phrygian ♭II–i", "Aeolian ♭VI–♭VII–i", "Mixolydian ♭VII–I"),
            correctIndex = 0,
            explanation = "Major II over #4–6–9 produces the signature Lydian II–I cadence.",
            audioSequenceFactory = { root -> cadenceMidi(ModalCadenceKind.Lydian, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_m3",
            track = ModalBitonalTrack.ModalCadences,
            prompt = "Hear the dark minor tonic suddenly answered by a bright major IV before returning to i:",
            options = listOf("Dorian IV–i", "Minor Plagal iv–I", "Phrygian ♭II–i", "Lydian II–I"),
            correctIndex = 0,
            explanation = "Dorian IV–i contrasts minor tonic i (b3) with raised natural 6 in major IV.",
            audioSequenceFactory = { root -> cadenceMidi(ModalCadenceKind.Dorian, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_m4",
            track = ModalBitonalTrack.ModalCadences,
            prompt = "Which heroic 3-chord minor cadence climbs step-wise through major ♭VI and major ♭VII into i?",
            options = listOf("Aeolian ♭VI–♭VII–i", "Phrygian ♭II–i", "Minor Plagal iv–I", "Lydian II–I"),
            correctIndex = 0,
            explanation = "The Aeolian ♭VI–♭VII–i cadence rises by two whole steps into tonic.",
            audioSequenceFactory = { root -> cadenceMidi(ModalCadenceKind.Aeolian, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_m5",
            track = ModalBitonalTrack.ModalCadences,
            prompt = "A bright major tonic shifts momentarily to bittersweet minor iv before settling on major I:",
            options = listOf("Minor Plagal iv–I", "Mixolydian ♭VII–I", "Dorian IV–i", "Phrygian ♭II–i"),
            correctIndex = 0,
            explanation = "Minor Plagal iv–I borrows dark ♭6 from parallel minor before resolving home to major I.",
            audioSequenceFactory = { root -> cadenceMidi(ModalCadenceKind.MinorPlagal, root) },
        ),
    )

    val bitonalQuestions: List<ModalBitonalQuizQuestion> = listOf(
        ModalBitonalQuizQuestion(
            id = "mb_b1",
            track = ModalBitonalTrack.BitonalPairs,
            prompt = "Hear LH triad, RH triad, then both stacked together. Which tritone polychord matches Stravinsky's Petrushka chord?",
            options = listOf("Tritone (F♯ / C)", "Fifth Stack (G / C)", "Whole Step (D / C)", "Semitone (D♭ / C)"),
            correctIndex = 0,
            explanation = "Layering a major triad a tritone (6 semitones) above root triad C creates the classic Petrushka polychord.",
            audioSequenceFactory = { root -> bitonalSplitAndStack(BitonalPairKind.PetrushkaTritone, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_b2",
            track = ModalBitonalTrack.BitonalPairs,
            prompt = "Identify the shimmering Lydian polytonal pair built a Major 2nd (whole step) apart:",
            options = listOf("Whole Step (D / C)", "Tritone (F♯ / C)", "Semitone (D♭ / C)", "Split-3rd (E♭ / C)"),
            correctIndex = 0,
            explanation = "Upper major triad up 2 semitones adds 9, #11, and 13 cleanly above the lower root triad.",
            audioSequenceFactory = { root -> bitonalSplitAndStack(BitonalPairKind.WholeStepShimmer, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_b3",
            track = ModalBitonalTrack.BitonalPairs,
            prompt = "Listen for the blues-modernist cross-relation combining E♮ (LH) and E♭ (RH):",
            options = listOf("Split-3rd (E♭ / C)", "Fifth Stack (G / C)", "Whole Step (D / C)", "Tritone (F♯ / C)"),
            correctIndex = 0,
            explanation = "Stacking a major triad a minor 3rd higher pits b3 (RH) against ♮3 (LH).",
            audioSequenceFactory = { root -> bitonalSplitAndStack(BitonalPairKind.MinorThirdSplit, root) },
        ),
        ModalBitonalQuizQuestion(
            id = "mb_b4",
            track = ModalBitonalTrack.BitonalPairs,
            prompt = "Hear the razor-sharp half-step polychord stacking a major triad directly 1 semitone above tonic:",
            options = listOf("Semitone (D♭ / C)", "Whole Step (D / C)", "Fifth Stack (G / C)", "Hexatonic (E / C)"),
            correctIndex = 0,
            explanation = "Adjacent triads a semitone apart clash across every chord factor for dense percussive tension.",
            audioSequenceFactory = { root -> bitonalSplitAndStack(BitonalPairKind.SemitoneClash, root) },
        ),
    )

    fun cadenceMidi(kind: ModalCadenceKind, rootMidi: Int = 60): List<List<Int>> {
        val safeRoot = rootMidi.coerceIn(48, 72)
        return kind.chordOffsets.map { chord ->
            chord.map { off -> (safeRoot + off).coerceIn(36, 96) }
        }
    }

    fun bitonalSplitAndStack(pair: BitonalPairKind, rootMidi: Int = 60): List<List<Int>> {
        val safeRoot = rootMidi.coerceIn(48, 67)
        val lh = pair.lhOffsets.map { (safeRoot - 12 + it).coerceIn(36, 72) }
        val rh = pair.rhOffsets.map { (safeRoot + 12 + it).coerceIn(60, 96) }
        val stack = (lh + rh).distinct().sorted()
        return listOf(lh, rh, stack)
    }
}
