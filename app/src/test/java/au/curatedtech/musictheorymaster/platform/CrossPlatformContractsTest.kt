package au.curatedtech.musictheorymaster.platform

import androidx.compose.ui.graphics.Color
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.ui.theme.CadenceEInkPaperPalette
import au.curatedtech.musictheorymaster.ui.theme.paletteForThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrossPlatformContractsTest {
    @Test
    fun `catalog covers all 19 target platforms offline and GMS free`() {
        assertEquals(19, CrossPlatformTargetCatalog.targets.size)
        assertEquals(19, CrossPlatformTargetId.entries.size)
        assertTrue(CrossPlatformTargetCatalog.targets.all { it.offlineSupport && it.gmsFree })
        val namesJoined = CrossPlatformTargetCatalog.targets.joinToString(" | ") { it.displayName }
        listOf(
            "macOS",
            "iPadOS",
            "iOS",
            "visionOS",
            "Windows",
            "ARM64",
            "Linux",
            "SteamOS",
            "FreeBSD",
            "OpenBSD",
            "ChromeOS",
            "AluminiumOS",
            "Android XR",
            "HarmonyOS",
            "DeX",
            "E-Ink",
            "GrapheneOS",
            "Fire OS",
            "PWA",
            "WebExtensions",
        ).forEach { expectedToken ->
            assertTrue("Missing target token '$expectedToken'", namesJoined.contains(expectedToken))
        }
    }

    @Test
    fun `eink paper palette is crisp light monochrome`() {
        val palette = paletteForThemeMode(AppThemeMode.EInkPaper)
        assertEquals(CadenceEInkPaperPalette, palette)
        assertTrue(palette.isLightTheme)
        assertEquals(Color(0xFFFFFFFF), palette.canvasBase)
        assertEquals(Color(0xFF000000), palette.onSurface)
        assertTrue(palette.canvasBase != palette.onSurface)
    }

    @Test
    fun `universal snippet vault roundtrips enforces zero pii and prints canonical merkle root`() {
        val starters = UniversalSnippetVaultCodec.defaultStarterSnippets()
        val encoded = UniversalSnippetVaultCodec.encodeVault(starters).getOrThrow()
        val decoded = UniversalSnippetVaultCodec.decodeAndVerifyVault(encoded).getOrThrow()

        assertEquals(UniversalSnippetVaultCodec.FORMAT_VERSION, decoded.formatVersion)
        assertEquals(starters, decoded.snippets)
        println("KOTLIN_STARTER_VAULT_MERKLE_ROOT=${decoded.merkleRootHex}")

        // 1-bit tamper check
        val tampered = encoded.replace("\"bpm\": 112", "\"bpm\": 113")
        assertFalse(UniversalSnippetVaultCodec.decodeAndVerifyVault(tampered).isSuccess)

        // PII gate check
        assertFalse(
            UniversalSnippetVaultCodec.encodeVault(
                listOf(TheorySnippet("bad_pii", "user@example.com", "C Major", "I - V", listOf(60, 64, 67), 100, "pop")),
            ).isSuccess,
        )
        assertFalse(
            UniversalSnippetVaultCodec.encodeVault(
                listOf(TheorySnippet("bad_path", "/" + "Users/dev/test", "C Major", "I - V", listOf(60, 64, 67), 100, "pop")),
            ).isSuccess,
        )

        // Bounds check (>16 snippets blocked)
        val tooMany = (1..17).map { i ->
            TheorySnippet("id_$i", "Snippet $i", "C Major", "I - IV - V", listOf(60, 64, 67), 100, "study")
        }
        assertFalse(UniversalSnippetVaultCodec.encodeVault(tooMany).isSuccess)

        // Pipe delimiter rejection
        assertFalse(
            UniversalSnippetVaultCodec.encodeVault(
                listOf(TheorySnippet("bad_pipe", "Chord|Injected", "C Major", "I - V", listOf(60, 64, 67), 100, "pop")),
            ).isSuccess,
        )

        // Malformed midiNotes & fractional BPM rejection
        val malformedMidi = encoded.replace("[62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71]", "[62, \"bad\", 69]")
        assertFalse(UniversalSnippetVaultCodec.decodeAndVerifyVault(malformedMidi).isSuccess)
        val fractionalBpm = encoded.replace("\"bpm\": 112", "\"bpm\": 112.5")
        assertFalse(UniversalSnippetVaultCodec.decodeAndVerifyVault(fractionalBpm).isSuccess)

        // Cross-runtime field-order tolerance (Swift sortedKeys puts targetCompatibility AFTER snippets; WebExt omits it)
        val swiftSortedJson = """
            {
              "formatVersion": "MTM_SNIPPET_VAULT_V1",
              "merkleRootHex": "${decoded.merkleRootHex}",
              "snippets": [
                {
                  "bpm": 112,
                  "id": "ii_v_i_jazz",
                  "keySignature": "C Major",
                  "midiNotes": [62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71],
                  "romanProgression": "ii7 - V7 - Imaj7",
                  "tag": "jazz",
                  "title": "Jazz ii-V-I Turnaround"
                },
                {
                  "bpm": 96,
                  "id": "andalusian_cadence",
                  "keySignature": "A Minor",
                  "midiNotes": [57, 60, 64, 55, 59, 62, 53, 57, 60, 52, 56, 59, 62],
                  "romanProgression": "i - bVII - bVI - V7",
                  "tag": "modal",
                  "title": "Andalusian Phrygian Descent"
                },
                {
                  "bpm": 108,
                  "id": "modal_dorian_vamp",
                  "keySignature": "D Dorian",
                  "midiNotes": [50, 55, 60, 65, 69, 48, 53, 58, 63, 67, 50, 55, 60, 65, 69],
                  "romanProgression": "i11 - bVII11 - i11",
                  "tag": "quartal",
                  "title": "So What Dorian Vamp"
                }
              ],
              "targetCompatibility": "macOS,iPadOS,iOS,visionOS"
            }
        """.trimIndent()
        assertEquals(starters, UniversalSnippetVaultCodec.decodeAndVerifyVault(swiftSortedJson).getOrThrow().snippets)
        assertTrue(UniversalSnippetVaultCodec.runInMemorySelfTest())
    }
}
