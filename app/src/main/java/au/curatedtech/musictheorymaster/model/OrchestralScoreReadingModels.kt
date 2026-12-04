package au.curatedtech.musictheorymaster.model

import kotlin.random.Random

enum class ScoreClefType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val middleCLineIndex: Int?,
    val writtenToConcertSemitones: Int,
    val instrumentRole: String,
) {
    AltoC(
        id = "alto_c",
        label = "Alto Clef (Viola)",
        shortLabel = "Alto (C3)",
        middleCLineIndex = 2,
        writtenToConcertSemitones = 0,
        instrumentRole = "Viola / Viola da Gamba — Middle C sits squarely on the 3rd (middle) line.",
    ),
    TenorC(
        id = "tenor_c",
        label = "Tenor Clef (Cello / Trombone)",
        shortLabel = "Tenor (C4)",
        middleCLineIndex = 3,
        writtenToConcertSemitones = 0,
        instrumentRole = "High Cello, Bassoon & Tenor Trombone — Middle C moves up to the 4th line.",
    ),
    SopranoC(
        id = "soprano_c",
        label = "Soprano C Clef (Choral / Clav.)",
        shortLabel = "Sop. (C1)",
        middleCLineIndex = 0,
        writtenToConcertSemitones = 0,
        instrumentRole = "Historic vocal & J.S. Bach chorale soprano scores — Middle C sits on line 1.",
    ),
    TrebleBbClarinet(
        id = "bb_clarinet",
        label = "B♭ Clarinet (Written Treble)",
        shortLabel = "B♭ Clar.",
        middleCLineIndex = null,
        writtenToConcertSemitones = -2,
        instrumentRole = "Written C5 sounds B♭4 (down a Major 2nd / 2 semitones at Concert pitch).",
    ),
    TrebleFHorn(
        id = "f_horn",
        label = "French Horn in F (Treble)",
        shortLabel = "F Horn",
        middleCLineIndex = null,
        writtenToConcertSemitones = -7,
        instrumentRole = "Written G4 sounds C4 (down a Perfect 5th / 7 semitones at Concert pitch).",
    ),
    TrebleEbAltoSax(
        id = "eb_sax",
        label = "E♭ Alto Saxophone (Treble)",
        shortLabel = "E♭ Sax",
        middleCLineIndex = null,
        writtenToConcertSemitones = -9,
        instrumentRole = "Written C5 sounds E♭4 (down a Major 6th / 9 semitones at Concert pitch).",
    ),
    TrebleBbTrumpet(
        id = "bb_trumpet",
        label = "B♭ Trumpet (Written Treble)",
        shortLabel = "B♭ Tpt.",
        middleCLineIndex = null,
        writtenToConcertSemitones = -2,
        instrumentRole = "Orchestral & Band Trumpet in B♭ — sounds Major 2nd lower than written.",
    ),
}

data class ScoreReadingQuestion(
    val id: String,
    val clef: ScoreClefType,
    val writtenMidi: Int,
    val concertMidi: Int,
    val writtenLabel: String,
    val concertLabel: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object OrchestralScoreReadingEngine {

    private val noteNamesSharp = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val pcToDiatonic = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)

    fun pitchLabel(midi: Int): String {
        val safe = midi.coerceIn(21, 108)
        val pc = ((safe % 12) + 12) % 12
        val oct = (safe / 12) - 1
        return "${noteNamesSharp[pc]}$oct"
    }

    fun diatonicStepsFromBottomLine(
        writtenMidi: Int,
        clef: ScoreClefType,
    ): Int {
        val safe = writtenMidi.coerceIn(36, 96)
        val oct = (safe / 12) - 1
        val diatonicIdx = oct * 7 + pcToDiatonic[safe % 12]
        // C4 (midi 60) has diatonicIdx = 4*7 + 0 = 28; Treble E4 (midi 64) has diatonicIdx = 30.
        val bottomLineIdx = when (val cLine = clef.middleCLineIndex) {
            null -> 30
            else -> 28 - cLine * 2
        }
        return (diatonicIdx - bottomLineIdx).coerceIn(-6, 14)
    }

    fun soundingConcertMidi(
        writtenMidi: Int,
        clef: ScoreClefType,
    ): Int = (writtenMidi.coerceIn(36, 96) + clef.writtenToConcertSemitones).coerceIn(36, 96)

    fun writtenFromConcertMidi(
        concertMidi: Int,
        clef: ScoreClefType,
    ): Int = (concertMidi.coerceIn(36, 96) - clef.writtenToConcertSemitones).coerceIn(36, 96)

    fun buildQuizDeck(
        seed: Int = 1,
        count: Int = 8,
    ): List<ScoreReadingQuestion> {
        val templates = listOf(
            Triple(ScoreClefType.AltoC, 60, "Middle C (C4) rests directly on the 3rd line in Alto Clef."),
            Triple(ScoreClefType.AltoC, 67, "Two staff lines above Alto 3rd-line C4 gives G4 on the top 5th line."),
            Triple(ScoreClefType.TenorC, 60, "Tenor Clef anchors Middle C (C4) on the 4th line."),
            Triple(ScoreClefType.TenorC, 55, "In Tenor Clef, line 2 (four scale steps below 4th-line C4) is G3."),
            Triple(ScoreClefType.SopranoC, 67, "In Soprano Clef (line 1 = C4), the 3rd line reads G4."),
            Triple(ScoreClefType.TrebleBbClarinet, 72, "B♭ Clarinet sounds a Major 2nd below written C5 → B♭4."),
            Triple(ScoreClefType.TrebleFHorn, 67, "French Horn in F sounds a Perfect 5th below written G4 → C4."),
            Triple(ScoreClefType.TrebleEbAltoSax, 69, "E♭ Alto Sax sounds a Major 6th lower than written A4 → C4."),
        )
        val rng = Random(seed * 7919 + 41)
        val safeCount = count.coerceIn(1, templates.size)
        return templates.shuffled(rng).take(safeCount).mapIndexed { idx, (clef, written, explain) ->
            val concert = soundingConcertMidi(written, clef)
            val concertLbl = pitchLabel(concert)
            val writtenLbl = pitchLabel(written)
            val distractorOffsets = listOf(-3, -2, 2, 4, 5, -5)
            val distractors = distractorOffsets
                .map { pitchLabel((concert + it).coerceIn(36, 96)) }
                .filter { it != concertLbl }
                .distinct()
                .take(3)
            val options = (listOf(concertLbl) + distractors).shuffled(rng)
            ScoreReadingQuestion(
                id = "sr_${clef.id}_$written",
                clef = clef,
                writtenMidi = written,
                concertMidi = concert,
                writtenLabel = writtenLbl,
                concertLabel = concertLbl,
                options = options,
                correctIndex = options.indexOf(concertLbl).coerceAtLeast(0),
                explanation = explain,
            )
        }
    }
}
