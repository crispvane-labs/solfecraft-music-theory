package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import kotlin.math.roundToInt
import kotlin.random.Random

enum class MasteryDomain(
    val id: String,
    val shortLabel: String,
    val fullLabel: String,
) {
    StaffNotes("staff_notes", "Notes", "Staff Reading"),
    KeySignatures("key_signatures", "Keys", "Key Signatures"),
    Intervals("intervals", "Intervals", "Intervals"),
    Chords("chords", "Chords", "Triads & 7ths"),
    Rhythm("rhythm", "Rhythm", "Rhythm & Meter"),
    Cadences("cadences", "Cadence", "Harmony & SATB"),
    Terms("terms", "Terms", "Terms & Signs"),
    Exams("exams", "Exams", "Graded Exams"),
}

enum class MasteryTier(
    val label: String,
    val symbol: String,
) {
    NeedsFocus("Focus", "●"),
    Building("Build", "▲"),
    Strong("Strong", "◆"),
    Mastered("Master", "★"),
    ;

    companion object {
        fun forScore(scorePercent: Int, dueWeakCount: Int): MasteryTier {
            val safe = scorePercent.coerceIn(0, 100)
            return when {
                dueWeakCount >= 2 || safe < 55 -> NeedsFocus
                safe < 75 -> Building
                safe < 90 -> Strong
                else -> Mastered
            }
        }
    }
}

data class DomainMasteryTile(
    val domain: MasteryDomain,
    val scorePercent: Int,
    val dueWeakCount: Int,
    val tier: MasteryTier,
    val hint: String,
)

data class SmartMixQuestion(
    val id: String,
    val domain: MasteryDomain,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val audioChords: List<List<Int>> = emptyList(),
)

object AdaptiveMasteryEngine {

    private val curatedQuestionBank: List<SmartMixQuestion> = listOf(
        // StaffNotes
        SmartMixQuestion(
            id = "sm_note_treble_f5",
            domain = MasteryDomain.StaffNotes,
            prompt = "In Treble Clef, which note sits on the top line (5th line)?",
            options = listOf("F5", "D5", "E5", "G5"),
            correctIndex = 0,
            explanation = "Treble lines bottom-to-top are E4-G4-B4-D5-F5.",
        ),
        SmartMixQuestion(
            id = "sm_note_bass_a2",
            domain = MasteryDomain.StaffNotes,
            prompt = "In Bass Clef, which pitch sits in the bottom space?",
            options = listOf("G2", "A2", "B2", "C3"),
            correctIndex = 1,
            explanation = "Bass spaces bottom-to-top spell A2-C3-E3-G3.",
        ),
        SmartMixQuestion(
            id = "sm_note_alto_c4",
            domain = MasteryDomain.StaffNotes,
            prompt = "Which line does Middle C (C4) occupy on the Alto Clef?",
            options = listOf("Line 2", "Line 3 (Middle)", "Line 4", "Space 2"),
            correctIndex = 1,
            explanation = "Alto clef centers Middle C directly on the 3rd (middle) line.",
        ),
        // KeySignatures
        SmartMixQuestion(
            id = "sm_key_4_sharps",
            domain = MasteryDomain.KeySignatures,
            prompt = "Which major key has four sharps (F♯, C♯, G♯, D♯)?",
            options = listOf("A Major", "E Major", "B Major", "D Major"),
            correctIndex = 1,
            explanation = "Four sharps indicate E Major (or C♯ minor).",
        ),
        SmartMixQuestion(
            id = "sm_key_3_flats",
            domain = MasteryDomain.KeySignatures,
            prompt = "Which minor key is the relative minor of E♭ Major (3 flats)?",
            options = listOf("G minor", "F minor", "C minor", "B♭ minor"),
            correctIndex = 2,
            explanation = "Go down 3 semitones from E♭ to find C minor.",
        ),
        // Intervals
        SmartMixQuestion(
            id = "sm_int_p5_ear",
            domain = MasteryDomain.Intervals,
            prompt = "Listen or calculate: What interval spans C4 up to G4 (7 semitones)?",
            options = listOf("Perfect 4th", "Tritone", "Perfect 5th", "Major 6th"),
            correctIndex = 2,
            explanation = "C4 to G4 spans 7 semitones — a consonant Perfect 5th.",
            audioChords = listOf(listOf(60), listOf(67), listOf(60, 67)),
        ),
        SmartMixQuestion(
            id = "sm_int_m3_ear",
            domain = MasteryDomain.Intervals,
            prompt = "How many semitones make a minor 3rd (e.g. A4 up to C5)?",
            options = listOf("2", "3", "4", "5"),
            correctIndex = 1,
            explanation = "A minor 3rd measures 3 half steps.",
            audioChords = listOf(listOf(69), listOf(72), listOf(69, 72)),
        ),
        // Chords
        SmartMixQuestion(
            id = "sm_chord_dim7",
            domain = MasteryDomain.Chords,
            prompt = "Hear the stack B–D–F–A♭. What chord quality is this?",
            options = listOf("Half-diminished 7th", "Fully diminished 7th", "Dominant 7th", "Minor 7th"),
            correctIndex = 1,
            explanation = "Symmetrical stacked minor 3rds form a fully diminished 7th chord.",
            audioChords = listOf(listOf(59, 62, 65, 68)),
        ),
        SmartMixQuestion(
            id = "sm_chord_v7_inv",
            domain = MasteryDomain.Chords,
            prompt = "Which figured-bass symbol denotes a 7th chord in first inversion?",
            options = listOf("6/5", "4/3", "4/2", "6/4"),
            correctIndex = 0,
            explanation = "First inversion seventh chords carry a 6 above a 5 (V6/5).",
            audioChords = listOf(listOf(59, 62, 65, 67)),
        ),
        // Rhythm
        SmartMixQuestion(
            id = "sm_rhythm_6_8",
            domain = MasteryDomain.Rhythm,
            prompt = "In 6/8 compound duple meter, how many eighth-note subdivisions fill each dotted-quarter beat?",
            options = listOf("2", "3", "4", "6"),
            correctIndex = 1,
            explanation = "6/8 groups into 2 main beats of 3 eighth notes each.",
        ),
        SmartMixQuestion(
            id = "sm_rhythm_hemiola",
            domain = MasteryDomain.Rhythm,
            prompt = "Accenting 3 beats across two bars of 3/4 (or grouping 6 eighths as 3×2 in 6/8) is called:",
            options = listOf("Anacrusis", "Hemiola", "Ostinato", "Appoggiatura"),
            correctIndex = 1,
            explanation = "Hemiola creates a 3:2 metric shift feel.",
        ),
        // Cadences
        SmartMixQuestion(
            id = "sm_cadence_plagal",
            domain = MasteryDomain.Cadences,
            prompt = "Hear the progression IV → I in C Major (F major to C major). Which cadence is this?",
            options = listOf("Authentic", "Plagal", "Half", "Deceptive"),
            correctIndex = 1,
            explanation = "IV → I produces the warm 'Amen' Plagal Cadence.",
            audioChords = listOf(listOf(53, 60, 65, 69), listOf(48, 60, 64, 67)),
        ),
        SmartMixQuestion(
            id = "sm_cadence_satb_5ths",
            domain = MasteryDomain.Cadences,
            prompt = "Which SATB motion is strictly forbidden in classical chorale writing?",
            options = listOf("Contrary 3rds", "Parallel 5ths between Bass & Soprano", "Stepwise oblique motion", "Doubled tonic root"),
            correctIndex = 1,
            explanation = "Parallel perfect 5ths or octaves undermine independent voice lines.",
        ),
        // Terms
        SmartMixQuestion(
            id = "sm_terms_subito",
            domain = MasteryDomain.Terms,
            prompt = "What does 'subito piano' (sub. p) instruct the performer to do?",
            options = listOf("Gradually get softer", "Play suddenly soft", "Hold softly with pedal", "Play with a warm tone"),
            correctIndex = 1,
            explanation = "Subito means 'suddenly' — drop straight to soft immediately.",
        ),
        SmartMixQuestion(
            id = "sm_terms_morendo",
            domain = MasteryDomain.Terms,
            prompt = "Which Italian term means 'dying away' in volume and often tempo?",
            options = listOf("Marcato", "Morendo", "Vivace", "Sforzando"),
            correctIndex = 1,
            explanation = "Morendo literally translates to 'dying away'.",
        ),
        // Exams
        SmartMixQuestion(
            id = "sm_exam_neapolitan",
            domain = MasteryDomain.Exams,
            prompt = "In C minor, what notes spell the Neapolitan chord (♭II6) from the bass up?",
            options = listOf("F–A♭–D♭", "D♭–F–A♭", "A♭–C–E♭", "E♭–G–B♭"),
            correctIndex = 0,
            explanation = "The Neapolitan ♭II6 places the 3rd (F) in the bass below A♭ and D♭.",
            audioChords = listOf(listOf(53, 61, 68), listOf(55, 62, 67, 71), listOf(48, 60, 63, 67)),
        ),
        SmartMixQuestion(
            id = "sm_exam_aug6_it",
            domain = MasteryDomain.Exams,
            prompt = "Which three scale degrees build an Italian Augmented Sixth chord in minor?",
            options = listOf("♭6, 1, ♯4", "♭6, 1, 2, ♯4", "♭6, 1, ♭3, ♯4", "4, 6, 1"),
            correctIndex = 0,
            explanation = "The Italian +6 combines ♭6 in the bass with tonic (1) and raised ♯4.",
        ),
    )

    fun computeMasteryTiles(progress: UserProgress): List<DomainMasteryTile> {
        val totalLessons = MusicTheoryCatalog.curriculumLessons.size.coerceAtLeast(1)
        val completedFraction = (progress.completedLessonIds.size.toDouble() / totalLessons.toDouble()).coerceIn(0.0, 1.0)
        val baselineFromLessons = (42.0 + completedFraction * 48.0).roundToInt().coerceIn(35, 92)
        val earPercent = if (progress.earTotal > 0) {
            ((progress.earCorrect.coerceAtLeast(0).toDouble() / progress.earTotal.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        } else {
            baselineFromLessons
        }

        fun weakAverageFor(cat: WeakSpotCategory, fallback: Int): Pair<Int, Int> {
            val matching = progress.weakSpotRecords.filter { it.category == cat }
            if (matching.isEmpty()) return fallback.coerceIn(0, 100) to 0
            val avg = matching.map { it.accuracyPercent.coerceIn(0, 100) }.average().roundToInt().coerceIn(0, 100)
            val due = matching.count { it.isDue }
            return avg to due
        }

        val notesStat = weakAverageFor(
            WeakSpotCategory.Note,
            if (progress.bestSpeedAccuracy > 0) progress.bestSpeedAccuracy else baselineFromLessons,
        )
        val keysStat = weakAverageFor(
            WeakSpotCategory.KeySignature,
            if ("unit_5_key_signatures" in progress.completedLessonIds) 88 else baselineFromLessons,
        )
        val intervalsStat = weakAverageFor(WeakSpotCategory.Interval, earPercent)
        val chordsStat = weakAverageFor(
            WeakSpotCategory.Chord,
            if ("unit_4_triads" in progress.completedLessonIds) (earPercent + 6).coerceAtMost(96) else baselineFromLessons,
        )
        val rhythmStat = weakAverageFor(
            WeakSpotCategory.Rhythm,
            if (progress.bestRhythmAccuracy > 0) progress.bestRhythmAccuracy else baselineFromLessons,
        )
        val cadenceStat = weakAverageFor(
            WeakSpotCategory.Cadence,
            if ("unit_6_cadences" in progress.completedLessonIds) 85 else earPercent,
        )
        val termsStat = weakAverageFor(WeakSpotCategory.Terms, baselineFromLessons)
        val bestExam = progress.bestExamScores.values.filter { it in 0..100 }.maxOrNull() ?: baselineFromLessons

        val rawEntries = listOf(
            MasteryDomain.StaffNotes to notesStat,
            MasteryDomain.KeySignatures to keysStat,
            MasteryDomain.Intervals to intervalsStat,
            MasteryDomain.Chords to chordsStat,
            MasteryDomain.Rhythm to rhythmStat,
            MasteryDomain.Cadences to cadenceStat,
            MasteryDomain.Terms to termsStat,
            MasteryDomain.Exams to (bestExam to 0),
        )

        return rawEntries.map { (domain, pair) ->
            val score = pair.first.coerceIn(0, 100)
            val due = pair.second.coerceAtLeast(0)
            val tier = MasteryTier.forScore(score, due)
            val hint = if (due > 0) "$due weak item(s) due" else "${tier.label} ($score%)"
            DomainMasteryTile(
                domain = domain,
                scorePercent = score,
                dueWeakCount = due,
                tier = tier,
                hint = hint,
            )
        }
    }

    fun buildSmartDailyMix(
        progress: UserProgress,
        questionCount: Int = 10,
        seed: Long = 1L,
    ): List<SmartMixQuestion> {
        val targetCount = questionCount.coerceIn(1, 10)
        val tiles = computeMasteryTiles(progress)
        val domainPriority = tiles.sortedWith(
            compareByDescending<DomainMasteryTile> { it.dueWeakCount }
                .thenBy { it.scorePercent }
                .thenBy { it.domain.ordinal },
        ).map { it.domain }

        val rng = Random(seed * 7919L + progress.xpTotal + progress.weakSpotRecords.size)
        val byDomain = curatedQuestionBank.groupBy { it.domain }.mapValues { (_, list) -> list.shuffled(rng) }
        val picked = LinkedHashSet<SmartMixQuestion>(targetCount)

        // Pass 1 & 2: walk weakest domains first to bias toward areas needing review
        for (pass in 0..1) {
            for (domain in domainPriority) {
                if (picked.size >= targetCount) break
                val q = byDomain[domain]?.getOrNull(pass)
                if (q != null) picked.add(q)
            }
        }
        // Pass 3: top up with any remaining shuffled questions if needed
        if (picked.size < targetCount) {
            for (q in curatedQuestionBank.shuffled(rng)) {
                if (picked.size >= targetCount) break
                picked.add(q)
            }
        }
        return picked.toList()
    }
}
