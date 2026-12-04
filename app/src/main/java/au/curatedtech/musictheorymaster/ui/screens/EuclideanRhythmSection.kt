package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.EuclideanPreset
import au.curatedtech.musictheorymaster.model.EuclideanRhythmEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EuclideanRhythmSection(
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(EuclideanPreset.Tresillo) }
    var pulses by remember(selectedPreset) { mutableIntStateOf(selectedPreset.pulses) }
    var steps by remember(selectedPreset) { mutableIntStateOf(selectedPreset.steps) }
    var rotation by remember(selectedPreset) { mutableIntStateOf(selectedPreset.rotation) }
    var innerEnabled by remember { mutableStateOf(true) }
    var innerPulses by remember(selectedPreset) { mutableIntStateOf(selectedPreset.innerPulses) }
    var bpm by remember(selectedPreset) { mutableIntStateOf(selectedPreset.defaultBpm) }

    val outerPattern = remember(pulses, steps, rotation) {
        EuclideanRhythmEngine.bjorklund(pulses, steps, rotation)
    }
    val innerPattern = remember(innerEnabled, innerPulses, steps) {
        if (innerEnabled) EuclideanRhythmEngine.bjorklund(innerPulses, steps, 0) else null
    }

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedQuizOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = EuclideanRhythmEngine.quizQuestions[quizIdx % EuclideanRhythmEngine.quizQuestions.size]

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val outSnap = outerPattern
                val inSnap = innerPattern
                val bpmSnap = bpm
                val lblSnap = "E_${pulses}_${steps}_r$rotation"
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = EuclideanRhythmEngine.exportMidi(outSnap, inSnap, bpmSnap, lblSnap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) {
                        "Exported Euclidean $lblSnap .mid (${res.getOrThrow()} B)."
                    } else {
                        res.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EUCLIDEAN RHYTHM & BJORKLUND POLYGON STUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CadenceEmerald,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "E($pulses, $steps, r=$rotation) • $bpm BPM",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (innerEnabled) "Dual Ring" else "Single Ring",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = selectedPreset.originNote, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EuclideanPreset.entries.forEach { preset ->
                    val sel = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedPreset = preset
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                            color = if (sel) CadencePrimary else CadenceOnSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Parameter steppers
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EuclideanStepperBox(
                    title = "Pulses k",
                    valueText = "$pulses",
                    accent = CadenceAmberGold,
                    onDec = { haptics.keyTap(); pulses = (pulses - 1).coerceIn(1, steps) },
                    onInc = { haptics.keyTap(); pulses = (pulses + 1).coerceIn(1, steps) },
                    modifier = Modifier.weight(1f),
                )
                EuclideanStepperBox(
                    title = "Steps n",
                    valueText = "$steps",
                    accent = CadenceSecondary,
                    onDec = {
                        haptics.keyTap()
                        val nextN = (steps - 1).coerceIn(EuclideanRhythmEngine.MIN_STEPS, EuclideanRhythmEngine.MAX_STEPS)
                        steps = nextN
                        pulses = pulses.coerceAtMost(nextN)
                        innerPulses = innerPulses.coerceAtMost(nextN)
                        rotation = rotation.coerceIn(0, nextN - 1)
                    },
                    onInc = {
                        haptics.keyTap()
                        val nextN = (steps + 1).coerceIn(EuclideanRhythmEngine.MIN_STEPS, EuclideanRhythmEngine.MAX_STEPS)
                        steps = nextN
                    },
                    modifier = Modifier.weight(1f),
                )
                EuclideanStepperBox(
                    title = "Rotate r",
                    valueText = "$rotation",
                    accent = CadenceEmerald,
                    onDec = { haptics.keyTap(); rotation = (rotation - 1).coerceAtLeast(0) },
                    onInc = { haptics.keyTap(); rotation = (rotation + 1).coerceAtMost(steps - 1) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (innerEnabled) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (innerEnabled) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            innerEnabled = !innerEnabled
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (innerEnabled) "Inner Ring E($innerPulses, $steps)" else "Dual Ring: Off",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (innerEnabled) CadenceSecondary else CadenceOnSurfaceVariant,
                    )
                }
                EuclideanStepperBox(
                    title = "BPM",
                    valueText = "$bpm",
                    accent = CadencePrimary,
                    onDec = { haptics.keyTap(); bpm = (bpm - 10).coerceIn(EuclideanRhythmEngine.MIN_BPM, EuclideanRhythmEngine.MAX_BPM) },
                    onInc = { haptics.keyTap(); bpm = (bpm + 10).coerceIn(EuclideanRhythmEngine.MIN_BPM, EuclideanRhythmEngine.MAX_BPM) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Concentric Bjorklund Beat Polygon Canvas
            val ringBorder = CadenceCardBorder
            val outerCol = CadenceAmberGold
            val innerCol = CadenceSecondary
            val mutedCol = CadenceSurfaceFloating
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, ringBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(124.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.43f
                        val innerR = size.minDimension * 0.25f

                        drawCircle(color = ringBorder, radius = outerR, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                        if (innerPattern != null) {
                            drawCircle(color = ringBorder, radius = innerR, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                        }

                        val outerPts = mutableListOf<Offset>()
                        outerPattern.forEachIndexed { idx, hit ->
                            val angle = -PI / 2.0 + (2.0 * PI * idx / outerPattern.size)
                            val pt = Offset(cx + (outerR * cos(angle)).toFloat(), cy + (outerR * sin(angle)).toFloat())
                            if (hit) outerPts.add(pt)
                        }
                        if (outerPts.size >= 2) {
                            val path = Path().apply {
                                moveTo(outerPts.first().x, outerPts.first().y)
                                outerPts.drop(1).forEach { lineTo(it.x, it.y) }
                                close()
                            }
                            drawPath(path = path, color = outerCol.copy(alpha = 0.65f), style = Stroke(2.2.dp.toPx()))
                        }
                        outerPattern.forEachIndexed { idx, hit ->
                            val angle = -PI / 2.0 + (2.0 * PI * idx / outerPattern.size)
                            val pt = Offset(cx + (outerR * cos(angle)).toFloat(), cy + (outerR * sin(angle)).toFloat())
                            drawCircle(color = if (hit) outerCol else mutedCol, radius = if (hit) 5.dp.toPx() else 2.8.dp.toPx(), center = pt)
                        }

                        if (innerPattern != null) {
                            val inPts = mutableListOf<Offset>()
                            innerPattern.forEachIndexed { idx, hit ->
                                val angle = -PI / 2.0 + (2.0 * PI * idx / innerPattern.size)
                                val pt = Offset(cx + (innerR * cos(angle)).toFloat(), cy + (innerR * sin(angle)).toFloat())
                                if (hit) inPts.add(pt)
                            }
                            if (inPts.size >= 2) {
                                val inPath = Path().apply {
                                    moveTo(inPts.first().x, inPts.first().y)
                                    inPts.drop(1).forEach { lineTo(it.x, it.y) }
                                    close()
                                }
                                drawPath(path = inPath, color = innerCol.copy(alpha = 0.65f), style = Stroke(1.8.dp.toPx()))
                            }
                            innerPattern.forEachIndexed { idx, hit ->
                                val angle = -PI / 2.0 + (2.0 * PI * idx / innerPattern.size)
                                val pt = Offset(cx + (innerR * cos(angle)).toFloat(), cy + (innerR * sin(angle)).toFloat())
                                drawCircle(color = if (hit) innerCol else mutedCol, radius = if (hit) 4.dp.toPx() else 2.2.dp.toPx(), center = pt)
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Outer Pulse Sequence:", style = MaterialTheme.typography.labelSmall, color = CadenceAmberGold)
                        Text(
                            text = EuclideanRhythmEngine.stepNotation(outerPattern),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        if (innerPattern != null) {
                            Text("Inner Anchor Ring:", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
                            Text(
                                text = EuclideanRhythmEngine.stepNotation(innerPattern),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayExpressiveDemo(
                        EuclideanRhythmEngine.toExpressiveEvents(outerPattern, innerPattern, bpm, cycles = 2),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hear Polygon", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    midiLauncher?.launch("euclidean_${pulses}_${steps}.mid")
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Euclidean .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }

            if (exportStatus != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exportStatus!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Euclidean Rhythm Drill", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val pat = EuclideanRhythmEngine.bjorklund(activeQuiz.preset.pulses, activeQuiz.preset.steps, activeQuiz.preset.rotation)
                        onPlayExpressiveDemo(EuclideanRhythmEngine.toExpressiveEvents(pat, null, activeQuiz.preset.defaultBpm, cycles = 2))
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text("Hear Clave", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))

            activeQuiz.options.forEachIndexed { idx, opt ->
                val isPicked = selectedQuizOpt == idx
                val isRight = idx == activeQuiz.correctIndex
                val borderCol = when {
                    quizVerified == null && isPicked -> CadencePrimary
                    quizVerified != null && isRight -> CadenceEmerald
                    quizVerified != null && isPicked && !isRight -> CadenceErrorVivid
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                        .clickable(enabled = quizVerified == null) {
                            haptics.keyTap()
                            selectedQuizOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            quizVerified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }

            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Next Euclidean Question", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
                }
            }
        }
    }
}

@Composable
private fun EuclideanStepperBox(
    title: String,
    valueText: String,
    accent: androidx.compose.ui.graphics.Color,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "−",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(CadenceSurfaceFloating)
                .clickable(onClick = onDec)
                .padding(horizontal = 7.dp, vertical = 3.dp),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CadenceOnSurfaceVariant)
            Text(text = valueText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
        }
        Text(
            text = "+",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(CadenceSurfaceFloating)
                .clickable(onClick = onInc)
                .padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}
