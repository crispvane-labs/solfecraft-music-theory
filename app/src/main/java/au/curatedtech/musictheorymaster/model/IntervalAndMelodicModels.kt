package au.curatedtech.musictheorymaster.model

enum class IntervalDirection(
    val id: String,
    val label: String,
) {
    Ascending(id = "asc", label = "Ascending"),
    Descending(id = "desc", label = "Descending"),
    Harmonic(id = "harm", label = "Harmonic");

    companion object {
        fun byId(id: String): IntervalDirection =
            entries.firstOrNull { it.id == id } ?: Ascending
    }
}

enum class MusicalInterval(
    val id: String,
    val shortName: String,
    val label: String,
    val semitones: Int,
    val mnemonic: String,
    val mood: String,
) {
    MinorSecond(
        id = "m2",
        shortName = "m2",
        label = "Minor 2nd",
        semitones = 1,
        mnemonic = "Half step • sharp leading pull",
        mood = "Tense, urgent semitone friction seeking immediate resolution.",
    ),
    MajorSecond(
        id = "M2",
        shortName = "M2",
        label = "Major 2nd",
        semitones = 2,
        mnemonic = "Whole step • scale opening",
        mood = "Forward scalar motion — bright and neutral stepwise lift.",
    ),
    MinorThird(
        id = "m3",
        shortName = "m3",
        label = "Minor 3rd",
        semitones = 3,
        mnemonic = "Blues / lullaby ♭3 leap",
        mood = "Poignant, warm, and slightly shadowed minor frame.",
    ),
    MajorThird(
        id = "M3",
        shortName = "M3",
        label = "Major 3rd",
        semitones = 4,
        mnemonic = "Doorbell / major triad 3rd",
        mood = "Sunny, confident, and squarely grounded in major harmony.",
    ),
    PerfectFourth(
        id = "P4",
        shortName = "P4",
        label = "Perfect 4th",
        semitones = 5,
        mnemonic = "Fanfare pickup (4 → 1)",
        mood = "Noble, buoyant suspension pointing upward toward resolution.",
    ),
    Tritone(
        id = "TT",
        shortName = "TT",
        label = "Tritone (♭5/♯4)",
        semitones = 6,
        mnemonic = "Augmented 4th • Blues ♭5",
        mood = "Restless, symmetrical tension bisecting the octave.",
    ),
    PerfectFifth(
        id = "P5",
        shortName = "P5",
        label = "Perfect 5th",
        semitones = 7,
        mnemonic = "Open power-chord resonance",
        mood = "Hollow, heroic stability forming the spine of triads.",
    ),
    MinorSixth(
        id = "m6",
        shortName = "m6",
        label = "Minor 6th",
        semitones = 8,
        mnemonic = "Dramatic upward sigh",
        mood = "Expressive romantic yearning with bittersweet breadth.",
    ),
    MajorSixth(
        id = "M6",
        shortName = "M6",
        label = "Major 6th",
        semitones = 9,
        mnemonic = "Classic melodic leap",
        mood = "Sweeping, open warmth often heard in lyrical choruses.",
    ),
    MinorSeventh(
        id = "m7",
        shortName = "m7",
        label = "Minor 7th",
        semitones = 10,
        mnemonic = "Dominant ♭7 color",
        mood = "Jazz-tinged, soulful reach just two semitones shy of the octave.",
    ),
    MajorSeventh(
        id = "M7",
        shortName = "M7",
        label = "Major 7th",
        semitones = 11,
        mnemonic = "Luminous octave shimmer",
        mood = "Dreamy, sparkling tension hovering one half-step below tonic.",
    ),
    PerfectOctave(
        id = "P8",
        shortName = "P8",
        label = "Perfect Octave",
        semitones = 12,
        mnemonic = "Same pitch letter double",
        mood = "Pure, crystalline unison across registers.",
    );

    companion object {
        fun byId(id: String): MusicalInterval =
            entries.firstOrNull { it.id == id } ?: PerfectFifth
    }
}

data class IntervalQuizQuestion(
    val index: Int,
    val rootLabel: String,
    val rootMidi: Int,
    val direction: IntervalDirection,
    val targetInterval: MusicalInterval,
    val choices: List<MusicalInterval>,
    val playbackSequence: List<List<Int>>,
)

data class MelodicRecallPhrase(
    val id: String,
    val title: String,
    val keyLabel: String,
    val difficulty: String,
    val noteIds: List<String>,
    val midiNotes: List<Int>,
    val hint: String,
)

data class MelodicRecallResult(
    val matchedCount: Int,
    val totalNotes: Int,
    val exactMatch: Boolean,
    val xpAward: Int,
)

object EarLabCatalog {

    private data class IntervalSeed(
        val rootLabel: String,
        val rootMidi: Int,
        val target: MusicalInterval,
        val distractors: List<MusicalInterval>,
    )

    private val intervalSeeds = listOf(
        IntervalSeed(
            rootLabel = "C4",
            rootMidi = 60,
            target = MusicalInterval.PerfectFifth,
            distractors = listOf(MusicalInterval.PerfectFourth, MusicalInterval.MajorThird, MusicalInterval.PerfectOctave),
        ),
        IntervalSeed(
            rootLabel = "G3",
            rootMidi = 55,
            target = MusicalInterval.MajorThird,
            distractors = listOf(MusicalInterval.MinorThird, MusicalInterval.MajorSecond, MusicalInterval.PerfectFourth),
        ),
        IntervalSeed(
            rootLabel = "F4",
            rootMidi = 65,
            target = MusicalInterval.MinorThird,
            distractors = listOf(MusicalInterval.MajorThird, MusicalInterval.MajorSecond, MusicalInterval.PerfectFifth),
        ),
        IntervalSeed(
            rootLabel = "D4",
            rootMidi = 62,
            target = MusicalInterval.PerfectFourth,
            distractors = listOf(MusicalInterval.MajorThird, MusicalInterval.Tritone, MusicalInterval.PerfectFifth),
        ),
        IntervalSeed(
            rootLabel = "A3",
            rootMidi = 57,
            target = MusicalInterval.MajorSixth,
            distractors = listOf(MusicalInterval.MinorSixth, MusicalInterval.PerfectFifth, MusicalInterval.MinorSeventh),
        ),
        IntervalSeed(
            rootLabel = "E4",
            rootMidi = 64,
            target = MusicalInterval.MinorSecond,
            distractors = listOf(MusicalInterval.MajorSecond, MusicalInterval.MinorThird, MusicalInterval.MajorSeventh),
        ),
        IntervalSeed(
            rootLabel = "B♭3",
            rootMidi = 58,
            target = MusicalInterval.Tritone,
            distractors = listOf(MusicalInterval.PerfectFourth, MusicalInterval.PerfectFifth, MusicalInterval.MinorSixth),
        ),
        IntervalSeed(
            rootLabel = "C4",
            rootMidi = 60,
            target = MusicalInterval.MinorSeventh,
            distractors = listOf(MusicalInterval.MajorSixth, MusicalInterval.MajorSeventh, MusicalInterval.PerfectOctave),
        ),
        IntervalSeed(
            rootLabel = "G4",
            rootMidi = 67,
            target = MusicalInterval.MinorSixth,
            distractors = listOf(MusicalInterval.PerfectFifth, MusicalInterval.MajorSixth, MusicalInterval.MinorSeventh),
        ),
        IntervalSeed(
            rootLabel = "C4",
            rootMidi = 60,
            target = MusicalInterval.PerfectOctave,
            distractors = listOf(MusicalInterval.PerfectFifth, MusicalInterval.MajorSeventh, MusicalInterval.MinorSeventh),
        ),
    )

    fun intervalQuizDeck(direction: IntervalDirection): List<IntervalQuizQuestion> =
        intervalSeeds.mapIndexed { idx, seed ->
            val low = seed.rootMidi
            val high = seed.rootMidi + seed.target.semitones
            val sequence = when (direction) {
                IntervalDirection.Ascending -> listOf(listOf(low), listOf(high))
                IntervalDirection.Descending -> listOf(listOf(high), listOf(low))
                IntervalDirection.Harmonic -> listOf(listOf(low, high))
            }
            val orderedChoices = (listOf(seed.target) + seed.distractors)
                .distinct()
                .sortedBy { it.semitones }
            IntervalQuizQuestion(
                index = idx,
                rootLabel = seed.rootLabel,
                rootMidi = seed.rootMidi,
                direction = direction,
                targetInterval = seed.target,
                choices = orderedChoices,
                playbackSequence = sequence,
            )
        }

    private fun makePhrase(
        id: String,
        title: String,
        keyLabel: String,
        difficulty: String,
        midiNotes: List<Int>,
        hint: String,
    ): MelodicRecallPhrase = MelodicRecallPhrase(
        id = id,
        title = title,
        keyLabel = keyLabel,
        difficulty = difficulty,
        noteIds = midiNotes.map { MusicTheoryCatalog.canonicalNoteId(it) },
        midiNotes = midiNotes,
        hint = hint,
    )

    val melodicRecallPhrases: List<MelodicRecallPhrase> = listOf(
        makePhrase(
            id = "melody_01_step_up",
            title = "Major 3rd Climb",
            keyLabel = "C Major",
            difficulty = "3 Notes",
            midiNotes = listOf(60, 62, 64),
            hint = "Starts on C4 and walks straight up three white keys.",
        ),
        makePhrase(
            id = "melody_02_triad_arch",
            title = "Tonic Triad Call",
            keyLabel = "C Major",
            difficulty = "3 Notes",
            midiNotes = listOf(60, 64, 67),
            hint = "Root – Major 3rd – Perfect 5th starting on C4.",
        ),
        makePhrase(
            id = "melody_03_minor_sigh",
            title = "Minor Turnaround",
            keyLabel = "C Minor",
            difficulty = "3 Notes",
            midiNotes = listOf(60, 63, 62),
            hint = "Steps up a Minor 3rd onto E♭ (black key), then drops a half step.",
        ),
        makePhrase(
            id = "melody_04_four_note_motif",
            title = "Pentatonic Neighbor",
            keyLabel = "C Major",
            difficulty = "4 Notes",
            midiNotes = listOf(64, 67, 69, 67),
            hint = "Starts on E4, leaps up a minor 3rd to G, steps to A, and returns.",
        ),
        makePhrase(
            id = "melody_05_dominant_drop",
            title = "Cadence Answer",
            keyLabel = "C Major",
            difficulty = "4 Notes",
            midiNotes = listOf(67, 65, 64, 60),
            hint = "Descending 5 – 4 – 3 – 1 resolution back down to C4.",
        ),
        makePhrase(
            id = "melody_06_lydian_spark",
            title = "Raised 4th Color",
            keyLabel = "C Lydian",
            difficulty = "4 Notes",
            midiNotes = listOf(60, 64, 66, 67),
            hint = "Major triad climbing through F♯ on the way to G.",
        ),
        makePhrase(
            id = "melody_07_five_note_scale",
            title = "Five-Finger Flourish",
            keyLabel = "C Major",
            difficulty = "5 Notes",
            midiNotes = listOf(60, 62, 64, 67, 64),
            hint = "Scalar start C–D–E, skip to G, settle back onto E.",
        ),
        makePhrase(
            id = "melody_08_octave_echo",
            title = "Octave Arrival",
            keyLabel = "C Major",
            difficulty = "5 Notes",
            midiNotes = listOf(60, 67, 69, 71, 72),
            hint = "Open 5th C4–G4 followed by stepwise walk A–B–C5.",
        ),
    )

    fun evaluateMelodicRecall(
        expectedNoteIds: List<String>,
        playedNoteIds: List<String>,
    ): MelodicRecallResult {
        val total = expectedNoteIds.size.coerceAtLeast(1)
        val matched = expectedNoteIds.indices.count { idx ->
            playedNoteIds.getOrNull(idx) == expectedNoteIds[idx]
        }
        val exact = playedNoteIds.size == expectedNoteIds.size && matched == expectedNoteIds.size
        val xp = if (exact) 20 else (matched * 4).coerceAtLeast(2)
        return MelodicRecallResult(
            matchedCount = matched,
            totalNotes = expectedNoteIds.size,
            exactMatch = exact,
            xpAward = xp,
        )
    }
}
