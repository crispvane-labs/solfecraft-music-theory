package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import kotlin.math.abs

/**
 * Pure-Kotlin Bidirectional MusicXML 4.0 <-> BANA 2015 Music Braille ASCII (.brf) Converter
 * and 6-Key Perkins Braille Entry Decoder.
 *
 * Implements standard NABCC / BANA Music Braille dot-cell geometry cleanly with zero XXE risks.
 */

enum class BrailleDuration(val label: String, val xmlType: String, val divisions: Int) {
    Whole("Whole", "whole", 4),
    Half("Half", "half", 2),
    Quarter("Qtr", "quarter", 1),
    Eighth("8th", "eighth", 1),
}

data class PerkinsDecodeResult(
    val dots: List<Int>,
    val dotMask: Int,
    val brfChar: Char,
    val label: String,
    val hint: String,
)

object MusicBrailleConverterEngine {
    const val MAX_NOTES = 64
    const val MAX_XML_BYTES = 65_536

    private val PITCH_LETTERS = charArrayOf('C', 'D', 'E', 'F', 'G', 'A', 'B')
    private val PC_SHARP_STEP = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    private val PC_SHARP_ALTER = intArrayOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
    private val STEP_TO_PC = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)

    // Upper 4-dot bitmasks for note names C..B:
    // dot1=1, dot2=2, dot3=4, dot4=8, dot5=16, dot6=32
    private val STEP_BASE_MASKS = intArrayOf(
        1 + 8 + 16,      // C (d): 1,4,5 = 25
        1 + 16,          // D (e): 1,5   = 17
        1 + 2 + 8,       // E (f): 1,2,4 = 11
        1 + 2 + 8 + 16,  // F (g): 1,2,4,5 = 27
        1 + 2 + 16,      // G (h): 1,2,5 = 19
        2 + 8,           // A (i): 2,4   = 10
        2 + 8 + 16,      // B (j): 2,4,5 = 26
    )

    private val HALF_CHARS = charArrayOf('n', 'o', 'p', 'q', 'r', 's', 't')
    private val EIGHTH_CHARS = charArrayOf('d', 'e', 'f', 'g', 'h', 'i', 'j')
    private val QUARTER_CHARS = charArrayOf('?', ':', '$', ']', '\\', '[', 'w')
    private val WHOLE_CHARS = charArrayOf('y', 'z', '&', '=', '(', '!', ')')

    private val OCTAVE_MARKS = mapOf(
        1 to '@',
        2 to '^',
        3 to '_',
        4 to '"',
        5 to '.',
        6 to ';',
        7 to ',',
    )
    private val CHAR_TO_OCTAVE = OCTAVE_MARKS.entries.associate { (oct, ch) -> ch to oct }

    // Reverse lookup: brfChar -> (stepIndex 0..6, duration)
    private val CHAR_TO_NOTE: Map<Char, Pair<Int, BrailleDuration>> = buildMap {
        HALF_CHARS.forEachIndexed { i, c -> put(c, i to BrailleDuration.Half) }
        EIGHTH_CHARS.forEachIndexed { i, c -> put(c, i to BrailleDuration.Eighth) }
        QUARTER_CHARS.forEachIndexed { i, c -> put(c, i to BrailleDuration.Quarter) }
        WHOLE_CHARS.forEachIndexed { i, c -> put(c, i to BrailleDuration.Whole) }
    }

    // Complete Perkins dot-mask lookup for core BANA music cells (notes, accidentals, octaves)
    private val MASK_TO_BRF_CHAR: Map<Int, Pair<Char, String>> = buildMap {
        val shortLetters = charArrayOf('C', 'D', 'E', 'F', 'G', 'A', 'B')
        for (s in 0..6) {
            val base = STEP_BASE_MASKS[s]
            put(base, EIGHTH_CHARS[s] to "${shortLetters[s]}-8th")
            put(base or 4, HALF_CHARS[s] to "${shortLetters[s]}-half")
            put(base or 32, QUARTER_CHARS[s] to "${shortLetters[s]}-qtr")
            put(base or 4 or 32, WHOLE_CHARS[s] to "${shortLetters[s]}-whole")
        }
        put(8, '@' to "Oct-1")
        put(8 + 16, '^' to "Oct-2")
        put(8 + 16 + 32, '_' to "Oct-3")
        put(16, '"' to "Oct-4")
        put(8 + 32, '.' to "Oct-5")
        put(16 + 32, ';' to "Oct-6")
        put(32, ',' to "Oct-7")
        put(1 + 8 + 32, '%' to "Sharp")
        put(1 + 2 + 32, '<' to "Flat")
        put(1 + 32, '*' to "Natural")
    }

    fun decodePerkinsDots(dots: Set<Int>): PerkinsDecodeResult {
        val valid = dots.filter { it in 1..6 }.distinct().sorted()
        var mask = 0
        for (d in valid) {
            mask = mask or (1 shl (d - 1))
        }
        val mapped = MASK_TO_BRF_CHAR[mask]
        return if (mapped != null) {
            PerkinsDecodeResult(
                dots = valid,
                dotMask = mask,
                brfChar = mapped.first,
                label = mapped.second,
                hint = "BANA cell '${mapped.first}' (${mapped.second}) from dots ${valid.joinToString("-")}.",
            )
        } else {
            PerkinsDecodeResult(
                dots = valid,
                dotMask = mask,
                brfChar = ' ',
                label = "DotChord-$mask",
                hint = if (valid.isEmpty()) "Tap Perkins keys 1–6 to form a BANA music cell." else "Custom chord mask $mask (Try C-qtr: dots 1,4,5,6).",
            )
        }
    }

    fun midiNotesToBanaBrf(
        midis: List<Int>,
        duration: BrailleDuration = BrailleDuration.Half,
    ): String {
        val safe = midis.take(MAX_NOTES).map { it.coerceIn(24, 107) }
        if (safe.isEmpty()) return ""
        val table = when (duration) {
            BrailleDuration.Half -> HALF_CHARS
            BrailleDuration.Eighth -> EIGHTH_CHARS
            BrailleDuration.Quarter -> QUARTER_CHARS
            BrailleDuration.Whole -> WHOLE_CHARS
        }
        val sb = StringBuilder()
        var prevDiatonic: Int? = null
        var prevOctave = -1
        for (midi in safe) {
            val pc = midi % 12
            val octave = ((midi / 12) - 1).coerceIn(1, 7)
            val step = PC_SHARP_STEP[pc]
            val alter = PC_SHARP_ALTER[pc]
            val diatonic = octave * 7 + step
            if (alter > 0) sb.append('%')
            val needOctaveMark = if (prevDiatonic == null) {
                true
            } else {
                val diatonicLeap = abs(diatonic - prevDiatonic) + 1
                diatonicLeap >= 6 || ((diatonicLeap == 4 || diatonicLeap == 5) && octave != prevOctave)
            }
            if (needOctaveMark) {
                sb.append(OCTAVE_MARKS[octave] ?: '"')
            }
            sb.append(table[step])
            prevDiatonic = diatonic
            prevOctave = octave
        }
        return sb.toString()
    }

    fun banaBrfToMidiNotes(brf: String): List<Int> {
        val clean = brf.trim().take(256)
        val result = mutableListOf<Int>()
        var explicitOctave: Int? = null
        var pendingAlter = 0
        var prevMidi: Int? = null

        for (ch in clean) {
            when (ch) {
                '%' -> {
                    pendingAlter = 1
                    continue
                }
                '<' -> {
                    pendingAlter = -1
                    continue
                }
                '*' -> {
                    pendingAlter = 0
                    continue
                }
                ' ', '\n', '\r', '\t' -> continue
            }
            val oct = CHAR_TO_OCTAVE[ch]
            if (oct != null) {
                explicitOctave = oct
                continue
            }
            val notePair = CHAR_TO_NOTE[ch] ?: continue
            val step = notePair.first
            val letterPc = STEP_TO_PC[PITCH_LETTERS[step]] ?: 0

            val midi = if (explicitOctave != null) {
                ((explicitOctave + 1) * 12) + letterPc + pendingAlter
            } else if (prevMidi != null) {
                val prevOct = (prevMidi / 12) - 1
                val candidates = listOf(prevOct - 1, prevOct, prevOct + 1).map { o ->
                    ((o + 1) * 12) + letterPc + pendingAlter
                }
                candidates.minByOrNull { abs(it - prevMidi) } ?: (((4 + 1) * 12) + letterPc + pendingAlter)
            } else {
                ((4 + 1) * 12) + letterPc + pendingAlter
            }

            result.add(midi.coerceIn(24, 107))
            prevMidi = midi
            explicitOctave = null
            pendingAlter = 0
            if (result.size >= MAX_NOTES) break
        }
        return result
    }

    fun musicXmlToBanaBrf(xml: String): String {
        val bytes = xml.toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_XML_BYTES) { "MusicXML exceeds $MAX_XML_BYTES byte limit." }
        val lower = xml.lowercase()
        require(!lower.contains("<!doctype") && !lower.contains("<!entity")) {
            "Blocked DOCTYPE/ENTITY declaration for XXE safety."
        }
        val pitchRegex = Regex("<pitch>\\s*<step>([A-Ga-g])</step>(?:\\s*<alter>(-?\\d+)</alter>)?\\s*<octave>(\\d)</octave>\\s*</pitch>")
        val midis = mutableListOf<Int>()
        for (match in pitchRegex.findAll(xml)) {
            val stepChar = match.groupValues[1].uppercase()[0]
            val alter = match.groupValues[2].toIntOrNull() ?: 0
            val octave = match.groupValues[3].toIntOrNull()?.coerceIn(1, 7) ?: 4
            val basePc = STEP_TO_PC[stepChar] ?: 0
            midis.add((((octave + 1) * 12) + basePc + alter).coerceIn(24, 107))
            if (midis.size >= MAX_NOTES) break
        }
        return midiNotesToBanaBrf(midis, BrailleDuration.Half)
    }

    fun banaBrfToMusicXml(brf: String, title: String = "BANA Music Braille Score"): String {
        val midis = banaBrfToMidiNotes(brf)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = midis.map { listOf(it) },
            title = title,
            bpm = 88,
            keyFifths = 0,
            preferFlats = false,
        )
    }
}
