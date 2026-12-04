package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShamirShareVaultEngineTest {

    @Test
    fun splitsAndReconstructsTwoOfThreeAndThreeOfFiveAcrossAllShareSubsets() {
        val secret = "Chromatic-Vault-Master-2026!"
        val split23 = ShamirShareVaultEngine.splitSecret(secret, ShamirThresholdScheme.TwoOfThree)
        assertTrue(split23 is ShamirSplitResult.Success)
        val shares23 = (split23 as ShamirSplitResult.Success).shares
        assertEquals(3, shares23.size)

        listOf(
            listOf(shares23[0].tokenString, shares23[1].tokenString),
            listOf(shares23[0].tokenString, shares23[2].tokenString),
            listOf(shares23[1].tokenString, shares23[2].tokenString),
        ).forEach { pair ->
            val combined = ShamirShareVaultEngine.combineShares(pair)
            assertTrue(combined is ShamirCombineResult.Success)
            assertEquals(secret, (combined as ShamirCombineResult.Success).recoveredSecret)
        }

        val split35 = ShamirShareVaultEngine.splitSecret(secret, ShamirThresholdScheme.ThreeOfFive)
        assertTrue(split35 is ShamirSplitResult.Success)
        val shares35 = (split35 as ShamirSplitResult.Success).shares
        assertEquals(5, shares35.size)
        val subset35 = listOf(shares35[0].tokenString, shares35[2].tokenString, shares35[4].tokenString)
        val combined35 = ShamirShareVaultEngine.combineShares(subset35)
        assertTrue(combined35 is ShamirCombineResult.Success)
        assertEquals(secret, (combined35 as ShamirCombineResult.Success).recoveredSecret)
    }

    @Test
    fun rejectsTamperedDuplicateInsufficientShortAndOversizedInputs() {
        val secret = "SafeShamirSecret17"
        val split = ShamirShareVaultEngine.splitSecret(secret, ShamirThresholdScheme.TwoOfThree) as ShamirSplitResult.Success
        val s1 = split.shares[0].tokenString
        val s2 = split.shares[1].tokenString

        // 1-char tamper in share checksum fails constant-time check
        val badS2 = s2.dropLast(1) + if (s2.last() == '0') '1' else '0'
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(s1, badS2)) is ShamirCombineResult.Failure)

        // Duplicate share & insufficient share set rejected
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(s1, s1)) is ShamirCombineResult.Failure)
        assertTrue(ShamirShareVaultEngine.combineShares(listOf(s1)) is ShamirCombineResult.Failure)

        // Short (< 8 B) & oversize (> 128 B) secrets rejected
        assertTrue(ShamirShareVaultEngine.splitSecret("short", ShamirThresholdScheme.TwoOfThree) is ShamirSplitResult.Failure)
        assertTrue(ShamirShareVaultEngine.splitSecret("A".repeat(129), ShamirThresholdScheme.TwoOfThree) is ShamirSplitResult.Failure)

        // Built-in self-test succeeds cleanly
        assertTrue(ShamirShareVaultEngine.runInMemorySelfTest() is ShamirCombineResult.Success)
    }
}
