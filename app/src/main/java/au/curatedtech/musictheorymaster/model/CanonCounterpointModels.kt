package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class CanonType(
    val id: String,
    val label: String,
    val description: String,
) {
    Octave("octave", "Octave (8ve)", "Comes imitates Dux strictly one octave below."),
    Fifth("fifth", "Lower 5th", "Comes answers Dux a perfect fifth below."),
    Fourth("fourth", "Upper 4th", "Comes answers Dux a perfect fourth above."),
    Inversion("inversion", "Mirror Inv.", "Comes mirrors every melodic interval upside-down around tonic C."),
    Retrograde("retrograde", "Crab (Retro.)", "Comes plays Dux backward from end to start (cancrizans)."),
    Augmentation("augmentation", "Augment (2×)", "Mensuration canon doubling each note value in Comes."),
}

enum class InvertibleInterval(
    val semitones: Int,
    val label: String,
    val ruleSummary: String,
) {
    Octave8ve(12, "Invert at 8ve", "3rds<->6ths stay consonant; bare 5ths invert into dissonant 4ths."),
    Tenth10th(16, "Invert at 10th", "3rds<->8ves & 6ths<->5ths; parallel 3rds/6ths create illegal parallel 8ves/5ths."),
    Twelfth12th(19, "Invert at 12th", "3rds<->10ths & 5ths<->8ves stay clean; 6ths invert into dissonant 7ths."),
}

data class CanonThemePreset(
    val id: String,
    val label: String,
    val duxMidis: List<Int>,
    val cleanInvertibleCounterUpper: List<Int>,
    val cleanInvertibleCounterLower: List<Int>,
)

data class CanonScore(
    val preset: CanonThemePreset,
    val canonType: CanonType,
    val entryDelaySteps: Int,
    val duxAligned: List<Int?>,
    val comesAligned: List<Int?>,
    val playbackChords: List<List<Int>>,
)

data class InvertibleStepAudit(
    val stepIndex: Int,
    val origIntervalLabel: String,
    val invIntervalLabel: String,
    val issueNote: String?,
)

data class InvertibleAnalysisResult(
    val interval: InvertibleInterval,
    val stepAudits: List<InvertibleStepAudit>,
    val violationCount: Int,
    val scorePercent: Int,
    val isCleanlyInvertible: Boolean,
    val invertedChords: List<List<Int>>,
    val summary: String,
)

object CanonCounterpointEngine {

    const val MAX_ALIGNED_STEPS = 24
    private val sharpNames = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    val presets: List<CanonThemePreset> = listOf(
        CanonThemePreset(
            id = "tallis_scalar",
            label = "Scalar Canon",
            duxMidis = listOf(72, 74, 76, 72, 74, 76, 77, 76),
            // Thirds & sixths strictly within one octave -> 100% cleanly invertible at the 8ve
            cleanInvertibleCounterUpper = listOf(64, 65, 72, 69, 67, 69, 65, 64),
            cleanInvertibleCounterLower = listOf(60, 62, 64, 60, 59, 60, 62, 60),
        ),
        CanonThemePreset(
            id = "bach_goldberg",
            label = "Baroque Motive",
            duxMidis = listOf(79, 76, 74, 72, 74, 77, 76, 72),
            cleanInvertibleCounterUpper = listOf(71, 72, 76, 74, 72, 69, 71, 72),
            cleanInvertibleCounterLower = listOf(67, 64, 67, 65, 64, 65, 62, 60),
        ),
        CanonThemePreset(
            id = "crab_palindrome",
            label = "Mirror Arpeggio",
            duxMidis = listOf(72, 76, 79, 77, 74, 76, 72, 72),
            cleanInvertibleCounterUpper = listOf(64, 65, 69, 72, 69, 65, 64, 67),
            cleanInvertibleCounterLower = listOf(60, 62, 60, 64, 62, 60, 59, 64),
        ),
        CanonThemePreset(
            id = "modal_dorian",
            label = "Dorian Subject",
            duxMidis = listOf(74, 77, 76, 74, 72, 74, 76, 74),
            cleanInvertibleCounterUpper = listOf(65, 67, 74, 71, 69, 71, 67, 65),
            cleanInvertibleCounterLower = listOf(62, 64, 65, 62, 60, 62, 64, 62),
        ),
    )

    fun noteLabel(midi: Int): String {
        val clamped = midi.coerceIn(24, 108)
        val pc = ((clamped % 12) + 12) % 12
        val oct = (clamped / 12) - 1
        return "${sharpNames[pc]}$oct"
    }

    fun generateCanon(
        preset: CanonThemePreset,
        canonType: CanonType,
        entryDelaySteps: Int = 2,
    ): CanonScore {
        val rawDux = preset.duxMidis.take(10).map { it.coerceIn(48, 90) }
        val effectiveDelay = if (canonType == CanonType.Retrograde) 0 else entryDelaySteps.coerceIn(1, 4)

        val rawComes: List<Int> = when (canonType) {
            CanonType.Octave -> rawDux.map { (it - 12).coerceIn(36, 84) }
            CanonType.Fifth -> rawDux.map { (it - 7).coerceIn(36, 84) }
            CanonType.Fourth -> rawDux.map { (it + 5).coerceIn(48, 92) }
            CanonType.Inversion -> {
                val pivot = rawDux.firstOrNull() ?: 72
                rawDux.map { (pivot - (it - pivot) - 12).coerceIn(36, 84) }
            }
            CanonType.Retrograde -> rawDux.reversed().map { (it - 12).coerceIn(36, 84) }
            CanonType.Augmentation -> rawDux.flatMap { note ->
                val lower = (note - 12).coerceIn(36, 84)
                listOf(lower, lower)
            }
        }

        val totalLen = (maxOf(rawDux.size, effectiveDelay + rawComes.size)).coerceIn(1, MAX_ALIGNED_STEPS)
        val duxAligned = MutableList<Int?>(totalLen) { idx -> rawDux.getOrNull(idx) }
        val comesAligned = MutableList<Int?>(totalLen) { idx ->
            val comesIdx = idx - effectiveDelay
            if (comesIdx >= 0) rawComes.getOrNull(comesIdx) else null
        }

        val playback = (0 until totalLen).mapNotNull { i ->
            listOfNotNull(comesAligned[i], duxAligned[i]).distinct().sorted().takeIf { it.isNotEmpty() }
        }

        return CanonScore(
            preset = preset,
            canonType = canonType,
            entryDelaySteps = effectiveDelay,
            duxAligned = duxAligned,
            comesAligned = comesAligned,
            playbackChords = playback,
        )
    }

    private fun intervalShortName(semitonesAbs: Int): String = when (semitonesAbs % 12) {
        0 -> if (semitonesAbs >= 12) "8ve" else "P1"
        1 -> "m2"
        2 -> "M2"
        3 -> "m3"
        4 -> "M3"
        5 -> "P4"
        6 -> "TT"
        7 -> "P5"
        8 -> "m6"
        9 -> "M6"
        10 -> "m7"
        11 -> "M7"
        else -> "$semitonesAbs"
    }

    fun analyzeInvertibility(
        upperMidis: List<Int>,
        lowerMidis: List<Int>,
        interval: InvertibleInterval,
    ): InvertibleAnalysisResult {
        val len = minOf(upperMidis.size, lowerMidis.size).coerceAtMost(12)
        if (len == 0) {
            return InvertibleAnalysisResult(
                interval = interval,
                stepAudits = emptyList(),
                violationCount = 0,
                scorePercent = 0,
                isCleanlyInvertible = false,
                invertedChords = emptyList(),
                summary = "No voice notes provided.",
            )
        }

        val cleanU = upperMidis.take(len).map { it.coerceIn(48, 92) }
        val cleanL = lowerMidis.take(len).map { it.coerceIn(36, 84) }
        val audits = mutableListOf<InvertibleStepAudit>()
        val invertedChords = mutableListOf<List<Int>>()
        var violations = 0
        var prevInvSigned: Int? = null
        var prevUpper = 0
        var prevLowerInv = 0

        for (i in 0 until len) {
            val u = cleanU[i]
            val l = cleanL[i]
            val origSigned = abs(u - l)
            val newUpper = (l + interval.semitones).coerceIn(48, 96)
            val newLower = u
            val invSigned = newUpper - newLower
            invertedChords.add(listOf(newLower, newUpper).sorted())

            val invMod = ((invSigned % 12) + 12) % 12
            val reasons = mutableListOf<String>()

            if (invSigned < 0) {
                reasons.add("Voice crossing")
            }
            if (invMod == 5) {
                reasons.add("Unsupported 4th above bass")
            } else if (invMod in setOf(1, 2, 6, 10, 11)) {
                reasons.add("Inverted dissonance (${intervalShortName(abs(invSigned))})")
            }

            if (prevInvSigned != null) {
                val prevMod = ((prevInvSigned % 12) + 12) % 12
                val upperMoved = newUpper != prevLowerInv
                val lowerMoved = newLower != prevUpper
                if (upperMoved && lowerMoved && (invMod == 0 || invMod == 7) && invMod == prevMod) {
                    reasons.add("Parallel ${intervalShortName(abs(invSigned))} after inversion")
                }
            }

            prevInvSigned = invSigned
            prevUpper = newLower
            prevLowerInv = newUpper

            if (reasons.isNotEmpty()) {
                violations += 1
            }

            audits.add(
                InvertibleStepAudit(
                    stepIndex = i,
                    origIntervalLabel = intervalShortName(origSigned),
                    invIntervalLabel = intervalShortName(abs(invSigned)),
                    issueNote = reasons.firstOrNull(),
                ),
            )
        }

        val scorePct = (((len - violations) * 100) / len).coerceIn(0, 100)
        val clean = violations == 0
        val summary = if (clean) {
            "Clean double counterpoint at the ${interval.label}! Zero illegal inverted 4ths, 7ths, or parallels."
        } else {
            "$violations/$len beat(s) flagged under ${interval.label}: ${audits.firstOrNull { it.issueNote != null }?.issueNote ?: ""}."
        }

        return InvertibleAnalysisResult(
            interval = interval,
            stepAudits = audits,
            violationCount = violations,
            scorePercent = scorePct,
            isCleanlyInvertible = clean,
            invertedChords = invertedChords,
            summary = summary,
        )
    }

    fun exportMidi(score: CanonScore): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = score.playbackChords,
            bpm = 88,
            beatsPerChord = 1,
            trackName = "Canon ${score.preset.label} (${score.canonType.label})",
        )

    fun exportMusicXml(score: CanonScore): String =
        MusicXmlWriter.encodeProgressionToMusicXml(
            chords = score.playbackChords,
            title = "Canon: ${score.preset.label} - ${score.canonType.label}",
            bpm = 88,
        )
}
