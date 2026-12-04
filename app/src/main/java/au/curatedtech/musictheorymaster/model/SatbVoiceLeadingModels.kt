package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import kotlin.math.abs

enum class SatbVoice(
    val id: String,
    val label: String,
    val shortLabel: String,
    val minMidi: Int,
    val maxMidi: Int,
) {
    Soprano(id = "S", label = "Soprano", shortLabel = "S", minMidi = 60, maxMidi = 79),
    Alto(id = "A", label = "Alto", shortLabel = "A", minMidi = 55, maxMidi = 74),
    Tenor(id = "T", label = "Tenor", shortLabel = "T", minMidi = 48, maxMidi = 67),
    Bass(id = "B", label = "Bass", shortLabel = "B", minMidi = 40, maxMidi = 62),
    ;

    fun clampVoiceMidi(midi: Int): Int =
        midi.coerceIn(PianoSynthesizer.MIN_MIDI_NOTE, PianoSynthesizer.MAX_MIDI_NOTE)
}

data class SatbChordVoicing(
    val romanLabel: String,
    val bassMidi: Int,
    val tenorMidi: Int,
    val altoMidi: Int,
    val sopranoMidi: Int,
    val isDominantSeventh: Boolean = false,
    val leadingTonePc: Int = 11,
    val seventhPc: Int? = null,
) {
    fun midiNotesSorted(): List<Int> = listOf(bassMidi, tenorMidi, altoMidi, sopranoMidi)

    fun midiFor(voice: SatbVoice): Int = when (voice) {
        SatbVoice.Soprano -> sopranoMidi
        SatbVoice.Alto -> altoMidi
        SatbVoice.Tenor -> tenorMidi
        SatbVoice.Bass -> bassMidi
    }

    fun withVoiceMidi(voice: SatbVoice, newMidi: Int): SatbChordVoicing {
        val safe = newMidi.coerceIn(36, 84)
        return when (voice) {
            SatbVoice.Soprano -> copy(sopranoMidi = safe)
            SatbVoice.Alto -> copy(altoMidi = safe)
            SatbVoice.Tenor -> copy(tenorMidi = safe)
            SatbVoice.Bass -> copy(bassMidi = safe)
        }
    }
}

enum class VoiceLeadingViolationKind(val label: String) {
    ParallelFifths("Parallel Fifths"),
    ParallelOctaves("Parallel Octaves"),
    VoiceCrossing("Voice Crossing"),
    SpacingExceedsOctave("Spacing > Octave"),
    DoubledLeadingTone("Doubled Leading Tone"),
    UnresolvedSeventh("Unresolved 7th"),
    OutOfVoiceRange("Out of Voice Range"),
}

data class VoiceLeadingIssue(
    val kind: VoiceLeadingViolationKind,
    val chordIndex: Int,
    val detail: String,
)

data class SatbCadencePreset(
    val id: String,
    val title: String,
    val keyLabel: String,
    val tonicPc: Int = 0,
    val chords: List<SatbChordVoicing>,
)

data class SatbFixExercise(
    val id: String,
    val title: String,
    val prompt: String,
    val keyLabel: String,
    val brokenChords: List<SatbChordVoicing>,
    val expectedIssueKind: VoiceLeadingViolationKind,
    val hint: String,
    val correctedChords: List<SatbChordVoicing>,
)

object SatbVoiceLeadingEngine {

    const val MAX_CHORDS = 8

    val presets: List<SatbCadencePreset> = listOf(
        SatbCadencePreset(
            id = "satb_authentic",
            title = "I – IV – V – I (Authentic)",
            keyLabel = "C Major",
            chords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        SatbCadencePreset(
            id = "satb_predom",
            title = "ii6 – V – I (Cadential)",
            keyLabel = "C Major",
            chords = listOf(
                SatbChordVoicing("ii6", bassMidi = 41, tenorMidi = 57, altoMidi = 62, sopranoMidi = 69),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        SatbCadencePreset(
            id = "satb_dom7",
            title = "V7 – I (7th Resolution)",
            keyLabel = "C Major",
            chords = listOf(
                SatbChordVoicing(
                    romanLabel = "V7",
                    bassMidi = 43,
                    tenorMidi = 55,
                    altoMidi = 65,
                    sopranoMidi = 71,
                    isDominantSeventh = true,
                    seventhPc = 5,
                ),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        SatbCadencePreset(
            id = "satb_deceptive",
            title = "I – vi – IV – V",
            keyLabel = "C Major",
            chords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("vi", bassMidi = 45, tenorMidi = 57, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
            ),
        ),
    )

    val fixDrills: List<SatbFixExercise> = listOf(
        SatbFixExercise(
            id = "fix_p5",
            title = "Cadence Fault 1",
            prompt = "Inspect Chord 1 → Chord 2 in C Major. Which SATB rule is broken between Bass and Tenor?",
            keyLabel = "C Major",
            brokenChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 50, altoMidi = 62, sopranoMidi = 71),
            ),
            expectedIssueKind = VoiceLeadingViolationKind.ParallelFifths,
            hint = "Check C3–G3 moving together down to G2–D3.",
            correctedChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
            ),
        ),
        SatbFixExercise(
            id = "fix_p8",
            title = "Cadence Fault 2",
            prompt = "Inspect IV → V in C Major. Notice Bass (F2→G2) and Alto (F4→G4).",
            keyLabel = "C Major",
            brokenChords = listOf(
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 69),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 59, altoMidi = 67, sopranoMidi = 74),
            ),
            expectedIssueKind = VoiceLeadingViolationKind.ParallelOctaves,
            hint = "Bass and Alto form a compound octave moving in parallel motion.",
            correctedChords = listOf(
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 69),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
            ),
        ),
        SatbFixExercise(
            id = "fix_spacing",
            title = "Spacing Check",
            prompt = "Check the vertical spacing between Alto (C4) and Soprano (E5) on Chord 2.",
            keyLabel = "C Major",
            brokenChords = listOf(
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 60, sopranoMidi = 76),
            ),
            expectedIssueKind = VoiceLeadingViolationKind.SpacingExceedsOctave,
            hint = "Adjacent upper voices (S–A and A–T) must stay within 12 semitones.",
            correctedChords = listOf(
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        SatbFixExercise(
            id = "fix_lt",
            title = "Tendency Tone Doubling",
            prompt = "Inspect the V chord carefully: Tenor B3 and Soprano B4 both appear in C Major.",
            keyLabel = "C Major",
            brokenChords = listOf(
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 59, altoMidi = 62, sopranoMidi = 71),
            ),
            expectedIssueKind = VoiceLeadingViolationKind.DoubledLeadingTone,
            hint = "Never double scale degree 7 (the leading tone B) in a root triad.",
            correctedChords = listOf(
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
            ),
        ),
    )

    fun analyzeProgression(
        chords: List<SatbChordVoicing>,
        tonicPc: Int = 0,
    ): List<VoiceLeadingIssue> {
        val safeChords = chords.take(MAX_CHORDS)
        if (safeChords.isEmpty()) return emptyList()

        val safeTonicPc = ((tonicPc % 12) + 12) % 12
        val issues = mutableListOf<VoiceLeadingIssue>()
        val voicesOrder = listOf(SatbVoice.Bass, SatbVoice.Tenor, SatbVoice.Alto, SatbVoice.Soprano)

        safeChords.forEachIndexed { idx, chord ->
            val chordTag = "Chord ${idx + 1} (${chord.romanLabel})"
            // 1. Voice Range Checks
            voicesOrder.forEach { voice ->
                val midi = chord.midiFor(voice)
                if (midi < voice.minMidi || midi > voice.maxMidi) {
                    issues.add(
                        VoiceLeadingIssue(
                            kind = VoiceLeadingViolationKind.OutOfVoiceRange,
                            chordIndex = idx,
                            detail = "$chordTag: ${voice.label} (${noteLabel(midi)}) outside range.",
                        ),
                    )
                }
            }

            // 2. Voice Crossing Checks (B <= T <= A <= S)
            if (chord.bassMidi > chord.tenorMidi ||
                chord.tenorMidi > chord.altoMidi ||
                chord.altoMidi > chord.sopranoMidi
            ) {
                issues.add(
                    VoiceLeadingIssue(
                        kind = VoiceLeadingViolationKind.VoiceCrossing,
                        chordIndex = idx,
                        detail = "$chordTag: Voices cross out of Bass ≤ Tenor ≤ Alto ≤ Soprano order.",
                    ),
                )
            }

            // 3. Upper-Voice Spacing (S-A <= 12, A-T <= 12)
            if ((chord.sopranoMidi - chord.altoMidi) > 12) {
                issues.add(
                    VoiceLeadingIssue(
                        kind = VoiceLeadingViolationKind.SpacingExceedsOctave,
                        chordIndex = idx,
                        detail = "$chordTag: Soprano–Alto gap (${chord.sopranoMidi - chord.altoMidi} st) exceeds an octave.",
                    ),
                )
            }
            if ((chord.altoMidi - chord.tenorMidi) > 12) {
                issues.add(
                    VoiceLeadingIssue(
                        kind = VoiceLeadingViolationKind.SpacingExceedsOctave,
                        chordIndex = idx,
                        detail = "$chordTag: Alto–Tenor gap (${chord.altoMidi - chord.tenorMidi} st) exceeds an octave.",
                    ),
                )
            }

            // 4. Doubled Leading Tone
            val ltPc = ((safeTonicPc + 11) % 12)
            val ltCount = voicesOrder.count { ((chord.midiFor(it) % 12) + 12) % 12 == ltPc }
            if (ltCount >= 2) {
                issues.add(
                    VoiceLeadingIssue(
                        kind = VoiceLeadingViolationKind.DoubledLeadingTone,
                        chordIndex = idx,
                        detail = "$chordTag: Leading tone (${noteNamePc(ltPc)}) is doubled $ltCount times.",
                    ),
                )
            }

            // 5. Pairwise Transitions (Parallels & Unresolved 7ths)
            if (idx > 0) {
                val prev = safeChords[idx - 1]
                for (i in voicesOrder.indices) {
                    for (j in i + 1 until voicesOrder.size) {
                        val lowerVoice = voicesOrder[i]
                        val upperVoice = voicesOrder[j]
                        val prevLow = prev.midiFor(lowerVoice)
                        val prevHigh = prev.midiFor(upperVoice)
                        val curLow = chord.midiFor(lowerVoice)
                        val curHigh = chord.midiFor(upperVoice)

                        val lowMove = curLow - prevLow
                        val highMove = curHigh - prevHigh
                        val bothMoveSameDir = (lowMove > 0 && highMove > 0) || (lowMove < 0 && highMove < 0)

                        if (bothMoveSameDir) {
                            val prevClass = ((abs(prevHigh - prevLow)) % 12 + 12) % 12
                            val curClass = ((abs(curHigh - curLow)) % 12 + 12) % 12
                            if (prevClass == 7 && curClass == 7) {
                                issues.add(
                                    VoiceLeadingIssue(
                                        kind = VoiceLeadingViolationKind.ParallelFifths,
                                        chordIndex = idx,
                                        detail = "Chord $idx→${idx + 1}: Parallel 5ths between ${lowerVoice.shortLabel} and ${upperVoice.shortLabel}.",
                                    ),
                                )
                            } else if (prevClass == 0 && curClass == 0 && curHigh != curLow && prevHigh != prevLow) {
                                issues.add(
                                    VoiceLeadingIssue(
                                        kind = VoiceLeadingViolationKind.ParallelOctaves,
                                        chordIndex = idx,
                                        detail = "Chord $idx→${idx + 1}: Parallel 8ves between ${lowerVoice.shortLabel} and ${upperVoice.shortLabel}.",
                                    ),
                                )
                            }
                        }
                    }
                }

                // 6. Unresolved Chordal 7th
                val targetSeventhPc = prev.seventhPc
                if (prev.isDominantSeventh && targetSeventhPc != null) {
                    val safeSeventhPc = ((targetSeventhPc % 12) + 12) % 12
                    voicesOrder.forEach { voice ->
                        val prevMidi = prev.midiFor(voice)
                        if (((prevMidi % 12) + 12) % 12 == safeSeventhPc) {
                            val delta = chord.midiFor(voice) - prevMidi
                            if (delta !in -2..-1) {
                                issues.add(
                                    VoiceLeadingIssue(
                                        kind = VoiceLeadingViolationKind.UnresolvedSeventh,
                                        chordIndex = idx,
                                        detail = "Chord $idx→${idx + 1}: ${voice.label} chordal 7th (${noteLabel(prevMidi)}) must step down.",
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
        return issues
    }

    private val pcNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteNamePc(pc: Int): String = pcNames[((pc % 12) + 12) % 12]

    fun noteLabel(midi: Int): String {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return "${noteNamePc(safe % 12)}$oct"
    }
}
