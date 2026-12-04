package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2SongwritingEnginesTest {

    @Test
    fun nashvilleNumberEngineHandlesRelativeMinorSplitBarsAndExport() {
        assertEquals("Em", NashvilleNumberEngine.resolveTokenToChordSymbol("6-", 7))
        assertEquals("G/B", NashvilleNumberEngine.resolveTokenToChordSymbol("1/3", 7))
        assertEquals("Am", NashvilleNumberEngine.resolveTokenToChordSymbol("2-", 7))

        val exported = NashvilleNumberEngine.exportChartText(NashvilleNumberEngine.presets.first(), 7)
        assertTrue(exported.contains("Em"))
        assertTrue(exported.contains("G/B"))
        assertTrue(exported.contains("Relative 6- chart"))
    }

    @Test
    fun melodyHarmonizerRecommendsBorrowedChordsAndTransposesToBaritone() {
        val opts = MelodyHarmonizerEngine.recommendHarmonizations(68, 0) // G#4 over C Major -> borrowed bVI / V7/vi
        assertTrue(opts.any { it.category == HarmonizationCategory.ModalInterchange || it.category == HarmonizationCategory.SecondaryDominant })

        val shift = MelodyHarmonizerEngine.transposeMelodyForVocalRange(
            listOf(60, 64, 68),
            VocalRangePreset.Baritone,
        )
        assertEquals(-9, shift.semitoneShift)
        assertTrue(shift.fitsComfortably)
    }

    @Test
    fun multiInstrumentFretboardSupportsThirtySixTuningsAndLeftHandedMirror() {
        assertEquals(36, MultiInstrumentFretboardEngine.builtInTunings.size)
        val kinds = MultiInstrumentFretboardEngine.builtInTunings.map { it.instrument }.toSet()
        assertEquals(8, kinds.size)
        assertEquals(7, MultiInstrumentFretboardEngine.mirrorFretColumn(5, maxFret = 12, isLeftHanded = true))
        assertEquals(5, MultiInstrumentFretboardEngine.mirrorFretColumn(5, maxFret = 12, isLeftHanded = false))

        val dadgad = MultiInstrumentFretboardEngine.builtInTunings.first { it.id == "g6_dadgad" }
        val custom = MultiInstrumentFretboardEngine.customTuning(dadgad, listOf(-1, 0, 0, 0, 0, -2))
        assertEquals(dadgad.openMidiHighToLow.first() - 1, custom.openMidiHighToLow.first())
    }

    @Test
    fun reverseGripFakebookDawTakadimiAndKeysLockMeetContract() {
        val grip = ReverseGripIdentifierEngine.identifyMidiGrip(listOf(57, 60, 65))
        assertEquals("F/A", grip.primarySymbol)
        assertTrue(grip.isSlashInversion)
        assertTrue(grip.compatibleScales.isNotEmpty())

        assertEquals("Am7-D7-Gmaj7", FunctionFakebookEngine.transposeSequenceLabel(listOf("ii7", "V7", "Imaj7"), 7))
        val brackets = FunctionFakebookEngine.detectTwoFiveBrackets(FunctionFakebookEngine.charts.first().bars)
        assertTrue(brackets.isNotEmpty())

        val preset = DawStepSequencerEngine.presets.first()
        val midi = DawStepSequencerEngine.exportPatternToMidi(preset.targetSteps, preset.keyPc, preset.bpm, preset.title)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
        assertTrue(midi.size <= 32_768)
        assertEquals(100, DawStepSequencerEngine.evaluateReconstruction(preset.targetSteps, preset.targetSteps).matchPercent)

        val pat0 = TakadimiKodalyEngine.patterns.first()
        assertEquals("Ta-ka-di-mi", TakadimiKodalyEngine.formatSyllableString(pat0, RhythmSolfegeSystem.Takadimi))
        assertEquals("Ti-ri-ti-ri", TakadimiKodalyEngine.formatSyllableString(pat0, RhythmSolfegeSystem.Kodaly))
        assertEquals("8/16", TakadimiKodalyEngine.ghostRatioLabel(GhostPulseConfig(2, 2, 4)))

        val mod = KeysLockModulationEngine.computeModulationRoute(0, 7)
        assertEquals("vi->ii", mod.pivotShortCode)
        assertEquals(1, mod.fifthSteps)
        assertEquals(7, KeysLockModulationEngine.buildLockedKeyPad(0).size)

        val parity = KeysLockModulationEngine.computePhase2ParityVector()
        println("KOTLIN_PHASE2_PARITY=$parity")
        assertEquals("Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii", parity)
    }
}
