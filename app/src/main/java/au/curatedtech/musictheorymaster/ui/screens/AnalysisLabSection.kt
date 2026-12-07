package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

private enum class AnalysisSubTab(val label: String) {
    FiguredBass("Figured Bass"),
    NonChordTones("Non-Chord Tones"),
    FormAndPhrase("Form & Phrase"),
    PostTonal("Post-Tonal"),
    Modulation("Modulation"),
    TonnetzPlr("Tonnetz PLR"),
    SerialMatrix("12-Tone Matrix"),
    Schenkerian("Schenkerian"),
    Partimento("Partimento"),
    MessiaenModes("Messiaen Modes"),
}

@Composable
fun AnalysisLabSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    initialSubTabIndex: Int? = null,
    initialSubTabNonce: Int = 0,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var activeTab by remember { mutableStateOf(AnalysisSubTab.FiguredBass) }
    androidx.compose.runtime.LaunchedEffect(initialSubTabIndex, initialSubTabNonce) {
        val idx = initialSubTabIndex ?: return@LaunchedEffect
        AnalysisSubTab.entries.getOrNull(idx)?.let { activeTab = it }
    }

    val tabRows = listOf(
        listOf(AnalysisSubTab.FiguredBass, AnalysisSubTab.NonChordTones),
        listOf(AnalysisSubTab.FormAndPhrase, AnalysisSubTab.PostTonal),
        listOf(AnalysisSubTab.Modulation, AnalysisSubTab.TonnetzPlr),
        listOf(AnalysisSubTab.SerialMatrix, AnalysisSubTab.Schenkerian),
        listOf(AnalysisSubTab.Partimento, AnalysisSubTab.MessiaenModes),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(11.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabRows.forEach { rowTabs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    rowTabs.forEach { tab ->
                        val selected = activeTab == tab
                        val accent = when (tab) {
                            AnalysisSubTab.FiguredBass -> CadenceSecondary
                            AnalysisSubTab.NonChordTones -> CadencePrimary
                            AnalysisSubTab.FormAndPhrase -> CadenceAmberGold
                            AnalysisSubTab.PostTonal -> CadenceEmerald
                            AnalysisSubTab.Modulation -> CadenceSecondary
                            AnalysisSubTab.TonnetzPlr -> CadencePrimary
                            AnalysisSubTab.SerialMatrix -> CadenceAmberGold
                            AnalysisSubTab.Schenkerian -> CadenceEmerald
                            AnalysisSubTab.Partimento -> CadencePrimary
                            AnalysisSubTab.MessiaenModes -> CadenceSecondary
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) accent.copy(alpha = 0.2f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) accent.copy(alpha = 0.55f) else Color.Transparent,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    activeTab = tab
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) accent else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            AnalysisSubTab.FiguredBass -> FiguredBassSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.NonChordTones -> NonChordToneSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.FormAndPhrase -> MusicalFormSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.PostTonal -> PostTonalSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.Modulation -> ModulationLabSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.TonnetzPlr -> TonnetzChromaticSection(
                onPlayProgression = onPlayProgression,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.SerialMatrix -> SerialMatrixSection(
                onPlayProgression = onPlayProgression,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.Schenkerian -> SchenkerianReductionSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.Partimento -> PartimentoSchemaSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            AnalysisSubTab.MessiaenModes -> MessiaenModesSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        }
    }
}
