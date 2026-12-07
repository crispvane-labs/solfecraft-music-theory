package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.ui.components.LocalMasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.masterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.masterSearchScrollContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SentimentNeutral
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CadenceInversionCatalog
import au.curatedtech.musictheorymaster.model.CadenceType
import au.curatedtech.musictheorymaster.model.ChordInversion
import au.curatedtech.musictheorymaster.model.ChordQuizOption
import au.curatedtech.musictheorymaster.model.EarDeckMode
import au.curatedtech.musictheorymaster.model.EarLabCatalog
import au.curatedtech.musictheorymaster.model.IntervalDirection
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.MusicalInterval
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.MiniVoicingKeybed
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceDoneTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroEnd
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroStart
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import java.util.Locale

private enum class AuditionMode(val label: String) {
    Arpeggiated("Arpeggiated"),
    BlockChord("Block Chord"),
}

@Composable
fun HarmonyScreen(
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onSubmitEarAnswer: (Boolean, Int, List<Int>) -> Unit = { _, _, _ -> },
    keyLabelMode: KeyLabelMode = KeyLabelMode.All,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    onPlayNote: (String) -> Unit = {},
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlayRhythmDictation: (List<Int>, Int, Int, Boolean, Int) -> Unit = { _, _, _, _, _ -> },
    onPlayCadence: (List<List<Int>>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordDrillXpBonus: (Int) -> Unit = {},
    onRecordEarWeakSpot: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    pendingMasterJump: MasterSearchCatalog.MasterJumpCommand? = null,
    pendingMasterJumpNonce: Int = 0,
    onConsumeMasterJump: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scrollState = rememberScrollState()
    val anchorRegistry = remember { MasterSearchAnchorRegistry() }
    var deckMode by remember { mutableStateOf(EarDeckMode.Triads) }

    LaunchedEffect(pendingMasterJump, pendingMasterJumpNonce) {
        val cmd = pendingMasterJump ?: return@LaunchedEffect
        if (cmd.tab != MasterSearchCatalog.JumpTab.HARMONY) return@LaunchedEffect
        cmd.earDeckMode?.let { deckMode = it }
        val anchor = cmd.anchorId
        if (anchor == null) {
            scrollState.animateScrollTo(0)
        } else {
            var y: Int? = anchorRegistry.resolveScrollY(anchor)
            var attempts = 0
            while (y == null && attempts < 16) {
                kotlinx.coroutines.delay(35)
                y = anchorRegistry.resolveScrollY(anchor)
                attempts++
            }
            scrollState.animateScrollTo(y ?: 0)
        }
        onConsumeMasterJump()
    }
    val deck = MusicTheoryCatalog.earQuizDeckFor(deckMode)

    var questionIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(3) }
    var heardCount by remember { mutableIntStateOf(1) }
    var auditionMode by remember { mutableStateOf(AuditionMode.BlockChord) }
    var selectedLetter by remember { mutableStateOf<String?>("B") }
    var answerVerified by remember { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIndex.coerceIn(0, deck.lastIndex)]
    val options = question.options
    val previewOption = options.firstOrNull { it.letter == selectedLetter } ?: options.first()
    val correctOption = options.first { it.isCorrect }
    val bonusXpPreview = 15 + (streak.coerceAtMost(5) * 2)
    val isSessionOver = answerVerified != null && (questionIndex >= deck.lastIndex || hearts <= 0)

    CompositionLocalProvider(LocalMasterSearchAnchorRegistry provides anchorRegistry) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CadenceCanvasBase)
            .verticalScroll(scrollState)
            .masterSearchScrollContainer(anchorRegistry)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 0. Compact 3x2 Ear Lab Mode Selector Grid (keeps all 6 modes cleanly unclipped & visible)
        val deckRows = listOf(
            listOf(EarDeckMode.Intervals, EarDeckMode.MelodicRecall),
            listOf(EarDeckMode.Triads, EarDeckMode.SeventhChords),
            listOf(EarDeckMode.Inversions, EarDeckMode.Cadences),
            listOf(EarDeckMode.Solfege, EarDeckMode.AdvancedEar),
            listOf(EarDeckMode.JazzHarmony, EarDeckMode.MelodicDictation),
            listOf(EarDeckMode.HarmonicDictation, EarDeckMode.RhythmicDictation),
        )
        MasterSearchAnchor(
            anchorId = "harmony:ear_mode_grid",
            pinKey = "harmony-eardeck-${deckMode.name.lowercase()}",
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            deckRows.forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rowModes.forEach { mode ->
                        val selected = deckMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) CadenceSelectedTint else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CadencePrimary.copy(alpha = 0.65f) else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp),
                                )
                                .clickable {
                                    if (deckMode != mode) {
                                        haptics.keyTap()
                                        deckMode = mode
                                        when (mode) {
                                            EarDeckMode.Triads, EarDeckMode.SeventhChords -> {
                                                questionIndex = 0
                                                hearts = 3
                                                streak = 0
                                                heardCount = 1
                                                selectedLetter = null
                                                answerVerified = null
                                                val firstChord = MusicTheoryCatalog.earQuizDeckFor(mode).first().targetMidiNotes
                                                onAuditionChord(firstChord, auditionMode == AuditionMode.Arpeggiated)
                                            }
                                            EarDeckMode.Intervals -> {
                                                val firstSeq = EarLabCatalog.intervalQuizDeck(IntervalDirection.Ascending).first().playbackSequence
                                                onPlayEarSequence(firstSeq, 500)
                                            }
                                            EarDeckMode.MelodicRecall -> {
                                                val firstPhrase = EarLabCatalog.melodicRecallPhrases.first()
                                                onPlayEarSequence(firstPhrase.midiNotes.map { listOf(it) }, 420)
                                            }
                                            EarDeckMode.Inversions -> {
                                                val firstInv = CadenceInversionCatalog.inversionQuizDeck.first()
                                                onAuditionChord(firstInv.targetMidiNotes, true)
                                            }
                                            EarDeckMode.Cadences -> {
                                                val firstCad = CadenceInversionCatalog.cadenceQuizDeck.first()
                                                onPlayCadence(firstCad.chordSequenceMidi)
                                            }
                                            EarDeckMode.Solfege -> {
                                                val firstSolfege = au.curatedtech.musictheorymaster.model.SolfegeCatalog.quizDeck.first()
                                                onPlayEarSequence(firstSolfege.fullPromptSequenceMidi, 440)
                                            }
                                            EarDeckMode.AdvancedEar -> {
                                                val firstColor = au.curatedtech.musictheorymaster.model.AdvancedEarLabCatalog.colorChordDeck.first()
                                                onAuditionChord(firstColor.chordMidi, true)
                                            }
                                            EarDeckMode.JazzHarmony -> {
                                                val firstJazz = au.curatedtech.musictheorymaster.model.JazzHarmonyEngine
                                                    .buildProgression(
                                                        au.curatedtech.musictheorymaster.model.JazzKeyCenter.C,
                                                        au.curatedtech.musictheorymaster.model.JazzProgressionStyle.StandardTwoFiveOne,
                                                    )
                                                    .first()
                                                onAuditionChord(firstJazz.shellMidis, true)
                                            }
                                            EarDeckMode.MelodicDictation -> {
                                                val firstDict = au.curatedtech.musictheorymaster.model.MelodicDictationEngine.items.first()
                                                val seq = au.curatedtech.musictheorymaster.model.MelodicDictationEngine
                                                    .buildTonicAndMelodySequence(firstDict)
                                                onPlayEarSequence(seq, 460)
                                            }
                                            EarDeckMode.HarmonicDictation -> {
                                                val firstHd = au.curatedtech.musictheorymaster.model.HarmonicDictationEngine.items.first()
                                                val seq = au.curatedtech.musictheorymaster.model.HarmonicDictationEngine
                                                    .buildTonicAndProgressionSequence(firstHd)
                                                onPlayEarSequence(seq, 700)
                                            }
                                            EarDeckMode.RhythmicDictation -> {
                                                val firstRd = au.curatedtech.musictheorymaster.model.RhythmicDictationEngine.items.first()
                                                val onsets = au.curatedtech.musictheorymaster.model.RhythmicDictationEngine
                                                    .tilesToOnsetSteps(firstRd.targetTiles, firstRd.totalSteps)
                                                onPlayRhythmDictation(onsets, firstRd.totalSteps, firstRd.eighthStepMs, true, firstRd.pulseIntervalSteps)
                                            }
                                        }
                                    }
                                }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        }

        when (deckMode) {
            EarDeckMode.Intervals -> {
                IntervalEarQuizSection(
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onSubmitIntervalAnswer = { correct, xp, interval ->
                        if (correct) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("interval_${interval.id}", "interval", interval.label, correct)
                    },
                )
                return@Column
            }
            EarDeckMode.MelodicRecall -> {
                MelodicRecallSection(
                    keyLabelMode = keyLabelMode,
                    externalNoteId = externalMidiNoteId,
                    externalNoteNonce = externalMidiNonce,
                    onPlayNote = onPlayNote,
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordMelodicResult = { exact, xp, phraseId ->
                        onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("melody_$phraseId", "interval", "Melodic Recall", exact)
                    },
                )
                return@Column
            }
            EarDeckMode.Inversions -> {
                MasterSearchAnchor("harmony:ChordInversionQuizSection") {
                ChordInversionQuizSection(
                    onAuditionChord = onAuditionChord,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onSubmitInversionAnswer = { correct, xp, inversion ->
                        if (correct) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("inversion_${inversion.id}", "chord", inversion.label, correct)
                    },
                )
                }
                return@Column
            }
            EarDeckMode.Cadences -> {
                MasterSearchAnchor("harmony:CadenceEarQuizSection") {
                CadenceEarQuizSection(
                    onPlayCadence = onPlayCadence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onSubmitCadenceAnswer = { correct, xp, cadence ->
                        if (correct) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("cadence_${cadence.id}", "cadence", cadence.label, correct)
                    },
                    onPlaySequence = onPlayEarSequence,
                    onPlayErrorTone = onPlayErrorTone,
                    onSubmitModalBitonalAnswer = { correct, xp, itemId, label ->
                        if (correct) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot(itemId, "cadence", label, correct)
                    },
                )
                }
                return@Column
            }
            EarDeckMode.Solfege -> {
                SolfegeEarSection(
                    externalNoteId = externalMidiNoteId,
                    externalNoteNonce = externalMidiNonce,
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onSubmitSolfegeAnswer = { correct, xp, degree ->
                        if (correct) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("solfege_${degree.degree}", "interval", "Degree ${degree.solfege}", correct)
                    },
                )
                return@Column
            }
            EarDeckMode.AdvancedEar -> {
                AdvancedEarSection(
                    onAuditionChord = onAuditionChord,
                    onPlaySequence = onPlayEarSequence,
                    onPlayFrequencies = onPlayFrequencies,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                    onRecordWeakSpotOutcome = onRecordEarWeakSpot,
                )
                return@Column
            }
            EarDeckMode.JazzHarmony -> {
                JazzHarmonySection(
                    onAuditionChord = onAuditionChord,
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                )
                return@Column
            }
            EarDeckMode.MelodicDictation -> {
                MelodicDictationSection(
                    keyLabelMode = keyLabelMode,
                    externalNoteId = externalMidiNoteId,
                    externalNoteNonce = externalMidiNonce,
                    onPlayNote = onPlayNote,
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordDictationResult = { exact, xp, itemId ->
                        if (exact && xp > 0) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("dictation_$itemId", "interval", "Staff Dictation", exact)
                    },
                )
                return@Column
            }
            EarDeckMode.HarmonicDictation -> {
                HarmonicDictationSection(
                    onPlaySequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordDictationResult = { exact, xp, itemId ->
                        if (exact && xp > 0) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("harmonic_$itemId", "chord", "Chord Dictation", exact)
                    },
                )
                return@Column
            }
            EarDeckMode.RhythmicDictation -> {
                RhythmicDictationSection(
                    onPlayRhythmDictation = onPlayRhythmDictation,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordDictationResult = { exact, xp, itemId ->
                        if (exact && xp > 0) onRecordDrillXpBonus(xp)
                        onRecordEarWeakSpot("rhythm_dict_$itemId", "rhythm", "Rhythm Dictation", exact)
                    },
                )
                return@Column
            }
            EarDeckMode.Triads, EarDeckMode.SeventhChords -> Unit
        }

        // 1. Quiz Header & Segment Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format(Locale.US, "QUESTION %02d/%02d", questionIndex + 1, deck.size),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = if (deckMode == EarDeckMode.Triads) {
                        "  •  Level 2 Harmony"
                    } else {
                        "  •  Level 3 Harmony"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 3) {
                    val activeHeart = i < hearts
                    Icon(
                        imageVector = if (activeHeart) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (activeHeart) CadenceErrorVivid else CadenceOutline.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (answerVerified != null) questionIndex + 1 else questionIndex,
            activeIndex = questionIndex.coerceAtMost(deck.lastIndex),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (deckMode == EarDeckMode.Triads) {
                    "Ear Training: Chord Quality"
                } else {
                    "Ear Training: Seventh Chords"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Text(
                text = if (deckMode == EarDeckMode.Triads) {
                    "Identify the harmonic quality of the triad auditioned below."
                } else {
                    "Identify the 4-note chord color (Maj7, Dom7, Min7, m7♭5) auditioned below."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        // 2. Audio Audition Hero Card
        MasterSearchAnchor("harmony:audition_hero") {
        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.30f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceCardSurface, CadenceHeroEnd),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CadenceSurfaceFloating.copy(alpha = 0.85f))
                        .border(1.dp, CadenceCardBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Heard $heardCount ${if (heardCount == 1) "time" else "times"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurface,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CadenceAmberGold.copy(alpha = 0.14f))
                        .border(1.dp, CadenceAmberGold.copy(alpha = 0.30f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Headphones,
                        contentDescription = null,
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Stereo Pan",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceAmberGold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                CadenceElectricViolet.copy(alpha = 0.35f),
                                CadenceSurfaceFloating,
                            ),
                        ),
                    )
                    .border(1.5.dp, CadencePrimary.copy(alpha = 0.55f), CircleShape)
                    .clickable {
                        haptics.tick()
                        heardCount += 1
                        onAuditionChord(question.targetMidiNotes, auditionMode == AuditionMode.Arpeggiated)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Audition pitch stack",
                    tint = CadencePrimary,
                    modifier = Modifier.size(34.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val barHeights = listOf(10.dp, 18.dp, 12.dp, 26.dp, 18.dp, 34.dp, 22.dp, 28.dp, 14.dp, 20.dp, 10.dp)
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                barHeights.forEachIndexed { idx, baseHeight ->
                    val barColor = when {
                        idx in 4..6 -> CadenceSecondary
                        idx in 2..8 -> CadencePrimary.copy(alpha = 0.8f)
                        else -> CadenceOutline.copy(alpha = 0.55f)
                    }
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(baseHeight)
                            .clip(CircleShape)
                            .background(barColor),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap to audition ${auditionMode.label.lowercase()} ${if (deckMode == EarDeckMode.Triads) "triad" else "7th chord"}",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AuditionModeButton(
                    label = "Arpeggiated",
                    icon = Icons.Filled.Stairs,
                    selected = auditionMode == AuditionMode.Arpeggiated,
                    onClick = {
                        haptics.keyTap()
                        auditionMode = AuditionMode.Arpeggiated
                        heardCount += 1
                        onAuditionChord(question.targetMidiNotes, true)
                    },
                    modifier = Modifier.weight(1f),
                )
                AuditionModeButton(
                    label = "Block Chord",
                    icon = Icons.Filled.VerticalAlignCenter,
                    selected = auditionMode == AuditionMode.BlockChord,
                    onClick = {
                        haptics.keyTap()
                        auditionMode = AuditionMode.BlockChord
                        heardCount += 1
                        onAuditionChord(question.targetMidiNotes, false)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        }

        // 3. Select Quality (A-D Cards)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (deckMode == EarDeckMode.Triads) "SELECT TRIAD QUALITY" else "SELECT 7TH CHORD QUALITY",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = CadenceOnSurfaceVariant,
            )
            Text(
                text = "Tonic Center: ${question.tonicLabel}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceAmberGold,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                ChordOptionCard(
                    option = option,
                    isSelected = option.letter == selectedLetter,
                    isLocked = answerVerified != null,
                    onClick = {
                        if (answerVerified == null) {
                            haptics.keyTap()
                            selectedLetter = option.letter
                        }
                    },
                )
            }
        }

        // 4. Voicing Architecture Card
        MasterSearchAnchor("harmony:voicing_architecture") {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Piano,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "VOICING ARCHITECTURE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = previewOption.intervalBadge,
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            MiniVoicingKeybed(
                highlightedPitchClasses = previewOption.highlightedPitchClasses,
                thirdAccentNote = previewOption.thirdAccentNote,
                thirdIntervalSymbol = previewOption.thirdIntervalSymbol,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.SentimentNeutral,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Acoustic Mood Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = previewOption.moodQuote,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
        }
        }

        // Inline verification result if checked
        answerVerified?.let { isCorrect ->
            val accent = if (isCorrect) CadenceEmerald else CadenceErrorVivid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isCorrect) {
                        "Correct! ${correctOption.title} (${correctOption.notes}) — +$bonusXpPreview XP earned."
                    } else {
                        "Answer: ${correctOption.title} (${correctOption.notes}). Replaying arpeggiated voicing."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurface,
                )
            }
        }

        // 5. Streak Row & Primary CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = CadenceAmberGold,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (streak > 0) "$streak in a row!" else "Build a streak!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                )
            }
            Text(
                text = "+$bonusXpPreview Bonus Harmony XP",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
        }

        val currentChoice = options.firstOrNull { it.letter == selectedLetter }
        Button(
            onClick = {
                if (answerVerified == null) {
                    if (currentChoice != null) {
                        val isCorrect = currentChoice.isCorrect
                        if (isCorrect) {
                            haptics.confirm()
                            streak += 1
                        } else {
                            haptics.reject()
                            streak = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                        }
                        onSubmitEarAnswer(isCorrect, streak, question.targetMidiNotes)
                        val weakKey = question.targetQuality?.let { "triad_${it.name}" }
                            ?: question.targetSeventhQuality?.let { "seventh_${it.name}" }
                            ?: "triad_Major"
                        val weakLabel = question.targetQuality?.label
                            ?: question.targetSeventhQuality?.label
                            ?: "Chord Quality"
                        onRecordEarWeakSpot(weakKey, "chord", weakLabel, isCorrect)
                        answerVerified = isCorrect
                    }
                } else if (isSessionOver) {
                    haptics.keyTap()
                    questionIndex = 0
                    hearts = 3
                    streak = 0
                    heardCount = 0
                    selectedLetter = null
                    answerVerified = null
                } else {
                    haptics.keyTap()
                    val nextIdx = (questionIndex + 1).coerceAtMost(deck.lastIndex)
                    questionIndex = nextIdx
                    heardCount = 1
                    selectedLetter = null
                    answerVerified = null
                    onAuditionChord(deck[nextIdx].targetMidiNotes, auditionMode == AuditionMode.Arpeggiated)
                }
            },
            enabled = answerVerified != null || currentChoice != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CadencePrimary,
                contentColor = CadenceOnPrimary,
                disabledContainerColor = CadenceSurfaceContainerHigh,
                disabledContentColor = CadenceOnSurfaceVariant,
            ),
        ) {
            Icon(
                imageVector = when {
                    isSessionOver -> Icons.Filled.Refresh
                    answerVerified != null -> Icons.AutoMirrored.Filled.ArrowForward
                    else -> Icons.Outlined.TaskAlt
                },
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isSessionOver -> "Start New Session"
                    answerVerified != null -> "Next Question"
                    currentChoice == null -> if (deckMode == EarDeckMode.Triads) {
                        "Select a Triad Above"
                    } else {
                        "Select a 7th Chord Above"
                    }
                    else -> "Check Answer"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }

        // Phase 1: Functional Cadence + Drone Ear & Riemannian Funktionstheorie Explorer
        MasterSearchAnchor("harmony:FunctionalDroneEarCard") {
        FunctionalDroneEarCard(
            onPlayEarSequence = onPlayEarSequence,
            onPlayCadence = onPlayCadence,
            onPlaySuccessChime = onPlaySuccessChime,
            onRecordXpBonus = onRecordDrillXpBonus,
        )
        }
        MasterSearchAnchor("harmony:RiemannianFunctionCard") {
        RiemannianFunctionCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 2: Melody-First Harmonizer & Function-Aware Fakebook
        MasterSearchAnchor("harmony:MelodyHarmonizerCard") {
        MelodyHarmonizerCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:FunctionFakebookCard") {
        FunctionFakebookCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 3: SATB/Species Auto-Grader & Active Multi-Instrument Context Ear Lab
        MasterSearchAnchor("harmony:SatbCounterpointGraderCard") {
        SatbCounterpointGraderCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:ContextEnsembleEarCard") {
        ContextEnsembleEarCard(
            onPlayEarSequence = onPlayEarSequence,
        )
        }

        // Phase 4: Hindustani Riyaz, Smart Tanpura/Tala & Carnatic 72-Melakarta
        MasterSearchAnchor("harmony:HindustaniRiyazCard") {
        HindustaniRiyazCard(
            onPlayEarSequence = onPlayEarSequence,
        )
        }
        MasterSearchAnchor("harmony:SmartTanpuraTalaCard") {
        SmartTanpuraTalaCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("harmony:CarnaticMelakartaCard") {
        CarnaticMelakartaCard(
            onPlayEarSequence = onPlayEarSequence,
        )
        }

        // Phase 5: Foldable Hinge-Aware Tabletop & Book Adaptive Layouts
        MasterSearchAnchor("harmony:FoldableTabletopPostureCard") {
        FoldableTabletopPostureCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 6: Ornament-Aware Riyaz Intonation Grader & Active Transcription Workbook
        MasterSearchAnchor("harmony:RiyazSightSingingGraderCard") {
        RiyazSightSingingGraderCard(
            onPlayEarSequence = onPlayEarSequence,
        )
        }
        MasterSearchAnchor("harmony:ActiveTranscriptionWorkbookCard") {
        ActiveTranscriptionWorkbookCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 7: Blogger/AdSense Semantic Lesson HTML & Historical Temperament Continuo Lab
        MasterSearchAnchor("harmony:BloggerLessonHtmlExporterCard") {
        BloggerLessonHtmlExporterCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:HistoricalTemperamentContinuoCard") {
        HistoricalTemperamentContinuoCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 8: Blogger/AdSense JSON-LD Family-Safe Auditor & Public-Domain Family Songbook
        MasterSearchAnchor("harmony:BloggerAdSenseFaqSchemaCard") {
        BloggerAdSenseFaqSchemaCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:PublicDomainFamilySongbookCard") {
        PublicDomainFamilySongbookCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 9: Zero-CLS & TFAT Layout Guard & School Band Part-Swapper
        MasterSearchAnchor("harmony:BloggerAdSenseClsGuardCard") {
        BloggerAdSenseClsGuardCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:SchoolBandTransposerCard") {
        SchoolBandTransposerCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 10: Google Ads & Blogger SVG Guard & Guidonian Hexachord Duet Lab
        MasterSearchAnchor("harmony:GoogleAdsDestinationBloggerSvgCard") {
        GoogleAdsDestinationBloggerSvgCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:GuidonianHexachordModalCard") {
        GuidonianHexachordModalCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 11: Orchestration Range-Collision Checker & Course/Blog Accessibility Auditor
        MasterSearchAnchor("harmony:OrchestrationRangeCollisionCard") {
        OrchestrationRangeCollisionCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:CourseBlogAccessibilityAuditCard") {
        CourseBlogAccessibilityAuditCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // Phase 12: Keyboard Hand-Span Voicing Checker & Course Blog FAQ/Link Linter
        MasterSearchAnchor("harmony:HandSpanVoicingErgonomicsCard") {
        HandSpanVoicingErgonomicsCard(
            onPlayVoicing = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogFaqLinkLinterCard") {
        BlogFaqLinkLinterCard()
        }

        // Phase 13: Cadence Voice-Leading Hint Card & Course Blog TOC/Reading-Time Linter
        MasterSearchAnchor("harmony:VoiceLeadingResolutionHintCard") {
        VoiceLeadingResolutionHintCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogTocReadingTimeLinterCard") {
        BlogTocReadingTimeLinterCard()
        }

        // Phase 14: Modal Interchange Explorer & Blog Image Alt/APA 7 Verifier
        MasterSearchAnchor("harmony:ModalInterchangeExplorerCard") {
        ModalInterchangeExplorerCard(
            onPlayChord = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogImageAltApa7VerifierCard") {
        BlogImageAltApa7VerifierCard()
        }

        // Phase 15: Secondary-Dominant Builder & Blog Breadcrumb/Canonical Verifier
        MasterSearchAnchor("harmony:SecondaryDominantBuilderCard") {
        SecondaryDominantBuilderCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogBreadcrumbCanonicalVerifierCard") {
        BlogBreadcrumbCanonicalVerifierCard()
        }

        // Phase 16: Chromatic Predominant Lab & Blog Print Stylesheet Verifier
        MasterSearchAnchor("harmony:ChromaticPredominantLabCard") {
        ChromaticPredominantLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogPrintStylesheetVerifierCard") {
        BlogPrintStylesheetVerifierCard()
        }

        // Phase 17: Cadence-Type Lab & Blog Semantic Table Verifier
        MasterSearchAnchor("harmony:CadenceTypeLabCard") {
        CadenceTypeLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogSemanticTableVerifierCard") {
        BlogSemanticTableVerifierCard()
        }

        // Phase 18: Suspension & Resolution Lab & Blog Heading Hierarchy Verifier
        MasterSearchAnchor("harmony:SuspensionResolutionLabCard") {
        SuspensionResolutionLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogHeadingHierarchyVerifierCard") {
        BlogHeadingHierarchyVerifierCard()
        }

        // Phase 19: Pedal-Point Bass Lab & Blog Link-Purpose Verifier
        MasterSearchAnchor("harmony:PedalPointBassLabCard") {
        PedalPointBassLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogLinkPurposeVerifierCard") {
        BlogLinkPurposeVerifierCard()
        }

        // Phase 20: Harmonic-Sequence Lab & Blog Blockquote Citation Verifier
        MasterSearchAnchor("harmony:HarmonicSequenceLabCard") {
        HarmonicSequenceLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogBlockquoteCitationVerifierCard") {
        BlogBlockquoteCitationVerifierCard()
        }

        // Phase 21: Diatonic Seventh-Chord Lab & Blog Glossary List Verifier
        MasterSearchAnchor("harmony:DiatonicSeventhQualityLabCard") {
        DiatonicSeventhQualityLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogGlossaryListVerifierCard") {
        BlogGlossaryListVerifierCard()
        }

        // Phase 22: Triad Inversion Figured-Bass Lab & Blog Code-Snippet Verifier
        MasterSearchAnchor("harmony:TriadInversionFiguredBassCard") {
        TriadInversionFiguredBassCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogCodeBlockVerifierCard") {
        BlogCodeBlockVerifierCard()
        }

        // Phase 23: Relative/Parallel Key-Pair Lab & Blog Skip-Link Verifier
        MasterSearchAnchor("harmony:RelativeParallelKeyLabCard") {
        RelativeParallelKeyLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogSkipLinkVerifierCard") {
        BlogSkipLinkVerifierCard()
        }

        // Phase 24: Pentatonic/Blues Comparison Lab & Blog Figure-Lazy Verifier
        MasterSearchAnchor("harmony:PentatonicBluesLabCard") {
        PentatonicBluesLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogFigureLazyVerifierCard") {
        BlogFigureLazyVerifierCard()
        }

        // Phase 25: Symmetrical Scale Lab & Blog Language-Order Verifier
        MasterSearchAnchor("harmony:SymmetricalScaleLabCard") {
        SymmetricalScaleLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogLangOrderVerifierCard") {
        BlogLangOrderVerifierCard()
        }

        // Phase 26: Augmented/Diminished Triad Lab & Blog Time-Freshness Verifier
        MasterSearchAnchor("harmony:AugDimTriadLabCard") {
        AugDimTriadLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogTimeFreshnessVerifierCard") {
        BlogTimeFreshnessVerifierCard()
        }

        // Phase 27: Suspended/Add9 Voicing Lab & Blog Abbreviation Verifier
        MasterSearchAnchor("harmony:SuspendedAdd9LabCard") {
        SuspendedAdd9LabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogAbbrVerifierCard") {
        BlogAbbrVerifierCard()
        }

        // Phase 28: Sixth Chords (maj6/m6) Lab & Blog ARIA Landmark Verifier
        MasterSearchAnchor("harmony:SixthChordLabCard") {
        SixthChordLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogLandmarkVerifierCard") {
        BlogLandmarkVerifierCard()
        }

        // Phase 29: Ninth Chord Voicing Lab & Blog Focus-Visible/Measure Verifier
        MasterSearchAnchor("harmony:NinthChordLabCard") {
        NinthChordLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogMeasureVerifierCard") {
        BlogMeasureVerifierCard()
        }

        // Phase 30: Tritone Substitution Jazz Lab & Blog Language-of-Parts Verifier
        MasterSearchAnchor("harmony:TritoneSubLabCard") {
        TritoneSubLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogLangPartVerifierCard") {
        BlogLangPartVerifierCard()
        }

        // Phase 31: Altered Dominant Jazz Lab & Blog Inline-Citation Verifier
        MasterSearchAnchor("harmony:AlteredDomLabCard") {
        AlteredDomLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogCiteRefVerifierCard") {
        BlogCiteRefVerifierCard()
        }

        // Phase 32: Quartal/Quintal Modern-Harmony Lab & Blog Native Details Verifier
        MasterSearchAnchor("harmony:QuartalQuintalLabCard") {
        QuartalQuintalLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogDetailsVerifierCard") {
        BlogDetailsVerifierCard()
        }

        // Phase 33: Polychord Upper-Structure Lab & Blog Definition-Term Verifier
        MasterSearchAnchor("harmony:UpperStructLabCard") {
        UpperStructLabCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogDfnVerifierCard") {
        BlogDfnVerifierCard()
        }

        // Phase 34: Drop-2 Seventh-Chord Voicing Lab & Blog <kbd> Verifier
        MasterSearchAnchor("harmony:DropTwoVoicingCard") {
        DropTwoVoicingCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogKbdVerifierCard") {
        BlogKbdVerifierCard()
        }

        // Phase 35: Drop-3 Seventh-Chord Voicing Lab & Blog <samp> Verifier
        MasterSearchAnchor("harmony:DropThreeVoicingCard") {
        DropThreeVoicingCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogSampVerifierCard") {
        BlogSampVerifierCard()
        }

        // Phase 36: Rootless Type-A Jazz Voicing Lab & Blog <var> Verifier
        MasterSearchAnchor("harmony:RootlessBillVoicingCard") {
        RootlessBillVoicingCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogVarVerifierCard") {
        BlogVarVerifierCard()
        }

        // Phase 37: Rootless Type-B Jazz Voicing Lab & Blog <mark> Verifier
        MasterSearchAnchor("harmony:RootlessTypeBVoicingCard") {
        RootlessTypeBVoicingCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("harmony:BlogMarkVerifierCard") {
        BlogMarkVerifierCard()
        }

        // Phase 38: Jazz 3-Note Shell Voicing Lab & Blog Blockquote/Cite Verifier
        MasterSearchAnchor("harmony:ShellVoicingLabCard") {
        ShellVoicingLabCard(
            onPlayChord = { chord -> onPlayCadence(listOf(chord)) },
        )
        }
        MasterSearchAnchor("harmony:BlogBlockquoteVerifierCard") {
        BlogBlockquoteVerifierCard()
        }
    }
    }
}

@Composable
private fun AuditionModeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CadenceDoneTint else CadenceSurfaceFloating)
            .border(
                1.dp,
                if (selected) CadenceSecondary.copy(alpha = 0.6f) else CadenceCardBorder,
                RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
        )
    }
}

@Composable
private fun ChordOptionCard(
    option: ChordQuizOption,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(listOf(CadenceSelectedTint, CadenceHeroEnd))
                } else {
                    Brush.horizontalGradient(listOf(CadenceSurfaceFloating.copy(alpha = 0.72f), CadenceSurfaceRecessed))
                },
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) CadencePrimary else CadenceCardBorder,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(enabled = !isLocked) { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(CadencePrimary),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PaddingValues(horizontal = 14.dp, vertical = 13.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) CadencePrimary else CadenceSurfaceRecessed)
                    .border(
                        1.dp,
                        if (isSelected) CadencePrimary else CadenceCardBorder,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.letter,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) CadenceOnPrimary else CadenceOnSurfaceVariant,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CadenceOnSurface,
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CadencePrimary.copy(alpha = 0.22f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "SELECTED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadencePrimary,
                            )
                        }
                    }
                }
                Text(
                    text = "Formula: ${option.formula}  |  ${option.notes}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = CadenceOnSurfaceVariant,
                )
            }
            Icon(
                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) CadencePrimary else CadenceOutline,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1320)
@Composable
fun HarmonyScreenPreview() {
    MusicTheoryMasterTheme {
        HarmonyScreen()
    }
}
