package au.curatedtech.musictheorymaster.model

enum class AdvancedEarSubMode(
    val id: String,
    val label: String,
) {
    ColorChords("color", "Color Chords"),
    CompoundIntervals("compound", "9th–13th Int."),
    TwoVoiceBass("bass", "2-Voice Bass"),
    TwoVoiceMotion("motion", "2-Voice Motion"),
    ChromaticIntonation("chromatic_intonation", "Chromatic & Cents"),
    VoicingDensity("voicing_density", "Voicing & Spread"),
    TensionColorEar("tension_color", "Tension Color Ear"),
}

enum class ColorChordQuality(
    val id: String,
    val label: String,
    val symbolSuffix: String,
    val formula: String,
    val intervals: List<Int>,
    val description: String,
) {
    Sus2("sus2", "Suspended 2nd (sus2)", "sus2", "1 – 2 – 5", listOf(0, 2, 7), "Open, breezy triad replacing the 3rd with a Major 2nd."),
    Sus4("sus4", "Suspended 4th (sus4)", "sus4", "1 – 4 – 5", listOf(0, 5, 7), "Tense expectation wanting the 4th to settle down to the 3rd."),
    Add9("add9", "Add 9 Chord (add9)", "add9", "1 – 3 – 5 – 9", listOf(0, 4, 7, 14), "Sparkling Major triad crowned with an added 9th (no 7th)."),
    Dim7("dim7", "Full Diminished 7th", "dim7", "1 – ♭3 – ♭5 – 𝄫7", listOf(0, 3, 6, 9), "Symmetrical 4-note chord built purely from stacked minor 3rds."),
    HalfDim7("m7b5", "Half-Diminished (ø7)", "m7♭5", "1 – ♭3 – ♭5 – ♭7", listOf(0, 3, 6, 10), "Bittersweet minor iiø7 sound in harmonic minor cadences."),
    Maj9("maj9", "Major 9th (maj9)", "maj9", "1 – 3 – 5 – 7 – 9", listOf(0, 4, 7, 11, 14), "Lush 5-voice jazz extension stacking M7 and M9 above major triad."),
    Dom9("dom9", "Dominant 9th (9)", "9", "1 – 3 – 5 – ♭7 – 9", listOf(0, 4, 7, 10, 14), "Vibrant blues/funk dominant 7th enriched with upper Major 9th."),
    AugTriad("aug", "Augmented Triad (+)", "+", "1 – 3 – ♯5", listOf(0, 4, 8), "Symmetrical Major 3rds creating dreamy whole-tone lift.");
}

data class ColorChordQuestion(
    val index: Int,
    val rootMidi: Int,
    val rootLabel: String,
    val targetQuality: ColorChordQuality,
    val chordMidi: List<Int>,
    val choices: List<ColorChordQuality>,
)

enum class CompoundIntervalSpec(
    val id: String,
    val label: String,
    val shortName: String,
    val semitones: Int,
    val simpleEquivalent: String,
) {
    MinorNinth("m9", "Minor 9th (m9)", "m9", 13, "Octave + m2 (sharp crunch)"),
    MajorNinth("M9", "Major 9th (M9)", "M9", 14, "Octave + M2 (warm, lyrical span)"),
    MinorTenth("m10", "Minor 10th (m10)", "m10", 15, "Octave + m3 (wide minor warmth)"),
    MajorTenth("M10", "Major 10th (M10)", "M10", 16, "Octave + M3 (rich orchestral breadth)"),
    PerfectEleventh("P11", "Perfect 11th (P11)", "P11", 17, "Octave + P4 (quartal openness)"),
    MinorThirteenth("m13", "Minor 13th (m13)", "m13", 20, "Octave + m6 (melancholic peak)"),
    MajorThirteenth("M13", "Major 13th (M13)", "M13", 21, "Octave + M6 (bright soaring octave+6)");
}

data class CompoundIntervalQuestion(
    val index: Int,
    val baseMidi: Int,
    val targetSpec: CompoundIntervalSpec,
    val choices: List<CompoundIntervalSpec>,
) {
    val melodicSequenceMidi: List<List<Int>>
        get() = listOf(listOf(baseMidi), listOf(baseMidi + targetSpec.semitones))

    val harmonicChordMidi: List<Int>
        get() = listOf(baseMidi, baseMidi + targetSpec.semitones)
}

data class TwoVoiceBassQuestion(
    val index: Int,
    val id: String,
    val keyLabel: String,
    val sopranoMidi: List<Int>,
    val bassMidi: List<Int>,
    val bassAnswerLabel: String,
    val romanLabel: String,
    val choices: List<String>,
    val explanation: String,
) {
    val combinedTwoVoiceChords: List<List<Int>>
        get() = bassMidi.indices.map { i -> listOf(bassMidi[i], sopranoMidi[i]) }

    val isolatedBassSequence: List<List<Int>>
        get() = bassMidi.map { listOf(it) }
}

object AdvancedEarLabCatalog {

    val colorChordDeck: List<ColorChordQuestion> by lazy {
        val roots = listOf(60 to "C", 62 to "D", 65 to "F", 67 to "G")
        ColorChordQuality.entries.mapIndexed { idx, quality ->
            val (rootMidi, rootLbl) = roots[idx % roots.size]
            val chordMidi = quality.intervals.map { rootMidi + it }
            val distractors = ColorChordQuality.entries
                .filter { it != quality }
                .let { list ->
                    val offset = idx % list.size
                    (0..2).map { k -> list[(offset + k * 2) % list.size] }
                }
            val combined = (listOf(quality) + distractors).distinct()
            val shift = idx % combined.size
            val rotated = combined.indices.map { pos -> combined[(pos + shift) % combined.size] }
            ColorChordQuestion(
                index = idx,
                rootMidi = rootMidi,
                rootLabel = rootLbl,
                targetQuality = quality,
                chordMidi = chordMidi,
                choices = rotated,
            )
        }
    }

    val compoundIntervalDeck: List<CompoundIntervalQuestion> by lazy {
        val bases = listOf(48, 50, 52, 53, 55)
        CompoundIntervalSpec.entries.mapIndexed { idx, spec ->
            val base = bases[idx % bases.size]
            val distractors = CompoundIntervalSpec.entries
                .filter { it != spec }
                .sortedBy { kotlin.math.abs(it.semitones - spec.semitones) }
                .take(3)
            val combined = (listOf(spec) + distractors).distinct()
            val shift = idx % combined.size
            val rotated = combined.indices.map { pos -> combined[(pos + shift) % combined.size] }
            CompoundIntervalQuestion(
                index = idx,
                baseMidi = base,
                targetSpec = spec,
                choices = rotated,
            )
        }
    }

    val twoVoiceBassDeck: List<TwoVoiceBassQuestion> = listOf(
        TwoVoiceBassQuestion(
            index = 0,
            id = "bass_1451",
            keyLabel = "C Major",
            sopranoMidi = listOf(72, 74, 71, 72),
            bassMidi = listOf(48, 53, 55, 48),
            bassAnswerLabel = "C – F – G – C (I – IV – V – I)",
            romanLabel = "I – IV – V – I",
            choices = listOf(
                "C – F – G – C (I – IV – V – I)",
                "C – A – F – G (I – vi – IV – V)",
                "C – G – A – E (I – V – vi – iii)",
                "C – C – C – C (Tonic Pedal)",
            ),
            explanation = "Strong root leaps in bass: Do (C) up to Fa (F), Sol (G), and home to Do (C).",
        ),
        TwoVoiceBassQuestion(
            index = 1,
            id = "bass_descending",
            keyLabel = "C Major",
            sopranoMidi = listOf(76, 74, 72, 71),
            bassMidi = listOf(60, 59, 57, 55),
            bassAnswerLabel = "C – B – A – G (Stepwise Descending)",
            romanLabel = "I – V6 – vi – V",
            choices = listOf(
                "C – F – G – C (I – IV – V – I)",
                "C – B – A – G (Stepwise Descending)",
                "C – D – E – F (Stepwise Rising)",
                "C – G – C – G (Alternating 5ths)",
            ),
            explanation = "Lament/Bach-style stepwise descending bass walking smoothly down C3 → B2 → A2 → G2.",
        ),
        TwoVoiceBassQuestion(
            index = 2,
            id = "bass_50s",
            keyLabel = "C Major",
            sopranoMidi = listOf(72, 72, 69, 71),
            bassMidi = listOf(48, 45, 41, 43),
            bassAnswerLabel = "C – A – F – G (I – vi – IV – V)",
            romanLabel = "I – vi – IV – V",
            choices = listOf(
                "C – A – F – G (I – vi – IV – V)",
                "C – F – G – C (I – IV – V – I)",
                "C – D – G – C (I – ii – V – I)",
                "C – G – A – F (I – V – vi – IV)",
            ),
            explanation = "Classic doo-wop/classical bass dropping down a 3rd C → A → F then up a step to G.",
        ),
        TwoVoiceBassQuestion(
            index = 3,
            id = "bass_pedal",
            keyLabel = "C Major",
            sopranoMidi = listOf(72, 74, 76, 72),
            bassMidi = listOf(48, 48, 48, 48),
            bassAnswerLabel = "C – C – C – C (Tonic Pedal Point)",
            romanLabel = "Tonic Pedal (C3)",
            choices = listOf(
                "C – G – F – C (Plagal Cadence)",
                "C – B – A – G (Stepwise Descending)",
                "C – C – C – C (Tonic Pedal Point)",
                "C – E – G – C (Arpeggiated Triad)",
            ),
            explanation = "The soprano arches C5 → D5 → E5 → C5 while the bass holds a stationary Tonic C3 pedal.",
        ),
        TwoVoiceBassQuestion(
            index = 4,
            id = "bass_251",
            keyLabel = "C Major",
            sopranoMidi = listOf(69, 71, 72, 72),
            bassMidi = listOf(50, 55, 48, 48),
            bassAnswerLabel = "D – G – C – C (ii – V – I)",
            romanLabel = "ii – V – I",
            choices = listOf(
                "D – G – C – C (ii – V – I)",
                "F – G – A – A (Deceptive Bass)",
                "G – F – E – C (Falling Inversion)",
                "C – A – F – G (I – vi – IV – V)",
            ),
            explanation = "Root motion in ascending fourths / descending fifths: D → G → C (ii–V–I).",
        ),
        TwoVoiceBassQuestion(
            index = 5,
            id = "bass_deceptive",
            keyLabel = "C Major",
            sopranoMidi = listOf(72, 74, 74, 72),
            bassMidi = listOf(48, 53, 55, 57),
            bassAnswerLabel = "C – F – G – A (Deceptive V → vi)",
            romanLabel = "I – IV – V – vi",
            choices = listOf(
                "C – F – G – C (Authentic V → I)",
                "C – F – G – A (Deceptive V → vi)",
                "C – E – F – G (Rising I6 – IV – V)",
                "C – C – C – C (Tonic Pedal Point)",
            ),
            explanation = "Instead of resolving G down to C, the bass steps upward G → A to form a Deceptive Cadence.",
        ),
        TwoVoiceBassQuestion(
            index = 6,
            id = "bass_ascending",
            keyLabel = "G Major",
            sopranoMidi = listOf(79, 78, 76, 74),
            bassMidi = listOf(55, 57, 59, 60),
            bassAnswerLabel = "G – A – B – C (Contrary Rising Scale)",
            romanLabel = "G: I – ii6 – I6 – IV",
            choices = listOf(
                "G – A – B – C (Contrary Rising Scale)",
                "G – D – E – C (Pop I – V – vi – IV)",
                "G – C – D – G (G: I – IV – V – I)",
                "G – G – D – D (Alternating Pedal)",
            ),
            explanation = "Classic contrary motion: soprano descends G5→F♯5→E5→D5 while bass ascends G3→A3→B3→C4.",
        ),
        TwoVoiceBassQuestion(
            index = 7,
            id = "bass_i6_iv_v_i",
            keyLabel = "F Major",
            sopranoMidi = listOf(69, 70, 72, 69),
            bassMidi = listOf(53, 57, 58, 60),
            bassAnswerLabel = "F – A – B♭ – C (Arpeggio Bass Ascent)",
            romanLabel = "F: I – I6 – IV – V",
            choices = listOf(
                "F – C – D – B♭ (F: I – V – vi – IV)",
                "F – F – B♭ – C (Repeated F Root)",
                "F – A – B♭ – C (Arpeggio Bass Ascent)",
                "F – E – D – C (F Desc. Scale Bass)",
            ),
            explanation = "Bass leaps M3 F→A into 1st inversion before climbing stepwise A → B♭ → C.",
        ),
    )
}
