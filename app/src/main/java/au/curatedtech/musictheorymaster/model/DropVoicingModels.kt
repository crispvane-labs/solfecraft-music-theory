package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class DropChordQuality(
    val id: String,
    val label: String,
    val symbolSuffix: String,
    val intervals: List<Int>,
) {
    Maj7("maj7", "Major 7th", "maj7", listOf(0, 4, 7, 11)),
    Min7("min7", "Minor 7th", "m7", listOf(0, 3, 7, 10)),
    Dom7("dom7", "Dominant 7th", "7", listOf(0, 4, 7, 10)),
    HalfDim7("m7b5", "Half-Dim 7th", "m7♭5", listOf(0, 3, 6, 10)),
    Dim7("dim7", "Dim 7th", "°7", listOf(0, 3, 6, 9)),
    Maj6("maj6", "Major 6th", "6", listOf(0, 4, 7, 9)),
    Min6("min6", "Minor 6th", "m6", listOf(0, 3, 7, 9)),
}

enum class DropInversion(
    val index: Int,
    val label: String,
    val shortLabel: String,
) {
    Root(0, "Root (7th top)", "Root"),
    First(1, "1st Inv (Root top)", "1st Inv"),
    Second(2, "2nd Inv (3rd top)", "2nd Inv"),
    Third(3, "3rd Inv (5th top)", "3rd Inv"),
}

enum class DropVoicingLayout(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    Close("close", "Close Position", "Close", "4-way tight block spanning <= 1 octave."),
    Drop2("drop2", "Drop-2", "Drop-2", "2nd voice from top drops down 1 octave for open guitar/horn spread."),
    Drop3("drop3", "Drop-3", "Drop-3", "3rd voice from top drops down 1 octave for resonant baritone foundation."),
    Drop2And4("drop24", "Drop-2 + 4", "Drop-2+4", "2nd & 4th voices from top drop 1 octave for wide pianistic/section spread."),
    LockedHands("locked", "Locked-Hands", "Locked-Hands", "Shearing 5-note block: melody doubled 1 octave below around interior 4-way chord."),
}

data class DropVoicingResult(
    val rootPc: Int,
    val rootLabel: String,
    val chordSymbol: String,
    val quality: DropChordQuality,
    val inversion: DropInversion,
    val layout: DropVoicingLayout,
    val closeMidis: List<Int>,
    val voicedMidis: List<Int>,
    val noteNames: List<String>,
    val adjacentIntervalsSt: List<Int>,
    val spanSemitones: Int,
    val hasLowIntervalWarning: Boolean,
    val lilNote: String,
) {
    val pitchClassHighlights: Set<String>
        get() = voicedMidis.map { noteNameForPc(((it % 12) + 12) % 12, preferFlatsForPc(rootPc)) }.toSet()

    val melodyKeyId: String?
        get() = voicedMidis.lastOrNull()?.let { noteNameForPc(((it % 12) + 12) % 12, preferFlatsForPc(rootPc)) }
}

data class BlockChordStep(
    val scaleDegreeLabel: String,
    val melodyNoteName: String,
    val harmonyTag: String,
    val isPassingDim7: Boolean,
    val voicedMidis: List<Int>,
)

data class DropArrangingQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

private fun preferFlatsForPc(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

private fun noteNameForPc(pc: Int, preferFlats: Boolean): String {
    val norm = ((pc % 12) + 12) % 12
    return if (preferFlats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
}

object DropVoicingEngine {

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 1 to "D♭", 2 to "D", 3 to "E♭",
        4 to "E", 5 to "F", 6 to "G♭", 7 to "G",
        8 to "A♭", 9 to "A", 10 to "B♭", 11 to "B",
    )

    fun buildClosePosition(
        rootPc: Int,
        quality: DropChordQuality,
        inversion: DropInversion,
    ): List<Int> {
        val normPc = ((rootPc % 12) + 12) % 12
        val base = 60 + normPc
        val rotated = quality.intervals.indices.map { i ->
            val interval = quality.intervals[(i + inversion.index) % quality.intervals.size]
            base + interval
        }
        val ascending = mutableListOf<Int>()
        for (raw in rotated) {
            var pitch = raw
            if (ascending.isNotEmpty()) {
                while (pitch <= ascending.last()) pitch += 12
            }
            ascending.add(pitch)
        }
        // Keep close-position voicing comfortably centered before drops
        while (ascending.last() > 86) {
            for (idx in ascending.indices) ascending[idx] -= 12
        }
        while (ascending.first() < 55) {
            for (idx in ascending.indices) ascending[idx] += 12
        }
        return ascending.map { it.coerceIn(21, 108) }
    }

    fun buildVoicing(
        rootPc: Int,
        quality: DropChordQuality,
        inversion: DropInversion,
        layout: DropVoicingLayout,
        octaveShiftSt: Int = 0,
    ): DropVoicingResult {
        val normPc = ((rootPc % 12) + 12) % 12
        val preferFlats = preferFlatsForPc(normPc)
        val rootLbl = noteNameForPc(normPc, preferFlats)
        val close = buildClosePosition(normPc, quality, inversion)
        val (v0, v1, v2, v3) = close
        val safeShift = octaveShiftSt.coerceIn(-12, 12)

        val rawTransformed = when (layout) {
            DropVoicingLayout.Close -> listOf(v0, v1, v2, v3)
            DropVoicingLayout.Drop2 -> listOf(v2 - 12, v0, v1, v3)
            DropVoicingLayout.Drop3 -> listOf(v1 - 12, v0, v2, v3)
            DropVoicingLayout.Drop2And4 -> listOf(v0 - 12, v2 - 12, v1, v3)
            DropVoicingLayout.LockedHands -> listOf(v3 - 12, v0, v1, v2, v3)
        }
        val voiced = rawTransformed
            .map { (it + safeShift).coerceIn(21, 108) }
            .sorted()

        val noteLabels = voiced.map { m ->
            val name = noteNameForPc(((m % 12) + 12) % 12, preferFlats)
            val oct = (m / 12) - 1
            "$name$oct"
        }
        val gaps = voiced.zipWithNext { a, b -> b - a }
        val span = if (voiced.size >= 2) voiced.last() - voiced.first() else 0

        // Low-Interval-Limit check on lowest pair
        val lowestPairInterval = if (voiced.size >= 2) abs(voiced[1] - voiced[0]) else 12
        val lowBass = voiced.firstOrNull() ?: 60
        val lilWarning = (lowestPairInterval <= 2 && lowBass < 60) ||
            (lowestPairInterval in 3..4 && lowBass < 52)
        val lilNote = if (lilWarning) {
            "Low-Interval Warning: lowest interval (${lowestPairInterval}st at ${noteLabels.first()}) sits below LIL clarity limit; raise voicing +12st."
        } else {
            "LIL Clean: bass pair (${noteLabels.take(2).joinToString("–")}) clears muddy lower register."
        }

        return DropVoicingResult(
            rootPc = normPc,
            rootLabel = rootLbl,
            chordSymbol = "$rootLbl${quality.symbolSuffix}",
            quality = quality,
            inversion = inversion,
            layout = layout,
            closeMidis = close,
            voicedMidis = voiced,
            noteNames = noteLabels,
            adjacentIntervalsSt = gaps,
            spanSemitones = span,
            hasLowIntervalWarning = lilWarning,
            lilNote = lilNote,
        )
    }

    /**
     * Barry Harris 6th-Diminished scale harmonized in George Shearing Locked-Hands (5-note block chords):
     * Chord tones (1, 3, 5, 6) get root6/m6 block chords; passing tones (2, 4, #5/b6, 7) get dim7 passing blocks.
     */
    fun buildLockedHandsScale(
        rootPc: Int,
        isMinor: Boolean = false,
    ): List<BlockChordStep> {
        val normPc = ((rootPc % 12) + 12) % 12
        val preferFlats = preferFlatsForPc(normPc)
        val thirdSt = if (isMinor) 3 else 4
        val major6Pcs = setOf(0, thirdSt, 7, 9).map { (normPc + it) % 12 }.toSet()
        val dim7Offsets = listOf(2, 5, 8, 11)
        val baseScaleOffsets = listOf(0, 2, thirdSt, 5, 7, 8, 9, 11)
        val degreeLabels = if (isMinor) {
            listOf("1", "2", "♭3", "4", "5", "♭6", "♮6", "7")
        } else {
            listOf("1", "2", "3", "4", "5", "♯5", "6", "7")
        }
        val mainQuality = if (isMinor) DropChordQuality.Min6 else DropChordQuality.Maj6
        val baseMelodyRoot = 72 + normPc

        return baseScaleOffsets.mapIndexed { idx, offset ->
            val melodyMidi = (baseMelodyRoot + offset).coerceIn(60, 96)
            val melPc = ((melodyMidi % 12) + 12) % 12
            val isPassing = offset in dim7Offsets || melPc !in major6Pcs
            val activeQuality = if (isPassing) DropChordQuality.Dim7 else mainQuality
            val chordOffsets = activeQuality.intervals
            // Build close-position 4-way block strictly under melodyMidi, then double melody octave below
            val interiorDescending = mutableListOf(melodyMidi)
            var cursor = melodyMidi - 1
            while (interiorDescending.size < 4 && cursor >= 36) {
                val cPc = ((cursor % 12) + 12) % 12
                val targetPcs = chordOffsets.map { (normPc + it + if (isPassing) 2 else 0) % 12 }.toSet()
                if (cPc in targetPcs) {
                    interiorDescending.add(cursor)
                }
                cursor--
            }
            val block = (listOf((melodyMidi - 12).coerceAtLeast(36)) + interiorDescending)
                .map { it.coerceIn(36, 96) }
                .distinct()
                .sorted()
            BlockChordStep(
                scaleDegreeLabel = degreeLabels[idx],
                melodyNoteName = noteNameForPc(melPc, preferFlats) + ((melodyMidi / 12) - 1),
                harmonyTag = if (isPassing) "°7 Passing" else if (isMinor) "m6 Tonic" else "6 Tonic",
                isPassingDim7 = isPassing,
                voicedMidis = block,
            )
        }
    }

    fun exportMidi(result: DropVoicingResult, lockedScale: List<BlockChordStep>): ByteArray {
        val sequence = listOf(result.closeMidis, result.voicedMidis) + lockedScale.map { it.voicedMidis }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = sequence,
            bpm = 104,
            beatsPerChord = 1,
            trackName = "${result.chordSymbol} ${result.layout.shortLabel}",
        )
    }

    fun exportMusicXml(result: DropVoicingResult, lockedScale: List<BlockChordStep>): String {
        val sequence = listOf(result.closeMidis, result.voicedMidis) + lockedScale.map { it.voicedMidis }
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = sequence,
            title = "${result.chordSymbol} ${result.layout.label}",
            bpm = 104,
            keyFifths = MusicXmlWriter.fifthsForKeyName(result.rootLabel),
            preferFlats = preferFlatsForPc(result.rootPc),
        )
    }

    val quizQuestions: List<DropArrangingQuestion> = listOf(
        DropArrangingQuestion(
            id = "drop_q1",
            prompt = "Starting from a 4-way close chord (low-to-high: v0, v1, v2, v3), which voice is dropped an octave to form Drop-2?",
            options = listOf("v2 (2nd from top)", "v1 (3rd from top)", "v3 (Lead melody)", "v0 (Bottom voice)"),
            correctIndex = 0,
            explanation = "Drop-2 always drops the second-highest voice (v2) down 12 semitones while preserving v3 on top.",
        ),
        DropArrangingQuestion(
            id = "drop_q2",
            prompt = "Why do big-band horn arrangers re-voice tight low close chords into Drop-3 or Drop-2+4?",
            options = listOf(
                "To avoid muddy Low-Interval-Limit clashes and widen the spread",
                "To remove the 3rd and 7th guide tones",
                "To force parallel 5ths in the saxophone soli",
                "To transpose everything up a tritone",
            ),
            correctIndex = 0,
            explanation = "Dropping lower interior tones opens spacing in the bass/baritone register above Low-Interval Limits.",
        ),
        DropArrangingQuestion(
            id = "drop_q3",
            prompt = "In a George Shearing Locked-Hands 5-voice block chord, what does the Left Hand double?",
            options = listOf(
                "The lead melody note 1 octave below the Right Hand",
                "The root 2 octaves below",
                "The altered ♯9 tension",
                "Nothing — Locked-Hands uses 3 notes only",
            ),
            correctIndex = 0,
            explanation = "Locked-Hands locks the melody between RH lead and LH thumb/pinky an octave below, framing the 4-way close block.",
        ),
        DropArrangingQuestion(
            id = "drop_q4",
            prompt = "On a 6th-Diminished scale block harmonization over C6, how is passing scale degree 2 (D) harmonized?",
            options = listOf("D°7 (diminished 7th passing block)", "C7sus4", "A♭maj7", "F♯7♯11"),
            correctIndex = 0,
            explanation = "Alternating I6 and vii°7/ii°7 block chords yields smooth 4-part voice leading across every scale tone.",
        ),
        DropArrangingQuestion(
            id = "drop_q5",
            prompt = "Which drop voicing drops BOTH the 2nd-highest and 4th-highest (lowest close) voices down one octave?",
            options = listOf("Drop-2+4", "Drop-3", "Close Position", "Rootless Type A"),
            correctIndex = 0,
            explanation = "Drop-2+4 drops voices 2 and 4 from the top down 12 semitones, creating rich guitar/piano/brass spreads.",
        ),
        DropArrangingQuestion(
            id = "drop_q6",
            prompt = "In Cmaj7 Close Root Position (C4–E4–G4–B4), what is the resulting Drop-2 pitch set low-to-high?",
            options = listOf("G3–C4–E4–B4", "E3–C4–G4–B4", "C3–G3–E4–B4", "B3–C4–E4–G4"),
            correctIndex = 0,
            explanation = "2nd from top is G4; dropping G4 down an octave produces G3–C4–E4–B4.",
        ),
    )
}
