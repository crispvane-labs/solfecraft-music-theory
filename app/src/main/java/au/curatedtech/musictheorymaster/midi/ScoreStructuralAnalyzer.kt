package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.model.ChordScaleAnalyzer
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ScoreAnalyzerPreset(
    val id: String,
    val chipLabel: String,
    val formatHint: String,
) {
    BachCMajor("bach_c_major", "Analyzer: Bach C Maj", "SMF MIDI"),
    DMinorPassacaglia("d_minor_passacaglia", "Analyzer: D Min Passacaglia", "MusicXML 4.0"),
    JazzTurnaround("jazz_turnaround", "Analyzer: F Maj ii-V-I", "SMF MIDI"),
    ModalPlagal("modal_plagal", "Analyzer: G Maj Plagal", "MusicXML 4.0"),
}

data class KeyEstimate(
    val rootPitchClass: Int,
    val isMinor: Boolean,
    val keyLabel: String,
    val correlation: Double,
)

data class MeasureAnalysis(
    val measureNumber: Int,
    val chordSymbol: String,
    val romanNumeral: String,
    val bassNoteName: String,
    val noteNames: List<String>,
    val midiNotes: List<Int>,
)

data class ScoreAnalysisReport(
    val formatLabel: String,
    val title: String,
    val bpm: Int,
    val topKeys: List<KeyEstimate>,
    val pitchClassCounts: List<Int>,
    val uniquePitchClasses: Int,
    val avgPolyphony: Double,
    val pitchRangeSemitones: Int,
    val lowestNoteName: String,
    val highestNoteName: String,
    val measures: List<MeasureAnalysis>,
    val chordsMidi: List<List<Int>>,
    val detectedCadences: List<String>,
    val integritySummary: String,
)

sealed interface ScoreAnalysisResult {
    data class Success(val report: ScoreAnalysisReport) : ScoreAnalysisResult
    data class Failure(val reason: String) : ScoreAnalysisResult
}

/**
 * Offline Krumhansl-Schmuckler key-profile correlation and structural Roman-numeral analyzer.
 * All external bytes are decoded exclusively through [SafeScoreImporter] with strict size,
 * measure, XXE, and MIDI bounds checks before structural inspection.
 */
object ScoreStructuralAnalyzer {

    const val MAX_ANALYZE_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_MEASURES = SafeScoreImporter.MAX_MEASURES
    const val MAX_NOTES_PER_MEASURE = 8
    const val MAX_TITLE_CHARS = 64

    val PITCH_CLASS_LABELS = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    private val majorKeyLabels = listOf(
        "C Major", "D♭ Major", "D Major", "E♭ Major", "E Major", "F Major",
        "F♯ Major", "G Major", "A♭ Major", "A Major", "B♭ Major", "B Major",
    )

    private val minorKeyLabels = listOf(
        "C Minor", "C♯ Minor", "D Minor", "E♭ Minor", "E Minor", "F Minor",
        "F♯ Minor", "G Minor", "G♯ Minor", "A Minor", "B♭ Minor", "B Minor",
    )

    // Krumhansl & Kessler (1982) tonal hierarchy weights
    private val krumhanslMajor = doubleArrayOf(
        6.35, 2.23, 3.48, 2.33, 4.38, 4.09, 2.52, 5.19, 2.39, 3.66, 2.29, 2.88,
    )
    private val krumhanslMinor = doubleArrayOf(
        6.33, 2.68, 3.52, 5.38, 2.60, 3.53, 2.54, 4.75, 3.98, 2.69, 3.34, 3.17,
    )

    fun presetBytes(preset: ScoreAnalyzerPreset): ByteArray = when (preset) {
        ScoreAnalyzerPreset.BachCMajor -> StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(
                listOf(48, 60, 64, 67),
                listOf(50, 57, 62, 65),
                listOf(47, 55, 62, 65),
                listOf(48, 60, 64, 67),
                listOf(45, 57, 60, 64),
                listOf(41, 57, 60, 65),
                listOf(43, 55, 59, 62, 65),
                listOf(48, 60, 64, 67),
            ),
            bpm = 96,
            beatsPerChord = 4,
            velocity = 88,
            trackName = "Bach C Major Prelude Study",
        )
        ScoreAnalyzerPreset.DMinorPassacaglia -> buildMusicXmlForChords(
            title = "D Minor Baroque Passacaglia",
            bpm = 76,
            chords = listOf(
                listOf(50, 57, 62, 65),
                listOf(46, 58, 62, 65),
                listOf(43, 55, 58, 62),
                listOf(45, 57, 61, 64, 67),
                listOf(50, 57, 62, 65),
                listOf(46, 58, 62, 65),
                listOf(43, 55, 58, 62),
                listOf(50, 57, 62, 65),
            ),
        ).toByteArray(Charsets.UTF_8)
        ScoreAnalyzerPreset.JazzTurnaround -> StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(
                listOf(43, 55, 58, 62, 65),
                listOf(48, 55, 58, 64, 67),
                listOf(41, 57, 60, 64, 65),
                listOf(50, 57, 60, 65),
                listOf(43, 55, 58, 62, 65),
                listOf(48, 55, 58, 64, 67),
                listOf(41, 53, 57, 60, 64),
            ),
            bpm = 112,
            beatsPerChord = 4,
            velocity = 84,
            trackName = "Jazz F Major ii-V-I Turnaround",
        )
        ScoreAnalyzerPreset.ModalPlagal -> buildMusicXmlForChords(
            title = "G Major Plagal Chorale Sketch",
            bpm = 92,
            chords = listOf(
                listOf(43, 55, 59, 62),
                listOf(48, 55, 60, 64),
                listOf(43, 55, 59, 62),
                listOf(50, 57, 62, 66),
                listOf(48, 55, 60, 64),
                listOf(43, 55, 59, 62),
            ),
        ).toByteArray(Charsets.UTF_8)
    }

    fun analyzePreset(preset: ScoreAnalyzerPreset): ScoreAnalysisResult =
        analyzeBytes(presetBytes(preset))

    fun analyzeText(rawText: String): ScoreAnalysisResult {
        if (rawText.isBlank()) {
            return ScoreAnalysisResult.Failure("Score input is empty.")
        }
        val bytes = rawText.toByteArray(Charsets.UTF_8)
        return analyzeBytes(bytes)
    }

    fun analyzeBytes(bytes: ByteArray): ScoreAnalysisResult {
        if (bytes.isEmpty()) {
            return ScoreAnalysisResult.Failure("Score payload is empty (0 bytes).")
        }
        if (bytes.size > MAX_ANALYZE_BYTES) {
            return ScoreAnalysisResult.Failure(
                "Score exceeds ${MAX_ANALYZE_BYTES / 1024} KB safety limit (${bytes.size} bytes).",
            )
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreAnalysisResult.Failure(imported.reason)
            is ScoreImportResult.Success -> analyzeImportedScore(imported.score, bytes.size)
        }
    }

    fun analyzeImportedScore(
        score: ImportedScore,
        sourceByteSize: Int = 0,
    ): ScoreAnalysisResult {
        val cleanChords = score.chordsMidi
            .take(MAX_MEASURES)
            .map { chord -> chord.filter { it in 21..108 }.distinct().sorted().take(MAX_NOTES_PER_MEASURE) }
            .filter { it.isNotEmpty() }

        if (cleanChords.isEmpty()) {
            return ScoreAnalysisResult.Failure("Score contained no valid pitched notes inside MIDI 21..108.")
        }

        val pcCounts = IntArray(12)
        var totalNotes = 0
        var lowestMidi = Int.MAX_VALUE
        var highestMidi = Int.MIN_VALUE

        cleanChords.forEach { chord ->
            chord.forEach { midi ->
                pcCounts[((midi % 12) + 12) % 12] += 1
                totalNotes += 1
                if (midi < lowestMidi) lowestMidi = midi
                if (midi > highestMidi) highestMidi = midi
            }
        }

        val candidates = mutableListOf<KeyEstimate>()
        for (root in 0 until 12) {
            candidates.add(
                KeyEstimate(
                    rootPitchClass = root,
                    isMinor = false,
                    keyLabel = majorKeyLabels[root],
                    correlation = pearsonCorrelation(pcCounts, rotateProfile(krumhanslMajor, root)),
                ),
            )
            candidates.add(
                KeyEstimate(
                    rootPitchClass = root,
                    isMinor = true,
                    keyLabel = minorKeyLabels[root],
                    correlation = pearsonCorrelation(pcCounts, rotateProfile(krumhanslMinor, root)),
                ),
            )
        }
        val topKeys = candidates
            .sortedWith(compareByDescending<KeyEstimate> { it.correlation }.thenBy { it.isMinor }.thenBy { it.rootPitchClass })
            .take(3)

        val primaryKey = topKeys.first()
        val measures = cleanChords.mapIndexed { idx, notes ->
            val symbolFromImport = score.chordSymbols.getOrNull(idx)?.let { sanitizeTitle(it, "") } ?: ""
            val chordAnalysis = ChordScaleAnalyzer.analyze(notes)
            val primary = chordAnalysis.primaryChord
            val resolvedSymbol = when {
                symbolFromImport.isNotBlank() -> symbolFromImport
                primary != null -> primary.displayName
                else -> notes.joinToString("-") { ChordScaleAnalyzer.noteLabelForMidi(it) }
            }
            val chordRootPc = primary?.rootName?.let(::parsePitchClassFromName)
                ?: (((notes.minOrNull() ?: 60) % 12 + 12) % 12)
            val roman = buildRomanNumeral(
                chordRootPc = chordRootPc,
                qualityLabel = primary?.qualityLabel ?: "",
                keyRootPc = primaryKey.rootPitchClass,
                isMinorKey = primaryKey.isMinor,
            )
            val bassNoteName = ChordScaleAnalyzer.noteLabelForMidi(notes.first())
            val noteNames = notes.map { ChordScaleAnalyzer.noteLabelForMidi(it) }
            MeasureAnalysis(
                measureNumber = idx + 1,
                chordSymbol = resolvedSymbol,
                romanNumeral = roman,
                bassNoteName = bassNoteName,
                noteNames = noteNames,
                midiNotes = notes,
            )
        }

        val detectedCadences = detectCadences(measures, primaryKey.isMinor)
        val cleanTitle = sanitizeTitle(score.title, "Untitled Score")
        val avgPoly = ((totalNotes.toDouble() / cleanChords.size) * 10.0).roundToInt() / 10.0
        val rangeSemitones = (highestMidi - lowestMidi).coerceAtLeast(0)
        val sizeDesc = if (sourceByteSize > 0) "${sourceByteSize} B" else "in-memory"

        val report = ScoreAnalysisReport(
            formatLabel = sanitizeTitle(score.formatLabel, "Score"),
            title = cleanTitle,
            bpm = score.bpm.coerceIn(40, 240),
            topKeys = topKeys,
            pitchClassCounts = pcCounts.toList(),
            uniquePitchClasses = pcCounts.count { it > 0 },
            avgPolyphony = avgPoly,
            pitchRangeSemitones = rangeSemitones,
            lowestNoteName = ChordScaleAnalyzer.noteLabelForMidi(lowestMidi),
            highestNoteName = ChordScaleAnalyzer.noteLabelForMidi(highestMidi),
            measures = measures,
            chordsMidi = cleanChords,
            detectedCadences = detectedCadences,
            integritySummary = "Verified offline ($sizeDesc · ${cleanChords.size}/$MAX_MEASURES bars max · XXE/VLQ bounded)",
        )
        return ScoreAnalysisResult.Success(report)
    }

    fun formatPlaintextReport(report: ScoreAnalysisReport): String = buildString {
        appendLine("Solfecraft: Music Theory — Offline Score Structural Report")
        appendLine("Title: ${report.title} (${report.formatLabel}, ${report.bpm} BPM)")
        val best = report.topKeys.firstOrNull()
        if (best != null) {
            appendLine("Primary Key: ${best.keyLabel} (r = ${formatCorr(best.correlation)})")
        }
        appendLine("Range: ${report.lowestNoteName}–${report.highestNoteName} (${report.pitchRangeSemitones} st, avg ${report.avgPolyphony} notes/bar)")
        if (report.detectedCadences.isNotEmpty()) {
            appendLine("Cadences: ${report.detectedCadences.joinToString(", ")}")
        }
        appendLine("Roman Progression: ${report.measures.joinToString(" → ") { it.romanNumeral }}")
        appendLine("Audit: ${report.integritySummary}")
    }.trim()

    fun formatCorr(r: Double): String {
        val safe = if (r.isFinite()) r.coerceIn(-1.0, 1.0) else 0.0
        val rounded = (safe * 100.0).roundToInt() / 100.0
        return String.format(java.util.Locale.US, "%.2f", rounded)
    }

    private fun rotateProfile(base: DoubleArray, rootPc: Int): DoubleArray {
        val out = DoubleArray(12)
        for (pc in 0 until 12) {
            out[pc] = base[(pc - rootPc + 12) % 12]
        }
        return out
    }

    private fun pearsonCorrelation(counts: IntArray, profile: DoubleArray): Double {
        val meanX = counts.average()
        val meanY = profile.average()
        var num = 0.0
        var denX = 0.0
        var denY = 0.0
        for (i in 0 until 12) {
            val dx = counts[i] - meanX
            val dy = profile[i] - meanY
            num += dx * dy
            denX += dx * dx
            denY += dy * dy
        }
        if (denX <= 1e-12 || denY <= 1e-12) return 0.0
        val r = num / sqrt(denX * denY)
        return if (r.isFinite()) r.coerceIn(-1.0, 1.0) else 0.0
    }

    private fun buildRomanNumeral(
        chordRootPc: Int,
        qualityLabel: String,
        keyRootPc: Int,
        isMinorKey: Boolean,
    ): String {
        val rel = ((chordRootPc - keyRootPc) % 12 + 12) % 12
        val baseUpper = if (!isMinorKey) {
            when (rel) {
                0 -> "I"
                1 -> "♭II"
                2 -> "II"
                3 -> "♭III"
                4 -> "III"
                5 -> "IV"
                6 -> "♯IV"
                7 -> "V"
                8 -> "♭VI"
                9 -> "VI"
                10 -> "♭VII"
                11 -> "VII"
                else -> "I"
            }
        } else {
            when (rel) {
                0 -> "I"
                1 -> "♭II"
                2 -> "II"
                3 -> "III"
                4 -> "♯III"
                5 -> "IV"
                6 -> "♯IV"
                7 -> "V"
                8 -> "VI"
                9 -> "♯VI"
                10 -> "VII"
                11 -> "♯VII"
                else -> "I"
            }
        }

        val lowerQ = qualityLabel.lowercase()
        val isLower = lowerQ.contains("minor triad") ||
            lowerQ.contains("minor 7th") ||
            lowerQ.contains("minor 6th") ||
            lowerQ.contains("minor major") ||
            lowerQ.contains("diminished") ||
            lowerQ.contains("half-diminished")
        val romanStem = if (isLower) baseUpper.lowercase() else baseUpper

        val suffix = when {
            lowerQ.contains("half-diminished") -> "ø7"
            lowerQ.contains("diminished 7th") -> "°7"
            lowerQ.contains("diminished triad") -> "°"
            lowerQ.contains("augmented") -> "+"
            lowerQ.contains("dominant 9th") -> "9"
            lowerQ.contains("dominant 7th") -> "7"
            lowerQ.contains("major 9th") -> "maj9"
            lowerQ.contains("major 7th") -> "maj7"
            lowerQ.contains("minor 7th") -> "7"
            lowerQ.contains("suspended 4th") -> "sus4"
            lowerQ.contains("suspended 2nd") -> "sus2"
            else -> ""
        }
        return "$romanStem$suffix"
    }

    private fun detectCadences(measures: List<MeasureAnalysis>, isMinorKey: Boolean): List<String> {
        if (measures.size < 2) return emptyList()
        val found = mutableListOf<String>()
        for (i in 0 until measures.size - 1) {
            val prev = stripQualitySuffix(measures[i].romanNumeral)
            val next = stripQualitySuffix(measures[i + 1].romanNumeral)
            val mEnd = measures[i + 1].measureNumber
            when {
                prev == "V" && (next == "I" || next == "i") ->
                    found.add("M$mEnd: Authentic (V→$next)")
                (prev == "IV" || prev == "iv") && (next == "I" || next == "i") ->
                    found.add("M$mEnd: Plagal ($prev→$next)")
                prev == "V" && (next == "vi" || next == "VI") ->
                    found.add("M$mEnd: Deceptive (V→$next)")
                next == "V" && prev != "V" ->
                    found.add("M$mEnd: Half ($prev→V)")
                !isMinorKey && prev.equals("vii", ignoreCase = true) && next == "I" ->
                    found.add("M$mEnd: Leading-Tone (vii°→I)")
            }
        }
        return found.distinct().take(4)
    }

    private fun stripQualitySuffix(roman: String): String = roman
        .replace("maj9", "")
        .replace("maj7", "")
        .replace("sus4", "")
        .replace("sus2", "")
        .replace("ø7", "")
        .replace("°7", "")
        .replace("°", "")
        .replace("+", "")
        .replace("9", "")
        .replace("7", "")
        .replace("6", "")

    private fun parsePitchClassFromName(name: String): Int? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        val letterBase = when (clean[0].uppercaseChar()) {
            'C' -> 0
            'D' -> 2
            'E' -> 4
            'F' -> 5
            'G' -> 7
            'A' -> 9
            'B' -> 11
            else -> return null
        }
        val accidental = clean.drop(1)
        val offset = when {
            accidental.startsWith("♯") || accidental.startsWith("#") -> 1
            accidental.startsWith("♭") || accidental.startsWith("b") -> -1
            else -> 0
        }
        return (letterBase + offset + 12) % 12
    }

    private fun sanitizeTitle(raw: String, fallback: String): String {
        val clean = buildString {
            raw.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (!isBidi && code >= 0x20) {
                    append(ch)
                }
            }
        }.replace(Regex("\\s+"), " ").trim().take(MAX_TITLE_CHARS)
        return clean.ifEmpty { fallback }
    }

    private fun buildMusicXmlForChords(
        title: String,
        bpm: Int,
        chords: List<List<Int>>,
    ): String {
        val steps = arrayOf("C", "C", "D", "D", "E", "F", "F", "G", "G", "A", "A", "B")
        val alters = intArrayOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
        return buildString {
            append("""<?xml version="1.0" encoding="UTF-8"?>""")
            append("\n<score-partwise version=\"4.0\">")
            append("\n  <work><work-title>").append(title).append("</work-title></work>")
            append("\n  <part-list><score-part id=\"P1\"><part-name>Score</part-name></score-part></part-list>")
            append("\n  <part id=\"P1\">")
            chords.forEachIndexed { idx, chord ->
                append("\n    <measure number=\"").append(idx + 1).append("\">")
                if (idx == 0) {
                    append("\n      <sound tempo=\"").append(bpm).append("\"/>")
                }
                chord.sorted().forEachIndexed { noteIdx, midi ->
                    val pc = ((midi % 12) + 12) % 12
                    val octave = (midi / 12) - 1
                    append("\n      <note>")
                    if (noteIdx > 0) append("<chord/>")
                    append("<pitch><step>").append(steps[pc]).append("</step>")
                    if (alters[pc] != 0) append("<alter>").append(alters[pc]).append("</alter>")
                    append("<octave>").append(octave).append("</octave></pitch>")
                    append("<duration>4</duration></note>")
                }
                append("\n    </measure>")
            }
            append("\n  </part>\n</score-partwise>")
        }
    }
}
