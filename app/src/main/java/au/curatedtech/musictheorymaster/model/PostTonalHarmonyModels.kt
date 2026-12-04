package au.curatedtech.musictheorymaster.model

import kotlin.math.min

data class PitchClassSetAnalysis(
    val pitchClasses: List<Int>,
    val normalOrder: List<Int>,
    val primeForm: List<Int>,
    val intervalClassVector: List<Int>,
    val forteLabel: String,
)

data class ModernVoicingSpec(
    val id: String,
    val name: String,
    val tag: String,
    val formula: String,
    val midiNotes: List<Int>,
    val description: String,
)

data class TwelveToneRowPreset(
    val id: String,
    val title: String,
    val composer: String,
    val primeRow: List<Int>,
)

data class TwelveToneMatrix(
    val primeRow: List<Int>,
    val grid: List<List<Int>>,
) {
    fun primeForm(rowIdx: Int): List<Int> =
        grid[rowIdx.coerceIn(0, grid.lastIndex)]

    fun retrogradeForm(rowIdx: Int): List<Int> =
        primeForm(rowIdx).reversed()

    fun inversionForm(colIdx: Int): List<Int> {
        val safeCol = colIdx.coerceIn(0, 11)
        return grid.map { it[safeCol] }
    }

    fun retrogradeInversionForm(colIdx: Int): List<Int> =
        inversionForm(colIdx).reversed()
}

data class PostTonalQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val previewChords: List<List<Int>>,
)

object PostTonalHarmonyEngine {

    private val pcNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun pitchClassLabel(pc: Int): String = pcNames[((pc % 12) + 12) % 12]

    private fun mostCompactRotation(sortedUnique: List<Int>): List<Int> {
        val n = sortedUnique.size
        val rotations = (0 until n).map { r ->
            List(n) { i ->
                val raw = sortedUnique[(r + i) % n]
                if (r + i >= n) raw + 12 else raw
            }
        }
        return rotations.minWith { a, b -> compareMostCompact(a, b) }
    }

    private fun compareMostCompact(a: List<Int>, b: List<Int>): Int {
        val spanA = a.last() - a.first()
        val spanB = b.last() - b.first()
        if (spanA != spanB) return spanA.compareTo(spanB)
        for (i in a.lastIndex downTo 1) {
            val diffA = a[i] - a.first()
            val diffB = b[i] - b.first()
            if (diffA != diffB) return diffA.compareTo(diffB)
        }
        return 0
    }

    private fun identifyForteLabel(primeForm: List<Int>): String =
        when (primeForm) {
            emptyList<Int>() -> "Empty Set"
            listOf(0) -> "1-1 Monochord"
            listOf(0, 1) -> "2-1 Semitone Dyad"
            listOf(0, 2) -> "2-2 Whole-Tone Dyad"
            listOf(0, 3) -> "2-3 Minor Third"
            listOf(0, 4) -> "2-4 Major Third"
            listOf(0, 5) -> "2-5 Perfect 4th / 5th"
            listOf(0, 6) -> "2-6 Tritone"
            listOf(0, 1, 2) -> "3-1 Chromatic Trichord"
            listOf(0, 1, 5) -> "3-4 Semitone + 4th"
            listOf(0, 1, 6) -> "3-5 Viennese Trichord"
            listOf(0, 2, 4) -> "3-6 Whole-Tone Trichord"
            listOf(0, 2, 7) -> "3-9 Quartal / Sus4 Trichord"
            listOf(0, 3, 6) -> "3-10 Diminished Triad"
            listOf(0, 3, 7) -> "3-11 Major / Minor Triad"
            listOf(0, 4, 8) -> "3-12 Augmented Triad"
            listOf(0, 1, 4, 8) -> "4-19 Augmented-Maj7"
            listOf(0, 1, 5, 8) -> "4-20 Major 7th Tetrad"
            listOf(0, 2, 5, 7) -> "4-23 Quartal / Pentatonic Tetrad"
            listOf(0, 2, 5, 8) -> "4-27 Dominant 7th / Half-Dim"
            listOf(0, 3, 6, 9) -> "4-28 Diminished 7th"
            listOf(0, 2, 4, 7, 9) -> "5-35 Anhemitonic Pentatonic"
            listOf(0, 2, 4, 6, 8, 10) -> "6-35 Whole-Tone Hexachord"
            listOf(0, 1, 3, 4, 6, 7, 9, 10) -> "8-28 Octatonic Collection"
            else -> "${primeForm.size}-Note Set (${primeForm.joinToString(",")})"
        }

    fun analyzePitchClassSet(pitchClasses: Collection<Int>): PitchClassSetAnalysis {
        val unique = pitchClasses.map { ((it % 12) + 12) % 12 }.distinct().sorted()
        if (unique.isEmpty()) {
            return PitchClassSetAnalysis(
                pitchClasses = emptyList(),
                normalOrder = emptyList(),
                primeForm = emptyList(),
                intervalClassVector = List(6) { 0 },
                forteLabel = "Empty Set",
            )
        }
        val bestRot = mostCompactRotation(unique)
        val normalOrder = bestRot.map { it % 12 }
        val forwardZero = bestRot.map { it - bestRot.first() }

        val invertedSorted = unique.map { (12 - it) % 12 }.distinct().sorted()
        val bestInvRot = mostCompactRotation(invertedSorted)
        val invZero = bestInvRot.map { it - bestInvRot.first() }

        val primeForm = if (compareMostCompact(forwardZero, invZero) <= 0) forwardZero else invZero

        val icv = MutableList(6) { 0 }
        for (i in unique.indices) {
            for (j in i + 1 until unique.size) {
                val diff = (unique[j] - unique[i] + 12) % 12
                val ic = min(diff, 12 - diff)
                if (ic in 1..6) icv[ic - 1] += 1
            }
        }

        return PitchClassSetAnalysis(
            pitchClasses = unique,
            normalOrder = normalOrder,
            primeForm = primeForm,
            intervalClassVector = icv,
            forteLabel = identifyForteLabel(primeForm),
        )
    }

    val modernVoicings: List<ModernVoicingSpec> = listOf(
        ModernVoicingSpec(
            id = "mod_quartal",
            name = "Quartal Stack (McCoy / Hindemith)",
            tag = "Open 4ths",
            formula = "C4 – F4 – B♭4 – E♭5",
            midiNotes = listOf(60, 65, 70, 75),
            description = "Stacked perfect fourths eliminate major/minor third pull for spacious modal suspension.",
        ),
        ModernVoicingSpec(
            id = "mod_quintal",
            name = "Quintal Sonority (Copland)",
            tag = "Wide 5ths",
            formula = "C3 – G3 – D4 – A4",
            midiNotes = listOf(48, 55, 62, 69),
            description = "Stacked fifths create crystalline open-prairie Americana resonance without tertian weight.",
        ),
        ModernVoicingSpec(
            id = "mod_oct_hw",
            name = "Octatonic (Half–Whole)",
            tag = "Symmetric 8-28",
            formula = "C4 – D♭4 – E♭4 – E4 – F♯4 – G4 – A4 – B♭4",
            midiNotes = listOf(60, 61, 63, 64, 66, 67, 69, 70),
            description = "Alternating H–W steps supporting C7(♭9,♯9,♯11,13) and Stravinsky-Bartók symmetries.",
        ),
        ModernVoicingSpec(
            id = "mod_oct_wh",
            name = "Octatonic (Whole–Half)",
            tag = "Dim7 Parent",
            formula = "C4 – D4 – E♭4 – F4 – F♯4 – A♭4 – A4 – B4",
            midiNotes = listOf(60, 62, 63, 65, 66, 68, 69, 71),
            description = "Alternating W–H steps pairing two interlocked diminished-7th chords.",
        ),
        ModernVoicingSpec(
            id = "mod_wholetone",
            name = "Whole-Tone Hexachord (Debussy)",
            tag = "6-35 Symm",
            formula = "C4 – D4 – E4 – F♯4 – A♭4 – B♭4",
            midiNotes = listOf(60, 62, 64, 66, 68, 70),
            description = "Zero semitones (ic1 = 0) and zero perfect fifths (ic5 = 0) dissolve tonal gravity.",
        ),
        ModernVoicingSpec(
            id = "mod_petrushka",
            name = "Petrushka Polychord (Stravinsky)",
            tag = "Bitonal C + F♯",
            formula = "C4–E4–G4 + F♯4–A♯4–C♯5",
            midiNotes = listOf(60, 64, 67, 66, 70, 73),
            description = "Superimposes C Major and F♯ Major triads (a tritone apart) simultaneously inside one octatonic field.",
        ),
    )

    val rowPresets: List<TwelveToneRowPreset> = listOf(
        TwelveToneRowPreset(
            id = "row_schoenberg_op25",
            title = "Schoenberg • Suite Op. 25",
            composer = "Arnold Schoenberg (B–A–C–H motif)",
            primeRow = listOf(4, 5, 7, 1, 6, 3, 8, 2, 11, 0, 9, 10),
        ),
        TwelveToneRowPreset(
            id = "row_webern_op24",
            title = "Webern • Concerto Op. 24 (Derived)",
            composer = "Anton Webern (4 symmetric (0,1,4) cells)",
            primeRow = listOf(11, 10, 2, 3, 7, 6, 8, 4, 5, 0, 1, 9),
        ),
        TwelveToneRowPreset(
            id = "row_berg_lyric",
            title = "Berg • Lyric Suite (All-Interval)",
            composer = "Alban Berg (Every interval 1..11 once)",
            primeRow = listOf(5, 4, 0, 9, 7, 2, 8, 1, 3, 6, 10, 11),
        ),
    )

    fun buildTwelveToneMatrix(rawRow: List<Int>): TwelveToneMatrix {
        val normalized = rawRow.map { ((it % 12) + 12) % 12 }
        val p0 = if (normalized.size == 12 && normalized.distinct().size == 12) {
            normalized
        } else {
            rowPresets.first().primeRow
        }
        val anchor = p0.first()
        val i0 = p0.map { p -> (2 * anchor - p + 24) % 12 }
        val grid = i0.map { rowStart ->
            p0.map { colVal -> (rowStart + colVal - anchor + 24) % 12 }
        }
        return TwelveToneMatrix(primeRow = p0, grid = grid)
    }

    val quizQuestions: List<PostTonalQuizQuestion> = listOf(
        PostTonalQuizQuestion(
            id = "ptq_viennese",
            prompt = "Which prime form defines the 'Viennese Trichord' (e.g., C – C♯ – F♯) beloved by Webern and Berg?",
            options = listOf("(0, 1, 6)", "(0, 3, 7)", "(0, 4, 8)", "(0, 2, 7)"),
            correctIndex = 0,
            explanation = "C–C♯–F♯ compresses to Prime Form (0, 1, 6), combining semitone tension with tritone & fourth symmetry.",
            previewChords = listOf(listOf(60, 61, 66)),
        ),
        PostTonalQuizQuestion(
            id = "ptq_wholetone_icv",
            prompt = "Why does a Whole-Tone collection (6-35) lack dominant-tonic leading resolution?",
            options = listOf(
                "Its Interval-Class Vector <0,6,0,6,0,3> contains zero semitones (ic1) and zero fifths (ic5)",
                "It consists purely of perfect fifths stacked recursively",
                "It doubles the major 7th twice",
                "Every interval inside it is an odd semitone",
            ),
            correctIndex = 0,
            explanation = "Whole-tone scales contain only even-semitone intervals (ic2, ic4, ic6), removing both semitone pull and fifth polarity.",
            previewChords = listOf(listOf(60, 62, 64, 66, 68, 70)),
        ),
        PostTonalQuizQuestion(
            id = "ptq_quartal",
            prompt = "Which pitches create an uninverted 4-note Quartal Chord rooted on C?",
            options = listOf("C – F – B♭ – E♭", "C – E – G – B", "C – D♭ – E – G", "C – F♯ – G – C♯"),
            correctIndex = 0,
            explanation = "Quartal harmony stacks consecutive perfect fourths (+5 semitones): C → F → B♭ → E♭.",
            previewChords = listOf(listOf(60, 65, 70, 75)),
        ),
        PostTonalQuizQuestion(
            id = "ptq_petrushka",
            prompt = "Stravinsky's famous 'Petrushka Chord' pairs C Major simultaneously with which tritone-distant major triad?",
            options = listOf("F♯ Major (F♯ – A♯ – C♯)", "G Major (G – B – D)", "F Major (F – A – C)", "D Minor (D – F – A)"),
            correctIndex = 0,
            explanation = "Combining {C, E, G} and {F♯, A♯, C♯} fills 6 notes of an Octatonic (Half-Whole) collection simultaneously.",
            previewChords = listOf(listOf(60, 64, 67, 66, 70, 73)),
        ),
        PostTonalQuizQuestion(
            id = "ptq_triad_prime",
            prompt = "Under Pitch-Class Set inversion equivalence, both C Major (0,4,7) and C Minor (0,3,7) share what Prime Form?",
            options = listOf("(0, 3, 7) • Set 3-11", "(0, 4, 8) • Set 3-12", "(0, 2, 5) • Set 3-7", "(0, 1, 4) • Set 3-3"),
            correctIndex = 0,
            explanation = "Because inverting a major triad produces a minor triad, both share Forte number 3-11: (0, 3, 7).",
            previewChords = listOf(listOf(60, 64, 67), listOf(60, 63, 67)),
        ),
        PostTonalQuizQuestion(
            id = "ptq_twelve_tone_r",
            prompt = "In Serialism, how is Retrograde (R0) constructed from a Prime twelve-tone row (P0)?",
            options = listOf(
                "By reading P0 backwards from note 12 to note 1",
                "By inverting every pitch interval upside down first",
                "By shifting all pitches up 7 semitones",
                "By sorting the pitch classes chromatically",
            ),
            correctIndex = 0,
            explanation = "Retrograde preserves the row order in reverse (end-to-start), whereas Inversion mirrors interval directions.",
            previewChords = listOf(listOf(64), listOf(65), listOf(67), listOf(61)),
        ),
    )
}
