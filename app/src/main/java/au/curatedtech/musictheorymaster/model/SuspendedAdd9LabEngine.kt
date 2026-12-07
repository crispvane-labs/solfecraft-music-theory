package au.curatedtech.musictheorymaster.model

/**
 * Feature 211: Offline Suspended (sus2 / sus4) & Add9 Voicing Lab.
 * Deterministic Csus2 (C-D-G), Csus4 (C-F-G), and Cadd9 (C-E-G-D) spellings.
 */
data class SusAdd9Spec(
    val sus2: List<String>,
    val sus4: List<String>,
    val add9: List<String>
)

object SuspendedAdd9LabEngine {
    val reference = SusAdd9Spec(
        sus2 = listOf("C", "D", "G"),
        sus4 = listOf("C", "F", "G"),
        add9 = listOf("C", "E", "G", "D")
    )

    fun canonicalSummaryToken(): String =
        "SusAddLab-Csus2-Csus4-Cadd9-Offline"
}
