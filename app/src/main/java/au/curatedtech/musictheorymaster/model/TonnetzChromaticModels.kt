package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

data class TriadState(
    val rootPc: Int,
    val isMinor: Boolean,
) {
    val cleanRootPc: Int
        get() = ((rootPc % 12) + 12) % 12

    fun pitchClasses(): List<Int> = if (isMinor) {
        listOf(cleanRootPc, (cleanRootPc + 3) % 12, (cleanRootPc + 7) % 12)
    } else {
        listOf(cleanRootPc, (cleanRootPc + 4) % 12, (cleanRootPc + 7) % 12)
    }

    fun chordSymbol(): String {
        val names = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
        return if (isMinor) "${names[cleanRootPc]}m" else "${names[cleanRootPc]} Major"
    }

    fun shortSymbol(): String {
        val names = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
        return if (isMinor) "${names[cleanRootPc]}m" else names[cleanRootPc]
    }

    fun voicedMidis(baseOctaveMidi: Int = 60): List<Int> {
        val third = if (isMinor) 3 else 4
        return listOf(baseOctaveMidi + cleanRootPc, baseOctaveMidi + cleanRootPc + third, baseOctaveMidi + cleanRootPc + 7)
            .map { if (it > 76) it - 12 else it }
            .map { it.coerceIn(48, 84) }
    }
}

enum class PlrTransform(
    val code: String,
    val label: String,
    val rule: String,
) {
    P("P", "Parallel", "Shift 3rd by 1 st (C ↔ Cm)"),
    L("L", "Leading-Tone", "Maj root ↓1 / Min 5th ↑1 (C ↔ Em)"),
    R("R", "Relative", "Maj 5th ↑2 / Min root ↓2 (C ↔ Am)"),
    SLIDE("SLIDE", "SLIDE", "Hold 3rd, slide root+5th 1 st (C ↔ C♯m)"),
}

enum class ChromaticChordType(
    val label: String,
    val shortLabel: String,
    val roman: String,
    val description: String,
) {
    ItalianAug6(
        label = "Italian Augmented 6th",
        shortLabel = "It+6",
        roman = "It+6 → V",
        description = "3 tones (♭6–1–♯4): outward semitone tendency pulls directly to octave dominant V.",
    ),
    FrenchAug6(
        label = "French Augmented 6th",
        shortLabel = "Fr+6",
        roman = "Fr+6 → V",
        description = "Whole-tone color adding scale degree 2 (♭6–1–2–♯4), holding 2 as common tone into V.",
    ),
    GermanAug6(
        label = "German Augmented 6th",
        shortLabel = "Ger+6",
        roman = "Ger+6 → i6/4 → V",
        description = "Warm dominant-7th sound (♭6–1–♭3–♯4) passing through cadential i6/4 to dodge parallel 5ths.",
    ),
    NeapolitanSixth(
        label = "Neapolitan Sixth (♭II6)",
        shortLabel = "♭II6",
        roman = "♭II6 → V7 → i",
        description = "Major triad on lowered supertonic in 1st inversion (4 in bass), descending by diminished 3rd to leading tone.",
    ),
}

object TonnetzChromaticEngine {

    const val MAX_CHAIN_STEPS = 16

    val presets: List<Pair<String, List<PlrTransform>>> = listOf(
        "Hexatonic (P–L–P–L)" to listOf(PlrTransform.P, PlrTransform.L, PlrTransform.P, PlrTransform.L, PlrTransform.P, PlrTransform.L),
        "Mediant Film (L–P–R)" to listOf(PlrTransform.L, PlrTransform.P, PlrTransform.R),
        "Octatonic (P–R–P–R)" to listOf(PlrTransform.P, PlrTransform.R, PlrTransform.P, PlrTransform.R),
    )

    fun applyTransform(state: TriadState, transform: PlrTransform): TriadState {
        val r = state.cleanRootPc
        return when (transform) {
            PlrTransform.P -> TriadState(r, !state.isMinor)
            PlrTransform.L -> if (!state.isMinor) TriadState((r + 4) % 12, true) else TriadState((r + 8) % 12, false)
            PlrTransform.R -> if (!state.isMinor) TriadState((r + 9) % 12, true) else TriadState((r + 3) % 12, false)
            PlrTransform.SLIDE -> if (!state.isMinor) TriadState((r + 1) % 12, true) else TriadState((r + 11) % 12, false)
        }
    }

    fun applyChain(start: TriadState, transforms: List<PlrTransform>): List<TriadState> {
        val out = ArrayList<TriadState>(MAX_CHAIN_STEPS + 1)
        var current = TriadState(start.cleanRootPc, start.isMinor)
        out.add(current)
        transforms.take(MAX_CHAIN_STEPS).forEach { op ->
            current = applyTransform(current, op)
            out.add(current)
        }
        return out
    }

    fun parsimoniousVoiceDistance(a: TriadState, b: TriadState): Int {
        val pcsA = a.pitchClasses()
        val pcsB = b.pitchClasses()
        // Best cyclic semitone distance across 3-tone triads
        var minDist = Int.MAX_VALUE
        val perms = listOf(
            listOf(0, 1, 2),
            listOf(0, 2, 1),
            listOf(1, 0, 2),
            listOf(1, 2, 0),
            listOf(2, 0, 1),
            listOf(2, 1, 0),
        )
        perms.forEach { p ->
            var sum = 0
            for (i in 0..2) {
                val raw = abs(pcsA[i] - pcsB[p[i]]) % 12
                sum += minOf(raw, 12 - raw)
            }
            if (sum < minDist) minDist = sum
        }
        return minDist
    }

    fun buildChromaticResolution(
        tonicMidi: Int,
        type: ChromaticChordType,
    ): List<List<Int>> {
        val tonic = tonicMidi.coerceIn(48, 66)
        val bassFlat6 = tonic - 4 // e.g., Ab3 below C4
        val aug4 = tonic + 6      // F#4
        val vChord = listOf(tonic - 5, tonic + 2, tonic + 7, tonic + 11).map { it.coerceIn(36, 84) }
        val iMinor = listOf(tonic - 12, tonic, tonic + 3, tonic + 7).map { it.coerceIn(36, 84) }
        return when (type) {
            ChromaticChordType.ItalianAug6 -> listOf(
                listOf(bassFlat6, tonic, tonic + 12, aug4).map { it.coerceIn(36, 84) },
                vChord,
                iMinor,
            )
            ChromaticChordType.FrenchAug6 -> listOf(
                listOf(bassFlat6, tonic, tonic + 2, aug4).map { it.coerceIn(36, 84) },
                vChord,
                iMinor,
            )
            ChromaticChordType.GermanAug6 -> listOf(
                listOf(bassFlat6, tonic, tonic + 3, aug4).map { it.coerceIn(36, 84) },
                listOf(tonic - 5, tonic, tonic + 3, tonic + 7).map { it.coerceIn(36, 84) }, // i6/4
                vChord,
                iMinor,
            )
            ChromaticChordType.NeapolitanSixth -> listOf(
                listOf(tonic + 5 - 12, tonic + 1, tonic + 8, tonic + 13).map { it.coerceIn(36, 84) }, // bII6 (F-Db-Ab-Db)
                vChord,
                iMinor,
            )
        }
    }
}
