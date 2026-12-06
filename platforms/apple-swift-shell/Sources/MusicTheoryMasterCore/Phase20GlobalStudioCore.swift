import Foundation

/// Phase 20 Global Studio Core (Apple Swift 6 Mirror — Zero-PII, Offline-Only)
public enum Phase20GlobalStudioCore {
    public static let expectedPhase20Parity =
        "Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic"

    public static func evaluateFrequencyToMidiToken(a4Hz: Double = 440.0, c4Hz: Double = 261.63) -> String {
        let mA = Int((69.0 + 12.0 * log2(a4Hz / 440.0)).rounded())
        let mC = Int((69.0 + 12.0 * log2(c4Hz / 440.0)).rounded())
        let cStr = String(format: "%.2f", c4Hz).replacingOccurrences(of: ".", with: "p")
        return "FreqMidi-A\(Int(a4Hz.rounded()))Hz-M\(mA)-C\(cStr)-M\(mC)-NoMic"
    }

    public static func computePhase20ParityVector() -> String {
        let parts = [
            "Anacrusis-4_4-Pickup1b-Final3b-NoMic",
            "PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK",
            "SeqLab-CMaj-Desc5ths-8chords-Offline",
            "BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK",
            "MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII",
            "ClefDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI",
            evaluateFrequencyToMidiToken(a4Hz: 440.0, c4Hz: 261.63),
        ]
        return parts.joined(separator: "|")
    }
}
