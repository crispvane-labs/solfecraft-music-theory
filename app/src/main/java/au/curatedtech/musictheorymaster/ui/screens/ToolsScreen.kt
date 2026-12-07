package au.curatedtech.musictheorymaster.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.ui.components.LocalMasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.masterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.masterSearchScrollContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.BuildConfig
import au.curatedtech.musictheorymaster.audio.AudioFeedbackPreferences
import au.curatedtech.musictheorymaster.audio.MetronomeBeatAccent
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.EncryptedBackupDecodeResult
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import au.curatedtech.musictheorymaster.data.OfflinePrivacyAuditEngine
import au.curatedtech.musictheorymaster.data.PdfCertificateBuilder
import au.curatedtech.musictheorymaster.data.PdfProgressReportWriter
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.ProgressReportExporter
import au.curatedtech.musictheorymaster.data.SanitizationTarget
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioProfileEngine
import au.curatedtech.musictheorymaster.data.StudioProfileSummary
import au.curatedtech.musictheorymaster.data.StudioSecurityLockEngine
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.midi.MidiConnectionState
import au.curatedtech.musictheorymaster.model.CadenceInversionCatalog
import au.curatedtech.musictheorymaster.model.StudioHubCatalog
import au.curatedtech.musictheorymaster.model.CadenceType
import au.curatedtech.musictheorymaster.model.ChordInversion
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.DiatonicChord
import au.curatedtech.musictheorymaster.model.FretboardDisplayMode
import au.curatedtech.musictheorymaster.model.FretboardInstrument
import au.curatedtech.musictheorymaster.model.FretboardLabelMode
import au.curatedtech.musictheorymaster.model.GuitarFretboardMapper
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.ScaleCategory
import au.curatedtech.musictheorymaster.model.ScaleFormulaItem
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.model.invertChordMidi
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.CircleOfFifthsWheel
import au.curatedtech.musictheorymaster.ui.components.GuitarFretboardCanvas
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.components.toCadenceColor
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun ToolsScreen(
    metronomeRunning: Boolean = false,
    metronomeBpm: Int = 100,
    metronomeBeat: Int = 0,
    metronomeTimeSignature: MetronomeTimeSignature = MetronomeTimeSignature.FourFour,
    metronomeSwingEnabled: Boolean = false,
    onToggleMetronomeSwing: (Boolean) -> Unit = {},
    onToggleMetronome: () -> Unit = {},
    onBpmChange: (Int) -> Unit = {},
    onTapTempo: () -> Unit = {},
    onSelectMetronomeTimeSignature: (MetronomeTimeSignature) -> Unit = {},
    onPlayChord: (List<Int>) -> Unit = {},
    onPlayCadence: (List<List<Int>>) -> Unit = {},
    onPlayScaleFormula: (List<Int>) -> Unit = {},
    onAuditionProgressionChord: (List<Int>, Boolean) -> Unit = { notes, _ -> onPlayChord(notes) },
    onPracticeKeyInLesson: (String) -> Unit = {},
    selectedVoice: SynthVoice = SynthVoice.AcousticGrand,
    onSelectVoice: (SynthVoice) -> Unit = {},
    soundEnabled: Boolean = true,
    chimesEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    onSetSoundEnabled: (Boolean) -> Unit = {},
    onSetChimesEnabled: (Boolean) -> Unit = {},
    onSetHapticsEnabled: (Boolean) -> Unit = {},
    staffClefMode: StaffClefMode = StaffClefMode.Treble,
    keyLabelMode: KeyLabelMode = KeyLabelMode.All,
    onSelectStaffClefMode: (StaffClefMode) -> Unit = {},
    onSelectKeyLabelMode: (KeyLabelMode) -> Unit = {},
    midiState: MidiConnectionState = MidiConnectionState(),
    onRefreshMidiDevices: () -> Unit = {},
    onExportProgressJson: suspend () -> String = { ProgressBackupCodec.encode(UserProgress()) },
    onImportProgressJson: suspend (String) -> BackupImportResult = { ProgressBackupCodec.decodeAndValidate(it) },
    onResetAllProgress: () -> Unit = {},
    savedCustomProgressions: List<CustomProgressionPreset> = emptyList(),
    onSaveCustomProgression: (String, List<ProgressionSlot>) -> Unit = { _, _ -> },
    onDeleteCustomProgression: (String) -> Unit = {},
    onPlayGuitarNote: (Int) -> Unit = {},
    concertA4Hz: Int = 440,
    droneRunning: Boolean = false,
    droneRootPitchClass: Int = 0,
    droneIncludeFifth: Boolean = true,
    onToggleDrone: () -> Unit = {},
    onSelectDroneRoot: (Int) -> Unit = {},
    onSetDroneIncludeFifth: (Boolean) -> Unit = {},
    onSetConcertA4Hz: (Int) -> Unit = {},
    onPlayConcertA4Reference: () -> Unit = {},
    onPlayPolyrhythmClick: (Boolean, Boolean) -> Unit = { _, _ -> },
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    backgroundStopSignal: Int = 0,
    onImportProgressJsonChecked: (suspend (String, Boolean) -> BackupImportResult)? = null,
    onPlayNoteMidi: (Int) -> Unit = onPlayGuitarNote,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    selectedThemeMode: AppThemeMode = AppThemeMode.MidnightDark,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    progress: UserProgress = UserProgress(),
    studioProfiles: List<StudioProfileSummary> = StudioProfileEngine.defaultSummaries(progress),
    onCreateStudioProfile: (String) -> Unit = {},
    onSwitchStudioProfile: (String) -> Unit = {},
    onDeleteStudioProfile: (String) -> Unit = {},
    studioPinStatus: StudioPinStatus = StudioPinStatus(),
    securityAudit: SecurityAuditSnapshot = SecurityAuditSnapshot(),
    onEnableStudioPin: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    onVerifyStudioPin: suspend (String) -> PinVerifyOutcome = { PinVerifyOutcome.Success },
    onDisableStudioPin: suspend (String) -> PinVerifyOutcome = { PinVerifyOutcome.Success },
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    onClearWeakSpots: () -> Unit = {},
    onClearMockExamScores: () -> Unit = {},
    onClearCustomDecks: () -> Unit = {},
    onNavigateToStudioTab: (StudioHubCatalog.StudioTabTarget) -> Unit = {},
    pendingMasterJump: MasterSearchCatalog.MasterJumpCommand? = null,
    pendingMasterJumpNonce: Int = 0,
    onConsumeMasterJump: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scrollState = rememberScrollState()
    val anchorRegistry = remember { MasterSearchAnchorRegistry() }
    var selectedFeatureId400 by remember { mutableStateOf<Int?>(null) }
    var selectedFeatureNonce400 by remember { mutableIntStateOf(0) }
    val view = LocalView.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var backupStatus by remember { mutableStateOf<String?>(null) }
    var backupError by remember { mutableStateOf(false) }
    var strictChecksumRequired by remember { mutableStateOf(true) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var encDialogMode by remember { mutableStateOf<String?>(null) }
    var encPassphrase by remember { mutableStateOf("") }
    var encConfirmPassphrase by remember { mutableStateOf("") }
    var encDialogError by remember { mutableStateOf<String?>(null) }
    var pendingEncPassphrase by remember { mutableStateOf("") }
    var reportStatus by remember { mutableStateOf<String?>(null) }
    var reportError by remember { mutableStateOf(false) }
    var pendingPinChallenge by remember { mutableStateOf<String?>(null) }
    var pinGateEntry by remember { mutableStateOf("") }
    var pinGateError by remember { mutableStateOf<String?>(null) }
    var vaultSanitizeStatus by remember { mutableStateOf<String?>(null) }

    val reportCsvLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val outcome = runCatching {
                        val csv = ProgressReportExporter.exportCsvReport(progress, LocalDate.now().toString())
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(csv.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination CSV file.")
                        }
                    }
                    reportError = outcome.isFailure
                    reportStatus = if (outcome.isSuccess) {
                        "Teacher CSV report saved cleanly."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "CSV export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val reportSummaryLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val outcome = runCatching {
                        val summary = ProgressReportExporter.exportMarkdownSummary(progress, LocalDate.now().toString())
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(summary.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination summary file.")
                        }
                    }
                    reportError = outcome.isFailure
                    reportStatus = if (outcome.isSuccess) {
                        "Teacher text summary saved cleanly."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Summary export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val reportPdfLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val outcome = runCatching {
                        val cert = PdfCertificateBuilder.build(progress, LocalDate.now().toString())
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                PdfProgressReportWriter.writePdf(cert, stream)
                            } ?: error("Unable to open destination PDF file.")
                        }
                    }
                    reportError = outcome.isFailure
                    reportStatus = if (outcome.isSuccess) {
                        "Printable PDF certificate saved cleanly."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "PDF export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val outcome = runCatching {
                        val json = onExportProgressJson()
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(json.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination file.")
                        }
                    }
                    backupError = outcome.isFailure
                    backupStatus = if (outcome.isSuccess) {
                        "Progress backup exported safely to chosen file."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val importLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    val readResult = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                ProgressBackupCodec.readBoundedUtf8(stream).getOrThrow()
                            } ?: error("Unable to read selected file.")
                        }
                    }
                    if (readResult.isFailure) {
                        backupError = true
                        backupStatus = readResult.exceptionOrNull()?.message ?: "Import failed."
                    } else {
                        val rawJson = readResult.getOrThrow()
                        val imported = if (onImportProgressJsonChecked != null) {
                            onImportProgressJsonChecked(rawJson, strictChecksumRequired)
                        } else if (strictChecksumRequired) {
                            val checked = ProgressBackupCodec.decodeAndValidate(rawJson, requireValidChecksum = true)
                            if (checked is BackupImportResult.Success) onImportProgressJson(rawJson) else checked
                        } else {
                            onImportProgressJson(rawJson)
                        }
                        when (imported) {
                            is BackupImportResult.Success -> {
                                backupError = false
                                val integrityNote = when {
                                    imported.integrityVerified -> " • SHA-256 verified"
                                    imported.integrityTampered -> " • Checksum mismatch (clamped)"
                                    else -> ""
                                }
                                val warnSuffix = if (imported.warnings.isNotEmpty()) {
                                    " (${imported.warnings.size} warning(s))"
                                } else {
                                    ""
                                }
                                backupStatus = "Backup restored (${imported.progress.xpTotal} XP)$integrityNote$warnSuffix."
                            }
                            is BackupImportResult.Failure -> {
                                backupError = true
                                backupStatus = imported.reason
                            }
                        }
                    }
                }
            }
        }
    } else {
        null
    }

    val encExportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val pass = pendingEncPassphrase
            pendingEncPassphrase = ""
            if (uri != null && pass.length >= EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH) {
                coroutineScope.launch {
                    val outcome = runCatching {
                        val plainJson = onExportProgressJson()
                        val envelope = withContext(Dispatchers.Default) {
                            EncryptedBackupCodec.encryptJson(plainJson, pass).getOrThrow()
                        }
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(envelope.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination encrypted backup file.")
                        }
                    }
                    backupError = outcome.isFailure
                    backupStatus = if (outcome.isSuccess) {
                        "AES-256-GCM encrypted backup saved cleanly."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Encrypted export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val encImportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val pass = pendingEncPassphrase
            pendingEncPassphrase = ""
            if (uri != null && pass.length >= EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH) {
                coroutineScope.launch {
                    val readResult = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                EncryptedBackupCodec.readBoundedEncryptedUtf8(stream).getOrThrow()
                            } ?: error("Unable to read selected encrypted backup.")
                        }
                    }
                    if (readResult.isFailure) {
                        backupError = true
                        backupStatus = readResult.exceptionOrNull()?.message ?: "Encrypted import failed."
                    } else {
                        val decrypted = withContext(Dispatchers.Default) {
                            EncryptedBackupCodec.decryptToJson(readResult.getOrThrow(), pass)
                        }
                        when (decrypted) {
                            is EncryptedBackupDecodeResult.Failure -> {
                                backupError = true
                                backupStatus = decrypted.reason
                            }
                            is EncryptedBackupDecodeResult.Success -> {
                                val checked = ProgressBackupCodec.decodeAndValidate(
                                    decrypted.plaintextJson,
                                    requireValidChecksum = true,
                                )
                                if (checked !is BackupImportResult.Success) {
                                    backupError = true
                                    backupStatus = (checked as BackupImportResult.Failure).reason
                                } else {
                                    val applied = if (onImportProgressJsonChecked != null) {
                                        onImportProgressJsonChecked(decrypted.plaintextJson, true)
                                    } else {
                                        onImportProgressJson(decrypted.plaintextJson)
                                    }
                                    when (applied) {
                                        is BackupImportResult.Success -> {
                                            backupError = false
                                            backupStatus = "Encrypted backup decrypted (${applied.progress.xpTotal} XP • AES-256-GCM + SHA-256)."
                                        }
                                        is BackupImportResult.Failure -> {
                                            backupError = true
                                            backupStatus = applied.reason
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        null
    }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilterChip by remember { mutableStateOf("Circle") }
    var selectedKeyIndex by remember { mutableIntStateOf(1) }
    var selectedScaleCategory by remember { mutableStateOf(ScaleCategory.MajorMinor) }
    var activeChordRoman by remember { mutableStateOf<String?>(null) }
    var activeScaleName by remember { mutableStateOf<String?>(null) }
    var localVoice by remember(selectedVoice) { mutableStateOf(selectedVoice) }
    var localMeter by remember(metronomeTimeSignature) { mutableStateOf(metronomeTimeSignature) }
    var localSound by remember(soundEnabled) { mutableStateOf(soundEnabled) }
    var localChimes by remember(chimesEnabled) { mutableStateOf(chimesEnabled) }
    var localHaptics by remember(hapticsEnabled) { mutableStateOf(hapticsEnabled) }
    var localClefMode by remember(staffClefMode) { mutableStateOf(staffClefMode) }
    var localKeyLabelMode by remember(keyLabelMode) { mutableStateOf(keyLabelMode) }
    var activeInversion by remember { mutableStateOf(ChordInversion.RootPosition) }
    var activePreviewCadence by remember { mutableStateOf(CadenceType.Authentic) }
    var fretDisplayMode by remember { mutableStateOf(FretboardDisplayMode.Scale) }
    var fretLabelMode by remember { mutableStateOf(FretboardLabelMode.Notes) }
    var lastPluckedGuitarMidi by remember { mutableStateOf<Int?>(null) }

    var activePresetId by remember { mutableStateOf(MusicTheoryCatalog.progressionPresets.first().id) }
    var progressionIndices by remember { mutableStateOf(MusicTheoryCatalog.progressionPresets.first().chordIndices) }
    var selectedSlotIndex by remember { mutableIntStateOf(0) }
    var progressionPlaying by remember { mutableStateOf(false) }
    var progressionLoop by remember { mutableStateOf(true) }
    var progressionArp by remember { mutableStateOf(false) }
    var playingSlotIndex by remember { mutableIntStateOf(-1) }

    val selectedKey = MusicTheoryCatalog.circleKeys[selectedKeyIndex]
    val formulas = remember(selectedScaleCategory, searchQuery) {
        MusicTheoryCatalog.formulasFor(selectedScaleCategory, searchQuery)
    }

    val currentKeyState by rememberUpdatedState(selectedKey)
    val currentIndicesState by rememberUpdatedState(progressionIndices)
    val currentLoopState by rememberUpdatedState(progressionLoop)
    val currentArpState by rememberUpdatedState(progressionArp)
    val currentBpmState by rememberUpdatedState(metronomeBpm)
    val currentAuditionCallback by rememberUpdatedState(onAuditionProgressionChord)
    val currentInversionState by rememberUpdatedState(activeInversion)

    LaunchedEffect(backgroundStopSignal) {
        if (backgroundStopSignal > 0) {
            progressionPlaying = false
            playingSlotIndex = -1
        }
    }

    LaunchedEffect(progressionPlaying) {
        if (!progressionPlaying) {
            playingSlotIndex = -1
        } else {
            var slot = 0
            while (isActive && progressionPlaying) {
                playingSlotIndex = slot
                val resolved = MusicTheoryCatalog.resolveProgressionChords(currentKeyState, currentIndicesState)
                val chord = resolved[slot]
                currentAuditionCallback(invertChordMidi(chord.midiNotes, currentInversionState), currentArpState)
                val stepMs = (120_000L / currentBpmState.coerceIn(50, 208)).coerceIn(480L, 1200L)
                delay(stepMs)
                slot += 1
                if (slot >= resolved.size) {
                    if (currentLoopState) {
                        slot = 0
                    } else {
                        progressionPlaying = false
                    }
                }
            }
            playingSlotIndex = -1
        }
    }

    LaunchedEffect(pendingMasterJump, pendingMasterJumpNonce) {
        val cmd = pendingMasterJump ?: return@LaunchedEffect
        if (cmd.tab != MasterSearchCatalog.JumpTab.TOOLS) return@LaunchedEffect
        searchQuery = cmd.toolsScaleQuery ?: ""
        cmd.toolsScaleCategory?.let { selectedScaleCategory = it }
        cmd.featureId400?.let {
            selectedFeatureId400 = it
            selectedFeatureNonce400++
        }
        val anchor = cmd.anchorId
        if (anchor == null) {
            scrollState.animateScrollTo(0)
        } else {
            var y: Int? = anchorRegistry.resolveScrollY(anchor)
            var attempts = 0
            while (y == null && attempts < 16) {
                delay(35)
                y = anchorRegistry.resolveScrollY(anchor)
                attempts++
            }
            scrollState.animateScrollTo(y ?: 0)
        }
        onConsumeMasterJump()
    }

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
        // 1. Search Bar & Filter Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = CadenceOutline,
                    modifier = Modifier.size(18.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search scales, chords (e.g. D Dorian, V7...)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOutline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = LearnerProfileSanitizer.sanitizeSearchQuery(it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = CadenceOnSurface),
                        cursorBrush = SolidColor(CadenceSecondary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(14.dp))
                    .clickable {
                        haptics.keyTap()
                        selectedScaleCategory = when (selectedScaleCategory) {
                            ScaleCategory.MajorMinor -> ScaleCategory.Modes
                            ScaleCategory.Modes -> ScaleCategory.PentaBlues
                            ScaleCategory.PentaBlues -> ScaleCategory.MajorMinor
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Cycle scale filter",
                    tint = CadenceOnSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Circle", "Diatonic Triads", "Progression Pad", "Church Modes").forEach { chip ->
                val isSelected = chip == activeFilterChip
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(
                                    listOf(
                                        CadenceElectricViolet.copy(alpha = 0.25f),
                                        CadenceLuminousCyan.copy(alpha = 0.22f),
                                    ),
                                )
                            } else {
                                Brush.horizontalGradient(listOf(CadenceSurfaceFloating, CadenceSurfaceFloating))
                            },
                        )
                        .border(
                            1.dp,
                            if (isSelected) CadencePrimary.copy(alpha = 0.55f) else CadenceCardBorder,
                            CircleShape,
                        )
                        .clickable {
                            haptics.keyTap()
                            activeFilterChip = chip
                            if (chip == "Church Modes") {
                                selectedScaleCategory = ScaleCategory.Modes
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) CadenceOnSurface else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        // 2. Interactive Circle of Fifths Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:circle_of_fifths", anchorRegistry),
            borderColor = CadenceElectricViolet.copy(alpha = 0.28f),
        ) {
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
                        imageVector = Icons.Outlined.DonutLarge,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Circle of Fifths",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "• Interactive", accent = CadenceSecondary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = selectedKey.majorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                        )
                        Text(
                            text = "  •  rel. ${selectedKey.relativeMinor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    Text(
                        text = selectedKey.keySignatureLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadencePrimary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            onPlayChord(selectedKey.tonicMidiNotes)
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Audition tonic",
                        tint = CadencePrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Tonic",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircleOfFifthsWheel(
                    selectedIndex = selectedKeyIndex,
                    onSelectKey = { idx ->
                        haptics.tick()
                        selectedKeyIndex = idx
                        activeChordRoman = null
                        onPlayChord(MusicTheoryCatalog.circleKeys[idx].tonicMidiNotes)
                    },
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TouchApp,
                        contentDescription = null,
                        tint = CadenceOutline,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Tap any key to hear tonic",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOutline,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                val matchingKeyId = MusicTheoryCatalog.transpositionKeys.getOrNull(selectedKeyIndex)?.id ?: "C"
                Text(
                    text = "Practice ${selectedKey.shortMajor} Scale →",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSecondary.copy(alpha = 0.14f))
                        .border(1.dp, CadenceSecondary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            progressionPlaying = false
                            onPracticeKeyInLesson(matchingKeyId)
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // 3. Diatonic Triads & 7ths Grid (every chord tile is playable!)
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:diatonic_chords", anchorRegistry),
        ) {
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
                        tint = CadencePrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Diatonic Triads & 7ths",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "in ${selectedKey.majorName}",
                    accent = CadenceOnSurfaceVariant,
                    containerAlpha = 0.14f,
                    borderAlpha = 0.25f,
                )
            }

            val chords = selectedKey.diatonicChords
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "INVERSION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = CadenceOutline,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                ChordInversion.entries.forEach { inv ->
                    val isInvSelected = activeInversion == inv
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isInvSelected) CadencePrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isInvSelected) CadencePrimary else Color.Transparent,
                                RoundedCornerShape(7.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeInversion = inv
                                val playedRoman = activeChordRoman
                                val matchingChord = chords.firstOrNull { it.roman == playedRoman } ?: chords.first()
                                onPlayChord(invertChordMidi(matchingChord.midiNotes, inv))
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${inv.shortLabel} (${inv.figuredBass})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = if (isInvSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isInvSelected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chords.take(4).forEach { chord ->
                    DiatonicChordTile(
                        chord = chord,
                        isSelected = activeChordRoman == chord.roman,
                        onClick = {
                            haptics.keyTap()
                            activeChordRoman = chord.roman
                            onPlayChord(invertChordMidi(chord.midiNotes, activeInversion))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DiatonicChordTile(
                    chord = chords[4],
                    isSelected = activeChordRoman == chords[4].roman,
                    onClick = {
                        haptics.keyTap()
                        activeChordRoman = chords[4].roman
                        onPlayChord(invertChordMidi(chords[4].midiNotes, activeInversion))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                DiatonicChordTile(
                    chord = chords[5],
                    isSelected = activeChordRoman == chords[5].roman,
                    onClick = {
                        haptics.keyTap()
                        activeChordRoman = chords[5].roman
                        onPlayChord(invertChordMidi(chords[5].midiNotes, activeInversion))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                DiatonicChordTile(
                    chord = chords[6],
                    isSelected = activeChordRoman == chords[6].roman,
                    onClick = {
                        haptics.keyTap()
                        activeChordRoman = chords[6].roman
                        onPlayChord(invertChordMidi(chords[6].midiNotes, activeInversion))
                    },
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight(),
                    horizontal = true,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Standard Cadence",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = selectedKey.cadenceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            haptics.keyTap()
                            onPlayCadence(selectedKey.cadenceChordsMidi)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Listen",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val cadenceRootMidi = selectedKey.tonicMidiNotes.firstOrNull()?.let {
                        if (it < 55) it + 12 else it
                    } ?: 60
                    CadenceType.entries.forEach { cadType ->
                        val isCadSelected = activePreviewCadence == cadType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCadSelected) CadenceSecondary.copy(alpha = 0.18f) else CadenceSurfaceFloating,
                                )
                                .border(
                                    1.dp,
                                    if (isCadSelected) CadenceSecondary else CadenceCardBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    activePreviewCadence = cadType
                                    onPlayCadence(CadenceInversionCatalog.buildCadenceMidi(cadenceRootMidi, cadType))
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = cadType.romanFormula,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (isCadSelected) CadenceSecondary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 3b. Interactive Chord Progression Pad
        val resolvedProgression = MusicTheoryCatalog.resolveProgressionChords(selectedKey, progressionIndices)
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:progression_pad", anchorRegistry),
            borderColor = if (progressionPlaying) {
                CadenceEmerald.copy(alpha = 0.45f)
            } else {
                CadenceCardBorder
            },
        ) {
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
                        imageVector = Icons.Filled.Stairs,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Chord Progression Pad",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "in ${selectedKey.majorName}",
                    accent = CadenceSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preset progression chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MusicTheoryCatalog.progressionPresets.forEach { preset ->
                    val isPresetSelected = activePresetId == preset.id
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isPresetSelected) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating,
                            )
                            .border(
                                1.dp,
                                if (isPresetSelected) CadencePrimary else CadenceCardBorder,
                                CircleShape,
                            )
                            .clickable {
                                haptics.keyTap()
                                activePresetId = preset.id
                                progressionIndices = preset.chordIndices
                                selectedSlotIndex = 0
                                val firstChord = MusicTheoryCatalog.resolveProgressionChords(
                                    selectedKey,
                                    preset.chordIndices,
                                ).first()
                                onAuditionProgressionChord(invertChordMidi(firstChord.midiNotes, activeInversion), progressionArp)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isPresetSelected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Interactive Progression Slots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                resolvedProgression.forEachIndexed { idx, chord ->
                    val isSlotPlaying = playingSlotIndex == idx
                    val isSlotSelected = selectedSlotIndex == idx
                    val slotAccent = when {
                        isSlotPlaying -> CadenceEmerald
                        isSlotSelected -> CadenceAmberGold
                        else -> chord.accent.toCadenceColor()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isSlotPlaying -> CadenceEmerald.copy(alpha = 0.18f)
                                    isSlotSelected -> CadenceAmberGold.copy(alpha = 0.12f)
                                    else -> CadenceSurfaceRecessed
                                },
                            )
                            .border(
                                width = if (isSlotPlaying || isSlotSelected) 1.5.dp else 1.dp,
                                color = if (isSlotPlaying || isSlotSelected) slotAccent else CadenceCardBorder,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedSlotIndex = idx
                                onAuditionProgressionChord(invertChordMidi(chord.midiNotes, activeInversion), progressionArp)
                            }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "${idx + 1} • ${chord.roman}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = slotAccent,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = chord.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Diatonic degree swap palette for the selected slot
            Text(
                text = "Tap degree to swap Slot ${selectedSlotIndex + 1}:",
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                selectedKey.diatonicChords.forEachIndexed { degreeIdx, degreeChord ->
                    val isAssigned = progressionIndices.getOrNull(selectedSlotIndex) == degreeIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isAssigned) CadenceSecondary.copy(alpha = 0.22f) else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (isAssigned) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activePresetId = "custom"
                                progressionIndices = progressionIndices.toMutableList().apply {
                                    this[selectedSlotIndex] = degreeIdx
                                }
                                onAuditionProgressionChord(invertChordMidi(degreeChord.midiNotes, activeInversion), progressionArp)
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = degreeChord.roman,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isAssigned) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Playback controls row (Play/Stop, Loop toggle, Arp/Block toggle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallStepButton(
                    label = if (progressionLoop) "Loop: On" else "Loop: Off",
                    onClick = {
                        haptics.keyTap()
                        progressionLoop = !progressionLoop
                    },
                )
                SmallStepButton(
                    label = if (progressionArp) "Arp" else "Block",
                    onClick = {
                        haptics.keyTap()
                        progressionArp = !progressionArp
                    },
                )
                Button(
                    onClick = {
                        haptics.keyTap()
                        progressionPlaying = !progressionPlaying
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (progressionPlaying) CadenceSecondary else CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (progressionPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (progressionPlaying) "Stop" else "Play",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // 3b2. Roman Numeral Progression Builder & Lab
        MasterSearchAnchor("tools:ProgressionBuilderCard") {
        ProgressionBuilderCard(
            keyName = selectedKey.majorName,
            keyTonicMidi = selectedKey.tonicMidiNotes.firstOrNull() ?: 60,
            preferFlats = selectedKeyIndex >= 7,
            metronomeBpm = metronomeBpm,
            savedPresets = savedCustomProgressions,
            onAuditionChord = onAuditionProgressionChord,
            onSavePreset = onSaveCustomProgression,
            onDeletePreset = onDeleteCustomProgression,
            stopSignal = backgroundStopSignal,
        )
        }

        // 3b3. Reverse Chord & Scale Identifier
        MasterSearchAnchor("tools:ChordIdentifierCard") {
        ChordIdentifierCard(
            onPlayChord = onPlayChord,
            onPlayNote = onPlayNoteMidi,
            onPlayScaleFormula = onPlayScaleFormula,
            externalMidiNoteId = externalMidiNoteId,
            externalMidiNonce = externalMidiNonce,
        )
        }

        // 3c. Synth Voice & ADSR Timbre Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:synth_voice", anchorRegistry),
        ) {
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
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = CadencePrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Synth Voice & Timbre",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = localVoice.shortLabel, accent = CadencePrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SynthVoice.entries.forEach { voice ->
                    val isSelected = localVoice == voice
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) CadencePrimary.copy(alpha = 0.18f) else CadenceSurfaceFloating,
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CadencePrimary else CadenceCardBorder,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                localVoice = voice
                                onSelectVoice(voice)
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        Text(
                            text = voice.shortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) CadencePrimary else CadenceOnSurface,
                        )
                        Text(
                            text = voice.tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = localVoice.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "A: ${(localVoice.attackSec * 1000).roundToInt()}ms • D: ${(localVoice.decaySec * 1000).roundToInt()}ms • S: ${(localVoice.sustainLevel * 100).roundToInt()}% • R: ${(localVoice.releaseSec * 1000).roundToInt()}ms",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CadenceSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadencePrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            onAuditionProgressionChord(listOf(60, 64, 67, 71), true)
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Audition timbre",
                        tint = CadencePrimary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Audition",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
            }
        }

        // 3d. Sound & Haptics Preferences Card
        val feedbackPrefs = AudioFeedbackPreferences(
            soundEnabled = localSound,
            chimesEnabled = localChimes,
            hapticsEnabled = localHaptics,
        )
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:sound_haptics", anchorRegistry),
        ) {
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
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Sound & Haptics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = feedbackPrefs.summaryLabel,
                    accent = if (localSound) CadenceSecondary else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PreferenceToggleRow(
                    title = "Piano & Metronome Audio",
                    subtitle = "Synthesized notes, chords, and metronome ticks",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    checked = localSound,
                    accent = CadenceSecondary,
                    toggleContentDescription = "Toggle piano and metronome audio",
                    onCheckedChange = { checked ->
                        haptics.keyTap()
                        localSound = checked
                        onSetSoundEnabled(checked)
                    },
                )
                PreferenceToggleRow(
                    title = "Answer Feedback Chimes",
                    subtitle = if (localSound) {
                        "Success arpeggio and gentle error tones in quizzes"
                    } else {
                        "Paused while master audio is off"
                    },
                    icon = Icons.Filled.NotificationsActive,
                    checked = localChimes,
                    accent = CadencePrimary,
                    toggleContentDescription = "Toggle answer feedback chimes",
                    onCheckedChange = { checked ->
                        haptics.keyTap()
                        localChimes = checked
                        onSetChimesEnabled(checked)
                    },
                )
                PreferenceToggleRow(
                    title = "Haptic Tactile Feedback",
                    subtitle = "Subtle vibration on piano keys, controls, and answers",
                    icon = Icons.Outlined.TouchApp,
                    checked = localHaptics,
                    accent = CadenceSecondary,
                    toggleContentDescription = "Toggle haptic tactile feedback",
                    onCheckedChange = { checked ->
                        localHaptics = checked
                        if (checked) {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        }
                        onSetHapticsEnabled(checked)
                    },
                )
            }
        }

        // 3e. Keybed & Staff Preferences Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:clef_labels", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Piano,
                        contentDescription = null,
                        tint = CadencePrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Keybed & Staff Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = localClefMode.shortLabel, accent = CadencePrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "DEFAULT NOTATION CLEF",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StaffClefMode.entries.forEach { mode ->
                    val selected = localClefMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                localClefMode = mode
                                onSelectStaffClefMode(mode)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "PIANO KEY LABELS (EXAM MODE)",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                KeyLabelMode.entries.forEach { mode ->
                    val selected = localKeyLabelMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.18f) else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                localKeyLabelMode = mode
                                onSelectKeyLabelMode(mode)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 4. Scale Formulas Card (tapping any scale plays it!)
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:scale_formulas", anchorRegistry),
        ) {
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
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = "Scale Formulas",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "Tap to play",
                    accent = CadencePrimary,
                    containerAlpha = 0.12f,
                    borderAlpha = 0.25f,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ScaleCategory.entries.forEach { category ->
                    val selected = category == selectedScaleCategory
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadenceSelectedTint else Color.Transparent)
                            .clickable {
                                haptics.keyTap()
                                selectedScaleCategory = category
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (formulas.isEmpty()) {
                    Text(
                        text = "No scale formulas match \"$searchQuery\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOutline,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    formulas.forEach { item ->
                        MasterSearchAnchor("tools:ScaleFormulaCard") {
                        ScaleFormulaCard(
                            item = item,
                            isPlaying = activeScaleName == item.name,
                            onClick = {
                                haptics.keyTap()
                                activeScaleName = item.name
                                onPlayScaleFormula(item.midiIntervals)
                            },
                        )
                        }
                    }
                }
            }
        }

        // 4b. Interactive Guitar Fretboard Visualizer Card
        var fretInstrument by remember { mutableStateOf(FretboardInstrument.Guitar6) }
        var fretCapo by remember { mutableIntStateOf(0) }
        val effectiveCapo = if (fretInstrument.supportsCapo) fretCapo.coerceIn(0, 11) else 0
        val fretRootMidi = selectedKey.tonicMidiNotes.firstOrNull() ?: 60
        val fretRootPc = ((fretRootMidi % 12) + 12) % 12
        val preferFretFlats = selectedKeyIndex >= 7
        val activeFormula = MusicTheoryCatalog.scaleFormulas.firstOrNull { it.name == activeScaleName }
            ?: MusicTheoryCatalog.scaleFormulas.firstOrNull { it.name.contains("Major") }
        val activeScaleIntervals = activeFormula?.midiIntervals ?: listOf(0, 2, 4, 5, 7, 9, 11)
        val activeChordForFret = selectedKey.diatonicChords.firstOrNull { it.roman == activeChordRoman }
            ?: selectedKey.diatonicChords.first()
        val chordRootPcForFret = activeChordForFret.midiNotes.firstOrNull()?.let { ((it % 12) + 12) % 12 } ?: fretRootPc
        val soundingTargetPc = if (fretDisplayMode == FretboardDisplayMode.Scale) fretRootPc else chordRootPcForFret
        val capoResult = GuitarFretboardMapper.computeCapoMapping(
            soundingRootPitchClass = soundingTargetPc,
            capoFret = effectiveCapo,
            preferFlats = preferFretFlats,
        )
        val fretMarkers = if (fretDisplayMode == FretboardDisplayMode.Scale) {
            GuitarFretboardMapper.mapScale(
                rootPitchClass = fretRootPc,
                intervals = activeScaleIntervals,
                preferFlats = preferFretFlats,
                instrument = fretInstrument,
                capoFret = effectiveCapo,
            )
        } else {
            GuitarFretboardMapper.mapChord(
                rootPitchClass = chordRootPcForFret,
                chordMidiNotes = activeChordForFret.midiNotes,
                preferFlats = preferFretFlats,
                instrument = fretInstrument,
                capoFret = effectiveCapo,
            )
        }
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:fretboard", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Guitar Fretboard Visualizer",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "${fretInstrument.tuningSummary} • " + if (fretDisplayMode == FretboardDisplayMode.Scale) {
                            "${selectedKey.shortMajor} ${activeFormula?.name ?: "Major Scale"}"
                        } else {
                            "${activeChordForFret.name} (${activeChordForFret.roman})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "Nylon Pluck", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FretboardInstrument.entries.forEach { inst ->
                    val selected = fretInstrument == inst
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadenceAmberGold.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadenceAmberGold.copy(alpha = 0.6f) else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                fretInstrument = inst
                                if (!inst.supportsCapo) fretCapo = 0
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = inst.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (fretInstrument.supportsCapo) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = capoResult.summary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (effectiveCapo > 0) CadenceAmberGold else CadenceOnSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CadenceSurfaceFloating)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    haptics.keyTap()
                                    fretCapo = (fretCapo - 1).coerceIn(0, 11)
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text("−", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                        }
                        Text(
                            text = "Capo $effectiveCapo",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CadenceSurfaceFloating)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    haptics.keyTap()
                                    fretCapo = (fretCapo + 1).coerceIn(0, 11)
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text("+", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FretboardDisplayMode.entries.forEach { mode ->
                    val selected = fretDisplayMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                fretDisplayMode = mode
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
                FretboardLabelMode.entries.forEach { labelOpt ->
                    val selected = fretLabelMode == labelOpt
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                fretLabelMode = labelOpt
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labelOpt.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            GuitarFretboardCanvas(
                markers = fretMarkers,
                labelMode = fretLabelMode,
                lastTappedMidi = lastPluckedGuitarMidi,
                instrument = fretInstrument,
                capoFret = effectiveCapo,
                onPluckNote = { midi ->
                    lastPluckedGuitarMidi = midi
                    onPlayGuitarNote(midi)
                },
            )
        }

        // 5. Practice Metronome Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:metronome", anchorRegistry),
            borderColor = if (metronomeRunning) CadenceSecondary.copy(alpha = 0.45f) else CadenceCardBorder,
        ) {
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
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = "Practice Metronome",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "${localMeter.label} Time",
                    accent = if (metronomeRunning) CadenceEmerald else CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            var altAsymmetricGrouping by remember(localMeter) { mutableStateOf(false) }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MetronomeTimeSignature.entries.chunked(4).forEach { meterRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        meterRow.forEach { meter ->
                            val selected = meter == localMeter
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (selected) CadenceSecondary.copy(alpha = 0.18f) else CadenceSurfaceFloating,
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) CadenceSecondary.copy(alpha = 0.58f) else CadenceCardBorder,
                                        RoundedCornerShape(9.dp),
                                    )
                                    .semantics { contentDescription = "Time signature ${meter.label}" }
                                    .clickable {
                                        haptics.keyTap()
                                        localMeter = meter
                                        onSelectMetronomeTimeSignature(meter)
                                    }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = meter.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = localMeter.groupingLabelFor(altAsymmetricGrouping),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CadenceOutline,
                    modifier = Modifier.weight(1f),
                )
                if (localMeter.supportsAlternateGrouping) {
                    Text(
                        text = if (altAsymmetricGrouping) "Flip Feel ↺" else "Alt Grouping ↻",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = CadenceSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CadenceSecondary.copy(alpha = 0.14f))
                            .clickable {
                                haptics.keyTap()
                                altAsymmetricGrouping = !altAsymmetricGrouping
                            }
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "$metronomeBpm",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "BPM",
                        style = MaterialTheme.typography.labelMedium,
                        color = CadenceSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.End) {
                    (0 until localMeter.beatsPerMeasure).chunked(6).forEach { beatRow ->
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            beatRow.forEach { beatIdx ->
                                val beatAccent = localMeter.accentForBeat(beatIdx, altAsymmetricGrouping)
                                val isBeatActive =
                                    metronomeRunning && (metronomeBeat % localMeter.beatsPerMeasure) == beatIdx
                                val dotColor = when {
                                    isBeatActive && beatAccent == MetronomeBeatAccent.Primary -> CadenceAmberGold
                                    isBeatActive && beatAccent == MetronomeBeatAccent.Secondary -> CadencePrimary
                                    isBeatActive -> CadenceSecondary
                                    else -> CadenceSurfaceContainerHigh
                                }
                                val borderColor = when {
                                    isBeatActive -> CadenceSecondary
                                    beatAccent == MetronomeBeatAccent.Primary -> CadenceAmberGold.copy(alpha = 0.55f)
                                    beatAccent == MetronomeBeatAccent.Secondary -> CadencePrimary.copy(alpha = 0.5f)
                                    else -> CadenceCardBorder
                                }
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                        .border(1.dp, borderColor, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${beatIdx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = when {
                                            isBeatActive -> CadenceOnPrimary
                                            beatAccent != MetronomeBeatAccent.Regular -> CadenceOnSurface
                                            else -> CadenceOnSurfaceVariant
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Slider(
                value = metronomeBpm.toFloat(),
                onValueChange = { onBpmChange(it.roundToInt()) },
                valueRange = 40f..208f,
                colors = SliderDefaults.colors(
                    thumbColor = CadenceSecondary,
                    activeTrackColor = CadenceSecondary,
                    inactiveTrackColor = CadenceSurfaceContainerHigh,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallStepButton(
                    label = "-5",
                    onClick = {
                        haptics.keyTap()
                        onBpmChange(metronomeBpm - 5)
                    },
                )
                SmallStepButton(
                    label = "+5",
                    onClick = {
                        haptics.keyTap()
                        onBpmChange(metronomeBpm + 5)
                    },
                )
                SmallStepButton(
                    label = "Tap",
                    onClick = {
                        haptics.tick()
                        onTapTempo()
                    },
                )
                SmallStepButton(
                    label = if (metronomeSwingEnabled) "Swing: On" else "Swing",
                    onClick = {
                        haptics.keyTap()
                        onToggleMetronomeSwing(!metronomeSwingEnabled)
                    },
                )
                Button(
                    onClick = {
                        haptics.keyTap()
                        onToggleMetronome()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (metronomeRunning) CadenceSecondary else CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (metronomeRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (metronomeRunning) "Stop" else "Start",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // 5a-2. Polyrhythm & Cross-Rhythm Trainer (3:2, 4:3, 5:4)
        MasterSearchAnchor("tools:PolyrhythmTrainerCard") {
        PolyrhythmTrainerCard(
            backgroundStopSignal = backgroundStopSignal,
            onPlayPolyrhythmStep = onPlayPolyrhythmClick,
        )
        }

        // 5b. Sustained Practice Drone & Concert Pitch Reference (A4 = 415–444 Hz)
        val dronePitchNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
        val droneRootLabel = dronePitchNames.getOrElse(((droneRootPitchClass % 12) + 12) % 12) { "C" }
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:drone_a4", anchorRegistry),
            borderColor = if (droneRunning) CadenceAmberGold.copy(alpha = 0.5f) else CadenceCardBorder,
        ) {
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
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = "Practice Drone & Concert Pitch",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "A4 = ${concertA4Hz} Hz",
                    accent = if (droneRunning) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pure PCM tonic/fifth tuning drone for ear training, vocalists & acoustic practice — stops cleanly in background.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))

            // 12 Drone Pitch Class Selectors (scrollable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                dronePitchNames.forEachIndexed { pc, label ->
                    val selected = ((droneRootPitchClass % 12) + 12) % 12 == pc
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceAmberGold.copy(alpha = 0.22f) else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadenceAmberGold else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                onSelectDroneRoot(pc)
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Concert A4 Reference Presets (415, 432, 440, 442, 444 Hz)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(415, 432, 440, 442, 444).forEach { hz ->
                    val selected = concertA4Hz == hz
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                onSetConcertA4Hz(hz)
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${hz}Hz",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallStepButton(
                    label = if (droneIncludeFifth) "Root + 5th" else "Root Only",
                    onClick = {
                        haptics.keyTap()
                        onSetDroneIncludeFifth(!droneIncludeFifth)
                    },
                )
                SmallStepButton(
                    label = "A4 Tone",
                    onClick = {
                        haptics.keyTap()
                        onPlayConcertA4Reference()
                    },
                )
                Button(
                    onClick = {
                        haptics.keyTap()
                        onToggleDrone()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (droneRunning) CadenceAmberGold else CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (droneRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (droneRunning) "Stop $droneRootLabel" else "Drone $droneRootLabel",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 5b. Historical Temperaments & Microtonal Intonation Lab (below Drone, zero upstream height impact)
        MasterSearchAnchor("tools:TemperamentLabCard") {
        TemperamentLabCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
        )
        }

        // 5c. Harmonic Series & Acoustic Overtones Synthesizer
        MasterSearchAnchor("tools:HarmonicSeriesCard") {
        HarmonicSeriesCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
        )
        }

        // 5c-2. Acoustic Beats & Just-Intonation Tuning Trainer
        MasterSearchAnchor("tools:AcousticTuningTrainerCard") {
        AcousticTuningTrainerCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
        )
        }

        // 5d. Hardened Offline Score Importer (.mid / .musicxml)
        MasterSearchAnchor("tools:ScoreImporterCard") {
        ScoreImporterCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5d-2. Offline ABC Notation Lead-Sheet Editor & Converter
        MasterSearchAnchor("tools:AbcLeadSheetCard") {
        AbcLeadSheetCard(
            selectedVoice = selectedVoice,
            concertA4Hz = concertA4Hz,
            onPlayProgression = onPlayCadence,
        )
        }

        // 5e. Modal Interchange & Borrowed-Chord Songwriting Lab
        MasterSearchAnchor("tools:ModalInterchangeCard") {
        ModalInterchangeCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5e-2. Negative Harmony & Circle-of-Fifths Axis Mirror
        MasterSearchAnchor("tools:NegativeHarmonyCard") {
        NegativeHarmonyCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5f. World Scales, Pentatonics & Non-Western Mode Atlas
        MasterSearchAnchor("tools:WorldScalesCard") {
        WorldScalesCard(
            concertA4Hz = concertA4Hz,
            onPlayScaleFormula = onPlayScaleFormula,
            onPlayFrequencies = onPlayFrequencies,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
        )
        }

        // 5g. Microtonal EDO & Xen-Scale Explorer
        MasterSearchAnchor("tools:MicrotonalEdoCard") {
        MicrotonalEdoCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 5h. Offline Scala (.scl) Tuning File Importer & Exporter
        MasterSearchAnchor("tools:ScalaTuningCard") {
        ScalaTuningCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 5i. Guitar, Bass & Ukulele CAGED / Drop-2 Voicing & Tablature Lab
        MasterSearchAnchor("tools:FretboardVoicingCard") {
        FretboardVoicingCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5j. Musical Acoustics, Additive Fourier Timbre & Vocal Formants Lab
        MasterSearchAnchor("tools:SpectralTimbreCard") {
        SpectralTimbreCard(
            concertA4Hz = concertA4Hz,
            onPlayFrequencies = onPlayFrequencies,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
        )
        }

        // 5k. Offline Score Structural & Key-Profile Analyzer
        MasterSearchAnchor("tools:ScoreStructuralAnalyzerCard") {
        ScoreStructuralAnalyzerCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5l. Piano Scale & Arpeggio Fingering Coach
        MasterSearchAnchor("tools:PianoFingeringCoachCard") {
        PianoFingeringCoachCard(
            onPlayScaleFormula = onPlayScaleFormula,
            onPlayProgression = onPlayCadence,
        )
        }

        // 5m. Offline Score Voice-Leading & Parallel-Motion Auditor
        MasterSearchAnchor("tools:ScoreVoiceLeadingAuditCard") {
        ScoreVoiceLeadingAuditCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5n. Offline Score Key-Transposer & Part-Splitter Workbench
        MasterSearchAnchor("tools:ScoreTransposerWorkbenchCard") {
        ScoreTransposerWorkbenchCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5o. Offline Score Harmonic-Rhythm & Ensemble Readiness Checker
        MasterSearchAnchor("tools:ScoreReadinessCheckerCard") {
        ScoreReadinessCheckerCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5p. Offline Score Motif, Parsons Contour & Imitation Scanner
        MasterSearchAnchor("tools:ScoreMotifScannerCard") {
        ScoreMotifScannerCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5q. Offline Score Cadence & Key-Modulation Detector
        MasterSearchAnchor("tools:ScoreCadenceDetectorCard") {
        ScoreCadenceDetectorCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5r. Offline Score Range, Tessitura & Singability Auditor
        MasterSearchAnchor("tools:ScoreRangeTessituraCard") {
        ScoreRangeTessituraCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5s. Offline Score Rhythmic Density & Syncopation Auditor
        MasterSearchAnchor("tools:ScoreRhythmSyncopationCard") {
        ScoreRhythmSyncopationCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 5t. Offline Score Texture, Polyphony & Low-Interval Spacing Auditor
        MasterSearchAnchor("tools:ScoreTexturePolyphonyCard") {
        ScoreTexturePolyphonyCard(
            onPlayProgression = onPlayCadence,
        )
        }

        // 6. Offline USB MIDI Keyboard Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:usb_midi", anchorRegistry),
            borderColor = if (midiState.isListening) CadenceEmerald.copy(alpha = 0.45f) else CadenceCardBorder,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "USB MIDI Keyboard",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = when {
                        midiState.connectedDeviceName != null -> "Connected"
                        midiState.isSupported -> "Ready (USB)"
                        else -> "Touch Mode"
                    },
                    accent = if (midiState.connectedDeviceName != null) CadenceEmerald else CadenceSecondary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    midiState.connectedDeviceName != null ->
                        "Listening on ${midiState.connectedDeviceName}. Play any key to answer lessons or Speed Reader."
                    midiState.isSupported ->
                        "Plug in a class-compliant USB-C MIDI keyboard anytime — offline, zero permissions required."
                    else ->
                        "USB MIDI host unavailable on this device. Touch piano keybed remains active."
                },
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val lastNoteLabel = midiState.lastMidiNote?.let { midi ->
                    "Last Note: ${StaffNoteCatalog.pitchLabelForNote(MusicTheoryCatalog.canonicalNoteId(midi))}"
                } ?: "Offline • USB Host Only"
                Text(
                    text = lastNoteLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                SmallStepButton(
                    label = "Scan USB",
                    onClick = {
                        haptics.keyTap()
                        onRefreshMidiDevices()
                    },
                )
            }
        }

        // 6b. Appearance & Accessibility Theme Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:theme_a11y", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Appearance & Accessibility",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = selectedThemeMode.label, accent = CadenceSecondary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Switch between Midnight Dark, Sheet Paper ivory, High Contrast ink, E-Ink Paper monochrome, and Dyslexia Pastel anti-glare cream.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeMode.entries.chunked(2).forEach { rowModes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowModes.forEach { mode ->
                            val selected = selectedThemeMode == mode
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) CadencePrimary else CadenceCardBorder,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .semantics { contentDescription = "Theme ${mode.label}" }
                                    .clickable {
                                        haptics.keyTap()
                                        onSelectThemeMode(mode)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) CadencePrimary else CadenceOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CadenceOnSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6b. Phase 1 Accessibility, Neurodiversity, Talking Scores & Global Dialects
        MasterSearchAnchor("tools:SensoryCalmAccessibilityCard") {
        SensoryCalmAccessibilityCard(
            selectedThemeMode = selectedThemeMode,
            onSelectThemeMode = onSelectThemeMode,
        )
        }
        MasterSearchAnchor("tools:TalkingScoreDialectCard") {
        TalkingScoreDialectCard(
            onPlayChord = onPlayChord,
        )
        }

        // 6c. Phase 2 Applied Songwriting, Gig Charting & Multi-Instrument Parity
        MasterSearchAnchor("tools:NashvilleNumberChartCard") {
        NashvilleNumberChartCard(
            onPlayCadence = onPlayCadence,
        )
        }
        MasterSearchAnchor("tools:MultiInstrumentFretboardCard") {
        MultiInstrumentFretboardCard(
            onPlayChord = onPlayChord,
        )
        }
        MasterSearchAnchor("tools:ReverseGripIdentifierCard") {
        ReverseGripIdentifierCard(
            onPlayChord = onPlayChord,
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }
        MasterSearchAnchor("tools:DawStepSequencerCard") {
        DawStepSequencerCard(
            onPlayCadence = onPlayCadence,
        )
        }

        // 6d. Phase 3 Classroom Packager, MSN Low-Vision Reflow & BANA Music Braille Lab
        MasterSearchAnchor("tools:OfflineClassroomPackagerCard") {
        OfflineClassroomPackagerCard()
        }
        MasterSearchAnchor("tools:ModifiedStaveNotationCard") {
        ModifiedStaveNotationCard(
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }
        MasterSearchAnchor("tools:MusicBrailleLabCard") {
        MusicBrailleLabCard(
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }

        // 6e. Phase 4 Turkish 53-EDO Makam, Persian Dastgah Tuning Bridge & Japanese Iroha
        MasterSearchAnchor("tools:TurkishMakam53EdoCard") {
        TurkishMakam53EdoCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:PersianDastgahTuningCard") {
        PersianDastgahTuningCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:JapaneseIndigenousScaleCard") {
        JapaneseIndigenousScaleCard(
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }

        // 6f. Phase 5 Tablet Stylus Notation Pad, Ambient Hub & USB-MIDI 2.0 UMP Diagnostics
        MasterSearchAnchor("tools:StylusNotationHubCard") {
        StylusNotationHubCard()
        }
        MasterSearchAnchor("tools:UsbMidi2UmpDiagnosticsCard") {
        UsbMidi2UmpDiagnosticsCard(
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }

        // 6g. Phase 6 SAF WAV Slicer/Time-Stretcher & Multi-System Microtonal Acoustic Tuner
        MasterSearchAnchor("tools:SafWavTimeStretchLooperCard") {
        SafWavTimeStretchLooperCard(
            onPlayScaleFormula = onPlayScaleFormula,
        )
        }
        MasterSearchAnchor("tools:MultiSystemAcousticTunerCard") {
        MultiSystemAcousticTunerCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6h. Phase 7 Gamelan/Pasifika ICIP Organology & Radix-2 FFT Helmholtz Overtone Lab
        MasterSearchAnchor("tools:OceaniaGamelanTuningCard") {
        OceaniaGamelanTuningCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:HelmholtzOvertoneSpectrumCard") {
        HelmholtzOvertoneSpectrumCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6i. Phase 8 WHO Family Safe-Listening Guard & Orff/Recorder/Ukulele Ensemble Lab
        MasterSearchAnchor("tools:FamilySafeListeningGuardCard") {
        FamilySafeListeningGuardCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:FamilyOrffRecorderUkuleleCard") {
        FamilyOrffRecorderUkuleleCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6j. Phase 9 Switch-Access Step Scanner & Printable A4 SVG Flashcards
        MasterSearchAnchor("tools:SwitchAccessStepScanCard") {
        SwitchAccessStepScanCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:PrintableFlashcardGridCard") {
        PrintableFlashcardGridCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6k. Phase 10 WCAG 2.2 SC 2.5.7 Drag-Free Stave Builder & Wind/String Rest-Ratio Pacer
        MasterSearchAnchor("tools:WcagDragFreeSingleTapBuilderCard") {
        WcagDragFreeSingleTapBuilderCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:HealthyWindStringPacerCard") {
        HealthyWindStringPacerCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6l. Phase 11 Multi-Window Keyboard Focus Tester & Acoustic Beat-Frequency Tuning Fork
        MasterSearchAnchor("tools:MultiWindowKeyboardFocusTesterCard") {
        MultiWindowKeyboardFocusTesterCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }
        MasterSearchAnchor("tools:AcousticBeatFrequencyForkCard") {
        AcousticBeatFrequencyForkCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6m. Phase 12 Reduced-Motion/E-Ink Display Guard & Overtone Series Explorer
        MasterSearchAnchor("tools:ReducedMotionEinkDisplayCard") {
        ReducedMotionEinkDisplayCard()
        }
        MasterSearchAnchor("tools:HarmonicSeriesOvertoneCard") {
        HarmonicSeriesOvertoneCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6n. Phase 13 Split-Screen Touch-Target Guard & String-Length Fret-Ratio STEM Calculator
        MasterSearchAnchor("tools:SplitOrientationTouchGuardCard") {
        SplitOrientationTouchGuardCard()
        }
        MasterSearchAnchor("tools:AcousticStringFretMathCard") {
        AcousticStringFretMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6o. Phase 14 200% Text-Scaling Focus Guard & Acoustic Pipe-Length Wavelength Lab
        MasterSearchAnchor("tools:TextScaleFocusRingGuardCard") {
        TextScaleFocusRingGuardCard()
        }
        MasterSearchAnchor("tools:AcousticPipeLengthMathCard") {
        AcousticPipeLengthMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6p. Phase 15 Pointer-Cancellation Undo Guard & Acoustic Decibel Distance Lab
        MasterSearchAnchor("tools:PointerCancellationUndoGuardCard") {
        PointerCancellationUndoGuardCard()
        }
        MasterSearchAnchor("tools:AcousticDecibelDistanceCard") {
        AcousticDecibelDistanceCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6q. Phase 16 Hover-Free Tooltip Guard & Acoustic Wave-Period Math Lab
        MasterSearchAnchor("tools:HoverFreeTooltipGuardCard") {
        HoverFreeTooltipGuardCard()
        }
        MasterSearchAnchor("tools:AcousticWavePeriodMathCard") {
        AcousticWavePeriodMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6r. Phase 17 Target-Size Guard & Acoustic Wavelength Math Lab
        MasterSearchAnchor("tools:TargetSizeSpacingGuardCard") {
        TargetSizeSpacingGuardCard()
        }
        MasterSearchAnchor("tools:AcousticWavelengthMathCard") {
        AcousticWavelengthMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6s. Phase 18 Error-Prevention Guard & Acoustic Cent-Deviation Math Lab
        MasterSearchAnchor("tools:ErrorPreventionUndoGuardCard") {
        ErrorPreventionUndoGuardCard()
        }
        MasterSearchAnchor("tools:AcousticCentDeviationMathCard") {
        AcousticCentDeviationMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6t. Phase 19 Consistent-Help Guard & Acoustic 12-TET Semitone-Ratio Math Lab
        MasterSearchAnchor("tools:ConsistentHelpGuardCard") {
        ConsistentHelpGuardCard()
        }
        MasterSearchAnchor("tools:AcousticSemitoneRatioMathCard") {
        AcousticSemitoneRatioMathCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6u. Phase 20 Redundant-Entry Guard & Acoustic Frequency-to-MIDI Converter
        MasterSearchAnchor("tools:RedundantEntrySessionGuardCard") {
        RedundantEntrySessionGuardCard()
        }
        MasterSearchAnchor("tools:AcousticFrequencyToMidiCard") {
        AcousticFrequencyToMidiCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6v. Phase 21 Focus-Clearance Guard & Acoustic Beat-Interval-to-BPM Lab
        MasterSearchAnchor("tools:FocusClearanceGuardCard") {
        FocusClearanceGuardCard()
        }
        MasterSearchAnchor("tools:AcousticBeatIntervalBpmCard") {
        AcousticBeatIntervalBpmCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6w. Phase 22 Status Live-Region Guard & Acoustic Octave-Doubling Lab
        MasterSearchAnchor("tools:StatusLiveRegionGuardCard") {
        StatusLiveRegionGuardCard()
        }
        MasterSearchAnchor("tools:AcousticOctaveDoublingCard") {
        AcousticOctaveDoublingCard(
            onPlayTone = { hz -> onPlayFrequencies(listOf(hz), false) },
        )
        }

        // 6x. Phase 23 Input-Label Error Guard & Acoustic Harmonic-Interval Ratio Lab
        MasterSearchAnchor("tools:InputLabelErrorGuardCard") {
        InputLabelErrorGuardCard()
        }
        MasterSearchAnchor("tools:AcousticIntervalRatioCard") {
        AcousticIntervalRatioCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6y. Phase 24 Page-Title Focus Guard & Acoustic Beat-Subdivision Millisecond Lab
        MasterSearchAnchor("tools:PageTitleHeadingGuardCard") {
        PageTitleHeadingGuardCard()
        }
        MasterSearchAnchor("tools:AcousticSubdivisionMsCard") {
        AcousticSubdivisionMsCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6z. Phase 25 Non-Text UI Contrast Guard & Acoustic Overtone-Cents Lab
        MasterSearchAnchor("tools:NonTextContrastGuardCard") {
        NonTextContrastGuardCard()
        }
        MasterSearchAnchor("tools:AcousticOvertoneCentsCard") {
        AcousticOvertoneCentsCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6aa. Phase 26 Single-Tap Alternative Guard & Acoustic 12-TET Semitone-Cents Lab
        MasterSearchAnchor("tools:SingleTapAltGuardCard") {
        SingleTapAltGuardCard()
        }
        MasterSearchAnchor("tools:AcousticSemitoneCentsCard") {
        AcousticSemitoneCentsCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ab. Phase 27 Character-Shortcut Guard & Acoustic Concert-Pitch Calibration Lab
        MasterSearchAnchor("tools:CharShortcutGuardCard") {
        CharShortcutGuardCard()
        }
        MasterSearchAnchor("tools:AcousticConcertPitchCard") {
        AcousticConcertPitchCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ac. Phase 28 Timing-Adjustable Pause Guard & Equal-Temperament Semitone Frequency Table
        MasterSearchAnchor("tools:TimingPauseGuardCard") {
        TimingPauseGuardCard()
        }
        MasterSearchAnchor("tools:SemitoneFreqTableCard") {
        SemitoneFreqTableCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ad. Phase 29 Deterministic Tab-Order Guard & Acoustic Octave-Doubling Ratio Lab
        MasterSearchAnchor("tools:TabOrderGuardCard") {
        TabOrderGuardCard()
        }
        MasterSearchAnchor("tools:OctaveRatioTableCard") {
        OctaveRatioTableCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ae. Phase 30 Text-Spacing Guard & Just-vs-12TET Perfect-Fifth Beat-Rate Lab
        MasterSearchAnchor("tools:TextSpacingGuardCard") {
        TextSpacingGuardCard()
        }
        MasterSearchAnchor("tools:FifthBeatRateCard") {
        FifthBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6af. Phase 31 Motion-Actuation Tap Guard & Just-vs-12TET Major-Third Beat-Rate Lab
        MasterSearchAnchor("tools:MotionAltGuardCard") {
        MotionAltGuardCard()
        }
        MasterSearchAnchor("tools:ThirdBeatRateCard") {
        ThirdBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ag. Phase 32 Focus-Appearance Guard & Just-vs-12TET Perfect-Fourth Beat-Rate Lab
        MasterSearchAnchor("tools:FocusAppearGuardCard") {
        FocusAppearGuardCard()
        }
        MasterSearchAnchor("tools:FourthBeatRateCard") {
        FourthBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ah. Phase 33 Reflow 320px Guard & Just-vs-12TET Minor-Third Beat-Rate Lab
        MasterSearchAnchor("tools:Reflow320GuardCard") {
        Reflow320GuardCard()
        }
        MasterSearchAnchor("tools:MinorThirdBeatRateCard") {
        MinorThirdBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ai. Phase 34 Focus Not Obscured Guard & Just-vs-12TET Major-Sixth Beat-Rate Lab
        MasterSearchAnchor("tools:FocusNotObscuredCard") {
        FocusNotObscuredCard()
        }
        MasterSearchAnchor("tools:MajorSixthBeatRateCard") {
        MajorSixthBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6aj. Phase 35 Drag-Free Guard & Just-vs-12TET Minor-Sixth Beat-Rate Lab
        MasterSearchAnchor("tools:DragFreeVerifyCard") {
        DragFreeVerifyCard()
        }
        MasterSearchAnchor("tools:MinorSixthBeatRateCard") {
        MinorSixthBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ak. Phase 36 Target-Space Guard & Just-vs-12TET Major-Second Beat-Rate Lab
        MasterSearchAnchor("tools:TargetSpaceGuardCard") {
        TargetSpaceGuardCard()
        }
        MasterSearchAnchor("tools:MajorSecondBeatRateCard") {
        MajorSecondBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6al. Phase 37 Fixed-Help Anchor Guard & Just-vs-12TET Major-Seventh Beat-Rate Lab
        MasterSearchAnchor("tools:FixedHelpAnchorCard") {
        FixedHelpAnchorCard()
        }
        MasterSearchAnchor("tools:MajorSeventhBeatRateCard") {
        MajorSeventhBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6am. Phase 38 Redundant-Entry Guard & Just-vs-12TET Minor-Seventh Beat-Rate Lab
        MasterSearchAnchor("tools:RedundantEntryGuardCard") {
        RedundantEntryGuardCard()
        }
        MasterSearchAnchor("tools:MinorSeventhBeatRateCard") {
        MinorSeventhBeatRateCard(
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 6ao. First 50 of 400-Feature Roadmap (Features 305–354 -> 354/400)
        First50ExpansionStudioCards(
            onPlayChord = onPlayChord,
            onPlayScaleFormula = onPlayScaleFormula,
            selectedFeatureId = selectedFeatureId400,
            selectedFeatureNonce = selectedFeatureNonce400,
        )

        // 6ap. Final 46 of 400-Feature Roadmap (Features 355–400 -> 400/400 Milestone)
        Final46ExpansionStudioCards(
            selectedFeatureId = selectedFeatureId400,
            selectedFeatureNonce = selectedFeatureNonce400,
        )

        // 7. Zero-Permission Local Progress Backup & Safety Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:backup_safety", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Progress Backup & Safety",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "Local JSON", accent = CadencePrimary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Export or restore XP, streaks, milestones, and weak-spot history using Android's system file picker — zero cloud accounts or storage permissions.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Strict SHA-256 Check",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Reject modified or unsigned backups on import",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Switch(
                    checked = strictChecksumRequired,
                    onCheckedChange = { strictChecksumRequired = it },
                    modifier = Modifier.semantics { contentDescription = "Strict SHA-256 Check" },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CadenceOnPrimary,
                        checkedTrackColor = CadenceEmerald,
                        uncheckedThumbColor = CadenceOnSurfaceVariant,
                        uncheckedTrackColor = CadenceSurfaceFloating,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        if (exportLauncher != null) {
                            exportLauncher.launch("music-theory-master-backup.json")
                        } else {
                            backupError = false
                            backupStatus = "System file picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text(
                        text = "Export JSON",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (importLauncher != null) {
                            importLauncher.launch(arrayOf("application/json", "text/plain"))
                        } else {
                            backupError = false
                            backupStatus = "System file picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = "Import JSON",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        encPassphrase = ""
                        encConfirmPassphrase = ""
                        encDialogError = null
                        encDialogMode = "export"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "Encrypted Export",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        encPassphrase = ""
                        encConfirmPassphrase = ""
                        encDialogError = null
                        encDialogMode = "import"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "Encrypted Import",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    showResetConfirmDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CadenceErrorVivid),
            ) {
                Text(
                    text = "Reset All Progress",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            backupStatus?.let { status ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (backupError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // 7b. Teacher Progress Report Export (SAF CSV / Summary + Share Sheet)
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:teacher_csv", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Teacher Progress Report",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "CSV • TXT • PDF", accent = CadenceSecondary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Generate a formula-safe spreadsheet (CSV), concise summary, or printable PDF Grade Certificate covering XP, Grade 1–8 exam bests, 12 units, and weak spots.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        if (reportCsvLauncher != null) {
                            reportCsvLauncher.launch("cadence-progress-report.csv")
                        } else {
                            reportError = false
                            reportStatus = "System file picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text(
                        text = "Save CSV",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (reportSummaryLauncher != null) {
                            reportSummaryLauncher.launch("cadence-progress-summary.txt")
                        } else {
                            reportError = false
                            reportStatus = "System file picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Save Summary",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (reportPdfLauncher != null) {
                            reportPdfLauncher.launch("cadence-grade-certificate.pdf")
                        } else {
                            reportError = false
                            reportStatus = "System PDF picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Save PDF",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val summary = ProgressReportExporter.exportMarkdownSummary(progress, LocalDate.now().toString())
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Solfecraft: Music Theory Progress Report")
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        val launched = runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Share Progress Summary"))
                        }.isSuccess
                        reportError = !launched
                        reportStatus = if (launched) {
                            "Opened system share sheet for text summary."
                        } else {
                            "Share sheet unavailable in current context."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            reportStatus?.let { status ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (reportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // 7c. Offline Privacy & Local Storage Self-Audit Card
        val auditReport = remember(progress) {
            val declared = runCatching {
                val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                }
                pkgInfo.requestedPermissions?.toList()
            }.getOrNull() ?: listOf("android.permission.POST_NOTIFICATIONS")
            OfflinePrivacyAuditEngine.buildAudit(progress, declared)
        }
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:privacy_audit", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Offline Privacy & Storage Audit",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Zero INTERNET / Mic / Location • AES-256-GCM + PBKDF2",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (auditReport.offlineVerified) "100% Offline Verified" else "Check Permissions",
                    accent = if (auditReport.offlineVerified) CadenceEmerald else CadenceErrorVivid,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "Perm Count" to "${auditReport.declaredPermissionsCount} (No Net)",
                    "Backup" to "~${auditReport.estimatedBackupKb} KB",
                    "Local Data" to "${auditReport.weakSpotsCount}W / ${auditReport.customDecksCount}D / ${auditReport.savedProgressionsCount}P",
                ).forEach { (title, valText) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                        Text(
                            text = valText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // 7d. Printable Staff Manuscript & Quiz Worksheet PDF Generator
        MasterSearchAnchor("tools:PrintableWorksheetCard") {
        PrintableWorksheetCard(progress = progress)
        }

        // 7d-2. Offline 16-Bit .WAV Audio Bounce Export
        MasterSearchAnchor("tools:WavBounceExportCard") {
        WavBounceExportCard(
            selectedVoice = selectedVoice,
            concertA4Hz = concertA4Hz,
            onPlayProgression = onPlayCadence,
            onPlayFrequencies = onPlayFrequencies,
        )
        }

        // 7e. Multi-Profile Local Studio Switcher
        MasterSearchAnchor("tools:StudioProfilesCard") {
        StudioProfilesCard(
            profiles = studioProfiles,
            onCreateStudioProfile = onCreateStudioProfile,
            onSwitchStudioProfile = onSwitchStudioProfile,
            onDeleteStudioProfile = { profileId ->
                if (studioPinStatus.isEnabled) {
                    pinGateEntry = ""
                    pinGateError = null
                    pendingPinChallenge = "delete_profile:$profileId"
                } else {
                    onDeleteStudioProfile(profileId)
                }
            },
        )
        }

        // 7f. Studio PIN Lock & Tamper-Evident Audit Log
        MasterSearchAnchor("tools:StudioPinAuditCard") {
        StudioPinAuditCard(
            pinStatus = studioPinStatus,
            auditSnapshot = securityAudit,
            onEnableStudioPin = onEnableStudioPin,
            onVerifyStudioPin = onVerifyStudioPin,
            onDisableStudioPin = onDisableStudioPin,
        )
        }

        // 7g. Offline HMAC-SHA256 Signed Practice Certificates
        MasterSearchAnchor("tools:SignedCertificateCard") {
        SignedCertificateCard(
            progress = progress,
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7h. Local Studio Integrity Fingerprint & PIN-Gated Selective Sanitization Vault
        MasterSearchAnchor("tools:StudioIntegrityVaultCard") {
        StudioIntegrityVaultCard(
            progress = progress,
            pinStatus = studioPinStatus,
            auditSnapshot = securityAudit,
            sanitizeStatus = vaultSanitizeStatus,
            onRequestSanitize = { target ->
                if (studioPinStatus.isEnabled) {
                    pinGateEntry = ""
                    pinGateError = null
                    pendingPinChallenge = target.id
                } else {
                    when (target) {
                        SanitizationTarget.WeakSpots -> onClearWeakSpots()
                        SanitizationTarget.MockExams -> onClearMockExamScores()
                        SanitizationTarget.CustomDecks -> onClearCustomDecks()
                    }
                    vaultSanitizeStatus = "${target.label} completed."
                }
            },
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7i. Offline Checksummed Recovery Phrase & Dry-Run .mtmenc Verifier
        MasterSearchAnchor("tools:BackupRecoveryVaultCard") {
        BackupRecoveryVaultCard(
            progress = progress,
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7j. Offline .mtmenc Passphrase Rotation & Entropy Workbench
        MasterSearchAnchor("tools:BackupRotationWorkbenchCard") {
        BackupRotationWorkbenchCard(
            progress = progress,
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7k. Offline Zero-Knowledge Encrypted Backup Diff & PII Gate
        MasterSearchAnchor("tools:BackupDiffPiiGateCard") {
        BackupDiffPiiGateCard(
            progress = progress,
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7l. Offline Cryptographic Score & Study-Deck Attestation Signer
        MasterSearchAnchor("tools:ScoreAttestationSignerCard") {
        ScoreAttestationSignerCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7m. Offline Shamir GF(256) Threshold Recovery Share Splitter
        MasterSearchAnchor("tools:ShamirShareVaultCard") {
        ShamirShareVaultCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7n. Offline Zero-Knowledge Encrypted Study-Deck Packet Sealer
        MasterSearchAnchor("tools:StudyDeckPacketSealerCard") {
        StudyDeckPacketSealerCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7o. Offline Cryptographic Audit-Log Hash Chain Verifier
        MasterSearchAnchor("tools:AuditHashChainCard") {
        AuditHashChainCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7p. Offline Score & Export Metadata PII Scrubber (MTM_CLEAN_V1)
        MasterSearchAnchor("tools:ScoreExportSanitizerCard") {
        ScoreExportSanitizerCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7q. Offline Cryptographic Bundle Manifest & Merkle-Tree Verifier (MTM_MERKLE_V1)
        MasterSearchAnchor("tools:BundleMerkleVerifierCard") {
        BundleMerkleVerifierCard(
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 7r. Cross-Platform Compatibility & Universal Snippet Vault Hub (MTM_SNIPPET_VAULT_V1)
        MasterSearchAnchor("tools:CrossPlatformCompatibilityCard") {
        CrossPlatformCompatibilityCard(
            selectedThemeMode = selectedThemeMode,
            onSelectThemeMode = onSelectThemeMode,
            onRecordAuditEvent = onRecordAuditEvent,
        )
        }

        // 8. About, Privacy Policy & Open-Source Font Licenses Card
        CadenceCard(
            modifier = Modifier.masterSearchAnchor("tools:about_licenses", anchorRegistry),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "About, Privacy & Licenses",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "Offline First", accent = CadenceEmerald)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Solfecraft: Music Theory runs 100% locally on your device. No analytics, tracking SDKs, accounts, microphone, Bluetooth, external links, or network permissions are used.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    showPrivacyPolicyDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = "View Offline Privacy Policy",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Typography Licenses (SIL OFL 1.1): Inter, JetBrains Mono, and Plus Jakarta Sans.",
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOutline,
            )
        }

        if (showPrivacyPolicyDialog) {
            AlertDialog(
                onDismissRequest = { showPrivacyPolicyDialog = false },
                containerColor = CadenceCardSurface,
                titleContentColor = CadenceOnSurface,
                textContentColor = CadenceOnSurfaceVariant,
                title = {
                    Text(
                        text = "Zero-PII Offline Privacy Policy",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                },
                text = {
                    val storeUrl = BuildConfig.STORE_PRIVACY_POLICY_URL
                    val policyBody = buildString {
                        appendLine("Solfecraft: Music Theory (Baseline: 5 Dec 2026) operates 100% offline on your device.")
                        appendLine()
                        appendLine("• Zero Data Collected or Shared: No accounts, telemetry, advertising SDKs, internet, microphone, Bluetooth, or camera permissions.")
                        appendLine("• AU Privacy Act (APP 1.7–1.9 ADM) & EU AI Act Art. 50: Zero personal data is used in automated decisions; all music engines run deterministically on-device.")
                        appendLine("• Families & Child Safety (COPPA / Play Families): Zero behavioral ads, zero IAP, zero ungated external links, and WHO 75 dBA safe-listening caps.")
                        appendLine("• Local Control & Statutory Rights: Clear local storage or uninstall to erase all on-device progress immediately. Nothing limits non-excludable guarantees under the Australian Consumer Law.")
                        if (storeUrl.isNotBlank()) {
                            appendLine()
                            append("Official Store Policy Reference: ")
                            append(storeUrl)
                        }
                    }
                    Text(
                        text = policyBody,
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showPrivacyPolicyDialog = false }) {
                        Text("Close", color = CadenceSecondary, fontWeight = FontWeight.Bold)
                    }
                },
            )
        }

        if (showResetConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showResetConfirmDialog = false },
                containerColor = CadenceCardSurface,
                titleContentColor = CadenceOnSurface,
                textContentColor = CadenceOnSurfaceVariant,
                title = {
                    Text(
                        text = "Reset All Local Progress?",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                },
                text = {
                    Text(
                        text = "This clears XP, streaks, rhythm milestones, learner name, and weak-spot stats from this device. Export JSON first if you want a backup.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (studioPinStatus.isEnabled) {
                                showResetConfirmDialog = false
                                pinGateEntry = ""
                                pinGateError = null
                                pendingPinChallenge = "reset_all"
                            } else {
                                haptics.reject()
                                onResetAllProgress()
                                backupError = false
                                backupStatus = "All local progress reset to default baseline."
                                showResetConfirmDialog = false
                            }
                        },
                    ) {
                        Text("Confirm Reset", color = CadenceErrorVivid, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirmDialog = false }) {
                        Text("Cancel", color = CadenceOnSurfaceVariant)
                    }
                },
            )
        }

        val activeEncMode = encDialogMode
        if (activeEncMode != null) {
            AlertDialog(
                onDismissRequest = {
                    encPassphrase = ""
                    encConfirmPassphrase = ""
                    encDialogError = null
                    encDialogMode = null
                },
                containerColor = CadenceCardSurface,
                titleContentColor = CadenceOnSurface,
                textContentColor = CadenceOnSurfaceVariant,
                title = {
                    Text(
                        text = if (activeEncMode == "export") {
                            "Encrypt Backup (AES-256-GCM)"
                        } else {
                            "Decrypt Encrypted Backup"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Passphrases never leave this device (min 8 characters, PBKDF2-HMAC-SHA256 120k iterations).",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = encPassphrase,
                            onValueChange = {
                                encPassphrase = it.take(EncryptedBackupCodec.MAX_PASSPHRASE_LENGTH)
                                encDialogError = null
                            },
                            label = { Text("Passphrase") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (activeEncMode == "export") {
                            OutlinedTextField(
                                value = encConfirmPassphrase,
                                onValueChange = {
                                    encConfirmPassphrase = it.take(EncryptedBackupCodec.MAX_PASSPHRASE_LENGTH)
                                    encDialogError = null
                                },
                                label = { Text("Confirm Passphrase") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        encDialogError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = CadenceErrorVivid,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            when {
                                encPassphrase.length < EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH -> {
                                    encDialogError = "Use at least ${EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH} characters."
                                }
                                activeEncMode == "export" && encPassphrase != encConfirmPassphrase -> {
                                    encDialogError = "Passphrases do not match."
                                }
                                else -> {
                                    pendingEncPassphrase = encPassphrase
                                    encPassphrase = ""
                                    encConfirmPassphrase = ""
                                    encDialogError = null
                                    encDialogMode = null
                                    if (activeEncMode == "export") {
                                        if (encExportLauncher != null) {
                                            encExportLauncher.launch("music-theory-master-backup.mtmenc")
                                        } else {
                                            pendingEncPassphrase = ""
                                            backupError = false
                                            backupStatus = "Encrypted picker unavailable in test preview."
                                        }
                                    } else {
                                        if (encImportLauncher != null) {
                                            encImportLauncher.launch(arrayOf("application/octet-stream", "application/json", "*/*"))
                                        } else {
                                            pendingEncPassphrase = ""
                                            backupError = false
                                            backupStatus = "Encrypted picker unavailable in test preview."
                                        }
                                    }
                                }
                            }
                        },
                    ) {
                        Text(
                            text = if (activeEncMode == "export") "Choose File" else "Decrypt & Import",
                            color = CadencePrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            encPassphrase = ""
                            encConfirmPassphrase = ""
                            encDialogError = null
                            encDialogMode = null
                        },
                    ) {
                        Text("Cancel", color = CadenceOnSurfaceVariant)
                    }
                },
            )
        }

        val activePinChallenge = pendingPinChallenge
        if (activePinChallenge != null) {
            val isResetChallenge = activePinChallenge == "reset_all"
            val sanitizeTarget = SanitizationTarget.entries.firstOrNull { it.id == activePinChallenge }
            AlertDialog(
                onDismissRequest = {
                    pinGateEntry = ""
                    pinGateError = null
                    pendingPinChallenge = null
                },
                containerColor = CadenceCardSurface,
                titleContentColor = CadenceOnSurface,
                textContentColor = CadenceOnSurfaceVariant,
                title = {
                    Text(
                        text = when {
                            isResetChallenge -> "Studio PIN Required for Reset"
                            sanitizeTarget != null -> "Studio PIN Required — ${sanitizeTarget.label}"
                            else -> "Studio PIN Required to Delete Profile"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when {
                                isResetChallenge ->
                                    "Enter your ${StudioSecurityLockEngine.MIN_PIN_LEN}–${StudioSecurityLockEngine.MAX_PIN_LEN} digit studio PIN to authorize resetting all local progress."
                                sanitizeTarget != null ->
                                    "Enter your ${StudioSecurityLockEngine.MIN_PIN_LEN}–${StudioSecurityLockEngine.MAX_PIN_LEN} digit studio PIN. ${sanitizeTarget.detail}"
                                else ->
                                    "Enter your ${StudioSecurityLockEngine.MIN_PIN_LEN}–${StudioSecurityLockEngine.MAX_PIN_LEN} digit studio PIN to delete this studio profile."
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = pinGateEntry,
                            onValueChange = { raw ->
                                pinGateEntry = raw.filter { it in '0'..'9' }.take(StudioSecurityLockEngine.MAX_PIN_LEN)
                                pinGateError = null
                            },
                            label = { Text("Studio PIN") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        pinGateError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = CadenceErrorVivid,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val attempt = pinGateEntry
                            pinGateEntry = ""
                            coroutineScope.launch {
                                when (val outcome = onVerifyStudioPin(attempt)) {
                                    PinVerifyOutcome.Success -> {
                                        pinGateError = null
                                        pendingPinChallenge = null
                                        haptics.reject()
                                        when {
                                            isResetChallenge -> {
                                                onResetAllProgress()
                                                backupError = false
                                                backupStatus = "PIN verified. All local progress reset to default baseline."
                                            }
                                            sanitizeTarget != null -> {
                                                when (sanitizeTarget) {
                                                    SanitizationTarget.WeakSpots -> onClearWeakSpots()
                                                    SanitizationTarget.MockExams -> onClearMockExamScores()
                                                    SanitizationTarget.CustomDecks -> onClearCustomDecks()
                                                }
                                                vaultSanitizeStatus = "PIN verified. ${sanitizeTarget.label} completed."
                                            }
                                            else -> {
                                                val targetProfileId = activePinChallenge.removePrefix("delete_profile:")
                                                if (targetProfileId.isNotEmpty()) {
                                                    onDeleteStudioProfile(targetProfileId)
                                                }
                                            }
                                        }
                                    }
                                    is PinVerifyOutcome.WrongPin -> {
                                        haptics.reject()
                                        pinGateError = if (outcome.lockoutSeconds > 0) {
                                            "Incorrect PIN. Locked for ${outcome.lockoutSeconds}s."
                                        } else {
                                            "Incorrect PIN. ${outcome.remainingBeforeLockout} attempt(s) left before lockout."
                                        }
                                    }
                                    is PinVerifyOutcome.LockedOut -> {
                                        haptics.reject()
                                        pinGateError = "Too many failed attempts. Try again in ${outcome.secondsRemaining}s."
                                    }
                                    is PinVerifyOutcome.InvalidFormat -> {
                                        pinGateError = outcome.reason
                                    }
                                }
                            }
                        },
                    ) {
                        Text(
                            text = when {
                                isResetChallenge -> "Unlock & Reset"
                                sanitizeTarget != null -> "Unlock & Clear"
                                else -> "Unlock & Delete"
                            },
                            color = CadenceErrorVivid,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            pinGateEntry = ""
                            pinGateError = null
                            pendingPinChallenge = null
                        },
                    ) {
                        Text("Cancel", color = CadenceOnSurfaceVariant)
                    }
                },
            )
        }
    }
    }
}

@Composable
private fun SmallStepButton(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
    }
}

@Composable
private fun DiatonicChordTile(
    chord: DiatonicChord,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
) {
    val accent = chord.accent.toCadenceColor()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) accent.copy(alpha = 0.16f) else CadenceSurfaceFloating.copy(alpha = 0.72f))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) accent else CadenceCardBorder,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (horizontal) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(text = chord.roman, style = MaterialTheme.typography.labelSmall, color = CadenceOutline)
                Text(
                    text = chord.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
        } else {
            Text(text = chord.roman, style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = chord.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = chord.functionLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (horizontal) CadenceOutline else accent.copy(alpha = 0.85f),
            maxLines = 1,
        )
    }
}

@Composable
private fun ScaleFormulaCard(
    item: ScaleFormulaItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val accent = item.tagAccentType.toCadenceColor()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isPlaying) accent.copy(alpha = 0.10f) else CadenceSurfaceFloating.copy(alpha = 0.65f))
            .border(
                width = if (isPlaying) 1.5.dp else 1.dp,
                color = if (isPlaying) accent else CadenceCardBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = CadenceOnSurface,
                )
            }
            CadenceTagChip(text = item.tag, accent = accent)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceCanvasBase)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.pattern,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.degrees,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = CadenceOnSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    accent: Color,
    toggleContentDescription: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceRecessed)
            .border(
                1.dp,
                if (checked) accent.copy(alpha = 0.28f) else CadenceCardBorder,
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (checked) accent.copy(alpha = 0.16f) else CadenceSurfaceFloating),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) accent else CadenceOnSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics { contentDescription = toggleContentDescription },
            colors = SwitchDefaults.colors(
                checkedThumbColor = CadenceOnPrimary,
                checkedTrackColor = accent,
                uncheckedThumbColor = CadenceOnSurfaceVariant,
                uncheckedTrackColor = CadenceSurfaceFloating,
                uncheckedBorderColor = CadenceCardBorder,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1650)
@Composable
fun ToolsScreenPreview() {
    MusicTheoryMasterTheme {
        ToolsScreen()
    }
}
