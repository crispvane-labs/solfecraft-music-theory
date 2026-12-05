package au.curatedtech.musictheorymaster

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SpectralTimbreEngine
import au.curatedtech.musictheorymaster.audio.TimbrePreset
import au.curatedtech.musictheorymaster.audio.WavBouncePreset
import au.curatedtech.musictheorymaster.data.BackupDiffPiiGateEngine
import au.curatedtech.musictheorymaster.data.BackupDiffResult
import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.BackupRecoveryVaultEngine
import au.curatedtech.musictheorymaster.data.BackupRotationEngine
import au.curatedtech.musictheorymaster.data.BackupRotationResult
import au.curatedtech.musictheorymaster.data.CertificateVerifyResult
import au.curatedtech.musictheorymaster.data.DryRunVerifyResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.EncryptedBackupDecodeResult
import au.curatedtech.musictheorymaster.data.PdfCertificateBuilder
import au.curatedtech.musictheorymaster.data.PdfProgressReportWriter
import au.curatedtech.musictheorymaster.data.PdfWorksheetBuilder
import au.curatedtech.musictheorymaster.data.PdfWorksheetWriter
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.SignedCertificateEngine
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioIntegrityEngine
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioSecurityLockEngine
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.data.WeakSpotRecord
import au.curatedtech.musictheorymaster.data.WorksheetTemplate
import au.curatedtech.musictheorymaster.midi.AbcNotationEngine
import au.curatedtech.musictheorymaster.midi.AbcParseResult
import au.curatedtech.musictheorymaster.midi.MidiConnectionState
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
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import au.curatedtech.musictheorymaster.midi.TransposerDemoPreset
import au.curatedtech.musictheorymaster.midi.VoiceLeadingAuditPreset
import au.curatedtech.musictheorymaster.midi.VoiceSplitMode
import au.curatedtech.musictheorymaster.model.ChromaticIntonationEngine
import au.curatedtech.musictheorymaster.model.ColtraneAxis
import au.curatedtech.musictheorymaster.model.ColtraneMatrixEngine
import au.curatedtech.musictheorymaster.model.ColtranePatternStyle
import au.curatedtech.musictheorymaster.model.CustomDeckTopic
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.DropChordQuality
import au.curatedtech.musictheorymaster.model.DropInversion
import au.curatedtech.musictheorymaster.model.DropVoicingEngine
import au.curatedtech.musictheorymaster.model.DropVoicingLayout
import au.curatedtech.musictheorymaster.model.EuclideanRhythmEngine
import au.curatedtech.musictheorymaster.model.MessiaenModeType
import au.curatedtech.musictheorymaster.model.MessiaenModesEngine
import au.curatedtech.musictheorymaster.model.MicrotonalEdoEngine
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import au.curatedtech.musictheorymaster.model.RhythmPracticeStyle
import au.curatedtech.musictheorymaster.model.RhythmScorer
import au.curatedtech.musictheorymaster.model.RomanChordToken
import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import au.curatedtech.musictheorymaster.model.ScalaParseResult
import au.curatedtech.musictheorymaster.model.ScalaTuningEngine
import au.curatedtech.musictheorymaster.ui.MusicTheoryMasterScaffold
import au.curatedtech.musictheorymaster.ui.screens.HarmonyScreen
import au.curatedtech.musictheorymaster.ui.screens.LessonScreen
import au.curatedtech.musictheorymaster.ui.screens.PathScreen
import au.curatedtech.musictheorymaster.ui.screens.ToolsScreen
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import au.curatedtech.musictheorymaster.viewmodel.LessonTabMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class MusicTheoryMasterUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pathScreenShowsAllFiveUnitsAndMasteryStats() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold()
            }
        }

        composeRule.onNodeWithText("Grand").assertIsDisplayed()
        composeRule.onNodeWithText("30 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("60 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("90 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("120 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Daily Streak Reminder").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Send Test").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pitch & The Musical Staff").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Intervals: Half & Whole Steps").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("C Major Scale Formula").onLast().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Natural Minor: C Minor Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Triads & Seventh Chords").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("5-Min Ear Workout").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Speed Note Reader").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-BAR MILESTONES").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("0 / 5 mastered").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Notes\nIdentified").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Scales\nMastered").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ear\nAccuracy").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Best\nCombo").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar\nPhrases").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Best\nRhythm").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lessonTabSupportsTwelveKeyTranspositionAndSpeedReader() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold()
            }
        }

        composeRule.onNodeWithText("Lesson").performClick()
        composeRule.onNodeWithText("KEY:").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Key G Major").performClick()
        composeRule.onAllNodesWithText("G Major Scale Formula").onFirst().assertIsDisplayed()

        composeRule.onNodeWithText("Speed Reader").performClick()
        composeRule.onNodeWithText("SPEED NOTE READER SPRINT").assertIsDisplayed()

        composeRule.onNodeWithText("Rhythm").performClick()
        composeRule.onNodeWithText("RHYTHM SIGHT-READING").assertIsDisplayed()
        composeRule.onNodeWithText("TAP RHYTHM").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("2-Bar Challenge").performScrollTo().performClick()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Ear Dictation").performScrollTo().performClick()
        composeRule.onNodeWithText("RHYTHM EAR DICTATION").assertIsDisplayed()
        composeRule.onNodeWithText("Start Dictation").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun harmonyTabSwitchesToLevelThreeSeventhChords() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold()
            }
        }

        composeRule.onNodeWithText("Harmony").performClick()
        composeRule.onNodeWithText("Level 3 • 7th Chords").performClick()
        composeRule.onNodeWithText("Ear Training: Seventh Chords").assertIsDisplayed()
        composeRule.onNodeWithText("C Major 7th").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun toolsTabShowsChordProgressionPadAndSynthVoiceSelector() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold()
            }
        }

        composeRule.onNodeWithText("Tools").performClick()
        composeRule.onNodeWithText("Chord Progression Pad").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ii – V – I – vi").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Am").onLast().performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("D7")[1].performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Synth Voice & Timbre").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Rhodes EP").performScrollTo().performClick()
        composeRule.onNodeWithText(
            "Warm electric tine piano with glassy bell attack and gentle tremolo",
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nylon").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Sound & Haptics").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Piano & Metronome Audio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Answer Feedback Chimes").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Haptic Tactile Feedback").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Practice Metronome").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("6/8").performScrollTo().performClick()
        composeRule.onNodeWithText("6/8 Time").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Compound • 1–2–3–(4)–5–6").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pathScreenShowsPopulatedRhythmComboAndPartialTwoBarUnlocks() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold(
                    progress = UserProgress(
                        bestRhythmAccuracy = 92,
                        bestRhythmCombo = 3,
                        completedTwoBarIds = setOf("rhythm_4_4_2bar_phrase", "rhythm_6_8_2bar_jig"),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("4/4 • Best 92% • Combo 3×").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2 / 5 mastered").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Best Combo: 3× • In The Pocket").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1.5× XP").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Meter 4/4 mastered", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 6/8 mastered", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 2/4 locked", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 3/4 locked", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithText("3×").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2/5").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("92%").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-05-path-partial-unlock.png")
    }

    @Test
    fun pathScreenShowsFullTwoBarMasteryAndGrooveMasterTier() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold(
                    progress = UserProgress(
                        bestRhythmAccuracy = 100,
                        bestRhythmCombo = 5,
                        completedTwoBarIds = RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet(),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("5 / 5 mastered").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Best Combo: 5× • Groove Master").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2.0× XP").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Meter 2/4 mastered", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 3/4 mastered", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 4/4 mastered", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Meter 6/8 mastered", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithText("5×").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("5/5").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("100%").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-06-path-full-mastery.png")
    }

    @Test
    fun lessonScreenShowsScoredTwoBarChallengeAndComboBreakdown() {
        val twoBar = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_4_4_2bar_phrase" }
        val baseTaps = RhythmScorer.expectedTapTimesMs(twoBar, bpm = 100)
        val deltas = listOf(10L, -18L, 24L, 110L, -15L, 20L, -120L, 12L)
        val scored = RhythmScorer.evaluateDrill(
            pattern = twoBar,
            bpm = 100,
            tapTimesMs = baseTaps.zip(deltas) { t, d -> (t + d).coerceAtLeast(0L) },
            currentComboStreak = 2,
        )

        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.RhythmDrill,
                    progress = UserProgress(
                        bestRhythmAccuracy = scored.accuracyPercent,
                        bestRhythmCombo = scored.comboStreak,
                    ),
                    initialRhythmMeasures = 2,
                    initialRhythmScore = scored,
                )
            }
        }

        composeRule.onNodeWithText("Combo Streak: 3× (1.5× XP)").assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar Phrase Complete").assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-07a-lesson-2bar-scored-top.png")

        composeRule.onNodeWithText("Rhythm Accuracy: 94%").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("+38 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Combo 3× • 1.5× XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("+5 XP 2-Bar Bonus").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Next 4/4 Pattern →").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-07b-lesson-2bar-scored-breakdown.png")
    }

    @Test
    fun lessonScreenShowsRevealedTwoBarEarDictationAndMaxCombo() {
        val twoBar = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_4_4_2bar_phrase" }
        val perfectTaps = RhythmScorer.expectedTapTimesMs(twoBar, bpm = 100)
        val scored = RhythmScorer.evaluateDrill(
            pattern = twoBar,
            bpm = 100,
            tapTimesMs = perfectTaps,
            practiceStyle = RhythmPracticeStyle.EarDictation,
            currentComboStreak = 4,
        )

        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.RhythmDrill,
                    progress = UserProgress(
                        bestRhythmAccuracy = scored.accuracyPercent,
                        bestDictationAccuracy = scored.accuracyPercent,
                        bestRhythmCombo = scored.comboStreak,
                    ),
                    initialRhythmStyle = RhythmPracticeStyle.EarDictation,
                    initialRhythmMeasures = 2,
                    initialRhythmScore = scored,
                )
            }
        }

        composeRule.onNodeWithText("RHYTHM EAR DICTATION").assertIsDisplayed()
        composeRule.onNodeWithText("Combo Streak: 5× (2.0× XP)").assertIsDisplayed()
        composeRule.onNodeWithText("Revealed & Scored").assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Rhythm Accuracy: 100%").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("+70 XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Combo 5× • 2.0× XP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("+5 XP 2-Bar Bonus").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Next Mystery 4/4 Pattern →").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-08-lesson-2bar-dictation-revealed.png")
    }

    @Test
    fun lessonScreenRendersSixEightAndThreeFourTwoBarChallenges() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.RhythmDrill,
                    metronomeTimeSignature = MetronomeTimeSignature.SixEight,
                    initialRhythmMeasures = 2,
                )
            }
        }

        composeRule.onNodeWithText("2-Bar Compound Jig").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Compound • 1–2–3–(4)–5–6").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-09a-lesson-6-8-2bar.png")

        composeRule.onNodeWithText("3/4").performScrollTo().performClick()
        composeRule.onNodeWithText("2-Bar Viennese Phrasing").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Waltz • 1–2–3").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-09b-lesson-3-4-2bar.png")
    }

    @Test
    fun lessonScreenRendersTwoFourMarchTwoBarChallenge() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.RhythmDrill,
                    metronomeTimeSignature = MetronomeTimeSignature.TwoFour,
                    initialRhythmMeasures = 2,
                )
            }
        }

        composeRule.onNodeWithText("2-Bar Snare Cadence").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Duple • 1–2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar Sight-Reading").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar • March").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-09c-lesson-2-4-2bar.png")
    }

    @Test
    fun lessonScreenRendersFourFourDottedGrooveTwoBarChallenge() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.RhythmDrill,
                    metronomeTimeSignature = MetronomeTimeSignature.FourFour,
                    initialRhythmMeasures = 2,
                )
            }
        }

        composeRule.onNodeWithText("2-Bar Dotted Groove").performScrollTo().performClick()
        composeRule.onNodeWithText("Dotted-quarter drive opening into a held half-note turnaround")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar Sight-Reading").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-Bar • Syncopated").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAR 2").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-09d-lesson-4-4-dotted-groove.png")
    }

    @Test
    fun lessonScreenSupportsBassClefGrandStaffAndHiddenExamKeys() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen()
            }
        }

        composeRule.onNodeWithContentDescription("Clef Bass Clef").performScrollTo().performClick()
        composeRule.onNodeWithText("BASS CLEF NOTATION").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Key labels Hidden (Exam)").performScrollTo().performClick()
        saveRootScreenshot("qa-v3-01-bass-clef-lesson.png")

        composeRule.onNodeWithText("Speed Reader").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Clef Grand Staff").performScrollTo().performClick()
        composeRule.onNodeWithText("C3 – C5 Grand Staff").assertIsDisplayed()
        composeRule.onNodeWithText("LH Bass (C3–C4)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("RH Treble (C4–C5)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v3-02-grand-staff-speed-reader.png")
    }

    @Test
    fun lessonScreenSupportsKeySignatureFlashAndWeakSpotReview() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.KeySignatures)
            }
        }

        composeRule.onNodeWithText("KEY SIGNATURE FLASH DRILL").assertIsDisplayed()
        composeRule.onNodeWithText("Rel. Minor").performClick()
        saveRootScreenshot("qa-v3-03-key-signatures.png")

        composeRule.onNodeWithText("Weak Spots").performClick()
        composeRule.onNodeWithText("2-MIN WEAK SPOT REVIEW").assertIsDisplayed()
        composeRule.onNodeWithText("Mixed Refresher").assertIsDisplayed()
        saveRootScreenshot("qa-v3-04-weak-spot-review.png")
    }

    @Test
    fun harmonyScreenSupportsIntervalsMelodicRecallInversionsAndCadences() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Level 1 • Intervals").performClick()
        composeRule.onNodeWithText("Interval Ear Training").assertIsDisplayed()
        saveRootScreenshot("qa-v3-05-harmony-intervals.png")

        composeRule.onNodeWithText("Melodic Recall").performClick()
        composeRule.onNodeWithText("Melodic Ear Recall").assertIsDisplayed()
        composeRule.onNodeWithText("Hear Melody (3 notes)").assertIsDisplayed()
        saveRootScreenshot("qa-v3-06-harmony-melodic-recall.png")

        composeRule.onNodeWithText("Chord Inversions").performClick()
        composeRule.onNodeWithText("Ear Training: Chord Inversions").assertIsDisplayed()
        composeRule.onNodeWithText("1st Inversion (3rd in bass)").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Cadences (V–I)").performScrollTo().performClick()
        composeRule.onNodeWithText("Ear Training: Cadence Recognition").assertIsDisplayed()
        composeRule.onNodeWithText("Deceptive Cadence (V – vi)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v3-07-harmony-cadences.png")
    }

    @Test
    fun toolsScreenShowsKeybedPrefsInversionsMidiStatusAndBackupCard() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen(
                    midiState = MidiConnectionState(isSupported = true),
                )
            }
        }

        composeRule.onNodeWithText("Keybed & Staff Preferences").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("USB MIDI Keyboard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ready (USB)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Progress Backup & Safety").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export JSON").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Import JSON").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Reset All Progress").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v3-08-tools-midi-backup.png")
    }

    @Test
    fun pathScreenShowsUnitsSixToEightMockExamAndStudyAnalyticsDashboard() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold(
                    progress = UserProgress(
                        bestExamScores = mapOf(1 to 88),
                        practicedDatesIso = setOf("2026-12-01", "2026-12-02", "2026-12-03"),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("All 12 Harmony Units Interactive").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Harmonic Minor: Raised 7th").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mock Exam Simulator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("LOCAL PRACTICE HEATMAP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("DOMAIN MASTERY BREAKDOWN").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("TODAY'S 5-MIN STUDY PLAN").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-01-path-analytics-units8.png")
    }

    @Test
    fun lessonScreenSupportsUnitSixMockExamAndTripletsWithSwing() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen()
            }
        }

        composeRule.onNodeWithText("6. Harm. Min").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Harmonic Minor: Raised 7th").onFirst().assertIsDisplayed()
        saveRootScreenshot("qa-v4-02-lesson-unit6-harmonic-minor.png")

        composeRule.onNodeWithText("Mock Exam").performScrollTo().performClick()
        composeRule.onNodeWithText("TIMED MOCK EXAM SIMULATOR").assertIsDisplayed()
        composeRule.onNodeWithText("Start Grade 1 Timed Exam").performScrollTo().performClick()
        composeRule.onNodeWithText("Next Question").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-03-lesson-mock-exam.png")

        composeRule.onAllNodesWithText("Rhythm").onFirst().performScrollTo().performClick()
        composeRule.onNodeWithText("Swing 2:1").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Eighth-Note Triplets").onFirst().performScrollTo().performClick()
        composeRule.onAllNodesWithText("Eighth-Note Triplets").onFirst().performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-04-lesson-rhythm-triplets-swing.png")
    }

    @Test
    fun harmonyScreenSupportsFunctionalScaleDegreeSolfege() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Scale Degrees (Do–Ti)").performScrollTo().performClick()
        composeRule.onNodeWithText("Functional Ear: Scale Degrees").assertIsDisplayed()
        composeRule.onNodeWithText("Cadence + Note").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-05-harmony-solfege.png")
    }

    @Test
    fun toolsScreenShowsProgressionBuilderGuitarFretboardDroneIntegrityAndAboutCard() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen(
                    savedCustomProgressions = listOf(
                        CustomProgressionPreset(
                            id = "demo_v4",
                            name = "V/V Turnaround",
                            slots = listOf(
                                ProgressionSlot(RomanChordToken.I.id),
                                ProgressionSlot(RomanChordToken.V_of_V.id),
                            ),
                        ),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Roman Numeral Progression Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("V/V Turnaround").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-06-tools-progression-builder.png")

        composeRule.onNodeWithText("Guitar Fretboard Visualizer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nylon Pluck").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Practice Metronome").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-07-tools-guitar-fretboard.png")

        composeRule.onNodeWithText("Practice Drone & Concert Pitch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Strict SHA-256 Check").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("About, Privacy & Licenses").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("View Offline Privacy Policy").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("View Offline Privacy Policy").performClick()
        composeRule.onNode(hasText("Zero-PII Offline Privacy Policy") and hasAnyAncestor(isDialog())).assertIsDisplayed()
        composeRule.onNode(hasText("Close") and hasAnyAncestor(isDialog())).performClick()
        composeRule.onNodeWithText(
            "Typography Licenses (SIL OFL 1.1): Inter, JetBrains Mono, and Plus Jakarta Sans.",
        ).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v4-08-tools-drone-backup-about.png")
    }

    @Test
    fun lessonScreenSupportsTermsLabAndAltoTenorClefs() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen()
            }
        }

        composeRule.onNodeWithText("Terms & Signs").performScrollTo().performClick()
        composeRule.onNodeWithText("Grades 1–5 Performance Directions").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Flashcard Quiz").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-01-lesson-terms-lab.png")

        composeRule.onNodeWithText("Key Signatures").performScrollTo().performClick()
        composeRule.onNodeWithText("Alto").performScrollTo().performClick()
        composeRule.onNodeWithText("Tenor").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-02-lesson-alto-tenor-clefs.png")
    }

    @Test
    fun lessonScreenSupportsUnitNineAndInstrumentTransposer() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen()
            }
        }

        composeRule.onNodeWithText("9. Mel. Min").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Melodic Minor: Raised 6th & 7th").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Transposer").performScrollTo().performClick()
        composeRule.onNodeWithText("Key Signatures & Written Pitches").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Concert → Written").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-03-lesson-transposer-unit9.png")
    }

    @Test
    fun harmonyScreenSupportsAdvancedEarLab() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Adv. Ear & Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("Color Chords").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("9th–13th Int.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2-Voice Bass").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Extended & Color Chords").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-04-harmony-advanced-ear.png")
    }

    @Test
    fun toolsScreenSupportsChordIdentifierAndTeacherReports() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Reverse Chord & Scale Identifier").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("C").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Notes").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-05-tools-chord-identifier.png")

        composeRule.onNodeWithText("Teacher Progress Report").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save CSV").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Summary").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pathScreenSupportsTwelveUnitsAndGuidedRoutineTimer() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                MusicTheoryMasterScaffold(
                    progress = UserProgress(
                        bestExamScores = mapOf(1 to 92),
                        practicedDatesIso = setOf("2026-12-01", "2026-12-02", "2026-12-03"),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("All 12 Harmony Units Interactive").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pivot Chord Modulation (C → G)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Guided Practice Routine").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("5 min").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("10 min").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("15 min").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-06-path-units12-routine-timer.png")
    }

    @Test
    fun sheetMusicLightLessonScreenRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                LessonScreen()
            }
        }

        composeRule.onNodeWithContentDescription("Clef Treble Clef").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FORMULA FLOW").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Select Note on Piano").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-07-sheet-light-lesson.png")
    }

    @Test
    fun highContrastToolsScreenRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.HighContrastInk) {
                ToolsScreen(selectedThemeMode = AppThemeMode.HighContrastInk)
            }
        }

        composeRule.onNodeWithText("Appearance & Accessibility").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Theme High Contrast").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Teacher Progress Report").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v5-08-high-contrast-tools.png")
    }

    @Test
    fun v6SatbLabWorkbenchAndFixDrillRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("4-PART SATB VOICE-LEADING").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grand Staff Rules Checker").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("0 Faults").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Spot & Fix Drill").performScrollTo().performClick()
        composeRule.onNodeWithText("Spot the Voice-Leading Fault").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-01-satb-lab.png")
    }

    @Test
    fun v6AsymmetricMetersAndBeamingLabRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("5/4").performScrollTo().performClick()
        composeRule.onAllNodesWithText("5/4 Asymmetric 3+2").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7/8").performScrollTo().performClick()
        composeRule.onAllNodesWithText("7/8 Irregular 2+2+3").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Meter & Beaming").performScrollTo().performClick()
        composeRule.onNodeWithText("METER, RESTS & BEAMING LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-02-meters-beaming-lab.png")
    }

    @Test
    fun v6AnalysisLabFiguredBassAndExcerptsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("FIGURED BASS REALIZATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Bass").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Full Chord").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("4-Bar Excerpts").performScrollTo().performClick()
        composeRule.onNodeWithText("CLASSICAL CHORALE & SONATA EXCERPTS").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-03-analysis-figured-bass.png")
    }

    @Test
    fun v6AnalysisLabNonChordTonesRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Non-Chord Tones").performScrollTo().performClick()
        composeRule.onNodeWithText("NON-CHORD TONE & EMBELLISHMENT TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear With Chords").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Isolate Resolution").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-04-analysis-non-chord-tones.png")
    }

    @Test
    fun v6ToolsPolyrhythmTrainerAndEightMeterMetronomeRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Practice Metronome").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("9/8").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("7/8").onFirst().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Polyrhythm & Cross-Rhythm Trainer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("4:3").performScrollTo().performClick()
        composeRule.onNodeWithText("Left Hand (3)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Right Hand (4)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-05-tools-polyrhythm-8meters.png")
    }

    @Test
    fun v6ToolsBassUkuleleAndGuitarCapoRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Guitar Fretboard Visualizer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bass 4").performScrollTo().performClick()
        composeRule.onNodeWithText("Ukulele").performScrollTo().performClick()
        composeRule.onNodeWithText("Capo 0").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("+").performScrollTo().performClick()
        composeRule.onNodeWithText("Capo 1").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-06-tools-fretboard-bass-ukulele-capo.png")
    }

    @Test
    fun v6CustomPracticeDecksAndQuizRunnerRenderCleanly() {
        val sampleDeck = CustomStudyDeck(
            id = "qa_deck_1",
            title = "Grade 5 Theory Mix",
            topics = setOf(CustomDeckTopic.KeySignatures, CustomDeckTopic.FiguredBass),
            targetGrade = 5,
            questionCount = 5,
        )
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(
                    lessonMode = LessonTabMode.CustomDecks,
                    progress = UserProgress(savedCustomDecks = listOf(sampleDeck)),
                )
            }
        }

        composeRule.onNodeWithText("CUSTOM PRACTICE DECK BUILDER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grade 5 Theory Mix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Quiz").performScrollTo().performClick()
        composeRule.onNodeWithText("CUSTOM DECK QUIZ • GRADE 5 THEORY MIX").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-07-custom-decks-quiz.png")
    }

    @Test
    fun v6SheetMusicLightAnalysisScreenRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("FIGURED BASS REALIZATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BASS E3").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v6-08-v6-sheet-light-analysis.png")
    }

    @Test
    fun v7MockExamsGradesSixToEightRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.MockExam)
            }
        }

        composeRule.onNodeWithText("Grade 6").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grade 7").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grade 8").performScrollTo().performClick()
        composeRule.onNodeWithText("Start Grade 8 Timed Exam").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-01-mock-exam-grades6to8.png")
    }

    @Test
    fun v7SatbSpeciesCounterpointStudioRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("Export SATB .mid").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Counterpoint").performScrollTo().performClick()
        composeRule.onNodeWithText("FUX 2-VOICE COUNTERPOINT").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("0 Faults").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2nd Species (2:1)").performScrollTo().performClick()
        composeRule.onNodeWithText("Hear 2-Voice").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-02-satb-species-counterpoint.png")
    }

    @Test
    fun v7AnalysisLabMusicalFormRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Form & Phrase").performScrollTo().performClick()
        composeRule.onNodeWithText("MUSICAL FORM & PHRASE ARCHITECTURE").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sonata-Allegro").performScrollTo().performClick()
        composeRule.onNodeWithText("Hear Phrase Blueprint").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-03-analysis-musical-form.png")
    }

    @Test
    fun v7HarmonyJazzVoicingsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("JAZZ HARMONY & REHARMONIZATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ii7 – ♭II7 – Imaj7").performScrollTo().performClick()
        composeRule.onNodeWithText("Play Turnaround").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-04-harmony-jazz-voicings.png")
    }

    @Test
    fun v7HarmonyMelodicDictationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Staff Dictation").performScrollTo().performClick()
        composeRule.onNodeWithText("GUIDED MELODIC DICTATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Key + Melody").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Check Dictation").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-05-harmony-melodic-dictation.png")
    }

    @Test
    fun v7TranspositionInstrumentAtlasRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }

        composeRule.onNodeWithText("Instrument Atlas").performScrollTo().performClick()
        composeRule.onNodeWithText("ORCHESTRAL INSTRUMENT ATLAS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("B♭ Clarinet").performScrollTo().performClick()
        composeRule.onNodeWithText("Audition Low → Sweet → High").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-06-lesson-instrument-atlas.png")
    }

    @Test
    fun v7ToolsMidiAndPdfExportControlsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Export .mid").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save PDF").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Summary").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-07-tools-midi-pdf-export.png")
    }

    @Test
    fun v7RuntimePdfWriterEmitsValidPdfAndSheetLightJazzRendersCleanly() {
        val cert = PdfCertificateBuilder.build(
            progress = UserProgress(
                learnerName = "QA Learner",
                bestExamScores = mapOf(1 to 92, 8 to 95),
            ),
            generatedDateIso = "2026-12-03",
        )
        val baos = ByteArrayOutputStream()
        PdfProgressReportWriter.writePdf(cert, baos)
        val pdfBytes = baos.toByteArray()
        assertTrue("Expected PDF > 1000 bytes, got ${pdfBytes.size}", pdfBytes.size > 1000)
        assertEquals("%PDF-", String(pdfBytes.copyOfRange(0, 5), Charsets.US_ASCII))

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("JAZZ HARMONY & REHARMONIZATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Turnaround").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v7-08-pdf-runtime-and-light-jazz.png")
    }

    @Test
    fun v8SatbSpecies45AndMusicXmlRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("Export .musicxml").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Counterpoint").performScrollTo().performClick()
        composeRule.onNodeWithText("4th Species (Syncopated)").performScrollTo().performClick()
        composeRule.onNodeWithText("5th Species (Florid)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export .mid").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-01-satb-species4-5-musicxml.png")
    }

    @Test
    fun v8AnalysisLabPostTonalRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Post-Tonal").performScrollTo().performClick()
        composeRule.onNodeWithText("PITCH-CLASS SET & PRIME FORM").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("TWELVE-TONE MATRIX LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Modern Sonority").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-02-analysis-post-tonal.png")
    }

    @Test
    fun v8HarmonyChordDictationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Chord Dictation").performScrollTo().performClick()
        composeRule.onNodeWithText("4-CHORD HARMONIC DICTATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Progression").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Check Chords").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-03-harmony-harmonic-dictation.png")
    }

    @Test
    fun v8ToolsTemperamentLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("HISTORICAL TEMPERAMENTS & INTONATION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 12-TET").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Meantone").performScrollTo().performClick()
        composeRule.onNodeWithText("Hear Meantone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 12-TET").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-04-tools-temperament-lab.png")
    }

    @Test
    fun v8LessonSightReadingEtudeRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SpeedReader)
            }
        }

        composeRule.onNodeWithText("8-Bar Etude Flow").performScrollTo().performClick()
        composeRule.onNodeWithText("CONTINUOUS SIGHT-READING ETUDE").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Etude").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("New Etude").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-05-lesson-sight-reading-etude.png")
    }

    @Test
    fun v8PathAdaptiveMasteryAndSmartMixRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                PathScreen()
            }
        }

        composeRule.onNodeWithText("ADAPTIVE MASTERY HEATMAP").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Start Smart 10Q Mix").performScrollTo().performClick()
        composeRule.onNodeWithText("Q1/10", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-06-path-adaptive-mastery.png")
    }

    @Test
    fun v8ToolsEncryptedBackupAndPrivacyAuditRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Encrypted Export").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Encrypted Import").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Offline Privacy & Storage Audit").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("100% Offline Verified").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Local Data").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-07-tools-encrypted-backup-privacy-audit.png")
    }

    @Test
    fun v8RuntimeCryptoXmlAndHighContrastPostTonalVerify() {
        val xml = MusicXmlWriter.encodeSatbToMusicXml(
            chords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 71),
            ),
            title = "Runtime QA Chorale",
        )
        assertTrue(xml.contains("<score-partwise version=\"4.0\">"))

        val plainJson = ProgressBackupCodec.encode(UserProgress(learnerName = "Runtime QA", xpTotal = 1999))
        val encrypted = EncryptedBackupCodec.encryptJson(plainJson, "Pixel-11-AES-GCM-Pass").getOrThrow()
        val decrypted = EncryptedBackupCodec.decryptToJson(encrypted, "Pixel-11-AES-GCM-Pass")
        assertTrue(decrypted is EncryptedBackupDecodeResult.Success)
        val restored = ProgressBackupCodec.decodeAndValidate(
            (decrypted as EncryptedBackupDecodeResult.Success).plaintextJson,
            requireValidChecksum = true,
        )
        assertTrue(restored is BackupImportResult.Success)
        assertEquals(1999, (restored as BackupImportResult.Success).progress.xpTotal)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.HighContrastInk) {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Post-Tonal").performScrollTo().performClick()
        composeRule.onNodeWithText("PITCH-CLASS SET & PRIME FORM").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v8-08-runtime-crypto-xml-high-contrast.png")
    }

    @Test
    fun v9ModulationPivotLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Modulation").performScrollTo().performClick()
        composeRule.onNodeWithText("MODULATION & PIVOT-CHORD LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Modulation").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-01-analysis-modulation.png")
    }

    @Test
    fun v9FugueExpositionLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("Fugue Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("BAROQUE FUGUE EXPOSITION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Exposition").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Invert at 8ve").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-02-satb-fugue-lab.png")
    }

    @Test
    fun v9TonnetzChromaticLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Tonnetz PLR").performScrollTo().performClick()
        composeRule.onNodeWithText("NEO-RIEMANNIAN TONNETZ & +6 LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("L").performScrollTo().performClick()
        composeRule.onNodeWithText("Play Chain").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-03-analysis-tonnetz-plr.png")
    }

    @Test
    fun v9RhythmicDictationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Rhythm Ear").performScrollTo().performClick()
        composeRule.onNodeWithText("RHYTHMIC DICTATION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Groove").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Check Rhythm").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-04-harmony-rhythmic-dictation.png")
    }

    @Test
    fun v9ToolsHarmonicSeriesRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("HARMONIC SERIES & OVERTONES").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Additive Mix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sweep H1–H8").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-05-tools-harmonic-series.png")
    }

    @Test
    fun v9ToolsScoreImporterRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("OFFLINE SCORE IMPORTER (.MID / .XML)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Sample Score").performScrollTo().performClick()
        composeRule.onNodeWithText("Audition Imported Score").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-06-tools-score-importer.png")
    }

    @Test
    fun v9ToolsPrintableWorksheetsAndStudioProfilesRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Printable Staff & Quiz PDFs").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Worksheet PDF").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Local Studio Profiles").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1/5 Profiles").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Add Studio Profile").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-07-tools-worksheets-profiles.png")
    }

    @Test
    fun v9RuntimePdfScoreImportAndLightTonnetzVerify() {
        val spec = PdfWorksheetBuilder.build(
            template = WorksheetTemplate.KeyScaleQuizWithKey,
            customHeader = "Runtime QA Quiz",
            learnerName = "Pixel Tester",
        )
        val baos = ByteArrayOutputStream()
        PdfWorksheetWriter.writePdf(spec, baos)
        val pdfBytes = baos.toByteArray()
        assertTrue(pdfBytes.size > 1000)
        assertEquals("%PDF-", String(pdfBytes.take(5).toByteArray(), Charsets.US_ASCII))

        val midiBytes = StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(listOf(60, 64, 67), listOf(65, 69, 72)),
            trackName = "QA MIDI",
        )
        assertTrue(SafeScoreImporter.importAuto(midiBytes) is ScoreImportResult.Success)
        val xmlPayload = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = listOf(listOf(60, 64, 67)),
            title = "QA XML",
        )
        assertTrue(SafeScoreImporter.importAuto(xmlPayload.toByteArray(Charsets.UTF_8)) is ScoreImportResult.Success)
        assertTrue(SafeScoreImporter.importAuto("<!DOCTYPE x><score-partwise/>".toByteArray(Charsets.UTF_8)) is ScoreImportResult.Failure)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Tonnetz PLR").performScrollTo().performClick()
        composeRule.onNodeWithText("NEO-RIEMANNIAN TONNETZ & +6 LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v9-08-runtime-pdf-import-light-tonnetz.png")
    }

    @Test
    fun v10JazzChordScaleLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Chord-Scale Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("CHORD-SCALE & REHARMONIZATION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Chord-Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Reharm").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-01-harmony-jazz-chord-scale.png")
    }

    @Test
    fun v10TermsOrnamentsLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.TermsLab)
            }
        }

        composeRule.onNodeWithText("Ornaments Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("BAROQUE ORNAMENTATION & ARTICULATION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Concert").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Slow (0.6x)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-02-terms-ornaments-lab.png")
    }

    @Test
    fun v10ToolsModalInterchangeRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("MODAL INTERCHANGE & BORROWED CHORDS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Borrowed Prog").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Borrowed .mid").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-03-tools-modal-interchange.png")
    }

    @Test
    fun v10LessonChordSightPlayingRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SpeedReader)
            }
        }

        composeRule.onNodeWithText("Chord Play").performScrollTo().performClick()
        composeRule.onNodeWithText("POLYPHONIC CHORD SIGHT-PLAYING").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Target Chord").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Clear Keys").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-04-lesson-chord-sight-playing.png")
    }

    @Test
    fun v10ToolsWorldScalesRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("WORLD SCALES & GLOBAL MODE ATLAS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear World Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear With Drone").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-05-tools-world-scales.png")
    }

    @Test
    fun v10LessonOrchestralCClefRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }

        composeRule.onNodeWithText("C-Clef Score").performScrollTo().performClick()
        composeRule.onNodeWithText("ORCHESTRAL SCORE & C-CLEF LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Concert Pitch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Written Pitch").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-06-lesson-orchestral-cclef.png")
    }

    @Test
    fun v10ToolsWavBounceAndPinAuditRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Offline 16-Bit .WAV Bounce").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export .wav Clip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Studio PIN Lock & Audit Log").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audit Chain Verified").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Enable Studio PIN").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-07-tools-wav-bounce-pin-audit.png")
    }

    @Test
    fun v10RuntimeWavPinAuditAndHighContrastCClefVerify() {
        val wavBytes = SafeWavExporter.renderPresetToWav(WavBouncePreset.CadenceProgression).getOrThrow()
        assertTrue(wavBytes.size > 44)
        assertEquals("RIFF", String(wavBytes.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(wavBytes.sliceArray(8..11), Charsets.US_ASCII))

        val pinRecord = StudioSecurityLockEngine.createPinRecord("7391").getOrThrow()
        assertFalse("7391" in StudioSecurityLockEngine.encodePinRecord(pinRecord))
        assertTrue(StudioSecurityLockEngine.verifyPin(pinRecord, "0000").first is PinVerifyOutcome.WrongPin)
        assertEquals(PinVerifyOutcome.Success, StudioSecurityLockEngine.verifyPin(pinRecord, "7391").first)

        val log1 = StudioSecurityLockEngine.appendAuditEntry(emptyList(), "2026-12-03T12:00:00Z", "PIN", "Enabled studio PIN")
        val log2 = StudioSecurityLockEngine.appendAuditEntry(log1, "2026-12-03T12:01:00Z", "WAV", "Bounced cadence clip")
        assertTrue(StudioSecurityLockEngine.verifyAuditChain(log2))
        val tampered = listOf(log2[0].copy(summary = "Altered"), log2[1])
        assertFalse(StudioSecurityLockEngine.verifyAuditChain(tampered))

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.HighContrastInk) {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }

        composeRule.onNodeWithText("C-Clef Score").performScrollTo().performClick()
        composeRule.onNodeWithText("ORCHESTRAL SCORE & C-CLEF LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v10-08-runtime-wav-pin-high-contrast-cclef.png")
    }

    @Test
    fun v11AnalysisSerialMatrixRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("12-Tone Matrix").performScrollTo().performClick()
        composeRule.onNodeWithText("12-TONE SERIALISM & MATRIX LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Tone Row").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-01-analysis-serial-matrix.png")
    }

    @Test
    fun v11SatbPartWritingGraderRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("Part-Writing").performScrollTo().performClick()
        composeRule.onNodeWithText("INTERACTIVE SATB PART-WRITING").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 4-Part Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grade & Submit").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-02-satb-part-writing.png")
    }

    @Test
    fun v11ToolsNegativeHarmonyRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("NEGATIVE HARMONY & AXIS MIRROR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Original").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Negative").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-03-tools-negative-harmony.png")
    }

    @Test
    fun v11HarmonyWalkingBassRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Walking Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("WALKING-BASS & CONTINUO LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Bass + Chords").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Bass Only").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-04-harmony-walking-bass.png")
    }

    @Test
    fun v11LessonMetricModulationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("Metric Mod").performScrollTo().performClick()
        composeRule.onNodeWithText("METRIC MODULATION & TUPLETS LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Transition").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Target Pulse").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-05-lesson-metric-modulation.png")
    }

    @Test
    fun v11ToolsAcousticTuningTrainerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("ACOUSTIC BEATS & TUNING TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Dyad").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Check Tuning").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-06-tools-acoustic-tuning.png")
    }

    @Test
    fun v11ToolsAbcLeadSheetAndSignedCertRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("OFFLINE ABC NOTATION LEAD-SHEET").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition ABC").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SIGNED PRACTICE CERTIFICATES").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Generate Signed Token").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-07-tools-abc-and-signed-cert.png")
    }

    @Test
    fun v11RuntimeAbcSignedCertAndLightSerialMatrixVerify() {
        val abcRes = AbcNotationEngine.parse(AbcNotationEngine.presets.first().abcText)
        assertTrue(abcRes is AbcParseResult.Success)
        val wav = AbcNotationEngine.exportWav((abcRes as AbcParseResult.Success).score).getOrThrow()
        assertTrue(wav.size > 44)
        assertEquals("RIFF", String(wav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.sliceArray(8..11), Charsets.US_ASCII))

        val certToken = SignedCertificateEngine.issueToken(
            UserProgress(learnerName = "Pixel Student", xpTotal = 2500),
            "Studio-Key-2026",
            "2026-12-03",
        ).getOrThrow()
        assertFalse("Studio-Key-2026" in certToken)
        val certVerified = SignedCertificateEngine.verifyToken(certToken, "Studio-Key-2026")
        assertTrue(certVerified is CertificateVerifyResult.Valid)
        assertEquals(2500, (certVerified as CertificateVerifyResult.Valid).claims.xpTotal)
        assertTrue(SignedCertificateEngine.verifyToken(certToken, "Wrong-Key-2026") is CertificateVerifyResult.Invalid)
        val mutated = certToken.dropLast(1) + if (certToken.last() == 'A') 'B' else 'A'
        assertTrue(SignedCertificateEngine.verifyToken(mutated, "Studio-Key-2026") is CertificateVerifyResult.Invalid)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("12-Tone Matrix").performScrollTo().performClick()
        composeRule.onNodeWithText("12-TONE SERIALISM & MATRIX LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v11-08-runtime-abc-cert-light-serial.png")
    }

    @Test
    fun v12AnalysisSchenkerianReductionRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Schenkerian").performScrollTo().performClick()
        composeRule.onNodeWithText("SCHENKERIAN REDUCTION LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-01-analysis-schenkerian.png")
    }

    @Test
    fun v12TransposerOrchestrationLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }

        composeRule.onNodeWithText("Orchestration").performScrollTo().performClick()
        composeRule.onNodeWithText("ORCHESTRATION & TIMBRE BLEND LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-02-lesson-orchestration.png")
    }

    @Test
    fun v12HarmonyPolychordLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Polychords").performScrollTo().performClick()
        composeRule.onNodeWithText("POLYCHORDS & UPPER-STRUCTURE LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-03-harmony-polychords.png")
    }

    @Test
    fun v12SolfegeSightSingingCoachRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Scale Degrees (Do–Ti)").performScrollTo().performClick()
        composeRule.onNodeWithText("Sight-Singing").performScrollTo().performClick()
        composeRule.onNodeWithText("Movable-Do Sight-Singing Coach").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Key Cadence").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-04-ear-sight-singing.png")
    }

    @Test
    fun v12RhythmAsymmetricGrooveLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("ASYMMETRIC METER & GROOVE SEQUENCER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play 2-Bar Groove").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-05-lesson-asymmetric-groove.png")
    }

    @Test
    fun v12ToolsMicrotonalEdoExplorerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Microtonal EDO & Xen-Scale Explorer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Just Intonation Fidelity (31-EDO)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-06-tools-microtonal-edo.png")
    }

    @Test
    fun v12ToolsScalaStudioAndIntegrityVaultRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Studio Integrity Fingerprint & Sanitization Vault").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Offline Scala (.scl) Tuning Studio").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-07-tools-scala-integrity.png")
    }

    @Test
    fun v12RuntimeScalaEdoIntegrityAndLightThemeVerify() {
        val parsed = ScalaTuningEngine.parse(ScalaTuningEngine.presets.first().sclText)
        assertTrue(parsed is ScalaParseResult.Success)
        val scalaWav = ScalaTuningEngine.exportWav((parsed as ScalaParseResult.Success).scale).getOrThrow()
        assertTrue(scalaWav.size > 44)
        assertEquals("RIFF", String(scalaWav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(scalaWav.sliceArray(8..11), Charsets.US_ASCII))

        val edoWav = MicrotonalEdoEngine.exportWav(
            MicrotonalEdoEngine.scaleFrequenciesHz(MicrotonalEdoEngine.presets.first()),
        ).getOrThrow()
        assertTrue(edoWav.size > 44)
        assertEquals("RIFF", String(edoWav.sliceArray(0..3), Charsets.US_ASCII))

        val rep1 = StudioIntegrityEngine.computeReport(UserProgress(), StudioPinStatus(), SecurityAuditSnapshot())
        val rep2 = StudioIntegrityEngine.computeReport(UserProgress(), StudioPinStatus(), SecurityAuditSnapshot())
        val repTamper = StudioIntegrityEngine.computeReport(
            UserProgress(),
            StudioPinStatus(),
            SecurityAuditSnapshot(chainVerified = false),
        )
        assertEquals(64, rep1.stateFingerprintHex.length)
        assertEquals(rep1.stateFingerprintHex, rep2.stateFingerprintHex)
        assertFalse(rep1.stateFingerprintHex == repTamper.stateFingerprintHex)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Clear Weak Spots").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Studio Integrity Fingerprint & Sanitization Vault").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v12-08-runtime-scala-edo-integrity-light.png")
    }

    @Test
    fun v13AnalysisPartimentoGalantLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Partimento").performScrollTo().performClick()
        composeRule.onNodeWithText("PARTIMENTO & GALANT SCHEMA LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Galant Schema Identification Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-01-analysis-partimento.png")
    }

    @Test
    fun v13SatbCanonInvertibleStudioRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }

        composeRule.onNodeWithText("Canon & Inv.").performScrollTo().performClick()
        composeRule.onNodeWithText("CANON & INVERTIBLE COUNTERPOINT STUDIO").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Invertible Counterpoint Checker").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-02-satb-canon-invertible.png")
    }

    @Test
    fun v13HarmonyModalBitonalEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Cadences (V–I)").performScrollTo().performClick()
        composeRule.onNodeWithText("Modal & Bitonal").performScrollTo().performClick()
        composeRule.onNodeWithText("MODAL CADENCE & BITONAL EAR TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Mystery Prompt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-03-harmony-modal-bitonal.png")
    }

    @Test
    fun v13RhythmHemiolaCrossAccentRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("Hemiola & Cross-Accent").performScrollTo().performClick()
        composeRule.onNodeWithText("HEMIOLA & CROSS-ACCENT STUDIO").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Dual Lanes").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-04-lesson-hemiola-cross-accent.png")
    }

    @Test
    fun v13ToolsCagedFretboardVoicingRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("CAGED & Drop-2 Fretboard Voicing Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Tab .txt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-05-tools-caged-fretboard.png")
    }

    @Test
    fun v13ToolsFourierTimbreAndScoreAnalyzerRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Additive Fourier Timbre & Waveform Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Score Key & Structure Analyzer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Top Krumhansl-Schmuckler Key Candidates").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bar 1").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-06-tools-timbre-score-analyzer.png")
    }

    @Test
    fun v13ToolsRecoveryPhraseDryRunVaultRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Recovery Phrase & Dry-Run Verifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Generate Phrase").performScrollTo().performClick()
        composeRule.onNodeWithText("Generated Phrase (Masked)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verify .mtmenc File").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-07-tools-recovery-vault.png")
    }

    @Test
    fun v13RuntimeTimbreScoreRecoveryAndLightThemeVerify() {
        val brassWav = SpectralTimbreEngine.exportWav(440.0, TimbrePreset.WarmBrass.weights).getOrThrow()
        assertTrue(brassWav.size > 44)
        assertEquals("RIFF", String(brassWav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(brassWav.sliceArray(8..11), Charsets.US_ASCII))

        val scoreRes = ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.BachCMajor)
        assertTrue(scoreRes is ScoreAnalysisResult.Success)
        assertEquals("C Major", (scoreRes as ScoreAnalysisResult.Success).report.topKeys.first().keyLabel)

        val dryRun = BackupRecoveryVaultEngine.runInMemorySelfTest(
            UserProgress(xpTotal = 1234, completedLessonIds = setOf("unit_1_staff")),
        )
        assertTrue(dryRun is DryRunVerifyResult.Success)
        val dryReport = (dryRun as DryRunVerifyResult.Success).report
        assertTrue(dryReport.sha256IntegrityVerified)
        assertEquals(1234, dryReport.recoveredXpTotal)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Score Key & Structure Analyzer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Recovery Phrase & Dry-Run Verifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verify .mtmenc File").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v13-08-runtime-timbre-score-recovery-light.png")
    }

    @Test
    fun v14AnalysisMessiaenModesRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Messiaen Modes").performScrollTo().performClick()
        composeRule.onNodeWithText("MESSIAEN MODES OF LIMITED TRANSPOSITION").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Messiaen Symmetry Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-01-analysis-messiaen-modes.png")
    }

    @Test
    fun v14HarmonyRootlessJazzCompingRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Rootless Comping").performScrollTo().performClick()
        composeRule.onNodeWithText("ROOTLESS JAZZ COMPING & GUIDE-TONES").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Comping Progression").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-02-harmony-rootless-comping.png")
    }

    @Test
    fun v14HarmonyContrapuntalMotionEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Adv. Ear & Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("2-Voice Motion").performScrollTo().performClick()
        composeRule.onNodeWithText("TWO-VOICE CONTRAPUNTAL MOTION EAR TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 2-Voice Passage").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-03-harmony-contrapuntal-motion.png")
    }

    @Test
    fun v14RhythmEuclideanBjorklundRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Euclidean Rings").performScrollTo().performClick()
        composeRule.onNodeWithText("EUCLIDEAN RHYTHM & BJORKLUND POLYGON STUDIO").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Polygon").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-04-lesson-euclidean-rhythm.png")
    }

    @Test
    fun v14AnalysisMotifTransformationLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Form & Phrase").performScrollTo().performClick()
        composeRule.onNodeWithText("Motif Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("MOTIF DEVELOPMENT & TRANSFORMATION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear A → B Transform").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-05-analysis-motif-transform.png")
    }

    @Test
    fun v14ToolsPianoFingeringCoachRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Piano Scale & Arpeggio Fingering Coach").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Parallel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Scale Fingering Recall Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-06-tools-piano-fingering.png")
    }

    @Test
    fun v14ToolsScoreVoiceLeadingAuditorRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Score Voice-Leading & Parallel Auditor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Audited Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Parallel Fifths & Octaves Demo").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Violation: Parallel 5th").onFirst().performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-07-tools-voice-leading-auditor.png")
    }

    @Test
    fun v14RuntimeRotationEntropyAndLightThemeVerify() {
        assertEquals(2, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode1))
        assertEquals(3, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode2))
        val tresillo = EuclideanRhythmEngine.bjorklund(3, 8, 0)
        assertEquals(listOf(true, false, false, true, false, false, true, false), tresillo)

        val auditClean = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.CleanChorale)
        assertTrue(auditClean is ScoreVoiceLeadingAuditResult.Success)
        assertEquals(100, (auditClean as ScoreVoiceLeadingAuditResult.Success).report.cleanScorePercent)

        val rotRes = BackupRotationEngine.runInMemoryRotationSelfTest(
            UserProgress(xpTotal = 1550, completedLessonIds = setOf("unit_1_staff", "unit_3_major_scale")),
        )
        assertTrue(rotRes is BackupRotationResult.Success)
        val rotReport = (rotRes as BackupRotationResult.Success).report
        assertEquals(1550, rotReport.recoveredXpTotal)
        assertEquals(2, rotReport.recoveredLessonsCount)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Backup Passphrase Rotation & Entropy Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Rotation Self-Test").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Clear Buffers").onFirst().performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v14-08-runtime-rotation-entropy-light.png")
    }

    @Test
    fun v15HarmonyDropVoicingArrangerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Drop-2 / Block").performScrollTo().performClick()
        composeRule.onNodeWithText("DROP-2 / DROP-3 & LOCKED-HANDS LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Voicing").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Drop-Voicing Arranging Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-01-harmony-drop-voicing.png")
    }

    @Test
    fun v15AnalysisChromaticPreDominantRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Modulation").performScrollTo().performClick()
        composeRule.onNodeWithText("Chromatic Pre-Dom").performScrollTo().performClick()
        composeRule.onNodeWithText("CHROMATIC PRE-DOMINANTS LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Resolution").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Chromatic Pre-Dominant Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-02-analysis-chromatic-predom.png")
    }

    @Test
    fun v15TransposerStringAcousticsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }

        composeRule.onNodeWithText("String Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("STRING HARMONICS & DOUBLE-STOP LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Double-Stops").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("String Writing Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-03-lesson-string-acoustics.png")
    }

    @Test
    fun v15RhythmTupletSwingLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }

        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Swing & Tuplets").performScrollTo().performClick()
        composeRule.onNodeWithText("TUPLET & MICRO-TIMING SWING LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Pattern").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Micro-Timing & Tuplets Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-04-lesson-tuplet-swing.png")
    }

    @Test
    fun v15HarmonyChromaticIntonationEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }

        composeRule.onNodeWithText("Adv. Ear & Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("Chromatic & Cents").performScrollTo().performClick()
        composeRule.onNodeWithText("CHROMATIC SOLFÈGE & INTONATION BEATS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Cadence + Tone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Intonation Beats").performScrollTo().performClick()
        composeRule.onNodeWithText("ACOUSTIC INTONATION & BEATS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Dyad (Beats)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-05-harmony-chromatic-intonation.png")
    }

    @Test
    fun v15AnalysisColtraneMatrixRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }

        composeRule.onNodeWithText("Tonnetz PLR").performScrollTo().performClick()
        composeRule.onNodeWithText("Coltrane Matrix").performScrollTo().performClick()
        composeRule.onNodeWithText("COLTRANE CHANGES & MULTI-TONIC MATRIX").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Coltrane Cycle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Multi-Tonic Matrix Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-06-analysis-coltrane-matrix.png")
    }

    @Test
    fun v15ToolsScoreTransposerWorkbenchRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Score Key-Transposer & Voice Extractor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Import .mid/.xml").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Transformed").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Transposed .mid").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-07-tools-score-transposer.png")
    }

    @Test
    fun v15RuntimeBackupDiffPiiGateAndLightThemeVerify() {
        val drop = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.Drop2)
        assertEquals(listOf(55, 60, 64, 71), drop.voicedMidis)
        val col = ColtraneMatrixEngine.buildProgression(ColtraneAxis.BGEb, ColtranePatternStyle.GiantStepsCycle)
        assertTrue(col.steps.size >= 7)
        val tr = ScoreTransposerWorkbench.transformPreset(TransposerDemoPreset.ChoraleCMajor, 2, VoiceSplitMode.TopMelody)
        assertTrue(tr is ScoreTransposeResult.Success)
        assertTrue(ChromaticIntonationEngine.centsToFrequency(440.0, 20) > 444.0)

        val selfDiff = BackupDiffPiiGateEngine.runInMemoryDiffSelfTest(
            UserProgress(xpTotal = 1600, completedLessonIds = setOf("unit_1_staff")),
        )
        assertTrue(selfDiff is BackupDiffResult.Success)

        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }

        composeRule.onNodeWithText("Encrypted Backup Diff & PII Gate").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Diff Self-Test").performScrollTo().performClick()
        composeRule.onAllNodesWithText("Clear Buffers").onLast().performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Compare .mtmenc").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Clean Re-Seal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("XP Delta").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v15-08-runtime-backup-diff-light.png")
    }

    @Test
    fun v16HarmonyQuartalModalStudioRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Polychords").performScrollTo().performClick()
        composeRule.onNodeWithText("Quartal / Modal").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Modal Voicing Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Modal Planing").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("QUARTAL, QUINTAL & SO WHAT MODAL LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-01-harmony-quartal-modal.png")
    }

    @Test
    fun v16AnalysisRuleOfOctaveContinuoRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Partimento").performScrollTo().performClick()
        composeRule.onNodeWithText("Rule of the Octave").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Baroque Continuo Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Continuo Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BAROQUE CONTINUO & RULE OF THE OCTAVE").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-02-analysis-rule-of-octave.png")
    }

    @Test
    fun v16LessonArticulationAcousticsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.TermsLab)
            }
        }
        composeRule.onNodeWithText("Ornaments Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("Articulations").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Articulation & Bowing Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Articulation").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ARTICULATION, BOWING & DYNAMICS LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-03-lesson-articulation-acoustics.png")
    }

    @Test
    fun v16LessonPolymeterPhaseVisualizerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Polymeter").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Polymeter & LCM Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Polymeter Cycle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("POLYMETER & PHASE-SHIFT LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-04-lesson-polymeter-phase.png")
    }

    @Test
    fun v16HarmonyVoicingDensityEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Adv. Ear & Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("Voicing & Spread").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Open / Drop-2+4 Spread").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Mystery Voicing").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("VOICING DENSITY & SPREAD EAR LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-05-harmony-voicing-density-ear.png")
    }

    @Test
    fun v16AnalysisForteZPairsLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Post-Tonal").performScrollTo().performClick()
        composeRule.onNodeWithText("Forte & Z-Pairs").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Forte & Z-Relation Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Compare A → B").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FORTE SET CLASSES & Z-RELATED TWINS").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-06-analysis-forte-z-pairs.png")
    }

    @Test
    fun v16ToolsScoreReadinessCheckerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Harmonic Rhythm & Ensemble Fit Profiler").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Score File").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Score Fit").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-07-tools-score-readiness.png")
    }

    @Test
    fun v16RuntimeScoreAttestationLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("HMAC-SHA256 Score & Deck Signer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Attest Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Payload").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Wipe Key Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sign Score / Deck").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v16-08-runtime-score-attestation-light.png")
    }

    @Test
    fun v17HarmonyBarryHarrisStudioRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Drop-2 / Block").performScrollTo().performClick()
        composeRule.onNodeWithText("6th-Diminished").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("6th-Diminished Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 8-Chord Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BARRY HARRIS 6TH-DIMINISHED LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-01-harmony-barry-harris.png")
    }

    @Test
    fun v17AnalysisHarmonicSequencesRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Non-Chord Tones").performScrollTo().performClick()
        composeRule.onNodeWithText("Sequences & Pedals").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Sequences & Pedals Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Sequence").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("HARMONIC SEQUENCES & PEDAL POINTS").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-02-analysis-sequences-pedals.png")
    }

    @Test
    fun v17SatbDoubleCounterpointRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }
        composeRule.onNodeWithText("Canon & Inv.").performScrollTo().performClick()
        composeRule.onNodeWithText("Double Counterpoint").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Invertible Counterpoint Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Original Pair").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("DOUBLE COUNTERPOINT LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-03-satb-double-counterpoint.png")
    }

    @Test
    fun v17RhythmConductingRubatoRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Meter & Beaming").performScrollTo().performClick()
        composeRule.onNodeWithText("Conducting & Rubato").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Conducting & Rubato Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Tempo Curve").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("CONDUCTING & AGOGIC RUBATO LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-04-rhythm-conducting-rubato.png")
    }

    @Test
    fun v17AnalysisModulationEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Modulation").performScrollTo().performClick()
        composeRule.onNodeWithText("Modulation Ear").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("To Dominant (V)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Progression").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MODULATION PIVOT EAR TRAINER").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-05-analysis-modulation-ear.png")
    }

    @Test
    fun v17ToolsRoughnessAcousticsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Roughness Curve").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Psychoacoustics Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Interval Roughness").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PLOMP-LEVELT ACOUSTICS LAB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-06-tools-roughness-acoustics.png")
    }

    @Test
    fun v17ToolsScoreMotifScannerRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Parsons Contour & Imitation Finder").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Scan Local Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Top Motif").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-07-tools-score-motif-scanner.png")
    }

    @Test
    fun v17RuntimeShamirVaultLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("GF(256) Offline Key-Share Splitter").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Split Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Scheme").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Purge Share Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Split Secret").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v17-08-runtime-shamir-vault-light.png")
    }

    @Test
    fun v18HarmonyBebopEnclosuresRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Walking Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("Bebop Enclosures").performScrollTo().performClick()
        composeRule.onNodeWithText("BEBOP ENCLOSURE & GUIDE-TONE STUDIO").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Bebop Line").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bebop Enclosure Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-01-harmony-bebop-enclosures.png")
    }

    @Test
    fun v18AnalysisFugueStrettoRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.SatbLab)
            }
        }
        composeRule.onNodeWithText("Fugue Lab").performScrollTo().performClick()
        composeRule.onNodeWithText("Stretto & Answer").performScrollTo().performClick()
        composeRule.onNodeWithText("FUGUE STRETTO & REAL/TONAL ANSWER LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Stretto").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Fugue Stretto & Answer Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-02-analysis-fugue-stretto.png")
    }

    @Test
    fun v18ToolsBrassValvesSlideRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }
        composeRule.onNodeWithText("Instrument Atlas").performScrollTo().performClick()
        composeRule.onNodeWithText("Brass Valves & Slide").performScrollTo().performClick()
        composeRule.onNodeWithText("BRASS OVERTONES, VALVES & SLIDE LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Bugle Series").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Brass Acoustics & Valve Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-03-transposition-brass-valves.png")
    }

    @Test
    fun v18RhythmBackbeatClaveRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Hemiola & Cross-Accent").performScrollTo().performClick()
        composeRule.onNodeWithText("Backbeat & Clave").performScrollTo().performClick()
        composeRule.onNodeWithText("BACKBEAT DISPLACEMENT & CLAVE SHIFT").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Clave + Pulse").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Backbeat & Clave Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-04-rhythm-backbeat-clave.png")
    }

    @Test
    fun v18AnalysisSymmetricScaleEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Messiaen Modes").performScrollTo().performClick()
        composeRule.onNodeWithText("Symmetric Ear").performScrollTo().performClick()
        composeRule.onNodeWithText("SYMMETRIC & ALTERED COLOR EAR TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Mystery Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Symmetric & Altered Theory Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-05-analysis-symmetric-ear.png")
    }

    @Test
    fun v18ToolsGuitarCagedMatrixRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("CAGED Matrix").performScrollTo().performClick()
        composeRule.onNodeWithText("Play 4-Inversion Neck Run").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("CAGED & Drop-2 Matrix Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-06-tools-caged-matrix.png")
    }

    @Test
    fun v18ToolsScoreCadenceDetectorRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Offline Score Cadence & Modulation Detector").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Cadence Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Cadence").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Cadence Report .txt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-07-tools-score-cadence-detector.png")
    }

    @Test
    fun v18RuntimeStudyDeckPacketSealerLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Zero-Knowledge Study-Deck Packet Sealer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Packet Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Packet Verified").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Clear Packet Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Seal Study Packet").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v18-08-runtime-study-packet-sealer-light.png")
    }

    @Test
    fun v19HarmonyUpperStructureTriadsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Polychords").performScrollTo().performClick()
        composeRule.onNodeWithText("Upper Structures").performScrollTo().performClick()
        composeRule.onNodeWithText("UPPER-STRUCTURE TRIAD (UST) LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear UST + Resolve").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Upper-Structure Triad Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-01-harmony-upper-structures.png")
    }

    @Test
    fun v19AnalysisSuspensionChainsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Non-Chord Tones").performScrollTo().performClick()
        composeRule.onNodeWithText("Suspensions").performScrollTo().performClick()
        composeRule.onNodeWithText("BAROQUE SUSPENSION & 4TH-SPECIES LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Suspension Chain").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Suspension Chain Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-02-analysis-suspension-chains.png")
    }

    @Test
    fun v19TransposerWoodwindAcousticsRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }
        composeRule.onNodeWithText("Orchestration").performScrollTo().performClick()
        composeRule.onNodeWithText("Woodwind Acoustics").performScrollTo().performClick()
        composeRule.onNodeWithText("WOODWIND BORE ACOUSTICS & REGISTERS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Overblow Jump").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Woodwind Acoustics Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-03-transposer-woodwind-acoustics.png")
    }

    @Test
    fun v19RhythmKonnakolTalaLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Swing & Tuplets").performScrollTo().performClick()
        composeRule.onNodeWithText("Konnakol & Tihai").performScrollTo().performClick()
        composeRule.onNodeWithText("KONNAKOL & CARNATIC TALA / TIHAI LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Konnakol Cycle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Konnakol & Tihai Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-04-rhythm-konnakol-tala.png")
    }

    @Test
    fun v19HarmonySeventhInversionEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Chord Dictation").performScrollTo().performClick()
        composeRule.onNodeWithText("7th Inversion Ear").performScrollTo().performClick()
        composeRule.onNodeWithText("7TH-CHORD INVERSION & FIGURED-BASS EAR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Mystery 7th").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7th-Inversion Figured-Bass Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-05-harmony-seventh-inversion-ear.png")
    }

    @Test
    fun v19ToolsPianoPedalingLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Pedaling & Blur").performScrollTo().performClick()
        composeRule.onNodeWithText("Hear Clean Pedal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Blurred Clash").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Piano Pedaling Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-06-tools-piano-pedaling.png")
    }

    @Test
    fun v19ToolsScoreRangeTessituraRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Offline Score Range & Tessitura Auditor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Range Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Range Extremes").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tessitura Report .txt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-07-tools-score-range-tessitura.png")
    }

    @Test
    fun v19RuntimeAuditHashChainLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Cryptographic Audit-Log Hash Chain").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Chain Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Chain Verified").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Clear Chain Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Append Verified Entry").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v19-08-runtime-audit-hash-chain-light.png")
    }

    @Test
    fun v20HarmonyGospelNeoSoulRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Rootless Comping").performScrollTo().performClick()
        composeRule.onNodeWithText("Gospel / Neo-Soul").performScrollTo().performClick()
        composeRule.onNodeWithText("GOSPEL & NEO-SOUL REHARMONIZATION LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Progression").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Gospel & Neo-Soul Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-01-harmony-gospel-neosoul.png")
    }

    @Test
    fun v20AnalysisGroundBassPassacagliaRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Form & Phrase").performScrollTo().performClick()
        composeRule.onNodeWithText("Ground Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("GROUND BASS, PASSACAGLIA & CHACONNE LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Ostinato").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ground Bass & Passacaglia Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-02-analysis-ground-bass.png")
    }

    @Test
    fun v20TransposerPercussionTimpaniRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }
        composeRule.onNodeWithText("Instrument Atlas").performScrollTo().performClick()
        composeRule.onNodeWithText("Percussion & Timpani").performScrollTo().performClick()
        composeRule.onNodeWithText("PERCUSSION, TIMPANI & MALLET LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Timpani Set").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Percussion & Timpani Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-03-transposer-percussion-timpani.png")
    }

    @Test
    fun v20RhythmWestAfricanBellRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Polymeter").performScrollTo().performClick()
        composeRule.onNodeWithText("12/8 Bell & Cross").performScrollTo().performClick()
        composeRule.onNodeWithText("WEST AFRICAN 12/8 BELL & CROSS-RHYTHM LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Bell + Drum").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("12/8 Bell & Cross-Rhythm Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-04-rhythm-west-african-bell.png")
    }

    @Test
    fun v20HarmonyTensionColorEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Adv. Ear & Bass").performScrollTo().performClick()
        composeRule.onNodeWithText("Tension Color Ear").performScrollTo().performClick()
        composeRule.onNodeWithText("EXTENDED & ALTERED TENSION EAR TRAINER").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Mystery Chord").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Isolate Top Tension").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-05-harmony-tension-color-ear.png")
    }

    @Test
    fun v20ToolsArabicMaqamLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Maqam & Ajnas").performScrollTo().performClick()
        composeRule.onNodeWithText("ARABIC MAQAM & 24-EDO AJNAS LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Maqam Scale").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Maqam & Ajnas Drill", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-06-tools-arabic-maqam.png")
    }

    @Test
    fun v20ToolsScoreRhythmSyncopationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Offline Score Rhythm & Syncopation Auditor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Rhythm Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Climax Bar").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Rhythm Report .txt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-07-tools-score-rhythm-syncopation.png")
    }

    @Test
    fun v20RuntimeScoreExportSanitizerLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Score & Export Metadata PII Scrubber").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Scrubber Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Scrub Verified").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Clear Scrub Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Clean Score").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v20-08-runtime-score-pii-scrubber-light.png")
    }

    @Test
    fun v21HarmonyBigBandSoliRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Jazz Voicings").performScrollTo().performClick()
        composeRule.onNodeWithText("Drop-2 / Block").performScrollTo().performClick()
        composeRule.onNodeWithText("Big-Band Soli").performScrollTo().performClick()
        composeRule.onNodeWithText("BIG-BAND 5-VOICE SAX SOLI & LIL LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Sax Soli").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Big-Band Soli Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-01-harmony-bigband-soli.png")
    }

    @Test
    fun v21AnalysisRenaissanceModalFictaRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.AnalysisLab)
            }
        }
        composeRule.onNodeWithText("Partimento").performScrollTo().performClick()
        composeRule.onNodeWithText("Modal & Ficta").performScrollTo().performClick()
        composeRule.onNodeWithText("RENAISSANCE MODAL & MUSICA FICTA LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear 2-Voice Cadence").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Modal & Musica Ficta Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-02-analysis-renaissance-modal.png")
    }

    @Test
    fun v21TransposerHarpPedalLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.Transposer)
            }
        }
        composeRule.onNodeWithText("C-Clef Score").performScrollTo().performClick()
        composeRule.onNodeWithText("Harp Pedals").performScrollTo().performClick()
        composeRule.onNodeWithText("CONCERT HARP 7-PEDAL & GLISSANDO LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Harp Glissando").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Harp Pedals & Glissando Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-03-transposer-harp-pedals.png")
    }

    @Test
    fun v21RhythmMicroTimingPocketRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Groove Lab (7/8, 9/8 & Clave)").performScrollTo().performClick()
        composeRule.onNodeWithText("Hemiola & Cross-Accent").performScrollTo().performClick()
        composeRule.onNodeWithText("Pocket & Micro-Timing").performScrollTo().performClick()
        composeRule.onNodeWithText("MICRO-TIMING & POCKET GROOVE LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Pocket Groove").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Micro-Timing & Pocket Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-04-rhythm-microtiming-pocket.png")
    }

    @Test
    fun v21HarmonySecondaryDomEarRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Cadences (V–I)").performScrollTo().performClick()
        composeRule.onNodeWithText("Secondary Dom Ear").performScrollTo().performClick()
        composeRule.onNodeWithText("SECONDARY DOMINANT & TONICIZATION EAR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Tonicization").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Secondary Dominant Drill").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-05-harmony-secondary-dom-ear.png")
    }

    @Test
    fun v21ToolsVocalFormantsLabRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Vocal Formants").performScrollTo().performClick()
        composeRule.onNodeWithText("VOCAL FORMANTS & SINGER'S FORMANT LAB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hear Formant Stack").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Vocal Formants Drill", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-06-tools-vocal-formants.png")
    }

    @Test
    fun v21ToolsScoreTexturePolyphonyRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Offline Score Texture & Spacing Auditor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Load Texture Score").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Key Bar").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Texture Report .txt").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-07-tools-score-texture-polyphony.png")
    }

    @Test
    fun v21RuntimeBundleMerkleVerifierLightRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                ToolsScreen()
            }
        }
        composeRule.onNodeWithText("Cryptographic Merkle-Tree Bundle Verifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Run Merkle Self-Test").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Merkle Verified").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Clear Merkle Buffers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Merkle .json").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v21-08-runtime-merkle-verifier-light.png")
    }

    @Test
    fun v22CrossPlatformEInkAndUniversalVaultRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Universal Compatibility & Snippet Vault").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("19 Targets • Zero GMS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verify Vault").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithText("Vault Verified").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Export Vault .json").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Import Vault .json").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Restore Midnight Dark").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verified MTM_SNIPPET_VAULT_V1", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v22-cross-platform-eink.png")
    }

    @Test
    fun v22Phase1ToolsCalmCvdTalkingDialectsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                ToolsScreen(selectedThemeMode = AppThemeMode.DyslexiaPastel)
            }
        }
        composeRule.onNodeWithText("Sensory Calm & CVD Dual-Coded Stave").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Dyslexia Pastel Active").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Phonetic Narration & Pitch Dialects").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("C-sharp half-diminished seventh").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Cue").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("German H/B").performScrollTo().performClick()
        composeRule.onNodeWithText("UK Terms").performScrollTo().performClick()
        composeRule.onNodeWithText("Keys: D-Dur / d-Moll").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("crotchet", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v22-p1-tools-calm-cvd-dialects.png")
    }

    @Test
    fun v22Phase1PathExplainWhyAndSm2RenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Explain-Why Error Diagnostics").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Why IV6 vs ii:", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("A/B Contrast").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Per-Item SM-2 & Confusion Matrix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Good").performScrollTo().performClick()
        composeRule.onNodeWithText("Next: 1d").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("12-Key Remediation:", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v22-p1-path-explain-sm2.png")
    }

    @Test
    fun v22Phase1HarmonyFunctionalDroneAndRiemannRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Cadence-Primed & Drone Degree Ear").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Next Roving Key").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("5 Sol").performScrollTo().performClick()
        composeRule.onNodeWithText("Verified 5 (Sol)", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Riemannian Function Explorer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Cadence").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("vii° | Đ7").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("V7 | D7").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Minor (Moll)").performScrollTo().performClick()
        composeRule.onNodeWithText("i | t").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v22-p1-harmony-drone-riemann.png")
    }

    @Test
    fun v23Phase2ToolsNnsFretboardGripDawRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                ToolsScreen(selectedThemeMode = AppThemeMode.DyslexiaPastel)
            }
        }
        composeRule.onNodeWithText("Nashville Number System (NNS) Editor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export NNS .txt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("NNS Key G").performScrollTo().performClick()
        composeRule.onNodeWithText("Em | [C G/B]", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("3–8 String & Left-Handed Fretboard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Fretboard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("36 Tunings").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Toggle Left-Handed Mirror Mode").performScrollTo().performClick()
        composeRule.onNodeWithText("Mirrored Nut Right", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Reverse Grip & Scale Identifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Grip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Detected: F/A", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("DAW Step-Sequencer Ear Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Beat Grid").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Beat .mid").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v23-p2-tools-songwriting.png")
    }

    @Test
    fun v23Phase2HarmonyMelodyAndFakebookRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Melody-First Harmonizer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Harmony").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("-9 st Shift").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Function-Aware Fakebook").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Fakebook").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FB Key C").performScrollTo().performClick()
        composeRule.onNodeWithText("Dm7").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FB Key G").performScrollTo().performClick()
        composeRule.onNodeWithText("Am7").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Overlay: Bars", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v23-p2-harmony-fakebook.png")
    }

    @Test
    fun v23Phase2RhythmTakadimiGhostModeRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Takadimi & Kodály Ghost Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Pulse").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ta-ka-di-mi").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Kodály").performScrollTo().performClick()
        composeRule.onNodeWithText("Ti-ri-ti-ri").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ghost 2+2 (8/16)").performScrollTo().performClick()
        composeRule.onNodeWithText("Ghost 8/16").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v23-p2-rhythm-takadimi.png")
    }

    @Test
    fun v23Phase2PathKeysLockModulationRendersCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Keys Lock Sketchpad & Modulation Explorer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Modulation").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mod -> F").performScrollTo().performClick()
        composeRule.onNodeWithText("C Major -> F Major (ii->vi)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mod -> G").performScrollTo().performClick()
        composeRule.onNodeWithText("C Major -> G Major (vi->ii)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v23-p2-path-keyslock.png")
    }

    @Test
    fun v24Phase3PathExamBoardsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Check Diatonic").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ABRSM Grades 1–5 & G5→G6 Bridge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("65/75 (Distinction)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Check Diatonic").performClick()
        composeRule.onNodeWithText("A3 → Db4 = d4", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Board Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Trinity, RCM & AMEB Tracks").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("sharp → dièse", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Replay Capped (0/3)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AP May 2027 Bluebook Simulator").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AP5-85").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Replay Capped (0/3)").performClick()
        composeRule.onNodeWithText("Replay Capped (1/3)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v24-p3-path-exams.png")
    }

    @Test
    fun v24Phase3HarmonySatbAndContextEarRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Audition SATB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SATB & Species Auto-Grader").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Flags: P5+P8").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Solo Soprano").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Solo Bass").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Clean Contrasting").performClick()
        composeRule.onNodeWithText("Flags: CLEAN").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Context Mix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Multi-Instrument Context Ear Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Guide Tones: 72->71,65->64").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v24-p3-harmony-satb-ear.png")
    }

    @Test
    fun v24Phase3ToolsClassroomAndMsnRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Export Gradebook .csv").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Offline Classroom Packager").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ANON_CODE,PACK_ID,SCORE_PCT,TIER,CHECKSUM_8").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("STU-042,MTM-ABRSM5-A,87,Distinction", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Verify Zero-PII Pack").performScrollTo().performClick()
        composeRule.onNodeWithText("Verified anonymous SHA-256 pack", substring = true).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("MSN Audition Melody").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Modified Stave Notation (MSN)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2bps-4sys").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Reflow 2.0x").performClick()
        composeRule.onNodeWithText("1bps-8sys").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v24-p3-tools-classroom-msn.png")
    }

    @Test
    fun v24Phase3ToolsMusicBraillePerkinsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                ToolsScreen(selectedThemeMode = AppThemeMode.MidnightDark)
            }
        }
        composeRule.onNodeWithText("Export Braille .brf").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BANA Music Braille (.brf) & 6-Key Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BANA .brf: .nopq", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MIDI: 72,74,76,77", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("C-qtr").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Braille").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Perkins Dot 6").performClick()
        composeRule.onNodeWithText("C-8th").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("C-qtr Preset").performScrollTo().performClick()
        composeRule.onNodeWithText("C-qtr").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v24-p3-tools-braille-perkins.png")
    }

    @Test
    fun v25Phase4PathJianpuAndRtlIsolationRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Audition Jianpu").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Jianpu & Indonesian Angka Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1=C • beams-below").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Line (1=C): 1 2 3 4 5 1'", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Indonesian Angka").performClick()
        composeRule.onNodeWithText("1=C • beams-above").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Export Jianpu .txt").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Switch RTL Chrome").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hybrid RTL/LTR Notation Isolation").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("en:LTR/Music:LTR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Switch RTL Chrome").performClick()
        composeRule.onNodeWithText("ar:RTL/Music:LTR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Numerals: ١٢٣", substring = true).performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v25-p4-path-jianpu-rtl.png")
    }

    @Test
    fun v25Phase4HarmonyIndianClassicalRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Audition Riyaz").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hindustani Riyaz & Bhatkhande").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("10 Thaats").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bhatkhande: S r G m P d N").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Tanpura").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Smart Tanpura & Sam Tala").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sa-Ma(4:3) • 16m-Sam1").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Melakarta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Carnatic Varisai & 72-Melakarta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("72M-M15-0,1,4,5,7,8,11").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v25-p4-harmony-indian.png")
    }

    @Test
    fun v25Phase4ToolsMakamDastgahRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Audition 53-EDO").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Turkish 53-EDO Makam Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("53EDO-17k-385c").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Export Studio .scl").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Persian Dastgah & Tuning Bridge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7D-Shur-150c-SCL").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Audition Dastgah").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v25-p4-tools-makam-dastgah.png")
    }

    @Test
    fun v25Phase4ToolsJapaneseIrohaRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                ToolsScreen(selectedThemeMode = AppThemeMode.MidnightDark)
            }
        }
        composeRule.onNodeWithText("Audition In Sen").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Japanese Indigenous & Iroha").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("InSen-0,1,5,7,10-ハ").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Hirajoshi").onLast().performScrollTo().performClick()
        composeRule.onNodeWithText("Hirajoshi-0,2,3,7,8-ハ").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("InSen").performScrollTo().performClick()
        composeRule.onNodeWithText("InSen-0,1,5,7,10-ハ").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v25-p4-tools-japanese-iroha.png")
    }

    @Test
    fun v26Phase5RhythmLatencyHapticsWakeRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Run Tap Calibration").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Bluetooth Latency & Route Wizard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BT-145ms-EchoMute").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Pulse Tactile 3x2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Silent Tactile Haptics Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("3x2-0,2,3,4-HapticSilent").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Toggle Wake-Safe Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wake-Safe Practice Session").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wake45m-1200b").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v26-p5-rhythm-haptics-latency.png")
    }

    @Test
    fun v26Phase5PathCommuterAndWidgetRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Audition Commuter Drill").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Commuter Hands-Free Ear Suite").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Commuter-4s-minor sixth").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Sync Home Widget").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Home & Lock Micro-Drill Widget").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Widget-Due3-vii°7->I").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Reveal Answer").performScrollTo().performClick()
        composeRule.onNodeWithText("Resolution: G Major (vii°7->I)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v26-p5-path-commuter-widget.png")
    }

    @Test
    fun v26Phase5HarmonyFoldableTabletopRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Preview Tabletop Split").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Foldable Tabletop & Book Split").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tabletop-408/24/408dp").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Book Split").performScrollTo().performClick()
        composeRule.onNodeWithText("Book-428/24/428dp").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Preview Tabletop Split").performScrollTo().performClick()
        composeRule.onNodeWithText("Tabletop-408/24/408dp").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v26-p5-harmony-foldable.png")
    }

    @Test
    fun v26Phase5ToolsStylusAndMidi2UmpRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Toggle Ambient Hub").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Stylus Notation & Ambient Hub").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Stylus-B2.0-S+4-HubD").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Test UMP Loopback").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("USB-MIDI 2.0 UMP & OTG Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("UMP64-40903C00C0000000-N60").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Test UMP Loopback").performScrollTo().performClick()
        composeRule.onNodeWithText("Decoded 4 UMP64 MIDI-Out notes: 60,64,67,71").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v26-p5-tools-stylus-midi2.png")
    }

    @Test
    fun v27Phase6RhythmOnsetAndFastMixerRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Scan Onset Envelope").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Onset & Room-Noise Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Onset-3hits-GuardTouchMidi").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Probe FastMixer Burst").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("48 kHz FastMixer Audio Path").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FastMix-48kHz-192f-4.0ms-16KBSafe").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v27-p6-rhythm-onset-fastmix.png")
    }

    @Test
    fun v27Phase6PathPitchMonitorAndCurriculumRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Analyze Reference Pitch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Monophonic Pitch & Register Monitor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YIN-440Hz-M69-Tenor").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Seal Lesson Pack").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Custom Curriculum Pack Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_LESSON_V1-2d-535b8a4bc7a8").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Seal Lesson Pack").performScrollTo().performClick()
        composeRule.onNodeWithText("Verified round-trip MTM_LESSON_V1 (535b8a4bc7a8)").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v27-p6-path-pitch-curriculum.png")
    }

    @Test
    fun v27Phase6HarmonyRiyazGraderAndWorkbookRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Grade Riyaz Contour").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ornament-Aware Riyaz Grader").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Riyaz-98pct-2c-Meend2").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Verify 3-Bar Transcription").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Active Transcription Workbook").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Trans-3bars-ii7-V7-Imaj7").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v27-p6-harmony-riyaz-workbook.png")
    }

    @Test
    fun v27Phase6ToolsSafWavStretchAndTunerRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Preview 75% Stretch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SAF WAV Slicer & Time-Stretcher").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WAV-75pct-64000s--2st").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Lock 53-EDO Target").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Multi-System Microtonal Tuner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Tuner-53EDO-17k--2c").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v27-p6-tools-wav-tuner.png")
    }

    @Test
    fun v30Phase7RhythmCreatorCueAndStemRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Validate 00:00 Cue Sheet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YouTube Studio Cue & LUFS Planner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YT-4ch-00:00--14.2LUFS-PeakSafe").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Procedural Stem").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Content-ID-Safe Procedural Stem Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_STEM_V1-4b-af2d1948e58f").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v30-p7-rhythm-cue-stem.png")
    }

    @Test
    fun v30Phase7PathAiBriefAndXrRubricRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Scrub & Preview Study Brief").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sanitized AI Study-Brief Exporter").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_STUDY_BRIEF_V1-2t-Redacted1").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Verify XR & AC9 Rubric").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Android XR & Classroom Rubric Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("XR-960dp-56t-AC9AMU8E01-ANON_CODE").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v30-p7-path-brief-xr.png")
    }

    @Test
    fun v30Phase7HarmonyBloggerHtmlAndContinuoRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Verify Semantic Lesson HTML").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Blogger & AdSense Lesson HTML Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BlogHTML-2ideas-APA7Note1-Ref0").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Werckmeister III 6/5").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Historical Temperament & Continuo Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WerckIII-A415-696c-FB65:52,55,59,60").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v30-p7-harmony-blogger-continuo.png")
    }

    @Test
    fun v30Phase7ToolsGamelanAndFftRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Audition Pelog Seven-Tone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Gamelan Pelog/Slendro & ICIP Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pelog7-120,270,540,670,790c-ICIP").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Run 1024-Point Overtone FFT").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Radix-2 FFT & Helmholtz Overtone Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("FFT1024-F0:220Hz-H5:1100Hz-Ah").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v30-p7-tools-gamelan-fft.png")
    }

    @Test
    fun v31Phase8RhythmWebVttAndTvQuizRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Validate Kids WebVTT").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YouTube Kids WebVTT Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("VTT-3cues-42ch-KidsSafe-WCAGAA").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Start Koala-Platypus Turn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Living-Room TV Family Quiz").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v31-p8-rhythm-vtt-tvquiz.png")
    }

    @Test
    fun v31Phase8PathCurwenAndSocraticRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Play Do-Mi-Sol Chimes").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Kids Chime & Curwen Studio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Verify Ground-Truth Hint").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Socratic AI Tutor Verifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_SOCRATIC_V1-3hints-GroundTruthOK").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v31-p8-path-curwen-socratic.png")
    }

    @Test
    fun v31Phase8HarmonySchemaAndSongbookRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Audit Family-Safe Copy").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Blogger & AdSense JSON-LD Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Play Child-Safe Key D").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Public-Domain Family Songbook").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PDSong-Twinkle1761-ChildD4B4-SafeKeyD").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v31-p8-harmony-schema-songbook.png")
    }

    @Test
    fun v31Phase8ToolsSafeEarAndOrffRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Test 75 dB Safe Tone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Family Safe-Listening Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SafeEar-75dB-GainCap-6dB-ParentGateOK").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition Orff Pentatonic").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Orff, Recorder & Ukulele Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("OrffPentC-DropFB-RecBAGC-Uke1Finger").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v31-p8-tools-safeear-orff.png")
    }

    @Test
    fun v32Phase9RhythmShortsAndDalcrozeRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Verify 9:16 Safe Zone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YouTube Shorts Safe-Zone Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YTShorts-1080x1920-Safe864x1040-180s-YouthOK").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Run Seated 4-Cue Cycle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Dalcroze Seated Rhythm Game").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v32-p9-rhythm-shorts-dalcroze.png")
    }

    @Test
    fun v32Phase9PathCalendarAndAbcRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Build 20m/5m Practice .ics").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Family Calendar .ics Routine").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ICS-RFC5545-20mPlay5mRest-0AttendeePII").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Verify 4-Bar ABC Anchor").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ABC Score Citation Verifier").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_ABC_V1-4bars-K:C-AnchorOK-0PII").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v32-p9-path-calendar-abc.png")
    }

    @Test
    fun v32Phase9HarmonyClsAndBandSwapRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Verify 0.000 CLS Wrapper").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Zero-CLS & TFAT Layout Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Play Concert Bb Ensemble").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("School Band Part-Swapper").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("BandSwap-ConcertBb-ClarC-AltoG-HornF").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v32-p9-harmony-cls-bandswap.png")
    }

    @Test
    fun v32Phase9ToolsSwitchScanAndFlashcardsRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Advance 1200ms Step Scan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Switch-Access Step Scanner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SwitchScan-2Key-1200ms-Debounce250ms-WCAG22").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Seal 8-Card A4 Sheet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Printable A4 SVG Flashcards").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PrintSVG-A4-8cards-InkSave-RFC6962OK").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v32-p9-tools-switchscan-flashcards.png")
    }

    @Test
    fun v33Phase10RhythmDubDuckAndSabineRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.MidnightDark) {
                LessonScreen(lessonMode = LessonTabMode.RhythmDrill)
            }
        }
        composeRule.onNodeWithText("Verify -12 dB Dub Ducking").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YouTube Studio Dubbing & Thumbnail Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Check 36m3 Room Clarity").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Practice Room Sabine RT60 Planner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v33-p10-rhythm-dubduck-sabine.png")
    }

    @Test
    fun v33Phase10PathGeminiRubricAndCraftWheelRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.SheetMusicLight) {
                PathScreen()
            }
        }
        composeRule.onNodeWithText("Seal 4-Item Free Rubric").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Zero-PII Gemini & NotebookLM Rubric").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Seal 12-Key Craft Wheel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Circle-of-Fifths Cutout Wheel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v33-p10-path-rubric-craftwheel.png")
    }

    @Test
    fun v33Phase10HarmonyAdsSvgAndGuidonianRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.DyslexiaPastel) {
                HarmonyScreen()
            }
        }
        composeRule.onNodeWithText("Audit Ads & 600x160 SVG").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Google Ads & Blogger SVG Stave Guard").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Audition 4-Bar Dorian Duet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Guidonian Hexachord & Duet Lab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v33-p10-harmony-adssvg-guidonian.png")
    }

    @Test
    fun v33Phase10ToolsDragFreeAndWindStringRenderCleanly() {
        composeRule.setContent {
            MusicTheoryMasterTheme(themeMode = AppThemeMode.EInkPaper) {
                ToolsScreen(selectedThemeMode = AppThemeMode.EInkPaper)
            }
        }
        composeRule.onNodeWithText("Play 4-Slot Tap Phrase").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Drag-Free Single-Tap Stave Builder").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Play 4-Bar Breath & Bow Cue").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wind & String Rest-Ratio Pacer").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed").performScrollTo().assertIsDisplayed()
        saveRootScreenshot("qa-v33-p10-tools-dragfree-windstring.png")
    }

    private fun saveRootScreenshot(filename: String) {
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val file = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}
