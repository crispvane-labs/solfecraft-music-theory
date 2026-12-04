package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class ClaveFamilyPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val defaultBpm: Int,
    val baseHitIndices16: Set<Int>,
    val summary: String,
) {
    Son32(
        id = "clave_son_32",
        label = "3-2 Son Clave",
        shortLabel = "3-2 Son",
        defaultBpm = 104,
        baseHitIndices16 = setOf(0, 3, 6, 10, 12),
        summary = "Three-side trespass beats 1, 1-a, 2-& resolve onto crisp 2-side hits on beats 3-& and 4.",
    ),
    Son23(
        id = "clave_son_23",
        label = "2-3 Son Clave",
        shortLabel = "2-3 Son",
        defaultBpm = 104,
        baseHitIndices16 = setOf(2, 4, 8, 11, 14),
        summary = "Reversed phrasing places the open 2-stroke measure first before driving into the 3-stroke turnaround.",
    ),
    Rumba32(
        id = "clave_rumba_32",
        label = "3-2 Rumba Clave",
        shortLabel = "3-2 Rumba",
        defaultBpm = 96,
        baseHitIndices16 = setOf(0, 3, 7, 10, 12),
        summary = "Delays the 3rd clave stroke from 2-& (step 6) to 2-a (step 7), creating deeper Afro-Cuban anticipation.",
    ),
    BossaNova16(
        id = "clave_bossa",
        label = "Bossa Nova Clave",
        shortLabel = "Bossa Clave",
        defaultBpm = 112,
        baseHitIndices16 = setOf(0, 3, 6, 10, 13),
        summary = "Softens the closing stroke to 4-e (step 13), sustaining floating jazz harmonic momentum.",
    ),
    ReggaeOneDrop(
        id = "clave_onedrop",
        label = "Reggae One-Drop + Skank",
        shortLabel = "One-Drop",
        defaultBpm = 84,
        baseHitIndices16 = setOf(2, 6, 8, 10, 14),
        summary = "Drops beat 1 kick emphasis to center heavy weight on beat 3 (step 8) framed by offbeat skank pulses.",
    ),
    FunkBackbeatShift(
        id = "clave_funk",
        label = "Funk Anticipated Backbeat",
        shortLabel = "Funk Shift",
        defaultBpm = 100,
        baseHitIndices16 = setOf(0, 4, 7, 10, 12, 15),
        summary = "Anchors 2 & 4 snare backbeats while anticipating 3-& and beat-1 push via tight 16th-note pickups.",
    ),
}

data class BackbeatStepCell(
    val stepIndex: Int,
    val subdivisionLabel: String,
    val metricWeight: Int,
    val isHit: Boolean,
    val syncopationDelta: Int,
)

data class BackbeatAnalysisReport(
    val preset: ClaveFamilyPreset,
    val shift16ths: Int,
    val stepCells: List<BackbeatStepCell>,
    val syncopationIndex: Int,
    val strongBeatHits: Int,
    val offbeatHits: Int,
    val tensionLabel: String,
)

data class BackbeatClaveQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin 16-step clave & backbeat rotation and Longuet-Higgins syncopation index calculator.
 * Bounds generated sequences (`16..32` events) and MIDI percussion/woodblock pitches (`48..84`).
 */
object BackbeatClaveEngine {

    const val STEPS_PER_BAR = 16
    const val MIN_MIDI = 48
    const val MAX_MIDI = 84
    const val MAX_EVENTS = 32

    // Metric salience weights in 4/4 16th-note hierarchy (beat 1 = 4, beat 3 = 3, beats 2/4 = 2, 8th-& = 1, 16th = 0)
    private val metricWeights = listOf(4, 0, 1, 0, 2, 0, 1, 0, 3, 0, 1, 0, 2, 0, 1, 0)
    private val subdivisionLabels = listOf(
        "1", "e", "&", "a",
        "2", "e", "&", "a",
        "3", "e", "&", "a",
        "4", "e", "&", "a",
    )

    fun buildShiftedHits(baseHits: Set<Int>, shift16ths: Int): Set<Int> {
        val cleanShift = ((shift16ths % STEPS_PER_BAR) + STEPS_PER_BAR) % STEPS_PER_BAR
        return baseHits.map { ((it + cleanShift) % STEPS_PER_BAR) }.toSet()
    }

    fun analyzePattern(
        preset: ClaveFamilyPreset,
        shift16ths: Int,
        customOverrides: Set<Int>? = null,
    ): BackbeatAnalysisReport {
        val cleanShift = shift16ths.coerceIn(0, 7)
        val hits = customOverrides ?: buildShiftedHits(preset.baseHitIndices16, cleanShift)
        val cells = mutableListOf<BackbeatStepCell>()
        var totalSync = 0
        var strongHits = 0
        var offHits = 0

        for (i in 0 until STEPS_PER_BAR) {
            val isHit = i in hits
            val w = metricWeights[i]
            var delta = 0
            if (isHit) {
                if (w >= 2) strongHits += 1 else offHits += 1
                // Check next step or next stronger metric slot within 2 steps if un-struck
                val next1 = (i + 1) % STEPS_PER_BAR
                val next2 = (i + 2) % STEPS_PER_BAR
                if (metricWeights[next1] > w && next1 !in hits) {
                    delta = metricWeights[next1] - w
                } else if (w == 0 && metricWeights[next2] > w && next2 !in hits && next1 !in hits) {
                    delta = metricWeights[next2] - w
                }
                totalSync += delta
            }
            cells.add(
                BackbeatStepCell(
                    stepIndex = i,
                    subdivisionLabel = subdivisionLabels[i],
                    metricWeight = w,
                    isHit = isHit,
                    syncopationDelta = delta,
                ),
            )
        }

        val tensionLabel = when {
            totalSync >= 9 -> "High Syncopation ($totalSync)"
            totalSync >= 5 -> "Rolling Groove ($totalSync)"
            else -> "Grounded Pulse ($totalSync)"
        }

        return BackbeatAnalysisReport(
            preset = preset,
            shift16ths = cleanShift,
            stepCells = cells,
            syncopationIndex = totalSync,
            strongBeatHits = strongHits,
            offbeatHits = offHits,
            tensionLabel = tensionLabel,
        )
    }

    fun toExpressiveDemo(
        report: BackbeatAnalysisReport,
        bpm: Int,
        includePulse: Boolean,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(60, 180)
        val stepMs = (60_000 / (safeBpm * 4)).coerceIn(85, 250)
        val gapMs = (stepMs / 5).coerceIn(14, 40)
        val noteMs = (stepMs - gapMs).coerceAtLeast(60)

        return report.stepCells.map { cell ->
            val pitches = mutableListOf<Int>()
            if (cell.isHit) {
                // Clave / snare accent pitch
                pitches.add(if (cell.syncopationDelta > 0) 79 else 72)
            }
            if (includePulse) {
                when (cell.stepIndex) {
                    0 -> pitches.add(48)
                    8 -> pitches.add(52)
                    4, 12 -> pitches.add(55)
                }
            }
            val bounded = pitches.map { it.coerceIn(MIN_MIDI, MAX_MIDI) }.distinct().sorted()
            val gain = when {
                cell.isHit && cell.syncopationDelta > 0 -> 1.15
                cell.isHit -> 1.0
                bounded.isNotEmpty() -> 0.52
                else -> 0.0
            }
            ExpressiveNoteEvent(
                midiNotes = bounded,
                durationMs = noteMs,
                gapMs = gapMs,
                gainScale = gain,
            )
        }.take(MAX_EVENTS)
    }

    fun exportMidi(
        report: BackbeatAnalysisReport,
        bpm: Int,
    ): ByteArray {
        val safeBpm = bpm.coerceIn(60, 180)
        val chords = report.stepCells.mapNotNull { cell ->
            when {
                cell.isHit -> listOf(if (cell.syncopationDelta > 0) 79 else 72)
                cell.stepIndex % 4 == 0 -> listOf(48)
                else -> null
            }
        }.ifEmpty { listOf(listOf(60)) }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = safeBpm,
            beatsPerChord = 1,
            trackName = "Clave ${report.preset.shortLabel} +${report.shift16ths}",
        )
    }

    val quizQuestions: List<BackbeatClaveQuizQuestion> = listOf(
        BackbeatClaveQuizQuestion(
            prompt = "How does the 3-2 Rumba Clave differ by a single 16th note from the standard 3-2 Son Clave?",
            options = listOf(
                "The 3rd clave stroke is delayed by one 16th note—from 2-& (step 6) to 2-a (step 7) right before beat 3",
                "It omits beat 1 completely",
                "It plays strictly straight quarter notes",
                "It adds an extra hit on every beat",
            ),
            correctIndex = 0,
            explanation = "Shifting that 3rd stroke onto the final 16th before beat 3 maximizes forward tension in Afro-Cuban guaguancó and rumba grooves.",
        ),
        BackbeatClaveQuizQuestion(
            prompt = "What defines the Reggae 'One-Drop' drum feel relative to standard rock backbeat grooves?",
            options = listOf(
                "Beat 1 omits bass drum emphasis, dropping heavy unison kick-and-rimshot weight on beat 3 alongside offbeat skanks",
                "Snare plays nonstop 32nd notes through beat 1",
                "Tempo must always stay above 190 BPM",
                "Beats 2 and 4 are omitted entirely by rhythm instruments",
            ),
            correctIndex = 0,
            explanation = "Carlton Barrett popularized dropping beat 1 kick so the entire band breathes together into a cavernous beat-3 drop.",
        ),
        BackbeatClaveQuizQuestion(
            prompt = "In the Longuet-Higgins metrical syncopation model, when does a sounded note contribute positive syncopation weight?",
            options = listOf(
                "When an attack occurs on a weaker metrical subdivision followed directly by a rest on the next stronger beat",
                "Only when two strong downbeats are played loudly together",
                "Whenever notes stay strictly in 3/4 time",
                "When all 16 subdivisions are accented equally",
            ),
            correctIndex = 0,
            explanation = "Attacking an offbeat (such as '4-a' before beat 1) and leaving the stronger beat silent tricks listener expectation and yields positive syncopation weight.",
        ),
        BackbeatClaveQuizQuestion(
            prompt = "In Afro-Cuban music, what happens when you transpose a 3-2 Son Clave to 2-3 direction?",
            options = listOf(
                "Bar 1 and Bar 2 swap order cleanly so the sparse 2-hit bar opens the phrase before the driving 3-hit bar",
                "Every pitch drops by an octave",
                "The time signature changes to 7/8",
                "Both bars become identical downbeat pulses",
            ),
            correctIndex = 0,
            explanation = "Reversing 3-2 vs 2-3 clave reverses tension-to-resolution alignment with montuno chord changes across two-bar phrasing.",
        ),
        BackbeatClaveQuizQuestion(
            prompt = "Compared to 3-2 Son Clave (hits on steps 0, 3, 6, 10, 12), how does Bossa Nova Clave soften the closing bar?",
            options = listOf(
                "The final stroke slides one 16th later from beat 4 (step 12) to 4-e (step 13)",
                "It removes beat 1 altogether",
                "It shifts every note onto beat 2",
                "It doubles tempo cleanly to 240 BPM",
            ),
            correctIndex = 0,
            explanation = "Pulling the 5th stroke off beat 4 onto 4-e removes square finality and sustains Brazilian Bossa Nova sway across barlines.",
        ),
        BackbeatClaveQuizQuestion(
            prompt = "Why does shifting a 16-step clave cyclically by +1 16th note dramatically increase its syncopation index?",
            options = listOf(
                "Strong beat-1 and beat-3 anchors slide onto zero-weight 16th subdivisions ('1-e' and '3-e') ahead of silent downbeats",
                "Equal-step shifting always lowers volume",
                "It converts duplets to triple meter",
                "All hits move onto beat 1",
            ),
            correctIndex = 0,
            explanation = "Once beat 1 moves off step 0 onto step 1 ('e') and beat 3 moves onto '3-e', the rhythm creates constant metric displacement.",
        ),
    )
}
