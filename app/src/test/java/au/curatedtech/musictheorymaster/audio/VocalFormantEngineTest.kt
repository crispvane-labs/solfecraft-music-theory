package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VocalFormantEngineTest {
    @Test
    fun `vocal formant curves stay normalized and highlight 3 kHz squillo boost`() {
        val squillo = VocalFormantEngine.analyzeProfile(
            vowel = VocalVowelSpec.EeBright,
            register = VocalRegister.OperaticSquillo,
            fundamentalHz = 293.66,
        )
        val blend = VocalFormantEngine.analyzeProfile(
            vowel = VocalVowelSpec.OoDark,
            register = VocalRegister.ChoralBlend,
            fundamentalHz = 220.00,
        )

        assertEquals(VocalFormantEngine.CURVE_BINS, squillo.formantCurve40Bins.size)
        assertEquals(VocalFormantEngine.CURVE_BINS, squillo.orchestraEnvelope40Bins.size)
        assertTrue(squillo.formantCurve40Bins.all { it in 0.0..1.0 })
        assertTrue(blend.formantCurve40Bins.all { it in 0.0..1.0 })
        assertNotNull(squillo.singersFormantBinIdx)
        assertNull(blend.singersFormantBinIdx)
        assertTrue(squillo.singersFormantDbGain > blend.singersFormantDbGain)
        assertTrue(
            squillo.formantCurve40Bins[squillo.singersFormantBinIdx!!] >
                blend.formantCurve40Bins[squillo.singersFormantBinIdx],
        )
    }

    @Test
    fun `all audition frequencies and vowel chords remain bounded inside audio range`() {
        for (vowel in VocalVowelSpec.entries) {
            for (register in VocalRegister.entries) {
                val prof = VocalFormantEngine.analyzeProfile(vowel, register, 220.0)
                assertTrue(prof.auditionFrequenciesHz.isNotEmpty())
                assertEquals(4, prof.vowelChordHz.size)
                assertTrue(
                    "Unbounded audition freq in ${vowel.id}/${register.id}",
                    prof.auditionFrequenciesHz.all { it in VocalFormantEngine.MIN_HZ..VocalFormantEngine.MAX_HZ },
                )
                assertTrue(
                    "Unbounded chord freq in ${vowel.id}/${register.id}",
                    prof.vowelChordHz.all { it in VocalFormantEngine.MIN_HZ..VocalFormantEngine.MAX_HZ },
                )
            }
        }
    }

    @Test
    fun `vocal formants quiz has 6 distinct questions without index bias`() {
        val qs = VocalFormantEngine.buildQuizQuestions(seed = 21)
        assertEquals(6, qs.size)
        qs.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
            val correctOpt = q.options[q.correctIndex]
            assertEquals(q.targetVowel, correctOpt.vowel)
            assertEquals(q.targetRegister, correctOpt.register)
        }
        assertTrue("Expected varied correct indices", qs.map { it.correctIndex }.toSet().size >= 3)
    }
}
