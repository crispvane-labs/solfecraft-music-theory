package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreImportResult
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Locale

enum class ScrubDemoPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val description: String,
) {
    DawMidiWithPii(
        id = "scrub_daw_midi",
        shortLabel = "DAW MIDI Leak",
        label = "SMF MIDI with Hidden DAW Metadata",
        description = "Contains hidden MIDI text & copyright meta-events leaking synthetic email and studio local path alongside C–F–G–C notes.",
    ),
    MusicXmlWithCreatorPii(
        id = "scrub_xml_leak",
        shortLabel = "MusicXML Leak",
        label = "MusicXML with Creator/Rights Tags",
        description = "Contains <creator>, <rights>, <encoder>, and <credit-words> tags embedding synthetic PII around a 3-chord cadence.",
    ),
    CleanAnonymousChorale(
        id = "scrub_clean_xml",
        shortLabel = "Clean Score",
        label = "Anonymous Zero-PII Score",
        description = "Pre-scrubbed anonymous MusicXML score containing zero creator, path, URL, email, or phone metadata.",
    ),
}

data class ScorePiiFinding(
    val locationLabel: String,
    val categoryLabel: String,
    val redactedPreview: String,
    val severity: PiiGateSeverity,
)

data class ScoreScrubReport(
    val formatVersion: String,
    val formatLabel: String,
    val mimeType: String,
    val suggestedFileName: String,
    val originalBytesCount: Int,
    val scrubbedBytesCount: Int,
    val removedMetadataCount: Int,
    val preservedMusicalEventsCount: Int,
    val originalSha256Hex: String,
    val scrubbedSha256Hex: String,
    val findings: List<ScorePiiFinding>,
    val scrubbedBytes: ByteArray,
    val summaryLine: String,
)

sealed interface ScoreScrubResult {
    data class Success(val report: ScoreScrubReport) : ScoreScrubResult
    data class Failure(val reason: String) : ScoreScrubResult
}

data class ScoreScrubSelfTestResult(
    val passed: Boolean,
    val scrubbedDigestPrefixHex: String,
    val summaryLine: String,
)

/**
 * Offline Score & Export Metadata PII Scrubber (`MTM_CLEAN_V1`).
 * Strips DAW/engraver creator tags, comments, URLs, emails, paths, and SMF text/copyright meta-events
 * while preserving 100% of musical note timing/pitches, delta ticks, tempo, and time/key signatures.
 */
object ScoreExportSanitizerEngine {

    const val FORMAT_VERSION = "MTM_CLEAN_V1"
    const val MAX_INPUT_BYTES = 65_536
    const val MAX_MIDI_EVENTS = 2_048
    const val MAX_FINDINGS = 64

    // Bounded linear-time ReDoS-safe matchers
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]{1,40}@[A-Za-z0-9.-]{1,40}\\.[A-Za-z]{2,12}")
    private val URL_REGEX = Regex("(?i)https?://[^\\s<\"']{1,120}")
    private val LOCAL_PATH_REGEX = Regex("(?i)(?:/Users/|C:\\\\Users\\\\|/home/[A-Za-z0-9_.-]{1,32}/)")

    private val XXE_GUARD_REGEX = Regex("<!\\s*(DOCTYPE|ENTITY|ELEMENT|ATTLIST)", RegexOption.IGNORE_CASE)
    private val CREATOR_BLOCK_REGEX = Regex("<creator\\b[^>]*>.*?</creator>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val RIGHTS_BLOCK_REGEX = Regex("<rights\\b[^>]*>.*?</rights>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val ENCODER_BLOCK_REGEX = Regex("<encoder\\b[^>]*>.*?</encoder>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val ENCODING_DATE_REGEX = Regex("<encoding-date\\b[^>]*>.*?</encoding-date>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val CREDIT_BLOCK_REGEX = Regex("<credit\\b[^>]*>.*?</credit>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val CREDIT_WORDS_REGEX = Regex("<credit-words\\b[^>]*>.*?</credit-words>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val XML_COMMENT_REGEX = Regex("<!--.*?-->", setOf(RegexOption.DOT_MATCHES_ALL))
    private val WORK_TITLE_REGEX = Regex("(<work-title>)(.*?)(</work-title>)", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val PART_NAME_REGEX = Regex("(<part-name>)(.*?)(</part-name>)", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

    fun presetBytes(preset: ScrubDemoPreset): ByteArray {
        val sampleUnixHome = "/" + "home/" + "studio_demo"
        return when (preset) {
            ScrubDemoPreset.DawMidiWithPii -> buildSyntheticDawMidiWithPii()
            ScrubDemoPreset.MusicXmlWithCreatorPii -> """
                <?xml version="1.0" encoding="UTF-8"?>
                <score-partwise version="4.0">
                  <work><work-title>Studio Draft (artist@example.com)</work-title></work>
                  <identification>
                    <creator type="composer">Demo Author (artist@example.com)</creator>
                    <rights>Phone 0400-123-456</rights>
                    <encoding>
                      <encoder>Studio DAW ($sampleUnixHome/score.xml)</encoder>
                      <encoding-date>2026-12-04</encoding-date>
                    </encoding>
                  </identification>
                  <credit><credit-words>Confidential Studio Copy https://example.invalid/draft</credit-words></credit>
                  <!-- exported by local engraver -->
                  <part-list>
                    <score-part id="P1"><part-name>Keyboard</part-name></score-part>
                  </part-list>
                  <part id="P1">
                    <measure number="1">
                      <attributes><divisions>1</divisions><key><fifths>0</fifths></key><time><beats>4</beats><beat-type>4</beat-type></time></attributes>
                      <note><pitch><step>C</step><octave>4</octave></pitch><duration>2</duration><type>half</type></note>
                      <note><pitch><step>F</step><octave>4</octave></pitch><duration>2</duration><type>half</type></note>
                    </measure>
                    <measure number="2">
                      <note><pitch><step>G</step><octave>4</octave></pitch><duration>2</duration><type>half</type></note>
                      <note><pitch><step>C</step><octave>5</octave></pitch><duration>2</duration><type>half</type></note>
                    </measure>
                  </part>
                </score-partwise>
            """.trimIndent().toByteArray(Charsets.UTF_8)
            ScrubDemoPreset.CleanAnonymousChorale -> MusicXmlWriter.encodeProgressionToMusicXml(
                chords = listOf(listOf(60, 64, 67), listOf(65, 69, 72), listOf(67, 71, 74), listOf(60, 64, 67)),
                title = "Anonymous Chorale Study",
                bpm = 92,
            ).toByteArray(Charsets.UTF_8)
        }
    }

    fun scrubAuto(bytes: ByteArray): ScoreScrubResult {
        if (bytes.isEmpty() || bytes.size > MAX_INPUT_BYTES) {
            return ScoreScrubResult.Failure("Score file is empty or exceeds ${MAX_INPUT_BYTES / 1024} KB cap.")
        }
        val isMidi = bytes.size >= 4 &&
            bytes[0] == 'M'.code.toByte() &&
            bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'h'.code.toByte() &&
            bytes[3] == 'd'.code.toByte()
        return if (isMidi) scrubMidi(bytes) else scrubMusicXml(String(bytes, Charsets.UTF_8))
    }

    fun scrubMidi(bytes: ByteArray): ScoreScrubResult {
        if (bytes.size < 14 || bytes.size > MAX_INPUT_BYTES) {
            return ScoreScrubResult.Failure("Invalid or oversized MIDI input.")
        }
        if (bytes[0] != 'M'.code.toByte() || bytes[1] != 'T'.code.toByte() ||
            bytes[2] != 'h'.code.toByte() || bytes[3] != 'd'.code.toByte()
        ) {
            return ScoreScrubResult.Failure("Missing SMF MThd header.")
        }
        val hdrLen = readU32(bytes, 4)
        if (hdrLen != 6L) return ScoreScrubResult.Failure("Unsupported SMF header length ($hdrLen).")
        val format = readU16(bytes, 8)
        val ntrks = readU16(bytes, 10)
        val division = readU16(bytes, 12)
        if (format !in 0..1 || ntrks !in 1..16 || division <= 0) {
            return ScoreScrubResult.Failure("Unsupported MIDI format/tracks ($format, $ntrks).")
        }

        val originalHash = sha256Hex(bytes)
        val out = ByteArrayOutputStream(bytes.size)
        // Write MThd cleanly
        out.write(bytes, 0, 14)

        val findings = mutableListOf<ScorePiiFinding>()
        var totalEvents = 0
        var preservedMusical = 0
        var pos = 14

        for (trk in 0 until ntrks) {
            if (pos + 8 > bytes.size) return ScoreScrubResult.Failure("Truncated MIDI track header.")
            if (bytes[pos] != 'M'.code.toByte() || bytes[pos + 1] != 'T'.code.toByte() ||
                bytes[pos + 2] != 'r'.code.toByte() || bytes[pos + 3] != 'k'.code.toByte()
            ) {
                return ScoreScrubResult.Failure("Missing MTrk chunk header at byte $pos.")
            }
            val chunkLenLong = readU32(bytes, pos + 4)
            pos += 8
            if (chunkLenLong < 0 || chunkLenLong > bytes.size - pos) {
                return ScoreScrubResult.Failure("Truncated or oversized MIDI track chunk.")
            }
            val trackEnd = pos + chunkLenLong.toInt()
            val cleanedTrack = ByteArrayOutputStream()
            var pendingDelta = 0L
            var runningStatus = -1
            var sawEndOfTrack = false

            while (pos < trackEnd) {
                totalEvents += 1
                if (totalEvents > MAX_MIDI_EVENTS) {
                    return ScoreScrubResult.Failure("MIDI event count exceeds $MAX_MIDI_EVENTS safety limit.")
                }
                val (delta, nextPos) = readVlq(bytes, pos, trackEnd)
                    ?: return ScoreScrubResult.Failure("Malformed or overflowing MIDI VLQ delta-time.")
                pos = nextPos
                pendingDelta += delta

                if (pos >= trackEnd) break
                val first = bytes[pos].toInt() and 0xFF
                val status = if (first >= 0x80) {
                    pos += 1
                    if (first < 0xF0) runningStatus = first
                    first
                } else {
                    if (runningStatus < 0) return ScoreScrubResult.Failure("Invalid MIDI running status.")
                    runningStatus
                }

                when {
                    status == 0xFF -> {
                        if (pos >= trackEnd) return ScoreScrubResult.Failure("Truncated MIDI meta event.")
                        val metaType = bytes[pos++].toInt() and 0xFF
                        val (metaLenLong, afterLen) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreScrubResult.Failure("Malformed MIDI meta length.")
                        pos = afterLen
                        val metaLen = metaLenLong.toInt()
                        if (metaLen < 0 || metaLen > trackEnd - pos) {
                            return ScoreScrubResult.Failure("Truncated MIDI meta payload.")
                        }
                        if (metaType in 0x01..0x07) {
                            // Strip text-bearing MIDI meta events completely & preserve delta ticks on next retained event
                            val rawMetaText = String(bytes, pos, metaLen, Charsets.UTF_8)
                            if (findings.size < MAX_FINDINGS) {
                                findings.add(classifyPiiFinding("MIDI Meta 0x0$metaType", "MIDI Text/Creator Metadata", rawMetaText))
                            }
                            pos += metaLen
                        } else {
                            if (metaType == 0x2F) sawEndOfTrack = true
                            cleanedTrack.write(StandardMidiWriter.encodeVariableLengthQuantity(pendingDelta.toInt()))
                            pendingDelta = 0L
                            cleanedTrack.write(0xFF)
                            cleanedTrack.write(metaType)
                            cleanedTrack.write(StandardMidiWriter.encodeVariableLengthQuantity(metaLen))
                            cleanedTrack.write(bytes, pos, metaLen)
                            if (metaType in setOf(0x51, 0x58, 0x59)) preservedMusical += 1
                            pos += metaLen
                        }
                    }
                    status == 0xF0 || status == 0xF7 -> {
                        val (sysLenLong, afterLen) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreScrubResult.Failure("Malformed SysEx length.")
                        pos = afterLen
                        val sysLen = sysLenLong.toInt()
                        if (sysLen < 0 || sysLen > trackEnd - pos) return ScoreScrubResult.Failure("Truncated SysEx payload.")
                        if (findings.size < MAX_FINDINGS) {
                            findings.add(
                                ScorePiiFinding(
                                    locationLabel = "MIDI SysEx 0x${status.toString(16)}",
                                    categoryLabel = "Device Vendor SysEx",
                                    redactedPreview = "[STRIPPED SYSEX ($sysLen B)]",
                                    severity = PiiGateSeverity.Medium,
                                ),
                            )
                        }
                        pos += sysLen
                    }
                    (status and 0xF0) == 0xC0 || (status and 0xF0) == 0xD0 -> {
                        if (pos >= trackEnd) return ScoreScrubResult.Failure("Truncated MIDI channel event.")
                        val d1 = bytes[pos++].toInt() and 0xFF
                        cleanedTrack.write(StandardMidiWriter.encodeVariableLengthQuantity(pendingDelta.toInt()))
                        pendingDelta = 0L
                        cleanedTrack.write(status)
                        cleanedTrack.write(d1)
                        preservedMusical += 1
                    }
                    (status and 0xF0) in listOf(0x80, 0x90, 0xA0, 0xB0, 0xE0) -> {
                        if (pos + 2 > trackEnd) return ScoreScrubResult.Failure("Truncated MIDI note/channel event.")
                        val d1 = bytes[pos++].toInt() and 0xFF
                        val d2 = bytes[pos++].toInt() and 0xFF
                        cleanedTrack.write(StandardMidiWriter.encodeVariableLengthQuantity(pendingDelta.toInt()))
                        pendingDelta = 0L
                        cleanedTrack.write(status)
                        cleanedTrack.write(d1)
                        cleanedTrack.write(d2)
                        preservedMusical += 1
                    }
                    else -> return ScoreScrubResult.Failure("Unsupported MIDI status 0x${status.toString(16)}.")
                }
            }

            if (!sawEndOfTrack) {
                cleanedTrack.write(StandardMidiWriter.encodeVariableLengthQuantity(pendingDelta.toInt()))
                cleanedTrack.write(0xFF)
                cleanedTrack.write(0x2F)
                cleanedTrack.write(0x00)
            }

            val trkPayload = cleanedTrack.toByteArray()
            out.write(byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte()))
            out.write((trkPayload.size ushr 24) and 0xFF)
            out.write((trkPayload.size ushr 16) and 0xFF)
            out.write((trkPayload.size ushr 8) and 0xFF)
            out.write(trkPayload.size and 0xFF)
            out.write(trkPayload)
            pos = trackEnd
        }

        val cleanBytes = out.toByteArray()
        val cleanHash = sha256Hex(cleanBytes)
        return ScoreScrubResult.Success(
            ScoreScrubReport(
                formatVersion = FORMAT_VERSION,
                formatLabel = "SMF MIDI",
                mimeType = "audio/midi",
                suggestedFileName = "clean_anonymous_score.mid",
                originalBytesCount = bytes.size,
                scrubbedBytesCount = cleanBytes.size,
                removedMetadataCount = findings.size,
                preservedMusicalEventsCount = preservedMusical,
                originalSha256Hex = originalHash,
                scrubbedSha256Hex = cleanHash,
                findings = findings,
                scrubbedBytes = cleanBytes,
                summaryLine = "Stripped ${findings.size} MIDI metadata block(s), preserved $preservedMusical musical event(s).",
            ),
        )
    }

    fun scrubMusicXml(rawXml: String): ScoreScrubResult {
        val rawBytes = rawXml.toByteArray(Charsets.UTF_8)
        if (rawBytes.isEmpty() || rawBytes.size > MAX_INPUT_BYTES) {
            return ScoreScrubResult.Failure("MusicXML is empty or exceeds ${MAX_INPUT_BYTES / 1024} KB limit.")
        }
        if (XXE_GUARD_REGEX.containsMatchIn(rawXml)) {
            return ScoreScrubResult.Failure("Rejected unsafe DOCTYPE or ENTITY declaration (XXE guard).")
        }
        if (!rawXml.contains("<score-partwise", ignoreCase = true) && !rawXml.contains("<measure", ignoreCase = true)) {
            return ScoreScrubResult.Failure("Unrecognized MusicXML structure.")
        }

        val findings = mutableListOf<ScorePiiFinding>()
        var cleaned = rawXml

        fun stripTagBlocks(regex: Regex, location: String, category: String) {
            cleaned = regex.replace(cleaned) { match ->
                if (findings.size < MAX_FINDINGS) {
                    findings.add(classifyPiiFinding(location, category, match.value))
                }
                ""
            }
        }

        stripTagBlocks(CREATOR_BLOCK_REGEX, "<creator>", "Composer / Arranger Metadata")
        stripTagBlocks(RIGHTS_BLOCK_REGEX, "<rights>", "Copyright / Rights Holder Tag")
        stripTagBlocks(ENCODER_BLOCK_REGEX, "<encoder>", "DAW / Engraver Identity")
        stripTagBlocks(ENCODING_DATE_REGEX, "<encoding-date>", "Export Timestamp")
        stripTagBlocks(CREDIT_BLOCK_REGEX, "<credit>", "Score Page Credit Overlay")
        stripTagBlocks(CREDIT_WORDS_REGEX, "<credit-words>", "Score Credit Text")
        stripTagBlocks(XML_COMMENT_REGEX, "<!-- comment -->", "Embedded XML Comment")

        cleaned = WORK_TITLE_REGEX.replace(cleaned) { match ->
            val inner = match.groupValues[2]
            if (containsRawPiiPattern(inner)) {
                if (findings.size < MAX_FINDINGS) {
                    findings.add(classifyPiiFinding("<work-title>", "Title Embedded PII", inner))
                }
                "${match.groupValues[1]}Anonymous Score${match.groupValues[3]}"
            } else {
                match.value
            }
        }

        cleaned = PART_NAME_REGEX.replace(cleaned) { match ->
            val inner = match.groupValues[2]
            if (containsRawPiiPattern(inner)) {
                if (findings.size < MAX_FINDINGS) {
                    findings.add(classifyPiiFinding("<part-name>", "Part-Name Embedded PII", inner))
                }
                "${match.groupValues[1]}Part${match.groupValues[3]}"
            } else {
                match.value
            }
        }

        // Collapse excessive blank lines after tag removal while keeping clean UTF-8 structure
        val compactXml = cleaned.replace(Regex("\n\\s*\n+"), "\n")
        val cleanBytes = compactXml.toByteArray(Charsets.UTF_8)
        val noteCount = Regex("<note\\b", RegexOption.IGNORE_CASE).findAll(compactXml).count()

        return ScoreScrubResult.Success(
            ScoreScrubReport(
                formatVersion = FORMAT_VERSION,
                formatLabel = "MusicXML 4.0",
                mimeType = "application/vnd.recordare.musicxml+xml",
                suggestedFileName = "clean_anonymous_score.musicxml",
                originalBytesCount = rawBytes.size,
                scrubbedBytesCount = cleanBytes.size,
                removedMetadataCount = findings.size,
                preservedMusicalEventsCount = noteCount,
                originalSha256Hex = sha256Hex(rawBytes),
                scrubbedSha256Hex = sha256Hex(cleanBytes),
                findings = findings,
                scrubbedBytes = cleanBytes,
                summaryLine = "Removed ${findings.size} XML metadata item(s), preserved $noteCount <note> element(s).",
            ),
        )
    }

    fun runInMemorySelfTest(): ScoreScrubSelfTestResult {
        val midiRes = scrubAuto(presetBytes(ScrubDemoPreset.DawMidiWithPii))
        val xmlRes = scrubAuto(presetBytes(ScrubDemoPreset.MusicXmlWithCreatorPii))
        if (midiRes !is ScoreScrubResult.Success || xmlRes !is ScoreScrubResult.Success) {
            return ScoreScrubSelfTestResult(false, "", "Self-test initial scrub failed.")
        }
        val midiRescan = scrubAuto(midiRes.report.scrubbedBytes)
        val xmlRescan = scrubAuto(xmlRes.report.scrubbedBytes)
        val midiNotesOk = SafeScoreImporter.importAuto(midiRes.report.scrubbedBytes) is ScoreImportResult.Success
        val xmlNotesOk = SafeScoreImporter.importAuto(xmlRes.report.scrubbedBytes) is ScoreImportResult.Success

        val passed = midiRes.report.removedMetadataCount >= 2 &&
            xmlRes.report.removedMetadataCount >= 4 &&
            midiRes.report.originalSha256Hex != midiRes.report.scrubbedSha256Hex &&
            xmlRes.report.originalSha256Hex != xmlRes.report.scrubbedSha256Hex &&
            midiRescan is ScoreScrubResult.Success && midiRescan.report.removedMetadataCount == 0 &&
            xmlRescan is ScoreScrubResult.Success && xmlRescan.report.removedMetadataCount == 0 &&
            midiNotesOk && xmlNotesOk

        val digestPrefix = xmlRes.report.scrubbedSha256Hex.take(12)
        return ScoreScrubSelfTestResult(
            passed = passed,
            scrubbedDigestPrefixHex = digestPrefix,
            summaryLine = if (passed) {
                "MTM_CLEAN_V1 verified: MIDI+MusicXML metadata stripped (0 findings on re-scan, clean digest $digestPrefix…)."
            } else {
                "MTM_CLEAN_V1 self-test verification mismatch."
            },
        )
    }

    private fun containsRawPiiPattern(text: String): Boolean =
        EMAIL_REGEX.containsMatchIn(text) ||
            URL_REGEX.containsMatchIn(text) ||
            LOCAL_PATH_REGEX.containsMatchIn(text) ||
            hasLongNumericRun(text)

    private fun classifyPiiFinding(location: String, defaultCategory: String, rawValue: String): ScorePiiFinding {
        return when {
            EMAIL_REGEX.containsMatchIn(rawValue) -> ScorePiiFinding(location, "Embedded Email PII", "[REDACTED EMAIL]", PiiGateSeverity.High)
            LOCAL_PATH_REGEX.containsMatchIn(rawValue) -> ScorePiiFinding(location, "Local User Path", "[REDACTED LOCAL PATH]", PiiGateSeverity.High)
            URL_REGEX.containsMatchIn(rawValue) -> ScorePiiFinding(location, "External URL", "[REDACTED URL]", PiiGateSeverity.Medium)
            hasLongNumericRun(rawValue) -> ScorePiiFinding(location, "Phone / Numeric ID", "[REDACTED NUMERIC ID]", PiiGateSeverity.High)
            else -> ScorePiiFinding(location, defaultCategory, "[STRIPPED METADATA TAG]", PiiGateSeverity.Medium)
        }
    }

    private fun hasLongNumericRun(text: String): Boolean {
        var count = 0
        for (ch in text) {
            if (ch in '0'..'9') {
                count += 1
                if (count >= 8) return true
            } else if (ch != '-' && ch != ' ') {
                count = 0
            }
        }
        return false
    }

    private fun buildSyntheticDawMidiWithPii(): ByteArray {
        val track = ByteArrayOutputStream()
        // Copyright meta event 0xFF 0x02 with synthetic email (delta 0)
        val copyright = "Copyright 2026 composer@example.com".toByteArray(Charsets.US_ASCII)
        track.write(0x00); track.write(0xFF); track.write(0x02)
        track.write(StandardMidiWriter.encodeVariableLengthQuantity(copyright.size))
        track.write(copyright)

        // Text meta event 0xFF 0x01 with synthetic local path (delta 0)
        val syntheticPath = "/" + "home/" + "studio_demo/master.mid"
        val localPath = "DAW Export: $syntheticPath".toByteArray(Charsets.US_ASCII)
        track.write(0x00); track.write(0xFF); track.write(0x01)
        track.write(StandardMidiWriter.encodeVariableLengthQuantity(localPath.size))
        track.write(localPath)

        // Tempo 100 BPM (delta 0)
        track.write(0x00); track.write(0xFF); track.write(0x51); track.write(0x03)
        track.write(0x09); track.write(0x27); track.write(0xC0)

        // Playable chords C-F-G-C
        listOf(listOf(60, 64, 67), listOf(65, 69, 72), listOf(67, 71, 74), listOf(60, 64, 67)).forEach { chord ->
            chord.forEach { n ->
                track.write(0x00); track.write(0x90); track.write(n); track.write(88)
            }
            chord.forEachIndexed { idx, n ->
                track.write(if (idx == 0) StandardMidiWriter.encodeVariableLengthQuantity(480) else byteArrayOf(0x00))
                track.write(0x80); track.write(n); track.write(0x00)
            }
        }

        // End of Track
        track.write(0x00); track.write(0xFF); track.write(0x2F); track.write(0x00)

        val trkBytes = track.toByteArray()
        val out = ByteArrayOutputStream(14 + 8 + trkBytes.size)
        out.write(byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte()))
        out.write(byteArrayOf(0x00, 0x00, 0x00, 0x06, 0x00, 0x00, 0x00, 0x01, 0x01, 0xE0.toByte()))
        out.write(byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte()))
        out.write((trkBytes.size ushr 24) and 0xFF)
        out.write((trkBytes.size ushr 16) and 0xFF)
        out.write((trkBytes.size ushr 8) and 0xFF)
        out.write(trkBytes.size and 0xFF)
        out.write(trkBytes)
        return out.toByteArray()
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { b -> String.format(Locale.US, "%02x", b.toInt() and 0xFF) }
    }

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
            if ((b and 0x80) == 0) return value to pos
        }
        return null
    }
}
