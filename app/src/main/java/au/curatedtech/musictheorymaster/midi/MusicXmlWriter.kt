package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.model.SatbChordVoicing

/**
 * Pure-Kotlin offline MusicXML 4.0 (`score-partwise`) writer.
 * Generates bounded, XML-escaped `.musicxml` scores without external XML libraries or network access,
 * compatible with Android SAF `CreateDocument("application/xml")` and MuseScore / Finale / Dorico / Sibelius.
 */
object MusicXmlWriter {

    const val MAX_MEASURES = 32
    const val MAX_NOTES_PER_CHORD = 8
    const val MAX_TITLE_CHARS = 64
    const val MAX_XML_BYTES = 65_536

    private val SHARP_STEPS = listOf("C", "C", "D", "D", "E", "F", "F", "G", "G", "A", "A", "B")
    private val SHARP_ALTERS = listOf(0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0)
    private val FLAT_STEPS = listOf("C", "D", "D", "E", "E", "F", "G", "G", "A", "A", "B", "B")
    private val FLAT_ALTERS = listOf(0, -1, 0, -1, 0, 0, -1, 0, -1, 0, -1, 0)

    private val FIFTHS_MAP = mapOf(
        "C" to 0,
        "G" to 1,
        "D" to 2,
        "A" to 3,
        "E" to 4,
        "B" to 5,
        "C♭" to -7,
        "Cb" to -7,
        "G♭" to -6,
        "Gb" to -6,
        "F♯" to 6,
        "F#" to 6,
        "C♯" to 7,
        "C#" to 7,
        "D♭" to -5,
        "Db" to -5,
        "A♭" to -4,
        "Ab" to -4,
        "E♭" to -3,
        "Eb" to -3,
        "B♭" to -2,
        "Bb" to -2,
        "F" to -1,
    )

    fun fifthsForKeyName(keyName: String): Int {
        val token = keyName.trim().substringBefore(" ")
        return FIFTHS_MAP[token] ?: 0
    }

    /**
     * Escapes XML special characters and strips ASCII control chars and Unicode bidirectional overrides.
     */
    fun escapeXml(raw: String, maxChars: Int = MAX_TITLE_CHARS): String {
        val cleaned = buildString(raw.length.coerceAtMost(maxChars)) {
            for (ch in raw) {
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (isBidi) continue
                if (code < 0x20 && ch != '\t' && ch != '\n' && ch != '\r') continue
                val normalized = if (ch == '\t' || ch == '\n' || ch == '\r') ' ' else ch
                append(normalized)
            }
        }
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxChars)
            .ifEmpty { "Solfecraft: Music Theory Score" }

        return buildString(cleaned.length + 12) {
            for (ch in cleaned) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&apos;")
                    else -> append(ch)
                }
            }
        }
    }

    fun midiToPitchXml(midi: Int, preferFlats: Boolean = false): String {
        val clamped = midi.coerceIn(21, 108)
        val pc = ((clamped % 12) + 12) % 12
        val octave = (clamped / 12) - 1
        val step = if (preferFlats) FLAT_STEPS[pc] else SHARP_STEPS[pc]
        val alter = if (preferFlats) FLAT_ALTERS[pc] else SHARP_ALTERS[pc]
        return buildString(64) {
            append("<pitch><step>").append(step).append("</step>")
            if (alter != 0) {
                append("<alter>").append(alter).append("</alter>")
            }
            append("<octave>").append(octave).append("</octave></pitch>")
        }
    }

    fun encodeSatbToMusicXml(
        chords: List<SatbChordVoicing>,
        title: String = "SATB Chorale",
        bpm: Int = 84,
        preferFlats: Boolean = false,
    ): String {
        val safeTitle = escapeXml(title.ifBlank { "SATB Chorale" })
        val safeBpm = bpm.coerceIn(40, 240)
        val safeChords = chords.take(MAX_MEASURES)
        val xml = buildString(4096) {
            appendXmlHeader(safeTitle, partName = "SATB Piano Grand Staff")
            append("  <part id=\"P1\">\n")
            if (safeChords.isEmpty()) {
                append("    <measure number=\"1\">\n")
                appendGrandStaffAttributes(keyFifths = 0, bpm = safeBpm)
                append("      <note><rest/><duration>2</duration><voice>1</voice><type>half</type><staff>1</staff></note>\n")
                append("    </measure>\n")
            } else {
                safeChords.forEachIndexed { idx, chord ->
                    append("    <measure number=\"").append(idx + 1).append("\">\n")
                    if (idx == 0) {
                        appendGrandStaffAttributes(keyFifths = 0, bpm = safeBpm)
                    }
                    // Staff 1 (Treble): Soprano (voice 1) & Alto (voice 2)
                    appendSatbNote(chord.sopranoMidi, voice = 1, staff = 1, preferFlats = preferFlats, stem = "up")
                    append("      <backup><duration>2</duration></backup>\n")
                    appendSatbNote(chord.altoMidi, voice = 2, staff = 1, preferFlats = preferFlats, stem = "down")
                    // Staff 2 (Bass): Tenor (voice 3) & Bass (voice 4)
                    append("      <backup><duration>2</duration></backup>\n")
                    appendSatbNote(chord.tenorMidi, voice = 3, staff = 2, preferFlats = preferFlats, stem = "up")
                    append("      <backup><duration>2</duration></backup>\n")
                    appendSatbNote(chord.bassMidi, voice = 4, staff = 2, preferFlats = preferFlats, stem = "down")
                    append("    </measure>\n")
                }
            }
            append("  </part>\n")
            append("</score-partwise>\n")
        }
        require(xml.toByteArray(Charsets.UTF_8).size <= MAX_XML_BYTES) {
            "MusicXML size exceeds safety cap of $MAX_XML_BYTES bytes."
        }
        return xml
    }

    fun encodeProgressionToMusicXml(
        chords: List<List<Int>>,
        title: String = "Chord Progression",
        bpm: Int = 96,
        keyFifths: Int = 0,
        preferFlats: Boolean = false,
    ): String {
        val safeTitle = escapeXml(title.ifBlank { "Chord Progression" })
        val safeBpm = bpm.coerceIn(40, 240)
        val safeFifths = keyFifths.coerceIn(-7, 7)
        val safeChords = chords.take(MAX_MEASURES)
        val xml = buildString(2048) {
            appendXmlHeader(safeTitle, partName = "Keyboard Progression")
            append("  <part id=\"P1\">\n")
            if (safeChords.isEmpty()) {
                append("    <measure number=\"1\">\n")
                appendSingleStaffAttributes(keyFifths = safeFifths, bpm = safeBpm)
                append("      <note><rest/><duration>2</duration><type>half</type></note>\n")
                append("    </measure>\n")
            } else {
                safeChords.forEachIndexed { idx, rawChord ->
                    append("    <measure number=\"").append(idx + 1).append("\">\n")
                    if (idx == 0) {
                        appendSingleStaffAttributes(keyFifths = safeFifths, bpm = safeBpm)
                    }
                    val notes = rawChord.map { it.coerceIn(21, 108) }.distinct().take(MAX_NOTES_PER_CHORD)
                    if (notes.isEmpty()) {
                        append("      <note><rest/><duration>2</duration><type>half</type></note>\n")
                    } else {
                        notes.forEachIndexed { noteIdx, midi ->
                            append("      <note>")
                            if (noteIdx > 0) append("<chord/>")
                            append(midiToPitchXml(midi, preferFlats = preferFlats))
                            append("<duration>2</duration><type>half</type></note>\n")
                        }
                    }
                    append("    </measure>\n")
                }
            }
            append("  </part>\n")
            append("</score-partwise>\n")
        }
        require(xml.toByteArray(Charsets.UTF_8).size <= MAX_XML_BYTES) {
            "MusicXML size exceeds safety cap of $MAX_XML_BYTES bytes."
        }
        return xml
    }

    private fun StringBuilder.appendXmlHeader(escapedTitle: String, partName: String) {
        // Omit DOCTYPE declaration intentionally so hardened parsers (disallow-doctype-decl=true) accept it cleanly.
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        append("<score-partwise version=\"4.0\">\n")
        append("  <work><work-title>").append(escapedTitle).append("</work-title></work>\n")
        append("  <identification>\n")
        append("    <encoding><software>Solfecraft: Music Theory Offline</software></encoding>\n")
        append("  </identification>\n")
        append("  <part-list>\n")
        append("    <score-part id=\"P1\"><part-name>").append(escapeXml(partName)).append("</part-name></score-part>\n")
        append("  </part-list>\n")
    }

    private fun StringBuilder.appendGrandStaffAttributes(keyFifths: Int, bpm: Int) {
        append("      <attributes>\n")
        append("        <divisions>1</divisions>\n")
        append("        <key><fifths>").append(keyFifths).append("</fifths></key>\n")
        append("        <time><beats>2</beats><beat-type>4</beat-type></time>\n")
        append("        <staves>2</staves>\n")
        append("        <clef number=\"1\"><sign>G</sign><line>2</line></clef>\n")
        append("        <clef number=\"2\"><sign>F</sign><line>4</line></clef>\n")
        append("      </attributes>\n")
        append("      <direction placement=\"above\"><direction-type><metronome><beat-unit>quarter</beat-unit><per-minute>")
        append(bpm)
        append("</per-minute></metronome></direction-type><sound tempo=\"").append(bpm).append("\"/></direction>\n")
    }

    private fun StringBuilder.appendSingleStaffAttributes(keyFifths: Int, bpm: Int) {
        append("      <attributes>\n")
        append("        <divisions>1</divisions>\n")
        append("        <key><fifths>").append(keyFifths).append("</fifths></key>\n")
        append("        <time><beats>2</beats><beat-type>4</beat-type></time>\n")
        append("        <clef><sign>G</sign><line>2</line></clef>\n")
        append("      </attributes>\n")
        append("      <direction placement=\"above\"><direction-type><metronome><beat-unit>quarter</beat-unit><per-minute>")
        append(bpm)
        append("</per-minute></metronome></direction-type><sound tempo=\"").append(bpm).append("\"/></direction>\n")
    }

    private fun StringBuilder.appendSatbNote(
        midi: Int,
        voice: Int,
        staff: Int,
        preferFlats: Boolean,
        stem: String,
    ) {
        append("      <note>")
        append(midiToPitchXml(midi, preferFlats = preferFlats))
        append("<duration>2</duration><voice>").append(voice).append("</voice><type>half</type>")
        append("<stem>").append(stem).append("</stem><staff>").append(staff).append("</staff></note>\n")
    }
}
