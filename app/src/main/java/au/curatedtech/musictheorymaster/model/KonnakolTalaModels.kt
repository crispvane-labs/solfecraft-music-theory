package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class CarnaticTalaPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val totalBeats: Int,
    val groupingLabel: String,
    val angaMarkers: List<String>,
    val defaultBpm: Int,
    val defaultPhrasePulses: Int,
    val defaultGapPulses: Int,
    val summary: String,
) {
    AdiTala8(
        id = "tala_adi_8",
        label = "Adi Tala (Chatusra Triputa)",
        shortLabel = "Adi 8 (4+2+2)",
        totalBeats = 8,
        groupingLabel = "4 + 2 + 2 (Laghu + Drutam + Drutam)",
        angaMarkers = listOf("Sam!", "2", "3", "4", "Clap", "Wave", "Clap", "Wave"),
        defaultBpm = 96,
        defaultPhrasePulses = 9,
        defaultGapPulses = 3,
        summary = "Foundational 8-beat Carnatic metric cycle divided into one 4-beat Laghu and two 2-beat Drutams.",
    ),
    MisraChapu7(
        id = "tala_misra_7",
        label = "Misra Chapu (Asymmetric 7)",
        shortLabel = "Misra 7 (3+2+2)",
        totalBeats = 7,
        groupingLabel = "3 + 2 + 2 (7-Beat Asymmetric)",
        angaMarkers = listOf("Sam*", "2", "3", "Clap", "2", "Clap", "2"),
        defaultBpm = 108,
        defaultPhrasePulses = 9,
        defaultGapPulses = 1,
        summary = "Rolling 7-beat Carnatic meter starting with an un-clapped rest wave before crisp 2+2 claps.",
    ),
    KhandaChapu5(
        id = "tala_khanda_5",
        label = "Khanda Chapu (2+3 Quintuple)",
        shortLabel = "Khanda 5 (2+3)",
        totalBeats = 5,
        groupingLabel = "2 + 3 (5-Beat Driving Cycle)",
        angaMarkers = listOf("Sam!", "2", "Clap", "Clap", "3"),
        defaultBpm = 112,
        defaultPhrasePulses = 7,
        defaultGapPulses = 0,
        summary = "Energetic 5-beat pulse splitting asymmetrically into short-2 followed by long-3.",
    ),
    RupakaTala3(
        id = "tala_rupaka_3",
        label = "Rupaka Tala (3-Beat Cycle)",
        shortLabel = "Rupaka 3 (1+2)",
        totalBeats = 3,
        groupingLabel = "1 + 2 (Compact Triple)",
        angaMarkers = listOf("Sam!", "Clap", "Wave"),
        defaultBpm = 104,
        defaultPhrasePulses = 3,
        defaultGapPulses = 2,
        summary = "Nimble 3-beat cycle ideal for triple-feel Konnakol korvais and fast cadence lockups.",
    ),
}

enum class KonnakolJati(
    val id: String,
    val label: String,
    val shortLabel: String,
    val subdiv: Int,
    val syllables: List<String>,
) {
    Tisra3("jati_3", "Tisra (3)", "3 Tisra", 3, listOf("Ta", "Ki", "Ta")),
    Chatusra4("jati_4", "Chatusra (4)", "4 Chatusra", 4, listOf("Ta", "Ka", "Di", "Mi")),
    Khanda5("jati_5", "Khanda (5)", "5 Khanda", 5, listOf("Ta", "Ka", "Ta", "Ki", "Ta")),
    Misra7("jati_7", "Misra (7)", "7 Misra", 7, listOf("Ta", "Ki", "Ta", "Ta", "Ka", "Di", "Mi")),
}

data class KonnakolBeatCell(
    val beatIndex0: Int,
    val angaLabel: String,
    val isSam: Boolean,
    val isSubAccent: Boolean,
    val syllablesText: String,
    val stepMidi: Int,
)

data class TihaiSolution(
    val phrasePulses: Int,
    val gapPulses: Int,
    val cycleTotalPulses: Int,
    val totalElapsedPulses: Int,
    val landingPulse1Based: Int,
    val landsOnSam: Boolean,
    val formulaLine: String,
    val spokenPreview: String,
    val playableMidis: List<Int>,
)

data class KonnakolQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Carnatic Tala cycle builder, Konnakol solkattu grouping mapper,
 * and `3P + 2G` Sam-landing Tihai cadence solver (`MIDI 48..84`, max 36 events).
 */
object KonnakolTalaEngine {

    const val MIN_MIDI = 48
    const val MAX_MIDI = 84
    const val MAX_EVENTS = 36

    private val defaultSyllableVocab = listOf("Ta", "Ka", "Di", "Mi", "Ta", "Di", "Gi", "Na", "Tom", "Ta", "Ki", "Ta", "Di", "Gi", "Na", "Tom")

    fun buildTalaGrid(
        tala: CarnaticTalaPreset,
        jati: KonnakolJati,
    ): List<KonnakolBeatCell> = (0 until tala.totalBeats).map { idx ->
        val anga = tala.angaMarkers[idx]
        val isSam = idx == 0
        val isClap = anga.startsWith("Clap") || isSam
        val midi = when {
            isSam -> 79 // Bright G5 bell on Sam
            isClap -> 72 // C5 clap
            else -> 64 // E4 finger count / wave
        }
        KonnakolBeatCell(
            beatIndex0 = idx,
            angaLabel = anga,
            isSam = isSam,
            isSubAccent = isClap && !isSam,
            syllablesText = jati.syllables.joinToString(" "),
            stepMidi = midi,
        )
    }

    fun solveTihai(
        tala: CarnaticTalaPreset,
        jati: KonnakolJati,
        phrasePulses: Int,
        gapPulses: Int,
    ): TihaiSolution {
        val p = phrasePulses.coerceIn(1, 16)
        val g = gapPulses.coerceIn(0, 8)
        val cyclePulses = (tala.totalBeats * jati.subdiv).coerceAtLeast(1)

        // 3 statements + 2 gaps: the final stroke falls at offset (3*P + 2*G - 1) mod cyclePulses
        val spanStrokes = 3 * p + 2 * g
        val zeroBasedLanding = (spanStrokes - 1) % cyclePulses
        val landing1Based = zeroBasedLanding + 1
        val landsOnSam = zeroBasedLanding == 0

        val phraseTokens = (0 until p).map { defaultSyllableVocab[it % defaultSyllableVocab.size] }
        val phraseText = phraseTokens.joinToString(" ")
        val gapText = if (g == 0) "" else " [Rest $g]"
        val preview = "$phraseText$gapText | $phraseText$gapText | $phraseText (Landing pulse #$landing1Based)"

        val seq = mutableListOf<Int>()
        repeat(3) { rep ->
            for (s in 0 until p) {
                val isFinalSamStroke = (rep == 2 && s == p - 1)
                val midi = when {
                    isFinalSamStroke -> 84 // High resolved Sam Tom!
                    s == p - 1 -> 74
                    s == 0 -> 72
                    else -> 67
                }.coerceIn(MIN_MIDI, MAX_MIDI)
                if (seq.size < MAX_EVENTS - 1) seq.add(midi)
            }
            if (rep < 2) {
                repeat(g.coerceAtMost(4)) {
                    if (seq.size < MAX_EVENTS - 1) seq.add(52) // muted soft Karvai marker
                }
            }
        }

        return TihaiSolution(
            phrasePulses = p,
            gapPulses = g,
            cycleTotalPulses = cyclePulses,
            totalElapsedPulses = spanStrokes,
            landingPulse1Based = landing1Based,
            landsOnSam = landsOnSam,
            formulaLine = "3×$p + 2×$g = $spanStrokes pulses (Cycle $cyclePulses → Pulse $landing1Based)",
            spokenPreview = preview,
            playableMidis = seq.take(MAX_EVENTS),
        )
    }

    fun toCycleExpressiveDemo(
        tala: CarnaticTalaPreset,
        jati: KonnakolJati,
        bpm: Int,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(60, 180)
        val beatMs = (60_000 / safeBpm).coerceIn(300, 1000)
        val subMs = (beatMs / jati.subdiv).coerceIn(70, 320)
        val gapMs = (subMs / 6).coerceIn(10, 36)
        val noteMs = (subMs - gapMs).coerceAtLeast(50)

        val grid = buildTalaGrid(tala, jati)
        val out = mutableListOf<ExpressiveNoteEvent>()
        for (beat in grid) {
            for (s in 0 until jati.subdiv) {
                if (out.size >= MAX_EVENTS) break
                val pitch = when {
                    beat.isSam && s == 0 -> 81
                    s == 0 && beat.isSubAccent -> 76
                    s == 0 -> 71
                    else -> 64
                }.coerceIn(MIN_MIDI, MAX_MIDI)
                val gain = when {
                    beat.isSam && s == 0 -> 1.15
                    s == 0 -> 0.92
                    else -> 0.56
                }
                out.add(ExpressiveNoteEvent(listOf(pitch), noteMs, gapMs, gain))
            }
        }
        return out
    }

    fun toTihaiExpressiveDemo(
        tihai: TihaiSolution,
        bpm: Int,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(60, 180)
        val stepMs = (60_000 / (safeBpm * 2)).coerceIn(90, 260)
        val gapMs = (stepMs / 5).coerceIn(14, 40)
        val noteMs = (stepMs - gapMs).coerceAtLeast(60)
        return tihai.playableMidis.take(MAX_EVENTS).mapIndexed { idx, midi ->
            val isSoftKarvai = midi == 52
            ExpressiveNoteEvent(
                midiNotes = listOf(midi),
                durationMs = noteMs,
                gapMs = gapMs,
                gainScale = if (idx == tihai.playableMidis.lastIndex) 1.18 else if (isSoftKarvai) 0.25 else 0.9,
            )
        }
    }

    fun exportMidi(
        tala: CarnaticTalaPreset,
        jati: KonnakolJati,
        bpm: Int,
    ): ByteArray {
        val notes = toCycleExpressiveDemo(tala, jati, bpm).map { it.midiNotes }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = notes.ifEmpty { listOf(listOf(72)) },
            bpm = bpm.coerceIn(60, 180) * jati.subdiv.coerceAtMost(2),
            beatsPerChord = 1,
            trackName = "Konnakol ${tala.shortLabel}",
        )
    }

    val quizQuestions: List<KonnakolQuizQuestion> = listOf(
        KonnakolQuizQuestion(
            prompt = "In Carnatic Adi Tala (8 beats total), how is the cycle divided across Laghu and Drutam gestures?",
            options = listOf(
                "4 + 2 + 2 beats (one 4-beat Chatusra Laghu followed by two 2-beat Drutams)",
                "3 + 3 + 2 beats identically to modern bulgarian dance",
                "5 + 5 + 2 beats across twelve bars",
                "Three equal groups of 3",
            ),
            correctIndex = 0,
            explanation = "Adi Tala combines a 4-beat Laghu (clap + three finger counts) and two 2-beat Drutams (clap + wave) to make 8 beats total.",
        ),
        KonnakolQuizQuestion(
            prompt = "What exact mathematical formula must a classic Carnatic 'Tihai' satisfy to conclude precisely on Beat 1 (Sam)?",
            options = listOf(
                "3 × Phrase + 2 × Gap must exceed an integer multiple of the cycle by 1 stroke so the final syllable lands on Beat 1",
                "2 × Phrase + 3 × Gap must equal an odd prime number",
                "Any random sequence repeated twice anywhere in the bar",
                "Phrases must always equal zero rest gaps",
            ),
            correctIndex = 0,
            explanation = "Three identical phrases separated by two equal gaps span `3P + 2G`; when `(3P + 2G − 1) mod Cycle = 0`, the culminating syllable strikes directly on Sam!",
        ),
        KonnakolQuizQuestion(
            prompt = "Which canonical Konnakol syllables divide a single beat cleanly into 4 subdivisions (Chatusra), 3 subdivisions (Tisra), and 5 subdivisions (Khanda)?",
            options = listOf(
                "4: Ta-Ka-Di-Mi, 3: Ta-Ki-Ta, 5: Ta-Ka-Ta-Ki-Ta",
                "4: Do-Re-Mi-Fa, 3: Sol-La-Ti, 5: La-Ti-Do",
                "All subdivisions recite only 'Ta' repeatedly",
                "5 uses six syllables ending on 'Tom'",
            ),
            correctIndex = 0,
            explanation = "Chatusra (`Ta Ka Di Mi`), Tisra (`Ta Ki Ta`), Khanda (`Ta Ka + Ta Ki Ta` = 2+3), and Misra (`3+4`) let percussionists vocalize complex polyrhythms at high speed!",
        ),
        KonnakolQuizQuestion(
            prompt = "Notice Adi Tala with Chatusra 4-per-beat gives 32 matras (pulses). If your phrase is 9 pulses (`P=9`), what Gap (`G`) lands the 3× Tihai right on Sam?",
            options = listOf(
                "G = 3 pulses (`3×9 + 2×3 = 33`, so stroke 33 strikes Beat 1 of the next cycle cleanly!)",
                "G = 1 pulse (`29` strokes)",
                "G = 0 pulses (`27` strokes)",
                "G = 6 pulses (`39` strokes)",
            ),
            correctIndex = 0,
            explanation = "`3×9 = 27` plus `2×3 = 6` gives 33 strokes—meaning the 33rd and final syllable locks seamlessly onto Beat 1 (pulse #33 mod 32 = 1)!",
        ),
        KonnakolQuizQuestion(
            prompt = "What defines Misra Chapu Tala (`3 + 2 + 2`) in Carnatic concert repertoire?",
            options = listOf(
                "A buoyant 7-beat cycle starting with an empty rest/wave beat followed by accented 2+2 claps",
                "Strictly square 4/4 march time",
                "Unaccented 16th notes in 6/8",
                "Six equal beats with no hand claps",
            ),
            correctIndex = 0,
            explanation = "Misra Chapu groups 7 pulses as `3 + 2 + 2`, lending a signature asymmetrical lilt famous across classical kritis and fusion solos.",
        ),
        KonnakolQuizQuestion(
            prompt = "Why do jazz and prog percussionists study Konnakol outside Carnatic music?",
            options = listOf(
                "Combining 3- (`Ta Ki Ta`), 4- (`Ta Ka Di Mi`), 5-, and 7-syllable cells internalizes odd meters and metric modulation away from the instrument",
                "Because Konnakol eliminates tempo markings completely",
                "Only classical vocalists use it for pitch tuning",
                "It applies solely to bowed string harmonics",
            ),
            correctIndex = 0,
            explanation = "Speaking exact Konnakol vowels separates rhythmic subdivision mastery from instrument mechanics so odd groupings feel natural.",
        ),
    )
}
