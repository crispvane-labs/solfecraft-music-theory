package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PianoSynthesizerTest {

    @Test
    fun midiToFrequencyCalculatesAccuratePitchesAndOctaves() {
        assertEquals(440.0, PianoSynthesizer.midiToFrequency(69), 0.01)
        assertEquals(261.63, PianoSynthesizer.midiToFrequency(60), 0.05)
        assertEquals(
            PianoSynthesizer.midiToFrequency(60) * 2.0,
            PianoSynthesizer.midiToFrequency(72),
            0.001,
        )
    }

    @Test
    fun synthesizeNoteProducesValidClickFreePcm() {
        val pcm = PianoSynthesizer.synthesizeNote(midiNote = 60, durationMs = 500)
        assertEquals(22_050, pcm.size)
        assertEquals(0, pcm.first().toInt())
        assertTrue(abs(pcm.last().toInt()) <= 10)
        assertTrue(pcm.maxOf { abs(it.toInt()) } > 5_000)
    }

    @Test
    fun synthesizeChordSupportsBlockAndArpeggiatedVoicings() {
        val block = PianoSynthesizer.synthesizeChord(listOf(60, 63, 67), durationMs = 800, arpeggioDelayMs = 0)
        val arp = PianoSynthesizer.synthesizeChord(listOf(60, 63, 67), durationMs = 900, arpeggioDelayMs = 150)
        assertEquals(35_280, block.size)
        assertEquals(39_690, arp.size)
        assertTrue(block.maxOf { abs(it.toInt()) } > 5_000)
        assertTrue(arp.maxOf { abs(it.toInt()) } > 5_000)
    }

    @Test
    fun synthesizeSequenceAndMetronomeClicksProduceNonSilentPcm() {
        val seq = PianoSynthesizer.synthesizeSequence(listOf(listOf(60), listOf(62)), stepDurationMs = 400, gapMs = 50)
        assertTrue(seq.size > 35_000)
        assertTrue(seq.maxOf { abs(it.toInt()) } > 5_000)

        val accent = PianoSynthesizer.synthesizeMetronomeClick(accent = true)
        val regular = PianoSynthesizer.synthesizeMetronomeClick(accent = false)
        assertTrue(accent.isNotEmpty() && regular.isNotEmpty())
        assertTrue(accent.maxOf { abs(it.toInt()) } > regular.maxOf { abs(it.toInt()) })
    }

    @Test
    fun allSynthVoicesProduceClickFreeDistinctWaveforms() {
        val rendered = SynthVoice.entries.map { voice ->
            val pcm = PianoSynthesizer.synthesizeNote(midiNote = 60, durationMs = 420, voice = voice)
            assertTrue("${voice.id} should not be empty", pcm.isNotEmpty())
            assertEquals("${voice.id} must start silently", 0, pcm.first().toInt())
            assertTrue("${voice.id} must release cleanly", abs(pcm.last().toInt()) <= 10)
            assertTrue("${voice.id} peak should be audible", pcm.maxOf { abs(it.toInt()) } > 5_000)
            pcm
        }
        for (i in rendered.indices) {
            for (j in i + 1 until rendered.size) {
                val a = rendered[i]
                val b = rendered[j]
                val n = minOf(a.size, b.size)
                var diffSum = 0.0
                for (k in 0 until n) {
                    diffSum += abs(a[k].toInt() - b[k].toInt())
                }
                val meanDiff = diffSum / n.toDouble()
                assertTrue(
                    "Expected distinct waveforms for voices $i and $j (meanDiff=$meanDiff)",
                    meanDiff > 200.0,
                )
            }
        }
    }

    @Test
    fun synthVoiceLookupFallsBackGracefully() {
        assertEquals(SynthVoice.AcousticGrand, SynthVoice.byId("grand"))
        assertEquals(SynthVoice.WarmRhodes, SynthVoice.byId("rhodes"))
        assertEquals(SynthVoice.NylonPluck, SynthVoice.byId("nylon"))
        assertEquals(SynthVoice.AcousticGrand, SynthVoice.byId("unknown_voice"))
    }

    @Test
    fun audioFeedbackPreferencesMasterSoundGatesInstrumentAndChimes() {
        val muted = AudioFeedbackPreferences(
            soundEnabled = false,
            chimesEnabled = true,
            hapticsEnabled = true,
        )
        assertFalse(muted.canPlayInstrument)
        assertFalse(muted.canPlayFeedbackChime)
        assertTrue(muted.canTriggerHaptics)
        assertEquals("Custom", muted.summaryLabel)
    }

    @Test
    fun audioFeedbackPreferencesAllowsDisablingChimesWhileKeepingPianoAudio() {
        val pianoOnly = AudioFeedbackPreferences(
            soundEnabled = true,
            chimesEnabled = false,
            hapticsEnabled = true,
        )
        assertTrue(pianoOnly.canPlayInstrument)
        assertFalse(pianoOnly.canPlayFeedbackChime)
        assertTrue(pianoOnly.canTriggerHaptics)
        assertEquals("Custom", pianoOnly.summaryLabel)
    }

    @Test
    fun audioFeedbackPreferencesHapticsOperateIndependentlyOfAudio() {
        val allOn = AudioFeedbackPreferences(
            soundEnabled = true,
            chimesEnabled = true,
            hapticsEnabled = true,
        )
        assertEquals("All On", allOn.summaryLabel)

        val silent = AudioFeedbackPreferences(
            soundEnabled = false,
            chimesEnabled = false,
            hapticsEnabled = false,
        )
        assertFalse(silent.canPlayInstrument)
        assertFalse(silent.canPlayFeedbackChime)
        assertFalse(silent.canTriggerHaptics)
        assertEquals("Silent", silent.summaryLabel)
    }

    @Test
    fun metronomeTimeSignaturesAssignAccurateBeatCountsAndAccents() {
        assertEquals(2, MetronomeTimeSignature.TwoFour.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.TwoFour.accentForBeat(0))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.TwoFour.accentForBeat(1))
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.TwoFour.accentForBeat(2))

        assertEquals(3, MetronomeTimeSignature.ThreeFour.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.ThreeFour.accentForBeat(0))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.ThreeFour.accentForBeat(1))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.ThreeFour.accentForBeat(2))

        assertEquals(4, MetronomeTimeSignature.FourFour.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.FourFour.accentForBeat(0))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.FourFour.accentForBeat(1))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.FourFour.accentForBeat(2))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.FourFour.accentForBeat(3))

        assertEquals(6, MetronomeTimeSignature.SixEight.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.SixEight.accentForBeat(0))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.SixEight.accentForBeat(1))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.SixEight.accentForBeat(3))
        assertEquals(MetronomeBeatAccent.Regular, MetronomeTimeSignature.SixEight.accentForBeat(5))
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.SixEight.accentForBeat(-6))

        assertEquals(MetronomeTimeSignature.SixEight, MetronomeTimeSignature.byId("6_8"))
        assertEquals(MetronomeTimeSignature.FourFour, MetronomeTimeSignature.byId("unknown_meter"))

        assertEquals(9, MetronomeTimeSignature.NineEight.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Primary, MetronomeTimeSignature.NineEight.accentForBeat(0))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.NineEight.accentForBeat(3))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.NineEight.accentForBeat(6))
        assertTrue(MetronomeTimeSignature.NineEight.isEighthSubdivisionMeter)

        assertEquals(12, MetronomeTimeSignature.TwelveEight.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.TwelveEight.accentForBeat(9))
        assertTrue(MetronomeTimeSignature.TwelveEight.isCompoundOrAsymmetric)

        assertEquals(5, MetronomeTimeSignature.FiveFour.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.FiveFour.accentForBeat(3, altAsymmetricGrouping = false))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.FiveFour.accentForBeat(2, altAsymmetricGrouping = true))

        assertEquals(7, MetronomeTimeSignature.SevenEight.beatsPerMeasure)
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.SevenEight.accentForBeat(2, altAsymmetricGrouping = false))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.SevenEight.accentForBeat(4, altAsymmetricGrouping = false))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.SevenEight.accentForBeat(3, altAsymmetricGrouping = true))
        assertEquals(MetronomeBeatAccent.Secondary, MetronomeTimeSignature.SevenEight.accentForBeat(5, altAsymmetricGrouping = true))
    }

    @Test
    fun metronomeSecondaryClickAmplitudeSitsBetweenPrimaryAndRegular() {
        val primaryPeak = PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Primary)
            .maxOf { abs(it.toInt()) }
        val secondaryPeak = PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Secondary)
            .maxOf { abs(it.toInt()) }
        val regularPeak = PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Regular)
            .maxOf { abs(it.toInt()) }

        assertTrue(primaryPeak > secondaryPeak)
        assertTrue(secondaryPeak > regularPeak)
        assertTrue(regularPeak > 5_000)
    }

    @Test
    fun metronomeTickIntervalClampsBpmSafely() {
        assertEquals(500L, MetronomeTimeSignature.FourFour.tickIntervalMs(120))
        assertEquals(1000L, MetronomeTimeSignature.SixEight.tickIntervalMs(60))
        assertEquals(1500L, MetronomeTimeSignature.ThreeFour.tickIntervalMs(10))
        assertEquals(288L, MetronomeTimeSignature.TwoFour.tickIntervalMs(350))
    }

    @Test
    fun concertPitchTuningClampsBoundsAndDroneLoopRendersContinuousAudio() {
        assertEquals(415.0, PianoSynthesizer.midiToFrequency(69, concertA4Hz = 300.0), 0.01)
        assertEquals(444.0, PianoSynthesizer.midiToFrequency(69, concertA4Hz = 500.0), 0.01)
        assertEquals(432.0, PianoSynthesizer.midiToFrequency(69, concertA4Hz = 432.0), 0.01)

        val dronePcm = PianoSynthesizer.synthesizeDroneLoop(
            rootMidi = 48,
            includeFifth = true,
            concertA4Hz = 442.0,
        )
        assertEquals(2 * PianoSynthesizer.DEFAULT_SAMPLE_RATE, dronePcm.size)
        val peak = dronePcm.maxOf { abs(it.toInt()) }
        assertTrue(peak in 5_000..30_000)
        assertTrue(abs(dronePcm.first().toInt() - dronePcm.last().toInt()) < 6_000)
    }

    @Test
    fun expressiveDemoAppliesPerEventGainAndRendersMultiStepAudio() {
        val soft = PianoSynthesizer.synthesizeExpressiveDemo(
            listOf(ExpressiveNoteEvent(listOf(60), durationMs = 240, gapMs = 20, gainScale = 0.25)),
        )
        val forte = PianoSynthesizer.synthesizeExpressiveDemo(
            listOf(ExpressiveNoteEvent(listOf(60), durationMs = 240, gapMs = 20, gainScale = 1.30)),
        )
        assertTrue(soft.isNotEmpty() && soft.size == forte.size)
        val softPeak = soft.maxOf { abs(it.toInt()) }
        val fortePeak = forte.maxOf { abs(it.toInt()) }
        assertTrue("Expected fortePeak ($fortePeak) > softPeak ($softPeak)", fortePeak > softPeak * 2)
    }
}
