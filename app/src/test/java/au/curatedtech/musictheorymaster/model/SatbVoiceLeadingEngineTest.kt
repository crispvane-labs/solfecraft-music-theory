package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SatbVoiceLeadingEngineTest {

    @Test
    fun allBuiltInPresetsHaveZeroVoiceLeadingViolations() {
        SatbVoiceLeadingEngine.presets.forEach { preset ->
            val issues = SatbVoiceLeadingEngine.analyzeProgression(preset.chords, preset.tonicPc)
            assertTrue(
                "Preset ${preset.id} had unexpected issues: $issues",
                issues.isEmpty(),
            )
        }
    }

    @Test
    fun detectsParallelFifthsParallelOctavesCrossingSpacingDoubledLeadingToneAndUnresolvedSeventh() {
        val parallel5ths = listOf(
            SatbChordVoicing("I", 48, 55, 64, 72),
            SatbChordVoicing("V", 43, 50, 62, 71),
        )
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(parallel5ths)
                .any { it.kind == VoiceLeadingViolationKind.ParallelFifths },
        )

        val parallelOctaves = listOf(
            SatbChordVoicing("IV", 41, 57, 65, 69),
            SatbChordVoicing("V", 43, 59, 67, 74),
        )
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(parallelOctaves)
                .any { it.kind == VoiceLeadingViolationKind.ParallelOctaves },
        )

        val crossing = listOf(SatbChordVoicing("I", 48, 65, 64, 72))
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(crossing)
                .any { it.kind == VoiceLeadingViolationKind.VoiceCrossing },
        )

        val wideSpacing = listOf(SatbChordVoicing("I", 48, 55, 60, 76))
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(wideSpacing)
                .any { it.kind == VoiceLeadingViolationKind.SpacingExceedsOctave },
        )

        val doubledLeading = listOf(SatbChordVoicing("V", 43, 59, 62, 71))
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(doubledLeading)
                .any { it.kind == VoiceLeadingViolationKind.DoubledLeadingTone },
        )

        val unresolvedSeventh = listOf(
            SatbChordVoicing("V7", 43, 55, 65, 71, isDominantSeventh = true, seventhPc = 5),
            SatbChordVoicing("I", 48, 55, 67, 72), // F4 jumped to G4 (+2) instead of E4 (-1)
        )
        assertTrue(
            SatbVoiceLeadingEngine.analyzeProgression(unresolvedSeventh)
                .any { it.kind == VoiceLeadingViolationKind.UnresolvedSeventh },
        )
    }

    @Test
    fun allFixDrillsFlagExpectedFaultAndCorrectedChordsPassCleanly() {
        SatbVoiceLeadingEngine.fixDrills.forEach { drill ->
            val brokenIssues = SatbVoiceLeadingEngine.analyzeProgression(drill.brokenChords)
            assertTrue(
                "Drill ${drill.id} missing ${drill.expectedIssueKind}: $brokenIssues",
                brokenIssues.any { it.kind == drill.expectedIssueKind },
            )
            val fixedIssues = SatbVoiceLeadingEngine.analyzeProgression(drill.correctedChords)
            assertEquals("Fixed drill ${drill.id} should be clean", emptyList<VoiceLeadingIssue>(), fixedIssues)
        }
    }
}
