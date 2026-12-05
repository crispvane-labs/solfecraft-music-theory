package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Orff Schulwerk Classroom Xylophone (Bar-Removal Pentatonic Safety),
 * Baroque/German Soprano Recorder Fingering & 1-Finger Ukulele Family Ensemble Arranger.
 */

enum class OrffPentatonicKey(
    val code: String,
    val label: String,
    val rootMidi: Int,
    val droppedBars: String,
    val melodyMidi: List<Int>,
    val bordunMidi: List<Int>,
) {
    C_PENT(
        code = "C",
        label = "C Pentatonic",
        rootMidi = 60,
        droppedBars = "FB",
        melodyMidi = listOf(60, 62, 64, 67, 69),
        bordunMidi = listOf(48, 55),
    ),
    F_PENT(
        code = "F",
        label = "F Pentatonic",
        rootMidi = 65,
        droppedBars = "BE",
        melodyMidi = listOf(65, 67, 69, 72, 74),
        bordunMidi = listOf(53, 60),
    ),
    G_PENT(
        code = "G",
        label = "G Pentatonic",
        rootMidi = 67,
        droppedBars = "CF#",
        melodyMidi = listOf(67, 69, 71, 74, 76),
        bordunMidi = listOf(55, 62),
    ),
}

data class FamilyEnsembleSheet(
    val key: OrffPentatonicKey,
    val bordunMidi: List<Int>,
    val barsToRemove: String,
    val recorderFingerings: List<String>,
    val ukuleleOneFingerChords: List<String>,
    val sheetText: String,
    val parityToken: String,
)

object FamilyOrffRecorderUkuleleEngine {

    val RECORDER_BAGC_FINGERINGS = listOf(
        "B4: T+1",
        "A4: T+1,2",
        "G4: T+1,2,3",
        "C5: T+2",
        "D5: 2",
    )

    val UKULELE_ONE_FINGER_SHAPES = listOf(
        "C (0003)",
        "Am7 (0000)",
        "Fadd9 (0010)",
        "C6 (0000)",
    )

    fun buildEnsemble(key: OrffPentatonicKey = OrffPentatonicKey.C_PENT): FamilyEnsembleSheet {
        val token = "OrffPent${key.code}-Drop${key.droppedBars}-RecBAGC-Uke1Finger"
        val sheet = buildString {
            appendLine("Solfecraft: Music Theory — Family Classroom Ensemble (${key.label})")
            appendLine("1. Orff Xylophone Bar Removal: Lift ${key.droppedBars} bars to guarantee consonant pentatonic play.")
            appendLine("2. Open-Fifth Bordun MIDI: ${key.bordunMidi.joinToString(", ")}")
            appendLine("3. Soprano Recorder Starter Fingerings: ${RECORDER_BAGC_FINGERINGS.joinToString(" | ")}")
            appendLine("4. 1-Finger Ukulele Accompaniment: ${UKULELE_ONE_FINGER_SHAPES.joinToString(" | ")}")
        }
        return FamilyEnsembleSheet(
            key = key,
            bordunMidi = key.bordunMidi,
            barsToRemove = key.droppedBars,
            recorderFingerings = RECORDER_BAGC_FINGERINGS,
            ukuleleOneFingerChords = UKULELE_ONE_FINGER_SHAPES,
            sheetText = sheet,
            parityToken = token,
        )
    }
}
