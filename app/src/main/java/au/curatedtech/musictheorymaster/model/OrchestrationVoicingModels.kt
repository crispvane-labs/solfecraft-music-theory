package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class ChamberEnsemble(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    StringQuartet("strings", "String Quartet (Vln I/II, Vla, Vc)", "Strings"),
    WoodwindQuartet("woodwinds", "Woodwind Quartet (Fl, Ob, Cl, Bsn)", "Woodwinds"),
    BrassQuartet("brass", "Brass Quartet (Tpt, Hrn, Tbn, Tba)", "Brass"),
    MixedChamber("mixed", "Mixed Chamber (Fl, Vln, Hrn, Vc)", "Mixed"),
}

enum class VoicingDistribution(
    val id: String,
    val label: String,
    val shortLabel: String,
    val tip: String,
) {
    Juxtaposition(
        id = "juxtaposition",
        label = "Juxtaposition (Blocked)",
        shortLabel = "Juxtaposition",
        tip = "Stacks voices in adjacent chordal steps inside each choir's focal register.",
    ),
    Interlocking(
        id = "interlocking",
        label = "Interlocking (Timbral Weave)",
        shortLabel = "Interlocking",
        tip = "Crosses inner harmonic degrees between pairs so contrasting woodwind/brass timbres fuse.",
    ),
    Enclosure(
        id = "enclosure",
        label = "Enclosure (Outer Halo)",
        shortLabel = "Enclosure",
        tip = "Surrounds inner voices with an open outer octave frame for orchestral depth.",
    ),
    OctaveSpread(
        id = "octave_spread",
        label = "Octave-Spread (Spacious)",
        shortLabel = "Octave Spread",
        tip = "Anchors Bass deep below wide overtone spacing up top for luminous clarity.",
    ),
}

enum class TessituraRating(val label: String) {
    DarkLow("Dark / Low"),
    SweetSpot("Sweet Spot"),
    BrightHigh("Bright / High"),
    OutOfRange("Out of Range"),
}

data class InstrumentSpec(
    val name: String,
    val minMidi: Int,
    val maxMidi: Int,
    val sweetMinMidi: Int,
    val sweetMaxMidi: Int,
)

data class InstrumentAssignment(
    val instrumentName: String,
    val assignedMidi: Int,
    val noteLabel: String,
    val minMidi: Int,
    val maxMidi: Int,
    val sweetMinMidi: Int,
    val sweetMaxMidi: Int,
    val rating: TessituraRating,
)

data class OrchestrationScorecard(
    val assignments: List<InstrumentAssignment>,
    val balanceScorePercent: Int,
    val summary: String,
)

/**
 * Pure-Kotlin 4-part orchestral scoring & tessitura analyzer across String, Woodwind, Brass, and Mixed ensembles.
 * Strictly clamps every note within instrument physical bounds (`28..96`) and caps voices (`<= 8`).
 */
object OrchestrationVoicingEngine {

    const val MAX_VOICES = 8
    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "D" to 2,
        "E♭" to 3,
        "F" to 5,
        "G" to 7,
        "B♭" to 10,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(21, 108)
        val pc = ((safe % 12) + 12) % 12
        val oct = (safe / 12) - 1
        return "${sharpNames[pc]}$oct"
    }

    private fun specsFor(ensemble: ChamberEnsemble): List<InstrumentSpec> = when (ensemble) {
        ChamberEnsemble.StringQuartet -> listOf(
            InstrumentSpec("Violin I", minMidi = 55, maxMidi = 96, sweetMinMidi = 64, sweetMaxMidi = 84),
            InstrumentSpec("Violin II", minMidi = 55, maxMidi = 88, sweetMinMidi = 59, sweetMaxMidi = 76),
            InstrumentSpec("Viola", minMidi = 48, maxMidi = 79, sweetMinMidi = 52, sweetMaxMidi = 70),
            InstrumentSpec("Cello", minMidi = 36, maxMidi = 72, sweetMinMidi = 40, sweetMaxMidi = 60),
        )
        ChamberEnsemble.WoodwindQuartet -> listOf(
            InstrumentSpec("Flute", minMidi = 60, maxMidi = 96, sweetMinMidi = 69, sweetMaxMidi = 86),
            InstrumentSpec("Oboe", minMidi = 58, maxMidi = 88, sweetMinMidi = 62, sweetMaxMidi = 78),
            InstrumentSpec("B♭ Clarinet", minMidi = 50, maxMidi = 86, sweetMinMidi = 55, sweetMaxMidi = 74),
            InstrumentSpec("Bassoon", minMidi = 34, maxMidi = 70, sweetMinMidi = 38, sweetMaxMidi = 58),
        )
        ChamberEnsemble.BrassQuartet -> listOf(
            InstrumentSpec("B♭ Trumpet", minMidi = 52, maxMidi = 84, sweetMinMidi = 60, sweetMaxMidi = 76),
            InstrumentSpec("French Horn", minMidi = 41, maxMidi = 77, sweetMinMidi = 48, sweetMaxMidi = 67),
            InstrumentSpec("Trombone", minMidi = 40, maxMidi = 72, sweetMinMidi = 45, sweetMaxMidi = 62),
            InstrumentSpec("Tuba", minMidi = 28, maxMidi = 58, sweetMinMidi = 34, sweetMaxMidi = 48),
        )
        ChamberEnsemble.MixedChamber -> listOf(
            InstrumentSpec("Flute", minMidi = 60, maxMidi = 96, sweetMinMidi = 69, sweetMaxMidi = 86),
            InstrumentSpec("Violin", minMidi = 55, maxMidi = 96, sweetMinMidi = 62, sweetMaxMidi = 81),
            InstrumentSpec("French Horn", minMidi = 41, maxMidi = 77, sweetMinMidi = 50, sweetMaxMidi = 67),
            InstrumentSpec("Cello", minMidi = 36, maxMidi = 72, sweetMinMidi = 40, sweetMaxMidi = 60),
        )
    }

    fun scoreEnsemble(
        ensemble: ChamberEnsemble,
        distribution: VoicingDistribution,
        keyRootPc: Int,
        minorChord: Boolean = false,
    ): OrchestrationScorecard {
        val cleanPc = normalizePc(keyRootPc)
        val thirdSt = if (minorChord) 3 else 4
        val specs = specsFor(ensemble).take(MAX_VOICES)
        val isBassHeavy = ensemble == ChamberEnsemble.BrassQuartet

        // Voices listed Top -> Bottom matching specs indices 0..3
        val candidateMidis: List<Int> = when (distribution) {
            VoicingDistribution.Juxtaposition -> listOf(
                (if (isBassHeavy) 60 else 72) + cleanPc,
                (if (isBassHeavy) 55 else 67) + cleanPc,
                (if (isBassHeavy) 48 else 60) + cleanPc + thirdSt,
                (if (isBassHeavy) 36 else 48) + cleanPc,
            )
            VoicingDistribution.Interlocking -> listOf(
                72 + cleanPc + thirdSt,
                60 + cleanPc,
                55 + cleanPc + if (isBassHeavy) -12 else 0,
                (if (isBassHeavy) 36 else 48) + cleanPc,
            )
            VoicingDistribution.Enclosure -> listOf(
                72 + cleanPc + 7,
                60 + cleanPc + thirdSt,
                60 + cleanPc,
                (if (isBassHeavy) 36 else 48) + cleanPc,
            )
            VoicingDistribution.OctaveSpread -> listOf(
                84 + cleanPc,
                72 + cleanPc + thirdSt,
                60 + cleanPc + 7,
                36 + cleanPc,
            )
        }

        val assignments = specs.mapIndexed { idx, spec ->
            var midi = candidateMidis.getOrElse(idx) { 60 }
            while (midi < spec.minMidi && midi + 12 <= spec.maxMidi) midi += 12
            while (midi > spec.maxMidi && midi - 12 >= spec.minMidi) midi -= 12
            midi = midi.coerceIn(spec.minMidi.coerceAtLeast(28), spec.maxMidi.coerceAtMost(96))

            val rating = when {
                midi < spec.minMidi || midi > spec.maxMidi -> TessituraRating.OutOfRange
                midi in spec.sweetMinMidi..spec.sweetMaxMidi -> TessituraRating.SweetSpot
                midi < spec.sweetMinMidi -> TessituraRating.DarkLow
                else -> TessituraRating.BrightHigh
            }
            InstrumentAssignment(
                instrumentName = spec.name,
                assignedMidi = midi,
                noteLabel = noteLabel(midi),
                minMidi = spec.minMidi,
                maxMidi = spec.maxMidi,
                sweetMinMidi = spec.sweetMinMidi,
                sweetMaxMidi = spec.sweetMaxMidi,
                rating = rating,
            )
        }

        val perVoicePoints = assignments.sumOf { a ->
            when (a.rating) {
                TessituraRating.SweetSpot -> 25
                TessituraRating.DarkLow, TessituraRating.BrightHigh -> 17
                TessituraRating.OutOfRange -> 0
            }
        }
        val sweetCount = assignments.count { it.rating == TessituraRating.SweetSpot }
        val score = perVoicePoints.coerceIn(0, 100)
        val summary = if (sweetCount == assignments.size) {
            "Optimal orchestral blend — all 4 instruments sit squarely inside core resonant tessituras."
        } else {
            "$sweetCount/4 voices in core sweet spot; outer registers color the ${distribution.shortLabel} blend."
        }

        return OrchestrationScorecard(
            assignments = assignments,
            balanceScorePercent = score,
            summary = summary,
        )
    }

    fun exportMidi(
        title: String,
        scorecard: OrchestrationScorecard,
    ): ByteArray {
        val midis = scorecard.assignments.map { it.assignedMidi.coerceIn(28, 96) }.take(MAX_VOICES).sorted()
        return StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(midis),
            bpm = 76,
            beatsPerChord = 4,
            trackName = title.ifBlank { "Orchestration Voicing" },
        )
    }

    fun exportMusicXml(
        title: String,
        scorecard: OrchestrationScorecard,
    ): String {
        val midis = scorecard.assignments.map { it.assignedMidi.coerceIn(28, 96) }.take(MAX_VOICES).sorted()
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = listOf(midis),
            title = title.ifBlank { "Orchestration Blend" },
            bpm = 76,
        )
    }
}
