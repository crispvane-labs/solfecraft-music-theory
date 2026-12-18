package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MockExamScorer
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.ProgressionBuilderEngine
import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import au.curatedtech.musictheorymaster.model.ShortcutKeysEngine
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.time.LocalDate

sealed interface BackupImportResult {
    data class Success(
        val progress: UserProgress,
        val warnings: List<String> = emptyList(),
        val integrityVerified: Boolean = false,
        val integrityTampered: Boolean = false,
    ) : BackupImportResult

    data class Failure(
        val reason: String,
    ) : BackupImportResult
}

/**
 * Zero-dependency pure-Kotlin JSON serializer and validating parser for local progress backups.
 * Enforces file size limits, JSON nesting depth limits, schema allowlists, and numeric bounds.
 */
object ProgressBackupCodec {

    const val BACKUP_APP_ID = "au.curatedtech.musictheorymaster"
    const val BACKUP_SCHEMA_VERSION = 1
    const val MAX_BACKUP_BYTES = 262_144
    const val MAX_JSON_DEPTH = 8
    const val MAX_PRACTICED_DATES = 400
    private const val MAX_ELEMENTS_PER_CONTAINER = 512

    fun readBoundedUtf8(
        inputStream: InputStream,
        maxBytes: Int = MAX_BACKUP_BYTES,
    ): Result<String> = runCatching {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = inputStream.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException("Backup file exceeds the ${maxBytes / 1024} KB safety limit.")
            }
            out.write(buf, 0, read)
        }
        out.toString(Charsets.UTF_8.name())
    }

    fun encode(progress: UserProgress): String {
        val sb = StringBuilder(2048)
        sb.append("{\n")
        appendField(sb, "appId", BACKUP_APP_ID, comma = true)
        appendField(sb, "schemaVersion", BACKUP_SCHEMA_VERSION, comma = true)
        appendField(sb, "learnerName", LearnerProfileSanitizer.sanitizeLearnerName(progress.learnerName), comma = true)
        appendField(sb, "xpTotal", progress.xpTotal.coerceAtLeast(0), comma = true)
        appendField(sb, "dailyXpEarned", progress.dailyXpEarned.coerceAtLeast(0), comma = true)
        appendField(sb, "dailyTargetXp", progress.dailyTargetXp, comma = true)
        appendField(sb, "dailyExercisesDone", progress.dailyExercisesDone.coerceAtLeast(0), comma = true)
        appendField(sb, "streakDays", progress.streakDays.coerceAtLeast(0), comma = true)
        appendField(sb, "notesIdentified", progress.notesIdentified.coerceAtLeast(0), comma = true)
        appendField(sb, "scalesMastered", progress.scalesMastered.coerceAtLeast(0), comma = true)
        appendField(sb, "earCorrect", progress.earCorrect.coerceAtLeast(0), comma = true)
        appendField(sb, "earTotal", progress.earTotal.coerceAtLeast(0), comma = true)
        appendField(sb, "currentScaleStepIndex", progress.currentScaleStepIndex.coerceAtLeast(0), comma = true)
        appendField(sb, "soundEnabled", progress.soundEnabled, comma = true)
        appendField(sb, "chimesEnabled", progress.chimesEnabled, comma = true)
        appendField(sb, "hapticsEnabled", progress.hapticsEnabled, comma = true)
        appendField(sb, "activeLessonId", progress.activeLessonId, comma = true)
        appendStringArrayField(sb, "completedLessonIds", progress.completedLessonIds.sorted(), comma = true)
        appendIntMapField(sb, "lessonSteps", progress.lessonSteps, comma = true)
        appendField(sb, "activeKeyId", progress.activeKeyId, comma = true)
        appendIntMapField(sb, "transposedSteps", progress.transposedSteps, comma = true)
        appendField(sb, "synthVoiceId", progress.synthVoiceId, comma = true)
        appendField(sb, "staffClefModeId", progress.staffClefModeId, comma = true)
        appendField(sb, "keyLabelModeId", progress.keyLabelModeId, comma = true)
        appendField(sb, "bestSpeedScore", progress.bestSpeedScore.coerceIn(0, 10), comma = true)
        appendField(sb, "bestSpeedAccuracy", progress.bestSpeedAccuracy.coerceIn(0, 100), comma = true)
        appendField(sb, "reminderEnabled", progress.reminderEnabled, comma = true)
        appendField(sb, "reminderHour", progress.reminderHour.coerceIn(0, 23), comma = true)
        appendField(sb, "reminderMinute", progress.reminderMinute.coerceIn(0, 59), comma = true)
        appendField(sb, "lastPracticeDateIso", progress.lastPracticeDateIso, comma = true)
        appendField(sb, "dailyCounterDateIso", progress.dailyCounterDateIso, comma = true)
        appendStringArrayField(
            sb,
            "practicedDatesIso",
            progress.practicedDatesIso.sortedDescending().take(MAX_PRACTICED_DATES),
            comma = true,
        )
        appendField(sb, "metronomeTimeSignatureId", progress.metronomeTimeSignatureId, comma = true)
        appendField(sb, "bestRhythmAccuracy", progress.bestRhythmAccuracy.coerceIn(0, 100), comma = true)
        appendField(sb, "rhythmDrillsCompleted", progress.rhythmDrillsCompleted.coerceAtLeast(0), comma = true)
        appendField(sb, "bestDictationAccuracy", progress.bestDictationAccuracy.coerceIn(0, 100), comma = true)
        appendField(sb, "bestRhythmCombo", progress.bestRhythmCombo.coerceAtLeast(0), comma = true)
        appendStringArrayField(sb, "completedTwoBarIds", progress.completedTwoBarIds.sorted(), comma = true)
        appendField(sb, "weakSpots", WeakSpotTracker.encode(progress.weakSpotRecords), comma = true)
        appendField(sb, "bestExamScores", MockExamScorer.encodeExamScores(progress.bestExamScores), comma = true)
        appendField(
            sb,
            "customProgressions",
            ProgressionBuilderEngine.encodePresets(progress.savedCustomProgressions),
            comma = true,
        )
        appendField(
            sb,
            "customDecks",
            CustomStudyDeckEngine.encodeDecksCompact(progress.savedCustomDecks),
            comma = true,
        )
        appendField(sb, "concertA4Hz", progress.concertA4Hz.coerceIn(415, 444), comma = true)
        appendStringArrayField(
            sb,
            "pinnedFeatureIds",
            progress.pinnedFeatureIds.mapNotNull(PinnedFeaturesCodec::sanitizeId).distinct().take(500),
            comma = true,
        )
        appendField(
            sb,
            "shortcutKeyBindings",
            ShortcutKeysEngine.encode(progress.shortcutKeyBindings),
            comma = true,
        )
        appendField(sb, "themeModeId", AppThemeMode.byId(progress.themeModeId).id, comma = false)
        sb.append("\n}")
        val bodyMap = JsonScanner(sb.toString()).parseRootObject()
        val digestHex = sha256Hex(canonicalJsonValue(bodyMap))
        val lastBraceIdx = sb.lastIndexOf('}')
        val withChecksum = StringBuilder(sb.length + 110)
        withChecksum.append(sb, 0, lastBraceIdx)
        if (lastBraceIdx > 0 && sb[lastBraceIdx - 1] != '\n') {
            withChecksum.append('\n')
        } else if (withChecksum.isNotEmpty() && withChecksum[withChecksum.length - 1] == '\n') {
            withChecksum.setLength(withChecksum.length - 1)
        }
        withChecksum.append(",\n  ").append(escapeJsonString("integritySha256")).append(": ")
            .append(escapeJsonString(digestHex)).append("\n}")
        return withChecksum.toString()
    }

    fun decodeAndValidate(
        rawJson: String,
        requireValidChecksum: Boolean = false,
    ): BackupImportResult {
        if (rawJson.isBlank()) {
            return BackupImportResult.Failure("Backup file is empty.")
        }
        val byteLen = rawJson.toByteArray(Charsets.UTF_8).size
        if (byteLen > MAX_BACKUP_BYTES) {
            return BackupImportResult.Failure("Backup exceeds maximum allowed size (${MAX_BACKUP_BYTES / 1024} KB).")
        }

        val root = try {
            JsonScanner(rawJson).parseRootObject()
        } catch (ex: IllegalArgumentException) {
            return BackupImportResult.Failure(ex.message ?: "Invalid JSON syntax.")
        }

        val appId = root["appId"] as? String
        if (appId != BACKUP_APP_ID) {
            return BackupImportResult.Failure("Unrecognized backup app identifier.")
        }
        val schemaVersion = (root["schemaVersion"] as? Number)?.toInt()
        if (schemaVersion != BACKUP_SCHEMA_VERSION) {
            return BackupImportResult.Failure("Unsupported backup schema version ($schemaVersion).")
        }

        val declaredChecksum = (root["integritySha256"] as? String)?.trim()?.lowercase()
        val expectedChecksum = sha256Hex(
            canonicalJsonValue(root.filterKeys { it != "integritySha256" }),
        )
        val checksumValidFormat = declaredChecksum != null &&
            declaredChecksum.length == 64 &&
            declaredChecksum.all { it in '0'..'9' || it in 'a'..'f' }
        val integrityVerified = checksumValidFormat && MessageDigest.isEqual(
            declaredChecksum!!.toByteArray(Charsets.US_ASCII),
            expectedChecksum.toByteArray(Charsets.US_ASCII),
        )
        val integrityTampered = declaredChecksum != null && !integrityVerified

        if (requireValidChecksum) {
            if (declaredChecksum == null) {
                return BackupImportResult.Failure("Backup file lacks a SHA-256 integrity checksum.")
            }
            if (!integrityVerified) {
                return BackupImportResult.Failure("Backup SHA-256 integrity check failed: file was modified or corrupted.")
            }
        }

        val warnings = mutableListOf<String>()
        if (integrityTampered) {
            warnings.add("SHA-256 checksum mismatch")
        }
        val validLessonIds = MusicTheoryCatalog.curriculumLessons.map { it.id }.toSet()
        val validKeyIds = MusicTheoryCatalog.transpositionKeys.map { it.id }.toSet()
        val validTwoBarIds = RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet()

        fun intField(key: String, default: Int, min: Int, max: Int): Int {
            val num = (root[key] as? Number)?.toLong() ?: return default
            val clamped = num.coerceIn(min.toLong(), max.toLong()).toInt()
            if (clamped.toLong() != num) warnings.add("$key clamped to valid range")
            return clamped
        }

        fun boolField(key: String, default: Boolean): Boolean =
            (root[key] as? Boolean) ?: default

        fun strField(key: String, default: String): String =
            (root[key] as? String) ?: default

        fun isoDateField(key: String): String {
            val raw = strField(key, "").trim()
            if (raw.isEmpty()) return ""
            return runCatching { LocalDate.parse(raw).toString() }.getOrElse {
                warnings.add("Ignored invalid $key")
                ""
            }
        }

        val rawCompletedLessons = (root["completedLessonIds"] as? List<*>)
            ?.filterIsInstance<String>()
            ?.filter { it in validLessonIds }
            ?.toSet()
            ?: emptySet()

        val rawTwoBarIds = (root["completedTwoBarIds"] as? List<*>)
            ?.filterIsInstance<String>()
            ?.filter { it in validTwoBarIds }
            ?.toSet()
            ?: emptySet()

        val rawPracticedDates = (root["practicedDatesIso"] as? List<*>)
            ?.filterIsInstance<String>()
            ?.mapNotNull { candidate -> runCatching { LocalDate.parse(candidate.trim()).toString() }.getOrNull() }
            ?.distinct()
            ?.sortedDescending()
            ?.take(MAX_PRACTICED_DATES)
            ?.toSet()
            ?: emptySet()

        val rawLessonStepsObj = root["lessonSteps"] as? Map<*, *>
        val validatedLessonSteps = buildMap {
            MusicTheoryCatalog.curriculumLessons.forEach { lesson ->
                val rawStep = (rawLessonStepsObj?.get(lesson.id) as? Number)?.toInt()
                if (rawStep != null) {
                    put(lesson.id, rawStep.coerceIn(0, lesson.steps.size))
                }
            }
        }

        val rawTransposedObj = root["transposedSteps"] as? Map<*, *>
        val validatedTransposedSteps = buildMap {
            MusicTheoryCatalog.curriculumLessons.filter { it.supportsTransposition }.forEach { lesson ->
                MusicTheoryCatalog.transpositionKeys.filter { it.id != "C" }.forEach { key ->
                    val mapKey = "${lesson.id}_${key.id}"
                    val rawStep = (rawTransposedObj?.get(mapKey) as? Number)?.toInt()
                    if (rawStep != null) {
                        put(mapKey, rawStep.coerceIn(0, lesson.steps.size))
                    }
                }
            }
        }

        val earTotal = intField("earTotal", 0, 0, 10_000_000)
        val earCorrect = intField("earCorrect", 0, 0, earTotal.coerceAtLeast(0))
        val goalPreset = DailyGoalPreset.fromXp(intField("dailyTargetXp", DailyGoalPreset.Regular.xpTarget, 30, 120))

        val requestedActiveLesson = strField("activeLessonId", "unit_3_major_scale")
        val activeLessonId = if (requestedActiveLesson in validLessonIds) requestedActiveLesson else "unit_3_major_scale"

        val requestedActiveKey = strField("activeKeyId", "C")
        val activeKeyId = if (requestedActiveKey in validKeyIds) requestedActiveKey else "C"

        val weakSpotsRaw = strField("weakSpots", "")
        val weakSpotRecords = WeakSpotTracker.decode(weakSpotsRaw)
        val bestExamScores = MockExamScorer.decodeExamScores(strField("bestExamScores", ""))
        val savedCustomProgressions = ProgressionBuilderEngine.decodePresets(strField("customProgressions", ""))
        val savedCustomDecks = CustomStudyDeckEngine.decodeDecksCompact(strField("customDecks", ""))

        val rawPinnedFeatureIds = (root["pinnedFeatureIds"] as? List<*>)
            ?.filterIsInstance<String>()
            ?.mapNotNull(PinnedFeaturesCodec::sanitizeId)
            ?.distinct()
            ?.take(500)
            ?: emptyList()
        val shortcutKeyBindings = ShortcutKeysEngine.decode(strField("shortcutKeyBindings", ""))

        val progress = UserProgress(
            xpTotal = intField("xpTotal", 0, 0, 10_000_000),
            dailyXpEarned = intField("dailyXpEarned", 0, 0, 100_000),
            dailyTargetXp = goalPreset.xpTarget,
            dailyExercisesDone = intField("dailyExercisesDone", 0, 0, 10_000),
            dailyTargetExercises = goalPreset.exerciseTarget,
            streakDays = intField("streakDays", 0, 0, 10_000),
            notesIdentified = intField("notesIdentified", 0, 0, 10_000_000),
            scalesMastered = intField("scalesMastered", 0, 0, 100_000),
            earCorrect = earCorrect,
            earTotal = earTotal,
            currentScaleStepIndex = intField("currentScaleStepIndex", 0, 0, 20),
            soundEnabled = boolField("soundEnabled", true),
            chimesEnabled = boolField("chimesEnabled", true),
            hapticsEnabled = boolField("hapticsEnabled", true),
            activeLessonId = activeLessonId,
            completedLessonIds = rawCompletedLessons,
            lessonSteps = validatedLessonSteps,
            activeKeyId = activeKeyId,
            transposedSteps = validatedTransposedSteps,
            synthVoiceId = SynthVoice.byId(strField("synthVoiceId", SynthVoice.AcousticGrand.id)).id,
            bestSpeedScore = intField("bestSpeedScore", 0, 0, 10),
            bestSpeedAccuracy = intField("bestSpeedAccuracy", 0, 0, 100),
            reminderEnabled = boolField("reminderEnabled", false),
            reminderHour = intField("reminderHour", 19, 0, 23),
            reminderMinute = intField("reminderMinute", 30, 0, 59),
            lastPracticeDateIso = isoDateField("lastPracticeDateIso"),
            dailyCounterDateIso = isoDateField("dailyCounterDateIso"),
            practicedDatesIso = rawPracticedDates,
            metronomeTimeSignatureId = MetronomeTimeSignature.byId(
                strField("metronomeTimeSignatureId", MetronomeTimeSignature.FourFour.id),
            ).id,
            bestRhythmAccuracy = intField("bestRhythmAccuracy", 0, 0, 100),
            rhythmDrillsCompleted = intField("rhythmDrillsCompleted", 0, 0, 1_000_000),
            bestDictationAccuracy = intField("bestDictationAccuracy", 0, 0, 100),
            bestRhythmCombo = intField("bestRhythmCombo", 0, 0, 1_000),
            completedTwoBarIds = rawTwoBarIds,
            staffClefModeId = StaffClefMode.byId(strField("staffClefModeId", StaffClefMode.Treble.id)).id,
            learnerName = LearnerProfileSanitizer.sanitizeLearnerName(strField("learnerName", "")),
            keyLabelModeId = KeyLabelMode.byId(strField("keyLabelModeId", KeyLabelMode.All.id)).id,
            weakSpotRecords = weakSpotRecords,
            bestExamScores = bestExamScores,
            savedCustomProgressions = savedCustomProgressions,
            savedCustomDecks = savedCustomDecks,
            concertA4Hz = intField("concertA4Hz", 440, 415, 444),
            themeModeId = AppThemeMode.byId(strField("themeModeId", AppThemeMode.MidnightDark.id)).id,
            pinnedFeatureIds = rawPinnedFeatureIds,
            shortcutKeyBindings = shortcutKeyBindings,
        )

        return BackupImportResult.Success(
            progress = progress,
            warnings = warnings,
            integrityVerified = integrityVerified,
            integrityTampered = integrityTampered,
        )
    }

    private fun sha256Hex(canonicalPayload: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonicalPayload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun canonicalJsonValue(value: Any?): String = when (value) {
        null -> "null"
        is Boolean -> value.toString()
        is Long -> value.toString()
        is Int -> value.toString()
        is Number -> value.toString()
        is String -> escapeJsonString(value)
        is List<*> -> value.joinToString(prefix = "[", postfix = "]", separator = ",") { canonicalJsonValue(it) }
        is Map<*, *> -> {
            value.entries
                .mapNotNull { (k, v) -> (k as? String)?.let { it to v } }
                .sortedBy { it.first }
                .joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
                    "${escapeJsonString(k)}:${canonicalJsonValue(v)}"
                }
        }
        else -> escapeJsonString(value.toString())
    }

    private fun escapeJsonString(value: String): String {
        val out = StringBuilder(value.length + 4)
        out.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        out.append(String.format("\\u%04x", ch.code))
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        out.append('"')
        return out.toString()
    }

    private fun appendField(sb: StringBuilder, key: String, value: String, comma: Boolean) {
        sb.append("  ").append(escapeJsonString(key)).append(": ").append(escapeJsonString(value))
        if (comma) sb.append(",\n")
    }

    private fun appendField(sb: StringBuilder, key: String, value: Int, comma: Boolean) {
        sb.append("  ").append(escapeJsonString(key)).append(": ").append(value)
        if (comma) sb.append(",\n")
    }

    private fun appendField(sb: StringBuilder, key: String, value: Boolean, comma: Boolean) {
        sb.append("  ").append(escapeJsonString(key)).append(": ").append(value)
        if (comma) sb.append(",\n")
    }

    private fun appendStringArrayField(sb: StringBuilder, key: String, items: List<String>, comma: Boolean) {
        sb.append("  ").append(escapeJsonString(key)).append(": [")
        items.forEachIndexed { idx, item ->
            if (idx > 0) sb.append(", ")
            sb.append(escapeJsonString(item))
        }
        sb.append("]")
        if (comma) sb.append(",\n")
    }

    private fun appendIntMapField(sb: StringBuilder, key: String, map: Map<String, Int>, comma: Boolean) {
        sb.append("  ").append(escapeJsonString(key)).append(": {")
        val entries = map.entries.sortedBy { it.key }
        entries.forEachIndexed { idx, entry ->
            if (idx > 0) sb.append(", ")
            sb.append(escapeJsonString(entry.key)).append(": ").append(entry.value.coerceAtLeast(0))
        }
        sb.append("}")
        if (comma) sb.append(",\n")
    }

    private class JsonScanner(private val src: String) {
        private var pos = 0

        fun parseRootObject(): Map<String, Any?> {
            skipWhitespace()
            val value = parseValue(depth = 1)
            skipWhitespace()
            if (pos != src.length) {
                throw IllegalArgumentException("Unexpected trailing characters in backup JSON.")
            }
            @Suppress("UNCHECKED_CAST")
            return value as? Map<String, Any?>
                ?: throw IllegalArgumentException("Backup root must be a JSON object.")
        }

        private fun parseValue(depth: Int): Any? {
            if (depth > MAX_JSON_DEPTH) {
                throw IllegalArgumentException("Backup JSON nesting exceeds maximum safe depth ($MAX_JSON_DEPTH).")
            }
            skipWhitespace()
            if (pos >= src.length) throw IllegalArgumentException("Unexpected end of JSON.")
            return when (val ch = src[pos]) {
                '{' -> parseObject(depth)
                '[' -> parseArray(depth)
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected token '$ch' in JSON.")
            }
        }

        private fun parseObject(depth: Int): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val map = linkedMapOf<String, Any?>()
            if (peek() == '}') {
                pos++
                return map
            }
            var count = 0
            while (true) {
                count += 1
                if (count > MAX_ELEMENTS_PER_CONTAINER) {
                    throw IllegalArgumentException("JSON object has too many keys.")
                }
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue(depth + 1)
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' in JSON object.")
                }
            }
        }

        private fun parseArray(depth: Int): List<Any?> {
            expect('[')
            skipWhitespace()
            val list = mutableListOf<Any?>()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                if (list.size >= MAX_ELEMENTS_PER_CONTAINER) {
                    throw IllegalArgumentException("JSON array exceeds safe element limit.")
                }
                list.add(parseValue(depth + 1))
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' in JSON array.")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) throw IllegalArgumentException("Unterminated escape sequence.")
                        when (val esc = src[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > src.length) throw IllegalArgumentException("Invalid unicode escape.")
                                val hex = src.substring(pos, pos + 4)
                                pos += 4
                                val code = hex.toIntOrNull(16)
                                    ?: throw IllegalArgumentException("Invalid unicode hex '$hex'.")
                                sb.append(code.toChar())
                            }
                            else -> throw IllegalArgumentException("Unsupported escape '\\$esc'.")
                        }
                    }
                    else -> {
                        if (ch.code < 0x20) throw IllegalArgumentException("Unescaped control character in JSON string.")
                        sb.append(ch)
                    }
                }
            }
            throw IllegalArgumentException("Unterminated JSON string.")
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) {
                pos += 4
                true
            } else if (src.startsWith("false", pos)) {
                pos += 5
                false
            } else {
                throw IllegalArgumentException("Invalid boolean literal.")
            }
        }

        private fun parseNull(): Any? {
            if (src.startsWith("null", pos)) {
                pos += 4
                return null
            }
            throw IllegalArgumentException("Invalid null literal.")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            var digits = 0
            while (pos < src.length && src[pos].isDigit()) {
                pos++
                digits++
            }
            if (digits == 0) throw IllegalArgumentException("Invalid number literal.")
            var isFloat = false
            if (pos < src.length && src[pos] == '.') {
                isFloat = true
                pos++
                var frac = 0
                while (pos < src.length && src[pos].isDigit()) {
                    pos++
                    frac++
                }
                if (frac == 0) throw IllegalArgumentException("Invalid fractional number.")
            }
            if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
                var expDigits = 0
                while (pos < src.length && src[pos].isDigit()) {
                    pos++
                    expDigits++
                }
                if (expDigits == 0) throw IllegalArgumentException("Invalid exponent in number.")
            }
            val token = src.substring(start, pos)
            return if (isFloat) {
                token.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number '$token'.")
            } else {
                token.toLongOrNull() ?: token.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid integer '$token'.")
            }
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) {
                pos++
            }
        }

        private fun peek(): Char = if (pos < src.length) src[pos] else '\u0000'

        private fun expect(expected: Char) {
            if (pos >= src.length || src[pos] != expected) {
                throw IllegalArgumentException("Expected '$expected' in backup JSON.")
            }
            pos++
        }
    }
}
