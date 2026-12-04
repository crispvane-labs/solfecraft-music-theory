package au.curatedtech.musictheorymaster.model

data class NnsBarToken(
    val primaryToken: String,
    val splitToken: String? = null,
    val isPush: Boolean = false,
    val isDiamond: Boolean = false,
    val barIndex: Int = 1,
)

data class NnsChart(
    val id: String,
    val title: String,
    val keyPitchClass: Int,
    val isRelativeMinorChart: Boolean,
    val meterLabel: String,
    val bpm: Int,
    val bars: List<NnsBarToken>,
)

object NashvilleNumberEngine {

    val keyNames: List<String> = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private val majorOffsets = listOf(0, 2, 4, 5, 7, 9, 11)

    val presets: List<NnsChart> = listOf(
        NnsChart(
            id = "nns_gospel_split",
            title = "Studio Acoustic Ballad (Relative 6-)",
            keyPitchClass = 7, // G Major (6- = Em)
            isRelativeMinorChart = true,
            meterLabel = "4/4",
            bpm = 84,
            bars = listOf(
                NnsBarToken("6-", isDiamond = true, barIndex = 1),
                NnsBarToken("4", splitToken = "1/3", barIndex = 2),
                NnsBarToken("2-", isPush = true, barIndex = 3),
                NnsBarToken("5sus", splitToken = "5", barIndex = 4),
            ),
        ),
        NnsChart(
            id = "nns_country_shuffle",
            title = "Split-Bar Honky-Tonk Turnaround",
            keyPitchClass = 2, // D Major
            isRelativeMinorChart = false,
            meterLabel = "4/4",
            bpm = 118,
            bars = listOf(
                NnsBarToken("1", barIndex = 1),
                NnsBarToken("4", splitToken = "5/7", barIndex = 2),
                NnsBarToken("1/3", splitToken = "4", isPush = true, barIndex = 3),
                NnsBarToken("5", splitToken = "1", isDiamond = true, barIndex = 4),
            ),
        ),
        NnsChart(
            id = "nns_anthem_lift",
            title = "Modern Arena Chorus Lift",
            keyPitchClass = 0, // C Major
            isRelativeMinorChart = false,
            meterLabel = "4/4",
            bpm = 96,
            bars = listOf(
                NnsBarToken("1maj7", barIndex = 1),
                NnsBarToken("5/7", barIndex = 2),
                NnsBarToken("6-7", splitToken = "4maj7", barIndex = 3),
                NnsBarToken("5", barIndex = 4),
            ),
        ),
    )

    val quickTokenPalette: List<String> = listOf(
        "1", "2-", "3-", "4", "5", "6-", "7°", "1/3", "5/7", "4/6", "1maj7", "4maj7", "5sus", "6-7", "2-7",
    )

    private fun noteName(pc: Int, preferFlats: Boolean): String {
        val clean = ((pc % 12) + 12) % 12
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    private fun parseDegreeSemitone(digitStr: String, accidentalShift: Int): Int {
        val degIdx = (digitStr.toIntOrNull()?.coerceIn(1, 7) ?: 1) - 1
        return ((majorOffsets[degIdx] + accidentalShift) % 12 + 12) % 12
    }

    fun resolveSinglePart(
        tokenPart: String,
        keyPitchClass: Int,
        preferFlats: Boolean = false,
    ): String {
        val cleanKey = ((keyPitchClass % 12) + 12) % 12
        var raw = tokenPart.trim()
        if (raw.isEmpty()) return noteName(cleanKey, preferFlats)
        var acc = 0
        while (raw.startsWith("b") || raw.startsWith("♭") || raw.startsWith("#") || raw.startsWith("♯")) {
            when {
                raw.startsWith("b") || raw.startsWith("♭") -> {
                    acc -= 1
                    raw = raw.drop(1)
                }
                else -> {
                    acc += 1
                    raw = raw.drop(1)
                }
            }
        }
        val degDigit = raw.firstOrNull { it in '1'..'7' }?.toString() ?: "1"
        val rest = raw.substringAfter(degDigit, "")
        val chordRootPc = (cleanKey + parseDegreeSemitone(degDigit, acc)) % 12
        val suffix = when {
            rest.startsWith("-7") -> "m7"
            rest.startsWith("-") -> "m"
            rest.startsWith("°7") || rest.startsWith("o7") -> "dim7"
            rest.startsWith("°") || rest.startsWith("o") -> "dim"
            rest.startsWith("maj7") -> "maj7"
            rest.startsWith("sus4") -> "sus4"
            rest.startsWith("sus") -> "sus4"
            else -> rest
        }
        return "${noteName(chordRootPc, preferFlats)}$suffix"
    }

    fun resolveTokenToChordSymbol(
        token: String,
        keyPitchClass: Int,
        preferFlats: Boolean = false,
    ): String {
        val clean = token.trim()
        if (!clean.contains('/')) {
            return resolveSinglePart(clean, keyPitchClass, preferFlats)
        }
        val parts = clean.split('/', limit = 2)
        val mainChord = resolveSinglePart(parts[0], keyPitchClass, preferFlats)
        val cleanKey = ((keyPitchClass % 12) + 12) % 12
        var bassRaw = parts[1].trim()
        var bassAcc = 0
        while (bassRaw.startsWith("b") || bassRaw.startsWith("♭") || bassRaw.startsWith("#") || bassRaw.startsWith("♯")) {
            if (bassRaw.startsWith("b") || bassRaw.startsWith("♭")) bassAcc -= 1 else bassAcc += 1
            bassRaw = bassRaw.drop(1)
        }
        val bassDeg = bassRaw.firstOrNull { it in '1'..'7' }?.toString() ?: "1"
        val bassPc = (cleanKey + parseDegreeSemitone(bassDeg, bassAcc)) % 12
        return "$mainChord/${noteName(bassPc, preferFlats)}"
    }

    fun resolveTokenToMidi(
        token: String,
        keyPitchClass: Int,
    ): List<Int> {
        val cleanKey = ((keyPitchClass % 12) + 12) % 12
        val parts = token.trim().split('/', limit = 2)
        var raw = parts[0].trim()
        var acc = 0
        while (raw.startsWith("b") || raw.startsWith("♭") || raw.startsWith("#") || raw.startsWith("♯")) {
            if (raw.startsWith("b") || raw.startsWith("♭")) acc -= 1 else acc += 1
            raw = raw.drop(1)
        }
        val degDigit = raw.firstOrNull { it in '1'..'7' }?.toString() ?: "1"
        val rest = raw.substringAfter(degDigit, "")
        val rootMidi = 60 + ((cleanKey + parseDegreeSemitone(degDigit, acc)) % 12)
        val intervals = when {
            rest.startsWith("-7") -> listOf(0, 3, 7, 10)
            rest.startsWith("-") -> listOf(0, 3, 7)
            rest.startsWith("°7") || rest.startsWith("o7") -> listOf(0, 3, 6, 9)
            rest.startsWith("°") || rest.startsWith("o") -> listOf(0, 3, 6)
            rest.startsWith("maj7") -> listOf(0, 4, 7, 11)
            rest.startsWith("sus") -> listOf(0, 5, 7)
            rest.startsWith("7") -> listOf(0, 4, 7, 10)
            else -> listOf(0, 4, 7)
        }
        val voicing = intervals.map { rootMidi + it }.toMutableList()
        if (parts.size == 2) {
            var bassRaw = parts[1].trim()
            var bassAcc = 0
            while (bassRaw.startsWith("b") || bassRaw.startsWith("♭") || bassRaw.startsWith("#") || bassRaw.startsWith("♯")) {
                if (bassRaw.startsWith("b") || bassRaw.startsWith("♭")) bassAcc -= 1 else bassAcc += 1
                bassRaw = bassRaw.drop(1)
            }
            val bassDeg = bassRaw.firstOrNull { it in '1'..'7' }?.toString() ?: "1"
            val bassMidi = 48 + ((cleanKey + parseDegreeSemitone(bassDeg, bassAcc)) % 12)
            voicing.add(0, bassMidi)
        }
        return voicing.distinct().sorted()
    }

    fun formatBarNotation(bar: NnsBarToken): String {
        val core = if (bar.splitToken != null) "[${bar.primaryToken}  ${bar.splitToken}]" else bar.primaryToken
        val pushed = if (bar.isPush) "^$core" else core
        return if (bar.isDiamond) "<$pushed>" else pushed
    }

    fun chartToMidiSequence(
        chart: NnsChart,
        targetKeyPc: Int,
    ): List<List<Int>> {
        val out = mutableListOf<List<Int>>()
        chart.bars.forEach { bar ->
            out.add(resolveTokenToMidi(bar.primaryToken, targetKeyPc))
            if (bar.splitToken != null) {
                out.add(resolveTokenToMidi(bar.splitToken, targetKeyPc))
            }
        }
        return out
    }

    fun exportChartText(
        chart: NnsChart,
        targetKeyPc: Int,
        preferFlats: Boolean = false,
    ): String {
        val cleanKey = ((targetKeyPc % 12) + 12) % 12
        val keyLabel = "${noteName(cleanKey, preferFlats)} Major"
        val minorNote = if (chart.isRelativeMinorChart) " (Relative 6- chart)" else ""
        val nnsLine = chart.bars.joinToString("   ") { formatBarNotation(it) }
        val chordLine = chart.bars.joinToString(" | ") { bar ->
            val p = resolveTokenToChordSymbol(bar.primaryToken, cleanKey, preferFlats)
            if (bar.splitToken != null) {
                val s = resolveTokenToChordSymbol(bar.splitToken, cleanKey, preferFlats)
                "[$p $s]"
            } else {
                p
            }
        }
        return buildString {
            appendLine("${chart.title} — Key of $keyLabel$minorNote")
            appendLine("${chart.meterLabel} @ ${chart.bpm} BPM")
            appendLine("NNS: $nnsLine")
            appendLine("Chords: $chordLine")
        }.trim()
    }
}
