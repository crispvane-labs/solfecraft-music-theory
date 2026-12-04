package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CvdPreset
import au.curatedtech.musictheorymaster.model.NoteheadShape
import au.curatedtech.musictheorymaster.model.SensoryCalmAccessibilityEngine
import au.curatedtech.musictheorymaster.model.SensoryCalmProfile
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun SensoryCalmAccessibilityCard(
    modifier: Modifier = Modifier,
    selectedThemeMode: AppThemeMode = AppThemeMode.MidnightDark,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    var calmProfile by remember { mutableStateOf(SensoryCalmProfile(enabled = false)) }
    var selectedPreset by remember { mutableStateOf(CvdPreset.Protanopia) }

    val cvdSpecs = remember(selectedPreset) { SensoryCalmAccessibilityEngine.paletteForCvd(selectedPreset) }
    val stages = remember { SensoryCalmAccessibilityEngine.buildThreeMinuteCalmScaffold() }
    val gainMult = SensoryCalmAccessibilityEngine.envelopeGainMultiplier(calmProfile)
    val staveLineColor = CadenceStaveLine

    CadenceCard(
        modifier = modifier,
        borderColor = if (calmProfile.enabled) CadenceEmerald.copy(alpha = 0.45f) else CadencePrimary.copy(alpha = 0.25f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEURODIVERSITY & COLOR-VISION ACCESSIBILITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
                Text(
                    text = "Sensory Calm & CVD Dual-Coded Stave",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (calmProfile.enabled) "Calm On (${(gainMult * 100).toInt()}%)" else selectedPreset.label,
                accent = if (calmProfile.enabled) CadenceEmerald else CadenceSecondary,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sensory Calm Mode",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Untimed drills, muted error buzzers, 65% audio envelope, 3-minute calm session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = calmProfile.enabled,
                onCheckedChange = { checked ->
                    haptics.keyTap()
                    calmProfile = calmProfile.copy(enabled = checked)
                },
            )
        }

        if (calmProfile.enabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "3-Minute Micro-Session Scaffold (Zero Countdown)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceEmerald,
                )
                stages.forEach { st ->
                    Text(
                        text = "${st.stepNumber}. ${st.title} (${st.durationSeconds}s) — ${st.guidance}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "CVD Dual-Coded Pitch Shapes (${selectedPreset.label})",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CvdPreset.entries.forEach { preset ->
                val sel = preset == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val canvasSummary = "Dual-coded chromatic stave for ${selectedPreset.label} mapping 12 pitch classes to unique geometric notehead shapes."
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp)
                .semantics { contentDescription = canvasSummary },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    val lineGap = size.height / 6f
                    for (lineIdx in 1..5) {
                        val y = lineGap * lineIdx
                        drawLine(
                            color = staveLineColor.copy(alpha = 0.45f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.6f,
                        )
                    }
                    val stepX = size.width / 13f
                    cvdSpecs.forEachIndexed { idx, spec ->
                        val cx = stepX * (idx + 1)
                        val cy = size.height - ((idx % 5) + 1) * lineGap * 0.85f
                        val c = Color(spec.colorHex)
                        val r = 7.5f
                        when (spec.shape) {
                            NoteheadShape.Circle -> drawCircle(c, r, Offset(cx, cy))
                            NoteheadShape.Ring -> drawCircle(c, r, Offset(cx, cy), style = Stroke(width = 3f))
                            NoteheadShape.Square -> drawRect(c, Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
                            NoteheadShape.TriangleUp, NoteheadShape.Chevron -> {
                                val p = Path().apply {
                                    moveTo(cx, cy - r)
                                    lineTo(cx + r, cy + r)
                                    lineTo(cx - r, cy + r)
                                    close()
                                }
                                drawPath(p, c)
                            }
                            else -> {
                                val p = Path().apply {
                                    moveTo(cx, cy - r)
                                    lineTo(cx + r, cy)
                                    lineTo(cx, cy + r)
                                    lineTo(cx - r, cy)
                                    close()
                                }
                                drawPath(p, c)
                            }
                        }
                    }
                }
                Text(
                    text = cvdSpecs.take(6).joinToString("  ") { "${it.shapeSymbol} ${it.pitchInitial}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = cvdSpecs.drop(6).joinToString("  ") { "${it.shapeSymbol} ${it.pitchInitial}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val isPastel = selectedThemeMode == AppThemeMode.DyslexiaPastel
        Button(
            onClick = {
                haptics.keyTap()
                onSelectThemeMode(if (isPastel) AppThemeMode.MidnightDark else AppThemeMode.DyslexiaPastel)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = if (isPastel) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isPastel) "Dyslexia Pastel Active" else "Use Dyslexia Pastel",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}
