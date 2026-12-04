package au.curatedtech.musictheorymaster.model

enum class NonChordToneKind(
    val code: String,
    val label: String,
    val approachResolutionRule: String,
) {
    PassingTone(
        code = "PT",
        label = "Passing Tone",
        approachResolutionRule = "Approached by step, left by step in the same direction between two different chord tones.",
    ),
    NeighborTone(
        code = "NT",
        label = "Neighbor Tone",
        approachResolutionRule = "Approached by step, returns by step back to the original pitch.",
    ),
    Suspension(
        code = "SUS",
        label = "Suspension (4–3 / 9–8 / 7–6)",
        approachResolutionRule = "Prepared on the same pitch, held/tied across the chord change, then resolved downward by step.",
    ),
    Appoggiatura(
        code = "APP",
        label = "Appoggiatura",
        approachResolutionRule = "Approached by leap on an accented beat, then resolved down by step into the chord tone.",
    ),
    EscapeTone(
        code = "ET",
        label = "Escape Tone",
        approachResolutionRule = "Approached by step, left by leap in the opposite direction onto the next chord tone.",
    ),
    Anticipation(
        code = "ANT",
        label = "Anticipation",
        approachResolutionRule = "Sounds a pitch belonging to the upcoming chord early before the harmony changes.",
    ),
    PedalPoint(
        code = "PED",
        label = "Pedal Point",
        approachResolutionRule = "A sustained or repeated bass/upper tone held motionless while chords change above or below it.",
    ),
}

data class MelodicScoreEvent(
    val melodyMidi: Int,
    val harmonyMidis: List<Int>,
    val chordSymbol: String,
    val isNonChordTone: Boolean = false,
    val suspensionTag: String = "",
)

data class NonChordToneQuestion(
    val id: String,
    val kind: NonChordToneKind,
    val grade: Int,
    val title: String,
    val keyLabel: String,
    val events: List<MelodicScoreEvent>,
    val nctNoteIndex: Int,
    val choices: List<NonChordToneKind>,
    val explanation: String,
)

object NonChordToneCatalog {

    val questions: List<NonChordToneQuestion> = listOf(
        NonChordToneQuestion(
            id = "nct_pt_c_maj",
            kind = NonChordToneKind.PassingTone,
            grade = 4,
            title = "Ascending Stepwise Fill",
            keyLabel = "C Major",
            events = listOf(
                MelodicScoreEvent(72, listOf(48, 64, 67), "C"),
                MelodicScoreEvent(74, listOf(48, 64, 67), "C", isNonChordTone = true),
                MelodicScoreEvent(76, listOf(55, 64, 67), "C/G"),
                MelodicScoreEvent(79, listOf(48, 64, 67), "C"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.PassingTone,
                NonChordToneKind.NeighborTone,
                NonChordToneKind.EscapeTone,
                NonChordToneKind.Appoggiatura,
            ),
            explanation = "D5 steps up from C5 and continues ascending by step to E5 over static C major harmony — a classic unaccented Passing Tone (PT).",
        ),
        NonChordToneQuestion(
            id = "nct_nt_upper_g",
            kind = NonChordToneKind.NeighborTone,
            grade = 4,
            title = "Upper Auxiliary Return",
            keyLabel = "G Major",
            events = listOf(
                MelodicScoreEvent(71, listOf(55, 62, 67), "G"),
                MelodicScoreEvent(72, listOf(55, 62, 67), "G", isNonChordTone = true),
                MelodicScoreEvent(71, listOf(55, 62, 67), "G"),
                MelodicScoreEvent(67, listOf(55, 62, 71), "G"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.PassingTone,
                NonChordToneKind.NeighborTone,
                NonChordToneKind.Anticipation,
                NonChordToneKind.Suspension,
            ),
            explanation = "C5 steps up from B4 and immediately steps back down to B4 over G major harmony, decorating B4 as an upper Neighbor Tone (NT).",
        ),
        NonChordToneQuestion(
            id = "nct_sus_4_3",
            kind = NonChordToneKind.Suspension,
            grade = 5,
            title = "Cadential 4–3 Suspension",
            keyLabel = "C Major",
            events = listOf(
                MelodicScoreEvent(72, listOf(53, 60, 69), "F"),
                MelodicScoreEvent(72, listOf(55, 62, 67), "G", isNonChordTone = true, suspensionTag = "4–3"),
                MelodicScoreEvent(71, listOf(55, 62, 67), "G"),
                MelodicScoreEvent(72, listOf(48, 64, 67), "C"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.Suspension,
                NonChordToneKind.Appoggiatura,
                NonChordToneKind.Anticipation,
                NonChordToneKind.PedalPoint,
            ),
            explanation = "C5 is prepared as the 5th of F major, held across the arrival of G major (forming a dissonant 4th above bass G), and resolves down by step to B4 (3rd): a 4–3 Suspension.",
        ),
        NonChordToneQuestion(
            id = "nct_sus_9_8",
            kind = NonChordToneKind.Suspension,
            grade = 6,
            title = "Expressive 9–8 Suspension",
            keyLabel = "F Major",
            events = listOf(
                MelodicScoreEvent(74, listOf(58, 65, 69), "B♭maj7"),
                MelodicScoreEvent(74, listOf(53, 60, 69), "F", isNonChordTone = true, suspensionTag = "9–8"),
                MelodicScoreEvent(72, listOf(53, 60, 69), "F"),
                MelodicScoreEvent(77, listOf(53, 60, 69), "F"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.NeighborTone,
                NonChordToneKind.Suspension,
                NonChordToneKind.EscapeTone,
                NonChordToneKind.PassingTone,
            ),
            explanation = "D5 is prepared in B♭maj7, held into the F major downbeat (sounding a 9th above F), and steps down into the octave C5/F root tone: a 9–8 Suspension.",
        ),
        NonChordToneQuestion(
            id = "nct_sus_7_6",
            kind = NonChordToneKind.Suspension,
            grade = 6,
            title = "Baroque 7–6 Chain Suspension",
            keyLabel = "D Minor",
            events = listOf(
                MelodicScoreEvent(72, listOf(53, 60, 69), "F"),
                MelodicScoreEvent(72, listOf(52, 57, 67), "E°6", isNonChordTone = true, suspensionTag = "7–6"),
                MelodicScoreEvent(70, listOf(52, 57, 67), "E°6"),
                MelodicScoreEvent(69, listOf(50, 57, 65), "Dm"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.EscapeTone,
                NonChordToneKind.PedalPoint,
                NonChordToneKind.Suspension,
                NonChordToneKind.Anticipation,
            ),
            explanation = "C5 stays held as the bass moves down to E (a 7th above E), then resolves downward by step to B♭4 (6th above bass) in a 7–6 Suspension.",
        ),
        NonChordToneQuestion(
            id = "nct_app_chromatic",
            kind = NonChordToneKind.Appoggiatura,
            grade = 5,
            title = "Leaning Accented Leap",
            keyLabel = "G Major",
            events = listOf(
                MelodicScoreEvent(67, listOf(55, 59, 62), "G"),
                MelodicScoreEvent(76, listOf(50, 57, 66), "D7", isNonChordTone = true),
                MelodicScoreEvent(74, listOf(50, 57, 66), "D7"),
                MelodicScoreEvent(71, listOf(55, 59, 62), "G"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.Appoggiatura,
                NonChordToneKind.PassingTone,
                NonChordToneKind.Anticipation,
                NonChordToneKind.NeighborTone,
            ),
            explanation = "The soprano leaps up a major 6th (G4 → E5) onto the accented D7 chord and resolves down by step to D5: an unmistakable Appoggiatura (APP).",
        ),
        NonChordToneQuestion(
            id = "nct_et_cadence",
            kind = NonChordToneKind.EscapeTone,
            grade = 5,
            title = "Step-Up, Leap-Down Cadence",
            keyLabel = "C Major",
            events = listOf(
                MelodicScoreEvent(76, listOf(48, 60, 67), "C"),
                MelodicScoreEvent(77, listOf(55, 62, 67), "G", isNonChordTone = true),
                MelodicScoreEvent(71, listOf(55, 62, 67), "G"),
                MelodicScoreEvent(72, listOf(48, 64, 67), "C"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.Suspension,
                NonChordToneKind.EscapeTone,
                NonChordToneKind.Appoggiatura,
                NonChordToneKind.PedalPoint,
            ),
            explanation = "E5 steps up to non-chord F5, then leaps downward in the opposite direction to leading tone B4 — an Escape Tone (échappée, ET).",
        ),
        NonChordToneQuestion(
            id = "nct_ant_cadential",
            kind = NonChordToneKind.Anticipation,
            grade = 5,
            title = "Early Tonic Arrival",
            keyLabel = "D Major",
            events = listOf(
                MelodicScoreEvent(74, listOf(50, 57, 66), "D"),
                MelodicScoreEvent(73, listOf(45, 55, 64), "A7"),
                MelodicScoreEvent(74, listOf(45, 55, 64), "A7", isNonChordTone = true),
                MelodicScoreEvent(74, listOf(50, 57, 66), "D"),
            ),
            nctNoteIndex = 2,
            choices = listOf(
                NonChordToneKind.Anticipation,
                NonChordToneKind.PassingTone,
                NonChordToneKind.EscapeTone,
                NonChordToneKind.NeighborTone,
            ),
            explanation = "D5 arrives early against the still-sounding A7 dominant chord right before bar 2 settles onto D major — a cadential Anticipation (ANT).",
        ),
        NonChordToneQuestion(
            id = "nct_ped_tonic",
            kind = NonChordToneKind.PedalPoint,
            grade = 6,
            title = "Anchored Tonic Pedal",
            keyLabel = "C Major",
            events = listOf(
                MelodicScoreEvent(72, listOf(48, 64, 67), "C"),
                MelodicScoreEvent(74, listOf(48, 65, 69), "F/C", isNonChordTone = true),
                MelodicScoreEvent(71, listOf(48, 62, 67), "G7/C"),
                MelodicScoreEvent(72, listOf(48, 64, 67), "C"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.Suspension,
                NonChordToneKind.PedalPoint,
                NonChordToneKind.Appoggiatura,
                NonChordToneKind.PassingTone,
            ),
            explanation = "While upper chords shift I → IV → V7 → I, bass C3 remains anchored throughout — a sustained Tonic Pedal Point (PED) creating clash over F and G7.",
        ),
        NonChordToneQuestion(
            id = "nct_pt_desc_minor",
            kind = NonChordToneKind.PassingTone,
            grade = 4,
            title = "Descending Minor Fill",
            keyLabel = "A Minor",
            events = listOf(
                MelodicScoreEvent(76, listOf(45, 60, 69), "Am"),
                MelodicScoreEvent(74, listOf(45, 60, 69), "Am", isNonChordTone = true),
                MelodicScoreEvent(72, listOf(45, 60, 69), "Am"),
                MelodicScoreEvent(71, listOf(52, 59, 68), "E"),
            ),
            nctNoteIndex = 1,
            choices = listOf(
                NonChordToneKind.EscapeTone,
                NonChordToneKind.Anticipation,
                NonChordToneKind.PassingTone,
                NonChordToneKind.PedalPoint,
            ),
            explanation = "D5 steps down from E5 and continues stepping downward to C5 inside the A minor triad — a descending Passing Tone (PT).",
        ),
    )

    fun buildFullPlaybackEvents(question: NonChordToneQuestion): List<List<Int>> =
        question.events.map { event ->
            (event.harmonyMidis + event.melodyMidi).distinct().sorted()
        }

    fun buildIsolatedMelodyEvents(question: NonChordToneQuestion): List<List<Int>> {
        val startIdx = (question.nctNoteIndex - 1).coerceAtLeast(0)
        val endIdx = (question.nctNoteIndex + 1).coerceAtMost(question.events.lastIndex)
        return (startIdx..endIdx).map { idx ->
            val ev = question.events[idx]
            listOf(ev.harmonyMidis.first(), ev.melodyMidi).distinct().sorted()
        }
    }
}
