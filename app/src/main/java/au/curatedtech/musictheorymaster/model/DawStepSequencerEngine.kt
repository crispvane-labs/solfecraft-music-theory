package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.roundToInt

enum class SequencerLane(val label: String, val pitchOffsetSemitones: Int) {
    Melody("Melody", 24),
    Chord("Chords", 12),
    Bass("Bass", 0),
    Perc("Pulse", 31),
}

data class StepSequencerPreset(
    val id: String,
    val title: String,
    val bpm: Int,
    val keyPc: Int,
    val targetSteps: Map<SequencerLane, Set<Int>>,
)

data class EarBeatScore(
    val matchPercent: Int,
    val matchedSteps: Int,
    val totalTargetSteps: Int,
    val summary: String,
)

object DawStepSequencerEngine {

    const val STEP_COUNT = 8

    val presets: List<StepSequencerPreset> = listOf(
        StepSequencerPreset(
            id = "seq_four_floor",
            title = "Four-on-the-Floor Synth Groove",
            bpm = 112,
            keyPc = 0,
            targetSteps = mapOf(
                SequencerLane.Bass to setOf(0, 2, 4, 6),
                SequencerLane.Chord to setOf(1, 5),
                SequencerLane.Melody to setOf(0, 3, 6),
                SequencerLane.Perc to setOf(0, 2, 4, 6),
            ),
        ),
        StepSequencerPreset(
            id = "seq_neosoul_pocket",
            title = "Syncopated Rhodes & Sub Pocket",
            bpm = 92,
            keyPc = 5,
            targetSteps = mapOf(
                SequencerLane.Bass to setOf(0, 3, 5),
                SequencerLane.Chord to setOf(0, 4, 7),
                SequencerLane.Melody to setOf(2, 5, 7),
                SequencerLane.Perc to setOf(2, 6),
            ),
        ),
        StepSequencerPreset(
            id = "seq_halftime_pulse",
            title = "Half-Time Minor Trap Pulse",
            bpm = 132,
            keyPc = 9,
            targetSteps = mapOf(
                SequencerLane.Bass to setOf(0, 4, 7),
                SequencerLane.Chord to setOf(0, 4),
                SequencerLane.Melody to setOf(1, 3, 6),
                SequencerLane.Perc to setOf(4),
            ),
        ),
    )

    fun toggleStep(
        current: Map<SequencerLane, Set<Int>>,
        lane: SequencerLane,
        stepIndex: Int,
    ): Map<SequencerLane, Set<Int>> {
        val cleanStep = stepIndex.coerceIn(0, STEP_COUNT - 1)
        val out = current.toMutableMap()
        val laneSet = out[lane].orEmpty().toMutableSet()
        if (cleanStep in laneSet) laneSet.remove(cleanStep) else laneSet.add(cleanStep)
        out[lane] = laneSet
        return out
    }

    fun evaluateReconstruction(
        target: Map<SequencerLane, Set<Int>>,
        user: Map<SequencerLane, Set<Int>>,
    ): EarBeatScore {
        var totalTarget = 0
        var hits = 0
        var falsePos = 0
        SequencerLane.entries.forEach { lane ->
            val tSet = target[lane].orEmpty()
            val uSet = user[lane].orEmpty()
            totalTarget += tSet.size
            hits += tSet.intersect(uSet).size
            falsePos += (uSet - tSet).size
        }
        val denom = (totalTarget + falsePos).coerceAtLeast(1)
        val pct = ((hits.toDouble() / denom) * 100.0).roundToInt().coerceIn(0, 100)
        val summary = "Matched $hits / $totalTarget beat steps ($pct%)"
        return EarBeatScore(pct, hits, totalTarget, summary)
    }

    fun stepsToMidiChords(
        steps: Map<SequencerLane, Set<Int>>,
        keyPitchClass: Int,
    ): List<List<Int>> {
        val base = 36 + (((keyPitchClass % 12) + 12) % 12)
        val seq = mutableListOf<List<Int>>()
        for (step in 0 until STEP_COUNT) {
            val stepNotes = mutableListOf<Int>()
            if (step in steps[SequencerLane.Bass].orEmpty()) {
                stepNotes.add(base)
            }
            if (step in steps[SequencerLane.Chord].orEmpty()) {
                stepNotes.addAll(listOf(base + 12, base + 16, base + 19))
            }
            if (step in steps[SequencerLane.Melody].orEmpty()) {
                val melodyScale = listOf(24, 26, 28, 31, 33, 36, 31, 28)
                stepNotes.add(base + melodyScale[step])
            }
            if (step in steps[SequencerLane.Perc].orEmpty()) {
                stepNotes.add(base + 31)
            }
            if (stepNotes.isNotEmpty()) {
                seq.add(stepNotes.map { it.coerceIn(21, 108) }.distinct().sorted())
            }
        }
        return seq.ifEmpty { listOf(listOf(base + 12)) }
    }

    fun exportPatternToMidi(
        steps: Map<SequencerLane, Set<Int>>,
        keyPitchClass: Int,
        bpm: Int = 110,
        trackName: String = "Phase 2 Step Groove",
    ): ByteArray {
        val chords = stepsToMidiChords(steps, keyPitchClass)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = bpm,
            beatsPerChord = 1,
            trackName = trackName,
        )
    }
}
