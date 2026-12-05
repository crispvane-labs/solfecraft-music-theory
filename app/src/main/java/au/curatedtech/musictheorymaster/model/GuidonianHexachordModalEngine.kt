package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

data class GuidonianHexachordSpec(
    val id: String,
    val label: String,
    val startingMidi: Int,
    val syllables: List<String>,
    val midiNotes: List<Int>,
    val bFormLabel: String,
)

data class GuidonianDuetEvaluation(
    val hexachords: List<GuidonianHexachordSpec>,
    val gamutAnchorName: String,
    val gamutAnchorMidi: Int,
    val cantusMidi: List<Int>,
    val comesMidi: List<Int>,
    val allConsonant: Boolean,
    val hasContraryOrObliqueMotion: Boolean,
    val parallelFifthOctaveCount: Int,
    val duetDyads: List<List<Int>>,
    val parityToken: String,
)

/**
 * Feature 77: Guidonian Hexachord (Ut-Re-Mi-Fa-Sol-La) & Family Duet Consonance Lab.
 * Models Guido of Arezzo's ~1025 AD 3-hexachord gamut (Naturale C, Durum G, Molle F)
 * and deterministically grades a 4-bar 2-voice First-Species family/recorder duet.
 */
object GuidonianHexachordModalEngine {
    const val GAMUT_ANCHOR_NAME = "GammaUt"
    const val GAMUT_ANCHOR_MIDI = 43 // G2

    private val HEX_OFFSETS = listOf(0, 2, 4, 5, 7, 9)
    private val HEX_SYLLABLES = listOf("Ut", "Re", "Mi", "Fa", "Sol", "La")
    private val CONSONANT_MOD12 = setOf(0, 3, 4, 7, 8, 9)

    val THREE_HEXACHORDS: List<GuidonianHexachordSpec> = listOf(
        GuidonianHexachordSpec(
            id = "naturale",
            label = "Naturale (C)",
            startingMidi = 60,
            syllables = HEX_SYLLABLES,
            midiNotes = HEX_OFFSETS.map { 60 + it },
            bFormLabel = "No B (C-D-E-F-G-A)",
        ),
        GuidonianHexachordSpec(
            id = "durum",
            label = "Durum (G • B♮ mi)",
            startingMidi = 55,
            syllables = HEX_SYLLABLES,
            midiNotes = HEX_OFFSETS.map { 55 + it },
            bFormLabel = "B quadratum (B♮)",
        ),
        GuidonianHexachordSpec(
            id = "molle",
            label = "Molle (F • B♭ fa)",
            startingMidi = 65,
            syllables = HEX_SYLLABLES,
            midiNotes = HEX_OFFSETS.map { 65 + it },
            bFormLabel = "B rotundum (B♭)",
        ),
    )

    fun evaluateFamilyDuet(
        cantusMidi: List<Int> = listOf(62, 65, 64, 62), // D4 - F4 - E4 - D4
        comesMidi: List<Int> = listOf(69, 69, 73, 74),  // A4 - A4 - C#5 - D5 (P5, M3, M6, P8)
    ): GuidonianDuetEvaluation {
        val count = minOf(cantusMidi.size, comesMidi.size).coerceAtLeast(1)
        val cList = cantusMidi.take(count)
        val vList = comesMidi.take(count)

        var allConsonant = true
        var contraryOrOblique = false
        var parallel58 = 0

        for (i in 0 until count) {
            val interval = abs(vList[i] - cList[i]) % 12
            if (interval !in CONSONANT_MOD12) {
                allConsonant = false
            }
            if (i > 0) {
                val dc = cList[i] - cList[i - 1]
                val dv = vList[i] - vList[i - 1]
                if ((dc > 0 && dv < 0) || (dc < 0 && dv > 0) || (dc == 0 && dv != 0) || (dc != 0 && dv == 0)) {
                    contraryOrOblique = true
                }
                val prevMod = abs(vList[i - 1] - cList[i - 1]) % 12
                val currMod = interval
                val bothMovingSameDir = (dc > 0 && dv > 0) || (dc < 0 && dv < 0)
                if (bothMovingSameDir && ((prevMod == 7 && currMod == 7) || (prevMod == 0 && currMod == 0))) {
                    parallel58 += 1
                }
            }
        }

        val motionTag = if (contraryOrOblique) "ContraryOK" else "SimilarOnly"
        val parityToken = "GuidoHex${THREE_HEXACHORDS.size}-$GAMUT_ANCHOR_NAME-Duet${count}bars-$motionTag-${parallel58}Par58"
        val dyads = (0 until count).map { idx -> listOf(cList[idx], vList[idx]) }

        return GuidonianDuetEvaluation(
            hexachords = THREE_HEXACHORDS,
            gamutAnchorName = GAMUT_ANCHOR_NAME,
            gamutAnchorMidi = GAMUT_ANCHOR_MIDI,
            cantusMidi = cList,
            comesMidi = vList,
            allConsonant = allConsonant,
            hasContraryOrObliqueMotion = contraryOrOblique,
            parallelFifthOctaveCount = parallel58,
            duetDyads = dyads,
            parityToken = parityToken,
        )
    }
}
