package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceIsLightTheme
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme

private data class BlackKeySpec(
    val id: String,
    val label: String,
    val afterWhiteIndex: Int,
    val flatLabel: String = label,
)

private val NaturalPitchClasses = setOf(0, 2, 4, 5, 7, 9, 11)

private fun naturalLetterForMidi(midi: Int): String =
    when (((midi % 12) + 12) % 12) {
        0 -> "C"
        2 -> "D"
        4 -> "E"
        5 -> "F"
        7 -> "G"
        9 -> "A"
        11 -> "B"
        else -> ""
    }

private fun sharpLabelForMidi(midi: Int): String =
    when (((midi % 12) + 12) % 12) {
        1 -> "C♯"
        3 -> "D♯"
        6 -> "F♯"
        8 -> "G♯"
        10 -> "A♯"
        else -> ""
    }

private fun flatLabelForMidi(midi: Int): String =
    when (((midi % 12) + 12) % 12) {
        1 -> "D♭"
        3 -> "E♭"
        6 -> "G♭"
        8 -> "A♭"
        10 -> "B♭"
        else -> ""
    }

/**
 * Interactive 1-octave+ piano keybed for Guided Scale Lessons (transposable across all 12 keys)
 * and Speed Note Reader drills.
 */
@Composable
fun TouchPianoKeybed(
    selectedNoteId: String?,
    onNoteSelected: (String) -> Unit,
    completedNoteIds: List<String> = listOf("C4", "D"),
    nextTargetNoteId: String? = "E",
    selectedCorrect: Boolean? = null,
    preferFlats: Boolean = false,
    minWhiteMidi: Int = 60,
    maxWhiteMidi: Int = 72,
    keyLabelMode: KeyLabelMode = KeyLabelMode.All,
    modifier: Modifier = Modifier,
) {
    val keyGap = 4.dp
    val activeFromId = completedNoteIds.lastOrNull()
    val earlierIds = completedNoteIds.dropLast(1).toSet()
    val whiteMidis = (minWhiteMidi..maxWhiteMidi).filter { (((it % 12) + 12) % 12) in NaturalPitchClasses }
    val whiteKeys = whiteMidis.map { midi ->
        MusicTheoryCatalog.canonicalNoteId(midi) to naturalLetterForMidi(midi)
    }
    val blackKeys = buildList {
        for (i in 0 until whiteMidis.lastIndex) {
            if (whiteMidis[i + 1] - whiteMidis[i] == 2) {
                val blackMidi = whiteMidis[i] + 1
                add(
                    BlackKeySpec(
                        id = MusicTheoryCatalog.canonicalNoteId(blackMidi),
                        label = sharpLabelForMidi(blackMidi),
                        afterWhiteIndex = i,
                        flatLabel = flatLabelForMidi(blackMidi),
                    ),
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(14.dp))
            .padding(6.dp),
    ) {
        val whiteKeyCount = whiteKeys.size.coerceAtLeast(1)
        val whiteKeyWidth: Dp = (maxWidth - keyGap * (whiteKeyCount - 1)) / whiteKeyCount.toFloat()
        val blackKeyWidth: Dp = whiteKeyWidth * 0.68f
        val blackKeyHeight: Dp = maxHeight * 0.54f

        // White keys layer
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(keyGap),
        ) {
            whiteKeys.forEach { (id, label) ->
                val isSelected = selectedNoteId == id
                val isNextHint = nextTargetNoteId == id
                val isActiveFrom = activeFromId == id
                val isEarlierCompleted = id in earlierIds

                val brush = when {
                    isSelected && (selectedCorrect == true || (selectedCorrect == null && isNextHint)) -> Brush.verticalGradient(
                        listOf(CadenceEmerald.copy(alpha = 0.85f), Color(0xFF047857)),
                    )
                    isSelected && selectedCorrect == false -> Brush.verticalGradient(
                        listOf(CadenceErrorVivid.copy(alpha = 0.85f), Color(0xFF991B1B)),
                    )
                    isSelected -> Brush.verticalGradient(
                        listOf(CadencePrimary, CadenceElectricViolet),
                    )
                    isEarlierCompleted -> Brush.verticalGradient(
                        listOf(CadenceSecondary, Color(0xFF0891B2)),
                    )
                    isActiveFrom -> Brush.verticalGradient(
                        listOf(CadencePrimary, CadenceElectricViolet),
                    )
                    isNextHint -> if (CadenceIsLightTheme) {
                        Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF3E3024), Color(0xFF231D18)))
                    }
                    else -> if (CadenceIsLightTheme) {
                        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE7E2D6)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF303545), Color(0xFF1E222E)))
                    }
                }
                val borderColor = when {
                    isSelected && (selectedCorrect == true || (selectedCorrect == null && isNextHint)) -> CadenceEmerald
                    isSelected && selectedCorrect == false -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    isNextHint -> CadenceAmberGold.copy(alpha = 0.65f)
                    else -> if (CadenceIsLightTheme) CadenceCardBorder else Color.White.copy(alpha = 0.08f)
                }
                val labelColor = when {
                    isEarlierCompleted -> CadenceOnSecondary
                    isSelected -> Color.White
                    isActiveFrom -> CadenceOnPrimary
                    isNextHint -> CadenceAmberGold
                    else -> CadenceOnSurface
                }

                val showWhiteLabel = when (keyLabelMode) {
                    KeyLabelMode.All -> true
                    KeyLabelMode.COnly -> label == "C"
                    KeyLabelMode.Hidden -> false
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(brush)
                        .border(
                            width = if (isSelected || isNextHint) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                        )
                        .semantics { contentDescription = "Piano key $id" }
                        .clickable { onNoteSelected(id) }
                        .padding(bottom = 10.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (isNextHint && !isSelected && keyLabelMode != KeyLabelMode.Hidden) {
                            Text(
                                text = "NEXT?",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadenceAmberGold,
                            )
                        }
                        if (showWhiteLabel) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = labelColor,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> Color.White
                                        isEarlierCompleted -> CadenceOnSecondary
                                        isActiveFrom -> CadenceOnPrimary
                                        isNextHint -> CadenceAmberGold
                                        else -> CadenceOnSurfaceVariant.copy(alpha = 0.25f)
                                    },
                                ),
                        )
                    }
                }
            }
        }

        // Black keys overlay
        blackKeys.forEach { spec ->
            val isSelected = selectedNoteId == spec.id
            val isNextHint = nextTargetNoteId == spec.id
            val isActiveFrom = activeFromId == spec.id
            val isEarlierCompleted = spec.id in earlierIds
            val offsetX = (whiteKeyWidth + keyGap) * (spec.afterWhiteIndex + 1) - blackKeyWidth / 2f - keyGap / 2f
            val keyBrush = when {
                isSelected && (selectedCorrect == true || (selectedCorrect == null && isNextHint)) ->
                    Brush.verticalGradient(listOf(CadenceEmerald, Color(0xFF047857)))
                isSelected && selectedCorrect == false ->
                    Brush.verticalGradient(listOf(CadenceErrorVivid, Color(0xFF991B1B)))
                isSelected || isActiveFrom ->
                    Brush.verticalGradient(listOf(CadencePrimary, CadenceElectricViolet))
                isEarlierCompleted ->
                    Brush.verticalGradient(listOf(CadenceSecondary, Color(0xFF0891B2)))
                isNextHint ->
                    Brush.verticalGradient(listOf(Color(0xFF423222), Color(0xFF201A14)))
                else ->
                    Brush.verticalGradient(listOf(Color(0xFF151923), Color(0xFF090D14)))
            }
            val blackBorderColor = when {
                isSelected && (selectedCorrect == true || (selectedCorrect == null && isNextHint)) -> CadenceEmerald
                isSelected && selectedCorrect == false -> CadenceErrorVivid
                isSelected || isActiveFrom -> CadencePrimary
                isNextHint -> CadenceAmberGold.copy(alpha = 0.8f)
                else -> Color.White.copy(alpha = 0.16f)
            }
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(blackKeyWidth)
                    .height(blackKeyHeight)
                    .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                    .background(keyBrush)
                    .border(
                        width = if (isSelected || isNextHint) 1.5.dp else 1.dp,
                        color = blackBorderColor,
                        shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp),
                    )
                    .semantics { contentDescription = "Piano key ${spec.id}" }
                    .clickable { onNoteSelected(spec.id) }
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (keyLabelMode == KeyLabelMode.All) {
                    Text(
                        text = if (preferFlats) spec.flatLabel else spec.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = when {
                            isSelected && (selectedCorrect == true || selectedCorrect == false || (selectedCorrect == null && isNextHint)) -> Color.White
                            isSelected || isActiveFrom -> CadenceOnPrimary
                            isEarlierCompleted -> CadenceOnSecondary
                            isNextHint -> Color(0xFFFBBF24)
                            else -> Color(0xFFD6DCE8)
                        },
                    )
                }
            }
        }
    }
}

private val MiniWhiteKeys = listOf("C", "D", "E", "F", "G", "A", "B")

private val MiniBlackKeys = listOf(
    BlackKeySpec("Db", "D♭", 0),
    BlackKeySpec("Eb", "E♭", 1),
    BlackKeySpec("Gb", "G♭", 3),
    BlackKeySpec("Ab", "A♭", 4),
    BlackKeySpec("Bb", "B♭", 5),
)

/**
 * Compact 1-octave voicing preview piano for the Chord & Ear Lab screen.
 */
@Composable
fun MiniVoicingKeybed(
    highlightedPitchClasses: Set<String>,
    thirdAccentNote: String?,
    thirdIntervalSymbol: String?,
    modifier: Modifier = Modifier,
) {
    val keyGap = 4.dp
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(102.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceCanvasBase)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .padding(6.dp),
    ) {
        val whiteKeyWidth = (maxWidth - keyGap * 6) / 7f
        val blackKeyWidth = whiteKeyWidth * 0.66f
        val blackKeyHeight = maxHeight * 0.56f

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(keyGap),
        ) {
            MiniWhiteKeys.forEach { note ->
                val isThird = thirdAccentNote == note
                val isRootOrFifth = !isThird && note in highlightedPitchClasses
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(
                            when {
                                isThird -> Brush.verticalGradient(
                                    listOf(CadencePrimary, CadenceElectricViolet),
                                )
                                CadenceIsLightTheme -> Brush.verticalGradient(
                                    listOf(Color(0xFFFFFFFF), Color(0xFFE7E2D6)),
                                )
                                else -> Brush.verticalGradient(
                                    listOf(Color(0xFF282D3C), Color(0xFF1B1F2B)),
                                )
                            },
                        )
                        .border(
                            1.dp,
                            when {
                                isThird -> CadencePrimary
                                CadenceIsLightTheme -> CadenceCardBorder
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                            RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp),
                        )
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isThird && thirdIntervalSymbol != null) {
                            Text(
                                text = thirdIntervalSymbol,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadenceOnPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        if (isRootOrFifth) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(CadenceLuminousCyan),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CadenceOnSecondary,
                                )
                            }
                        } else {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isThird) CadenceOnPrimary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        MiniBlackKeys.forEach { spec ->
            val isThird = thirdAccentNote == spec.id
            val isRootOrFifth = !isThird && spec.id in highlightedPitchClasses
            val offsetX = (whiteKeyWidth + keyGap) * (spec.afterWhiteIndex + 1) - blackKeyWidth / 2f - keyGap / 2f
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(blackKeyWidth)
                    .height(blackKeyHeight)
                    .clip(RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
                    .background(
                        when {
                            isThird -> Brush.verticalGradient(listOf(CadencePrimary, CadenceElectricViolet))
                            isRootOrFifth -> Brush.verticalGradient(listOf(CadenceSecondary, Color(0xFF0891B2)))
                            else -> Brush.verticalGradient(listOf(Color(0xFF141822), Color(0xFF090D14)))
                        },
                    )
                    .border(
                        1.dp,
                        when {
                            isThird -> CadencePrimary
                            isRootOrFifth -> CadenceSecondary
                            else -> Color.White.copy(alpha = 0.14f)
                        },
                        RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp),
                    )
                    .padding(bottom = 5.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (isThird && thirdIntervalSymbol != null) {
                    Text(
                        text = thirdIntervalSymbol,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceOnPrimary,
                    )
                } else if (isRootOrFifth) {
                    Text(
                        text = spec.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceOnSecondary,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161B26)
@Composable
fun TouchPianoKeybedPreview() {
    MusicTheoryMasterTheme {
        TouchPianoKeybed(selectedNoteId = null, onNoteSelected = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF161B26)
@Composable
fun MiniVoicingKeybedPreview() {
    MusicTheoryMasterTheme {
        MiniVoicingKeybed(
            highlightedPitchClasses = setOf("C", "Eb", "G"),
            thirdAccentNote = "Eb",
            thirdIntervalSymbol = "♭3",
        )
    }
}
