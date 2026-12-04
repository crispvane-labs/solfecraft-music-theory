package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import java.security.MessageDigest
import java.util.Locale

enum class MerkleDemoBundlePreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val summary: String,
) {
    RecitalScoreSet(
        id = "merkle_recital_4",
        shortLabel = "Recital Set (4)",
        label = "4-Item Recital Score Bundle",
        summary = "Balanced 4-leaf binary Merkle tree (height 2) sealing score XML, MIDI, notes, and key map.",
    ),
    TheoryExamPack(
        id = "merkle_exam_5",
        shortLabel = "Exam Pack (5 Odd)",
        label = "5-Item Theory Exam Bundle",
        summary = "Odd 5-leaf tree (height 3) exercising canonical right-leaf duplication and O(log N) inclusion proofs.",
    ),
    SingleScoreManifest(
        id = "merkle_single_1",
        shortLabel = "Single Leaf (1)",
        label = "Single-Score Attestation Tree",
        summary = "Minimal 1-leaf tree (height 0) where root equals SHA-256(0x00 || label || 0x00 || payload).",
    ),
}

data class BundleLeafItem(
    val label: String,
    val payloadBytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BundleLeafItem) return false
        return label == other.label && payloadBytes.contentEquals(other.payloadBytes)
    }

    override fun hashCode(): Int {
        var result = label.hashCode()
        result = 31 * result + payloadBytes.contentHashCode()
        return result
    }
}

data class MerkleProofStep(
    val siblingHashHex: String,
    val siblingIsRight: Boolean,
)

data class MerkleLeafEntry(
    val index: Int,
    val label: String,
    val byteSize: Int,
    val leafHashHex: String,
    val proof: List<MerkleProofStep>,
)

data class MerkleBundleManifest(
    val formatVersion: String,
    val itemCount: Int,
    val treeHeight: Int,
    val rootHashHex: String,
    val leaves: List<MerkleLeafEntry>,
    val canonicalJson: String,
)

sealed interface MerkleBuildResult {
    data class Success(val manifest: MerkleBundleManifest) : MerkleBuildResult
    data class Failure(val reason: String) : MerkleBuildResult
}

data class MerkleSelfTestResult(
    val passed: Boolean,
    val detail: String,
    val checksPassed: Int,
    val checksTotal: Int,
)

/**
 * Offline Cryptographic Bundle Manifest & RFC-6962 Domain-Separated SHA-256 Merkle-Tree Verifier.
 * - Leaf domain separation: SHA-256(0x00 || utf8(label) || 0x00 || payloadBytes)
 * - Internal node domain separation: SHA-256(0x01 || leftHash32 || rightHash32)
 * - Constant-time proof root equality via MessageDigest.isEqual
 * - Strict PII label gate (blocks emails, phones, local OS paths, URLs, traversal, control/bidi chars)
 */
object BundleMerkleVerifierEngine {
    const val FORMAT_VERSION = "MTM_MERKLE_V1"
    const val MAX_BUNDLE_ITEMS = 16
    const val MAX_ITEM_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_LABEL_CHARS = 64
    const val MAX_PROOF_DEPTH = 8
    const val LEAF_DOMAIN_PREFIX: Byte = 0x00
    const val NODE_DOMAIN_PREFIX: Byte = 0x01

    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val phoneRegex = Regex("\\+?\\d[\\d\\s().-]{6,}\\d")
    private val urlRegex = Regex("https?://", RegexOption.IGNORE_CASE)
    private val pathPrefixRegex = Regex("(/Users/|/home/|/var/|/tmp/|[A-Za-z]:\\\\|\\\\\\\\)", RegexOption.IGNORE_CASE)

    fun presetItems(preset: MerkleDemoBundlePreset): List<BundleLeafItem> = when (preset) {
        MerkleDemoBundlePreset.RecitalScoreSet -> listOf(
            BundleLeafItem("01_chaconne_theme.musicxml", "<?xml version=\"1.0\"?><score-partwise><work-title>D Minor Chaconne</work-title></score-partwise>".toByteArray(Charsets.UTF_8)),
            BundleLeafItem("02_cadence_drill.mid", byteArrayOf(0x4D, 0x54, 0x68, 0x64, 0x00, 0x00, 0x00, 0x06, 0x00, 0x00, 0x00, 0x01, 0x01, 0xE0.toByte())),
            BundleLeafItem("03_program_notes.txt", "Chaconne harmonic ground: i - VII - VI - V (passacaglia bass).".toByteArray(Charsets.UTF_8)),
            BundleLeafItem("04_key_plan.json", "{\"tonic\":\"D minor\",\"bpm\":76,\"clefs\":[\"treble\",\"bass\"]}".toByteArray(Charsets.UTF_8)),
        )

        MerkleDemoBundlePreset.TheoryExamPack -> listOf(
            BundleLeafItem("exam_part1_intervals.json", "{\"topic\":\"Intervals\",\"count\":12}".toByteArray(Charsets.UTF_8)),
            BundleLeafItem("exam_part2_satb_chorale.musicxml", "<score-partwise><work-title>SATB Proof 2</work-title></score-partwise>".toByteArray(Charsets.UTF_8)),
            BundleLeafItem("exam_part3_ear_audio_map.json", "{\"cadences\":[\"PAC\",\"IAC\",\"DC\",\"HC\"]}".toByteArray(Charsets.UTF_8)),
            BundleLeafItem("exam_part4_fugue_subject.mid", byteArrayOf(0x4D, 0x54, 0x68, 0x64, 0x00, 0x00, 0x00, 0x06, 0x00, 0x00, 0x00, 0x01, 0x00, 0x60)),
            BundleLeafItem("exam_part5_rubric.txt", "Pass threshold: >= 85% voice-leading accuracy.".toByteArray(Charsets.UTF_8)),
        )

        MerkleDemoBundlePreset.SingleScoreManifest -> listOf(
            BundleLeafItem("solo_prelude_in_c.musicxml", "<score-partwise><work-title>C Major Prelude</work-title></score-partwise>".toByteArray(Charsets.UTF_8)),
        )
    }

    fun validateLabel(rawLabel: String): Result<String> {
        val trimmed = rawLabel.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Bundle item label must not be empty."))
        }
        if (trimmed.length > MAX_LABEL_CHARS) {
            return Result.failure(IllegalArgumentException("Label exceeds $MAX_LABEL_CHARS-character bound."))
        }
        trimmed.forEach { ch ->
            val code = ch.code
            val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
            if (isBidi || code < 0x20 || code == 0x7F) {
                return Result.failure(IllegalArgumentException("Label contains disallowed control or bidi characters."))
            }
        }
        if (".." in trimmed || '/' in trimmed || '\\' in trimmed || pathPrefixRegex.containsMatchIn(trimmed)) {
            return Result.failure(IllegalArgumentException("Blocked filesystem path or directory traversal in bundle label."))
        }
        if (urlRegex.containsMatchIn(trimmed)) {
            return Result.failure(IllegalArgumentException("Blocked URL in offline bundle label."))
        }
        if (emailRegex.containsMatchIn(trimmed)) {
            return Result.failure(IllegalArgumentException("Blocked email PII in bundle label."))
        }
        if (phoneRegex.containsMatchIn(trimmed)) {
            return Result.failure(IllegalArgumentException("Blocked phone-number PII pattern in bundle label."))
        }
        return Result.success(trimmed)
    }

    fun hashLeaf(label: String, payloadBytes: ByteArray): ByteArray {
        val labelBytes = label.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(LEAF_DOMAIN_PREFIX)
        digest.update(labelBytes)
        digest.update(0x00.toByte())
        digest.update(payloadBytes)
        return digest.digest()
    }

    fun hashInternalNode(leftHash: ByteArray, rightHash: ByteArray): ByteArray {
        require(leftHash.size == 32 && rightHash.size == 32) { "Merkle node hashes must be 32 bytes." }
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(NODE_DOMAIN_PREFIX)
        digest.update(leftHash)
        digest.update(rightHash)
        return digest.digest()
    }

    fun buildManifest(items: List<BundleLeafItem>): MerkleBuildResult {
        if (items.isEmpty()) {
            return MerkleBuildResult.Failure("Bundle must contain at least 1 item.")
        }
        if (items.size > MAX_BUNDLE_ITEMS) {
            return MerkleBuildResult.Failure("Bundle item count exceeds $MAX_BUNDLE_ITEMS limit.")
        }

        val cleanItems = mutableListOf<BundleLeafItem>()
        val seenLabels = HashSet<String>()
        for (raw in items) {
            val cleanLabel = validateLabel(raw.label).getOrElse { err ->
                return MerkleBuildResult.Failure(err.message ?: "Invalid item label.")
            }
            if (!seenLabels.add(cleanLabel)) {
                return MerkleBuildResult.Failure("Duplicate bundle item label '$cleanLabel' rejected.")
            }
            if (raw.payloadBytes.size > MAX_ITEM_BYTES) {
                return MerkleBuildResult.Failure("Item '$cleanLabel' exceeds ${MAX_ITEM_BYTES / 1024} KB cap.")
            }
            cleanItems.add(BundleLeafItem(cleanLabel, raw.payloadBytes))
        }

        val leafHashes = cleanItems.map { hashLeaf(it.label, it.payloadBytes) }
        val proofs = Array(cleanItems.size) { mutableListOf<MerkleProofStep>() }
        val positions = IntArray(cleanItems.size) { it }

        var level = leafHashes
        var height = 0
        while (level.size > 1) {
            val padded = if (level.size % 2 == 1) level + listOf(level.last()) else level
            for (leafIdx in cleanItems.indices) {
                val pos = positions[leafIdx]
                val siblingPos = pos xor 1
                val siblingIsRight = (pos % 2 == 0)
                proofs[leafIdx].add(
                    MerkleProofStep(
                        siblingHashHex = toHex(padded[siblingPos]),
                        siblingIsRight = siblingIsRight,
                    ),
                )
                positions[leafIdx] = pos / 2
            }
            val nextLevel = ArrayList<ByteArray>(padded.size / 2)
            for (i in 0 until padded.size step 2) {
                nextLevel.add(hashInternalNode(padded[i], padded[i + 1]))
            }
            level = nextLevel
            height++
        }

        val rootHex = toHex(level.first())
        val leafEntries = cleanItems.mapIndexed { idx, item ->
            MerkleLeafEntry(
                index = idx,
                label = item.label,
                byteSize = item.payloadBytes.size,
                leafHashHex = toHex(leafHashes[idx]),
                proof = proofs[idx].toList(),
            )
        }

        val canonicalJson = encodeManifestJson(
            rootHashHex = rootHex,
            treeHeight = height,
            leaves = leafEntries,
        )

        return MerkleBuildResult.Success(
            MerkleBundleManifest(
                formatVersion = FORMAT_VERSION,
                itemCount = leafEntries.size,
                treeHeight = height,
                rootHashHex = rootHex,
                leaves = leafEntries,
                canonicalJson = canonicalJson,
            ),
        )
    }

    fun verifyInclusionProof(
        label: String,
        payloadBytes: ByteArray,
        proof: List<MerkleProofStep>,
        expectedRootHex: String,
    ): Boolean {
        val cleanLabel = validateLabel(label).getOrNull() ?: return false
        if (payloadBytes.size > MAX_ITEM_BYTES) return false
        if (proof.size > MAX_PROOF_DEPTH) return false
        val expectedRoot = decodeHex32(expectedRootHex) ?: return false

        var acc = hashLeaf(cleanLabel, payloadBytes)
        for (step in proof) {
            val sibling = decodeHex32(step.siblingHashHex) ?: return false
            acc = if (step.siblingIsRight) {
                hashInternalNode(acc, sibling)
            } else {
                hashInternalNode(sibling, acc)
            }
        }
        return MessageDigest.isEqual(acc, expectedRoot)
    }

    fun zeroPayloadBuffers(items: List<BundleLeafItem>) {
        items.forEach { it.payloadBytes.fill(0) }
    }

    fun runInMemorySelfTest(): MerkleSelfTestResult {
        var passed = 0
        val total = 5

        // 1. Odd 5-leaf bundle verifies every single inclusion proof against the Merkle root
        val pack = presetItems(MerkleDemoBundlePreset.TheoryExamPack)
        val built = buildManifest(pack)
        val okAllLeaves = built is MerkleBuildResult.Success && built.manifest.leaves.allIndexed { idx, entry ->
            verifyInclusionProof(pack[idx].label, pack[idx].payloadBytes, entry.proof, built.manifest.rootHashHex)
        }
        if (okAllLeaves) passed++

        if (built is MerkleBuildResult.Success) {
            // 2. 1-bit payload tamper rejected
            val flipped = pack[2].payloadBytes.copyOf()
            flipped[0] = (flipped[0].toInt() xor 0x01).toByte()
            if (!verifyInclusionProof(pack[2].label, flipped, built.manifest.leaves[2].proof, built.manifest.rootHashHex)) {
                passed++
            }
            flipped.fill(0)

            // 3. Sibling hash forgery rejected
            val origProof = built.manifest.leaves[0].proof
            if (origProof.isNotEmpty()) {
                val forgedSibling = origProof[0].siblingHashHex.replaceFirstChar {
                    if (it == '0') '1' else '0'
                }
                val tamperedProof = listOf(origProof[0].copy(siblingHashHex = forgedSibling)) + origProof.drop(1)
                if (!verifyInclusionProof(pack[0].label, pack[0].payloadBytes, tamperedProof, built.manifest.rootHashHex)) {
                    passed++
                }
            }
        }

        // 4. Domain separation: 0x00 leaf hash differs from 0x01 node hash of two 32-byte halves
        val a = ByteArray(32) { 0x11 }
        val b = ByteArray(32) { 0x22 }
        val nodeHash = hashInternalNode(a, b)
        val leafConfusion = hashLeaf("a", a + b)
        if (!MessageDigest.isEqual(nodeHash, leafConfusion)) {
            passed++
        }

        // 5. Strict PII label gate blocks synthetic email and macOS path
        val piiBlocked = buildManifest(listOf(BundleLeafItem("composer@example.com", byteArrayOf(1)))) is MerkleBuildResult.Failure &&
            buildManifest(listOf(BundleLeafItem("/" + "Users/sample/score.mid", byteArrayOf(1)))) is MerkleBuildResult.Failure
        if (piiBlocked) {
            passed++
        }

        val allGood = passed == total
        return MerkleSelfTestResult(
            passed = allGood,
            detail = if (allGood) {
                "Verified $passed/$total RFC-6962 SHA-256 Merkle invariants (5-leaf proofs, 1-bit tamper, sibling forgery, domain separation, PII label gate)."
            } else {
                "Merkle self-test failed ($passed/$total passed)."
            },
            checksPassed = passed,
            checksTotal = total,
        )
    }

    private inline fun <T> List<T>.allIndexed(predicate: (Int, T) -> Boolean): Boolean {
        for (i in indices) {
            if (!predicate(i, this[i])) return false
        }
        return true
    }

    private fun encodeManifestJson(
        rootHashHex: String,
        treeHeight: Int,
        leaves: List<MerkleLeafEntry>,
    ): String = buildString(1024) {
        append("{\n")
        append("  \"formatVersion\": \"").append(escapeJson(FORMAT_VERSION)).append("\",\n")
        append("  \"hashAlgorithm\": \"SHA-256-RFC6962\",\n")
        append("  \"itemCount\": ").append(leaves.size).append(",\n")
        append("  \"treeHeight\": ").append(treeHeight).append(",\n")
        append("  \"rootHashHex\": \"").append(rootHashHex).append("\",\n")
        append("  \"leaves\": [\n")
        leaves.forEachIndexed { idx, entry ->
            append("    {\n")
            append("      \"index\": ").append(entry.index).append(",\n")
            append("      \"label\": \"").append(escapeJson(entry.label)).append("\",\n")
            append("      \"byteSize\": ").append(entry.byteSize).append(",\n")
            append("      \"leafHashHex\": \"").append(entry.leafHashHex).append("\",\n")
            append("      \"proof\": [")
            entry.proof.forEachIndexed { pIdx, step ->
                append("{\"siblingIsRight\": ").append(step.siblingIsRight)
                    .append(", \"siblingHashHex\": \"").append(step.siblingHashHex).append("\"}")
                if (pIdx < entry.proof.lastIndex) append(", ")
            }
            append("]\n")
            append("    }")
            if (idx < leaves.lastIndex) append(",")
            append("\n")
        }
        append("  ]\n")
        append("}\n")
    }

    private fun escapeJson(raw: String): String = buildString(raw.length + 4) {
        raw.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun toHex(bytes: ByteArray): String = bytes.joinToString("") { b ->
        String.format(Locale.US, "%02x", b.toInt() and 0xFF)
    }

    private fun decodeHex32(hex: String): ByteArray? {
        val clean = hex.trim()
        if (clean.length != 64) return null
        val out = ByteArray(32)
        for (i in 0 until 32) {
            val hi = clean[i * 2].digitToIntOrNull(16) ?: return null
            val lo = clean[i * 2 + 1].digitToIntOrNull(16) ?: return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
