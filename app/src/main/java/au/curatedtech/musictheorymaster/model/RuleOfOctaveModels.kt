package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class OctaveMode(val label: String) {
    Major("Major"),
    Minor("Minor"),
}

enum class OctaveDirection(val label: String, val shortLabel: String) {
    Ascending("Ascending (1 → 8)", "Asc 1→8"),
    Descending("Descending (8 → 1)", "Desc 8→1"),
}

data class ContinuoStep(
    val scaleDegreeLabel: String,
    val figuredBassSymbol: String,
    val chordQualityLabel: String,
    val bassMidi: Int,
    val tenorMidi: Int,
    val altoMidi: Int,
    val sopranoMidi: Int,
    val voiceNoteSummary: String,
) {
    val midis: List<Int>
        get() = listOf(bassMidi, tenorMidi, altoMidi, sopranoMidi)

    fun toSatbVoicing(): SatbChordVoicing = SatbChordVoicing(
        romanLabel = figuredBassSymbol,
        bassMidi = bassMidi,
        tenorMidi = tenorMidi,
        altoMidi = altoMidi,
        sopranoMidi = sopranoMidi,
    )
}

data class RuleOfOctaveRealization(
    val keyRootPc: Int,
    val keyLabel: String,
    val mode: OctaveMode,
    val direction: OctaveDirection,
    val steps: List<ContinuoStep>,
    val pedagogyNote: String,
)

data class ContinuoQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object RuleOfOctaveEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 1 to "D♭", 2 to "D", 3 to "E♭",
        4 to "E", 5 to "F", 6 to "G♭", 7 to "G",
        8 to "A♭", 9 to "A", 10 to "B♭", 11 to "B",
    )

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val norm = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
    }

    private fun noteName(midi: Int, flats: Boolean): String {
        val m = midi.coerceIn(36, 84)
        return pcName(m % 12, flats) + ((m / 12) - 1)
    }

    private data class OctaveSpec(
        val degreeLbl: String,
        val bassOffsetSt: Int,
        val figure: String,
        val harmonyName: String,
        val intervalsAboveBass: List<Int>,
    )

    private val majorAscendingSpecs = listOf(
        OctaveSpec("1", 0, "5/3", "I Root", listOf(12, 16, 19)),
        OctaveSpec("2", 2, "6/4/3", "V4/3", listOf(9, 15, 17)),
        OctaveSpec("3", 4, "6", "I6", listOf(8, 15, 20)),
        OctaveSpec("4", 5, "6/5", "ii6/5", listOf(9, 14, 17)),
        OctaveSpec("5", 7, "5/3", "V Root", listOf(12, 16, 19)),
        OctaveSpec("6", 9, "6", "IV6", listOf(8, 15, 20)),
        OctaveSpec("7", 11, "6/5", "V6/5", listOf(8, 13, 18)),
        OctaveSpec("8", 12, "5/3", "I8 Root", listOf(12, 16, 19)),
    )

    private val majorDescendingSpecs = listOf(
        OctaveSpec("8", 12, "5/3", "I8 Root", listOf(12, 16, 19)),
        OctaveSpec("7", 11, "6", "V6", listOf(8, 15, 20)),
        OctaveSpec("6", 9, "6/4/3", "V4/3 of V", listOf(10, 15, 18)),
        OctaveSpec("5", 7, "5/3", "V Root", listOf(12, 16, 19)),
        OctaveSpec("4", 5, "6/4/2", "V4/2", listOf(10, 14, 18)),
        OctaveSpec("3", 4, "6", "I6", listOf(8, 15, 20)),
        OctaveSpec("2", 2, "6/4/3", "V4/3", listOf(9, 15, 17)),
        OctaveSpec("1", 0, "5/3", "I Root", listOf(12, 16, 19)),
    )

    private val minorAscendingSpecs = listOf(
        OctaveSpec("1", 0, "5/3", "i Root", listOf(12, 15, 19)),
        OctaveSpec("2", 2, "6/4/3", "V4/3", listOf(9, 14, 17)),
        OctaveSpec("♭3", 3, "6", "i6", listOf(9, 16, 21)),
        OctaveSpec("4", 5, "6/5", "iv / iiø6/5", listOf(9, 14, 17)),
        OctaveSpec("5", 7, "5/♯3", "V Major", listOf(12, 16, 19)),
        OctaveSpec("♮6", 9, "6", "IV6", listOf(8, 15, 20)),
        OctaveSpec("♮7", 11, "6/5", "V6/5", listOf(8, 13, 18)),
        OctaveSpec("8", 12, "5/3", "i8 Root", listOf(12, 15, 19)),
    )

    private val minorDescendingSpecs = listOf(
        OctaveSpec("8", 12, "5/3", "i8 Root", listOf(12, 15, 19)),
        OctaveSpec("♭7", 10, "6", "v6 / VII", listOf(9, 16, 21)),
        OctaveSpec("♭6", 8, "6/4/♯3", "Fr/iv 4/3", listOf(11, 15, 20)),
        OctaveSpec("5", 7, "5/♯3", "V Major", listOf(12, 16, 19)),
        OctaveSpec("4", 5, "6/4/2", "V4/2", listOf(10, 14, 18)),
        OctaveSpec("♭3", 3, "6", "i6", listOf(9, 16, 21)),
        OctaveSpec("2", 2, "6/4/3", "V4/3", listOf(9, 14, 17)),
        OctaveSpec("1", 0, "5/3", "i Root", listOf(12, 15, 19)),
    )

    fun realize(
        keyRootPc: Int,
        mode: OctaveMode,
        direction: OctaveDirection,
    ): RuleOfOctaveRealization {
        val normPc = ((keyRootPc % 12) + 12) % 12
        val flats = preferFlats(normPc) || mode == OctaveMode.Minor
        val rootLbl = pcName(normPc, flats)
        val bassAnchor = (48 + normPc).let { if (it > 55) it - 12 else it }

        val specs = when {
            mode == OctaveMode.Major && direction == OctaveDirection.Ascending -> majorAscendingSpecs
            mode == OctaveMode.Major && direction == OctaveDirection.Descending -> majorDescendingSpecs
            mode == OctaveMode.Minor && direction == OctaveDirection.Ascending -> minorAscendingSpecs
            else -> minorDescendingSpecs
        }

        val realized = specs.map { sp ->
            val b = (bassAnchor + sp.bassOffsetSt).coerceIn(36, 84)
            val t = (b + sp.intervalsAboveBass[0]).coerceIn(36, 84)
            val a = (b + sp.intervalsAboveBass[1]).coerceIn(36, 84)
            val s = (b + sp.intervalsAboveBass[2]).coerceIn(36, 84)
            ContinuoStep(
                scaleDegreeLabel = sp.degreeLbl,
                figuredBassSymbol = sp.figure,
                chordQualityLabel = sp.harmonyName,
                bassMidi = b,
                tenorMidi = t,
                altoMidi = a,
                sopranoMidi = s,
                voiceNoteSummary = listOf(b, t, a, s).joinToString("–") { noteName(it, flats) },
            )
        }

        val pedagogy = when {
            mode == OctaveMode.Major && direction == OctaveDirection.Ascending ->
                "Major Ascending: 1 & 5 receive stable 5/3 triads; 3 & 6 get light 6 chords; 2 takes 6/4/3 and 4 & 7 carry 6/5 tension."
            mode == OctaveMode.Major && direction == OctaveDirection.Descending ->
                "Major Descending: degree 6 uses secondary dominant 6/4/3 (#4 leading to 5), and degree 4 adds 4/2 seventh resolving down to I6."
            mode == OctaveMode.Minor && direction == OctaveDirection.Ascending ->
                "Minor Ascending: melodic raised ♮6 and raised leading-tone ♮7 carry 6 and 6/5 into tonic octave; V uses major ♯3."
            else ->
                "Minor Descending: natural ♭7 and ♭6 introduce Phrygian/augmented-6th intensity before V♯3 and passing V4/2 onto i6."
        }

        return RuleOfOctaveRealization(
            keyRootPc = normPc,
            keyLabel = "$rootLbl ${mode.label}",
            mode = mode,
            direction = direction,
            steps = realized,
            pedagogyNote = pedagogy,
        )
    }

    fun exportMidi(realization: RuleOfOctaveRealization): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = realization.steps.map { it.midis },
            bpm = 76,
            beatsPerChord = 2,
            trackName = "Regola ${realization.keyLabel}",
        )

    fun exportMusicXml(realization: RuleOfOctaveRealization): String =
        MusicXmlWriter.encodeSatbToMusicXml(
            chords = realization.steps.map { it.toSatbVoicing() },
            title = "Rule of Octave ${realization.keyLabel}",
            bpm = 76,
            preferFlats = preferFlats(realization.keyRootPc),
        )

    val quizQuestions: List<ContinuoQuizQuestion> = listOf(
        ContinuoQuizQuestion(
            id = "roo_q1",
            prompt = "In 18th-century Regola dell'Ottava (Rule of the Octave), which two bass degrees normally carry stable 5/3 root-position triads?",
            options = listOf("Scale degrees 1 (Tonic) and 5 (Dominant)", "Scale degrees 2 and 7", "Scale degrees 3 and 6", "Scale degrees 4 and 6"),
            correctIndex = 0,
            explanation = "In both major and minor, degrees 1 and 5 act as structural pillars carrying 5/3 root chords while passing degrees carry 6, 6/5, or 6/4/3.",
        ),
        ContinuoQuizQuestion(
            id = "roo_q2",
            prompt = "When the bass descends from degree 5 down to 4 and then 3 in Major Descending Regola dell'Ottava, what standard figure sits on degree 4?",
            options = listOf("6/4/2 (V4/2 third-inversion dominant 7th resolving to I6)", "5/3 triad", "Aug6", "ii° root"),
            correctIndex = 0,
            explanation = "Passing down 5 → 4 → 3 in the bass traditionally keeps the dominant chord in V4/2 over degree 4, pulling down to degree 3 (I6).",
        ),
        ContinuoQuizQuestion(
            id = "roo_q3",
            prompt = "What figure characterizes scale degree 2 (supertonic) in most Baroque Rule of the Octave harmonizations?",
            options = listOf("6/4/3 (V4/3, second inversion dominant seventh)", "5/3", "4/2", "7"),
            correctIndex = 0,
            explanation = "Both ascending (1–2–3) and descending (3–2–1) support degree 2 cleanly with a V4/3 (6/4/3) passing chord.",
        ),
        ContinuoQuizQuestion(
            id = "roo_q4",
            prompt = "In Minor Descending Regola dell'Ottava (e.g. A minor: A–G–F–E), what makes degree ♭6 (F) harmonically expressive?",
            options = listOf("♯4 (D♯) added above F creates an Augmented 6th / secondary dominant push to E (V)", "It stays purely tonic minor", "It drops to a tritone bass", "It eliminates the dominant chord"),
            correctIndex = 0,
            explanation = "Placing a raised #4 (or #6 in Bass figures) above ♭6 turns the step into a pre-dominant wedge straight onto degree 5 (V).",
        ),
        ContinuoQuizQuestion(
            id = "roo_q5",
            prompt = "What signature chord figure is placed over the ascending leading tone (scale degree 7) resolving directly to the upper octave?",
            options = listOf("6/5 (first inversion V6/5)", "5/3 root triad", "6/4", "4/2"),
            correctIndex = 0,
            explanation = "Degree 7 carries V6/5 (the chordal 7th = degree 4 resolving downward while degree 7 rises by semitone to 8).",
        ),
        ContinuoQuizQuestion(
            id = "roo_q6",
            prompt = "Which intervals above the bass are implied by the full Baroque figure 6/5 on scale degree 4 ascending?",
            options = listOf("Major/minor 6th, 5th, and 3rd (ii6/5)", "Root, 4th, and 2nd", "Root, 5th, and 3rd", "8va and P4 only"),
            correctIndex = 0,
            explanation = "6/5 stands for 6/5/3 above the bass, creating ii6/5 on degree 4 ascending straight into V on degree 5.",
        ),
    )
}
