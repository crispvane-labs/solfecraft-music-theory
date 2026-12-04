package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Jianpu (简谱) & Indonesian Angka Native Numbered Notation Engine.
 * Supports movable-do 1-7 rendering, tonic sol-fa conversion, Chinese beams-below vs.
 * Indonesian Angka beams-above dialects, SA/TB four-part hymnal formatting, and watermark-free text export.
 */

enum class NumberedNotationDialect(val label: String, val beamCode: String, val beamDescription: String) {
    Jianpu("Jianpu (简谱)", "beams-below", "Underlined duration beams sit below 1–7 numbers"),
    Angka("Indonesian Angka", "beams-above", "Duration beams sit above 1–7 numbers with slash accidentals"),
    TonicSolfa("Tonic Sol-fa", "beams-below", "Movable-do syllables (d r m f s l t)"),
}

data class JianpuFourPartHymn(
    val title: String,
    val keyLabel: String,
    val keyRootPc: Int,
    val sopranoAltoPairs: List<Pair<Int, Int>>,
    val tenorBassPairs: List<Pair<Int, Int>>,
)

object JianpuAngkaNotationEngine {

    private val pcToJianpu = arrayOf("1", "#1", "2", "b3", "3", "4", "#4", "5", "#5", "6", "b7", "7")
    private val pcToSolfa = arrayOf("d", "di", "r", "ma", "m", "f", "fi", "s", "si", "l", "ta", "t")

    val sampleMelodyMidis = listOf(60, 62, 64, 65, 67, 72)

    val starterHymn = JianpuFourPartHymn(
        title = "Original Chorale in C",
        keyLabel = "1=C (4/4)",
        keyRootPc = 0,
        sopranoAltoPairs = listOf(72 to 64, 71 to 62, 72 to 64, 74 to 67),
        tenorBassPairs = listOf(60 to 48, 59 to 55, 60 to 48, 62 to 43),
    )

    fun midiToJianpu(midis: List<Int>, keyRootPc: Int = 0): String {
        val cleanRoot = ((keyRootPc % 12) + 12) % 12
        val baseMidi = 60 + cleanRoot
        return midis.take(32).joinToString(" ") { raw ->
            val m = raw.coerceIn(24, 108)
            val diff = m - baseMidi
            val pc = ((diff % 12) + 12) % 12
            val octShift = Math.floorDiv(diff, 12)
            val suffix = when {
                octShift > 0 -> "'".repeat(octShift.coerceAtMost(2))
                octShift < 0 -> ",".repeat((-octShift).coerceAtMost(2))
                else -> ""
            }
            "${pcToJianpu[pc]}$suffix"
        }
    }

    fun midiToTonicSolfa(midis: List<Int>, keyRootPc: Int = 0): String {
        val cleanRoot = ((keyRootPc % 12) + 12) % 12
        val baseMidi = 60 + cleanRoot
        return midis.take(32).joinToString(" ") { raw ->
            val m = raw.coerceIn(24, 108)
            val diff = m - baseMidi
            val pc = ((diff % 12) + 12) % 12
            val octShift = Math.floorDiv(diff, 12)
            val suffix = if (octShift > 0) "'" else if (octShift < 0) "," else ""
            "${pcToSolfa[pc]}$suffix"
        }
    }

    fun renderDialectLine(
        midis: List<Int>,
        dialect: NumberedNotationDialect,
        keyRootPc: Int = 0,
    ): String = when (dialect) {
        NumberedNotationDialect.Jianpu -> midiToJianpu(midis, keyRootPc)
        NumberedNotationDialect.Angka -> midiToJianpu(midis, keyRootPc)
        NumberedNotationDialect.TonicSolfa -> midiToTonicSolfa(midis, keyRootPc)
    }

    fun exportHymnalText(
        hymn: JianpuFourPartHymn = starterHymn,
        dialect: NumberedNotationDialect = NumberedNotationDialect.Jianpu,
    ): String {
        val saTop = renderDialectLine(hymn.sopranoAltoPairs.map { it.first }, dialect, hymn.keyRootPc)
        val saBot = renderDialectLine(hymn.sopranoAltoPairs.map { it.second }, dialect, hymn.keyRootPc)
        val tbTop = renderDialectLine(hymn.tenorBassPairs.map { it.first }, dialect, hymn.keyRootPc)
        val tbBot = renderDialectLine(hymn.tenorBassPairs.map { it.second }, dialect, hymn.keyRootPc)
        return buildString {
            appendLine("# ${hymn.title} [${hymn.keyLabel}] (${dialect.label} • ${dialect.beamCode})")
            appendLine("S: $saTop")
            appendLine("A: $saBot")
            appendLine("T: $tbTop")
            appendLine("B: $tbBot")
        }
    }
}
