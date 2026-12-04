package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.model.ChordScaleAnalyzer
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.TreeMap

data class ImportedScore(
    val formatLabel: String,
    val title: String,
    val bpm: Int,
    val chordsMidi: List<List<Int>>,
    val chordSymbols: List<String>,
)

sealed class ScoreImportResult {
    data class Success(val score: ImportedScore) : ScoreImportResult()
    data class Failure(val reason: String) : ScoreImportResult()
}

/**
 * Hardened pure-Kotlin offline score importer for SMF `.mid` (Format 0/1) and MusicXML `.musicxml`/`.xml`.
 * Enforces 64 KB byte cap, VLQ 4-byte limit, 2,048-event limit, 32-measure limit, and rejects DTD/XXE declarations.
 */
object SafeScoreImporter {

    const val MAX_IMPORT_BYTES = 65_536
    const val MAX_MEASURES = 32
    const val MAX_NOTES_PER_CHORD = 8
    const val MAX_MIDI_EVENTS = 2_048
    private const val MAX_TITLE_CHARS = 64

    private val xxeGuardRegex = Regex("<!\\s*(DOCTYPE|ENTITY|ELEMENT|ATTLIST)", RegexOption.IGNORE_CASE)
    private val workTitleRegex = Regex("<work-title>\\s*([^<]{1,200})\\s*</work-title>", RegexOption.IGNORE_CASE)
    private val tempoAttrRegex = Regex("tempo\\s*=\\s*\"(\\d+(?:\\.\\d+)?)\"", RegexOption.IGNORE_CASE)
    private val measureBlockRegex = Regex("<measure\\b[^>]*>(.*?)</measure>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val noteOrBackupRegex = Regex("(<note\\b[^>]*>.*?</note>|<backup\\b[^>]*>.*?</backup>|<forward\\b[^>]*>.*?</forward>)", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val stepRegex = Regex("<step>\\s*([A-G])\\s*</step>", RegexOption.IGNORE_CASE)
    private val alterRegex = Regex("<alter>\\s*(-?\\d+)\\s*</alter>", RegexOption.IGNORE_CASE)
    private val octaveRegex = Regex("<octave>\\s*(\\d+)\\s*</octave>", RegexOption.IGNORE_CASE)
    private val durationRegex = Regex("<duration>\\s*(\\d+)\\s*</duration>", RegexOption.IGNORE_CASE)

    fun readBoundedBytes(stream: InputStream): Result<ByteArray> {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4_096)
        var total = 0
        while (true) {
            val n = stream.read(buf)
            if (n <= 0) break
            total += n
            if (total > MAX_IMPORT_BYTES) {
                return Result.failure(
                    IllegalArgumentException("Score file exceeds maximum size (${MAX_IMPORT_BYTES / 1024} KB)."),
                )
            }
            out.write(buf, 0, n)
        }
        return Result.success(out.toByteArray())
    }

    fun importAuto(bytes: ByteArray): ScoreImportResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreImportResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB.")
        }
        val isMidi = bytes.size >= 4 &&
            bytes[0] == 'M'.code.toByte() &&
            bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'h'.code.toByte() &&
            bytes[3] == 'd'.code.toByte()
        return if (isMidi) {
            importMidi(bytes)
        } else {
            importMusicXml(String(bytes, Charsets.UTF_8))
        }
    }

    fun importMidi(bytes: ByteArray): ScoreImportResult {
        if (bytes.size < 14 || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreImportResult.Failure("Invalid or oversized MIDI file.")
        }
        if (bytes[0] != 'M'.code.toByte() || bytes[1] != 'T'.code.toByte() ||
            bytes[2] != 'h'.code.toByte() || bytes[3] != 'd'.code.toByte()
        ) {
            return ScoreImportResult.Failure("Missing SMF 'MThd' header.")
        }
        val hdrLen = readU32(bytes, 4)
        if (hdrLen != 6L) {
            return ScoreImportResult.Failure("Unsupported SMF header length ($hdrLen).")
        }
        val format = readU16(bytes, 8)
        val ntrks = readU16(bytes, 10)
        val division = readU16(bytes, 12)
        if (format !in 0..1 || ntrks !in 1..16 || division <= 0) {
            return ScoreImportResult.Failure("Unsupported MIDI format/tracks ($format, $ntrks).")
        }

        var pos = 14
        var trackTitle = "Imported MIDI Score"
        var bpm = 96
        var totalEvents = 0
        val tickChords = TreeMap<Long, MutableList<Int>>()

        for (trk in 0 until ntrks) {
            if (pos + 8 > bytes.size) break
            if (bytes[pos] != 'M'.code.toByte() || bytes[pos + 1] != 'T'.code.toByte() ||
                bytes[pos + 2] != 'r'.code.toByte() || bytes[pos + 3] != 'k'.code.toByte()
            ) {
                return ScoreImportResult.Failure("Missing 'MTrk' chunk header at byte $pos.")
            }
            val chunkLenLong = readU32(bytes, pos + 4)
            pos += 8
            if (chunkLenLong < 0 || chunkLenLong > bytes.size - pos) {
                return ScoreImportResult.Failure("Truncated or oversized MIDI track chunk.")
            }
            val trackEnd = pos + chunkLenLong.toInt()
            var absTick = 0L
            var runningStatus = -1

            while (pos < trackEnd) {
                totalEvents += 1
                if (totalEvents > MAX_MIDI_EVENTS) {
                    return ScoreImportResult.Failure("MIDI event count exceeds safety cap ($MAX_MIDI_EVENTS).")
                }
                val (delta, nextPos) = readVlq(bytes, pos, trackEnd)
                    ?: return ScoreImportResult.Failure("Malformed or overflowing MIDI VLQ delta-time.")
                pos = nextPos
                absTick += delta

                if (pos >= trackEnd) break
                val first = bytes[pos].toInt() and 0xFF
                val status: Int
                if (first >= 0x80) {
                    status = first
                    pos += 1
                    if (status < 0xF0) runningStatus = status
                } else {
                    if (runningStatus < 0) return ScoreImportResult.Failure("Invalid MIDI running status.")
                    status = runningStatus
                }

                when {
                    status == 0xFF -> {
                        if (pos >= trackEnd) return ScoreImportResult.Failure("Truncated MIDI meta event.")
                        val metaType = bytes[pos++].toInt() and 0xFF
                        val (metaLenLong, afterLenPos) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreImportResult.Failure("Malformed MIDI meta length.")
                        pos = afterLenPos
                        val metaLen = metaLenLong.toInt()
                        if (metaLen < 0 || metaLen > trackEnd - pos) {
                            return ScoreImportResult.Failure("Truncated MIDI meta payload.")
                        }
                        if (metaType == 0x03 && metaLen > 0) {
                            val rawTitle = String(bytes, pos, metaLen, Charsets.UTF_8)
                            trackTitle = sanitizeText(rawTitle, "Imported MIDI Score")
                        } else if (metaType == 0x51 && metaLen == 3) {
                            val usPerQuarter = ((bytes[pos].toInt() and 0xFF) shl 16) or
                                ((bytes[pos + 1].toInt() and 0xFF) shl 8) or
                                (bytes[pos + 2].toInt() and 0xFF)
                            if (usPerQuarter > 0) {
                                bpm = (60_000_000L / usPerQuarter).toInt().coerceIn(40, 240)
                            }
                        }
                        pos += metaLen
                    }
                    status == 0xF0 || status == 0xF7 -> {
                        val (sysLenLong, afterLenPos) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreImportResult.Failure("Malformed MIDI SysEx length.")
                        pos = afterLenPos
                        val sysLen = sysLenLong.toInt()
                        if (sysLen < 0 || sysLen > trackEnd - pos) {
                            return ScoreImportResult.Failure("Truncated MIDI SysEx payload.")
                        }
                        pos += sysLen
                    }
                    (status and 0xF0) == 0xC0 || (status and 0xF0) == 0xD0 -> {
                        if (pos >= trackEnd) return ScoreImportResult.Failure("Truncated MIDI program/aftertouch event.")
                        pos += 1
                    }
                    (status and 0xF0) in listOf(0x80, 0x90, 0xA0, 0xB0, 0xE0) -> {
                        if (pos + 2 > trackEnd) return ScoreImportResult.Failure("Truncated MIDI channel event.")
                        val d1 = bytes[pos++].toInt() and 0xFF
                        val d2 = bytes[pos++].toInt() and 0xFF
                        if ((status and 0xF0) == 0x90 && d2 > 0) {
                            val list = tickChords.getOrPut(absTick) { mutableListOf() }
                            if (list.size < MAX_NOTES_PER_CHORD) {
                                list.add(d1.coerceIn(21, 108))
                            }
                        }
                    }
                    else -> return ScoreImportResult.Failure("Unsupported MIDI status byte 0x${status.toString(16)}.")
                }
            }
            pos = trackEnd
        }

        val chords = tickChords.values
            .map { it.distinct().sorted().take(MAX_NOTES_PER_CHORD) }
            .filter { it.isNotEmpty() }
            .take(MAX_MEASURES)
        if (chords.isEmpty()) {
            return ScoreImportResult.Failure("MIDI file contained no playable note events.")
        }
        return ScoreImportResult.Success(buildImportedScore("SMF MIDI", trackTitle, bpm, chords))
    }

    fun importMusicXml(rawXml: String): ScoreImportResult {
        val byteLen = rawXml.toByteArray(Charsets.UTF_8).size
        if (byteLen == 0 || byteLen > MAX_IMPORT_BYTES) {
            return ScoreImportResult.Failure("MusicXML file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB.")
        }
        if (xxeGuardRegex.containsMatchIn(rawXml)) {
            return ScoreImportResult.Failure("Rejected unsafe DOCTYPE or ENTITY declaration (XXE guard).")
        }
        if (!rawXml.contains("<score-partwise", ignoreCase = true) && !rawXml.contains("<measure", ignoreCase = true)) {
            return ScoreImportResult.Failure("Unrecognized MusicXML structure (missing <score-partwise> or <measure>).")
        }

        val titleRaw = workTitleRegex.find(rawXml)?.groupValues?.getOrNull(1) ?: "Imported MusicXML Score"
        val title = sanitizeText(decodeBasicXmlEntities(titleRaw), "Imported MusicXML Score")
        val bpm = tempoAttrRegex.find(rawXml)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.toInt()?.coerceIn(40, 240) ?: 88

        val chords = mutableListOf<List<Int>>()
        val measureMatches = measureBlockRegex.findAll(rawXml).take(MAX_MEASURES)
        for (mMatch in measureMatches) {
            val body = mMatch.groupValues[1]
            val timeline = TreeMap<Int, MutableList<Int>>()
            var cursor = 0
            var lastNoteStart = 0

            for (elem in noteOrBackupRegex.findAll(body)) {
                val tag = elem.value
                val dur = (durationRegex.find(tag)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 32)
                when {
                    tag.startsWith("<backup", ignoreCase = true) -> {
                        cursor = (cursor - dur).coerceAtLeast(0)
                    }
                    tag.startsWith("<forward", ignoreCase = true) -> {
                        cursor += dur
                    }
                    tag.startsWith("<note", ignoreCase = true) -> {
                        val isChord = tag.contains("<chord", ignoreCase = true)
                        val noteTick = if (isChord) lastNoteStart else cursor
                        val isRest = tag.contains("<rest", ignoreCase = true)
                        if (!isRest) {
                            val midi = parsePitchToMidi(tag)
                            if (midi != null) {
                                val slot = timeline.getOrPut(noteTick) { mutableListOf() }
                                if (slot.size < MAX_NOTES_PER_CHORD) {
                                    slot.add(midi)
                                }
                            }
                        }
                        if (!isChord) {
                            lastNoteStart = cursor
                            cursor += dur
                        }
                    }
                }
            }
            timeline.values.forEach { slot ->
                if (chords.size < MAX_MEASURES) {
                    val clean = slot.distinct().sorted().take(MAX_NOTES_PER_CHORD)
                    if (clean.isNotEmpty()) chords.add(clean)
                }
            }
        }

        if (chords.isEmpty()) {
            return ScoreImportResult.Failure("MusicXML contained no pitched <note> elements.")
        }
        return ScoreImportResult.Success(buildImportedScore("MusicXML 4.0", title, bpm, chords))
    }

    private fun parsePitchToMidi(noteXml: String): Int? {
        val stepChar = stepRegex.find(noteXml)?.groupValues?.getOrNull(1)?.uppercase()?.firstOrNull() ?: return null
        val alter = alterRegex.find(noteXml)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(-2, 2) ?: 0
        val octave = octaveRegex.find(noteXml)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 8) ?: return null
        val basePc = when (stepChar) {
            'C' -> 0
            'D' -> 2
            'E' -> 4
            'F' -> 5
            'G' -> 7
            'A' -> 9
            'B' -> 11
            else -> return null
        }
        val midi = (octave + 1) * 12 + basePc + alter
        return midi.coerceIn(21, 108)
    }

    private fun buildImportedScore(
        formatLabel: String,
        title: String,
        bpm: Int,
        chords: List<List<Int>>,
    ): ImportedScore {
        val symbols = chords.map { notes ->
            if (notes.size == 1) {
                ChordScaleAnalyzer.noteLabelForMidi(notes.first())
            } else {
                ChordScaleAnalyzer.analyze(notes).primaryChord?.displayName
                    ?: notes.joinToString("-") { ChordScaleAnalyzer.noteLabelForMidi(it) }
            }
        }
        return ImportedScore(
            formatLabel = formatLabel,
            title = title,
            bpm = bpm,
            chordsMidi = chords,
            chordSymbols = symbols,
        )
    }

    private fun sanitizeText(raw: String, fallback: String): String {
        val clean = buildString {
            raw.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (!isBidi && (code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r')) {
                    append(if (ch == '\t' || ch == '\n' || ch == '\r') ' ' else ch)
                }
            }
        }.replace(Regex("\\s+"), " ").trim().take(MAX_TITLE_CHARS)
        return clean.ifEmpty { fallback }
    }

    private fun decodeBasicXmlEntities(s: String): String = s
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")

    private fun readU16(bytes: ByteArray, offset: Int): Int =
        ((bytes[offset].toInt() and 0xFF) shl 8) or (bytes[offset + 1].toInt() and 0xFF)

    private fun readU32(bytes: ByteArray, offset: Int): Long =
        ((bytes[offset].toLong() and 0xFF) shl 24) or
            ((bytes[offset + 1].toLong() and 0xFF) shl 16) or
            ((bytes[offset + 2].toLong() and 0xFF) shl 8) or
            (bytes[offset + 3].toLong() and 0xFF)

    private fun readVlq(bytes: ByteArray, startPos: Int, endPos: Int): Pair<Long, Int>? {
        var pos = startPos
        var value = 0L
        for (i in 0 until 4) {
            if (pos >= endPos) return null
            val b = bytes[pos++].toInt() and 0xFF
            value = (value shl 7) or (b and 0x7F).toLong()
            if ((b and 0x80) == 0) {
                return value to pos
            }
        }
        return null // Overflow (> 4 VLQ bytes)
    }
}
