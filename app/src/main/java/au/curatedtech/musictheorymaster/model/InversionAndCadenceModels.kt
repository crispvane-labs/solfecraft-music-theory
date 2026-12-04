package au.curatedtech.musictheorymaster.model

enum class ChordInversion(
    val id: String,
    val label: String,
    val shortLabel: String,
    val figuredBass: String,
    val bassRole: String,
    val description: String,
) {
    RootPosition(
        id = "root",
        label = "Root Position",
        shortLabel = "Root",
        figuredBass = "5/3",
        bassRole = "Root in bass",
        description = "Root sits at the bottom — maximally stable and grounded.",
    ),
    FirstInversion(
        id = "first",
        label = "1st Inversion",
        shortLabel = "1st Inv",
        figuredBass = "6",
        bassRole = "3rd in bass",
        description = "3rd sits in the bass — smoother, lighter melodic bass motion.",
    ),
    SecondInversion(
        id = "second",
        label = "2nd Inversion",
        shortLabel = "2nd Inv",
        figuredBass = "6/4",
        bassRole = "5th in bass",
        description = "5th sits in the bass — buoyant, expectant, cadential lift.",
    );

    companion object {
        fun byId(id: String): ChordInversion =
            entries.firstOrNull { it.id == id } ?: RootPosition
    }
}

fun invertChordMidi(
    rootMidiNotes: List<Int>,
    inversion: ChordInversion,
): List<Int> {
    if (rootMidiNotes.isEmpty()) return emptyList()
    val sorted = rootMidiNotes.sorted()
    return when (inversion) {
        ChordInversion.RootPosition -> sorted
        ChordInversion.FirstInversion -> if (sorted.size >= 2) {
            (listOf(sorted.first() + 12) + sorted.drop(1)).sorted()
        } else {
            sorted
        }
        ChordInversion.SecondInversion -> if (sorted.size >= 3) {
            (sorted.take(2).map { it + 12 } + sorted.drop(2)).sorted()
        } else if (sorted.size == 2) {
            invertChordMidi(sorted, ChordInversion.FirstInversion)
        } else {
            sorted
        }
    }
}

enum class CadenceType(
    val id: String,
    val letter: String,
    val label: String,
    val romanFormula: String,
    val feelTag: String,
    val description: String,
) {
    Authentic(
        id = "authentic",
        letter = "A",
        label = "Authentic Cadence",
        romanFormula = "V – I",
        feelTag = "Final Full Stop",
        description = "Dominant (V7) resolves decisively back home to Tonic (I).",
    ),
    Plagal(
        id = "plagal",
        letter = "B",
        label = "Plagal Cadence",
        romanFormula = "IV – I",
        feelTag = "Warm 'Amen'",
        description = "Subdominant (IV) settles gently and warmly onto Tonic (I).",
    ),
    Half(
        id = "half",
        letter = "C",
        label = "Half Cadence",
        romanFormula = "I – V",
        feelTag = "Open Question",
        description = "Phrase pauses expectantly on Dominant (V) like a musical comma.",
    ),
    Deceptive(
        id = "deceptive",
        letter = "D",
        label = "Deceptive Cadence",
        romanFormula = "V – vi",
        feelTag = "Plot Twist",
        description = "Dominant (V7) surprises the ear by landing on relative minor (vi).",
    );

    companion object {
        fun byId(id: String): CadenceType =
            entries.firstOrNull { it.id == id } ?: Authentic
    }
}

data class InversionQuizQuestion(
    val index: Int,
    val chordLabel: String,
    val quality: TriadQuality,
    val tonicMidi: Int,
    val targetInversion: ChordInversion,
    val targetMidiNotes: List<Int>,
    val bassNoteLabel: String,
    val voicingNotesLabel: String,
    val bassPitchClass: String = "C",
    val highlightedPitchClasses: Set<String> = emptySet(),
)

data class CadenceQuizQuestion(
    val index: Int,
    val keyLabel: String,
    val tonicMidi: Int,
    val targetCadence: CadenceType,
    val chordSequenceMidi: List<List<Int>>,
    val chordNames: List<String>,
)

object CadenceInversionCatalog {

    private val flatPitchIds = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private fun miniKeyId(midi: Int): String = flatPitchIds[((midi % 12) + 12) % 12]

    private fun buildInversionQuestion(
        index: Int,
        chordName: String,
        quality: TriadQuality,
        tonicMidi: Int,
        inversion: ChordInversion,
        preferSharps: Boolean,
    ): InversionQuizQuestion {
        val rootMidis = quality.intervals.map { tonicMidi + it }
        val voiced = invertChordMidi(rootMidis, inversion)
        val labels = voiced.map { StaffNoteCatalog.pitchLabelForNote(MusicTheoryCatalog.canonicalNoteId(it), !preferSharps) }
        return InversionQuizQuestion(
            index = index,
            chordLabel = chordName,
            quality = quality,
            tonicMidi = tonicMidi,
            targetInversion = inversion,
            targetMidiNotes = voiced,
            bassNoteLabel = labels.firstOrNull().orEmpty(),
            voicingNotesLabel = labels.joinToString(" • "),
            bassPitchClass = voiced.firstOrNull()?.let { miniKeyId(it) } ?: "C",
            highlightedPitchClasses = voiced.map { miniKeyId(it) }.toSet(),
        )
    }

    val inversionQuizDeck: List<InversionQuizQuestion> = listOf(
        buildInversionQuestion(0, "C Major Triad", TriadQuality.Major, 60, ChordInversion.FirstInversion, true),
        buildInversionQuestion(1, "G Major Triad", TriadQuality.Major, 55, ChordInversion.SecondInversion, true),
        buildInversionQuestion(2, "F Major Triad", TriadQuality.Major, 65, ChordInversion.RootPosition, false),
        buildInversionQuestion(3, "A Minor Triad", TriadQuality.Minor, 57, ChordInversion.FirstInversion, true),
        buildInversionQuestion(4, "D Minor Triad", TriadQuality.Minor, 62, ChordInversion.SecondInversion, false),
        buildInversionQuestion(5, "E♭ Major Triad", TriadQuality.Major, 63, ChordInversion.FirstInversion, false),
        buildInversionQuestion(6, "D Major Triad", TriadQuality.Major, 62, ChordInversion.SecondInversion, true),
        buildInversionQuestion(7, "B♭ Major Triad", TriadQuality.Major, 58, ChordInversion.RootPosition, false),
    )

    fun buildCadenceMidi(
        tonicMidi: Int,
        type: CadenceType,
    ): List<List<Int>> {
        val i = listOf(tonicMidi, tonicMidi + 4, tonicMidi + 7)
        val iv = listOf(tonicMidi, tonicMidi + 5, tonicMidi + 9)
        val v7 = listOf(tonicMidi - 1, tonicMidi + 2, tonicMidi + 5, tonicMidi + 7)
        val v = listOf(tonicMidi - 1, tonicMidi + 2, tonicMidi + 7)
        val vi = listOf(tonicMidi - 3, tonicMidi, tonicMidi + 4, tonicMidi + 9)
        return when (type) {
            CadenceType.Authentic -> listOf(i, v7, i)
            CadenceType.Plagal -> listOf(i, iv, i)
            CadenceType.Half -> listOf(i, iv, v)
            CadenceType.Deceptive -> listOf(i, v7, vi)
        }
    }

    private fun buildCadenceQuestion(
        index: Int,
        keyIndex: Int,
        type: CadenceType,
    ): CadenceQuizQuestion {
        val key = MusicTheoryCatalog.circleKeys[keyIndex]
        val tonic = if (keyIndex == 0) 60 else {
            // Keep cadence bass comfortable in C3..G4 range
            val raw = key.tonicMidiNotes.first()
            if (raw < 55) raw + 12 else raw
        }
        val iName = key.diatonicChords[0].name
        val ivName = key.diatonicChords[3].name
        val vName = key.diatonicChords[4].name
        val viName = key.diatonicChords[5].name
        val names = when (type) {
            CadenceType.Authentic -> listOf(iName, vName, iName)
            CadenceType.Plagal -> listOf(iName, ivName, iName)
            CadenceType.Half -> listOf(iName, ivName, vName.removeSuffix("7"))
            CadenceType.Deceptive -> listOf(iName, vName, viName)
        }
        return CadenceQuizQuestion(
            index = index,
            keyLabel = key.majorName,
            tonicMidi = tonic,
            targetCadence = type,
            chordSequenceMidi = buildCadenceMidi(tonic, type),
            chordNames = names,
        )
    }

    val cadenceQuizDeck: List<CadenceQuizQuestion> = listOf(
        buildCadenceQuestion(0, 0, CadenceType.Authentic),
        buildCadenceQuestion(1, 11, CadenceType.Plagal),
        buildCadenceQuestion(2, 1, CadenceType.Half),
        buildCadenceQuestion(3, 2, CadenceType.Deceptive),
        buildCadenceQuestion(4, 10, CadenceType.Authentic),
        buildCadenceQuestion(5, 3, CadenceType.Plagal),
        buildCadenceQuestion(6, 9, CadenceType.Half),
        buildCadenceQuestion(7, 4, CadenceType.Deceptive),
    )
}
