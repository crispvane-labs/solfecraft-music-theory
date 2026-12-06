package au.curatedtech.musictheorymaster.model

/**
 * Feature 107: Offline Modal Interchange & Borrowed-Chord Color Explorer.
 * Demonstrates parallel-mode borrowed chords (iv, bVI, bVII, ii°) in C Major with Roman numeral
 * explanations and instant harmonic playback completely offline.
 */
data class BorrowedChordColor(
    val roman: String,
    val chordName: String,
    val midiNotes: List<Int>,
    val colorNote: String
)

data class ModalInterchangeReport(
    val keyName: String,
    val borrowedChords: List<BorrowedChordColor>,
    val parityToken: String
)

object ModalInterchangeExplorerEngine {
    val C_MAJOR_BORROWED: List<BorrowedChordColor> = listOf(
        BorrowedChordColor("iv", "F Minor", listOf(53, 56, 60), "Warm plagal melancholy (Ab borrowed from C minor)."),
        BorrowedChordColor("bVI", "Ab Major", listOf(56, 60, 63), "Cinematic lift resolving smoothly to V or I."),
        BorrowedChordColor("bVII", "Bb Major", listOf(58, 62, 65), "Mixolydian/Aeolian backdoor resolution to I."),
        BorrowedChordColor("ii°", "D Diminished", listOf(50, 53, 56), "Minor-mode predominant tension leading to V.")
    )

    fun exploreCMajorBorrowed(): ModalInterchangeReport = ModalInterchangeReport(
        keyName = "C Major",
        borrowedChords = C_MAJOR_BORROWED,
        parityToken = "ModalSwap-CMaj-${C_MAJOR_BORROWED.size}borrow-iv_bVI_bVII-Offline"
    )
}
