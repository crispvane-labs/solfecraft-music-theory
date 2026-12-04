package au.curatedtech.musictheorymaster.data

data class OfflinePrivacyAuditReport(
    val offlineVerified: Boolean,
    val declaredPermissionsCount: Int,
    val flaggedPermissions: List<String>,
    val estimatedBackupBytes: Int,
    val weakSpotsCount: Int,
    val savedProgressionsCount: Int,
    val customDecksCount: Int,
    val practicedDaysCount: Int,
) {
    val estimatedBackupKb: Int
        get() = ((estimatedBackupBytes + 1023) / 1024).coerceAtLeast(1)
}

/**
 * Computes a local, zero-network privacy & storage inventory audit from the app manifest permissions
 * and serialized on-device `UserProgress`.
 */
object OfflinePrivacyAuditEngine {

    private val forbiddenPermissions = setOf(
        "android.permission.INTERNET",
        "android.permission.ACCESS_WIFI_STATE",
        "android.permission.RECORD_AUDIO",
        "android.permission.CAMERA",
        "android.permission.BLUETOOTH",
        "android.permission.BLUETOOTH_CONNECT",
        "android.permission.BLUETOOTH_SCAN",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.READ_CONTACTS",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
    )

    fun buildAudit(
        progress: UserProgress,
        declaredPermissions: List<String> = listOf("android.permission.POST_NOTIFICATIONS"),
    ): OfflinePrivacyAuditReport {
        val cleanPerms = declaredPermissions.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val flagged = cleanPerms.filter { it in forbiddenPermissions }
        val encodedBytes = runCatching {
            ProgressBackupCodec.encode(progress).toByteArray(Charsets.UTF_8).size
        }.getOrDefault(0)
        return OfflinePrivacyAuditReport(
            offlineVerified = flagged.isEmpty(),
            declaredPermissionsCount = cleanPerms.size,
            flaggedPermissions = flagged,
            estimatedBackupBytes = encodedBytes,
            weakSpotsCount = progress.weakSpotRecords.size,
            savedProgressionsCount = progress.savedCustomProgressions.size,
            customDecksCount = progress.savedCustomDecks.size,
            practicedDaysCount = progress.practicedDatesIso.size,
        )
    }
}
