package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Hybrid Bidirectional RTL/LTR Interface Isolation Engine.
 * Mirrors UI chrome/navigation Right-to-Left for Arabic, Hebrew, Persian, and Urdu
 * while strictly keeping musical staves, keyboards, fretboards, and transport controls Left-to-Right.
 * Also provides Western vs. Eastern Arabic-Indic numeral formatting & computes Phase 4 6-runtime parity.
 */

data class HybridUiLocaleSpec(
    val code: String,
    val label: String,
    val chromeIsRtl: Boolean,
    val supportsEasternNumerals: Boolean,
    val sampleChromeTitle: String,
) {
    val musicNotationIsLtr: Boolean get() = true
    val isolationBadge: String
        get() = "$code:${if (chromeIsRtl) "RTL" else "LTR"}/Music:LTR"
}

object HybridRtlMusicLayoutEngine {

    private val easternDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    val supportedLocales: List<HybridUiLocaleSpec> = listOf(
        HybridUiLocaleSpec("en", "English LTR", chromeIsRtl = false, supportsEasternNumerals = false, sampleChromeTitle = "Scale Explorer"),
        HybridUiLocaleSpec("ar", "Arabic RTL", chromeIsRtl = true, supportsEasternNumerals = true, sampleChromeTitle = "مستكشف السلالم الموسيقية"),
        HybridUiLocaleSpec("he", "Hebrew RTL", chromeIsRtl = true, supportsEasternNumerals = false, sampleChromeTitle = "חוקר הסולמות המוזיקליים"),
        HybridUiLocaleSpec("fa", "Persian RTL", chromeIsRtl = true, supportsEasternNumerals = true, sampleChromeTitle = "کاوشگر دستگاه و گام"),
        HybridUiLocaleSpec("ur", "Urdu RTL", chromeIsRtl = true, supportsEasternNumerals = true, sampleChromeTitle = "موسیقی راگ ایکسپلورر"),
    )

    fun localeForCode(code: String): HybridUiLocaleSpec =
        supportedLocales.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) } ?: supportedLocales.first()

    fun formatNumerals(rawText: String, useEasternArabic: Boolean): String {
        if (!useEasternArabic) return rawText
        return buildString(rawText.length) {
            for (ch in rawText) {
                if (ch in '0'..'9') append(easternDigits[ch - '0'])
                else append(ch)
            }
        }
    }

    /**
     * Canonical 12-field Phase 4 6-runtime parity vector:
     * 1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣
     */
    fun computePhase4ParityVector(): String {
        val jianpu = JianpuAngkaNotationEngine.midiToJianpu(JianpuAngkaNotationEngine.sampleMelodyMidis, 0)
        val angkaBeam = NumberedNotationDialect.Angka.beamCode
        val bhairav = HindustaniRiyazBhatkhandeEngine.tenThaats.first { it.id == "bhairav" }
        val bhairavSwaras = HindustaniRiyazBhatkhandeEngine.formatBhatkhandeSwaras(bhairav.semitones)
        val thaatCount = HindustaniRiyazBhatkhandeEngine.tenThaats.size.toString()
        val tanpuraCode = TanpuraTuningMode.SaMa.code
        val teentalCode = SmartTanpuraTalaEngine.talas.first { it.id == "teental" }.signatureCode
        val melakarta15 = CarnaticVarisaiMelakartaEngine.melakartaByNumber(15).summaryCode
        val makamRast3rd = TurkishMakam53EdoEngine.makams.first { it.id == "rast" }.segahThirdCode
        val persianShur = PersianDastgahTuningEngine.sevenDastgahs.first { it.id == "shur" }.summaryCode
        val inSenToken = JapaneseIndigenousScaleEngine.fiveScales.first { it.id == "in_sen" }.parityToken(0)
        val rtlContract = localeForCode("ar").isolationBadge
        val eastern123 = formatNumerals("123", useEasternArabic = true)

        return listOf(
            jianpu,
            angkaBeam,
            bhairavSwaras,
            thaatCount,
            tanpuraCode,
            teentalCode,
            melakarta15,
            makamRast3rd,
            persianShur,
            inSenToken,
            rtlContract,
            eastern123,
        ).joinToString("|")
    }
}
