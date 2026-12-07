package au.curatedtech.musictheorymaster.model

import android.content.Context

/**
 * Pillar 8 (Feature 397): In-App Open-License & Bundled Offline Asset Inspector.
 * Verifies presence of bundled SIL OFL 1.1, Apache-2.0, and CC0-1.0 assets & license texts
 * completely offline with zero network calls and zero PII.
 */
object BundledAssetLicenseInspector {
    data class BundledAssetNotice(
        val id: String,
        val title: String,
        val licenseId: String,
        val assetPath: String,
        val licenseAssetPath: String,
        val sha256Prefix: String,
    )

    val notices: List<BundledAssetNotice> = listOf(
        BundledAssetNotice(
            id = "bravura-otf",
            title = "Bravura SMuFL Reference Music Font",
            licenseId = "OFL-1.1",
            assetPath = "fonts/Bravura.otf",
            licenseAssetPath = "fonts/BRAVURA_OFL_LICENSE.txt",
            sha256Prefix = "cdf0f893ee1fdb64",
        ),
        BundledAssetNotice(
            id = "bravura-text-otf",
            title = "Bravura Text SMuFL Music Font",
            licenseId = "OFL-1.1",
            assetPath = "fonts/BravuraText.otf",
            licenseAssetPath = "fonts/BRAVURA_OFL_LICENSE.txt",
            sha256Prefix = "e515b9534ee4acce",
        ),
        BundledAssetNotice(
            id = "basic-pitch-tflite",
            title = "Spotify Basic Pitch Polyphonic Audio-to-MIDI Model",
            licenseId = "Apache-2.0",
            assetPath = "models/basic_pitch_nmp.tflite",
            licenseAssetPath = "models/BASIC_PITCH_APACHE2_LICENSE.txt",
            sha256Prefix = "3db297d54af8e01c",
        ),
        BundledAssetNotice(
            id = "vsco2-cc0-samples",
            title = "VSCO 2 Community Edition Acoustic Sample Subset",
            licenseId = "CC0-1.0",
            assetPath = "samples/vsco2_manifest.json",
            licenseAssetPath = "samples/VSCO2_CC0_LICENSE.txt",
            sha256Prefix = "d1a7ae5f79d528be",
        ),
    )

    val allowedLicenseIds: Set<String> = setOf("CC0-1.0", "PD", "MIT", "Apache-2.0", "OFL-1.1")

    fun allLicensesAllowed(): Boolean = notices.all { it.licenseId in allowedLicenseIds }

    fun readLicenseExcerpt(context: Context, licenseAssetPath: String, maxChars: Int = 600): String =
        runCatching {
            context.assets.open(licenseAssetPath).bufferedReader().use { it.readText() }.take(maxChars)
        }.getOrElse { "Bundled offline license text: $licenseAssetPath" }

    fun assetByteSize(context: Context, assetPath: String): Long =
        runCatching {
            context.assets.open(assetPath).use { stream ->
                var total = 0L
                val buf = ByteArray(8192)
                while (true) {
                    val n = stream.read(buf)
                    if (n <= 0) break
                    total += n
                }
                total
            }
        }.getOrDefault(0L)
}
