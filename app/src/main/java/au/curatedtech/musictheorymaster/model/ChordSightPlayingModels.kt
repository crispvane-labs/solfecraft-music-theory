package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

enum class ChordPlayDifficulty(
    val label: String,
    val shortLabel: String,
    val requireInversion: Boolean,
) {
    RootTriads("Root Triads", "Root Triads", requireInversion = false),
    TriadInversions("Triad Inversions", "Inversions", requireInversion = true),
    SeventhChords("7th Chords", "7th Chords", requireInversion = false),
}

data class ChordSightPrompt(
    val id: String,
    val symbol: String,
    val inversionLabel: String,
    val targetMidis: List<Int>,
    val hintNoteNames: String,
)

data class ChordPlayEvaluation(
    val complete: Boolean,
    val matched: Boolean,
    val bassMatchesInversion: Boolean,
    val feedback: String,
)

object ChordSightPlayingEngine {

    const val MAX_CAPTURED_VOICES = 8
    const val MAX_ELAPSED_MS = 60_000L

    private val rootTriadPrompts = listOf(
        ChordSightPrompt("cs_c_maj", "C Major", "Root Position", listOf(60, 64, 67), "C4 – E4 – G4"),
        ChordSightPrompt("cs_d_min", "Dm", "Root Position", listOf(62, 65, 69), "D4 – F4 – A4"),
        ChordSightPrompt("cs_e_min", "Em", "Root Position", listOf(64, 67, 71), "E4 – G4 – B4"),
        ChordSightPrompt("cs_f_maj", "F Major", "Root Position", listOf(65, 69, 72), "F4 – A4 – C5"),
        ChordSightPrompt("cs_g_maj", "G Major", "Root Position", listOf(67, 71, 74), "G4 – B4 – D5"),
        ChordSightPrompt("cs_a_min", "Am", "Root Position", listOf(69, 72, 76), "A4 – C5 – E5"),
    )

    private val inversionPrompts = listOf(
        ChordSightPrompt("cs_c_e", "C/E", "1st Inversion (3rd in Bass)", listOf(64, 67, 72), "E4 – G4 – C5"),
        ChordSightPrompt("cs_c_g", "C/G", "2nd Inversion (5th in Bass)", listOf(67, 72, 76), "G4 – C5 – E5"),
        ChordSightPrompt("cs_f_c", "F/C", "2nd Inversion (5th in Bass)", listOf(60, 65, 69), "C4 – F4 – A4"),
        ChordSightPrompt("cs_g_d", "G/D", "2nd Inversion (5th in Bass)", listOf(62, 67, 71), "D4 – G4 – B4"),
        ChordSightPrompt("cs_am_c", "Am/C", "1st Inversion (3rd in Bass)", listOf(60, 64, 69), "C4 – E4 – A4"),
        ChordSightPrompt("cs_dm_f", "Dm/F", "1st Inversion (3rd in Bass)", listOf(65, 69, 74), "F4 – A4 – D5"),
    )

    private val seventhPrompts = listOf(
        ChordSightPrompt("cs_cmaj7", "Cmaj7", "Major 7th (Root)", listOf(60, 64, 67, 71), "C4 – E4 – G4 – B4"),
        ChordSightPrompt("cs_dm7", "Dm7", "Minor 7th (Root)", listOf(62, 65, 69, 72), "D4 – F4 – A4 – C5"),
        ChordSightPrompt("cs_d7", "D7", "Dominant 7th (Root)", listOf(62, 66, 69, 72), "D4 – F♯4 – A4 – C5"),
        ChordSightPrompt("cs_em7", "Em7", "Minor 7th (Root)", listOf(64, 67, 71, 74), "E4 – G4 – B4 – D5"),
        ChordSightPrompt("cs_e7", "E7", "Dominant 7th (Root)", listOf(64, 68, 71, 74), "E4 – G♯4 – B4 – D5"),
        ChordSightPrompt("cs_fmaj7", "Fmaj7", "Major 7th (Root)", listOf(65, 69, 72, 76), "F4 – A4 – C5 – E5"),
    )

    fun promptsFor(difficulty: ChordPlayDifficulty): List<ChordSightPrompt> = when (difficulty) {
        ChordPlayDifficulty.RootTriads -> rootTriadPrompts
        ChordPlayDifficulty.TriadInversions -> inversionPrompts
        ChordPlayDifficulty.SeventhChords -> seventhPrompts
    }

    fun addCapturedMidi(
        current: List<Int>,
        rawMidi: Int,
    ): List<Int> {
        val safeMidi = rawMidi.coerceIn(21, 108)
        if (safeMidi in current) return current
        if (current.size >= MAX_CAPTURED_VOICES) return current
        return (current + safeMidi).sorted()
    }

    fun toggleCapturedMidi(
        current: List<Int>,
        rawMidi: Int,
    ): List<Int> {
        val safeMidi = rawMidi.coerceIn(21, 108)
        return if (safeMidi in current) {
            current.filterNot { it == safeMidi }
        } else {
            addCapturedMidi(current, safeMidi)
        }
    }

    fun evaluateCapture(
        prompt: ChordSightPrompt,
        capturedMidis: List<Int>,
        requireInversion: Boolean,
    ): ChordPlayEvaluation {
        val cleanCaptured = capturedMidis.map { it.coerceIn(21, 108) }.distinct().take(MAX_CAPTURED_VOICES)
        if (cleanCaptured.size < prompt.targetMidis.size) {
            return ChordPlayEvaluation(
                complete = false,
                matched = false,
                bassMatchesInversion = false,
                feedback = "Captured ${cleanCaptured.size}/${prompt.targetMidis.size} notes for ${prompt.symbol}.",
            )
        }
        val targetPcs = prompt.targetMidis.map { ((it % 12) + 12) % 12 }.toSet()
        val capturedPcs = cleanCaptured.map { ((it % 12) + 12) % 12 }.toSet()
        val expectedBassPc = ((prompt.targetMidis.min() % 12) + 12) % 12
        val actualBassPc = cleanCaptured.minOrNull()?.let { ((it % 12) + 12) % 12 }
        val bassOk = !requireInversion || (actualBassPc == expectedBassPc)
        val pcMatch = targetPcs == capturedPcs

        val matched = pcMatch && bassOk
        val feedback = when {
            matched -> "Clean chord capture! ${prompt.symbol} (${prompt.inversionLabel}) verified (+15 XP)."
            pcMatch && !bassOk -> "Right pitches, wrong bass note! Check lowest inversion bass (${prompt.inversionLabel})."
            else -> "Expected ${prompt.hintNoteNames} for ${prompt.symbol}. Clear keys and try again."
        }
        return ChordPlayEvaluation(
            complete = true,
            matched = matched,
            bassMatchesInversion = bassOk,
            feedback = feedback,
        )
    }

    fun rollingAccuracyPercent(hits: Int, attempts: Int): Int {
        if (attempts <= 0) return 0
        return ((hits.coerceAtLeast(0).toDouble() / attempts.coerceAtLeast(1).toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun clampedElapsedMs(rawDeltaMs: Long): Long = rawDeltaMs.coerceIn(0L, MAX_ELAPSED_MS)
}
