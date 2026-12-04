package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer

enum class RomanChordCategory(val label: String) {
    Diatonic("Diatonic"),
    Sevenths("7ths"),
    SecondaryDominants("Sec. Dom"),
    Borrowed("Borrowed"),
}

enum class RomanChordToken(
    val id: String,
    val roman: String,
    val qualitySuffix: String,
    val semitoneOffset: Int,
    val intervals: List<Int>,
    val category: RomanChordCategory,
) {
    I("I", "I", "", 0, listOf(0, 4, 7), RomanChordCategory.Diatonic),
    ii("ii", "ii", "m", 2, listOf(0, 3, 7), RomanChordCategory.Diatonic),
    iii("iii", "iii", "m", 4, listOf(0, 3, 7), RomanChordCategory.Diatonic),
    IV("IV", "IV", "", 5, listOf(0, 4, 7), RomanChordCategory.Diatonic),
    V("V", "V", "", 7, listOf(0, 4, 7), RomanChordCategory.Diatonic),
    vi("vi", "vi", "m", 9, listOf(0, 3, 7), RomanChordCategory.Diatonic),
    vii_dim("vii_dim", "vii°", "dim", 11, listOf(0, 3, 6), RomanChordCategory.Diatonic),

    Imaj7("Imaj7", "Imaj7", "maj7", 0, listOf(0, 4, 7, 11), RomanChordCategory.Sevenths),
    ii7("ii7", "ii7", "m7", 2, listOf(0, 3, 7, 10), RomanChordCategory.Sevenths),
    iii7("iii7", "iii7", "m7", 4, listOf(0, 3, 7, 10), RomanChordCategory.Sevenths),
    IVmaj7("IVmaj7", "IVmaj7", "maj7", 5, listOf(0, 4, 7, 11), RomanChordCategory.Sevenths),
    V7("V7", "V7", "7", 7, listOf(0, 4, 7, 10), RomanChordCategory.Sevenths),
    vi7("vi7", "vi7", "m7", 9, listOf(0, 3, 7, 10), RomanChordCategory.Sevenths),
    vii_half_dim("vii_half_dim", "viiø7", "m7♭5", 11, listOf(0, 3, 6, 10), RomanChordCategory.Sevenths),

    V_of_V("V_of_V", "V/V", "7", 2, listOf(0, 4, 7, 10), RomanChordCategory.SecondaryDominants),
    V_of_vi("V_of_vi", "V/vi", "7", 4, listOf(0, 4, 7, 10), RomanChordCategory.SecondaryDominants),
    V_of_ii("V_of_ii", "V/ii", "7", 9, listOf(0, 4, 7, 10), RomanChordCategory.SecondaryDominants),
    V_of_IV("V_of_IV", "V/IV", "7", 0, listOf(0, 4, 7, 10), RomanChordCategory.SecondaryDominants),

    iv_minor("iv_minor", "iv", "m", 5, listOf(0, 3, 7), RomanChordCategory.Borrowed),
    bVII("bVII", "♭VII", "", 10, listOf(0, 4, 7), RomanChordCategory.Borrowed),
    bVI("bVI", "♭VI", "", 8, listOf(0, 4, 7), RomanChordCategory.Borrowed),
    bIII("bIII", "♭III", "", 3, listOf(0, 4, 7), RomanChordCategory.Borrowed);

    companion object {
        fun byId(id: String): RomanChordToken =
            entries.firstOrNull { it.id == id } ?: I

        fun findByIdStrict(id: String): RomanChordToken? =
            entries.firstOrNull { it.id == id }

        fun tokensForCategory(category: RomanChordCategory): List<RomanChordToken> =
            entries.filter { it.category == category }
    }
}

data class ProgressionSlot(
    val tokenId: String,
    val inversion: ChordInversion = ChordInversion.RootPosition,
)

data class CustomProgressionPreset(
    val id: String,
    val name: String,
    val slots: List<ProgressionSlot>,
)

object ProgressionBuilderEngine {

    const val MIN_SLOTS = 1
    const val MAX_SLOTS = 8
    const val MAX_SAVED_PRESETS = 8
    private const val MAX_ID_LEN = 32

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val defaultSlots: List<ProgressionSlot> = listOf(
        ProgressionSlot(RomanChordToken.I.id, ChordInversion.RootPosition),
        ProgressionSlot(RomanChordToken.V_of_V.id, ChordInversion.FirstInversion),
        ProgressionSlot(RomanChordToken.V7.id, ChordInversion.RootPosition),
        ProgressionSlot(RomanChordToken.I.id, ChordInversion.RootPosition),
    )

    fun resolveSlotMidi(
        keyTonicMidi: Int,
        slot: ProgressionSlot,
    ): List<Int> {
        val safeKeyTonic = keyTonicMidi.coerceIn(48, 72)
        val token = RomanChordToken.byId(slot.tokenId)
        val chordRoot = safeKeyTonic + token.semitoneOffset
        val rawVoicing = token.intervals.map { chordRoot + it }
        return invertChordMidi(rawVoicing, slot.inversion)
            .map { it.coerceIn(PianoSynthesizer.MIN_MIDI_NOTE, PianoSynthesizer.MAX_MIDI_NOTE) }
    }

    fun resolveChordSymbol(
        keyTonicMidi: Int,
        preferFlats: Boolean,
        slot: ProgressionSlot,
    ): String {
        val token = RomanChordToken.byId(slot.tokenId)
        val pitchClass = (((keyTonicMidi + token.semitoneOffset) % 12) + 12) % 12
        val forceFlatForBorrowed = token.category == RomanChordCategory.Borrowed &&
            token != RomanChordToken.iv_minor
        val rootName = if (preferFlats || forceFlatForBorrowed) {
            flatNames[pitchClass]
        } else {
            sharpNames[pitchClass]
        }
        return "$rootName${token.qualitySuffix}"
    }

    private fun sanitizeId(raw: String): String =
        raw.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(MAX_ID_LEN)

    fun sanitizePreset(preset: CustomProgressionPreset): CustomProgressionPreset? {
        val cleanId = sanitizeId(preset.id).ifEmpty { "custom_${preset.name.hashCode().toUInt()}" }
        val cleanName = LearnerProfileSanitizer.sanitizeLearnerName(preset.name).ifEmpty { "Custom Idea" }
        val cleanSlots = preset.slots
            .take(MAX_SLOTS)
            .mapNotNull { slot ->
                val validToken = RomanChordToken.findByIdStrict(slot.tokenId) ?: return@mapNotNull null
                ProgressionSlot(tokenId = validToken.id, inversion = slot.inversion)
            }
        if (cleanSlots.isEmpty()) return null
        return CustomProgressionPreset(id = cleanId, name = cleanName, slots = cleanSlots)
    }

    fun encodePresets(presets: List<CustomProgressionPreset>): String =
        presets
            .mapNotNull { sanitizePreset(it) }
            .take(MAX_SAVED_PRESETS)
            .joinToString("\n") { preset ->
                val encodedSlots = preset.slots.joinToString(",") { slot ->
                    "${slot.tokenId}:${slot.inversion.id}"
                }
                val safeName = preset.name.replace("|", " ").replace(";", " ").trim()
                "${preset.id}|$safeName|$encodedSlots"
            }

    fun decodePresets(raw: String): List<CustomProgressionPreset> {
        if (raw.isBlank()) return emptyList()
        val decoded = mutableListOf<CustomProgressionPreset>()
        for (line in raw.lineSequence()) {
            if (decoded.size >= MAX_SAVED_PRESETS) break
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val parts = trimmed.split('|')
            if (parts.size != 3) continue
            val slots = parts[2]
                .split(',')
                .take(MAX_SLOTS)
                .mapNotNull { entry ->
                    val pair = entry.trim().split(':')
                    if (pair.size != 2) return@mapNotNull null
                    val token = RomanChordToken.findByIdStrict(pair[0].trim()) ?: return@mapNotNull null
                    val inversion = ChordInversion.byId(pair[1].trim())
                    ProgressionSlot(tokenId = token.id, inversion = inversion)
                }
            val clean = sanitizePreset(
                CustomProgressionPreset(
                    id = parts[0],
                    name = parts[1],
                    slots = slots,
                ),
            )
            if (clean != null) {
                decoded.add(clean)
            }
        }
        return decoded
    }
}
