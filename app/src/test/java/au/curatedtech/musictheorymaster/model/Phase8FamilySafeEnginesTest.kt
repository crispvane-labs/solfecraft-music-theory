package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase8FamilySafeEnginesTest {

    @Test
    fun phase8CanonicalSixRuntimeParityVectorMatches() {
        val parity = LivingRoomTvFamilyQuizEngine.computePhase8ParityVector()
        println("KOTLIN_PHASE8_PARITY=$parity")
        assertEquals(LivingRoomTvFamilyQuizEngine.EXPECTED_PHASE8_PARITY, parity)
    }

    @Test
    fun webVttKidsCaptionAndSyntheticDisclosureEnforceBoundaries() {
        val clean = YouTubeWebVttKidsCaptionEngine.evaluateWebVttCaptions()
        assertTrue(clean.isW3cTimingValid)
        assertTrue(clean.isKidsCoppaSafe)
        assertFalse(clean.requiresSyntheticDisclosure)
        assertTrue(clean.vttText.startsWith("WEBVTT"))
        assertTrue(clean.vttText.contains("00:00:00.000 --> 00:00:04.000"))

        val badOverlapAndPii = YouTubeWebVttKidsCaptionEngine.evaluateWebVttCaptions(
            cues = listOf(
                WebVttCue(0, 5_000, "Email child@example.com or click link now"),
                WebVttCue(3_000, 6_000, "Overlapping cue"),
            ),
            hasRealisticVoiceOrLikenessClone = true,
        )
        assertFalse(badOverlapAndPii.isW3cTimingValid)
        assertFalse(badOverlapAndPii.isKidsCoppaSafe)
        assertTrue(badOverlapAndPii.requiresSyntheticDisclosure)
        assertTrue(badOverlapAndPii.parityToken.contains("Review-FixCue"))
    }

    @Test
    fun safeListeningGuardAndCurwenStudioEnforceFamilySafety() {
        val childSafe = FamilySafeListeningGuardEngine.evaluateSafeListening()
        assertEquals(75, childSafe.ceilingDba)
        assertEquals(-6, childSafe.gainCapDb)
        assertTrue(childSafe.parentGateVerified)
        assertFalse(childSafe.quietHoursActive)

        val locked = FamilySafeListeningGuardEngine.evaluateSafeListening(
            childSensitiveMode = false,
            familyGainLock = false,
            mathA = 7,
            mathB = 8,
            mathAnswer = 54,
            hour24 = 21,
        )
        assertEquals(80, locked.ceilingDba)
        assertEquals(0, locked.gainCapDb)
        assertFalse(locked.parentGateVerified)
        assertTrue(locked.quietHoursActive)
        assertEquals("SafeEar-80dB-GainCap0dB-ParentLocked", locked.parityToken)

        val curwen = YoungBeginnerChimeCurwenEngine.buildBeginnerCurwenPack()
        assertEquals(7, curwen.notes.size)
        assertEquals(5, curwen.pentatonicCount)
        assertTrue(curwen.zeroAdsVerified)
        assertEquals("Closed Fist", curwen.notes.first().curwenHandSign)
    }

    @Test
    fun bloggerSchemaAndSocraticVerifierEnforcePolicyAndHallucinationGuard() {
        val goodSchema = BloggerAdSenseFaqSchemaEngine.auditAndBuildSchema()
        assertTrue(goodSchema.isFamilyFriendly)
        assertTrue(goodSchema.adSenseCopySafe)
        assertEquals(0, goodSchema.clickbaitCount)
        assertTrue(goodSchema.jsonLd.contains("\"@context\": \"schema.org\""))
        assertFalse(goodSchema.jsonLd.contains("https://"))

        val badSchema = BloggerAdSenseFaqSchemaEngine.auditAndBuildSchema(
            headline = "Shocking 100% instant guaranteed trick",
            bodyExcerpt = "Click this ad now <script>alert(1)</script>",
            duplicateImageRefCount = 1,
        )
        assertFalse(badSchema.isFamilyFriendly)
        assertFalse(badSchema.adSenseCopySafe)
        assertTrue(badSchema.clickbaitCount >= 3)

        val goodSocratic = GroundedSocraticTutorVerifierEngine.verifyAndBuildSocraticCard()
        assertTrue(goodSocratic.groundTruthVerified)
        assertEquals(3, goodSocratic.hints.size)

        val hallucinated = GroundedSocraticTutorVerifierEngine.verifyAndBuildSocraticCard(
            rootPc = 0,
            chordQuality = "maj7",
            claimedPitchClasses = listOf(0, 3, 7, 10),
            studentNote = "Ask student@example.com for help",
        )
        assertFalse(hallucinated.groundTruthVerified)
        assertEquals(1, hallucinated.redactedPiiCount)
        assertFalse(hallucinated.markdownCard.contains("student@example.com"))
        assertEquals("MTM_SOCRATIC_V1-3hints-GroundTruthFlag", hallucinated.parityToken)
        assertTrue(GroundedSocraticTutorVerifierEngine.verifyIntervalSemitones(60, 67, 7))
        assertFalse(GroundedSocraticTutorVerifierEngine.verifyIntervalSemitones(60, 67, 6))
    }

    @Test
    fun orffEnsemblePublicDomainSongbookAndTvCertificateVerifyBoundaries() {
        val orffC = FamilyOrffRecorderUkuleleEngine.buildEnsemble(OrffPentatonicKey.C_PENT)
        val orffG = FamilyOrffRecorderUkuleleEngine.buildEnsemble(OrffPentatonicKey.G_PENT)
        assertEquals("FB", orffC.barsToRemove)
        assertEquals("OrffPentG-DropCF#-RecBAGC-Uke1Finger", orffG.parityToken)

        val childKey = PublicDomainFamilySongbookEngine.transposeForSafeVoice(preset = FamilyVocalPreset.CHILD_D4_B4).getOrThrow()
        assertEquals("D", childKey.targetKeyName)
        assertEquals(2, childKey.semitoneShift)
        assertTrue(childKey.transposedMidiNotes.all { it in 62..71 })

        val cambiata = PublicDomainFamilySongbookEngine.transposeForSafeVoice(preset = FamilyVocalPreset.CAMBIATA_F3_F4).getOrThrow()
        assertEquals("PDSong-Twinkle1761-CambiataF3F4-SafeKeyAb", cambiata.parityToken)
        assertTrue(cambiata.transposedMidiNotes.all { it in 53..65 })

        val modernBlocked = PublicDomainFamilySongbookEngine.transposeForSafeVoice(
            song = PublicDomainMelodySpec("modern_2020", "Mod2020", "Modern Song", 2020, 0, listOf(60, 62, 64)),
        )
        assertTrue(modernBlocked.isFailure)

        val tv = LivingRoomTvFamilyQuizEngine.buildLivingRoomQuiz().getOrThrow()
        assertEquals("ParkedOnly", tv.automotivePolicy)
        assertTrue(tv.certificateSvg.contains("Koala &amp; Platypus Team"))
        assertTrue(LivingRoomTvFamilyQuizEngine.buildZeroPiiCertificateSvg("kid@example.com", "Star").isFailure)
        assertTrue(LivingRoomTvFamilyQuizEngine.buildZeroPiiCertificateSvg("Koala", "<script>bad</script>").isFailure)
    }
}
