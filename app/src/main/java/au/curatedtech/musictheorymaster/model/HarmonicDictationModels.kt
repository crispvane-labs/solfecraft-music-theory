package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

enum class HarmonicDictationTier(val label: String) {
    Diatonic("Diatonic Triads"),
    InversionsSevenths("Inversions & 7ths"),
    Chromatic("Sec. Dom & Borrowed"),
}

data class HarmonicDictationItem(
    val id: String,
    val title: String,
    val tier: HarmonicDictationTier,
    val keyLabel: String,
    val tonicChordMidi: List<Int>,
    val expectedRomans: List<String>,
    val paletteRomans: List<String>,
    val chordsMidi: List<List<Int>>,
    val bassHintNotes: List<String>,
)

data class HarmonicDictationEvaluation(
    val matchesPerSlot: List<Boolean>,
    val exactMatch: Boolean,
    val scorePercent: Int,
    val firstMismatchIndex: Int?,
)

object HarmonicDictationEngine {

    val items: List<HarmonicDictationItem> = listOf(
        // Tier 1: Diatonic Triads
        HarmonicDictationItem(
            id = "hd_diatonic_circle",
            title = "50s Turnaround (I – vi – IV – V)",
            tier = HarmonicDictationTier.Diatonic,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "vi", "IV", "V"),
            paletteRomans = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(45, 60, 64, 69),
                listOf(53, 60, 65, 69),
                listOf(55, 59, 62, 67),
            ),
            bassHintNotes = listOf("C3", "A2", "F3", "G3"),
        ),
        HarmonicDictationItem(
            id = "hd_diatonic_authentic",
            title = "Subdominant Cadence (I – IV – V – I)",
            tier = HarmonicDictationTier.Diatonic,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "IV", "V", "I"),
            paletteRomans = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(53, 60, 65, 69),
                listOf(55, 59, 62, 67),
                listOf(48, 60, 64, 67),
            ),
            bassHintNotes = listOf("C3", "F3", "G3", "C3"),
        ),
        HarmonicDictationItem(
            id = "hd_diatonic_supertonic",
            title = "Classical ii–V–I (G Major)",
            tier = HarmonicDictationTier.Diatonic,
            keyLabel = "G Major",
            tonicChordMidi = listOf(55, 62, 67, 71),
            expectedRomans = listOf("I", "ii", "V", "I"),
            paletteRomans = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°"),
            chordsMidi = listOf(
                listOf(55, 62, 67, 71),
                listOf(57, 64, 69, 72),
                listOf(50, 62, 66, 69),
                listOf(55, 62, 67, 71),
            ),
            bassHintNotes = listOf("G3", "A3", "D3", "G3"),
        ),

        // Tier 2: Inversions & 7ths
        HarmonicDictationItem(
            id = "hd_inv_first_drive",
            title = "Ascending Stepwise Bass (I – I6 – IV – V7)",
            tier = HarmonicDictationTier.InversionsSevenths,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "I6", "IV", "V7"),
            paletteRomans = listOf("I", "I6", "IV", "ii6/5", "V7", "vi7", "i", "iv6"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(52, 60, 67, 72),
                listOf(53, 60, 65, 69),
                listOf(55, 59, 65, 67),
            ),
            bassHintNotes = listOf("C3", "E3", "F3", "G3"),
        ),
        HarmonicDictationItem(
            id = "hd_inv_bach_cadence",
            title = "Chorale Pre-Dominant (I – vi7 – ii6/5 – V7)",
            tier = HarmonicDictationTier.InversionsSevenths,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "vi7", "ii6/5", "V7"),
            paletteRomans = listOf("I", "I6", "IV", "ii6/5", "V7", "vi7", "i", "iv6"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(45, 60, 64, 67),
                listOf(53, 60, 62, 69),
                listOf(55, 59, 65, 67),
            ),
            bassHintNotes = listOf("C3", "A2", "F3", "G3"),
        ),
        HarmonicDictationItem(
            id = "hd_inv_minor_cadence",
            title = "Minor Inversion Cadence (i – iv6 – V7 – i)",
            tier = HarmonicDictationTier.InversionsSevenths,
            keyLabel = "A Minor",
            tonicChordMidi = listOf(45, 60, 64, 69),
            expectedRomans = listOf("i", "iv6", "V7", "i"),
            paletteRomans = listOf("I", "I6", "IV", "ii6/5", "V7", "vi7", "i", "iv6"),
            chordsMidi = listOf(
                listOf(45, 60, 64, 69),
                listOf(53, 62, 65, 69),
                listOf(52, 56, 62, 64),
                listOf(45, 60, 64, 69),
            ),
            bassHintNotes = listOf("A2", "F3", "E3", "A2"),
        ),

        // Tier 3: Secondary Dominants & Borrowed Chords
        HarmonicDictationItem(
            id = "hd_chrom_sec_dom",
            title = "Tonicized Dominant (I – V/V – V7 – I)",
            tier = HarmonicDictationTier.Chromatic,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "V/V", "V7", "I"),
            paletteRomans = listOf("I", "V/V", "V7", "iv", "♭VI", "♭VII", "♭II6"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(50, 62, 66, 69),
                listOf(55, 59, 65, 67),
                listOf(48, 60, 64, 67),
            ),
            bassHintNotes = listOf("C3", "D3", "G3", "C3"),
        ),
        HarmonicDictationItem(
            id = "hd_chrom_minor_iv",
            title = "Modal Mixture (I – iv – V7 – I)",
            tier = HarmonicDictationTier.Chromatic,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "iv", "V7", "I"),
            paletteRomans = listOf("I", "V/V", "V7", "iv", "♭VI", "♭VII", "♭II6"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(53, 60, 65, 68),
                listOf(55, 59, 65, 67),
                listOf(48, 60, 64, 67),
            ),
            bassHintNotes = listOf("C3", "F3", "G3", "C3"),
        ),
        HarmonicDictationItem(
            id = "hd_chrom_backdoor",
            title = "Chromatic Plagal Fanfare (I – ♭VI – ♭VII – I)",
            tier = HarmonicDictationTier.Chromatic,
            keyLabel = "C Major",
            tonicChordMidi = listOf(48, 60, 64, 67),
            expectedRomans = listOf("I", "♭VI", "♭VII", "I"),
            paletteRomans = listOf("I", "V/V", "V7", "iv", "♭VI", "♭VII", "♭II6"),
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(56, 60, 63, 68),
                listOf(58, 62, 65, 70),
                listOf(48, 60, 64, 67),
            ),
            bassHintNotes = listOf("C3", "A♭3", "B♭3", "C3"),
        ),
    )

    fun buildTonicAndProgressionSequence(item: HarmonicDictationItem): List<List<Int>> =
        listOf(item.tonicChordMidi) + item.chordsMidi

    fun buildBassSequence(item: HarmonicDictationItem): List<List<Int>> =
        item.chordsMidi.mapNotNull { chord -> chord.minOrNull()?.let { listOf(it) } }

    fun evaluate(
        expectedRomans: List<String>,
        enteredRomans: List<String>,
    ): HarmonicDictationEvaluation {
        if (expectedRomans.isEmpty()) {
            return HarmonicDictationEvaluation(
                matchesPerSlot = emptyList(),
                exactMatch = false,
                scorePercent = 0,
                firstMismatchIndex = null,
            )
        }
        val matches = expectedRomans.mapIndexed { idx, expected ->
            val actual = enteredRomans.getOrNull(idx)?.trim() ?: return@mapIndexed false
            actual == expected
        }
        val correctCount = matches.count { it }
        val exactMatch = enteredRomans.size == expectedRomans.size && correctCount == expectedRomans.size
        val scorePercent = ((correctCount.toDouble() / expectedRomans.size.toDouble()) * 100.0).roundToInt()
        val firstMismatch = matches.indexOfFirst { !it }.takeIf { it >= 0 }
        return HarmonicDictationEvaluation(
            matchesPerSlot = matches,
            exactMatch = exactMatch,
            scorePercent = scorePercent,
            firstMismatchIndex = firstMismatch,
        )
    }
}
