package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SerialMatrixEngineTest {

    @Test
    fun allPresetsAndMatricesSatisfyTwelveToneBijectionInvariants() {
        SerialMatrixEngine.presets.forEach { preset ->
            assertTrue("Invalid preset ${preset.id}", SerialMatrixEngine.isValidToneRow(preset.primeRow))
            val matrix = SerialMatrixEngine.buildMatrix(preset.primeRow)
            assertEquals(12, matrix.size)
            matrix.forEach { row ->
                assertTrue("Row not valid 0..11 bijection", SerialMatrixEngine.isValidToneRow(row))
            }
            for (c in 0 until 12) {
                val col = List(12) { r -> matrix[r][c] }
                assertTrue("Col $c not valid 0..11 bijection", SerialMatrixEngine.isValidToneRow(col))
            }
            assertEquals(preset.primeRow, SerialMatrixEngine.extractForm(matrix, SerialForm.Prime, 0))
            assertEquals(preset.primeRow.asReversed(), SerialMatrixEngine.extractForm(matrix, SerialForm.Retrograde, 0))
            val i0 = SerialMatrixEngine.extractForm(matrix, SerialForm.Inversion, 0)
            assertEquals(i0.asReversed(), SerialMatrixEngine.extractForm(matrix, SerialForm.RetrogradeInversion, 0))
        }
    }

    @Test
    fun combinatorialitySanitizationRegisterBoundsAndExportsWork() {
        assertTrue(SerialMatrixEngine.isHexachordCombinatorial(SerialMatrixEngine.presets.first { it.id == "webern_op24" }.primeRow))
        assertTrue(SerialMatrixEngine.isHexachordCombinatorial(SerialMatrixEngine.presets.first { it.id == "all_interval" }.primeRow))

        val sanitized = SerialMatrixEngine.sanitizeRow(listOf(99, 99, -1, 5))
        assertTrue(SerialMatrixEngine.isValidToneRow(sanitized))
        val midis = SerialMatrixEngine.rowToMidis(sanitized, baseOctaveMidi = 999)
        assertTrue(midis.all { it in 48..84 })

        val midi = SerialMatrixEngine.exportMidi("Test Row", sanitized)
        assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
        val xml = SerialMatrixEngine.exportMusicXml("Test Row", sanitized)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml)
    }
}
