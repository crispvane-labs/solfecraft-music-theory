package au.curatedtech.musictheorymaster.midi

import java.util.TreeMap
import kotlin.math.roundToInt

enum class RhythmAuditPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val summary: String,
) {
    BaroqueChoraleEven(
        id = "rhythm_chorale_even",
        shortLabel = "Chorale Even",
        label = "Baroque Four-Square Chorale",
        summary = "On-the-beat quarter-note pulse across 4 bars with zero cross-beat ties or syncopated anticipations.",
    ),
    RagtimeSyncopation(
        id = "rhythm_ragtime_sync",
        shortLabel = "Ragtime Sync.",
        label = "Ragtime Cross-Beat Syncopation",
        summary = "Shifts accents onto eighth-note off-beats tied squarely across beats 2 and 3, driving high Longuet-Higgins syncopation.",
    ),
    MetricHemiolaClimax(
        id = "rhythm_hemiola_climax",
        shortLabel = "Density Climax",
        label = "Metric Acceleration & Bar-4 Climax",
        summary = "Builds from broad half-note chords through eighth-note motion to a dense 16-onset rhythmic climax in Bar 4.",
    ),
}

data class SubdivisionCounts(
    val wholeOrHalf: Int,
    val quarter: Int,
    val eighth: Int,
    val sixteenthOrFaster: Int,
    val irregularOrTriplet: Int,
) {
    val total: Int
        get() = wholeOrHalf + quarter + eighth + sixteenthOrFaster + irregularOrTriplet
}

data class BarRhythmMetrics(
    val barNumber1Based: Int,
    val onsetCount: Int,
    val restFractionPct: Int,
    val syncopationScore: Int,
    val densityRatio: Float,
    val auditionChords: List<List<Int>>,
)

data class ScoreRhythmAuditReport(
    val sourceTitle: String,
    val formatLabel: String,
    val barCount: Int,
    val totalOnsets: Int,
    val avgOnsetsPerBar: Float,
    val overallSyncopationIndex: Int,
    val grooveBadge: String,
    val climaxBarNumber: Int,
    val subdivisions: SubdivisionCounts,
    val bars: List<BarRhythmMetrics>,
    val climaxAuditionChords: List<List<Int>>,
    val textReport: String,
)

sealed interface ScoreRhythmAuditResult {
    data class Success(val report: ScoreRhythmAuditReport) : ScoreRhythmAuditResult
    data class Failure(val reason: String) : ScoreRhythmAuditResult
}

/**
 * Offline Score Rhythmic Density & Longuet-Higgins/Lee Syncopation Auditor.
 * Reuses hardened bounds (`<= 64 KB`, `<= 32` bars, `<= 2,048` MIDI events, 4-byte VLQ limit, strict XXE refusal).
 */
object ScoreRhythmSyncopationAuditor {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_BARS = SafeScoreImporter.MAX_MEASURES
    const val MAX_EVENTS = SafeScoreImporter.MAX_MIDI_EVENTS
    private const val SLOTS_PER_BAR = 16 // 16th-note resolution in 4/4 reference grid

    private val metricWeights = intArrayOf(
        4, 0, 1, 0,
        2, 0, 1, 0,
        3, 0, 1, 0,
        2, 0, 1, 0,
    )

    private val xxeGuardRegex = Regex("<!\\s*(DOCTYPE|ENTITY|ELEMENT|ATTLIST)", RegexOption.IGNORE_CASE)
    private val workTitleRegex = Regex("<work-title>\\s*([^<]{1,120})\\s*</work-title>", RegexOption.IGNORE_CASE)
    private val divisionsRegex = Regex("<divisions>\\s*(\\d+)\\s*</divisions>", RegexOption.IGNORE_CASE)
    private val beatsRegex = Regex("<beats>\\s*(\\d+)\\s*</beats>", RegexOption.IGNORE_CASE)
    private val beatTypeRegex = Regex("<beat-type>\\s*(\\d+)\\s*</beat-type>", RegexOption.IGNORE_CASE)
    private val measureBlockRegex = Regex("<measure\\b[^>]*>(.*?)</measure>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val noteOrMoveRegex = Regex("(<note\\b[^>]*>.*?</note>|<backup\\b[^>]*>.*?</backup>|<forward\\b[^>]*>.*?</forward>)", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val durationRegex = Regex("<duration>\\s*(\\d+)\\s*</duration>", RegexOption.IGNORE_CASE)
    private val stepRegex = Regex("<step>\\s*([A-G])\\s*</step>", RegexOption.IGNORE_CASE)
    private val alterRegex = Regex("<alter>\\s*(-?\\d+)\\s*</alter>", RegexOption.IGNORE_CASE)
    private val octaveRegex = Regex("<octave>\\s*(\\d+)\\s*</octave>", RegexOption.IGNORE_CASE)

    private data class TimedOnset(
        val barIdx0: Int,
        val startSlot0To15: Int,
        val durationSlots: Int,
        val durationQuarterRatio: Double,
        val pitchesMidi: List<Int>,
    )

    fun auditPreset(preset: RhythmAuditPreset): ScoreRhythmAuditResult {
        val onsets = when (preset) {
            RhythmAuditPreset.BaroqueChoraleEven -> buildList {
                val roots = listOf(60, 65, 67, 60)
                for (bar in 0 until 4) {
                    val r = roots[bar]
                    listOf(0, 4, 8, 12).forEach { slot ->
                        add(TimedOnset(bar, slot, 4, 1.0, listOf(r - 12, r, r + 4, r + 7)))
                    }
                }
            }
            RhythmAuditPreset.RagtimeSyncopation -> buildList {
                // Classic offbeat cakewalk/ragtime anticipations crossing beat 2 (slot 4) and beat 3 (slot 8)
                val bass = listOf(48, 53, 55, 48)
                val tops = listOf(72, 74, 76, 72)
                for (bar in 0 until 4) {
                    val b = bass[bar]
                    val t = tops[bar]
                    add(TimedOnset(bar, 0, 2, 0.5, listOf(b, t)))
                    add(TimedOnset(bar, 2, 4, 1.0, listOf(b + 7, t + 4))) // Crosses beat 2 (slot 4)!
                    add(TimedOnset(bar, 6, 4, 1.0, listOf(b + 12, t + 2))) // Crosses beat 3 (slot 8)!
                    add(TimedOnset(bar, 10, 2, 0.5, listOf(b + 7, t)))
                    add(TimedOnset(bar, 12, 2, 0.5, listOf(b + 4, t - 2)))
                    add(TimedOnset(bar, 14, 2, 0.5, listOf(b + 7, t)))
                }
            }
            RhythmAuditPreset.MetricHemiolaClimax -> buildList {
                // Bar 1: half notes (density 2)
                listOf(0, 8).forEach { s -> add(TimedOnset(0, s, 8, 2.0, listOf(48, 60, 67))) }
                // Bar 2: steady quarters (density 4)
                listOf(0, 4, 8, 12).forEach { s -> add(TimedOnset(1, s, 4, 1.0, listOf(53, 65, 69))) }
                // Bar 3: syncopated eighths (density 7)
                listOf(0 to 2, 2 to 4, 6 to 2, 8 to 2, 10 to 4, 14 to 2).forEach { (s, d) ->
                    add(TimedOnset(2, s, d, d / 4.0, listOf(55, 67, 71)))
                }
                // Bar 4: full 16th-note climax sweep (density 16)
                for (s in 0 until 16) {
                    add(TimedOnset(3, s, 1, 0.25, listOf(60 + (s % 12), 72 + (s % 7))))
                }
            }
        }
        return ScoreRhythmAuditResult.Success(
            analyzeTimedOnsets(
                sourceTitle = preset.label,
                formatLabel = "Built-In Rhythm Benchmark",
                barCount = 4,
                onsets = onsets,
            ),
        )
    }

    fun auditText(rawXml: String): ScoreRhythmAuditResult {
        return auditBytes(rawXml.toByteArray(Charsets.UTF_8))
    }

    fun auditBytes(bytes: ByteArray): ScoreRhythmAuditResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreRhythmAuditResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB limit.")
        }
        val isMidi = bytes.size >= 4 &&
            bytes[0] == 'M'.code.toByte() &&
            bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'h'.code.toByte() &&
            bytes[3] == 'd'.code.toByte()
        return if (isMidi) auditMidiBytes(bytes) else auditMusicXmlString(String(bytes, Charsets.UTF_8))
    }

    private fun auditMidiBytes(bytes: ByteArray): ScoreRhythmAuditResult {
        if (bytes.size < 14) return ScoreRhythmAuditResult.Failure("Truncated SMF MIDI header.")
        val hdrLen = readU32(bytes, 4)
        if (hdrLen != 6L) return ScoreRhythmAuditResult.Failure("Unsupported SMF header length ($hdrLen).")
        val format = readU16(bytes, 8)
        val ntrks = readU16(bytes, 10)
        val ppq = readU16(bytes, 12)
        if (format !in 0..1 || ntrks !in 1..16 || ppq <= 0) {
            return ScoreRhythmAuditResult.Failure("Unsupported MIDI format/tracks/PPQ.")
        }

        val activeNotes = HashMap<Int, Long>() // pitch -> startTick
        val completedNotes = mutableListOf<Triple<Long, Long, Int>>() // startTick, durTicks, pitch
        var pos = 14
        var totalEvents = 0

        for (trk in 0 until ntrks) {
            if (pos + 8 > bytes.size) break
            if (bytes[pos] != 'M'.code.toByte() || bytes[pos + 1] != 'T'.code.toByte() ||
                bytes[pos + 2] != 'r'.code.toByte() || bytes[pos + 3] != 'k'.code.toByte()
            ) {
                return ScoreRhythmAuditResult.Failure("Missing MTrk header at byte $pos.")
            }
            val chunkLenLong = readU32(bytes, pos + 4)
            pos += 8
            if (chunkLenLong < 0 || chunkLenLong > bytes.size - pos) {
                return ScoreRhythmAuditResult.Failure("Truncated or oversized MTrk chunk.")
            }
            val trackEnd = pos + chunkLenLong.toInt()
            var absTick = 0L
            var runningStatus = -1

            while (pos < trackEnd) {
                totalEvents += 1
                if (totalEvents > MAX_EVENTS) {
                    return ScoreRhythmAuditResult.Failure("MIDI event count exceeds safety limit ($MAX_EVENTS).")
                }
                val (delta, nextPos) = readVlq(bytes, pos, trackEnd)
                    ?: return ScoreRhythmAuditResult.Failure("Malformed MIDI VLQ delta-time.")
                pos = nextPos
                absTick += delta
                if (pos >= trackEnd) break

                val first = bytes[pos].toInt() and 0xFF
                val status = if (first >= 0x80) {
                    pos += 1
                    if (first < 0xF0) runningStatus = first
                    first
                } else {
                    if (runningStatus < 0) return ScoreRhythmAuditResult.Failure("Invalid MIDI running status.")
                    runningStatus
                }

                when {
                    status == 0xFF -> {
                        if (pos >= trackEnd) return ScoreRhythmAuditResult.Failure("Truncated MIDI meta event.")
                        pos += 1 // meta type ignored (zero PII retained)
                        val (metaLenLong, afterLen) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreRhythmAuditResult.Failure("Malformed MIDI meta length.")
                        pos = afterLen
                        val mLen = metaLenLong.toInt()
                        if (mLen < 0 || mLen > trackEnd - pos) return ScoreRhythmAuditResult.Failure("Truncated MIDI meta payload.")
                        pos += mLen
                    }
                    status == 0xF0 || status == 0xF7 -> {
                        val (sysLenLong, afterLen) = readVlq(bytes, pos, trackEnd)
                            ?: return ScoreRhythmAuditResult.Failure("Malformed SysEx length.")
                        pos = afterLen
                        val sLen = sysLenLong.toInt()
                        if (sLen < 0 || sLen > trackEnd - pos) return ScoreRhythmAuditResult.Failure("Truncated SysEx payload.")
                        pos += sLen
                    }
                    (status and 0xF0) == 0xC0 || (status and 0xF0) == 0xD0 -> {
                        if (pos >= trackEnd) return ScoreRhythmAuditResult.Failure("Truncated MIDI channel event.")
                        pos += 1
                    }
                    (status and 0xF0) in listOf(0x80, 0x90, 0xA0, 0xB0, 0xE0) -> {
                        if (pos + 2 > trackEnd) return ScoreRhythmAuditResult.Failure("Truncated MIDI note/controller event.")
                        val pitch = (bytes[pos++].toInt() and 0xFF).coerceIn(21, 108)
                        val vel = bytes[pos++].toInt() and 0xFF
                        val cmd = status and 0xF0
                        if (cmd == 0x90 && vel > 0) {
                            activeNotes[pitch] = absTick
                        } else if (cmd == 0x80 || (cmd == 0x90 && vel == 0)) {
                            val start = activeNotes.remove(pitch)
                            if (start != null) {
                                completedNotes.add(Triple(start, (absTick - start).coerceAtLeast(ppq / 4L), pitch))
                            }
                        }
                    }
                    else -> return ScoreRhythmAuditResult.Failure("Unsupported MIDI status byte.")
                }
            }
            activeNotes.forEach { (pitch, start) ->
                completedNotes.add(Triple(start, ppq.toLong(), pitch))
            }
            activeNotes.clear()
            pos = trackEnd
        }

        if (completedNotes.isEmpty()) {
            return ScoreRhythmAuditResult.Failure("MIDI file contains no playable rhythmic note events.")
        }

        val barTicks = (ppq * 4L).coerceAtLeast(1L)
        val groupedByStart = TreeMap<Long, MutableList<Pair<Long, Int>>>()
        completedNotes.forEach { (start, dur, pitch) ->
            val barIdx = (start / barTicks).toInt()
            if (barIdx < MAX_BARS) {
                groupedByStart.getOrPut(start) { mutableListOf() }.add(dur to pitch)
            }
        }
        val maxBarIdx = groupedByStart.keys.maxOfOrNull { (it / barTicks).toInt() } ?: 0
        val barCount = (maxBarIdx + 1).coerceIn(1, MAX_BARS)

        val onsets = groupedByStart.entries.map { (startTick, notes) ->
            val barIdx = (startTick / barTicks).toInt().coerceIn(0, MAX_BARS - 1)
            val tickInBar = startTick % barTicks
            val slot0To15 = ((tickInBar.toDouble() / barTicks.toDouble()) * SLOTS_PER_BAR.toDouble()).toInt().coerceIn(0, 15)
            val avgDur = notes.map { it.first }.average()
            val qRatio = (avgDur / ppq.toDouble()).coerceIn(0.125, 8.0)
            val durSlots = (qRatio * 4.0).roundToInt().coerceIn(1, 16)
            TimedOnset(
                barIdx0 = barIdx,
                startSlot0To15 = slot0To15,
                durationSlots = durSlots,
                durationQuarterRatio = qRatio,
                pitchesMidi = notes.map { it.second }.distinct().sorted().take(8),
            )
        }

        return ScoreRhythmAuditResult.Success(
            analyzeTimedOnsets(
                sourceTitle = "Imported SMF MIDI Score",
                formatLabel = "SMF MIDI",
                barCount = barCount,
                onsets = onsets,
            ),
        )
    }

    private fun auditMusicXmlString(rawXml: String): ScoreRhythmAuditResult {
        if (xxeGuardRegex.containsMatchIn(rawXml)) {
            return ScoreRhythmAuditResult.Failure("Rejected unsafe DOCTYPE or ENTITY declaration (XXE guard).")
        }
        if (!rawXml.contains("<score-partwise", ignoreCase = true) && !rawXml.contains("<measure", ignoreCase = true)) {
            return ScoreRhythmAuditResult.Failure("Unrecognized MusicXML structure.")
        }

        val rawTitle = workTitleRegex.find(rawXml)?.groupValues?.getOrNull(1) ?: "Imported MusicXML Score"
        val cleanTitle = sanitizePlainLabel(rawTitle, "Imported MusicXML Score")

        var divisions = (divisionsRegex.find(rawXml)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 960)
        var beatsPerBar = (beatsRegex.find(rawXml)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 4).coerceIn(1, 16)
        var beatType = (beatTypeRegex.find(rawXml)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 4).coerceIn(1, 16)

        val measures = measureBlockRegex.findAll(rawXml).take(MAX_BARS).toList()
        if (measures.isEmpty()) {
            return ScoreRhythmAuditResult.Failure("MusicXML contains no <measure> blocks.")
        }

        val barTicks = ((divisions.toDouble() * beatsPerBar.toDouble() * (4.0 / beatType.toDouble()))).coerceAtLeast(1.0)
        val onsets = mutableListOf<TimedOnset>()

        measures.forEachIndexed { barIdx, mMatch ->
            val body = mMatch.groupValues[1]
            divisions = (divisionsRegex.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: divisions).coerceIn(1, 960)
            beatsPerBar = (beatsRegex.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: beatsPerBar).coerceIn(1, 16)
            beatType = (beatTypeRegex.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: beatType).coerceIn(1, 16)
            val localBarTicks = (divisions.toDouble() * beatsPerBar.toDouble() * (4.0 / beatType.toDouble())).coerceAtLeast(1.0)

            val slotNotes = TreeMap<Int, MutableList<Pair<Int, Int>>>() // tickCursor -> (dur, midi)
            var cursor = 0
            var lastStart = 0

            noteOrMoveRegex.findAll(body).take(MAX_EVENTS).forEach { tok ->
                val xml = tok.value
                val dur = (durationRegex.find(xml)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: divisions).coerceIn(1, divisions * 8)
                when {
                    xml.startsWith("<backup", ignoreCase = true) -> cursor = (cursor - dur).coerceAtLeast(0)
                    xml.startsWith("<forward", ignoreCase = true) -> cursor += dur
                    xml.startsWith("<note", ignoreCase = true) -> {
                        val isChord = xml.contains("<chord", ignoreCase = true)
                        val noteStart = if (isChord) lastStart else cursor
                        val isRest = xml.contains("<rest", ignoreCase = true)
                        if (!isRest) {
                            val midi = parsePitch(xml) ?: 60
                            slotNotes.getOrPut(noteStart) { mutableListOf() }.add(dur to midi)
                        }
                        if (!isChord) {
                            lastStart = cursor
                            cursor += dur
                        }
                    }
                }
            }

            slotNotes.entries.forEach { (startTick, noteList) ->
                val slot = ((startTick.toDouble() / localBarTicks) * SLOTS_PER_BAR.toDouble()).toInt().coerceIn(0, 15)
                val avgDur = noteList.map { it.first }.average()
                val qRatio = (avgDur / divisions.toDouble()).coerceIn(0.125, 8.0)
                val durSlots = (qRatio * 4.0).roundToInt().coerceIn(1, 16)
                onsets.add(
                    TimedOnset(
                        barIdx0 = barIdx,
                        startSlot0To15 = slot,
                        durationSlots = durSlots,
                        durationQuarterRatio = qRatio,
                        pitchesMidi = noteList.map { it.second }.distinct().sorted().take(8),
                    ),
                )
            }
        }

        if (onsets.isEmpty()) {
            return ScoreRhythmAuditResult.Failure("MusicXML contains no non-rest rhythmic note events.")
        }

        return ScoreRhythmAuditResult.Success(
            analyzeTimedOnsets(
                sourceTitle = cleanTitle,
                formatLabel = "MusicXML 4.0",
                barCount = measures.size,
                onsets = onsets,
            ),
        )
    }

    private fun analyzeTimedOnsets(
        sourceTitle: String,
        formatLabel: String,
        barCount: Int,
        onsets: List<TimedOnset>,
    ): ScoreRhythmAuditReport {
        var wholeOrHalf = 0
        var quarter = 0
        var eighth = 0
        var sixteenthOrFaster = 0
        var irregularOrTriplet = 0

        onsets.forEach { o ->
            val q = o.durationQuarterRatio
            when {
                q >= 1.75 -> wholeOrHalf += 1
                kotlin.math.abs(q - 1.0) <= 0.2 -> quarter += 1
                kotlin.math.abs(q - 0.5) <= 0.12 -> eighth += 1
                q < 0.42 && kotlin.math.abs(q - 0.333) > 0.05 && kotlin.math.abs(q - 0.667) > 0.05 -> sixteenthOrFaster += 1
                else -> irregularOrTriplet += 1
            }
        }
        val subdivisions = SubdivisionCounts(wholeOrHalf, quarter, eighth, sixteenthOrFaster, irregularOrTriplet)

        val bars = (0 until barCount).map { barIdx ->
            val barOnsets = onsets.filter { it.barIdx0 == barIdx }.sortedBy { it.startSlot0To15 }
            val activeSlots = BooleanArray(SLOTS_PER_BAR)
            val onsetSlots = BooleanArray(SLOTS_PER_BAR)

            barOnsets.forEach { o ->
                onsetSlots[o.startSlot0To15] = true
                val endSlot = (o.startSlot0To15 + o.durationSlots).coerceAtMost(SLOTS_PER_BAR)
                for (s in o.startSlot0To15 until endSlot) {
                    activeSlots[s] = true
                }
            }

            // Longuet-Higgins & Lee syncopation metric
            var syncScore = 0
            barOnsets.forEach { o ->
                val startWeight = metricWeights[o.startSlot0To15]
                val endSlot = (o.startSlot0To15 + o.durationSlots - 1).coerceAtMost(SLOTS_PER_BAR - 1)
                for (k in (o.startSlot0To15 + 1)..endSlot) {
                    if (!onsetSlots[k] && metricWeights[k] > startWeight) {
                        syncScore += (metricWeights[k] - startWeight) * 8
                    }
                }
            }

            val soundingCount = activeSlots.count { it }
            val restPct = (((SLOTS_PER_BAR - soundingCount).toDouble() / SLOTS_PER_BAR.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)

            BarRhythmMetrics(
                barNumber1Based = barIdx + 1,
                onsetCount = barOnsets.size,
                restFractionPct = restPct,
                syncopationScore = syncScore,
                densityRatio = (barOnsets.size.toFloat() / 8f).coerceIn(0.08f, 1.0f),
                auditionChords = barOnsets.map { it.pitchesMidi }.ifEmpty { listOf(listOf(60)) },
            )
        }

        val totalOnsets = onsets.size
        val avgOnsets = totalOnsets.toFloat() / barCount.coerceAtLeast(1).toFloat()
        val overallSync = bars.map { it.syncopationScore }.sum() / barCount.coerceAtLeast(1)
        val badge = when {
            overallSync >= 20 -> "High Syncopation ($overallSync)"
            overallSync >= 6 -> "Balanced Groove ($overallSync)"
            else -> "Steady Chorale ($overallSync)"
        }
        val climaxBar = bars.maxByOrNull { it.onsetCount * 10 + it.syncopationScore } ?: bars.first()

        val reportText = buildString {
            appendLine("Solfecraft: Music Theory — Offline Score Rhythm & Syncopation Report")
            appendLine("Title: $sourceTitle")
            appendLine("Format: $formatLabel | Bars: $barCount | Total Onsets: $totalOnsets")
            appendLine("Syncopation Index: $overallSync | Profile: $badge | Climax Bar: #${climaxBar.barNumber1Based}")
            appendLine("Subdivisions: Half/Whole=$wholeOrHalf, Quarter=$quarter, Eighth=$eighth, 16th+=$sixteenthOrFaster, Triplet/Odd=$irregularOrTriplet")
            bars.forEach { b ->
                appendLine("Bar ${b.barNumber1Based}: onsets=${b.onsetCount}, syncopation=${b.syncopationScore}, rests=${b.restFractionPct}%")
            }
        }

        return ScoreRhythmAuditReport(
            sourceTitle = sourceTitle,
            formatLabel = formatLabel,
            barCount = barCount,
            totalOnsets = totalOnsets,
            avgOnsetsPerBar = avgOnsets,
            overallSyncopationIndex = overallSync,
            grooveBadge = badge,
            climaxBarNumber = climaxBar.barNumber1Based,
            subdivisions = subdivisions,
            bars = bars,
            climaxAuditionChords = climaxBar.auditionChords.take(24),
            textReport = reportText,
        )
    }

    private fun parsePitch(noteXml: String): Int? {
        val step = stepRegex.find(noteXml)?.groupValues?.getOrNull(1)?.uppercase()?.firstOrNull() ?: return null
        val alter = alterRegex.find(noteXml)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(-2, 2) ?: 0
        val oct = octaveRegex.find(noteXml)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 8) ?: return null
        val pc = when (step) {
            'C' -> 0; 'D' -> 2; 'E' -> 4; 'F' -> 5; 'G' -> 7; 'A' -> 9; 'B' -> 11; else -> return null
        }
        return ((oct + 1) * 12 + pc + alter).coerceIn(21, 108)
    }

    private fun sanitizePlainLabel(raw: String, fallback: String): String {
        val cleaned = buildString {
            raw.forEach { ch ->
                if (ch.code in 0x20..0x7E) append(ch)
            }
        }.trim().take(48)
        return cleaned.ifEmpty { fallback }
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
