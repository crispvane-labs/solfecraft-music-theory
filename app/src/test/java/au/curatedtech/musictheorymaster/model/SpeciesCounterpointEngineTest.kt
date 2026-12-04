package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeciesCounterpointEngineTest {

    @Test
    fun allBuiltInSpeciesPresetsHaveZeroViolations() {
        assertEquals(5, SpeciesCounterpointEngine.presets.size)
        SpeciesCounterpointEngine.presets.forEach { preset ->
            val issues = SpeciesCounterpointEngine.analyze(
                species = preset.species,
                cantusMidis = preset.cantusMidis,
                counterpointMidis = preset.cleanCounterpoint,
            )
            assertTrue(
                "Expected 0 issues for ${preset.id}, got $issues",
                issues.isEmpty(),
            )
        }
    }

    @Test
    fun detectsImproperFourthSpeciesSuspensionResolutionAndUnpreparedDownbeat() {
        val cf = listOf(60, 62, 65, 64, 62, 60)
        // Bar 1 beat 0 ties C5 (72) as m7 above D4 (62), then resolves UP to D5 (74) -> SuspensionError!
        // Bar 3 beat 0 jumps untied into P4 (69 above 64) -> DissonantDownbeat!
        val brokenFourth = listOf(67, 72, 72, 74, 69, 67, 69, 67, 71, 71, 72, 72)
        val issues = SpeciesCounterpointEngine.analyze(CounterpointSpecies.Fourth, cf, brokenFourth)
        val kinds = issues.map { it.kind }.toSet()
        assertTrue(CounterpointViolationKind.SuspensionError in kinds)
        assertTrue(CounterpointViolationKind.DissonantDownbeat in kinds)
    }

    @Test
    fun detectsParallelFifthsAndDissonantDownbeat() {
        val cf = listOf(60, 62, 65, 64, 62, 60)
        // Bar 0 P5 -> Bar 1 P5 (69-62=7) parallel 5th; Bar 2 P4 dissonant downbeat (70-65=5)
        val broken = listOf(67, 69, 70, 72, 71, 72)
        val issues = SpeciesCounterpointEngine.analyze(CounterpointSpecies.First, cf, broken)
        val kinds = issues.map { it.kind }.toSet()
        assertTrue(CounterpointViolationKind.ParallelPerfect in kinds)
        assertTrue(CounterpointViolationKind.DissonantDownbeat in kinds)
    }

    @Test
    fun detectsInvalidWeakBeatDissonanceAndCrossing() {
        val cf = listOf(60, 62, 65, 64, 62, 60)
        // Bar 0: beat 1 jumps into M7 dissonance (67 -> 71 over 60) instead of stepwise passing;
        // Bar 3: beat 0 crosses below E4 (64) to D4 (62).
        val broken = listOf(67, 71, 65, 67, 69, 72, 62, 64, 69, 71, 72, 72)
        val issues = SpeciesCounterpointEngine.analyze(CounterpointSpecies.Second, cf, broken)
        val kinds = issues.map { it.kind }.toSet()
        assertTrue(CounterpointViolationKind.BadWeakBeat in kinds)
        assertTrue(CounterpointViolationKind.VoiceCrossing in kinds)
    }

    @Test
    fun detectsTritoneLeapAndInvalidCadence() {
        val cf = listOf(60, 62, 65, 64, 62, 60)
        // Tritone 65 -> 71 at bar 2, cadence on G4 (P5) instead of stepwise octave
        val broken = listOf(67, 65, 71, 72, 71, 67)
        val issues = SpeciesCounterpointEngine.analyze(CounterpointSpecies.First, cf, broken)
        val kinds = issues.map { it.kind }.toSet()
        assertTrue(CounterpointViolationKind.BadMelodicLeap in kinds)
        assertTrue(CounterpointViolationKind.CadenceError in kinds)
    }

    @Test
    fun playbackBuilderProducesExpectedEventCounts() {
        SpeciesCounterpointEngine.presets.forEach { preset ->
            val chords = SpeciesCounterpointEngine.buildPlaybackChords(
                species = preset.species,
                cantusMidis = preset.cantusMidis,
                counterpointMidis = preset.cleanCounterpoint,
            )
            assertEquals(preset.cleanCounterpoint.size, chords.size)
            assertTrue(chords.all { it.size == 2 && it[0] <= it[1] })
        }
    }
}
