package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class CagedShapeKind(
    val id: String,
    val letter: String,
    val label: String,
    val rootStringIdx: Int, // 0=Low E, 1=A, 2=D
    val openRootBasePc: Int,
) {
    CShape("c_shape", "C", "C-Shape (A Str Root)", 1, 9),
    AShape("a_shape", "A", "A-Shape (A Str Root)", 1, 9),
    GShape("g_shape", "G", "G-Shape (E Str Root)", 0, 4),
    EShape("e_shape", "E", "E-Shape (E Str Root)", 0, 4),
    DShape("d_shape", "D", "D-Shape (D Str Root)", 2, 2),
}

enum class Drop2StringSet(
    val id: String,
    val label: String,
    val shortLabel: String,
    val stringIndicesLowToHigh: List<Int>,
) {
    Strings6543("drop2_6543", "Strings 6–5–4–3 (Low)", "6–5–4–3", listOf(0, 1, 2, 3)),
    Strings5432("drop2_5432", "Strings 5–4–3–2 (Mid)", "5–4–3–2", listOf(1, 2, 3, 4)),
    Strings4321("drop2_4321", "Strings 4–3–2–1 (Top)", "4–3–2–1", listOf(2, 3, 4, 5)),
}

enum class Drop2InversionSlot(
    val index: Int,
    val shortLabel: String,
    val label: String,
    val bassRole: String,
    val topRole: String,
) {
    RootPos(0, "Root Pos", "Root Position (R bass)", "Root", "3rd"),
    FirstInv(1, "1st Inv", "1st Inversion (3rd bass)", "3rd", "5th"),
    SecondInv(2, "2nd Inv", "2nd Inversion (5th bass)", "5th", "7th"),
    ThirdInv(3, "3rd Inv", "3rd Inversion (7th bass)", "7th", "Root"),
}

enum class CagedChordFamily(
    val id: String,
    val suffix: String,
    val label: String,
    val intervals: List<Int>, // [0, 3rd, 5th, 7th]
) {
    Maj7("maj7", "maj7", "Maj7", listOf(0, 4, 7, 11)),
    Dom7("dom7", "7", "Dom7", listOf(0, 4, 7, 10)),
    Min7("min7", "m7", "Min7", listOf(0, 3, 7, 10)),
    HalfDim7("m7b5", "m7♭5", "m7♭5", listOf(0, 3, 6, 10)),
}

data class SolvedMatrixVoicing(
    val title: String,
    val chordSymbol: String,
    val fretsLowToHigh: List<Int?>, // 6 entries for E A D G B e
    val soundingMidis: List<Int>,
    val noteNames: List<String>,
    val fretSpan: Int,
    val minDisplayedFret: Int,
    val rootStringLabel: String,
    val asciiTab: String,
)

data class GuitarCagedQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Guitar CAGED 5-shape matrix & Drop-2 3-string-set × 4-inversion neck solver.
 * Standard E2–A2–D3–G3–B3–E4 tuning (`MIDI 40..84`, `frets 0..15`, max 16 playback slices).
 */
object GuitarCagedMatrixEngine {

    val standardTuningMidis: List<Int> = listOf(40, 45, 50, 55, 59, 64)
    private val stringNamesLowToHigh: List<String> = listOf("E", "A", "D", "G", "B", "e")
    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val rootChoices: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "D" to 2,
        "E" to 4,
        "F" to 5,
        "G" to 7,
        "A" to 9,
        "B♭" to 10,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun pitchName(pc: Int): String = sharpNames[normalizePc(pc)]

    fun solveCagedShape(
        rootPc: Int,
        shape: CagedShapeKind,
        family: CagedChordFamily,
    ): SolvedMatrixVoicing {
        val cleanRoot = normalizePc(rootPc)
        val chordSymbol = "${pitchName(cleanRoot)}${family.suffix}"

        val frets: List<Int?> = when (shape) {
            CagedShapeKind.AShape -> {
                val r = ((cleanRoot - 9 + 12) % 12).let { if (it < 1) it + 12 else it }
                when (family) {
                    CagedChordFamily.Maj7 -> listOf(null, r, r + 2, r + 1, r + 2, r)
                    CagedChordFamily.Dom7 -> listOf(null, r, r + 2, r, r + 2, r)
                    CagedChordFamily.Min7 -> listOf(null, r, r + 2, r, r + 1, r)
                    CagedChordFamily.HalfDim7 -> listOf(null, r, r + 1, r, r + 1, null)
                }
            }
            CagedShapeKind.EShape -> {
                val r = ((cleanRoot - 4 + 12) % 12).let { if (it < 1) it + 12 else it }
                when (family) {
                    CagedChordFamily.Maj7 -> listOf(r, null, r + 1, r + 1, r, null)
                    CagedChordFamily.Dom7 -> listOf(r, null, r, r + 1, r, null)
                    CagedChordFamily.Min7 -> listOf(r, null, r, r, r, null)
                    CagedChordFamily.HalfDim7 -> listOf(r, null, r, r, r - 1, null)
                }
            }
            CagedShapeKind.DShape -> {
                val r = ((cleanRoot - 2 + 12) % 12).let { if (it < 1) it + 12 else it }
                when (family) {
                    CagedChordFamily.Maj7 -> listOf(null, null, r, r + 2, r + 2, r + 2)
                    CagedChordFamily.Dom7 -> listOf(null, null, r, r + 2, r + 1, r + 2)
                    CagedChordFamily.Min7 -> listOf(null, null, r, r + 2, r + 1, r + 1)
                    CagedChordFamily.HalfDim7 -> listOf(null, null, r, r + 1, r + 1, r + 1)
                }
            }
            CagedShapeKind.CShape -> {
                val r = ((cleanRoot - 9 + 12) % 12).let { if (it < 3) it + 12 else it }
                when (family) {
                    CagedChordFamily.Maj7 -> listOf(null, r, r - 1, r - 3, r - 3, r - 3)
                    CagedChordFamily.Dom7 -> listOf(null, r, r - 1, r, r - 2, r - 3)
                    CagedChordFamily.Min7 -> listOf(null, r, r - 2, r, r - 2, r)
                    CagedChordFamily.HalfDim7 -> listOf(null, r, r - 2, r, r - 2, r - 1)
                }
            }
            CagedShapeKind.GShape -> {
                val r = ((cleanRoot - 4 + 12) % 12).let { if (it < 3) it + 12 else it }
                when (family) {
                    CagedChordFamily.Maj7 -> listOf(r, r - 1, r - 3, r - 3, r - 3, r - 1)
                    CagedChordFamily.Dom7 -> listOf(r, r - 1, r - 3, r - 3, r - 3, r - 2)
                    CagedChordFamily.Min7 -> listOf(r, null, r - 3, r, r, r - 2)
                    CagedChordFamily.HalfDim7 -> listOf(r, null, null, r, r - 1, r - 2)
                }
            }
        }.map { f -> f?.coerceIn(0, 15) }

        return assembleVoicingResult(
            title = "${shape.letter}-Shape • $chordSymbol",
            chordSymbol = chordSymbol,
            fretsLowToHigh = frets,
            rootStringLabel = "${shape.letter}-Shape",
        )
    }

    fun solveDrop2Inversion(
        rootPc: Int,
        stringSet: Drop2StringSet,
        inversion: Drop2InversionSlot,
        family: CagedChordFamily,
    ): SolvedMatrixVoicing {
        val cleanRoot = normalizePc(rootPc)
        val chordSymbol = "${pitchName(cleanRoot)}${family.suffix}"
        val tonesPc = family.intervals.map { normalizePc(cleanRoot + it) }
        val k = inversion.index

        // Canonical Drop-2 voice order from bass to soprano: [k, (k+2)%4, (k+3)%4, (k+1)%4]
        val orderedPcs = listOf(
            tonesPc[k],
            tonesPc[(k + 2) % 4],
            tonesPc[(k + 3) % 4],
            tonesPc[(k + 1) % 4],
        )

        val strIdx = stringSet.stringIndicesLowToHigh
        // Generate candidate bass frets in [1..13] (plus allow 0 if fits compactly)
        val bassOpen = standardTuningMidis[strIdx[0]]
        val basePc = orderedPcs[0]
        val initialBassFret = ((basePc - (bassOpen % 12) + 12) % 12).let { if (it == 0) 12 else it }
        val bassCandidates = listOf(initialBassFret, (initialBassFret + 12).coerceAtMost(14), initialBassFret % 12).distinct()

        var bestFrets: List<Int> = listOf(initialBassFret, initialBassFret, initialBassFret, initialBassFret)
        var bestCost = Int.MAX_VALUE

        for (f0 in bassCandidates) {
            if (f0 !in 0..14) continue
            val m0 = bassOpen + f0
            val candidate = mutableListOf(f0)
            var prevMidi = m0
            var possible = true

            for (voice in 1..3) {
                val sOpen = standardTuningMidis[strIdx[voice]]
                val targetPc = orderedPcs[voice]
                val modFret = (targetPc - (sOpen % 12) + 12) % 12
                val options = listOf(modFret, modFret + 12).filter { it in 0..15 && (sOpen + it) > prevMidi }
                val chosen = options.minByOrNull { abs(it - candidate[0]) }
                if (chosen == null) {
                    possible = false
                    break
                }
                candidate.add(chosen)
                prevMidi = sOpen + chosen
            }

            if (possible) {
                val span = (candidate.maxOrNull() ?: 0) - (candidate.minOrNull() ?: 0)
                val centerBias = candidate.minOrNull() ?: 0
                val cost = span * 10 + if (centerBias == 0) 3 else 0
                if (cost < bestCost) {
                    bestCost = cost
                    bestFrets = candidate
                }
            }
        }

        val fullSix = MutableList<Int?>(6) { null }
        strIdx.forEachIndexed { i, sIdx -> fullSix[sIdx] = bestFrets[i] }

        return assembleVoicingResult(
            title = "Drop-2 ${stringSet.shortLabel} • ${inversion.shortLabel}",
            chordSymbol = chordSymbol,
            fretsLowToHigh = fullSix,
            rootStringLabel = "${inversion.bassRole} Bass / ${inversion.topRole} Top",
        )
    }

    fun buildAllDrop2InversionsRun(
        rootPc: Int,
        stringSet: Drop2StringSet,
        family: CagedChordFamily,
    ): List<SolvedMatrixVoicing> =
        Drop2InversionSlot.entries.map { inv -> solveDrop2Inversion(rootPc, stringSet, inv, family) }

    fun exportMidi(voicings: List<SolvedMatrixVoicing>, trackLabel: String): ByteArray {
        val chords = voicings.map { it.soundingMidis }.filter { it.isNotEmpty() }.take(16)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords.ifEmpty { listOf(listOf(48, 52, 55, 59)) },
            bpm = 88,
            beatsPerChord = 2,
            trackName = trackLabel,
        )
    }

    private fun assembleVoicingResult(
        title: String,
        chordSymbol: String,
        fretsLowToHigh: List<Int?>,
        rootStringLabel: String,
    ): SolvedMatrixVoicing {
        val frettedValues = fretsLowToHigh.filterNotNull()
        val nonZeroFrets = frettedValues.filter { it > 0 }
        val minFret = nonZeroFrets.minOrNull() ?: 1
        val maxFret = nonZeroFrets.maxOrNull() ?: 1
        val span = if (nonZeroFrets.isEmpty()) 0 else (maxFret - minFret)
        val minDisplay = minFret.coerceAtLeast(1)

        val midis = fretsLowToHigh.mapIndexedNotNull { sIdx, fret ->
            fret?.let { (standardTuningMidis[sIdx] + it).coerceIn(40, 84) }
        }
        val names = midis.map { m -> pitchName(m % 12) + ((m / 12) - 1) }

        val tabLines = (5 downTo 0).map { sIdx ->
            val f = fretsLowToHigh[sIdx]
            val tok = when (f) {
                null -> "x"
                else -> f.toString()
            }
            "${stringNamesLowToHigh[sIdx]}|-$tok-"
        }

        return SolvedMatrixVoicing(
            title = title,
            chordSymbol = chordSymbol,
            fretsLowToHigh = fretsLowToHigh,
            soundingMidis = midis,
            noteNames = names,
            fretSpan = span,
            minDisplayedFret = minDisplay,
            rootStringLabel = rootStringLabel,
            asciiTab = tabLines.joinToString("\n"),
        )
    }

    val quizQuestions: List<GuitarCagedQuizQuestion> = listOf(
        GuitarCagedQuizQuestion(
            prompt = "In the CAGED system, what is the ascending order of interlocking movable chord shapes moving UP the neck toward the bridge?",
            options = listOf(
                "C → A → G → E → D (and then wrapping back to C an octave higher at fret 12)",
                "C → D → E → G → A in reverse alphabetic order",
                "E → A → D → C → G strictly",
                "Each shape exists only in open position and cannot move up the neck",
            ),
            correctIndex = 0,
            explanation = "The word C-A-G-E-D itself spells the ascending neck sequence: C-shape hands off its top notes to A-shape roots, which connect directly to G, E, and D shapes.",
        ),
        GuitarCagedQuizQuestion(
            prompt = "How is a standard 'Drop-2' four-note guitar voicing mathematically derived from a close-position 7th chord?",
            options = listOf(
                "Take the 2nd highest note of a close-position chord and drop it down one octave into the bass",
                "Drop the root down two octaves onto string 6",
                "Omit both the 3rd and 7th from a triad",
                "Play only the 2nd fret across all four strings",
            ),
            correctIndex = 0,
            explanation = "Dropping the 2nd voice from the top breaks unplayable close-position clusters on guitar into compact 1-to-3 fret grips across 4 adjacent strings!",
        ),
        GuitarCagedQuizQuestion(
            prompt = "Which two CAGED shapes share their primary tonic root location on the 5th (A) string?",
            options = listOf(
                "C-Shape (typically stretching left from root) and A-Shape (building right from root)",
                "E-Shape and G-Shape only",
                "D-Shape and E-Shape only",
                "C-Shape and D-Shape both live on the 6th string",
            ),
            correctIndex = 0,
            explanation = "Both C-Shape and A-Shape anchor their lowest root on the A-string: C fingers toward the nut (`r-1`, `r-3`), whereas A fingers toward the bridge (`r+2`).",
        ),
        GuitarCagedQuizQuestion(
            prompt = "In Root-Position Drop-2 voicing on strings 4–3–2–1, what ascending order of chord tones appears from lowest to highest string?",
            options = listOf(
                "Root (string 4) – 5th (string 3) – 7th (string 2) – 3rd (string 1)",
                "Root – 3rd – 5th – 7th tightly stacked",
                "7th – Root – 3rd – 5th",
                "5th – 3rd – 7th – Root",
            ),
            correctIndex = 0,
            explanation = "Close-position 1st inversion is [5, 7, R, 3]. Dropping the 2nd-highest voice (R) down an octave yields [R, 5, 7, 3]—famous for crisp jazz chord-melody tops!",
        ),
        GuitarCagedQuizQuestion(
            prompt = "Why do jazz guitarists practice all four Drop-2 inversions up a single 4-string set (such as 4–3–2–1 or 5–4–3–2)?",
            options = listOf(
                "Because each inversion moves every single voice cleanly up to the very next chord tone without crossing strings",
                "Because string sets cannot be combined with bass lines",
                "Because guitar strings tune exclusively in fifths",
                "To avoid ever using minor or half-diminished chords",
            ),
            correctIndex = 0,
            explanation = "Ascending Drop-2 inversions behave like horizontal piano voice-leading along the neck, letting melody notes ring continuously in string 1 or string 2!",
        ),
        GuitarCagedQuizQuestion(
            prompt = "To change an A-Shape Cmaj7 (`x-3-5-4-5-3`) into an A-Shape C7 (dominant 7th), which note moves down by 1 semitone?",
            options = listOf(
                "The Major 7th (B4 on G-string fret 4) drops to ♭7 (B♭4 at fret 3)",
                "The Root (C3) moves up to D3",
                "The 5th (G) moves up an augmented 4th",
                "The Major 3rd drops twice to a 9th",
            ),
            correctIndex = 0,
            explanation = "Lowering only the 3rd-string voice from fret 4 (B) to fret 3 (B♭) converts `Cmaj7` instantly into `C7` (`x-3-5-3-5-3`).",
        ),
    )
}
