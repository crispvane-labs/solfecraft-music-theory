package au.curatedtech.musictheorymaster.model

enum class SeventhChordInversion(
    val id: String,
    val figureShort: String,
    val label: String,
    val bassToneTag: String,
    val rubLocationHint: String,
) {
    Root7(
        id = "inv_7",
        figureShort = "7 (Root)",
        label = "Root Position (7)",
        bassToneTag = "Root in bass",
        rubLocationHint = "Even stacked 3rds cleanly spaced with zero internal 2nd rub.",
    ),
    First65(
        id = "inv_65",
        figureShort = "6/5 (1st)",
        label = "1st Inversion (6/5)",
        bassToneTag = "3rd in bass",
        rubLocationHint = "Signature m2/M2 rub glows near the TOP between the 7th and Root above!",
    ),
    Second43(
        id = "inv_43",
        figureShort = "4/3 (2nd)",
        label = "2nd Inversion (4/3)",
        bassToneTag = "5th in bass",
        rubLocationHint = "Signature m2/M2 rub sits snugly right in the MIDDLE voices (7th → Root).",
    ),
    Third42(
        id = "inv_42",
        figureShort = "4/2 (3rd)",
        label = "3rd Inversion (4/2)",
        bassToneTag = "7th in bass",
        rubLocationHint = "Unmistakable m2/M2 pinch sits right at the BOTTOM between bass 7th and Root!",
    ),
}

enum class SeventhEarQuality(
    val id: String,
    val symbolSuffix: String,
    val label: String,
    val intervals: List<Int>, // [0, 3rd, 5th, 7th]
) {
    Major7("maj7", "maj7", "Major 7th", listOf(0, 4, 7, 11)),
    Dominant7("dom7", "7", "Dominant 7th", listOf(0, 4, 7, 10)),
    Minor7("min7", "m7", "Minor 7th", listOf(0, 3, 7, 10)),
    HalfDim7("hdim7", "ø7", "Half-Diminished ø7", listOf(0, 3, 6, 10)),
}

data class SeventhInversionChallenge(
    val round: Int,
    val rootPc: Int,
    val rootName: String,
    val quality: SeventhEarQuality,
    val inversion: SeventhChordInversion,
    val chordSymbolWithBass: String,
    val chordMidis: List<Int>,
    val bassNoteMidi: Int,
    val noteLabels: List<String>,
)

data class SeventhInversionQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin 7th-Chord Inversion (`7`, `6/5`, `4/3`, `4/2`) & Figured-Bass Blind Ear Trainer.
 * Bounds generated pitches strictly within `MIDI 45..81`.
 */
object SeventhInversionEarEngine {

    const val MIN_MIDI = 45
    const val MAX_MIDI = 81

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private val rootPool = listOf(0, 2, 4, 5, 7, 9, 10, 3, 8, 1)

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String =
        if (preferFlats) flatNames[normalizePc(pc)] else sharpNames[normalizePc(pc)]

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    fun buildVoicingMidis(
        rootPc: Int,
        quality: SeventhEarQuality,
        inversion: SeventhChordInversion,
    ): List<Int> {
        val cleanRoot = normalizePc(rootPc)
        val base = 48 + (cleanRoot % 12).let { if (it < 4) it + 12 else it } // E3..E♭4 anchor matching exact cleanRoot pitch class
        val raw = quality.intervals.map { base + it }
        val rotated = when (inversion) {
            SeventhChordInversion.Root7 -> raw
            SeventhChordInversion.First65 -> listOf(raw[1], raw[2], raw[3], raw[0] + 12)
            SeventhChordInversion.Second43 -> listOf(raw[2], raw[3], raw[0] + 12, raw[1] + 12)
            SeventhChordInversion.Third42 -> listOf(raw[3], raw[0] + 12, raw[1] + 12, raw[2] + 12)
        }
        var shifted = rotated
        while ((shifted.maxOrNull() ?: 81) > MAX_MIDI) {
            shifted = shifted.map { it - 12 }
        }
        while ((shifted.minOrNull() ?: 45) < MIN_MIDI) {
            shifted = shifted.map { it + 12 }
        }
        return shifted.map { it.coerceIn(MIN_MIDI, MAX_MIDI) }
    }

    fun buildChallenge(round: Int): SeventhInversionChallenge {
        val safeRound = round.coerceAtLeast(0)
        val qualities = SeventhEarQuality.entries
        val inversions = SeventhChordInversion.entries
        val rootPc = rootPool[(safeRound * 3 + 1) % rootPool.size]
        val quality = qualities[(safeRound * 5 + 2) % qualities.size]
        val inversion = inversions[(safeRound * 3 + 1) % inversions.size]
        val preferFlats = rootPc in setOf(1, 3, 5, 8, 10)
        val midis = buildVoicingMidis(rootPc, quality, inversion)
        val rootName = pitchName(rootPc, preferFlats)
        val bassPc = normalizePc(midis.first())
        val bassName = pitchName(bassPc, preferFlats)
        val slash = "$rootName${quality.symbolSuffix}${if (inversion == SeventhChordInversion.Root7) "" else "/$bassName"}"

        return SeventhInversionChallenge(
            round = safeRound,
            rootPc = rootPc,
            rootName = rootName,
            quality = quality,
            inversion = inversion,
            chordSymbolWithBass = slash,
            chordMidis = midis,
            bassNoteMidi = midis.first(),
            noteLabels = midis.map { noteLabel(it, preferFlats) },
        )
    }

    val quizQuestions: List<SeventhInversionQuizQuestion> = listOf(
        SeventhInversionQuizQuestion(
            prompt = "When listening to a close-position 7th chord, how does a 3rd Inversion (4/2) chord announce itself immediately by ear?",
            options = listOf(
                "The tight 2nd rub (m2 or M2) sits directly at the BOTTOM between the bass 7th and the root right above it",
                "All notes stay spaced in wide open octaves with no 2nds",
                "The 2nd interval appears only between the highest two notes",
                "The root lies in the bass",
            ),
            correctIndex = 0,
            explanation = "Placing the chordal 7th in the bass leaves the Root a 2nd above it, producing a gritty bottom cluster (`4/2`) that cries out for bass stepwise resolution down!",
        ),
        SeventhInversionQuizQuestion(
            prompt = "Which chord factor sits in the bass of a 6/5 (first inversion) seventh chord like G6/5 (B–D–F–G)?",
            options = listOf(
                "The Chord 3rd (B), creating a crisp 2nd rub between the top two voices (F and G)",
                "The Chord 5th (D)",
                "The Chord 7th (F)",
                "The Chord Root (G)",
            ),
            correctIndex = 0,
            explanation = "In 1st inversion (`6/5`), intervals above the bass 3rd are a 3rd, 5th (dim5 on V6/5), and 6th—placing the chord's 7th and Root together at the top!",
        ),
        SeventhInversionQuizQuestion(
            prompt = "Why do Baroque and Classical composers use the figured-bass numbers '4/3' for 2nd Inversion seventh chords?",
            options = listOf(
                "From the bass 5th, the chord contains a 3rd above bass (the 7th), a 4th above bass (the Root), and a 6th above bass (abbreviated 4/3)",
                "Because the chord holds only four notes lasting three beats",
                "Because all voices sing in parallel 4ths",
                "It refers to 4/3 time signature",
            ),
            correctIndex = 0,
            explanation = "Above a 5th-in-bass note (say D inside G7), F sits a 3rd up and G sits a 4th up (`4/3`)—locking that pungent 2nd rub right in the inner middle of the chord!",
        ),
        SeventhInversionQuizQuestion(
            prompt = "How does a V4/2 chord (dominant 7th in 3rd inversion, e.g. G7/F) typically resolve in tonal voice leading?",
            options = listOf(
                "The bass 7th steps DOWN by step onto the 3rd of I6 (e.g., G7/F → C/E)",
                "The bass leaps up an augmented 5th",
                "It remains frozen indefinitely on tonic root",
                "It resolves directly onto vii°/vi only",
            ),
            correctIndex = 0,
            explanation = "Because chordal 7ths resolve downward by step, having the 7th in the bass forces V4/2 seamlessly into first-inversion I6 (`G7/F → C/E`)!",
        ),
        SeventhInversionQuizQuestion(
            prompt = "Compare Root-Position (7) vs 1st Inversion (6/5) in Major 7th chords: why does Maj6/5 sound noticeably brighter and tangier at the top?",
            options = listOf(
                "Bringing the Root up above the Major 7th forms a shimmering minor 2nd (B–C) right under the melody/soprano",
                "It lowers the chord's 3rd by two octaves",
                "It deletes the 5th and adds a tritone",
                "Major 7th chords cannot invert",
            ),
            correctIndex = 0,
            explanation = "In close position, Cmaj7/E (`E–G–B–C`) places the B→C half-step clash cleanly at the top two voices, creating unmistakable radiant shimmer!",
        ),
        SeventhInversionQuizQuestion(
            prompt = "Why is 4/2 (3rd inversion) shorthand for full figured-bass intervals 6/4/2?",
            options = listOf(
                "The 2nd above bass (Root) and 4th above bass (3rd) distinguish it from root triads and 6/5 chords effortlessly without writing the 6",
                "Only two strings play at a time",
                "It eliminates the 6th completely from the harmony",
                "Because the chord omits the root",
            ),
            correctIndex = 0,
            explanation = "Figured-bass shorthand keeps only the signature dissonant intervals (`7`, `6/5`, `4/3`, `4/2`) so continuo players recognize bass inversion in one glance!",
        ),
    )
}
