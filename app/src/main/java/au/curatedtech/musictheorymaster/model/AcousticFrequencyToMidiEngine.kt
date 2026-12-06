package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Feature 160: Zero-Mic Acoustic Frequency-to-MIDI Note Converter (69 + 12 * log2(f / 440)).
 * Converts any frequency (55..2000 Hz) to its exact MIDI note number and pitch name with pure
 * math and zero microphone access. Also defines the canonical Phase 20 6-runtime parity vector.
 */
data class FrequencyToMidiCalculation(
    val frequencyHz: Double,
    val midiNote: Int,
    val pitchName: String,
    val parityToken: String
)

object AcousticFrequencyToMidiEngine {
    private val NOTE_NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    const val EXPECTED_PHASE20_PARITY: String =
        "Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic"

    fun frequencyToMidi(frequencyHz: Double): Int {
        val safeF = frequencyHz.coerceIn(55.0, 2000.0)
        return (69.0 + 12.0 * (ln(safeF / 440.0) / ln(2.0))).roundToInt()
    }

    fun midiToPitchName(midi: Int): String {
        val pc = ((midi % 12) + 12) % 12
        val octave = (midi / 12) - 1
        return "${NOTE_NAMES[pc]}$octave"
    }

    fun convertReferencePair(a4Hz: Double = 440.0, c4Hz: Double = 261.63): FrequencyToMidiCalculation {
        val mA = frequencyToMidi(a4Hz)
        val mC = frequencyToMidi(c4Hz)
        val cStr = String.format(Locale.US, "%.2f", c4Hz).replace('.', 'p')
        val token = "FreqMidi-A${a4Hz.roundToInt()}Hz-M$mA-C$cStr-M$mC-NoMic"
        return FrequencyToMidiCalculation(
            frequencyHz = a4Hz,
            midiNote = mA,
            pitchName = midiToPitchName(mA),
            parityToken = token
        )
    }

    fun computePhase20ParityVector(): String {
        val f153 = AnacrusisPickupTrainerEngine.buildFourFourPickupLab().parityToken
        val f154 = PlaylistSequenceHygieneEngine.evaluatePlaylist("Education", 8, 3, true).parityToken
        val f155 = HarmonicSequenceLabEngine.buildCMajorDescendingFifths().parityToken
        val f156 = BlogBlockquoteCitationVerifierEngine.buildAndAuditBlockquote().parityToken
        val f157 = FreeTierHandoutAttributionEngine.verifyHandout().parityToken
        val f158 = PrintableClefLandmarkDeckEngine.buildClefDeckSheet().parityToken
        val f159 = RedundantEntrySessionGuardEngine.evaluateSessionPolicy(true, 0, true).parityToken
        val f160 = convertReferencePair(440.0, 261.63).parityToken
        return listOf(f153, f154, f155, f156, f157, f158, f159, f160).joinToString("|")
    }
}
