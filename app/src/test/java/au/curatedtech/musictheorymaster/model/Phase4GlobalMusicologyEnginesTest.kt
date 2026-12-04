package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase4GlobalMusicologyEnginesTest {

    @Test
    fun jianpuAngkaHindustaniAndTanpuraEnginesVerifyTraditions() {
        assertEquals("1 2 3 4 5 1'", JianpuAngkaNotationEngine.midiToJianpu(JianpuAngkaNotationEngine.sampleMelodyMidis, 0))
        assertEquals("d r m f s d'", JianpuAngkaNotationEngine.midiToTonicSolfa(JianpuAngkaNotationEngine.sampleMelodyMidis, 0))
        assertEquals("beams-above", NumberedNotationDialect.Angka.beamCode)
        assertEquals("beams-below", NumberedNotationDialect.Jianpu.beamCode)
        val hymnTxt = JianpuAngkaNotationEngine.exportHymnalText()
        assertTrue(hymnTxt.contains("S:") && hymnTxt.contains("B:"))

        assertEquals(10, HindustaniRiyazBhatkhandeEngine.tenThaats.size)
        val bhairav = HindustaniRiyazBhatkhandeEngine.tenThaats.first { it.id == "bhairav" }
        assertEquals("S r G m P d N", HindustaniRiyazBhatkhandeEngine.formatBhatkhandeSwaras(bhairav.semitones))
        assertEquals(4, SmartTanpuraTalaEngine.buildTanpuraFrequenciesHz(261.6256, TanpuraTuningMode.SaMa).size)
        assertEquals("Sa-Ma(4:3)", TanpuraTuningMode.SaMa.code)
        assertEquals("16m-Sam1", SmartTanpuraTalaEngine.talas.first { it.id == "teental" }.signatureCode)
        assertEquals("Sam (×)", SmartTanpuraTalaEngine.talas.first().beatMarkerFor(1))
        assertEquals("Khali (0)", SmartTanpuraTalaEngine.talas.first().beatMarkerFor(9))
    }

    @Test
    fun carnaticTurkish53EdoPersianDastgahJapaneseAndHybridRtlVerifyContract() {
        val m15 = CarnaticVarisaiMelakartaEngine.melakartaByNumber(15)
        val m29 = CarnaticVarisaiMelakartaEngine.melakartaByNumber(29)
        val m65 = CarnaticVarisaiMelakartaEngine.melakartaByNumber(65)
        assertEquals("72M-M15-0,1,4,5,7,8,11", m15.summaryCode)
        assertEquals(listOf(0, 2, 4, 5, 7, 9, 11), m29.semitones)
        assertEquals(listOf(0, 2, 4, 6, 7, 9, 11), m65.semitones)
        assertEquals(16, CarnaticVarisaiMelakartaEngine.buildSaraliVarisaiMidi(m15).size)

        val rast = TurkishMakam53EdoEngine.makams.first { it.id == "rast" }
        assertEquals("53EDO-17k-385c", rast.segahThirdCode)
        assertEquals(8, TurkishMakam53EdoEngine.buildMakamFrequenciesHz(rast).size)

        assertEquals(7, PersianDastgahTuningEngine.sevenDastgahs.size)
        val shur = PersianDastgahTuningEngine.sevenDastgahs.first { it.id == "shur" }
        assertEquals("7D-Shur-150c-SCL", shur.summaryCode)
        val scl = PersianDastgahTuningEngine.exportScalaScl(shur)
        val kbm = PersianDastgahTuningEngine.exportScalaKbm(shur)
        val tun = PersianDastgahTuningEngine.exportAnaMarkTun(shur)
        assertTrue(scl.startsWith("! mtm_shur.scl"))
        assertTrue(scl.contains("150.0000"))
        assertTrue(kbm.startsWith("! mtm_shur.kbm"))
        assertTrue(tun.contains("[Tuning]"))

        assertEquals(5, JapaneseIndigenousScaleEngine.fiveScales.size)
        assertEquals("InSen-0,1,5,7,10-ハ", JapaneseIndigenousScaleEngine.fiveScales.first().parityToken(0))

        val arSpec = HybridRtlMusicLayoutEngine.localeForCode("ar")
        assertTrue(arSpec.chromeIsRtl)
        assertTrue(arSpec.musicNotationIsLtr)
        assertFalse(HybridRtlMusicLayoutEngine.localeForCode("en").chromeIsRtl)
        assertEquals("ar:RTL/Music:LTR", arSpec.isolationBadge)
        assertEquals("١٢٣", HybridRtlMusicLayoutEngine.formatNumerals("123", true))

        val parity4 = HybridRtlMusicLayoutEngine.computePhase4ParityVector()
        println("KOTLIN_PHASE4_PARITY=$parity4")
        assertEquals(
            "1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣",
            parity4,
        )
    }
}
