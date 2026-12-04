package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.AccidentalKind
import au.curatedtech.musictheorymaster.model.KeySignatureCatalog
import au.curatedtech.musictheorymaster.model.KeySignatureSpec
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme

/**
 * Vector key signature stave displaying 0-7 sharps or flats in standard Treble or Bass clef engraving order.
 */
@Composable
fun KeySignatureStaveCanvas(
    spec: KeySignatureSpec,
    clefMode: StaffClefMode = StaffClefMode.Treble,
    revealed: Boolean = false,
    feedbackCorrect: Boolean? = null,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val accidentalStyle = MaterialTheme.typography.titleMedium.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 21.sp,
        fontWeight = FontWeight.ExtraBold,
    )
    val badgeStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "${clefMode.label} key signature stave, ${spec.summaryBadge}"
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lineGap = 13.dp.toPx()
            val topLineY = h * 0.25f
            val bottomLineY = topLineY + lineGap * 4f
            val halfStepY = lineGap * 0.5f

            val staffStartX = w * 0.04f
            val staffEndX = w * 0.96f

            for (line in 0..4) {
                val y = topLineY + line * lineGap
                drawLine(
                    color = CadenceStaveLine.copy(alpha = 0.42f),
                    start = Offset(staffStartX, y),
                    end = Offset(staffEndX, y),
                    strokeWidth = 1.2.dp.toPx(),
                )
            }

            drawStaffClef(
                clefMode = clefMode,
                centerX = w * 0.13f,
                topLineY = topLineY,
                lineGap = lineGap,
                color = CadencePrimary,
            )

            val symbol = when (spec.accidentalKind) {
                AccidentalKind.Sharp -> "♯"
                AccidentalKind.Flat -> "♭"
                AccidentalKind.None -> ""
            }
            val symbolColor = when (feedbackCorrect) {
                true -> CadenceEmerald
                false -> CadenceErrorVivid
                null -> CadenceSecondary
            }

            if (symbol.isNotEmpty()) {
                val offsets = KeySignatureCatalog.accidentalOffsetsFor(spec, clefMode)
                val startX = w * 0.27f
                val stepX = (w * 0.075f).coerceAtMost(24.dp.toPx())
                offsets.forEachIndexed { idx, diatonicOffset ->
                    val x = startX + idx * stepX
                    val y = bottomLineY - diatonicOffset * halfStepY
                    val layout = textMeasurer.measure(symbol, style = accidentalStyle)
                    drawText(
                        textLayoutResult = layout,
                        color = symbolColor,
                        topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f),
                    )
                }
            }

            val footerText = if (revealed) {
                "${spec.majorName} / ${spec.minorName} • ${spec.summaryBadge}"
            } else {
                "Identify Major or Relative Minor Key"
            }
            val footerLayout = textMeasurer.measure(footerText, style = badgeStyle)
            drawText(
                textLayoutResult = footerLayout,
                color = if (revealed) symbolColor else CadenceStaveLine.copy(alpha = 0.72f),
                topLeft = Offset(
                    (w - footerLayout.size.width) * 0.5f,
                    bottomLineY + lineGap + 12.dp.toPx(),
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161B26)
@Composable
fun KeySignatureStaveCanvasPreview() {
    MusicTheoryMasterTheme {
        KeySignatureStaveCanvas(
            spec = KeySignatureCatalog.specById("3s"),
            clefMode = StaffClefMode.Treble,
            revealed = true,
            feedbackCorrect = true,
        )
    }
}
