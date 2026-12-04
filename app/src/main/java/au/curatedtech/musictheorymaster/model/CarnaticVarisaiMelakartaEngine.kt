package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Carnatic Sarali/Jante Varisai & Combinatorial 72-Melakarta Engine.
 * Generates any Melakarta (1..72) using Katapayadi / Chakra pitch permutations
 * and builds continuous Varisai ladders plus single-swaram pitch loops.
 */

data class MelakartaScaleSpec(
    val number: Int,
    val name: String,
    val chakraIndex: Int,
    val semitones: List<Int>,
    val carnaticSwaramLabels: List<String>,
) {
    val summaryCode: String get() = "72M-M$number-${semitones.joinToString(",")}"
}

object CarnaticVarisaiMelakartaEngine {
    const val TOTAL_MELAKARTAS = 72

    private val rgPairs = listOf(
        1 to 2, // R1, G1
        1 to 3, // R1, G2
        1 to 4, // R1, G3
        2 to 3, // R2, G2
        2 to 4, // R2, G3
        3 to 4, // R3, G3
    )

    private val dnPairs = listOf(
        8 to 9,   // D1, N1
        8 to 10,  // D1, N2
        8 to 11,  // D1, N3
        9 to 10,  // D2, N2
        9 to 11,  // D2, N3
        10 to 11, // D3, N3
    )

    private val famousNames = mapOf(
        1 to "Kanakangi",
        8 to "Hanumatodi",
        15 to "Mayamalavagowla",
        20 to "Natabhairavi",
        22 to "Kharaharapriya",
        28 to "Harikambhoji",
        29 to "Dheerasankarabharanam",
        36 to "Chalanata",
        53 to "Gamanashrama",
        65 to "Mechakalyani",
        72 to "Rasikapriya",
    )

    val tempoLadderBpms = listOf(60, 84, 108, 132)

    fun melakartaByNumber(number: Int): MelakartaScaleSpec {
        val m = number.coerceIn(1, TOTAL_MELAKARTAS)
        val idx0 = m - 1
        val ma = if (idx0 < 36) 5 else 6
        val sub = idx0 % 36
        val chakra = sub / 6
        val dnIdx = sub % 6
        val (r, g) = rgPairs[chakra]
        val (d, n) = dnPairs[dnIdx]
        val semis = listOf(0, r, g, ma, 7, d, n)
        val rLab = when (r) { 1 -> "R1"; 2 -> "R2"; else -> "R3" }
        val gLab = when (g) { 2 -> "G1"; 3 -> "G2"; else -> "G3" }
        val mLab = if (ma == 5) "M1" else "M2"
        val dLab = when (d) { 8 -> "D1"; 9 -> "D2"; else -> "D3" }
        val nLab = when (n) { 9 -> "N1"; 10 -> "N2"; else -> "N3" }
        val labels = listOf("S", rLab, gLab, mLab, "P", dLab, nLab)
        return MelakartaScaleSpec(
            number = m,
            name = famousNames[m] ?: "Melakarta #$m",
            chakraIndex = (idx0 / 6) + 1,
            semitones = semis,
            carnaticSwaramLabels = labels,
        )
    }

    fun buildSaraliVarisaiMidi(spec: MelakartaScaleSpec, tonicMidi: Int = 60): List<Int> {
        val octUp = tonicMidi + 12
        val asc = spec.semitones.map { tonicMidi + it } + listOf(octUp)
        val desc = asc.reversed()
        return asc + desc
    }

    fun buildJanteVarisaiMidi(spec: MelakartaScaleSpec, tonicMidi: Int = 60): List<Int> {
        val scale = spec.semitones.map { tonicMidi + it } + listOf(tonicMidi + 12)
        return scale.flatMap { pitch -> listOf(pitch, pitch) }
    }

    fun buildSingleSwaramLoop(spec: MelakartaScaleSpec, degreeZeroBased: Int, tonicMidi: Int = 60): List<Int> {
        val idx = degreeZeroBased.coerceIn(0, spec.semitones.lastIndex)
        val target = tonicMidi + spec.semitones[idx]
        return listOf(tonicMidi, target, target, tonicMidi)
    }
}
