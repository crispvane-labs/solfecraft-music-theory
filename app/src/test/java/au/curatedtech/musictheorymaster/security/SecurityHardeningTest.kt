package au.curatedtech.musictheorymaster.security

import au.curatedtech.musictheorymaster.audio.AcousticTuningEngine
import au.curatedtech.musictheorymaster.audio.HarmonicSeriesEngine
import au.curatedtech.musictheorymaster.audio.HistoricalTemperament
import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import au.curatedtech.musictheorymaster.audio.PureTuningInterval
import au.curatedtech.musictheorymaster.audio.RoughnessAcousticsEngine
import au.curatedtech.musictheorymaster.audio.RoughnessTimbreProfile
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SpectralTimbreEngine
import au.curatedtech.musictheorymaster.audio.TemperamentEngine
import au.curatedtech.musictheorymaster.audio.TimbrePreset
import au.curatedtech.musictheorymaster.audio.WavBouncePreset
import au.curatedtech.musictheorymaster.audio.VocalFormantEngine
import au.curatedtech.musictheorymaster.audio.VocalRegister
import au.curatedtech.musictheorymaster.audio.VocalVowelSpec
import au.curatedtech.musictheorymaster.data.AdaptiveMasteryEngine
import au.curatedtech.musictheorymaster.data.BundleLeafItem
import au.curatedtech.musictheorymaster.data.BundleMerkleVerifierEngine
import au.curatedtech.musictheorymaster.data.MerkleBuildResult
import au.curatedtech.musictheorymaster.platform.CrossPlatformTargetCatalog
import au.curatedtech.musictheorymaster.platform.TheorySnippet
import au.curatedtech.musictheorymaster.platform.UniversalSnippetVaultCodec
import au.curatedtech.musictheorymaster.data.BackupDiffPiiGateEngine
import au.curatedtech.musictheorymaster.data.BackupDiffResult
import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.BackupRecoveryVaultEngine
import au.curatedtech.musictheorymaster.data.BackupRotationEngine
import au.curatedtech.musictheorymaster.data.AttestationSignResult
import au.curatedtech.musictheorymaster.data.AttestationVerifyResult
import au.curatedtech.musictheorymaster.data.BackupRotationResult
import au.curatedtech.musictheorymaster.data.ResealResult
import au.curatedtech.musictheorymaster.data.ScoreAttestationEngine
import au.curatedtech.musictheorymaster.data.ShamirCombineResult
import au.curatedtech.musictheorymaster.data.ShamirShareVaultEngine
import au.curatedtech.musictheorymaster.data.ShamirSplitResult
import au.curatedtech.musictheorymaster.data.AuditChainAppendResult
import au.curatedtech.musictheorymaster.data.AuditChainVerifyResult
import au.curatedtech.musictheorymaster.data.AuditHashChainEngine
import au.curatedtech.musictheorymaster.data.ScoreExportSanitizerEngine
import au.curatedtech.musictheorymaster.data.ScoreScrubResult
import au.curatedtech.musictheorymaster.data.ScrubDemoPreset
import au.curatedtech.musictheorymaster.data.ShamirThresholdScheme
import au.curatedtech.musictheorymaster.data.StudyDeckPacketSealerEngine
import au.curatedtech.musictheorymaster.data.StudyDeckSealResult
import au.curatedtech.musictheorymaster.data.StudyDeckUnsealResult
import au.curatedtech.musictheorymaster.midi.RangeDemoPreset
import au.curatedtech.musictheorymaster.midi.RhythmAuditPreset
import au.curatedtech.musictheorymaster.midi.ScoreCadenceDetector
import au.curatedtech.musictheorymaster.midi.ScoreCadenceResult
import au.curatedtech.musictheorymaster.midi.ScoreRangeAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreRangeTessituraAuditor
import au.curatedtech.musictheorymaster.midi.ScoreRhythmAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreRhythmSyncopationAuditor
import au.curatedtech.musictheorymaster.midi.VoiceRangeTarget
import au.curatedtech.musictheorymaster.model.ArabicMaqamEngine
import au.curatedtech.musictheorymaster.model.BackbeatClaveEngine
import au.curatedtech.musictheorymaster.model.BebopEnclosureEngine
import au.curatedtech.musictheorymaster.model.BebopEnclosurePattern
import au.curatedtech.musictheorymaster.model.BebopGuideTarget
import au.curatedtech.musictheorymaster.model.BebopProgressionPreset
import au.curatedtech.musictheorymaster.model.BellTimelinePreset
import au.curatedtech.musictheorymaster.model.BrassAcousticsEngine
import au.curatedtech.musictheorymaster.model.BrassInstrumentSpec
import au.curatedtech.musictheorymaster.model.CagedChordFamily
import au.curatedtech.musictheorymaster.model.CarnaticTalaPreset
import au.curatedtech.musictheorymaster.model.ClaveFamilyPreset
import au.curatedtech.musictheorymaster.model.CrossPulseLayer
import au.curatedtech.musictheorymaster.model.Drop2StringSet
import au.curatedtech.musictheorymaster.model.FugueAnswerType
import au.curatedtech.musictheorymaster.model.FugueStrettoEngine
import au.curatedtech.musictheorymaster.model.GospelNeoSoulEngine
import au.curatedtech.musictheorymaster.model.GospelReharmPreset
import au.curatedtech.musictheorymaster.model.GroundBassEngine
import au.curatedtech.musictheorymaster.model.GroundBassPreset
import au.curatedtech.musictheorymaster.model.GuitarCagedMatrixEngine
import au.curatedtech.musictheorymaster.model.KonnakolJati
import au.curatedtech.musictheorymaster.model.KonnakolTalaEngine
import au.curatedtech.musictheorymaster.model.MalletInstrumentSpec
import au.curatedtech.musictheorymaster.model.OstinatoVariationLayer
import au.curatedtech.musictheorymaster.model.PedalHarmonicScenario
import au.curatedtech.musictheorymaster.model.PercussionTimpaniEngine
import au.curatedtech.musictheorymaster.model.PianoPedalTechnique
import au.curatedtech.musictheorymaster.model.PianoPedalingEngine
import au.curatedtech.musictheorymaster.model.SeventhChordInversion
import au.curatedtech.musictheorymaster.model.SeventhEarQuality
import au.curatedtech.musictheorymaster.model.SeventhInversionEarEngine
import au.curatedtech.musictheorymaster.model.StrettoTransformMode
import au.curatedtech.musictheorymaster.model.SuspensionChainEngine
import au.curatedtech.musictheorymaster.model.SuspensionChainPreset
import au.curatedtech.musictheorymaster.model.SymmetricScaleEarEngine
import au.curatedtech.musictheorymaster.model.SymmetricScaleType
import au.curatedtech.musictheorymaster.model.TensionColorEarEngine
import au.curatedtech.musictheorymaster.model.TimpaniTuningPreset
import au.curatedtech.musictheorymaster.model.UpperStructureTriadEngine
import au.curatedtech.musictheorymaster.model.UstDominantPreset
import au.curatedtech.musictheorymaster.model.UstTriadInversion
import au.curatedtech.musictheorymaster.model.WestAfricanBellEngine
import au.curatedtech.musictheorymaster.model.WoodwindAcousticsEngine
import au.curatedtech.musictheorymaster.model.WoodwindInstrumentSpec
import au.curatedtech.musictheorymaster.data.CertificateVerifyResult
import au.curatedtech.musictheorymaster.midi.MotifDemoPreset
import au.curatedtech.musictheorymaster.midi.ScoreMotifResult
import au.curatedtech.musictheorymaster.midi.ScoreMotifScanner
import au.curatedtech.musictheorymaster.midi.ScoreReadinessChecker
import au.curatedtech.musictheorymaster.midi.ScoreReadinessResult
import au.curatedtech.musictheorymaster.model.ArticulationAcousticsEngine
import au.curatedtech.musictheorymaster.model.ArticulationStyle
import au.curatedtech.musictheorymaster.model.BarryHarrisBorrowKind
import au.curatedtech.musictheorymaster.model.BarryHarrisScaleEngine
import au.curatedtech.musictheorymaster.model.BarryHarrisScaleMode
import au.curatedtech.musictheorymaster.model.ConductingMeterPattern
import au.curatedtech.musictheorymaster.model.ConductingRubatoEngine
import au.curatedtech.musictheorymaster.model.DoubleCounterpointAxis
import au.curatedtech.musictheorymaster.model.DoubleCounterpointEngine
import au.curatedtech.musictheorymaster.model.DoubleCounterpointPreset
import au.curatedtech.musictheorymaster.model.ForteSetRelationsEngine
import au.curatedtech.musictheorymaster.model.ForteZPairPreset
import au.curatedtech.musictheorymaster.model.HarmonicSequenceEngine
import au.curatedtech.musictheorymaster.model.HarmonicSequencePreset
import au.curatedtech.musictheorymaster.model.ModalPlaningMode
import au.curatedtech.musictheorymaster.model.ModulationEarEngine
import au.curatedtech.musictheorymaster.model.OctaveDirection
import au.curatedtech.musictheorymaster.model.OctaveMode
import au.curatedtech.musictheorymaster.model.PedalPointKind
import au.curatedtech.musictheorymaster.model.PolymeterPhaseEngine
import au.curatedtech.musictheorymaster.model.QuartalModalEngine
import au.curatedtech.musictheorymaster.model.QuartalVoicingKind
import au.curatedtech.musictheorymaster.model.RuleOfOctaveEngine
import au.curatedtech.musictheorymaster.model.TempoCurveKind
import au.curatedtech.musictheorymaster.model.VoicingDensityEarEngine
import au.curatedtech.musictheorymaster.data.DryRunVerifyResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.EncryptedBackupDecodeResult
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import au.curatedtech.musictheorymaster.data.OfflinePrivacyAuditEngine
import au.curatedtech.musictheorymaster.data.PdfCertificateBuilder
import au.curatedtech.musictheorymaster.data.PdfWorksheetBuilder
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.ProgressReportExporter
import au.curatedtech.musictheorymaster.data.SignedCertificateEngine
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioIntegrityEngine
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioProfileEngine
import au.curatedtech.musictheorymaster.data.StudioSecurityLockEngine
import au.curatedtech.musictheorymaster.data.StudyAnalyticsEngine
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.data.WeakSpotRecord
import au.curatedtech.musictheorymaster.data.WeakSpotTracker
import au.curatedtech.musictheorymaster.data.WorksheetTemplate
import au.curatedtech.musictheorymaster.midi.AbcNotationEngine
import au.curatedtech.musictheorymaster.midi.AbcParseResult
import au.curatedtech.musictheorymaster.midi.MidiMessageParser
import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreAnalysisResult
import au.curatedtech.musictheorymaster.midi.ScoreAnalyzerPreset
import au.curatedtech.musictheorymaster.midi.ScoreImportResult
import au.curatedtech.musictheorymaster.midi.ScoreStructuralAnalyzer
import au.curatedtech.musictheorymaster.midi.ScoreTransposeResult
import au.curatedtech.musictheorymaster.midi.ScoreTransposerWorkbench
import au.curatedtech.musictheorymaster.midi.ScoreVoiceLeadingAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreVoiceLeadingAuditor
import au.curatedtech.musictheorymaster.midi.ScoreTextureAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreTexturePolyphonyAuditor
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import au.curatedtech.musictheorymaster.midi.TextureAuditPreset
import au.curatedtech.musictheorymaster.midi.VoiceLeadingAuditPreset
import au.curatedtech.musictheorymaster.model.BigBandSoliEngine
import au.curatedtech.musictheorymaster.model.ChurchModeSpec
import au.curatedtech.musictheorymaster.model.HarpGlissandoPreset
import au.curatedtech.musictheorymaster.model.HarpPedalEngine
import au.curatedtech.musictheorymaster.model.MicroTimingPocketEngine
import au.curatedtech.musictheorymaster.model.PocketGroovePreset
import au.curatedtech.musictheorymaster.model.RenaissanceCadenceType
import au.curatedtech.musictheorymaster.model.RenaissanceModalEngine
import au.curatedtech.musictheorymaster.model.SaxVoicingTechnique
import au.curatedtech.musictheorymaster.model.SecondaryDomEarEngine
import au.curatedtech.musictheorymaster.model.SoliPhrasePreset
import au.curatedtech.musictheorymaster.midi.VoiceSplitMode
import au.curatedtech.musictheorymaster.model.AsymmetricGrooveEngine
import au.curatedtech.musictheorymaster.model.AsymmetricGroovePreset
import au.curatedtech.musictheorymaster.model.BitonalPairKind
import au.curatedtech.musictheorymaster.model.CanonCounterpointEngine
import au.curatedtech.musictheorymaster.model.CanonType
import au.curatedtech.musictheorymaster.model.ChamberEnsemble
import au.curatedtech.musictheorymaster.model.ChromaticIntonationEngine
import au.curatedtech.musictheorymaster.model.ChromaticPreDominantEngine
import au.curatedtech.musictheorymaster.model.ColtraneAxis
import au.curatedtech.musictheorymaster.model.ColtraneMatrixEngine
import au.curatedtech.musictheorymaster.model.ColtranePatternStyle
import au.curatedtech.musictheorymaster.model.CompingProgressionPreset
import au.curatedtech.musictheorymaster.model.ContrapuntalMotionEngine
import au.curatedtech.musictheorymaster.model.ContrapuntalMotionKind
import au.curatedtech.musictheorymaster.model.ChordPlayDifficulty
import au.curatedtech.musictheorymaster.model.ChordScaleAnalyzer
import au.curatedtech.musictheorymaster.model.ChordSightPlayingEngine
import au.curatedtech.musictheorymaster.model.ChromaticChordType
import au.curatedtech.musictheorymaster.model.CounterpointSpecies
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomDeckTopic
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
import au.curatedtech.musictheorymaster.model.DoubleStopPlayabilityGrade
import au.curatedtech.musictheorymaster.model.DropChordQuality
import au.curatedtech.musictheorymaster.model.DropInversion
import au.curatedtech.musictheorymaster.model.DropVoicingEngine
import au.curatedtech.musictheorymaster.model.DropVoicingLayout
import au.curatedtech.musictheorymaster.model.EuclideanRhythmEngine
import au.curatedtech.musictheorymaster.model.ExamGrade
import au.curatedtech.musictheorymaster.model.FingeringPatternKind
import au.curatedtech.musictheorymaster.model.FretboardInstrument
import au.curatedtech.musictheorymaster.model.FretboardVoicingEngine
import au.curatedtech.musictheorymaster.model.FugueCounterpointEngine
import au.curatedtech.musictheorymaster.model.GalantSchemaType
import au.curatedtech.musictheorymaster.model.GuitarFretboardMapper
import au.curatedtech.musictheorymaster.model.HarmonicDictationEngine
import au.curatedtech.musictheorymaster.model.HemiolaPlaybackMode
import au.curatedtech.musictheorymaster.model.HemiolaPreset
import au.curatedtech.musictheorymaster.model.HemiolaSyncopationEngine
import au.curatedtech.musictheorymaster.model.InvertibleInterval
import au.curatedtech.musictheorymaster.model.JazzChordScaleEngine
import au.curatedtech.musictheorymaster.model.MessiaenModeType
import au.curatedtech.musictheorymaster.model.MessiaenModesEngine
import au.curatedtech.musictheorymaster.model.ModalBitonalEarEngine
import au.curatedtech.musictheorymaster.model.ModalCadenceKind
import au.curatedtech.musictheorymaster.model.MotifTransformKind
import au.curatedtech.musictheorymaster.model.MotifTransformationEngine
import au.curatedtech.musictheorymaster.model.NaturalHarmonicSpec
import au.curatedtech.musictheorymaster.model.OrchestralStringInstrument
import au.curatedtech.musictheorymaster.model.PartimentoSchemaEngine
import au.curatedtech.musictheorymaster.model.PianoFingeringEngine
import au.curatedtech.musictheorymaster.model.PreDominantKind
import au.curatedtech.musictheorymaster.model.PreDominantResolutionMode
import au.curatedtech.musictheorymaster.model.RootlessCompingEngine
import au.curatedtech.musictheorymaster.model.RootlessVoicingForm
import au.curatedtech.musictheorymaster.model.StringAcousticsEngine
import au.curatedtech.musictheorymaster.model.StringTuningSpec
import au.curatedtech.musictheorymaster.model.TupletPreset
import au.curatedtech.musictheorymaster.model.TupletSwingEngine
import au.curatedtech.musictheorymaster.model.VoicingChordQuality
import au.curatedtech.musictheorymaster.model.VoicingStyle
import au.curatedtech.musictheorymaster.model.JazzChordScaleType
import au.curatedtech.musictheorymaster.model.JazzHarmonyEngine
import au.curatedtech.musictheorymaster.model.JazzKeyCenter
import au.curatedtech.musictheorymaster.model.JazzProgressionStyle
import au.curatedtech.musictheorymaster.model.LeftHandShell
import au.curatedtech.musictheorymaster.model.MelodicDictationEngine
import au.curatedtech.musictheorymaster.model.MetricModulationEngine
import au.curatedtech.musictheorymaster.model.MicrotonalEdoEngine
import au.curatedtech.musictheorymaster.model.MockExamGenerator
import au.curatedtech.musictheorymaster.model.MockExamScorer
import au.curatedtech.musictheorymaster.model.ModalInterchangeEngine
import au.curatedtech.musictheorymaster.model.ModulationLabEngine
import au.curatedtech.musictheorymaster.model.MusicalTermsCatalog
import au.curatedtech.musictheorymaster.model.NegativeHarmonyEngine
import au.curatedtech.musictheorymaster.model.NegativeHarmonyPreset
import au.curatedtech.musictheorymaster.model.OrchestralInstrumentCatalog
import au.curatedtech.musictheorymaster.model.OrchestralScoreReadingEngine
import au.curatedtech.musictheorymaster.model.OrchestrationVoicingEngine
import au.curatedtech.musictheorymaster.model.OrnamentationLabEngine
import au.curatedtech.musictheorymaster.model.PhraseDifficulty
import au.curatedtech.musictheorymaster.model.PlrTransform
import au.curatedtech.musictheorymaster.model.PolychordVoicingEngine
import au.curatedtech.musictheorymaster.model.PolyrhythmEngine
import au.curatedtech.musictheorymaster.model.PolyrhythmRatio
import au.curatedtech.musictheorymaster.model.PostTonalHarmonyEngine
import au.curatedtech.musictheorymaster.model.ProgressionBuilderEngine
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.ReductionLevel
import au.curatedtech.musictheorymaster.model.ReharmPreset
import au.curatedtech.musictheorymaster.model.RhythmTile
import au.curatedtech.musictheorymaster.model.RhythmicDictationEngine
import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import au.curatedtech.musictheorymaster.model.SatbPartWritingEngine
import au.curatedtech.musictheorymaster.model.SatbVoice
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
import au.curatedtech.musictheorymaster.model.ScalaParseResult
import au.curatedtech.musictheorymaster.model.ScalaTuningEngine
import au.curatedtech.musictheorymaster.model.SchenkerianReductionEngine
import au.curatedtech.musictheorymaster.model.ScoreClefType
import au.curatedtech.musictheorymaster.model.SerialForm
import au.curatedtech.musictheorymaster.model.SerialMatrixEngine
import au.curatedtech.musictheorymaster.model.SightReadingEtudeEngine
import au.curatedtech.musictheorymaster.model.SightSingingEngine
import au.curatedtech.musictheorymaster.model.SolfegePhraseMode
import au.curatedtech.musictheorymaster.model.SpeciesCounterpointEngine
import au.curatedtech.musictheorymaster.model.TonnetzChromaticEngine
import au.curatedtech.musictheorymaster.model.TransposingInstrument
import au.curatedtech.musictheorymaster.model.TranspositionDirection
import au.curatedtech.musictheorymaster.model.TranspositionEngine
import au.curatedtech.musictheorymaster.model.TriadState
import au.curatedtech.musictheorymaster.model.UpperStructureType
import au.curatedtech.musictheorymaster.model.VoicingDistribution
import au.curatedtech.musictheorymaster.model.WalkingBassEngine
import au.curatedtech.musictheorymaster.model.WalkingBassPreset
import au.curatedtech.musictheorymaster.model.WalkingBassStyle
import au.curatedtech.musictheorymaster.model.WorldScalesEngine
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.widget.WidgetDeepLinkTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.time.LocalDate
import kotlin.math.abs

class SecurityHardeningTest {

    @Test
    fun progressBackupCodecRejectsMaliciousOversizedDeepAndWrongAppPayloads() {
        assertTrue(ProgressBackupCodec.decodeAndValidate("") is BackupImportResult.Failure)
        assertTrue(ProgressBackupCodec.decodeAndValidate("not json") is BackupImportResult.Failure)

        val oversized = "{\"appId\":\"au.curatedtech.musictheorymaster\",\"schemaVersion\":1,\"learnerName\":\"" +
            "A".repeat(ProgressBackupCodec.MAX_BACKUP_BYTES + 10) + "\"}"
        assertTrue(ProgressBackupCodec.decodeAndValidate(oversized) is BackupImportResult.Failure)

        val tooDeep = "{\"appId\":\"au.curatedtech.musictheorymaster\",\"schemaVersion\":1,\"x\":" +
            "{\"a\":".repeat(12) + "1" + "}".repeat(12) + "}"
        assertTrue(ProgressBackupCodec.decodeAndValidate(tooDeep) is BackupImportResult.Failure)

        val wrongApp = "{\"appId\":\"com.evil.other\",\"schemaVersion\":1}"
        assertTrue(ProgressBackupCodec.decodeAndValidate(wrongApp) is BackupImportResult.Failure)

        val wrongVersion = "{\"appId\":\"au.curatedtech.musictheorymaster\",\"schemaVersion\":99}"
        assertTrue(ProgressBackupCodec.decodeAndValidate(wrongVersion) is BackupImportResult.Failure)

        val streamFail = ProgressBackupCodec.readBoundedUtf8(
            ByteArrayInputStream(ByteArray(ProgressBackupCodec.MAX_BACKUP_BYTES + 64) { 'x'.code.toByte() }),
        )
        assertTrue(streamFail.isFailure)
    }

    @Test
    fun progressBackupCodecClampsTamperedNumbersAndFiltersInvalidAllowlistIds() {
        val encoded = ProgressBackupCodec.encode(UserProgress())
        val tampered = encoded
            .replace("\"xpTotal\": 1280", "\"xpTotal\": -999")
            .replace("\"earCorrect\": 91", "\"earCorrect\": 9999")
            .replace("\"activeLessonId\": \"unit_3_major_scale\"", "\"activeLessonId\": \"../evil_lesson\"")
            .replace("\"activeKeyId\": \"C\"", "\"activeKeyId\": \"H_sharp\"")
            .replace("\"synthVoiceId\": \"grand\"", "\"synthVoiceId\": \"shell_exec\"")
            .replace("\"lastPracticeDateIso\": \"\"", "\"lastPracticeDateIso\": \"9999-99-99\"")

        val result = ProgressBackupCodec.decodeAndValidate(tampered)
        assertTrue(result is BackupImportResult.Success)
        val clean = (result as BackupImportResult.Success).progress
        assertEquals(0, clean.xpTotal)
        assertTrue(clean.earCorrect <= clean.earTotal)
        assertEquals("unit_3_major_scale", clean.activeLessonId)
        assertEquals("C", clean.activeKeyId)
        assertEquals("grand", clean.synthVoiceId)
        assertEquals("", clean.lastPracticeDateIso)
    }

    @Test
    fun learnerSanitizerAndSearchQueryStripBidiControlAndNullCharacters() {
        val maliciousName = "\u0000\u202EAdmin\r\n<script>\u0008\tUser_Long_Overflow_Name"
        val cleanName = LearnerProfileSanitizer.sanitizeLearnerName(maliciousName)
        assertTrue(cleanName.length <= LearnerProfileSanitizer.MAX_LEARNER_NAME_LENGTH)
        assertTrue('\u202E' !in cleanName && '\u0000' !in cleanName && '\n' !in cleanName)

        val query = "Blues\u0000\n\u202E" + "x".repeat(120)
        val cleanQuery = LearnerProfileSanitizer.sanitizeSearchQuery(query)
        assertEquals(LearnerProfileSanitizer.MAX_SEARCH_QUERY_LENGTH, cleanQuery.length)
        assertTrue('\u0000' !in cleanQuery && '\n' !in cleanQuery)
    }

    @Test
    fun weakSpotTrackerCapsStorageAndSanitizesDelimiters() {
        var list = emptyList<WeakSpotRecord>()
        repeat(WeakSpotTracker.MAX_STORED_RECORDS + 30) { idx ->
            list = WeakSpotTracker.recordOutcome(
                records = list,
                itemKey = "item|$idx\ninj",
                category = WeakSpotCategory.Note,
                label = "Note|$idx\r\n",
                correct = false,
                todayEpochDay = 20_500L + idx,
            )
        }
        assertEquals(WeakSpotTracker.MAX_STORED_RECORDS, list.size)
        assertTrue(list.none { '|' in it.itemKey || '\n' in it.label })
    }

    @Test
    fun midiParserAndPianoSynthesizerResistOutOfBoundsAndHugeInputs() {
        // Out of bounds MIDI pitch 10 and 127 ignored, huge length bounded
        val badMidi = byteArrayOf(0x90.toByte(), 5, 100, 0x90.toByte(), 125, 100, 0x90.toByte(), 60, 80)
        val parsed = MidiMessageParser.parse(badMidi)
        assertEquals(1, parsed.size)
        assertEquals(60, parsed.first().midiNote)

        // Synthesizer clamps huge chord polyphony & absurd durations cleanly without OOM
        val extremeChord = PianoSynthesizer.synthesizeChord(
            midiNotes = List(100) { 60 + (it % 12) } + listOf(-50, 999),
            durationMs = 999_999,
            arpeggioDelayMs = 50_000,
        )
        assertEquals(10 * PianoSynthesizer.DEFAULT_SAMPLE_RATE, extremeChord.size)

        val extremeSeq = PianoSynthesizer.synthesizeSequence(
            chords = List(200) { listOf(60) },
            stepDurationMs = 999_999,
            gapMs = 99_999,
        )
        assertTrue(extremeSeq.size <= 64 * (5 * PianoSynthesizer.DEFAULT_SAMPLE_RATE + PianoSynthesizer.DEFAULT_SAMPLE_RATE))
    }

    @Test
    fun backupCodecSha256VerifiesUntamperedAndFlagsOrRejectsTamperedPayloads() {
        val original = UserProgress(
            xpTotal = 1850,
            bestExamScores = mapOf(1 to 92, 2 to 81),
            concertA4Hz = 442,
        )
        val encoded = ProgressBackupCodec.encode(original)
        assertTrue(encoded.contains("\"integritySha256\""))

        val strictValid = ProgressBackupCodec.decodeAndValidate(encoded, requireValidChecksum = true)
        assertTrue(strictValid is BackupImportResult.Success)
        val okSuccess = strictValid as BackupImportResult.Success
        assertTrue(okSuccess.integrityVerified)
        assertFalse(okSuccess.integrityTampered)
        assertEquals(92, okSuccess.progress.bestExamScores[1])
        assertEquals(442, okSuccess.progress.concertA4Hz)

        val tampered = encoded.replace("\"xpTotal\": 1850", "\"xpTotal\": 99999")
        val strictFail = ProgressBackupCodec.decodeAndValidate(tampered, requireValidChecksum = true)
        assertTrue(strictFail is BackupImportResult.Failure)

        val lenientTampered = ProgressBackupCodec.decodeAndValidate(tampered, requireValidChecksum = false)
        assertTrue(lenientTampered is BackupImportResult.Success)
        val lenientSuccess = lenientTampered as BackupImportResult.Success
        assertFalse(lenientSuccess.integrityVerified)
        assertTrue(lenientSuccess.integrityTampered)
        assertTrue(lenientSuccess.warnings.isNotEmpty())

        val legacyWithoutSha = "{\"appId\":\"au.curatedtech.musictheorymaster\",\"schemaVersion\":1,\"xpTotal\":500}"
        val legacyStrict = ProgressBackupCodec.decodeAndValidate(legacyWithoutSha, requireValidChecksum = true)
        assertTrue(legacyStrict is BackupImportResult.Failure)
        val legacyCompat = ProgressBackupCodec.decodeAndValidate(legacyWithoutSha, requireValidChecksum = false)
        assertTrue(legacyCompat is BackupImportResult.Success)
        assertFalse((legacyCompat as BackupImportResult.Success).integrityVerified)
    }

    @Test
    fun v4ModelsAndAnalyticsResistMalformedDatesNegativeTimesAndOversizedInputs() {
        val presets = (1..20).map { i ->
            CustomProgressionPreset(
                id = "bad\n|id$i",
                name = "Prog\u0000\u202E#$i",
                slots = List(20) { ProgressionSlot("nonexistent_token") },
            )
        }
        val encodedProg = ProgressionBuilderEngine.encodePresets(presets)
        assertTrue(ProgressionBuilderEngine.decodePresets(encodedProg).isEmpty())

        assertEquals(415.0, PianoSynthesizer.midiToFrequency(69, concertA4Hz = -50.0), 0.01)
        val drone = PianoSynthesizer.synthesizeDroneLoop(rootMidi = 999, includeFifth = true, concertA4Hz = 999.0)
        assertEquals(2 * PianoSynthesizer.DEFAULT_SAMPLE_RATE, drone.size)
        assertTrue(drone.maxOf { abs(it.toInt()) } <= 30_000)

        assertEquals(40, GuitarFretboardMapper.midiForStringAndFret(99, -9))

        val g1Questions = MockExamGenerator.generateExam(ExamGrade.Grade1)
        val graded = MockExamScorer.gradeExam(
            grade = ExamGrade.Grade1,
            questions = g1Questions,
            selectedAnswers = mapOf(0 to 999, 1 to -5),
            elapsedSec = 99_999,
        )
        assertEquals(ExamGrade.Grade1.timeLimitSec, graded.elapsedSec)
        assertEquals(0, graded.correctCount)

        val heatmap = StudyAnalyticsEngine.buildHeatmap(
            practicedDatesIso = setOf("invalid", "", "2026-12-03"),
            today = LocalDate.of(2026, 12, 3),
            days = 999,
        )
        assertEquals(StudyAnalyticsEngine.MAX_HEATMAP_DAYS, heatmap.size)
        assertTrue(heatmap.last().practiced)
    }

    @Test
    fun v5ThemeModeIntegrityCsvInjectionDefenseAndAnalyzerFuzzingHold() {
        val original = UserProgress(
            learnerName = "=HYPERLINK(\"x\")",
            themeModeId = AppThemeMode.SheetMusicLight.id,
            weakSpotRecords = listOf(
                WeakSpotRecord(
                    itemKey = "term_1",
                    category = WeakSpotCategory.Terms,
                    label = "\t+cmd|'/C calc'!A0",
                    attempts = 4,
                    misses = 2,
                    consecutiveCorrect = 0,
                    lastSeenEpochDay = 20_500L,
                ),
            ),
        )
        val encoded = ProgressBackupCodec.encode(original)
        val valid = ProgressBackupCodec.decodeAndValidate(encoded, requireValidChecksum = true)
        assertTrue(valid is BackupImportResult.Success)
        assertEquals(AppThemeMode.SheetMusicLight, (valid as BackupImportResult.Success).progress.themeMode)

        val tamperedTheme = encoded.replace("\"themeModeId\": \"sheet_light\"", "\"themeModeId\": \"high_contrast\"")
        assertTrue(ProgressBackupCodec.decodeAndValidate(tamperedTheme, requireValidChecksum = true) is BackupImportResult.Failure)

        val maliciousTheme = encoded.replace("\"themeModeId\": \"sheet_light\"", "\"themeModeId\": \"../javascript:alert(1)\"")
        val clamped = ProgressBackupCodec.decodeAndValidate(maliciousTheme, requireValidChecksum = false) as BackupImportResult.Success
        assertEquals(AppThemeMode.MidnightDark, clamped.progress.themeMode)

        val csv = ProgressReportExporter.exportCsvReport(original, "2026-12-03")
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"x\"\")\""))
        assertTrue(csv.contains("\"' +cmd|'/C calc'!A0\""))
        assertEquals("\"'  =1+1\"", ProgressReportExporter.sanitizeCsvCell("  =1+1"))

        val emptyAnalysis = ChordScaleAnalyzer.analyze(emptyList())
        assertEquals(0, emptyAnalysis.selectedNoteLabels.size)
        assertEquals(null, emptyAnalysis.primaryChord)

        val overload = ChordScaleAnalyzer.analyze((-100..200).toList())
        assertEquals(ChordScaleAnalyzer.MAX_NOTES, overload.selectedNoteLabels.size)

        val shifted = TranspositionEngine.transposeNote(
            sourceMidi = -50,
            instrument = TransposingInstrument.Custom,
            direction = TranspositionDirection.ConcertToWritten,
            customSemitoneDelta = 999,
        )
        assertEquals(PianoSynthesizer.MIN_MIDI_NOTE, shifted.sourceMidi)
        assertEquals(12, shifted.semitoneDelta)

        val cleanSearch = MusicalTermsCatalog.search(
            query = "\u0000\u202E\n" + "a".repeat(200),
            maxGrade = 99,
        )
        assertTrue(cleanSearch.isEmpty())
    }

    @Test
    fun v6CustomDecksWidgetTargetsSatbPolyrhythmAndCapoResistMaliciousOrExtremeInputs() {
        // 1. CustomStudyDeckEngine: XSS/control/Bidi titles, >20 decks cap, SHA-256 tamper & oversize rejection
        val sanitizedTitle = CustomStudyDeckEngine.sanitizeTitle("<Homework> \u0000\u202E{Set}|;\n")
        assertEquals("Homework Set", sanitizedTitle)
        assertTrue('\u202E' !in sanitizedTitle && '\u0000' !in sanitizedTitle)
        val decks = (1..28).map { i ->
            CustomStudyDeck(
                id = "id/../$i",
                title = "Deck $i <script>",
                topics = setOf(CustomDeckTopic.Intervals),
                targetGrade = 99,
                questionCount = 500,
            )
        }
        val compact = CustomStudyDeckEngine.encodeDecksCompact(decks)
        val decoded = CustomStudyDeckEngine.decodeDecksCompact(compact)
        assertEquals(CustomStudyDeckEngine.MAX_SAVED_DECKS, decoded.size)
        assertTrue(decoded.all { it.targetGrade == 8 && it.questionCount == 25 && '<' !in it.title })

        val exported = CustomStudyDeckEngine.exportDecksJson(decoded.take(2))
        assertTrue(CustomStudyDeckEngine.importDecksJson(exported) is CustomDeckImportResult.Success)
        assertTrue(
            CustomStudyDeckEngine.importDecksJson(exported.replace("Deck 1", "Injected"))
                is CustomDeckImportResult.Failure,
        )
        assertTrue(
            CustomStudyDeckEngine.importDecksJson("{" + "\"a\":\"" + "X".repeat(70_000) + "\"}")
                is CustomDeckImportResult.Failure,
        )

        // 2. WidgetDeepLinkTarget strict allowlist against path traversal & injection
        assertNull(WidgetDeepLinkTarget.parseOrNull("../settings"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("path;rm -rf /"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("javascript:alert(1)"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("speed_reader".repeat(5)))
        assertEquals(WidgetDeepLinkTarget.SatbLab, WidgetDeepLinkTarget.parseOrNull("satb_lab"))

        // 3. SatbVoiceLeadingEngine bounds & empty safety
        assertTrue(SatbVoiceLeadingEngine.analyzeProgression(emptyList()).isEmpty())
        val extremeSatb = List(20) {
            SatbChordVoicing("?", bassMidi = -10, tenorMidi = 200, altoMidi = 10, sopranoMidi = 150)
        }
        assertTrue(SatbVoiceLeadingEngine.analyzeProgression(extremeSatb, tonicPc = -99).isNotEmpty())

        // 4. PolyrhythmEngine & GuitarFretboardMapper bounds
        assertTrue(PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.FiveAgainstFour, -999) > 0L)
        assertTrue(PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.FiveAgainstFour, 99_999) >= 25L)
        val negResult = PolyrhythmEngine.evaluateDualTapAccuracy(
            ratio = PolyrhythmRatio.ThreeAgainstTwo,
            cycleDurationMs = -50L,
            topTapOffsetsMs = listOf(-99_999L, 99_999L),
            bottomTapOffsetsMs = emptyList(),
        )
        assertTrue(negResult.combinedAccuracyPercent in 0..100)

        val capoClamped = GuitarFretboardMapper.computeCapoMapping(
            soundingRootPitchClass = -125,
            capoFret = 999,
        )
        assertEquals(11, capoClamped.capoFret)
        assertTrue(
            GuitarFretboardMapper.mapChord(
                rootPitchClass = 0,
                chordMidiNotes = listOf(60, 64, 67),
                preferFlats = false,
                instrument = FretboardInstrument.Bass4,
                capoFret = 5,
            ).all { it.stringIndex in 0..3 && it.fret >= 0 },
        )
    }

    @Test
    fun v7FeaturesResistMaliciousFuzzingBoundsAndSanitizationBypass() {
        // 1. MockExamScorer Grades 1..8 allowlist + score clamping + SHA-256 backup round-trip
        val decodedScores = MockExamScorer.decodeExamScores("9:99,0:100,-1:50,8:999,6:88,7:-20,abc:10")
        assertEquals(mapOf(6 to 88, 7 to 0, 8 to 100), decodedScores)
        assertTrue(MockExamScorer.decodeExamScores("6:88;7:92").isEmpty())

        val backupWithG8 = ProgressBackupCodec.encode(
            UserProgress(bestExamScores = mapOf(1 to 90, 6 to 85, 7 to 88, 8 to 94)),
        )
        val imported = ProgressBackupCodec.decodeAndValidate(backupWithG8, requireValidChecksum = true)
        assertTrue(imported is BackupImportResult.Success)
        val restoredScores = (imported as BackupImportResult.Success).progress.bestExamScores
        assertEquals(85, restoredScores[6])
        assertEquals(88, restoredScores[7])
        assertEquals(94, restoredScores[8])

        // 2. SpeciesCounterpointEngine resilience on empty, mismatched & extreme MIDI arrays
        assertTrue(
            SpeciesCounterpointEngine.analyze(CounterpointSpecies.First, emptyList(), emptyList()).isEmpty(),
        )
        assertTrue(
            SpeciesCounterpointEngine.analyze(CounterpointSpecies.Second, listOf(60, 62), listOf(72)).isEmpty(),
        )
        val extremeCpIssues = SpeciesCounterpointEngine.analyze(
            CounterpointSpecies.First,
            listOf(-100, 500, 60),
            listOf(999, -200, 61),
        )
        assertTrue(extremeCpIssues.isNotEmpty())

        // 3. JazzHarmonyEngine & MelodicDictationEngine fuzzing safety
        val jazzProg = JazzHarmonyEngine.buildProgression(JazzKeyCenter.Eb, JazzProgressionStyle.TritoneSub)
        assertEquals(3, jazzProg.size)
        val badDict = MelodicDictationEngine.evaluate(
            targetMidis = listOf(60, 64, 67, 72),
            enteredNoteIds = listOf("../C4", "INVALID\n", "\u0000", "C4", "EXTRA") + List(100) { "D" },
        )
        assertFalse(badDict.exactMatch)
        assertEquals(0, badDict.scorePercent)

        // 4. OrchestralInstrumentCatalog transposition safety
        assertEquals(60, OrchestralInstrumentCatalog.writtenToConcert(62, -2))

        // 5. StandardMidiWriter caps huge polyphony, out-of-range MIDI/BPM & control-char track names
        val fuzzedMidi = StandardMidiWriter.encodeChordsToMidi(
            chords = List(500) { List(50) { n -> n * 17 - 100 } },
            bpm = -99,
            beatsPerChord = 999,
            velocity = 500,
            trackName = "\u0000\u202E\n\rEvilTrack_" + "A".repeat(300),
        )
        assertTrue(fuzzedMidi.size <= StandardMidiWriter.MAX_EXPORT_BYTES)
        assertEquals('M'.code.toByte(), fuzzedMidi[0])

        // 6. PdfCertificateBuilder sanitizes formula/HTML/bidi/huge learner strings
        val hostileSpots = WeakSpotTracker.recordOutcome(
            records = emptyList(),
            itemKey = "k|1\ninj",
            category = WeakSpotCategory.Chord,
            label = "=cmd|\n\u202E<b>BadSpot</b>" + "Z".repeat(200),
            correct = false,
            todayEpochDay = 20_500L,
        )
        val cert = PdfCertificateBuilder.build(
            progress = UserProgress(
                learnerName = "\u0000\u202E<script>alert(1)</script>\r\n" + "B".repeat(500),
                xpTotal = -999,
                bestExamScores = mapOf(8 to 150, 99 to 100),
                weakSpotRecords = hostileSpots,
            ),
            generatedDateIso = "2026-12-03\n\u202E" + "X".repeat(50),
        )
        assertTrue(cert.learnerName.length <= PdfCertificateBuilder.MAX_FIELD_LEN)
        assertTrue('\u202E' !in cert.learnerName && '\n' !in cert.learnerName)
        assertTrue(cert.generatedDateLabel.length <= 24 && '\n' !in cert.generatedDateLabel)
        assertEquals(0, cert.totalXp)
        assertEquals(100, cert.gradeRows.first { it.first == 8 }.second)
        assertEquals(16, cert.verificationFingerprint.length)
    }

    @Test
    fun v8FeaturesResistCryptoTamperingXmlInjectionAndFuzzing() {
        // 1. 4th & 5th Species Counterpoint resist malformed / extreme MIDI inputs
        val bad4th = SpeciesCounterpointEngine.analyze(
            cantusMidis = listOf(60, 62, 60),
            counterpointMidis = listOf(72, 71, 200, -10, 67, 67),
            species = CounterpointSpecies.Fourth,
        )
        assertTrue(bad4th.isNotEmpty())
        val mismatched5th = SpeciesCounterpointEngine.analyze(
            cantusMidis = listOf(60, 62),
            counterpointMidis = listOf(67),
            species = CounterpointSpecies.Fifth,
        )
        assertTrue(mismatched5th.isEmpty())

        // 2. Post-Tonal Harmony Lab handles extreme ints & truncated 12-tone rows safely
        val pcOut = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(-1200, 0, 13, 600))
        assertEquals(listOf(0, 1), pcOut.primeForm)
        assertEquals(3, PostTonalHarmonyEngine.analyzePitchClassSet(listOf(-999, 0, 13, 600)).primeForm.size)
        val fallbackMatrix = PostTonalHarmonyEngine.buildTwelveToneMatrix(listOf(0, 1))
        assertEquals(12, fallbackMatrix.grid.size)

        // 3. TemperamentEngine clamps out-of-range MIDI / Concert A4 / NaN safely
        val safeFreq = TemperamentEngine.frequencyHz(
            midiNote = 999,
            temperament = HistoricalTemperament.QuarterCommaMeantone,
            rootPitchClass = -12,
            concertA4Hz = Double.NaN,
            extraCents = 9_999.0,
        )
        assertTrue(safeFreq in 20.0..8_000.0)
        assertEquals(3, TemperamentEngine.triadFrequenciesHz(-5, false, HistoricalTemperament.WerckmeisterIII).size)

        // 4. HarmonicDictationEngine rejects adversarial/oversized Roman numeral input cleanly
        val badHarm = HarmonicDictationEngine.evaluate(
            expectedRomans = listOf("I", "IV", "V7", "I"),
            enteredRomans = listOf("../I", "<script>", "\u0000", "\u202EI", "EXTRA"),
        )
        assertFalse(badHarm.exactMatch)
        assertEquals(0, badHarm.scorePercent)

        // 5. MusicXmlWriter strips control/bidi chars, escapes XML tags, and respects 64KB cap
        val fuzzedXml = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = List(500) { List(30) { idx -> idx - 20 } },
            title = "</work-title><script>&\"'\u0000\u202E" + "X".repeat(300),
            bpm = -99,
            keyFifths = 99,
        )
        assertFalse(fuzzedXml.contains("<script>"))
        assertFalse(fuzzedXml.contains('\u202E'))
        assertTrue(fuzzedXml.toByteArray(Charsets.UTF_8).size <= MusicXmlWriter.MAX_XML_BYTES)

        // 6. SightReadingEtudeEngine resists path traversal / null bytes
        assertFalse(SightReadingEtudeEngine.pitchClassMatches("../C4", 60))
        assertFalse(SightReadingEtudeEngine.pitchClassMatches("\u0000", 60))

        // 7. AdaptiveMasteryEngine clamps out-of-range telemetry & mix size
        val extremeProgress = UserProgress(xpTotal = -1, earCorrect = 999, earTotal = 1, bestSpeedAccuracy = 500)
        assertTrue(AdaptiveMasteryEngine.computeMasteryTiles(extremeProgress).all { it.scorePercent in 0..100 })
        assertEquals(10, AdaptiveMasteryEngine.buildSmartDailyMix(extremeProgress, questionCount = 999).size)

        // 8. EncryptedBackupCodec blocks AES-GCM tampering and PBKDF2 DoS iteration counts
        val sampleJson = ProgressBackupCodec.encode(UserProgress(xpTotal = 777))
        val enc = EncryptedBackupCodec.encryptJson(sampleJson, "Secur3-Cadence-Pass").getOrThrow()
        assertTrue(
            EncryptedBackupCodec.decryptToJson(
                enc.replace("\"iterations\": 120000", "\"iterations\": 9999999"),
                "Secur3-Cadence-Pass",
            ) is EncryptedBackupDecodeResult.Failure,
        )
        assertTrue(
            EncryptedBackupCodec.decryptToJson(enc, "wrong-passphrase") is EncryptedBackupDecodeResult.Failure,
        )
        val dirtyAudit = OfflinePrivacyAuditEngine.buildAudit(
            UserProgress(),
            declaredPermissions = listOf("android.permission.INTERNET"),
        )
        assertFalse(dirtyAudit.offlineVerified)
    }

    @Test
    fun v9FeaturesResistXmlBombsMidiFloodsAndProfileFuzzing() {
        // 1. ModulationLabEngine normalizes extreme pitch classes & bounds MIDI notes
        assertEquals(4, ModulationLabEngine.findSharedPivotChords(-999, 998).size)
        assertTrue(ModulationLabEngine.findSharedPivotChords(-999, 999).isEmpty())
        val modChords = ModulationLabEngine.playbackChords(ModulationLabEngine.examples.first())
        assertTrue(modChords.flatten().all { it in 36..84 })

        // 2. FugueCounterpointEngine caps oversized voice lists to 32 steps
        val fugueCheck = FugueCounterpointEngine.checkInvertibleAtOctave(
            upperMidis = List(100) { -500 },
            lowerMidis = List(100) { 999 },
        )
        assertTrue(fugueCheck.originalIntervals.size <= 32)

        // 3. TonnetzChromaticEngine enforces involution & bounded chromatic resolution
        val triad = TriadState(-999, false)
        assertTrue(triad.cleanRootPc in 0..11)
        PlrTransform.entries.forEach { op ->
            val once = TonnetzChromaticEngine.applyTransform(triad, op)
            val twice = TonnetzChromaticEngine.applyTransform(once, op)
            assertEquals(triad.cleanRootPc, twice.cleanRootPc)
            assertEquals(triad.isMinor, twice.isMinor)
        }
        val cappedChain = TonnetzChromaticEngine.applyChain(triad, List(100) { PlrTransform.P })
        assertEquals(TonnetzChromaticEngine.MAX_CHAIN_STEPS + 1, cappedChain.size)
        val chromChords = TonnetzChromaticEngine.buildChromaticResolution(-999, ChromaticChordType.GermanAug6)
        assertTrue(chromChords.flatten().all { it in 36..90 })

        // 4. RhythmicDictationEngine safely clamps tile overflow without crashes
        val eval = RhythmicDictationEngine.evaluate(
            item = RhythmicDictationEngine.items.first(),
            enteredTiles = List(200) { RhythmTile.Eighth },
        )
        assertTrue(eval.scorePercent in 0..100)

        // 5. HarmonicSeriesEngine resists NaN A4, extreme MIDI & count > 16
        val series = HarmonicSeriesEngine.computeSeries(
            fundamentalMidi = -999,
            concertA4Hz = Double.NaN,
            count = 999,
        )
        assertEquals(HarmonicSeriesEngine.MAX_HARMONICS, series.size)
        assertTrue(series.all { it.frequencyHz.isFinite() && it.frequencyHz > 20.0 })

        // 6. SafeScoreImporter rejects XXE, oversized buffers, malformed MIDI & round-trips valid exports
        val xxePayload = "<!DOCTYPE score [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><score-partwise>&xxe;</score-partwise>"
        assertTrue(SafeScoreImporter.importAuto(xxePayload.toByteArray(Charsets.UTF_8)) is ScoreImportResult.Failure)

        val oversizedScore = ByteArray(SafeScoreImporter.MAX_IMPORT_BYTES + 128) { ' '.code.toByte() }
        assertTrue(SafeScoreImporter.importAuto(oversizedScore) is ScoreImportResult.Failure)
        assertTrue(SafeScoreImporter.importAuto("MThd".toByteArray(Charsets.US_ASCII)) is ScoreImportResult.Failure)

        val badVlqMidi = byteArrayOf(
            'M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte(),
            0x00, 0x00, 0x00, 0x06,
            0x00, 0x00, 0x00, 0x01, 0x01, 0xE0.toByte(),
            'M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte(),
            0x00, 0x00, 0x00, 0x05,
            0x81.toByte(), 0x81.toByte(), 0x81.toByte(), 0x81.toByte(), 0x00,
        )
        assertTrue(SafeScoreImporter.importAuto(badVlqMidi) is ScoreImportResult.Failure)

        val validMidi = StandardMidiWriter.encodeChordsToMidi(listOf(listOf(60, 64, 67), listOf(65, 69, 72)), trackName = "SecTest")
        assertTrue(SafeScoreImporter.importAuto(validMidi) is ScoreImportResult.Success)
        val validXml = MusicXmlWriter.encodeProgressionToMusicXml(listOf(listOf(60, 64, 67)), title = "SecXml")
        assertTrue(SafeScoreImporter.importAuto(validXml.toByteArray(Charsets.UTF_8)) is ScoreImportResult.Success)

        // 7. PdfWorksheetBuilder sanitizes bidi/control chars and caps header & learner lengths
        val spec = PdfWorksheetBuilder.build(
            template = WorksheetTemplate.KeyScaleQuizWithKey,
            customHeader = "\u0000\u202E<script>" + "A".repeat(200),
            learnerName = "\u202EEvil\r\nName",
        )
        assertFalse('\u202E' in spec.title || '\u0000' in spec.title)
        assertFalse('\u202E' in spec.studentName || '\n' in spec.studentName)
        assertEquals(10, spec.quizPrompts.size)

        // 8. StudioProfileEngine blocks path traversal, enforces 5-profile & byte limits, and protects deletions
        assertNull(StudioProfileEngine.sanitizeProfileId("../root"))
        assertNull(StudioProfileEngine.sanitizeProfileId("a/b"))
        assertNull(StudioProfileEngine.sanitizeProfileId("\u0000id"))
        assertTrue(StudioProfileEngine.switchProfile(null, UserProgress(), "../root").isFailure)
        assertTrue(StudioProfileEngine.deleteProfile(null, UserProgress(), "a/b").isFailure)
        assertNull(
            StudioProfileEngine.decodeStore(
                "MTM_PROFILES_V1|profile-primary\n" + "a".repeat(StudioProfileEngine.MAX_STORE_BYTES + 16),
            ),
        )
        var storeRaw: String? = null
        var cur = UserProgress(learnerName = "Lead")
        assertTrue(StudioProfileEngine.deleteProfile(storeRaw, cur, StudioProfileEngine.DEFAULT_PROFILE_ID).isFailure)
        repeat(4) { idx ->
            val created = StudioProfileEngine.createProfile(storeRaw, cur, "Member ${idx + 2}").getOrThrow()
            storeRaw = StudioProfileEngine.encodeStore(created.first)
            cur = created.second
        }
        assertTrue(StudioProfileEngine.createProfile(storeRaw, cur, "Member 6").isFailure)
    }

    @Test
    fun v10FeaturesResistWavFloodsPinBruteForceAuditTamperingAndClefFuzzing() {
        // 1. JazzChordScaleEngine bounds MIDI registers & exports XXE-free MusicXML / valid SMF MIDI
        val lowScale = JazzChordScaleEngine.scaleMidis(-999, JazzChordScaleType.AlteredSuperLocrian, baseOctaveMidi = -500)
        val highScale = JazzChordScaleEngine.scaleMidis(9999, JazzChordScaleType.LydianDominant, baseOctaveMidi = 999)
        assertTrue(lowScale.isNotEmpty() && lowScale.all { it in 42..84 })
        assertTrue(highScale.isNotEmpty() && highScale.all { it in 42..84 })
        val reharmMidi = JazzChordScaleEngine.exportReharmMidi(-999, ReharmPreset.TritoneSub)
        assertEquals("MThd", String(reharmMidi.take(4).toByteArray(), Charsets.US_ASCII))
        val reharmXml = JazzChordScaleEngine.exportReharmMusicXml(9999, ReharmPreset.ColtraneCycle)
        assertTrue("<score-partwise" in reharmXml)
        assertFalse("<!DOCTYPE" in reharmXml || "<!ENTITY" in reharmXml)

        // 2. OrnamentationLabEngine handles unknown IDs, NaN/Inf tempo multipliers, and event/duration bounds
        val fallbackOrn = OrnamentationLabEngine.specById("../../etc")
        assertEquals(OrnamentationLabEngine.catalog.first().id, fallbackOrn.id)
        val nanEvents = OrnamentationLabEngine.realizeEvents(fallbackOrn, rootMidi = -100, tempoMultiplier = Double.NaN)
        val infEvents = OrnamentationLabEngine.realizeEvents(fallbackOrn, rootMidi = 500, tempoMultiplier = Double.POSITIVE_INFINITY)
        assertTrue(nanEvents.size <= OrnamentationLabEngine.MAX_EVENTS)
        assertTrue(infEvents.size <= OrnamentationLabEngine.MAX_EVENTS)
        assertTrue((nanEvents + infEvents).all { ev -> ev.durationMs in 45..1_800 && ev.midiNotes.all { it in 46..84 } })

        // 3. ModalInterchangeEngine caps slot flood at MAX_SLOTS and exports safe MIDI/MusicXML
        val fallbackChord = ModalInterchangeEngine.optionById("missing")
        assertEquals(ModalInterchangeEngine.catalog.first().id, fallbackChord.id)
        val cappedProg = ModalInterchangeEngine.progressionMidis(-99, List(30) { fallbackChord })
        assertEquals(ModalInterchangeEngine.MAX_SLOTS, cappedProg.size)
        val modalMidi = ModalInterchangeEngine.exportMidi(-99, ModalInterchangeEngine.defaultProgression())
        assertEquals("MThd", String(modalMidi.take(4).toByteArray(), Charsets.US_ASCII))
        val modalXml = ModalInterchangeEngine.exportMusicXml(999, ModalInterchangeEngine.defaultProgression())
        assertFalse("<!DOCTYPE" in modalXml || "<!ENTITY" in modalXml)

        // 4. ChordSightPlayingEngine caps captured polyphony at MAX_CAPTURED_VOICES, enforces bass inversion, & clamps telemetry
        var captured = emptyList<Int>()
        for (m in 0..99) {
            captured = ChordSightPlayingEngine.addCapturedMidi(captured, m)
        }
        assertEquals(ChordSightPlayingEngine.MAX_CAPTURED_VOICES, captured.size)
        assertTrue(captured.all { it in 21..108 })
        val inversionPrompt = ChordSightPlayingEngine.promptsFor(ChordPlayDifficulty.TriadInversions).first()
        val wrongBassEval = ChordSightPlayingEngine.evaluateCapture(inversionPrompt, listOf(60, 64, 67), requireInversion = true)
        assertFalse(wrongBassEval.matched)
        assertFalse(wrongBassEval.bassMatchesInversion)
        assertEquals(0L, ChordSightPlayingEngine.clampedElapsedMs(-500L))
        assertEquals(ChordSightPlayingEngine.MAX_ELAPSED_MS, ChordSightPlayingEngine.clampedElapsedMs(999_999L))
        assertEquals(0, ChordSightPlayingEngine.rollingAccuracyPercent(50, 0))

        // 5. WorldScalesEngine falls back safely and clamps NaN concert A4 & voice counts
        val fallbackScale = WorldScalesEngine.scaleById("invalid")
        assertEquals(WorldScalesEngine.catalog.first().id, fallbackScale.id)
        val worldFreqs = WorldScalesEngine.droneAndScaleFrequenciesHz(
            rootMidi = -40,
            scale = fallbackScale,
            concertA4Hz = Double.NaN,
        )
        assertTrue(worldFreqs.isNotEmpty() && worldFreqs.size <= PianoSynthesizer.MAX_CHORD_VOICES)
        assertTrue(worldFreqs.all { it.isFinite() && it in 20.0..8_000.0 })

        // 6. OrchestralScoreReadingEngine keeps all C-clef & transposing math bounded on extreme inputs
        ScoreClefType.entries.forEach { clef ->
            listOf(-99, 500).forEach { w ->
                assertTrue(OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(w, clef) in -6..14)
                assertTrue(OrchestralScoreReadingEngine.soundingConcertMidi(w, clef) in 36..96)
                assertTrue(OrchestralScoreReadingEngine.writtenFromConcertMidi(w, clef) in 36..96)
            }
        }
        val quizDeck = OrchestralScoreReadingEngine.buildQuizDeck(seed = -99, count = 999)
        assertEquals(8, quizDeck.size)
        assertTrue(quizDeck.all { it.correctIndex in it.options.indices })

        // 7. SafeWavExporter sanitizes filenames, rejects empty/oversized PCM buffers, limits peak amplitude, & writes RIFF/WAVE
        val cleanName = SafeWavExporter.sanitizeExportFileName("../../\u202Eevil/clip\\name?.wav")
        assertFalse(".." in cleanName || "/" in cleanName || "\\" in cleanName || "\u202E" in cleanName)
        assertTrue(cleanName.endsWith(".wav"))
        assertTrue(cleanName.length <= SafeWavExporter.MAX_FILENAME_CHARS)
        assertTrue(SafeWavExporter.encodePcm16ToWav(ShortArray(0)).isFailure)
        assertTrue(SafeWavExporter.encodePcm16ToWav(ShortArray(SafeWavExporter.MAX_SAMPLES + 1)).isFailure)
        val clippedInput = ShortArray(100) { Short.MAX_VALUE }
        val limitedWav = SafeWavExporter.encodePcm16ToWav(clippedInput).getOrThrow()
        val firstSample = (limitedWav[44].toInt() and 0xFF) or (limitedWav[45].toInt() shl 8)
        assertTrue(abs(firstSample) <= (32_767.0 * SafeWavExporter.MAX_PEAK_SCALE).toInt() + 1)
        val bounced = SafeWavExporter.renderPresetToWav(WavBouncePreset.CadenceProgression, concertA4Hz = Double.NaN).getOrThrow()
        assertTrue(bounced.size <= SafeWavExporter.MAX_WAV_BYTES)
        assertEquals("RIFF", String(bounced.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(bounced.sliceArray(8..11), Charsets.US_ASCII))

        // 8. StudioSecurityLockEngine enforces PIN complexity, no plaintext leakage, exponential lockout, & tamper-evident SHA-256 audit chain
        listOf("123", "1234567", "12ab").forEach { bad ->
            assertFalse(StudioSecurityLockEngine.isValidPinFormat(bad))
            assertTrue(StudioSecurityLockEngine.createPinRecord(bad).isFailure)
        }
        var rec = StudioSecurityLockEngine.createPinRecord("4829").getOrThrow()
        val encodedRec = StudioSecurityLockEngine.encodePinRecord(rec)
        assertFalse("4829" in encodedRec)
        assertNotNull(StudioSecurityLockEngine.decodePinRecord(encodedRec))

        val baseTime = 1_000_000L
        val fail1 = StudioSecurityLockEngine.verifyPin(rec, "0000", baseTime)
        rec = fail1.second
        assertEquals(PinVerifyOutcome.WrongPin(2, 0), fail1.first)

        val fail2 = StudioSecurityLockEngine.verifyPin(rec, "0001", baseTime + 100L)
        rec = fail2.second
        assertEquals(PinVerifyOutcome.WrongPin(1, 0), fail2.first)

        val fail3 = StudioSecurityLockEngine.verifyPin(rec, "0002", baseTime + 200L)
        rec = fail3.second
        assertEquals(PinVerifyOutcome.WrongPin(0, 30), fail3.first)

        val lockedCheck = StudioSecurityLockEngine.verifyPin(rec, "4829", baseTime + 5_000L)
        assertTrue(lockedCheck.first is PinVerifyOutcome.LockedOut)

        val fail4 = StudioSecurityLockEngine.verifyPin(rec, "0003", baseTime + 35_000L)
        rec = fail4.second
        assertEquals(PinVerifyOutcome.WrongPin(0, 60), fail4.first)

        val unlocked = StudioSecurityLockEngine.verifyPin(rec, "4829", baseTime + 100_000L)
        assertEquals(PinVerifyOutcome.Success, unlocked.first)
        assertEquals(0, unlocked.second.failedAttempts)

        assertNull(StudioSecurityLockEngine.decodePinRecord("MTM_PIN_V1|" + "a".repeat(StudioSecurityLockEngine.MAX_PIN_RECORD_BYTES)))
        assertNull(StudioSecurityLockEngine.decodeAuditLog("MTM_AUDIT_V1\n" + "a".repeat(StudioSecurityLockEngine.MAX_AUDIT_BYTES)))

        var audit = emptyList<au.curatedtech.musictheorymaster.data.SecurityAuditEntry>()
        repeat(55) { i ->
            audit = StudioSecurityLockEngine.appendAuditEntry(
                existing = audit,
                timestampIso = "2026-12-03T12:00:${(i % 60).toString().padStart(2, '0')}Z",
                category = "SEC|\n\u202E",
                summary = "Reset|\u202Eattack-$i",
            )
        }
        assertEquals(StudioSecurityLockEngine.MAX_AUDIT_ENTRIES, audit.size)
        assertTrue(audit.all { '\u202E' !in it.summary && '|' !in it.summary && '|' !in it.category })
        assertTrue(StudioSecurityLockEngine.verifyAuditChain(audit))
        val encodedAudit = StudioSecurityLockEngine.encodeAuditLog(audit)
        assertEquals(audit, StudioSecurityLockEngine.decodeAuditLog(encodedAudit))
        val tampered = audit.toMutableList().apply {
            this[0] = this[0].copy(summary = "Tampered event")
        }
        assertFalse(StudioSecurityLockEngine.verifyAuditChain(tampered))
    }

    @Test
    fun v11FeaturesResistSerialFuzzingAbcReDosTuningNaNAndCertForgery() {
        // 1. SerialMatrixEngine enforces strict 0..11 bijections on poisoned inputs & valid exports
        val fuzzedRow = SerialMatrixEngine.sanitizeRow(listOf(-999, 42, 42, 7, 1000))
        assertTrue(SerialMatrixEngine.isValidToneRow(fuzzedRow))
        val serialMatrix = SerialMatrixEngine.buildMatrix(fuzzedRow)
        assertTrue(serialMatrix.size == 12 && serialMatrix.all { SerialMatrixEngine.isValidToneRow(it) })
        assertTrue(SerialMatrixEngine.rowToMidis(fuzzedRow, baseOctaveMidi = -200).all { it in 48..84 })
        val serialXml = SerialMatrixEngine.exportMusicXml("<evil>\u202ERow", fuzzedRow)
        assertFalse("<!DOCTYPE" in serialXml || "<!ENTITY" in serialXml)

        // 2. SatbPartWritingEngine keeps Bass locked, bounds S/A/T ranges, and caps progression size
        val pwEx = SatbPartWritingEngine.exercises.first()
        val lockedBass = SatbPartWritingEngine.nudgeVoice(pwEx.startingChords, 0, SatbVoice.Bass, 7)
        assertEquals(pwEx.startingChords[0].bassMidi, lockedBass[0].bassMidi)
        var raisedSoprano = pwEx.startingChords
        repeat(10) {
            raisedSoprano = SatbPartWritingEngine.nudgeVoice(raisedSoprano, 0, SatbVoice.Soprano, 12)
        }
        assertTrue(raisedSoprano[0].sopranoMidi in SatbVoice.Soprano.minMidi..SatbVoice.Soprano.maxMidi)
        val longGrade = SatbPartWritingEngine.gradeExercise(pwEx, List(24) { pwEx.referenceChords.first() })
        assertTrue(longGrade.scorePercent in 0..100)

        // 3. NegativeHarmonyEngine extreme mod-12 inputs and involutions stay safe
        for (rawTonic in listOf(-999, -1, 0, 7, 1024)) {
            val twice = NegativeHarmonyEngine.mirrorPc(
                NegativeHarmonyEngine.mirrorPc(rawTonic + 5, rawTonic),
                rawTonic,
            )
            assertEquals(NegativeHarmonyEngine.normalizePc(rawTonic + 5), twice)
            val (_, negSlots) = NegativeHarmonyEngine.buildComparison(rawTonic, NegativeHarmonyPreset.PachelbelCircle)
            assertTrue(negSlots.size <= NegativeHarmonyEngine.MAX_SLOTS)
            assertTrue(negSlots.all { s -> s.midis.all { it in 46..78 } })
        }

        // 4. WalkingBassEngine strictly bounds bass register (MIDI 28..55) & max 32 beats
        val wbBeats = WalkingBassEngine.generateLine(
            keyRootPc = -88,
            preset = WalkingBassPreset.BaroqueGround,
            barStyles = List(20) { WalkingBassStyle.DominantEnclosure },
        )
        assertTrue(wbBeats.size <= WalkingBassEngine.MAX_BEATS)
        assertTrue(wbBeats.all { it.bassMidi in WalkingBassEngine.MIN_BASS_MIDI..WalkingBassEngine.MAX_BASS_MIDI })

        // 5. MetricModulationEngine guards divide-by-zero, non-positive ratios, BPM extremes, and <= 64 events
        assertEquals(MetricModulationEngine.MIN_BPM, MetricModulationEngine.computeTargetBpm(-500, 1, 0))
        assertEquals(MetricModulationEngine.MAX_BPM, MetricModulationEngine.computeTargetBpm(9999, 10, 1))
        val modEvents = MetricModulationEngine.buildTransitionEvents(
            preset = MetricModulationEngine.presets.last(),
            sourceBpm = 999,
            targetOnly = false,
        )
        assertTrue(modEvents.size <= MetricModulationEngine.MAX_EVENTS)
        assertTrue(modEvents.all { it.durationMs in 55..1_800 })

        // 6. AcousticTuningEngine clamps NaN/Inf/extreme cents and frequencies safely
        val nanFreqs = AcousticTuningEngine.dyadFrequenciesHz(
            rootMidi = 999,
            interval = PureTuningInterval.MinorThird,
            centsOffset = Double.NaN,
            concertA4Hz = Double.NEGATIVE_INFINITY,
        )
        assertTrue(nanFreqs.all { it.isFinite() && it in 20.0..8_000.0 })
        assertTrue(AcousticTuningEngine.beatRateHz(60, PureTuningInterval.Octave, Double.POSITIVE_INFINITY, Double.NaN) >= 0.0)

        // 7. AbcNotationEngine prevents ReDoS with pathological quotes/brackets, strips bidi, and caps size/notes/bars
        val unterminatedQuotes = "T:Fuzz\u202E\nK:C\n" + "\"".repeat(2_000) + " C D E F |"
        val parsedPathological = AbcNotationEngine.parse(unterminatedQuotes)
        assertTrue(parsedPathological is AbcParseResult.Success)
        val okScore = (parsedPathological as AbcParseResult.Success).score
        assertFalse('\u202E' in okScore.title)
        assertTrue(AbcNotationEngine.parse("K:C\n" + "C".repeat(AbcNotationEngine.MAX_ABC_BYTES + 128)) is AbcParseResult.Failure)
        assertTrue(AbcNotationEngine.parse("K:C\n" + "C ".repeat(AbcNotationEngine.MAX_NOTES + 10)) is AbcParseResult.Failure)
        assertTrue(AbcNotationEngine.parse("K:C\n" + "C|".repeat(AbcNotationEngine.MAX_BARS + 5)) is AbcParseResult.Failure)

        // 8. SignedCertificateEngine prevents forgery, payload tampering, bidi injection, short secrets, & oversize payloads
        val validToken = SignedCertificateEngine.issueToken(
            UserProgress(learnerName = "Sec\u202E|User", xpTotal = 4200, streakDays = 30),
            studioSecret = "Strong-Passphrase-11",
            issuedDateIso = "2026-12-03",
        ).getOrThrow()
        assertFalse("Strong-Passphrase-11" in validToken)
        val verified = SignedCertificateEngine.verifyToken(validToken, "Strong-Passphrase-11")
        assertTrue(verified is CertificateVerifyResult.Valid)
        val verifiedClaims = (verified as CertificateVerifyResult.Valid).claims
        assertFalse('\u202E' in verifiedClaims.learnerName || '|' in verifiedClaims.learnerName)

        assertTrue(SignedCertificateEngine.verifyToken(validToken, "Wrong-Passphrase-11") is CertificateVerifyResult.Invalid)
        val forgedHeader = "MTM-CERT-V2" + validToken.removePrefix(SignedCertificateEngine.CERT_HEADER)
        assertTrue(SignedCertificateEngine.verifyToken(forgedHeader, "Strong-Passphrase-11") is CertificateVerifyResult.Invalid)
        val tamperedMac = validToken.dropLast(2) + "AA"
        if (tamperedMac != validToken) {
            assertTrue(SignedCertificateEngine.verifyToken(tamperedMac, "Strong-Passphrase-11") is CertificateVerifyResult.Invalid)
        }
        assertTrue(SignedCertificateEngine.issueToken(UserProgress(), "123").isFailure)
        assertTrue(
            SignedCertificateEngine.verifyToken(
                "MTM-CERT-V1|" + "a".repeat(SignedCertificateEngine.MAX_TOKEN_BYTES),
                "Strong-Passphrase-11",
            ) is CertificateVerifyResult.Invalid,
        )
    }

    @Test
    fun v12FeaturesResistSchenkerBoundsScalaReDosEdoNaNAndIntegrityFuzzing() {
        // 1. SchenkerianReductionEngine bounds MIDI outputs
        val ex = SchenkerianReductionEngine.excerpts.first()
        val seq = SchenkerianReductionEngine.compareAllLevelsSequence(ex)
        assertTrue(seq.isNotEmpty() && seq.size <= 32)

        // 2. OrchestrationVoicingEngine & PolychordVoicingEngine clamp negative/huge pitch classes & emit clean MusicXML
        val card = OrchestrationVoicingEngine.scoreEnsemble(
            ChamberEnsemble.BrassQuartet,
            VoicingDistribution.Interlocking,
            keyRootPc = -999,
        )
        assertEquals(4, card.assignments.size)
        val orchXml = OrchestrationVoicingEngine.exportMusicXml("\u202EBla", card)
        assertFalse("<!ENTITY" in orchXml)

        val poly = PolychordVoicingEngine.buildVoicing(999, LeftHandShell.Dom7Shell, UpperStructureType.UstMajorVI)
        assertTrue(poly.combinedMidis.size in 4..8)
        assertFalse("<!ENTITY" in PolychordVoicingEngine.exportMusicXml(poly))

        // 3. SightSingingEngine & AsymmetricGrooveEngine clamp keys, seeds, BPM, & event count
        val phrase = SightSingingEngine.generatePhrase(-77, SolfegePhraseMode.HarmonicMinor, PhraseDifficulty.Chromatic, -42)
        assertTrue(phrase.steps.isNotEmpty())
        assertFalse("<!ENTITY" in SightSingingEngine.exportMusicXml(phrase))

        val groove = AsymmetricGrooveEngine.buildPattern(AsymmetricGroovePreset.SonClave32, bpm = -500, bars = 9)
        assertEquals(AsymmetricGrooveEngine.MIN_BPM, groove.bpm)
        assertTrue(AsymmetricGrooveEngine.toExpressiveEvents(groove).size <= AsymmetricGrooveEngine.MAX_EVENTS)

        // 4. MicrotonalEdoEngine rejects NaN/Inf/zero-division
        val safeHz = MicrotonalEdoEngine.stepFrequencyHz(Double.NaN, 0, -5)
        assertTrue(safeHz.isFinite() && safeHz in MicrotonalEdoEngine.MIN_FREQ_HZ..MicrotonalEdoEngine.MAX_FREQ_HZ)
        assertTrue(MicrotonalEdoEngine.exportWav(listOf(Double.NaN, Double.POSITIVE_INFINITY)).isFailure)

        // 5. ScalaTuningEngine resists ReDoS, oversize inputs, >24 degrees, div-by-zero, and BiDi overrides
        val pathologicalComments = "! " + "a! ".repeat(500) + "\nTest\u202E\n2\n3/2\n2/1\n"
        val parsedPathological = ScalaTuningEngine.parse(pathologicalComments)
        assertTrue(parsedPathological is ScalaParseResult.Success)
        assertFalse('\u202E' in (parsedPathological as ScalaParseResult.Success).scale.description)
        assertTrue(ScalaTuningEngine.parse("Div0\n1\n3/0\n") is ScalaParseResult.Failure)
        assertTrue(ScalaTuningEngine.parse("OverBytes\n1\n2/1\n" + "!".repeat(ScalaTuningEngine.MAX_SCL_BYTES)) is ScalaParseResult.Failure)

        // 6. StudioIntegrityEngine SHA-256 digest is deterministic, tamper-sensitive, and leaks no secrets
        val repA = StudioIntegrityEngine.computeReport(UserProgress(xpTotal = 900), StudioPinStatus(isEnabled = true), SecurityAuditSnapshot())
        val repB = StudioIntegrityEngine.computeReport(UserProgress(xpTotal = 900), StudioPinStatus(isEnabled = true), SecurityAuditSnapshot())
        val repTampered = StudioIntegrityEngine.computeReport(
            UserProgress(xpTotal = 900),
            StudioPinStatus(isEnabled = true),
            SecurityAuditSnapshot(chainVerified = false),
        )
        assertEquals(64, repA.stateFingerprintHex.length)
        assertEquals(repA.stateFingerprintHex, repB.stateFingerprintHex)
        assertFalse(repA.stateFingerprintHex == repTampered.stateFingerprintHex)
        val samplePin = StudioSecurityLockEngine.createPinRecord("7391").getOrThrow()
        val manifest = StudioIntegrityEngine.exportIntegrityManifest(repA, "2026-12-03")
        assertFalse(
            "PBKDF2" in manifest ||
                "MTM_PIN_V1" in manifest ||
                samplePin.saltB64 in manifest ||
                samplePin.hashB64 in manifest ||
                "7391" in manifest,
        )
    }

    @Test
    fun v13FeaturesResistSchemaBoundsCanonOverflowFretSpanTimbreNaNScoreXxeAndRecoveryTamper() {
        // 1. PartimentoSchemaEngine clamps key indices & emits clean MusicXML/MIDI
        val partLow = PartimentoSchemaEngine.buildSchema(GalantSchemaType.Romanesca, keyIndex = -99)
        val partHigh = PartimentoSchemaEngine.buildSchema(GalantSchemaType.Romanesca, keyIndex = 999)
        assertTrue(partLow.steps.isNotEmpty() && partHigh.steps.isNotEmpty())
        assertFalse("<!ENTITY" in PartimentoSchemaEngine.exportMusicXml(partLow))
        val partMidi = PartimentoSchemaEngine.exportMidi(partHigh)
        assertEquals("MThd", String(partMidi.sliceArray(0..3), Charsets.US_ASCII))

        // 2. CanonCounterpointEngine clamps entry delay, caps invertible step count, & prevents XXE
        val canon = CanonCounterpointEngine.generateCanon(
            CanonCounterpointEngine.presets.first(),
            CanonType.Octave,
            entryDelaySteps = 999,
        )
        assertTrue(canon.entryDelaySteps in 1..4)
        val inv = CanonCounterpointEngine.analyzeInvertibility(
            upperMidis = List(50) { 72 },
            lowerMidis = List(50) { 60 },
            interval = InvertibleInterval.Octave8ve,
        )
        assertTrue(inv.stepAudits.size <= 12)
        assertFalse("<!ENTITY" in CanonCounterpointEngine.exportMusicXml(canon))

        // 3. ModalBitonalEarEngine clamps extreme MIDI roots safely into 36..96
        val phrygianLow = ModalBitonalEarEngine.cadenceMidi(ModalCadenceKind.Phrygian, rootMidi = -100)
        val bitonalHigh = ModalBitonalEarEngine.bitonalSplitAndStack(BitonalPairKind.PetrushkaTritone, rootMidi = 999)
        assertTrue(phrygianLow.flatten().all { it in 36..96 })
        assertTrue(bitonalHigh.flatten().all { it in 36..96 })

        // 4. HemiolaSyncopationEngine bounds BPM, cycles, and exports valid SMF MIDI
        val hemiEvents = HemiolaSyncopationEngine.toExpressiveEvents(
            HemiolaPreset.BaroqueHemiola3_4,
            bpm = -500,
            mode = HemiolaPlaybackMode.DualLanes,
            cycles = 99,
        )
        assertTrue(hemiEvents.isNotEmpty() && hemiEvents.size <= 64)
        val hemiMidi = HemiolaSyncopationEngine.exportMidi(HemiolaPreset.BaroqueHemiola3_4, bpm = 108)
        assertEquals("MThd", String(hemiMidi.sliceArray(0..3), Charsets.US_ASCII))

        // 5. FretboardVoicingEngine clamps pitch class, positionBand, fret span, and emits valid MIDI
        val voicing = FretboardVoicingEngine.solveVoicing(
            tuning = StringTuningSpec.GuitarStandard,
            rootPc = -777,
            quality = VoicingChordQuality.Maj7,
            style = VoicingStyle.Drop2Jazz,
            positionBand = 999,
        )
        assertTrue(voicing.soundingMidis.isNotEmpty())
        assertTrue(voicing.fretSpan <= FretboardVoicingEngine.MAX_FRET)
        val fretMidi = FretboardVoicingEngine.exportMidi(voicing)
        assertEquals("MThd", String(fretMidi.sliceArray(0..3), Charsets.US_ASCII))

        // 6. SpectralTimbreEngine rejects NaN/Inf fundamental & weights and bounds WAV duration
        val safeHz = SpectralTimbreEngine.safeFundamentalHz(Double.NaN)
        assertTrue(safeHz.isFinite() && safeHz in SpectralTimbreEngine.MIN_FUNDAMENTAL_HZ..SpectralTimbreEngine.MAX_FUNDAMENTAL_HZ)
        val safeWeights = SpectralTimbreEngine.sanitizeWeights(listOf(Double.NaN, Double.POSITIVE_INFINITY, -5.0, 9.0))
        assertTrue(safeWeights.all { it.isFinite() && it in 0.0..1.0 })
        val timbreWav = SpectralTimbreEngine.exportWav(
            fundamentalHz = Double.NaN,
            weights = listOf(Double.NaN, Double.POSITIVE_INFINITY),
            durationMs = 999_999,
        ).getOrThrow()
        assertEquals("RIFF", String(timbreWav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(timbreWav.sliceArray(8..11), Charsets.US_ASCII))

        // 7. ScoreStructuralAnalyzer rejects oversized & XXE payloads and verifies all 4 presets
        val oversizedScore = ByteArray(ScoreStructuralAnalyzer.MAX_ANALYZE_BYTES + 1) { 'A'.code.toByte() }
        assertTrue(ScoreStructuralAnalyzer.analyzeBytes(oversizedScore) is ScoreAnalysisResult.Failure)
        val xxeScore = """<!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreStructuralAnalyzer.analyzeText(xxeScore) is ScoreAnalysisResult.Failure)
        ScoreAnalyzerPreset.entries.forEach { preset ->
            assertTrue(ScoreStructuralAnalyzer.analyzePreset(preset) is ScoreAnalysisResult.Success)
        }

        // 8. BackupRecoveryVaultEngine enforces 256-word lexicon, checksum, oversized cap, and tamper-evident dry-run
        assertEquals(256, BackupRecoveryVaultEngine.WORD_LIST.size)
        assertEquals(256, BackupRecoveryVaultEngine.WORD_LIST.distinct().size)
        val generatedPhrase = BackupRecoveryVaultEngine.generateRecoveryPhrase()
        assertTrue(BackupRecoveryVaultEngine.verifyPhrase(generatedPhrase).isValid)
        val words = generatedPhrase.split(" ").toMutableList()
        words[words.lastIndex] = BackupRecoveryVaultEngine.WORD_LIST.first { it != words.last() }
        assertFalse(BackupRecoveryVaultEngine.verifyPhrase(words.joinToString(" ")).isValid)
        assertFalse(BackupRecoveryVaultEngine.verifyPhrase("accent ".repeat(100)).isValid)
        val selfTest = BackupRecoveryVaultEngine.runInMemorySelfTest(
            UserProgress(xpTotal = 555, completedLessonIds = setOf("unit_1_staff")),
        )
        assertTrue(selfTest is DryRunVerifyResult.Success)
        val report = (selfTest as DryRunVerifyResult.Success).report
        assertTrue(report.sha256IntegrityVerified)
        assertEquals(555, report.recoveredXpTotal)
        val encrypted = au.curatedtech.musictheorymaster.data.EncryptedBackupCodec.encryptJson(
            ProgressBackupCodec.encode(UserProgress(xpTotal = 555)),
            "correct-phrase-13",
        ).getOrThrow()
        assertTrue(BackupRecoveryVaultEngine.verifyEncryptedBackupDryRun(encrypted, "wrong-phrase-13") is DryRunVerifyResult.Failure)

        // 9. SignedCertificateEngine canonical Base64URL check always rejects trailing-char flip
        val certToken = SignedCertificateEngine.issueToken(UserProgress(xpTotal = 777), "Strong-Passphrase-13", "2026-12-03").getOrThrow()
        val flippedLast = certToken.dropLast(1) + if (certToken.last() == 'A') 'B' else 'A'
        assertTrue(SignedCertificateEngine.verifyToken(flippedLast, "Strong-Passphrase-13") is CertificateVerifyResult.Invalid)
    }

    @Test
    fun v14FeaturesResistSymmetryBoundsBjorklundOverflowFingeringAuditXxeAndRotationTamper() {
        // 1. MessiaenModesEngine clamps transposition & emits safe MIDI/MusicXML
        val messLow = MessiaenModesEngine.buildScale(MessiaenModeType.Mode3, -99)
        assertTrue(messLow.normalizedTransposition in 0..3)
        assertEquals("MThd", String(MessiaenModesEngine.exportMidi(MessiaenModeType.Mode2, 999).sliceArray(0..3), Charsets.US_ASCII))
        assertFalse("<!ENTITY" in MessiaenModesEngine.exportMusicXml(MessiaenModeType.Mode6, -5))

        // 2. RootlessCompingEngine clamps negative keys & stays in 48..76 zone
        val compSeq = RootlessCompingEngine.buildCompingSequence(
            CompingProgressionPreset.MajorTwoFiveOne,
            keyRootPc = -777,
            startForm = RootlessVoicingForm.TypeB,
        )
        assertTrue(compSeq.steps.all { st -> st.midis.all { it in 48..76 } })
        assertFalse("<!ENTITY" in RootlessCompingEngine.exportMusicXml(compSeq))

        // 3. ContrapuntalMotionEngine bounds offsets into 45..84 & preserves motion classification
        val prompts = ContrapuntalMotionEngine.allPrompts(rootOffset = 999)
        assertTrue(prompts.all { p -> p.chordsMidi.flatten().all { it in 45..84 } })
        assertEquals(ContrapuntalMotionKind.Contrary, ContrapuntalMotionEngine.classifyMotion(64, 67, 60, 57))

        // 4. EuclideanRhythmEngine clamps negative pulses, huge step counts, & caps expressive events <= 64
        val eucClamped = EuclideanRhythmEngine.bjorklund(pulses = -5, steps = 999, rotation = 100)
        assertEquals(EuclideanRhythmEngine.MAX_STEPS, eucClamped.size)
        val eucEvents = EuclideanRhythmEngine.toExpressiveEvents(eucClamped, eucClamped, bpm = 999, cycles = 99)
        assertTrue(eucEvents.isNotEmpty() && eucEvents.size <= EuclideanRhythmEngine.MAX_EVENTS)

        // 5. PianoFingeringEngine clamps negative rootPc & bounds audition MIDI sequence
        val pfSpec = PianoFingeringEngine.buildSpec(rootPc = -999, patternKind = FingeringPatternKind.MajorScale)
        assertTrue(pfSpec.rhFingers.all { it in 1..5 } && pfSpec.lhFingers.all { it in 1..5 })
        assertTrue(PianoFingeringEngine.auditionMidis(pfSpec).size <= 15)

        // 6. MotifTransformationEngine clamps MIDI 48..88 and duration 1..8
        val motif = MotifTransformationEngine.applyTransformation(
            MotifTransformationEngine.presets.first(),
            MotifTransformKind.Augmentation,
        )
        assertTrue(motif.transformedMidis.all { it in 48..88 })
        assertTrue(motif.transformedDurations.all { it in 1..8 })
        assertFalse("<!ENTITY" in MotifTransformationEngine.exportMusicXml(MotifTransformationEngine.presets.first(), MotifTransformKind.Retrograde))

        // 7. ScoreVoiceLeadingAuditor rejects oversized & XXE payloads & catches parallel 5ths
        val overAudit = ByteArray(ScoreVoiceLeadingAuditor.MAX_AUDIT_BYTES + 1) { 'A'.code.toByte() }
        assertTrue(ScoreVoiceLeadingAuditor.auditBytes(overAudit) is ScoreVoiceLeadingAuditResult.Failure)
        val xxeAudit = """<!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreVoiceLeadingAuditor.auditText(xxeAudit) is ScoreVoiceLeadingAuditResult.Failure)
        val parRes = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.ParallelFifths) as ScoreVoiceLeadingAuditResult.Success
        assertTrue(parRes.report.issues.any { it.ruleName == "Parallel 5th" })

        // 8. BackupRotationEngine rejects identical/short/wrong secrets & verifies re-keying
        val rotSelf = BackupRotationEngine.runInMemoryRotationSelfTest(
            UserProgress(xpTotal = 990, completedLessonIds = setOf("unit_1_staff")),
        )
        assertTrue(rotSelf is BackupRotationResult.Success)
        val encSample = EncryptedBackupCodec.encryptJson(
            ProgressBackupCodec.encode(UserProgress(xpTotal = 990)),
            "Old-Secret-14!",
        ).getOrThrow()
        assertTrue(BackupRotationEngine.rotateEncryptedBackup(encSample, "Old-Secret-14!", "Old-Secret-14!") is BackupRotationResult.Failure)
        assertTrue(BackupRotationEngine.rotateEncryptedBackup(encSample, "Old-Secret-14!", "short") is BackupRotationResult.Failure)
        assertTrue(BackupRotationEngine.rotateEncryptedBackup(encSample, "Wrong-Old-Key", "New-Vault-Secret-14!") is BackupRotationResult.Failure)
    }

    @Test
    fun v15FeaturesResistArrangingPreDomStringSwingCentsColtraneTransposeAndDiffTamper() {
        // 1. DropVoicingEngine clamps negative rootPc, octave shifts & blocks XXE in MusicXML
        val dropRes = DropVoicingEngine.buildVoicing(
            rootPc = -500,
            quality = DropChordQuality.Maj7,
            inversion = DropInversion.Second,
            layout = DropVoicingLayout.Drop2And4,
            octaveShiftSt = -999,
        )
        assertTrue(dropRes.voicedMidis.all { it in 21..108 })
        val dropScale = DropVoicingEngine.buildLockedHandsScale(-500, isMinor = false)
        assertFalse("<!ENTITY" in DropVoicingEngine.exportMusicXml(dropRes, dropScale))

        // 2. ChromaticPreDominantEngine clamps MIDI 36..84 & flags Direct Ger+6 parallel 5ths
        val gerDirect = ChromaticPreDominantEngine.analyze(
            keyRootPc = -999,
            kind = PreDominantKind.GermanAug6,
            resolutionMode = PreDominantResolutionMode.DirectToV,
        )
        assertTrue(gerDirect.hasParallelFifthsWarning)
        assertTrue(gerDirect.steps.all { s -> s.midis.all { it in 36..84 } })
        assertFalse("<!DOCTYPE" in ChromaticPreDominantEngine.exportMusicXml(gerDirect))

        // 3. StringAcousticsEngine bounds indices/offsets & catches same-string impossibility
        val art = StringAcousticsEngine.computeArtificialTouchFourth(OrchestralStringInstrument.Violin, stringIndex = -50, stoppedOffsetSt = 99)
        assertTrue(art.soundingMidi in 21..108)
        assertEquals(
            DoubleStopPlayabilityGrade.Impossible,
            StringAcousticsEngine.evaluateDoubleStop(OrchestralStringInstrument.Cello, 1, 0, 1, 4).grade,
        )

        // 4. TupletSwingEngine resists extreme BPM, overflowed offsets & negative tap timestamps
        val extremeGrid = TupletSwingEngine.buildTupletGrid(bpm = 9999, preset = TupletPreset.Septuplet7In4)
        assertEquals(7, extremeGrid.size)
        val events = TupletSwingEngine.toExpressiveEvents(extremeGrid, -999L)
        assertTrue(events.size <= TupletSwingEngine.MAX_EVENTS)
        assertEquals(0, TupletSwingEngine.evaluateTaps(emptyList(), listOf(-100L, 200L)).accuracyPercent)

        // 5. ChromaticIntonationEngine sanitizes NaN / Infinity & clamps frequencies strictly
        val finiteHz = ChromaticIntonationEngine.centsToFrequency(Double.NaN, 999)
        assertTrue(finiteHz.isFinite() && finiteHz in ChromaticIntonationEngine.MIN_HZ..ChromaticIntonationEngine.MAX_HZ)
        assertEquals(0.0, ChromaticIntonationEngine.beatFrequencyHz(Double.NEGATIVE_INFINITY, 440.0), 0.001)

        // 6. ColtraneMatrixEngine stays in 48..76 & emits valid SMF header
        val col = ColtraneMatrixEngine.buildProgression(ColtraneAxis.CEAb, ColtranePatternStyle.CountdownSub)
        assertTrue(col.steps.all { st -> st.midis.all { it in 48..76 } })
        assertEquals("MThd", String(ColtraneMatrixEngine.exportMidi(col).sliceArray(0..3), Charsets.US_ASCII))

        // 7. ScoreTransposerWorkbench rejects >64 KB and XXE payloads & strips raw tags via re-serialization
        val bigPayload = ByteArray(ScoreTransposerWorkbench.MAX_IMPORT_BYTES + 1) { 'B'.code.toByte() }
        assertTrue(ScoreTransposerWorkbench.transformBytes(bigPayload, 2, VoiceSplitMode.FullScore) is ScoreTransposeResult.Failure)
        val xxeXml = """<!DOCTYPE hack [ <!ENTITY e SYSTEM "file:///etc/shadow"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreTransposerWorkbench.transformText(xxeXml, 2, VoiceSplitMode.TopMelody) is ScoreTransposeResult.Failure)

        // 8. BackupDiffPiiGateEngine catches PII, strips PII on clean re-seal & rejects wrong secrets/oversized input
        val dirtyUser = UserProgress(
            learnerName = "leak@example.com\u202E",
            xpTotal = 888,
            savedCustomDecks = listOf(CustomStudyDeck("d9", "Phone 0499887766", setOf(CustomDeckTopic.Intervals), 4, 5)),
        )
        assertTrue(BackupDiffPiiGateEngine.scanForPii(dirtyUser).size >= 2)
        val sealed = BackupDiffPiiGateEngine.resealSanitizedArchive(dirtyUser, "ZeroK-Reseal-Pass!") as ResealResult.Success
        val liveDiffFail = BackupDiffPiiGateEngine.diffArchiveAgainstLive(sealed.envelopeJson, "Wrong-Secret-Key", dirtyUser)
        assertTrue(liveDiffFail is BackupDiffResult.Failure)
        val selfDiff = BackupDiffPiiGateEngine.runInMemoryDiffSelfTest(dirtyUser)
        assertTrue(selfDiff is BackupDiffResult.Success)
    }

    @Test
    fun v16FeaturesResistQuartalContinuoEnvelopePolymeterForteReadinessXxeAndAttestationTamper() {
        // Quartal/Modal Studio clamps extreme roots and planing voice counts cleanly
        val quartal = QuartalModalEngine.buildVoicing(-999, QuartalVoicingKind.SoWhat5)
        assertEquals(5, quartal.midis.size)
        assertTrue(quartal.midis.all { it in 24..108 })
        val planing = QuartalModalEngine.buildDiatonicPlaning(999, ModalPlaningMode.Dorian, voices = 99)
        assertEquals(7, planing.size)
        assertTrue(planing.all { st -> st.midis.size == 5 && st.midis.all { it in 24..108 } })

        // Rule of the Octave realizes 8 SATB steps and exports valid offline MIDI & safe MusicXML
        val continuo = RuleOfOctaveEngine.realize(-42, OctaveMode.Major, OctaveDirection.Ascending)
        assertEquals(8, continuo.steps.size)
        assertTrue(continuo.steps.all { step -> step.midis.size == 4 && step.midis.all { it in 36..84 } })
        val continuoMidi = RuleOfOctaveEngine.exportMidi(continuo)
        assertTrue(continuoMidi.size >= 14 && continuoMidi[0] == 'M'.code.toByte())
        val continuoXml = RuleOfOctaveEngine.exportMusicXml(continuo)
        assertTrue(continuoXml.contains("<score-partwise") && !continuoXml.contains("<!ENTITY"))

        // Articulation & Bowing Acoustics clamps BPM safely and bounds envelope samples [0f, 1f]
        val phraseEvents = ArticulationAcousticsEngine.buildPhraseEvents(ArticulationStyle.Staccatissimo, bpm = -50)
        assertTrue(phraseEvents.isNotEmpty())
        val samples = ArticulationAcousticsEngine.envelopeSamples(ArticulationStyle.Staccatissimo, points = 999)
        assertEquals(64, samples.size)
        assertTrue(samples.all { it in 0f..1f })

        // Polymeter Phase-Shift Visualizer bounds extreme step counts to MAX_CYCLE_STEPS (48)
        val poly = PolymeterPhaseEngine.buildCycle(-5, 999, -99)
        assertTrue(poly.lcmSteps <= PolymeterPhaseEngine.MAX_CYCLE_STEPS)
        assertEquals(poly.lcmSteps, poly.steps.size)

        // Voicing Density & Spread Ear Trainer deck contains 12 bounded prompts
        assertEquals(12, VoicingDensityEarEngine.deck.size)
        assertTrue(VoicingDensityEarEngine.deck.all { p -> p.midiNotes.all { it in 43..84 } })

        // Forte Set Relations & Z-Pairs handles extreme negative/large pitch classes safely
        assertTrue(
            ForteSetRelationsEngine.areZRelated(
                ForteZPairPreset.AllIntervalTetrachords.setAPcs,
                ForteZPairPreset.AllIntervalTetrachords.setBPcs,
            ),
        )
        val extVec = ForteSetRelationsEngine.intervalClassVector(listOf(-1000, 9999))
        assertEquals(6, extVec.size)

        // Offline Score Readiness Checker refuses XXE DOCTYPE/ENTITY payloads and >64KB inputs
        val xxePayload = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&xxe;</note></score-partwise>"
        assertTrue(ScoreReadinessChecker.inspectText(xxePayload) is ScoreReadinessResult.Failure)
        assertTrue(ScoreReadinessChecker.inspectBytes(ByteArray(70_000) { 0x41 }) is ScoreReadinessResult.Failure)

        // Cryptographic Score Attestation rejects 1-byte tamper, receipt tamper, KDF downgrade & >64KB payload
        val cleanPayload = "MThd_v16_CleanScoreAttest".toByteArray(Charsets.UTF_8)
        val pass = "Chord-Attest-Secret16!"
        val signed = ScoreAttestationEngine.issueAttestation(cleanPayload, pass)
        assertTrue(signed is AttestationSignResult.Success)
        val receipt = (signed as AttestationSignResult.Success).report.receiptToken
        assertTrue(ScoreAttestationEngine.verifyAttestation(cleanPayload, receipt, pass) is AttestationVerifyResult.Valid)

        val mutatedPayload = cleanPayload.copyOf().also { it[0] = (it[0].toInt() xor 0xFF).toByte() }
        assertTrue(ScoreAttestationEngine.verifyAttestation(mutatedPayload, receipt, pass) is AttestationVerifyResult.Invalid)
        val tamperedReceipt = receipt.dropLast(1) + if (receipt.last() == 'a') 'b' else 'a'
        assertTrue(ScoreAttestationEngine.verifyAttestation(cleanPayload, tamperedReceipt, pass) is AttestationVerifyResult.Invalid)
        val downgrade = receipt.split('|').toMutableList().apply { this[1] = "1000" }.joinToString("|")
        assertTrue(ScoreAttestationEngine.verifyAttestation(cleanPayload, downgrade, pass) is AttestationVerifyResult.Invalid)
        assertTrue(ScoreAttestationEngine.issueAttestation(ByteArray(70_000) { 0x42 }, pass) is AttestationSignResult.Failure)
        assertTrue(ScoreAttestationEngine.runInMemorySelfTest() is AttestationVerifyResult.Valid)
    }

    @Test
    fun v17FeaturesResistBarryHarrisSequenceInvertibleRubatoModEarRoughnessMotifXxeAndShamirTamper() {
        // Barry Harris 6th-Diminished Studio clamps extreme roots and bounds drop-2 voicings
        val bhScale = BarryHarrisScaleEngine.buildScaleHarmonization(-999, BarryHarrisScaleMode.Minor6thDim)
        assertEquals(8, bhScale.size)
        assertTrue(bhScale.all { st -> st.midis.size == 4 && st.midis.all { it in 43..88 } })
        val bhBorrow = BarryHarrisScaleEngine.buildBorrowedVoicing(999, BarryHarrisScaleMode.Major6thDim, BarryHarrisBorrowKind.Dom7b9Borrow1)
        assertEquals(4, bhBorrow.midis.size)
        assertTrue(bhBorrow.midis.all { it in 43..88 })

        // Harmonic Sequences & Pedals produce bounded 4-part scores and safe MIDI / MusicXML
        val seq = HarmonicSequenceEngine.realize(-42, HarmonicSequencePreset.ChromaticOmnibus, PedalPointKind.DominantPedal)
        assertTrue(seq.steps.size in 6..8 && seq.steps.all { s -> s.midis.all { it in 36..84 } })
        val seqMidi = HarmonicSequenceEngine.exportMidi(seq)
        assertTrue(seqMidi.size >= 14 && seqMidi[0] == 'M'.code.toByte())
        val seqXml = HarmonicSequenceEngine.exportMusicXml(seq)
        assertTrue(seqXml.contains("<score-partwise") && !seqXml.contains("<!ENTITY"))

        // Double Counterpoint catches parallel traps at the 10th cleanly
        val invReport = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.ParallelThirdsTenthTrap, DoubleCounterpointAxis.Tenth10th)
        assertTrue(invReport.warningCount > 0)

        // Conducting & Rubato tempo curve clamps negative/extreme BPM cleanly
        val rubatoEvents = ConductingRubatoEngine.buildTempoCurve(ConductingMeterPattern.SevenEight223, TempoCurveKind.ChopinRubato, -50)
        assertEquals(14, rubatoEvents.size)
        assertTrue(rubatoEvents.all { it.actualMs in 180..2200 })

        // Modulation Pivot Ear Trainer deck contains 12 bounded prompts
        assertEquals(12, ModulationEarEngine.deck.size)
        assertTrue(ModulationEarEngine.deck.all { p -> p.progressionChords.flatten().all { it in 43..84 } })

        // Plomp-Levelt Roughness Lab normalizes curves [0f..1f] and clamps extreme cents
        val roughCurve = RoughnessAcousticsEngine.computeCurve(RoughnessTimbreProfile.HarmonicStrings)
        assertTrue(roughCurve.all { it.normalizedRoughness in 0f..1f })
        val clampedInspect = RoughnessAcousticsEngine.inspectInterval(99999, RoughnessTimbreProfile.InharmonicBell)
        assertEquals(RoughnessAcousticsEngine.MAX_CENTS, clampedInspect.cents)

        // Offline Score Motif Scanner blocks XXE entities and >64KB files
        val xxeXml = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&xxe;</note></score-partwise>"
        assertTrue(ScoreMotifScanner.scanText(xxeXml) is ScoreMotifResult.Failure)
        assertTrue(ScoreMotifScanner.scanBytes(ByteArray(70_000) { 0x41 }) is ScoreMotifResult.Failure)
        assertTrue(ScoreMotifScanner.scanPreset(MotifDemoPreset.InvertedMirrorThemePreset) is ScoreMotifResult.Success)

        // Shamir GF(256) Vault reconstructs 3-of-5 shares and rejects tamper, duplicate, insufficient & oversize
        val secret = "v17ShamirKey!1234"
        val split = ShamirShareVaultEngine.splitSecret(secret, ShamirThresholdScheme.ThreeOfFive) as ShamirSplitResult.Success
        assertEquals(5, split.shares.size)
        val combined = ShamirShareVaultEngine.combineShares(listOf(split.shares[0].tokenString, split.shares[2].tokenString, split.shares[4].tokenString))
        assertTrue(combined is ShamirCombineResult.Success && combined.recoveredSecret == secret)

        val badShare = split.shares[0].tokenString.dropLast(1) + if (split.shares[0].tokenString.last() == '0') '1' else '0'
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(badShare, split.shares[1].tokenString, split.shares[2].tokenString)) is ShamirCombineResult.Failure)
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(split.shares[0].tokenString, split.shares[0].tokenString, split.shares[1].tokenString)) is ShamirCombineResult.Failure)
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(split.shares[0].tokenString, split.shares[1].tokenString)) is ShamirCombineResult.Failure)
        assertTrue(ShamirShareVaultEngine.splitSecret("X".repeat(129), ShamirThresholdScheme.TwoOfThree) is ShamirSplitResult.Failure)
        assertTrue(ShamirShareVaultEngine.runInMemorySelfTest() is ShamirCombineResult.Success)
    }

    @Test
    fun v18FeaturesResistBebopStrettoBrassGrooveSymmetricCagedCadenceXxeAndPacketTamper() {
        // 1. Bebop enclosures remain strictly bounded in solo & comping registers
        val bebop = BebopEnclosureEngine.generatePhrase(
            keyRootPc = 999,
            preset = BebopProgressionPreset.MajorTwoFiveOne,
            pattern = BebopEnclosurePattern.FourNotePivot,
            targetTone = BebopGuideTarget.Third,
        )
        assertTrue(bebop.allNotes.size <= BebopEnclosureEngine.MAX_NOTES)
        assertTrue(bebop.allNotes.all { it.midi in BebopEnclosureEngine.MIN_SOLO_MIDI..BebopEnclosureEngine.MAX_SOLO_MIDI })

        // 2. Fugue Stretto tonal mutation & overlap bounds
        val bwv847 = FugueStrettoEngine.presets.first { it.id == "stretto_wtc_c_min" }
        val overlap = FugueStrettoEngine.analyzeOverlap(bwv847, FugueAnswerType.Tonal, StrettoTransformMode.ContraryInversion, 99)
        assertEquals(6, overlap.delayBeats)
        assertTrue(3 in overlap.answerAnalysis.mutatedStepIndices)
        assertTrue(overlap.beatCells.mapNotNull { it.comesMidi }.all { it in FugueStrettoEngine.MIN_MIDI..FugueStrettoEngine.MAX_MIDI })

        // 3. Brass overtones & valve sharpness bounds
        val tpt = BrassInstrumentSpec.TrumpetBb
        val v13 = BrassAcousticsEngine.valveOptions.first { it.shortTag == "1+3" }
        val p7 = BrassAcousticsEngine.buildActiveNode(tpt, v13, partial = 7)
        assertTrue(p7.concertMidi in BrassAcousticsEngine.MIN_BRASS_MIDI..BrassAcousticsEngine.MAX_BRASS_MIDI)
        assertTrue(p7.partialNaturalCents <= -30)

        // 4. Backbeat & Clave cyclic shift bounds & syncopation jump
        val unshifted = BackbeatClaveEngine.analyzePattern(ClaveFamilyPreset.Son32, 0)
        val shifted = BackbeatClaveEngine.analyzePattern(ClaveFamilyPreset.Son32, 1)
        assertTrue(shifted.syncopationIndex > unshifted.syncopationIndex)
        assertEquals(16, BackbeatClaveEngine.toExpressiveDemo(shifted, -50, true).size)

        // 5. Symmetric & Altered Scale invariants & register bounds
        assertEquals(2, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.WholeTone))
        assertEquals(4, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.AugmentedSym))
        assertTrue(SymmetricScaleEarEngine.buildChallenge(42).scaleMidis.all { it in 48..84 })

        // 6. Guitar CAGED & Drop-2 string-set fret bounds
        val dropRun = GuitarCagedMatrixEngine.buildAllDrop2InversionsRun(0, Drop2StringSet.Strings4321, CagedChordFamily.Maj7)
        assertEquals(4, dropRun.size)
        assertTrue(dropRun.all { it.soundingMidis.size == 4 && it.fretSpan <= 5 })

        // 7. Score Cadence Detector blocks XXE DOCTYPE/ENTITY & >64 KB inputs
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY pwn SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&pwn;</note></score-partwise>"
        assertTrue(ScoreCadenceDetector.scanText(xxe) is ScoreCadenceResult.Failure)
        assertTrue(ScoreCadenceDetector.scanBytes(ByteArray(70_000) { 0x41 }) is ScoreCadenceResult.Failure)

        // 8. MTM_DECK_V1 Study-Deck Packet Sealer blocks PII, AAD tamper, ciphertext tamper, weak passphrases & bad KDF
        val pass = "MusicTheoryVault18!"
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "email user@example.com", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "path " + "/" + "Users/admin/file", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "clean deck", pass, iterations = 500) is StudyDeckSealResult.Failure)
        val sealed = StudyDeckPacketSealerEngine.sealDeck("Bebop Study", "Dm7 G7 Cmaj7", pass) as StudyDeckSealResult.Success
        val aadTampered = sealed.packetJson.replace(sealed.deckTag, "dk_111111111111")
        assertTrue(StudyDeckPacketSealerEngine.unsealDeck(aadTampered, pass) is StudyDeckUnsealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.unsealDeck(sealed.packetJson, "WrongPass18!") is StudyDeckUnsealResult.Failure)
        val okUnseal = StudyDeckPacketSealerEngine.unsealDeck(sealed.packetJson, pass)
        assertTrue(okUnseal is StudyDeckUnsealResult.Success && okUnseal.deckTitle == "Bebop Study")
        assertTrue(StudyDeckPacketSealerEngine.runInMemorySelfTest().passed)
    }

    @Test
    fun v19FeaturesResistUstSuspensionWoodwindKonnakolInversionPedalRangeXxeAndLogChainTamper() {
        // 1. UST triad register & LH shell bounds
        val ust = UpperStructureTriadEngine.buildVoicing(999, UstDominantPreset.UstSharpIV, UstTriadInversion.SecondInv)
        assertTrue(ust.lhShellMidis.all { it in UpperStructureTriadEngine.MIN_LH_MIDI..UpperStructureTriadEngine.MAX_LH_MIDI })
        assertTrue(ust.rhTriadMidis.all { it in UpperStructureTriadEngine.MIN_RH_MIDI..UpperStructureTriadEngine.MAX_RH_MIDI })

        // 2. Baroque 4th-species suspension preparation & clash verification
        val susp = SuspensionChainEngine.buildChain(7, SuspensionChainPreset.Chain76Descending)
        assertTrue(susp.allPreparationsConsonant && susp.allSuspensionsDissonant)

        // 3. Woodwind bore acoustics & register bounds
        val clar = WoodwindAcousticsEngine.inspectRegister(WoodwindInstrumentSpec.ClarinetBb, 2)
        assertEquals(19, clar.instrument.boreType.overblowSemitones)
        assertTrue(clar.lowConcertMidi in WoodwindAcousticsEngine.MIN_WW_MIDI..WoodwindAcousticsEngine.MAX_WW_MIDI)

        // 4. Konnakol & Carnatic Tihai clamp + Sam landing math
        val tihai = KonnakolTalaEngine.solveTihai(CarnaticTalaPreset.AdiTala8, KonnakolJati.Chatusra4, 9, 3)
        assertTrue(tihai.landsOnSam)
        assertTrue(KonnakolTalaEngine.toCycleExpressiveDemo(CarnaticTalaPreset.AdiTala8, KonnakolJati.Misra7, -10).size <= KonnakolTalaEngine.MAX_EVENTS)

        // 5. 7th-chord inversion bass-factor invariants
        val inv42 = SeventhInversionEarEngine.buildVoicingMidis(0, SeventhEarQuality.Major7, SeventhChordInversion.Third42)
        assertEquals(11, inv42.first() % 12) // B (Maj7) in bass

        // 6. Piano pedaling blur detection & clean/blurred pitch bounds
        val blur = PianoPedalingEngine.analyze(PianoPedalTechnique.SostenutoDrone, PedalHarmonicScenario.ChromaticMediantShift)
        assertTrue(blur.semitoneClashCount > 0)
        assertTrue(PianoPedalingEngine.buildBlurredDemoChords(PedalHarmonicScenario.ChromaticMediantShift).flatten().all { it in 36..84 })

        // 7. Score Range & Tessitura Auditor blocks XXE & >64 KB
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY ex SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&ex;</note></score-partwise>"
        assertTrue(ScoreRangeTessituraAuditor.auditText(xxe, VoiceRangeTarget.SopranoVoice) is ScoreRangeAuditResult.Failure)
        assertTrue(ScoreRangeTessituraAuditor.auditBytes(ByteArray(70_000) { 0x41 }, VoiceRangeTarget.AltoVoice) is ScoreRangeAuditResult.Failure)
        assertTrue(ScoreRangeTessituraAuditor.auditPreset(RangeDemoPreset.ExtremeLeapTrap, VoiceRangeTarget.SopranoVoice) is ScoreRangeAuditResult.Success)

        // 8. MTM_LOGCHAIN_V1 rejects PII, digest tamper, deleted rows & oversize while passing self-test
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "mail user@example.com") is AuditChainAppendResult.Failure)
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "/" + "Users/admin/notes") is AuditChainAppendResult.Failure)
        val c1 = AuditHashChainEngine.appendEntry("", "FIRST", "Step one complete") as AuditChainAppendResult.Success
        val c2 = AuditHashChainEngine.appendEntry(c1.ledgerText, "SECOND", "Step two complete") as AuditChainAppendResult.Success
        val rows = c2.ledgerText.lines()
        val deleted = listOf(rows[0], rows[2]).joinToString("\n")
        assertTrue(AuditHashChainEngine.verifyLedger(deleted) is AuditChainVerifyResult.Invalid)
        assertTrue(AuditHashChainEngine.runInMemorySelfTest().passed)
    }

    @Test
    fun v20FeaturesResistGospelGroundTimpaniBellTensionMaqamRhythmXxeAndPiiScrub() {
        // 1. Gospel & Neo-Soul register clamping across extreme keys
        val gospel = GospelNeoSoulEngine.buildProgression(999, GospelReharmPreset.AlteredSecondaryDom)
        assertTrue(gospel.steps.all { s -> s.bassMidi in GospelNeoSoulEngine.MIN_BASS_MIDI..GospelNeoSoulEngine.MAX_BASS_MIDI })
        assertTrue(gospel.steps.all { s -> s.upperMidis.all { it in GospelNeoSoulEngine.MIN_UPPER_MIDI..GospelNeoSoulEngine.MAX_UPPER_MIDI } })
        assertFalse(GospelNeoSoulEngine.exportMusicXml(gospel).contains("<!DOCTYPE", ignoreCase = true))

        // 2. Ground Bass SopranoMigration and bass register bounds
        val ground = GroundBassEngine.buildRealization(99, GroundBassPreset.PassusDuriusculus, OstinatoVariationLayer.SopranoMigration)
        assertTrue(ground.steps.all { it.ostinatoMidi >= 67 && it.ostinatoMidi <= GroundBassEngine.MAX_UPPER_MIDI })

        // 3. Timpani range trap & Mallet octave shift bounds
        assertFalse(PercussionTimpaniEngine.evaluateTimpaniPlan(TimpaniTuningPreset.OutOfRangeConflict).allPlayable)
        val glock = PercussionTimpaniEngine.inspectMallet(MalletInstrumentSpec.Glockenspiel, 999)
        assertTrue(glock.soundingMidi in PercussionTimpaniEngine.MIN_MALLET_MIDI..PercussionTimpaniEngine.MAX_MALLET_MIDI)

        // 4. West African 12/8 bell bounds
        val bellAnalysis = WestAfricanBellEngine.analyze(BellTimelinePreset.StandardBell, rotationSteps = -12, CrossPulseLayer.ThreeHalfNotes)
        assertTrue(WestAfricanBellEngine.toExpressiveDemo(bellAnalysis, bpm = 999, repeatCycles = 8).size <= WestAfricanBellEngine.MAX_EVENTS)

        // 5. Tension Color Ear bounds & shell separation
        val ch = TensionColorEarEngine.buildChallenge(42)
        assertEquals(4, ch.choices.distinct().size)
        assertTrue(ch.fullChordMidis.all { it in TensionColorEarEngine.MIN_CHORD_MIDI..TensionColorEarEngine.MAX_CHORD_MIDI })

        // 6. Arabic Maqam 24-EDO quarter-tone frequency clamping
        val rast = ArabicMaqamEngine.catalog.first { it.id == "maqam_rast" }
        assertTrue(ArabicMaqamEngine.frequenciesHz(rast, 60, concertA4Hz = 999, quarterToneMode = true).all { it in ArabicMaqamEngine.MIN_HZ..ArabicMaqamEngine.MAX_HZ })

        // 7. Score Rhythm & Syncopation Auditor blocks XXE & >64 KB payloads
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY pwn SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&pwn;</note></score-partwise>"
        assertTrue(ScoreRhythmSyncopationAuditor.auditText(xxe) is ScoreRhythmAuditResult.Failure)
        assertTrue(ScoreRhythmSyncopationAuditor.auditBytes(ByteArray(70_000) { 0x41 }) is ScoreRhythmAuditResult.Failure)
        assertTrue(ScoreRhythmSyncopationAuditor.auditPreset(RhythmAuditPreset.RagtimeSyncopation) is ScoreRhythmAuditResult.Success)

        // 8. MTM_CLEAN_V1 scrubs MIDI & MusicXML PII, blocks XXE/>64KB, preserves notes & passes self-test
        assertTrue(ScoreExportSanitizerEngine.scrubMusicXml(xxe) is ScoreScrubResult.Failure)
        assertTrue(ScoreExportSanitizerEngine.scrubAuto(ByteArray(70_000) { 0x41 }) is ScoreScrubResult.Failure)
        val midiScrub = ScoreExportSanitizerEngine.scrubAuto(ScoreExportSanitizerEngine.presetBytes(ScrubDemoPreset.DawMidiWithPii)) as ScoreScrubResult.Success
        val midiRescan = ScoreExportSanitizerEngine.scrubAuto(midiScrub.report.scrubbedBytes) as ScoreScrubResult.Success
        assertEquals(0, midiRescan.report.removedMetadataCount)
        assertTrue(SafeScoreImporter.importAuto(midiScrub.report.scrubbedBytes) is ScoreImportResult.Success)
        assertTrue(ScoreExportSanitizerEngine.runInMemorySelfTest().passed)
    }

    @Test
    fun v21FeaturesResistSoliModalHarpPocketSecDomFormantTextureXxeAndMerkleTamper() {
        // 1. Big-Band Sax Soli bounds, LIL trap flag & MusicXML no DOCTYPE
        val soli = BigBandSoliEngine.buildArrangement(99, SoliPhrasePreset.LowIntervalTrap, SaxVoicingTechnique.FourWayClose)
        assertTrue(soli.steps.all { s -> s.concertMidis.all { it in BigBandSoliEngine.MIN_SAX_MIDI..BigBandSoliEngine.MAX_SAX_MIDI } })
        assertTrue(soli.totalLilWarnings > 0)
        assertFalse(BigBandSoliEngine.exportMusicXml(soli).contains("<!DOCTYPE", ignoreCase = true))

        // 2. Renaissance Modal & Musica Ficta voice bounds
        val modal = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Dorian, RenaissanceCadenceType.ClausulaVera68, musicaFictaEnabled = true)
        assertTrue(modal.steps.all { it.cantusMidi in RenaissanceModalEngine.MIN_VOICE_MIDI..RenaissanceModalEngine.MAX_VOICE_MIDI && it.discantMidi in RenaissanceModalEngine.MIN_VOICE_MIDI..RenaissanceModalEngine.MAX_VOICE_MIDI })

        // 3. Concert Harp 7-pedal same-foot conflict detection & MIDI bounds
        val harp = HarpPedalEngine.evaluateState(HarpGlissandoPreset.RapidFootConflict.diagramPositions)
        assertTrue(harp.footConflictWarning != null)
        assertTrue(harp.glissandoMidis.all { it in HarpPedalEngine.MIN_HARP_MIDI..HarpPedalEngine.MAX_HARP_MIDI })

        // 4. Micro-Timing & Pocket clamping & bounded expressive event list
        val pocket = MicroTimingPocketEngine.analyze(PocketGroovePreset.DillaDrunkFeel, bpm = 999, customSnareOffsetMs = 999, customSwingPct = 999)
        assertTrue(pocket.bpm <= MicroTimingPocketEngine.MAX_BPM)
        assertTrue(pocket.snareOffsetMs <= MicroTimingPocketEngine.MAX_OFFSET_MS)
        assertTrue(pocket.swingPct <= MicroTimingPocketEngine.MAX_SWING_PCT)
        assertTrue(MicroTimingPocketEngine.toExpressiveDemo(pocket).size <= MicroTimingPocketEngine.MAX_EVENTS)

        // 5. Secondary Dominant ear bounds & full option set
        val secDom = SecondaryDomEarEngine.buildChallenge(42)
        assertEquals(6, secDom.allChoices.size)
        assertTrue(secDom.fullProgressionMidis.flatten().all { it in SecondaryDomEarEngine.MIN_MIDI..SecondaryDomEarEngine.MAX_MIDI })

        // 6. Vocal Formants frequency bounds
        val vocal = VocalFormantEngine.analyzeProfile(VocalVowelSpec.EeBright, VocalRegister.OperaticSquillo, fundamentalHz = 9999.0)
        assertTrue(vocal.auditionFrequenciesHz.all { it in VocalFormantEngine.MIN_HZ..VocalFormantEngine.MAX_HZ })
        assertTrue(vocal.vowelChordHz.all { it in VocalFormantEngine.MIN_HZ..VocalFormantEngine.MAX_HZ })

        // 7. Score Texture & LIL Auditor refuses XXE, >64 KB & flags MuddyLowSpacing
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY pwn SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&pwn;</note></score-partwise>"
        assertTrue(ScoreTexturePolyphonyAuditor.auditBytes(xxe.toByteArray()) is ScoreTextureAuditResult.Failure)
        assertTrue(ScoreTexturePolyphonyAuditor.auditBytes(ByteArray(70_000) { 0x20 }) is ScoreTextureAuditResult.Failure)
        val muddy = ScoreTexturePolyphonyAuditor.auditPreset(TextureAuditPreset.MuddyLowSpacing) as ScoreTextureAuditResult.Success
        assertTrue(muddy.report.lilViolations.isNotEmpty())

        // 8. MTM_MERKLE_V1 PII gate, item bound & 1-bit tamper rejection
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("test.user@example.com", byteArrayOf(1)))) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("/" + "Users/dev/secret.mid", byteArrayOf(1)))) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.buildManifest((1..17).map { BundleLeafItem("item_$it.txt", byteArrayOf(1)) }) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.runInMemorySelfTest().passed)
    }

    @Test
    fun v22CrossPlatformVaultResistsTamperPiiAndOversize() {
        assertEquals(19, CrossPlatformTargetCatalog.targets.size)
        assertTrue(CrossPlatformTargetCatalog.targets.all { it.gmsFree && it.offlineSupport })

        val starters = UniversalSnippetVaultCodec.defaultStarterSnippets()
        val encoded = UniversalSnippetVaultCodec.encodeVault(starters).getOrThrow()
        assertTrue(UniversalSnippetVaultCodec.decodeAndVerifyVault(encoded).isSuccess)
        assertTrue(UniversalSnippetVaultCodec.decodeAndVerifyVault(encoded.replace("Jazz", "Kazz")).isFailure)
        assertTrue(
            UniversalSnippetVaultCodec.encodeVault(
                listOf(TheorySnippet("bad_mail", "person@example.com", "C Major", "I-V", listOf(60, 64, 67), 90, "tag")),
            ).isFailure,
        )
        assertTrue(UniversalSnippetVaultCodec.decodeAndVerifyVault("{\"formatVersion\":\"MTM_SNIPPET_VAULT_V1\"}" + " ".repeat(70_000)).isFailure)
        assertTrue(UniversalSnippetVaultCodec.runInMemorySelfTest())
    }
}
