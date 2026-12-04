package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Ornament-Aware Sight-Singing & Hindustani Riyaz Intonation Grader.
 * Scores sustained-pitch accuracy while tolerating short expressive meend / andolan / gamak glide runs.
 */

data class RiyazContourGrade(
    val stabilityPercent: Int,
    val meanSustainedErrorCents: Int,
    val toleratedOrnamentFrames: Int,
    val sustainedFrameCount: Int,
    val feedbackLine: String,
    val parityToken: String,
)

object RiyazSightSingingGraderEngine {

    const val ORNAMENT_EXCURSION_CENTS = 35
    const val MAX_ORNAMENT_RUN_FRAMES = 3

    fun gradeContour(centOffsets: List<Int>): RiyazContourGrade {
        if (centOffsets.isEmpty()) {
            return RiyazContourGrade(0, 0, 0, 0, "No pitch frames supplied", "Riyaz-0pct-0c-Meend0")
        }
        val ornamentMask = BooleanArray(centOffsets.size)
        var i = 0
        while (i < centOffsets.size) {
            val absVal = if (centOffsets[i] < 0) -centOffsets[i] else centOffsets[i]
            if (absVal > ORNAMENT_EXCURSION_CENTS) {
                var j = i
                while (j < centOffsets.size) {
                    val a = if (centOffsets[j] < 0) -centOffsets[j] else centOffsets[j]
                    if (a <= ORNAMENT_EXCURSION_CENTS) break
                    j += 1
                }
                val runLen = j - i
                if (runLen <= MAX_ORNAMENT_RUN_FRAMES) {
                    for (k in i until j) ornamentMask[k] = true
                }
                i = j
            } else {
                i += 1
            }
        }

        var ornamentFrames = 0
        var sustainedCount = 0
        var sumAbsErr = 0
        for (idx in centOffsets.indices) {
            if (ornamentMask[idx]) {
                ornamentFrames += 1
            } else {
                sustainedCount += 1
                val v = centOffsets[idx]
                sumAbsErr += if (v < 0) -v else v
            }
        }
        val meanErr = if (sustainedCount > 0) sumAbsErr / sustainedCount else 0
        val stability = (100 - meanErr).coerceIn(0, 100)
        val feedback = "Sustained stability $stability% (${meanErr}c avg) • $ornamentFrames meend/gamak glide frame(s) tolerated"
        return RiyazContourGrade(
            stabilityPercent = stability,
            meanSustainedErrorCents = meanErr,
            toleratedOrnamentFrames = ornamentFrames,
            sustainedFrameCount = sustainedCount,
            feedbackLine = feedback,
            parityToken = "Riyaz-${stability}pct-${meanErr}c-Meend$ornamentFrames",
        )
    }
}
