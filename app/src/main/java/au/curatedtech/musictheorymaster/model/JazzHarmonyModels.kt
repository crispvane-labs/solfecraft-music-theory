package au.curatedtech.musictheorymaster.model

enum class JazzKeyCenter(
    val label: String,
    val shortName: String,
    val tonicMidi: Int,
    val preferFlats: Boolean,
) {
    C("C Major", "C", 60, false),
    F("F Major", "F", 53, true),
    Bb("B♭ Major", "B♭", 58, true),
    Eb("E♭ Major", "E♭", 63, true),
    G("G Major", "G", 55, false),
    Ab("A♭ Major", "A♭", 56, true),
}

enum class JazzVoicingDensity(val label: String) {
    Shell37("Shell (1–3–7)"),
    RootlessA("Rootless (3–9)"),
    FullRich("Full (1–3–7–9)"),
}

enum class JazzProgressionStyle(
    val label: String,
    val summary: String,
) {
    StandardTwoFiveOne(
        label = "ii7 – V7 – Imaj7",
        summary = "Diatonic guide-tone resolution: the 7th of ii7 steps down a half-step to the 3rd of V7, then the 7th of V7 resolves to the 3rd of Imaj7.",
    ),
    TritoneSub(
        label = "ii7 – ♭II7 – Imaj7",
        summary = "Tritone substitution replaces V7 with ♭II7, sharing the exact same 3rd & 7th guide-tone tritone while creating chromatic bass descent (ii → ♭II → I).",
    ),
    MinorTwoFiveOne(
        label = "iiø7 – V7alt – im9",
        summary = "Minor turnaround pairing half-diminished iiø7, altered dominant V7(♭9/♭13), and tonic minor-9th.",
    ),
    ModalBackdoor(
        label = "IVmaj7 – ♭VII7 – Imaj7",
        summary = "Backdoor dominant resolution stepping up a whole tone from ♭VII7 into tonic major.",
    ),
}

data class JazzChordStep(
    val symbol: String,
    val roman: String,
    val rootMidi: Int,
    val guideThirdMidi: Int,
    val guideSeventhMidi: Int,
    val chordScaleName: String,
    val shellMidis: List<Int>,
    val rootlessMidis: List<Int>,
    val fullMidis: List<Int>,
) {
    fun midisFor(density: JazzVoicingDensity): List<Int> =
        when (density) {
            JazzVoicingDensity.Shell37 -> shellMidis
            JazzVoicingDensity.RootlessA -> rootlessMidis
            JazzVoicingDensity.FullRich -> fullMidis
        }
}

data class JazzQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val previewChords: List<List<Int>>,
)

object JazzHarmonyEngine {

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")
    private val miniKeybedIds = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private fun rootLabel(midi: Int, preferFlats: Boolean): String {
        val pc = ((midi % 12) + 12) % 12
        return if (preferFlats) flatNames[pc] else sharpNames[pc]
    }

    private fun normalizeBassRoot(midi: Int): Int {
        var r = midi
        while (r < 45) r += 12
        while (r > 56) r -= 12
        return r
    }

    private fun buildChordStep(
        rootMidi: Int,
        thirdOffset: Int,
        fifthOffset: Int,
        seventhOffset: Int,
        ninthOffset: Int,
        suffix: String,
        roman: String,
        chordScaleName: String,
        preferFlats: Boolean,
    ): JazzChordStep {
        val root = normalizeBassRoot(rootMidi)
        val third = (root + thirdOffset).coerceIn(44, 84)
        val fifth = (root + fifthOffset).coerceIn(44, 84)
        val seventh = (root + seventhOffset).coerceIn(44, 84)
        val ninth = (root + ninthOffset).coerceIn(44, 84)
        val symbol = "${rootLabel(root, preferFlats)}$suffix"
        return JazzChordStep(
            symbol = symbol,
            roman = roman,
            rootMidi = root,
            guideThirdMidi = third,
            guideSeventhMidi = seventh,
            chordScaleName = chordScaleName,
            shellMidis = listOf(root, third, seventh).distinct().sorted(),
            rootlessMidis = listOf(third, fifth, seventh, ninth).distinct().sorted(),
            fullMidis = listOf(root, third, seventh, ninth).distinct().sorted(),
        )
    }

    fun buildProgression(
        key: JazzKeyCenter,
        style: JazzProgressionStyle,
    ): List<JazzChordStep> {
        val tonic = normalizeBassRoot(key.tonicMidi)
        val iiRoot = tonic + 2
        val ivRoot = tonic + 5
        val vRoot = tonic + 7
        val b2Root = tonic + 1
        val b7Root = tonic + 10

        return when (style) {
            JazzProgressionStyle.StandardTwoFiveOne -> listOf(
                buildChordStep(iiRoot, 3, 7, 10, 14, "m7", "ii7", "Dorian", key.preferFlats),
                buildChordStep(vRoot, 4, 7, 10, 14, "7", "V7", "Mixolydian", key.preferFlats),
                buildChordStep(tonic, 4, 7, 11, 14, "maj7", "Imaj7", "Ionian / Lydian", key.preferFlats),
            )
            JazzProgressionStyle.TritoneSub -> listOf(
                buildChordStep(iiRoot, 3, 7, 10, 14, "m7", "ii7", "Dorian", key.preferFlats),
                buildChordStep(b2Root, 4, 7, 10, 14, "7", "♭II7", "Lydian Dominant", preferFlats = true),
                buildChordStep(tonic, 4, 7, 11, 14, "maj7", "Imaj7", "Ionian / Lydian", key.preferFlats),
            )
            JazzProgressionStyle.MinorTwoFiveOne -> listOf(
                buildChordStep(iiRoot, 3, 6, 10, 14, "ø7", "iiø7", "Locrian ♮2", key.preferFlats),
                buildChordStep(vRoot, 4, 8, 10, 13, "7alt", "V7alt", "Altered (Super Locrian)", key.preferFlats),
                buildChordStep(tonic, 3, 7, 10, 14, "m9", "im9", "Dorian / Aeolian", key.preferFlats),
            )
            JazzProgressionStyle.ModalBackdoor -> listOf(
                buildChordStep(ivRoot, 4, 7, 11, 14, "maj7", "IVmaj7", "Lydian", key.preferFlats),
                buildChordStep(b7Root, 4, 7, 10, 14, "7", "♭VII7", "Lydian Dominant", preferFlats = true),
                buildChordStep(tonic, 4, 7, 11, 14, "maj7", "Imaj7", "Ionian", key.preferFlats),
            )
        }
    }

    fun miniKeybedId(midi: Int): String {
        val pc = ((midi % 12) + 12) % 12
        return miniKeybedIds[pc]
    }

    fun miniKeybedPitchClasses(midis: List<Int>): Set<String> =
        midis.map { miniKeybedId(it) }.toSet()

    val quizQuestions: List<JazzQuizQuestion> = listOf(
        JazzQuizQuestion(
            id = "jq_tritone_sub_shared",
            prompt = "Why can D♭7 seamlessly substitute for G7 in a C Major ii–V–I progression?",
            options = listOf(
                "Both share B and F as their active 3rd and 7th guide-tone tritone",
                "Both chords have identical roots and fifths",
                "D♭7 contains only natural white-key pitches",
                "G7 has a minor 3rd that matches D♭7",
            ),
            correctIndex = 0,
            explanation = "G7's 3rd (B) and 7th (F) swap roles to become D♭7's 7th (C♭/B) and 3rd (F), preserving the exact dominant tritone.",
            previewChords = listOf(listOf(55, 59, 65), listOf(49, 53, 59), listOf(48, 52, 59)),
        ),
        JazzQuizQuestion(
            id = "jq_shell_tones",
            prompt = "Which three chord tones form a quintessential jazz piano shell voicing?",
            options = listOf(
                "Root, 3rd, and 7th (omitting the 5th)",
                "Root, 5th, and octave",
                "Root, 2nd, and 5th",
                "3rd, 5th, and 11th without a 7th",
            ),
            correctIndex = 0,
            explanation = "The 3rd defines major/minor quality and the 7th defines seventh flavor; omitting the pure fifth frees voices for clean voice leading.",
            previewChords = listOf(listOf(50, 53, 60), listOf(55, 59, 65), listOf(48, 52, 59)),
        ),
        JazzQuizQuestion(
            id = "jq_ii_chord_scale",
            prompt = "Over Dm7 functioning as ii7 in C Major, which chord-scale matches all diatonic tensions (♮9, ♮11, ♮13)?",
            options = listOf("D Dorian", "D Phrygian", "D Harmonic Minor", "D Lydian"),
            correctIndex = 0,
            explanation = "The ii chord of a major key aligns with the 2nd mode of the major scale — Dorian (containing a natural 6th/13th).",
            previewChords = listOf(listOf(50, 53, 57, 60, 64)),
        ),
        JazzQuizQuestion(
            id = "jq_backdoor_dominant",
            prompt = "Which non-diatonic dominant substitution approaches Imaj7 from a whole step below in a 'backdoor' cadence?",
            options = listOf("♭VII7 → Imaj7", "♯IVø7 → Imaj7", "iii7 → Imaj7", "VI7 → Imaj7"),
            correctIndex = 0,
            explanation = "The backdoor turnaround moves IVmaj7 → ♭VII7 → Imaj7 (e.g., Fmaj7 → B♭7 → Cmaj7), sharing minor plagal ♭6 voice leading.",
            previewChords = listOf(listOf(53, 57, 64), listOf(58, 62, 68), listOf(48, 52, 59)),
        ),
        JazzQuizQuestion(
            id = "jq_guide_tone_move",
            prompt = "When Dm7 resolves to G7 in C Major, how does the 7th of Dm7 (C) move to the 3rd of G7 (B)?",
            options = listOf(
                "Smoothly down by a half-step (C → B)",
                "Up by a perfect fourth (C → F)",
                "Down by a major third (C → A♭)",
                "It leaps up a tritone (C → F♯)",
            ),
            correctIndex = 0,
            explanation = "In cycle-of-fifths progressions, the 7th of each chord resolves down by step (semitone or whole tone) to the 3rd of the next chord.",
            previewChords = listOf(listOf(50, 53, 60), listOf(55, 59, 65)),
        ),
        JazzQuizQuestion(
            id = "jq_minor_ii_scale",
            prompt = "Which chord-scale provides the cleanest consonant 9th over a half-diminished iiø7 chord in minor ii–V–i?",
            options = listOf(
                "Locrian ♮2 (6th mode of melodic minor)",
                "Major Ionian",
                "Mixolydian ♭6",
                "Whole-Tone scale",
            ),
            correctIndex = 0,
            explanation = "Locrian ♮2 raises the ♭2 to a natural 2/9, softening the clash above the minor-7♭5 chord.",
            previewChords = listOf(listOf(50, 53, 56, 60, 64)),
        ),
        JazzQuizQuestion(
            id = "jq_altered_scale",
            prompt = "An altered dominant chord (G7alt) stacks altered 5ths and 9ths (♭9, ♯9, ♭5/♯11, ♭13). Which parent scale produces all of these?",
            options = listOf(
                "A♭ Melodic Minor (7th mode / Super Locrian)",
                "C Harmonic Major",
                "G Pentatonic Major",
                "D Dorian",
            ),
            correctIndex = 0,
            explanation = "The 7th mode of Melodic Minor ascending from a half step above the dominant root yields the root, ♭9, ♯9, 3, ♭5, ♭13, and ♭7.",
            previewChords = listOf(listOf(55, 59, 63, 65, 68), listOf(48, 51, 58, 62)),
        ),
        JazzQuizQuestion(
            id = "jq_rootless_evans",
            prompt = "In left-hand 'Rootless Type A/B' Bill Evans piano voicings, which voice takes the role of adding warmth without muddying the bass player?",
            options = listOf(
                "Omitting the root and doubling the 9th (3–5–7–9 or 7–9–3–5)",
                "Playing only the root in octaves in both hands",
                "Replacing the 3rd and 7th with sustained 4ths and 11ths",
                "Playing the chord three octaves below middle C",
            ),
            correctIndex = 0,
            explanation = "Leaving the root to the upright bass allows the pianist's left hand to stack 3rd, 5th, 7th, and color tensions (9th/13th) right in middle C register.",
            previewChords = listOf(listOf(53, 57, 60, 64), listOf(59, 62, 65, 69), listOf(52, 55, 59, 62)),
        ),
    )
}
