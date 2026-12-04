package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class BebopEnclosurePattern(
    val id: String,
    val label: String,
    val shortLabel: String,
    val offsetsFromTarget: List<Int>,
    val formulaTag: String,
    val description: String,
) {
    UpperDiatonicLowerHalf(
        id = "enc_upper_lower",
        label = "Diatonic Upper + Lower ½-Step",
        shortLabel = "Dia+ / ½−",
        offsetsFromTarget = listOf(2, -1),
        formulaTag = "+2st, −1st → T",
        description = "Frames the chord tone from a diatonic step above, then chromatic half step below.",
    ),
    UpperHalfLowerHalf(
        id = "enc_chrome_pair",
        label = "Chromatic Upper + Lower ½-Step",
        shortLabel = "+1st / −1st",
        offsetsFromTarget = listOf(1, -1),
        formulaTag = "+1st, −1st → T",
        description = "Tight symmetrical chromatic pincer squeezing inward onto a guide tone.",
    ),
    DoubleChromaticBelow(
        id = "enc_dbl_below",
        label = "Double Chromatic Approach Below",
        shortLabel = "2× Below",
        offsetsFromTarget = listOf(-2, -1),
        formulaTag = "−2st, −1st → T",
        description = "Classic horn pickup walking upward by consecutive semitones into a strong beat.",
    ),
    FourNotePivot(
        id = "enc_4note",
        label = "4-Note Bebop Enclosure Cell",
        shortLabel = "4-Note Cell",
        offsetsFromTarget = listOf(2, 1, -1),
        formulaTag = "+2, +1, −1 → T",
        description = "Charlie Parker-style descending chromatic top followed by lower leading tone.",
    ),
    DelayedHalfAbove(
        id = "enc_delayed",
        label = "Lower Diatonic + Double Upper",
        shortLabel = "Lower+Upper",
        offsetsFromTarget = listOf(-1, 2, 1),
        formulaTag = "−1, +2, +1 → T",
        description = "Pushes past the target from below before dropping down by semitone resolution.",
    ),
}

enum class BebopGuideTarget(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    Third("target_3rd", "Chord 3rd", "3rd"),
    Seventh("target_7th", "Chord 7th", "7th"),
    Fifth("target_5th", "Chord 5th", "5th"),
    Root("target_root", "Chord Root", "Root"),
}

data class BebopBarChordSpec(
    val rootOffsetSt: Int,
    val chordSuffix: String,
    val thirdSt: Int,
    val fifthSt: Int,
    val seventhSt: Int,
    val upperScalarSt: Int,
)

enum class BebopProgressionPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val bpm: Int,
    val summary: String,
    val bars: List<BebopBarChordSpec>,
) {
    MajorTwoFiveOne(
        id = "bebop_251_maj",
        label = "Major ii7 – V7 – Imaj7 – I6",
        shortLabel = "ii–V–I Maj",
        bpm = 138,
        summary = "Smooth 7th-to-3rd guide-tone chain resolving ii7 → V7 → Imaj7.",
        bars = listOf(
            BebopBarChordSpec(2, "m7", 3, 7, 10, 2),
            BebopBarChordSpec(7, "7", 4, 7, 10, 2),
            BebopBarChordSpec(0, "maj7", 4, 7, 11, 2),
            BebopBarChordSpec(0, "6", 4, 7, 9, 2),
        ),
    ),
    MinorTwoFiveOne(
        id = "bebop_251_min",
        label = "Minor iiø7 – V7♭9 – i(mMaj7) – i6",
        shortLabel = "iiø–V–i Min",
        bpm = 130,
        summary = "Dark harmonic minor iiø7–V7♭9 lines highlighting ♭6 → 5th and raised 7th.",
        bars = listOf(
            BebopBarChordSpec(2, "ø7", 3, 6, 10, 1),
            BebopBarChordSpec(7, "7♭9", 4, 7, 10, 1),
            BebopBarChordSpec(0, "m(maj7)", 3, 7, 11, 2),
            BebopBarChordSpec(0, "m6", 3, 7, 9, 2),
        ),
    ),
    Turnaround(
        id = "bebop_turnaround",
        label = "Imaj7 – VI7 – ii7 – V7",
        shortLabel = "I–VI–ii–V",
        bpm = 148,
        summary = "Standard bebop turnaround connecting secondary dominant VI7 back to ii7.",
        bars = listOf(
            BebopBarChordSpec(0, "maj7", 4, 7, 11, 2),
            BebopBarChordSpec(9, "7", 4, 7, 10, 1),
            BebopBarChordSpec(2, "m7", 3, 7, 10, 2),
            BebopBarChordSpec(7, "7", 4, 7, 10, 2),
        ),
    ),
    DominantChain(
        id = "bebop_dom_cycle",
        label = "III7 – VI7 – II7 – V7",
        shortLabel = "3–6–2–5 Dom",
        bpm = 152,
        summary = "Rhythm-changes bridge cycle of dominant 7ths linked by tritone guide tones.",
        bars = listOf(
            BebopBarChordSpec(4, "7", 4, 7, 10, 2),
            BebopBarChordSpec(9, "7", 4, 7, 10, 2),
            BebopBarChordSpec(2, "7", 4, 7, 10, 2),
            BebopBarChordSpec(7, "7", 4, 7, 10, 2),
        ),
    ),
}

data class BebopEnclosureNote(
    val barIndex: Int,
    val stepInBar: Int,
    val midi: Int,
    val noteLabel: String,
    val roleTag: String,
    val isTarget: Boolean,
    val chordSymbol: String,
    val compChordMidis: List<Int>,
)

data class BebopBarSummary(
    val barIndex: Int,
    val chordSymbol: String,
    val targetNoteLabel: String,
    val targetRoleLabel: String,
    val thirdLabel: String,
    val seventhLabel: String,
    val notes: List<BebopEnclosureNote>,
)

data class BebopPhraseResult(
    val keyLabel: String,
    val preset: BebopProgressionPreset,
    val pattern: BebopEnclosurePattern,
    val target: BebopGuideTarget,
    val bars: List<BebopBarSummary>,
    val allNotes: List<BebopEnclosureNote>,
    val guideToneChainSummary: String,
)

data class BebopQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Bebop enclosure, chromatic approach, and guide-tone line generator.
 * Bounds melody register (`MIDI 55..86`), comping register (`48..76`), and max event count (`32`).
 */
object BebopEnclosureEngine {

    const val MIN_SOLO_MIDI = 55
    const val MAX_SOLO_MIDI = 86
    const val MAX_NOTES = 32

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = WalkingBassEngine.keyOptions

    fun normalizePc(rawPc: Int): Int = ((rawPc % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String {
        val clean = normalizePc(pc)
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    fun clampSolo(rawMidi: Int): Int {
        var m = rawMidi
        while (m < MIN_SOLO_MIDI) m += 12
        while (m > MAX_SOLO_MIDI) m -= 12
        return m.coerceIn(MIN_SOLO_MIDI, MAX_SOLO_MIDI)
    }

    fun generatePhrase(
        keyRootPc: Int,
        preset: BebopProgressionPreset,
        pattern: BebopEnclosurePattern,
        targetTone: BebopGuideTarget,
    ): BebopPhraseResult {
        val cleanKey = normalizePc(keyRootPc)
        val preferFlats = cleanKey in setOf(3, 5, 10)
        val keyLabel = pitchName(cleanKey, preferFlats)

        val bars = mutableListOf<BebopBarSummary>()
        val flatNotes = mutableListOf<BebopEnclosureNote>()
        val chainTokens = mutableListOf<String>()

        var prevTargetMidi = 67 // start comfortably around G4

        preset.bars.forEachIndexed { barIdx, spec ->
            val chordRootPc = normalizePc(cleanKey + spec.rootOffsetSt)
            val chordSymbol = "${pitchName(chordRootPc, preferFlats)}${spec.chordSuffix}"
            val thirdPc = normalizePc(chordRootPc + spec.thirdSt)
            val fifthPc = normalizePc(chordRootPc + spec.fifthSt)
            val seventhPc = normalizePc(chordRootPc + spec.seventhSt)

            val desiredPc = when (targetTone) {
                BebopGuideTarget.Third -> thirdPc
                BebopGuideTarget.Seventh -> seventhPc
                BebopGuideTarget.Fifth -> fifthPc
                BebopGuideTarget.Root -> chordRootPc
            }

            // Voice-lead target near previous target MIDI
            val candidates = listOf(-1, 0, 1).map { octShift ->
                val baseOct = (prevTargetMidi / 12) + octShift
                baseOct * 12 + desiredPc
            }
            val bestTarget = candidates
                .minByOrNull { kotlin.math.abs(it - prevTargetMidi) }
                ?.let { clampSolo(it) }
                ?: clampSolo(60 + desiredPc)
            prevTargetMidi = bestTarget

            // Build shell + 5th comping voicing in middle register
            val shellMidis = listOf(
                48 + chordRootPc,
                60 + thirdPc,
                60 + seventhPc,
            ).map { m ->
                var v = m
                if (v < 48) v += 12
                if (v > 76) v -= 12
                v.coerceIn(48, 76)
            }.distinct().sorted()

            // Adapt diatonic upper offset for minor/altered presets if upperDiatonic pattern is used
            val adjustedOffsets = pattern.offsetsFromTarget.mapIndexed { idx, offset ->
                if (idx == 0 && offset == 2 && spec.upperScalarSt == 1 && pattern == BebopEnclosurePattern.UpperDiatonicLowerHalf) {
                    1
                } else {
                    offset
                }
            }

            val cellMidis = adjustedOffsets.map { st ->
                val tag = when {
                    st >= 2 -> "+2"
                    st == 1 -> "+1"
                    st == -1 -> "−1"
                    else -> "${st}"
                }
                clampSolo(bestTarget + st) to tag
            } + listOf(
                bestTarget to targetTone.shortLabel,
                clampSolo(bestTarget + when (targetTone) {
                    BebopGuideTarget.Third -> (spec.fifthSt - spec.thirdSt).let { if (it <= 0) it + 12 else it }
                    BebopGuideTarget.Seventh -> -((spec.seventhSt - spec.fifthSt).let { if (it <= 0) 2 else it })
                    BebopGuideTarget.Fifth -> (spec.seventhSt - spec.fifthSt).let { if (it <= 0) 2 else it }
                    BebopGuideTarget.Root -> spec.thirdSt
                }) to "Ext",
            )

            val barNotes = mutableListOf<BebopEnclosureNote>()
            val targetIdxInCell = adjustedOffsets.size
            cellMidis.forEachIndexed { stepIdx, (midi, role) ->
                if (flatNotes.size < MAX_NOTES) {
                    val note = BebopEnclosureNote(
                        barIndex = barIdx,
                        stepInBar = stepIdx,
                        midi = midi,
                        noteLabel = noteLabel(midi, preferFlats),
                        roleTag = role,
                        isTarget = stepIdx == targetIdxInCell,
                        chordSymbol = chordSymbol,
                        compChordMidis = shellMidis,
                    )
                    barNotes.add(note)
                    flatNotes.add(note)
                }
            }

            val thirdName = pitchName(thirdPc, preferFlats)
            val seventhName = pitchName(seventhPc, preferFlats)
            chainTokens.add("$chordSymbol: ${pitchName(desiredPc, preferFlats)}")
            bars.add(
                BebopBarSummary(
                    barIndex = barIdx,
                    chordSymbol = chordSymbol,
                    targetNoteLabel = noteLabel(bestTarget, preferFlats),
                    targetRoleLabel = targetTone.shortLabel,
                    thirdLabel = thirdName,
                    seventhLabel = seventhName,
                    notes = barNotes,
                ),
            )
        }

        return BebopPhraseResult(
            keyLabel = keyLabel,
            preset = preset,
            pattern = pattern,
            target = targetTone,
            bars = bars,
            allNotes = flatNotes.take(MAX_NOTES),
            guideToneChainSummary = chainTokens.joinToString(" → "),
        )
    }

    fun toPlaybackSequence(
        phrase: BebopPhraseResult,
        includeComping: Boolean,
    ): List<List<Int>> = phrase.allNotes.take(MAX_NOTES).map { note ->
        val safeSolo = clampSolo(note.midi)
        if (includeComping && note.isTarget) {
            (note.compChordMidis.map { it.coerceIn(48, 76) } + listOf(safeSolo)).distinct().sorted().take(6)
        } else {
            listOf(safeSolo)
        }
    }

    fun exportMidi(
        keyRootPc: Int,
        preset: BebopProgressionPreset,
        pattern: BebopEnclosurePattern,
        targetTone: BebopGuideTarget,
    ): ByteArray {
        val phrase = generatePhrase(keyRootPc, preset, pattern, targetTone)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = toPlaybackSequence(phrase, includeComping = true),
            bpm = preset.bpm,
            beatsPerChord = 1,
            trackName = "Bebop Enclosure ${phrase.keyLabel} ${preset.shortLabel}",
        )
    }

    fun exportMusicXml(
        keyRootPc: Int,
        preset: BebopProgressionPreset,
        pattern: BebopEnclosurePattern,
        targetTone: BebopGuideTarget,
    ): String {
        val cleanPc = normalizePc(keyRootPc)
        val preferFlats = cleanPc in setOf(3, 5, 10)
        val phrase = generatePhrase(cleanPc, preset, pattern, targetTone)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = toPlaybackSequence(phrase, includeComping = true),
            title = "Bebop Enclosure (${phrase.keyLabel} ${pattern.shortLabel})",
            bpm = preset.bpm,
            preferFlats = preferFlats,
        )
    }

    val quizQuestions: List<BebopQuizQuestion> = listOf(
        BebopQuizQuestion(
            prompt = "In C major (Dm7 → G7 → Cmaj7), a classic 3-note bebop enclosure targeting the 3rd of Cmaj7 (E) plays which pickup notes right before landing on E?",
            options = listOf(
                "F then D♯ (diatonic half-step above, chromatic half-step below)",
                "G then F♯ (perfect 5th and tritone skip)",
                "C then D (ascending major pentatonic step)",
                "B♭ then A♭ (whole-tone descent below E)",
            ),
            correctIndex = 0,
            explanation = "Surrounding E4 with F4 (+1 diatonic step in C) and D♯4 (−1 chromatic half step) creates strong forward tension that resolves directly onto the major 3rd E4.",
        ),
        BebopQuizQuestion(
            prompt = "Why do bebop soloists prioritize targeting the 3rd and 7th (guide tones) on strong chord changes?",
            options = listOf(
                "They define chord quality and move smoothly by semitone or whole step across ii7 → V7 → Imaj7",
                "They are always louder than the root on brass instruments",
                "They eliminate the need for any accidentals in the melody",
                "They stay strictly above C6 for maximum projection",
            ),
            correctIndex = 0,
            explanation = "The 3rd and 7th determine major/minor/dominant quality and connect effortlessly—for example, F (♭7 of Gm7) steps down one semitone to E (3rd of C7).",
        ),
        BebopQuizQuestion(
            prompt = "In a Charlie Parker 4-note enclosure (+2st, +1st, −1st → target) aiming at A4 (3rd of Fmaj7), what is the exact note sequence?",
            options = listOf(
                "B4 – B♭4 – G♯4 – A4",
                "C5 – B♭4 – G4 – A4",
                "G4 – F♯4 – F4 – A4",
                "A♯4 – C5 – G4 – A4",
            ),
            correctIndex = 0,
            explanation = "+2st above A4 is B4, +1st is B♭4, −1st below is G♯4, framing the target tone A4 tightly on both sides.",
        ),
        BebopQuizQuestion(
            prompt = "When enclosing the 7th of Dm7 (C5) in a minor iiø7 → V7♭9 → i context in C minor, why is the upper approach note typically A♭4 / D♭5 rather than a natural?",
            options = listOf(
                "The C minor key signature provides diatonic lowered steps (♭6 and ♭2) that keep the enclosure idiomatic",
                "Minor chords forbid half-step lower approaches",
                "Dominant V7 chords cannot be enclosed",
                "Guide tones do not exist in harmonic minor",
            ),
            correctIndex = 0,
            explanation = "Diatonic upper approaches adapt to the underlying minor scale mode, lending characteristic dark harmonic minor color before the lower semitone resolution.",
        ),
        BebopQuizQuestion(
            prompt = "In the turnaround I – VI7 – ii7 – V7 in F major (Fmaj7 – D7 – Gm7 – C7), what half-step guide-tone resolution connects D7 to Gm7?",
            options = listOf(
                "C (7th of D7) moves down by semitone to B♭ (3rd of Gm7), while F♯ can step to G/F",
                "D leaps a major 7th up to C♯",
                "A stays fixed as the altered ♯11 of Gm7",
                "E♭ resolves up to A♮",
            ),
            correctIndex = 0,
            explanation = "The 7th of D7 (C) slides directly into B♭ (the ♭3 of Gm7) or F♯ steps smoothly to F (the ♭7 of Gm7), cementing the secondary dominant pull.",
        ),
        BebopQuizQuestion(
            prompt = "What defines a double-chromatic approach from below into target pitch B4?",
            options = listOf(
                "A4 – A♯4 – B4 (−2st then −1st into target)",
                "C♯5 – C5 – B4 (descending from above)",
                "F♯4 – G4 – B4 (triadic arpeggio)",
                "B4 – D5 – B4 (upper neighbor)",
            ),
            correctIndex = 0,
            explanation = "Two consecutive ascending semitones (−2st, −1st) create an unmistakable bluesy-bebop scoop directly into a chord tone on the downbeat.",
        ),
    )
}
