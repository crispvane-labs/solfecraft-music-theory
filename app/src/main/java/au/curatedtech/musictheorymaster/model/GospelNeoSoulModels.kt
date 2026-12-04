package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class GospelReharmPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val formulaTag: String,
    val description: String,
) {
    DimWalkUp(
        id = "gospel_dim_walk",
        label = "Diminished Walk-Up",
        shortLabel = "Dim Walk-Up",
        formulaTag = "I → ♯I°7 → ii7 → ♯II°7 → iii7",
        description = "Ascending gospel bass passing through chromatic diminished 7th chords into ii7 and iii7.",
    ),
    GospelSlashCadence(
        id = "gospel_iv_over_v",
        label = "IV/V Gospel Dominant",
        shortLabel = "IV/V Cadence",
        formulaTag = "IVmaj9 → IV/V (9sus4) → Imaj9",
        description = "Iconic radiant gospel 9sus4 sound stacking a major IV triad above scale-degree 5 before resolving home.",
    ),
    BackdoorCadence(
        id = "gospel_backdoor",
        label = "Neo-Soul Backdoor",
        shortLabel = "Backdoor ♭VII9",
        formulaTag = "Imaj9 → iv9 → ♭VII13 → Imaj9",
        description = "Lush neo-soul minor subdominant shifting into ♭VII13 and lifting smoothly up a whole step to Imaj9.",
    ),
    AlteredSecondaryDom(
        id = "gospel_alt_sec_dom",
        label = "Altered VI7♯9♯5 Pivot",
        shortLabel = "VI7♯9♯5 Pivot",
        formulaTag = "Imaj9 → VI7♯9♯5 → ii9 → V13♭9 → Imaj9",
        description = "Vibrant gospel-jazz secondary dominant stacking ♯9 and ♯5 color tones into a lush minor ii9 turnaround.",
    ),
}

data class GospelVoicingStep(
    val stepIndex: Int,
    val romanLabel: String,
    val chordSymbol: String,
    val functionNote: String,
    val bassMidi: Int,
    val upperMidis: List<Int>,
    val fullMidis: List<Int>,
    val noteNames: List<String>,
)

data class GospelProgressionResult(
    val keyLabel: String,
    val rootPc: Int,
    val preset: GospelReharmPreset,
    val steps: List<GospelVoicingStep>,
    val cadenceNote: String,
)

data class GospelQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object GospelNeoSoulEngine {

    const val MIN_BASS_MIDI = 36
    const val MAX_BASS_MIDI = 58
    const val MIN_UPPER_MIDI = 52
    const val MAX_UPPER_MIDI = 86
    const val MAX_STEPS = 8

    private val sharpFlatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "E♭" to 3,
        "F" to 5,
        "A♭" to 8,
        "B♭" to 10,
        "G" to 7,
    )

    private val fifthsForPc = mapOf(
        0 to 0,
        3 to -3,
        5 to -1,
        8 to -4,
        10 to -2,
        7 to 1,
    )

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${sharpFlatNames[pc]}$oct"
    }

    private fun rootName(pc: Int): String {
        val clean = ((pc % 12) + 12) % 12
        return sharpFlatNames[clean]
    }

    private data class StepTemplate(
        val bassOffset: Int,
        val chordRootOffset: Int,
        val roman: String,
        val suffix: String,
        val upperIntervalsFromChordRoot: List<Int>,
        val functionNote: String,
    )

    fun buildProgression(keyRootPc: Int, preset: GospelReharmPreset): GospelProgressionResult {
        val cleanKey = ((keyRootPc % 12) + 12) % 12
        val templates = when (preset) {
            GospelReharmPreset.DimWalkUp -> listOf(
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Warm tonic major 9th foundation."),
                StepTemplate(1, 1, "♯I°7", "dim7", listOf(3, 6, 9, 12), "Chromatic passing diminished 7th pulling bass up to ^2."),
                StepTemplate(2, 2, "ii9", "m9", listOf(3, 7, 10, 14), "Soulful ii9 arrival sustaining smooth top-voice extensions."),
                StepTemplate(3, 3, "♯II°7", "dim7", listOf(3, 6, 9, 12), "Second chromatic diminished bridge resolving upward to iii7."),
                StepTemplate(4, 4, "iii7", "m7", listOf(3, 7, 10, 12), "Tonic substitute iii7 landing cleanly atop the walk-up."),
            )
            GospelReharmPreset.GospelSlashCadence -> listOf(
                StepTemplate(5, 5, "IVmaj9", "maj9", listOf(4, 7, 11, 14), "Plagal subdominant setup with bright major 7th/9th color."),
                StepTemplate(7, 5, "IV/V", "maj7/5", listOf(0, 4, 7, 11), "Gospel suspended dominant stacking the IV triad/maj7 over ^5."),
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Lush gospel resolution into open Imaj9."),
            )
            GospelReharmPreset.BackdoorCadence -> listOf(
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Home tonic anchor before modal borrowing."),
                StepTemplate(5, 5, "iv9", "m9", listOf(3, 7, 10, 14), "Borrowed minor subdominant softening the fourth degree."),
                StepTemplate(10, 10, "♭VII13", "13", listOf(4, 10, 14, 21), "Backdoor dominant 13th ascending by whole step toward tonic."),
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Radiant backdoor cadence arrival on Imaj9."),
            )
            GospelReharmPreset.AlteredSecondaryDom -> listOf(
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Clear tonic center prior to altered V/ii launch."),
                StepTemplate(9, 9, "VI7♯9♯5", "7♯9♯5", listOf(4, 8, 10, 15), "Vibrant altered dominant of ii cascading into Dm9."),
                StepTemplate(2, 2, "ii9", "m9", listOf(3, 7, 10, 14), "Smooth ii9 release absorbing the ♯9/♯5 alterations."),
                StepTemplate(7, 7, "V13♭9", "13♭9", listOf(4, 10, 13, 21), "Diminished-scale dominant combining ♭9 crunch and 13 warmth."),
                StepTemplate(0, 0, "Imaj9", "maj9", listOf(4, 7, 11, 14), "Complete gospel-jazz authentic turnaround resolution."),
            )
        }

        val bassAnchor = 36 + cleanKey // C2..B2 range, always well within MIN_BASS_MIDI..MAX_BASS_MIDI when octave adjusted
        val steps = templates.take(MAX_STEPS).mapIndexed { idx, tpl ->
            val rawBass = bassAnchor + tpl.bassOffset
            val bassMidi = when {
                rawBass < MIN_BASS_MIDI -> rawBass + 12
                rawBass > MAX_BASS_MIDI -> rawBass - 12
                else -> rawBass
            }.coerceIn(MIN_BASS_MIDI, MAX_BASS_MIDI)

            val upperAnchor = 60 + ((cleanKey + tpl.chordRootOffset) % 12)
            val upperMidis = tpl.upperIntervalsFromChordRoot.map { interval ->
                var note = upperAnchor + interval
                while (note < MIN_UPPER_MIDI) note += 12
                while (note > MAX_UPPER_MIDI) note -= 12
                note.coerceIn(MIN_UPPER_MIDI, MAX_UPPER_MIDI)
            }.distinct().sorted()

            val fullMidis = (listOf(bassMidi) + upperMidis).distinct()
            val symbol = if (tpl.bassOffset != tpl.chordRootOffset) {
                "${rootName(cleanKey + tpl.chordRootOffset)}maj7/${rootName(cleanKey + tpl.bassOffset)}"
            } else {
                "${rootName(cleanKey + tpl.chordRootOffset)}${tpl.suffix}"
            }

            GospelVoicingStep(
                stepIndex = idx,
                romanLabel = tpl.roman,
                chordSymbol = symbol,
                functionNote = tpl.functionNote,
                bassMidi = bassMidi,
                upperMidis = upperMidis,
                fullMidis = fullMidis,
                noteNames = fullMidis.map { noteLabel(it) },
            )
        }

        return GospelProgressionResult(
            keyLabel = "${rootName(cleanKey)} Major",
            rootPc = cleanKey,
            preset = preset,
            steps = steps,
            cadenceNote = preset.description,
        )
    }

    fun exportMidi(result: GospelProgressionResult): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = result.steps.map { it.fullMidis },
            bpm = 82,
            beatsPerChord = 2,
            velocity = 90,
            trackName = "Gospel ${result.preset.shortLabel} ${result.keyLabel}",
        )
    }

    fun exportMusicXml(result: GospelProgressionResult): String {
        val preferFlats = result.rootPc in setOf(3, 5, 8, 10, 1)
        val fifths = fifthsForPc[result.rootPc] ?: 0
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = result.steps.map { it.fullMidis },
            title = "Gospel ${result.preset.shortLabel} (${result.keyLabel})",
            bpm = 82,
            keyFifths = fifths,
            preferFlats = preferFlats,
        )
    }

    val quizQuestions: List<GospelQuizQuestion> = listOf(
        GospelQuizQuestion(
            id = "gospel_q1",
            prompt = "In a gospel chromatic walk-up I → ♯I°7 → ii7 in C Major, how does C♯dim7 function smoothly?",
            options = listOf(
                "As a chromatic passing diminished-7th chord (serving like an A7♭9 rootless shell) rising into Dm7",
                "As an unrelated atonal cluster with no common tones",
                "As a strict Neapolitan ♭II6 descending to the tonic",
                "As an inverted authentic V7/V resolution",
            ),
            correctIndex = 0,
            explanation = "C♯–E–G–B♭ rises half-step in the bass (C→C♯→D) while upper tones resolve tightly by step into Dm7.",
        ),
        GospelQuizQuestion(
            id = "gospel_q2",
            prompt = "Playing an F major (or Fmaj7) chord in the right hand above a G bass note (IV/V) produces which hallmark gospel dominant quality?",
            options = listOf(
                "G9sus4 / G11 (containing ♭7, 9, and 11 over ^5 without the clashing leading tone)",
                "G diminished 7th",
                "A pure rootless C minor triad",
                "An F♯ half-diminished inversion",
            ),
            correctIndex = 0,
            explanation = "F (♭7), A (9), C (11), and E (13) stacked over G create the open, uplifting gospel 9sus4/13sus4 dominant.",
        ),
        GospelQuizQuestion(
            id = "gospel_q3",
            prompt = "Which chord sequence defines the classic neo-soul/gospel Backdoor Progression resolving to Imaj9?",
            options = listOf(
                "iv9 → ♭VII13 → Imaj9",
                "V7 → vi → IV",
                "♭II6 → V7 → i",
                "iiø7 → V7 → i",
            ),
            correctIndex = 0,
            explanation = "In C Major, Fm9 → B♭13 → Cmaj9 borrows the subdominant minor and ♭VII dominant rising smoothly by whole step into I.",
        ),
        GospelQuizQuestion(
            id = "gospel_q4",
            prompt = "Why do gospel pianists stack ♯9 and ♯5 on VI7 (e.g., A7♯9♯5 in C Major) right before ii9 (Dm9)?",
            options = listOf(
                "The ♯5 (F) becomes the minor 3rd of Dm9, and the ♯9 (C) pre-sounds Dm9's 7th",
                "Both alterations force a direct modulation into F♯ Major",
                "They remove the tritone so the chord loses all dominant pull",
                "They convert the chord into an open fifth drone",
            ),
            correctIndex = 0,
            explanation = "A7♯9♯5 already embeds F and C—common tones anticipating Dm9 while C♯ pulls upward to D.",
        ),
        GospelQuizQuestion(
            id = "gospel_q5",
            prompt = "Which upper-extension rub gives neo-soul minor chords (e.g., Dm9 or Dm11) their characteristic warm 'cluster shimmer'?",
            options = listOf(
                "Placing the Major 9th cleanly a whole step next to the minor 3rd (or 11th beside 5th)",
                "Doubling only the root across four octaves",
                "Omitting both the 3rd and 7th from the left hand",
                "Playing strictly parallel augmented triads",
            ),
            correctIndex = 0,
            explanation = "Allowing the 9th and 3rd (E–F in Dm9) to rub in close proximity produces classic neo-soul harmonic warmth.",
        ),
        GospelQuizQuestion(
            id = "gospel_q6",
            prompt = "Before landing on V7 (G bass), which chromatic tritone-substitute bass motion creates a classic neo-soul cadence approach?",
            options = listOf(
                "♭VI7 → V7 → I (or descending ♯IV/♭V → IV → I)",
                "♭III → vi → IV",
                "I → V/V → iii",
                "♯I → ♭VII → ♯V",
            ),
            correctIndex = 0,
            explanation = "Stepping down chromatically from A♭7/A♭13 (tritone sub of V/V) into G9sus4/V7 creates smooth descending bass motion.",
        ),
    )
}
