package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveMasteryEngineTest {

    @Test
    fun prioritizesWeakestDomainsAndBuildsDistinct10QuestionMix() {
        val progress = UserProgress(
            completedLessonIds = setOf("unit_1_staff", "unit_5_key_signatures"),
            bestSpeedAccuracy = 92,
            bestRhythmAccuracy = 88,
            weakSpotRecords = listOf(
                WeakSpotRecord(
                    itemKey = "cadence_deceptive",
                    category = WeakSpotCategory.Cadence,
                    label = "Deceptive V-vi",
                    attempts = 8,
                    misses = 6,
                    consecutiveCorrect = 0,
                    lastSeenEpochDay = 20_500L,
                ),
                WeakSpotRecord(
                    itemKey = "cadence_half",
                    category = WeakSpotCategory.Cadence,
                    label = "Half Cadence",
                    attempts = 6,
                    misses = 4,
                    consecutiveCorrect = 0,
                    lastSeenEpochDay = 20_500L,
                ),
            ),
            bestExamScores = mapOf(1 to 91),
        )

        val tiles = AdaptiveMasteryEngine.computeMasteryTiles(progress)
        assertEquals(MasteryDomain.entries.size, tiles.size)
        val cadenceTile = tiles.first { it.domain == MasteryDomain.Cadences }
        assertEquals(MasteryTier.NeedsFocus, cadenceTile.tier)
        assertEquals(2, cadenceTile.dueWeakCount)

        val mix = AdaptiveMasteryEngine.buildSmartDailyMix(progress, questionCount = 10, seed = 42L)
        assertEquals(10, mix.size)
        assertEquals(10, mix.map { it.id }.toSet().size)
        assertEquals(MasteryDomain.Cadences, mix.first().domain)
    }

    @Test
    fun clampsOutOfRangeScoresAndQuestionCountsSafely() {
        val crazy = UserProgress(
            completedLessonIds = emptySet(),
            earCorrect = 500,
            earTotal = 10,
            bestSpeedAccuracy = 999,
            bestRhythmAccuracy = -50,
            bestExamScores = mapOf(8 to 140),
        )
        val tiles = AdaptiveMasteryEngine.computeMasteryTiles(crazy)
        assertTrue(tiles.all { it.scorePercent in 0..100 })
        assertEquals(10, AdaptiveMasteryEngine.buildSmartDailyMix(crazy, questionCount = 500).size)
        assertEquals(1, AdaptiveMasteryEngine.buildSmartDailyMix(crazy, questionCount = -5).size)
    }
}
