package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Japanese Indigenous Scales (In Sen, Hirajoshi, Iwato, Yo, Ryukyu) & Iroha Companion.
 */

data class JapaneseScaleSpec(
    val id: String,
    val shortCode: String,
    val name: String,
    val semitones: List<Int>,
    val irohaDegreesDesc: String,
    val culturalContext: String,
) {
    fun parityToken(tonicPc: Int = 0): String {
        val iroha = JapaneseIndigenousScaleEngine.irohaForPc(tonicPc)
        return "$shortCode-${semitones.joinToString(",")}-$iroha"
    }
}

object JapaneseIndigenousScaleEngine {

    private val irohaSharp = listOf("ハ", "嬰ハ", "ニ", "嬰ニ", "ホ", "ヘ", "嬰ヘ", "ト", "嬰ト", "イ", "嬰イ", "ロ")

    val fiveScales: List<JapaneseScaleSpec> = listOf(
        JapaneseScaleSpec(
            id = "in_sen",
            shortCode = "InSen",
            name = "In Sen (陰旋法 / 1–♭2–4–5–♭7)",
            semitones = listOf(0, 1, 5, 7, 10),
            irohaDegreesDesc = "C=ハ • D♭=変ニ • F=ヘ • G=ト • B♭=変ロ",
            culturalContext = "Koto & shakuhachi hemitonic pentatonic with minor-2nd gravity",
        ),
        JapaneseScaleSpec(
            id = "hirajoshi",
            shortCode = "Hirajoshi",
            name = "Hirajōshi (平調子 / 1–2–♭3–5–♭6)",
            semitones = listOf(0, 2, 3, 7, 8),
            irohaDegreesDesc = "C=ハ • D=ニ • E♭=変ホ • G=ト • A♭=変イ",
            culturalContext = "Classical 13-string koto primary tuning",
        ),
        JapaneseScaleSpec(
            id = "iwato",
            shortCode = "Iwato",
            name = "Iwato (岩戸 / 1–♭2–4–♭5–♭7)",
            semitones = listOf(0, 1, 5, 6, 10),
            irohaDegreesDesc = "C=ハ • D♭=変ニ • F=ヘ • G♭=変ト • B♭=変ロ",
            culturalContext = "Darker rotational mode derived from Hirajōshi",
        ),
        JapaneseScaleSpec(
            id = "yo",
            shortCode = "Yo",
            name = "Yō Scale (陽旋法 / 1–2–4–5–6)",
            semitones = listOf(0, 2, 5, 7, 9),
            irohaDegreesDesc = "C=ハ • D=ニ • F=ヘ • G=ト • A=イ",
            culturalContext = "Bright anhemitonic pentatonic used in folk min'yō",
        ),
        JapaneseScaleSpec(
            id = "ryukyu",
            shortCode = "Ryukyu",
            name = "Ryūkyū (琉球音階 / 1–3–4–5–7)",
            semitones = listOf(0, 4, 5, 7, 11),
            irohaDegreesDesc = "C=ハ • E=ホ • F=ヘ • G=ト • B=ロ",
            culturalContext = "Okinawan sanshin scale featuring iconic M3 + M7 semitone pulls",
        ),
    )

    fun irohaForPc(pc: Int): String = irohaSharp[((pc % 12) + 12) % 12]

    fun midiNotesFor(spec: JapaneseScaleSpec, tonicMidi: Int = 60): List<Int> =
        spec.semitones.map { tonicMidi + it } + listOf(tonicMidi + 12)
}
