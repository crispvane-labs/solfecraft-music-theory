package au.curatedtech.musictheorymaster.model

enum class WoodwindBoreType(
    val id: String,
    val label: String,
    val overblowLabel: String,
    val overblowSemitones: Int,
    val partialAmplitudes: List<Float>, // H1..H8 normalized [0f..1f]
    val physicsSummary: String,
) {
    OpenCylinder(
        id = "open_cyl",
        label = "Open Cylinder (2:1 Octave)",
        overblowLabel = "+12st (2nd Harmonic • Octave)",
        overblowSemitones = 12,
        partialAmplitudes = listOf(1.00f, 0.58f, 0.34f, 0.22f, 0.14f, 0.10f, 0.06f, 0.04f),
        physicsSummary = "Open at both embouchure & foot; sustains all integer harmonics (1, 2, 3…) and overblows cleanly at the octave.",
    ),
    StoppedCylinder(
        id = "stopped_cyl",
        label = "Stopped Cylinder (3:1 12th • Odd Only)",
        overblowLabel = "+19st (3rd Harmonic • P12)",
        overblowSemitones = 19,
        partialAmplitudes = listOf(1.00f, 0.09f, 0.84f, 0.11f, 0.54f, 0.08f, 0.30f, 0.06f),
        physicsSummary = "Single-reed pressure node closes one cylindrical end; even harmonics cancel in chalumeau, forcing +19st (P12) overblowing!",
    ),
    ConicalDoubleReed(
        id = "conical_double",
        label = "Conical Double-Reed (2:1 Octave)",
        overblowLabel = "+12st (2nd Harmonic • Octave)",
        overblowSemitones = 12,
        partialAmplitudes = listOf(0.86f, 0.94f, 0.78f, 0.64f, 0.48f, 0.36f, 0.24f, 0.16f),
        physicsSummary = "Expanding conical bore restores even partials despite a closed reed tip, producing nasal oboe/bassoon formants and octave register keys.",
    ),
    ConicalSingleReed(
        id = "conical_single",
        label = "Conical Single-Reed (2:1 Octave)",
        overblowLabel = "+12st (2nd Harmonic • Octave)",
        overblowSemitones = 12,
        partialAmplitudes = listOf(1.00f, 0.88f, 0.68f, 0.52f, 0.38f, 0.26f, 0.18f, 0.12f),
        physicsSummary = "Despite using a single reed like clarinet, the saxophone's wide conical brass bore supports full 2:1 octave overblowing and warm even partials.",
    ),
}

data class WoodwindRegisterSpec(
    val name: String,
    val lowWrittenMidi: Int,
    val highWrittenMidi: Int,
    val colorCharacter: String,
    val breakNoteTip: String,
)

enum class WoodwindInstrumentSpec(
    val id: String,
    val label: String,
    val shortLabel: String,
    val boreType: WoodwindBoreType,
    val concertMinusWrittenSemitones: Int,
    val transpositionTag: String,
    val registers: List<WoodwindRegisterSpec>,
) {
    ClarinetBb(
        id = "ww_clarinet_bb",
        label = "B♭ Clarinet",
        shortLabel = "Clarinet B♭",
        boreType = WoodwindBoreType.StoppedCylinder,
        concertMinusWrittenSemitones = -2,
        transpositionTag = "Sounds −M2 (Written D4 → C4)",
        registers = listOf(
            WoodwindRegisterSpec("Chalumeau (Low)", 52, 66, "Dark, hollow, rich odd-harmonic velvet", "E3–F♯4 uses full cylindrical tube (even partials strongly suppressed)."),
            WoodwindRegisterSpec("Throat Tones", 67, 70, "Airy short-tube transition zone", "G4–B♭4 exits high side holes; cross smoothly over the Break (B♭4→B4) by keeping RH down!"),
            WoodwindRegisterSpec("Clarion (12th ↑)", 71, 84, "Bright, singing oboe-like focus", "Register key vents a node triggering the 3rd harmonic (+19 semitones / P12 above chalumeau!)."),
            WoodwindRegisterSpec("Altissimo", 85, 91, "Piercing extreme orchestral top", "Relies on 5th+ harmonic partials and exact voiced tongue position."),
        ),
    ),
    ConcertFlute(
        id = "ww_flute",
        label = "Concert Flute (C)",
        shortLabel = "Flute C",
        boreType = WoodwindBoreType.OpenCylinder,
        concertMinusWrittenSemitones = 0,
        transpositionTag = "Concert Pitch (0st)",
        registers = listOf(
            WoodwindRegisterSpec("Low Octave", 60, 71, "Warm, breathy fundamental bloom", "C4–B4 uses gentle embouchure air angle; easily covered by heavy brass."),
            WoodwindRegisterSpec("Middle Octave", 72, 83, "Pure vocal lyricism", "2nd harmonic (+12st octave overblow) adds shimmering 2nd/3rd partial balance."),
            WoodwindRegisterSpec("Upper / Piccolo Zone", 84, 96, "Brilliant cutting orchestral ceiling", "Bypasses thick textures cleanly; above G6 requires agile cross-fingerings."),
        ),
    ),
    OboeC(
        id = "ww_oboe",
        label = "Concert Oboe (C)",
        shortLabel = "Oboe C",
        boreType = WoodwindBoreType.ConicalDoubleReed,
        concertMinusWrittenSemitones = 0,
        transpositionTag = "Concert Pitch (0st)",
        registers = listOf(
            WoodwindRegisterSpec("Thick Low Register", 58, 65, "Reedy, insistent, honking low B♭3–F4", "Avoid delicate pp entries on low B♭3/B3; ideal for dramatic tutti punctuation."),
            WoodwindRegisterSpec("Sweet Lyric Register", 66, 81, "Centered pastoral soprano voice (tuning A4)", "Strong upper partials (H2–H5) cut through full strings with minimum breath flow."),
            WoodwindRegisterSpec("Pinched High Register", 82, 91, "Thin, intense straining color", "Cross into G6 sparingly; Flute handles high C6+ with freer resonance."),
        ),
    ),
    BassoonC(
        id = "ww_bassoon",
        label = "Bassoon (C Bass/Tenor)",
        shortLabel = "Bassoon C",
        boreType = WoodwindBoreType.ConicalDoubleReed,
        concertMinusWrittenSemitones = 0,
        transpositionTag = "Concert Pitch (0st)",
        registers = listOf(
            WoodwindRegisterSpec("Sub-Bass Bottom", 34, 48, "Dry woody buzz blending with cello/horn", "Low B♭1–C3 projects remarkable acoustic clarity on staccato basslines."),
            WoodwindRegisterSpec("Cantabile Baritone", 49, 64, "Warm, expressive vocal middle", "Pairs effortlessly in unison/octaves with French Horn and Clarinet chalumeau."),
            WoodwindRegisterSpec("Tenor Clef Solo", 65, 74, "Haunting, plangent Stravinsky top", "Famous opening of Rite of Spring (C5); uses tenor clef cleanly above G3."),
        ),
    ),
    AltoSaxEb(
        id = "ww_alto_sax_eb",
        label = "E♭ Alto Saxophone",
        shortLabel = "Alto Sax E♭",
        boreType = WoodwindBoreType.ConicalSingleReed,
        concertMinusWrittenSemitones = -9,
        transpositionTag = "Sounds −M6 (Written C4 → E♭3)",
        registers = listOf(
            WoodwindRegisterSpec("Honk Low Register", 58, 64, "Full warm baritone-blend velvet", "Low written B♭3–E4 blends naturally with trombone/horn harmonies."),
            WoodwindRegisterSpec("Lyrical Core", 65, 81, "Classic jazz/concert band alto color", "Conical bore overblows symmetrically at +12st (octave), avoiding clarinet throat break."),
            WoodwindRegisterSpec("Palm-Key High", 82, 90, "Soaring expressive solo top", "Left palm keys extend written E6–F♯6 cleanly without jumping a 12th."),
        ),
    ),
}

data class WoodwindInspectionReport(
    val instrument: WoodwindInstrumentSpec,
    val register: WoodwindRegisterSpec,
    val lowConcertMidi: Int,
    val highConcertMidi: Int,
    val midConcertMidi: Int,
    val overblownTargetConcertMidi: Int,
    val writtenSpanLabel: String,
    val concertSpanLabel: String,
    val overblowJumpLabel: String,
)

data class WoodwindQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Woodwind Bore Acoustics, Register Break & Overblowing Physics Engine.
 * Bounds concert/written MIDI values strictly inside `34..96` and audition steps `<= 12`.
 */
object WoodwindAcousticsEngine {

    const val MIN_WW_MIDI = 34
    const val MAX_WW_MIDI = 96

    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${flatNames[safe % 12]}$oct"
    }

    fun inspectRegister(
        inst: WoodwindInstrumentSpec,
        registerIdx: Int,
    ): WoodwindInspectionReport {
        val reg = inst.registers[registerIdx.coerceIn(0, inst.registers.lastIndex)]
        val shift = inst.concertMinusWrittenSemitones
        val lowC = (reg.lowWrittenMidi + shift).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI)
        val highC = (reg.highWrittenMidi + shift).coerceIn(lowC, MAX_WW_MIDI)
        val midC = ((lowC + highC) / 2).coerceIn(lowC, highC)

        // Base note in low half of instrument overblown by bore interval (+12st vs +19st)
        val baseConcert = (inst.registers.first().lowWrittenMidi + 5 + shift).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI - inst.boreType.overblowSemitones)
        val overblownConcert = (baseConcert + inst.boreType.overblowSemitones).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI)

        return WoodwindInspectionReport(
            instrument = inst,
            register = reg,
            lowConcertMidi = lowC,
            highConcertMidi = highC,
            midConcertMidi = midC,
            overblownTargetConcertMidi = overblownConcert,
            writtenSpanLabel = "${noteLabel(reg.lowWrittenMidi)}–${noteLabel(reg.highWrittenMidi)}",
            concertSpanLabel = "${noteLabel(lowC)}–${noteLabel(highC)}",
            overblowJumpLabel = "${noteLabel(baseConcert)} → ${noteLabel(overblownConcert)} (+${inst.boreType.overblowSemitones}st)",
        )
    }

    fun buildOverblowJumpSequence(
        inst: WoodwindInstrumentSpec,
        registerIdx: Int,
    ): List<List<Int>> {
        val rep = inspectRegister(inst, registerIdx)
        val base = (rep.overblownTargetConcertMidi - inst.boreType.overblowSemitones).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI)
        return listOf(
            listOf(base),
            listOf(rep.overblownTargetConcertMidi),
            listOf(base, rep.overblownTargetConcertMidi),
        )
    }

    fun buildRegisterSpanSequence(
        inst: WoodwindInstrumentSpec,
        registerIdx: Int,
    ): List<List<Int>> {
        val rep = inspectRegister(inst, registerIdx)
        val q1 = ((rep.lowConcertMidi + rep.midConcertMidi) / 2).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI)
        val q3 = ((rep.midConcertMidi + rep.highConcertMidi) / 2).coerceIn(MIN_WW_MIDI, MAX_WW_MIDI)
        return listOf(rep.lowConcertMidi, q1, rep.midConcertMidi, q3, rep.highConcertMidi)
            .distinct()
            .map { listOf(it) }
    }

    val quizQuestions: List<WoodwindQuizQuestion> = listOf(
        WoodwindQuizQuestion(
            prompt = "Why does the B♭ Clarinet overblow at the TWELFTH (+19 semitones) rather than the octave (+12) like flute, oboe, and saxophone?",
            options = listOf(
                "Its stopped cylindrical bore supports only ODD harmonics (1st, 3rd, 5th…), so the first available overtone is the 3rd harmonic (+19st)",
                "Its reed is made from plastic instead of cane",
                "It has fewer finger keys than a flute",
                "Even harmonics are amplified twice as loudly as fundamentals",
            ),
            correctIndex = 0,
            explanation = "Closing one end of a cylindrical pipe forces odd-multiple standing waves (lambda/4, 3*lambda/4), silencing H2 and jumping directly from H1 up a P12 to H3!",
        ),
        WoodwindQuizQuestion(
            prompt = "Why do Saxophone and Oboe overblow cleanly at the OCTAVE (+12st) even though their reeds close one end of the tube?",
            options = listOf(
                "Their expanding CONICAL bore restores full integer harmonics (even + odd partials), unlocking the 2nd harmonic (+12st)",
                "They lack register vents completely",
                "Both instruments use open cylinder metal bodies",
                "They transpose down a major 9th",
            ),
            correctIndex = 0,
            explanation = "Conical acoustics preserve all harmonic ratios n=1, 2, 3…, allowing Saxophones and Oboes to finger identical patterns across consecutive octaves!",
        ),
        WoodwindQuizQuestion(
            prompt = "On the B♭ Clarinet, where does the awkward 'Crossing the Break' finger-coordination hazard sit in WRITTEN notation?",
            options = listOf(
                "Between written Throat B♭4 (nearly all fingers lifted) and Clarion B♮4 (all fingers closed + register key)",
                "Between low C4 and D4",
                "On written G6 only",
                "Between C3 and C4",
            ),
            correctIndex = 0,
            explanation = "Leaping rapidly back and forth across Throat B♭4 ↔ Clarion B4 forces rapid simultaneous coordination of all six finger pads unless players keep RH down on throat notes!",
        ),
        WoodwindQuizQuestion(
            prompt = "Which concert pitch sounds when an E♭ Alto Saxophone plays its written Middle C (C4)?",
            options = listOf(
                "E♭3 (sounds a Major 6th lower than written, −9 semitones)",
                "B♭3 (a major 2nd lower)",
                "G4 (a perfect 5th higher)",
                "D4 (a major 2nd higher)",
            ),
            correctIndex = 0,
            explanation = "E♭ Alto Sax sounds a Major 6th (−9st) below written pitch—making its lowest written B♭3 sound concert D♭3.",
        ),
        WoodwindQuizQuestion(
            prompt = "Why does the Clarinet's Chalumeau register possess its signature hollow, warm, woody tone quality compared to the Oboe?",
            options = listOf(
                "Lack of strong 2nd and 4th even harmonics creates a distinct square-wave-like odd-partial spectrum",
                "It uses a double reed vibrating inside a metal bell",
                "Only its 8th harmonic sounds audible",
                "Its lowest notes sound above C6",
            ),
            correctIndex = 0,
            explanation = "Minimal even-harmonic energy in Chalumeau explains why low Clarinet blends hollowly, while Oboe's blazing H2–H5 partials pierce brass and string chords.",
        ),
        WoodwindQuizQuestion(
            prompt = "What acoustic trick distinguishes open cylindrical Flutes from stopped Clarinet bores of the same physical length?",
            options = listOf(
                "A Flute's two open ends sound roughly twice the frequency (one octave higher) and generate both odd and even harmonics",
                "A Flute cannot play above C5",
                "A Flute sounds an octave lower than a closed pipe of equal length",
                "Both instruments suppress the 2nd harmonic equally",
            ),
            correctIndex = 0,
            explanation = "An open cylinder has pressure nodes at both ends (half-wavelength resonance), whereas a stopped cylinder supports quarter-wavelength standing waves!",
        ),
    )
}
