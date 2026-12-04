package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class SolfegePhraseMode(
    val label: String,
    val shortLabel: String,
    val scaleSemitones: List<Int>,
    val syllables: List<String>,
    val summary: String,
) {
    Major(
        label = "Major (Ionian)",
        shortLabel = "Major",
        scaleSemitones = listOf(0, 2, 4, 5, 7, 9, 11, 12),
        syllables = listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Ti", "Do'"),
        summary = "Bright movable-Do major mode with half-step pulls at Mi–Fa (3–4) and Ti–Do' (7–8).",
    ),
    NaturalMinor(
        label = "Natural Minor",
        shortLabel = "Minor",
        scaleSemitones = listOf(0, 2, 3, 5, 7, 8, 10, 12),
        syllables = listOf("Do", "Re", "Me", "Fa", "Sol", "Le", "Te", "Do'"),
        summary = "Do-based natural minor using inflected syllables Me (b3), Le (b6), and Te (b7).",
    ),
    HarmonicMinor(
        label = "Harmonic Minor",
        shortLabel = "Harm Min",
        scaleSemitones = listOf(0, 2, 3, 5, 7, 8, 11, 12),
        syllables = listOf("Do", "Re", "Me", "Fa", "Sol", "Le", "Ti", "Do'"),
        summary = "Combines dark Le (b6) with raised leading-tone Ti (7) for crisp minor cadences.",
    ),
    Dorian(
        label = "Dorian",
        shortLabel = "Dorian",
        scaleSemitones = listOf(0, 2, 3, 5, 7, 9, 10, 12),
        syllables = listOf("Do", "Re", "Me", "Fa", "Sol", "La", "Te", "Do'"),
        summary = "Minor mediant Me (b3) paired with bright natural La (6) and subtonic Te (b7).",
    ),
    Mixolydian(
        label = "Mixolydian",
        shortLabel = "Mixo",
        scaleSemitones = listOf(0, 2, 4, 5, 7, 9, 10, 12),
        syllables = listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Te", "Do'"),
        summary = "Major third Mi (3) paired with bluesy lowered Te (b7).",
    ),
}

enum class PhraseDifficulty(
    val label: String,
    val noteCount: Int,
    val maxLeapDegrees: Int,
) {
    Stepwise("Stepwise", 6, 1),
    Triadic("Triadic Leaps", 6, 3),
    Chromatic("Wide & Leading", 8, 5),
}

data class PhraseKeySpec(
    val label: String,
    val rootMidi: Int,
    val preferFlats: Boolean,
    val keyFifths: Int,
    val signatureText: String,
)

data class SolfegeNoteStep(
    val index: Int,
    val degreeIndex: Int,
    val syllable: String,
    val handSignCue: String,
    val midiNote: Int,
    val noteName: String,
    val scaleDegreeNumber: String,
    val beatDuration: Int = 1,
)

data class SightSingingPhrase(
    val id: String,
    val title: String,
    val keyLabel: String,
    val rootMidi: Int,
    val preferFlats: Boolean,
    val keyFifths: Int,
    val mode: SolfegePhraseMode,
    val difficulty: PhraseDifficulty,
    val tonicTriadCadence: List<List<Int>>,
    val steps: List<SolfegeNoteStep>,
    val pedagogicalTip: String,
)

data class SightSingingEvalResult(
    val exactMatches: Int,
    val totalSteps: Int,
    val accuracyPct: Int,
    val stepCorrectFlags: List<Boolean>,
    val feedback: String,
)

object SightSingingEngine {

    private val sharpNames = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val flatNames = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private val degreeNumbers = listOf("1", "2", "3", "4", "5", "6", "7", "8")

    private val curwenHandCues = mapOf(
        "Do" to "Closed fist at waist level (stable home base)",
        "Re" to "Flat palm angled 45° upward (rising energy)",
        "Mi" to "Horizontal flat palm (calm mediant rest)",
        "Me" to "Softly drooping flat palm (minor b3 warmth)",
        "Fa" to "Closed fist with thumb pointing down (pulls toward 3)",
        "Sol" to "Open vertical palm facing inward (bright dominant)",
        "Le" to "Drooping wrist downward (b6 tension toward 5)",
        "La" to "Relaxed cupped hand descending (gentle 6th)",
        "Te" to "Sloped open palm downward (subtonic b7 color)",
        "Ti" to "Index finger pointing upward (leading-tone pull to Do')",
        "Do'" to "Closed fist raised near forehead (upper tonic octave)",
    )

    val keyOptions: List<PhraseKeySpec> = listOf(
        PhraseKeySpec("C", 60, preferFlats = false, keyFifths = 0, signatureText = "0 sharps/flats"),
        PhraseKeySpec("G", 55, preferFlats = false, keyFifths = 1, signatureText = "1 sharp (F#)"),
        PhraseKeySpec("F", 65, preferFlats = true, keyFifths = -1, signatureText = "1 flat (Bb)"),
        PhraseKeySpec("D", 62, preferFlats = false, keyFifths = 2, signatureText = "2 sharps (F#, C#)"),
        PhraseKeySpec("Bb", 58, preferFlats = true, keyFifths = -2, signatureText = "2 flats (Bb, Eb)"),
        PhraseKeySpec("Eb", 63, preferFlats = true, keyFifths = -3, signatureText = "3 flats (Bb, Eb, Ab)"),
        PhraseKeySpec("A", 57, preferFlats = false, keyFifths = 3, signatureText = "3 sharps (F#, C#, G#)"),
    )

    private val stepwiseMotifs: List<Pair<String, List<Int>>> = listOf(
        "Arch Stepwise Cadence" to listOf(0, 1, 2, 2, 1, 0),
        "Tetrachord Ascent" to listOf(4, 5, 6, 7, 6, 7),
        "Upper Scalar Rise" to listOf(2, 3, 4, 5, 6, 7),
        "Dominant Descent" to listOf(4, 3, 2, 1, 0, 0),
    )

    private val triadicMotifs: List<Pair<String, List<Int>>> = listOf(
        "Tonic Triad Outline" to listOf(0, 2, 4, 5, 3, 0),
        "Upper Arpeggio Return" to listOf(0, 3, 2, 4, 2, 0),
        "Dominant-to-Octave Surge" to listOf(4, 2, 0, 2, 4, 7),
        "Descending Sixth Frame" to listOf(7, 4, 5, 3, 2, 0),
    )

    private val wideMotifs: List<Pair<String, List<Int>>> = listOf(
        "Fifth Leap & Leading Pull" to listOf(0, 4, 5, 6, 7, 2, 1, 0),
        "Expressive Sixth Arch" to listOf(0, 5, 4, 2, 6, 7, 5, 7),
        "Drop-Fifth Cadential Line" to listOf(4, 0, 3, 5, 4, 6, 7, 7),
        "Octave-Drop Suspension" to listOf(7, 2, 3, 6, 7, 5, 4, 0),
    )

    fun syllableForDegree(mode: SolfegePhraseMode, degreeIndex: Int): String {
        val safeIdx = degreeIndex.coerceIn(0, mode.syllables.lastIndex)
        return mode.syllables[safeIdx]
    }

    fun handSignForSyllable(syllable: String): String {
        return curwenHandCues[syllable] ?: "Hold tonal center steadily with breathing support."
    }

    fun formatMidiPitch(midi: Int, preferFlats: Boolean): String {
        val clamped = midi.coerceIn(21, 108)
        val pc = ((clamped % 12) + 12) % 12
        val octave = (clamped / 12) - 1
        val names = if (preferFlats) flatNames else sharpNames
        return "${names[pc]}$octave"
    }

    fun generatePhrase(
        keyIndex: Int,
        mode: SolfegePhraseMode,
        difficulty: PhraseDifficulty,
        phraseSeed: Int,
    ): SightSingingPhrase {
        val safeKey = keyOptions[keyIndex.coerceIn(0, keyOptions.lastIndex)]
        val pool = when (difficulty) {
            PhraseDifficulty.Stepwise -> stepwiseMotifs
            PhraseDifficulty.Triadic -> triadicMotifs
            PhraseDifficulty.Chromatic -> wideMotifs
        }
        val safeSeed = abs(phraseSeed) % pool.size
        val (motifTitle, degreeIndices) = pool[safeSeed]

        val steps = degreeIndices.mapIndexed { idx, deg ->
            val safeDeg = deg.coerceIn(0, 7)
            val semitone = mode.scaleSemitones[safeDeg]
            val midi = (safeKey.rootMidi + semitone).coerceIn(48, 84)
            val syllable = mode.syllables[safeDeg]
            SolfegeNoteStep(
                index = idx,
                degreeIndex = safeDeg,
                syllable = syllable,
                handSignCue = handSignForSyllable(syllable),
                midiNote = midi,
                noteName = formatMidiPitch(midi, safeKey.preferFlats),
                scaleDegreeNumber = degreeNumbers[safeDeg],
                beatDuration = if (idx == degreeIndices.lastIndex) 2 else 1,
            )
        }

        // Build a mode-faithful 4-chord reference cadence: I - IV - V - I
        val s0 = safeKey.rootMidi
        val triadI = listOf(s0, s0 + mode.scaleSemitones[2], s0 + mode.scaleSemitones[4])
        val triadIV = listOf(s0 + mode.scaleSemitones[3], s0 + mode.scaleSemitones[5], s0 + 12)
        val triadV = listOf(s0 + mode.scaleSemitones[4], s0 + mode.scaleSemitones[6], s0 + 12 + mode.scaleSemitones[1])
        val cadence = listOf(triadI, triadIV, triadV, triadI)

        val firstNote = steps.firstOrNull()?.syllable ?: "Do"
        val lastNote = steps.lastOrNull()?.syllable ?: "Do"
        val tip = "Anchor Do on ${safeKey.label} (${formatMidiPitch(safeKey.rootMidi, safeKey.preferFlats)}). " +
            "Phrase opens on $firstNote and resolves cleanly to $lastNote."

        return SightSingingPhrase(
            id = "${mode.name.lowercase()}_${difficulty.name.lowercase()}_${safeKey.label.lowercase()}_$safeSeed",
            title = motifTitle,
            keyLabel = safeKey.label,
            rootMidi = safeKey.rootMidi,
            preferFlats = safeKey.preferFlats,
            keyFifths = safeKey.keyFifths,
            mode = mode,
            difficulty = difficulty,
            tonicTriadCadence = cadence,
            steps = steps,
            pedagogicalTip = tip,
        )
    }

    fun evaluateSyllableGuess(
        phrase: SightSingingPhrase,
        guessedDegrees: List<Int?>,
    ): SightSingingEvalResult {
        val total = phrase.steps.size
        if (total == 0) {
            return SightSingingEvalResult(0, 0, 0, emptyList(), "No phrase steps available.")
        }
        val flags = phrase.steps.mapIndexed { idx, step ->
            guessedDegrees.getOrNull(idx) == step.degreeIndex
        }
        val matches = flags.count { it }
        val pct = (matches * 100) / total
        val feedback = when {
            matches == total -> "Spotless movable-Do sight-singing! All $total syllables match ${phrase.keyLabel} ${phrase.mode.shortLabel}."
            matches >= total - 1 -> "Almost there ($matches/$total exact) — check the highlighted note against the key cadence."
            else -> "$matches/$total syllables matched — replay the tonic cadence and listen for Do–Mi–Sol landmarks."
        }
        return SightSingingEvalResult(
            exactMatches = matches,
            totalSteps = total,
            accuracyPct = pct,
            stepCorrectFlags = flags,
            feedback = feedback,
        )
    }

    fun phraseMidiSequence(phrase: SightSingingPhrase): List<List<Int>> {
        return phrase.steps.map { listOf(it.midiNote) }
    }

    fun cadencePlusPhraseMidi(phrase: SightSingingPhrase): List<List<Int>> {
        return phrase.tonicTriadCadence + phraseMidiSequence(phrase)
    }

    fun exportMidi(phrase: SightSingingPhrase): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = phraseMidiSequence(phrase),
            bpm = 84,
            beatsPerChord = 1,
            velocity = 90,
            trackName = "Solfege ${phrase.keyLabel} ${phrase.mode.shortLabel}",
        )
    }

    fun exportMusicXml(phrase: SightSingingPhrase): String {
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = phraseMidiSequence(phrase),
            title = "Solfege ${phrase.keyLabel} ${phrase.mode.shortLabel} - ${phrase.title}",
            bpm = 84,
            keyFifths = phrase.keyFifths,
            preferFlats = phrase.preferFlats,
        )
    }
}
