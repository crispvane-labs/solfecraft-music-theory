package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog

data class RhythmProgressSnapshot(
    val bestRhythmAccuracy: Int = 0,
    val rhythmDrillsCompleted: Int = 0,
    val bestDictationAccuracy: Int = 0,
    val bestRhythmCombo: Int = 0,
    val completedTwoBarIds: Set<String> = emptySet(),
)

object RhythmProgressTracker {

    const val TWO_BAR_MASTERY_THRESHOLD = 80

    fun recordDrillResult(
        snapshot: RhythmProgressSnapshot,
        accuracyPercent: Int,
        isDictation: Boolean = false,
        comboStreak: Int = 0,
        completedTwoBarId: String? = null,
    ): RhythmProgressSnapshot {
        val validAcc = accuracyPercent.coerceIn(0, 100)
        val validCombo = comboStreak.coerceAtLeast(0)
        val unlockedTwoBarIds = if (
            completedTwoBarId != null &&
            validAcc >= TWO_BAR_MASTERY_THRESHOLD &&
            RhythmDrillCatalog.isTwoBarChallenge(completedTwoBarId)
        ) {
            snapshot.completedTwoBarIds + completedTwoBarId
        } else {
            snapshot.completedTwoBarIds
        }
        return RhythmProgressSnapshot(
            bestRhythmAccuracy = maxOf(snapshot.bestRhythmAccuracy.coerceIn(0, 100), validAcc),
            rhythmDrillsCompleted = snapshot.rhythmDrillsCompleted.coerceAtLeast(0) + 1,
            bestDictationAccuracy = if (isDictation) {
                maxOf(snapshot.bestDictationAccuracy.coerceIn(0, 100), validAcc)
            } else {
                snapshot.bestDictationAccuracy.coerceIn(0, 100)
            },
            bestRhythmCombo = maxOf(snapshot.bestRhythmCombo.coerceAtLeast(0), validCombo),
            completedTwoBarIds = unlockedTwoBarIds,
        )
    }
}
