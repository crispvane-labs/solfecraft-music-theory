package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin Turkish 53-EDO (Holderian Comma) Makam, Seyir & Aksak Usul Studio Engine.
 * 1 comma = 1200 / 53 cents (~22.6415c). Models Segâh/Evic (17 komas = 385c),
 * Ussak 2nd (8 komas), Hicaz augmented 2nd (12 komas), Usul cycles, and instrument tunings.
 */

data class TurkishMakamSpec(
    val id: String,
    val name: String,
    val komasAscending: List<Int>,
    val seyirDirection: String,
    val gucluDegreeName: String,
    val usulTag: String,
) {
    val segahThirdCode: String
        get() = "53EDO-${komasAscending[2]}k-${TurkishMakam53EdoEngine.roundedCentsFor53Edo(komasAscending[2])}c"
}

data class TurkishUsulSpec(
    val id: String,
    val name: String,
    val meterLabel: String,
    val dumsTekPattern: String,
)

data class TurkishInstrumentReference(
    val instrument: String,
    val openStringsLabel: String,
    val a4OrSaRefHz: Double,
)

object TurkishMakam53EdoEngine {
    const val EDO_DIVISIONS = 53
    const val COMMA_CENTS = 1200.0 / 53.0

    val makams: List<TurkishMakamSpec> = listOf(
        TurkishMakamSpec(
            id = "rast",
            name = "Makam Rast",
            komasAscending = listOf(0, 9, 17, 22, 31, 40, 48, 53),
            seyirDirection = "Ascending (Çıkıcı): Rast → Neva → Gerdaniye → Rast",
            gucluDegreeName = "Neva (31 komas / 5th)",
            usulTag = "Aksak 9/8",
        ),
        TurkishMakamSpec(
            id = "hicaz",
            name = "Makam Hicaz",
            komasAscending = listOf(0, 5, 17, 22, 31, 36, 44, 53),
            seyirDirection = "Ascending–Descending (Çıkıcı-İnici): Dügâh → Neva → Dügâh",
            gucluDegreeName = "Neva (31 komas / 4th+5th bridge)",
            usulTag = "Devr-i Hindi 7/8",
        ),
        TurkishMakamSpec(
            id = "ussak",
            name = "Makam Uşşak",
            komasAscending = listOf(0, 8, 13, 22, 31, 36, 44, 53),
            seyirDirection = "Ascending (Çıkıcı): Dügâh → Segâh (1 komas flat) → Neva",
            gucluDegreeName = "Neva (31 komas)",
            usulTag = "Düyek 8/8",
        ),
    )

    val usuls: List<TurkishUsulSpec> = listOf(
        TurkishUsulSpec("aksak", "Aksak", "9/8", "Düm - Te - Ka - Düm - Tek - Tek"),
        TurkishUsulSpec("devri_hindi", "Devr-i Hindi", "7/8", "Düm - Tek - Tek - Düm - Tek"),
        TurkishUsulSpec("duyek", "Düyek", "8/8", "Düm - Tek - Tek - Düm - Tek"),
    )

    val instrumentReferences: List<TurkishInstrumentReference> = listOf(
        TurkishInstrumentReference("Oud (Bolahenk)", "C#2–F#2–B2–E3–A3–D4", 440.0),
        TurkishInstrumentReference("Bağlama (Kısa Sap)", "G3–D4–A4", 440.0),
        TurkishInstrumentReference("Ney (Kız / Mansur)", "A3–D4–E4–A4", 440.0),
        TurkishInstrumentReference("Kanun", "72-course mandal microtonal harp", 440.0),
        TurkishInstrumentReference("Tanbur", "48-fret long-neck D–A–D", 440.0),
    )

    fun centsFor53Edo(komas: Int): Double = komas * COMMA_CENTS

    fun roundedCentsFor53Edo(komas: Int): Int = centsFor53Edo(komas).roundToInt()

    fun frequencyFor53Edo(tonicHz: Double = 261.6256, komas: Int): Double =
        tonicHz.coerceIn(110.0, 880.0) * 2.0.pow(komas.toDouble() / EDO_DIVISIONS.toDouble())

    fun buildMakamFrequenciesHz(spec: TurkishMakamSpec, tonicHz: Double = 261.6256): List<Double> =
        spec.komasAscending.map { k -> frequencyFor53Edo(tonicHz, k) }
}
