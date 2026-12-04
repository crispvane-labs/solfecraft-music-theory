package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.StaffClefMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class ProgressBackupCodecTest {

    @Test
    fun roundTripsFullUserProgressIncludingWeakSpotsAndPreferences() {
        val sampleWeakSpots = WeakSpotTracker.recordOutcome(
            records = emptyList(),
            itemKey = "cadence_deceptive",
            category = WeakSpotCategory.Cadence,
            label = "Deceptive Cadence",
            correct = false,
            todayEpochDay = 20_500L,
        )
        val original = UserProgress(
            xpTotal = 2450,
            dailyXpEarned = 75,
            dailyTargetXp = 90,
            dailyExercisesDone = 6,
            dailyTargetExercises = 8,
            streakDays = 21,
            notesIdentified = 310,
            scalesMastered = 9,
            earCorrect = 48,
            earTotal = 55,
            activeLessonId = "unit_4_minor_scale",
            activeKeyId = "Eb",
            completedLessonIds = setOf("unit_1_staff", "unit_2_intervals", "unit_3_major_scale"),
            lessonSteps = mapOf("unit_4_minor_scale" to 3),
            transposedSteps = mapOf("unit_4_minor_scale_Eb" to 4),
            synthVoiceId = SynthVoice.WarmRhodes.id,
            staffClefModeId = StaffClefMode.GrandStaff.id,
            learnerName = "Ada Reed",
            keyLabelModeId = KeyLabelMode.COnly.id,
            metronomeTimeSignatureId = MetronomeTimeSignature.SixEight.id,
            bestSpeedScore = 10,
            bestSpeedAccuracy = 98,
            bestRhythmAccuracy = 94,
            rhythmDrillsCompleted = 12,
            bestDictationAccuracy = 88,
            bestRhythmCombo = 4,
            completedTwoBarIds = setOf("rhythm_4_4_2bar_phrase", "rhythm_6_8_2bar_jig"),
            practicedDatesIso = setOf("2026-12-01", "2026-12-02"),
            weakSpotRecords = sampleWeakSpots,
        )

        val encoded = ProgressBackupCodec.encode(original)
        val decoded = ProgressBackupCodec.decodeAndValidate(encoded)
        assertTrue(decoded is BackupImportResult.Success)
        val imported = (decoded as BackupImportResult.Success).progress

        assertEquals(original.xpTotal, imported.xpTotal)
        assertEquals(original.learnerName, imported.learnerName)
        assertEquals(original.staffClefModeId, imported.staffClefModeId)
        assertEquals(original.keyLabelModeId, imported.keyLabelModeId)
        assertEquals(original.completedTwoBarIds, imported.completedTwoBarIds)
        assertEquals(1, imported.weakSpotRecords.size)
        assertEquals("cadence_deceptive", imported.weakSpotRecords.first().itemKey)
    }

    @Test
    fun readBoundedUtf8RejectsOversizedStreamsSafely() {
        val oversized = ByteArray(ProgressBackupCodec.MAX_BACKUP_BYTES + 128) { 'a'.code.toByte() }
        val result = ProgressBackupCodec.readBoundedUtf8(ByteArrayInputStream(oversized))
        assertTrue(result.isFailure)
    }
}
