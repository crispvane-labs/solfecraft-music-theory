package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.CertificateVerifyResult
import au.curatedtech.musictheorymaster.data.SignedCertificateEngine
import au.curatedtech.musictheorymaster.data.UserProgress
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SignedCertificateCard(
    progress: UserProgress = UserProgress(),
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()

    var certMode by remember { mutableIntStateOf(0) } // 0 = Issue, 1 = Verify
    var passphrase by remember { mutableStateOf("") }
    var generatedToken by remember { mutableStateOf<String?>(null) }
    var pasteToken by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SIGNED PRACTICE CERTIFICATES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Offline Milestone Attestation",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "HMAC-SHA256", accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sign or verify portable milestone codes offline with PBKDF2 + HMAC-SHA256. Passphrases stay ephemerally in memory.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf("Issue Certificate", "Verify Token").forEachIndexed { idx, label ->
                val selected = certMode == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary.copy(alpha = 0.55f) else CadenceSurfaceRecessed,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            certMode = idx
                            statusMessage = null
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (certMode == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .padding(10.dp),
            ) {
                Text(
                    text = "Claims: ${progress.learnerDisplayName} • ${progress.xpTotal} XP • ${progress.streakDays}d streak • ${progress.completedLessonIds.size} units",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = passphrase,
                onValueChange = { raw ->
                    passphrase = raw.take(SignedCertificateEngine.MAX_SECRET_LEN)
                    statusMessage = null
                },
                label = { Text("Studio Passphrase (min ${SignedCertificateEngine.MIN_SECRET_LEN} chars)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val snapPass = passphrase
                    passphrase = ""
                    scope.launch {
                        val issued = withContext(Dispatchers.Default) {
                            SignedCertificateEngine.issueToken(progress, snapPass)
                        }
                        issued.fold(
                            onSuccess = { token ->
                                generatedToken = token
                                pasteToken = token
                                statusIsError = false
                                statusMessage = "Signed offline certificate generated & logged."
                                haptics.confirm()
                                onRecordAuditEvent("CERT", "Issued HMAC-SHA256 practice certificate")
                            },
                            onFailure = { err ->
                                statusIsError = true
                                statusMessage = err.message ?: "Unable to issue signed certificate."
                                haptics.reject()
                            },
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Text("Generate Signed Token", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            generatedToken?.let { tok ->
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceAmberGold.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .padding(8.dp),
                ) {
                    Text(
                        text = tok,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CadenceAmberGold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = pasteToken,
                onValueChange = { raw ->
                    if (raw.length <= SignedCertificateEngine.MAX_TOKEN_BYTES) {
                        pasteToken = raw
                        statusMessage = null
                    }
                },
                label = { Text("Paste Certificate (${SignedCertificateEngine.CERT_HEADER}|...)") },
                minLines = 2,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = passphrase,
                onValueChange = { raw ->
                    passphrase = raw.take(SignedCertificateEngine.MAX_SECRET_LEN)
                    statusMessage = null
                },
                label = { Text("Studio Verification Passphrase") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val snapTok = pasteToken
                    val snapPass = passphrase
                    passphrase = ""
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            SignedCertificateEngine.verifyToken(snapTok, snapPass)
                        }
                        when (res) {
                            is CertificateVerifyResult.Valid -> {
                                val c = res.claims
                                statusIsError = false
                                statusMessage = "Certificate Authentic: ${c.learnerName} (${c.xpTotal} XP, ${c.streakDays}d streak, ${c.issuedDateIso})."
                                haptics.confirm()
                                onRecordAuditEvent("CERT", "Verified authentic practice certificate")
                            }
                            is CertificateVerifyResult.Invalid -> {
                                statusIsError = true
                                statusMessage = "Invalid / Tampered Signature: ${res.reason}"
                                haptics.reject()
                                onRecordAuditEvent("CERT", "Rejected invalid certificate verification")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
            ) {
                Text("Verify Certificate", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
        }

        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (statusIsError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
