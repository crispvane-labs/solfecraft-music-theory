package au.curatedtech.musictheorymaster.data

import java.util.Base64

data class StudioProfileSummary(
    val id: String,
    val displayName: String,
    val xpTotal: Int,
    val streakDays: Int,
    val isActive: Boolean,
)

data class StudioProfileRecord(
    val id: String,
    val name: String,
    val xpTotal: Int,
    val streakDays: Int,
    val snapshotJson: String,
)

data class StudioProfileStore(
    val activeProfileId: String,
    val profiles: List<StudioProfileRecord>,
)

/**
 * Hardened pure-Kotlin multi-profile studio store backed by Base64 URL-safe lines (no org.json dependency).
 * Supports up to 5 isolated offline learner profiles with bounded payload size and strict ID validation.
 */
object StudioProfileEngine {

    const val MAX_PROFILES = 5
    const val MAX_STORE_BYTES = 262_144
    const val DEFAULT_PROFILE_ID = "profile-primary"
    const val DEFAULT_PROFILE_NAME = "Primary Learner"
    private const val STORE_HEADER = "MTM_PROFILES_V1"

    private val urlEncoder: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
    private val urlDecoder: Base64.Decoder = Base64.getUrlDecoder()

    fun sanitizeProfileId(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.length !in 4..40) return null
        if (trimmed.contains("..") || trimmed.contains('/') || trimmed.contains('\\')) return null
        if (!trimmed.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '-' }) return null
        return trimmed
    }

    fun sanitizeProfileName(raw: String): String =
        LearnerProfileSanitizer.sanitizeLearnerName(raw).ifBlank { DEFAULT_PROFILE_NAME }

    fun defaultSummaries(progress: UserProgress): List<StudioProfileSummary> = listOf(
        StudioProfileSummary(
            id = DEFAULT_PROFILE_ID,
            displayName = sanitizeProfileName(progress.learnerName),
            xpTotal = progress.xpTotal.coerceAtLeast(0),
            streakDays = progress.streakDays.coerceAtLeast(0),
            isActive = true,
        ),
    )

    fun encodeStore(store: StudioProfileStore): String {
        val activeSafe = sanitizeProfileId(store.activeProfileId) ?: DEFAULT_PROFILE_ID
        val sanitizedRecords = store.profiles
            .mapNotNull { rec ->
                val safeId = sanitizeProfileId(rec.id) ?: return@mapNotNull null
                rec.copy(
                    id = safeId,
                    name = sanitizeProfileName(rec.name),
                    xpTotal = rec.xpTotal.coerceAtLeast(0),
                    streakDays = rec.streakDays.coerceAtLeast(0),
                )
            }
            .distinctBy { it.id }
            .take(MAX_PROFILES)
            .toMutableList()

        while (sanitizedRecords.isNotEmpty()) {
            val candidate = formatStoreLines(activeSafe, sanitizedRecords)
            if (candidate.toByteArray(Charsets.UTF_8).size <= MAX_STORE_BYTES || sanitizedRecords.size <= 1) {
                return candidate
            }
            val dropIdx = sanitizedRecords.indexOfFirst { it.id != activeSafe }
            if (dropIdx >= 0) {
                sanitizedRecords.removeAt(dropIdx)
            } else {
                break
            }
        }
        return formatStoreLines(activeSafe, sanitizedRecords)
    }

    private fun formatStoreLines(
        activeId: String,
        records: List<StudioProfileRecord>,
    ): String {
        val sb = StringBuilder(4096)
        sb.append(STORE_HEADER).append('|').append(activeId).append('\n')
        records.forEach { rec ->
            val b64Name = urlEncoder.encodeToString(rec.name.toByteArray(Charsets.UTF_8))
            val b64Snap = urlEncoder.encodeToString(rec.snapshotJson.toByteArray(Charsets.UTF_8))
            sb.append(rec.id)
                .append('|')
                .append(b64Name)
                .append('|')
                .append(rec.xpTotal.coerceAtLeast(0))
                .append('|')
                .append(rec.streakDays.coerceAtLeast(0))
                .append('|')
                .append(b64Snap)
                .append('\n')
        }
        return sb.toString()
    }

    fun decodeStore(raw: String?): StudioProfileStore? {
        if (raw.isNullOrBlank()) return null
        if (raw.toByteArray(Charsets.UTF_8).size > MAX_STORE_BYTES) return null

        val lines = raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.size < 2) return null

        val headerParts = lines.first().split('|')
        if (headerParts.size != 2 || headerParts[0] != STORE_HEADER) return null
        val parsedActiveId = sanitizeProfileId(headerParts[1]) ?: return null

        val parsedRecords = mutableListOf<StudioProfileRecord>()
        val seenIds = mutableSetOf<String>()

        for (line in lines.drop(1)) {
            if (parsedRecords.size >= MAX_PROFILES) break
            val parts = line.split('|')
            if (parts.size != 5) return null
            val safeId = sanitizeProfileId(parts[0]) ?: return null
            if (!seenIds.add(safeId)) continue

            val decodedName = runCatching {
                String(urlDecoder.decode(parts[1]), Charsets.UTF_8)
            }.getOrNull() ?: return null
            val xp = parts[2].toIntOrNull()?.coerceAtLeast(0) ?: return null
            val streak = parts[3].toIntOrNull()?.coerceAtLeast(0) ?: return null
            val decodedSnap = runCatching {
                String(urlDecoder.decode(parts[4]), Charsets.UTF_8)
            }.getOrNull() ?: return null
            if (decodedSnap.toByteArray(Charsets.UTF_8).size > ProgressBackupCodec.MAX_BACKUP_BYTES) {
                return null
            }

            parsedRecords += StudioProfileRecord(
                id = safeId,
                name = sanitizeProfileName(decodedName),
                xpTotal = xp,
                streakDays = streak,
                snapshotJson = decodedSnap,
            )
        }

        if (parsedRecords.isEmpty()) return null
        val resolvedActiveId = if (parsedRecords.any { it.id == parsedActiveId }) {
            parsedActiveId
        } else {
            parsedRecords.first().id
        }
        return StudioProfileStore(
            activeProfileId = resolvedActiveId,
            profiles = parsedRecords,
        )
    }

    fun ensureInitialized(
        rawStore: String?,
        currentProgress: UserProgress,
    ): StudioProfileStore {
        val currentName = sanitizeProfileName(currentProgress.learnerName)
        val currentXp = currentProgress.xpTotal.coerceAtLeast(0)
        val currentStreak = currentProgress.streakDays.coerceAtLeast(0)
        val currentSnapshot = ProgressBackupCodec.encode(currentProgress)

        val existing = decodeStore(rawStore)
        if (existing == null) {
            return StudioProfileStore(
                activeProfileId = DEFAULT_PROFILE_ID,
                profiles = listOf(
                    StudioProfileRecord(
                        id = DEFAULT_PROFILE_ID,
                        name = currentName,
                        xpTotal = currentXp,
                        streakDays = currentStreak,
                        snapshotJson = currentSnapshot,
                    ),
                ),
            )
        }

        val updatedProfiles = existing.profiles.map { rec ->
            if (rec.id == existing.activeProfileId) {
                rec.copy(
                    name = currentName,
                    xpTotal = currentXp,
                    streakDays = currentStreak,
                    snapshotJson = currentSnapshot,
                )
            } else {
                rec
            }
        }
        return existing.copy(profiles = updatedProfiles)
    }

    fun toSummaries(
        rawStore: String?,
        currentProgress: UserProgress,
    ): List<StudioProfileSummary> {
        val store = ensureInitialized(rawStore, currentProgress)
        return store.profiles.map { rec ->
            StudioProfileSummary(
                id = rec.id,
                displayName = rec.name,
                xpTotal = rec.xpTotal,
                streakDays = rec.streakDays,
                isActive = rec.id == store.activeProfileId,
            )
        }
    }

    fun createProfile(
        rawStore: String?,
        currentProgress: UserProgress,
        requestedName: String,
    ): Result<Pair<StudioProfileStore, UserProgress>> {
        val store = ensureInitialized(rawStore, currentProgress)
        if (store.profiles.size >= MAX_PROFILES) {
            return Result.failure(IllegalStateException("Maximum of $MAX_PROFILES local studio profiles reached."))
        }

        val cleanName = sanitizeProfileName(requestedName)
        val newId = buildUniqueProfileId(cleanName, store.profiles)
        val newProgress = UserProgress(
            learnerName = cleanName,
            soundEnabled = currentProgress.soundEnabled,
            chimesEnabled = currentProgress.chimesEnabled,
            hapticsEnabled = currentProgress.hapticsEnabled,
            themeModeId = currentProgress.themeModeId,
            concertA4Hz = currentProgress.concertA4Hz,
        )
        val newRecord = StudioProfileRecord(
            id = newId,
            name = cleanName,
            xpTotal = newProgress.xpTotal,
            streakDays = newProgress.streakDays,
            snapshotJson = ProgressBackupCodec.encode(newProgress),
        )
        val nextStore = store.copy(
            activeProfileId = newId,
            profiles = store.profiles + newRecord,
        )
        return Result.success(nextStore to newProgress)
    }

    fun switchProfile(
        rawStore: String?,
        currentProgress: UserProgress,
        targetProfileId: String,
    ): Result<Pair<StudioProfileStore, UserProgress>> {
        val safeTargetId = sanitizeProfileId(targetProfileId)
            ?: return Result.failure(IllegalArgumentException("Invalid studio profile identifier."))
        val store = ensureInitialized(rawStore, currentProgress)
        val target = store.profiles.firstOrNull { it.id == safeTargetId }
            ?: return Result.failure(IllegalArgumentException("Studio profile not found."))
        if (safeTargetId == store.activeProfileId) {
            return Result.success(store to currentProgress)
        }
        val restored = when (
            val decoded = ProgressBackupCodec.decodeAndValidate(target.snapshotJson, requireValidChecksum = false)
        ) {
            is BackupImportResult.Success -> decoded.progress
            is BackupImportResult.Failure -> UserProgress(learnerName = target.name)
        }
        return Result.success(store.copy(activeProfileId = safeTargetId) to restored)
    }

    fun deleteProfile(
        rawStore: String?,
        currentProgress: UserProgress,
        targetProfileId: String,
    ): Result<StudioProfileStore> {
        val safeTargetId = sanitizeProfileId(targetProfileId)
            ?: return Result.failure(IllegalArgumentException("Invalid studio profile identifier."))
        val store = ensureInitialized(rawStore, currentProgress)
        if (store.profiles.size <= 1) {
            return Result.failure(IllegalStateException("At least one studio profile must remain."))
        }
        if (safeTargetId == store.activeProfileId) {
            return Result.failure(IllegalStateException("Switch to another profile before deleting the active profile."))
        }
        if (store.profiles.none { it.id == safeTargetId }) {
            return Result.failure(IllegalArgumentException("Studio profile not found."))
        }
        return Result.success(
            store.copy(profiles = store.profiles.filterNot { it.id == safeTargetId }),
        )
    }

    private fun buildUniqueProfileId(
        cleanName: String,
        existing: List<StudioProfileRecord>,
    ): String {
        val slugRaw = buildString {
            var lastHyphen = false
            cleanName.lowercase().forEach { ch ->
                if (ch in 'a'..'z' || ch in '0'..'9') {
                    append(ch)
                    lastHyphen = false
                } else if (!lastHyphen && isNotEmpty()) {
                    append('-')
                    lastHyphen = true
                }
            }
        }.trim('-').take(18).ifBlank { "studio" }

        var suffix = existing.size + 1
        while (true) {
            val candidate = sanitizeProfileId("profile-$slugRaw-$suffix") ?: "profile-studio-$suffix"
            if (existing.none { it.id == candidate }) {
                return candidate
            }
            suffix += 1
        }
    }
}
