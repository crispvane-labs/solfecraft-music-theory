package au.curatedtech.musictheorymaster.model

enum class VoicingTextureKind(
    val id: String,
    val label: String,
    val shortHint: String,
) {
    CloseTertian("close", "Close Tertian Stack", "Tight consecutive 3rds compressed within ~1 octave"),
    OpenDropSpread("open", "Open / Drop-2+4 Spread", "Wide lower spacing > 1.5 octaves with breath between voices"),
    QuartalModal("quartal", "Quartal / 'So What'", "Hollow open stacked Perfect 4ths avoiding functional 3rds"),
    RootlessShell("rootless", "Rootless Jazz Shell", "Upper 3–5–7–9 extensions floating without the bass root"),
}

data class VoicingDensityPrompt(
    val index: Int,
    val chordLabel: String,
    val targetTexture: VoicingTextureKind,
    val midiNotes: List<Int>,
    val referenceCompareMidi: List<Int>,
    val explanation: String,
) {
    val spanSemitones: Int
        get() = if (midiNotes.size >= 2) midiNotes.max() - midiNotes.min() else 0
}

object VoicingDensityEarEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private val roots = listOf(0 to "C", 5 to "F", 7 to "G", 2 to "D", 10 to "B♭", 3 to "E♭")

    val deck: List<VoicingDensityPrompt> by lazy {
        val sequence = listOf(
            VoicingTextureKind.QuartalModal,
            VoicingTextureKind.CloseTertian,
            VoicingTextureKind.OpenDropSpread,
            VoicingTextureKind.RootlessShell,
            VoicingTextureKind.OpenDropSpread,
            VoicingTextureKind.QuartalModal,
            VoicingTextureKind.RootlessShell,
            VoicingTextureKind.CloseTertian,
            VoicingTextureKind.QuartalModal,
            VoicingTextureKind.RootlessShell,
            VoicingTextureKind.OpenDropSpread,
            VoicingTextureKind.CloseTertian,
        )
        sequence.mapIndexed { idx, texture ->
            val (rootPc, rootLabel) = roots[idx % roots.size]
            val baseRoot = (48 + rootPc).let { if (it > 56) it - 12 else it }
            val midis = when (texture) {
                VoicingTextureKind.CloseTertian -> listOf(
                    baseRoot + 12,
                    baseRoot + 16,
                    baseRoot + 19,
                    baseRoot + 23,
                )
                VoicingTextureKind.OpenDropSpread -> listOf(
                    baseRoot,
                    baseRoot + 11,
                    baseRoot + 16,
                    baseRoot + 26,
                )
                VoicingTextureKind.QuartalModal -> listOf(
                    baseRoot + 2,
                    baseRoot + 7,
                    baseRoot + 12,
                    baseRoot + 17,
                    baseRoot + 21,
                )
                VoicingTextureKind.RootlessShell -> listOf(
                    baseRoot + 16, // 3rd
                    baseRoot + 19, // 5th
                    baseRoot + 23, // 7th
                    baseRoot + 26, // 9th (no root!)
                )
            }.map { it.coerceIn(43, 84) }

            val compareClose = listOf(
                baseRoot + 12,
                baseRoot + 16,
                baseRoot + 19,
                baseRoot + 23,
            ).map { it.coerceIn(43, 84) }

            val expl = when (texture) {
                VoicingTextureKind.CloseTertian -> "Close ${rootLabel}maj7 (${midis.max() - midis.min()}st span): tight stacked thirds ring brightly inside one octave."
                VoicingTextureKind.OpenDropSpread -> "Open ${rootLabel}maj9 spread (${midis.max() - midis.min()}st span): wide bass foundation below airy upper extensions."
                VoicingTextureKind.QuartalModal -> "Quartal / 'So What' over $rootLabel: stacked P4+P4+P4+M3 delivers unmistakable hollow modal clarity."
                VoicingTextureKind.RootlessShell -> "Rootless ${rootLabel}maj9 Type A (3–5–7–9): warm jazz piano comping color omitting the bass root."
            }

            VoicingDensityPrompt(
                index = idx,
                chordLabel = "${rootLabel} Center",
                targetTexture = texture,
                midiNotes = midis,
                referenceCompareMidi = compareClose,
                explanation = expl,
            )
        }
    }
}
