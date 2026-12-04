package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class StrettoTransformMode(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    FifthAnswer("fifth_answer", "Dominant Answer (+P5)", "5th Answer"),
    OctaveStretto("octave_stretto", "Upper Octave (+8ve)", "Octave +8ve"),
    BassInvertible("bass_invertible", "Lower Octave (-8ve)", "Bass -8ve"),
    ContraryInversion("contrary_inv", "Melodic Inversion", "Inverted"),
}

data class StrettoSubjectPreset(
    val id: String,
    val title: String,
    val shortLabel: String,
    val composerRef: String,
    val keyLabel: String,
    val tonicPc: Int,
    val isMinor: Boolean,
    val recommendedDelayBeats: Int,
    val bpm: Int,
    val subjectMidis: List<Int>,
    val summary: String,
)

data class StrettoAnswerAnalysis(
    val answerType: FugueAnswerType,
    val answerMidis: List<Int>,
    val mutatedStepIndices: List<Int>,
    val noteSummary: String,
)

data class StrettoBeatCell(
    val beatIndex: Int,
    val duxMidi: Int?,
    val comesMidi: Int?,
    val duxLabel: String,
    val comesLabel: String,
    val intervalTag: String,
    val isConsonant: Boolean,
    val hasParallelAlert: Boolean,
)

data class StrettoOverlapReport(
    val preset: StrettoSubjectPreset,
    val answerType: FugueAnswerType,
    val transformMode: StrettoTransformMode,
    val delayBeats: Int,
    val answerAnalysis: StrettoAnswerAnalysis,
    val comesMidis: List<Int>,
    val beatCells: List<StrettoBeatCell>,
    val overlappingBeats: Int,
    val consonantOverlaps: Int,
    val parallelAlerts: Int,
    val consonancePercent: Int,
    val feasibilityTag: String,
)

data class FugueStrettoQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Fugue Stretto overlap, Real-vs-Tonal answer mutation, and parallel-perfect analyzer.
 * Bounds generated MIDI pitches (`36..88`) and sequence lengths (`<= 24` events).
 */
object FugueStrettoEngine {

    const val MIN_MIDI = 36
    const val MAX_MIDI = 88
    const val MAX_EVENTS = 24

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val presets: List<StrettoSubjectPreset> = listOf(
        StrettoSubjectPreset(
            id = "stretto_wtc_c_maj",
            title = "WTC I • C Major (BWV 846)",
            shortLabel = "BWV 846 C",
            composerRef = "J.S. Bach",
            keyLabel = "C Major",
            tonicPc = 0,
            isMinor = false,
            recommendedDelayBeats = 1,
            bpm = 84,
            subjectMidis = listOf(60, 62, 64, 65, 67, 65, 64, 60),
            summary = "Stepwise hexachord rising to G4 allows ultra-tight 1-beat stretto in 3rds and 6ths.",
        ),
        StrettoSubjectPreset(
            id = "stretto_wtc_c_min",
            title = "WTC I • C Minor (BWV 847)",
            shortLabel = "BWV 847 Cm",
            composerRef = "J.S. Bach",
            keyLabel = "C Minor",
            tonicPc = 0,
            isMinor = true,
            recommendedDelayBeats = 3,
            bpm = 96,
            subjectMidis = listOf(60, 59, 60, 55, 63, 60, 59, 60),
            summary = "Strong ^1→^5 opening leap (C–G) demands tonal mutation to G–C in the dominant answer.",
        ),
        StrettoSubjectPreset(
            id = "stretto_ao_fugue",
            title = "Art of Fugue • Contrapunctus I",
            shortLabel = "BWV 1080 Dm",
            composerRef = "J.S. Bach",
            keyLabel = "D Minor",
            tonicPc = 2,
            isMinor = true,
            recommendedDelayBeats = 4,
            bpm = 82,
            subjectMidis = listOf(62, 69, 65, 62, 61, 62, 64, 65),
            summary = "Triadic D–A–F–D subject permits tonal answer mutation on A4 and clean inversion stretto.",
        ),
        StrettoSubjectPreset(
            id = "stretto_f_maj",
            title = "F Major Pastoral Stretto",
            shortLabel = "F Maj Canon",
            composerRef = "Baroque Model",
            keyLabel = "F Major",
            tonicPc = 5,
            isMinor = false,
            recommendedDelayBeats = 2,
            bpm = 100,
            subjectMidis = listOf(65, 69, 67, 65, 70, 69, 67, 65),
            summary = "Arpeggiated major third opening produces sweet parallel-3rd chains at 2-beat stretto delay.",
        ),
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun clampMidi(raw: Int): Int {
        var m = raw
        while (m < MIN_MIDI) m += 12
        while (m > MAX_MIDI) m -= 12
        return m.coerceIn(MIN_MIDI, MAX_MIDI)
    }

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        val pc = safe % 12
        val names = if (preferFlats) flatNames else sharpNames
        return "${names[pc]}$oct"
    }

    fun computeAnswer(
        subjectMidis: List<Int>,
        tonicPc: Int,
        isMinor: Boolean,
        mode: FugueAnswerType,
    ): StrettoAnswerAnalysis {
        val cleanTonic = normalizePc(tonicPc)
        val domPc = normalizePc(cleanTonic + 7)
        val mutatedIndices = mutableListOf<Int>()

        val answer = if (mode == FugueAnswerType.Real) {
            subjectMidis.map { clampMidi(it + 7) }
        } else {
            // Mutate dominant degree (^5) notes inside the head motif (first 4 notes) up only +5 semitones (to ^1)
            subjectMidis.mapIndexed { idx, midi ->
                val pc = normalizePc(midi)
                if (idx <= 3 && pc == domPc) {
                    mutatedIndices.add(idx)
                    clampMidi(midi + 5)
                } else {
                    clampMidi(midi + 7)
                }
            }
        }

        val summary = if (mode == FugueAnswerType.Real) {
            "Every pitch transposed verbatim +7 semitones (Real dominant key transfer)."
        } else if (mutatedIndices.isEmpty()) {
            "Tonal rule active; no exposed ^5 in head motif required mutation, matching Real P5 contour."
        } else {
            val beatsDesc = mutatedIndices.joinToString(", ") { "Beat ${it + 1}" }
            "Tonal answer mutates ^5→^1 at $beatsDesc (+5st instead of +7st) to preserve $domPc↔$cleanTonic key axis."
        }

        return StrettoAnswerAnalysis(
            answerType = mode,
            answerMidis = answer,
            mutatedStepIndices = mutatedIndices,
            noteSummary = summary,
        )
    }

    fun analyzeOverlap(
        preset: StrettoSubjectPreset,
        answerType: FugueAnswerType,
        transformMode: StrettoTransformMode,
        delayBeats: Int,
    ): StrettoOverlapReport {
        val safeDelay = delayBeats.coerceIn(1, 6)
        val preferFlats = preset.tonicPc in setOf(0, 2, 5) && (preset.isMinor || preset.tonicPc == 5)
        val answerAnalysis = computeAnswer(preset.subjectMidis, preset.tonicPc, preset.isMinor, answerType)

        val dux = preset.subjectMidis.map { clampMidi(it) }
        val axis = dux.firstOrNull() ?: 60

        val comes = when (transformMode) {
            StrettoTransformMode.FifthAnswer -> answerAnalysis.answerMidis
            StrettoTransformMode.OctaveStretto -> dux.map { clampMidi(it + 12) }
            StrettoTransformMode.BassInvertible -> dux.map { clampMidi(it - 12) }
            StrettoTransformMode.ContraryInversion -> dux.map { m ->
                val inv = axis - (m - axis) + 12
                clampMidi(inv)
            }
        }

        val totalLen = (dux.size + safeDelay).coerceAtMost(MAX_EVENTS)
        val cells = mutableListOf<StrettoBeatCell>()
        var overlaps = 0
        var consonantCount = 0
        var parallelAlerts = 0
        var prevSemitonesAbs: Int? = null
        var prevDuxMidi: Int? = null
        var prevComesMidi: Int? = null

        for (b in 0 until totalLen) {
            val d = dux.getOrNull(b)
            val c = if (b >= safeDelay) comes.getOrNull(b - safeDelay) else null

            val dLabel = d?.let { noteLabel(it, preferFlats) } ?: "—"
            val cLabel = c?.let { noteLabel(it, preferFlats) } ?: "—"

            if (d != null && c != null) {
                overlaps += 1
                val absSt = abs(c - d)
                val simpleSt = absSt % 12
                val isCons = simpleSt in setOf(0, 3, 4, 7, 8, 9) // P1/P8, m3, M3, P5, m6, M6
                if (isCons) consonantCount += 1

                val parallelNow = if (prevSemitonesAbs != null && prevDuxMidi != null && prevComesMidi != null) {
                    val prevMod = prevSemitonesAbs % 12
                    val movedSimilar = (d - prevDuxMidi) != 0 && (c - prevComesMidi) != 0 &&
                        ((d - prevDuxMidi) > 0 == (c - prevComesMidi) > 0)
                    movedSimilar && ((simpleSt == 7 && prevMod == 7) || (simpleSt == 0 && prevMod == 0))
                } else {
                    false
                }
                if (parallelNow) parallelAlerts += 1

                val ivTag = when (simpleSt) {
                    0 -> if (absSt == 0) "P1" else "P8"
                    1 -> "m2"
                    2 -> "M2"
                    3 -> "m3"
                    4 -> "M3"
                    5 -> "P4"
                    6 -> "TT"
                    7 -> "P5"
                    8 -> "m6"
                    9 -> "M6"
                    10 -> "m7"
                    11 -> "M7"
                    else -> "?"
                }

                cells.add(
                    StrettoBeatCell(
                        beatIndex = b,
                        duxMidi = d,
                        comesMidi = c,
                        duxLabel = dLabel,
                        comesLabel = cLabel,
                        intervalTag = ivTag,
                        isConsonant = isCons,
                        hasParallelAlert = parallelNow,
                    ),
                )
                prevSemitonesAbs = absSt
                prevDuxMidi = d
                prevComesMidi = c
            } else {
                cells.add(
                    StrettoBeatCell(
                        beatIndex = b,
                        duxMidi = d,
                        comesMidi = c,
                        duxLabel = dLabel,
                        comesLabel = cLabel,
                        intervalTag = if (d != null) "Solo" else "Tail",
                        isConsonant = true,
                        hasParallelAlert = false,
                    ),
                )
                prevSemitonesAbs = null
                prevDuxMidi = d
                prevComesMidi = c
            }
        }

        val pct = if (overlaps == 0) 100 else ((consonantCount * 100) / overlaps)
        val tag = when {
            parallelAlerts > 0 -> "Parallel Alert ($parallelAlerts)"
            pct >= 75 -> "Clean Stretto ($pct%)"
            pct >= 50 -> "Mixed Counterpoint ($pct%)"
            else -> "Heavy Dissonance ($pct%)"
        }

        return StrettoOverlapReport(
            preset = preset,
            answerType = answerType,
            transformMode = transformMode,
            delayBeats = safeDelay,
            answerAnalysis = answerAnalysis,
            comesMidis = comes,
            beatCells = cells,
            overlappingBeats = overlaps,
            consonantOverlaps = consonantCount,
            parallelAlerts = parallelAlerts,
            consonancePercent = pct,
            feasibilityTag = tag,
        )
    }

    fun toPlaybackChords(report: StrettoOverlapReport): List<List<Int>> =
        report.beatCells.take(MAX_EVENTS).mapNotNull { cell ->
            val list = listOfNotNull(cell.duxMidi, cell.comesMidi).map { clampMidi(it) }.distinct().sorted()
            list.ifEmpty { null }
        }

    fun exportMidi(
        preset: StrettoSubjectPreset,
        answerType: FugueAnswerType,
        transformMode: StrettoTransformMode,
        delayBeats: Int,
    ): ByteArray {
        val report = analyzeOverlap(preset, answerType, transformMode, delayBeats)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = toPlaybackChords(report),
            bpm = preset.bpm,
            beatsPerChord = 1,
            trackName = "Stretto ${preset.shortLabel} d=$delayBeats",
        )
    }

    fun exportMusicXml(
        preset: StrettoSubjectPreset,
        answerType: FugueAnswerType,
        transformMode: StrettoTransformMode,
        delayBeats: Int,
    ): String {
        val report = analyzeOverlap(preset, answerType, transformMode, delayBeats)
        val preferFlats = preset.tonicPc in setOf(0, 2, 5) && (preset.isMinor || preset.tonicPc == 5)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = toPlaybackChords(report),
            title = "Fugue Stretto (${preset.shortLabel} d=$delayBeats)",
            bpm = preset.bpm,
            preferFlats = preferFlats,
        )
    }

    val quizQuestions: List<FugueStrettoQuizQuestion> = listOf(
        FugueStrettoQuizQuestion(
            prompt = "In Bach's WTC I C minor fugue (BWV 847), the subject leaps tonic C to dominant G (^1→^5). Why does the tonal answer open with G→C rather than G→D?",
            options = listOf(
                "To answer ^5 back onto tonic ^1 instead of overshooting to the supertonic V/V, preserving the C–G harmonic frame",
                "Because Baroque harpsichords lacked a D5 string above middle C",
                "Because tonal answers always invert every melodic step downward",
                "To force the piece into F♯ minor within the first bar",
            ),
            correctIndex = 0,
            explanation = "Mutating the dominant pitch in the subject's head (^1→^5 becomes ^5→^1) anchors the answer smoothly between dominant and tonic keys before returning to real P5 transposition.",
        ),
        FugueStrettoQuizQuestion(
            prompt = "What defines a fugal stretto?",
            options = listOf(
                "The comes (following voice) enters before the dux (leading voice) finishes stating the subject",
                "All voices rest silently for four bars before entering together",
                "The countersubject is deleted cleanly at the final cadence",
                "The fugue modulates only by major thirds",
            ),
            correctIndex = 0,
            explanation = "Overlapping imitative subject entries compress musical time and heighten contrapuntal excitement near climactic sections.",
        ),
        FugueStrettoQuizQuestion(
            prompt = "When inverting two Baroque voices at the octave (invertible counterpoint at the 8ve), a Perfect 5th between dux and comes flips into which interval?",
            options = listOf(
                "A Perfect 4th (a dissonance against the bass in two-voice strict style)",
                "A Major 6th (always consonant)",
                "An Augmented 4th tritone",
                "A Major 3rd",
            ),
            correctIndex = 0,
            explanation = "Since 9 - 5 = 4, structural P5s invert into unstable P4s, so strict invertible counterpoint treats unsupported 5ths with care or resolves them as suspensions.",
        ),
        FugueStrettoQuizQuestion(
            prompt = "When a fugue subject outlines stepwise tonic triad motion (e.g. C–D–E–F–G without leaping ^1→^5), which answer type is typically preferred?",
            options = listOf(
                "A Real Answer, transposing every interval identically up a Perfect 5th",
                "A Chromatic Answer, lowering every note by a semitone",
                "No answer is allowed after stepwise openings",
                "A Canon at the tritone only",
            ),
            correctIndex = 0,
            explanation = "Without an exposed tonic–dominant leap or leading-tone ^5 opening, a faithful Real transposition up a 5th maintains the melodic shape cleanly.",
        ),
        FugueStrettoQuizQuestion(
            prompt = "What is 'stretto maestrale' in Baroque and Classical fugue writing?",
            options = listOf(
                "A stretto where every complete voice overlaps in full subject statements with minimal beat delay and zero truncation",
                "A stretto played exclusively pizzicato by strings",
                "An improvisational cadenza replacing the coda",
                "Doubling all bass notes at the sub-octave only",
            ),
            correctIndex = 0,
            explanation = "Bach's C major fugue (BWV 846) and final stretto passages strive for complete overlapping statements without trimming subject tails.",
        ),
        FugueStrettoQuizQuestion(
            prompt = "Combining stretto with melodic inversion (contrary motion) creates which contrapuntal effect?",
            options = listOf(
                "Inverted stretto, where ascending steps in the dux are mirrored by descending steps in the overlapping comes",
                "Parallel organum in fifths throughout the bar",
                "Unison octave doubling on every beat",
                "Removal of all dissonance treatment rules",
            ),
            correctIndex = 0,
            explanation = "Inverted stretto pits upward and downward contours against each other simultaneously while honoring harmonic consonance on structural beats.",
        ),
    )
}
