package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

/**
 * Pure-Kotlin Copyright-Verified Public-Domain (<= 1930 / Traditional) Family Songbook
 * & Pediatric / Cambiata Vocal-Strain-Safe Key Transposer.
 */

enum class FamilyVocalPreset(
    val id: String,
    val displayLabel: String,
    val shortTag: String,
    val minMidi: Int,
    val maxMidi: Int,
) {
    CHILD_D4_B4("child_d4_b4", "Child D4-B4", "ChildD4B4", 62, 71),
    UPPER_PRIMARY_C4_D5("primary_c4_d5", "Primary C4-D5", "PrimaryC4D5", 60, 74),
    CAMBIATA_F3_F4("cambiata_f3_f4", "Cambiata F3-F4", "CambiataF3F4", 53, 65),
    FAMILY_UNISON_A3_A4("family_a3_a4", "Unison A3-A4", "FamilyA3A4", 57, 69),
}

data class PublicDomainMelodySpec(
    val id: String,
    val shortToken: String,
    val title: String,
    val publicationYear: Int,
    val originalRootPc: Int,
    val originalMidiNotes: List<Int>,
)

data class TransposedFamilySong(
    val song: PublicDomainMelodySpec,
    val vocalPreset: FamilyVocalPreset,
    val isPublicDomainVerified: Boolean,
    val semitoneShift: Int,
    val targetKeyName: String,
    val transposedMidiNotes: List<Int>,
    val parityToken: String,
)

object PublicDomainFamilySongbookEngine {

    const val PUBLIC_DOMAIN_CUTOFF_YEAR = 1930

    private val keyNames = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

    val VERIFIED_SONGS = listOf(
        PublicDomainMelodySpec(
            id = "twinkle_1761",
            shortToken = "Twinkle1761",
            title = "Ah! vous dirai-je, maman (Twinkle)",
            publicationYear = 1761,
            originalRootPc = 0,
            originalMidiNotes = listOf(60, 60, 67, 67, 69, 69, 67),
        ),
        PublicDomainMelodySpec(
            id = "hot_cross_1798",
            shortToken = "HotCross1798",
            title = "Hot Cross Buns (Traditional)",
            publicationYear = 1798,
            originalRootPc = 0,
            originalMidiNotes = listOf(64, 62, 60, 64, 62, 60),
        ),
        PublicDomainMelodySpec(
            id = "ode_joy_1824",
            shortToken = "OdeJoy1824",
            title = "Ode to Joy Theme (1824)",
            publicationYear = 1824,
            originalRootPc = 0,
            originalMidiNotes = listOf(64, 64, 65, 67, 67, 65, 64, 62),
        ),
    )

    fun isPublicDomainSafe(publicationYear: Int): Boolean = publicationYear in 1..PUBLIC_DOMAIN_CUTOFF_YEAR

    fun transposeForSafeVoice(
        song: PublicDomainMelodySpec = VERIFIED_SONGS.first(),
        preset: FamilyVocalPreset = FamilyVocalPreset.CHILD_D4_B4,
    ): Result<TransposedFamilySong> {
        if (!isPublicDomainSafe(song.publicationYear) || song.originalMidiNotes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Only verified <= $PUBLIC_DOMAIN_CUTOFF_YEAR public-domain melodies are allowed."))
        }
        val minNote = song.originalMidiNotes.min()
        val maxNote = song.originalMidiNotes.max()

        var bestShift: Int? = null
        for (s in -12..12) {
            if (minNote + s >= preset.minMidi && maxNote + s <= preset.maxMidi) {
                if (bestShift == null || abs(s) < abs(bestShift) || (abs(s) == abs(bestShift) && s > bestShift)) {
                    bestShift = s
                }
            }
        }
        val shift = bestShift ?: (preset.minMidi - minNote).coerceIn(-12, 12)
        val targetPc = (((song.originalRootPc + shift) % 12) + 12) % 12
        val targetKey = keyNames[targetPc]
        val transposed = song.originalMidiNotes.map { (it + shift).coerceIn(21, 108) }
        val token = "PDSong-${song.shortToken}-${preset.shortTag}-SafeKey$targetKey"

        return Result.success(
            TransposedFamilySong(
                song = song,
                vocalPreset = preset,
                isPublicDomainVerified = true,
                semitoneShift = shift,
                targetKeyName = targetKey,
                transposedMidiNotes = transposed,
                parityToken = token,
            ),
        )
    }
}
