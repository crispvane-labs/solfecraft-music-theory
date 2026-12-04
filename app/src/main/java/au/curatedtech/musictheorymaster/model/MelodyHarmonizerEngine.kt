package au.curatedtech.musictheorymaster.model

enum class VocalRangePreset(
    val label: String,
    val minMidi: Int,
    val maxMidi: Int,
    val tessituraSummary: String,
) {
    Soprano("Soprano", 60, 81, "C4–A5"),
    Alto("Alto", 55, 76, "G3–E5"),
    Tenor("Tenor", 48, 69, "C3–A4"),
    Baritone("Baritone", 45, 65, "A2–F4"),
    Bass("Bass", 40, 60, "E2–C4"),
}

enum class HarmonizationCategory(val label: String) {
    Diatonic("Diatonic"),
    ModalInterchange("Borrowed Mode"),
    SecondaryDominant("Secondary Dom"),
}

data class MelodyHarmonizationOption(
    val id: String,
    val romanLabel: String,
    val chordSymbol: String,
    val category: HarmonizationCategory,
    val voiceLeadingNote: String,
    val midiNotes: List<Int>,
)

data class VocalTranspositionResult(
    val semitoneShift: Int,
    val transposedMidiNotes: List<Int>,
    val transposedLabels: List<String>,
    val fitsComfortably: Boolean,
    val summary: String,
)

data class StarterMelodyPreset(
    val id: String,
    val title: String,
    val defaultKeyPc: Int,
    val midiNotes: List<Int>,
)

object MelodyHarmonizerEngine {

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val starterMelodies: List<StarterMelodyPreset> = listOf(
        StarterMelodyPreset("lyric_rise", "Lyric Hook (C–E–G#–A–G)", 0, listOf(60, 64, 68, 69, 67)),
        StarterMelodyPreset("folk_arch", "Stepwise Verse (D–F#–G–A–F#)", 2, listOf(62, 66, 67, 69, 66)),
        StarterMelodyPreset("soul_turn", "Warm Bridge (F–A–C–Bb–A)", 5, listOf(65, 69, 72, 70, 69)),
    )

    private data class CandidateTemplate(
        val id: String,
        val roman: String,
        val rootOffset: Int,
        val intervals: List<Int>,
        val suffix: String,
        val category: HarmonizationCategory,
        val whyTemplate: String,
    )

    private val catalog: List<CandidateTemplate> = listOf(
        CandidateTemplate("I", "I", 0, listOf(0, 4, 7), "", HarmonizationCategory.Diatonic, "Anchors melody on stable tonic triad."),
        CandidateTemplate("vi", "vi", 9, listOf(0, 3, 7), "m", HarmonizationCategory.Diatonic, "Shares two tones with I for deceptive lyric warmth."),
        CandidateTemplate("IV", "IV", 5, listOf(0, 4, 7), "", HarmonizationCategory.Diatonic, "Subdominant lift opening melodic headroom."),
        CandidateTemplate("ii7", "ii7", 2, listOf(0, 3, 7, 10), "m7", HarmonizationCategory.Diatonic, "Smooth predominant step preparing dominant resolution."),
        CandidateTemplate("V7", "V7", 7, listOf(0, 4, 7, 10), "7", HarmonizationCategory.Diatonic, "Tritone drive pulling toward tonic resolution."),
        CandidateTemplate("iii", "iii", 4, listOf(0, 3, 7), "m", HarmonizationCategory.Diatonic, "Mediant color framing leading-tone or 5th melody notes."),
        CandidateTemplate("bVI", "♭VI", 8, listOf(0, 4, 7), "", HarmonizationCategory.ModalInterchange, "Parallel-minor lift keeping tonic or raised-5 color."),
        CandidateTemplate("bVII", "♭VII", 10, listOf(0, 4, 7), "", HarmonizationCategory.ModalInterchange, "Mixolydian backdoor cadence supporting scale step 2/4/b7."),
        CandidateTemplate("iv", "iv", 5, listOf(0, 3, 7), "m", HarmonizationCategory.ModalInterchange, "Poignant chromatic drop (♭6 -> 5) under tonic/4th."),
        CandidateTemplate("bIII", "♭III", 3, listOf(0, 4, 7), "", HarmonizationCategory.ModalInterchange, "Borrowed mediant widening minor-inflected hook."),
        CandidateTemplate("V7_V", "V7/V", 2, listOf(0, 4, 7, 10), "7", HarmonizationCategory.SecondaryDominant, "Secondary dominant tonicizing V via raised #4."),
        CandidateTemplate("V7_vi", "V7/vi", 4, listOf(0, 4, 7, 10), "7", HarmonizationCategory.SecondaryDominant, "Secondary dominant brightening relative minor pull (#5 -> 6)."),
        CandidateTemplate("V7_ii", "V7/ii", 9, listOf(0, 4, 7, 10), "7", HarmonizationCategory.SecondaryDominant, "Secondary dominant aiming stepwise toward ii."),
    )

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val octave = (clean / 12) - 1
        val name = if (preferFlats) flatNames[pc] else sharpNames[pc]
        return "$name$octave"
    }

    fun recommendHarmonizations(
        melodyMidi: Int,
        keyPitchClass: Int,
        preferFlats: Boolean = false,
    ): List<MelodyHarmonizationOption> {
        val cleanKey = ((keyPitchClass % 12) + 12) % 12
        val targetPc = ((melodyMidi % 12) + 12) % 12
        val matches = catalog.filter { tpl ->
            val pcs = tpl.intervals.map { (cleanKey + tpl.rootOffset + it) % 12 }.toSet()
            targetPc in pcs
        }
        val chosen = matches.ifEmpty { catalog.take(3) }
        return chosen.map { tpl ->
            val chordRootPc = (cleanKey + tpl.rootOffset) % 12
            val rootName = if (preferFlats) flatNames[chordRootPc] else sharpNames[chordRootPc]
            val chordMidi = tpl.intervals.map { 48 + chordRootPc + it }
            MelodyHarmonizationOption(
                id = tpl.id,
                romanLabel = tpl.roman,
                chordSymbol = "$rootName${tpl.suffix}",
                category = tpl.category,
                voiceLeadingNote = "${noteLabel(melodyMidi, preferFlats)} fits ${tpl.roman} — ${tpl.whyTemplate}",
                midiNotes = chordMidi,
            )
        }
    }

    fun transposeMelodyForVocalRange(
        melodyMidiNotes: List<Int>,
        targetRange: VocalRangePreset,
        preferFlats: Boolean = false,
    ): VocalTranspositionResult {
        if (melodyMidiNotes.isEmpty()) {
            return VocalTranspositionResult(0, emptyList(), emptyList(), true, "No notes entered.")
        }
        val melMid = (melodyMidiNotes.min() + melodyMidiNotes.max()) / 2
        val rangeMid = (targetRange.minMidi + targetRange.maxMidi) / 2
        val shift = (rangeMid - melMid).coerceIn(-12, 12)
        val shifted = melodyMidiNotes.map { (it + shift).coerceIn(21, 108) }
        val fits = shifted.all { it in targetRange.minMidi..targetRange.maxMidi }
        val labels = shifted.map { noteLabel(it, preferFlats) }
        val signShift = if (shift > 0) "+$shift" else "$shift"
        val summary = "Shift $signShift st for ${targetRange.label} (${targetRange.tessituraSummary}): ${labels.joinToString(" ")}"
        return VocalTranspositionResult(
            semitoneShift = shift,
            transposedMidiNotes = shifted,
            transposedLabels = labels,
            fitsComfortably = fits,
            summary = summary,
        )
    }
}
