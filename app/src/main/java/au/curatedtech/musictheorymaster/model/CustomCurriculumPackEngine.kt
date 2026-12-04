package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Pure-Kotlin Offline Plain-Text Custom Curriculum Extensibility Engine (`MTM_LESSON_V1`).
 * Enforces strict schema bounds (<= 12 drills, <= 32 KiB), zero-PII and zero-scripting gates,
 * RFC-6962 SHA-256 Merkle root sealing, and computes the canonical Phase 6 (v27) 6-runtime parity vector.
 */

data class CustomLessonDrill(
    val id: String,
    val title: String,
    val keySignature: String,
    val romanPrompt: String,
    val midiNotes: List<Int>,
    val bpm: Int,
)

data class SealedCurriculumPack(
    val formatVersion: String,
    val packId: String,
    val merkleRootHex: String,
    val drills: List<CustomLessonDrill>,
    val parityToken: String,
)

object CustomCurriculumPackEngine {

    const val FORMAT_VERSION = "MTM_LESSON_V1"
    const val MAX_DRILLS = 12
    const val MAX_PACK_BYTES = 32_768
    const val EXPECTED_PHASE6_PARITY =
        "YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8"

    private val idPattern = Regex("^[a-z0-9_-]{2,40}$")
    private val forbiddenPattern = Regex(
        "(<script|javascript:|eval\\s*\\(|new\\s+Function|https?://|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|/var/|/tmp/|\\||[\\u0000-\\u001F\\u007F\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069])",
        RegexOption.IGNORE_CASE,
    )

    fun starterDrills(): List<CustomLessonDrill> = listOf(
        CustomLessonDrill(
            id = "dorian_iv",
            title = "Dorian Raised-6th Spotter",
            keySignature = "D Dorian",
            romanPrompt = "i - IV",
            midiNotes = listOf(62, 65, 69, 67, 71, 74),
            bpm = 96,
        ),
        CustomLessonDrill(
            id = "mixolydian_bvii",
            title = "Mixolydian Subtonic Cadence",
            keySignature = "G Mixolydian",
            romanPrompt = "I - bVII - I",
            midiNotes = listOf(67, 71, 74, 65, 69, 72),
            bpm = 104,
        ),
    )

    fun canonicalDrillPayload(drill: CustomLessonDrill): String =
        "${drill.id}|${drill.title}|${drill.keySignature}|${drill.romanPrompt}|${drill.midiNotes.joinToString(",")}|${drill.bpm}"

    fun validateDrill(drill: CustomLessonDrill): Result<Unit> {
        if (!idPattern.matches(drill.id)) {
            return Result.failure(IllegalArgumentException("Invalid drill id: ${drill.id}"))
        }
        val fields = listOf(drill.title, drill.keySignature, drill.romanPrompt)
        for (f in fields) {
            if (f.isBlank() || f.length > 80 || forbiddenPattern.containsMatchIn(f)) {
                return Result.failure(IllegalArgumentException("Disallowed PII, script, or delimiter in lesson field."))
            }
        }
        if (drill.midiNotes.isEmpty() || drill.midiNotes.size > 24 || drill.midiNotes.any { it !in 21..108 }) {
            return Result.failure(IllegalArgumentException("MIDI notes out of bounds."))
        }
        if (drill.bpm !in 30..240) {
            return Result.failure(IllegalArgumentException("BPM out of bounds."))
        }
        return Result.success(Unit)
    }

    fun computeMerkleRootHex(drills: List<CustomLessonDrill>): Result<String> {
        if (drills.isEmpty() || drills.size > MAX_DRILLS) {
            return Result.failure(IllegalArgumentException("Lesson pack must contain 1..$MAX_DRILLS drills."))
        }
        val seenIds = HashSet<String>()
        val leaves = ArrayList<ByteArray>(drills.size)
        for (d in drills) {
            validateDrill(d).onFailure { return Result.failure(it) }
            if (!seenIds.add(d.id)) {
                return Result.failure(IllegalArgumentException("Duplicate drill id: ${d.id}"))
            }
            leaves.add(hashLeaf("${d.id}.lesson", canonicalDrillPayload(d).toByteArray(Charsets.UTF_8)))
        }
        var level: List<ByteArray> = leaves
        while (level.size > 1) {
            val next = ArrayList<ByteArray>((level.size + 1) / 2)
            var idx = 0
            while (idx < level.size) {
                if (idx + 1 < level.size) {
                    next.add(hashInternal(level[idx], level[idx + 1]))
                } else {
                    next.add(level[idx])
                }
                idx += 2
            }
            level = next
        }
        return Result.success(level[0].joinToString("") { "%02x".format(it.toInt() and 0xFF) })
    }

    fun sealPack(
        packId: String = "modal_ear_pack_01",
        drills: List<CustomLessonDrill> = starterDrills(),
    ): Result<SealedCurriculumPack> {
        if (!idPattern.matches(packId)) {
            return Result.failure(IllegalArgumentException("Invalid packId"))
        }
        val rootHex = computeMerkleRootHex(drills).getOrElse { return Result.failure(it) }
        return Result.success(
            SealedCurriculumPack(
                formatVersion = FORMAT_VERSION,
                packId = packId,
                merkleRootHex = rootHex,
                drills = drills,
                parityToken = "$FORMAT_VERSION-${drills.size}d-${rootHex.take(12)}",
            ),
        )
    }

    fun encodePackPlainText(pack: SealedCurriculumPack): String = buildString {
        appendLine("FORMAT=$FORMAT_VERSION")
        appendLine("PACK_ID=${pack.packId}")
        appendLine("MERKLE_ROOT=${pack.merkleRootHex}")
        pack.drills.forEach { d ->
            appendLine("DRILL=${canonicalDrillPayload(d)}")
        }
    }

    fun decodeAndVerifyPlainText(raw: String): Result<SealedCurriculumPack> {
        val bytes = raw.toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty() || bytes.size > MAX_PACK_BYTES) {
            return Result.failure(IllegalArgumentException("Lesson pack exceeds $MAX_PACK_BYTES byte limit."))
        }
        var fmt = ""
        var packId = ""
        var expectedRoot = ""
        val drills = mutableListOf<CustomLessonDrill>()
        raw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            when {
                line.startsWith("FORMAT=") -> fmt = line.removePrefix("FORMAT=")
                line.startsWith("PACK_ID=") -> packId = line.removePrefix("PACK_ID=")
                line.startsWith("MERKLE_ROOT=") -> expectedRoot = line.removePrefix("MERKLE_ROOT=")
                line.startsWith("DRILL=") -> {
                    val parts = line.removePrefix("DRILL=").split("|")
                    if (parts.size != 6) {
                        return Result.failure(IllegalArgumentException("Malformed DRILL record."))
                    }
                    val notes = parts[4].split(",").mapNotNull { it.trim().toIntOrNull() }
                    val bpm = parts[5].trim().toIntOrNull()
                        ?: return Result.failure(IllegalArgumentException("Invalid drill BPM."))
                    drills.add(CustomLessonDrill(parts[0], parts[1], parts[2], parts[3], notes, bpm))
                }
                else -> return Result.failure(IllegalArgumentException("Unknown directive in lesson pack."))
            }
        }
        if (fmt != FORMAT_VERSION) {
            return Result.failure(IllegalArgumentException("Unsupported lesson format: $fmt"))
        }
        val sealed = sealPack(packId, drills).getOrElse { return Result.failure(it) }
        val ok = MessageDigest.isEqual(
            expectedRoot.lowercase().toByteArray(Charsets.UTF_8),
            sealed.merkleRootHex.lowercase().toByteArray(Charsets.UTF_8),
        )
        if (!ok) {
            return Result.failure(IllegalArgumentException("Lesson pack Merkle verification failed (tampered payload)."))
        }
        return Result.success(sealed)
    }

    fun computePhase6ParityVector(): String {
        val t1 = MonophonicPitchYinEngine.analyzePeriod(48_000, 109, 48, 69).parityToken
        val t2 = RiyazSightSingingGraderEngine.gradeContour(listOf(2, -3, 48, 52, 4, -2, 3, -1)).parityToken
        val t3 = SafWavTimeStretchLooperEngine.planStretch(48_000, 75, -2).parityToken
        val t4 = ActiveTranscriptionWorkbookEngine.auditWorkbook().parityToken
        val t5 = FastMixerLowLatencyEngine.evaluateBurstProfile(48_000, 192).parityToken
        val t6 = MultiSystemAcousticTunerEngine.evaluateCentReading(383, TunerSystemMode.TURKISH_53_EDO).parityToken
        val t7 = OnsetNoiseGuardEngine.analyzeEnvelope(listOf(8, 9, 85, 12, 10, 92, 11, 88), 40, 2, 145, 9).parityToken
        val t8 = sealPack().getOrThrow().parityToken
        return listOf(t1, t2, t3, t4, t5, t6, t7, t8).joinToString("|")
    }

    private fun hashLeaf(label: String, payload: ByteArray): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(0x00.toByte())
        md.update(label.toByteArray(Charsets.UTF_8))
        md.update(0x00.toByte())
        md.update(payload)
        return md.digest()
    }

    private fun hashInternal(left: ByteArray, right: ByteArray): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(0x01.toByte())
        md.update(left)
        md.update(right)
        return md.digest()
    }
}
