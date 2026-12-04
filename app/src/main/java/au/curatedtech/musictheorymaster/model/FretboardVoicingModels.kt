package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class StringTuningSpec(
    val id: String,
    val label: String,
    val stringNamesLowToHigh: List<String>,
    val openMidisLowToHigh: List<Int>,
) {
    GuitarStandard("std6", "Tuning: EADGBE", listOf("E", "A", "D", "G", "B", "e"), listOf(40, 45, 50, 55, 59, 64)),
    GuitarDropD("drop_d", "Tuning: Drop D", listOf("D", "A", "D", "G", "B", "e"), listOf(38, 45, 50, 55, 59, 64)),
    GuitarDadgad("dadgad", "Tuning: DADGAD", listOf("D", "A", "D", "G", "A", "d"), listOf(38, 45, 50, 55, 57, 62)),
    GuitarOpenG("open_g", "Tuning: Open G", listOf("D", "G", "D", "G", "B", "d"), listOf(38, 43, 50, 55, 59, 62)),
    Bass4Standard("bass4", "Tuning: Bass EADG", listOf("E", "A", "D", "G"), listOf(28, 33, 38, 43)),
    UkuleleGcea("uke4", "Tuning: Uke GCEA", listOf("g", "C", "E", "A"), listOf(67, 60, 64, 69)),
}

enum class VoicingStyle(
    val id: String,
    val label: String,
    val description: String,
) {
    CagedTriad("caged", "CAGED Grip", "Full chord grip prioritizing natural open or barre fingering across the neck."),
    Drop2Jazz("drop2", "Drop-2", "Four-string close jazz block chord dropping the 2nd highest note down an octave."),
    ShellVoicing("shell", "Shell 3-7", "Clean 3-string guide-tone shell isolating root, 3rd, and 7th/5th."),
    OpenModal("open_modal", "Open/Drone", "Lets unfretted open strings resonate freely around core chord tones."),
}

enum class VoicingChordQuality(
    val id: String,
    val label: String,
    val suffix: String,
    val intervals: List<Int>,
) {
    Maj("maj", "Chord: Maj", "", listOf(0, 4, 7)),
    Min("min", "Chord: Min", "m", listOf(0, 3, 7)),
    Dom7("dom7", "Chord: 7", "7", listOf(0, 4, 7, 10)),
    Maj7("maj7", "Chord: Maj7", "maj7", listOf(0, 4, 7, 11)),
    Min7("min7", "Chord: m7", "m7", listOf(0, 3, 7, 10)),
    Sus2("sus2", "Chord: sus2", "sus2", listOf(0, 2, 7)),
}

data class SolvedFretboardVoicing(
    val chordSymbol: String,
    val tuning: StringTuningSpec,
    val style: VoicingStyle,
    val fretsLowToHigh: List<Int?>,
    val minDisplayedFret: Int,
    val fretSpan: Int,
    val ergonomicsLabel: String,
    val soundingMidis: List<Int>,
    val asciiTab: String,
)

object FretboardVoicingEngine {

    const val MAX_FRET = 15
    private val noteNames = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

    val rootOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "D" to 2,
        "E" to 4,
        "F" to 5,
        "G" to 7,
        "A" to 9,
    )

    fun solveVoicing(
        tuning: StringTuningSpec,
        rootPc: Int,
        quality: VoicingChordQuality,
        style: VoicingStyle,
        positionBand: Int = 0,
    ): SolvedFretboardVoicing {
        val cleanRoot = ((rootPc % 12) + 12) % 12
        val targetPcs = quality.intervals.map { (cleanRoot + it) % 12 }.toSet()
        val safeBand = positionBand.coerceIn(0, 2)
        val bandStart = when (safeBand) {
            0 -> 0
            1 -> 4
            else -> 7
        }
        val bandEnd = (bandStart + 4).coerceAtMost(MAX_FRET)

        val stringCount = tuning.openMidisLowToHigh.size
        val activeMask: Set<Int> = when {
            stringCount == 4 && style == VoicingStyle.ShellVoicing -> setOf(0, 1, 2)
            stringCount == 6 && style == VoicingStyle.Drop2Jazz -> setOf(2, 3, 4, 5)
            stringCount == 6 && style == VoicingStyle.ShellVoicing -> setOf(0, 2, 3)
            else -> (0 until stringCount).toSet()
        }

        val frets = MutableList<Int?>(stringCount) { null }
        val sortedActive = activeMask.sorted()
        var lowestAssignedRootIdx: Int? = null

        // First assign bass string (lowest active string prefers root if reachable in band)
        val bassIdx = sortedActive.firstOrNull() ?: 0
        val bassCandidates = candidateFretsForString(
            openMidi = tuning.openMidisLowToHigh[bassIdx],
            allowedPcs = setOf(cleanRoot),
            bandStart = bandStart,
            bandEnd = bandEnd,
            allowOpen = style != VoicingStyle.Drop2Jazz,
        )
        if (bassCandidates.isNotEmpty()) {
            frets[bassIdx] = bassCandidates.first()
            lowestAssignedRootIdx = bassIdx
        }

        var currentFrettedMin: Int? = frets.filterNotNull().filter { it > 0 }.minOrNull()
        var currentFrettedMax: Int? = frets.filterNotNull().filter { it > 0 }.maxOrNull()

        // Assign remaining active strings targeting distinct chord factors first inside span <= 4
        val coveredPcs = mutableSetOf<Int>()
        if (lowestAssignedRootIdx != null) coveredPcs.add(cleanRoot)

        for (sIdx in sortedActive) {
            if (frets[sIdx] != null) continue
            val openMidi = tuning.openMidisLowToHigh[sIdx]
            val missingPcs = targetPcs - coveredPcs
            val preferred = if (missingPcs.isNotEmpty()) missingPcs else targetPcs

            val allCandidates = candidateFretsForString(
                openMidi = openMidi,
                allowedPcs = targetPcs,
                bandStart = bandStart,
                bandEnd = bandEnd,
                allowOpen = style == VoicingStyle.OpenModal || safeBand == 0,
            ).sortedBy { f ->
                val pc = (openMidi + f) % 12
                val uncoversPenalty = if (pc in preferred) 0 else 20
                val distPenalty = currentFrettedMin?.let { m -> if (f == 0) 1 else abs(f - m) } ?: f
                uncoversPenalty + distPenalty
            }

            val chosen = allCandidates.firstOrNull { cand ->
                if (cand == 0) true
                else {
                    val nextMin = minOf(currentFrettedMin ?: cand, cand)
                    val nextMax = maxOf(currentFrettedMax ?: cand, cand)
                    (nextMax - nextMin) <= 4
                }
            }
            if (chosen != null) {
                frets[sIdx] = chosen
                coveredPcs.add((openMidi + chosen) % 12)
                if (chosen > 0) {
                    currentFrettedMin = minOf(currentFrettedMin ?: chosen, chosen)
                    currentFrettedMax = maxOf(currentFrettedMax ?: chosen, chosen)
                }
            }
        }

        // Guarantee minimum playable notes if heavily muted
        val sounding = buildList {
            for (i in 0 until stringCount) {
                val f = frets[i]
                if (f != null) add((tuning.openMidisLowToHigh[i] + f).coerceIn(24, 96))
            }
        }.ifEmpty {
            listOf(tuning.openMidisLowToHigh.first(), tuning.openMidisLowToHigh.last())
        }

        val fretted = frets.filterNotNull().filter { it > 0 }
        val span = if (fretted.isEmpty()) 0 else (fretted.max() - fretted.min()).coerceAtLeast(0)
        val minDisplay = if (fretted.isEmpty() || fretted.max() <= 4) 1 else fretted.min()
        val ergLabel = when {
            span <= 2 -> "Relaxed ($span-fret span)"
            span <= 4 -> "Playable ($span-fret span)"
            else -> "Wide ($span-fret span)"
        }

        val tab = buildAsciiTab(tuning.stringNamesLowToHigh, frets)
        val symbol = "${noteNames[cleanRoot]}${quality.suffix}"

        return SolvedFretboardVoicing(
            chordSymbol = symbol,
            tuning = tuning,
            style = style,
            fretsLowToHigh = frets,
            minDisplayedFret = minDisplay,
            fretSpan = span,
            ergonomicsLabel = ergLabel,
            soundingMidis = sounding,
            asciiTab = tab,
        )
    }

    private fun candidateFretsForString(
        openMidi: Int,
        allowedPcs: Set<Int>,
        bandStart: Int,
        bandEnd: Int,
        allowOpen: Boolean,
    ): List<Int> {
        val out = mutableListOf<Int>()
        if (allowOpen && ((openMidi % 12) in allowedPcs)) {
            out.add(0)
        }
        val lo = bandStart.coerceAtLeast(1)
        val hi = bandEnd.coerceIn(lo, MAX_FRET)
        for (f in lo..hi) {
            if ((openMidi + f) % 12 in allowedPcs) {
                out.add(f)
            }
        }
        return out
    }

    private fun buildAsciiTab(
        stringNamesLowToHigh: List<String>,
        fretsLowToHigh: List<Int?>,
    ): String {
        val sb = StringBuilder()
        // Tab draws highest string on top down to lowest string at bottom
        for (i in stringNamesLowToHigh.indices.reversed()) {
            val sName = stringNamesLowToHigh[i].padEnd(2, ' ')
            val fToken = fretsLowToHigh[i]?.toString()?.padStart(2, '-') ?: "-x"
            sb.append(sName).append("|-").append(fToken).append("---|\n")
        }
        return sb.toString().trimEnd('\n')
    }

    fun exportMidi(voicing: SolvedFretboardVoicing): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(voicing.soundingMidis),
            bpm = 84,
            beatsPerChord = 4,
            trackName = "${voicing.chordSymbol} (${voicing.tuning.label})",
        )
}
