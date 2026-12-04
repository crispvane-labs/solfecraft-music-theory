package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class GalantSchemaType(
    val id: String,
    val label: String,
    val signatureLabel: String,
    val bassOffsetsSemitones: List<Int>,
    val figures: List<String>,
    val sopranoOffsetsSemitones: List<Int>,
    val allowedChordIntervalsList: List<Set<Int>>,
    val targetSopranoDegrees: List<String>,
    val summary: String,
) {
    Romanesca(
        id = "romanesca",
        label = "Romanesca",
        signatureLabel = "I – V – vi – iii6",
        bassOffsetsSemitones = listOf(0, -5, -3, -8),
        figures = listOf("5/3", "5/3", "5/3", "6"),
        sopranoOffsetsSemitones = listOf(4, 2, 0, 0),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7),
            setOf(0, 4, 7),
            setOf(0, 3, 7),
            setOf(0, 3, 8),
        ),
        targetSopranoDegrees = listOf("^3", "^2", "^1", "^1"),
        summary = "Leaping Galant opening schema descending in fourths and rising by step (I–V–vi–iii6).",
    ),
    Prinner(
        id = "prinner",
        label = "Prinner",
        signatureLabel = "IV – I6 – V6 – I",
        bassOffsetsSemitones = listOf(5, 4, 2, 0),
        figures = listOf("5/3", "6", "6", "5/3"),
        sopranoOffsetsSemitones = listOf(9, 7, 5, 4),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7),
            setOf(0, 3, 8),
            setOf(0, 3, 8),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("^6", "^5", "^4", "^3"),
        summary = "Classic Galant riposte pairing ^6–^5–^4–^3 in parallel tenths above descending ^4–^3–^2–^1.",
    ),
    Fonte(
        id = "fonte",
        label = "Fonte",
        signatureLabel = "V6/5/ii – ii – V6/5 – I",
        bassOffsetsSemitones = listOf(1, 2, -1, 0),
        figures = listOf("6/5", "5/3", "6/5", "5/3"),
        sopranoOffsetsSemitones = listOf(7, 5, 5, 4),
        allowedChordIntervalsList = listOf(
            setOf(0, 3, 6, 9),
            setOf(0, 3, 7),
            setOf(0, 3, 6, 8),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("^5", "^4", "^4", "^3"),
        summary = "Minor-to-major descending sequence resolving V6/5/ii–ii down one step into V6/5–I.",
    ),
    Monte(
        id = "monte",
        label = "Monte",
        signatureLabel = "V6/5/IV – IV – V6/5/V – V",
        bassOffsetsSemitones = listOf(4, 5, 6, 7),
        figures = listOf("6/5", "5/3", "6/5", "5/3"),
        sopranoOffsetsSemitones = listOf(10, 9, 12, 11),
        allowedChordIntervalsList = listOf(
            setOf(0, 3, 6, 8),
            setOf(0, 4, 7),
            setOf(0, 3, 6, 8),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("♭^7", "^6", "^8", "^7"),
        summary = "Ascending sequential climb raising tonicized resolutions through subdominant into dominant.",
    ),
    Ponte(
        id = "ponte",
        label = "Ponte",
        signatureLabel = "V pedal (Bridge)",
        bassOffsetsSemitones = listOf(7, 7, 7, 7),
        figures = listOf("5/3", "6/4", "7", "5/3"),
        sopranoOffsetsSemitones = listOf(7, 4, 5, 2),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7),
            setOf(0, 5, 9),
            setOf(0, 4, 7, 10),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("^5", "^3", "^4", "^2"),
        summary = "Dominant pedal prolongation generating harmonic suspense before the main theme returns.",
    ),
    Meyer(
        id = "meyer",
        label = "Meyer",
        signatureLabel = "I – V6 – V6/5 – I",
        bassOffsetsSemitones = listOf(0, 2, -1, 0),
        figures = listOf("5/3", "6", "6/5", "5/3"),
        sopranoOffsetsSemitones = listOf(0, -1, 5, 4),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7),
            setOf(0, 5, 9),
            setOf(0, 3, 6, 8),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("^1", "^7", "^4", "^3"),
        summary = "Symmetrical Classical theme-head framing ^1–^7 alongside ^4–^3 over bass ^1–^2–^7–^1.",
    ),
    DoReMi(
        id = "do_re_mi",
        label = "Do–Re–Mi",
        signatureLabel = "I – V6/5 – I – V",
        bassOffsetsSemitones = listOf(0, -1, 0, -5),
        figures = listOf("5/3", "6/5", "5/3", "5/3"),
        sopranoOffsetsSemitones = listOf(0, 2, 4, 2),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7),
            setOf(0, 3, 6, 8),
            setOf(0, 4, 7),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("^1", "^2", "^3", "^2"),
        summary = "Buoyant rising tonic gambit uniting ascending ^1–^2–^3 in the melody with tonic–dominant motion.",
    ),
    Quiescenza(
        id = "quiescenza",
        label = "Quiescenza",
        signatureLabel = "I – V7/IV – IV6/4 – V7–I",
        bassOffsetsSemitones = listOf(0, 0, 0, 0),
        figures = listOf("5/3", "b7", "6/4", "5/3"),
        sopranoOffsetsSemitones = listOf(10, 9, 11, 12),
        allowedChordIntervalsList = listOf(
            setOf(0, 4, 7, 10),
            setOf(0, 5, 9),
            setOf(0, 4, 7, 11),
            setOf(0, 4, 7),
        ),
        targetSopranoDegrees = listOf("♭^7", "^6", "^7", "^8"),
        summary = "Plagal-tinged post-cadential tonic pedal schema closing Classical phrases peacefully.",
    ),
}

data class PartimentoStep(
    val stepIndex: Int,
    val bassMidi: Int,
    val bassLabel: String,
    val figureLabel: String,
    val targetSopranoMidi: Int,
    val targetSopranoLabel: String,
    val targetDegreeLabel: String,
    val allowedSopranoPitchClasses: Set<Int>,
    val innerMidi: Int,
)

data class PartimentoSchemaInstance(
    val schema: GalantSchemaType,
    val keyLabel: String,
    val preferFlats: Boolean,
    val keyFifths: Int,
    val steps: List<PartimentoStep>,
)

data class PartimentoGradeResult(
    val consonantSteps: Int,
    val totalSteps: Int,
    val parallelViolations: Int,
    val scorePercent: Int,
    val stepConsonantFlags: List<Boolean>,
    val feedback: String,
)

data class PartimentoQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val schema: GalantSchemaType,
)

object PartimentoSchemaEngine {

    private val sharpNames = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val flatNames = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    data class SchemaKeyOption(
        val label: String,
        val bassRootMidi: Int,
        val preferFlats: Boolean,
        val keyFifths: Int,
    )

    val keyOptions: List<SchemaKeyOption> = listOf(
        SchemaKeyOption("C", 48, preferFlats = false, keyFifths = 0),
        SchemaKeyOption("G", 43, preferFlats = false, keyFifths = 1),
        SchemaKeyOption("F", 53, preferFlats = true, keyFifths = -1),
        SchemaKeyOption("D", 50, preferFlats = false, keyFifths = 2),
        SchemaKeyOption("Bb", 46, preferFlats = true, keyFifths = -2),
        SchemaKeyOption("A", 45, preferFlats = false, keyFifths = 3),
    )

    val quizQuestions: List<PartimentoQuizQuestion> = listOf(
        PartimentoQuizQuestion(
            id = "pt_q1",
            prompt = "Which Galant schema answers opening ideas with ^6–^5–^4–^3 in the melody over descending ^4–^3–^2–^1 in the bass?",
            options = listOf("Prinner", "Quiescenza", "Monte", "Do–Re–Mi"),
            correctIndex = 0,
            explanation = "The Prinner riposte matches ^6–^5–^4–^3 over bass ^4–^3–^2–^1, creating parallel tenths.",
            schema = GalantSchemaType.Prinner,
        ),
        PartimentoQuizQuestion(
            id = "pt_q2",
            prompt = "Which tonic-pedal epilogue famously traces ♭^7 – ^6 – ♮^7 – ^8 above a stationary tonic bass?",
            options = listOf("Quiescenza", "Ponte", "Fonte", "Romanesca"),
            correctIndex = 0,
            explanation = "Gjerdingen's Quiescenza prolongs a final tonic pedal via ♭^7→^6 and ^7→^8.",
            schema = GalantSchemaType.Quiescenza,
        ),
        PartimentoQuizQuestion(
            id = "pt_q3",
            prompt = "How do the Galant Fonte and Monte schemas differ directionally?",
            options = listOf(
                "Fonte sequences downward by step (ii → I), while Monte sequences upward (IV → V)",
                "Fonte only uses a dominant pedal",
                "Monte descends chromatically into submediant vi",
                "Both stay statically on a single tonic triad",
            ),
            correctIndex = 0,
            explanation = "Fonte ('well/spring') dips slightly downward into tonic closure; Monte ('mountain') climbs upward into V.",
            schema = GalantSchemaType.Fonte,
        ),
        PartimentoQuizQuestion(
            id = "pt_q4",
            prompt = "Which schema pairs ^1–^7 and ^4–^3 in the soprano over a symmetrical ^1–^2–^7–^1 bass?",
            options = listOf("Meyer", "Prinner", "Do–Re–Mi", "Ponte"),
            correctIndex = 0,
            explanation = "The Classical Meyer pairs opening ^1–^7 with answering ^4–^3 over ^1–^2–^7–^1.",
            schema = GalantSchemaType.Meyer,
        ),
        PartimentoQuizQuestion(
            id = "pt_q5",
            prompt = "Which Baroque/Galant leaping bass schema descends down a 4th then up a step (I–V–vi–iii6)?",
            options = listOf("Romanesca", "Do–Re–Mi", "Quiescenza", "Ponte"),
            correctIndex = 0,
            explanation = "The leaping Galant Romanesca steps through I–V–vi–iii6 (famously used in Pachelbel's Canon and Mozart).",
            schema = GalantSchemaType.Romanesca,
        ),
    )

    fun noteLabel(midi: Int, preferFlats: Boolean): String {
        val safe = midi.coerceIn(28, 96)
        val pc = ((safe % 12) + 12) % 12
        val oct = (safe / 12) - 1
        val names = if (preferFlats) flatNames else sharpNames
        return "${names[pc]}$oct"
    }

    fun buildSchema(
        schema: GalantSchemaType,
        keyIndex: Int = 0,
    ): PartimentoSchemaInstance {
        val safeKey = keyOptions[keyIndex.coerceIn(0, keyOptions.lastIndex)]
        val sopRoot = (safeKey.bassRootMidi + 24).coerceIn(67, 79)
        val steps = schema.bassOffsetsSemitones.indices.map { i ->
            val bassMidi = (safeKey.bassRootMidi + schema.bassOffsetsSemitones[i]).coerceIn(36, 62)
            val targetSop = (sopRoot + schema.sopranoOffsetsSemitones[i]).coerceIn(60, 88)
            val chordIntervals = schema.allowedChordIntervalsList[i]
            val allowedPcs = chordIntervals.map { ((bassMidi + it) % 12 + 12) % 12 }.toSet()
            val innerOffset = chordIntervals.firstOrNull { it in 3..5 } ?: chordIntervals.firstOrNull { it > 0 } ?: 7
            val innerMidi = (bassMidi + 12 + innerOffset).coerceIn(50, 74)
            PartimentoStep(
                stepIndex = i,
                bassMidi = bassMidi,
                bassLabel = noteLabel(bassMidi, safeKey.preferFlats),
                figureLabel = schema.figures[i],
                targetSopranoMidi = targetSop,
                targetSopranoLabel = noteLabel(targetSop, safeKey.preferFlats),
                targetDegreeLabel = schema.targetSopranoDegrees[i],
                allowedSopranoPitchClasses = allowedPcs,
                innerMidi = innerMidi,
            )
        }
        return PartimentoSchemaInstance(
            schema = schema,
            keyLabel = safeKey.label,
            preferFlats = safeKey.preferFlats,
            keyFifths = safeKey.keyFifths,
            steps = steps,
        )
    }

    fun evaluateRealization(
        instance: PartimentoSchemaInstance,
        customSopranoMidis: List<Int>,
    ): PartimentoGradeResult {
        val steps = instance.steps
        if (steps.isEmpty()) {
            return PartimentoGradeResult(0, 0, 0, 0, emptyList(), "No schema steps.")
        }
        val cleanSops = steps.mapIndexed { idx, step ->
            customSopsSafe(customSopranoMidis.getOrElse(idx) { step.targetSopranoMidi })
        }
        val flags = steps.mapIndexed { idx, step ->
            val pc = ((cleanSops[idx] % 12) + 12) % 12
            pc in step.allowedSopranoPitchClasses && cleanSops[idx] > step.bassMidi
        }
        var parallels = 0
        for (i in 1 until steps.size) {
            val prevInterval = abs(cleanSops[i - 1] - steps[i - 1].bassMidi) % 12
            val currInterval = abs(cleanSops[i] - steps[i].bassMidi) % 12
            val bassMoved = steps[i].bassMidi != steps[i - 1].bassMidi
            val sopMoved = cleanSops[i] != cleanSops[i - 1]
            if (bassMoved && sopMoved && (prevInterval == 0 || prevInterval == 7) && prevInterval == currInterval) {
                parallels += 1
            }
        }
        val consonantCount = flags.count { it }
        val rawPct = ((consonantCount * 100) / steps.size) - (parallels * 15)
        val scorePct = rawPct.coerceIn(0, 100)
        val feedback = when {
            consonantCount == steps.size && parallels == 0 ->
                "Stylistically spotless ${instance.schema.label} realization! All ${steps.size} figured harmonies resolved cleanly."
            parallels > 0 ->
                "Detected $parallels parallel 5th/octave motion between outer voices — adjust soprano direction."
            else ->
                "$consonantCount/${steps.size} soprano notes fit the figured bass tones cleanly."
        }
        return PartimentoGradeResult(
            consonantSteps = consonantCount,
            totalSteps = steps.size,
            parallelViolations = parallels,
            scorePercent = scorePct,
            stepConsonantFlags = flags,
            feedback = feedback,
        )
    }

    private fun customSopsSafe(midi: Int): Int = midi.coerceIn(55, 92)

    fun playbackSequence(
        instance: PartimentoSchemaInstance,
        customSopranoMidis: List<Int>? = null,
    ): List<List<Int>> {
        return instance.steps.mapIndexed { idx, step ->
            val sop = customSopsSafe(customSopranoMidis?.getOrNull(idx) ?: step.targetSopranoMidi)
            listOf(step.bassMidi, step.innerMidi, sop).distinct().sorted()
        }
    }

    fun exportMidi(
        instance: PartimentoSchemaInstance,
        customSopranoMidis: List<Int>? = null,
    ): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = playbackSequence(instance, customSopranoMidis),
            bpm = 82,
            beatsPerChord = 2,
            trackName = "Partimento ${instance.schema.label} in ${instance.keyLabel}",
        )
    }

    fun exportMusicXml(
        instance: PartimentoSchemaInstance,
        customSopranoMidis: List<Int>? = null,
    ): String {
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = playbackSequence(instance, customSopranoMidis),
            title = "${instance.schema.label} (${instance.keyLabel} Major)",
            bpm = 82,
            keyFifths = instance.keyFifths,
            preferFlats = instance.preferFlats,
        )
    }
}
