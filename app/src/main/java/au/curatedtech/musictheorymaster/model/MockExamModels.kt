package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import kotlin.math.roundToInt

enum class ExamGrade(
    val level: Int,
    val label: String,
    val subtitle: String,
    val questionCount: Int,
    val timeLimitSec: Int,
    val baseXp: Int,
) {
    Grade1(
        level = 1,
        label = "Grade 1",
        subtitle = "Treble/Bass notes, simple key signatures & basic triads",
        questionCount = 8,
        timeLimitSec = 240,
        baseXp = 30,
    ),
    Grade2(
        level = 2,
        label = "Grade 2",
        subtitle = "Expanded ledger notes, up to 3♯/♭ keys & major/minor intervals",
        questionCount = 10,
        timeLimitSec = 300,
        baseXp = 40,
    ),
    Grade3(
        level = 3,
        label = "Grade 3",
        subtitle = "Compound keys, harmonic intervals, inversions & cadences",
        questionCount = 10,
        timeLimitSec = 300,
        baseXp = 50,
    ),
    Grade4(
        level = 4,
        label = "Grade 4",
        subtitle = "All clefs, 5♯/♭ keys, tritone/7th ears & chord inversions",
        questionCount = 12,
        timeLimitSec = 360,
        baseXp = 65,
    ),
    Grade5(
        level = 5,
        label = "Grade 5",
        subtitle = "Full 15 key signatures, 7th chords, cadences & advanced rhythms",
        questionCount = 12,
        timeLimitSec = 360,
        baseXp = 80,
    ),
    Grade6(
        level = 6,
        label = "Grade 6",
        subtitle = "SATB voice-leading, figured bass (6, 6/4, 6/5, 4/3, 4/2), 5/4 & 9/8 & suspensions",
        questionCount = 14,
        timeLimitSec = 420,
        baseXp = 100,
    ),
    Grade7(
        level = 7,
        label = "Grade 7",
        subtitle = "Secondary dominants, Neapolitan 6th (♭II6), 7/8 & 12/8 & melodic embellishments",
        questionCount = 14,
        timeLimitSec = 420,
        baseXp = 120,
    ),
    Grade8(
        level = 8,
        label = "Grade 8",
        subtitle = "Italian Augmented 6th (It+6), classical chorale excerpts, SATB faults & advanced harmony",
        questionCount = 15,
        timeLimitSec = 480,
        baseXp = 150,
    );

    companion object {
        fun byLevel(level: Int): ExamGrade =
            entries.firstOrNull { it.level == level } ?: Grade1
    }
}

enum class ExamDomain(
    val label: String,
    val weakSpotCategory: WeakSpotCategory,
) {
    SightReading(label = "Sight Reading", weakSpotCategory = WeakSpotCategory.Note),
    KeySignatures(label = "Key Signatures", weakSpotCategory = WeakSpotCategory.KeySignature),
    Intervals(label = "Intervals", weakSpotCategory = WeakSpotCategory.Interval),
    ChordsAndInversions(label = "Chords & Inversions", weakSpotCategory = WeakSpotCategory.Chord),
    Cadences(label = "Cadences", weakSpotCategory = WeakSpotCategory.Cadence),
    Rhythm(label = "Rhythm & Meter", weakSpotCategory = WeakSpotCategory.Rhythm),
    TermsSigns(label = "Terms & Signs", weakSpotCategory = WeakSpotCategory.Terms),
    SatbHarmony(label = "SATB Voice-Leading", weakSpotCategory = WeakSpotCategory.Chord),
    FiguredBass(label = "Figured Bass & Excerpts", weakSpotCategory = WeakSpotCategory.Chord),
    NonChordTones(label = "Non-Chord Tones", weakSpotCategory = WeakSpotCategory.Chord),
}

enum class ExamTier(
    val label: String,
    val minPercent: Int,
) {
    Distinction(label = "Distinction", minPercent = 87),
    Merit(label = "Merit", minPercent = 75),
    Pass(label = "Pass", minPercent = 66),
    NeedsReview(label = "Needs Review", minPercent = 0);

    companion object {
        fun forPercent(percent: Int): ExamTier = when {
            percent >= Distinction.minPercent -> Distinction
            percent >= Merit.minPercent -> Merit
            percent >= Pass.minPercent -> Pass
            else -> NeedsReview
        }
    }
}

data class MockExamQuestion(
    val id: String,
    val index: Int,
    val domain: ExamDomain,
    val promptTitle: String,
    val promptSubtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val weakSpotKey: String,
    val weakSpotLabel: String,
    val staffNoteId: String? = null,
    val staffClefMode: StaffClefMode = StaffClefMode.Treble,
    val keySignatureSpec: KeySignatureSpec? = null,
    val audioSequenceMidi: List<List<Int>>? = null,
    val audioStepMs: Int = 520,
) {
    val correctOption: String
        get() = options.getOrElse(correctIndex) { "" }
}

data class DomainExamSummary(
    val domain: ExamDomain,
    val correctCount: Int,
    val totalCount: Int,
) {
    val percent: Int
        get() = if (totalCount <= 0) 100 else ((correctCount * 100.0) / totalCount).roundToInt().coerceIn(0, 100)
}

data class MissedExamReviewItem(
    val question: MockExamQuestion,
    val selectedOption: String?,
)

data class MockExamResult(
    val grade: ExamGrade,
    val correctCount: Int,
    val totalCount: Int,
    val scorePercent: Int,
    val tier: ExamTier,
    val elapsedSec: Int,
    val domainBreakdown: List<DomainExamSummary>,
    val missedQuestions: List<MissedExamReviewItem>,
    val xpEarned: Int,
)

object MockExamGenerator {

    private data class SightPromptSeed(
        val noteId: String,
        val clef: StaffClefMode,
        val distractors: List<String>,
    )

    private val beginnerNotes = listOf(
        SightPromptSeed("E", StaffClefMode.Treble, listOf("F4", "G4", "C4")),
        SightPromptSeed("G", StaffClefMode.Treble, listOf("E4", "B4", "F4")),
        SightPromptSeed("C5", StaffClefMode.Treble, listOf("A4", "E5", "B4")),
        SightPromptSeed("G2", StaffClefMode.Bass, listOf("B2", "D3", "F2")),
        SightPromptSeed("F3", StaffClefMode.Bass, listOf("D3", "A3", "C3")),
        SightPromptSeed("C4", StaffClefMode.GrandStaff, listOf("A3", "E4", "G3")),
    )

    private val advancedNotes = listOf(
        SightPromptSeed("A", StaffClefMode.Treble, listOf("F4", "C5", "G4")),
        SightPromptSeed("F", StaffClefMode.Treble, listOf("D4", "A4", "E4")),
        SightPromptSeed("D3", StaffClefMode.Bass, listOf("B2", "F3", "G2")),
        SightPromptSeed("B3", StaffClefMode.Bass, listOf("G3", "D4", "A3")),
        SightPromptSeed("D", StaffClefMode.GrandStaff, listOf("C4", "F4", "B3")),
        SightPromptSeed("E3", StaffClefMode.GrandStaff, listOf("C3", "G3", "A2")),
        SightPromptSeed("C4", StaffClefMode.Alto, listOf("A3", "E4", "B3")),
        SightPromptSeed("G", StaffClefMode.Alto, listOf("E4", "C4", "F3")),
        SightPromptSeed("C4", StaffClefMode.Tenor, listOf("A3", "E4", "F3")),
        SightPromptSeed("D3", StaffClefMode.Tenor, listOf("F3", "A3", "C4")),
    )

    fun generateExam(
        grade: ExamGrade,
        seed: Int = 0,
    ): List<MockExamQuestion> {
        val safeSeed = seed.coerceAtLeast(0)
        val count = grade.questionCount
        val domainsCycle = when (grade) {
            ExamGrade.Grade1 -> listOf(
                ExamDomain.SightReading,
                ExamDomain.KeySignatures,
                ExamDomain.Intervals,
                ExamDomain.ChordsAndInversions,
                ExamDomain.TermsSigns,
                ExamDomain.Rhythm,
                ExamDomain.SightReading,
                ExamDomain.KeySignatures,
            )
            ExamGrade.Grade2 -> listOf(
                ExamDomain.SightReading,
                ExamDomain.KeySignatures,
                ExamDomain.Intervals,
                ExamDomain.ChordsAndInversions,
                ExamDomain.TermsSigns,
                ExamDomain.Rhythm,
            )
            ExamGrade.Grade3, ExamGrade.Grade4, ExamGrade.Grade5 -> listOf(
                ExamDomain.SightReading,
                ExamDomain.KeySignatures,
                ExamDomain.Intervals,
                ExamDomain.ChordsAndInversions,
                ExamDomain.Cadences,
                ExamDomain.TermsSigns,
                ExamDomain.Rhythm,
            )
            ExamGrade.Grade6, ExamGrade.Grade7, ExamGrade.Grade8 -> listOf(
                ExamDomain.FiguredBass,
                ExamDomain.SatbHarmony,
                ExamDomain.NonChordTones,
                ExamDomain.Rhythm,
                ExamDomain.Cadences,
                ExamDomain.KeySignatures,
                ExamDomain.TermsSigns,
            )
        }

        return (0 until count).map { idx ->
            val domain = domainsCycle[(idx + safeSeed) % domainsCycle.size]
            when (domain) {
                ExamDomain.SightReading -> buildSightQuestion(grade, idx, safeSeed)
                ExamDomain.KeySignatures -> buildKeySignatureQuestion(grade, idx, safeSeed)
                ExamDomain.Intervals -> buildIntervalQuestion(grade, idx, safeSeed)
                ExamDomain.ChordsAndInversions -> buildChordOrInversionQuestion(grade, idx, safeSeed)
                ExamDomain.Cadences -> buildCadenceQuestion(idx, safeSeed)
                ExamDomain.Rhythm -> buildRhythmTheoryQuestion(grade, idx, safeSeed)
                ExamDomain.TermsSigns -> buildTermQuestion(grade, idx, safeSeed)
                ExamDomain.SatbHarmony -> buildSatbQuestion(grade, idx, safeSeed)
                ExamDomain.FiguredBass -> buildFiguredBassQuestion(grade, idx, safeSeed)
                ExamDomain.NonChordTones -> buildNonChordToneQuestion(grade, idx, safeSeed)
            }
        }
    }

    private fun rotateOptions(
        correct: String,
        distractors: List<String>,
        shiftSeed: Int,
    ): Pair<List<String>, Int> {
        val combined = (listOf(correct) + distractors.filter { it != correct }).distinct().take(4)
        val padded = if (combined.size < 4) {
            combined + listOf("C", "G", "D", "F").filter { it !in combined }.take(4 - combined.size)
        } else {
            combined
        }
        val shift = ((shiftSeed % padded.size) + padded.size) % padded.size
        val rotated = padded.indices.map { i -> padded[(i + shift) % padded.size] }
        return rotated to rotated.indexOf(correct).coerceAtLeast(0)
    }

    private fun buildSightQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val pool = when {
            grade.level <= 2 -> beginnerNotes
            grade.level == 3 -> beginnerNotes + advancedNotes.filter {
                it.clef != StaffClefMode.Alto && it.clef != StaffClefMode.Tenor
            }
            grade.level == 4 -> beginnerNotes + advancedNotes.filter { it.clef != StaffClefMode.Tenor }
            else -> beginnerNotes + advancedNotes
        }
        val pick = pool[(index * 2 + seed) % pool.size]
        val answer = StaffNoteCatalog.pitchLabelForNote(pick.noteId, preferFlats = false)
        val (options, correctIdx) = rotateOptions(answer, pick.distractors, index + seed)
        return MockExamQuestion(
            id = "exam_g${grade.level}_sight_$index",
            index = index,
            domain = ExamDomain.SightReading,
            promptTitle = "Identify the pitch displayed on the ${pick.clef.label}:",
            promptSubtitle = "${grade.label} • Pitch Notation",
            options = options,
            correctIndex = correctIdx,
            explanation = "On the ${pick.clef.label}, this line/space position reads as $answer.",
            weakSpotKey = "note_${pick.clef.id}_${pick.noteId}",
            weakSpotLabel = "${pick.clef.shortLabel} $answer",
            staffNoteId = pick.noteId,
            staffClefMode = pick.clef,
        )
    }

    private fun buildKeySignatureQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val maxAccidentals = when (grade) {
            ExamGrade.Grade1 -> 1
            ExamGrade.Grade2 -> 3
            ExamGrade.Grade3 -> 4
            ExamGrade.Grade4 -> 5
            ExamGrade.Grade5, ExamGrade.Grade6, ExamGrade.Grade7, ExamGrade.Grade8 -> 7
        }
        val allowed = KeySignatureCatalog.allSignatures.filter { it.count <= maxAccidentals }
        val spec = allowed[(index + seed) % allowed.size]
        val askMinor = grade.level >= 2 && (index + seed) % 2 == 1
        val answer = if (askMinor) spec.minorName else spec.majorName
        val distractors = allowed
            .filter { it.id != spec.id }
            .sortedBy { kotlin.math.abs(it.count - spec.count) }
            .map { if (askMinor) it.minorName else it.majorName }
            .distinct()
            .take(3)
        val (options, correctIdx) = rotateOptions(answer, distractors, index + 1 + seed)
        val clef = if (grade.level >= 3 && index % 2 == 1) StaffClefMode.Bass else StaffClefMode.Treble
        val promptTarget = if (askMinor) "Relative Minor key" else "Major key"
        return MockExamQuestion(
            id = "exam_g${grade.level}_keysig_$index",
            index = index,
            domain = ExamDomain.KeySignatures,
            promptTitle = "Name the $promptTarget for this key signature:",
            promptSubtitle = "${clef.label} • ${spec.count} Accidental(s)",
            options = options,
            correctIndex = correctIdx,
            explanation = "${spec.summaryBadge} identifies ${spec.majorName} and relative ${spec.minorName}.",
            weakSpotKey = "keysig_${spec.id}",
            weakSpotLabel = spec.majorName,
            staffClefMode = clef,
            keySignatureSpec = spec,
        )
    }

    private fun buildIntervalQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val direction = when {
            grade.level <= 2 -> IntervalDirection.Ascending
            (index + seed) % 3 == 0 -> IntervalDirection.Harmonic
            (index + seed) % 2 == 0 -> IntervalDirection.Descending
            else -> IntervalDirection.Ascending
        }
        val deck = EarLabCatalog.intervalQuizDeck(direction)
        val filtered = if (grade.level <= 2) {
            deck.filter { it.targetInterval.semitones in setOf(2, 3, 4, 5, 7, 12) }.ifEmpty { deck }
        } else {
            deck
        }
        val q = filtered[(index + seed) % filtered.size]
        val options = q.choices.map { it.label }
        val correctIdx = q.choices.indexOfFirst { it == q.targetInterval }.coerceAtLeast(0)
        return MockExamQuestion(
            id = "exam_g${grade.level}_interval_$index",
            index = index,
            domain = ExamDomain.Intervals,
            promptTitle = "Listen to the ${direction.label.lowercase()} interval from ${q.rootLabel}:",
            promptSubtitle = "${q.targetInterval.semitones} semitones • Aural Interval",
            options = options,
            correctIndex = correctIdx,
            explanation = "${q.targetInterval.label} spans ${q.targetInterval.semitones} semitones (${q.targetInterval.mnemonic}).",
            weakSpotKey = "interval_${q.targetInterval.id}",
            weakSpotLabel = q.targetInterval.label,
            audioSequenceMidi = q.playbackSequence,
            audioStepMs = if (direction == IntervalDirection.Harmonic) 950 else 500,
        )
    }

    private fun buildChordOrInversionQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val askInversion = grade.level >= 3 && (index + seed) % 2 == 1
        val askSeventh = grade.level >= 4 && !askInversion && (index % 3 == 0)
        return when {
            askInversion -> {
                val deck = CadenceInversionCatalog.inversionQuizDeck
                val q = deck[(index + seed) % deck.size]
                val options = ChordInversion.entries.map { "${it.label} (${it.figuredBass})" } + "Root Minor 7th (7)"
                val targetStr = "${q.targetInversion.label} (${q.targetInversion.figuredBass})"
                val (rotated, correctIdx) = rotateOptions(targetStr, options.filter { it != targetStr }, index + seed)
                MockExamQuestion(
                    id = "exam_g${grade.level}_inv_$index",
                    index = index,
                    domain = ExamDomain.ChordsAndInversions,
                    promptTitle = "Listen to ${q.chordLabel}. Which inversion puts ${q.bassNoteLabel} in the bass?",
                    promptSubtitle = "Notes heard: ${q.voicingNotesLabel}",
                    options = rotated,
                    correctIndex = correctIdx,
                    explanation = "${q.targetInversion.label} (${q.targetInversion.figuredBass}): ${q.targetInversion.description}",
                    weakSpotKey = "inversion_${q.targetInversion.id}",
                    weakSpotLabel = q.targetInversion.label,
                    audioSequenceMidi = listOf(q.targetMidiNotes),
                    audioStepMs = 950,
                )
            }
            askSeventh -> {
                val deck = MusicTheoryCatalog.seventhEarQuizDeck
                val q = deck[(index + seed) % deck.size]
                val correctTitle = q.options.first { it.isCorrect }.title
                val options = q.options.map { it.title }
                val correctIdx = q.options.indexOfFirst { it.isCorrect }.coerceAtLeast(0)
                MockExamQuestion(
                    id = "exam_g${grade.level}_7th_$index",
                    index = index,
                    domain = ExamDomain.ChordsAndInversions,
                    promptTitle = "Identify the four-note 7th chord quality heard:",
                    promptSubtitle = "Tonic ${q.tonicLabel} • 7th Chord Ear Test",
                    options = options,
                    correctIndex = correctIdx,
                    explanation = "$correctTitle follows ${q.targetSeventhQuality?.formula ?: "stacked 3rds"}.",
                    weakSpotKey = "chord_7th_${q.targetSeventhQuality?.name ?: "major"}",
                    weakSpotLabel = correctTitle,
                    audioSequenceMidi = listOf(q.targetMidiNotes),
                    audioStepMs = 980,
                )
            }
            else -> {
                val deck = MusicTheoryCatalog.earQuizDeck
                val pool = if (grade.level == 1) {
                    deck.filter { it.targetQuality == TriadQuality.Major || it.targetQuality == TriadQuality.Minor }
                        .ifEmpty { deck }
                } else {
                    deck
                }
                val q = pool[(index + seed) % pool.size]
                val correctTitle = q.options.first { it.isCorrect }.title
                val options = q.options.map { it.title }
                val correctIdx = q.options.indexOfFirst { it.isCorrect }.coerceAtLeast(0)
                MockExamQuestion(
                    id = "exam_g${grade.level}_triad_$index",
                    index = index,
                    domain = ExamDomain.ChordsAndInversions,
                    promptTitle = "Identify the triad quality played from ${q.tonicLabel}:",
                    promptSubtitle = "Harmonic Ear Test",
                    options = options,
                    correctIndex = correctIdx,
                    explanation = "$correctTitle is built from ${q.targetQuality?.formula ?: "Major/Minor 3rds"}.",
                    weakSpotKey = "chord_triad_${q.targetQuality?.name ?: "major"}",
                    weakSpotLabel = correctTitle,
                    audioSequenceMidi = listOf(q.targetMidiNotes),
                    audioStepMs = 920,
                )
            }
        }
    }

    private fun buildCadenceQuestion(
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val deck = CadenceInversionCatalog.cadenceQuizDeck
        val q = deck[(index + seed) % deck.size]
        val options = CadenceType.entries.map { "${it.label} (${it.romanFormula})" }
        val correctIdx = CadenceType.entries.indexOf(q.targetCadence).coerceAtLeast(0)
        return MockExamQuestion(
            id = "exam_cad_$index",
            index = index,
            domain = ExamDomain.Cadences,
            promptTitle = "Listen to the 3-chord phrase in ${q.keyLabel} and identify the cadence:",
            promptSubtitle = "${q.keyLabel} • Harmonic Resolution",
            options = options,
            correctIndex = correctIdx,
            explanation = "${q.targetCadence.label} (${q.targetCadence.romanFormula}): ${q.targetCadence.description}",
            weakSpotKey = "cadence_${q.targetCadence.id}",
            weakSpotLabel = q.targetCadence.label,
            audioSequenceMidi = q.chordSequenceMidi,
            audioStepMs = 580,
        )
    }

    private fun buildRhythmTheoryQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        if (grade.level >= 6) {
            val pool = MeterBeamingCatalog.questions
            val q = pool[(index + grade.level + seed) % pool.size]
            return MockExamQuestion(
                id = "exam_g${grade.level}_beaming_$index",
                index = index,
                domain = ExamDomain.Rhythm,
                promptTitle = q.prompt,
                promptSubtitle = "${grade.label} • ${q.topic.label} (${q.meter.label})",
                options = q.choices,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                weakSpotKey = "rhythm_${q.meter.id}",
                weakSpotLabel = "${q.meter.label} Beaming & Grouping",
                audioSequenceMidi = q.audioPulseSequence,
                audioStepMs = q.stepDurationMs,
            )
        }
        val prompts = listOf(
            Triple(
                "How many quarter-note beats fill one measure in 3/4 Waltz time?",
                "3 beats per bar",
                listOf("2 beats per bar", "4 beats per bar", "6 beats per bar"),
            ),
            Triple(
                "In 6/8 Compound Duple time, which beat receives the secondary accent?",
                "Beat 4 (eighth note 4)",
                listOf("Beat 2", "Beat 3", "Beat 5"),
            ),
            Triple(
                "What total beat value does a Dotted Quarter Note carry in 4/4 time?",
                "1.5 beats (3 eighth notes)",
                listOf("1.0 beat", "2.0 beats", "0.75 beats"),
            ),
            Triple(
                "What does an Eighth-Note Triplet fit inside one quarter-note beat?",
                "3 equal notes in 1 beat",
                listOf("2 equal notes in 1 beat", "4 equal notes in 1 beat", "3 notes in 2 beats"),
            ),
        )
        val chosen = prompts[(index + grade.level + seed) % prompts.size]
        val (options, correctIdx) = rotateOptions(chosen.second, chosen.third, index + seed)
        return MockExamQuestion(
            id = "exam_g${grade.level}_rhythm_$index",
            index = index,
            domain = ExamDomain.Rhythm,
            promptTitle = chosen.first,
            promptSubtitle = "${grade.label} • Meter & Time Signatures",
            options = options,
            correctIndex = correctIdx,
            explanation = "Correct meter principle: ${chosen.second}.",
            weakSpotKey = "rhythm_4_4",
            weakSpotLabel = "4/4 Meter & Subdivisions",
        )
    }

    private fun buildTermQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val deck = MusicalTermsCatalog.buildFlashcardDeck(
            maxGrade = grade.level.coerceAtMost(5),
            count = 8,
            seed = seed + index,
        )
        val q = deck[index % deck.size]
        val audioSeq = q.termEntry.demoEvents
            .filter { it.midiNotes.isNotEmpty() }
            .takeIf { it.isNotEmpty() }
            ?.map { it.midiNotes }
        return MockExamQuestion(
            id = "exam_g${grade.level}_term_$index",
            index = index,
            domain = ExamDomain.TermsSigns,
            promptTitle = "What does the musical term \"${q.termEntry.term}\" mean?",
            promptSubtitle = "${grade.label} • ${q.termEntry.category.label} (Grade ${q.termEntry.grade})",
            options = q.choices,
            correctIndex = q.choices.indexOf(q.correctChoice).coerceAtLeast(0),
            explanation = "${q.termEntry.term}: ${q.termEntry.shortMeaning}. ${q.termEntry.examNote}",
            weakSpotKey = "term_${q.termEntry.id}",
            weakSpotLabel = q.termEntry.term,
            audioSequenceMidi = audioSeq,
            audioStepMs = 260,
        )
    }

    private fun buildSatbQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val drills = SatbVoiceLeadingEngine.fixDrills
        val drill = drills[(index + seed) % drills.size]
        val distractorLabels = listOf(
            VoiceLeadingViolationKind.ParallelFifths.label,
            VoiceLeadingViolationKind.ParallelOctaves.label,
            VoiceLeadingViolationKind.SpacingExceedsOctave.label,
            VoiceLeadingViolationKind.DoubledLeadingTone.label,
            VoiceLeadingViolationKind.VoiceCrossing.label,
        ).filter { it != drill.expectedIssueKind.label }
        val (options, correctIdx) = rotateOptions(
            correct = drill.expectedIssueKind.label,
            distractors = distractorLabels,
            shiftSeed = index + seed,
        )
        return MockExamQuestion(
            id = "exam_g${grade.level}_satb_$index",
            index = index,
            domain = ExamDomain.SatbHarmony,
            promptTitle = drill.prompt,
            promptSubtitle = "${grade.label} • ${drill.title} (${drill.keyLabel})",
            options = options,
            correctIndex = correctIdx,
            explanation = "${drill.expectedIssueKind.label}: ${drill.hint}",
            weakSpotKey = "satb_${drill.expectedIssueKind.name.lowercase()}",
            weakSpotLabel = drill.expectedIssueKind.label,
            audioSequenceMidi = drill.brokenChords.map { it.midiNotesSorted() },
            audioStepMs = 620,
        )
    }

    private fun buildFiguredBassQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val pool = FiguredBassCatalog.allQuestions
            .filter { it.grade <= grade.level }
            .ifEmpty { FiguredBassCatalog.allQuestions }
        val q = pool[(index * 2 + grade.level + seed) % pool.size]
        return MockExamQuestion(
            id = "exam_g${grade.level}_fb_$index",
            index = index,
            domain = ExamDomain.FiguredBass,
            promptTitle = q.prompt,
            promptSubtitle = "${grade.label} • Bass ${q.bassNoteName} (${q.figures.joinToString("/")})",
            options = q.choices,
            correctIndex = q.correctIndex,
            explanation = q.explanation,
            weakSpotKey = "fb_${q.id}",
            weakSpotLabel = "Figured Bass ${q.figures.joinToString("/")}",
            audioSequenceMidi = q.chordSequence,
            audioStepMs = q.stepDurationMs,
        )
    }

    private fun buildNonChordToneQuestion(
        grade: ExamGrade,
        index: Int,
        seed: Int,
    ): MockExamQuestion {
        val pool = NonChordToneCatalog.questions
        val q = pool[(index + grade.level + seed) % pool.size]
        val options = q.choices.map { "${it.code} — ${it.label}" }
        val correctIdx = q.choices.indexOf(q.kind).coerceAtLeast(0)
        return MockExamQuestion(
            id = "exam_g${grade.level}_nct_$index",
            index = index,
            domain = ExamDomain.NonChordTones,
            promptTitle = "Identify the non-chord tone in '${q.title}' (${q.keyLabel}): ${q.events.joinToString(" → ") { it.chordSymbol }}",
            promptSubtitle = "${grade.label} • Embellishments & Suspensions",
            options = options,
            correctIndex = correctIdx,
            explanation = q.explanation,
            weakSpotKey = "nct_${q.kind.code.lowercase()}",
            weakSpotLabel = q.kind.label,
            audioSequenceMidi = NonChordToneCatalog.buildFullPlaybackEvents(q),
            audioStepMs = 520,
        )
    }
}

object MockExamScorer {

    fun gradeExam(
        grade: ExamGrade,
        questions: List<MockExamQuestion>,
        selectedAnswers: Map<Int, Int>,
        elapsedSec: Int,
    ): MockExamResult {
        if (questions.isEmpty()) {
            return MockExamResult(
                grade = grade,
                correctCount = 0,
                totalCount = 0,
                scorePercent = 0,
                tier = ExamTier.NeedsReview,
                elapsedSec = elapsedSec.coerceIn(0, grade.timeLimitSec),
                domainBreakdown = emptyList(),
                missedQuestions = emptyList(),
                xpEarned = 5,
            )
        }

        val domainTotals = linkedMapOf<ExamDomain, Pair<Int, Int>>()
        val missed = mutableListOf<MissedExamReviewItem>()
        var correctCount = 0

        questions.forEachIndexed { idx, question ->
            val picked = selectedAnswers[idx]
            val isCorrect = picked != null && picked in question.options.indices && picked == question.correctIndex
            if (isCorrect) {
                correctCount += 1
            } else {
                val pickedText = picked?.takeIf { it in question.options.indices }?.let { question.options[it] }
                missed.add(MissedExamReviewItem(question = question, selectedOption = pickedText))
            }
            val prev = domainTotals[question.domain] ?: (0 to 0)
            domainTotals[question.domain] = (prev.first + if (isCorrect) 1 else 0) to (prev.second + 1)
        }

        val scorePercent = ((correctCount * 100.0) / questions.size).roundToInt().coerceIn(0, 100)
        val tier = ExamTier.forPercent(scorePercent)
        val xpBonus = when (tier) {
            ExamTier.Distinction -> grade.baseXp + 25
            ExamTier.Merit -> grade.baseXp + 12
            ExamTier.Pass -> grade.baseXp
            ExamTier.NeedsReview -> (grade.baseXp / 3).coerceAtLeast(10)
        }
        val breakdown = domainTotals.entries.map { (domain, counts) ->
            DomainExamSummary(domain = domain, correctCount = counts.first, totalCount = counts.second)
        }
        return MockExamResult(
            grade = grade,
            correctCount = correctCount,
            totalCount = questions.size,
            scorePercent = scorePercent,
            tier = tier,
            elapsedSec = elapsedSec.coerceIn(0, grade.timeLimitSec),
            domainBreakdown = breakdown,
            missedQuestions = missed,
            xpEarned = xpBonus,
        )
    }

    fun encodeExamScores(scores: Map<Int, Int>): String =
        scores.entries
            .filter { (grade, score) -> grade in 1..8 && score in 0..100 }
            .sortedBy { it.key }
            .joinToString(",") { (grade, score) -> "$grade:$score" }

    fun decodeExamScores(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        val parsed = linkedMapOf<Int, Int>()
        raw.split(',').take(12).forEach { entry ->
            val parts = entry.trim().split(':')
            if (parts.size == 2) {
                val grade = parts[0].trim().toIntOrNull()
                val score = parts[1].trim().toIntOrNull()
                if (grade != null && grade in 1..8 && score != null) {
                    parsed[grade] = score.coerceIn(0, 100)
                }
            }
        }
        return parsed
    }
}
