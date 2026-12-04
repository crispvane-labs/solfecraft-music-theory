package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class PocketGroovePreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val defaultSwingPct: Int,
    val defaultSnareOffsetMs: Int,
    val kickOffsetMs: Int,
    val description: String,
) {
    QuantizedMachine(
        id = "pocket_quantized",
        label = "Hard Quantized (50% • 0 ms)",
        shortLabel = "Quantized 50%",
        defaultSwingPct = 50,
        defaultSnareOffsetMs = 0,
        kickOffsetMs = 0,
        description = "Strict computer-grid alignment where every downbeat and eighth subdivision locks onto zero millisecond deviation.",
    ),
    LaidBackNeoSoul(
        id = "pocket_neosoul",
        label = "Laid-Back Neo-Soul (+22 ms)",
        shortLabel = "Laid-Back (+22ms)",
        defaultSwingPct = 58,
        defaultSnareOffsetMs = 22,
        kickOffsetMs = 6,
        description = "Deep R&B / Questlove backbeat drag resting snare 22 ms behind the grid while kick leans forward gently.",
    ),
    DillaDrunkFeel(
        id = "pocket_dilla",
        label = "Dilla Quintuplet Feel (62% • +28 ms)",
        shortLabel = "Dilla 62%",
        defaultSwingPct = 62,
        defaultSnareOffsetMs = 28,
        kickOffsetMs = -14,
        description = "Landmark 'unquantized' hip-hop pocket: pushed kick (-14 ms), laid-back snare (+28 ms), and 62% quintuplet offbeats.",
    ),
    DrivingBebopPush(
        id = "pocket_bebop",
        label = "Driving Up-Tempo Swing (67% • -12 ms)",
        shortLabel = "Bebop Push",
        defaultSwingPct = 67,
        defaultSnareOffsetMs = -10,
        kickOffsetMs = -14,
        description = "Tony Williams / Philly Joe forward drive placing ride & snare pulses ahead of beat center for urgent momentum.",
    ),
    HardShuffle75(
        id = "pocket_shuffle75",
        label = "Heavy Dotted Shuffle (75%)",
        shortLabel = "Shuffle 75%",
        defaultSwingPct = 75,
        defaultSnareOffsetMs = 8,
        kickOffsetMs = 0,
        description = "Wide 3:1 dotted-eighth to sixteenth shuffle tension driving blues shuffles and theatrical swing shouts.",
    ),
}

data class MicroTimingEventPoint(
    val stepIndex: Int,
    val voice: String,
    val nominalMs: Int,
    val actualMs: Int,
    val offsetMs: Int,
)

data class PocketGrooveAnalysis(
    val preset: PocketGroovePreset,
    val bpm: Int,
    val swingPct: Int,
    val snareOffsetMs: Int,
    val kickOffsetMs: Int,
    val points: List<MicroTimingEventPoint>,
    val pocketLabel: String,
    val guidanceNote: String,
)

data class PocketQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object MicroTimingPocketEngine {

    const val MIN_OFFSET_MS = -25
    const val MAX_OFFSET_MS = 35
    const val MIN_SWING_PCT = 50
    const val MAX_SWING_PCT = 75
    const val MIN_BPM = 72
    const val MAX_BPM = 144
    const val MAX_EVENTS = 16

    fun analyze(
        preset: PocketGroovePreset,
        bpm: Int = 92,
        customSnareOffsetMs: Int = preset.defaultSnareOffsetMs,
        customSwingPct: Int = preset.defaultSwingPct,
    ): PocketGrooveAnalysis {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val safeSwing = customSwingPct.coerceIn(MIN_SWING_PCT, MAX_SWING_PCT)
        val safeSnare = customSnareOffsetMs.coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS)
        val safeKick = preset.kickOffsetMs.coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS)

        val quarterMs = 60_000 / safeBpm
        val points = (0 until 8).map { idx ->
            val beatIdx = idx / 2
            val isOffbeat = idx % 2 == 1
            val nominal = if (!isOffbeat) {
                beatIdx * quarterMs
            } else {
                beatIdx * quarterMs + (quarterMs / 2)
            }
            val voice = when {
                beatIdx % 2 == 1 && !isOffbeat -> "Snare"
                !isOffbeat -> "Kick"
                else -> "Hat"
            }
            val off = when (voice) {
                "Snare" -> safeSnare
                "Kick" -> safeKick
                else -> (((safeSwing - 50) / 100.0) * quarterMs).toInt().coerceIn(-15, 70)
            }
            MicroTimingEventPoint(
                stepIndex = idx,
                voice = voice,
                nominalMs = nominal,
                actualMs = (nominal + off).coerceAtLeast(0),
                offsetMs = off,
            )
        }

        val pocketDesc = when {
            safeSnare > 12 -> "Laid-Back Pocket (+${safeSnare} ms)"
            safeSnare < -6 -> "On-Top / Forward Drive (${safeSnare} ms)"
            safeSwing >= 60 -> "Swung In-Between (${safeSwing}%)"
            else -> "Centered Grid"
        }

        return PocketGrooveAnalysis(
            preset = preset,
            bpm = safeBpm,
            swingPct = safeSwing,
            snareOffsetMs = safeSnare,
            kickOffsetMs = safeKick,
            points = points,
            pocketLabel = pocketDesc,
            guidanceNote = preset.description,
        )
    }

    fun toExpressiveDemo(analysis: PocketGrooveAnalysis, quantizedBaseline: Boolean = false): List<ExpressiveNoteEvent> {
        val safeBpm = analysis.bpm.coerceIn(MIN_BPM, MAX_BPM)
        val beatMs = 60_000 / safeBpm
        val swingFrac = if (quantizedBaseline) 0.50 else (analysis.swingPct / 100.0)
        val downDur = (beatMs * swingFrac).toInt().coerceIn(140, 620)
        val upDur = (beatMs * (1.0 - swingFrac)).toInt().coerceIn(110, 520)

        return (0 until 8).take(MAX_EVENTS).map { step ->
            val isDown = step % 2 == 0
            val beatIdx = step / 2
            val notes = when {
                isDown && (beatIdx == 0 || beatIdx == 2) -> listOf(36, 76) // Kick + Hat
                isDown -> listOf(62, 76) // Snare mid crack + Hat
                else -> listOf(76) // Swung hi-hat offbeat
            }
            val rawMs = if (isDown) downDur else upDur
            val pocketAdjust = if (!quantizedBaseline && beatIdx % 2 == 1 && isDown) analysis.snareOffsetMs else 0
            ExpressiveNoteEvent(
                midiNotes = notes,
                durationMs = (rawMs + pocketAdjust).coerceIn(95, 700),
                gapMs = 12,
                gainScale = if (isDown) 0.92 else 0.65,
            )
        }
    }

    fun exportMidi(analysis: PocketGrooveAnalysis): ByteArray {
        val chords = (0 until 8).map { step ->
            if (step % 2 == 0) listOf(36, 60) else listOf(72)
        }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = analysis.bpm,
            beatsPerChord = 1,
            velocity = 90,
            trackName = "Pocket ${analysis.preset.shortLabel}",
        )
    }

    val quizQuestions: List<PocketQuizQuestion> = listOf(
        PocketQuizQuestion(
            id = "pkt_q1",
            prompt = "When drummers talk about playing 'in the pocket' or 'laid-back' on beats 2 and 4 in Neo-Soul / R&B, what is happening in milliseconds?",
            options = listOf(
                "The snare intentionally strikes ~15–30 milliseconds BEHIND the mathematical click center while keeping strict cycle tempo!",
                "The band slows down continuously every bar until stopping",
                "Snare hits jump strictly ahead of Beat 1 by a full quarter note",
                "Beats 2 and 4 are omitted entirely",
            ),
            correctIndex = 0,
            explanation = "Lagging the snare by 15–30 ms while kick anchors the tempo creates weighty, head-nodding R&B pocket without dragging tempo.",
        ),
        PocketQuizQuestion(
            id = "pkt_q2",
            prompt = "Which eighth-note swing ratio lies cleanly halfway between straight 50% and triplet 67%, creating J Dilla's famous 'drunk/quintuplet' feel?",
            options = listOf(
                "~58–62% swing (dividing the beat roughly 3:2)",
                "50.0% rigid straight eighths",
                "95.0% grace-note flam",
                "25.0% reverse gallop",
            ),
            correctIndex = 0,
            explanation = "58–62% quintuplet swing lands squarely in the crack between straight eighths and jazz triplets!",
        ),
        PocketQuizQuestion(
            id = "pkt_q3",
            prompt = "In Jazz ride-cymbal comping across a traditional 3-over-1 triplet grid, what swing ratio percentage marks exact middle-triplet placement?",
            options = listOf(
                "66.7% (2/3 of the quarter-note beat)",
                "50.0%",
                "75.0% dotted-eighth + sixteenth",
                "40.0%",
            ),
            correctIndex = 0,
            explanation = "Splitting a quarter note into 2 triplet eighths + 1 triplet eighth puts the skip note precisely at 66.7%.",
        ),
        PocketQuizQuestion(
            id = "pkt_q4",
            prompt = "Why do hard-bop jazz riders often place beats slightly AHEAD of the bass (-8 to -15 ms) during brisk solos?",
            options = listOf(
                "Pushing the center slightly ahead generates bright, urgent forward momentum without accelerating overall tempo",
                "Because digital metronomes cannot track tempos over 120 BPM",
                "It turns triplet swing into strictly unpitched noise",
                "Playing early lowers concert tuning pitch",
            ),
            correctIndex = 0,
            explanation = "A subtle ahead-of-the-beat rub against a relaxed walking bass gives jazz rhythm sections magnetic tension.",
        ),
        PocketQuizQuestion(
            id = "pkt_q5",
            prompt = "Why does a +25 ms snare delay sound relaxed and roomy at 85 BPM yet noticeably sloppy at 180 BPM?",
            options = listOf(
                "Because 25 ms is only ~3.5% of a beat at 85 BPM (706 ms/beat) vs ~7.5% of a fast 180 BPM beat (333 ms/beat)",
                "Because acoustic snares travel slower through cold air above 140 BPM",
                "Millisecond offsets vanish automatically above 100 BPM",
                "Tempo has zero effect on beat subdivision ratios",
            ),
            correctIndex = 0,
            explanation = "Musical pocket scales as a percentage of the beat interval—as tempo accelerates, comfortable millisecond offsets tighten proportionately.",
        ),
        PocketQuizQuestion(
            id = "pkt_q6",
            prompt = "In Dilla-inspired beats, pairing a slightly early kick (-14 ms) with a heavily laid-back snare (+28 ms) produces what perceived effect?",
            options = listOf(
                "Elastic push-pull tension: kicks urge forward into the groove while delayed snares stretch Beat 2 and 4 wide open!",
                "Zero rhythmic motion due to cancellation",
                "Strict square polka stiffness",
                "Complete loss of 4/4 bar structure",
            ),
            correctIndex = 0,
            explanation = "Opposing micro-timing offsets across kick and snare build deep three-dimensional rhythmic elasticity.",
        ),
    )
}
