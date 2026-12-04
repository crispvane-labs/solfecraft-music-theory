package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class FugueAnswerType(val label: String) {
    Real("Real Answer"),
    Tonal("Tonal Answer"),
}

data class FugueExpositionPreset(
    val id: String,
    val title: String,
    val composerRef: String,
    val keyLabel: String,
    val answerType: FugueAnswerType,
    val explanation: String,
    val subjectMidis: List<Int>,
    val answerMidis: List<Int>,
    val countersubjectMidis: List<Int>,
    val strettoOverlapBeats: Int,
)

data class InvertibleCheckResult(
    val originalIntervals: List<Int>,
    val invertedIntervals: List<Int>,
    val unsafeFifthCount: Int,
    val cleanAtOctave: Boolean,
    val summary: String,
)

data class FugueQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val audioChords: List<List<Int>>,
)

object FugueCounterpointEngine {

    val presets: List<FugueExpositionPreset> = listOf(
        FugueExpositionPreset(
            id = "fugue_wtc_cm",
            title = "WTC I • C Minor Exposition",
            composerRef = "J.S. Bach BWV 847",
            keyLabel = "C minor",
            answerType = FugueAnswerType.Tonal,
            explanation = "Leaping 1→5 (C–G) in the subject answers as G→C (tonal mutation) so tonic-dominant harmony stays centered in C minor.",
            subjectMidis = listOf(60, 59, 60, 55, 63, 60, 59, 60),
            answerMidis = listOf(67, 66, 67, 60, 72, 67, 66, 67),
            countersubjectMidis = listOf(51, 50, 48, 55, 56, 55, 50, 48),
            strettoOverlapBeats = 4,
        ),
        FugueExpositionPreset(
            id = "fugue_wtc_c_maj",
            title = "WTC I • C Major Stretto Entry",
            composerRef = "J.S. Bach BWV 846",
            keyLabel = "C Major",
            answerType = FugueAnswerType.Real,
            explanation = "All intervals transpose verbatim up a Perfect 5th (Real Answer) and overlap cleanly in 2-beat Stretto imitation.",
            subjectMidis = listOf(60, 62, 64, 65, 67, 65, 64, 60),
            answerMidis = listOf(67, 69, 71, 72, 74, 72, 71, 67),
            countersubjectMidis = listOf(55, 53, 52, 50, 48, 50, 52, 55),
            strettoOverlapBeats = 2,
        ),
        FugueExpositionPreset(
            id = "fugue_gm_tonal",
            title = "G Minor Subject & Tonal Answer",
            composerRef = "Baroque Model (1→5 Head)",
            keyLabel = "G minor",
            answerType = FugueAnswerType.Tonal,
            explanation = "Subject opens on G4–D5 (tonic→dominant); answer replies D4–G4 (dominant→tonic) while the countersubject moves in contrary 3rds and 6ths.",
            subjectMidis = listOf(55, 62, 61, 62, 58, 57, 55, 55),
            answerMidis = listOf(62, 67, 66, 67, 65, 63, 62, 62),
            countersubjectMidis = listOf(50, 51, 54, 55, 53, 51, 50, 46),
            strettoOverlapBeats = 3,
        ),
        FugueExpositionPreset(
            id = "fugue_d_real",
            title = "D Major Invertible Subject",
            composerRef = "Double Counterpoint at 8ve",
            keyLabel = "D Major",
            answerType = FugueAnswerType.Real,
            explanation = "Written exclusively with 3rds, 6ths, and octaves (zero unstable 5ths), letting countersubject flip freely above or below.",
            subjectMidis = listOf(62, 64, 66, 69, 67, 66, 64, 62),
            answerMidis = listOf(69, 71, 73, 76, 74, 73, 71, 69),
            countersubjectMidis = listOf(50, 52, 54, 57, 55, 54, 52, 50),
            strettoOverlapBeats = 4,
        ),
    )

    val quizQuestions: List<FugueQuizQuestion> = listOf(
        FugueQuizQuestion(
            id = "fq_tonal_trigger",
            prompt = "Which melodic feature in a fugue subject classically triggers a Tonal Answer rather than a strict Real Answer?",
            options = listOf(
                "A prominent tonic-to-dominant (1 → 5) head motif",
                "Purely stepwise motion starting on the 3rd degree",
                "A slow whole-note scale without leaps",
                "Chromatic passing tones at the cadence",
            ),
            correctIndex = 0,
            explanation = "Answering 1→5 with 5→1 preserves tonic stability in the exposition.",
            audioChords = listOf(listOf(60), listOf(67), listOf(67), listOf(60)),
        ),
        FugueQuizQuestion(
            id = "fq_fifth_inversion",
            prompt = "Why must a Baroque countersubject treat vertical Perfect 5ths carefully for Double Counterpoint at the Octave?",
            options = listOf(
                "A 5th inverts into a Perfect 4th against the bass, which behaves as a dissonance",
                "A 5th inverts into a tritone",
                "A 5th becomes a unison when inverted",
                "3rds invert into minor 2nds",
            ),
            correctIndex = 0,
            explanation = "Interval complement mod 12/octave: 5th inverts into 4th; 3rds and 6ths invert safely into 6ths and 3rds.",
            audioChords = listOf(listOf(55, 62), listOf(62, 67)),
        ),
        FugueQuizQuestion(
            id = "fq_stretto",
            prompt = "What happens during 'Stretto' near a fugue's climax?",
            options = listOf(
                "Voices overlap imitative entries before the previous subject finishes",
                "The subject is silenced for a solo organ pedal",
                "All voices drop an octave in homophony",
                "Only the countersubject plays without the subject",
            ),
            correctIndex = 0,
            explanation = "Stretto tightens imitative entries so subject and answer overlap canonically.",
            audioChords = listOf(listOf(60), listOf(62), listOf(64, 67), listOf(65, 69)),
        ),
        FugueQuizQuestion(
            id = "fq_real_answer",
            prompt = "A fugue answer that transposes every interval of the subject strictly up a 5th (or down a 4th) is called:",
            options = listOf("Tonal Answer", "Real Answer", "Invertible Episode", "Augmentation"),
            correctIndex = 1,
            explanation = "Exact intervallic transposition to the dominant defines a Real Answer.",
            audioChords = listOf(listOf(60), listOf(64), listOf(67), listOf(67), listOf(71), listOf(74)),
        ),
        FugueQuizQuestion(
            id = "fq_invertible_3rd",
            prompt = "When two lines forming a Major 3rd (4 semitones) swap octaves cleanly, what consonant interval results?",
            options = listOf("Minor 6th", "Major 7th", "Tritone", "Minor 2nd"),
            correctIndex = 0,
            explanation = "3rds invert to 6ths (12 - 4 = 8 semitones = Minor 6th), staying richly consonant.",
            audioChords = listOf(listOf(60, 64), listOf(64, 72)),
        ),
    )

    fun checkInvertibleAtOctave(
        upperMidis: List<Int>,
        lowerMidis: List<Int>,
    ): InvertibleCheckResult {
        val len = minOf(upperMidis.size, lowerMidis.size).coerceAtMost(32)
        if (len == 0) {
            return InvertibleCheckResult(
                originalIntervals = emptyList(),
                invertedIntervals = emptyList(),
                unsafeFifthCount = 0,
                cleanAtOctave = true,
                summary = "No notes to inspect.",
            )
        }
        val orig = ArrayList<Int>(len)
        val inv = ArrayList<Int>(len)
        var fifths = 0
        for (i in 0 until len) {
            val u = upperMidis[i].coerceIn(21, 108)
            val l = lowerMidis[i].coerceIn(21, 108)
            val mod12 = abs(u - l) % 12
            val invertedMod12 = (12 - mod12) % 12
            orig += mod12
            inv += invertedMod12
            if (mod12 == 7) fifths += 1
        }
        val clean = fifths == 0
        val summary = if (clean) {
            "Clean double counterpoint at 8ve (0 fifths → 0 unstable 4ths when flipped)."
        } else {
            "$fifths vertical 5th(s) invert into unstable 4ths when voices swap octaves."
        }
        return InvertibleCheckResult(
            originalIntervals = orig,
            invertedIntervals = inv,
            unsafeFifthCount = fifths,
            cleanAtOctave = clean,
            summary = summary,
        )
    }

    fun buildExpositionPlayback(
        preset: FugueExpositionPreset,
        strettoMode: Boolean = false,
        invertVoices: Boolean = false,
    ): List<List<Int>> {
        val subjLen = preset.subjectMidis.size.coerceIn(1, 16)
        val overlap = preset.strettoOverlapBeats.coerceIn(1, subjLen - 1)
        val answerOffset = if (strettoMode) overlap else subjLen
        val totalBeats = (answerOffset + subjLen).coerceAtMost(24)

        val steps = ArrayList<List<Int>>(totalBeats)
        for (beat in 0 until totalBeats) {
            val chord = mutableListOf<Int>()
            preset.subjectMidis.getOrNull(beat)?.let { chord.add(it.coerceIn(36, 84)) }
            val ansIdx = beat - answerOffset
            if (ansIdx in preset.answerMidis.indices) {
                var ansNote = preset.answerMidis[ansIdx]
                val csRaw = preset.countersubjectMidis.getOrNull(ansIdx)
                var csNote = csRaw
                if (invertVoices && csRaw != null) {
                    ansNote -= 12
                    csNote = csRaw + 12
                }
                chord.add(ansNote.coerceIn(36, 84))
                csNote?.let { chord.add(it.coerceIn(36, 84)) }
            }
            if (chord.isEmpty()) chord.add(60)
            steps.add(chord.distinct().sorted())
        }
        return steps
    }
}
