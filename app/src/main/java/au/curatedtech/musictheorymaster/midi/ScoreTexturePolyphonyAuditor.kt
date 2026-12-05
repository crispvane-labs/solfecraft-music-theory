package au.curatedtech.musictheorymaster.midi

import java.util.TreeMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class TextureAuditPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val summary: String,
) {
    MonophonicChant(
        id = "texture_monophonic_chant",
        shortLabel = "Monophony",
        label = "Gregorian Monophonic Chant",
        summary = "Single unaccompanied melodic line across 4 bars (1 active voice throughout, wide clear midrange).",
    ),
    HomophonicChorale(
        id = "texture_homophonic_chorale",
        shortLabel = "Homophony",
        label = "SATB Homophonic Chorale",
        summary = "Four block-aligned voices moving together in open chorale spacing with zero low-interval muddiness.",
    ),
    PolyphonicFugue(
        id = "texture_polyphonic_fugue",
        shortLabel = "Polyphony",
        label = "Staggered 4-Voice Fugue Entry",
        summary = "Imitative voice entries stack from 1 to 4 independent parts with staggered attacks across bars 1–4.",
    ),
    MuddyLowSpacing(
        id = "texture_muddy_low_lil",
        shortLabel = "Muddy Low LIL",
        label = "Muddy Low-Register Spacing (LIL Alert)",
        summary = "Contains close low-register 2nds (< E3/52), 3rds (< C3/48), and 4ths (< Bb2/46) violating the Low-Interval Limit.",
    ),
}

data class LowIntervalViolation(
    val barNumber1Based: Int,
    val lowMidi: Int,
    val highMidi: Int,
    val intervalName: String,
    val thresholdMidi: Int,
    val detail: String,
)

data class BarTextureMetrics(
    val barNumber1Based: Int,
    val peakPolyphony: Int,
    val avgPolyphony: Float,
    val chordSpreadSemitones: Int,
    val lowestMidi: Int?,
    val highestMidi: Int?,
    val lilViolationsInBar: Int,
    val textureLabel: String,
    val auditionChords: List<List<Int>>,
)

data class ScoreTextureAuditReport(
    val sourceTitle: String,
    val formatLabel: String,
    val barCount: Int,
    val textureBadge: String,
    val maxPolyphony: Int,
    val meanPolyphony: Float,
    val homophonicSyncPct: Int,
    val voiceIndependencePct: Int,
    val lilViolations: List<LowIntervalViolation>,
    val keyBarNumber: Int,
    val keyBarAuditionChords: List<List<Int>>,
    val bars: List<BarTextureMetrics>,
    val textReport: String,
)

sealed interface ScoreTextureAuditResult {
    data class Success(val report: ScoreTextureAuditReport) : ScoreTextureAuditResult
    data class Failure(val reason: String) : ScoreTextureAuditResult
}

/**
 * Offline Score Texture, Polyphony & Low-Interval Limit (LIL) Spacing Auditor.
 * Hardened bounds: <= 64 KB input, <= 32 bars, <= 2,048 events, <= 4-byte VLQ, strict XXE refusal.
 */
object ScoreTexturePolyphonyAuditor {
    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_BARS = SafeScoreImporter.MAX_MEASURES
    const val MAX_EVENTS = SafeScoreImporter.MAX_MIDI_EVENTS
    const val MAX_TRACKS = 16
    private const val TICKS_PER_QUARTER = 480
    private const val BAR_TICKS_4_4 = 1920

    private val xxeGuardRegex = Regex("<!\\s*(DOCTYPE|ENTITY|ELEMENT|ATTLIST)", RegexOption.IGNORE_CASE)
    private val workTitleRegex = Regex("<work-title>\\s*([^<]{1,120})\\s*</work-title>", RegexOption.IGNORE_CASE)
    private val divisionsRegex = Regex("<divisions>\\s*(\\d+)\\s*</divisions>", RegexOption.IGNORE_CASE)
    private val beatsRegex = Regex("<beats>\\s*(\\d+)\\s*</beats>", RegexOption.IGNORE_CASE)
    private val beatTypeRegex = Regex("<beat-type>\\s*(\\d+)\\s*</beat-type>", RegexOption.IGNORE_CASE)
    private val measureRegex = Regex("<measure\\b[^>]*>(.*?)</measure>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val noteElementRegex = Regex("<note\\b[^>]*>.*?</note>|<backup\\b[^>]*>.*?</backup>|<forward\\b[^>]*>.*?</forward>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val stepRegex = Regex("<step>\\s*([A-Ga-g])\\s*</step>", RegexOption.IGNORE_CASE)
    private val alterRegex = Regex("<alter>\\s*(-?\\d+)\\s*</alter>", RegexOption.IGNORE_CASE)
    private val octaveRegex = Regex("<octave>\\s*(-?\\d+)\\s*</octave>", RegexOption.IGNORE_CASE)
    private val durationRegex = Regex("<duration>\\s*(\\d+)\\s*</duration>", RegexOption.IGNORE_CASE)
    private val voiceRegex = Regex("<voice>\\s*([^<]{1,16})\\s*</voice>", RegexOption.IGNORE_CASE)

    private data class TimedNote(
        val barIdx: Int,
        val startTickInBar: Int,
        val durationTicks: Int,
        val midi: Int,
        val voiceId: String,
    )

    fun formatMidiNoteName(midi: Int): String {
        val names = arrayOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")
        val clamped = midi.coerceIn(0, 127)
        val pc = clamped % 12
        val octave = (clamped / 12) - 1
        return "${names[pc]}$octave"
    }

    fun auditPreset(preset: TextureAuditPreset): ScoreTextureAuditResult {
        val notes = when (preset) {
            TextureAuditPreset.MonophonicChant -> buildList {
                val chantBars = listOf(
                    listOf(62, 65, 69, 67),
                    listOf(69, 70, 69, 67),
                    listOf(65, 67, 65, 64),
                    listOf(62, 64, 62, 62),
                )
                chantBars.forEachIndexed { barIdx, barNotes ->
                    barNotes.forEachIndexed { beatIdx, midi ->
                        add(TimedNote(barIdx, beatIdx * 480, 440, midi, "1"))
                    }
                }
            }

            TextureAuditPreset.HomophonicChorale -> buildList {
                val chorales = listOf(
                    listOf(48, 55, 64, 72), // C major open spacing (C3-G3-E4-C5)
                    listOf(53, 57, 65, 72), // F major
                    listOf(55, 59, 62, 71), // G major
                    listOf(48, 55, 64, 72), // C major
                )
                chorales.forEachIndexed { barIdx, chord ->
                    for (beat in 0..1) {
                        chord.forEachIndexed { vIdx, midi ->
                            add(TimedNote(barIdx, beat * 960, 900, midi, "${vIdx + 1}"))
                        }
                    }
                }
            }

            TextureAuditPreset.PolyphonicFugue -> buildList {
                // Bar 0: Subject in Bass/Tenor (1 voice)
                listOf(55, 59, 62, 60).forEachIndexed { b, m ->
                    add(TimedNote(0, b * 480, 440, m, "1"))
                }
                // Bar 1: Voice 1 countersubject + Voice 2 staggered eighth answer
                listOf(59, 60, 57, 55).forEachIndexed { b, m ->
                    add(TimedNote(1, b * 480, 440, m, "1"))
                }
                listOf(67, 69, 71, 69, 67, 66).forEachIndexed { step, m ->
                    add(TimedNote(1, 240 + step * 240, 220, m, "2"))
                }
                // Bar 2: Three independent staggered voices
                listOf(52, 55, 59, 57).forEachIndexed { b, m ->
                    add(TimedNote(2, b * 480, 440, m, "1"))
                }
                listOf(64, 67, 66, 64).forEachIndexed { b, m ->
                    add(TimedNote(2, b * 480 + 240, 240, m, "2"))
                }
                listOf(72, 74, 76, 74).forEachIndexed { b, m ->
                    add(TimedNote(2, b * 480 + 120, 340, m, "3"))
                }
                // Bar 3: Full 4-voice staggered fugal stretto
                listOf(48, 55, 52, 48).forEachIndexed { b, m ->
                    add(TimedNote(3, b * 480, 460, m, "1"))
                }
                listOf(60, 62, 64, 60).forEachIndexed { b, m ->
                    add(TimedNote(3, b * 480 + 120, 340, m, "2"))
                }
                listOf(67, 65, 64, 67).forEachIndexed { b, m ->
                    add(TimedNote(3, b * 480 + 240, 240, m, "3"))
                }
                listOf(76, 74, 72, 72).forEachIndexed { b, m ->
                    add(TimedNote(3, b * 480 + 360, 220, m, "4"))
                }
            }

            TextureAuditPreset.MuddyLowSpacing -> buildList {
                // Bar 0: Low Major 3rd C2 + E2 (36, 40) < 48 -> LIL violation!
                listOf(36, 40, 55, 64).forEachIndexed { vIdx, m ->
                    add(TimedNote(0, 0, 1800, m, "${vIdx + 1}"))
                }
                // Bar 1: Low Major 2nd F2 + G2 (41, 43) < 52 -> LIL violation!
                listOf(41, 43, 57, 65).forEachIndexed { vIdx, m ->
                    add(TimedNote(1, 0, 1800, m, "${vIdx + 1}"))
                }
                // Bar 2: Low Perfect 4th E2 + A2 (40, 45) < 46 -> LIL violation!
                listOf(40, 45, 59, 64).forEachIndexed { vIdx, m ->
                    add(TimedNote(2, 0, 1800, m, "${vIdx + 1}"))
                }
                // Bar 3: Clean resolved C3 + G3 + E4 + C5
                listOf(48, 55, 64, 72).forEachIndexed { vIdx, m ->
                    add(TimedNote(3, 0, 1800, m, "${vIdx + 1}"))
                }
            }
        }
        return ScoreTextureAuditResult.Success(
            analyzeNotes(
                sourceTitle = preset.label,
                formatLabel = "Built-in Preset",
                rawNotes = notes,
                barCount = 4,
            ),
        )
    }

    fun auditBytes(bytes: ByteArray, fileNameHint: String? = null): ScoreTextureAuditResult {
        if (bytes.isEmpty()) {
            return ScoreTextureAuditResult.Failure("Score file is empty.")
        }
        if (bytes.size > MAX_IMPORT_BYTES) {
            return ScoreTextureAuditResult.Failure("Score exceeds ${MAX_IMPORT_BYTES / 1024} KB offline import limit.")
        }

        val isMidi = bytes.size >= 14 &&
            bytes[0] == 'M'.code.toByte() &&
            bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'h'.code.toByte() &&
            bytes[3] == 'd'.code.toByte()

        if (isMidi) {
            return parseAndAuditMidi(bytes, sanitizeTitle(fileNameHint ?: "Imported MIDI Score"))
        }

        val text = bytes.toString(Charsets.UTF_8)
        if (xxeGuardRegex.containsMatchIn(text)) {
            return ScoreTextureAuditResult.Failure("Blocked MusicXML DOCTYPE/ENTITY declaration for XXE safety.")
        }
        if (text.contains("<score-partwise", ignoreCase = true) || text.contains("<measure", ignoreCase = true)) {
            return parseAndAuditMusicXml(text, sanitizeTitle(fileNameHint ?: "Imported MusicXML Score"))
        }
        return ScoreTextureAuditResult.Failure("Unsupported format. Please load a standard .mid or uncompressed .musicxml/.xml score.")
    }

    private fun parseAndAuditMidi(bytes: ByteArray, fallbackTitle: String): ScoreTextureAuditResult {
        fun u16(offset: Int): Int = ((bytes[offset].toInt() and 0xFF) shl 8) or (bytes[offset + 1].toInt() and 0xFF)
        fun u32(offset: Int): Int = ((bytes[offset].toInt() and 0xFF) shl 24) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
            (bytes[offset + 3].toInt() and 0xFF)

        val headerLen = u32(4)
        if (headerLen < 6 || 8 + headerLen > bytes.size) {
            return ScoreTextureAuditResult.Failure("Malformed MIDI header length.")
        }
        val trackCount = u16(10).coerceIn(0, MAX_TRACKS + 1)
        if (trackCount == 0 || trackCount > MAX_TRACKS) {
            return ScoreTextureAuditResult.Failure("MIDI track count out of safe bounds (1..$MAX_TRACKS).")
        }
        val division = u16(12)
        if (division <= 0 || (division and 0x8000) != 0) {
            return ScoreTextureAuditResult.Failure("Unsupported SMPTE MIDI time division.")
        }

        var cursor = 8 + headerLen
        var totalEvents = 0
        val collectedNotes = mutableListOf<TimedNote>()
        val barTicks = division * 4

        for (trackIdx in 0 until trackCount) {
            if (cursor + 8 > bytes.size) break
            val isMTrk = bytes[cursor] == 'M'.code.toByte() &&
                bytes[cursor + 1] == 'T'.code.toByte() &&
                bytes[cursor + 2] == 'r'.code.toByte() &&
                bytes[cursor + 3] == 'k'.code.toByte()
            if (!isMTrk) {
                return ScoreTextureAuditResult.Failure("Expected MTrk chunk at offset $cursor.")
            }
            val chunkLen = u32(cursor + 4)
            cursor += 8
            if (chunkLen < 0 || cursor + chunkLen > bytes.size) {
                return ScoreTextureAuditResult.Failure("Truncated MIDI track chunk.")
            }
            val trackEnd = cursor + chunkLen
            var tick = 0
            var runningStatus = -1
            val activeStarts = HashMap<Int, Int>()

            while (cursor < trackEnd) {
                // Bounded 4-byte VLQ decode
                var delta = 0
                var vlqCount = 0
                while (true) {
                    if (cursor >= trackEnd || vlqCount >= 4) {
                        return ScoreTextureAuditResult.Failure("Invalid MIDI VLQ delta exceeds 4 bytes.")
                    }
                    val b = bytes[cursor++].toInt() and 0xFF
                    vlqCount++
                    delta = (delta shl 7) or (b and 0x7F)
                    if ((b and 0x80) == 0) break
                }
                tick += delta
                if (++totalEvents > MAX_EVENTS) {
                    return ScoreTextureAuditResult.Failure("MIDI event count exceeded $MAX_EVENTS safety bound.")
                }
                if (cursor >= trackEnd) break

                val peek = bytes[cursor].toInt() and 0xFF
                val status: Int
                if (peek >= 0x80) {
                    status = peek
                    cursor++
                    if (status < 0xF0) runningStatus = status
                } else {
                    if (runningStatus < 0) {
                        return ScoreTextureAuditResult.Failure("Missing MIDI running status byte.")
                    }
                    status = runningStatus
                }

                when {
                    status == 0xFF -> {
                        if (cursor + 1 > trackEnd) break
                        cursor++ // meta type
                        var metaLen = 0
                        var mVlq = 0
                        while (cursor < trackEnd) {
                            if (mVlq >= 4) return ScoreTextureAuditResult.Failure("Meta VLQ exceeded 4 bytes.")
                            val b = bytes[cursor++].toInt() and 0xFF
                            mVlq++
                            metaLen = (metaLen shl 7) or (b and 0x7F)
                            if ((b and 0x80) == 0) break
                        }
                        if (metaLen < 0 || cursor + metaLen > trackEnd) {
                            return ScoreTextureAuditResult.Failure("Corrupt MIDI meta payload length.")
                        }
                        cursor += metaLen
                    }
                    status == 0xF0 || status == 0xF7 -> {
                        var sxLen = 0
                        var sVlq = 0
                        while (cursor < trackEnd) {
                            if (sVlq >= 4) return ScoreTextureAuditResult.Failure("SysEx VLQ exceeded 4 bytes.")
                            val b = bytes[cursor++].toInt() and 0xFF
                            sVlq++
                            sxLen = (sxLen shl 7) or (b and 0x7F)
                            if ((b and 0x80) == 0) break
                        }
                        if (sxLen < 0 || cursor + sxLen > trackEnd) {
                            return ScoreTextureAuditResult.Failure("Corrupt SysEx payload length.")
                        }
                        cursor += sxLen
                    }
                    else -> {
                        val cmd = status and 0xF0
                        val ch = status and 0x0F
                        val dataBytesNeeded = if (cmd == 0xC0 || cmd == 0xD0) 1 else 2
                        if (cursor + dataBytesNeeded > trackEnd) {
                            return ScoreTextureAuditResult.Failure("Truncated MIDI channel event.")
                        }
                        val d1 = bytes[cursor++].toInt() and 0x7F
                        val d2 = if (dataBytesNeeded == 2) bytes[cursor++].toInt() and 0x7F else 0
                        if (cmd == 0x90 && d2 > 0) {
                            val key = (ch shl 8) or d1
                            activeStarts.putIfAbsent(key, tick)
                        } else if (cmd == 0x80 || (cmd == 0x90 && d2 == 0)) {
                            val key = (ch shl 8) or d1
                            val start = activeStarts.remove(key)
                            if (start != null) {
                                addNormalizedMidiNote(collectedNotes, start, max(division / 4, tick - start), d1, barTicks, "T${trackIdx + 1}C${ch + 1}")
                            }
                        }
                    }
                }
            }
            activeStarts.forEach { (key, start) ->
                val midi = key and 0x7F
                addNormalizedMidiNote(collectedNotes, start, division / 2, midi, barTicks, "T${trackIdx + 1}")
            }
        }

        if (collectedNotes.isEmpty()) {
            return ScoreTextureAuditResult.Failure("No playable note events found inside MIDI file.")
        }
        val barCount = ((collectedNotes.maxOfOrNull { it.barIdx } ?: 0) + 1).coerceIn(1, MAX_BARS)
        return ScoreTextureAuditResult.Success(
            analyzeNotes(
                sourceTitle = fallbackTitle,
                formatLabel = "MIDI SMF",
                rawNotes = collectedNotes,
                barCount = barCount,
            ),
        )
    }

    private fun addNormalizedMidiNote(
        out: MutableList<TimedNote>,
        startTick: Int,
        durationTicks: Int,
        midi: Int,
        barTicks: Int,
        voiceId: String,
    ) {
        val barIdx = (startTick / max(1, barTicks))
        if (barIdx >= MAX_BARS || out.size >= MAX_EVENTS) return
        val localTick = (((startTick % barTicks).toDouble() / barTicks.toDouble()) * BAR_TICKS_4_4).roundToInt().coerceIn(0, BAR_TICKS_4_4 - 1)
        val normDur = ((durationTicks.toDouble() / barTicks.toDouble()) * BAR_TICKS_4_4).roundToInt().coerceIn(60, BAR_TICKS_4_4)
        out.add(TimedNote(barIdx, localTick, normDur, midi.coerceIn(0, 127), voiceId))
    }

    private fun parseAndAuditMusicXml(xml: String, fallbackTitle: String): ScoreTextureAuditResult {
        val title = workTitleRegex.find(xml)?.groupValues?.getOrNull(1)?.let { sanitizeTitle(it) } ?: fallbackTitle
        val measureMatches = measureRegex.findAll(xml).take(MAX_BARS).toList()
        if (measureMatches.isEmpty()) {
            return ScoreTextureAuditResult.Failure("No <measure> blocks found in MusicXML document.")
        }

        var divisions = 1
        var beats = 4
        var beatType = 4
        val notes = mutableListOf<TimedNote>()

        measureMatches.forEachIndexed { barIdx, mMatch ->
            val mBody = mMatch.groupValues[1]
            divisionsRegex.find(mBody)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }?.let { divisions = it }
            beatsRegex.find(mBody)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }?.let { beats = it }
            beatTypeRegex.find(mBody)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }?.let { beatType = it }

            val barDivs = max(1, (divisions * beats * 4) / max(1, beatType))
            var cursor = 0
            var lastNoteStart = 0

            for (elem in noteElementRegex.findAll(mBody)) {
                if (notes.size >= MAX_EVENTS) break
                val raw = elem.value
                when {
                    raw.startsWith("<backup", ignoreCase = true) -> {
                        val dur = durationRegex.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                        cursor = max(0, cursor - dur)
                    }
                    raw.startsWith("<forward", ignoreCase = true) -> {
                        val dur = durationRegex.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                        cursor += dur
                    }
                    raw.startsWith("<note", ignoreCase = true) -> {
                        val isChord = raw.contains("<chord", ignoreCase = true)
                        val isRest = raw.contains("<rest", ignoreCase = true)
                        val isGrace = raw.contains("<grace", ignoreCase = true)
                        val dur = durationRegex.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                        val startPos = if (isChord) lastNoteStart else cursor

                        if (!isRest && !isGrace) {
                            val step = stepRegex.find(raw)?.groupValues?.getOrNull(1)?.uppercase()
                            val octave = octaveRegex.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull()
                            val alter = alterRegex.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                            val voice = voiceRegex.find(raw)?.groupValues?.getOrNull(1)?.trim() ?: "1"
                            if (step != null && octave != null) {
                                val pc = when (step) {
                                    "C" -> 0
                                    "D" -> 2
                                    "E" -> 4
                                    "F" -> 5
                                    "G" -> 7
                                    "A" -> 9
                                    "B" -> 11
                                    else -> 0
                                }
                                val midi = ((octave + 1) * 12 + pc + alter).coerceIn(0, 127)
                                val localTick = ((startPos.toDouble() / barDivs.toDouble()) * BAR_TICKS_4_4).roundToInt().coerceIn(0, BAR_TICKS_4_4 - 1)
                                val normDur = ((max(1, dur).toDouble() / barDivs.toDouble()) * BAR_TICKS_4_4).roundToInt().coerceIn(80, BAR_TICKS_4_4)
                                notes.add(TimedNote(barIdx, localTick, normDur, midi, voice))
                            }
                        }

                        if (!isChord && !isGrace) {
                            lastNoteStart = cursor
                            cursor += dur
                        }
                    }
                }
            }
        }

        if (notes.isEmpty()) {
            return ScoreTextureAuditResult.Failure("No pitched notes detected in MusicXML measures.")
        }
        return ScoreTextureAuditResult.Success(
            analyzeNotes(
                sourceTitle = title,
                formatLabel = "MusicXML",
                rawNotes = notes,
                barCount = measureMatches.size.coerceIn(1, MAX_BARS),
            ),
        )
    }

    private fun analyzeNotes(
        sourceTitle: String,
        formatLabel: String,
        rawNotes: List<TimedNote>,
        barCount: Int,
    ): ScoreTextureAuditReport {
        val barNotesMap = Array(barCount) { mutableListOf<TimedNote>() }
        rawNotes.forEach { note ->
            if (note.barIdx in 0 until barCount) {
                barNotesMap[note.barIdx].add(note)
            }
        }

        val allViolations = mutableListOf<LowIntervalViolation>()
        val barMetrics = mutableListOf<BarTextureMetrics>()
        var homophonicBars = 0
        var polyphonicBars = 0
        var multiVoiceBars = 0

        for (barIdx in 0 until barCount) {
            val notesInBar = barNotesMap[barIdx]
            if (notesInBar.isEmpty()) {
                barMetrics.add(
                    BarTextureMetrics(
                        barNumber1Based = barIdx + 1,
                        peakPolyphony = 0,
                        avgPolyphony = 0f,
                        chordSpreadSemitones = 0,
                        lowestMidi = null,
                        highestMidi = null,
                        lilViolationsInBar = 0,
                        textureLabel = "Rest",
                        auditionChords = emptyList(),
                    ),
                )
                continue
            }

            // Sample vertical slices across 16th-note grid in bar (0, 120, 240, ..., 1800)
            val slices = (0 until 16).map { s -> s * 120 }
            val activePerSlice = mutableListOf<List<Int>>()
            val seenViolationKeys = HashSet<String>()
            val barViolations = mutableListOf<LowIntervalViolation>()

            for (sampleTick in slices) {
                val sounding = notesInBar
                    .filter { sampleTick >= it.startTickInBar && sampleTick < (it.startTickInBar + it.durationTicks) }
                    .map { it.midi }
                    .distinct()
                    .sorted()
                if (sounding.isNotEmpty()) {
                    activePerSlice.add(sounding)
                    checkLowIntervalViolations(
                        barNumber1Based = barIdx + 1,
                        sortedMidis = sounding,
                        seenKeys = seenViolationKeys,
                        out = barViolations,
                    )
                }
            }

            // Group distinct onsets inside the bar (bucketed to 60 ticks = 32nd tolerance)
            val onsetMap = TreeMap<Int, MutableList<Int>>()
            notesInBar.forEach { n ->
                val bucket = (n.startTickInBar / 60) * 60
                onsetMap.getOrPut(bucket) { mutableListOf() }.add(n.midi)
            }
            val auditionChords = onsetMap.values.take(6).map { it.distinct().sorted() }

            val peakPoly = activePerSlice.maxOfOrNull { it.size } ?: notesInBar.groupBy { it.startTickInBar / 60 }.maxOfOrNull { it.value.size } ?: 1
            val avgPoly = if (activePerSlice.isNotEmpty()) activePerSlice.map { it.size }.average().toFloat() else peakPoly.toFloat()
            val lowest = notesInBar.minOfOrNull { it.midi }
            val highest = notesInBar.maxOfOrNull { it.midi }
            val spread = if (lowest != null && highest != null) highest - lowest else 0

            val distinctVoices = notesInBar.map { it.voiceId }.distinct().size
            val distinctOnsetBuckets = onsetMap.size
            val avgNotesPerOnset = notesInBar.size.toFloat() / max(1, distinctOnsetBuckets).toFloat()
            val singleEntryChordCount = onsetMap.values.count { it.distinct().size <= 1 }

            val textureLabel = when {
                peakPoly <= 1 -> "Monophonic"
                distinctOnsetBuckets >= 3 && (distinctVoices >= 2 || singleEntryChordCount >= 2) && avgNotesPerOnset < peakPoly * 0.85f -> {
                    polyphonicBars++
                    multiVoiceBars++
                    "Polyphonic"
                }
                else -> {
                    homophonicBars++
                    multiVoiceBars++
                    "Homophonic"
                }
            }

            allViolations.addAll(barViolations)
            barMetrics.add(
                BarTextureMetrics(
                    barNumber1Based = barIdx + 1,
                    peakPolyphony = peakPoly,
                    avgPolyphony = avgPoly,
                    chordSpreadSemitones = spread,
                    lowestMidi = lowest,
                    highestMidi = highest,
                    lilViolationsInBar = barViolations.size,
                    textureLabel = textureLabel,
                    auditionChords = auditionChords,
                ),
            )
        }

        val maxPoly = barMetrics.maxOfOrNull { it.peakPolyphony } ?: 0
        val nonRestBars = barMetrics.filter { it.peakPolyphony > 0 }
        val meanPoly = if (nonRestBars.isNotEmpty()) nonRestBars.map { it.avgPolyphony }.average().toFloat() else 0f
        val homophonicPct = if (multiVoiceBars > 0) ((homophonicBars * 100f) / multiVoiceBars).roundToInt() else 0
        val polyphonicPct = if (multiVoiceBars > 0) ((polyphonicBars * 100f) / multiVoiceBars).roundToInt() else 0

        val textureBadge = when {
            maxPoly <= 1 -> "Monophonic"
            polyphonicBars > homophonicBars -> "Polyphonic"
            homophonicBars > 0 && polyphonicBars > 0 -> "Mixed Poly/Homo"
            homophonicBars > 0 -> "Homophonic"
            else -> "Sparse"
        }

        val keyBar = barMetrics.maxByOrNull { (it.lilViolationsInBar * 100) + it.peakPolyphony } ?: barMetrics.first()
        val keyAuditionChords = keyBar.auditionChords.ifEmpty { listOf(listOf(60, 64, 67)) }

        val txt = buildString {
            appendLine("=== Solfecraft: Music Theory — Offline Score Texture & LIL Spacing Report ===")
            appendLine("Source: $sourceTitle ($formatLabel)")
            appendLine("Bars Audited: $barCount | Overall Texture: $textureBadge")
            appendLine("Peak Polyphony: $maxPoly voices | Mean Polyphony: ${String.format(java.util.Locale.US, "%.2f", meanPoly)}")
            appendLine("Homophonic Alignment: $homophonicPct% | Staggered Voice Independence: $polyphonicPct%")
            appendLine("Low-Interval Limit (LIL) Violations: ${allViolations.size}")
            if (allViolations.isNotEmpty()) {
                appendLine("--- LIL Spacing Alerts ---")
                allViolations.take(12).forEach { v ->
                    appendLine("  Bar ${v.barNumber1Based}: ${v.detail}")
                }
            } else {
                appendLine("--- LIL Spacing Alerts ---")
                appendLine("  None detected (clean low-register vertical spacing).")
            }
            appendLine("--- Per-Bar Summary ---")
            barMetrics.forEach { b ->
                val rangeStr = if (b.lowestMidi != null && b.highestMidi != null) {
                    "${formatMidiNoteName(b.lowestMidi)}..${formatMidiNoteName(b.highestMidi)} (${b.chordSpreadSemitones} st)"
                } else {
                    "Rest"
                }
                appendLine("  Bar ${b.barNumber1Based}: ${b.textureLabel} | peak=${b.peakPolyphony} | span=$rangeStr | LIL=${b.lilViolationsInBar}")
            }
        }

        return ScoreTextureAuditReport(
            sourceTitle = sourceTitle,
            formatLabel = formatLabel,
            barCount = barCount,
            textureBadge = textureBadge,
            maxPolyphony = maxPoly,
            meanPolyphony = meanPoly,
            homophonicSyncPct = homophonicPct,
            voiceIndependencePct = polyphonicPct,
            lilViolations = allViolations,
            keyBarNumber = keyBar.barNumber1Based,
            keyBarAuditionChords = keyAuditionChords,
            bars = barMetrics,
            textReport = txt,
        )
    }

    private fun checkLowIntervalViolations(
        barNumber1Based: Int,
        sortedMidis: List<Int>,
        seenKeys: MutableSet<String>,
        out: MutableList<LowIntervalViolation>,
    ) {
        if (sortedMidis.size < 2) return
        for (i in 0 until sortedMidis.lastIndex) {
            val low = sortedMidis[i]
            val high = sortedMidis[i + 1]
            val semitones = high - low
            val rule = when (semitones) {
                1 -> "Minor 2nd" to 52
                2 -> "Major 2nd" to 52
                3 -> "Minor 3rd" to 48
                4 -> "Major 3rd" to 48
                5 -> "Perfect 4th" to 46
                6 -> "Tritone" to 46
                else -> null
            } ?: continue

            val (intervalName, threshold) = rule
            if (low < threshold) {
                val key = "$barNumber1Based:$low:$high"
                if (seenKeys.add(key)) {
                    val lowName = formatMidiNoteName(low)
                    val highName = formatMidiNoteName(high)
                    val thrName = formatMidiNoteName(threshold)
                    out.add(
                        LowIntervalViolation(
                            barNumber1Based = barNumber1Based,
                            lowMidi = low,
                            highMidi = high,
                            intervalName = intervalName,
                            thresholdMidi = threshold,
                            detail = "$lowName–$highName $intervalName (low $low < $thrName/$threshold)",
                        ),
                    )
                }
            }
        }
    }

    private fun sanitizeTitle(raw: String): String {
        val base = raw.substringAfterLast('/').substringAfterLast('\\')
        val clean = base.replace(Regex("[^A-Za-z0-9._ \\-()]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(56)
        return clean.ifEmpty { "Imported Score" }
    }
}
