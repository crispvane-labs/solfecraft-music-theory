package au.curatedtech.musictheorymaster.model

data class LockedPadChord(
    val degreeIndex: Int,
    val romanLabel: String,
    val chordSymbol: String,
    val midiNotes: List<Int>,
)

data class ModulationRoute(
    val sourceKeyName: String,
    val targetKeyName: String,
    val fifthSteps: Int,
    val pivotShortCode: String,
    val pivotExplanation: String,
    val neoRiemannianOp: String,
    val neoRiemannianExplanation: String,
    val auditionChords: List<List<Int>>,
)

object KeysLockModulationEngine {

    val keyNames: List<String> = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val fifthOrder = listOf(0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5)

    private val majorDegrees = listOf(
        Triple("I", 0, listOf(0, 4, 7)),
        Triple("ii", 2, listOf(0, 3, 7)),
        Triple("iii", 4, listOf(0, 3, 7)),
        Triple("IV", 5, listOf(0, 4, 7)),
        Triple("V", 7, listOf(0, 4, 7)),
        Triple("vi", 9, listOf(0, 3, 7)),
        Triple("vii°", 11, listOf(0, 3, 6)),
    )

    private val minorDegrees = listOf(
        Triple("i", 0, listOf(0, 3, 7)),
        Triple("ii°", 2, listOf(0, 3, 6)),
        Triple("♭III", 3, listOf(0, 4, 7)),
        Triple("iv", 5, listOf(0, 3, 7)),
        Triple("V", 7, listOf(0, 4, 7)),
        Triple("♭VI", 8, listOf(0, 4, 7)),
        Triple("♭VII", 10, listOf(0, 4, 7)),
    )

    fun buildLockedKeyPad(
        keyPitchClass: Int,
        isMinor: Boolean = false,
        useSevenths: Boolean = false,
    ): List<LockedPadChord> {
        val cleanKey = ((keyPitchClass % 12) + 12) % 12
        val defs = if (isMinor) minorDegrees else majorDegrees
        return defs.mapIndexed { idx, (roman, offset, triad) ->
            val rootPc = (cleanKey + offset) % 12
            val rootName = keyNames[rootPc]
            val baseIntervals = if (useSevenths) {
                val seventh = when (roman) {
                    "I", "IV", "♭III", "♭VI" -> 11
                    "vii°", "ii°" -> 10
                    else -> 10
                }
                triad + seventh
            } else {
                triad
            }
            val suffix = when {
                !useSevenths && (roman == "ii" || roman == "iii" || roman == "vi" || roman == "i" || roman == "iv") -> "m"
                !useSevenths && (roman == "vii°" || roman == "ii°") -> "dim"
                useSevenths && (roman == "I" || roman == "IV" || roman == "♭III" || roman == "♭VI") -> "maj7"
                useSevenths && (roman == "V") -> "7"
                useSevenths && (roman == "vii°" || roman == "ii°") -> "m7♭5"
                useSevenths -> "m7"
                else -> ""
            }
            LockedPadChord(
                degreeIndex = idx + 1,
                romanLabel = roman,
                chordSymbol = "$rootName$suffix",
                midiNotes = baseIntervals.map { 48 + rootPc + it },
            )
        }
    }

    fun computeModulationRoute(
        sourceKeyPc: Int,
        targetKeyPc: Int,
    ): ModulationRoute {
        val src = ((sourceKeyPc % 12) + 12) % 12
        val dst = ((targetKeyPc % 12) + 12) % 12
        val srcName = "${keyNames[src]} Major"
        val dstName = "${keyNames[dst]} Major"

        val idxSrc = fifthOrder.indexOf(src)
        val idxDst = fifthOrder.indexOf(dst)
        val rawDiff = ((idxDst - idxSrc) + 12) % 12
        val signedFifths = if (rawDiff > 6) rawDiff - 12 else rawDiff

        val (shortCode, pivotText) = when (signedFifths) {
            0 -> "I=I" to "Same tonal center ($srcName); stay in home key."
            1 -> "vi->ii" to "${keyNames[(src + 9) % 12]}m acts as vi in $srcName and ii in $dstName — smooth dominant preparation into V7 of $dstName."
            -1 -> "ii->vi" to "${keyNames[(src + 2) % 12]}m acts as ii in $srcName and vi in $dstName — warm subdominant pivot leftward."
            2 -> "V->IV" to "${keyNames[(src + 7) % 12]} shifts from dominant in $srcName to subdominant IV in $dstName (+2 bright lift)."
            -2 -> "IV->V" to "${keyNames[(src + 5) % 12]} becomes V of $dstName for an earthy flat-side cadence."
            else -> "PLR" to "Chromatic third-relation / tritone shift (${keyNames[src]} -> ${keyNames[dst]}) linked via voice-leading common tone."
        }

        val (op, opExplain) = when {
            signedFifths == 0 -> "Identity" to "Hold tonic triad without altering accidentals."
            signedFifths in -1..1 -> "R+P Chain" to "Single-semitone relative/parallel motion bridges adjacent fifths seamlessly."
            signedFifths in 2..4 -> "LP Third Shift" to "Hexatonic L+P keeps one chord tone stationary while shifting mode color."
            else -> "LPR Slide" to "Keep one chromatic common tone as a bridge note to avoid harmonic whiplash."
        }

        val pivotBass = when (signedFifths) {
            1 -> 48 + ((src + 9) % 12)
            -1 -> 48 + ((src + 2) % 12)
            else -> 48 + ((src + 5) % 12)
        }
        val audition = listOf(
            listOf(48 + src, 52 + src, 55 + src),
            listOf(pivotBass, pivotBass + 3, pivotBass + 7),
            listOf(48 + ((dst + 7) % 12), 52 + ((dst + 7) % 12), 55 + ((dst + 7) % 12), 58 + ((dst + 7) % 12)),
            listOf(48 + dst, 52 + dst, 55 + dst),
        )

        return ModulationRoute(
            sourceKeyName = srcName,
            targetKeyName = dstName,
            fifthSteps = signedFifths,
            pivotShortCode = shortCode,
            pivotExplanation = pivotText,
            neoRiemannianOp = op,
            neoRiemannianExplanation = opExplain,
            auditionChords = audition,
        )
    }

    fun computePhase2ParityVector(): String {
        val nns1 = NashvilleNumberEngine.resolveTokenToChordSymbol("6-", 7)
        val nns2 = NashvilleNumberEngine.resolveTokenToChordSymbol("1/3", 7)
        val melShift = MelodyHarmonizerEngine.transposeMelodyForVocalRange(listOf(60, 64, 68), VocalRangePreset.Baritone).semitoneShift
        val tuningsCount = MultiInstrumentFretboardEngine.builtInTunings.size
        val mirrorCol = MultiInstrumentFretboardEngine.mirrorFretColumn(5, 12, true)
        val grip = ReverseGripIdentifierEngine.identifyMidiGrip(listOf(57, 60, 65)).primarySymbol
        val fakebook = FunctionFakebookEngine.transposeSequenceLabel(listOf("ii7", "V7", "Imaj7"), 7)
        val midiBytes = DawStepSequencerEngine.exportPatternToMidi(DawStepSequencerEngine.presets.first().targetSteps, 0, 110, "Phase2")
        val midiHdr = String(midiBytes.copyOfRange(0, 4), Charsets.US_ASCII)
        val pat0 = TakadimiKodalyEngine.patterns.first()
        val takadimi = TakadimiKodalyEngine.formatSyllableString(pat0, RhythmSolfegeSystem.Takadimi)
        val kodaly = TakadimiKodalyEngine.formatSyllableString(pat0, RhythmSolfegeSystem.Kodaly)
        val ghost = TakadimiKodalyEngine.ghostRatioLabel(GhostPulseConfig(2, 2, 4))
        val mod = computeModulationRoute(0, 7).pivotShortCode
        return listOf(
            nns1,
            nns2,
            melShift.toString(),
            tuningsCount.toString(),
            mirrorCol.toString(),
            grip,
            fakebook,
            midiHdr,
            takadimi,
            kodaly,
            ghost,
            mod,
        ).joinToString("|")
    }
}
