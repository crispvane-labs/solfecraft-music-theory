package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLow
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Interactive 12-sector Circle of Fifths wheel displaying outer major keys,
 * inner relative minors, and a tappable luminous selection wedge.
 */
@Composable
fun CircleOfFifthsWheel(
    selectedIndex: Int,
    onSelectKey: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keys = MusicTheoryCatalog.circleKeys
    val textMeasurer = rememberTextMeasurer()
    val majorTextStyle = MaterialTheme.typography.labelLarge.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
    )
    val minorTextStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
    )
    val hubTitleStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
    )
    val hubSubStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
    )

    val selectedKey = keys[selectedIndex.coerceIn(0, keys.lastIndex)]
    Box(
        modifier = modifier
            .size(292.dp)
            .semantics {
                contentDescription = "Circle of Fifths wheel, selected ${selectedKey.shortMajor} major and ${selectedKey.shortMinor} minor"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(keys.size) {
                    detectTapGestures { tap ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = tap.x - cx
                        val dy = tap.y - cy
                        val dist = hypot(dx, dy)
                        val innerHubRadius = size.width * 0.165f
                        val outerRadius = size.width * 0.49f
                        if (dist in innerHubRadius..outerRadius) {
                            var deg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI + 90.0) % 360.0
                            if (deg < 0) deg += 360.0
                            val sector = (((deg + 15.0) % 360.0) / 30.0).toInt().coerceIn(0, 11)
                            onSelectKey(sector)
                        }
                    }
                },
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.475f
            val midR = size.minDimension * 0.34f
            val hubR = size.minDimension * 0.165f

            // Outer dark ring & mid divider ring
            drawCircle(
                color = CadenceSurfaceRecessed,
                radius = outerR,
                center = center,
            )
            drawCircle(
                color = CadenceOutline.copy(alpha = 0.28f),
                radius = outerR,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = CadenceOutline.copy(alpha = 0.22f),
                radius = midR,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Active sector wedge highlight
            val activeCenterAngleDeg = -90f + selectedIndex * 30f
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CadenceLuminousCyan.copy(alpha = 0.24f),
                        CadenceElectricViolet.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = outerR,
                ),
                startAngle = activeCenterAngleDeg - 15f,
                sweepAngle = 30f,
                useCenter = true,
                topLeft = Offset(center.x - outerR, center.y - outerR),
                size = Size(outerR * 2f, outerR * 2f),
            )

            // 12 outer major labels + 12 inner relative minor labels
            val majorLabelR = size.minDimension * 0.405f
            val minorLabelR = size.minDimension * 0.278f

            keys.forEachIndexed { idx, keyInfo ->
                val isSelected = idx == selectedIndex
                val rad = (-90.0 + idx * 30.0) * PI / 180.0
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()

                val majorPos = Offset(
                    center.x + majorLabelR * cosA,
                    center.y + majorLabelR * sinA,
                )
                if (isSelected) {
                    val pillR = 17.dp.toPx()
                    drawCircle(
                        color = CadenceElectricViolet.copy(alpha = 0.32f),
                        radius = pillR,
                        center = majorPos,
                    )
                    drawCircle(
                        color = CadencePrimary,
                        radius = pillR,
                        center = majorPos,
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }

                val majorStyle = if (keyInfo.shortMajor.length > 3) {
                    majorTextStyle.copy(fontSize = 11.sp)
                } else {
                    majorTextStyle
                }
                val majorLayout = textMeasurer.measure(keyInfo.shortMajor, style = majorStyle)
                drawText(
                    textLayoutResult = majorLayout,
                    color = if (isSelected) CadenceOnSurface else CadenceOnSurfaceVariant,
                    topLeft = Offset(
                        majorPos.x - majorLayout.size.width / 2f,
                        majorPos.y - majorLayout.size.height / 2f,
                    ),
                )

                val minorPos = Offset(
                    center.x + minorLabelR * cosA,
                    center.y + minorLabelR * sinA,
                )
                val minorLayout = textMeasurer.measure(keyInfo.shortMinor, style = minorTextStyle)
                drawText(
                    textLayoutResult = minorLayout,
                    color = if (isSelected) CadenceSecondary else CadenceOutline,
                    topLeft = Offset(
                        minorPos.x - minorLayout.size.width / 2f,
                        minorPos.y - minorLayout.size.height / 2f,
                    ),
                )
            }

            // Center obsidian hub
            drawCircle(
                color = CadenceCanvasBase,
                radius = hubR,
                center = center,
            )
            drawCircle(
                color = CadenceSurfaceContainerLow,
                radius = hubR - 2.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            val hubTitle = textMeasurer.measure("FIFTHS", style = hubTitleStyle)
            drawText(
                textLayoutResult = hubTitle,
                color = CadenceOnSurface,
                topLeft = Offset(
                    center.x - hubTitle.size.width / 2f,
                    center.y - hubTitle.size.height - 1.dp.toPx(),
                ),
            )
            val hubSub = textMeasurer.measure("↻+1♯ / ↺+1♭", style = hubSubStyle)
            drawText(
                textLayoutResult = hubSub,
                color = CadenceOutline,
                topLeft = Offset(
                    center.x - hubSub.size.width / 2f,
                    center.y + 3.dp.toPx(),
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161B26)
@Composable
fun CircleOfFifthsWheelPreview() {
    MusicTheoryMasterTheme {
        CircleOfFifthsWheel(selectedIndex = 1, onSelectKey = {})
    }
}
