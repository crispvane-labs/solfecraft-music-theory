package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

data class NegativeChordSlot(
    val roman: String,
    val symbol: String,
    val midis: List<Int>,
)

enum class NegativeHarmonyPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val summary: String,
) {
    AuthenticCadence(
        id = "neg_authentic",
        label = "I – IV – V7 – I Authentic",
        shortLabel = "I–IV–V7–I",
        summary = "Maps Authentic V7→I into plagal Negative iiø7/iv6→i attraction.",
    ),
    DooWopProgression(
        id = "neg_submediant",
        label = "I – vi – IV – V – I",
        shortLabel = "I–vi–IV–V–I",
        summary = "Flips sunny Major I–vi–IV–V into dark cinematic i–♭III–v–iv6–i.",
    ),
    JazzTurnaround(
        id = "neg_jazz_251",
        label = "ii7 – V7 – Imaj7",
        shortLabel = "ii7–V7–Imaj7",
        summary = "Mirrors a jazz ii–V–I into v7–iv6–i(maj7) negative voice leading.",
    ),
    PachelbelCircle(
        id = "neg_circle",
        label = "I – V – vi – iii – IV – I",
        shortLabel = "Circle Chain",
        summary = "Circle-of-fifths sequence reflected asymmetrically across the T↔D axis.",
    ),
}

/**
 * Pure-Kotlin Ernst Levy / Circle-of-Fifths Negative Harmony involution engine.
 * Maps pitch classes across the Tonic–Dominant reflection axis `mirror(x) = 2*T + 7 - x (mod 12)`.
 */
object NegativeHarmonyEngine {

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

    fun normalizePc(rawPc: Int): Int = ((rawPc % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = true): String {
        val clean = normalizePc(pc)
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun mirrorPc(rawPc: Int, tonicPc: Int = 0): Int {
        val cleanTonic = normalizePc(tonicPc)
        val cleanPc = normalizePc(rawPc)
        return normalizePc(2 * cleanTonic + 7 - cleanPc)
    }

    fun axisPairs(tonicPc: Int = 0): List<Pair<String, String>> {
        val cleanTonic = normalizePc(tonicPc)
        val preferFlats = cleanTonic in setOf(0, 3, 5, 10)
        // Walk clockwise around Circle-of-Fifths starting from tonic
        val pairs = mutableListOf<Pair<String, String>>()
        val seen = mutableSetOf<Int>()
        for (step in 0 until 12) {
            val pc = normalizePc(cleanTonic + step * 7)
            val mPc = mirrorPc(pc, cleanTonic)
            if (pc !in seen && mPc !in seen) {
                seen.add(pc)
                seen.add(mPc)
                pairs.add(pitchName(pc, preferFlats) to pitchName(mPc, preferFlats))
            }
        }
        return pairs
    }

    private data class OrigDef(
        val roman: String,
        val negRoman: String,
        val rootOffset: Int,
        val intervals: List<Int>,
        val suffix: String,
        val negRootOffsetFromMirrorRoot: Boolean = true,
    )

    private fun defsFor(preset: NegativeHarmonyPreset): List<OrigDef> = when (preset) {
        NegativeHarmonyPreset.AuthenticCadence -> listOf(
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
            OrigDef("IV", "v", 5, listOf(0, 4, 7), ""),
            OrigDef("V7", "iiø7", 7, listOf(0, 4, 7, 10), "7"),
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
        )
        NegativeHarmonyPreset.DooWopProgression -> listOf(
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
            OrigDef("vi", "♭III", 9, listOf(0, 3, 7), "m"),
            OrigDef("IV", "v", 5, listOf(0, 4, 7), ""),
            OrigDef("V", "iv", 7, listOf(0, 4, 7), ""),
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
        )
        NegativeHarmonyPreset.JazzTurnaround -> listOf(
            OrigDef("ii7", "v7", 2, listOf(0, 3, 7, 10), "m7"),
            OrigDef("V7", "iiø7", 7, listOf(0, 4, 7, 10), "7"),
            OrigDef("Imaj7", "im(maj7)", 0, listOf(0, 4, 7, 11), "maj7"),
        )
        NegativeHarmonyPreset.PachelbelCircle -> listOf(
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
            OrigDef("V", "iv", 7, listOf(0, 4, 7), ""),
            OrigDef("vi", "♭III", 9, listOf(0, 3, 7), "m"),
            OrigDef("iii", "♭VI", 4, listOf(0, 3, 7), "m"),
            OrigDef("IV", "v", 5, listOf(0, 4, 7), ""),
            OrigDef("I", "i", 0, listOf(0, 4, 7), ""),
        )
    }

    fun buildComparison(
        tonicPc: Int,
        preset: NegativeHarmonyPreset,
    ): Pair<List<NegativeChordSlot>, List<NegativeChordSlot>> {
        val cleanTonic = normalizePc(tonicPc)
        val preferFlatsOrig = cleanTonic in setOf(3, 5, 10)
        val defs = defsFor(preset).take(MAX_SLOTS)

        val originals = defs.map { d ->
            val chordPc = normalizePc(cleanTonic + d.rootOffset)
            val rootMidi = (48 + chordPc).let { if (it > 58) it - 12 else it }.coerceIn(46, 62)
            val midis = (listOf(rootMidi) + d.intervals.map { (rootMidi + 12 + it).coerceIn(48, 78) }).distinct().take(6)
            NegativeChordSlot(
                roman = d.roman,
                symbol = "${pitchName(chordPc, preferFlatsOrig)}${d.suffix}",
                midis = midis,
            )
        }

        val negatives = defs.map { d ->
            val origPcs = d.intervals.map { normalizePc(cleanTonic + d.rootOffset + it) }
            val negPcs = origPcs.map { mirrorPc(it, cleanTonic) }.distinct()
            val mirroredChordMidis = voiceMirroredChord(
                negPcs = negPcs,
                tonicPc = cleanTonic,
                roman = d.negRoman,
            )
            val displayRootPc = inferNegativeRootPc(negPcs, d.negRoman, cleanTonic)
            val symbol = "${pitchName(displayRootPc, preferFlats = true)}${suffixForNegRoman(d.negRoman)}"
            NegativeChordSlot(
                roman = d.negRoman,
                symbol = symbol,
                midis = mirroredChordMidis,
            )
        }

        return originals to negatives
    }

    private fun inferNegativeRootPc(
        negPcs: List<Int>,
        negRoman: String,
        tonicPc: Int,
    ): Int = when {
        negRoman.startsWith("i") && !negRoman.startsWith("ii") && !negRoman.startsWith("iv") -> tonicPc
        negRoman.startsWith("iv") -> normalizePc(tonicPc + 5)
        negRoman.startsWith("ii") -> normalizePc(tonicPc + 2)
        negRoman.startsWith("v") -> normalizePc(tonicPc + 7)
        negRoman.startsWith("♭III") -> normalizePc(tonicPc + 3)
        negRoman.startsWith("♭VI") -> normalizePc(tonicPc + 8)
        else -> negPcs.firstOrNull() ?: tonicPc
    }

    private fun suffixForNegRoman(negRoman: String): String = when (negRoman) {
        "i", "iv", "v" -> "m"
        "iiø7" -> "ø7"
        "v7" -> "m7"
        "im(maj7)" -> "m(maj7)"
        else -> ""
    }

    private fun voiceMirroredChord(
        negPcs: List<Int>,
        tonicPc: Int,
        roman: String,
    ): List<Int> {
        val rootPc = inferNegativeRootPc(negPcs, roman, tonicPc)
        val bassMidi = (48 + rootPc).let { if (it > 58) it - 12 else it }.coerceIn(46, 62)
        val upper = negPcs.map { pc ->
            val candidate = 60 + pc
            (if (candidate < 60) candidate + 12 else candidate).coerceIn(58, 78)
        }.sorted()
        return (listOf(bassMidi) + upper).distinct().take(6)
    }

    fun exportNegativeMidi(
        tonicPc: Int,
        preset: NegativeHarmonyPreset,
    ): ByteArray {
        val cleanTonic = normalizePc(tonicPc)
        val (_, neg) = buildComparison(cleanTonic, preset)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = neg.map { it.midis },
            bpm = 88,
            beatsPerChord = 2,
            trackName = "Negative ${pitchName(cleanTonic)} ${preset.shortLabel}",
        )
    }

    fun exportNegativeMusicXml(
        tonicPc: Int,
        preset: NegativeHarmonyPreset,
    ): String {
        val cleanTonic = normalizePc(tonicPc)
        val (_, neg) = buildComparison(cleanTonic, preset)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = neg.map { it.midis },
            title = "Negative Harmony (${pitchName(cleanTonic)})",
            bpm = 88,
            preferFlats = true,
        )
    }
}
