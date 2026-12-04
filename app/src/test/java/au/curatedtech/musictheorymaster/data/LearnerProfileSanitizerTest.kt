package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.KeyLabelMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnerProfileSanitizerTest {

    @Test
    fun sanitizeLearnerNameStripsUnsafeControlCharsAndEnforcesMaxLength() {
        val raw = "  \u0000Ada\u202E \n\t  Reed\u0007   Master Pianist Extraordinary "
        val sanitized = LearnerProfileSanitizer.sanitizeLearnerName(raw)

        assertTrue(sanitized.length <= LearnerProfileSanitizer.MAX_LEARNER_NAME_LENGTH)
        assertEquals("Ada Reed Master Pianist", sanitized)
    }

    @Test
    fun emptyOrWhitespaceNameFallsBackToDefaultMusician() {
        assertEquals("Musician", LearnerProfileSanitizer.displayNameOrDefault(""))
        assertEquals("Musician", LearnerProfileSanitizer.displayNameOrDefault("   \n\t  "))
        assertEquals("MU", LearnerProfileSanitizer.initialsFor(""))
        assertEquals("AR", LearnerProfileSanitizer.initialsFor("Ada Reed"))
        assertEquals("AL", LearnerProfileSanitizer.initialsFor("Alex"))
    }

    @Test
    fun dynamicGreetingReflectsAudioGoalAndWeakSpotStates() {
        val muted = LearnerProfileSanitizer.dynamicGreetingSubtitle(UserProgress(soundEnabled = false))
        assertTrue(muted.contains("Audio muted"))

        val weakSpotMsg = LearnerProfileSanitizer.dynamicGreetingSubtitle(
            progress = UserProgress(soundEnabled = true),
            dueWeakSpotCount = 3,
        )
        assertEquals("3 weak spots ready for a 2-min tune-up.", weakSpotMsg)

        val goalDoneMsg = LearnerProfileSanitizer.dynamicGreetingSubtitle(
            progress = UserProgress(dailyXpEarned = 60, dailyTargetXp = 60),
            dueWeakSpotCount = 0,
        )
        assertTrue(goalDoneMsg.contains("target complete"))

        assertEquals(KeyLabelMode.Hidden, KeyLabelMode.byId("hidden"))
        assertEquals(KeyLabelMode.All, KeyLabelMode.byId("unknown_mode"))
    }
}
