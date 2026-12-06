package au.curatedtech.musictheorymaster.model

/**
 * Feature 139: Offline Suspension & Resolution Lab (4-3, 9-8, 7-6, 2-3).
 * Demonstrates Preparation -> Suspension -> Downward Stepwise Resolution in C Major
 * with local MIDI audition.
 */
data class SuspensionExample(
    val code: String,
    val name: String,
    val suspendedMidi: List<Int>,
    val resolvedMidi: List<Int>,
    val resolutionHint: String
)

data class SuspensionLabReport(
    val keyName: String,
    val suspensions: List<SuspensionExample>,
    val parityToken: String
)

object SuspensionResolutionLabEngine {
    val C_MAJOR_SUSPENSIONS: List<SuspensionExample> = listOf(
        SuspensionExample("4-3", "4-3 Suspension", listOf(48, 60, 65), listOf(48, 60, 64), "F4 suspended above C bass resolves down by step to E4."),
        SuspensionExample("9-8", "9-8 Suspension", listOf(48, 64, 74), listOf(48, 64, 72), "D5 suspended above C bass resolves down by step to C5."),
        SuspensionExample("7-6", "7-6 Suspension", listOf(52, 62, 67), listOf(52, 60, 67), "D4 suspended above E bass resolves down by step to C4."),
        SuspensionExample("2-3", "2-3 Bass Suspension", listOf(50, 60, 64), listOf(48, 60, 64), "Bass D3 resolves down by step to C3 against held C4-E4.")
    )

    fun buildCMajorSuspensionLab(): SuspensionLabReport {
        return SuspensionLabReport(
            keyName = "C Major",
            suspensions = C_MAJOR_SUSPENSIONS,
            parityToken = "SuspLab-CMaj-4types-43_98_76_23-Offline"
        )
    }
}
