package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase6AudioDspCurriculumEnginesTest {

    @Test
    fun yinPitchEstimatorDetectsSynthesized440HzSineAndClassifiesRegisters() {
        val sampleRate = 44_100
        val pcm = ShortArray(2048) { i ->
            (sin(2.0 * PI * 440.0 * i / sampleRate) * 18_000.0).toInt().toShort()
        }
        val est = MonophonicPitchYinEngine.estimatePitchHz(pcm, sampleRate)
        assertNotNull(est)
        assertTrue("Expected ~440 Hz, got $est", abs(est!! - 440.0) < 2.0)
        assertEquals(69, MonophonicPitchYinEngine.hzToNearestMidi(est))

        val reading = MonophonicPitchYinEngine.analyzePeriod(48_000, 109, 48, 69)
        assertEquals("YIN-440Hz-M69-Tenor", reading.parityToken)
        assertEquals(VocalRegister.SOPRANO, MonophonicPitchYinEngine.classifyVocalRegister(60, 84))
    }

    @Test
    fun riyazSafWavWorkbookFastMixerTunerAndOnsetGuardWorkCleanly() {
        val grade = RiyazSightSingingGraderEngine.gradeContour(listOf(2, -3, 48, 52, 4, -2, 3, -1))
        assertEquals(98, grade.stabilityPercent)
        assertEquals(2, grade.toleratedOrnamentFrames)
        assertEquals("Riyaz-98pct-2c-Meend2", grade.parityToken)

        val srcSamples = ShortArray(4000) { i -> ((i % 100) * 100).toShort() }
        val wavBytes = SafeWavExporter.encodePcm16ToWav(srcSamples, 44_100).getOrThrow()
        val parsed = SafWavTimeStretchLooperEngine.parseSafePcm16Wav(wavBytes).getOrThrow()
        assertEquals(44_100, parsed.sampleRate)
        assertEquals(4000, parsed.samplesMono.size)
        val stretched = SafWavTimeStretchLooperEngine.sliceAndTimeStretch(parsed.samplesMono, 0, 3000, 75)
        assertEquals(4000, stretched.size)
        assertTrue(SafWavTimeStretchLooperEngine.parseSafePcm16Wav(ByteArray(16)).isFailure)
        assertEquals("WAV-75pct-64000s--2st", SafWavTimeStretchLooperEngine.planStretch(48_000, 75, -2).parityToken)

        val wb = ActiveTranscriptionWorkbookEngine.auditWorkbook()
        assertEquals("Trans-3bars-ii7-V7-Imaj7", wb.parityToken)

        val fm = FastMixerLowLatencyEngine.evaluateBurstProfile(48_000, 192)
        assertEquals(0, fm.nativeSoCount)
        assertEquals("FastMix-48kHz-192f-4.0ms-16KBSafe", fm.parityToken)

        val tuner53 = MultiSystemAcousticTunerEngine.evaluateCentReading(383, TunerSystemMode.TURKISH_53_EDO)
        assertTrue(tuner53.isInTune)
        assertEquals("Tuner-53EDO-17k--2c", tuner53.parityToken)
        val tunerJi = MultiSystemAcousticTunerEngine.evaluateCentReading(386, TunerSystemMode.JUST_5_LIMIT)
        assertEquals("5:4", tunerJi.targetDegreeLabel)
        assertEquals(0, tunerJi.deviationCents)

        val onsetGuard = OnsetNoiseGuardEngine.analyzeEnvelope(listOf(8, 9, 85, 12, 10, 92, 11, 88), 40, 2, 145, 9)
        assertEquals(listOf(2, 5, 7), onsetGuard.detectedOnsetIndices)
        assertTrue(onsetGuard.recommendTouchOrMidiGuard)
        assertEquals("Onset-3hits-GuardTouchMidi", onsetGuard.parityToken)
        val onsetClear = OnsetNoiseGuardEngine.analyzeEnvelope(listOf(8, 9, 85, 12, 10, 92, 11, 88), 40, 2, 12, 22)
        assertFalse(onsetClear.recommendTouchOrMidiGuard)
    }

    @Test
    fun customCurriculumPackRoundTripTamperPiiAndScriptGatesAndParityPass() {
        val pack = CustomCurriculumPackEngine.sealPack().getOrThrow()
        assertEquals("535b8a4bc7a8953fd592f6115473e383e8789923c29d71cd6a7c36a3d74ea93c", pack.merkleRootHex)
        val text = CustomCurriculumPackEngine.encodePackPlainText(pack)
        val roundTripped = CustomCurriculumPackEngine.decodeAndVerifyPlainText(text).getOrThrow()
        assertEquals(pack.merkleRootHex, roundTripped.merkleRootHex)

        // 1-bit tamper rejected
        assertTrue(CustomCurriculumPackEngine.decodeAndVerifyPlainText(text.replace("|96", "|97")).isFailure)

        // Script injection & PII rejected
        val scriptDrill = CustomLessonDrill("bad_js", "<script>alert(1)</script>", "C Major", "I-V", listOf(60, 64), 100)
        assertTrue(CustomCurriculumPackEngine.sealPack("bad_pack", listOf(scriptDrill)).isFailure)
        val piiDrill = CustomLessonDrill("bad_mail", "teacher@example.com", "C Major", "I-V", listOf(60, 64), 100)
        assertTrue(CustomCurriculumPackEngine.sealPack("bad_pack", listOf(piiDrill)).isFailure)

        val parity = CustomCurriculumPackEngine.computePhase6ParityVector()
        println("KOTLIN_PHASE6_PARITY=$parity")
        assertEquals(CustomCurriculumPackEngine.EXPECTED_PHASE6_PARITY, parity)
    }
}
