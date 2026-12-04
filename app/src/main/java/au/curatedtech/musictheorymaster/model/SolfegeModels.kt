package au.curatedtech.musictheorymaster.model

enum class SolfegeDisplayMode(val label: String) {
    MovableDo("Movable Do"),
    ScaleNumbers("Numbers (1–7)"),
}

enum class ScaleDegreeItem(
    val degree: Int,
    val solfege: String,
    val semitoneOffset: Int,
    val tendencyHint: String,
    val resolutionOffsets: List<Int>,
) {
    Do(1, "Do", 0, "Stable home tonic — complete rest.", listOf(0)),
    Re(2, "Re", 2, "Supertonic — resolves gently down to Do.", listOf(2, 0)),
    Mi(3, "Mi", 4, "Mediant — warm major 3rd inside tonic triad.", listOf(4, 2, 0)),
    Fa(4, "Fa", 5, "Subdominant — pulls down a half step to Mi (3).", listOf(5, 4)),
    Sol(5, "Sol", 7, "Dominant — bright open pillar of the key.", listOf(7, 0)),
    La(6, "La", 9, "Submediant — gently leans back toward Sol (5).", listOf(9, 7)),
    Ti(7, "Ti", 11, "Leading Tone — strong half-step pull up to Do (8).", listOf(11, 12));

    fun labelFor(mode: SolfegeDisplayMode): String = when (mode) {
        SolfegeDisplayMode.MovableDo -> solfege
        SolfegeDisplayMode.ScaleNumbers -> degree.toString()
    }
}

data class SolfegeQuestion(
    val index: Int,
    val keyLabel: String,
    val tonicMidi: Int,
    val targetDegree: ScaleDegreeItem,
    val cadenceSetupMidi: List<List<Int>>,
    val targetMidi: Int,
    val resolutionMidi: List<List<Int>>,
) {
    val fullPromptSequenceMidi: List<List<Int>>
        get() = cadenceSetupMidi + listOf(listOf(targetMidi))
}

object SolfegeCatalog {

    private data class KeySeed(
        val label: String,
        val tonicMidi: Int,
    )

    private val keySeeds = listOf(
        KeySeed("C Major", 60),
        KeySeed("G Major", 55),
        KeySeed("F Major", 65),
        KeySeed("D Major", 62),
        KeySeed("B♭ Major", 58),
    )

    private val degreeSequence = listOf(
        ScaleDegreeItem.Ti,
        ScaleDegreeItem.Fa,
        ScaleDegreeItem.Sol,
        ScaleDegreeItem.Re,
        ScaleDegreeItem.La,
        ScaleDegreeItem.Mi,
        ScaleDegreeItem.Do,
        ScaleDegreeItem.Ti,
        ScaleDegreeItem.Fa,
        ScaleDegreeItem.La,
    )

    val quizDeck: List<SolfegeQuestion> = degreeSequence.mapIndexed { idx, degree ->
        val seed = keySeeds[idx % keySeeds.size]
        val root = seed.tonicMidi
        val cadence = listOf(
            listOf(root, root + 4, root + 7),
            listOf(root + 5, root + 9, root + 12),
            listOf(root + 7, root + 11, root + 14),
            listOf(root, root + 4, root + 7),
        )
        val targetMidi = root + degree.semitoneOffset
        val resolution = degree.resolutionOffsets.map { listOf(root + it) }
        SolfegeQuestion(
            index = idx,
            keyLabel = seed.label,
            tonicMidi = root,
            targetDegree = degree,
            cadenceSetupMidi = cadence,
            targetMidi = targetMidi,
            resolutionMidi = resolution,
        )
    }

    fun matchesMidiPitchClass(
        playedMidi: Int,
        question: SolfegeQuestion,
    ): ScaleDegreeItem? {
        val targetPc = ((playedMidi - question.tonicMidi) % 12 + 12) % 12
        return ScaleDegreeItem.entries.firstOrNull { it.semitoneOffset == targetPc }
    }
}
