package au.curatedtech.musictheorymaster.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import au.curatedtech.musictheorymaster.model.StaffClefMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ProgressRepositoryTest {

    private lateinit var tempFile: File
    private lateinit var scope: CoroutineScope
    private lateinit var repository: ProgressRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        tempFile = File(context.cacheDir, "test_progress_${UUID.randomUUID()}.preferences_pb")
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val testDataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { tempFile },
        )
        repository = ProgressRepository(
            context = context,
            todayProvider = { LocalDate.of(2026, 12, 2) },
            dataStore = testDataStore,
        )
    }

    @After
    fun tearDown() {
        scope.cancel()
        if (tempFile.exists()) {
            tempFile.delete()
        }
    }

    @Test
    fun recordRhythmDrillResultPersistsTwoBarUnlocksAndPeakComboAcrossRuns() = runBlocking {
        val initial = repository.progressFlow.first()
        assertEquals(0, initial.bestRhythmAccuracy)
        assertEquals(0, initial.bestRhythmCombo)
        assertTrue(initial.completedTwoBarIds.isEmpty())

        repository.recordRhythmDrillResult(
            accuracyPercent = 75,
            xpGain = 17,
            isDictation = false,
            comboStreak = 0,
            completedTwoBarId = "rhythm_4_4_2bar_phrase",
        )
        val afterBelowThreshold = repository.progressFlow.first()
        assertEquals(75, afterBelowThreshold.bestRhythmAccuracy)
        assertEquals(1, afterBelowThreshold.rhythmDrillsCompleted)
        assertEquals(0, afterBelowThreshold.bestDictationAccuracy)
        assertEquals(0, afterBelowThreshold.bestRhythmCombo)
        assertTrue(afterBelowThreshold.completedTwoBarIds.isEmpty())

        repository.recordRhythmDrillResult(
            accuracyPercent = 90,
            xpGain = 25,
            isDictation = false,
            comboStreak = 3,
            completedTwoBarId = "rhythm_4_4_2bar_phrase",
        )
        repository.recordRhythmDrillResult(
            accuracyPercent = 86,
            xpGain = 53,
            isDictation = true,
            comboStreak = 4,
            completedTwoBarId = "rhythm_6_8_2bar_jig",
        )
        repository.recordRhythmDrillResult(
            accuracyPercent = 62,
            xpGain = 12,
            isDictation = true,
            comboStreak = 0,
            completedTwoBarId = "rhythm_4_4_quarters",
        )

        val finalState = repository.progressFlow.first()
        assertEquals(90, finalState.bestRhythmAccuracy)
        assertEquals(86, finalState.bestDictationAccuracy)
        assertEquals(4, finalState.bestRhythmCombo)
        assertEquals(4, finalState.rhythmDrillsCompleted)
        assertEquals(
            setOf("rhythm_4_4_2bar_phrase", "rhythm_6_8_2bar_jig"),
            finalState.completedTwoBarIds,
        )
    }

    @Test
    fun recordRhythmDrillResultAccumulatesAllFiveTwoBarChallengesInDataStore() = runBlocking {
        RhythmDrillCatalog.twoBarChallenges.forEachIndexed { idx, challenge ->
            repository.recordRhythmDrillResult(
                accuracyPercent = 95,
                xpGain = 35,
                isDictation = idx % 2 == 0,
                comboStreak = idx + 1,
                completedTwoBarId = challenge.id,
            )
        }

        val state = repository.progressFlow.first()
        assertEquals(5, state.rhythmDrillsCompleted)
        assertEquals(5, state.bestRhythmCombo)
        assertEquals(95, state.bestRhythmAccuracy)
        assertEquals(95, state.bestDictationAccuracy)
        assertEquals(
            RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet(),
            state.completedTwoBarIds,
        )
        val milestone = RhythmDrillCatalog.twoBarMilestoneProgress(state.completedTwoBarIds)
        assertEquals(5, milestone.completedCount)
        assertEquals(4, milestone.masteredMeters.size)
    }

    @Test
    fun clefLearnerPrefsWeakSpotsAndBackupImportExportPersistAndRecoverCleanly() = runBlocking {
        repository.setStaffClefMode(StaffClefMode.GrandStaff)
        repository.setLearnerName("  Ada\nReed  ")
        repository.setKeyLabelMode(KeyLabelMode.Hidden)
        repository.recordWeakSpotOutcome(
            itemKey = "note_bass_F3",
            category = WeakSpotCategory.Note,
            label = "Bass F3",
            correct = false,
        )

        val populated = repository.progressFlow.first()
        assertEquals(StaffClefMode.GrandStaff, populated.staffClefMode)
        assertEquals("AdaReed", populated.learnerName)
        assertEquals(KeyLabelMode.Hidden, populated.keyLabelMode)
        assertEquals(1, populated.dueWeakSpots.size)

        val backupJson = repository.exportProgressJson()
        repository.resetAllProgress()
        val afterReset = repository.progressFlow.first()
        assertEquals(StaffClefMode.Treble, afterReset.staffClefMode)
        assertEquals("", afterReset.learnerName)
        assertTrue(afterReset.weakSpotRecords.isEmpty())

        // Corrupt JSON import must fail without mutating DataStore
        val badImport = repository.importProgressJson("{\"appId\":\"evil\",\"schemaVersion\":1}")
        assertTrue(badImport is BackupImportResult.Failure)

        // Valid JSON import restores full state
        val goodImport = repository.importProgressJson(backupJson)
        assertTrue(goodImport is BackupImportResult.Success)
        val restored = repository.progressFlow.first()
        assertEquals(StaffClefMode.GrandStaff, restored.staffClefMode)
        assertEquals("AdaReed", restored.learnerName)
        assertEquals(KeyLabelMode.Hidden, restored.keyLabelMode)
        assertEquals(1, restored.dueWeakSpots.size)
    }
}
