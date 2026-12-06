package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.AcousticBeatFrequencyForkEngine
import au.curatedtech.musictheorymaster.model.CourseBlogAccessibilityAuditEngine
import au.curatedtech.musictheorymaster.model.FlashSafeBeatCueCaptionEngine
import au.curatedtech.musictheorymaster.model.FreeTierPracticePlanDiffEngine
import au.curatedtech.musictheorymaster.model.LyricIpaDictionCoachEngine
import au.curatedtech.musictheorymaster.model.MultiWindowKeyboardFocusTesterEngine
import au.curatedtech.musictheorymaster.model.OrchestrationRangeCollisionEngine
import au.curatedtech.musictheorymaster.model.PrintableRhythmPieDialEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LyricIpaDictionCoachCard(
    modifier: Modifier = Modifier,
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    val pieces = remember { listOf("twinkle_fr_1761", "ode_de_1824", "caro_it_1783") }
    var pieceIdx by remember { mutableIntStateOf(0) }
    val plan = remember(pieceIdx) { LyricIpaDictionCoachEngine.buildDictionPlan(pieces[pieceIdx]) }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("PUBLIC-DOMAIN VOCAL DICTION • IPA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Lyric Syllabification & IPA Coach", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = plan.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("${plan.title} (${plan.languageCode.uppercase()} • PD <= 1850)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text(plan.syllables.joinToString("  •  ") { "${it.syllable} ${it.ipa} (${it.solfege})" }, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = CadenceOnSurface)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    onPlayEarSequence(plan.syllables.map { listOf(it.midiNote) }, 500)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Play Diction Phrase", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    pieceIdx = (pieceIdx + 1) % pieces.size
                },
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Next Language", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun FlashSafeBeatCueCaptionCard(
    modifier: Modifier = Modifier,
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null
    val plan = remember { FlashSafeBeatCueCaptionEngine.buildBeatCaptionPlan() }
    var statusText by remember { mutableStateOf("WCAG 2.2 SC 2.3.1 <= 3 Hz flash-safe • -14 LUFS • Kids-safe .srt/.vtt") }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/vtt")) { uri ->
            if (uri != null) {
                scope.launch {
                    statusText = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(plan.vttContent.toByteArray(Charsets.UTF_8)) }
                            "Exported Flash-Safe Beat Captions (.vtt)"
                        }.getOrElse { it.message ?: "Export failed" }
                    }
                }
            }
        }
    } else null

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("WCAG 2.2 FLASH-SAFE • CREATOR CAPTIONS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Flash-Safe Beat Cue & .srt/.vtt Sync", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = plan.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("${plan.bpm} BPM (${plan.flashRateHz} Hz <= 3.0 Hz) • ${plan.loudnessLufs} LUFS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text(statusText, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = CadenceOnSurface)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    onPlayEarSequence(listOf(listOf(60, 64, 67), listOf(67, 71, 74), listOf(60, 64, 67)), 500)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preview 2 Hz Cue", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(onClick = { haptics.keyTap(); exportLauncher?.launch("solfecraft_beat_cues.vtt") }, shape = RoundedCornerShape(10.dp)) {
                Text("Export .vtt", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun OrchestrationRangeCollisionCard(
    modifier: Modifier = Modifier,
    onPlayCadence: (List<List<Int>>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    val report = remember { OrchestrationRangeCollisionEngine.evaluateVoicing() }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("HELMHOLTZ ACOUSTICS • ENSEMBLE RANGES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Orchestration Range-Collision Checker", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = report.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Crossings: ${report.voiceCrossingCount} • Low-Interval Limit OK: ${report.lowIntervalLimitOk} • Out of Comfort: ${report.outOfComfortCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text(report.nonMedicalNote, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = CadenceOnSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                onPlayCadence(listOf(report.parts.map { it.midiNote }))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Audition 4-Part Voicing", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun CourseBlogAccessibilityAuditCard(
    modifier: Modifier = Modifier,
    onPlayCadence: (List<List<Int>>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    val report = remember { CourseBlogAccessibilityAuditEngine.auditHtml() }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("WCAG 2.2 AA • BLOG & COURSE AUDITOR", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Course & Blog Accessibility Auditor", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = report.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Contrast: ${report.contrastRatio}:1 • TFAT: ${report.tfatBufferPx}px • Alt Text: ${report.hasValidAltText} • APA 7 Note: ${report.apa7NoteCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text("Zero scripts • Neutral HTTPS default • 0 duplicate Reference: lines", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = CadenceOnSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                onPlayCadence(listOf(listOf(60, 64, 67), listOf(65, 69, 72), listOf(60, 64, 67)))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Verify WCAG 2.2 AA Post", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun FreeTierPracticePlanDiffCard(
    modifier: Modifier = Modifier,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    val report = remember { FreeTierPracticePlanDiffEngine.verifyAndSealPlan() }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("FREE-TIER AI GUARD • APP 1.7-1.9 ADM", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Zero-PII Practice-Plan Diff Verifier", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = report.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("${report.days.size}-Day Plan • Hallucinations: ${report.hallucinationCount} • PII Redacted: ${report.redactedPiiCount}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text("RFC-6962 Root: ${report.merkleRootHex.take(16)}… • Deterministic offline verifier", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = CadenceOnSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                onPlayAudioSequence(listOf(listOf(60, 67), listOf(60, 64, 67)), 420)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Verify & Audition 5-Day Plan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun PrintableRhythmPieDialCard(
    modifier: Modifier = Modifier,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null
    val kit = remember { PrintableRhythmPieDialEngine.buildA4RhythmPieKit() }
    var statusText by remember { mutableStateOf("Ink-saving A4 (595x842 pt) #FFFFFF • 5 fractions • 3:2 polyrhythm dial") }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/svg+xml")) { uri ->
            if (uri != null) {
                scope.launch {
                    statusText = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(kit.svgContent.toByteArray(Charsets.UTF_8)) }
                            "Exported A4 Rhythm-Fraction Pie & Dial (.svg)"
                        }.getOrElse { it.message ?: "Export failed" }
                    }
                }
            }
        }
    } else null

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("SCREEN-FREE A4 CRAFT • RFC-6962 SEALED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Printable A4 Rhythm-Fraction Pie & Dial", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = kit.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(statusText, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = CadenceOnSurface)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    onPlayAudioSequence(listOf(listOf(60), listOf(67), listOf(64), listOf(72)), 300)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Play 3:2 Pulse", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(onClick = { haptics.keyTap(); exportLauncher?.launch("solfecraft_rhythm_pie_a4.svg") }, shape = RoundedCornerShape(10.dp)) {
                Text("Export A4 .svg", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun MultiWindowKeyboardFocusTesterCard(
    modifier: Modifier = Modifier,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    val report = remember { MultiWindowKeyboardFocusTesterEngine.evaluateFocusOrder() }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("WCAG 2.2 SC 2.4.11 • MULTI-WINDOW KEYBOARD", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Keyboard Focus-Order & Window Tester", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = report.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(report.bindings.joinToString(" • ") { "${it.keyCombo}: ${it.actionLabel}" }, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = CadenceOnSurface)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                onPlayFrequencies(listOf(261.63, 329.63, 392.00), false)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Test Focus & Audition", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun AcousticBeatFrequencyForkCard(
    modifier: Modifier = Modifier,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    var pureMode by remember { mutableStateOf(true) }
    val comp = remember(pureMode) { AcousticBeatFrequencyForkEngine.evaluateIntervalBeat(comparePureAgainstSelf = pureMode) }

    CadenceCard(modifier = modifier, borderColor = CadencePrimary.copy(alpha = 0.28f)) {
        Text("ZERO-MIC WAVE PHYSICS • |f1 - f2|", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        Text("Acoustic Beat-Frequency Tuning Fork", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = comp.parityToken, accent = CadenceEmerald)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CadenceSurfaceRecessed).border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("A4=${comp.referenceA4Hz.toInt()} Hz • ${comp.intervalLabel} Just=${"%.2f".format(comp.justRatioFreqHz)} Hz vs 12-TET=${"%.2f".format(comp.equalTempFreqHz)} Hz", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text("Acoustic Beat Rate: ${"%.1f".format(comp.beatFrequencyHz)} Hz • Zero microphone permissions", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = CadenceOnSurface)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    val upper = if (pureMode) comp.justRatioFreqHz else comp.equalTempFreqHz
                    onPlayFrequencies(listOf(comp.referenceA4Hz, upper), false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Play Reference Dyad", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(onClick = { haptics.keyTap(); pureMode = !pureMode }, shape = RoundedCornerShape(10.dp)) {
                Text(if (pureMode) "Compare 12-TET" else "Pure Just", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
