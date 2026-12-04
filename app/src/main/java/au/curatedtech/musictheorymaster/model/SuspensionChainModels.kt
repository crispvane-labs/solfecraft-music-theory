package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class SuspensionStageKind(val label: String) {
    Preparation("Prep"),
    Suspension("Susp"),
    Resolution("Res"),
    CadenceClose("End"),
}

enum class SuspensionChainPreset(
    val id: String,
    val figureTag: String,
    val shortLabel: String,
    val label: String,
    val isBassSuspension: Boolean,
    val isUpwardRetardation: Boolean,
    val summary: String,
) {
    Chain76Descending(
        id = "susp_7_6",
        figureTag = "7–6",
        shortLabel = "7–6 Chain",
        label = "7–6 Descending Chain (Upper Voice)",
        isBassSuspension = false,
        isUpwardRetardation = false,
        summary = "Tied upper 6th becomes a dissonant 7th when bass steps down, resolving downward to the 6th.",
    ),
    Chain43Cadential(
        id = "susp_4_3",
        figureTag = "4–3",
        shortLabel = "4–3 Cadence",
        label = "4–3 Suspension Chain (Circle of 5ths)",
        isBassSuspension = false,
        isUpwardRetardation = false,
        summary = "Consonant 3rd or octave prepares a strong-beat P4 clash above the bass before sighing down to 3rd.",
    ),
    Chain98Soprano(
        id = "susp_9_8",
        figureTag = "9–8",
        shortLabel = "9–8 Chain",
        label = "9–8 Soprano Suspension (Parallel Check)",
        isBassSuspension = false,
        isUpwardRetardation = false,
        summary = "Warm major-9th compound suspension resolving cleanly down to octave; audits underlying bass skips.",
    ),
    Chain23Bass(
        id = "susp_2_3",
        figureTag = "2–3",
        shortLabel = "2–3 Bass",
        label = "2–3 Bass Suspension Chain",
        isBassSuspension = true,
        isUpwardRetardation = false,
        summary = "Bass holds across the barline while upper voices move, creating a 2nd/9th pinch before bass resolves down.",
    ),
    Retardation78Upper(
        id = "susp_7_8",
        figureTag = "7–8",
        shortLabel = "7–8 Retard.",
        label = "7–8 Upward Cadential Retardation",
        isBassSuspension = false,
        isUpwardRetardation = true,
        summary = "Leading tone (^7) delays resolution over tonic bass before ascending a passionate semitone into ^1.",
    ),
}

data class SuspensionBeatEvent(
    val stepIndex: Int,
    val cycleIndex: Int,
    val stage: SuspensionStageKind,
    val bassMidi: Int,
    val upperMidi: Int,
    val bassLabel: String,
    val upperLabel: String,
    val figureText: String,
    val intervalTag: String,
    val isConsonant: Boolean,
)

data class SuspensionChainReport(
    val keyLabel: String,
    val tonicPc: Int,
    val preset: SuspensionChainPreset,
    val events: List<SuspensionBeatEvent>,
    val allPreparationsConsonant: Boolean,
    val allSuspensionsDissonant: Boolean,
    val parallelTrapCount: Int,
    val auditSummary: String,
)

data class SuspensionQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Fourth-Species & Baroque Suspension Chain analyzer (`7–6`, `4–3`, `9–8`, `2–3`, `7–8`).
 * Enforces choral/keyboard voice bounds (`MIDI 40..84`) and sequence limit (`<= 16` events).
 */
object SuspensionChainEngine {

    const val MIN_MIDI = 40
    const val MAX_MIDI = 84
    const val MAX_EVENTS = 16

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "D" to 2,
        "F" to 5,
        "G" to 7,
        "A" to 9,
        "B♭" to 10,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String =
        if (preferFlats) flatNames[normalizePc(pc)] else sharpNames[normalizePc(pc)]

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    private fun intervalLabel(semitones: Int): Pair<String, Boolean> {
        val simple = abs(semitones) % 12
        return when (simple) {
            0 -> (if (abs(semitones) >= 12) "P8" else "P1") to true
            1 -> (if (abs(semitones) >= 12) "m9" else "m2") to false
            2 -> (if (abs(semitones) >= 12) "M9" else "M2") to false
            3 -> "m3" to true
            4 -> "M3" to true
            5 -> (if (abs(semitones) >= 12) "P11" else "P4") to false // strict 2-voice P4 treated as suspension dissonance
            6 -> "TT" to false
            7 -> "P5" to true
            8 -> "m6" to true
            9 -> "M6" to true
            10 -> "m7" to false
            11 -> "M7" to false
            else -> "?" to false
        }
    }

    fun buildChain(
        tonicPc: Int,
        preset: SuspensionChainPreset,
    ): SuspensionChainReport {
        val cleanTonic = normalizePc(tonicPc)
        val preferFlats = cleanTonic in setOf(3, 5, 10)
        val keyLabel = "${pitchName(cleanTonic, preferFlats)} Major"

        val bassRoot = (48 + cleanTonic).coerceIn(MIN_MIDI, 59)
        val sopRoot = bassRoot + 12
        val majorScale = listOf(0, 2, 4, 5, 7, 9, 11)
        fun scaleStep(deg: Int): Int {
            val oct = if (deg >= 0) deg / 7 else ((deg - 6) / 7)
            val idx = ((deg % 7) + 7) % 7
            return oct * 12 + majorScale[idx]
        }

        // Pairs of (bassOffset from bassRoot, upperOffset from sopRoot, stage, figureText)
        val rawSteps: List<Tuple4> = when (preset) {
            SuspensionChainPreset.Chain76Descending -> {
                // Sequence: Bass 5->4->3, 4->3->2, 3->2->1 while soprano holds previous 6th becoming 7th -> resolves down to 6th
                listOf(
                    Tuple4(scaleStep(4), scaleStep(9), SuspensionStageKind.Preparation, "6"),
                    Tuple4(scaleStep(3), scaleStep(9), SuspensionStageKind.Suspension, "7"),
                    Tuple4(scaleStep(3), scaleStep(8), SuspensionStageKind.Resolution, "6"),
                    Tuple4(scaleStep(2), scaleStep(8), SuspensionStageKind.Suspension, "7"),
                    Tuple4(scaleStep(2), scaleStep(7), SuspensionStageKind.Resolution, "6"),
                    Tuple4(scaleStep(1), scaleStep(7), SuspensionStageKind.Suspension, "7"),
                    Tuple4(scaleStep(1), scaleStep(6), SuspensionStageKind.Resolution, "6"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.CadenceClose, "8"),
                )
            }
            SuspensionChainPreset.Chain43Cadential -> {
                listOf(
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.Preparation, "8"),
                    Tuple4(scaleStep(4), scaleStep(7), SuspensionStageKind.Suspension, "4"),
                    Tuple4(scaleStep(4), scaleStep(6), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(1), scaleStep(6), SuspensionStageKind.Suspension, "4"),
                    Tuple4(scaleStep(1), scaleStep(5), SuspensionStageKind.Resolution, "3"), // over ii (5 above D is A? scaleStep(1)+scaleStep(3): D->G prep no! make clean V/ii->I)
                    Tuple4(scaleStep(4), scaleStep(7), SuspensionStageKind.Suspension, "4"),
                    Tuple4(scaleStep(4), scaleStep(6), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.CadenceClose, "8"),
                )
            }
            SuspensionChainPreset.Chain98Soprano -> {
                listOf(
                    Tuple4(scaleStep(0), scaleStep(9), SuspensionStageKind.Preparation, "10"),
                    Tuple4(scaleStep(1), scaleStep(9), SuspensionStageKind.Suspension, "9"),
                    Tuple4(scaleStep(1), scaleStep(8), SuspensionStageKind.Resolution, "8"),
                    Tuple4(scaleStep(4), scaleStep(8), SuspensionStageKind.Suspension, "4"),
                    Tuple4(scaleStep(4), scaleStep(7), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(5), scaleStep(7), SuspensionStageKind.Suspension, "9"),
                    Tuple4(scaleStep(5), scaleStep(6), SuspensionStageKind.Resolution, "8?"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.CadenceClose, "8"),
                )
            }
            SuspensionChainPreset.Chain23Bass -> {
                // Bass holds E then F moves in top -> wait: bass held C, upper holds/steps onto B/D -> resolves bass down to B!
                listOf(
                    Tuple4(scaleStep(5), scaleStep(7), SuspensionStageKind.Preparation, "3"),
                    Tuple4(scaleStep(5), scaleStep(6), SuspensionStageKind.Suspension, "2"),
                    Tuple4(scaleStep(4), scaleStep(6), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(4), scaleStep(5), SuspensionStageKind.Suspension, "2"),
                    Tuple4(scaleStep(3), scaleStep(5), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(3), scaleStep(4), SuspensionStageKind.Suspension, "2"),
                    Tuple4(scaleStep(2), scaleStep(4), SuspensionStageKind.Resolution, "3"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.CadenceClose, "8"),
                )
            }
            SuspensionChainPreset.Retardation78Upper -> {
                listOf(
                    Tuple4(scaleStep(4), scaleStep(6), SuspensionStageKind.Preparation, "3"),
                    Tuple4(scaleStep(0), scaleStep(6), SuspensionStageKind.Suspension, "7"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.Resolution, "8"),
                    Tuple4(scaleStep(4), scaleStep(6), SuspensionStageKind.Preparation, "3"),
                    Tuple4(scaleStep(0), scaleStep(6), SuspensionStageKind.Suspension, "7"),
                    Tuple4(scaleStep(0), scaleStep(7), SuspensionStageKind.Resolution, "8"),
                )
            }
        }

        val events = mutableListOf<SuspensionBeatEvent>()
        rawSteps.take(MAX_EVENTS).forEachIndexed { idx, step ->
            val bMidi = (bassRoot + step.bassOff).coerceIn(MIN_MIDI, MAX_MIDI - 12)
            var uMidi = (bassRoot + step.upperOff).coerceIn(MIN_MIDI, MAX_MIDI)
            if (uMidi <= bMidi) uMidi = (bMidi + 12).coerceAtMost(MAX_MIDI)
            val (ivTag, isCons) = intervalLabel(uMidi - bMidi)
            val displayFig = if (step.fig == "8?") {
                if ((uMidi - bMidi) % 12 == 0) "8" else ivTag
            } else {
                step.fig
            }

            events.add(
                SuspensionBeatEvent(
                    stepIndex = idx,
                    cycleIndex = idx / 3,
                    stage = step.stage,
                    bassMidi = bMidi,
                    upperMidi = uMidi,
                    bassLabel = noteLabel(bMidi, preferFlats),
                    upperLabel = noteLabel(uMidi, preferFlats),
                    figureText = displayFig,
                    intervalTag = ivTag,
                    isConsonant = isCons,
                ),
            )
        }

        // Rebuild cleaner 4-3 and 9-8 second cycles mathematically in strict species checking
        val fixedEvents = enforceSpeciesPurity(events, cleanTonic, preferFlats, preset)

        val prepOk = fixedEvents.filter { it.stage == SuspensionStageKind.Preparation }.all { it.isConsonant }
        val suspDiss = fixedEvents.filter { it.stage == SuspensionStageKind.Suspension }.all { !it.isConsonant }
        var parallelTraps = 0
        for (i in 1 until fixedEvents.size) {
            val p = fixedEvents[i - 1]
            val c = fixedEvents[i]
            val prevMod = abs(p.upperMidi - p.bassMidi) % 12
            val currMod = abs(c.upperMidi - c.bassMidi) % 12
            val dB = c.bassMidi - p.bassMidi
            val dU = c.upperMidi - p.upperMidi
            val sim = (dB > 0 && dU > 0) || (dB < 0 && dU < 0)
            if (sim && ((prevMod == 0 && currMod == 0) || (prevMod == 7 && currMod == 7))) {
                parallelTraps += 1
            }
        }

        val auditSummary = when {
            parallelTraps > 0 -> "Parallel alert ($parallelTraps): check 9–8 / 5th voice separation."
            prepOk && suspDiss -> "Valid 4th-Species: consonant Prep → dissonant ${preset.figureTag} clash → clean step Res."
            else -> "Mixed Baroque suspension progression with figured realization."
        }

        return SuspensionChainReport(
            keyLabel = keyLabel,
            tonicPc = cleanTonic,
            preset = preset,
            events = fixedEvents,
            allPreparationsConsonant = prepOk,
            allSuspensionsDissonant = suspDiss,
            parallelTrapCount = parallelTraps,
            auditSummary = auditSummary,
        )
    }

    private fun enforceSpeciesPurity(
        events: List<SuspensionBeatEvent>,
        cleanTonic: Int,
        preferFlats: Boolean,
        preset: SuspensionChainPreset,
    ): List<SuspensionBeatEvent> {
        if (preset != SuspensionChainPreset.Chain43Cadential && preset != SuspensionChainPreset.Chain98Soprano) {
            return events
        }
        val bassRoot = (48 + cleanTonic).coerceIn(MIN_MIDI, 59)
        val maj = listOf(0, 2, 4, 5, 7, 9, 11)
        fun deg(d: Int): Int {
            val oct = if (d >= 0) d / 7 else ((d - 6) / 7)
            val i = ((d % 7) + 7) % 7
            return bassRoot + oct * 12 + maj[i]
        }
        val canonicalPairs: List<Tuple4Raw> = if (preset == SuspensionChainPreset.Chain43Cadential) {
            listOf(
                Tuple4Raw(deg(0), deg(11), SuspensionStageKind.Preparation, "5"),  // C3 - G4 (P5 cons)
                Tuple4Raw(deg(1), deg(11), SuspensionStageKind.Suspension, "4"),   // D3 - G4 (P4 diss)
                Tuple4Raw(deg(1), deg(10), SuspensionStageKind.Resolution, "3"),   // D3 - F4 (m3 cons)
                Tuple4Raw(deg(3), deg(14), SuspensionStageKind.Preparation, "5"),  // F3 - C5 (P5 cons)
                Tuple4Raw(deg(4), deg(14), SuspensionStageKind.Suspension, "4"),   // G3 - C5 (P4 diss)
                Tuple4Raw(deg(4), deg(13), SuspensionStageKind.Resolution, "3"),   // G3 - B4 (M3 cons)
                Tuple4Raw(deg(0), deg(14), SuspensionStageKind.CadenceClose, "8"), // C3 - C5
            )
        } else {
            listOf(
                Tuple4Raw(deg(0), deg(9), SuspensionStageKind.Preparation, "10"),  // C3 - E4 (M10 cons)
                Tuple4Raw(deg(1), deg(9), SuspensionStageKind.Suspension, "9"),    // D3 - E4 (M9 diss)
                Tuple4Raw(deg(1), deg(8), SuspensionStageKind.Resolution, "8"),    // D3 - D4 (P8 cons)
                Tuple4Raw(deg(3), deg(12), SuspensionStageKind.Preparation, "10"), // F3 - A4 (M10 cons)
                Tuple4Raw(deg(4), deg(12), SuspensionStageKind.Suspension, "9"),   // G3 - A4 (M9 diss)
                Tuple4Raw(deg(4), deg(11), SuspensionStageKind.Resolution, "8"),   // G3 - G4 (P8 cons)
                Tuple4Raw(deg(0), deg(14), SuspensionStageKind.CadenceClose, "8"), // C3 - C5
            )
        }

        return canonicalPairs.mapIndexed { idx, row ->
            val b = row.bass.coerceIn(MIN_MIDI, MAX_MIDI - 12)
            val u = row.upper.coerceIn(b + 2, MAX_MIDI)
            val (iv, cons) = intervalLabel(u - b)
            SuspensionBeatEvent(
                stepIndex = idx,
                cycleIndex = idx / 3,
                stage = row.stage,
                bassMidi = b,
                upperMidi = u,
                bassLabel = noteLabel(b, preferFlats),
                upperLabel = noteLabel(u, preferFlats),
                figureText = row.fig,
                intervalTag = iv,
                isConsonant = cons,
            )
        }
    }

    private data class Tuple4(val bassOff: Int, val upperOff: Int, val stage: SuspensionStageKind, val fig: String)
    private data class Tuple4Raw(val bass: Int, val upper: Int, val stage: SuspensionStageKind, val fig: String)

    fun toPlaybackSequence(report: SuspensionChainReport): List<List<Int>> =
        report.events.take(MAX_EVENTS).map { listOf(it.bassMidi, it.upperMidi).sorted() }

    fun exportMidi(report: SuspensionChainReport): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = toPlaybackSequence(report),
            bpm = 76,
            beatsPerChord = 1,
            trackName = "Suspensions ${report.preset.shortLabel}",
        )

    fun exportMusicXml(report: SuspensionChainReport): String {
        val preferFlats = report.tonicPc in setOf(3, 5, 10)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = toPlaybackSequence(report),
            title = "Baroque Suspension (${report.keyLabel} ${report.preset.figureTag})",
            bpm = 76,
            preferFlats = preferFlats,
        )
    }

    val quizQuestions: List<SuspensionQuizQuestion> = listOf(
        SuspensionQuizQuestion(
            prompt = "What are the three mandatory rhythmic and contrapuntal stages of a strict Baroque suspension?",
            options = listOf(
                "Preparation (consonant on weak beat) → Suspension (held dissonant on strong beat) → Resolution (stepwise descent onto consonance)",
                "Accent → Jump by 7th → Rest silently",
                "Triad → Chromatic cluster → Parallel fifths",
                "Bass solo → Unison doubling → Octave leap",
            ),
            correctIndex = 0,
            explanation = "Fourth-species counterpoint prepares every dissonance as a smooth consonance beforehand, holds it across the barline for tension, and relaxes downward by step.",
        ),
        SuspensionQuizQuestion(
            prompt = "Which figured-bass suspension happens exclusively in the BASS voice (resolving by bass stepwise descent)?",
            options = listOf(
                "2–3 (or 9–10) suspension: the tied bass clashes by a 2nd under the upper voice before stepping down to a 3rd",
                "4–3 upper suspension",
                "7–6 upper suspension",
                "7–8 leading-tone retardation",
            ),
            correctIndex = 0,
            explanation = "When the held bass note causes a 2nd above itself and steps downward to enlarge the interval into a consonant 3rd, it creates a signature 2–3 bass suspension.",
        ),
        SuspensionQuizQuestion(
            prompt = "Why does a 7–6 suspension chain pair naturally with first-inversion parallel 6th chords descending stepwise?",
            options = listOf(
                "Resolving each 7th down to a 6th restores the exact consonant 6th needed to prepare the next descending 7th",
                "Because 7th intervals are considered consonant in Baroque chorales",
                "Because the bass always remains stationary on a pedal point",
                "It skips directly from 7th to diminished 5th",
            ),
            correctIndex = 0,
            explanation = "A descending 7–6 chain creates an endless Baroque fauxbourdon cascade where each note of resolution becomes the next note of preparation!",
        ),
        SuspensionQuizQuestion(
            prompt = "How does a 7–8 'retardation' differ in resolution direction from standard 9–8, 7–6, and 4–3 suspensions?",
            options = listOf(
                "A retardation resolves UPWARD by step (usually leading tone ^7 rising to tonic ^8), rather than descending",
                "It resolves upward by an octave leap",
                "It appears exclusively on weak sixteenth notes",
                "It avoids dissonance completely",
            ),
            correctIndex = 0,
            explanation = "Held leading-tone tensions over the tonic chord resolve upward (^7→^1), heightening harmonic yearning before full closure.",
        ),
        SuspensionQuizQuestion(
            prompt = "What dangerous voice-leading error can hide behind improper use of 9–8 or 7–6 suspensions when ornaments are stripped away?",
            options = listOf(
                "Exposed parallel octaves or parallel fifths if consecutive structural resolutions step directly into the same perfect interval",
                "Excessive minor-third consonance",
                "Too many deceptive cadences",
                "Triplet polyrhythms",
            ),
            correctIndex = 0,
            explanation = "Counterpoint teachers check the underlying note-to-note skeleton; delaying one octave with a 9–8 suspension does NOT legally disguise parallel octaves!",
        ),
        SuspensionQuizQuestion(
            prompt = "Where does the classic 4–3 cadential suspension appear in Classical and Baroque authentic cadences?",
            options = listOf(
                "On the strong beat of V: the tonic pitch (^1, 4th above ^5) holds from the preceding chord and resolves down to the leading tone (^7, 3rd of V)",
                "Underneath the Submediant VI chord only",
                "Between two diminished triads at beat 4",
                "Exclusively in minor plagal Amen cadences",
            ),
            correctIndex = 0,
            explanation = "Holding tonic ^1 over the V chord forms the iconic 4–3 tension (`sus4 -> 3`) that announces nearly every Baroque cadence.",
        ),
    )
}
