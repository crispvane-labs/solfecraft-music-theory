package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin ABRSM Online Grades 1-5 Simulator & Grade 5 -> Grade 6 Bridge Coach.
 * Zero android.* dependencies and 100% original pedagogical exercises.
 */

enum class AbrsmTier(val label: String, val minMark: Int) {
    Distinction("Distinction", 65),
    Merit("Merit", 60),
    Pass("Pass", 50),
    BelowPass("Below Pass", 0),
}

data class AbrsmScoreOutcome(
    val scoreOutOf75: Int,
    val tier: AbrsmTier,
    val passedGrade5Gate: Boolean,
    val summary: String,
)

enum class BridgeClefType(val label: String, val middleCLine: Int, val summary: String) {
    Alto("Alto C-Clef", 3, "Middle C (C4) sits on line 3 (center line)"),
    Tenor("Tenor C-Clef", 4, "Middle C (C4) sits on line 4 (second from top)"),
}

data class DiatonicIntervalResult(
    val fromNote: String,
    val toNote: String,
    val genericSize: Int,
    val semitones: Int,
    val quality: String,
    val shortName: String,
    val fullName: String,
    val explanation: String,
)

data class AbrsmBridgeQuestion(
    val id: String,
    val grade: Int,
    val clef: BridgeClefType,
    val prompt: String,
    val options: List<String>,
    val correctOption: String,
    val bridgeTip: String,
    val midiCue: List<Int>,
)

object AbrsmExamBridgeEngine {
    const val MAX_MARK = 75

    val britishTermsMap: Map<String, String> = linkedMapOf(
        "whole" to "semibreve",
        "half" to "minim",
        "quarter" to "crotchet",
        "eighth" to "quaver",
        "sixteenth" to "semiquaver",
        "measure" to "bar",
        "whole step" to "tone",
        "half step" to "semitone",
    )

    val grade5To6BridgeSteps: List<AbrsmBridgeQuestion> = listOf(
        AbrsmBridgeQuestion(
            id = "abrsm_alto_middle_c",
            grade = 5,
            clef = BridgeClefType.Alto,
            prompt = "In Alto clef, which staff line anchors Middle C (C4) before reading outer voices?",
            options = listOf("Line 1", "Line 2", "Line 3 (Center)", "Line 4"),
            correctOption = "Line 3 (Center)",
            bridgeTip = "Viola & Grade 5 bridge: count diatonic steps outward from C4 on line 3.",
            midiCue = listOf(60, 62, 64, 65),
        ),
        AbrsmBridgeQuestion(
            id = "abrsm_tenor_clef_anchor",
            grade = 5,
            clef = BridgeClefType.Tenor,
            prompt = "In Tenor clef (used for Grade 5-6 bassoon/cello upper lines), where is Middle C (C4)?",
            options = listOf("Line 2", "Line 3", "Line 4", "Space 3"),
            correctOption = "Line 4",
            bridgeTip = "Tenor clef places C4 on line 4 so upper register passages need fewer ledger lines.",
            midiCue = listOf(60, 59, 57, 55),
        ),
        AbrsmBridgeQuestion(
            id = "abrsm_g5_to_g6_figured_64",
            grade = 6,
            clef = BridgeClefType.Alto,
            prompt = "Grade 6 Bridge: In ABRSM cadential 6/4 (Ic -> V), which bass note is doubled?",
            options = listOf("The third above bass", "The fifth (bass note)", "The leading note", "Neither outer voice"),
            correctOption = "The fifth (bass note)",
            bridgeTip = "ABRSM Grade 6 transitions Roman Ia/Ib/Ic to figured bass 5/3, 6/3, 6/4: double the bass in Ic.",
            midiCue = listOf(55, 60, 64, 67),
        ),
    )

    private val letterOrder = mapOf('C' to 0, 'D' to 1, 'E' to 2, 'F' to 3, 'G' to 4, 'A' to 5, 'B' to 6)
    private val basePitchClass = intArrayOf(0, 2, 4, 5, 7, 9, 11)
    private val majorSimpleSemitones = intArrayOf(0, 0, 2, 4, 5, 7, 9, 11)
    private val intervalWords = mapOf(1 to "unison", 2 to "2nd", 3 to "3rd", 4 to "4th", 5 to "5th", 6 to "6th", 7 to "7th", 8 to "octave")

    fun evaluateScore(rawScore: Int): AbrsmScoreOutcome {
        val score = rawScore.coerceIn(0, MAX_MARK)
        val tier = when {
            score >= AbrsmTier.Distinction.minMark -> AbrsmTier.Distinction
            score >= AbrsmTier.Merit.minMark -> AbrsmTier.Merit
            score >= AbrsmTier.Pass.minMark -> AbrsmTier.Pass
            else -> AbrsmTier.BelowPass
        }
        return AbrsmScoreOutcome(
            scoreOutOf75 = score,
            tier = tier,
            passedGrade5Gate = score >= AbrsmTier.Pass.minMark,
            summary = "$score/$MAX_MARK (${tier.label})",
        )
    }

    fun britishTermFor(usTerm: String): String = britishTermsMap[usTerm.trim().lowercase()] ?: usTerm.trim()

    /**
     * Evaluates diatonic letter span BEFORE chromatic semitone width so enharmonic
     * intervals (e.g. A3->C#4 = M3 vs A3->Db4 = d4) are never conflated.
     */
    fun evaluateDiatonicInterval(fromNote: String, toNote: String): DiatonicIntervalResult {
        val a = parseSpelledNote(fromNote)
        val b = parseSpelledNote(toNote)
        require(b.midi >= a.midi && b.diatonicIndex >= a.diatonicIndex) {
            "Expected ascending or unison interval: $fromNote -> $toNote"
        }
        val letterSpan = b.diatonicIndex - a.diatonicIndex
        val generic = letterSpan + 1
        val semitones = b.midi - a.midi

        val octaves = (generic - 1) / 7
        val simple = ((generic - 1) % 7) + 1
        val expectedMajorOrPerf = majorSimpleSemitones[simple] + (octaves * 12)
        val diff = semitones - expectedMajorOrPerf
        val isPerfectClass = simple == 1 || simple == 4 || simple == 5

        val (qualityCode, qualityWord) = if (isPerfectClass) {
            when (diff) {
                0 -> "P" to "Perfect"
                -1 -> "d" to "Diminished"
                -2 -> "dd" to "Doubly Diminished"
                1 -> "A" to "Augmented"
                2 -> "AA" to "Doubly Augmented"
                else -> "?" to "Chromatic"
            }
        } else {
            when (diff) {
                0 -> "M" to "Major"
                -1 -> "m" to "Minor"
                -2 -> "d" to "Diminished"
                1 -> "A" to "Augmented"
                2 -> "AA" to "Doubly Augmented"
                else -> "?" to "Chromatic"
            }
        }

        val shortName = "$qualityCode$generic"
        val noun = intervalWords[generic] ?: "${generic}th"
        val fullName = "$qualityWord $noun"
        return DiatonicIntervalResult(
            fromNote = fromNote,
            toNote = toNote,
            genericSize = generic,
            semitones = semitones,
            quality = qualityWord,
            shortName = shortName,
            fullName = fullName,
            explanation = "$fromNote to $toNote spans $generic diatonic letters and $semitones semitones ($fullName).",
        )
    }

    private data class SpelledPitch(val diatonicIndex: Int, val midi: Int)

    private fun parseSpelledNote(token: String): SpelledPitch {
        val clean = token.trim().replace("♯", "#").replace("♭", "b").replace("♮", "")
        require(clean.length in 2..5) { "Invalid spelled note: $token" }
        val letterChar = clean[0].uppercaseChar()
        val letterIdx = letterOrder[letterChar] ?: error("Unknown note letter: $token")
        var idx = 1
        var alter = 0
        while (idx < clean.length && (clean[idx] == '#' || clean[idx] == 'b' || clean[idx] == 'x')) {
            alter += when (clean[idx]) {
                '#' -> 1
                'b' -> -1
                'x' -> 2
                else -> 0
            }
            idx++
        }
        val octave = clean.substring(idx).toIntOrNull()?.coerceIn(0, 8)
            ?: error("Missing octave in note: $token")
        val diatonicIndex = octave * 7 + letterIdx
        val midi = ((octave + 1) * 12) + basePitchClass[letterIdx] + alter
        return SpelledPitch(diatonicIndex = diatonicIndex, midi = midi)
    }
}
