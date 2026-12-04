package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SynthVoice
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.Locale
import kotlin.math.log2
import kotlin.math.pow

data class ScalaDegree(
    val index: Int,
    val rawToken: String,
    val isCents: Boolean,
    val cents: Double,
    val ratio: Double,
)

data class ScalaScale(
    val description: String,
    val degrees: List<ScalaDegree>,
)

sealed interface ScalaParseResult {
    data class Success(val scale: ScalaScale) : ScalaParseResult
    data class Failure(val reason: String) : ScalaParseResult
}

data class ScalaPreset(
    val id: String,
    val label: String,
    val sclText: String,
)

object ScalaTuningEngine {

    const val MAX_SCL_BYTES = 8 * 1024
    const val MAX_LINES = 256
    const val MAX_DEGREES = 24
    const val MAX_CENTS = 2400.0
    const val MAX_RATIO = 4.0

    val presets: List<ScalaPreset> = listOf(
        ScalaPreset(
            id = "5limit_ji",
            label = "Scala 5-Limit",
            sclText = """
                ! 5limit_ji.scl
                5-Limit Ptolemy Intense Diatonic Just Intonation
                7
                !
                9/8
                5/4
                4/3
                3/2
                5/3
                15/8
                2/1
            """.trimIndent(),
        ),
        ScalaPreset(
            id = "meantone_qc",
            label = "Scala Meantone",
            sclText = """
                ! meantone_qc.scl
                Quarter-Comma Meantone (Pure 5:4 Thirds)
                7
                !
                193.157
                386.314
                503.422
                696.578
                889.735
                1082.892
                2/1
            """.trimIndent(),
        ),
        ScalaPreset(
            id = "pythagorean_7",
            label = "Scala Pythag.",
            sclText = """
                ! pythagorean_7.scl
                Pythagorean 3-Limit Pure Fifth Diatonic
                7
                !
                9/8
                81/64
                4/3
                3/2
                27/16
                243/128
                2/1
            """.trimIndent(),
        ),
        ScalaPreset(
            id = "bohlen_pierce",
            label = "Bohlen-Pierce",
            sclText = """
                ! bohlen_pierce.scl
                Bohlen-Pierce 13-Step Tritave (3:1) Just Scale
                13
                !
                27/25
                25/21
                9/7
                7/5
                75/49
                5/3
                9/5
                49/25
                15/7
                7/3
                63/25
                25/9
                3/1
            """.trimIndent(),
        ),
        ScalaPreset(
            id = "slendro_5",
            label = "Scala Slendro",
            sclText = """
                ! slendro_5.scl
                Javanese Slendro Pentatonic Reference
                5
                !
                231.0
                474.0
                717.0
                955.0
                1200.0
            """.trimIndent(),
        ),
    )

    fun sanitizeLineText(raw: String): String {
        val sb = StringBuilder(raw.length.coerceAtMost(256))
        for (ch in raw) {
            if (sb.length >= 240) break
            if (isBidiOrUnsafeControl(ch)) continue
            sb.append(ch)
        }
        return sb.toString().trim()
    }

    private fun isBidiOrUnsafeControl(ch: Char): Boolean {
        val code = ch.code
        if (code in 0x202A..0x202E || code in 0x2066..0x2069) return true
        if (code == 0x200E || code == 0x200F || code == 0xFEFF) return true
        if (code < 0x20 && ch != '\n' && ch != '\r' && ch != '\t') return true
        return false
    }

    fun readBoundedUtf8(input: InputStream): Result<String> = runCatching {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > MAX_SCL_BYTES) {
                error("Scala file exceeds maximum allowed size ($MAX_SCL_BYTES bytes).")
            }
            out.write(buf, 0, read)
        }
        out.toByteArray().toString(Charsets.UTF_8)
    }

    fun parse(raw: String): ScalaParseResult {
        val utfBytesLen = raw.toByteArray(Charsets.UTF_8).size
        if (utfBytesLen > MAX_SCL_BYTES) {
            return ScalaParseResult.Failure("Scala file exceeds $MAX_SCL_BYTES bytes limit ($utfBytesLen bytes).")
        }

        // Linear O(n) line splitting & comment stripping without regex
        val nonCommentLines = mutableListOf<String>()
        var lineCount = 0
        var idx = 0
        val n = raw.length
        while (idx <= n) {
            val nextNl = raw.indexOf('\n', idx).let { if (it < 0) n else it }
            lineCount += 1
            if (lineCount > MAX_LINES) {
                return ScalaParseResult.Failure("Scala file exceeds maximum $MAX_LINES lines.")
            }
            val rawLine = raw.substring(idx, nextNl).trimEnd('\r')
            val clean = sanitizeLineText(rawLine)
            if (!clean.startsWith("!")) {
                if (nonCommentLines.size < 2) {
                    // Description line (index 0) and degree count (index 1)
                    if (nonCommentLines.size == 1 && clean.isEmpty()) {
                        return ScalaParseResult.Failure("Missing scale degree count line.")
                    }
                    nonCommentLines.add(clean)
                } else if (clean.isNotEmpty()) {
                    nonCommentLines.add(clean)
                }
            }
            idx = nextNl + 1
        }

        if (nonCommentLines.size < 2) {
            return ScalaParseResult.Failure("Scala file must include description and degree count lines.")
        }

        val description = nonCommentLines[0].ifBlank { "Custom Scala Scale" }.take(80)
        val countToken = extractFirstToken(nonCommentLines[1])
        val declaredCount = parseStrictPositiveInt(countToken)
            ?: return ScalaParseResult.Failure("Invalid note count '$countToken' (expected 1..$MAX_DEGREES).")
        if (declaredCount !in 1..MAX_DEGREES) {
            return ScalaParseResult.Failure("Note count $declaredCount out of safe range (1..$MAX_DEGREES).")
        }

        val pitchLines = nonCommentLines.drop(2)
        if (pitchLines.size != declaredCount) {
            return ScalaParseResult.Failure(
                "Expected $declaredCount pitch entries, found ${pitchLines.size}.",
            )
        }

        val degrees = mutableListOf<ScalaDegree>()
        for (i in pitchLines.indices) {
            val token = extractFirstToken(pitchLines[i])
            if (token.isEmpty()) {
                return ScalaParseResult.Failure("Empty pitch entry at degree ${i + 1}.")
            }
            val parsedDegree = parsePitchToken(i + 1, token)
                ?: return ScalaParseResult.Failure("Invalid Scala pitch '$token' at degree ${i + 1}.")
            degrees.add(parsedDegree)
        }

        return ScalaParseResult.Success(
            ScalaScale(
                description = description,
                degrees = degrees,
            ),
        )
    }

    private fun extractFirstToken(line: String): String {
        val sb = StringBuilder()
        var started = false
        for (ch in line) {
            if (ch == '!') break
            if (ch == ' ' || ch == '\t') {
                if (started) break
                continue
            }
            started = true
            sb.append(ch)
        }
        return sb.toString()
    }

    private fun parseStrictPositiveInt(token: String): Int? {
        if (token.isEmpty() || token.length > 6) return null
        for (ch in token) {
            if (ch !in '0'..'9') return null
        }
        return token.toIntOrNull()?.takeIf { it > 0 }
    }

    private fun parsePitchToken(index: Int, token: String): ScalaDegree? {
        if (token.length > 28) return null
        if ('.' in token) {
            if ('/' in token) return null
            // Strict decimal cents parser
            var dots = 0
            for (ch in token) {
                if (ch == '.') {
                    dots += 1
                    if (dots > 1) return null
                } else if (ch !in '0'..'9') {
                    return null
                }
            }
            val cents = token.toDoubleOrNull() ?: return null
            if (!cents.isFinite() || cents <= 0.0 || cents > MAX_CENTS) return null
            val ratio = 2.0.pow(cents / 1200.0)
            if (!ratio.isFinite() || ratio <= 1.0 || ratio > MAX_RATIO) return null
            return ScalaDegree(
                index = index,
                rawToken = token,
                isCents = true,
                cents = cents,
                ratio = ratio,
            )
        }

        val slashIdx = token.indexOf('/')
        val ratio: Double
        val canonicalToken: String
        if (slashIdx >= 0) {
            if (token.indexOf('/', slashIdx + 1) >= 0) return null
            val numStr = token.substring(0, slashIdx)
            val denStr = token.substring(slashIdx + 1)
            val num = parseStrictPositiveInt(numStr) ?: return null
            val den = parseStrictPositiveInt(denStr) ?: return null
            ratio = num.toDouble() / den.toDouble()
            canonicalToken = "$num/$den"
        } else {
            val whole = parseStrictPositiveInt(token) ?: return null
            ratio = whole.toDouble()
            canonicalToken = "$whole/1"
        }

        if (!ratio.isFinite() || ratio <= 1.0 || ratio > MAX_RATIO) return null
        val cents = 1200.0 * log2(ratio)
        if (!cents.isFinite() || cents <= 0.0 || cents > MAX_CENTS) return null
        return ScalaDegree(
            index = index,
            rawToken = canonicalToken,
            isCents = false,
            cents = cents,
            ratio = ratio,
        )
    }

    fun toFrequenciesHz(
        scale: ScalaScale,
        concertA4Hz: Int = 440,
    ): List<Double> {
        val c4 = MicrotonalEdoEngine.baseC4HzForConcertA4(concertA4Hz)
        return buildList {
            add(c4.coerceIn(MicrotonalEdoEngine.MIN_FREQ_HZ, MicrotonalEdoEngine.MAX_FREQ_HZ))
            scale.degrees.take(MAX_DEGREES).forEach { deg ->
                val hz = c4 * deg.ratio
                if (hz.isFinite()) {
                    add(hz.coerceIn(MicrotonalEdoEngine.MIN_FREQ_HZ, MicrotonalEdoEngine.MAX_FREQ_HZ))
                }
            }
        }
    }

    fun exportScl(scale: ScalaScale): String {
        val sb = StringBuilder()
        sb.append("! exported_by_music_theory_master.scl\n")
        sb.append(sanitizeLineText(scale.description).ifBlank { "Custom Scala Scale" }.take(80)).append('\n')
        val validDegrees = scale.degrees.take(MAX_DEGREES)
        sb.append(validDegrees.size).append('\n')
        sb.append("!\n")
        for (deg in validDegrees) {
            if (deg.isCents) {
                sb.append(String.format(Locale.US, "%.4f", deg.cents)).append('\n')
            } else {
                sb.append(deg.rawToken).append('\n')
            }
        }
        return sb.toString()
    }

    fun exportWav(
        scale: ScalaScale,
        concertA4Hz: Int = 440,
        arpeggiated: Boolean = true,
    ): Result<ByteArray> {
        val freqs = toFrequenciesHz(scale, concertA4Hz)
        if (freqs.isEmpty()) {
            return Result.failure(IllegalArgumentException("No frequencies in Scala scale."))
        }
        val pcm = PianoSynthesizer.synthesizeFrequencies(
            frequenciesHz = freqs.take(18),
            durationMs = if (arpeggiated) 1_750 else 1_250,
            arpeggioDelayMs = if (arpeggiated) 150 else 0,
            sampleRate = SafeWavExporter.SAMPLE_RATE,
            voice = SynthVoice.AcousticGrand,
        )
        return SafeWavExporter.encodePcm16ToWav(pcm, SafeWavExporter.SAMPLE_RATE)
    }
}
