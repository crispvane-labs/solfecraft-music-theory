package au.curatedtech.musictheorymaster.model

enum class FakebookCompingStyle(val label: String) {
    SwingJazz("Swing Jazz"),
    BossaPulse("Bossa Pulse"),
    PopBallad("Pop Ballad"),
}

data class FakebookBar(
    val barNumber: Int,
    val romanLabel: String,
    val rootOffsetSemitones: Int,
    val qualityCode: String,
)

data class TwoFiveBracket(
    val startBar: Int,
    val endBar: Int,
    val label: String,
)

data class FakebookChart(
    val id: String,
    val title: String,
    val defaultKeyPc: Int,
    val bpm: Int,
    val bars: List<FakebookBar>,
)

object FunctionFakebookEngine {

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    // Original / public-domain harmonic archetypes (zero copyrighted repertoire)
    val charts: List<FakebookChart> = listOf(
        FakebookChart(
            id = "fb_autumn_fifths",
            title = "Autumn Fifths Cycle Study",
            defaultKeyPc = 7, // G Major
            bpm = 124,
            bars = listOf(
                FakebookBar(1, "ii7", 2, "m7"),
                FakebookBar(2, "V7", 7, "7"),
                FakebookBar(3, "Imaj7", 0, "maj7"),
                FakebookBar(4, "IVmaj7", 5, "maj7"),
                FakebookBar(5, "viiø7", 11, "m7b5"),
                FakebookBar(6, "V7/vi", 4, "7"),
                FakebookBar(7, "vi7", 9, "m7"),
                FakebookBar(8, "V7", 7, "7"),
            ),
        ),
        FakebookChart(
            id = "fb_blues_turnaround",
            title = "12-Bar Turnaround Archetype",
            defaultKeyPc = 0, // C Major
            bpm = 112,
            bars = listOf(
                FakebookBar(1, "I7", 0, "7"),
                FakebookBar(2, "IV7", 5, "7"),
                FakebookBar(3, "I7", 0, "7"),
                FakebookBar(4, "V7/IV", 0, "7"),
                FakebookBar(5, "IV7", 5, "7"),
                FakebookBar(6, "vi7", 9, "m7"),
                FakebookBar(7, "ii7", 2, "m7"),
                FakebookBar(8, "V7", 7, "7"),
            ),
        ),
        FakebookChart(
            id = "fb_dorian_groove",
            title = "Dorian Comping Study",
            defaultKeyPc = 2, // D Dorian reference (mode on 2)
            bpm = 104,
            bars = listOf(
                FakebookBar(1, "i7", 0, "m7"),
                FakebookBar(2, "IV7", 5, "7"),
                FakebookBar(3, "i7", 0, "m7"),
                FakebookBar(4, "V7", 7, "7"),
            ),
        ),
        FakebookChart(
            id = "fb_rhythm_changes_a",
            title = "Six-Two-Five-One Rhythm Study",
            defaultKeyPc = 10, // Bb Major
            bpm = 148,
            bars = listOf(
                FakebookBar(1, "Imaj7", 0, "maj7"),
                FakebookBar(2, "vi7", 9, "m7"),
                FakebookBar(3, "ii7", 2, "m7"),
                FakebookBar(4, "V7", 7, "7"),
            ),
        ),
    )

    private fun noteName(pc: Int, preferFlats: Boolean): String {
        val clean = ((pc % 12) + 12) % 12
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun transposeBarSymbol(
        bar: FakebookBar,
        targetKeyPc: Int,
        preferFlats: Boolean = false,
    ): String {
        val cleanKey = ((targetKeyPc % 12) + 12) % 12
        val rootPc = (cleanKey + bar.rootOffsetSemitones) % 12
        val suffix = when (bar.qualityCode) {
            "m7b5" -> "m7♭5"
            else -> bar.qualityCode
        }
        return "${noteName(rootPc, preferFlats)}$suffix"
    }

    fun transposeSequenceLabel(
        romans: List<String>,
        targetKeyPc: Int,
        preferFlats: Boolean = false,
    ): String {
        val cleanKey = ((targetKeyPc % 12) + 12) % 12
        return romans.joinToString("-") { raw ->
            val r = raw.trim()
            val (off, suffix) = when (r) {
                "I" -> 0 to ""
                "Imaj7" -> 0 to "maj7"
                "ii7" -> 2 to "m7"
                "ii" -> 2 to "m"
                "iii7" -> 4 to "m7"
                "IV" -> 5 to ""
                "IVmaj7" -> 5 to "maj7"
                "V" -> 7 to ""
                "V7" -> 7 to "7"
                "vi" -> 9 to "m"
                "vi7" -> 9 to "m7"
                "viiø7" -> 11 to "m7♭5"
                else -> 0 to ""
            }
            "${noteName((cleanKey + off) % 12, preferFlats)}$suffix"
        }
    }

    fun detectTwoFiveBrackets(bars: List<FakebookBar>): List<TwoFiveBracket> {
        val out = mutableListOf<TwoFiveBracket>()
        var i = 0
        while (i < bars.lastIndex) {
            val cur = bars[i].romanLabel
            val next = bars[i + 1].romanLabel
            val isStandardTwoFive = (cur == "ii7" || cur == "ii") && (next == "V7" || next == "V")
            val isMinorTwoFive = cur == "viiø7" && next.startsWith("V7")
            if (isStandardTwoFive || isMinorTwoFive) {
                val endBar = if (i + 2 < bars.size && (bars[i + 2].romanLabel.startsWith("I") || bars[i + 2].romanLabel.startsWith("vi"))) {
                    bars[i + 2].barNumber
                } else {
                    bars[i + 1].barNumber
                }
                val label = if (isMinorTwoFive) "minor iiø7 → V7 bracket" else "ii–V → I bracket"
                out.add(TwoFiveBracket(bars[i].barNumber, endBar, label))
                i += 2
            } else {
                i += 1
            }
        }
        return out
    }

    fun buildCompingMidiSequence(
        chart: FakebookChart,
        targetKeyPc: Int,
        style: FakebookCompingStyle,
        loopStartBar: Int = 1,
        loopEndBar: Int = chart.bars.size,
    ): List<List<Int>> {
        val cleanKey = ((targetKeyPc % 12) + 12) % 12
        val lo = loopStartBar.coerceIn(1, chart.bars.size)
        val hi = loopEndBar.coerceIn(lo, chart.bars.size)
        val seq = mutableListOf<List<Int>>()
        chart.bars.filter { it.barNumber in lo..hi }.forEach { bar ->
            val root = 48 + ((cleanKey + bar.rootOffsetSemitones) % 12)
            val intervals = when (bar.qualityCode) {
                "maj7" -> listOf(0, 4, 7, 11)
                "m7" -> listOf(0, 3, 7, 10)
                "m7b5" -> listOf(0, 3, 6, 10)
                "7" -> listOf(0, 4, 7, 10)
                else -> listOf(0, 4, 7)
            }
            val full = intervals.map { root + it }
            when (style) {
                FakebookCompingStyle.SwingJazz -> {
                    seq.add(listOf(root))
                    seq.add(full.map { it + 12 })
                }
                FakebookCompingStyle.BossaPulse -> {
                    seq.add(full)
                    seq.add(listOf(root + 7))
                }
                FakebookCompingStyle.PopBallad -> seq.add(full)
            }
        }
        return seq
    }
}
