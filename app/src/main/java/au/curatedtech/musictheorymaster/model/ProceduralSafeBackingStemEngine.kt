package au.curatedtech.musictheorymaster.model

import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin Content-ID-Safe Procedural Royalty-Free Practice Stem Generator (`MTM_STEM_V1`).
 * Synthesizes 100% algorithmic harmonic stems with zero sampled audio or copyrighted melodies,
 * sealed via an RFC-6962 SHA-256 provenance leaf digest.
 */

data class ProceduralStemSpec(
    val stemId: String,
    val keySignature: String,
    val chordMidiGroups: List<List<Int>>,
    val bpm: Int,
    val bars: Int,
)

data class SealedProceduralStem(
    val formatVersion: String,
    val spec: ProceduralStemSpec,
    val provenanceHashHex: String,
    val parityToken: String,
)

object ProceduralSafeBackingStemEngine {

    const val FORMAT_VERSION = "MTM_STEM_V1"
    const val SAMPLE_RATE_HZ = 48_000
    const val MAX_PREVIEW_SAMPLES = 96_000 // 2 seconds max bounded RAM buffer

    fun starterStemSpec(): ProceduralStemSpec = ProceduralStemSpec(
        stemId = "c_maj_ii_v_i",
        keySignature = "C Major",
        chordMidiGroups = listOf(
            listOf(62, 65, 69, 72),
            listOf(67, 71, 74, 77),
            listOf(60, 64, 67, 71),
        ),
        bpm = 108,
        bars = 4,
    )

    fun canonicalPayload(spec: ProceduralStemSpec): String {
        val chordsCsv = spec.chordMidiGroups.joinToString("-") { grp -> grp.joinToString(",") }
        return "$FORMAT_VERSION|${spec.stemId}|${spec.keySignature}|$chordsCsv|${spec.bpm}|${spec.bars}bars|CC0-Procedural"
    }

    fun sealStem(spec: ProceduralStemSpec = starterStemSpec()): SealedProceduralStem {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(0x00.toByte())
        md.update("${spec.stemId}.stem".toByteArray(Charsets.UTF_8))
        md.update(0x00.toByte())
        md.update(canonicalPayload(spec).toByteArray(Charsets.UTF_8))
        val hashHex = md.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        return SealedProceduralStem(
            formatVersion = FORMAT_VERSION,
            spec = spec,
            provenanceHashHex = hashHex,
            parityToken = "$FORMAT_VERSION-${spec.bars}b-${hashHex.take(12)}",
        )
    }

    fun synthesizeBoundedWavBytes(
        spec: ProceduralStemSpec = starterStemSpec(),
        durationMs: Int = 1_500,
    ): ByteArray {
        val totalSamples = ((SAMPLE_RATE_HZ.toLong() * durationMs.coerceIn(250, 2_000)) / 1_000L)
            .toInt()
            .coerceIn(1_024, MAX_PREVIEW_SAMPLES)
        val chordCount = spec.chordMidiGroups.size.coerceAtLeast(1)
        val samplesPerChord = (totalSamples / chordCount).coerceAtLeast(1)
        val pcmBytes = ByteArray(totalSamples * 2)

        for (i in 0 until totalSamples) {
            val chordIdx = (i / samplesPerChord).coerceAtMost(chordCount - 1)
            val notes = spec.chordMidiGroups[chordIdx]
            val local = i % samplesPerChord
            val env = when {
                local < 480 -> local / 480.0
                local > samplesPerChord - 480 -> (samplesPerChord - local).coerceAtLeast(0) / 480.0
                else -> 1.0
            }
            val t = i.toDouble() / SAMPLE_RATE_HZ.toDouble()
            var acc = 0.0
            for (midi in notes) {
                val freq = 440.0 * 2.0.pow((midi - 69) / 12.0)
                acc += sin(2.0 * PI * freq * t)
            }
            val normalized = (acc / notes.size.coerceAtLeast(1)) * env * 0.35
            val sample16 = (normalized * 32767.0).roundToInt().coerceIn(-32767, 32767)
            pcmBytes[i * 2] = (sample16 and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((sample16 ushr 8) and 0xFF).toByte()
        }

        val dataSize = pcmBytes.size
        val chunkSize = 36 + dataSize
        val out = ByteArrayOutputStream(44 + dataSize)
        fun writeLe32(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
            out.write((v ushr 16) and 0xFF)
            out.write((v ushr 24) and 0xFF)
        }
        fun writeLe16(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
        }
        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeLe32(chunkSize)
        out.write("WAVE".toByteArray(Charsets.US_ASCII))
        out.write("fmt ".toByteArray(Charsets.US_ASCII))
        writeLe32(16)
        writeLe16(1) // PCM
        writeLe16(1) // mono
        writeLe32(SAMPLE_RATE_HZ)
        writeLe32(SAMPLE_RATE_HZ * 2)
        writeLe16(2)
        writeLe16(16)
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeLe32(dataSize)
        out.write(pcmBytes)
        return out.toByteArray()
    }
}
