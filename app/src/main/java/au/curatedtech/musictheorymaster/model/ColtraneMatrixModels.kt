package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class ColtraneAxis(
    val id: String,
    val label: String,
    val tonicPitchClasses: List<Int>,
    val tonicNames: List<String>,
) {
    BGEb("b_g_eb", "B – G – E♭", listOf(11, 7, 3), listOf("B", "G", "E♭")),
    CEAb("c_e_ab", "C – E – A♭", listOf(0, 4, 8), listOf("C", "E", "A♭")),
    BbDFs("bb_d_fs", "B♭ – D – F♯", listOf(10, 2, 6), listOf("B♭", "D", "F♯")),
    ADbF("a_db_f", "A – D♭ – F", listOf(9, 1, 5), listOf("A", "D♭", "F")),
}

enum class ColtranePatternStyle(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    GiantStepsCycle(
        id = "giant_steps",
        label = "Giant Steps Descending M3",
        shortLabel = "Giant Steps",
        description = "Leaps by descending major thirds through dominant V7 approaches: I → V7/♭VI → ♭VI → V7/III → III → V7/I.",
    ),
    CountdownSub(
        id = "countdown",
        label = "Countdown ii–V Reharm",
        shortLabel = "Countdown ii–V",
        description = "Splits a static ii–V–I cadence across all three symmetric tonal poles via rapid V7 pivots before landing home.",
    ),
    AscendingMajorThirds(
        id = "asc_m3",
        label = "Ascending M3 Polarity Cycle",
        shortLabel = "Asc. M3 Cycle",
        description = "Ascends around the equilateral pitch triangle (I → III → ♭VI → I) linked by smooth third/seventh guide-tone chains.",
    ),
}

data class ColtraneStep(
    val chordSymbol: String,
    val romanFunction: String,
    val tonalCenterName: String,
    val tonalCenterPc: Int,
    val guideTone3rd: String,
    val guideTone7th: String,
    val midis: List<Int>,
)

data class ColtraneProgression(
    val axis: ColtraneAxis,
    val style: ColtranePatternStyle,
    val steps: List<ColtraneStep>,
    val guideToneSummary: String,
)

data class ColtraneQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ColtraneMatrixEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val n = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[n] else SHARP_NAMES[n]
    }

    private fun voiceFourNotes(rootPc: Int, intervals: List<Int>): List<Int> {
        val norm = ((rootPc % 12) + 12) % 12
        val base = (48 + norm).let { if (it > 58) it - 12 else it }
        return intervals.mapIndexed { idx, st ->
            var note = base + st
            if (idx > 0 && note < 56) note += 12
            note.coerceIn(48, 76)
        }.sorted()
    }

    private fun makeMaj7Step(tonicPc: Int, labelOverride: String?, roman: String, nameHint: String?): ColtraneStep {
        val norm = ((tonicPc % 12) + 12) % 12
        val flats = preferFlats(norm)
        val tName = nameHint ?: pcName(norm, flats)
        return ColtraneStep(
            chordSymbol = labelOverride ?: "${tName}maj7",
            romanFunction = roman,
            tonalCenterName = tName,
            tonalCenterPc = norm,
            guideTone3rd = pcName((norm + 4) % 12, flats),
            guideTone7th = pcName((norm + 11) % 12, flats),
            midis = voiceFourNotes(norm, listOf(0, 7, 11, 16)),
        )
    }

    private fun makeDom7Step(targetTonicPc: Int, targetName: String, roman: String): ColtraneStep {
        val domPc = (((targetTonicPc + 7) % 12) + 12) % 12
        val flats = preferFlats(domPc) || preferFlats(targetTonicPc)
        val dName = pcName(domPc, flats)
        return ColtraneStep(
            chordSymbol = "${dName}7",
            romanFunction = roman,
            tonalCenterName = targetName,
            tonalCenterPc = ((targetTonicPc % 12) + 12) % 12,
            guideTone3rd = pcName((domPc + 4) % 12, flats),
            guideTone7th = pcName((domPc + 10) % 12, flats),
            midis = voiceFourNotes(domPc, listOf(0, 10, 14, 16)),
        )
    }

    private fun makeMin7Step(keyTonicPc: Int, keyName: String): ColtraneStep {
        val iiPc = (((keyTonicPc + 2) % 12) + 12) % 12
        val flats = preferFlats(iiPc) || preferFlats(keyTonicPc)
        val iiName = pcName(iiPc, flats)
        return ColtraneStep(
            chordSymbol = "${iiName}m7",
            romanFunction = "ii7/$keyName",
            tonalCenterName = keyName,
            tonalCenterPc = ((keyTonicPc % 12) + 12) % 12,
            guideTone3rd = pcName((iiPc + 3) % 12, flats),
            guideTone7th = pcName((iiPc + 10) % 12, flats),
            midis = voiceFourNotes(iiPc, listOf(0, 10, 14, 15)),
        )
    }

    fun buildProgression(
        axis: ColtraneAxis,
        style: ColtranePatternStyle,
    ): ColtraneProgression {
        val (p0, p1, p2) = axis.tonicPitchClasses
        val (n0, n1, n2) = axis.tonicNames

        val steps = when (style) {
            ColtranePatternStyle.GiantStepsCycle -> listOf(
                makeMaj7Step(p0, "${n0}maj7", "I", n0),
                makeDom7Step(p1, n1, "V7/$n1"),
                makeMaj7Step(p1, "${n1}maj7", "I ($n1)", n1),
                makeDom7Step(p2, n2, "V7/$n2"),
                makeMaj7Step(p2, "${n2}maj7", "I ($n2)", n2),
                makeMin7Step(p2, n2),
                makeDom7Step(p2, n2, "V7/$n2"),
                makeMaj7Step(p0, "${n0}maj7", "Return $n0", n0),
            )
            ColtranePatternStyle.CountdownSub -> listOf(
                makeMin7Step(p0, n0),
                makeDom7Step(p1, n1, "V7/$n1"),
                makeMaj7Step(p1, "${n1}maj7", "♭VI ($n1)", n1),
                makeDom7Step(p2, n2, "V7/$n2"),
                makeMaj7Step(p2, "${n2}maj7", "III ($n2)", n2),
                makeDom7Step(p0, n0, "V7/$n0"),
                makeMaj7Step(p0, "${n0}maj7", "I ($n0)", n0),
            )
            ColtranePatternStyle.AscendingMajorThirds -> listOf(
                makeMaj7Step(p0, "${n0}maj7", "Pole 1", n0),
                makeDom7Step(p2, n2, "V7/$n2"),
                makeMaj7Step(p2, "${n2}maj7", "Pole 2 (+M3)", n2),
                makeDom7Step(p1, n1, "V7/$n1"),
                makeMaj7Step(p1, "${n1}maj7", "Pole 3 (+M3)", n1),
                makeDom7Step(p0, n0, "V7/$n0"),
                makeMaj7Step(p0, "${n0}maj7", "Pole 1 Loop", n0),
            )
        }

        val guideSummary = "Guide-tone chain: " + steps.take(4).joinToString(" → ") {
            "${it.chordSymbol} (${it.guideTone3rd}/${it.guideTone7th})"
        }
        return ColtraneProgression(
            axis = axis,
            style = style,
            steps = steps,
            guideToneSummary = guideSummary,
        )
    }

    fun exportMidi(progression: ColtraneProgression): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = progression.steps.map { it.midis },
            bpm = 138,
            beatsPerChord = 2,
            trackName = "Coltrane ${progression.axis.label}",
        )

    val quizQuestions: List<ColtraneQuizQuestion> = listOf(
        ColtraneQuizQuestion(
            id = "col_q1",
            prompt = "How far apart are the three tonal centers in Coltrane's 'Giant Steps' matrix (B – G – E♭)?",
            options = listOf("4 semitones apart (symmetrical Major 3rds dividing 12 tones into 3 poles)", "5 semitones apart (Circle of 4ths)", "6 semitones apart (Tritone axis)", "3 semitones apart (Diminished axis)"),
            correctIndex = 0,
            explanation = "12 ÷ 3 = 4 semitones: major thirds partition the octave into four distinct equilateral triangles.",
        ),
        ColtraneQuizQuestion(
            id = "col_q2",
            prompt = "In 'Countdown' reharmonization of a D minor ii–V–I to Cmaj7, which two remote major-7th poles pass through before landing on Cmaj7?",
            options = listOf("A♭maj7 and Emaj7 (with dominant V7 setups E♭7 and B7)", "Fmaj7 and G7", "D♭maj7 and G♭maj7", "B♭maj7 and E♭maj7"),
            correctIndex = 0,
            explanation = "The C–E–A♭ axis inserts E♭7 → A♭maj7 and B7 → Emaj7 over the static ii–V space before resolving G7 → Cmaj7.",
        ),
        ColtraneQuizQuestion(
            id = "col_q3",
            prompt = "Over bars 1–2 of Giant Steps (Bmaj7 – D7 – Gmaj7 – B♭7 – E♭maj7), what melodic cell outlines every rapid change?",
            options = listOf("The 1–2–3–5 digital pattern anchored on each tonic root", "A static C whole-tone cluster", "Only chromatic rootless minor-7th drops", "12-tone retrograde serial row"),
            correctIndex = 0,
            explanation = "1–2–3–5 cells connect seamlessly across each M3 modulation (e.g. D♯/F♯ leading cleanly into G or B♭7).",
        ),
        ColtraneQuizQuestion(
            id = "col_q4",
            prompt = "How many unique 3-tonic Major-Third equilateral triangles exist across the entire 12-tone chromatic circle?",
            options = listOf("4 distinct triangles", "3 triangles", "6 triangles", "12 triangles"),
            correctIndex = 0,
            explanation = "Since each triangle covers 3 pitch classes separated by 4 semitones, 12 ÷ 3 = 4 mutually exclusive triangles.",
        ),
        ColtraneQuizQuestion(
            id = "col_q5",
            prompt = "In the C–E–A♭ Coltrane cycle, what dominant chord immediately prepares Emaj7?",
            options = listOf("B7 (V7 of E)", "F♯7", "D♭7", "G7"),
            correctIndex = 0,
            explanation = "Coltrane moves directly to the new tonal center via its own V7 dominant fifth above: B7 → Emaj7.",
        ),
        ColtraneQuizQuestion(
            id = "col_q6",
            prompt = "When switching from ascending major thirds to descending major thirds around C – A♭ – E, which standard dominant substitution bridges Cmaj7 → A♭maj7?",
            options = listOf("E♭7 (V7 of A♭)", "G7 (V7 of C)", "A7 (V7 of D)", "F7 (V7 of B♭)"),
            correctIndex = 0,
            explanation = "Every jump to the next tonal pole in Giant Steps is approached from a P5 above that destination pole: E♭7 → A♭maj7.",
        ),
    )
}
