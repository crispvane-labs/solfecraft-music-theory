package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class JazzChordScaleType(
    val id: String,
    val shortLabel: String,
    val title: String,
    val chordSymbol: String,
    val intervals: List<Int>,
    val tensions: String,
    val usageTip: String,
) {
    LydianDominant(
        id = "lydian_dom",
        shortLabel = "Lydian Dom",
        title = "Lydian Dominant (Mixolydian ♯4)",
        chordSymbol = "V7♯11 / ♭II7",
        intervals = listOf(0, 2, 4, 6, 7, 9, 10),
        tensions = "9, ♯11, 13",
        usageTip = "Primary color for non-resolving dominants and tritone substitutions (♭II7♯11).",
    ),
    AlteredSuperLocrian(
        id = "altered",
        shortLabel = "Altered",
        title = "Altered Scale (7th Mode Melodic Minor)",
        chordSymbol = "V7alt",
        intervals = listOf(0, 1, 3, 4, 6, 8, 10),
        tensions = "♭9, ♯9, ♯11, ♭13",
        usageTip = "Maximizes chromatic tension resolving by semitone into Major or minor tonics.",
    ),
    HalfWholeDim(
        id = "half_whole_dim",
        shortLabel = "Half-Whole",
        title = "Symmetrical Half-Whole Diminished",
        chordSymbol = "V7♭9♯9",
        intervals = listOf(0, 1, 3, 4, 6, 7, 9, 10),
        tensions = "♭9, ♯9, ♯11, 13",
        usageTip = "8-note symmetrical octatonic scale uniting natural 13th brightness with ♭9/♯9 bite.",
    ),
    BebopDominant(
        id = "bebop_dom",
        shortLabel = "Bebop Dom",
        title = "8-Note Bebop Dominant",
        chordSymbol = "V7",
        intervals = listOf(0, 2, 4, 5, 7, 9, 10, 11),
        tensions = "Passing ♮7",
        usageTip = "Places chord tones cleanly on downbeats during running eighth-note lines.",
    ),
    PhrygianDominant(
        id = "phrygian_dom",
        shortLabel = "Phrygian Dom",
        title = "Phrygian Dominant (5th Mode Harmonic Minor)",
        chordSymbol = "V7♭9♭13",
        intervals = listOf(0, 1, 4, 5, 7, 8, 10),
        tensions = "♭9, ♭13",
        usageTip = "Essential minor-key dominant scale pulling cleanly to tonic i minor.",
    ),
    DorianMinor(
        id = "dorian",
        shortLabel = "Dorian",
        title = "Jazz Dorian Minor",
        chordSymbol = "ii7",
        intervals = listOf(0, 2, 3, 5, 7, 9, 10),
        tensions = "9, 11, ♮13",
        usageTip = "Raises the 6th degree relative to Aeolian to avoid minor-6th avoid-note clash.",
    ),
}

data class ReharmStep(
    val chordLabel: String,
    val guideThirdName: String,
    val guideSeventhName: String,
    val voicedMidis: List<Int>,
)

enum class ReharmPreset(
    val label: String,
    val shortLabel: String,
    val summary: String,
) {
    StandardTwoFiveOne(
        label = "Standard ii–V7–I",
        shortLabel = "ii–V–I",
        summary = "Smooth 7th→3rd guide-tone resolutions across diatonic ii–V7–I.",
    ),
    TritoneSub(
        label = "Tritone Sub (ii–♭II7–I)",
        shortLabel = "Tritone Sub",
        summary = "Substitutes V7 with dominant 7th 6 semitones away (sharing the same 3rd & 7th tritone).",
    ),
    ColtraneCycle(
        label = "Coltrane Major-3rd Matrix",
        shortLabel = "Coltrane",
        summary = "Rapid symmetrical major-third tonic cycle inspired by Giant Steps.",
    ),
}

object JazzChordScaleEngine {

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

    fun normalizePc(rawPc: Int): Int = ((rawPc % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String {
        val safe = normalizePc(pc)
        return if (preferFlats) flatNames[safe] else sharpNames[safe]
    }

    fun scaleMidis(
        rootPc: Int,
        type: JazzChordScaleType,
        baseOctaveMidi: Int = 60,
    ): List<Int> {
        val safePc = normalizePc(rootPc)
        val safeBase = baseOctaveMidi.coerceIn(48, 72)
        val root = (safeBase + safePc).let { if (it > 72) it - 12 else it }
        val notes = type.intervals.map { (root + it).coerceIn(42, 84) } + (root + 12).coerceIn(42, 84)
        return notes
    }

    fun buildReharmonization(
        keyRootPc: Int,
        preset: ReharmPreset,
    ): List<ReharmStep> {
        val tonic = normalizePc(keyRootPc)
        val preferFlats = tonic in setOf(3, 5, 10)
        val baseMidi = 48 + tonic

        fun stepFor(
            rootOffsetSt: Int,
            suffix: String,
            thirdOffsetSt: Int,
            seventhOffsetSt: Int,
            upperOffsets: List<Int>,
        ): ReharmStep {
            val stepPc = normalizePc(tonic + rootOffsetSt)
            val chordName = "${pitchName(stepPc, preferFlats)}$suffix"
            val guide3 = pitchName(stepPc + thirdOffsetSt, preferFlats)
            val guide7 = pitchName(stepPc + seventhOffsetSt, preferFlats)
            val rootMidi = (baseMidi + rootOffsetSt).let { if (it > 58) it - 12 else it }.coerceIn(42, 58)
            val voiced = (listOf(rootMidi) + upperOffsets.map { (rootMidi + 12 + it).coerceIn(48, 84) })
                .distinct()
                .take(8)
            return ReharmStep(
                chordLabel = chordName,
                guideThirdName = guide3,
                guideSeventhName = guide7,
                voicedMidis = voiced,
            )
        }

        return when (preset) {
            ReharmPreset.StandardTwoFiveOne -> listOf(
                stepFor(2, "m9", 3, 10, listOf(3, 7, 10, 14)),
                stepFor(7, "13", 4, 10, listOf(4, 9, 10, 14)),
                stepFor(0, "maj9", 4, 11, listOf(4, 7, 11, 14)),
            )
            ReharmPreset.TritoneSub -> listOf(
                stepFor(2, "m9", 3, 10, listOf(3, 7, 10, 14)),
                stepFor(1, "7♯11", 4, 10, listOf(4, 6, 10, 14)),
                stepFor(0, "maj9", 4, 11, listOf(4, 7, 11, 14)),
            )
            ReharmPreset.ColtraneCycle -> listOf(
                stepFor(0, "maj7", 4, 11, listOf(4, 7, 11)),
                stepFor(3, "7", 4, 10, listOf(4, 7, 10)),
                stepFor(8, "maj7", 4, 11, listOf(4, 7, 11)),
                stepFor(11, "7", 4, 10, listOf(4, 7, 10)),
                stepFor(4, "maj7", 4, 11, listOf(4, 7, 11)),
                stepFor(7, "7", 4, 10, listOf(4, 7, 10)),
                stepFor(0, "maj9", 4, 11, listOf(4, 7, 11, 14)),
            )
        }
    }

    fun exportReharmMidi(
        keyRootPc: Int,
        preset: ReharmPreset,
    ): ByteArray {
        val steps = buildReharmonization(keyRootPc, preset)
        val safeName = "Reharm ${pitchName(keyRootPc)} ${preset.shortLabel}"
        return StandardMidiWriter.encodeChordsToMidi(
            chords = steps.map { it.voicedMidis },
            bpm = 104,
            beatsPerChord = 2,
            trackName = safeName,
        )
    }

    fun exportReharmMusicXml(
        keyRootPc: Int,
        preset: ReharmPreset,
    ): String {
        val safePc = normalizePc(keyRootPc)
        val steps = buildReharmonization(safePc, preset)
        val preferFlats = safePc in setOf(3, 5, 10)
        val title = "Reharm ${pitchName(safePc, preferFlats)} ${preset.shortLabel}"
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = steps.map { it.voicedMidis },
            title = title,
            bpm = 104,
            preferFlats = preferFlats,
        )
    }
}
