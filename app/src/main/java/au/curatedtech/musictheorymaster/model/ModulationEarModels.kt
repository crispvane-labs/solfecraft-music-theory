package au.curatedtech.musictheorymaster.model

enum class ModulationDestinationKind(
    val id: String,
    val label: String,
    val hint: String,
) {
    DominantV(
        id = "dom_v",
        label = "To Dominant (V)",
        hint = "Bright upward 5th lift propelled by raised ♯4 leading tone (V/V → V)",
    ),
    RelativeMode(
        id = "rel",
        label = "To Relative Minor / Major",
        hint = "Shares the same key signature while shifting center light ↔ warmth",
    ),
    ParallelMode(
        id = "par",
        label = "Parallel Mode Shift (I ↔ i)",
        hint = "Keeps the same tonic pitch as 3rd & 6th flip major ↔ minor color",
    ),
    ChromaticMediant(
        id = "med",
        label = "Chromatic Mediant (♭VI / ♭III)",
        hint = "Dramatic third-relation jump pivoting around one shared common tone",
    ),
    HalfStepLift(
        id = "half",
        label = "Half-Step Lift (+1 semitone)",
        hint = "Direct semitone key-change elevation driving late climax brightness",
    ),
}

data class ModulationEarPrompt(
    val index: Int,
    val fromKeyLabel: String,
    val toKeyLabel: String,
    val destination: ModulationDestinationKind,
    val progressionChords: List<List<Int>>,
    val originalTonicMidi: List<Int>,
    val newTonicMidi: List<Int>,
    val pivotDescription: String,
)

object ModulationEarEngine {

    private val FLAT_NAMES = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private fun triad(root: Int, minor: Boolean): List<Int> =
        listOf(root, root + if (minor) 3 else 4, root + 7, root + 12).map { it.coerceIn(43, 84) }

    private fun dom7(root: Int): List<Int> =
        listOf(root, root + 4, root + 7, root + 10).map { it.coerceIn(43, 84) }

    private fun keyLabel(pc: Int, minor: Boolean): String {
        val base = FLAT_NAMES[((pc % 12) + 12) % 12]
        return if (minor) "$base Minor" else "$base Major"
    }

    val deck: List<ModulationEarPrompt> by lazy {
        val specs = listOf(
            Pair(0, ModulationDestinationKind.DominantV),
            Pair(5, ModulationDestinationKind.RelativeMode),
            Pair(7, ModulationDestinationKind.ParallelMode),
            Pair(0, ModulationDestinationKind.ChromaticMediant),
            Pair(2, ModulationDestinationKind.HalfStepLift),
            Pair(10, ModulationDestinationKind.DominantV),
            Pair(3, ModulationDestinationKind.RelativeMode),
            Pair(0, ModulationDestinationKind.ParallelMode),
            Pair(5, ModulationDestinationKind.ChromaticMediant),
            Pair(7, ModulationDestinationKind.HalfStepLift),
            Pair(10, ModulationDestinationKind.ChromaticMediant),
            Pair(5, ModulationDestinationKind.DominantV),
        )
        specs.mapIndexed { idx, (rootPc, dest) ->
            val r = (48 + rootPc).let { if (it > 56) it - 12 else it }
            val origTonic = triad(r, minor = false)
            val ivChord = triad(r + 5, minor = false)

            val (toPc, toMinor, prog, newTonic, pivotDesc) = when (dest) {
                ModulationDestinationKind.DominantV -> {
                    val vRoot = r + 7
                    TriplePack(
                        (rootPc + 7) % 12,
                        false,
                        listOf(origTonic, triad(r + 2, minor = true), dom7(vRoot - 5), triad(vRoot, minor = false)),
                        triad(vRoot, minor = false),
                        "${keyLabel(rootPc, false)} → ${keyLabel(rootPc + 7, false)}: ii becomes iv/V before V/V resolves cleanly to V.",
                    )
                }
                ModulationDestinationKind.RelativeMode -> {
                    val relRoot = r + 9
                    TriplePack(
                        (rootPc + 9) % 12,
                        true,
                        listOf(origTonic, ivChord, dom7(relRoot - 5), triad(relRoot, minor = true)),
                        triad(relRoot, minor = true),
                        "${keyLabel(rootPc, false)} → ${keyLabel(rootPc + 9, true)}: IV acts smoothly before V7/vi locks the relative minor.",
                    )
                }
                ModulationDestinationKind.ParallelMode -> {
                    val parTonic = triad(r, minor = true)
                    TriplePack(
                        rootPc,
                        true,
                        listOf(origTonic, dom7(r + 7), triad(r + 8, minor = false), parTonic),
                        parTonic,
                        "${keyLabel(rootPc, false)} → ${keyLabel(rootPc, true)}: Shared dominant prepares dramatic modal darkening via ♭VI.",
                    )
                }
                ModulationDestinationKind.ChromaticMediant -> {
                    val bViRoot = r + 8
                    val bViTriad = triad(bViRoot, minor = false)
                    TriplePack(
                        (rootPc + 8) % 12,
                        false,
                        listOf(origTonic, ivChord, dom7(bViRoot - 5), bViTriad),
                        bViTriad,
                        "${keyLabel(rootPc, false)} → ${keyLabel(rootPc + 8, false)}: Common tonic note (${FLAT_NAMES[rootPc]}) bridges cleanly onto radiant ♭VI major.",
                    )
                }
                ModulationDestinationKind.HalfStepLift -> {
                    val upRoot = r + 1
                    val upTriad = triad(upRoot, minor = false)
                    TriplePack(
                        (rootPc + 1) % 12,
                        false,
                        listOf(origTonic, dom7(r + 7), dom7(upRoot - 5), upTriad),
                        upTriad,
                        "${keyLabel(rootPc, false)} → ${keyLabel(rootPc + 1, false)}: Chromatic V7/(♭II) springs the entire ensemble up one semitone.",
                    )
                }
            }

            ModulationEarPrompt(
                index = idx,
                fromKeyLabel = keyLabel(rootPc, false),
                toKeyLabel = keyLabel(toPc, toMinor),
                destination = dest,
                progressionChords = prog,
                originalTonicMidi = origTonic,
                newTonicMidi = newTonic,
                pivotDescription = pivotDesc,
            )
        }
    }

    private data class TriplePack(
        val toPc: Int,
        val toMinor: Boolean,
        val chords: List<List<Int>>,
        val newTonic: List<Int>,
        val desc: String,
    )
}
