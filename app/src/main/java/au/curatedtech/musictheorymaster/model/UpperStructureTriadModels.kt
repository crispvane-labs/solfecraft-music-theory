package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class UstTriadInversion(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    RootPos("ust_inv_root", "Root Position", "Root"),
    FirstInv("ust_inv_1st", "1st Inversion", "1st Inv"),
    SecondInv("ust_inv_2nd", "2nd Inversion", "2nd Inv"),
}

enum class UstDominantPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val rootOffsetSt: Int,
    val isMinorTriad: Boolean,
    val tensionFormula: String,
    val parentScale: String,
    val filmUseCase: String,
) {
    UstII(
        id = "ust_dom_ii",
        label = "UST II (Major on 2nd)",
        shortLabel = "UST II",
        rootOffsetSt = 2,
        isMinorTriad = false,
        tensionFormula = "9 • ♯11 • 13",
        parentScale = "Lydian Dominant (Mel. Minor IV)",
        filmUseCase = "Soaring John Williams / jazz-fusion Mixolydian ♯11 lift resolving cleanly to Imaj9.",
    ),
    UstFlatIII(
        id = "ust_dom_biii",
        label = "UST ♭III (Major on ♭3)",
        shortLabel = "UST ♭III",
        rootOffsetSt = 3,
        isMinorTriad = false,
        tensionFormula = "♯9 • 5 • ♭7",
        parentScale = "Half-Whole Diminished",
        filmUseCase = "Punchy big-band blues/dominant bite highlighting bright ♯9 against LH 3rd.",
    ),
    UstMinorFlatIII(
        id = "ust_dom_mbiii",
        label = "UST ♭iiim (Minor on ♭3)",
        shortLabel = "UST ♭iiim",
        rootOffsetSt = 3,
        isMinorTriad = true,
        tensionFormula = "♯9 • ♯11/♭5 • ♭7",
        parentScale = "Altered (Super-Locrian)",
        filmUseCase = "Smoky minor-inflected noir turnaround dominant leaning hard into V7alt resolution.",
    ),
    UstSharpIV(
        id = "ust_dom_siv",
        label = "UST ♯IV (Major on ♯4)",
        shortLabel = "UST ♯IV",
        rootOffsetSt = 6,
        isMinorTriad = false,
        tensionFormula = "♯11 • ♭7 • ♭9",
        parentScale = "Half-Whole Diminished",
        filmUseCase = "Electric tritone-bi-tonal suspense chord (Herrmann / modern jazz comping).",
    ),
    UstFlatVI(
        id = "ust_dom_bvi",
        label = "UST ♭VI (Major on ♭6)",
        shortLabel = "UST ♭VI",
        rootOffsetSt = 8,
        isMinorTriad = false,
        tensionFormula = "♭13 • R • ♯9",
        parentScale = "Altered Dominant (7alt)",
        filmUseCase = "Expressive Gospel & Bill Evans altered V7 resolving downward to Minor or Major I.",
    ),
    UstVI(
        id = "ust_dom_vi",
        label = "UST VI (Major on 6th)",
        shortLabel = "UST VI",
        rootOffsetSt = 9,
        isMinorTriad = false,
        tensionFormula = "13 • ♭9 • 3",
        parentScale = "Half-Whole Diminished",
        filmUseCase = "Warm 13♭9 classical-jazz dominant glow (natural 13 on top with pungent ♭9 inner rub).",
    ),
}

data class UstVoicingResult(
    val keyRootPc: Int,
    val dominantLabel: String,
    val upperTriadSymbol: String,
    val slashSymbol: String,
    val preset: UstDominantPreset,
    val inversion: UstTriadInversion,
    val lhShellMidis: List<Int>,
    val lhShellLabels: List<String>,
    val rhTriadMidis: List<Int>,
    val rhTriadLabels: List<String>,
    val combinedMidis: List<Int>,
    val resolutionMidis: List<Int>,
    val resolutionLabel: String,
)

data class UstQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Upper-Structure Triad (UST) jazz & film arranging engine.
 * Pairs Left-Hand `3rd + ♭7` tritone guide-tone shells (`MIDI 46..64`) with
 * inverted Right-Hand Upper-Structure triads (`MIDI 62..84`).
 */
object UpperStructureTriadEngine {

    const val MIN_LH_MIDI = 46
    const val MAX_LH_MIDI = 64
    const val MIN_RH_MIDI = 62
    const val MAX_RH_MIDI = 84

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val keyOptions: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "F" to 5,
        "B♭" to 10,
        "E♭" to 3,
        "G" to 7,
        "D" to 2,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun pitchName(pc: Int, preferFlats: Boolean = false): String {
        val clean = normalizePc(pc)
        return if (preferFlats) flatNames[clean] else sharpNames[clean]
    }

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        return "${pitchName(safe % 12, preferFlats)}$oct"
    }

    fun buildVoicing(
        dominantRootPc: Int,
        preset: UstDominantPreset,
        inversion: UstTriadInversion,
    ): UstVoicingResult {
        val cleanRoot = normalizePc(dominantRootPc)
        val preferFlats = cleanRoot in setOf(0, 3, 5, 10) || preset in setOf(UstDominantPreset.UstFlatIII, UstDominantPreset.UstMinorFlatIII, UstDominantPreset.UstFlatVI)
        val domName = "${pitchName(cleanRoot, preferFlats)}7"

        // Left Hand: rootless or root+tritone shell around F3..E4 (MIDI 46..64)
        val lhRootMidi = (48 + cleanRoot).let { if (it > 55) it - 12 else it }.coerceIn(MIN_LH_MIDI, MAX_LH_MIDI - 10)
        val thirdMidi = (lhRootMidi + 4).coerceIn(MIN_LH_MIDI, MAX_LH_MIDI)
        val seventhMidi = (lhRootMidi + 10).coerceIn(MIN_LH_MIDI, MAX_LH_MIDI)
        val lhMidis = listOf(lhRootMidi, thirdMidi, seventhMidi).distinct().sorted()

        // Right Hand Upper-Structure Triad
        val upperRootPc = normalizePc(cleanRoot + preset.rootOffsetSt)
        val upperTriadSymbol = "${pitchName(upperRootPc, preferFlats)}${if (preset.isMinorTriad) "m" else ""}"
        val thirdIv = if (preset.isMinorTriad) 3 else 4
        val rawOffsets = listOf(0, thirdIv, 7)

        val rhOrderedOffsets = when (inversion) {
            UstTriadInversion.RootPos -> rawOffsets
            UstTriadInversion.FirstInv -> listOf(rawOffsets[1], rawOffsets[2], rawOffsets[0] + 12)
            UstTriadInversion.SecondInv -> listOf(rawOffsets[2], rawOffsets[0] + 12, rawOffsets[1] + 12)
        }

        var anchorMidi = 60 + upperRootPc
        if (anchorMidi < MIN_RH_MIDI) anchorMidi += 12
        var rhMidis = rhOrderedOffsets.map { anchorMidi + it }
        while ((rhMidis.maxOrNull() ?: 84) > MAX_RH_MIDI) {
            rhMidis = rhMidis.map { it - 12 }
        }
        while ((rhMidis.minOrNull() ?: 62) < MIN_RH_MIDI) {
            rhMidis = rhMidis.map { it + 12 }
        }
        val safeRh = rhMidis.map { it.coerceIn(MIN_RH_MIDI, MAX_RH_MIDI) }

        // Tonic I resolution target (dominant resolves up +P4 / down P5)
        val tonicPc = normalizePc(cleanRoot + 5)
        val tonicPreferFlats = tonicPc in setOf(1, 3, 5, 8, 10)
        val resRoot = (48 + tonicPc).let { if (it > 55) it - 12 else it }.coerceIn(MIN_LH_MIDI, MAX_LH_MIDI)
        val isMinorRes = preset == UstDominantPreset.UstMinorFlatIII || preset == UstDominantPreset.UstFlatVI
        val resChords = if (isMinorRes) {
            listOf(resRoot, resRoot + 7, resRoot + 10, resRoot + 15, resRoot + 19)
        } else {
            listOf(resRoot, resRoot + 4, resRoot + 11, resRoot + 14, resRoot + 19)
        }.map { it.coerceIn(MIN_LH_MIDI, MAX_RH_MIDI) }.distinct().sorted()
        val resSymbol = "${pitchName(tonicPc, tonicPreferFlats)}${if (isMinorRes) "m9" else "maj9"}"

        return UstVoicingResult(
            keyRootPc = cleanRoot,
            dominantLabel = domName,
            upperTriadSymbol = upperTriadSymbol,
            slashSymbol = "$upperTriadSymbol / $domName",
            preset = preset,
            inversion = inversion,
            lhShellMidis = lhMidis,
            lhShellLabels = lhMidis.map { noteLabel(it, preferFlats) },
            rhTriadMidis = safeRh,
            rhTriadLabels = safeRh.map { noteLabel(it, preferFlats) },
            combinedMidis = (lhMidis + safeRh).distinct().sorted(),
            resolutionMidis = resChords,
            resolutionLabel = resSymbol,
        )
    }

    fun toAuditionSequence(
        voicing: UstVoicingResult,
        splitFirst: Boolean,
    ): List<List<Int>> = if (splitFirst) {
        listOf(
            voicing.lhShellMidis,
            voicing.rhTriadMidis,
            voicing.combinedMidis,
            voicing.resolutionMidis,
        )
    } else {
        listOf(
            voicing.combinedMidis,
            voicing.resolutionMidis,
        )
    }

    fun exportMidi(voicing: UstVoicingResult): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = toAuditionSequence(voicing, splitFirst = true),
            bpm = 84,
            beatsPerChord = 2,
            trackName = "UST ${voicing.slashSymbol}",
        )

    fun exportMusicXml(voicing: UstVoicingResult): String {
        val preferFlats = voicing.keyRootPc in setOf(0, 3, 5, 10)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = toAuditionSequence(voicing, splitFirst = false),
            title = "Upper Structure (${voicing.slashSymbol} -> ${voicing.resolutionLabel})",
            bpm = 84,
            preferFlats = preferFlats,
        )
    }

    val quizQuestions: List<UstQuizQuestion> = listOf(
        UstQuizQuestion(
            prompt = "Playing a D major triad (D–F♯–A) over a C7 left-hand tritone shell (E–B♭) yields which classic jazz Upper Structure?",
            options = listOf(
                "UST II (C13♯11 Lydian Dominant, yielding 9, ♯11, and 13 cleanly above the shell)",
                "UST ♭VI (C7♭13 altered minor)",
                "UST ♯IV (Petrushka ♭9 clash)",
                "Plain C major triad with zero extensions",
            ),
            correctIndex = 0,
            explanation = "D = 9th, F♯ = ♯11, A = 13th above C! Stacking a major triad built a whole step above the dominant root delivers a bright Lydian Dominant C13♯11 color.",
        ),
        UstQuizQuestion(
            prompt = "Why does stacking an A♭ major triad (A♭–C–E♭) over C7 create the signature Gospel / jazz V7alt sound (UST ♭VI)?",
            options = listOf(
                "The triad supplies ♭13 (A♭), Root (C), and ♯9 (E♭/D♯) directly above C7's E–B♭ guide tones",
                "It turns C7 into a major-7th tonic chord",
                "It eliminates the tritone inside the dominant",
                "A♭ major triad has only natural 9 and 13",
            ),
            correctIndex = 0,
            explanation = "Over C7's 3rd (E) and ♭7 (B♭), A♭ (♭13), C (R), and E♭ (♯9) cover the core Altered Dominant extensions without doubling E against ♭9!",
        ),
        UstQuizQuestion(
            prompt = "Which chord scale naturally hosts UST ♯IV (e.g., F♯ major triad over C7: F♯–A♯–C♯)?",
            options = listOf(
                "Half-Whole Diminished (providing ♯11, ♭7, and ♭9 from the tritone triad)",
                "Major Ionian scale",
                "Natural Aeolian minor scale",
                "Minor Pentatonic scale",
            ),
            correctIndex = 0,
            explanation = "F♯ (♯11), A♯/B♭ (♭7), and C♯/D♭ (♭9) sit right inside C Half-Whole Diminished—creating Stravinsky's famous 'Petrushka chord' shimmer over C7.",
        ),
        UstQuizQuestion(
            prompt = "What role do the Left-Hand notes E and B♭ serve underneath a C7 Upper-Structure Triad?",
            options = listOf(
                "They form the essential 3rd–♭7 tritone guide-tone shell defining dominant function",
                "They always represent minor-9th melodic pickups",
                "They replace the tonic resolution chord completely",
                "They silence the upper triad's 5th",
            ),
            correctIndex = 0,
            explanation = "Keeping the tritone shell clean in the middle-low register lets the right hand freely voice dense upper extensions without mud.",
        ),
        UstQuizQuestion(
            prompt = "In UST VI (A major triad A–C♯–E over C7), which upper chord tone creates the poignant ♭9 tension?",
            options = listOf(
                "C♯ (enharmonic D♭ = ♭9 over C), balanced against warm 13 (A) and natural 3rd (E)",
                "A (the 13th)",
                "E (the natural 3rd)",
                "G (the 5th)",
            ),
            correctIndex = 0,
            explanation = "UST VI combines A (13), D♭ (♭9), and E (3rd)—creating the rich 13♭9 dominant voicing ubiquitous in classical cadenzas and film scores.",
        ),
        UstQuizQuestion(
            prompt = "How does changing the Right-Hand UST triad between Root, 1st, and 2nd inversion affect film and big-band orchestration?",
            options = listOf(
                "It controls which extension tension sits as the gleaming top lead melody note while preserving chord identity",
                "It changes the root of the chord completely",
                "It forces the harmony to lose its tritone shell",
                "Inversions are not allowed above dominant shells",
            ),
            correctIndex = 0,
            explanation = "Lead trumpets or upper strings lock onto the highest sounding voice of the UST—inverting the triad seamlessly harmonizes melodies with 9, ♯11, or 13 on top!",
        ),
    )
}
