package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest

enum class SanitizationTarget(
    val id: String,
    val label: String,
    val detail: String,
) {
    WeakSpots(
        id = "clear_weak_spots",
        label = "Clear Weak Spots",
        detail = "Clears due ear & theory weak-spot items while keeping XP, streaks, and completed lessons.",
    ),
    MockExams(
        id = "clear_mock_exams",
        label = "Clear Exam Scores",
        detail = "Clears best grade mock-exam scores while keeping lessons, weak spots, and custom decks.",
    ),
    CustomDecks(
        id = "clear_custom_decks",
        label = "Clear Custom Decks",
        detail = "Deletes user-created study decks while keeping XP, streaks, and exam scores.",
    ),
}

data class StudioIntegrityReport(
    val stateFingerprintHex: String,
    val shortFingerprint: String,
    val auditChainVerified: Boolean,
    val auditChainHeadHex: String,
    val auditEntryCount: Int,
    val pinProtected: Boolean,
    val weakSpotCount: Int,
    val mockExamCount: Int,
    val customDeckCount: Int,
    val completedLessonCount: Int,
    val summaryLine: String,
)

object StudioIntegrityEngine {

    private fun stripUnsafeText(raw: String): String =
        raw.filterNot { ch ->
            val code = ch.code
            code in 0x202A..0x202E || code in 0x2066..0x2069 ||
                code == 0x200E || code == 0x200F || code == 0xFEFF ||
                (code < 0x20 && ch != '\n')
        }.trim()

    fun computeReport(
        progress: UserProgress,
        pinStatus: StudioPinStatus,
        auditSnapshot: SecurityAuditSnapshot,
    ): StudioIntegrityReport {
        val completedSorted = progress.completedLessonIds.sorted().joinToString(",")
        val examsSorted = progress.bestExamScores.entries
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
        val decksSorted = progress.savedCustomDecks
            .map { it.id }
            .sorted()
            .joinToString(",")
        val chainHead = auditSnapshot.entries.lastOrNull()?.entryHashHex
            ?: StudioSecurityLockEngine.GENESIS_HASH

        // Canonical local state tuple excluding secrets, salts, and PIN hashes
        val canonicalState = listOf(
            "MTM_INTEGRITY_V1",
            progress.xpTotal.toString(),
            progress.streakDays.toString(),
            completedSorted,
            progress.weakSpotRecords.size.toString(),
            examsSorted,
            decksSorted,
            progress.concertA4Hz.toString(),
            progress.themeModeId,
            pinStatus.isEnabled.toString(),
            chainHead,
            auditSnapshot.chainVerified.toString(),
        ).joinToString("|")

        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonicalState.toByteArray(Charsets.UTF_8))
        val fullHex = buildString(digest.size * 2) {
            for (b in digest) {
                val hex = (b.toInt() and 0xFF).toString(16).padStart(2, '0')
                append(hex)
            }
        }
        val upper16 = fullHex.take(16).uppercase()
        val shortFp = "${upper16.substring(0, 4)}-${upper16.substring(4, 8)}-" +
            "${upper16.substring(8, 12)}-${upper16.substring(12, 16)}"

        val chainLabel = if (auditSnapshot.chainVerified) "VERIFIED" else "TAMPER DETECTED"
        val pinLabel = if (pinStatus.isEnabled) "PIN Armed" else "PIN Off"
        val summary = "Fingerprint $shortFp • Audit Chain $chainLabel (${auditSnapshot.entries.size} events) • $pinLabel"

        return StudioIntegrityReport(
            stateFingerprintHex = fullHex,
            shortFingerprint = shortFp,
            auditChainVerified = auditSnapshot.chainVerified,
            auditChainHeadHex = chainHead,
            auditEntryCount = auditSnapshot.entries.size,
            pinProtected = pinStatus.isEnabled,
            weakSpotCount = progress.weakSpotRecords.size,
            mockExamCount = progress.bestExamScores.size,
            customDeckCount = progress.savedCustomDecks.size,
            completedLessonCount = progress.completedLessonIds.size,
            summaryLine = summary,
        )
    }

    fun exportIntegrityManifest(
        report: StudioIntegrityReport,
        exportedDateIso: String,
    ): String {
        val safeDate = stripUnsafeText(exportedDateIso).ifBlank { "1970-01-01" }.take(32)
        val chainStatus = if (report.auditChainVerified) "VERIFIED" else "TAMPER_DETECTED"
        val pinGate = if (report.pinProtected) "ARMED" else "OFF"
        return """
            |MUSIC THEORY MASTER - LOCAL STUDIO INTEGRITY MANIFEST
            |EXPORTED_UTC: $safeDate
            |FINGERPRINT_SHA256: ${report.stateFingerprintHex}
            |SHORT_FINGERPRINT: ${report.shortFingerprint}
            |AUDIT_CHAIN: $chainStatus
            |AUDIT_HEAD_SHA256: ${report.auditChainHeadHex}
            |AUDIT_EVENTS: ${report.auditEntryCount}
            |PIN_GATE: $pinGate
            |COMPLETED_LESSONS: ${report.completedLessonCount}
            |WEAK_SPOTS: ${report.weakSpotCount}
            |MOCK_EXAMS: ${report.mockExamCount}
            |CUSTOM_DECKS: ${report.customDeckCount}
            |PRIVACY_NOTE: Offline local digest only. Zero PINs, salts, or telemetry keys included.
        """.trimMargin() + "\n"
    }
}
