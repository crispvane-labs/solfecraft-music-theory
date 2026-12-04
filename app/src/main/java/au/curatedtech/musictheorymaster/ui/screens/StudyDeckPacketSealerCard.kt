package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.StudyDeckPacketSealerEngine
import au.curatedtech.musictheorymaster.data.StudyDeckSealResult
import au.curatedtech.musictheorymaster.data.StudyDeckUnsealResult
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudyDeckPacketSealerCard(
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()

    var deckTitle by remember { mutableStateOf("Jazz & Counterpoint Drill Deck") }
    var deckNotes by remember { mutableStateOf("ii7-V7-Imaj7 guide tones resolve 7th->3rd; tonal answer mutates ^5->^1.") }
    var passphrase by remember { mutableStateOf("") }
    var showPassphrase by remember { mutableStateOf(false) }
    var packetBox by remember { mutableStateOf("") }
    var activeBadge by remember { mutableStateOf("AES-GCM Ready") }
    var badgeVerified by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val piiFindings = remember(deckTitle, deckNotes) {
        StudyDeckPacketSealerEngine.scanForPii(deckTitle, deckNotes)
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (piiFindings.isNotEmpty()) CadenceErrorVivid.copy(alpha = 0.55f) else CadenceEmerald.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MTM_DECK_V1 ENCRYPTED PACKET VAULT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Zero-Knowledge Study-Deck Packet Sealer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (piiFindings.isNotEmpty()) "PII Blocked" else activeBadge,
                accent = if (piiFindings.isNotEmpty()) CadenceErrorVivid else if (badgeVerified) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Seals flashcards offline using PBKDF2-HMAC-SHA256 + AES-256-GCM AAD with mandatory pre-seal PII gating (<=32 KB).",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CadenceSurfaceRecessed)
                .border(
                    1.dp,
                    if (piiFindings.isEmpty()) CadenceEmerald.copy(alpha = 0.5f) else CadenceErrorVivid,
                    RoundedCornerShape(8.dp),
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = if (piiFindings.isEmpty()) {
                    "PII Gate Clean • Safe for offline zero-knowledge sealing"
                } else {
                    "PII Gate Alert: ${piiFindings.first().field} — ${piiFindings.first().reason}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (piiFindings.isEmpty()) CadenceEmerald else CadenceErrorVivid,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = deckTitle,
            onValueChange = { if (it.length <= 120) deckTitle = it },
            label = { Text("Deck Title", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = deckNotes,
            onValueChange = { if (it.length <= 1_024) deckNotes = it },
            label = { Text("Zero-PII Flashcard Notes", style = MaterialTheme.typography.labelSmall) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = passphrase,
            onValueChange = { if (it.length <= StudyDeckPacketSealerEngine.MAX_PASSPHRASE_CHARS) passphrase = it },
            label = { Text("Passphrase (10–128 chars, wiped after seal)", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            visualTransformation = if (showPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassphrase = !showPassphrase }) {
                    Icon(
                        imageVector = if (showPassphrase) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = packetBox,
            onValueChange = { if (it.length <= 8_192) packetBox = it },
            label = { Text("MTM_DECK_V1 Encrypted Packet JSON", style = MaterialTheme.typography.labelSmall) },
            maxLines = 4,
            textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Row 1: Self-test + Clear Buffers
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    scope.launch {
                        val selfRes = withContext(Dispatchers.Default) {
                            StudyDeckPacketSealerEngine.runInMemorySelfTest()
                        }
                        if (selfRes.passed) {
                            badgeVerified = true
                            activeBadge = "Packet Verified"
                            isErrorStatus = false
                            statusText = selfRes.summaryLine
                            onRecordAuditEvent("PACKET_SELFTEST", "Verified MTM_DECK_V1 AES-GCM AAD & pre-seal PII gate.")
                        } else {
                            badgeVerified = false
                            isErrorStatus = true
                            statusText = selfRes.summaryLine
                        }
                    }
                },
                modifier = Modifier.weight(1.08f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Run Packet Self-Test",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    passphrase = ""
                    packetBox = ""
                    badgeVerified = false
                    activeBadge = "AES-GCM Ready"
                    isErrorStatus = false
                    statusText = "Cleared ephemeral passphrase and packet buffers."
                },
                modifier = Modifier.weight(0.92f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Clear Packet Buffers",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: Seal + Unseal
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val tSnap = deckTitle
                    val nSnap = deckNotes
                    val pSnap = passphrase
                    scope.launch {
                        val sealed = withContext(Dispatchers.Default) {
                            StudyDeckPacketSealerEngine.sealDeck(tSnap, nSnap, pSnap)
                        }
                        when (sealed) {
                            is StudyDeckSealResult.Success -> {
                                packetBox = sealed.packetJson
                                activeBadge = "Sealed ${sealed.deckTag}"
                                badgeVerified = true
                                isErrorStatus = false
                                statusText = "Sealed packet (${sealed.byteSize} B, ${sealed.iterations} KDF iter, sha256:${sealed.digestPrefixHex}…)."
                                onRecordAuditEvent("PACKET_SEAL", "Sealed MTM_DECK_V1 packet ${sealed.deckTag}.")
                            }
                            is StudyDeckSealResult.Failure -> {
                                isErrorStatus = true
                                statusText = sealed.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.EnhancedEncryption, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Seal Study Packet",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val jsonSnap = packetBox
                    val pSnap = passphrase
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            StudyDeckPacketSealerEngine.unsealDeck(jsonSnap, pSnap)
                        }
                        when (res) {
                            is StudyDeckUnsealResult.Success -> {
                                deckTitle = res.deckTitle
                                deckNotes = res.deckNotes
                                activeBadge = "Packet Verified"
                                badgeVerified = true
                                isErrorStatus = false
                                statusText = "Unsealed ${res.deckTag} (${res.iterations} iter, sha256:${res.digestPrefixHex}…)."
                                onRecordAuditEvent("PACKET_UNSEAL", "Verified & unsealed ${res.deckTag}.")
                            }
                            is StudyDeckUnsealResult.Failure -> {
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Unseal Packet",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        statusText?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
