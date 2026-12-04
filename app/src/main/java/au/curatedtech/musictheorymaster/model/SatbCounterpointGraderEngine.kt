package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Customizable Rule-Based SATB & Species Counterpoint Auto-Grader.
 * Supports configurable pedagogical rule toggles, detailed voice-pair diagnostics,
 * and per-voice solo MIDI extraction so learners hear exact outer/inner clashes.
 */

enum class SatbVoicePart(val label: String) {
    Soprano("Soprano"),
    Alto("Alto"),
    Tenor("Tenor"),
    Bass("Bass"),
}

data class SatbFourVoice(
    val bass: Int,
    val tenor: Int,
    val alto: Int,
    val soprano: Int,
    val isCadentialFinal: Boolean = false,
)

data class SatbRuleConfig(
    val checkParallelFifths: Boolean = true,
    val checkParallelOctaves: Boolean = true,
    val checkHiddenFifthsOctaves: Boolean = true,
    val checkLeadingToneResolution: Boolean = true,
    val checkChordalSeventhResolution: Boolean = true,
    val checkDoubling: Boolean = true,
    val allowRelaxedOpeningThirdsSixths: Boolean = false,
)

data class SatbRuleIssue(
    val code: String,
    val transitionIndex: Int,
    val description: String,
    val involvedVoices: Pair<SatbVoicePart, SatbVoicePart>?,
)

data class SatbGradeReport(
    val issues: List<SatbRuleIssue>,
    val summaryCode: String,
    val isClean: Boolean,
)

object SatbCounterpointGraderEngine {

    val faultyParallelChorale: List<SatbFourVoice> = listOf(
        SatbFourVoice(bass = 48, tenor = 55, alto = 64, soprano = 72),
        SatbFourVoice(bass = 50, tenor = 57, alto = 65, soprano = 74),
    )

    val cleanContrastingChorale: List<SatbFourVoice> = listOf(
        SatbFourVoice(bass = 48, tenor = 55, alto = 64, soprano = 72),
        SatbFourVoice(bass = 53, tenor = 57, alto = 65, soprano = 69),
    )

    fun extractSoloVoice(chords: List<SatbFourVoice>, voice: SatbVoicePart): List<Int> =
        chords.map { c ->
            when (voice) {
                SatbVoicePart.Soprano -> c.soprano
                SatbVoicePart.Alto -> c.alto
                SatbVoicePart.Tenor -> c.tenor
                SatbVoicePart.Bass -> c.bass
            }.coerceIn(21, 108)
        }

    fun gradeProgression(
        chords: List<SatbFourVoice>,
        config: SatbRuleConfig = SatbRuleConfig(),
    ): SatbGradeReport {
        if (chords.size < 2) {
            return SatbGradeReport(emptyList(), "CLEAN", true)
        }
        val issues = mutableListOf<SatbRuleIssue>()
        val voicePairs = listOf(
            SatbVoicePart.Bass to SatbVoicePart.Tenor,
            SatbVoicePart.Bass to SatbVoicePart.Alto,
            SatbVoicePart.Bass to SatbVoicePart.Soprano,
            SatbVoicePart.Tenor to SatbVoicePart.Alto,
            SatbVoicePart.Tenor to SatbVoicePart.Soprano,
            SatbVoicePart.Alto to SatbVoicePart.Soprano,
        )

        for (i in 0 until chords.lastIndex) {
            val prev = chords[i]
            val next = chords[i + 1]

            for ((vLow, vHigh) in voicePairs) {
                val pLow = voicePitch(prev, vLow)
                val pHigh = voicePitch(prev, vHigh)
                val nLow = voicePitch(next, vLow)
                val nHigh = voicePitch(next, vHigh)

                val dLow = nLow - pLow
                val dHigh = nHigh - pHigh
                val prevMod = (((pHigh - pLow) % 12) + 12) % 12
                val nextMod = (((nHigh - nLow) % 12) + 12) % 12
                val similarMotion = (dLow > 0 && dHigh > 0) || (dLow < 0 && dHigh < 0)

                if (config.checkParallelFifths && prevMod == 7 && nextMod == 7 && similarMotion) {
                    issues.add(
                        SatbRuleIssue(
                            code = "P5",
                            transitionIndex = i,
                            description = "Bar ${i + 1}→${i + 2}: Parallel 5th between ${vLow.label} and ${vHigh.label}.",
                            involvedVoices = vLow to vHigh,
                        ),
                    )
                }
                if (config.checkParallelOctaves && prevMod == 0 && nextMod == 0 && similarMotion) {
                    issues.add(
                        SatbRuleIssue(
                            code = "P8",
                            transitionIndex = i,
                            description = "Bar ${i + 1}→${i + 2}: Parallel octave/unison between ${vLow.label} and ${vHigh.label}.",
                            involvedVoices = vLow to vHigh,
                        ),
                    )
                }
                if (
                    config.checkHiddenFifthsOctaves &&
                    vLow == SatbVoicePart.Bass &&
                    vHigh == SatbVoicePart.Soprano &&
                    similarMotion &&
                    kotlin.math.abs(dHigh) > 2 &&
                    (nextMod == 7 || nextMod == 0) &&
                    prevMod != nextMod
                ) {
                    val code = if (nextMod == 7) "H5" else "H8"
                    issues.add(
                        SatbRuleIssue(
                            code = code,
                            transitionIndex = i,
                            description = "Bar ${i + 1}→${i + 2}: Direct/hidden $code in outer voices with soprano leap.",
                            involvedVoices = vLow to vHigh,
                        ),
                    )
                }
            }

            if (config.checkLeadingToneResolution) {
                if ((prev.soprano % 12) == 11 && (next.soprano % 12) == 7 && next.soprano < prev.soprano) {
                    issues.add(
                        SatbRuleIssue(
                            code = "LT",
                            transitionIndex = i,
                            description = "Soprano leading tone (B) should resolve upward to C.",
                            involvedVoices = SatbVoicePart.Soprano to SatbVoicePart.Bass,
                        ),
                    )
                }
            }

            if (config.checkChordalSeventhResolution) {
                val prevPcs = setOf(prev.bass % 12, prev.tenor % 12, prev.alto % 12, prev.soprano % 12)
                if (7 in prevPcs && 5 in prevPcs) {
                    listOf(SatbVoicePart.Alto, SatbVoicePart.Tenor, SatbVoicePart.Soprano).forEach { vp ->
                        val p = voicePitch(prev, vp)
                        val n = voicePitch(next, vp)
                        if ((p % 12) == 5 && n > p) {
                            issues.add(
                                SatbRuleIssue(
                                    code = "C7",
                                    transitionIndex = i,
                                    description = "${vp.label} chordal 7th (F) resolved upward instead of downward by step.",
                                    involvedVoices = vp to SatbVoicePart.Bass,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (config.checkDoubling && chords.isNotEmpty() && !config.allowRelaxedOpeningThirdsSixths) {
            val first = chords.first()
            val pcs = listOf(first.bass % 12, first.tenor % 12, first.alto % 12, first.soprano % 12)
            val hasFifthDup = pcs.count { it == 11 } >= 2
            if (hasFifthDup) {
                issues.add(
                    SatbRuleIssue(
                        code = "DBL",
                        transitionIndex = 0,
                        description = "Doubled leading tone detected in SATB voicing.",
                        involvedVoices = SatbVoicePart.Alto to SatbVoicePart.Soprano,
                    ),
                )
            }
        }

        val orderedCodes = listOf("P5", "P8", "H5", "H8", "LT", "C7", "DBL")
        val present = issues.map { it.code }.toSet()
        val summaryCode = if (present.isEmpty()) {
            "CLEAN"
        } else {
            orderedCodes.filter { it in present }.joinToString("+")
        }
        return SatbGradeReport(
            issues = issues,
            summaryCode = summaryCode,
            isClean = issues.isEmpty(),
        )
    }

    private fun voicePitch(chord: SatbFourVoice, voice: SatbVoicePart): Int = when (voice) {
        SatbVoicePart.Soprano -> chord.soprano
        SatbVoicePart.Alto -> chord.alto
        SatbVoicePart.Tenor -> chord.tenor
        SatbVoicePart.Bass -> chord.bass
    }
}
