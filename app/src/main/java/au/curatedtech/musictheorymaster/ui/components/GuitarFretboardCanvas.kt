package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.FretMarker
import au.curatedtech.musictheorymaster.model.FretboardInstrument
import au.curatedtech.musictheorymaster.model.FretboardLabelMode
import au.curatedtech.musictheorymaster.model.GuitarFretboardMapper
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating

@Composable
fun GuitarFretboardCanvas(
    markers: List<FretMarker>,
    labelMode: FretboardLabelMode,
    lastTappedMidi: Int?,
    onPluckNote: (Int) -> Unit,
    modifier: Modifier = Modifier,
    instrument: FretboardInstrument = FretboardInstrument.Guitar6,
    capoFret: Int = 0,
) {
    val haptics = rememberCadenceHaptics()
    val markerLookup = markers.associateBy { it.stringIndex to it.fret }
    val fretCount = GuitarFretboardMapper.MAX_FRET
    val stringCount = instrument.openStringMidi.size.coerceAtLeast(1)
    val safeCapo = if (instrument.supportsCapo) capoFret.coerceIn(0, 11) else 0
    val openColWidth = 40.dp
    val fretColWidth = 52.dp
    val totalWidth = openColWidth + fretColWidth * fretCount
    val boardHeight = if (stringCount <= 4) 136.dp else 188.dp
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
        ) {
            Column(modifier = Modifier.width(totalWidth)) {
                // Fret number header
                Row(
                    modifier = Modifier
                        .width(totalWidth)
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = CadenceOnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(openColWidth),
                    )
                    for (fret in 1..fretCount) {
                        val isInlay = fret in GuitarFretboardMapper.inlayFrets
                        Text(
                            text = fret.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isInlay) FontWeight.ExtraBold else FontWeight.Medium,
                            ),
                            color = if (isInlay) CadenceSecondary else CadenceOutline,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(fretColWidth),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(totalWidth)
                        .height(boardHeight),
                ) {
                    // Canvas strings, nut, frets & fingerboard inlays
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val openPx = openColWidth.toPx()
                        val fretPx = fretColWidth.toPx()
                        val stringSpacing = size.height / stringCount.toFloat()

                        if (safeCapo > 0) {
                            val dimWidth = openPx + (safeCapo - 1) * fretPx
                            drawRect(
                                color = CadenceOutline.copy(alpha = 0.14f),
                                topLeft = Offset.Zero,
                                size = Size(dimWidth, size.height),
                            )
                            val capoX = openPx + (safeCapo - 1) * fretPx
                            drawLine(
                                color = CadenceAmberGold,
                                start = Offset(capoX, 3.dp.toPx()),
                                end = Offset(capoX, size.height - 3.dp.toPx()),
                                strokeWidth = 4.5.dp.toPx(),
                            )
                        }

                        // Nut bar separating open strings from fret 1
                        drawLine(
                            color = CadenceOnSurfaceVariant.copy(alpha = 0.75f),
                            start = Offset(openPx, 6.dp.toPx()),
                            end = Offset(openPx, size.height - 6.dp.toPx()),
                            strokeWidth = 3.5.dp.toPx(),
                        )

                        // Fret wires + inlay dots
                        for (fret in 1..fretCount) {
                            val wireX = openPx + fret * fretPx
                            drawLine(
                                color = CadenceCardBorder,
                                start = Offset(wireX, 6.dp.toPx()),
                                end = Offset(wireX, size.height - 6.dp.toPx()),
                                strokeWidth = 1.4.dp.toPx(),
                            )
                            if (fret in GuitarFretboardMapper.inlayFrets) {
                                val centerX = openPx + (fret - 0.5f) * fretPx
                                if (fret == 12) {
                                    drawCircle(
                                        color = CadenceOutline.copy(alpha = 0.35f),
                                        radius = 4.dp.toPx(),
                                        center = Offset(centerX, size.height * 0.28f),
                                    )
                                    drawCircle(
                                        color = CadenceOutline.copy(alpha = 0.35f),
                                        radius = 4.dp.toPx(),
                                        center = Offset(centerX, size.height * 0.72f),
                                    )
                                } else {
                                    drawCircle(
                                        color = CadenceOutline.copy(alpha = 0.35f),
                                        radius = 4.dp.toPx(),
                                        center = Offset(centerX, size.height * 0.5f),
                                    )
                                }
                            }
                        }

                        // Strings (thicker bass strings near bottom)
                        for (sIdx in 0 until stringCount) {
                            val sy = (sIdx + 0.5f) * stringSpacing
                            val strokeW = (1.1f + sIdx * 0.28f).dp.toPx()
                            drawLine(
                                color = CadenceOnSurfaceVariant.copy(alpha = 0.55f),
                                start = Offset(0f, sy),
                                end = Offset(size.width, sy),
                                strokeWidth = strokeW,
                            )
                        }
                    }

                    // Interactive String × Fret tap cells + markers
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (stringIdx in 0 until stringCount) {
                            Row(
                                modifier = Modifier
                                    .width(totalWidth)
                                    .weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (fret in 0..fretCount) {
                                    val cellWidth = if (fret == 0) openColWidth else fretColWidth
                                    val marker = markerLookup[stringIdx to fret]
                                    val cellMidi = marker?.midiNote
                                        ?: GuitarFretboardMapper.midiForStringAndFret(stringIdx, fret, instrument)
                                    val isPlucked = lastTappedMidi == cellMidi && marker != null
                                    val isBelowCapo = fret < safeCapo
                                    Box(
                                        modifier = Modifier
                                            .width(cellWidth)
                                            .height(30.dp)
                                            .semantics {
                                                contentDescription = "String ${stringIdx + 1} fret $fret"
                                            }
                                            .clickable(enabled = !isBelowCapo) {
                                                haptics.keyTap()
                                                onPluckNote(cellMidi)
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (marker != null) {
                                            val chipText = when (labelMode) {
                                                FretboardLabelMode.Notes -> marker.noteLabel
                                                FretboardLabelMode.Degrees -> marker.degreeLabel
                                            }
                                            val bg = when {
                                                isPlucked -> CadenceSecondary
                                                marker.isRoot -> CadenceAmberGold
                                                marker.isChordTone -> CadencePrimary
                                                else -> CadenceSurfaceFloating
                                            }
                                            val textColor = when {
                                                isPlucked || marker.isRoot || marker.isChordTone -> CadenceOnPrimary
                                                else -> CadenceSecondary
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(23.dp)
                                                    .clip(CircleShape)
                                                    .background(bg)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (marker.isRoot || marker.isChordTone || isPlucked) {
                                                            CadenceCardBorder
                                                        } else {
                                                            CadenceSecondary.copy(alpha = 0.55f)
                                                        },
                                                        shape = CircleShape,
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = chipText,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                    ),
                                                    color = textColor,
                                                    maxLines = 1,
                                                )
                                            }
                                        } else if (fret == 0) {
                                            Text(
                                                text = instrument.stringLabels.getOrNull(stringIdx).orEmpty(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = CadenceOutline.copy(alpha = if (isBelowCapo) 0.45f else 0.85f),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot("Root", CadenceAmberGold)
            LegendDot("Chord Tone", CadencePrimary)
            LegendDot("Scale Tone", CadenceSecondary)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Tap any fret to pluck • ↔ scroll 0–12",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = CadenceOutline,
            )
        }
    }
}

@Composable
private fun LegendDot(
    label: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = CadenceOnSurfaceVariant,
        )
    }
}
