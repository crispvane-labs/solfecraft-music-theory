package au.curatedtech.musictheorymaster.model

/**
 * Feature 131: Offline Cadence-Type & Phrase-Ending Lab (PAC / IAC / HC / DC / PC).
 * Compares the 5 core Western harmonic cadences in C Major with local MIDI playback.
 */
data class CadenceExample(
    val code: String,
    val name: String,
    val romanLabel: String,
    val firstChordMidi: List<Int>,
    val secondChordMidi: List<Int>,
    val voiceLeadingHint: String
)

data class CadenceTypeLabReport(
    val keyName: String,
    val cadences: List<CadenceExample>,
    val parityToken: String
)

object CadenceTypeLabEngine {
    val C_MAJOR_CADENCES: List<CadenceExample> = listOf(
        CadenceExample("PAC", "Perfect Authentic", "V7 -> I", listOf(55, 59, 62, 65), listOf(48, 60, 64, 72), "Root-position V7 to I with tonic in soprano."),
        CadenceExample("IAC", "Imperfect Authentic", "V6 -> I", listOf(59, 62, 67), listOf(60, 64, 67), "Inverted V6 resolving to I with 3rd or 5th in soprano."),
        CadenceExample("HC", "Half Cadence", "ii6 -> V", listOf(53, 57, 62), listOf(55, 59, 62), "Open phrase ending resting on dominant V."),
        CadenceExample("DC", "Deceptive Cadence", "V7 -> vi", listOf(55, 59, 62, 65), listOf(57, 60, 64), "Expected tonic resolves unexpectedly to submediant vi."),
        CadenceExample("PC", "Plagal Cadence", "IV -> I", listOf(53, 57, 60), listOf(48, 55, 60, 64), "Warm subdominant-to-tonic resolution (Amen cadence).")
    )

    fun buildCMajorCadenceLab(): CadenceTypeLabReport {
        return CadenceTypeLabReport(
            keyName = "C Major",
            cadences = C_MAJOR_CADENCES,
            parityToken = "CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline"
        )
    }
}
