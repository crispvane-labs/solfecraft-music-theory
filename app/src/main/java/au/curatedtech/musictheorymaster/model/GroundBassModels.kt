package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class GroundBassPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val schemaTag: String,
    val isMajorMode: Boolean,
    val description: String,
) {
    LamentDiatonic(
        id = "ground_lament_diatonic",
        label = "Lament Bass (Descending Tetrachord)",
        shortLabel = "Lament 1–♭7–♭6–5",
        schemaTag = "i → v6 → iv6 → V",
        isMajorMode = false,
        description = "Monteverdi & Purcell descending minor tetrachord sinking solemnly from tonic ^1 down to dominant ^5.",
    ),
    PassusDuriusculus(
        id = "ground_passus_duriusculus",
        label = "Chromatic Passus Duriusculus",
        shortLabel = "Chromatic Lament",
        schemaTag = "1 – 7 – ♭7 – 6 – ♭6 – 5",
        isMajorMode = false,
        description = "Baroque 'hard passage' filling every half-step from ^1 down to ^5, famously used in Bach's Crucifixus and Dido's Lament.",
    ),
    Romanesca(
        id = "ground_romanesca",
        label = "Baroque Romanesca & Pachelbel Circle",
        shortLabel = "Romanesca / Canon",
        schemaTag = "I – V – vi – iii – IV – I – IV – V",
        isMajorMode = true,
        description = "Sixteenth- and seventeenth-century major-mode ostinato sequence combining root movement by fifths and fourths.",
    ),
    LaFolia(
        id = "ground_la_folia",
        label = "La Folia Harmonic Chaconne",
        shortLabel = "La Folia",
        schemaTag = "i – V – i – ♭VII – ♭III – ♭VII – i – V",
        isMajorMode = false,
        description = "Iberian-Baroque dance progression alternating dramatic tonic-dominant focus with luminous relative major inflections.",
    ),
    BaroqueChaconne(
        id = "ground_chaconne",
        label = "Triple-Meter Baroque Chaconne",
        shortLabel = "Chaconne I–V6–vi",
        schemaTag = "I – V6 – vi – iii6 – IV – I6 – ii6 – V",
        isMajorMode = true,
        description = "Chordal variation matrix driven by a steady descending scalar outer bass line with rich 6/3 inversions.",
    ),
}

enum class OstinatoVariationLayer(
    val id: String,
    val label: String,
    val registerNote: String,
) {
    SimpleChords("var_block", "Block Continuo", "Plain harpsichord figured-bass chords above the ostinato bass."),
    PassingFiguration("var_passing", "Running 8ths", "Upper-voice ornamental passing neighbor added above each ostinato step."),
    SuspensionChain("var_suspension", "7-6 / 4-3 Susp.", "Baroque overlapping suspensions delaying chord tones across barlines."),
    SopranoMigration("var_soprano", "Bass → Soprano", "Transfers the ground ostinato theme into the bright soprano line above a free bass."),
}

data class GroundBassStep(
    val stepIndex: Int,
    val bassLabel: String,
    val romanFigure: String,
    val voiceRegisterTag: String,
    val ostinatoMidi: Int,
    val accompanimentMidis: List<Int>,
    val chordMidis: List<Int>,
)

data class GroundBassRealization(
    val keyLabel: String,
    val preset: GroundBassPreset,
    val layer: OstinatoVariationLayer,
    val rootPc: Int,
    val steps: List<GroundBassStep>,
    val cadenceSummary: String,
)

data class GroundBassQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object GroundBassEngine {

    const val MIN_BASS_MIDI = 38
    const val MAX_BASS_MIDI = 67
    const val MIN_UPPER_MIDI = 55
    const val MAX_UPPER_MIDI = 86

    private val pcNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "D (Dm/D)" to 2,
        "C (Cm/C)" to 0,
        "G (Gm/G)" to 7,
        "A (Am/A)" to 9,
        "F (Fm/F)" to 5,
    )

    private val fifthsForMinorPc = mapOf(2 to -1, 0 to -3, 7 to -2, 9 to 0, 5 to -4)
    private val fifthsForMajorPc = mapOf(2 to 2, 0 to 0, 7 to 1, 9 to 3, 5 to -1)

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${pcNames[pc]}$oct"
    }

    private data class GroundStepSpec(
        val bassInterval: Int,
        val roman: String,
        val triadOffsetsFromBass: List<Int>,
    )

    fun buildRealization(
        keyIndex: Int,
        preset: GroundBassPreset,
        layer: OstinatoVariationLayer,
    ): GroundBassRealization {
        val (_, tonicPc) = keyOptions[keyIndex.coerceIn(0, keyOptions.lastIndex)]
        val keySuffix = if (preset.isMajorMode) "Major" else "Minor"
        val keyLabel = "${pcNames[tonicPc]} $keySuffix"

        val specs = when (preset) {
            GroundBassPreset.LamentDiatonic -> listOf(
                GroundStepSpec(0, "i", listOf(12, 15, 19)),
                GroundStepSpec(-2, "v6 / III", listOf(12, 15, 19)),
                GroundStepSpec(-4, "iv6", listOf(12, 16, 21)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
            )
            GroundBassPreset.PassusDuriusculus -> listOf(
                GroundStepSpec(0, "i", listOf(12, 15, 19)),
                GroundStepSpec(-1, "i4/2 (♭7♯)", listOf(12, 15, 18)),
                GroundStepSpec(-2, "v6", listOf(12, 15, 19)),
                GroundStepSpec(-3, "♯ivø7", listOf(12, 15, 18)),
                GroundStepSpec(-4, "iv6 / ♭VI", listOf(12, 16, 21)),
                GroundStepSpec(-5, "V7", listOf(12, 16, 22)),
            )
            GroundBassPreset.Romanesca -> listOf(
                GroundStepSpec(0, "I", listOf(12, 16, 19)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
                GroundStepSpec(-3, "vi", listOf(12, 15, 19)),
                GroundStepSpec(-8, "iii", listOf(12, 15, 19)),
                GroundStepSpec(-7, "IV", listOf(12, 16, 19)),
                GroundStepSpec(-12, "I", listOf(12, 16, 19)),
                GroundStepSpec(-7, "IV", listOf(12, 16, 19)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
            )
            GroundBassPreset.LaFolia -> listOf(
                GroundStepSpec(0, "i", listOf(12, 15, 19)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
                GroundStepSpec(0, "i", listOf(12, 15, 19)),
                GroundStepSpec(-2, "♭VII", listOf(12, 16, 19)),
                GroundStepSpec(3, "♭III", listOf(12, 16, 19)),
                GroundStepSpec(-2, "♭VII", listOf(12, 16, 19)),
                GroundStepSpec(0, "i", listOf(12, 15, 19)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
            )
            GroundBassPreset.BaroqueChaconne -> listOf(
                GroundStepSpec(0, "I", listOf(12, 16, 19)),
                GroundStepSpec(-1, "V6", listOf(12, 15, 20)),
                GroundStepSpec(-3, "vi", listOf(12, 15, 19)),
                GroundStepSpec(-5, "V / iii6", listOf(12, 16, 19)),
                GroundStepSpec(-7, "IV", listOf(12, 16, 19)),
                GroundStepSpec(-8, "I6", listOf(12, 15, 20)),
                GroundStepSpec(-7, "ii6 / IV", listOf(12, 15, 21)),
                GroundStepSpec(-5, "V", listOf(12, 16, 19)),
            )
        }

        val bassStart = (48 + tonicPc).coerceIn(MIN_BASS_MIDI + 12, MAX_BASS_MIDI - 8)
        val steps = specs.mapIndexed { idx, spec ->
            val rawBass = bassStart + spec.bassInterval
            val bassNote = when {
                rawBass < MIN_BASS_MIDI -> rawBass + 12
                rawBass > MAX_BASS_MIDI -> rawBass - 12
                else -> rawBass
            }.coerceIn(MIN_BASS_MIDI, MAX_BASS_MIDI)

            if (layer == OstinatoVariationLayer.SopranoMigration) {
                val sopranoTheme = (bassNote + 24).coerceIn(67, MAX_UPPER_MIDI)
                val counterBass = (bassNote - if (idx % 2 == 0) 0 else 5).coerceIn(MIN_BASS_MIDI, MAX_BASS_MIDI)
                val innerAlto = (sopranoTheme - 7).coerceIn(MIN_UPPER_MIDI, MAX_UPPER_MIDI)
                val all = listOf(counterBass, innerAlto, sopranoTheme).distinct().sorted()
                GroundBassStep(
                    stepIndex = idx,
                    bassLabel = noteLabel(sopranoTheme),
                    romanFigure = spec.roman,
                    voiceRegisterTag = "Soprano Theme",
                    ostinatoMidi = sopranoTheme,
                    accompanimentMidis = listOf(counterBass, innerAlto),
                    chordMidis = all,
                )
            } else {
                val baseUpper = spec.triadOffsetsFromBass.map { off ->
                    (bassNote + off).coerceIn(MIN_UPPER_MIDI, MAX_UPPER_MIDI)
                }
                val texturedUpper = when (layer) {
                    OstinatoVariationLayer.SimpleChords -> baseUpper
                    OstinatoVariationLayer.PassingFiguration -> (baseUpper + (baseUpper.last() + 2).coerceAtMost(MAX_UPPER_MIDI)).distinct().sorted()
                    OstinatoVariationLayer.SuspensionChain -> {
                        val delayedTop = if (idx % 2 == 1) (baseUpper.last() + 1).coerceAtMost(MAX_UPPER_MIDI) else baseUpper.last()
                        (baseUpper.dropLast(1) + delayedTop).distinct().sorted()
                    }
                    OstinatoVariationLayer.SopranoMigration -> baseUpper
                }
                val combined = (listOf(bassNote) + texturedUpper).distinct().sorted()
                GroundBassStep(
                    stepIndex = idx,
                    bassLabel = noteLabel(bassNote),
                    romanFigure = spec.roman,
                    voiceRegisterTag = "Bass Ostinato",
                    ostinatoMidi = bassNote,
                    accompanimentMidis = texturedUpper,
                    chordMidis = combined,
                )
            }
        }

        return GroundBassRealization(
            keyLabel = keyLabel,
            preset = preset,
            layer = layer,
            rootPc = tonicPc,
            steps = steps,
            cadenceSummary = "${preset.description} Texture: ${layer.registerNote}",
        )
    }

    fun exportMidi(realization: GroundBassRealization): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = realization.steps.map { it.chordMidis },
            bpm = 76,
            beatsPerChord = 2,
            velocity = 84,
            trackName = "Ground ${realization.preset.shortLabel} ${realization.keyLabel}",
        )
    }

    fun exportMusicXml(realization: GroundBassRealization): String {
        val fifths = if (realization.preset.isMajorMode) {
            fifthsForMajorPc[realization.rootPc] ?: 0
        } else {
            fifthsForMinorPc[realization.rootPc] ?: -1
        }
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = realization.steps.map { it.chordMidis },
            title = "${realization.preset.label} (${realization.keyLabel})",
            bpm = 76,
            keyFifths = fifths,
            preferFlats = !realization.preset.isMajorMode,
        )
    }

    val quizQuestions: List<GroundBassQuizQuestion> = listOf(
        GroundBassQuizQuestion(
            id = "ground_q1",
            prompt = "Which intervallic pattern defines the Baroque *passus duriusculus* (chromatic lament bass)?",
            options = listOf(
                "A continuous chromatic descent filling every half-step from tonic ^1 down to dominant ^5 (1–7–♭7–6–♭6–5)",
                "A repeating whole-tone hexachord rising across two octaves",
                "An alternating dominant-tonic ostinato leaping purely in fourths",
                "An unmeasured free cadenza lacking any harmonic cycle",
            ),
            correctIndex = 0,
            explanation = "From Monteverdi through Bach's Crucifixus and Purcell, filling ^1 down to ^5 chromatically symbolized grief.",
        ),
        GroundBassQuizQuestion(
            id = "ground_q2",
            prompt = "How is a Baroque Chaconne traditionally distinguished from a Passacaglia in harmony textbooks?",
            options = listOf(
                "A Chaconne often repeats an underlying harmonic chord cycle, whereas a Passacaglia repeats a recurring contrapuntal bass/theme melody",
                "A Chaconne uses strictly percussion while a Passacaglia allows only solo flute",
                "A Chaconne always modulates up by semitone every bar",
                "There is zero recurring ostinato in either form",
            ),
            correctIndex = 0,
            explanation = "While composers sometimes blended the terms, Passacaglia highlights a recurring melodic ground whereas Chaconne varies a chord progression.",
        ),
        GroundBassQuizQuestion(
            id = "ground_q3",
            prompt = "Henry Purcell's famous aria 'When I am laid in earth' (Dido's Lament) sets which vocal architecture over a chromatic ground bass?",
            options = listOf(
                "Overlapping asymmetric vocal phrases and expressive suspensions floating independently across the 5-bar ostinato boundary",
                "Unaltered homophonic triads stopping rigidly every bar",
                "12-tone serial tone rows",
                "Strict square 4-bar call-and-response march rhythm",
            ),
            correctIndex = 0,
            explanation = "Purcell avoids square cadence congruence by letting Dido's tragic vocal lines cadence past the 5-bar repeating bass loop.",
        ),
        GroundBassQuizQuestion(
            id = "ground_q4",
            prompt = "Johann Pachelbel's Canon in D builds its repeating 2-bar ground bass (D–A–B–F♯–G–D–G–A) directly on which Renaissance-Baroque schema?",
            options = listOf(
                "The Romanesca / Circle-of-Fifths descending third-fourth bass pattern (I–V–vi–iii–IV–I–IV–V)",
                "The Lydian augmented triad chain",
                "The Dorian Phrygian half-cadence ostinato only",
                "The 12-bar blues turnaround",
            ),
            correctIndex = 0,
            explanation = "I–V–vi–iii–IV–I–IV–V alternates descending fourths and ascending steps cleanly back to V.",
        ),
        GroundBassQuizQuestion(
            id = "ground_q5",
            prompt = "Why did composers like J. S. Bach (BWV 582 Passacaglia in C minor) occasionally migrate the ground-bass theme up into the soprano or inner voices?",
            options = listOf(
                "To create variety and registral climax while maintaining contrapuntal coherence across 20 continuous variations",
                "Because the organ pedalboard broke mid-piece",
                "To eliminate all harmonic inversions",
                "To convert the piece into an unaccompanied monophonic chant",
            ),
            correctIndex = 0,
            explanation = "Moving the ostinato cantus into alto or soprano mid-cycle sustains musical momentum before bringing the deep pedal bass back.",
        ),
        GroundBassQuizQuestion(
            id = "ground_q6",
            prompt = "Which chord progression characterizes the famous La Folia harmonic ostinato (Corelli, Vivaldi, Rachmaninoff)?",
            options = listOf(
                "i – V – i – ♭VII – ♭III – ♭VII – i – V",
                "I – ♯I°7 – ii – V7",
                "i – iiø7 – V – i6/4",
                "I – IV – V – IV",
            ),
            correctIndex = 0,
            explanation = "La Folia pivots around minor i and V while illuminating the middle with ♭VII and relative major ♭III.",
        ),
    )
}
