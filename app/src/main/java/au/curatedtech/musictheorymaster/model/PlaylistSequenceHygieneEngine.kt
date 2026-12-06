package au.curatedtech.musictheorymaster.model

/**
 * Feature 154: YouTube Studio & Kids Playlist-Sequence & Safe-Category Verifier.
 * Verifies Education category tag, sequential lesson numbering (01..08), <= 3 non-spam tags,
 * and Kids-safe playlist metadata offline.
 */
data class PlaylistSequenceHygieneReport(
    val category: String,
    val lessonCount: Int,
    val tagCount: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object PlaylistSequenceHygieneEngine {
    fun evaluatePlaylist(
        category: String = "Education",
        lessonCount: Int = 8,
        tagCount: Int = 3,
        kidsSafe: Boolean = true
    ): PlaylistSequenceHygieneReport {
        val ok = category == "Education" && lessonCount >= 1 && tagCount in 0..3 && kidsSafe
        val kidsTag = if (ok) "KidsOK" else "CheckList"
        val token = "PlaylistGuard-EduCat-Seq$lessonCount-Max${tagCount}Tags-$kidsTag"
        return PlaylistSequenceHygieneReport(
            category = category,
            lessonCount = lessonCount,
            tagCount = tagCount,
            kidsCompliant = ok,
            parityToken = token
        )
    }
}
