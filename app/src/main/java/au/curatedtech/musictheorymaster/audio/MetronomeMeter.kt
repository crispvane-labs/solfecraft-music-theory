package au.curatedtech.musictheorymaster.audio

enum class MetronomeBeatAccent {
    Primary,
    Secondary,
    Regular,
}

enum class MetronomeTimeSignature(
    val id: String,
    val label: String,
    val beatsPerMeasure: Int,
    val secondaryAccentBeats: Set<Int>,
    val groupingLabel: String,
) {
    TwoFour(
        id = "2_4",
        label = "2/4",
        beatsPerMeasure = 2,
        secondaryAccentBeats = emptySet(),
        groupingLabel = "Duple • 1–2",
    ),
    ThreeFour(
        id = "3_4",
        label = "3/4",
        beatsPerMeasure = 3,
        secondaryAccentBeats = emptySet(),
        groupingLabel = "Waltz • 1–2–3",
    ),
    FourFour(
        id = "4_4",
        label = "4/4",
        beatsPerMeasure = 4,
        secondaryAccentBeats = setOf(2),
        groupingLabel = "Common • 1–2–(3)–4",
    ),
    SixEight(
        id = "6_8",
        label = "6/8",
        beatsPerMeasure = 6,
        secondaryAccentBeats = setOf(3),
        groupingLabel = "Compound • 1–2–3–(4)–5–6",
    ),
    NineEight(
        id = "9_8",
        label = "9/8",
        beatsPerMeasure = 9,
        secondaryAccentBeats = setOf(3, 6),
        groupingLabel = "Compound Triple • 3+3+3",
    ),
    TwelveEight(
        id = "12_8",
        label = "12/8",
        beatsPerMeasure = 12,
        secondaryAccentBeats = setOf(3, 6, 9),
        groupingLabel = "Compound Quadruple • 3+3+3+3",
    ),
    FiveFour(
        id = "5_4",
        label = "5/4",
        beatsPerMeasure = 5,
        secondaryAccentBeats = setOf(3),
        groupingLabel = "Asymmetric • 3+2 (or 2+3)",
    ),
    SevenEight(
        id = "7_8",
        label = "7/8",
        beatsPerMeasure = 7,
        secondaryAccentBeats = setOf(2, 4),
        groupingLabel = "Asymmetric • 2+2+3 (or 3+2+2)",
    ),
    ;

    val isEighthSubdivisionMeter: Boolean
        get() = this == SixEight || this == NineEight || this == TwelveEight || this == SevenEight

    val isCompoundOrAsymmetric: Boolean
        get() = isEighthSubdivisionMeter || this == FiveFour

    val supportsAlternateGrouping: Boolean
        get() = this == FiveFour || this == SevenEight

    fun groupingLabelFor(altGrouping: Boolean): String = when (this) {
        FiveFour -> if (altGrouping) "Asymmetric • 2+3 (Beats 1 & 3)" else "Asymmetric • 3+2 (Beats 1 & 4)"
        SevenEight -> if (altGrouping) "Asymmetric • 3+2+2 (Beats 1, 4, 6)" else "Asymmetric • 2+2+3 (Beats 1, 3, 5)"
        else -> groupingLabel
    }

    fun accentForBeat(
        beatIndex: Int,
        altAsymmetricGrouping: Boolean = false,
    ): MetronomeBeatAccent {
        val normalized = ((beatIndex % beatsPerMeasure) + beatsPerMeasure) % beatsPerMeasure
        val secondary = when {
            this == FiveFour && altAsymmetricGrouping -> setOf(2)
            this == SevenEight && altAsymmetricGrouping -> setOf(3, 5)
            else -> secondaryAccentBeats
        }
        return when {
            normalized == 0 -> MetronomeBeatAccent.Primary
            normalized in secondary -> MetronomeBeatAccent.Secondary
            else -> MetronomeBeatAccent.Regular
        }
    }

    fun accentForBeat(beatIndex: Int): MetronomeBeatAccent =
        accentForBeat(beatIndex = beatIndex, altAsymmetricGrouping = false)

    fun tickIntervalMs(bpm: Int): Long =
        (60_000L / bpm.coerceIn(40, 208)).coerceAtLeast(150L)

    companion object {
        fun byId(id: String): MetronomeTimeSignature =
            entries.firstOrNull { it.id == id } ?: FourFour
    }
}
