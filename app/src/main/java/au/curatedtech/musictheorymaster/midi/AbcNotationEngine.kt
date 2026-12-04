package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SynthVoice

data class AbcParsedScore(
    val title: String,
    val meter: String,
    val keySignature: String,
    val defaultBpm: Int,
    val melodyMidis: List<Int>,
    val chordSymbols: List<String>,
    val measureCount: Int,
)

sealed interface AbcParseResult {
    data class Success(val score: AbcParsedScore) : AbcParseResult
    data class Failure(val reason: String) : AbcParseResult
}

data class AbcPreset(
    val id: String,
    val shortLabel: String,
    val abcText: String,
)

/**
 * Pure-Kotlin strict O(n) single-pass ABC notation parser & converter.
 * Enforces byte/note/bar caps, zero backtracking regexes, and bidi/control sanitization.
 */
object AbcNotationEngine {

    const val MAX_ABC_BYTES = 16_384
    const val MAX_NOTES = 128
    const val MAX_BARS = 32
    const val MAX_CHORD_SYMBOLS = 24

    val presets: List<AbcPreset> = listOf(
        AbcPreset(
            id = "bach_minuet",
            shortLabel = "Minuet in G",
            abcText = """
                X:1
                T:Minuet in G (Notebook for Anna Magdalena)
                M:3/4
                Q:1/4=116
                K:G
                "G"d2 G A B c | "G"d2 G2 G2 | "C"e2 c d e f | "G"g2 G2 G2 |
            """.trimIndent(),
        ),
        AbcPreset(
            id = "irish_jig",
            shortLabel = "Irish Jig (6/8)",
            abcText = """
                X:2
                T:Kesh Jig Motif
                M:6/8
                Q:1/4=132
                K:D
                "D"A B A A F D | "G"B d B B A F | "A"E F E E D C | "D"D3 D2 z |
            """.trimIndent(),
        ),
        AbcPreset(
            id = "jazz_lead",
            shortLabel = "Jazz Lead-Sheet",
            abcText = """
                X:3
                T:Autumn ii-V-I-VI Turnaround
                M:4/4
                Q:1/4=112
                K:C
                "Dm7"d f a c' | "G7"b a g f | "Cmaj7"e g b d' | "A7"a2 ^c2 |
            """.trimIndent(),
        ),
    )

    private val letterOffsets = mapOf(
        'C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11,
    )

    fun sanitizePlainText(raw: String, maxLen: Int, fallback: String): String {
        val sb = StringBuilder(maxLen.coerceAtMost(64))
        for (ch in raw) {
            val code = ch.code
            val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
            if (!isBidi && code >= 0x20 && code != 0x7F) {
                sb.append(ch)
                if (sb.length >= maxLen) break
            }
        }
        val trimmed = sb.toString().trim()
        return trimmed.ifEmpty { fallback }
    }

    private fun keySignatureAccidentals(keySig: String): Map<Char, Int> {
        val k = keySig.trim().uppercase()
        return when {
            k.startsWith("D") && !k.startsWith("DM") && !k.startsWith("DB") -> mapOf('F' to 1, 'C' to 1)
            k.startsWith("A") && !k.startsWith("AM") && !k.startsWith("AB") -> mapOf('F' to 1, 'C' to 1, 'G' to 1)
            k.startsWith("G") && !k.startsWith("GM") -> mapOf('F' to 1)
            k.startsWith("F") && !k.startsWith("F#") -> mapOf('B' to -1)
            k.startsWith("BB") || k.startsWith("B♭") -> mapOf('B' to -1, 'E' to -1)
            k.startsWith("EB") || k.startsWith("E♭") -> mapOf('B' to -1, 'E' to -1, 'A' to -1)
            k.startsWith("DM") -> mapOf('B' to -1)
            else -> emptyMap()
        }
    }

    fun parse(rawAbc: String): AbcParseResult {
        if (rawAbc.isBlank()) {
            return AbcParseResult.Failure("ABC notation input is empty.")
        }
        if (rawAbc.toByteArray(Charsets.UTF_8).size > MAX_ABC_BYTES) {
            return AbcParseResult.Failure("ABC score exceeds $MAX_ABC_BYTES-byte safety limit.")
        }

        var title = "Untitled ABC Tune"
        var meter = "4/4"
        var keySig = "C"
        var bpm = 112
        val melody = mutableListOf<Int>()
        val chordSymbols = mutableListOf<String>()
        var barCount = 0

        val lines = rawAbc.split('\n')
        for (rawLine in lines) {
            val lineNoComment = rawLine.substringBefore('%').trim()
            if (lineNoComment.isEmpty()) continue

            if (lineNoComment.length >= 2 && lineNoComment[1] == ':' && lineNoComment[0].isLetter()) {
                val tag = lineNoComment[0].uppercaseChar()
                val value = lineNoComment.substring(2).trim()
                when (tag) {
                    'T' -> title = sanitizePlainText(value, 48, "Untitled ABC Tune")
                    'M' -> meter = sanitizePlainText(value, 12, "4/4")
                    'K' -> keySig = sanitizePlainText(value, 12, "C")
                    'Q' -> {
                        val eqIdx = value.indexOf('=')
                        val bpmText = if (eqIdx >= 0) value.substring(eqIdx + 1).trim() else value
                        val digits = bpmText.takeWhile { it.isDigit() }
                        digits.toIntOrNull()?.let { bpm = it.coerceIn(40, 220) }
                    }
                }
                continue
            }

            // Body line: linear O(n) character scanner (zero regex backtracking)
            val keyMap = keySignatureAccidentals(keySig)
            var idx = 0
            while (idx < lineNoComment.length) {
                val ch = lineNoComment[idx]
                when {
                    ch == '|' -> {
                        barCount++
                        if (barCount > MAX_BARS) {
                            return AbcParseResult.Failure("ABC bar count exceeds $MAX_BARS measures.")
                        }
                        idx++
                    }
                    ch == '"' -> {
                        val endQuote = lineNoComment.indexOf('"', startIndex = idx + 1)
                        if (endQuote < 0) {
                            idx++
                        } else {
                            if (chordSymbols.size < MAX_CHORD_SYMBOLS) {
                                val sym = sanitizePlainText(lineNoComment.substring(idx + 1, endQuote), 16, "")
                                if (sym.isNotEmpty()) chordSymbols.add(sym)
                            }
                            idx = endQuote + 1
                        }
                    }
                    ch == '^' || ch == '_' || ch == '=' || ch in 'A'..'G' || ch in 'a'..'g' -> {
                        var accidental = 0
                        var hasExplicitAcc = false
                        while (idx < lineNoComment.length && lineNoComment[idx] in listOf('^', '_', '=')) {
                            hasExplicitAcc = true
                            when (lineNoComment[idx]) {
                                '^' -> accidental += 1
                                '_' -> accidental -= 1
                                '=' -> accidental = 0
                            }
                            idx++
                        }
                        if (idx >= lineNoComment.length) break
                        val noteChar = lineNoComment[idx]
                        val upperChar = noteChar.uppercaseChar()
                        val pcOffset = letterOffsets[upperChar]
                        if (pcOffset != null) {
                            val isLower = noteChar in 'a'..'g'
                            var octaveMidi = if (isLower) 72 else 60
                            idx++
                            while (idx < lineNoComment.length) {
                                when (lineNoComment[idx]) {
                                    '\'' -> {
                                        octaveMidi += 12
                                        idx++
                                    }
                                    ',' -> {
                                        octaveMidi -= 12
                                        idx++
                                    }
                                    else -> break
                                }
                            }
                            // Skip duration numbers/slashes linearly
                            while (idx < lineNoComment.length && (lineNoComment[idx].isDigit() || lineNoComment[idx] == '/')) {
                                idx++
                            }
                            val effectiveAcc = if (hasExplicitAcc) {
                                accidental.coerceIn(-2, 2)
                            } else {
                                keyMap[upperChar] ?: 0
                            }
                            val midi = (octaveMidi + pcOffset + effectiveAcc).coerceIn(36, 96)
                            if (melody.size >= MAX_NOTES) {
                                return AbcParseResult.Failure("ABC note count exceeds $MAX_NOTES notes.")
                            }
                            melody.add(midi)
                        } else {
                            idx++
                        }
                    }
                    else -> idx++
                }
            }
        }

        if (melody.isEmpty()) {
            return AbcParseResult.Failure("No playable ABC notes found in score body.")
        }

        return AbcParseResult.Success(
            AbcParsedScore(
                title = title,
                meter = meter,
                keySignature = keySig,
                defaultBpm = bpm,
                melodyMidis = melody,
                chordSymbols = chordSymbols,
                measureCount = barCount.coerceAtLeast(1),
            ),
        )
    }

    fun exportMidi(score: AbcParsedScore): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = score.melodyMidis.take(StandardMidiWriter.MAX_CHORD_EVENTS).map { listOf(it) },
            bpm = score.defaultBpm,
            beatsPerChord = 1,
            trackName = score.title,
        )

    fun exportMusicXml(score: AbcParsedScore): String {
        val preferFlats = score.keySignature.contains("b") ||
            score.keySignature.contains("♭") ||
            score.keySignature.trim().equals("F", ignoreCase = true) ||
            score.keySignature.trim().equals("Dm", ignoreCase = true)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = score.melodyMidis.take(MusicXmlWriter.MAX_MEASURES).map { listOf(it) },
            title = score.title,
            bpm = score.defaultBpm,
            preferFlats = preferFlats,
        )
    }

    fun exportWav(
        score: AbcParsedScore,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): Result<ByteArray> {
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val stepMs = (30_000 / score.defaultBpm.coerceIn(40, 220)).coerceIn(180, 480)
        val pcm = PianoSynthesizer.synthesizeSequence(
            chords = score.melodyMidis.take(PianoSynthesizer.MAX_SEQUENCE_STEPS).map { listOf(it) },
            stepDurationMs = stepMs,
            gapMs = 20,
            sampleRate = SafeWavExporter.SAMPLE_RATE,
            voice = voice,
            concertA4Hz = safeA4,
        )
        return SafeWavExporter.encodePcm16ToWav(pcm, sampleRate = SafeWavExporter.SAMPLE_RATE)
    }
}
