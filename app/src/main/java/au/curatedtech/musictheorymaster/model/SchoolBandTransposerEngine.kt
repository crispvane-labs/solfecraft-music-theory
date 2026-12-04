package au.curatedtech.musictheorymaster.model

/**
 * Phase 9 Feature 70 — School Concert Band Part-Swapper & Transposer.
 * Pure Kotlin (zero android.* or network imports).
 * Transposes Concert Pitch melodies & key centres cleanly for student wind/brass parts
 * (Flute C, Clarinet/Trumpet Bb, Alto Sax Eb, French Horn F, Tenor Sax Bb) with range guards.
 */
enum class SchoolBandInstrument(
    val displayName: String,
    val shortCode: String,
    val writtenSemitoneShift: Int,
    val minWrittenMidi: Int,
    val maxWrittenMidi: Int
) {
    FLUTE_C("Concert Flute (C)", "Flute", 0, 60, 96),
    CLARINET_BB("Bb Clarinet", "Clar", 2, 52, 86),
    TRUMPET_BB("Bb Trumpet", "Tpt", 2, 54, 82),
    ALTO_SAX_EB("Eb Alto Sax", "Alto", 9, 58, 88),
    FRENCH_HORN_F("F French Horn", "Horn", 7, 53, 81),
    TENOR_SAX_BB("Bb Tenor Sax", "Tenor", 14, 58, 86)
}

data class BandTransposedPart(
    val instrument: SchoolBandInstrument,
    val concertKeyLabel: String,
    val writtenKeyLabel: String,
    val writtenMidiNotes: List<Int>,
    val inStudentRange: Boolean
)

data class BandEnsembleSheet(
    val concertPitchClass: Int,
    val concertKeyLabel: String,
    val parts: List<BandTransposedPart>,
    val parityToken: String
)

object SchoolBandTransposerEngine {
    private val FLAT_NOTE_NAMES = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    fun noteName(pitchClass: Int): String = FLAT_NOTE_NAMES[((pitchClass % 12) + 12) % 12]

    fun transposeForInstrument(
        instrument: SchoolBandInstrument,
        concertPitchClass: Int = 10, // Concert Bb
        concertMidiMelody: List<Int> = listOf(58, 60, 62, 65)
    ): BandTransposedPart {
        val concertPc = ((concertPitchClass % 12) + 12) % 12
        val writtenPc = (concertPc + instrument.writtenSemitoneShift) % 12
        val writtenMidi = concertMidiMelody.map { it + instrument.writtenSemitoneShift }
        val inRange = writtenMidi.all { it in instrument.minWrittenMidi..instrument.maxWrittenMidi }
        return BandTransposedPart(
            instrument = instrument,
            concertKeyLabel = noteName(concertPc),
            writtenKeyLabel = noteName(writtenPc),
            writtenMidiNotes = writtenMidi,
            inStudentRange = inRange
        )
    }

    fun buildEnsembleSheet(
        concertPitchClass: Int = 10, // Concert Bb
        concertMidiMelody: List<Int> = listOf(58, 60, 62, 65)
    ): BandEnsembleSheet {
        val concertLabel = noteName(concertPitchClass)
        val clar = transposeForInstrument(SchoolBandInstrument.CLARINET_BB, concertPitchClass, concertMidiMelody)
        val alto = transposeForInstrument(SchoolBandInstrument.ALTO_SAX_EB, concertPitchClass, concertMidiMelody)
        val horn = transposeForInstrument(SchoolBandInstrument.FRENCH_HORN_F, concertPitchClass, concertMidiMelody)
        val flute = transposeForInstrument(SchoolBandInstrument.FLUTE_C, concertPitchClass, concertMidiMelody)
        val token = "BandSwap-Concert$concertLabel-Clar${clar.writtenKeyLabel}-Alto${alto.writtenKeyLabel}-Horn${horn.writtenKeyLabel}"
        return BandEnsembleSheet(
            concertPitchClass = ((concertPitchClass % 12) + 12) % 12,
            concertKeyLabel = concertLabel,
            parts = listOf(flute, clar, alto, horn),
            parityToken = token
        )
    }

    fun parityToken(): String = buildEnsembleSheet().parityToken
}
