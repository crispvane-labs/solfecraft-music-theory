package au.curatedtech.musictheorymaster.model

data class ChordDiagnosticCase(
    val id: String,
    val title: String,
    val keyLabel: String,
    val expectedLabel: String,
    val chosenLabel: String,
    val expectedMidi: List<Int>,
    val chosenMidi: List<Int>,
    val pedagogicRule: String,
)

data class DiagnosticReport(
    val expectedLabel: String,
    val chosenLabel: String,
    val sharedPitchClasses: List<Int>,
    val expectedOnlyPitchClasses: List<Int>,
    val chosenOnlyPitchClasses: List<Int>,
    val bassDiffers: Boolean,
    val summary: String,
    val acousticContrastHint: String,
)

object ExplainWhyDiagnosticEngine {

    private val noteNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val curatedCases: List<ChordDiagnosticCase> = listOf(
        ChordDiagnosticCase(
            id = "iv6_vs_ii",
            title = "IV6 vs ii (C Major)",
            keyLabel = "C Major",
            expectedLabel = "IV6",
            chosenLabel = "ii",
            expectedMidi = listOf(57, 60, 65),
            chosenMidi = listOf(62, 65, 69),
            pedagogicRule = "IV6 (A-C-F) and ii (D-F-A) share F and A in common, but IV6 places A in the bass and keeps C instead of D.",
        ),
        ChordDiagnosticCase(
            id = "v65_vs_vii06",
            title = "V6/5 vs vii°6 (C Major)",
            keyLabel = "C Major",
            expectedLabel = "V6/5",
            chosenLabel = "vii°6",
            expectedMidi = listOf(59, 62, 65, 67),
            chosenMidi = listOf(62, 65, 71),
            pedagogicRule = "vii°6 is rootless V6/5 without the dominant root G; G creates the crisp 5-1 bass gravity.",
        ),
        ChordDiagnosticCase(
            id = "iii_vs_i6",
            title = "I6 vs iii (C Major)",
            keyLabel = "C Major",
            expectedLabel = "I6",
            chosenLabel = "iii",
            expectedMidi = listOf(52, 60, 67),
            chosenMidi = listOf(52, 59, 67),
            pedagogicRule = "I6 and iii both put E-G on bottom and top, yet C tonic stability differs sharply from leading-tone B in iii.",
        ),
        ChordDiagnosticCase(
            id = "vi_vs_iv",
            title = "vi vs IV (C Major)",
            keyLabel = "C Major",
            expectedLabel = "vi",
            chosenLabel = "IV",
            expectedMidi = listOf(57, 60, 64),
            chosenMidi = listOf(53, 57, 60),
            pedagogicRule = "Both share C and A; tonic-substitute E defines vi minor warmth whereas bass F defines IV subdominant lift.",
        ),
        ChordDiagnosticCase(
            id = "m7b5_vs_dim7",
            title = "ø7 vs °7 (B in C)",
            keyLabel = "C Major / C Minor",
            expectedLabel = "ø7 (Half-Dim)",
            chosenLabel = "°7 (Full-Dim)",
            expectedMidi = listOf(59, 62, 65, 69),
            chosenMidi = listOf(59, 62, 65, 68),
            pedagogicRule = "Half-diminished (B-D-F-A) spans a major 2nd from ♭7 to octave, while °7 stacks symmetric minor 3rds via A♭.",
        ),
        ChordDiagnosticCase(
            id = "aug6_vs_v7",
            title = "Ger+6 vs V7/♭II",
            keyLabel = "C Minor",
            expectedLabel = "Ger+6",
            chosenLabel = "V7 of Neapolitan",
            expectedMidi = listOf(56, 60, 63, 66),
            chosenMidi = listOf(56, 60, 63, 66),
            pedagogicRule = "Enharmonically identical in equal temperament (A♭-C-E♭-F♯ vs A♭-C-E♭-G♭); resolution distinguishes +6 widening to G vs falling to D♭.",
        ),
    )

    fun diagnoseChordConfusion(
        expectedLabel: String,
        chosenLabel: String,
        expectedMidi: List<Int>,
        chosenMidi: List<Int>,
    ): DiagnosticReport {
        val expPcs = expectedMidi.map { ((it % 12) + 12) % 12 }.distinct().sorted()
        val choPcs = chosenMidi.map { ((it % 12) + 12) % 12 }.distinct().sorted()
        val shared = expPcs.filter { it in choPcs }.sorted()
        val expOnly = expPcs.filter { it !in choPcs }.sorted()
        val choOnly = choPcs.filter { it !in expPcs }.sorted()

        val expBass = expectedMidi.minOrNull()?.let { ((it % 12) + 12) % 12 }
        val choBass = chosenMidi.minOrNull()?.let { ((it % 12) + 12) % 12 }
        val bassDiffers = expBass != null && choBass != null && expBass != choBass

        val sharedNames = if (shared.isEmpty()) "none" else shared.joinToString(", ") { noteNames[it] }
        val expOnlyNames = if (expOnly.isEmpty()) "none" else expOnly.joinToString(", ") { noteNames[it] }
        val choOnlyNames = if (choOnly.isEmpty()) "none" else choOnly.joinToString(", ") { noteNames[it] }

        val bassNote = if (bassDiffers) {
            " Bass differs (${noteNames[expBass!!]} vs ${noteNames[choBass!!]})."
        } else {
            " Both share bass ${expBass?.let { noteNames[it] } ?: "-"}."
        }
        val summary = "Why $expectedLabel vs $chosenLabel: shared pitches [$sharedNames]; $expectedLabel uniquely carries [$expOnlyNames] while $chosenLabel uses [$choOnlyNames].$bassNote"
        val hint = if (expOnly.isEmpty() && choOnly.isEmpty() && !bassDiffers) {
            "Listen for subsequent voice-leading resolution (tendency-tone expansion vs dominant drop)."
        } else {
            "Compare the contrasting outer voice and unique tone(s): [$expOnlyNames] vs [$choOnlyNames]."
        }
        return DiagnosticReport(
            expectedLabel = expectedLabel,
            chosenLabel = chosenLabel,
            sharedPitchClasses = shared,
            expectedOnlyPitchClasses = expOnly,
            chosenOnlyPitchClasses = choOnly,
            bassDiffers = bassDiffers,
            summary = summary,
            acousticContrastHint = hint,
        )
    }

    fun diagnoseIntervalConfusion(expectedSemitones: Int, chosenSemitones: Int): String {
        val diff = kotlin.math.abs(expectedSemitones - chosenSemitones)
        return when {
            expectedSemitones == chosenSemitones -> "Exact interval match ($expectedSemitones semitones)."
            expectedSemitones + chosenSemitones == 12 -> "Inversion pair ($expectedSemitones + $chosenSemitones = 12 semitones): check which pitch sits in the lower voice."
            diff == 1 -> "Adjacent semitone confusion ($expectedSemitones vs $chosenSemitones): listen for leading-tone pull vs wider consonance."
            else -> "Distance offset of $diff semitones ($expectedSemitones vs $chosenSemitones); hum intermediate scale steps from the root."
        }
    }
}
