package au.curatedtech.musictheorymaster.model

/**
 * Pillar 5 (Features 361–372): 12 Offline Engraving Fonts (SMuFL OFL-1.1), Braille, Global Scripts & Vector Charts.
 */
object Pillar5EngravingFontsEngine {
    const val PILLAR5_BUDGET_MB = 10.5

    data class EngravingAssetSpec(
        val featureId: Int,
        val id: String,
        val title: String,
        val format: String,
        val license: String,
        val budgetMb: Double,
    )

    val assets: List<EngravingAssetSpec> = listOf(
        EngravingAssetSpec(361, "smufl_bravura", "Bravura SMuFL Concert Music Font", "OTF+JSON", "OFL-1.1", 1.5),
        EngravingAssetSpec(362, "smufl_petaluma", "Petaluma Handwritten Jazz SMuFL Font", "OTF+JSON", "OFL-1.1", 1.2),
        EngravingAssetSpec(363, "smufl_leland", "Leland Classical Engraving SMuFL Font", "OTF+JSON", "OFL-1.1", 1.3),
        EngravingAssetSpec(364, "ueb_bana_braille", "UEB / BANA Music Braille Lookup Tables", "JSON", "CC0-1.0", 0.5),
        EngravingAssetSpec(365, "braille_tactile_svg", "Tactile Music Braille A4 SVG Templates", "SVG", "CC0-1.0", 0.5),
        EngravingAssetSpec(366, "jianpu_gongche_glyphs", "Jianpu & Gongche Notation Glyph Pack", "SVG", "OFL-1.1", 0.8),
        EngravingAssetSpec(367, "sargam_byzantine_glyphs", "Sargam & Byzantine Neume Glyph Pack", "SVG", "OFL-1.1", 0.8),
        EngravingAssetSpec(368, "woodwind_fingering", "Woodwind Vector Fingering Charts (Fl/Ob/Cl/Sax)", "SVG", "CC0-1.0", 0.9),
        EngravingAssetSpec(369, "brass_fingering", "Brass Valve & Slide Position Vector Charts", "SVG", "CC0-1.0", 0.7),
        EngravingAssetSpec(370, "strings_harp_charts", "Strings & Pedal Harp Position Vector Charts", "SVG", "CC0-1.0", 0.8),
        EngravingAssetSpec(371, "fretted_accordion_charts", "Guitar, Ukulele & Accordion Vector Charts", "SVG", "CC0-1.0", 0.7),
        EngravingAssetSpec(372, "classroom_posters_svg", "Printable A4/Letter Classroom Reference Posters", "SVG", "CC0-1.0", 0.8),
    )

    fun totalBudgetMb(): Double = assets.sumOf { it.budgetMb }

    fun computeParityToken(): String =
        if (assets.size == 12 && totalBudgetMb() <= PILLAR5_BUDGET_MB + 0.001) {
            "P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap"
        } else {
            "P5Engrave-ERR"
        }
}
