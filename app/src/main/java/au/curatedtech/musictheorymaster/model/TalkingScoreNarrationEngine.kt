package au.curatedtech.musictheorymaster.model

data class TalkingBarCue(
    val measureNumber: Int,
    val beat: Int,
    val rootPc: Int,
    val qualityCode: String,
    val preferFlats: Boolean = false,
    val midiNotes: List<Int> = emptyList(),
)

object TalkingScoreNarrationEngine {

    private val sharpNames = listOf(
        "C", "C-sharp", "D", "D-sharp", "E", "F",
        "F-sharp", "G", "G-sharp", "A", "A-sharp", "B",
    )

    private val flatNames = listOf(
        "C", "D-flat", "D", "E-flat", "E", "F",
        "G-flat", "G", "A-flat", "A", "B-flat", "B",
    )

    private val octaveWords = listOf(
        "sub-contra zero", "one", "two", "three", "four", "five", "six", "seven", "eight",
    )

    fun narratePitch(midi: Int, preferFlats: Boolean = false): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val octave = (clean / 12) - 1
        val noteName = if (preferFlats) flatNames[pc] else sharpNames[pc]
        val octWord = octaveWords.getOrElse(octave) { octave.toString() }
        return "$noteName $octWord"
    }

    fun narrateChordSymbol(rootPc: Int, qualityCode: String, preferFlats: Boolean = false): String {
        val pc = ((rootPc % 12) + 12) % 12
        val rootWord = if (preferFlats) flatNames[pc] else sharpNames[pc]
        val qualityWord = when (qualityCode.trim().lowercase()) {
            "maj", "major" -> "major triad"
            "min", "minor", "m" -> "minor triad"
            "dim", "o" -> "diminished triad"
            "aug", "+" -> "augmented triad"
            "maj7" -> "major seventh"
            "min7", "m7" -> "minor seventh"
            "dom7", "7" -> "dominant seventh"
            "m7b5", "halfdim7", "ø7" -> "half-diminished seventh"
            "dim7", "o7" -> "fully diminished seventh"
            else -> qualityCode.trim()
        }
        return "$rootWord $qualityWord"
    }

    fun sampleAccessibleChords(): List<TalkingBarCue> = listOf(
        TalkingBarCue(1, 1, 1, "m7b5", preferFlats = false, midiNotes = listOf(61, 64, 67, 71)),
        TalkingBarCue(2, 1, 7, "dom7", preferFlats = false, midiNotes = listOf(55, 59, 62, 65)),
        TalkingBarCue(3, 1, 0, "maj7", preferFlats = false, midiNotes = listOf(60, 64, 67, 71)),
        TalkingBarCue(4, 1, 10, "maj", preferFlats = true, midiNotes = listOf(58, 62, 65)),
    )

    fun buildTalkingScoreCues(title: String, bars: List<TalkingBarCue>): List<String> =
        bars.map { cue ->
            val chordSpoken = narrateChordSymbol(cue.rootPc, cue.qualityCode, cue.preferFlats)
            val notesSpoken = cue.midiNotes.joinToString(", ") { narratePitch(it, cue.preferFlats) }
            if (notesSpoken.isEmpty()) {
                "$title — Measure ${cue.measureNumber}, Beat ${cue.beat}: $chordSpoken."
            } else {
                "$title — Measure ${cue.measureNumber}, Beat ${cue.beat}: $chordSpoken. Voiced tones: $notesSpoken."
            }
        }
}
