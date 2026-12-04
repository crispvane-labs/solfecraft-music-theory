package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class ParallelMode(
    val id: String,
    val label: String,
    val alteredDegreeTag: String,
) {
    Ionian("ionian", "Ionian", "Diatonic Major"),
    Aeolian("aeolian", "Aeolian", "♭3, ♭6, ♭7"),
    Dorian("dorian", "Dorian", "♭3, ♮6, ♭7"),
    Mixolydian("mixolydian", "Mixolydian", "♭7"),
    Phrygian("phrygian", "Phrygian", "♭2, ♭3, ♭6, ♭7"),
    Lydian("lydian", "Lydian", "♯4"),
}

data class BorrowedChordOption(
    val id: String,
    val roman: String,
    val mode: ParallelMode,
    val rootOffsetSt: Int,
    val intervals: List<Int>,
    val qualitySuffix: String,
    val alteredDegrees: String,
    val colorNote: String,
) {
    val isBorrowed: Boolean
        get() = mode != ParallelMode.Ionian
}

object ModalInterchangeEngine {

    const val MAX_SLOTS = 8

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "G" to 7,
        "D" to 2,
        "F" to 5,
        "B♭" to 10,
        "E♭" to 3,
    )

    val catalog: List<BorrowedChordOption> = listOf(
        BorrowedChordOption("ion_i", "I", ParallelMode.Ionian, 0, listOf(0, 4, 7), "", "Tonic", "Home tonic Major triad."),
        BorrowedChordOption("ion_ii", "ii", ParallelMode.Ionian, 2, listOf(0, 3, 7), "m", "Diatonic", "Supertonic minor triad."),
        BorrowedChordOption("ion_iv", "IV", ParallelMode.Ionian, 5, listOf(0, 4, 7), "", "Diatonic", "Warm diatonic subdominant Major."),
        BorrowedChordOption("ion_v7", "V7", ParallelMode.Ionian, 7, listOf(0, 4, 7, 10), "7", "Diatonic", "Authentic dominant seventh chord."),
        BorrowedChordOption("ion_vi", "vi", ParallelMode.Ionian, 9, listOf(0, 3, 7), "m", "Diatonic", "Relative minor submediant."),
        BorrowedChordOption("aeo_iv", "iv", ParallelMode.Aeolian, 5, listOf(0, 3, 7), "m", "Lowers 6 → ♭6", "Minor subdominant sigh resolving plagally to I."),
        BorrowedChordOption("aeo_bvi", "♭VI", ParallelMode.Aeolian, 8, listOf(0, 4, 7), "", "Lowers 6→♭6, 3→♭3", "Panoramic Romantic submediant lift."),
        BorrowedChordOption("mix_bvii", "♭VII", ParallelMode.Mixolydian, 10, listOf(0, 4, 7), "", "Lowers 7 → ♭7", "Heroic rock/film backdoor cadence chord (♭VII → I)."),
        BorrowedChordOption("mix_v", "v", ParallelMode.Mixolydian, 7, listOf(0, 3, 7), "m", "Lowers 7 → ♭7", "Modal minor dominant without leading tone pull."),
        BorrowedChordOption("dor_biii", "♭III", ParallelMode.Dorian, 3, listOf(0, 4, 7), "", "Lowers 3→♭3, 7→♭7", "Chromatic mediant richness from parallel Dorian/Aeolian."),
        BorrowedChordOption("aeo_ii_half", "iiø7", ParallelMode.Aeolian, 2, listOf(0, 3, 6, 10), "ø7", "Lowers 6 → ♭6", "Expressive minor-mode predominant leading into V7."),
        BorrowedChordOption("phr_bii", "♭II", ParallelMode.Phrygian, 1, listOf(0, 4, 7), "", "Lowers 2 → ♭2", "Lush Neapolitan / Phrygian half-step cadence down to I."),
        BorrowedChordOption("lyd_ii", "II", ParallelMode.Lydian, 2, listOf(0, 4, 7), "", "Raises 4 → ♯4", "Luminous Lydian supertonic triad with raised ♯4."),
    )

    fun optionById(id: String): BorrowedChordOption =
        catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun defaultProgression(): List<BorrowedChordOption> = listOf(
        optionById("ion_i"),
        optionById("ion_iv"),
        optionById("aeo_iv"),
        optionById("ion_i"),
    )

    fun resetDiatonicProgression(): List<BorrowedChordOption> = listOf(
        optionById("ion_i"),
        optionById("ion_iv"),
        optionById("ion_v7"),
        optionById("ion_i"),
    )

    fun normalizePc(rawPc: Int): Int = ((rawPc % 12) + 12) % 12

    fun chordSymbol(
        keyRootPc: Int,
        option: BorrowedChordOption,
    ): String {
        val tonic = normalizePc(keyRootPc)
        val chordPc = normalizePc(tonic + option.rootOffsetSt)
        val preferFlats = tonic in setOf(3, 5, 10) || option.roman.startsWith("♭")
        val rootName = if (preferFlats) flatNames[chordPc] else sharpNames[chordPc]
        return "$rootName${option.qualitySuffix}"
    }

    fun voicedMidis(
        keyRootPc: Int,
        option: BorrowedChordOption,
    ): List<Int> {
        val tonic = normalizePc(keyRootPc)
        val rootMidi = (48 + tonic + option.rootOffsetSt).let { if (it > 60) it - 12 else it }.coerceIn(42, 60)
        return (listOf(rootMidi) + option.intervals.map { (rootMidi + 12 + it).coerceIn(48, 84) })
            .distinct()
            .take(8)
    }

    fun progressionMidis(
        keyRootPc: Int,
        slots: List<BorrowedChordOption>,
    ): List<List<Int>> = slots.take(MAX_SLOTS).map { voicedMidis(keyRootPc, it) }

    fun exportMidi(
        keyRootPc: Int,
        slots: List<BorrowedChordOption>,
    ): ByteArray {
        val cleanPc = normalizePc(keyRootPc)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = progressionMidis(cleanPc, slots),
            bpm = 88,
            beatsPerChord = 2,
            trackName = "Modal Interchange ${sharpNames[cleanPc]}",
        )
    }

    fun exportMusicXml(
        keyRootPc: Int,
        slots: List<BorrowedChordOption>,
    ): String {
        val cleanPc = normalizePc(keyRootPc)
        val preferFlats = cleanPc in setOf(3, 5, 10)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = progressionMidis(cleanPc, slots),
            title = "Modal Interchange (${if (preferFlats) flatNames[cleanPc] else sharpNames[cleanPc]})",
            bpm = 88,
            preferFlats = preferFlats,
        )
    }
}
