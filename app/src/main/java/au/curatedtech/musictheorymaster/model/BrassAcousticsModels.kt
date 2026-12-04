package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.roundToInt

enum class BrassMechanism {
    Valves,
    Slide,
}

enum class BrassInstrumentSpec(
    val id: String,
    val label: String,
    val shortLabel: String,
    val mechanism: BrassMechanism,
    val openFundamentalConcertMidi: Int,
    val writtenMinusConcertSemitones: Int,
    val summary: String,
) {
    TrumpetBb(
        id = "trumpet_bb",
        label = "B♭ Trumpet",
        shortLabel = "Tpt B♭",
        mechanism = BrassMechanism.Valves,
        openFundamentalConcertMidi = 46, // Bb2 -> Partial 2 = Bb3 (58 concert / C4 60 written)
        writtenMinusConcertSemitones = 2,
        summary = "Transposes +M2 (written C4 sounds B♭3). 3 valves lower tubing from 0 down to −6 semitones.",
    ),
    HornInF(
        id = "horn_f",
        label = "French Horn in F",
        shortLabel = "Horn F",
        mechanism = BrassMechanism.Valves,
        openFundamentalConcertMidi = 29, // F1 -> Partial 4 = F3 (53 concert / C4 60 written)
        writtenMinusConcertSemitones = 7,
        summary = "Transposes +P5 (written C4 sounds F3). Plays high into partials 4–12 with close spacing.",
    ),
    TenorTrombone(
        id = "trombone",
        label = "Tenor Trombone",
        shortLabel = "Trombone",
        mechanism = BrassMechanism.Slide,
        openFundamentalConcertMidi = 34, // Bb1 -> Partial 2 = Bb2 (46)
        writtenMinusConcertSemitones = 0,
        summary = "Concert-pitch bass-clef slide brass. 7 positions span Pos 1 (0st) to Pos 7 (−6st).",
    ),
    BassTubaBb(
        id = "tuba_bb",
        label = "BB♭ Contrabass Tuba",
        shortLabel = "BB♭ Tuba",
        mechanism = BrassMechanism.Valves,
        openFundamentalConcertMidi = 22, // Bb0 -> Partial 2 = Bb1 (34)
        writtenMinusConcertSemitones = 0,
        summary = "Non-transposing contrabass foundation. Long tubing makes 1+3 & 1+2+3 combinations sharply high without triggers.",
    ),
}

data class BrassTubeOption(
    val dropSemitones: Int, // 0 down to -6
    val valveOrPosLabel: String,
    val shortTag: String,
    val valveStates: List<Boolean>, // 3 valves: pressed or not (slide uses Pos index)
    val slidePosIndex: Int, // 1..7
    val additiveTubeSharpCents: Int,
    val tuningAdvice: String,
)

data class BrassOvertoneNode(
    val partial: Int,
    val harmonicOffsetSemitones: Int,
    val concertMidi: Int,
    val writtenMidi: Int,
    val concertLabel: String,
    val writtenLabel: String,
    val tubeOption: BrassTubeOption,
    val partialNaturalCents: Int,
    val totalCentBias: Int,
    val tuningNote: String,
)

data class BrassAcousticsQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Brass harmonic overtone series, valve combination pitch drop, and slide position solver.
 * Bounds generated MIDI pitches cleanly (`28..84`) and sequence length (`<= 16`).
 */
object BrassAcousticsEngine {

    const val MIN_BRASS_MIDI = 28
    const val MAX_BRASS_MIDI = 84
    const val MAX_SERIES_NOTES = 16

    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    // Exact partial offsets in equal-tempered semitones above fundamental & natural JI cent deviation:
    // P2: +12st (0¢), P3: +19st (+2¢), P4: +24st (0¢), P5: +28st (-14¢), P6: +31st (+2¢), P7: +34st (-31¢), P8: +36st (0¢)
    private val partialTable: List<Triple<Int, Int, Int>> = listOf(
        Triple(2, 12, 0),
        Triple(3, 19, 2),
        Triple(4, 24, 0),
        Triple(5, 28, -14),
        Triple(6, 31, 2),
        Triple(7, 34, -31),
        Triple(8, 36, 0),
    )

    val valveOptions: List<BrassTubeOption> = listOf(
        BrassTubeOption(0, "Open (0)", "Open", listOf(false, false, false), 1, 0, "Open bugle series; minimal mechanical sharpness."),
        BrassTubeOption(-1, "Valve 2 (−1st)", "2", listOf(false, true, false), 2, 0, "Half-step tubing slide aligns cleanly with open fundamental."),
        BrassTubeOption(-2, "Valve 1 (−2st)", "1", listOf(true, false, false), 3, 0, "Whole-step valve slide balanced for open bugle."),
        BrassTubeOption(-3, "Valves 1+2 (−3st)", "1+2", listOf(true, true, false), 4, 4, "Slight combined sharpness (+4¢); Valve 3 alternate runs flatter/warmer on some pitches."),
        BrassTubeOption(-4, "Valves 2+3 (−4st)", "2+3", listOf(false, true, true), 5, 7, "Mild sharpness (+7¢); center pitch slightly low by air or embouchure."),
        BrassTubeOption(-5, "Valves 1+3 (−5st)", "1+3", listOf(true, false, true), 6, 15, "Acoustically sharp (+15¢): kick out the 3rd-valve slide ring!"),
        BrassTubeOption(-6, "Valves 1+2+3 (−6st)", "1+2+3", listOf(true, true, true), 7, 26, "Very sharp (+26¢): extend 3rd & 1st trigger slides fully."),
    )

    val slideOptions: List<BrassTubeOption> = listOf(
        BrassTubeOption(0, "Pos 1 (Closed)", "Pos 1", emptyList(), 1, 0, "Inmost closed position (~0 cm extension); pure fundamental overtones."),
        BrassTubeOption(-1, "Pos 2 (−1st)", "Pos 2", emptyList(), 2, 0, "Slide out ~8 cm; matches natural half step with micro-adjust by ear."),
        BrassTubeOption(-2, "Pos 3 (−2st)", "Pos 3", emptyList(), 3, 0, "Slide out ~17 cm (just past bell rim on tenor trombone)."),
        BrassTubeOption(-3, "Pos 4 (−3st)", "Pos 4", emptyList(), 4, 0, "Slide out ~26 cm (rim aligns near crossbar); lip down slightly on Partial 5."),
        BrassTubeOption(-4, "Pos 5 (−4st)", "Pos 5", emptyList(), 5, 0, "Slide out ~36 cm; ideal alternate position for dark timbral legato."),
        BrassTubeOption(-5, "Pos 6 (−5st)", "Pos 6", emptyList(), 6, 0, "Slide out ~47 cm; classic flat-7th / triggerless low C3 & F4 alternate."),
        BrassTubeOption(-6, "Pos 7 (−6st)", "Pos 7", emptyList(), 7, 0, "Full extension ~59 cm; adjust outward on flat partials, zero inherent valve sharpness!"),
    )

    fun optionsForInstrument(inst: BrassInstrumentSpec): List<BrassTubeOption> =
        if (inst.mechanism == BrassMechanism.Slide) slideOptions else valveOptions

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${flatNames[safe % 12]}$oct"
    }

    fun buildActiveNode(
        inst: BrassInstrumentSpec,
        tubeOption: BrassTubeOption,
        partial: Int,
    ): BrassOvertoneNode {
        val row = partialTable.firstOrNull { it.first == partial } ?: partialTable[2] // default Partial 4
        val rawConcert = inst.openFundamentalConcertMidi + tubeOption.dropSemitones + row.second
        val safeConcert = rawConcert.coerceIn(MIN_BRASS_MIDI, MAX_BRASS_MIDI)
        val safeWritten = (safeConcert + inst.writtenMinusConcertSemitones).coerceIn(MIN_BRASS_MIDI, MAX_BRASS_MIDI + 7)
        val naturalCents = row.third
        val additive = if (inst.mechanism == BrassMechanism.Slide) 0 else tubeOption.additiveTubeSharpCents
        val netBias = naturalCents + additive

        val tuningNote = buildString {
            append("Partial ${row.first}: natural harmonic bias ")
            append(if (naturalCents >= 0) "+${naturalCents}¢" else "${naturalCents}¢")
            append(". ")
            append(tubeOption.tuningAdvice)
        }

        return BrassOvertoneNode(
            partial = row.first,
            harmonicOffsetSemitones = row.second,
            concertMidi = safeConcert,
            writtenMidi = safeWritten,
            concertLabel = noteLabel(safeConcert),
            writtenLabel = noteLabel(safeWritten),
            tubeOption = tubeOption,
            partialNaturalCents = naturalCents,
            totalCentBias = netBias,
            tuningNote = tuningNote,
        )
    }

    fun buildTubeSeries(
        inst: BrassInstrumentSpec,
        tubeOption: BrassTubeOption,
    ): List<BrassOvertoneNode> =
        partialTable.map { (p, _, _) -> buildActiveNode(inst, tubeOption, p) }.take(MAX_SERIES_NOTES)

    fun findAlternateCombinations(
        inst: BrassInstrumentSpec,
        targetConcertMidi: Int,
    ): List<BrassOvertoneNode> {
        val opts = optionsForInstrument(inst)
        val matches = mutableListOf<BrassOvertoneNode>()
        for (opt in opts) {
            for ((p, _, _) in partialTable) {
                val node = buildActiveNode(inst, opt, p)
                if (node.concertMidi == targetConcertMidi) {
                    matches.add(node)
                }
            }
        }
        return matches.sortedBy { abs(it.totalCentBias) }.distinctBy { "${it.tubeOption.shortTag}-${it.partial}" }
    }

    fun availablePartials(): List<Int> = partialTable.map { it.first }

    val quizQuestions: List<BrassAcousticsQuizQuestion> = listOf(
        BrassAcousticsQuizQuestion(
            prompt = "How many semitones do Valves 2, 1, and 3 lower the pitch individually on a standard 3-valve brass instrument?",
            options = listOf(
                "Valve 2 = −1st (half step), Valve 1 = −2st (whole step), Valve 3 = −3st (minor 3rd)",
                "Valve 2 = −2st, Valve 1 = −1st, Valve 3 = −5st",
                "Each valve lowers pitch by exactly one octave",
                "Valves raise the pitch above the open fundamental",
            ),
            correctIndex = 0,
            explanation = "Valve 2 drops pitch a half step, Valve 1 a whole step, and Valve 3 (approx. 1.5 steps) matches a minor 3rd—allowing combinations from 0 down to −6 semitones.",
        ),
        BrassAcousticsQuizQuestion(
            prompt = "Why do brass players kick out the 3rd-valve trigger slide when fingering 1+3 (−5st) or 1+2+3 (−6st)?",
            options = listOf(
                "Fixed valve tubing added onto an already longer horn runs acoustically too short (~+15¢ to +26¢ sharp), so extending the slide restores true pitch",
                "To make the bell warmer so frost does not form",
                "Because Valves 1 and 3 mute the sound completely unless opened",
                "To double the pitch an octave higher",
            ),
            correctIndex = 0,
            explanation = "Each valve slide is cut as a fraction of the open horn length; once Valve 1 lowers the horn, Valve 3 needs proportionally longer tubing than its open-horn cut provides.",
        ),
        BrassAcousticsQuizQuestion(
            prompt = "Which harmonic overtone partial in the natural brass series is famously flat by about −31 cents relative to Equal Temperament?",
            options = listOf(
                "The 7th partial (natural minor 7th above the fundamental)",
                "The 4th partial (double octave)",
                "The 8th partial (triple octave)",
                "The 2nd partial (first octave)",
            ),
            correctIndex = 0,
            explanation = "Frequency ratio 7:4 is 968.8¢ instead of 1000¢ (−31.2¢ flat). Trombonists pull Slide Position inward slightly when playing 7th-partial pitches!",
        ),
        BrassAcousticsQuizQuestion(
            prompt = "A French Horn in F reads written C4 (middle C) with Open valves (Partial 4). Which concert pitch sounds?",
            options = listOf(
                "F3 (a perfect 5th below written C4)",
                "G4 (a perfect 5th above written C4)",
                "B♭3 (a major 2nd below written C4)",
                "C4 (no transposition)",
            ),
            correctIndex = 0,
            explanation = "Horn in F sounds a Perfect 5th (−7 semitones) lower than written, so written C4 produces concert F3 on the 4th harmonic partial of an F1 fundamental horn.",
        ),
        BrassAcousticsQuizQuestion(
            prompt = "On B♭ Trumpet, written G4 is Open Partial 3 (concert F4). Which valve combination plays written D4 (concert C4) cleanly from that partial?",
            options = listOf(
                "Valves 1+3 (−5 semitones down from written G4 = written D4, concert C4)",
                "Open Valves (0)",
                "Valve 2 only (−1 semitone = F♯4)",
                "Valve 1 only (−2 semitones = F4)",
            ),
            correctIndex = 0,
            explanation = "Partial 3 on B♭ Trumpet is written G4 (concert F4). Depressing Valves 1+3 lowers tubing 5 semitones to written D4 (concert C4) while requiring 3rd-slide extension.",
        ),
        BrassAcousticsQuizQuestion(
            prompt = "What total chromatic interval spans Tenor Trombone Slide Position 1 (Closed) down to Position 7 (Full Extension)?",
            options = listOf(
                "6 semitones (a tritone), bridging the gap between Partial 2 (B♭2) and Partial 3 (F3 → E2/B2)",
                "12 semitones (a full octave)",
                "3 semitones (a minor third)",
                "2 semitones (a whole tone)",
            ),
            correctIndex = 0,
            explanation = "The 7 trombone slide positions lower each open partial chromatically by 0, −1, −2, −3, −4, −5, and −6 semitones—filling the entire P5 gap between partials 2 and 3 (except B1 without F-attachment).",
        ),
    )
}
