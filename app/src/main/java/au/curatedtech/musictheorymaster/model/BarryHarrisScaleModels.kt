package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class BarryHarrisScaleMode(
    val id: String,
    val label: String,
    val shortChord: String,
    val chordOffsetsSt: List<Int>,
    val dimOffsetsSt: List<Int>,
    val scaleStepsSt: List<Int>,
    val summary: String,
) {
    Major6thDim(
        id = "maj6_dim",
        label = "Major 6th-Diminished",
        shortChord = "Maj6 + dim7",
        chordOffsetsSt = listOf(0, 4, 7, 9),
        dimOffsetsSt = listOf(2, 5, 8, 11),
        scaleStepsSt = listOf(0, 2, 4, 5, 7, 8, 9, 11),
        summary = "Major scale plus passing #5/♭6: degrees 1-3-5-6 carry Maj6 inversions; 2-4-♭6-7 carry dim7.",
    ),
    Minor6thDim(
        id = "min6_dim",
        label = "Minor 6th-Diminished",
        shortChord = "Min6 + dim7",
        chordOffsetsSt = listOf(0, 3, 7, 9),
        dimOffsetsSt = listOf(2, 5, 8, 11),
        scaleStepsSt = listOf(0, 2, 3, 5, 7, 8, 9, 11),
        summary = "Melodic-minor 6th scale plus passing ♭6: tonic Min6 inversions alternate smoothly with dim7.",
    ),
}

enum class BarryHarrisBorrowKind(
    val id: String,
    val shortLabel: String,
    val label: String,
    val chordFormula: String,
    val moveHint: String,
) {
    Dom7FromDimLower1(
        id = "dom7_lower1",
        shortLabel = "Dom7 (1↓)",
        label = "Lower 1 Dim7 Tone → V7 Dominant",
        chordFormula = "1 – 3 – 5 – ♭7 (drop-2)",
        moveHint = "Lower ♭6 of passing dim7 by 1 semitone to resolve onto V7 with smooth voice leading.",
    ),
    Dom7b9Borrow1(
        id = "dom7b9_borrow",
        shortLabel = "7♭9 (Upper dim7)",
        label = "Borrow Dim7 Over Root → V7♭9",
        chordFormula = "3 – 5 – ♭7 – ♭9",
        moveHint = "Ddim7 over V bass generates a complete rootless V7♭9 shell ready to resolve to I6.",
    ),
    Maj7Borrow1(
        id = "maj7_borrow",
        shortLabel = "Maj7 (6→7)",
        label = "Borrow 1 Tone Into Maj6 → Maj7",
        chordFormula = "1 – 3 – 5 – 7 (drop-2)",
        moveHint = "Swap the scale's 6th with passing dim7's 7th to brighten Maj6 into Maj7.",
    ),
    HalfDimBorrow2(
        id = "m7b5_borrow",
        shortLabel = "iiø7 (Min6 inv)",
        label = "2-Voice Family → Half-Diminished / m7",
        chordFormula = "R – ♭3 – ♭5 – ♭7",
        moveHint = "Shifting two inner dim7 voices turns iv minor6 directly into iiø7 preparing V7♭9.",
    ),
}

data class BarryHarrisStep(
    val degreeIndex: Int,
    val melodyNoteName: String,
    val chordQualityTag: String,
    val isDiminished: Boolean,
    val midis: List<Int>,
)

data class BarryHarrisBorrowVoicing(
    val kind: BarryHarrisBorrowKind,
    val symbol: String,
    val midis: List<Int>,
    val noteNames: List<String>,
    val movedNoteSummary: String,
)

data class BarryHarrisQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object BarryHarrisScaleEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 2 to "D", 3 to "E♭", 5 to "F",
        7 to "G", 8 to "A♭", 9 to "A", 10 to "B♭",
    )

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val norm = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
    }

    private fun noteWithOctave(midi: Int, flats: Boolean): String {
        val clamped = midi.coerceIn(40, 88)
        return pcName(clamped % 12, flats) + ((clamped / 12) - 1)
    }

    /** Builds textbook drop-2 4-note voicing with [melodyOffsetSt] placed in the top voice. */
    private fun drop2FromTopOffset(
        chordOffsets: List<Int>,
        melodyOffsetSt: Int,
        keyRootMidi: Int,
    ): List<Int> {
        val normMel = ((melodyOffsetSt % 12) + 12) % 12
        val targetTop = 12 + normMel
        val closePos = chordOffsets.map { off ->
            val norm = ((off % 12) + 12) % 12
            if (norm > normMel) norm else norm + 12
        }.sorted()
        // Drop the 2nd-highest voice (index 2 of 4) down one octave
        val drop2Rel = if (closePos.size == 4) {
            listOf(closePos[2] - 12, closePos[0], closePos[1], closePos[3])
        } else {
            closePos
        }
        val melodyActual = keyRootMidi + targetTop
        val octaveShift = if (melodyActual > 84) -12 else 0
        return drop2Rel.map { (keyRootMidi + it + octaveShift).coerceIn(43, 88) }
    }

    fun buildScaleHarmonization(
        rootPc: Int,
        mode: BarryHarrisScaleMode,
    ): List<BarryHarrisStep> {
        val normPc = ((rootPc % 12) + 12) % 12
        val flats = preferFlats(normPc) || mode == BarryHarrisScaleMode.Minor6thDim
        val baseMidi = 54 + ((normPc + 6) % 12) - 6 // C4..B3 neighborhood cleanly bounded
        val tagBase = if (mode == BarryHarrisScaleMode.Major6thDim) "Maj6" else "Min6"

        return mode.scaleStepsSt.mapIndexed { degIdx, melOffset ->
            val isDim = degIdx % 2 == 1
            val chordPool = if (isDim) mode.dimOffsetsSt else mode.chordOffsetsSt
            val midis = drop2FromTopOffset(chordPool, melOffset, baseMidi)
            val melName = pcName(normPc + melOffset, flats)
            val qualityTag = if (isDim) "dim7" else tagBase
            BarryHarrisStep(
                degreeIndex = degIdx,
                melodyNoteName = melName,
                chordQualityTag = qualityTag,
                isDiminished = isDim,
                midis = midis,
            )
        }
    }

    fun buildBorrowedVoicing(
        rootPc: Int,
        mode: BarryHarrisScaleMode,
        borrow: BarryHarrisBorrowKind,
    ): BarryHarrisBorrowVoicing {
        val normPc = ((rootPc % 12) + 12) % 12
        val flats = preferFlats(normPc) || mode == BarryHarrisScaleMode.Minor6thDim
        val rootLbl = pcName(normPc, flats)
        val domLbl = pcName(normPc + 7, flats)
        val secondLbl = pcName(normPc + 2, flats)
        val anchor = 54 + ((normPc + 6) % 12) - 6

        val (symbol, relDrop2, summary) = when (borrow) {
            BarryHarrisBorrowKind.Dom7FromDimLower1 -> Triple(
                "${domLbl}7 (from passing dim7)",
                // {B, D, F, Ab} with Ab lowered -> G: drop-2 {G, D, F, B} -> indices [7, 14, 17, 23]
                drop2FromTopOffset(listOf(7, 11, 2, 5), 11, anchor),
                "Passing ${secondLbl}dim7 lower ♭6 → 5 ($rootLbl frame): ${domLbl}7 emerges cleanly.",
            )
            BarryHarrisBorrowKind.Dom7b9Borrow1 -> Triple(
                "${domLbl}7♭9 (rootless dim7 shell)",
                drop2FromTopOffset(mode.dimOffsetsSt, 2, anchor),
                "${secondLbl}dim7 stacked in drop-2 acts directly as a rootless ${domLbl}7♭9 dominant color.",
            )
            BarryHarrisBorrowKind.Maj7Borrow1 -> {
                val seventhSym = if (mode == BarryHarrisScaleMode.Major6thDim) "${rootLbl}maj7" else "${rootLbl}m(maj7)"
                val triad3rd = if (mode == BarryHarrisScaleMode.Major6thDim) 4 else 3
                Triple(
                    seventhSym,
                    drop2FromTopOffset(listOf(0, triad3rd, 7, 11), 11, anchor),
                    "Borrowing 7th degree from passing dim7 replaces 6th → luminous $seventhSym drop-2.",
                )
            }
            BarryHarrisBorrowKind.HalfDimBorrow2 -> Triple(
                "${secondLbl}ø7 (Min6 in Bass)",
                // iiø7 is iv Minor6! e.g. Dø7 = Fm6 ({2, 5, 8, 0})
                drop2FromTopOffset(listOf(2, 5, 8, 0), 0, anchor),
                "Two inner moves turn dim7 into iv6 = ${secondLbl}ø7, launching the textbook iiø7–V7♭9–i6 cadence.",
            )
        }
        val names = relDrop2.map { noteWithOctave(it, flats) }
        return BarryHarrisBorrowVoicing(
            kind = borrow,
            symbol = symbol,
            midis = relDrop2,
            noteNames = names,
            movedNoteSummary = summary,
        )
    }

    fun exportMidi(
        rootPc: Int,
        mode: BarryHarrisScaleMode,
    ): ByteArray {
        val steps = buildScaleHarmonization(rootPc, mode)
        val normPc = ((rootPc % 12) + 12) % 12
        val lbl = pcName(normPc, preferFlats(normPc))
        return StandardMidiWriter.encodeChordsToMidi(
            chords = steps.map { it.midis },
            bpm = 104,
            beatsPerChord = 2,
            trackName = "BH $lbl ${mode.shortChord}",
        )
    }

    fun exportMusicXml(
        rootPc: Int,
        mode: BarryHarrisScaleMode,
    ): String {
        val steps = buildScaleHarmonization(rootPc, mode)
        val normPc = ((rootPc % 12) + 12) % 12
        val flats = preferFlats(normPc) || mode == BarryHarrisScaleMode.Minor6thDim
        val lbl = pcName(normPc, flats)
        val satb = steps.map { st ->
            val m = st.midis
            SatbChordVoicing(
                romanLabel = "${st.melodyNoteName} (${st.chordQualityTag})",
                bassMidi = m[0],
                tenorMidi = m[1],
                altoMidi = m[2],
                sopranoMidi = m[3],
            )
        }
        return MusicXmlWriter.encodeSatbToMusicXml(
            chords = satb,
            title = "Barry Harris $lbl ${mode.label}",
            bpm = 104,
            preferFlats = flats,
        )
    }

    val quizQuestions: List<BarryHarrisQuizQuestion> = listOf(
        BarryHarrisQuizQuestion(
            id = "bh_q1",
            prompt = "How many notes are in the Barry Harris Major 6th-Diminished scale?",
            options = listOf(
                "8 notes (major scale plus chromatic passing ♯5/♭6)",
                "7 notes (standard Ionian mode)",
                "6 notes (hexatonic blues)",
                "12 notes (chromatic aggregate)",
            ),
            correctIndex = 0,
            explanation = "Inserting the passing ♭6 (A♭ in C) creates an 8-note symmetrical grid alternating chord tones (1-3-5-6) and diminished tones (2-4-♭6-7).",
        ),
        BarryHarrisQuizQuestion(
            id = "bh_q2",
            prompt = "In C Major 6th-Diminished, which chord harmonizes passing melody notes D, F, A♭, and B?",
            options = listOf("Inversions of Ddim7 (Bdim7/Fdim7/A♭dim7)", "C6 inversions", "Dm7♭5 inversions", "Fmaj7 rootless shells"),
            correctIndex = 0,
            explanation = "Every off-chord scale tone is harmonized by an inversion of the passing diminished 7th chord {D, F, A♭, B}.",
        ),
        BarryHarrisQuizQuestion(
            id = "bh_q3",
            prompt = "What chord results immediately when you lower ANY single note of a diminished 7th chord by one half-step?",
            options = listOf(
                "A Dominant 7th chord (one of 4 related dominants)",
                "A tonic Major 6th chord",
                "An Augmented triad",
                "A Sus4 quartal chord",
            ),
            correctIndex = 0,
            explanation = "Lowering each of the 4 symmetrical dim7 tones generates 4 closely related V7 chords separated by minor thirds (e.g. G7, B♭7, D♭7, E7 from Bdim7).",
        ),
        BarryHarrisQuizQuestion(
            id = "bh_q4",
            prompt = "In Barry Harris's 6th-chord equivalence rule, a iiø7 half-diminished chord (e.g. Dø7 in C minor) is the exact same pitch collection as which minor 6th chord?",
            options = listOf("iv minor 6 (Fm6: F–A♭–C–D)", "i minor 6 (Cm6)", "v minor 6 (Gm6)", "♭VI minor 6 (A♭m6)"),
            correctIndex = 0,
            explanation = "Min6 rooted on scale degree 4 equals iiø7 in the tonic minor: Fm6 ({F, A♭, C, D}) contains the exact tones of Dm7♭5!",
        ),
        BarryHarrisQuizQuestion(
            id = "bh_q5",
            prompt = "To transform a C6 chord in close position into a classic drop-2 voicing, which voice is dropped down one octave?",
            options = listOf("The 2nd note down from the melody (top voice)", "The lowest note", "All inner voices simultaneously", "The melody note itself"),
            correctIndex = 0,
            explanation = "Dropping the second-highest voice down an octave opens close-position block chords into spacious, balanced piano/guitar/horn drop-2 harmony.",
        ),
        BarryHarrisQuizQuestion(
            id = "bh_q6",
            prompt = "Which scale differentiates the Minor 6th-Diminished scale from Natural Minor (Aeolian)?",
            options = listOf(
                "It includes both ♭6 and raised ♮6 plus raised leading-tone ♮7",
                "It replaces ♭3 with major 3",
                "It omits the Perfect 5th completely",
                "It adds ♭2 instead of ♭6",
            ),
            correctIndex = 0,
            explanation = "Minor 6th-Diminished takes Tonic Min6 (1–♭3–5–♮6) and adds passing dim7 (2–4–♭6–♮7), merging melodic minor brightness with harmonic minor pull.",
        ),
    )
}
