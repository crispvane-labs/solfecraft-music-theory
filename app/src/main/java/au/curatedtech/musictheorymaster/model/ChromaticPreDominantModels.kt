package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class PreDominantKind(
    val id: String,
    val shortLabel: String,
    val label: String,
    val intervalFormula: String,
    val summary: String,
) {
    ItalianAug6(
        id = "it6",
        shortLabel = "It+6",
        label = "Italian Augmented 6th (It+6)",
        intervalFormula = "♭6 – 1 (doubled) – ♯4",
        summary = "3-note +6 sonority (double 1 in 4-part SATB) whose ♭6 and ♯4 expand outward by semitone to the dominant octave.",
    ),
    FrenchAug6(
        id = "fr6",
        shortLabel = "Fr+6",
        label = "French Augmented 6th (Fr+6)",
        intervalFormula = "♭6 – 1 – 2 – ♯4",
        summary = "Adds scale degree 2 inside the +6 chord, forming two symmetrical tritones (whole-tone subset) that resolve directly to V.",
    ),
    GermanAug6(
        id = "ger6",
        shortLabel = "Ger+6",
        label = "German Augmented 6th (Ger+6)",
        intervalFormula = "♭6 – 1 – ♭3 – ♯4",
        summary = "Adds ♭3; direct motion to V produces forbidden parallel 5ths unless routed cleanly through Cadential 6/4.",
    ),
    SwissAug6(
        id = "sw6",
        shortLabel = "Sw+6",
        label = "Swiss / Doubly-Augmented 4th (Sw+6)",
        intervalFormula = "♭6 – 1 – ♯2 – ♯4",
        summary = "Enharmonic cousin of Ger+6 spelled with ♯2 instead of ♭3, resolving naturally up to the Major 3rd inside I6/4 in major keys.",
    ),
    NeapolitanSixth(
        id = "n6",
        shortLabel = "N6 (♭II6)",
        label = "Neapolitan Sixth (♭II6)",
        intervalFormula = "4 (Bass) – ♭6 – ♭2",
        summary = "Major triad on lowered ♭2 in first inversion (double the bass 4); ♭2 drops across a diminished 3rd to the leading tone ♮7.",
    ),
}

enum class PreDominantResolutionMode(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    ViaCadential64("via_cad64", "Resolve via Cad 6/4", "Via Cad 6/4"),
    DirectToV("direct_v", "Resolve Direct → V", "Direct → V"),
    EnharmonicPivot("enh_pivot", "Ger+6 ≡ V7 Pivot", "Enharmonic Pivot"),
}

data class PreDominantStep(
    val roleLabel: String,
    val chordSymbol: String,
    val bassMidi: Int,
    val tenorMidi: Int,
    val altoMidi: Int,
    val sopranoMidi: Int,
    val bassText: String,
    val sopranoText: String,
) {
    val midis: List<Int>
        get() = listOf(bassMidi, tenorMidi, altoMidi, sopranoMidi)

    fun toSatbVoicing(): SatbChordVoicing = SatbChordVoicing(
        romanLabel = chordSymbol,
        bassMidi = bassMidi,
        tenorMidi = tenorMidi,
        altoMidi = altoMidi,
        sopranoMidi = sopranoMidi,
    )
}

data class PreDominantAnalysis(
    val keyRootPc: Int,
    val keyLabel: String,
    val kind: PreDominantKind,
    val resolutionMode: PreDominantResolutionMode,
    val steps: List<PreDominantStep>,
    val outwardResolutionNote: String,
    val hasParallelFifthsWarning: Boolean,
    val warningOrCleanNote: String,
    val crossRelationNote: String,
)

data class PreDominantQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ChromaticPreDominantEngine {

    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 1 to "D♭", 2 to "D", 3 to "E♭",
        4 to "E", 5 to "F", 6 to "F♯", 7 to "G",
        8 to "A♭", 9 to "A", 10 to "B♭", 11 to "B",
    )

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val norm = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
    }

    private fun noteWithOctave(midi: Int, flats: Boolean): String {
        val clamped = midi.coerceIn(36, 84)
        return pcName(clamped % 12, flats) + ((clamped / 12) - 1)
    }

    private fun bassForPc(pc: Int): Int {
        var m = 48 + ((pc % 12) + 12) % 12
        while (m > 56) m -= 12
        while (m < 41) m += 12
        return m.coerceIn(36, 84)
    }

    fun analyze(
        keyRootPc: Int,
        kind: PreDominantKind,
        resolutionMode: PreDominantResolutionMode,
    ): PreDominantAnalysis {
        val normKey = ((keyRootPc % 12) + 12) % 12
        val flats = preferFlats(normKey)
        val keyLbl = "${pcName(normKey, flats)} Major/Minor"
        val p1 = normKey
        val pFlat2 = (normKey + 1) % 12
        val p2 = (normKey + 2) % 12
        val pFlat3 = (normKey + 3) % 12
        val p3 = (normKey + 4) % 12
        val p4 = (normKey + 5) % 12
        val pSharp4 = (normKey + 6) % 12
        val p5 = (normKey + 7) % 12
        val pFlat6 = (normKey + 8) % 12
        val p7 = (normKey + 11) % 12

        // Reference register: Bass around 42..55, Tenor 54..66, Alto 60..71, Soprano 67..79
        val tonicBass = bassForPc(p1)
        val domBass = bassForPc(p5).let { if (it > tonicBass + 7) it - 12 else it }.coerceIn(36, 84)
        val flat6Bass = (domBass + 1).coerceIn(36, 84)
        val fourBass = bassForPc(p4).coerceIn(36, 84)

        val domTenor = (60 + p7).let { if (it > 69) it - 12 else it }.coerceIn(48, 72)
        val domAlto = (domTenor + 3).coerceIn(55, 76) // ~p2
        val domSop = (72 + p5).let { if (it > 81) it - 12 else it }.coerceIn(60, 84)

        val effectiveMode = if (kind == PreDominantKind.GermanAug6 && resolutionMode == PreDominantResolutionMode.EnharmonicPivot) {
            PreDominantResolutionMode.EnharmonicPivot
        } else if (kind != PreDominantKind.GermanAug6 && resolutionMode == PreDominantResolutionMode.EnharmonicPivot) {
            PreDominantResolutionMode.ViaCadential64
        } else {
            resolutionMode
        }

        val steps = mutableListOf<PreDominantStep>()

        // Tonic departure step
        steps.add(
            PreDominantStep(
                roleLabel = "I / i",
                chordSymbol = pcName(p1, flats),
                bassMidi = tonicBass,
                tenorMidi = (tonicBass + 12 + if (kind == PreDominantKind.NeapolitanSixth || kind == PreDominantKind.GermanAug6) 3 else 4).coerceIn(48, 72),
                altoMidi = (tonicBass + 19).coerceIn(54, 78),
                sopranoMidi = (tonicBass + 24).coerceIn(60, 84),
                bassText = noteWithOctave(tonicBass, flats),
                sopranoText = noteWithOctave((tonicBass + 24).coerceIn(60, 84), flats),
            ),
        )

        if (kind == PreDominantKind.NeapolitanSixth) {
            val nBass = fourBass
            val nTenor = (nBass + 14).let { m -> // pFlat6 near tenor
                var x = 48 + pFlat6
                while (x <= nBass) x += 12
                x.coerceIn(48, 72)
            }
            val nAlto = run {
                var x = 60 + p4
                while (x <= nTenor) x += 12
                x.coerceIn(54, 78)
            }
            val nSop = run {
                var x = 60 + pFlat2
                while (x <= nAlto) x += 12
                x.coerceIn(60, 84)
            }
            steps.add(
                PreDominantStep(
                    roleLabel = "N6 (♭II6)",
                    chordSymbol = "${pcName(pFlat2, true)}/Bass ${pcName(p4, true)}",
                    bassMidi = nBass,
                    tenorMidi = nTenor,
                    altoMidi = nAlto,
                    sopranoMidi = nSop,
                    bassText = noteWithOctave(nBass, true),
                    sopranoText = noteWithOctave(nSop, true),
                ),
            )
            if (effectiveMode == PreDominantResolutionMode.ViaCadential64) {
                steps.add(
                    PreDominantStep(
                        roleLabel = "Cad 6/4",
                        chordSymbol = "${pcName(p1, flats)}/${pcName(p5, flats)}",
                        bassMidi = domBass,
                        tenorMidi = (nTenor - 1).coerceIn(48, 72),
                        altoMidi = (nAlto - 1).coerceIn(54, 78),
                        sopranoMidi = (nSop - 1).coerceIn(60, 84),
                        bassText = noteWithOctave(domBass, flats),
                        sopranoText = noteWithOctave((nSop - 1).coerceIn(60, 84), flats),
                    ),
                )
            }
            val vSop = (nSop - 2).coerceIn(60, 84) // dim 3rd down from b2 -> leading tone 7
            steps.add(
                PreDominantStep(
                    roleLabel = "V7",
                    chordSymbol = "${pcName(p5, flats)}7",
                    bassMidi = domBass,
                    tenorMidi = ((48 + p5).coerceIn(48, 72)),
                    altoMidi = ((60 + p4).coerceIn(54, 78)),
                    sopranoMidi = vSop,
                    bassText = noteWithOctave(domBass, flats),
                    sopranoText = noteWithOctave(vSop, flats),
                ),
            )
            steps.add(
                PreDominantStep(
                    roleLabel = "i / I",
                    chordSymbol = "${pcName(p1, flats)}m",
                    bassMidi = tonicBass,
                    tenorMidi = ((48 + p5).coerceIn(48, 72)),
                    altoMidi = ((60 + pFlat3).coerceIn(54, 78)),
                    sopranoMidi = (vSop + 1).coerceIn(60, 84),
                    bassText = noteWithOctave(tonicBass, flats),
                    sopranoText = noteWithOctave((vSop + 1).coerceIn(60, 84), flats),
                ),
            )

            return PreDominantAnalysis(
                keyRootPc = normKey,
                keyLabel = keyLbl,
                kind = kind,
                resolutionMode = effectiveMode,
                steps = steps,
                outwardResolutionNote = "♭2 (${pcName(pFlat2, true)}) drops a diminished 3rd to ♮7 (${pcName(p7, flats)}) and settles to tonic ${pcName(p1, flats)}.",
                hasParallelFifthsWarning = false,
                warningOrCleanNote = "Clean N6 → ${if (effectiveMode == PreDominantResolutionMode.ViaCadential64) "Cad 6/4 → " else ""}V7: bass doubles degree 4; cross-relation kept in distinct melodic phrase.",
                crossRelationNote = "False cross-relation tip: resolve ♭2 down to ♮7 in the same upper voice (${noteWithOctave(nSop, true)} → ${noteWithOctave(vSop, flats)}).",
            )
        }

        // Augmented 6th chord (+6): Bass = b6, Soprano = #4 -> both resolve outward by half step to 5 (domBass / V octave)
        val chordSop = ((flat6Bass / 12 + 2) * 12 + pSharp4).let { cand ->
            var x = cand
            while (x > 82) x -= 12
            while (x < 64) x += 12
            x.coerceIn(36, 84)
        }
        val tenorInnerPc = p1
        val altoInnerPc = when (kind) {
            PreDominantKind.ItalianAug6 -> p1
            PreDominantKind.FrenchAug6 -> p2
            PreDominantKind.GermanAug6 -> pFlat3
            PreDominantKind.SwissAug6 -> pFlat3
            PreDominantKind.NeapolitanSixth -> p4
        }
        val augTenor = run {
            var x = 48 + tenorInnerPc
            while (x <= flat6Bass + 2) x += 12
            x.coerceIn(36, 84)
        }
        val augAlto = run {
            var x = 60 + altoInnerPc
            while (x < augTenor) x += 12
            if (x >= chordSop) x -= 12
            x.coerceIn(36, 84)
        }
        val chordSymbol = "${pcName(normKey, flats)} ${kind.shortLabel}"
        steps.add(
            PreDominantStep(
                roleLabel = kind.shortLabel,
                chordSymbol = chordSymbol,
                bassMidi = flat6Bass,
                tenorMidi = augTenor,
                altoMidi = augAlto,
                sopranoMidi = chordSop,
                bassText = "${noteWithOctave(flat6Bass, true)} (♭6)",
                sopranoText = "${noteWithOctave(chordSop, false)} (♯4)",
            ),
        )

        when (effectiveMode) {
            PreDominantResolutionMode.EnharmonicPivot -> {
                // Ger+6 (on b6) reinterpreted as V7/bII resolving cleanly to bII Major!
                val flatTwoTonicPc = pFlat2
                val targetBass = bassForPc(flatTwoTonicPc)
                val targetTenor = (targetBass + 12 + 4).coerceIn(36, 84) // M3 of bII
                val targetAlto = (targetBass + 19).coerceIn(36, 84) // P5 of bII
                val targetSop = (targetBass + 24).coerceIn(36, 84) // Root of bII
                steps.add(
                    PreDominantStep(
                        roleLabel = "V7/${pcName(flatTwoTonicPc, true)}",
                        chordSymbol = "${pcName(pFlat6, true)}7",
                        bassMidi = flat6Bass,
                        tenorMidi = augTenor,
                        altoMidi = augAlto,
                        sopranoMidi = chordSop,
                        bassText = "${noteWithOctave(flat6Bass, true)} (Root)",
                        sopranoText = "${noteWithOctave(chordSop, true)} (♭7)",
                    ),
                )
                steps.add(
                    PreDominantStep(
                        roleLabel = "I in ♭II",
                        chordSymbol = pcName(flatTwoTonicPc, true),
                        bassMidi = targetBass,
                        tenorMidi = targetTenor,
                        altoMidi = targetAlto,
                        sopranoMidi = targetSop,
                        bassText = noteWithOctave(targetBass, true),
                        sopranoText = noteWithOctave(targetSop, true),
                    ),
                )
                return PreDominantAnalysis(
                    keyRootPc = normKey,
                    keyLabel = keyLbl,
                    kind = kind,
                    resolutionMode = effectiveMode,
                    steps = steps,
                    outwardResolutionNote = "Enharmonic pivot: ${pcName(pFlat6, true)}–${pcName(pSharp4, false)} re-spelled as ${pcName(pFlat6, true)}7 (V7/${pcName(pFlat2, true)}); ♭7 falls by semitone to 3 of ${pcName(pFlat2, true)}.",
                    hasParallelFifthsWarning = false,
                    warningOrCleanNote = "Clean Semitone Pivot: ${pcName(normKey, flats)} Ger+6 pivots directly into remote key ${pcName(pFlat2, true)} Major.",
                    crossRelationNote = "Spelling shifts ${pcName(pSharp4, false)} (upward pull to ${pcName(p5, flats)}) → ${pcName(pFlat6 + 10, true)} (downward ♭7 in ${pcName(pFlat2, true)}).",
                )
            }
            PreDominantResolutionMode.ViaCadential64 -> {
                val cadSop = (chordSop + 1).coerceIn(36, 84) // p5
                val cadTenor = run {
                    var x = augTenor
                    if (absDiffPc(x, p1) > 2) x = 48 + p1
                    x.coerceIn(36, 84)
                }
                val cadAlto = when (kind) {
                    PreDominantKind.SwissAug6 -> (augAlto + 1).coerceIn(36, 84) // #2 -> 3
                    PreDominantKind.GermanAug6 -> augAlto // b3 held smoothly in minor i6/4
                    else -> run {
                        var x = 60 + p3
                        while (x < cadTenor) x += 12
                        x.coerceIn(36, 84)
                    }
                }
                steps.add(
                    PreDominantStep(
                        roleLabel = "Cad 6/4",
                        chordSymbol = "${pcName(p1, flats)}/${pcName(p5, flats)}",
                        bassMidi = domBass,
                        tenorMidi = cadTenor,
                        altoMidi = cadAlto,
                        sopranoMidi = cadSop,
                        bassText = "${noteWithOctave(domBass, flats)} (5)",
                        sopranoText = "${noteWithOctave(cadSop, flats)} (5)",
                    ),
                )
                val finalDomAlto = (60 + p2).let { m ->
                    var x = m
                    while (x <= cadTenor) x += 12
                    x.coerceIn(36, 84)
                }
                val finalDomTenor = (48 + p7).let { m ->
                    var x = m
                    while (x <= domBass) x += 12
                    x.coerceIn(36, 84)
                }
                steps.add(
                    PreDominantStep(
                        roleLabel = "V",
                        chordSymbol = pcName(p5, flats),
                        bassMidi = domBass,
                        tenorMidi = finalDomTenor,
                        altoMidi = finalDomAlto,
                        sopranoMidi = cadSop,
                        bassText = "${noteWithOctave(domBass, flats)} (5)",
                        sopranoText = "${noteWithOctave(cadSop, flats)} (5)",
                    ),
                )
                return PreDominantAnalysis(
                    keyRootPc = normKey,
                    keyLabel = keyLbl,
                    kind = kind,
                    resolutionMode = effectiveMode,
                    steps = steps,
                    outwardResolutionNote = "Outward +6 expansion: Bass ♭6 (${noteWithOctave(flat6Bass, true)}) ↓ 5 (${noteWithOctave(domBass, flats)}), Soprano ♯4 (${noteWithOctave(chordSop, false)}) ↑ 5 (${noteWithOctave(cadSop, flats)}).",
                    hasParallelFifthsWarning = false,
                    warningOrCleanNote = "Voice-Leading Clean: intervening Cadential 6/4 eliminates parallel 5ths before V arrives.",
                    crossRelationNote = "Smooth chromatic voice leading preserves 1 while ♭6 and ♯4 converge on dominant octaves.",
                )
            }
            PreDominantResolutionMode.DirectToV -> {
                val resolvedSop = (chordSop + 1).coerceIn(36, 84) // p5
                val directTenor = (48 + p7).let { m ->
                    var x = m
                    while (x <= domBass) x += 12
                    x.coerceIn(36, 84)
                }
                val directAlto = (60 + p2).let { m ->
                    var x = m
                    while (x <= directTenor) x += 12
                    x.coerceIn(36, 84)
                }
                steps.add(
                    PreDominantStep(
                        roleLabel = "V",
                        chordSymbol = pcName(p5, flats),
                        bassMidi = domBass,
                        tenorMidi = directTenor,
                        altoMidi = directAlto,
                        sopranoMidi = resolvedSop,
                        bassText = "${noteWithOctave(domBass, flats)} (5)",
                        sopranoText = "${noteWithOctave(resolvedSop, flats)} (5)",
                    ),
                )
                val isParallelWarn = kind == PreDominantKind.GermanAug6
                return PreDominantAnalysis(
                    keyRootPc = normKey,
                    keyLabel = keyLbl,
                    kind = kind,
                    resolutionMode = effectiveMode,
                    steps = steps,
                    outwardResolutionNote = "Outward +6 expansion: Bass ♭6 (${noteWithOctave(flat6Bass, true)}) ↓ 5 (${noteWithOctave(domBass, flats)}), Soprano ♯4 (${noteWithOctave(chordSop, false)}) ↑ 5 (${noteWithOctave(resolvedSop, flats)}).",
                    hasParallelFifthsWarning = isParallelWarn,
                    warningOrCleanNote = if (isParallelWarn) {
                        "Warning: Parallel 5ths (♭6–♭3 → 5–2)! Insert Cadential 6/4 between Ger+6 and V."
                    } else {
                        "Clean Direct Resolution: ${kind.shortLabel} expands cleanly onto V without parallel 5ths."
                    },
                    crossRelationNote = if (isParallelWarn) {
                        "Tip: Only French +6, Italian +6, and Mozart-5th exceptions skip Cad 6/4 cleanly."
                    } else {
                        "Soprano and Bass converge cleanly on dominant octaves."
                    },
                )
            }
        }
    }

    private fun absDiffPc(a: Int, b: Int): Int {
        val d = (((a - b) % 12) + 12) % 12
        return minOf(d, 12 - d)
    }

    fun exportMidi(analysis: PreDominantAnalysis): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = analysis.steps.map { it.midis },
            bpm = 72,
            beatsPerChord = 2,
            trackName = "${analysis.keyLabel} ${analysis.kind.shortLabel}",
        )

    fun exportMusicXml(analysis: PreDominantAnalysis): String =
        MusicXmlWriter.encodeSatbToMusicXml(
            chords = analysis.steps.map { it.toSatbVoicing() },
            title = "${analysis.keyLabel} ${analysis.kind.shortLabel}",
            bpm = 72,
            preferFlats = preferFlats(analysis.keyRootPc),
        )

    val quizQuestions: List<PreDominantQuizQuestion> = listOf(
        PreDominantQuizQuestion(
            id = "predom_q1",
            prompt = "How do the two outer framing pitches (♭6 in Bass and ♯4 in an upper voice) of every Augmented Sixth chord resolve?",
            options = listOf(
                "Outward by half step to the dominant octave (5 and 5)",
                "Inward by half step to the tonic root (1)",
                "Parallel upward by major third",
                "Both leap down a tritone to ♭2",
            ),
            correctIndex = 0,
            explanation = "♭6 steps down a semitone to 5 while ♯4 steps up a semitone to 5, forming a characteristic wedge to V.",
        ),
        PreDominantQuizQuestion(
            id = "predom_q2",
            prompt = "Which scale degree distinguishes the French Augmented 6th (Fr+6) from Italian and German +6?",
            options = listOf("Scale degree 2 (supertonic)", "Scale degree ♭3", "Scale degree ♭7", "Leading tone ♮7"),
            correctIndex = 0,
            explanation = "Fr+6 contains ♭6 – 1 – 2 – ♯4, adding scale degree 2 to form two symmetrical tritones.",
        ),
        PreDominantQuizQuestion(
            id = "predom_q3",
            prompt = "Why does German +6 normally resolve to a Cadential 6/4 before moving to V?",
            options = listOf(
                "Moving Ger+6 directly to V creates parallel 5ths between ♭6–♭3 and 5–2",
                "To raise the bass an octave higher",
                "Because Ger+6 lacks scale degree ♯4",
                "To convert minor mode into whole-tone",
            ),
            correctIndex = 0,
            explanation = "Resolving Ger+6 through i6/4 or I6/4 holds the 3rd briefly and prevents parallel perfect 5ths onto V.",
        ),
        PreDominantQuizQuestion(
            id = "predom_q4",
            prompt = "What dominant chord is enharmonically identical in sound to a German Augmented 6th in C Major/Minor?",
            options = listOf("A♭7 (V7/D♭)", "G7 (V7/C)", "D7 (V7/G)", "F♯7 (V7/B)"),
            correctIndex = 0,
            explanation = "In C, Ger+6 pitches A♭–C–E♭–F♯ sound identical to A♭–C–E♭–G♭ (A♭7, the V7 of D♭ / ♭II).",
        ),
        PreDominantQuizQuestion(
            id = "predom_q5",
            prompt = "Which voice is doubled in standard 4-part SATB writing of the Neapolitan Sixth (♭II6 / N6)?",
            options = listOf(
                "The bass note (scale degree 4, chordal third)",
                "The lowered supertonic root (♭2)",
                "The leading tone (♮7)",
                "The raised fourth (♯4)",
            ),
            correctIndex = 0,
            explanation = "Because ♭2 is a sensitive tendency tone that drops a diminished 3rd to ♮7, N6 doubles the stable bass (degree 4).",
        ),
        PreDominantQuizQuestion(
            id = "predom_q6",
            prompt = "How is the Swiss Augmented 6th (Doubly-Augmented 4th) spelled in C Major instead of ♭3 (E♭)?",
            options = listOf("♯2 (D♯), resolving upward to E♮ inside I6/4", "♭2 (D♭)", "♮7 (B♮)", "♭7 (B♭)"),
            correctIndex = 0,
            explanation = "In major keys, spelling ♭3 as ♯2 visually prepares its upward half-step resolution to the Major 3rd of I6/4.",
        ),
    )
}
