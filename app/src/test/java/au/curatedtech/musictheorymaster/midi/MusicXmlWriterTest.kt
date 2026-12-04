package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

class MusicXmlWriterTest {

    private fun parseSecureXml(xml: String) = DocumentBuilderFactory.newInstance().apply {
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        isXIncludeAware = false
        isExpandEntityReferences = false
    }.newDocumentBuilder().parse(InputSource(StringReader(xml)))

    @Test
    fun satbExportProducesValidHardenedMusicXml40GrandStaff() {
        val chords = listOf(
            SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 71),
            SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
        )
        val xml = MusicXmlWriter.encodeSatbToMusicXml(chords, title = "Bach Chorale", bpm = 84)
        val doc = parseSecureXml(xml)

        assertEquals("score-partwise", doc.documentElement.tagName)
        assertEquals("4.0", doc.documentElement.getAttribute("version"))
        assertEquals(3, doc.getElementsByTagName("measure").length)
        assertEquals("2", doc.getElementsByTagName("staves").item(0).textContent)
        assertEquals(12, doc.getElementsByTagName("note").length)
        assertEquals(0, doc.getElementsByTagName("chord").length)
    }

    @Test
    fun progressionExportEncodesChordTagsAccidentalsAndXmlEscaping() {
        val chords = listOf(
            listOf(48, 55, 64),
            listOf(53, 57, 61, 67), // includes C#4 / Db4 alter check
        )
        val rawTitle = "</work-title><script>&\"'evil\u0000\u202E"
        val sharpXml = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = chords,
            title = rawTitle,
            bpm = 108,
            keyFifths = 2,
            preferFlats = false,
        )
        val doc = parseSecureXml(sharpXml)
        assertEquals("score-partwise", doc.documentElement.tagName)
        assertTrue(doc.getElementsByTagName("chord").length >= 5)
        assertTrue(doc.getElementsByTagName("alter").item(0).textContent == "1")
        assertEquals(0, doc.getElementsByTagName("script").length)
        assertFalse(sharpXml.contains('\u0000'))
        assertFalse(sharpXml.contains('\u202E'))

        val flatXml = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = listOf(listOf(61, 65, 68)),
            preferFlats = true,
        )
        val flatDoc = parseSecureXml(flatXml)
        assertEquals("-1", flatDoc.getElementsByTagName("alter").item(0).textContent)
    }

    @Test
    fun oversizedInputsClampMeasuresPolyphonyAndByteCap() {
        val huge = List(500) { List(40) { idx -> 20 + idx } }
        val xml = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = huge,
            title = "A".repeat(400),
            bpm = 999,
            keyFifths = -40,
        )
        val doc = parseSecureXml(xml)
        assertEquals(MusicXmlWriter.MAX_MEASURES, doc.getElementsByTagName("measure").length)
        assertTrue(xml.toByteArray(Charsets.UTF_8).size <= MusicXmlWriter.MAX_XML_BYTES)
    }
}
