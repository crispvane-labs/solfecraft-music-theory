package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioProfileEngineTest {

    @Test
    fun encodeAndDecodeStoreRoundTripsProfilesAndSnapshots() {
        val primary = UserProgress(learnerName = "Ben T.", xpTotal = 2400, streakDays = 19)
        val student = UserProgress(learnerName = "Student Maya", xpTotal = 450, streakDays = 3)
        val store = StudioProfileStore(
            activeProfileId = "profile-student-2",
            profiles = listOf(
                StudioProfileRecord(
                    id = StudioProfileEngine.DEFAULT_PROFILE_ID,
                    name = "Ben T.",
                    xpTotal = 2400,
                    streakDays = 19,
                    snapshotJson = ProgressBackupCodec.encode(primary),
                ),
                StudioProfileRecord(
                    id = "profile-student-2",
                    name = "Student Maya",
                    xpTotal = 450,
                    streakDays = 3,
                    snapshotJson = ProgressBackupCodec.encode(student),
                ),
            ),
        )

        val encoded = StudioProfileEngine.encodeStore(store)
        val decoded = StudioProfileEngine.decodeStore(encoded)
        assertNotNull(decoded)
        assertEquals("profile-student-2", decoded!!.activeProfileId)
        assertEquals(2, decoded.profiles.size)
        assertEquals("Ben T.", decoded.profiles[0].name)
        assertEquals(2400, decoded.profiles[0].xpTotal)
        assertEquals("Student Maya", decoded.profiles[1].name)
        assertTrue(decoded.profiles[1].snapshotJson.contains("\"xpTotal\": 450"))
    }

    @Test
    fun createAndSwitchIsolateXpStreaksAndExamScoresWithoutCrossBleed() {
        val primaryProgress = UserProgress(
            learnerName = "Primary",
            xpTotal = 3400,
            streakDays = 30,
            bestExamScores = mapOf(1 to 96, 2 to 88),
        )

        val created = StudioProfileEngine.createProfile(
            rawStore = null,
            currentProgress = primaryProgress,
            requestedName = "Chloe Piano",
        ).getOrThrow()
        var storeRaw = StudioProfileEngine.encodeStore(created.first)
        var activeProgress = created.second

        assertEquals("Chloe Piano", activeProgress.learnerName)
        assertTrue(activeProgress.bestExamScores.isEmpty())

        // Mutate Chloe's progress separately
        activeProgress = activeProgress.copy(
            xpTotal = 620,
            streakDays = 5,
            bestExamScores = mapOf(1 to 74),
        )

        val summariesDuringChloe = StudioProfileEngine.toSummaries(storeRaw, activeProgress)
        assertEquals(2, summariesDuringChloe.size)
        assertFalse(summariesDuringChloe[0].isActive)
        assertEquals(3400, summariesDuringChloe[0].xpTotal)
        assertTrue(summariesDuringChloe[1].isActive)
        assertEquals(620, summariesDuringChloe[1].xpTotal)

        // Switch back to primary profile and assert full isolation
        val switchedBack = StudioProfileEngine.switchProfile(
            rawStore = storeRaw,
            currentProgress = activeProgress,
            targetProfileId = StudioProfileEngine.DEFAULT_PROFILE_ID,
        ).getOrThrow()
        storeRaw = StudioProfileEngine.encodeStore(switchedBack.first)
        val restoredPrimary = switchedBack.second

        assertEquals(3400, restoredPrimary.xpTotal)
        assertEquals(30, restoredPrimary.streakDays)
        assertEquals(96, restoredPrimary.bestExamScores[1])

        // Switch forward to Chloe again and verify her 620 XP was preserved
        val switchedChloe = StudioProfileEngine.switchProfile(
            rawStore = storeRaw,
            currentProgress = restoredPrimary,
            targetProfileId = created.first.activeProfileId,
        ).getOrThrow()
        assertEquals(620, switchedChloe.second.xpTotal)
        assertEquals(5, switchedChloe.second.streakDays)
        assertEquals(74, switchedChloe.second.bestExamScores[1])
    }

    @Test
    fun enforcesFiveProfileCapAndProtectsActiveOrLastProfileDeletion() {
        var rawStore: String? = null
        var progress = UserProgress(learnerName = "Teacher")

        // Delete on single profile fails
        assertTrue(
            StudioProfileEngine.deleteProfile(rawStore, progress, StudioProfileEngine.DEFAULT_PROFILE_ID).isFailure,
        )

        val createdIds = mutableListOf(StudioProfileEngine.DEFAULT_PROFILE_ID)
        repeat(4) { idx ->
            val res = StudioProfileEngine.createProfile(rawStore, progress, "Student ${idx + 2}").getOrThrow()
            rawStore = StudioProfileEngine.encodeStore(res.first)
            progress = res.second
            createdIds += res.first.activeProfileId
        }
        assertEquals(StudioProfileEngine.MAX_PROFILES, createdIds.size)

        // 6th profile must fail
        val sixth = StudioProfileEngine.createProfile(rawStore, progress, "Overflow Student")
        assertTrue(sixth.isFailure)

        // Deleting currently active profile must fail
        val activeId = createdIds.last()
        assertTrue(StudioProfileEngine.deleteProfile(rawStore, progress, activeId).isFailure)

        // Deleting an inactive profile succeeds cleanly
        val inactiveId = createdIds.first()
        val afterDelete = StudioProfileEngine.deleteProfile(rawStore, progress, inactiveId).getOrThrow()
        assertEquals(4, afterDelete.profiles.size)
        assertFalse(afterDelete.profiles.any { it.id == inactiveId })
    }

    @Test
    fun rejectsPathTraversalAndOversizedPayloads() {
        assertNull(StudioProfileEngine.sanitizeProfileId("../etc/passwd"))
        assertNull(StudioProfileEngine.sanitizeProfileId("foo/bar"))
        assertNull(StudioProfileEngine.sanitizeProfileId("\u0000bad"))
        assertNull(StudioProfileEngine.sanitizeProfileId("ab"))
        assertNull(StudioProfileEngine.sanitizeProfileId("a".repeat(45)))

        val base = UserProgress(learnerName = "Host")
        assertTrue(StudioProfileEngine.switchProfile(null, base, "../root").isFailure)
        assertTrue(StudioProfileEngine.deleteProfile(null, base, "bad/id").isFailure)

        val oversizedRaw = "MTM_PROFILES_V1|profile-primary\n" + "x".repeat(StudioProfileEngine.MAX_STORE_BYTES + 32)
        assertNull(StudioProfileEngine.decodeStore(oversizedRaw))
        assertNull(StudioProfileEngine.decodeStore("WRONG_HEADER|profile-primary\nline"))
    }
}
