package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeakSpotTrackerTest {

    @Test
    fun missedItemsBecomeDueAndResolveAfterTwoConsecutiveCorrectAnswers() {
        var list = emptyList<WeakSpotRecord>()
        list = WeakSpotTracker.recordOutcome(
            records = list,
            itemKey = "keysig_4f",
            category = WeakSpotCategory.KeySignature,
            label = "A♭ Major",
            correct = false,
            todayEpochDay = 20_500L,
        )
        assertEquals(1, WeakSpotTracker.dueRecords(list).size)

        list = WeakSpotTracker.recordOutcome(list, "keysig_4f", WeakSpotCategory.KeySignature, "A♭ Major", true, 20_500L)
        assertEquals(1, WeakSpotTracker.dueRecords(list).size)

        list = WeakSpotTracker.recordOutcome(list, "keysig_4f", WeakSpotCategory.KeySignature, "A♭ Major", true, 20_500L)
        assertTrue(WeakSpotTracker.dueRecords(list).isEmpty())
    }

    @Test
    fun serializeDecodeAndBuildReviewDeckHandlesCorruptLinesGracefully() {
        var list = emptyList<WeakSpotRecord>()
        list = WeakSpotTracker.recordOutcome(list, "interval_TT", WeakSpotCategory.Interval, "Tritone", false, 100L)
        list = WeakSpotTracker.recordOutcome(list, "note_bass_F3", WeakSpotCategory.Note, "Bass F3", false, 100L)

        val encoded = WeakSpotTracker.encode(list) + "\ncorrupt|line\nbad_category|x|y|1|0|0|1\n"
        val decoded = WeakSpotTracker.decode(encoded)
        assertEquals(2, decoded.size)

        val deck = WeakSpotTracker.buildReviewDeck(decoded, maxQuestions = 4)
        assertEquals(4, deck.size)
        assertFalse(deck.any { it.choices.isEmpty() })
        assertTrue(deck.all { it.correctChoice in it.choices })
    }
}
