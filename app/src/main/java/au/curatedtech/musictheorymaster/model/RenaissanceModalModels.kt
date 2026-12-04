package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class ChurchModeSpec(
    val id: String,
    val label: String,
    val finalPc: Int,
    val finalName: String,
    val diatonicSubfinalSt: Int, // 2 = whole step below final, 1 = natural half-step below final
    val supportsFictaRaise: Boolean,
    val isLydianTritoneRisk: Boolean,
    val characterNote: String,
) {
    Dorian(
        id = "mode_dorian",
        label = "Dorian (Final D)",
        finalPc = 2,
        finalName = "D",
        diatonicSubfinalSt = 2,
        supportsFictaRaise = true,
        isLydianTritoneRisk = false,
        characterNote = "Mode I/II centered on D; Musica Ficta raises subfinal C4 → C♯4 at cadences to propel motion onto D4.",
    ),
    Phrygian(
        id = "mode_phrygian",
        label = "Phrygian (Final E)",
        finalPc = 4,
        finalName = "E",
        diatonicSubfinalSt = 2,
        supportsFictaRaise = false,
        isLydianTritoneRisk = false,
        characterNote = "Mode III/IV centered on E; keeps natural D→E in discant against signature descending semitone F→E in the tenor!",
    ),
    Lydian(
        id = "mode_lydian",
        label = "Lydian (Final F)",
        finalPc = 5,
        finalName = "F",
        diatonicSubfinalSt = 1,
        supportsFictaRaise = false,
        isLydianTritoneRisk = true,
        characterNote = "Mode V/VI centered on F; natural E→F needs no leading-tone sharp, while *una nota supra la* lowers B4 → B♭4 to tame F–B tritone!",
    ),
    Mixolydian(
        id = "mode_mixolydian",
        label = "Mixolydian (Final G)",
        finalPc = 7,
        finalName = "G",
        diatonicSubfinalSt = 2,
        supportsFictaRaise = true,
        isLydianTritoneRisk = false,
        characterNote = "Mode VII/VIII centered on G; Musica Ficta sharpens subfinal F4 → F♯4 cleanly for luminous cadential resolution.",
    ),
    Aeolian(
        id = "mode_aeolian",
        label = "Aeolian (Final A)",
        finalPc = 9,
        finalName = "A",
        diatonicSubfinalSt = 2,
        supportsFictaRaise = true,
        isLydianTritoneRisk = false,
        characterNote = "Mode IX/X (Glareanus) centered on A; Musica Ficta raises G4 → G♯4 so the 6th expands cleanly outward to an octave A.",
    ),
    Ionian(
        id = "mode_ionian",
        label = "Ionian (Final C)",
        finalPc = 0,
        finalName = "C",
        diatonicSubfinalSt = 1,
        supportsFictaRaise = false,
        isLydianTritoneRisk = false,
        characterNote = "Mode XI/XII centered on C; possesses a natural half-step leading tone (B→C) requiring zero cadence sharpening.",
    ),
}

enum class RenaissanceCadenceType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    ClausulaVera68(
        id = "clausula_6_8",
        label = "Clausula Vera (6→8)",
        shortLabel = "6→8 Vera",
        description = "Canonical two-voice Renaissance cadence: Major 6th expands by contrary half-step & whole-step directly into a pure octave.",
    ),
    ClausulaVera31(
        id = "clausula_3_1",
        label = "Clausula Vera (3→1)",
        shortLabel = "3→1 Vera",
        description = "Voices invert below: minor 3rd contracts smoothly inward by contrary step into a pure unison on the mode final.",
    ),
    LandiniSixth(
        id = "landini_sixth",
        label = "Landini Cadence (7–6–8)",
        shortLabel = "Landini 7–6–8",
        description = "Fourteenth/fifteenth-century under-third ornament dipping from the subsemitone down to ^6 before leaping a 3rd to the octave final.",
    ),
}

data class ModalCadenceStep(
    val stepIndex: Int,
    val cantusMidi: Int,
    val discantMidi: Int,
    val cantusLabel: String,
    val discantLabel: String,
    val intervalLabel: String,
    val fictaAppliedNote: String?,
)

data class ModalCounterpointResult(
    val mode: ChurchModeSpec,
    val cadenceType: RenaissanceCadenceType,
    val musicaFictaEnabled: Boolean,
    val steps: List<ModalCadenceStep>,
    val chordSequence: List<List<Int>>,
    val fictaSummary: String,
)

data class RenaissanceQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object RenaissanceModalEngine {

    const val MIN_VOICE_MIDI = 48
    const val MAX_VOICE_MIDI = 81

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val oct = (clean / 12) - 1
        return "${sharpNames[((clean % 12) + 12) % 12]}$oct"
    }

    private fun intervalName(st: Int): String = when (kotlin.math.abs(st)) {
        0 -> "P1"
        3 -> "m3"
        4 -> "M3"
        5 -> "P4"
        6 -> "TT"
        7 -> "P5"
        8 -> "m6"
        9 -> "M6"
        10 -> "m7"
        12 -> "P8"
        else -> "$st st"
    }

    fun buildCadence(
        mode: ChurchModeSpec,
        cadenceType: RenaissanceCadenceType,
        musicaFictaEnabled: Boolean,
    ): ModalCounterpointResult {
        val finalCantus = (60 + mode.finalPc).let { if (it > 69) it - 12 else it }.coerceIn(MIN_VOICE_MIDI, 70)
        // Tenor cantizans: step 1 (^3/approaching), step 2 (^2 above final), step 3 (^1 Final)
        val supertonicInterval = if (mode == ChurchModeSpec.Phrygian) 1 else 2 // Phrygian has flat-2 F->E!
        val mediantInterval = when (mode) {
            ChurchModeSpec.Lydian, ChurchModeSpec.Mixolydian, ChurchModeSpec.Ionian -> 4
            else -> 3
        }
        val fourthInterval = if (mode == ChurchModeSpec.Lydian && !musicaFictaEnabled) 6 else 5

        // Calculate raised vs natural leading tone in discant
        val rawSubfinalDist = mode.diatonicSubfinalSt
        val useFictaRaise = musicaFictaEnabled && mode.supportsFictaRaise
        val penultDiscantBelowFinal = if (useFictaRaise) 1 else rawSubfinalDist

        val pairs: List<Triple<Int, Int, String?>> = when (cadenceType) {
            RenaissanceCadenceType.ClausulaVera68 -> {
                val discantStart = finalCantus + 12 + if (mode.isLydianTritoneRisk && musicaFictaEnabled) 10 else 9 // Una nota supra la fixes F-B tritone -> Bb4!
                val startTag = if (mode.isLydianTritoneRisk && musicaFictaEnabled) "Una nota supra la (♭6→B♭)" else null
                val penultCantus = finalCantus + supertonicInterval
                val penultDiscant = finalCantus + 12 - penultDiscantBelowFinal
                val fictaTag = if (useFictaRaise) "Ficta ♯${noteLabel(penultDiscant)}" else null
                listOf(
                    Triple(finalCantus + fourthInterval, discantStart, startTag),
                    Triple(finalCantus + mediantInterval, finalCantus + 12, null),
                    Triple(penultCantus, penultDiscant, fictaTag),
                    Triple(finalCantus, finalCantus + 12, null),
                )
            }
            RenaissanceCadenceType.ClausulaVera31 -> {
                val penultCantus = finalCantus + supertonicInterval
                val penultDiscant = finalCantus - penultDiscantBelowFinal
                val fictaTag = if (useFictaRaise) "Ficta ♯${noteLabel(penultDiscant)}" else null
                listOf(
                    Triple(finalCantus + 5.coerceAtMost(fourthInterval), finalCantus - 5, null),
                    Triple(finalCantus + mediantInterval, finalCantus - 2, null),
                    Triple(penultCantus, penultDiscant, fictaTag),
                    Triple(finalCantus, finalCantus, null),
                )
            }
            RenaissanceCadenceType.LandiniSixth -> {
                val penultCantus = finalCantus + supertonicInterval
                val leadingDiscant = finalCantus + 12 - penultDiscantBelowFinal
                val escapedUnderSixth = finalCantus + 9 // M6 above final (typical under-third Landini dip)
                val fictaTag = if (useFictaRaise) "Ficta ♯${noteLabel(leadingDiscant)}" else null
                listOf(
                    Triple(finalCantus + mediantInterval, finalCantus + 12, null),
                    Triple(penultCantus, leadingDiscant, fictaTag),
                    Triple(penultCantus, escapedUnderSixth, "Landini 6th dip"),
                    Triple(finalCantus, finalCantus + 12, null),
                )
            }
        }

        val steps = pairs.mapIndexed { idx, (cRaw, dRaw, fTag) ->
            val c = cRaw.coerceIn(MIN_VOICE_MIDI, MAX_VOICE_MIDI)
            val d = dRaw.coerceIn(MIN_VOICE_MIDI, MAX_VOICE_MIDI)
            ModalCadenceStep(
                stepIndex = idx,
                cantusMidi = c,
                discantMidi = d,
                cantusLabel = noteLabel(c),
                discantLabel = noteLabel(d),
                intervalLabel = intervalName(d - c),
                fictaAppliedNote = fTag,
            )
        }

        val fictaSummary = when {
            !musicaFictaEnabled -> "Pure diatonic hexachord alignment (zero editorial accidentals applied)."
            mode.supportsFictaRaise -> "Musica Ficta sharpens the discant subsemitone (^7) to form a strict M6 → P8 half-step tension!"
            mode == ChurchModeSpec.Lydian -> "Musica Ficta lowers B♮ → B♭ (*una nota supra la*) to cure harmonic F–B tritone friction."
            mode == ChurchModeSpec.Phrygian -> "Phrygian cadences NEVER sharpen D→D♯ over E; the natural F→E tenor half-step supplies the clausula pull."
            else -> "Ionian naturally supplies a diatonic half-step leading tone (B→C) requiring zero extra ficta."
        }

        return ModalCounterpointResult(
            mode = mode,
            cadenceType = cadenceType,
            musicaFictaEnabled = musicaFictaEnabled,
            steps = steps,
            chordSequence = steps.map { listOf(it.cantusMidi, it.discantMidi).distinct().sorted() },
            fictaSummary = fictaSummary,
        )
    }

    fun exportMidi(result: ModalCounterpointResult): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = result.chordSequence,
            bpm = 72,
            beatsPerChord = 2,
            velocity = 82,
            trackName = "Renaissance ${result.mode.id}",
        )
    }

    fun exportMusicXml(result: ModalCounterpointResult): String {
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = result.chordSequence,
            title = "${result.mode.label} (${result.cadenceType.shortLabel})",
            bpm = 72,
            keyFifths = 0,
            preferFlats = result.mode == ChurchModeSpec.Lydian || result.mode == ChurchModeSpec.Phrygian,
        )
    }

    val quizQuestions: List<RenaissanceQuizQuestion> = listOf(
        RenaissanceQuizQuestion(
            id = "ren_q1",
            prompt = "How is a canonical two-voice Renaissance *Clausula Vera* (6 → 8) constructed harmonically?",
            options = listOf(
                "Tenor descends by step (^2 → ^1) while Soprano ascends by half-step (^7 → ^8) in contrary motion from Major 6th to Octave",
                "Both voices leap upward in parallel fifths",
                "Soprano holds a tritone pedal while Tenor drops a minor 7th",
                "Voices stop abruptly on a diminished chord",
            ),
            correctIndex = 0,
            explanation = "Before Rameau's V–I root theory, Renaissance polyphony cadenced via stepwise contrary expansion 6th → 8ve (or contraction 3rd → 1).",
        ),
        RenaissanceQuizQuestion(
            id = "ren_q2",
            prompt = "In Dorian, Mixolydian, and Aeolian modes, what was the primary cadential role of unwritten *Musica Ficta*?",
            options = listOf(
                "Performers raised the seventh scale degree (C→C♯, F→F♯, G→G♯) by ear so an imperfect 6th became Major 6th expanding tightly by half-step to the octave",
                "Singers transposed every piece up a perfect 4th randomly",
                "Organists added 12-tone clusters below the tenor",
                "Composers omitted all cadences completely",
            ),
            correctIndex = 0,
            explanation = "Wait until Baroque notation—Renaissance musicians expected trained singers to apply cadential *causa pulchritudinis* accidentals automatically.",
        ),
        RenaissanceQuizQuestion(
            id = "ren_q3",
            prompt = "Why do Renaissance performers NEVER sharpen the subfinal D→D♯ at a Phrygian cadence onto E?",
            options = listOf(
                "Phrygian's Tenor already supplies the half-step tension F4 → E4 descending, so D4 → E4 naturally creates the Major 6th → Octave expand without D♯!",
                "Phrygian singers forbade any E pitches in manuscripts",
                "Sharpening D creates a perfect octave automatically",
                "Phrygian modes only use unpitched percussion",
            ),
            correctIndex = 0,
            explanation = "F4 down to E4 acts as an inverted half-step leading tone, turning F4–D5 into an exact Major 6th resolving symmetrically onto E4–E5.",
        ),
        RenaissanceQuizQuestion(
            id = "ren_q4",
            prompt = "What does the famous medieval/Renaissance solmization maxim '*Una nota supra la, semper est canendum fa*' instruct singers to do?",
            options = listOf(
                "A single note touching just above the hexachord ceiling *la* (A) must be sung as *fa* (B♭) to avoid a harsh melodic or harmonic tritone against F!",
                "Transpose every soprano aria down two octaves",
                "Hold the penultimate syllable five beats longer",
                "Switch immediately from Latin text to French",
            ),
            correctIndex = 0,
            explanation = "Dropping B♮ to B♭ when arching briefly above A4 eliminates the exposed F–B *diabolus in musica* tritone.",
        ),
        RenaissanceQuizQuestion(
            id = "ren_q5",
            prompt = "What melodic ornament characterizes a Trecento/early Renaissance **Landini Sixth** cadence?",
            options = listOf(
                "Before resolving up from ^7 to ^8, the upper voice dips down briefly to ^6 (creating a 7–6–8 under-third escape) then leaps a 3rd into the octave",
                "Both voices hold a stagnant drone for eight measures",
                "Soprano leaps down an augmented fourth into the bass",
                "Three solo trumpets enter simultaneously",
            ),
            correctIndex = 0,
            explanation = "Francesco Landini popularized the graceful 7–6–8 melodic detour smoothing cadences across Guillaume de Machaut through Dufay.",
        ),
        RenaissanceQuizQuestion(
            id = "ren_q6",
            prompt = "According to Zarlino's *Le Istitutioni Harmoniche*, which imperfect consonance rule precedes every proper 8ve or 5th perfection?",
            options = listOf(
                "Proceed to a perfect consonance from the nearest imperfect consonance (M6 → P8 or m3 → P1) via stepwise contrary motion",
                "Move in continuous parallel octaves and fifths across every measure",
                "Begin and end all pieces exclusively on an unsupported second",
                "Suppress all ternary rhythm forever",
            ),
            correctIndex = 0,
            explanation = "Proximity by step (*propinquitas*) turns M6 (9 st) smoothly outward into P8 (12 st), or m3 (3 st) inward into unison.",
        ),
    )
}
