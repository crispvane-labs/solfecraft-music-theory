package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class QuartalVoicingKind(
    val id: String,
    val shortLabel: String,
    val label: String,
    val intervalsSt: List<Int>,
    val formula: String,
    val description: String,
) {
    Quartal3(
        id = "q3",
        shortLabel = "3-Note Q4",
        label = "3-Note Quartal Stack",
        intervalsSt = listOf(0, 5, 10),
        formula = "1 – P4 – ♭7 (P4 + P4)",
        description = "Open, suspended modern jazz trio cell anchored by two pure Perfect 4ths.",
    ),
    Quartal4(
        id = "q4",
        shortLabel = "4-Note McCoy",
        label = "McCoy Tyner 4-Note Quartal",
        intervalsSt = listOf(0, 5, 10, 15),
        formula = "P4 + P4 + P4",
        description = "Signature McCoy Tyner stacked fourths producing a resonant, non-functional modal bed.",
    ),
    SoWhat5(
        id = "sowhat",
        shortLabel = "So What (5v)",
        label = "Bill Evans 'So What' Voicing",
        intervalsSt = listOf(0, 5, 10, 15, 19),
        formula = "P4 + P4 + P4 + M3",
        description = "5-voice m11 voicing (R–P4–♭7–m3–5 or 5th-rooted) popularized by Bill Evans on Kind of Blue.",
    ),
    Quintal4(
        id = "quintal",
        shortLabel = "Quintal P5",
        label = "Stacked Quintal Spread",
        intervalsSt = listOf(0, 7, 14, 21),
        formula = "P5 + P5 + P5",
        description = "Wide orchestral/Bartók/Copland open-fifth vertical column spanning nearly 2 octaves.",
    ),
}

enum class ModalPlaningMode(
    val id: String,
    val label: String,
    val scaleStepsSt: List<Int>,
    val summary: String,
) {
    Dorian("dorian", "Dorian", listOf(0, 2, 3, 5, 7, 9, 10), "Classic minor modal jazz (So What, Impressions) shifting 3+4ths stepwise across the neck."),
    Mixolydian("mixo", "Mixolydian", listOf(0, 2, 4, 5, 7, 9, 10), "Bright dominant 7sus4 / quartal rock & gospel planing palette."),
    Lydian("lydian", "Lydian", listOf(0, 2, 4, 6, 7, 9, 11), "Shining raised-♯4 film-score symmetry where augmented 4ths sparkle inside upper fourths."),
    Phrygian("phrygian", "Phrygian", listOf(0, 1, 3, 5, 7, 8, 10), "Dark Spanish/flamenco half-step planing shifting quartal shapes over ♭2."),
}

data class QuartalVoicingResult(
    val rootPc: Int,
    val rootLabel: String,
    val kind: QuartalVoicingKind,
    val symbol: String,
    val midis: List<Int>,
    val noteNames: List<String>,
    val adjacentIntervalsSt: List<Int>,
) {
    val pitchClassHighlights: Set<String>
        get() = noteNames.map { it.takeWhile { ch -> !ch.isDigit() && ch != '-' } }.toSet()

    val topKeyId: String?
        get() = noteNames.lastOrNull()?.takeWhile { ch -> !ch.isDigit() && ch != '-' }
}

data class ModalPlaningStep(
    val degreeIndex: Int,
    val degreeLabel: String,
    val bottomNoteName: String,
    val midis: List<Int>,
    val hasTritoneEdge: Boolean,
)

data class QuartalQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object QuartalModalEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 2 to "D", 3 to "E♭", 4 to "E",
        5 to "F", 7 to "G", 9 to "A", 10 to "B♭",
    )

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val norm = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
    }

    private fun noteWithOctave(midi: Int, flats: Boolean): String {
        val clamped = midi.coerceIn(40, 88)
        return pcName(clamped % 12, flats) + ((clamped / 12) - 1)
    }

    fun buildVoicing(
        rootPc: Int,
        kind: QuartalVoicingKind,
    ): QuartalVoicingResult {
        val normPc = ((rootPc % 12) + 12) % 12
        val flats = preferFlats(normPc)
        val rootLbl = pcName(normPc, flats)
        val base = (48 + normPc).let { if (it > 58) it - 12 else it }
        val midis = kind.intervalsSt.map { (base + it).coerceIn(40, 88) }
        val names = midis.map { noteWithOctave(it, flats) }
        val gaps = midis.zipWithNext { a, b -> b - a }
        return QuartalVoicingResult(
            rootPc = normPc,
            rootLabel = rootLbl,
            kind = kind,
            symbol = "$rootLbl ${kind.shortLabel}",
            midis = midis,
            noteNames = names,
            adjacentIntervalsSt = gaps,
        )
    }

    fun buildDiatonicPlaning(
        rootPc: Int,
        mode: ModalPlaningMode,
        voices: Int = 4,
    ): List<ModalPlaningStep> {
        val normPc = ((rootPc % 12) + 12) % 12
        val flats = preferFlats(normPc) || mode == ModalPlaningMode.Dorian || mode == ModalPlaningMode.Phrygian
        val safeVoices = voices.coerceIn(3, 5)
        val steps = mode.scaleStepsSt
        val baseRoot = (48 + normPc).let { if (it > 56) it - 12 else it }

        fun scalePitchAt(stepOrdinal: Int): Int {
            val octave = stepOrdinal / 7
            val deg = ((stepOrdinal % 7) + 7) % 7
            return (baseRoot + octave * 12 + steps[deg]).coerceIn(43, 88)
        }

        val romanLabels = listOf("I", "II", "III", "IV", "V", "VI", "VII")
        return (0 until 7).map { degreeIdx ->
            // Stack every 4th scale degree (+3 scale indices per voice)
            val voiceMidis = (0 until safeVoices).map { v ->
                scalePitchAt(degreeIdx + v * 3)
            }
            val gaps = voiceMidis.zipWithNext { a, b -> b - a }
            ModalPlaningStep(
                degreeIndex = degreeIdx,
                degreeLabel = romanLabels[degreeIdx],
                bottomNoteName = pcName(voiceMidis.first() % 12, flats),
                midis = voiceMidis,
                hasTritoneEdge = gaps.any { it == 6 },
            )
        }
    }

    fun exportMidi(
        voicing: QuartalVoicingResult,
        planing: List<ModalPlaningStep>,
    ): ByteArray = StandardMidiWriter.encodeChordsToMidi(
        chords = listOf(voicing.midis) + planing.map { it.midis },
        bpm = 112,
        beatsPerChord = 2,
        trackName = "Quartal ${voicing.rootLabel}",
    )

    fun exportMusicXml(
        voicing: QuartalVoicingResult,
        planing: List<ModalPlaningStep>,
    ): String = MusicXmlWriter.encodeProgressionToMusicXml(
        chords = listOf(voicing.midis) + planing.map { it.midis },
        title = "${voicing.rootLabel} Quartal Modal Study",
        bpm = 112,
        keyFifths = MusicXmlWriter.fifthsForKeyName(voicing.rootLabel),
        preferFlats = preferFlats(voicing.rootPc),
    )

    val quizQuestions: List<QuartalQuizQuestion> = listOf(
        QuartalQuizQuestion(
            id = "qtl_q1",
            prompt = "From bottom to top, what exact stack of intervals builds the iconic 5-note Bill Evans 'So What' chord?",
            options = listOf("Three Perfect 4ths topped by a Major 3rd (P4 + P4 + P4 + M3)", "Four stacked Minor 3rds", "Major triad + Minor 7th", "Three Perfect 5ths + Octave"),
            correctIndex = 0,
            explanation = "E–A–D–G–B (for D Dorian) consists of three Perfect 4ths topped by a Major 3rd between the top two voices.",
        ),
        QuartalQuizQuestion(
            id = "qtl_q2",
            prompt = "When planing 4-note quartal voicings diatonically through D Dorian (D–E–F–G–A–B–C), which two adjacent notes inside F–B–E–A form a 6-semitone tritone?",
            options = listOf("F and B (degrees ♭3 and ♮6)", "D and G", "A and D", "E and A"),
            correctIndex = 0,
            explanation = "Between scale degree ♭3 (F) and Dorian's characteristic ♮6 (B) lies an Augmented 4th (+6 st), giving that modal shape extra brightness.",
        ),
        QuartalQuizQuestion(
            id = "qtl_q3",
            prompt = "What chord symbol best describes the acoustic sound of a 'So What' chord rooted on D (D–G–C–F–A)?",
            options = listOf("Dm11 (Root–11–♭7–♭3–5)", "Daug♯9", "Ddim7", "Dmaj13♯11"),
            correctIndex = 0,
            explanation = "Spelled against D, D–G–C–F–A yields 1–11–♭7–♭3–5: a spacious, root-anchored minor 11th color.",
        ),
        QuartalQuizQuestion(
            id = "qtl_q4",
            prompt = "Unlike stacked tertian 3rds, why does a 4-note McCoy Tyner quartal stack sound ambiguously open in modal jazz?",
            options = listOf(
                "Equal 5-semitone fourth intervals hide a clear triad/leading-tone pull",
                "It omits all scale tones",
                "Every voice stays on one octave",
                "It always doubles the tritone in the bass",
            ),
            correctIndex = 0,
            explanation = "Stacking symmetrical P4s dissolves functional V→I expectations, allowing smooth parallel shifting across the mode.",
        ),
        QuartalQuizQuestion(
            id = "qtl_q5",
            prompt = "How many semitones separate adjacent voices in a pure 4-note Quintal chord (e.g. C3–G3–D4–A4)?",
            options = listOf("7 semitones (Perfect 5th per step)", "5 semitones", "4 semitones", "3 semitones"),
            correctIndex = 0,
            explanation = "Quintal harmony replaces 4ths (5 st) with wide 7-semitone Perfect 5ths (1–5–9–13 openness).",
        ),
        QuartalQuizQuestion(
            id = "qtl_q6",
            prompt = "Over C Mixolydian (1–2–3–4–5–6–♭7), starting a 4-note quartal stack on degree 1 (C–F–B♭–E) creates which resonant chord?",
            options = listOf("C13sus4 / modern dominant bed", "Cdim7", "C+Maj7", "Cm♭6"),
            correctIndex = 0,
            explanation = "C–F–B♭–E layers Root, 4th/11th, ♭7, and 3rd/10th, yielding an expansive modern suspended dominant voicing.",
        ),
    )
}
