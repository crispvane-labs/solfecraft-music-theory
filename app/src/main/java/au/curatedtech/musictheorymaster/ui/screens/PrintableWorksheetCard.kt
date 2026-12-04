package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.PdfWorksheetBuilder
import au.curatedtech.musictheorymaster.data.PdfWorksheetWriter
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WorksheetTemplate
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun PrintableWorksheetCard(
    progress: UserProgress,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedTemplate by remember { mutableStateOf(WorksheetTemplate.BlankTreble) }
    var quizSeed by remember { mutableIntStateOf(1) }
    var pdfStatus by remember { mutableStateOf<String?>(null) }
    var pdfError by remember { mutableStateOf(false) }

    val saveLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                val snapTemplate = selectedTemplate
                val snapName = progress.learnerDisplayName
                val snapSeed = quizSeed.toLong()
                scope.launch {
                    val outcome = runCatching {
                        val spec = PdfWorksheetBuilder.build(
                            template = snapTemplate,
                            learnerName = snapName,
                            generatedDateIso = LocalDate.now().toString(),
                            seed = snapSeed,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                PdfWorksheetWriter.writePdf(spec, stream)
                            } ?: error("Unable to open destination PDF file.")
                        }
                    }
                    pdfError = outcome.isFailure
                    pdfStatus = if (outcome.isSuccess) {
                        "Saved A4 vector PDF (${snapTemplate.shortLabel})."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Worksheet PDF cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Printable Staff & Quiz PDFs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = selectedTemplate.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "A4 Vector PDF", accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Template Selector Grid
        WorksheetTemplate.entries.chunked(2).forEachIndexed { rIdx, rowTemplates ->
            if (rIdx > 0) Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowTemplates.forEach { tpl ->
                    val active = tpl == selectedTemplate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedTemplate = tpl
                                if (tpl == WorksheetTemplate.KeyScaleQuizWithKey) quizSeed += 1
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tpl.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                haptics.keyTap()
                if (saveLauncher != null) {
                    saveLauncher.launch("music-theory-${selectedTemplate.id}.pdf")
                } else {
                    pdfError = false
                    pdfStatus = "PDF picker unavailable in test preview."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
        ) {
            Text(
                text = "Save Worksheet PDF",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                softWrap = false,
            )
        }

        pdfStatus?.let { status ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = if (pdfError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
