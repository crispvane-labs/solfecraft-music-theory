package au.curatedtech.musictheorymaster.model

enum class FingeringPatternKind(
    val id: String,
    val chipLabel: String,
    val titleSuffix: String,
    val intervals: List<Int>,
) {
    MajorScale("maj_scale", "Pattern: Major", "Major Scale", listOf(0, 2, 4, 5, 7, 9, 11, 12)),
    HarmonicMinor("harm_min", "Pattern: Harm. Min", "Harmonic Minor", listOf(0, 2, 3, 5, 7, 8, 11, 12)),
    MelodicMinor("mel_min", "Pattern: Mel. Min", "Melodic Minor (Asc.)", listOf(0, 2, 3, 5, 7, 9, 11, 12)),
    MajorArpeggio("maj_arp", "Pattern: Maj Arp", "Major Arpeggio", listOf(0, 4, 7, 12)),
    MinorArpeggio("min_arp", "Pattern: Min Arp", "Minor Arpeggio", listOf(0, 3, 7, 12)),
}

enum class FingeringHandMode(val chipLabel: String) {
    BothHands("Hand: Both"),
    RightHand("Hand: RH"),
    LeftHand("Hand: LH"),
}

data class PianoFingeringSpec(
    val keyLabel: String,
    val rootPc: Int,
    val patternKind: FingeringPatternKind,
    val noteMidis: List<Int>,
    val noteNames: List<String>,
    val rhFingers: List<Int>,
    val lhFingers: List<Int>,
    val rhPivotIndices: Set<Int>,
    val lhPivotIndices: Set<Int>,
    val pedagogicalTip: String,
)

data class PianoFingeringQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val rootPc: Int,
    val pattern: FingeringPatternKind,
)

object PianoFingeringEngine {

    val keyOrder: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "G" to 7,
        "D" to 2,
        "A" to 9,
        "E" to 4,
        "B" to 11,
        "F♯" to 6,
        "D♭" to 1,
        "A♭" to 8,
        "E♭" to 3,
        "B♭" to 10,
        "F" to 5,
    )

    private val pcNamesSharp = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val pcNamesFlat = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    fun buildSpec(
        rootPc: Int,
        patternKind: FingeringPatternKind,
    ): PianoFingeringSpec {
        val cleanPc = ((rootPc % 12) + 12) % 12
        val baseMidi = if (cleanPc >= 8) 48 + cleanPc else 60 + cleanPc
        val midis = patternKind.intervals.map { (baseMidi + it).coerceIn(48, 84) }
        val useFlats = cleanPc in setOf(5, 10, 3, 8, 1)
        val table = if (useFlats) pcNamesFlat else pcNamesSharp
        val names = midis.map { m -> table[((m % 12) + 12) % 12] }
        val keyTitle = keyOrder.firstOrNull { it.second == cleanPc }?.first ?: table[cleanPc]

        val (rh, lh, tip) = when (patternKind) {
            FingeringPatternKind.MajorScale -> majorScaleFingering(cleanPc)
            FingeringPatternKind.HarmonicMinor,
            FingeringPatternKind.MelodicMinor -> minorScaleFingering(cleanPc)
            FingeringPatternKind.MajorArpeggio -> majorArpeggioFingering(cleanPc)
            FingeringPatternKind.MinorArpeggio -> minorArpeggioFingering(cleanPc)
        }

        val rhPivots = buildSet {
            for (i in 1 until rh.size) {
                if (rh[i] == 1 && rh[i - 1] in 3..4) add(i)
            }
        }
        val lhPivots = buildSet {
            for (i in 1 until lh.size) {
                if (lh[i] in 3..4 && lh[i - 1] == 1) add(i)
            }
        }

        return PianoFingeringSpec(
            keyLabel = keyTitle,
            rootPc = cleanPc,
            patternKind = patternKind,
            noteMidis = midis,
            noteNames = names,
            rhFingers = rh,
            lhFingers = lh,
            rhPivotIndices = rhPivots,
            lhPivotIndices = lhPivots,
            pedagogicalTip = tip,
        )
    }

    fun auditionMidis(spec: PianoFingeringSpec): List<Int> {
        val up = spec.noteMidis
        val down = spec.noteMidis.dropLast(1).reversed()
        return (up + down).take(15)
    }

    private fun majorScaleFingering(pc: Int): Triple<List<Int>, List<Int>, String> = when (pc) {
        5 -> Triple(
            listOf(1, 2, 3, 4, 1, 2, 3, 4),
            listOf(5, 4, 3, 2, 1, 3, 2, 1),
            "F Major avoids putting the short RH thumb on B♭ by passing thumb under 4 onto C!",
        )
        11 -> Triple(
            listOf(1, 2, 3, 1, 2, 3, 4, 5),
            listOf(4, 3, 2, 1, 4, 3, 2, 1),
            "B Major starts LH on 4 so fingers 4-3-2 fall naturally across every black-key group.",
        )
        6 -> Triple(
            listOf(2, 3, 4, 1, 2, 3, 1, 2),
            listOf(4, 3, 2, 1, 3, 2, 1, 4),
            "F♯ Major lands RH and LH thumbs strictly on white keys B and E♯ (F) while long fingers stay over black keys.",
        )
        1 -> Triple(
            listOf(2, 3, 1, 2, 3, 4, 1, 2),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "D♭ Major groups D♭–E♭ (2–3) and G♭–A♭–B♭ (2–3–4) smoothly with RH thumbs anchored on F and C.",
        )
        8 -> Triple(
            listOf(3, 4, 1, 2, 3, 1, 2, 3),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "A♭ Major pivots RH thumb under onto C and F so long fingers stay poised on black keys.",
        )
        3 -> Triple(
            listOf(3, 1, 2, 3, 4, 1, 2, 3),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "E♭ Major starts RH on 3 with thumb pivots cleanly on F and C.",
        )
        10 -> Triple(
            listOf(4, 1, 2, 3, 1, 2, 3, 4),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "B♭ Major puts RH 4 (or 2 on entry) above the thumb pivot on C, keeping 3rd on E♭ and 4th on B♭.",
        )
        else -> Triple(
            listOf(1, 2, 3, 1, 2, 3, 4, 5),
            listOf(5, 4, 3, 2, 1, 3, 2, 1),
            "Standard C-group symmetry: RH crosses thumb under 3 on scale degree 4; LH crosses 3 over 1 on degree 6.",
        )
    }

    private fun minorScaleFingering(pc: Int): Triple<List<Int>, List<Int>, String> = when (pc) {
        11 -> Triple(
            listOf(1, 2, 3, 1, 2, 3, 4, 5),
            listOf(4, 3, 2, 1, 4, 3, 2, 1),
            "B Minor mirrors B Major in LH (4-3-2-1-4-3-2-1) to keep the thumb off low black keys.",
        )
        6 -> Triple(
            listOf(2, 3, 1, 2, 3, 4, 1, 2),
            listOf(4, 3, 2, 1, 3, 2, 1, 4),
            "F♯ Harmonic/Melodic Minor shifts RH thumb onto A and E♯ for smooth upper-tetrachord legato.",
        )
        1 -> Triple(
            listOf(3, 4, 1, 2, 3, 1, 2, 3),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "C♯ Minor lands thumbs onto white keys E and B♯/A cleanly without wrist twist.",
        )
        8 -> Triple(
            listOf(3, 4, 1, 2, 3, 1, 2, 3),
            listOf(3, 2, 1, 4, 3, 2, 1, 3),
            "G♯ Minor anchors RH thumbs cleanly on B and F×/E while black keys fall under 2-3-4.",
        )
        3 -> Triple(
            listOf(3, 1, 2, 3, 4, 1, 2, 3),
            listOf(2, 1, 4, 3, 2, 1, 3, 2),
            "E♭ Minor puts RH thumb on F and C♭/B cleanly across the augmented 2nd leap.",
        )
        10 -> Triple(
            listOf(4, 1, 2, 3, 1, 2, 3, 4),
            listOf(2, 1, 3, 2, 1, 4, 3, 2),
            "B♭ Minor centers LH thumb cleanly onto white keys C and F while 4 crosses neatly onto B♭.",
        )
        else -> Triple(
            listOf(1, 2, 3, 1, 2, 3, 4, 5),
            listOf(5, 4, 3, 2, 1, 3, 2, 1),
            "C, G, D, A, E, and F minor scales share standard 1-2-3-1-2-3-4-5 / 5-4-3-2-1-3-2-1 symmetry.",
        )
    }

    private fun majorArpeggioFingering(pc: Int): Triple<List<Int>, List<Int>, String> = when (pc) {
        1, 3, 8 -> Triple(
            listOf(2, 1, 2, 4),
            listOf(2, 1, 4, 2),
            "Black–White–Black triads (D♭, E♭, A♭ Major) tuck both thumbs cleanly onto the white-key 3rd!",
        )
        10 -> Triple(
            listOf(4, 1, 2, 4),
            listOf(3, 2, 1, 3),
            "B♭ Major arpeggio keeps the hand rounded by pivoting RH thumb onto D immediately from B♭.",
        )
        11, 6 -> Triple(
            listOf(1, 2, 3, 5),
            listOf(5, 3, 2, 1),
            "Use compact 1-2-3-5 / 5-3-2-1 shapes keeping forearm rotation relaxed across the chord.",
        )
        else -> Triple(
            listOf(1, 2, 3, 5),
            listOf(5, 4, 2, 1),
            "Classic 1-2-3-5 RH and 5-4-2-1 LH spacing avoids stretching across root-to-3rd.",
        )
    }

    private fun minorArpeggioFingering(pc: Int): Triple<List<Int>, List<Int>, String> = when (pc) {
        1, 6, 8 -> Triple(
            listOf(2, 1, 2, 4),
            listOf(2, 1, 4, 2),
            "C♯, F♯, and G♯ minor arpeggios all share a white-key 3rd (E, A, B), ideal for thumb landing.",
        )
        3, 10 -> Triple(
            listOf(1, 2, 3, 5),
            listOf(5, 3, 2, 1),
            "All-black E♭ minor and black-heavy B♭ minor align evenly with 1-2-3-5 and 5-3-2-1.",
        )
        else -> Triple(
            listOf(1, 2, 3, 5),
            listOf(5, 4, 2, 1),
            "Keep wrist supple and rotate toward finger 5 cleanly through the minor 3rd + major 3rd span.",
        )
    }

    val quizQuestions: List<PianoFingeringQuizQuestion> = listOf(
        PianoFingeringQuizQuestion(
            id = "pf_q1",
            prompt = "Why does F Major ascending in the right hand use 1–2–3–4–1–2–3–4 instead of 1–2–3–1?",
            options = listOf(
                "Putting the short thumb on B♭ breaks hand alignment; 4 on B♭ lets thumb pass cleanly to C",
                "F Major has six sharps that require double thumb pivots",
                "It skips the fifth finger so C can be played twice",
                "Piano standards forbid using thumb on note C",
            ),
            correctIndex = 0,
            explanation = "In F Major, step 4 is black key B♭ — finger 4 plays B♭ while the thumb glides under to white key C.",
            rootPc = 5,
            pattern = FingeringPatternKind.MajorScale,
        ),
        PianoFingeringQuizQuestion(
            id = "pf_q2",
            prompt = "Which starting finger does standard B Major Left Hand use ascending?",
            options = listOf("4 (then 3–2–1–4–3–2–1)", "5 (5–4–3–2–1–3–2–1)", "1 (1–2–3–4–5)", "2 (2–1–2–1)"),
            correctIndex = 0,
            explanation = "Starting LH on 4 avoids playing 5 then crossing awkwardly over black keys C♯–D♯.",
            rootPc = 11,
            pattern = FingeringPatternKind.MajorScale,
        ),
        PianoFingeringQuizQuestion(
            id = "pf_q3",
            prompt = "In D♭, E♭, and A♭ Major arpeggios, which chord tone lands under the thumb for both hands?",
            options = listOf("The white-key Major 3rd (F, G, or C)", "The black-key Root", "The Octave", "The Augmented 4th"),
            correctIndex = 0,
            explanation = "Placing the thumb on the sole white key (the Major 3rd) keeps long fingers perched naturally over the black keys.",
            rootPc = 3,
            pattern = FingeringPatternKind.MajorArpeggio,
        ),
    )
}
