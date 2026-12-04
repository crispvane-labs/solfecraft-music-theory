package au.curatedtech.musictheorymaster.model

enum class KeySigDrillMode(val label: String) {
    Major("Major"),
    RelativeMinor("Rel. Minor"),
    Mixed("Mixed"),
}

enum class AccidentalKind {
    None,
    Sharp,
    Flat,
}

data class KeySignatureSpec(
    val id: String,
    val majorName: String,
    val minorName: String,
    val accidentalKind: AccidentalKind,
    val count: Int,
    val accidentalsLabel: String,
    val tonicMidi: Int,
) {
    val summaryBadge: String
        get() = when (accidentalKind) {
            AccidentalKind.None -> "0 ♯ / ♭"
            AccidentalKind.Sharp -> "$count ♯ (${accidentalsLabel})"
            AccidentalKind.Flat -> "$count ♭ (${accidentalsLabel})"
        }
}

data class KeySignatureQuestion(
    val index: Int,
    val spec: KeySignatureSpec,
    val askRelativeMinor: Boolean,
    val choices: List<String>,
    val correctChoice: String,
)

object KeySignatureCatalog {

    // Standard engraving diatonic offsets from bottom line (0 = bottom line, 8 = top line).
    private val trebleSharpOffsets = listOf(8, 5, 9, 6, 3, 7, 4) // F5, C5, G5, D5, A4, E5, B4
    private val trebleFlatOffsets = listOf(4, 7, 3, 6, 2, 5, 1)  // B4, E5, A4, D5, G4, C5, F4
    private val bassSharpOffsets = listOf(6, 3, 7, 4, 1, 5, 2)   // F3, C3, G3, D3, A2, E3, B2
    private val bassFlatOffsets = listOf(2, 5, 1, 4, 0, 3, -1)   // B2, E3, A2, D3, G2, C3, F2
    private val altoSharpOffsets = listOf(7, 4, 8, 5, 2, 6, 3)   // F4, C4, G4, D4, A3, E4, B3
    private val altoFlatOffsets = listOf(3, 6, 2, 5, 1, 4, 0)    // B3, E4, A3, D4, G3, C4, F3
    private val tenorSharpOffsets = listOf(2, 6, 3, 7, 4, 8, 5)  // F3, C4, G3, D4, A3, E4, B3
    private val tenorFlatOffsets = listOf(5, 8, 4, 7, 3, 6, 2)   // B3, E4, A3, D4, G3, C4, F3

    val allSignatures: List<KeySignatureSpec> = listOf(
        KeySignatureSpec("0", "C Major", "A Minor", AccidentalKind.None, 0, "None", 60),
        KeySignatureSpec("1s", "G Major", "E Minor", AccidentalKind.Sharp, 1, "F♯", 67),
        KeySignatureSpec("2s", "D Major", "B Minor", AccidentalKind.Sharp, 2, "F♯, C♯", 62),
        KeySignatureSpec("3s", "A Major", "F♯ Minor", AccidentalKind.Sharp, 3, "F♯, C♯, G♯", 69),
        KeySignatureSpec("4s", "E Major", "C♯ Minor", AccidentalKind.Sharp, 4, "F♯, C♯, G♯, D♯", 64),
        KeySignatureSpec("5s", "B Major", "G♯ Minor", AccidentalKind.Sharp, 5, "F♯–A♯", 59),
        KeySignatureSpec("6s", "F♯ Major", "D♯ Minor", AccidentalKind.Sharp, 6, "F♯–E♯", 66),
        KeySignatureSpec("7s", "C♯ Major", "A♯ Minor", AccidentalKind.Sharp, 7, "F♯–B♯", 61),
        KeySignatureSpec("1f", "F Major", "D Minor", AccidentalKind.Flat, 1, "B♭", 65),
        KeySignatureSpec("2f", "B♭ Major", "G Minor", AccidentalKind.Flat, 2, "B♭, E♭", 58),
        KeySignatureSpec("3f", "E♭ Major", "C Minor", AccidentalKind.Flat, 3, "B♭, E♭, A♭", 63),
        KeySignatureSpec("4f", "A♭ Major", "F Minor", AccidentalKind.Flat, 4, "B♭, E♭, A♭, D♭", 68),
        KeySignatureSpec("5f", "D♭ Major", "B♭ Minor", AccidentalKind.Flat, 5, "B♭–G♭", 61),
        KeySignatureSpec("6f", "G♭ Major", "E♭ Minor", AccidentalKind.Flat, 6, "B♭–C♭", 66),
        KeySignatureSpec("7f", "C♭ Major", "A♭ Minor", AccidentalKind.Flat, 7, "B♭–F♭", 59),
    )

    fun specById(id: String): KeySignatureSpec =
        allSignatures.firstOrNull { it.id == id } ?: allSignatures.first()

    fun accidentalOffsetsFor(
        spec: KeySignatureSpec,
        clefMode: StaffClefMode = StaffClefMode.Treble,
    ): List<Int> {
        val count = spec.count.coerceIn(0, 7)
        if (count == 0) return emptyList()
        val baseList = when (spec.accidentalKind) {
            AccidentalKind.None -> emptyList()
            AccidentalKind.Sharp -> when (clefMode) {
                StaffClefMode.Bass -> bassSharpOffsets
                StaffClefMode.Alto -> altoSharpOffsets
                StaffClefMode.Tenor -> tenorSharpOffsets
                StaffClefMode.Treble, StaffClefMode.GrandStaff -> trebleSharpOffsets
            }
            AccidentalKind.Flat -> when (clefMode) {
                StaffClefMode.Bass -> bassFlatOffsets
                StaffClefMode.Alto -> altoFlatOffsets
                StaffClefMode.Tenor -> tenorFlatOffsets
                StaffClefMode.Treble, StaffClefMode.GrandStaff -> trebleFlatOffsets
            }
        }
        return baseList.take(count)
    }

    private val drillSequenceIds = listOf(
        "1s", "1f", "2s", "2f", "3s", "3f", "4s", "4f", "5s", "0",
        "5f", "6s", "6f", "7s", "7f",
    )

    fun buildDrillDeck(
        mode: KeySigDrillMode,
        questionCount: Int = 10,
    ): List<KeySignatureQuestion> {
        val selectedSpecs = drillSequenceIds.take(questionCount.coerceIn(1, allSignatures.size)).map { specById(it) }
        return selectedSpecs.mapIndexed { idx, spec ->
            val askMinor = when (mode) {
                KeySigDrillMode.Major -> false
                KeySigDrillMode.RelativeMinor -> true
                KeySigDrillMode.Mixed -> idx % 2 == 1
            }
            val correctChoice = if (askMinor) spec.minorName else spec.majorName
            val choices = distractorsFor(spec, askMinor, idx)
            KeySignatureQuestion(
                index = idx,
                spec = spec,
                askRelativeMinor = askMinor,
                choices = choices,
                correctChoice = correctChoice,
            )
        }
    }

    private fun distractorsFor(
        target: KeySignatureSpec,
        askMinor: Boolean,
        seedIndex: Int,
    ): List<String> {
        val targetName = if (askMinor) target.minorName else target.majorName
        val nearby = allSignatures
            .filter { it.id != target.id }
            .sortedWith(
                compareBy<KeySignatureSpec>(
                    { if (it.accidentalKind == target.accidentalKind) 0 else 1 },
                    { kotlin.math.abs(it.count - target.count) },
                ),
            )
            .map { if (askMinor) it.minorName else it.majorName }
            .distinct()
            .take(3)
        val combined = (listOf(targetName) + nearby).distinct()
        val shift = seedIndex % combined.size
        return combined.indices.map { pos -> combined[(pos + shift) % combined.size] }
    }
}
