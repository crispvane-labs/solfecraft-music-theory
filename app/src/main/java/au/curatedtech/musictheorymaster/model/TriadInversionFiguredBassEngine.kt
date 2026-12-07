package au.curatedtech.musictheorymaster.model

/**
 * Feature 171: Offline Triad-Inversion & Figured-Bass Lab.
 * Deterministic C Major triad inversion spellings and figured-bass symbols (5/3, 6, 6/4).
 */
data class TriadInversionStep(
    val inversionName: String,
    val figuredBass: String,
    val bassNote: String,
    val chordTones: List<String>
)

object TriadInversionFiguredBassEngine {
    val cMajorInversions: List<TriadInversionStep> = listOf(
        TriadInversionStep("Root", "5/3", "C", listOf("C", "E", "G")),
        TriadInversionStep("First", "6", "E", listOf("E", "G", "C")),
        TriadInversionStep("Second", "6/4", "G", listOf("G", "C", "E"))
    )

    fun canonicalSummaryToken(): String =
        "InvLab-CMaj-Root53-First6-Sec64-Offline"
}
