package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Active Multi-Instrument Context Ear Lab Engine.
 * Generates 3-layer textures (Bass root/octave + inner 3rd/7th guide-tone comping + top melody)
 * and computes cross-platform Phase 3 parity vector across all 8 Phase 3 engines.
 */

enum class EnsembleIsolationLayer(val label: String) {
    FullMix("Full Mix"),
    GuideTonesOnly("Isolate Guide Tones"),
    BassOnly("Isolate Bass"),
    MelodyOnly("Isolate Melody"),
}

data class ContextEnsembleChordBar(
    val romanLabel: String,
    val chordSymbol: String,
    val bassMidi: Int,
    val guideTonesMidi: List<Int>,
    val melodyMidi: Int,
) {
    val fullChordMidi: List<Int>
        get() = (listOf(bassMidi) + guideTonesMidi + listOf(melodyMidi)).distinct().sorted()
}

data class ContextEnsembleDrill(
    val id: String,
    val title: String,
    val harmonicTag: String,
    val bars: List<ContextEnsembleChordBar>,
    val guideResolutionLabel: String,
)

object ContextEnsembleEarEngine {

    val drills: List<ContextEnsembleDrill> = listOf(
        ContextEnsembleDrill(
            id = "ctx_ii_v_i_guide",
            title = "C Major ii7 → V7 → Imaj7 (3rd/7th Voice Leading)",
            harmonicTag = "Guide-Tone Stepwise Resolution",
            bars = listOf(
                ContextEnsembleChordBar("ii7", "Dm7", bassMidi = 50, guideTonesMidi = listOf(65, 72), melodyMidi = 76),
                ContextEnsembleChordBar("V7", "G7", bassMidi = 43, guideTonesMidi = listOf(65, 71), melodyMidi = 74),
                ContextEnsembleChordBar("Imaj7", "Cmaj7", bassMidi = 48, guideTonesMidi = listOf(64, 71), melodyMidi = 72),
            ),
            guideResolutionLabel = "72->71,65->64",
        ),
        ContextEnsembleDrill(
            id = "ctx_borrowed_bvi_mix",
            title = "Modal Mixture I → ♭VI → V7 → I (Borrowed ♭6)",
            harmonicTag = "Color Chord in Ensemble Mix",
            bars = listOf(
                ContextEnsembleChordBar("I", "C", bassMidi = 48, guideTonesMidi = listOf(64, 67), melodyMidi = 72),
                ContextEnsembleChordBar("♭VI", "A♭", bassMidi = 44, guideTonesMidi = listOf(63, 68), melodyMidi = 72),
                ContextEnsembleChordBar("V7", "G7", bassMidi = 43, guideTonesMidi = listOf(65, 71), melodyMidi = 74),
                ContextEnsembleChordBar("I", "C", bassMidi = 48, guideTonesMidi = listOf(64, 67), melodyMidi = 72),
            ),
            guideResolutionLabel = "67->68,68->71",
        ),
    )

    fun buildPlaybackSequence(
        drill: ContextEnsembleDrill,
        layer: EnsembleIsolationLayer,
    ): List<List<Int>> = drill.bars.map { bar ->
        when (layer) {
            EnsembleIsolationLayer.FullMix -> bar.fullChordMidi
            EnsembleIsolationLayer.GuideTonesOnly -> bar.guideTonesMidi
            EnsembleIsolationLayer.BassOnly -> listOf(bar.bassMidi)
            EnsembleIsolationLayer.MelodyOnly -> listOf(bar.melodyMidi)
        }
    }

    fun guideToneResolutionSummary(): String = drills.first().guideResolutionLabel

    /**
     * Canonical 12-field Phase 3 parity vector verified identically across:
     * Kotlin (Android), ESM (PWA), MV3/Safari (WebExtensions), Swift 6 (Apple),
     * POSIX JVM (Desktop), and ArkTS (HarmonyOS NEXT).
     */
    fun computePhase3ParityVector(): String {
        val abrsmTier = AbrsmExamBridgeEngine.evaluateScore(65).tier.label
        val intM3 = AbrsmExamBridgeEngine.evaluateDiatonicInterval("A3", "C#4").shortName
        val intD4 = AbrsmExamBridgeEngine.evaluateDiatonicInterval("A3", "Db4").shortName
        val rcmFr = GlobalExamBoardsEngine.rcmFrenchTerm("sharp")
        val apBadge = ApBluebookExamEngine.evaluateComposite(80, 90).badge
        val satbCode = SatbCounterpointGraderEngine.gradeProgression(
            SatbCounterpointGraderEngine.faultyParallelChorale,
        ).summaryCode
        val csvFirstCol = OfflineClassroomPackagerEngine.CSV_HEADER.substringBefore(",")
        val msnReflow = ModifiedStaveNotationEngine.computeReflowLayout(8, 360, 1.5).summaryCode
        val brfOut = MusicBrailleConverterEngine.midiNotesToBanaBrf(
            listOf(72, 74, 76, 77),
            BrailleDuration.Half,
        )
        val brfMidis = MusicBrailleConverterEngine.banaBrfToMidiNotes(brfOut).joinToString(",")
        val perkinsCQtr = MusicBrailleConverterEngine.decodePerkinsDots(setOf(1, 4, 5, 6)).label
        val guideTones = guideToneResolutionSummary()

        return listOf(
            abrsmTier,
            intM3,
            intD4,
            rcmFr,
            apBadge,
            satbCode,
            csvFirstCol,
            msnReflow,
            brfOut,
            brfMidis,
            perkinsCQtr,
            guideTones,
        ).joinToString("|")
    }
}
