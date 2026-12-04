package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

enum class SightReadingGrade(
    val id: String,
    val label: String,
    val maxLeapScaleSteps: Int,
    val noteCount: Int,
) {
    Grade1("g1", "Grade 1", maxLeapScaleSteps = 2, noteCount = 16),
    Grade2("g2", "Grade 2", maxLeapScaleSteps = 3, noteCount = 24),
    Grade3("g3", "Grade 3", maxLeapScaleSteps = 4, noteCount = 32),
}

data class SightReadingKeyOption(
    val id: String,
    val label: String,
    val rootMidiOct4: Int,
    val preferFlats: Boolean,
    val scaleIntervals: List<Int>,
)

data class SightReadingEtude(
    val id: String,
    val title: String,
    val clefMode: StaffClefMode,
    val keyOption: SightReadingKeyOption,
    val grade: SightReadingGrade,
    val targetMidis: List<Int>,
    val seed: Long,
)

object SightReadingEtudeEngine {

    private val majorIntervals = listOf(0, 2, 4, 5, 7, 9, 11)

    val keyOptions: List<SightReadingKeyOption> = listOf(
        SightReadingKeyOption("C", "C Major", rootMidiOct4 = 60, preferFlats = false, scaleIntervals = majorIntervals),
        SightReadingKeyOption("G", "G Major", rootMidiOct4 = 67, preferFlats = false, scaleIntervals = majorIntervals),
        SightReadingKeyOption("D", "D Major", rootMidiOct4 = 62, preferFlats = false, scaleIntervals = majorIntervals),
        SightReadingKeyOption("F", "F Major", rootMidiOct4 = 65, preferFlats = true, scaleIntervals = majorIntervals),
        SightReadingKeyOption("Bb", "B♭ Major", rootMidiOct4 = 70, preferFlats = true, scaleIntervals = majorIntervals),
    )

    fun keyOptionById(id: String): SightReadingKeyOption {
        val clean = id.trim()
        return keyOptions.firstOrNull { it.id.equals(clean, ignoreCase = true) } ?: keyOptions.first()
    }

    fun rangeForClef(clefMode: StaffClefMode): IntRange = when (clefMode) {
        StaffClefMode.Treble -> 60..76
        StaffClefMode.Bass -> 43..60
        StaffClefMode.Alto -> 53..69
        StaffClefMode.Tenor -> 50..67
        StaffClefMode.GrandStaff -> 48..74
    }

    fun generateEtude(
        clefMode: StaffClefMode,
        keyId: String,
        grade: SightReadingGrade,
        seed: Long = 1L,
    ): SightReadingEtude {
        val key = keyOptionById(keyId)
        val range = rangeForClef(clefMode)
        val tonicPc = ((key.rootMidiOct4 % 12) + 12) % 12
        val pitchClasses = key.scaleIntervals.map { ((tonicPc + it) % 12 + 12) % 12 }.toSet()
        val scaleMidis = (range.first..range.last).filter { (((it % 12) + 12) % 12) in pitchClasses }
        val tonicIndices = scaleMidis.indices.filter { (((scaleMidis[it] % 12) + 12) % 12) == tonicPc }
        val startIdx = tonicIndices.minByOrNull { abs(it - scaleMidis.size / 2) } ?: (scaleMidis.size / 2)

        val rng = Random(seed * 31_337L + clefMode.ordinal * 97L + grade.ordinal * 13L + key.rootMidiOct4)
        val count = grade.noteCount.coerceIn(8, 32)
        val chosen = ArrayList<Int>(count)
        var cursorIdx = startIdx
        chosen.add(scaleMidis[cursorIdx])

        for (i in 1 until count - 1) {
            val isCadenceApproach = (i == count - 2)
            if (isCadenceApproach) {
                val endTonicIdx = tonicIndices.minByOrNull { abs(it - cursorIdx) } ?: startIdx
                val step = when {
                    endTonicIdx > cursorIdx -> 1
                    endTonicIdx < cursorIdx -> -1
                    else -> 1
                }
                cursorIdx = (cursorIdx + step).coerceIn(0, scaleMidis.lastIndex)
            } else {
                val minIdx = (cursorIdx - grade.maxLeapScaleSteps).coerceAtLeast(0)
                val maxIdx = (cursorIdx + grade.maxLeapScaleSteps).coerceAtMost(scaleMidis.lastIndex)
                val candidateIndices = (minIdx..maxIdx).filter { idx ->
                    idx != cursorIdx && (grade != SightReadingGrade.Grade1 || abs(idx - cursorIdx) <= 2)
                }
                cursorIdx = if (candidateIndices.isEmpty()) {
                    startIdx
                } else {
                    candidateIndices[rng.nextInt(candidateIndices.size)]
                }
            }
            chosen.add(scaleMidis[cursorIdx])
        }

        val finalTonicIdx = tonicIndices.minByOrNull { abs(it - cursorIdx) } ?: startIdx
        chosen.add(scaleMidis[finalTonicIdx])

        val safeSeed = seed.coerceAtLeast(1L)
        return SightReadingEtude(
            id = "etude_${clefMode.id}_${key.id}_${grade.id}_$safeSeed",
            title = "${key.label} • ${clefMode.shortLabel} (${grade.label})",
            clefMode = clefMode,
            keyOption = key,
            grade = grade,
            targetMidis = chosen,
            seed = safeSeed,
        )
    }

    fun pitchClassMatches(enteredNoteId: String, targetMidi: Int): Boolean {
        val enteredMidi = MelodicDictationEngine.safeNoteIdToMidi(enteredNoteId) ?: return false
        val enteredPc = ((enteredMidi % 12) + 12) % 12
        val targetPc = ((targetMidi % 12) + 12) % 12
        return enteredPc == targetPc
    }

    fun accuracyPercent(hits: Int, attempts: Int): Int {
        if (attempts <= 0) return 100
        return ((hits.coerceAtLeast(0).toDouble() / attempts.coerceAtLeast(1).toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }
}
