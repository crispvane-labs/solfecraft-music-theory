package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class WalkingBassStyle(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    RootsAndFifths("roots_fifths", "Roots & 5ths", "Roots & 5ths"),
    ScalarStepwise("scalar", "Scalar Stepwise", "Scalar"),
    ChromaticApproach("chromatic", "Chromatic Approach", "Chromatic"),
    DominantEnclosure("enclosure", "Dominant Enclosure", "Enclosure"),
}

data class WalkingBassBarSpec(
    val chordSuffix: String,
    val rootOffsetSt: Int,
    val thirdSt: Int,
    val fifthSt: Int,
    val scalarSecondSt: Int,
    val compIntervals: List<Int>,
)

enum class WalkingBassPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val bpm: Int,
    val summary: String,
) {
    TwoFiveOneSix(
        id = "wb_2516",
        label = "ii7 – V7 – Imaj7 – VI7",
        shortLabel = "ii–V–I–VI",
        bpm = 124,
        summary = "Classic jazz turnaround linking minor ii7 and secondary VI7 via walking lines.",
    ),
    BluesTurnaround(
        id = "wb_blues",
        label = "I7 – IV7 – ii7 – V7 (Blues)",
        shortLabel = "Blues Bars",
        bpm = 116,
        summary = "Dominant seventh shuffle baseline targeting guide tones and half-step pickups.",
    ),
    RhythmChangesA(
        id = "wb_rhythm",
        label = "Imaj7 – VI7 – ii7 – V7",
        shortLabel = "Rhythm A",
        bpm = 136,
        summary = "Up-tempo swing I–VI–ii–V bass motion built on smooth voice-leading contours.",
    ),
    BaroqueGround(
        id = "wb_baroque",
        label = "i – VII – VI – V7 (Ground Bass)",
        shortLabel = "Passacaglia",
        bpm = 92,
        summary = "Descending Baroque lament bass with continuo figure voice-leading.",
    ),
}

data class WalkingBassBeat(
    val barIndex: Int,
    val beatInBar: Int,
    val bassMidi: Int,
    val noteLabel: String,
    val chordSymbol: String,
    val functionTag: String,
    val compChordMidis: List<Int>,
)

/**
 * Pure-Kotlin 4-bar walking-bass & Baroque continuo line generator.
 * Enforces double-bass / cello register clamping (`MIDI 28..55`) and bounded 32-beat sequences.
 */
object WalkingBassEngine {

    const val MIN_BASS_MIDI = 28
    const val MAX_BASS_MIDI = 55
    const val MAX_BEATS = 32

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
        val clean = normalizePc(pc)
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    private fun barsFor(preset: WalkingBassPreset): List<WalkingBassBarSpec> = when (preset) {
        WalkingBassPreset.TwoFiveOneSix -> listOf(
            WalkingBassBarSpec("m7", 2, 3, 7, 2, listOf(3, 7, 10)),
            WalkingBassBarSpec("7", 7, 4, 7, 2, listOf(4, 7, 10)),
            WalkingBassBarSpec("maj7", 0, 4, 7, 2, listOf(4, 7, 11)),
            WalkingBassBarSpec("7", 9, 4, 7, 1, listOf(4, 7, 10)),
        )
        WalkingBassPreset.BluesTurnaround -> listOf(
            WalkingBassBarSpec("7", 0, 4, 7, 2, listOf(4, 7, 10)),
            WalkingBassBarSpec("7", 5, 4, 7, 2, listOf(4, 7, 10)),
            WalkingBassBarSpec("m7", 2, 3, 7, 2, listOf(3, 7, 10)),
            WalkingBassBarSpec("7", 7, 4, 7, 2, listOf(4, 7, 10)),
        )
        WalkingBassPreset.RhythmChangesA -> listOf(
            WalkingBassBarSpec("maj7", 0, 4, 7, 2, listOf(4, 7, 11)),
            WalkingBassBarSpec("7", 9, 4, 7, 2, listOf(4, 7, 10)),
            WalkingBassBarSpec("m7", 2, 3, 7, 2, listOf(3, 7, 10)),
            WalkingBassBarSpec("7", 7, 4, 7, 2, listOf(4, 7, 10)),
        )
        WalkingBassPreset.BaroqueGround -> listOf(
            WalkingBassBarSpec("m", 0, 3, 7, 2, listOf(3, 7)),
            WalkingBassBarSpec("", 10, 4, 7, 2, listOf(4, 7)),
            WalkingBassBarSpec("", 8, 4, 7, 2, listOf(4, 7)),
            WalkingBassBarSpec("7", 7, 4, 7, 1, listOf(4, 7, 10)),
        )
    }

    private fun clampBass(rawMidi: Int): Int = rawMidi.coerceIn(MIN_BASS_MIDI, MAX_BASS_MIDI)

    private fun barRootMidi(tonicPc: Int, rootOffsetSt: Int): Int {
        val pc = normalizePc(tonicPc + rootOffsetSt)
        val raw = 36 + pc
        val adjusted = if (raw > 44) raw - 12 else raw
        return clampBass(adjusted)
    }

    fun generateLine(
        keyRootPc: Int,
        preset: WalkingBassPreset,
        barStyles: List<WalkingBassStyle> = List(4) { WalkingBassStyle.RootsAndFifths },
    ): List<WalkingBassBeat> {
        val cleanTonic = normalizePc(keyRootPc)
        val preferFlats = cleanTonic in setOf(3, 5, 10)
        val bars = barsFor(preset)
        val out = mutableListOf<WalkingBassBeat>()

        bars.forEachIndexed { barIdx, spec ->
            if (out.size >= MAX_BEATS) return@forEachIndexed
            val rootPc = normalizePc(cleanTonic + spec.rootOffsetSt)
            val chordSymbol = "${pitchName(rootPc, preferFlats)}${spec.chordSuffix}"
            val rMidi = barRootMidi(cleanTonic, spec.rootOffsetSt)
            val nextSpec = bars[(barIdx + 1) % bars.size]
            val nextRoot = barRootMidi(cleanTonic, nextSpec.rootOffsetSt)
            val style = barStyles.getOrNull(barIdx) ?: WalkingBassStyle.RootsAndFifths

            val compMidis = spec.compIntervals.map { iv ->
                (58 + ((rootPc + iv) % 12)).let { if (it < 60) it + 12 else it }.coerceIn(58, 76)
            }.sorted()

            val beatPairs: List<Pair<Int, String>> = when (style) {
                WalkingBassStyle.RootsAndFifths -> listOf(
                    rMidi to "Root",
                    clampBass(rMidi + spec.thirdSt) to "3rd",
                    clampBass(rMidi + spec.fifthSt) to "5th",
                    clampBass(if (rMidi + spec.fifthSt > nextRoot + 4) nextRoot + 7 else rMidi + spec.fifthSt) to "5→R",
                )
                WalkingBassStyle.ScalarStepwise -> listOf(
                    rMidi to "Root",
                    clampBass(rMidi + spec.scalarSecondSt) to "2nd",
                    clampBass(rMidi + spec.thirdSt) to "3rd",
                    clampBass(if (nextRoot > rMidi) nextRoot - 2 else nextRoot + 2) to "Sc→R",
                )
                WalkingBassStyle.ChromaticApproach -> listOf(
                    rMidi to "Root",
                    clampBass(rMidi + spec.thirdSt) to "3rd",
                    clampBass(rMidi + spec.fifthSt) to "5th",
                    clampBass(nextRoot - 1) to "Chr♭",
                )
                WalkingBassStyle.DominantEnclosure -> listOf(
                    rMidi to "Root",
                    clampBass(nextRoot + 2) to "Enc+",
                    clampBass(nextRoot - 1) to "Enc−",
                    clampBass(nextRoot + 1) to "Chr♯",
                )
            }

            beatPairs.forEachIndexed { beatIdx, (rawMidi, tag) ->
                if (out.size < MAX_BEATS) {
                    val safeMidi = clampBass(rawMidi)
                    out.add(
                        WalkingBassBeat(
                            barIndex = barIdx,
                            beatInBar = beatIdx + 1,
                            bassMidi = safeMidi,
                            noteLabel = noteLabel(safeMidi, preferFlats),
                            chordSymbol = chordSymbol,
                            functionTag = tag,
                            compChordMidis = compMidis,
                        ),
                    )
                }
            }
        }
        return out
    }

    fun toPlaybackSequence(
        beats: List<WalkingBassBeat>,
        includeComping: Boolean,
    ): List<List<Int>> = beats.take(MAX_BEATS).map { beat ->
        val safeBass = clampBass(beat.bassMidi)
        if (includeComping && (beat.beatInBar == 1 || beat.beatInBar == 3)) {
            (listOf(safeBass) + beat.compChordMidis.map { it.coerceIn(48, 84) }).distinct().take(6)
        } else {
            listOf(safeBass)
        }
    }

    fun exportMidi(
        keyRootPc: Int,
        preset: WalkingBassPreset,
        barStyles: List<WalkingBassStyle>,
    ): ByteArray {
        val beats = generateLine(keyRootPc, preset, barStyles)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = toPlaybackSequence(beats, includeComping = true),
            bpm = preset.bpm,
            beatsPerChord = 1,
            trackName = "Walking Bass ${pitchName(keyRootPc)} ${preset.shortLabel}",
        )
    }

    fun exportMusicXml(
        keyRootPc: Int,
        preset: WalkingBassPreset,
        barStyles: List<WalkingBassStyle>,
    ): String {
        val cleanPc = normalizePc(keyRootPc)
        val preferFlats = cleanPc in setOf(3, 5, 10)
        val beats = generateLine(cleanPc, preset, barStyles)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = toPlaybackSequence(beats, includeComping = true),
            title = "Walking Bass (${pitchName(cleanPc, preferFlats)} ${preset.shortLabel})",
            bpm = preset.bpm,
            preferFlats = preferFlats,
        )
    }
}
