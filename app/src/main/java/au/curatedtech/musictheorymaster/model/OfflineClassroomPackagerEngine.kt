package au.curatedtech.musictheorymaster.model

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * Pure-Kotlin Offline Classroom Assignment Packager & Anonymous Gradebook CSV Export.
 * Zero network, zero PII (COPPA/FERPA/GDPR-safe), bounded payload limits,
 * and CSV formula-injection blocking.
 */

data class ClassroomAssignmentPack(
    val packId: String,
    val title: String,
    val boardTag: String,
    val questionIds: List<String>,
)

data class AnonymousGradeEntry(
    val anonCode: String,
    val packId: String,
    val scorePct: Int,
    val tierLabel: String,
)

object OfflineClassroomPackagerEngine {
    const val MAX_PACK_ITEMS = 16
    const val MAX_PACK_BYTES = 32_768
    const val CSV_HEADER = "ANON_CODE,PACK_ID,SCORE_PCT,TIER,CHECKSUM_8"

    private val ANON_CODE_REGEX = Regex("^[A-Z0-9_-]{3,16}$")
    private val PACK_ID_REGEX = Regex("^[A-Z0-9_-]{3,32}$")
    private val SAFE_TEXT_REGEX = Regex("^[A-Za-z0-9 ._-]{2,48}$")
    private val FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r', '\n')
    private val PII_REGEX = Regex(
        "(@|/Users/|/home/|https?://|\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b)",
        RegexOption.IGNORE_CASE,
    )

    val starterPack = ClassroomAssignmentPack(
        packId = "MTM-ABRSM5-A",
        title = "Grade 5 Intervals and Clefs",
        boardTag = "ABRSM-G5",
        questionIds = listOf("abrsm_alto_middle_c", "abrsm_tenor_clef_anchor", "abrsm_g5_to_g6_figured_64"),
    )

    val starterEntries = listOf(
        AnonymousGradeEntry("STU-042", "MTM-ABRSM5-A", 87, "Distinction"),
        AnonymousGradeEntry("STU-108", "MTM-ABRSM5-A", 80, "Merit"),
    )

    fun validateAnonCode(raw: String): String {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "Anonymous student code cannot be empty." }
        require(trimmed[0] !in FORMULA_PREFIXES) { "Blocked unsafe CSV formula prefix in code." }
        require(!PII_REGEX.containsMatchIn(trimmed)) { "Blocked PII pattern in classroom code." }
        val normalized = trimmed.uppercase()
        require(ANON_CODE_REGEX.matches(normalized)) {
            "Use 3-16 uppercase letters, digits, hyphens, or underscores only (e.g. STU-042)."
        }
        return normalized
    }

    fun validatePackId(raw: String): String {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty() && trimmed[0] !in FORMULA_PREFIXES) { "Invalid pack id." }
        val normalized = trimmed.uppercase()
        require(PACK_ID_REGEX.matches(normalized)) { "Pack ID must match ^[A-Z0-9_-]{3,32}$." }
        return normalized
    }

    fun sanitizeSafeCell(raw: String, fieldName: String): String {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "$fieldName cannot be empty." }
        require(trimmed[0] !in FORMULA_PREFIXES) { "Blocked formula injection prefix in $fieldName." }
        require(!PII_REGEX.containsMatchIn(trimmed)) { "Blocked PII in $fieldName." }
        require(SAFE_TEXT_REGEX.matches(trimmed)) { "Disallowed characters in $fieldName." }
        return trimmed
    }

    fun encodeAssignmentPackJson(pack: ClassroomAssignmentPack): String {
        val packId = validatePackId(pack.packId)
        val title = sanitizeSafeCell(pack.title, "title")
        val boardTag = sanitizeSafeCell(pack.boardTag, "boardTag")
        val items = pack.questionIds.map { validatePackId(it) }
        require(items.isNotEmpty() && items.size <= MAX_PACK_ITEMS) {
            "Assignment pack must contain 1..$MAX_PACK_ITEMS items."
        }
        val itemsJson = items.joinToString(", ") { "\"$it\"" }
        val canonical = "$packId|$title|$boardTag|${items.joinToString(",")}"
        val shaHex = sha256Hex(canonical).take(16)
        val json = """
            |{
            |  "formatVersion": "MTM_CLASSROOM_PACK_V1",
            |  "packId": "$packId",
            |  "title": "$title",
            |  "boardTag": "$boardTag",
            |  "questionIds": [$itemsJson],
            |  "digest16": "$shaHex"
            |}
        """.trimMargin() + "\n"
        require(json.toByteArray(StandardCharsets.UTF_8).size <= MAX_PACK_BYTES) {
            "Classroom pack exceeds $MAX_PACK_BYTES byte cap."
        }
        return json
    }

    fun exportAnonymousGradebookCsv(entries: List<AnonymousGradeEntry>): String {
        require(entries.isNotEmpty() && entries.size <= MAX_PACK_ITEMS * 4) {
            "Gradebook entries out of safe bounds."
        }
        val sb = StringBuilder()
        sb.append(CSV_HEADER).append('\n')
        for (entry in entries) {
            val code = validateAnonCode(entry.anonCode)
            val packId = validatePackId(entry.packId)
            val scorePct = entry.scorePct.coerceIn(0, 100)
            val tier = sanitizeSafeCell(entry.tierLabel, "tier")
            val rowCanonical = "$code|$packId|$scorePct|$tier"
            val tag8 = sha256Hex(rowCanonical).take(8)
            sb.append(code)
                .append(',')
                .append(packId)
                .append(',')
                .append(scorePct)
                .append(',')
                .append(tier)
                .append(',')
                .append(tag8)
                .append('\n')
        }
        return sb.toString()
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
