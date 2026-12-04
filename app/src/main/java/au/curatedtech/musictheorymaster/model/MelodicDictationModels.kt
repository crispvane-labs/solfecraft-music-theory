package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

enum class DictationDifficulty(val label: String) {
    Stepwise("4-Note Stepwise"),
    Triadic("6-Note Triadic"),
    Chromatic("8-Note Chromatic"),
}

data class MelodicDictationItem(
    val id: String,
    val title: String,
    val difficulty: DictationDifficulty,
    val keyLabel: String,
    val tonicMidi: Int,
    val targetMidis: List<Int>,
    val preferFlats: Boolean = false,
    val isMinor: Boolean = false,
) {
    val targetNoteIds: List<String>
        get() = targetMidis.map { MusicTheoryCatalog.canonicalNoteId(it) }
}

data class DictationEvaluation(
    val matchesPerSlot: List<Boolean>,
    val exactMatch: Boolean,
    val scorePercent: Int,
    val firstMismatchIndex: Int?,
)

object MelodicDictationEngine {

    private val validPianoIds: Set<String> by lazy {
        MusicTheoryCatalog.pianoNotes.map { it.id }.toSet()
    }

    val items: List<MelodicDictationItem> = listOf(
        MelodicDictationItem(
            id = "md_c_arch",
            title = "C Major Rising Arch",
            difficulty = DictationDifficulty.Stepwise,
            keyLabel = "C Major",
            tonicMidi = 60,
            targetMidis = listOf(60, 62, 64, 62),
        ),
        MelodicDictationItem(
            id = "md_f_step",
            title = "F Lydian-Tetrachord",
            difficulty = DictationDifficulty.Stepwise,
            keyLabel = "F Major",
            tonicMidi = 65,
            targetMidis = listOf(65, 67, 69, 70),
            preferFlats = true,
        ),
        MelodicDictationItem(
            id = "md_g_pent",
            title = "Upper Dominants",
            difficulty = DictationDifficulty.Stepwise,
            keyLabel = "G in C",
            tonicMidi = 60,
            targetMidis = listOf(67, 69, 71, 72),
        ),
        MelodicDictationItem(
            id = "md_c_triad_phrase",
            title = "Tonic Triad & Turn",
            difficulty = DictationDifficulty.Triadic,
            keyLabel = "C Major",
            tonicMidi = 60,
            targetMidis = listOf(60, 64, 67, 65, 64, 60),
        ),
        MelodicDictationItem(
            id = "md_a_minor_phrase",
            title = "Harmonic Minor Motif",
            difficulty = DictationDifficulty.Triadic,
            keyLabel = "A Minor",
            tonicMidi = 69,
            targetMidis = listOf(69, 72, 71, 68, 69, 64),
            isMinor = true,
        ),
        MelodicDictationItem(
            id = "md_f_triad_cadence",
            title = "F Major Broken Chord",
            difficulty = DictationDifficulty.Triadic,
            keyLabel = "F Major",
            tonicMidi = 65,
            targetMidis = listOf(65, 69, 72, 70, 69, 65),
            preferFlats = true,
        ),
        MelodicDictationItem(
            id = "md_chromatic_neighbors",
            title = "Chromatic Passing Study",
            difficulty = DictationDifficulty.Chromatic,
            keyLabel = "C Chromatic",
            tonicMidi = 60,
            targetMidis = listOf(60, 64, 63, 64, 67, 66, 67, 72),
        ),
        MelodicDictationItem(
            id = "md_minor_jazz_line",
            title = "Blue-Note Enclosure Line",
            difficulty = DictationDifficulty.Chromatic,
            keyLabel = "C Minor",
            tonicMidi = 60,
            targetMidis = listOf(60, 63, 65, 66, 67, 70, 72, 67),
            preferFlats = true,
            isMinor = true,
        ),
    )

    fun buildTonicAndMelodySequence(item: MelodicDictationItem): List<List<Int>> {
        val tonic = item.tonicMidi.coerceIn(48, 72)
        val third = if (item.isMinor) tonic + 3 else tonic + 4
        val fifth = tonic + 7
        val chord = listOf(tonic, third, fifth).map { it.coerceIn(48, 84) }
        return listOf(chord) + item.targetMidis.map { listOf(it.coerceIn(48, 84)) }
    }

    fun safeNoteIdToMidi(noteId: String): Int? {
        val trimmed = noteId.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed in validPianoIds) {
            return MusicTheoryCatalog.midiForNoteId(trimmed)
        }
        val last = trimmed.lastOrNull() ?: return null
        if (!last.isDigit()) return null
        val candidate = MusicTheoryCatalog.midiForNoteId(trimmed)
        return if (MusicTheoryCatalog.canonicalNoteId(candidate) == trimmed) candidate else null
    }

    fun evaluate(
        targetMidis: List<Int>,
        enteredNoteIds: List<String>,
    ): DictationEvaluation {
        if (targetMidis.isEmpty()) {
            return DictationEvaluation(
                matchesPerSlot = emptyList(),
                exactMatch = false,
                scorePercent = 0,
                firstMismatchIndex = null,
            )
        }
        val matches = targetMidis.mapIndexed { idx, expected ->
            val enteredId = enteredNoteIds.getOrNull(idx) ?: return@mapIndexed false
            val enteredMidi = safeNoteIdToMidi(enteredId) ?: return@mapIndexed false
            enteredMidi == expected
        }
        val correctCount = matches.count { it }
        val exactMatch = enteredNoteIds.size == targetMidis.size && correctCount == targetMidis.size
        val scorePercent = ((correctCount.toDouble() / targetMidis.size.toDouble()) * 100.0).roundToInt()
        val firstMismatch = matches.indexOfFirst { !it }.takeIf { it >= 0 }
        return DictationEvaluation(
            matchesPerSlot = matches,
            exactMatch = exactMatch,
            scorePercent = scorePercent,
            firstMismatchIndex = firstMismatch,
        )
    }
}
