package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class SaxVoicingTechnique(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    FourWayClose(
        id = "sax_4way_close",
        label = "4-Way Close (Bari Double -8ve)",
        shortLabel = "4-Way Close",
        description = "Tight block jazz harmony within a 6th/7th in Alto 1–Tenor 2, while Baritone doubles the Lead Alto melody an octave below.",
    ),
    Drop2Soli(
        id = "sax_drop2",
        label = "Drop-2 Spread + Bari Fifth",
        shortLabel = "Drop-2 Spread",
        description = "Drops the 2nd-from-top voice down an octave for open blend and places Baritone cleanly on chord root/fifth anchors.",
    ),
    Drop2And4Soli(
        id = "sax_drop24",
        label = "Drop-2+4 Wide Cinema Spread",
        shortLabel = "Drop-2+4 Wide",
        description = "Drops both 2nd and 4th voices an octave downward for lush symphonic saxophone chorale resonance.",
    ),
    DoubleLead5Sax(
        id = "sax_5voice_double",
        label = "5-Sax Expanded Tension",
        shortLabel = "5-Voice +9/13",
        description = "Dedicated 5-note independent horn harmony stacking 9th/13th colors cleanly down to Baritone.",
    ),
    DiminishedPassingSoli(
        id = "sax_dim_passing",
        label = "6th–Diminished Soli Block",
        shortLabel = "6th–Dim Block",
        description = "Alternates tonic 6th chords on chord tones with chromatic diminished-7th harmonies on every non-chord passing melody note.",
    ),
}

enum class SoliPhrasePreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val summary: String,
) {
    SwingMaj6Scale(
        id = "soli_maj6_dim",
        label = "Major 6th–Diminished Soli",
        shortLabel = "Maj6–Dim Line",
        summary = "Classic Woody Herman / Thad Jones ascending 5-horn scale run pairing Imaj6 and #Idim7 passing voicings.",
    ),
    BluesDom9Soli(
        id = "soli_dom9_shout",
        label = "Dominant 9th Shout Chorus",
        shortLabel = "Dom9 Shout",
        summary = "Punchy Count Basie horn shout cascading across I13 → IV9 → #IVdim7 → I13.",
    ),
    MinoriiVBlock(
        id = "soli_min_251",
        label = "ii9 → V7alt → Imaj9 Soli",
        shortLabel = "ii9–V7alt–I",
        summary = "Lyrical ballad soli line featuring altered V7♭9/♭13 tension resolving into tonic major 9th.",
    ),
    LowIntervalTrap(
        id = "soli_lil_trap",
        label = "Low-Interval Limit Mud Trap",
        shortLabel = "LIL Mud Trap",
        summary = "Intentionally clusters close 2nds/3rds below C3 (Tenor 2 / Bari) to demonstrate acoustic Low-Interval Limit muddiness.",
    ),
}

data class SaxChairNote(
    val chairName: String,
    val concertMidi: Int,
    val noteLabel: String,
    val transpositionHint: String,
)

data class LowIntervalLimitWarning(
    val lowerLabel: String,
    val upperLabel: String,
    val intervalSemitones: Int,
    val detail: String,
)

data class BigBandSoliStep(
    val stepIndex: Int,
    val chordSymbol: String,
    val melodyRole: String,
    val chairs: List<SaxChairNote>,
    val concertMidis: List<Int>,
    val lilWarnings: List<LowIntervalLimitWarning>,
)

data class BigBandSoliArrangement(
    val keyLabel: String,
    val rootPc: Int,
    val preset: SoliPhrasePreset,
    val technique: SaxVoicingTechnique,
    val steps: List<BigBandSoliStep>,
    val totalLilWarnings: Int,
    val cleanSpacing: Boolean,
    val summaryNote: String,
)

data class BigBandQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object BigBandSoliEngine {

    const val MIN_SAX_MIDI = 36
    const val MAX_SAX_MIDI = 84
    const val MAX_STEPS = 8

    private val pcNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "F" to 5,
        "B♭" to 10,
        "E♭" to 3,
        "G" to 7,
        "A♭" to 8,
    )

    private val fifthsForPc = mapOf(0 to 0, 5 to -1, 10 to -2, 3 to -3, 7 to 1, 8 to -4)

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val oct = (clean / 12) - 1
        return "${pcNames[((clean % 12) + 12) % 12]}$oct"
    }

    private data class StepRaw(
        val chordSuffix: String,
        val role: String,
        val topDownOffsets: List<Int>, // 5 concert offsets from key C4/G4
        val bassShiftDown: Boolean = false,
    )

    fun checkLowIntervalLimits(sortedAscMidis: List<Int>): List<LowIntervalLimitWarning> {
        val warnings = mutableListOf<LowIntervalLimitWarning>()
        for (i in 0 until sortedAscMidis.lastIndex) {
            val lo = sortedAscMidis[i]
            val hi = sortedAscMidis[i + 1]
            val gap = hi - lo
            val violated = when {
                gap in 1..2 && lo < 52 -> true // m2 / M2 below E3 (52)
                gap in 3..4 && lo < 48 -> true // m3 / M3 below C3 (48)
                gap in 5..6 && lo < 46 -> true // P4 / TT below Bb2 (46)
                else -> false
            }
            if (violated) {
                warnings.add(
                    LowIntervalLimitWarning(
                        lowerLabel = noteLabel(lo),
                        upperLabel = noteLabel(hi),
                        intervalSemitones = gap,
                        detail = "$gap st (${noteLabel(lo)}–${noteLabel(hi)}) falls below Low-Interval Limit",
                    ),
                )
            }
        }
        return warnings
    }

    fun buildArrangement(
        keyRootPc: Int,
        preset: SoliPhrasePreset,
        technique: SaxVoicingTechnique,
    ): BigBandSoliArrangement {
        val cleanKey = ((keyRootPc % 12) + 12) % 12
        val rawSteps = when (preset) {
            SoliPhrasePreset.SwingMaj6Scale -> listOf(
                StepRaw("6", "Lead C (^1)", listOf(12, 9, 7, 4, 0)),
                StepRaw("°7 pass", "Pass D (^2)", listOf(14, 11, 8, 5, 2)),
                StepRaw("6", "Lead E (^3)", listOf(16, 12, 9, 7, 4)),
                StepRaw("°7 pass", "Pass F (^4)", listOf(17, 14, 11, 8, 5)),
                StepRaw("6", "Lead G (^5)", listOf(19, 16, 12, 9, 7)),
            )
            SoliPhrasePreset.BluesDom9Soli -> listOf(
                StepRaw("13", "Tonic Shout", listOf(16, 14, 10, 7, 4)),
                StepRaw("9/4", "IV9 Lift", listOf(19, 17, 14, 9, 5)),
                StepRaw("♯IV°7", "Diminished Turn", listOf(18, 15, 12, 9, 6)),
                StepRaw("13", "Home Punch", listOf(16, 14, 10, 7, 4)),
            )
            SoliPhrasePreset.MinoriiVBlock -> listOf(
                StepRaw("m9 (ii)", "Guide 7th", listOf(16, 12, 9, 5, 2)),
                StepRaw("7♭9 (V)", "Altered ♯9/♭9", listOf(15, 11, 8, 5, 2)),
                StepRaw("maj9 (I)", "Warm 9th Resolve", listOf(14, 11, 7, 4, 0)),
            )
            SoliPhrasePreset.LowIntervalTrap -> listOf(
                StepRaw("Mud Trap 1", "Too-low 2nd", listOf(2, 0, -2, -5, -7), bassShiftDown = true),
                StepRaw("Mud Trap 2", "Low 3rd Clash", listOf(4, 2, -1, -5, -9), bassShiftDown = true),
                StepRaw("Mud Trap 3", "Compact Cluster", listOf(2, -1, -3, -6, -9), bassShiftDown = true),
            )
        }

        val anchorLead = if (preset == SoliPhrasePreset.LowIntervalTrap) 52 + cleanKey else 64 + cleanKey
        val steps = rawSteps.take(MAX_STEPS).mapIndexed { idx, raw ->
            val closeTopDown = raw.topDownOffsets.map { (anchorLead + it).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI) }
            val shapedDesc: List<Int> = when (technique) {
                SaxVoicingTechnique.FourWayClose -> listOf(
                    closeTopDown[0],
                    closeTopDown[1],
                    closeTopDown[2],
                    closeTopDown[3],
                    (closeTopDown[0] - 12).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI), // Bari doubles lead 8ve below
                )
                SaxVoicingTechnique.Drop2Soli -> listOf(
                    closeTopDown[0],
                    closeTopDown[2],
                    closeTopDown[3],
                    (closeTopDown[1] - 12).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI),
                    (closeTopDown[4] - 7).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI),
                )
                SaxVoicingTechnique.Drop2And4Soli -> listOf(
                    closeTopDown[0],
                    closeTopDown[2],
                    closeTopDown[4],
                    (closeTopDown[1] - 12).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI),
                    (closeTopDown[3] - 12).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI),
                )
                SaxVoicingTechnique.DoubleLead5Sax -> closeTopDown
                SaxVoicingTechnique.DiminishedPassingSoli -> listOf(
                    closeTopDown[0],
                    closeTopDown[1],
                    closeTopDown[2],
                    closeTopDown[3],
                    (closeTopDown[4] - 12).coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI),
                )
            }

            // Guarantee Low-Interval Trap genuinely triggers LIL regardless of selected technique
            val finalDesc = if (preset == SoliPhrasePreset.LowIntervalTrap) {
                val base = 46 + idx
                listOf(base + 8, base + 5, base + 3, base + 1, base - 2).map { it.coerceIn(MIN_SAX_MIDI, MAX_SAX_MIDI) }
            } else {
                shapedDesc.sortedDescending()
            }

            val chairMeta = listOf(
                "Alto 1" to "Written +M6 (E♭)",
                "Alto 2" to "Written +M6 (E♭)",
                "Tenor 1" to "Written +M9 (B♭)",
                "Tenor 2" to "Written +M9 (B♭)",
                "Baritone" to "Written +M13 (E♭)",
            )
            val chairs = chairMeta.mapIndexed { cIdx, (cName, hint) ->
                val pitch = finalDesc[cIdx]
                SaxChairNote(cName, pitch, noteLabel(pitch), hint)
            }
            val ascMidis = finalDesc.sorted().distinct()
            val warnings = checkLowIntervalLimits(ascMidis)

            BigBandSoliStep(
                stepIndex = idx,
                chordSymbol = "${pcNames[cleanKey]}${raw.chordSuffix}",
                melodyRole = raw.role,
                chairs = chairs,
                concertMidis = ascMidis,
                lilWarnings = warnings,
            )
        }

        val totalWarnings = steps.sumOf { it.lilWarnings.size }
        val clean = totalWarnings == 0
        val summary = if (clean) {
            "Clean 5-horn spacing: every adjacent tenor/bari interval respects acoustic Low-Interval Limits."
        } else {
            "$totalWarnings Low-Interval Limit warning(s) detected: lower close 2nds/3rds muddily clash below C3/E3."
        }

        return BigBandSoliArrangement(
            keyLabel = "${pcNames[cleanKey]} Major",
            rootPc = cleanKey,
            preset = preset,
            technique = technique,
            steps = steps,
            totalLilWarnings = totalWarnings,
            cleanSpacing = clean,
            summaryNote = summary,
        )
    }

    fun exportMidi(arrangement: BigBandSoliArrangement): ByteArray {
        return StandardMidiWriter.encodeChordsToMidi(
            chords = arrangement.steps.map { it.concertMidis },
            bpm = 132,
            beatsPerChord = 1,
            velocity = 92,
            trackName = "SaxSoli ${arrangement.technique.shortLabel}",
        )
    }

    fun exportMusicXml(arrangement: BigBandSoliArrangement): String {
        val fifths = fifthsForPc[arrangement.rootPc] ?: 0
        val flats = arrangement.rootPc in setOf(5, 10, 3, 8)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = arrangement.steps.map { it.concertMidis },
            title = "Big-Band Sax Soli (${arrangement.keyLabel})",
            bpm = 132,
            keyFifths = fifths,
            preferFlats = flats,
        )
    }

    val quizQuestions: List<BigBandQuizQuestion> = listOf(
        BigBandQuizQuestion(
            id = "bb_q1",
            prompt = "In classic 4-Way Close 5-saxophone writing (A1, A2, T1, T2, Bari), what note does the Baritone Saxophone typically play?",
            options = listOf(
                "Doubles the Lead Alto (Alto 1) melody an exact octave lower for focused punchy brilliance",
                "Plays strictly an unrelated bass pedal an augmented 4th away",
                "Plays three octaves above Alto 1",
                "Always doubles the ♯11 tritone only",
            ),
            correctIndex = 0,
            explanation = "Doubling Lead Alto an octave lower in Baritone creates the iconic silky, unified Sammy Nestico / Glenn Miller soli sheen.",
        ),
        BigBandQuizQuestion(
            id = "bb_q2",
            prompt = "Why do arrangers apply the Low-Interval Limit (e.g., keeping close 3rds above C3 and close 2nds above E3 in Tenor 2 / Bari)?",
            options = listOf(
                "Closely spaced low pitches produce harsh overtone beating inside critical frequency bands, causing muddy rumble",
                "Low-register intervals play twice as fast in tempo",
                "Saxophones physically cannot finger intervals below C4",
                "Dropping low intervals raises concert A4 pitch automatically",
            ),
            correctIndex = 0,
            explanation = "Low harmonic partials collide within the ear's critical bandwidth when 2nds or 3rds sit too low—Drop-2 and Drop-2+4 cure muddiness.",
        ),
        BigBandQuizQuestion(
            id = "bb_q3",
            prompt = "How is a Drop-2+4 voicing constructed downward from a tight 4-Way Close stack [Voice 1, Voice 2, Voice 3, Voice 4]?",
            options = listOf(
                "Voices #2 and #4 from the top are both dropped down one octave, leaving wide open symphonic warmth",
                "All four voices shift upward two octaves",
                "Only Voice #1 drops three octaves",
                "Voices #2 and #3 swap pitches at unison",
            ),
            correctIndex = 0,
            explanation = "Dropping the 2nd and 4th voices an octave opens both upper and lower spans cleanly above any Low-Interval Limit floor.",
        ),
        BigBandQuizQuestion(
            id = "bb_q4",
            prompt = "When harmonizing fast passing scale notes inside a major 6th–diminished sax soli, which chord harmonizes non-chord passing degrees (^2, ^4, ♭^6, ^7)?",
            options = listOf(
                "Chromatic Diminished-7th (#I°7 / VII°7) voicings alternating seamlessly with tonic I6 blocks",
                "Static root-position Neapolitan triads",
                "Whole-tone open fourths only",
                "Silent rests on every passing eighth note",
            ),
            correctIndex = 0,
            explanation = "Barry Harris / Duke Ellington 6th–diminished harmony locks all 8 scale steps cleanly onto alternating 6th and diminished chords.",
        ),
        BigBandQuizQuestion(
            id = "bb_q5",
            prompt = "In concert-to-written transposition for Alto 1 (E♭) and Tenor 1 (B♭) playing a Big-Band chart, how much higher are written parts than concert pitch?",
            options = listOf(
                "Alto +M6 (+9 st) up; Tenor +M9 (+14 st) up (octave + major 2nd)",
                "Alto -P5 down; Tenor -m3 down",
                "Both read strictly at concert unison",
                "Alto sounds +2 octaves; Tenor sounds +1 octave",
            ),
            correctIndex = 0,
            explanation = "Alto Sax reads a Major 6th higher than concert, Tenor reads a Major 9th higher, and Bari reads a Major 13th (+21 st) higher.",
        ),
        BigBandQuizQuestion(
            id = "bb_q6",
            prompt = "When an arranger encounters a Minor 2nd rub between Tenor 2 and Baritone down around E2–F2, what immediate fix solves the mud?",
            options = listOf(
                "Convert the block into Drop-2+4 or transpose the horn stack up an octave so low close rubs stay well above LIL floors",
                "Add distortion gain to all five reeds",
                "Drop Alto 1 down into Bari register",
                "Remove all chord 3rds and 7ths from the entire arrangement",
            ),
            correctIndex = 0,
            explanation = "Opening the lower spacing via Drop-2 / Drop-2+4 or lifting register immediately restores transparent horn blend.",
        ),
    )
}
