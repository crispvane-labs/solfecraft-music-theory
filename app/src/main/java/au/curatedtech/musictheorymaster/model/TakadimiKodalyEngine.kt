package au.curatedtech.musictheorymaster.model

enum class RhythmSolfegeSystem(val label: String) {
    Takadimi("Takadimi"),
    Kodaly("Kodály"),
}

data class RhythmPatternCell(
    val id: String,
    val title: String,
    val meter: String,
    val takadimiSyllables: List<String>,
    val kodalySyllables: List<String>,
    val onsetBeatFractions: List<Double>,
)

data class GhostPulseConfig(
    val audibleBars: Int = 2,
    val mutedGhostBars: Int = 2,
    val beatsPerBar: Int = 4,
)

data class GhostBeatEvent(
    val barNumber: Int,
    val beatNumber: Int,
    val isMutedGhost: Boolean,
    val isDownbeat: Boolean,
)

object TakadimiKodalyEngine {

    val patterns: List<RhythmPatternCell> = listOf(
        RhythmPatternCell(
            id = "pat_simple_16ths",
            title = "Beat Subdivision: 4 Sixteenths",
            meter = "4/4",
            takadimiSyllables = listOf("Ta", "ka", "di", "mi"),
            kodalySyllables = listOf("Ti", "ri", "ti", "ri"),
            onsetBeatFractions = listOf(0.0, 0.25, 0.5, 0.75),
        ),
        RhythmPatternCell(
            id = "pat_eighths",
            title = "Simple Division: Even Eighths",
            meter = "4/4",
            takadimiSyllables = listOf("Ta", "di"),
            kodalySyllables = listOf("Ti", "ti"),
            onsetBeatFractions = listOf(0.0, 0.5),
        ),
        RhythmPatternCell(
            id = "pat_compound_68",
            title = "Compound Beat (6/8 Triplet Feel)",
            meter = "6/8",
            takadimiSyllables = listOf("Ta", "ki", "da"),
            kodalySyllables = listOf("Tri", "o", "la"),
            onsetBeatFractions = listOf(0.0, 0.33, 0.67),
        ),
        RhythmPatternCell(
            id = "pat_quarter_rest",
            title = "Quarter Pulse + Silent Beat",
            meter = "4/4",
            takadimiSyllables = listOf("Ta", "(rest)"),
            kodalySyllables = listOf("Ta", "Sa"),
            onsetBeatFractions = listOf(0.0),
        ),
    )

    fun formatSyllableString(
        pattern: RhythmPatternCell,
        system: RhythmSolfegeSystem,
    ): String {
        val list = if (system == RhythmSolfegeSystem.Takadimi) {
            pattern.takadimiSyllables
        } else {
            pattern.kodalySyllables
        }
        return list.joinToString("-")
    }

    fun buildGhostPulseSchedule(config: GhostPulseConfig): List<GhostBeatEvent> {
        val audible = config.audibleBars.coerceIn(1, 8)
        val muted = config.mutedGhostBars.coerceIn(1, 8)
        val beats = config.beatsPerBar.coerceIn(2, 7)
        val totalBars = audible + muted
        val out = mutableListOf<GhostBeatEvent>()
        for (bar in 1..totalBars) {
            val isMuted = bar > audible
            for (beat in 1..beats) {
                out.add(
                    GhostBeatEvent(
                        barNumber = bar,
                        beatNumber = beat,
                        isMutedGhost = isMuted,
                        isDownbeat = beat == 1,
                    ),
                )
            }
        }
        return out
    }

    fun ghostRatioLabel(config: GhostPulseConfig): String {
        val schedule = buildGhostPulseSchedule(config)
        val ghostCount = schedule.count { it.isMutedGhost }
        return "$ghostCount/${schedule.size}"
    }

    fun buildAuditionMidi(
        pattern: RhythmPatternCell,
        ghostConfig: GhostPulseConfig,
    ): List<List<Int>> {
        val schedule = buildGhostPulseSchedule(ghostConfig)
        return schedule
            .filter { !it.isMutedGhost }
            .take(8)
            .map { ev ->
                if (ev.isDownbeat) listOf(60, 67) else listOf(60)
            }
    }
}
