package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class BellTimelinePreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val ioiPattern: String,
    val basePulses0To11: Set<Int>,
    val description: String,
) {
    StandardBell(
        id = "bell_standard",
        label = "Gankogui Standard Bell (12/8)",
        shortLabel = "Standard 2-2-1",
        ioiPattern = "2 – 2 – 1 – 2 – 2 – 2 – 1",
        basePulses0To11 = setOf(0, 2, 4, 5, 7, 9, 11),
        description = "Canonical West African 7-stroke asymmetric bell timeline (Agbadza / Ewe) spanning 12 eighth-note pulses.",
    ),
    Bembe(
        id = "bell_bembe",
        label = "Yoruba / Afro-Cuban Bembé (6/8)",
        shortLabel = "Bembé 2-2-1-2",
        ioiPattern = "2 – 2 – 1 – 2 – 2 – 1 – 2",
        basePulses0To11 = setOf(0, 2, 4, 5, 7, 9, 10),
        description = "7-stroke Abakuá / Bembé bell variant landing stroke #7 on pulse 11 before resolving into beat 1.",
    ),
    Shiko(
        id = "bell_shiko",
        label = "Shiko / Afro-Atlantic Bell",
        shortLabel = "Shiko 3-2-2-3-2",
        ioiPattern = "3 – 2 – 2 – 3 – 2",
        basePulses0To11 = setOf(0, 3, 5, 7, 10),
        description = "5-stroke cross-metric bell locking first onto pulse 0 and pulse 3 before floating across beat 3.",
    ),
    Kpanlogo12(
        id = "bell_fume",
        label = "Fume / 12-Pulse Additive Bell",
        shortLabel = "Fume 3-2-3-2-2",
        ioiPattern = "3 – 2 – 3 – 2 – 2",
        basePulses0To11 = setOf(0, 3, 5, 8, 10),
        description = "Syncopated 5-stroke Ga ceremonial timeline dividing 12 pulses into undulating 3+2+3+2+2 durations.",
    ),
}

enum class CrossPulseLayer(
    val id: String,
    val shortLabel: String,
    val ratioLabel: String,
    val pulses0To11: Set<Int>,
    val description: String,
) {
    FourDottedQuarters(
        id = "cross_4_3",
        shortLabel = "4:3 Main Beats",
        ratioLabel = "4 beats × 3 pulses (12/8)",
        pulses0To11 = setOf(0, 3, 6, 9),
        description = "Four compound dotted-quarter main dance steps driving the 12/8 felt pulse.",
    ),
    ThreeHalfNotes(
        id = "cross_3_4",
        shortLabel = "3:4 Cross-Pulse",
        ratioLabel = "3 wide beats × 4 pulses",
        pulses0To11 = setOf(0, 4, 8),
        description = "Broad 3-over-4 polyrhythmic drum counter-pulse weaving across the four main beats.",
    ),
    SixQuarters(
        id = "cross_6_4",
        shortLabel = "6:4 Hemiola",
        ratioLabel = "6 quarters × 2 pulses",
        pulses0To11 = setOf(0, 2, 4, 6, 8, 10),
        description = "Duple quarter-note 3/2 hemiola tension cutting against the dotted-quarter 12/8 feel.",
    ),
}

data class BellCycleAnalysis(
    val preset: BellTimelinePreset,
    val rotation: Int,
    val crossLayer: CrossPulseLayer,
    val bellHits: List<Boolean>,
    val crossHits: List<Boolean>,
    val coincidenceCount: Int,
    val ioiFormula: String,
    val feltAsLabel: String,
)

data class BellQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object WestAfricanBellEngine {

    const val CYCLE_PULSES = 12
    const val MIN_BPM = 72
    const val MAX_BPM = 168
    const val MAX_EVENTS = 24

    const val BELL_HIGH_MIDI = 84 // C6 Gankogui high bell
    const val BELL_LOW_MIDI = 79  // G5 Gankogui low bell anchor
    const val DRUM_PULSE_MIDI = 48 // C3 deep djembe/kaganu bass pulse

    fun analyze(
        preset: BellTimelinePreset,
        rotationSteps: Int = 0,
        crossLayer: CrossPulseLayer = CrossPulseLayer.FourDottedQuarters,
    ): BellCycleAnalysis {
        val cleanRot = ((rotationSteps % CYCLE_PULSES) + CYCLE_PULSES) % CYCLE_PULSES
        val rotatedBellIndices = preset.basePulses0To11.map { p ->
            ((p + cleanRot) % CYCLE_PULSES + CYCLE_PULSES) % CYCLE_PULSES
        }.toSet()

        val bellHits = List(CYCLE_PULSES) { idx -> idx in rotatedBellIndices }
        val crossHits = List(CYCLE_PULSES) { idx -> idx in crossLayer.pulses0To11 }
        val coincidences = (0 until CYCLE_PULSES).count { idx -> bellHits[idx] && crossHits[idx] }

        val activeSorted = rotatedBellIndices.sorted()
        val ioiList = if (activeSorted.isEmpty()) {
            emptyList()
        } else {
            activeSorted.indices.map { i ->
                val cur = activeSorted[i]
                val next = if (i + 1 < activeSorted.size) activeSorted[i + 1] else activeSorted[0] + CYCLE_PULSES
                next - cur
            }
        }
        val ioiStr = ioiList.joinToString("–")

        val feltAs = when (cleanRot) {
            0 -> "Beat-1 Anchored Timeline (${crossLayer.shortLabel})"
            2, 5, 7 -> "Rotated Orientation (+$cleanRot) — Bembé/Ashanti Mode Shift"
            else -> "Shifted Pulse Orientation (+$cleanRot)"
        }

        return BellCycleAnalysis(
            preset = preset,
            rotation = cleanRot,
            crossLayer = crossLayer,
            bellHits = bellHits,
            crossHits = crossHits,
            coincidenceCount = coincidences,
            ioiFormula = ioiStr,
            feltAsLabel = feltAs,
        )
    }

    fun toExpressiveDemo(
        analysis: BellCycleAnalysis,
        bpm: Int = 112,
        includeCrossDrum: Boolean = true,
        repeatCycles: Int = 2,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        // Each pulse = eighth note of 12/8 where quarter = safeBpm
        val pulseMs = (30_000 / safeBpm).coerceIn(130, 380)
        val cycles = repeatCycles.coerceIn(1, 2)
        val events = mutableListOf<ExpressiveNoteEvent>()

        for (c in 0 until cycles) {
            for (idx in 0 until CYCLE_PULSES) {
                if (events.size >= MAX_EVENTS) break
                val isBell = analysis.bellHits[idx]
                val isDrum = includeCrossDrum && analysis.crossHits[idx]
                val notes = buildList {
                    if (isDrum) add(DRUM_PULSE_MIDI)
                    if (isBell) add(if (idx == 0) BELL_LOW_MIDI else BELL_HIGH_MIDI)
                }
                if (notes.isNotEmpty()) {
                    events.add(
                        ExpressiveNoteEvent(
                            midiNotes = notes,
                            durationMs = (pulseMs - 15).coerceAtLeast(90),
                            gapMs = 15,
                            gainScale = if (isBell && isDrum) 0.96 else 0.78,
                        ),
                    )
                } else {
                    // Preserve silent eighth subdivision timing via quiet soft shaker click at low gain
                    events.add(
                        ExpressiveNoteEvent(
                            midiNotes = listOf(96),
                            durationMs = (pulseMs - 15).coerceAtLeast(90),
                            gapMs = 15,
                            gainScale = 0.08,
                        ),
                    )
                }
            }
        }
        return events.take(MAX_EVENTS)
    }

    fun exportMidi(analysis: BellCycleAnalysis, bpm: Int = 112): ByteArray {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val activeChords = (0 until CYCLE_PULSES).mapNotNull { idx ->
            val bell = analysis.bellHits[idx]
            val drum = analysis.crossHits[idx]
            when {
                bell && drum -> listOf(DRUM_PULSE_MIDI, if (idx == 0) BELL_LOW_MIDI else BELL_HIGH_MIDI)
                bell -> listOf(if (idx == 0) BELL_LOW_MIDI else BELL_HIGH_MIDI)
                drum -> listOf(DRUM_PULSE_MIDI)
                else -> null
            }
        }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = activeChords.ifEmpty { listOf(listOf(BELL_HIGH_MIDI)) },
            bpm = safeBpm,
            beatsPerChord = 1,
            velocity = 96,
            trackName = "Bell 12/8 ${analysis.preset.shortLabel}",
        )
    }

    val quizQuestions: List<BellQuizQuestion> = listOf(
        BellQuizQuestion(
            id = "bell_q1",
            prompt = "Which asymmetric inter-onset interval (IOI) string represents the famous 12-pulse West African Gankogui Standard Bell?",
            options = listOf(
                "2 – 2 – 1 – 2 – 2 – 2 – 1 (7 strokes adding up to 12 eighth-note pulses)",
                "4 – 4 – 4 (3 equal strokes)",
                "3 – 3 – 3 – 3 (square dotted-quarter pulse only)",
                "1 – 1 – 1 – 1 – 1 (5 fast sixteenth taps)",
            ),
            correctIndex = 0,
            explanation = "The 7-stroke Ewe/Agbadza bell (2+2+1+2+2+2+1 = 12) forms an asymmetric maximally even cycle locking against 4 and 3 cross-pulses.",
        ),
        BellQuizQuestion(
            id = "bell_q2",
            prompt = "In West African 12/8 ensemble music, how many equally spaced main dance beats divide the 12-pulse cycle against the bell?",
            options = listOf(
                "Four dotted-quarter main beats (pulses 1, 4, 7, 10) vs three half-note cross-pulses (4:3)",
                "Seven equal pulses with no sub-grouping",
                "Five asymmetrical beats always in 5/4",
                "Two whole-bar rests",
            ),
            correctIndex = 0,
            explanation = "12 divides cleanly into 4 groups of 3 (compound quadruple dance step) AND 3 groups of 4 (3:4 counter-rhythm).",
        ),
        BellQuizQuestion(
            id = "bell_q3",
            prompt = "Rotating the Standard Bell pattern (2–2–1–2–2–2–1) to begin on a different stroke yields its 'rotational relatives'. Which timeline is the rotated cousin 2–2–1–2–2–1–2?",
            options = listOf(
                "Yoruba / Afro-Cuban 6/8 Bembé Bell",
                "Viennese Waltz 3/4 oom-pah-pah",
                "Baroque Allemande anacrusis",
                "Standard Swing 4/4 walking quarter",
            ),
            correctIndex = 0,
            explanation = "Shifting where 'Pulse 1' is felt along the same cyclic necklace transforms Standard Bell cleanly into Bembé / Ashanti patterns.",
        ),
        BellQuizQuestion(
            id = "bell_q4",
            prompt = "Why do Gankogui double-bells strike a LOW bell on stroke #1 and a HIGH bell on strokes #2–#7 in traditional ensembles?",
            options = listOf(
                "The low tone marks the orienting cycle downbeat so all drummers and dancers track Beat 1 unambiguously without visual cues",
                "The high bell cannot vibrate on pulse 1 physically",
                "Low tones play exclusively during rests",
                "Drummers tune out all bell pitches during solos",
            ),
            correctIndex = 0,
            explanation = "The lower forged iron bell serves as an unmistakable sonic lighthouse anchoring where the 12-pulse phrase restarts.",
        ),
        BellQuizQuestion(
            id = "bell_q5",
            prompt = "Layering strokes on pulses [0, 2, 4, 6, 8, 10] across a 12/8 dotted-quarter pulse [0, 3, 6, 9] creates what exact rhythmic relationship?",
            options = listOf(
                "6:4 (3:2 hemiola) — duple quarter notes slicing dynamically across compound dotted-quarter beats",
                "Strict unison with zero cross-accents",
                "Random rubato without periodicity",
                "7:5 irrational tuplets",
            ),
            correctIndex = 0,
            explanation = "Six evenly spaced 2-pulse quarters overlapping four 3-pulse dotted quarters produces the classic 3:2 / 6:4 African hemiola.",
        ),
        BellQuizQuestion(
            id = "bell_q6",
            prompt = "Noticeably absent from the Standard Bell (2–2–1–2–2–2–1) is equal spacing—why is an odd stroke count (7 in 12 pulses) musically prized?",
            options = listOf(
                "Asymmetry prevents perceptual flip ambiguity: every point along the 12-pulse loop sounds unique so players never lose Beat 1",
                "7 strokes cannot align with pulse 1",
                "It eliminates all tempo stability",
                "Equal 6-stroke patterns require tuning pegs",
            ),
            correctIndex = 0,
            explanation = "With coprime 7 strokes inside 12 pulses, each segment has a distinct neighborhood, giving dancers instant directional orientation.",
        ),
    )
}
