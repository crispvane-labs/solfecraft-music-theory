package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

enum class ChromaticDegreeSpec(
    val id: String,
    val label: String,
    val solfege: String,
    val semitoneOffset: Int,
    val resolutionOffsetSt: Int,
    val tendencyHint: String,
) {
    RaFlat2("ra_b2", "♭2 • Ra", "Ra", 1, 0, "Phrygian / Neapolitan tendency tone; pulls strongly down a half step to Do (1)."),
    MeFlat3("me_b3", "♭3 • Me", "Me", 3, 2, "Minor/blues inflection in a major key; melts smoothly down to Re (2) or anchors minor 3rd."),
    FiSharp4("fi_s4", "♯4 • Fi", "Fi", 6, 7, "Lydian / V-of-V leading tone; pushes upward by half step into Sol (5)."),
    LeFlat6("le_b6", "♭6 • Le", "Le", 8, 7, "Borrowed minor/Phrygian submediant; melts down a half step to Sol (5)."),
    TeFlat7("te_b7", "♭7 • Te", "Te", 10, 9, "Mixolydian / V-of-IV seventh; gravitates smoothly down a half step to La (6)."),
}

enum class IntonationVerdict(val label: String) {
    Flat("Flat (-¢)"),
    InTune("In-Tune (0¢)"),
    Sharp("Sharp (+¢)"),
}

data class ChromaticSolfegePrompt(
    val index: Int,
    val keyLabel: String,
    val tonicMidi: Int,
    val targetDegree: ChromaticDegreeSpec,
    val cadenceAndPromptMidi: List<List<Int>>,
    val resolutionMidi: List<List<Int>>,
)

data class IntonationBeatsPrompt(
    val index: Int,
    val noteLabel: String,
    val refHz: Double,
    val centsDeviation: Int,
    val targetHz: Double,
    val beatFrequencyHz: Double,
    val expectedVerdict: IntonationVerdict,
    val explanation: String,
)

object ChromaticIntonationEngine {

    const val MIN_HZ = 55.0
    const val MAX_HZ = 4186.0
    const val MAX_CENTS = 50

    fun centsToFrequency(baseHz: Double, cents: Int): Double {
        val safeBase = if (baseHz.isFinite()) baseHz.coerceIn(MIN_HZ, MAX_HZ) else 440.0
        val safeCents = cents.coerceIn(-MAX_CENTS, MAX_CENTS)
        val raw = safeBase * 2.0.pow(safeCents / 1200.0)
        return if (raw.isFinite()) raw.coerceIn(MIN_HZ, MAX_HZ) else safeBase
    }

    fun beatFrequencyHz(freqA: Double, freqB: Double): Double {
        if (!freqA.isFinite() || !freqB.isFinite()) return 0.0
        return abs(freqA - freqB).coerceIn(0.0, MAX_HZ)
    }

    fun verdictForCents(cents: Int): IntonationVerdict = when {
        cents <= -5 -> IntonationVerdict.Flat
        cents >= 5 -> IntonationVerdict.Sharp
        else -> IntonationVerdict.InTune
    }

    val chromaticDeck: List<ChromaticSolfegePrompt> by lazy {
        val keySeeds = listOf(
            "C Major" to 60,
            "G Major" to 55,
            "F Major" to 65,
            "D Major" to 62,
            "B♭ Major" to 58,
        )
        val degrees = listOf(
            ChromaticDegreeSpec.FiSharp4,
            ChromaticDegreeSpec.LeFlat6,
            ChromaticDegreeSpec.TeFlat7,
            ChromaticDegreeSpec.RaFlat2,
            ChromaticDegreeSpec.MeFlat3,
            ChromaticDegreeSpec.LeFlat6,
            ChromaticDegreeSpec.FiSharp4,
            ChromaticDegreeSpec.RaFlat2,
            ChromaticDegreeSpec.TeFlat7,
            ChromaticDegreeSpec.MeFlat3,
        )
        degrees.mapIndexed { idx, deg ->
            val (keyLbl, tonic) = keySeeds[idx % keySeeds.size]
            val cadence = listOf(
                listOf(tonic, tonic + 4, tonic + 7),
                listOf(tonic + 5, tonic + 9, tonic + 12),
                listOf(tonic + 7, tonic + 11, tonic + 14),
                listOf(tonic, tonic + 4, tonic + 7),
            )
            val targetMidi = (tonic + deg.semitoneOffset).coerceIn(48, 84)
            val resolveMidi = (tonic + deg.resolutionOffsetSt).coerceIn(48, 84)
            ChromaticSolfegePrompt(
                index = idx,
                keyLabel = keyLbl,
                tonicMidi = tonic,
                targetDegree = deg,
                cadenceAndPromptMidi = cadence + listOf(listOf(targetMidi)),
                resolutionMidi = listOf(listOf(targetMidi), listOf(resolveMidi)),
            )
        }
    }

    val intonationDeck: List<IntonationBeatsPrompt> by lazy {
        val refNotes = listOf(
            "A4 (440 Hz)" to 440.0,
            "E4 (329.6 Hz)" to 329.63,
            "G4 (392.0 Hz)" to 392.00,
            "C4 (261.6 Hz)" to 261.63,
        )
        val centOffsets = listOf(-28, 0, +24, -15, +32, 0, -10, +14, -22, 0)
        centOffsets.mapIndexed { idx, cents ->
            val (lbl, baseHz) = refNotes[idx % refNotes.size]
            val targetHz = centsToFrequency(baseHz, cents)
            val beatHz = (beatFrequencyHz(baseHz, targetHz) * 10.0).roundToInt() / 10.0
            val verdict = verdictForCents(cents)
            val detail = when (verdict) {
                IntonationVerdict.InTune -> "Pure unison (${baseHz} Hz): 0.0 Hz acoustic beating — zero phase shimmer."
                IntonationVerdict.Flat -> "${cents} cents flat (|f₁ − f₂| = $beatHz Hz): hear the steady wah-wah pulse below reference."
                IntonationVerdict.Sharp -> "+$cents cents sharp (|f₁ − f₂| = $beatHz Hz): bright tension pulsing above reference."
            }
            IntonationBeatsPrompt(
                index = idx,
                noteLabel = lbl,
                refHz = baseHz,
                centsDeviation = cents,
                targetHz = targetHz,
                beatFrequencyHz = beatHz,
                expectedVerdict = verdict,
                explanation = detail,
            )
        }
    }
}
