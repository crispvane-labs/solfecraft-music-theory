package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer

enum class TransposingInstrument(
    val id: String,
    val label: String,
    val shortLabel: String,
    val concertMinusWrittenSemitones: Int,
    val ruleSummary: String,
    val useCustomOffset: Boolean = false,
) {
    ConcertC(
        id = "concert_c",
        label = "Concert Pitch (C)",
        shortLabel = "C",
        concertMinusWrittenSemitones = 0,
        ruleSummary = "Flute, Violin, Oboe, Piano — sounds as written",
    ),
    BbInstrument(
        id = "bb_inst",
        label = "B♭ Clarinet / Trumpet",
        shortLabel = "B♭",
        concertMinusWrittenSemitones = -2,
        ruleSummary = "Sounds M2 lower than written (write M2 higher than concert)",
    ),
    EbAltoSax(
        id = "eb_alto",
        label = "E♭ Alto Sax",
        shortLabel = "E♭",
        concertMinusWrittenSemitones = -9,
        ruleSummary = "Sounds M6 lower than written (write M6 higher than concert)",
    ),
    FHorn(
        id = "f_horn",
        label = "F French Horn",
        shortLabel = "F",
        concertMinusWrittenSemitones = -7,
        ruleSummary = "Sounds P5 lower than written (write P5 higher than concert)",
    ),
    AClarinet(
        id = "a_clarinet",
        label = "A Clarinet",
        shortLabel = "A",
        concertMinusWrittenSemitones = -3,
        ruleSummary = "Sounds m3 lower than written (write m3 higher than concert)",
    ),
    BbTenorSax(
        id = "bb_tenor",
        label = "B♭ Tenor Sax",
        shortLabel = "Tenor B♭",
        concertMinusWrittenSemitones = -14,
        ruleSummary = "Sounds M9 lower than written (write M9 higher than concert)",
    ),
    Custom(
        id = "custom",
        label = "Custom Semitone Shift",
        shortLabel = "Custom",
        concertMinusWrittenSemitones = 0,
        ruleSummary = "Transpose freely from −12 to +12 semitones",
        useCustomOffset = true,
    );

    companion object {
        fun byId(id: String): TransposingInstrument =
            entries.firstOrNull { it.id == id } ?: BbInstrument
    }
}

enum class TranspositionDirection(
    val id: String,
    val label: String,
) {
    ConcertToWritten("concert_to_written", "Concert → Written"),
    WrittenToConcert("written_to_concert", "Written → Concert"),
}

data class TransposedNoteResult(
    val sourceMidi: Int,
    val targetMidi: Int,
    val sourceLabel: String,
    val targetLabel: String,
    val targetCanonicalNoteId: String,
    val sourceKeySpec: KeySignatureSpec,
    val targetKeySpec: KeySignatureSpec,
    val semitoneDelta: Int,
    val intervalRule: String,
)

data class TranspositionQuizQuestion(
    val index: Int,
    val instrument: TransposingInstrument,
    val direction: TranspositionDirection,
    val sourceMidi: Int,
    val sourceNoteId: String,
    val sourceLabel: String,
    val choices: List<String>,
    val correctChoice: String,
    val explanation: String,
)

object TranspositionEngine {

    private val preferredKeySpecIdByPitchClass = mapOf(
        0 to "0",
        1 to "5f",
        2 to "2s",
        3 to "3f",
        4 to "4s",
        5 to "1f",
        6 to "6f",
        7 to "1s",
        8 to "4f",
        9 to "3s",
        10 to "2f",
        11 to "5s",
    )

    fun transposeKeySignature(
        sourceSpec: KeySignatureSpec,
        semitoneDelta: Int,
    ): KeySignatureSpec {
        val targetPc = (((sourceSpec.tonicMidi + semitoneDelta) % 12) + 12) % 12
        val targetSpecId = preferredKeySpecIdByPitchClass[targetPc] ?: "0"
        return KeySignatureCatalog.specById(targetSpecId)
    }

    fun transposeNote(
        sourceMidi: Int,
        instrument: TransposingInstrument,
        direction: TranspositionDirection,
        sourceKeySpecId: String = "0",
        customSemitoneDelta: Int = 0,
    ): TransposedNoteResult {
        val safeSourceMidi = sourceMidi.coerceIn(PianoSynthesizer.MIN_MIDI_NOTE, PianoSynthesizer.MAX_MIDI_NOTE)
        val semitoneDelta = if (instrument.useCustomOffset) {
            customSemitoneDelta.coerceIn(-12, 12)
        } else {
            when (direction) {
                TranspositionDirection.ConcertToWritten -> -instrument.concertMinusWrittenSemitones
                TranspositionDirection.WrittenToConcert -> instrument.concertMinusWrittenSemitones
            }
        }
        val targetMidi = (safeSourceMidi + semitoneDelta)
            .coerceIn(PianoSynthesizer.MIN_MIDI_NOTE, PianoSynthesizer.MAX_MIDI_NOTE)
        val sourceKeySpec = KeySignatureCatalog.specById(sourceKeySpecId)
        val targetKeySpec = transposeKeySignature(sourceKeySpec, semitoneDelta)
        val sourcePreferFlats = sourceKeySpec.accidentalKind == AccidentalKind.Flat
        val targetPreferFlats = targetKeySpec.accidentalKind == AccidentalKind.Flat

        return TransposedNoteResult(
            sourceMidi = safeSourceMidi,
            targetMidi = targetMidi,
            sourceLabel = ChordScaleAnalyzer.noteLabelForMidi(safeSourceMidi, sourcePreferFlats),
            targetLabel = ChordScaleAnalyzer.noteLabelForMidi(targetMidi, targetPreferFlats),
            targetCanonicalNoteId = MusicTheoryCatalog.canonicalNoteId(targetMidi),
            sourceKeySpec = sourceKeySpec,
            targetKeySpec = targetKeySpec,
            semitoneDelta = semitoneDelta,
            intervalRule = "${instrument.label}: ${if (semitoneDelta >= 0) "+" else ""}$semitoneDelta st",
        )
    }

    fun buildTranspositionDrillDeck(
        count: Int = 8,
        seed: Int = 0,
    ): List<TranspositionQuizQuestion> {
        data class DrillSeed(
            val instrument: TransposingInstrument,
            val direction: TranspositionDirection,
            val sourceMidi: Int,
            val distractors: List<Int>,
        )
        val seeds = listOf(
            DrillSeed(TransposingInstrument.BbInstrument, TranspositionDirection.ConcertToWritten, 60, listOf(58, 63, 64)),
            DrillSeed(TransposingInstrument.BbInstrument, TranspositionDirection.WrittenToConcert, 67, listOf(69, 64, 66)),
            DrillSeed(TransposingInstrument.FHorn, TranspositionDirection.ConcertToWritten, 60, listOf(53, 65, 69)),
            DrillSeed(TransposingInstrument.FHorn, TranspositionDirection.WrittenToConcert, 67, listOf(74, 62, 65)),
            DrillSeed(TransposingInstrument.EbAltoSax, TranspositionDirection.ConcertToWritten, 63, listOf(54, 66, 70)),
            DrillSeed(TransposingInstrument.EbAltoSax, TranspositionDirection.WrittenToConcert, 69, listOf(62, 64, 72)),
            DrillSeed(TransposingInstrument.AClarinet, TranspositionDirection.ConcertToWritten, 62, listOf(59, 64, 67)),
            DrillSeed(TransposingInstrument.AClarinet, TranspositionDirection.WrittenToConcert, 64, listOf(67, 62, 60)),
            DrillSeed(TransposingInstrument.BbInstrument, TranspositionDirection.ConcertToWritten, 65, listOf(63, 68, 69)),
            DrillSeed(TransposingInstrument.FHorn, TranspositionDirection.ConcertToWritten, 62, listOf(55, 67, 70)),
        )
        val safeCount = count.coerceIn(1, seeds.size)
        val safeSeed = seed.coerceAtLeast(0)
        return (0 until safeCount).map { idx ->
            val s = seeds[(idx + safeSeed) % seeds.size]
            val result = transposeNote(s.sourceMidi, s.instrument, s.direction)
            val preferFlats = s.instrument == TransposingInstrument.BbInstrument ||
                s.instrument == TransposingInstrument.EbAltoSax ||
                s.instrument == TransposingInstrument.FHorn
            val targetName = ChordScaleAnalyzer.noteLabelForMidi(result.targetMidi, preferFlats)
            val distractorLabels = s.distractors
                .map { ChordScaleAnalyzer.noteLabelForMidi(it, preferFlats) }
                .filter { it != targetName }
                .distinct()
                .take(3)
            val combined = (listOf(targetName) + distractorLabels).distinct()
            val shift = (idx + safeSeed) % combined.size
            val rotated = combined.indices.map { pos -> combined[(pos + shift) % combined.size] }
            val actionVerb = if (s.direction == TranspositionDirection.ConcertToWritten) {
                "write on score"
            } else {
                "concert sounding pitch"
            }
            TranspositionQuizQuestion(
                index = idx,
                instrument = s.instrument,
                direction = s.direction,
                sourceMidi = s.sourceMidi,
                sourceNoteId = MusicTheoryCatalog.canonicalNoteId(s.sourceMidi),
                sourceLabel = ChordScaleAnalyzer.noteLabelForMidi(s.sourceMidi, preferFlats),
                choices = rotated,
                correctChoice = targetName,
                explanation = "${s.instrument.label}: ${result.sourceLabel} ($actionVerb) -> $targetName (${result.semitoneDelta} st). ${s.instrument.ruleSummary}.",
            )
        }
    }
}
