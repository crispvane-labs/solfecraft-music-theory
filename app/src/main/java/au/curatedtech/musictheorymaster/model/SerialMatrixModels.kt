package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.random.Random

data class ToneRowPreset(
    val id: String,
    val title: String,
    val shortLabel: String,
    val composer: String,
    val primeRow: List<Int>,
    val note: String,
)

enum class SerialForm(val label: String, val prefix: String) {
    Prime("Prime", "P"),
    Inversion("Inversion", "I"),
    Retrograde("Retrograde", "R"),
    RetrogradeInversion("Retro-Inv.", "RI"),
}

/**
 * Pure-Kotlin 12-tone serial matrix generator, bijection validator, combinatoriality analyzer,
 * and offline SMF MIDI / XXE-safe MusicXML exporter.
 */
object SerialMatrixEngine {

    const val ROW_LENGTH = 12
    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val presets: List<ToneRowPreset> = listOf(
        ToneRowPreset(
            id = "schoenberg_op25",
            title = "Suite for Piano, Op. 25 (B–A–C–H Finale)",
            shortLabel = "Schoenberg Op.25",
            composer = "Arnold Schoenberg (1923)",
            primeRow = listOf(4, 5, 7, 1, 6, 3, 8, 2, 11, 0, 9, 10),
            note = "Constructed around three tetrachords ending on B♭–A–C–B♮ (German B–A–C–H cipher).",
        ),
        ToneRowPreset(
            id = "webern_op24",
            title = "Concerto for 9 Instruments, Op. 24",
            shortLabel = "Webern Op.24",
            composer = "Anton Webern (1934)",
            primeRow = listOf(11, 10, 2, 3, 7, 6, 8, 4, 5, 0, 1, 9),
            note = "Derived purely from four permutations of [0,1,4] trichords with inversional combinatoriality.",
        ),
        ToneRowPreset(
            id = "berg_violin",
            title = "Violin Concerto (All-Triad Bach Chorale Row)",
            shortLabel = "Berg Concerto",
            composer = "Alban Berg (1935)",
            primeRow = listOf(7, 10, 2, 6, 9, 0, 4, 8, 11, 1, 3, 5),
            note = "Chains Gm–D–Am–E triads before rising through whole-tone steps from a Bach chorale.",
        ),
        ToneRowPreset(
            id = "all_interval",
            title = "All-Interval Symmetrical Wedge",
            shortLabel = "All-Interval",
            composer = "Symmetric 11-Interval Row",
            primeRow = listOf(0, 1, 11, 2, 10, 3, 9, 4, 8, 5, 7, 6),
            note = "Contains every directed interval class 1 through 11 once across its twelve pitches.",
        ),
    )

    fun normalizePc(raw: Int): Int = ((raw % ROW_LENGTH) + ROW_LENGTH) % ROW_LENGTH

    fun pitchName(pc: Int): String = sharpNames[normalizePc(pc)]

    fun isValidToneRow(candidate: List<Int>): Boolean =
        candidate.size == ROW_LENGTH &&
            candidate.all { it in 0 until ROW_LENGTH } &&
            candidate.toSet().size == ROW_LENGTH

    fun sanitizeRow(candidate: List<Int>): List<Int> {
        val seen = linkedSetOf<Int>()
        for (raw in candidate) {
            seen.add(normalizePc(raw))
            if (seen.size == ROW_LENGTH) break
        }
        if (seen.size < ROW_LENGTH) {
            for (pc in 0 until ROW_LENGTH) {
                seen.add(pc)
                if (seen.size == ROW_LENGTH) break
            }
        }
        return seen.toList()
    }

    fun shuffledRow(seed: Long = System.nanoTime()): List<Int> =
        (0 until ROW_LENGTH).shuffled(Random(seed))

    fun buildMatrix(primeRow: List<Int>): List<List<Int>> {
        val clean = sanitizeRow(primeRow)
        val p0 = clean[0]
        return List(ROW_LENGTH) { rowIdx ->
            val rowOffset = normalizePc(p0 - clean[rowIdx])
            List(ROW_LENGTH) { colIdx ->
                normalizePc(clean[colIdx] + rowOffset)
            }
        }
    }

    fun extractForm(
        matrix: List<List<Int>>,
        form: SerialForm,
        transposition: Int = 0,
    ): List<Int> {
        val safeMatrix = if (matrix.size == ROW_LENGTH && matrix.all { isValidToneRow(it) }) {
            matrix
        } else {
            buildMatrix(presets.first().primeRow)
        }
        val p0Start = safeMatrix[0][0]
        val safeTrans = normalizePc(transposition)
        val targetStartPc = normalizePc(p0Start + safeTrans)

        return when (form) {
            SerialForm.Prime -> {
                val r = safeMatrix.indexOfFirst { it[0] == targetStartPc }.coerceAtLeast(0)
                safeMatrix[r]
            }
            SerialForm.Retrograde -> {
                val r = safeMatrix.indexOfFirst { it[0] == targetStartPc }.coerceAtLeast(0)
                safeMatrix[r].asReversed()
            }
            SerialForm.Inversion -> {
                val c = (0 until ROW_LENGTH).firstOrNull { safeMatrix[0][it] == targetStartPc } ?: 0
                List(ROW_LENGTH) { r -> safeMatrix[r][c] }
            }
            SerialForm.RetrogradeInversion -> {
                val c = (0 until ROW_LENGTH).firstOrNull { safeMatrix[0][it] == targetStartPc } ?: 0
                List(ROW_LENGTH) { r -> safeMatrix[ROW_LENGTH - 1 - r][c] }
            }
        }
    }

    fun isHexachordCombinatorial(primeRow: List<Int>): Boolean {
        val clean = sanitizeRow(primeRow)
        val h1 = clean.take(6).toSet()
        val complement = (0 until ROW_LENGTH).filter { it !in h1 }.toSet()
        for (t in 0 until ROW_LENGTH) {
            val transposed = h1.map { normalizePc(it + t) }.toSet()
            val inverted = h1.map { normalizePc(t - it) }.toSet()
            if (transposed == complement || inverted == complement) return true
        }
        return false
    }

    fun rowToMidis(
        pcs: List<Int>,
        baseOctaveMidi: Int = 60,
    ): List<Int> {
        val safeBase = baseOctaveMidi.coerceIn(48, 72)
        return sanitizeRow(pcs).map { pc ->
            (safeBase + pc).coerceIn(48, 84)
        }
    }

    fun exportMidi(
        title: String,
        pcs: List<Int>,
    ): ByteArray {
        val clean = sanitizeRow(pcs)
        val steps = clean.map { pc -> listOf((60 + pc).coerceIn(48, 84)) }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = steps,
            bpm = 108,
            beatsPerChord = 1,
            trackName = title.ifBlank { "12-Tone Row" },
        )
    }

    fun exportMusicXml(
        title: String,
        pcs: List<Int>,
    ): String {
        val clean = sanitizeRow(pcs)
        val steps = clean.map { pc -> listOf((60 + pc).coerceIn(48, 84)) }
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = steps,
            title = title.ifBlank { "12-Tone Serial Row" },
            bpm = 108,
            preferFlats = false,
        )
    }
}
