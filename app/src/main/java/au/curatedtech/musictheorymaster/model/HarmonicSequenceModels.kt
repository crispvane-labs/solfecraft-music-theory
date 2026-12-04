package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class HarmonicSequencePreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val description: String,
) {
    CircleOfFifthsDiatonic(
        id = "cof_diat",
        shortLabel = "Diatonic 5ths",
        label = "Diatonic Circle of 5ths (I–IV–vii°–iii–vi–ii–V–I)",
        description = "Baroque sequential bass descending in fifths / ascending in fourths with smooth 4-part voice leading.",
    ),
    CircleOfFifthsSecondaryDom(
        id = "cof_sec",
        shortLabel = "Sec. Dom. 5ths",
        label = "Applied Dominant 5ths (I–V7/IV–IV–V7/V–V7–I)",
        description = "Chromatic circle-of-5ths chain introducing secondary leading tones to propel each fifth resolution.",
    ),
    AscendingFiveSix(
        id = "asc_56",
        shortLabel = "Asc. 5–6",
        label = "Ascending 5–6 Sequence (I–I6–ii–ii6–iii–iii6–IV–V)",
        description = "Alternates 5/3 and 6/3 positions upward stepwise to eliminate parallel fifths.",
    ),
    DescendingFiveSixPachelbel(
        id = "desc_56",
        shortLabel = "Desc. 5–6 (Pachelbel)",
        label = "Descending 5–6 Sequence (I–V–vi–iii–IV–I6–ii6–V)",
        description = "Canon bass descending by 4th / leaping up a step while upper voices interlock across barlines.",
    ),
    ChromaticOmnibus(
        id = "omnibus",
        shortLabel = "Omnibus",
        label = "Voice-Exchange Chromatic Omnibus",
        description = "Contrary-motion chromatic wedge expanding outwards between bass and upper leading voice inside V7 harmony.",
    ),
}

enum class PedalPointKind(
    val id: String,
    val label: String,
    val bassOffsetSt: Int,
) {
    None("none", "No Pedal", -1),
    TonicPedal("tonic", "Tonic Pedal", 0),
    DominantPedal("dom", "Dom. Pedal", 7),
}

data class SequenceChordStep(
    val romanLabel: String,
    val bassMidi: Int,
    val tenorMidi: Int,
    val altoMidi: Int,
    val sopranoMidi: Int,
    val clashSemitonesAgainstPedal: Int,
) {
    val midis: List<Int>
        get() = listOf(bassMidi, tenorMidi, altoMidi, sopranoMidi)

    fun toSatbVoicing(): SatbChordVoicing = SatbChordVoicing(
        romanLabel = romanLabel,
        bassMidi = bassMidi,
        tenorMidi = tenorMidi,
        altoMidi = altoMidi,
        sopranoMidi = sopranoMidi,
    )
}

data class SequenceRealization(
    val keyLabel: String,
    val keyRootPc: Int,
    val preset: HarmonicSequencePreset,
    val pedal: PedalPointKind,
    val steps: List<SequenceChordStep>,
    val pedagogySummary: String,
)

data class SequenceQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object HarmonicSequenceEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val SHARP_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val DISSONANT_PC_DELTAS = setOf(1, 2, 6, 11)

    val keyOptions: List<Pair<Int, String>> = listOf(
        0 to "C", 2 to "D", 3 to "E♭", 5 to "F",
        7 to "G", 9 to "A", 10 to "B♭",
    )

    private fun preferFlats(pc: Int): Boolean = ((pc % 12) + 12) % 12 in setOf(1, 3, 5, 8, 10)

    private fun pcName(pc: Int, flats: Boolean): String {
        val norm = ((pc % 12) + 12) % 12
        return if (flats) FLAT_NAMES[norm] else SHARP_NAMES[norm]
    }

    private data class RawStepSpec(val roman: String, val offsetsSt: List<Int>)

    private val PRESET_STEPS: Map<HarmonicSequencePreset, List<RawStepSpec>> = mapOf(
        HarmonicSequencePreset.CircleOfFifthsDiatonic to listOf(
            RawStepSpec("I", listOf(0, 12, 16, 19)),
            RawStepSpec("IV", listOf(5, 12, 17, 21)),
            RawStepSpec("vii°", listOf(-1, 11, 14, 17)),
            RawStepSpec("iii", listOf(4, 11, 16, 19)),
            RawStepSpec("vi", listOf(-3, 9, 12, 16)),
            RawStepSpec("ii", listOf(2, 9, 14, 17)),
            RawStepSpec("V", listOf(-5, 7, 11, 14)),
            RawStepSpec("I", listOf(0, 7, 12, 16)),
        ),
        HarmonicSequencePreset.CircleOfFifthsSecondaryDom to listOf(
            RawStepSpec("I", listOf(0, 12, 16, 19)),
            RawStepSpec("V7/IV", listOf(0, 10, 16, 19)),
            RawStepSpec("IV", listOf(5, 12, 17, 21)),
            RawStepSpec("V7/V", listOf(2, 12, 18, 21)),
            RawStepSpec("V7", listOf(-5, 7, 11, 17)),
            RawStepSpec("I", listOf(0, 7, 12, 16)),
        ),
        HarmonicSequencePreset.AscendingFiveSix to listOf(
            RawStepSpec("I", listOf(0, 12, 16, 19)),
            RawStepSpec("I6", listOf(4, 12, 16, 21)),
            RawStepSpec("ii", listOf(2, 14, 17, 21)),
            RawStepSpec("ii6", listOf(5, 14, 17, 23)),
            RawStepSpec("iii", listOf(4, 16, 19, 23)),
            RawStepSpec("iii6", listOf(7, 16, 19, 24)),
            RawStepSpec("IV", listOf(5, 14, 17, 24)),
            RawStepSpec("V", listOf(7, 14, 19, 23)),
        ),
        HarmonicSequencePreset.DescendingFiveSixPachelbel to listOf(
            RawStepSpec("I", listOf(0, 12, 16, 19)),
            RawStepSpec("V", listOf(-5, 11, 14, 19)),
            RawStepSpec("vi", listOf(-3, 12, 16, 21)),
            RawStepSpec("iii", listOf(-8, 11, 16, 19)),
            RawStepSpec("IV", listOf(-7, 12, 17, 21)),
            RawStepSpec("I6", listOf(-8, 12, 16, 24)),
            RawStepSpec("ii6", listOf(-7, 9, 14, 21)),
            RawStepSpec("V", listOf(-5, 11, 14, 19)),
        ),
        HarmonicSequencePreset.ChromaticOmnibus to listOf(
            RawStepSpec("V4/2", listOf(5, 11, 14, 19)),
            RawStepSpec("I6 (♮3)", listOf(4, 12, 16, 19)),
            RawStepSpec("Ger+6/♯", listOf(3, 13, 16, 19)),
            RawStepSpec("V6/4", listOf(2, 14, 19, 23)),
            RawStepSpec("iiø7", listOf(5, 12, 14, 20)),
            RawStepSpec("V7", listOf(7, 11, 17, 19)),
            RawStepSpec("I", listOf(0, 12, 16, 24)),
        ),
    )

    fun realize(
        keyRootPc: Int,
        preset: HarmonicSequencePreset,
        pedal: PedalPointKind = PedalPointKind.None,
    ): SequenceRealization {
        val normPc = ((keyRootPc % 12) + 12) % 12
        val flats = preferFlats(normPc)
        val rootLbl = pcName(normPc, flats)
        val bassAnchor = (48 + normPc).let { if (it > 55) it - 12 else it }
        val pedalBass = if (pedal == PedalPointKind.None) {
            null
        } else {
            val candidate = (36 + normPc + pedal.bassOffsetSt)
            when {
                candidate < 36 -> candidate + 12
                candidate > 55 -> candidate - 12
                else -> candidate
            }
        }

        val rawSteps = PRESET_STEPS[preset] ?: PRESET_STEPS.getValue(HarmonicSequencePreset.CircleOfFifthsDiatonic)
        val steps = rawSteps.map { spec ->
            val rawBass = (bassAnchor + spec.offsetsSt[0]).coerceIn(36, 72)
            val b = pedalBass ?: rawBass
            val t = (bassAnchor + spec.offsetsSt[1]).coerceIn(43, 84)
            val a = (bassAnchor + spec.offsetsSt[2]).coerceIn(48, 84)
            val s = (bassAnchor + spec.offsetsSt[3]).coerceIn(52, 84)
            val clashCount = if (pedalBass == null) {
                0
            } else {
                listOf(t, a, s).count { upper ->
                    val pcDelta = (((upper - pedalBass) % 12) + 12) % 12
                    pcDelta in DISSONANT_PC_DELTAS
                }
            }
            SequenceChordStep(
                romanLabel = if (pedal == PedalPointKind.None) spec.roman else "${spec.roman}/ped",
                bassMidi = b,
                tenorMidi = t,
                altoMidi = a,
                sopranoMidi = s,
                clashSemitonesAgainstPedal = clashCount,
            )
        }

        val clashTotal = steps.sumOf { it.clashSemitonesAgainstPedal }
        val pedagogy = when (pedal) {
            PedalPointKind.None -> "${preset.description}"
            PedalPointKind.TonicPedal -> "Tonic Pedal ($rootLbl) sustains beneath ${steps.size} moving harmonies ($clashTotal upper-voice clashes creating pastoral/coda suspension release)."
            PedalPointKind.DominantPedal -> "Dominant Pedal (${pcName(normPc + 7, flats)}) anchors pre-cadential tension across ${steps.size} chords ($clashTotal dissonant cross-relations driving home to I)."
        }

        return SequenceRealization(
            keyLabel = "$rootLbl Major",
            keyRootPc = normPc,
            preset = preset,
            pedal = pedal,
            steps = steps,
            pedagogySummary = pedagogy,
        )
    }

    fun exportMidi(realization: SequenceRealization): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = realization.steps.map { it.midis },
            bpm = 84,
            beatsPerChord = 2,
            trackName = "Seq ${realization.keyLabel}",
        )

    fun exportMusicXml(realization: SequenceRealization): String =
        MusicXmlWriter.encodeSatbToMusicXml(
            chords = realization.steps.map { it.toSatbVoicing() },
            title = "${realization.preset.shortLabel} in ${realization.keyLabel}",
            bpm = 84,
            preferFlats = preferFlats(realization.keyRootPc),
        )

    val quizQuestions: List<SequenceQuizQuestion> = listOf(
        SequenceQuizQuestion(
            id = "seq_q1",
            prompt = "In a Baroque Ascending 5–6 sequence, why is a 6/3 chord inserted between adjacent 5/3 chords on rising scale steps?",
            options = listOf(
                "To break up consecutive root-position chords and eliminate forbidden parallel 5ths",
                "To force a tritone leap in the bass",
                "To double the leading tone on every beat",
                "To turn every step into an augmented triad",
            ),
            correctIndex = 0,
            explanation = "Alternating 5/3 and 6/3 shifts the 5th up to a 6th before the bass rises, creating clean step-wise voice leading free of parallel 5ths.",
        ),
        SequenceQuizQuestion(
            id = "seq_q2",
            prompt = "Which chord sequence famously opens Pachelbel's Canon in D (descending bass in alternating 4ths and rising 2nds)?",
            options = listOf(
                "Descending 5–6 (I – V – vi – iii – IV – I – IV/ii6 – V)",
                "Whole-tone planing",
                "Coltrane Giant Steps three-tonic cycle",
                "Ascending chromatic omnibus",
            ),
            correctIndex = 0,
            explanation = "Pachelbel's ground bass walks down a major third every two chords using the Descending 5–6 (Romanesca) schema: I–V–vi–iii–IV–I–ii6–V.",
        ),
        SequenceQuizQuestion(
            id = "seq_q3",
            prompt = "When upper chords move above a sustained Tonic or Dominant Pedal Point, what rule governs the clashes created against the bass?",
            options = listOf(
                "The pedal begins and ends as a chord tone, while middle harmonies may clash freely as non-chord tones",
                "Every single chord above a pedal must belong strictly to a triad on that bass note",
                "A pedal point may never last longer than half a beat",
                "Upper voices must stay muted during the pedal",
            ),
            correctIndex = 0,
            explanation = "Pedal points anchor consonance at the start and end; intermediate dissonant chords against the held bass are analytically bracketed as non-functional pedal embellishments.",
        ),
        SequenceQuizQuestion(
            id = "seq_q4",
            prompt = "Where does a Tonic Pedal Point most commonly appear in Classical/Romantic form compared with a Dominant Pedal Point?",
            options = listOf(
                "Tonic pedals open preludes or stabilize final codas; Dominant pedals build tension before a structural cadence",
                "Tonic pedals appear only in bridges; Dominant pedals appear only at the first bar",
                "Both are strictly forbidden in sonata form",
                "Dominant pedals occur in the soprano voice only",
            ),
            correctIndex = 0,
            explanation = "Bach's WTC C Major Prelude opens on a tonic pedal, whereas Beethoven and Brahms sustain gripping dominant pedals right before the recapitulation or coda resolution.",
        ),
        SequenceQuizQuestion(
            id = "seq_q5",
            prompt = "What defines the Chromatic Omnibus progression in 19th-century harmony?",
            options = listOf(
                "Two voices move symmetrically by half-step in opposite directions inside a prolonged V7 harmony",
                "All four voices jump upwards by tritone in lockstep",
                "Only minor triads follow the circle of fourths",
                "The bass plays a pentatonic ostinato without seventh chords",
            ),
            correctIndex = 0,
            explanation = "The Omnibus executes a chromatic voice exchange (e.g. descending bass paired with ascending upper voice) to prolong V7 across passing diminished and 6/4 harmonies.",
        ),
        SequenceQuizQuestion(
            id = "seq_q6",
            prompt = "In a Diatonic Circle-of-5ths sequence in Major (I–IV–vii°–iii–vi–ii–V–I), how far does the harmonic pattern drop when moving from IV to vii°?",
            options = listOf("A diminished 5th / augmented 4th diatonically", "A minor 2nd", "A major 3rd", "It stays on the same pitch class"),
            correctIndex = 0,
            explanation = "Between scale degrees 4 and 7 (F down to B in C Major), the diatonic circle uses the tritone step IV -> vii° to stay within the key signature.",
        ),
    )
}
