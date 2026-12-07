package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BundledSamplePlayerTest {
    @Test
    fun pianoSamples_listThreeCleanCc0Wavs() {
        assertEquals(3, BundledSampleCatalog.pianoSamples.size)
        assertTrue(BundledSampleCatalog.pianoSamples.all { it.assetPath.startsWith("samples/vsco2_piano_") && it.assetPath.endsWith(".wav") })
    }

    @Test
    fun clampVolume_enforcesSafeSplCeiling() {
        assertEquals(0.0f, BundledSampleCatalog.clampVolume(-0.5f), 0.0001f)
        assertEquals(0.5f, BundledSampleCatalog.clampVolume(0.5f), 0.0001f)
        assertEquals(BundledSampleCatalog.MAX_SAFE_VOLUME, BundledSampleCatalog.clampVolume(1.0f), 0.0001f)
    }
}
