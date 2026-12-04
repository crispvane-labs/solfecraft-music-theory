package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.data.Sm2CardState
import au.curatedtech.musictheorymaster.data.Sm2Rating
import au.curatedtech.musictheorymaster.data.SpacedRepetitionConfusionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1PedagogyEnginesTest {

    @Test
    fun `features 1 and 2 sensory calm profile 3-minute scaffold and 5 cvd presets verify cleanly`() {
        val defaultProfile = SensoryCalmProfile(enabled = false)
        val calmProfile = SensoryCalmProfile(enabled = true)

        assertEquals(1.0f, SensoryCalmAccessibilityEngine.envelopeGainMultiplier(defaultProfile), 0.001f)
        assertTrue(SensoryCalmAccessibilityEngine.shouldPlayErrorBuzzer(defaultProfile))
        assertTrue(SensoryCalmAccessibilityEngine.shouldShowPressureUi(defaultProfile))

        assertEquals(0.65f, SensoryCalmAccessibilityEngine.envelopeGainMultiplier(calmProfile), 0.001f)
        assertFalse(SensoryCalmAccessibilityEngine.shouldPlayErrorBuzzer(calmProfile))
        assertFalse(SensoryCalmAccessibilityEngine.shouldShowPressureUi(calmProfile))

        val stages = SensoryCalmAccessibilityEngine.buildThreeMinuteCalmScaffold()
        assertEquals(3, stages.size)
        assertEquals(180, stages.sumOf { it.durationSeconds })

        CvdPreset.entries.forEach { preset ->
            val palette = SensoryCalmAccessibilityEngine.paletteForCvd(preset)
            assertEquals(12, palette.size)
            assertEquals(12, palette.map { it.shape }.distinct().size)
        }
    }

    @Test
    fun `feature 3 talking score engine produces unambiguous phonetic descriptions`() {
        assertEquals("C-sharp half-diminished seventh", TalkingScoreNarrationEngine.narrateChordSymbol(1, "m7b5"))
        assertEquals("C four", TalkingScoreNarrationEngine.narratePitch(60))
        assertEquals("C-sharp four", TalkingScoreNarrationEngine.narratePitch(61, preferFlats = false))
        assertEquals("B-flat four", TalkingScoreNarrationEngine.narratePitch(70, preferFlats = true))

        val cues = TalkingScoreNarrationEngine.buildTalkingScoreCues(
            "Study",
            listOf(TalkingBarCue(1, 1, 1, "m7b5", midiNotes = listOf(61, 64, 67, 71))),
        )
        assertTrue(cues.first().contains("C-sharp half-diminished seventh"))
        assertTrue(cues.first().contains("Measure 1, Beat 1"))
    }

    @Test
    fun `feature 4 decoupled regional pitch and duration dialects match canonical standards`() {
        assertEquals("H", RegionalDialectEngine.formatPitchClass(11, PitchDialect.GermanNordic))
        assertEquals("B", RegionalDialectEngine.formatPitchClass(10, PitchDialect.GermanNordic, preferFlats = true))
        assertEquals("Cis", RegionalDialectEngine.formatPitchClass(1, PitchDialect.GermanNordic))
        assertEquals("D-Dur", RegionalDialectEngine.formatKeyName(2, isMinor = false, PitchDialect.GermanNordic))
        assertEquals("d-Moll", RegionalDialectEngine.formatKeyName(2, isMinor = true, PitchDialect.GermanNordic))

        assertEquals("B", RegionalDialectEngine.formatPitchClass(11, PitchDialect.Dutch))
        assertEquals("Bes", RegionalDialectEngine.formatPitchClass(10, PitchDialect.Dutch, preferFlats = true))

        assertEquals("Do", RegionalDialectEngine.formatPitchClass(0, PitchDialect.RomanceFixedDo))
        assertEquals("Si", RegionalDialectEngine.formatPitchClass(11, PitchDialect.RomanceFixedDo))

        // Movable-Do Do-minor vs La-minor on relative major/minor pitch class 3 (Eb in C minor)
        assertEquals("Me", RegionalDialectEngine.formatPitchClass(3, PitchDialect.MovableDoDoMinor, keyRootPitchClass = 0, isMinorKey = true))
        assertEquals("Do", RegionalDialectEngine.formatPitchClass(3, PitchDialect.MovableDoLaMinor, keyRootPitchClass = 0, isMinorKey = true))

        assertEquals("ハ", RegionalDialectEngine.formatPitchClass(0, PitchDialect.JapaneseIroha))
        assertEquals("嬰ヘ", RegionalDialectEngine.formatPitchClass(6, PitchDialect.JapaneseIroha))
        assertEquals("ニ長調", RegionalDialectEngine.formatKeyName(2, isMinor = false, PitchDialect.JapaneseIroha))

        assertEquals("quarter", RegionalDialectEngine.formatDurationTerm(DurationUnit.Quarter, DurationDialect.US))
        assertEquals("crotchet", RegionalDialectEngine.formatDurationTerm(DurationUnit.Quarter, DurationDialect.UK))
        assertEquals("semibreve", RegionalDialectEngine.formatDurationTerm(DurationUnit.Whole, DurationDialect.UK))
        assertEquals("bar", RegionalDialectEngine.formatDurationTerm(DurationUnit.Measure, DurationDialect.UK))
    }

    @Test
    fun `feature 5 explain-why diagnostic engine detects shared tones and bass diffs deterministically`() {
        val report = ExplainWhyDiagnosticEngine.diagnoseChordConfusion(
            expectedLabel = "IV6",
            chosenLabel = "ii",
            expectedMidi = listOf(57, 60, 65),
            chosenMidi = listOf(62, 65, 69),
        )
        assertEquals(listOf(5, 9), report.sharedPitchClasses)
        assertTrue(report.bassDiffers)
        assertTrue(report.summary.contains("IV6"))
        assertTrue(ExplainWhyDiagnosticEngine.diagnoseIntervalConfusion(5, 7).contains("Inversion pair"))
    }

    @Test
    fun `feature 6 per-item sm2 spaced repetition and confusion matrix 12-key remediation`() {
        val c0 = Sm2CardState("test_card", "Test", "Harmony", easeFactor = 2.5, intervalDays = 0, repetitions = 0)
        val c1 = SpacedRepetitionConfusionEngine.reviewSm2(c0, Sm2Rating.Good, currentDay = 0)
        assertEquals(1, c1.intervalDays)
        val c2 = SpacedRepetitionConfusionEngine.reviewSm2(c1, Sm2Rating.Good, currentDay = 1)
        assertEquals(6, c2.intervalDays)
        val c3 = SpacedRepetitionConfusionEngine.reviewSm2(c2, Sm2Rating.Good, currentDay = 7)
        assertEquals(15, c3.intervalDays)

        val relapsed = SpacedRepetitionConfusionEngine.reviewSm2(c3, Sm2Rating.Again, currentDay = 22)
        assertEquals(0, relapsed.repetitions)
        assertEquals(1, relapsed.intervalDays)
        assertEquals(1, relapsed.lapses)
        assertEquals(2.3, relapsed.easeFactor, 0.001)

        val conf = SpacedRepetitionConfusionEngine.recordConfusion(emptyList(), "IV6", "ii")
        assertEquals(1, conf.first().count)
        val remediation = SpacedRepetitionConfusionEngine.buildTwelveKeyRemediationPlan("IV6", "ii")
        assertEquals(12, remediation.size)
        assertTrue(remediation.last().contains("F:"))
    }

    @Test
    fun `features 7 and 8 functional drone ear and riemannian funktionstheorie match canonical rules`() {
        assertEquals(12, FunctionalDroneEarEngine.keyNames.size)
        val prime = FunctionalDroneEarEngine.buildCadencePrimeSequence(2) // D Major I-IV-V-I
        assertEquals(4, prime.size)
        val sol = FunctionalDroneEarEngine.degrees.first { it.degreeLabel == "5" }
        val drone = FunctionalDroneEarEngine.buildDronePlusTargetMidi(2, sol)
        assertEquals(2, drone.size)
        assertEquals(69, drone[1][2]) // A4 over D3+A3

        assertEquals("T", RiemannianFunctionEngine.mapToRiemannian("I", isMinor = false))
        assertEquals("Đ7", RiemannianFunctionEngine.mapToRiemannian("vii°", isMinor = false))
        assertEquals("Tp", RiemannianFunctionEngine.mapToRiemannian("vi", isMinor = false))
        assertEquals("D7", RiemannianFunctionEngine.mapToRiemannian("V7", isMinor = false))
        assertEquals("t", RiemannianFunctionEngine.mapToRiemannian("i", isMinor = true))
        assertEquals("tP", RiemannianFunctionEngine.mapToRiemannian("♭III", isMinor = true))
        assertEquals("vii° | Đ7", RiemannianFunctionEngine.formatDualLabel("vii°", isMinor = false))

        // Canonical 6-runtime parity marker read by verify_all_platforms.py
        val parity = listOf(
            RegionalDialectEngine.formatPitchClass(11, PitchDialect.GermanNordic),
            RegionalDialectEngine.formatPitchClass(10, PitchDialect.GermanNordic, preferFlats = true),
            RegionalDialectEngine.formatKeyName(2, false, PitchDialect.GermanNordic),
            RegionalDialectEngine.formatPitchClass(0, PitchDialect.JapaneseIroha),
            RegionalDialectEngine.formatPitchClass(6, PitchDialect.JapaneseIroha),
            RegionalDialectEngine.formatDurationTerm(DurationUnit.Quarter, DurationDialect.UK),
            TalkingScoreNarrationEngine.narrateChordSymbol(1, "m7b5"),
            RiemannianFunctionEngine.mapToRiemannian("vii°", isMinor = false),
            listOf(
                SpacedRepetitionConfusionEngine.reviewSm2(Sm2CardState("p", "p", "H"), Sm2Rating.Good).intervalDays,
                SpacedRepetitionConfusionEngine.reviewSm2(Sm2CardState("p", "p", "H", 2.5, 1, 1), Sm2Rating.Good).intervalDays,
                SpacedRepetitionConfusionEngine.reviewSm2(Sm2CardState("p", "p", "H", 2.5, 6, 2), Sm2Rating.Good).intervalDays,
            ).joinToString(","),
            ExplainWhyDiagnosticEngine.diagnoseChordConfusion("IV6", "ii", listOf(57, 60, 65), listOf(62, 65, 69)).sharedPitchClasses.joinToString(","),
        ).joinToString("|")
        println("KOTLIN_PHASE1_PARITY=$parity")
        assertEquals("H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9", parity)
    }
}
