package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FugueCounterpointEngineTest {

    @Test
    fun invertibleCheckFlagsPerfectFifthsAndPassesThirdsAndSixths() {
        val clean = FugueCounterpointEngine.checkInvertibleAtOctave(
            upperMidis = listOf(64, 65, 69), // M3, P8/m6, etc. (against C4=60 -> M3=4, 62->m3=3, 60->M6=9)
            lowerMidis = listOf(60, 62, 60),
        )
        assertTrue(clean.cleanAtOctave)
        assertEquals(0, clean.unsafeFifthCount)

        val unsafe = FugueCounterpointEngine.checkInvertibleAtOctave(
            upperMidis = listOf(67, 64, 67), // P5 over C4
            lowerMidis = listOf(60, 60, 60),
        )
        assertFalse(unsafe.cleanAtOctave)
        assertEquals(2, unsafe.unsafeFifthCount)
    }

    @Test
    fun expositionAndStrettoPlaybackStayBounded() {
        FugueCounterpointEngine.presets.forEach { preset ->
            val std = FugueCounterpointEngine.buildExpositionPlayback(preset, strettoMode = false, invertVoices = false)
            val stretto = FugueCounterpointEngine.buildExpositionPlayback(preset, strettoMode = true, invertVoices = true)
            assertTrue(stretto.size < std.size)
            assertTrue(std.flatten().all { it in 36..84 })
            assertTrue(stretto.flatten().all { it in 36..84 })
        }
    }
}
