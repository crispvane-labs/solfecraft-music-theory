package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BundleMerkleVerifierEngineTest {
    @Test
    fun `presets build deterministic manifests and verify every leaf inclusion proof`() {
        val single = (BundleMerkleVerifierEngine.buildManifest(BundleMerkleVerifierEngine.presetItems(MerkleDemoBundlePreset.SingleScoreManifest)) as MerkleBuildResult.Success).manifest
        assertEquals(0, single.treeHeight)
        assertEquals(single.rootHashHex, single.leaves.single().leafHashHex)
        assertTrue(
            BundleMerkleVerifierEngine.verifyInclusionProof(
                single.leaves[0].label,
                BundleMerkleVerifierEngine.presetItems(MerkleDemoBundlePreset.SingleScoreManifest)[0].payloadBytes,
                single.leaves[0].proof,
                single.rootHashHex,
            ),
        )

        val four = (BundleMerkleVerifierEngine.buildManifest(BundleMerkleVerifierEngine.presetItems(MerkleDemoBundlePreset.RecitalScoreSet)) as MerkleBuildResult.Success).manifest
        assertEquals(2, four.treeHeight)
        assertEquals(4, four.itemCount)

        val fiveItems = BundleMerkleVerifierEngine.presetItems(MerkleDemoBundlePreset.TheoryExamPack)
        val five = (BundleMerkleVerifierEngine.buildManifest(fiveItems) as MerkleBuildResult.Success).manifest
        assertEquals(3, five.treeHeight)
        assertEquals(5, five.itemCount)
        five.leaves.forEachIndexed { idx, entry ->
            assertTrue(
                "Inclusion proof failed at leaf $idx (${entry.label})",
                BundleMerkleVerifierEngine.verifyInclusionProof(
                    fiveItems[idx].label,
                    fiveItems[idx].payloadBytes,
                    entry.proof,
                    five.rootHashHex,
                ),
            )
        }
        assertTrue(five.canonicalJson.contains("\"formatVersion\": \"MTM_MERKLE_V1\""))
    }

    @Test
    fun `tampered payload wrong label sibling forgery and PII labels are strictly rejected`() {
        val items = BundleMerkleVerifierEngine.presetItems(MerkleDemoBundlePreset.TheoryExamPack)
        val manifest = (BundleMerkleVerifierEngine.buildManifest(items) as MerkleBuildResult.Success).manifest

        // 1-bit payload modification
        val modified = items[1].payloadBytes.copyOf()
        modified[0] = (modified[0].toInt() xor 0x01).toByte()
        assertFalse(BundleMerkleVerifierEngine.verifyInclusionProof(items[1].label, modified, manifest.leaves[1].proof, manifest.rootHashHex))

        // Label mismatch
        assertFalse(BundleMerkleVerifierEngine.verifyInclusionProof("forged_label.xml", items[1].payloadBytes, manifest.leaves[1].proof, manifest.rootHashHex))

        // Sibling forgery
        val forgedStep = manifest.leaves[0].proof[0].let { s ->
            s.copy(siblingHashHex = s.siblingHashHex.replaceFirstChar { if (it == '0') '1' else '0' })
        }
        val forgedProof = listOf(forgedStep) + manifest.leaves[0].proof.drop(1)
        assertFalse(BundleMerkleVerifierEngine.verifyInclusionProof(items[0].label, items[0].payloadBytes, forgedProof, manifest.rootHashHex))

        // PII label gate
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("test.user@example.com", byteArrayOf(1)))) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("/" + "Users/dev/score.mid", byteArrayOf(1)))) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("../escape.mid", byteArrayOf(1)))) is MerkleBuildResult.Failure)
        assertTrue(BundleMerkleVerifierEngine.buildManifest(listOf(BundleLeafItem("call 0412 345 678", byteArrayOf(1)))) is MerkleBuildResult.Failure)

        // Bounds
        val tooMany = (1..17).map { BundleLeafItem("item_$it.txt", byteArrayOf(it.toByte())) }
        assertTrue(BundleMerkleVerifierEngine.buildManifest(tooMany) is MerkleBuildResult.Failure)
        val tooBig = listOf(BundleLeafItem("huge.bin", ByteArray(BundleMerkleVerifierEngine.MAX_ITEM_BYTES + 1)))
        assertTrue(BundleMerkleVerifierEngine.buildManifest(tooBig) is MerkleBuildResult.Failure)

        // Domain separation 0x00 vs 0x01
        val a = ByteArray(32) { 0x3A }
        val b = ByteArray(32) { 0x7C }
        assertFalse(MessageDigest.isEqual(BundleMerkleVerifierEngine.hashInternalNode(a, b), BundleMerkleVerifierEngine.hashLeaf("a", a + b)))

        // Buffer zeroing + built-in self-test
        val buf = listOf(BundleLeafItem("tmp.bin", byteArrayOf(9, 8, 7)))
        BundleMerkleVerifierEngine.zeroPayloadBuffers(buf)
        assertTrue(buf[0].payloadBytes.all { it == 0.toByte() })
        assertTrue(BundleMerkleVerifierEngine.runInMemorySelfTest().passed)
    }
}
