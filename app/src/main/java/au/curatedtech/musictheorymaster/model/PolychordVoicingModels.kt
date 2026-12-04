package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class LeftHandShell(
    val id: String,
    val label: String,
    val shortLabel: String,
    val suffix: String,
    val offsets: List<Int>,
) {
    Dom7Shell("dom7", "Dominant 7th Shell", "V7 Shell", "7", listOf(0, 4, 10)),
    Maj7Shell("maj7", "Major 7th Shell", "Maj7 Shell", "maj7", listOf(0, 4, 11)),
    Min7Shell("min7", "Minor 7th Shell", "m7 Shell", "m7", listOf(0, 3, 10)),
    TonicPedal("pedal", "Root–Fifth Pedal", "R–5 Pedal", "", listOf(0, 7)),
}

enum class UpperStructureType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val rootOffset: Int,
    val intervals: List<Int>,
    val triadSuffix: String,
    val derivedTensions: String,
    val colorNote: String,
) {
    UstMajorII(
        id = "ust_ii",
        label = "US II (Lydian 9 / ♯11 / 13)",
        shortLabel = "US II",
        rootOffset = 2,
        intervals = listOf(0, 4, 7),
        triadSuffix = "",
        derivedTensions = "9, ♯11, 13",
        colorNote = "Supertonic Major triad above Dominant shell yields radiant Lydian Dominant upper extensions.",
    ),
    UstFlatIII(
        id = "ust_biii",
        label = "US ♭III (Symm. Diminished ♯9 / ♭5 / ♭7)",
        shortLabel = "US ♭III",
        rootOffset = 3,
        intervals = listOf(0, 4, 7),
        triadSuffix = "",
        derivedTensions = "♯9, 5, ♭7",
        colorNote = "Crisp half-whole diminished crunch projecting blue-note ♯9 over dominant seventh harmony.",
    ),
    UstSharpIV(
        id = "ust_siv",
        label = "US ♯IV (Altered / Petrushka ♭9 / ♯11)",
        shortLabel = "US ♯IV",
        rootOffset = 6,
        intervals = listOf(0, 4, 7),
        triadSuffix = "",
        derivedTensions = "♯11, ♭7, ♭9",
        colorNote = "Tritone-apart Major triad mirroring Stravinsky's Petrushka bitonal sparkle (C + F♯).",
    ),
    UstFlatVI(
        id = "ust_bvi",
        label = "US ♭VI (Altered ♭13 / R / ♯9)",
        shortLabel = "US ♭VI",
        rootOffset = 8,
        intervals = listOf(0, 4, 7),
        triadSuffix = "",
        derivedTensions = "♭13, R, ♯9",
        colorNote = "Lush altered dominant climax driving chromatic semitone voice leading into tonic Major.",
    ),
    UstMajorVI(
        id = "ust_vi",
        label = "US VI (Diminished 13 / ♭9 / 3)",
        shortLabel = "US VI",
        rootOffset = 9,
        intervals = listOf(0, 4, 7),
        triadSuffix = "",
        derivedTensions = "13, ♭9, 3",
        colorNote = "Submediant Major triad produces shimmering dominant 13(♭9) octatonic color.",
    ),
    SoWhatQuartal(
        id = "so_what",
        label = "So What Quartal Stack (4–4–4–3)",
        shortLabel = "Quartal",
        rootOffset = 0,
        intervals = listOf(0, 5, 10, 15, 19),
        triadSuffix = "11",
        derivedTensions = "R, 11, ♭7, ♭3, 5",
        colorNote = "Iconic Bill Evans Dorian quartal piano voicing built from stacked Perfect 4ths topped by a 3rd.",
    ),
    PetrushkaBitonal(
        id = "petrushka",
        label = "Bitonal Minor/Major Split Stack",
        shortLabel = "Bitonal",
        rootOffset = 1,
        intervals = listOf(0, 3, 7),
        triadSuffix = "m",
        derivedTensions = "♭9, 3, ♭13",
        colorNote = "Superimposes semitone-apart minor triad above the LH shell for modernist polytonal color.",
    ),
}

data class PolychordVoicingResult(
    val symbol: String,
    val lhMidis: List<Int>,
    val rhMidis: List<Int>,
    val combinedMidis: List<Int>,
    val derivedTensions: String,
    val description: String,
)

/**
 * Pure-Kotlin upper-structure triad, quartal, and bitonal polychord builder with strict LH/RH bounds.
 */
object PolychordVoicingEngine {

    const val MAX_VOICES = 8
    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "F" to 5,
        "B♭" to 10,
        "E♭" to 3,
        "G" to 7,
        "D" to 2,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String {
        val clean = normalizePc(pc)
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    fun buildVoicing(
        rootPc: Int,
        lhShell: LeftHandShell,
        upperStructure: UpperStructureType,
    ): PolychordVoicingResult {
        val cleanPc = normalizePc(rootPc)
        val preferFlats = cleanPc in setOf(3, 5, 10)
        val lhBase = (48 + cleanPc).let { if (it > 56) it - 12 else it }.coerceIn(46, 56)
        val lhMidis = lhShell.offsets.map { (lhBase + it).coerceIn(46, 64) }.distinct().take(4)

        val upperPc = normalizePc(cleanPc + upperStructure.rootOffset)
        val rhRoot = (60 + upperPc).coerceIn(60, 74)
        val rhMidis = upperStructure.intervals
            .map { (rhRoot + it).coerceIn(60, 84) }
            .distinct()
            .take(5)

        val combined = (lhMidis + rhMidis).distinct().take(MAX_VOICES)
        val lhName = "${pitchName(cleanPc, preferFlats)}${lhShell.suffix}"
        val rhName = "${pitchName(upperPc, preferFlats)}${upperStructure.triadSuffix}"
        val symbol = if (upperStructure == UpperStructureType.SoWhatQuartal) {
            "${pitchName(cleanPc, preferFlats)}m11 (So What)"
        } else {
            "$rhName / $lhName"
        }

        return PolychordVoicingResult(
            symbol = symbol,
            lhMidis = lhMidis,
            rhMidis = rhMidis,
            combinedMidis = combined,
            derivedTensions = upperStructure.derivedTensions,
            description = upperStructure.colorNote,
        )
    }

    fun exportMidi(result: PolychordVoicingResult): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(result.lhMidis, result.rhMidis, result.combinedMidis),
            bpm = 84,
            beatsPerChord = 2,
            trackName = result.symbol,
        )

    fun exportMusicXml(result: PolychordVoicingResult): String =
        MusicXmlWriter.encodeProgressionToMusicXml(
            chords = listOf(result.lhMidis, result.rhMidis, result.combinedMidis),
            title = result.symbol,
            bpm = 84,
        )
}
