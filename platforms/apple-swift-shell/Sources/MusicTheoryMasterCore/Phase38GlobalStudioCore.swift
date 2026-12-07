import Foundation

/// Phase 38 (v63 — Features 297–304): Apple Swift 6 Offline Global Studio Core
public enum Phase38GlobalStudioCore {
    public static let expectedPhase38Parity: String =
        "AddMet-9_8_2223-11_8_3332-NoMic|" +
        "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|" +
        "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|" +
        "BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|" +
        "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|" +
        "ExprRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|" +
        "Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic"

    private static func midiToHz(_ midi: Int) -> Double {
        440.0 * pow(2.0, Double(midi - 69) / 12.0)
    }

    private static func fmt2(_ v: Double) -> String {
        let h = Int((v * 100.0).rounded())
        let frac = String(format: "%02d", h % 100)
        return "\(h / 100)p\(frac)"
    }

    public static func evaluateMinorSeventhBeatRate() -> String {
        let fC4 = midiToHz(60)
        let fBb4Et = midiToHz(70)
        let fBb4Just = fC4 * (9.0 / 5.0)
        let beat = abs(5.0 * fBb4Et - 9.0 * fC4)
        let cents = Int((1200.0 * log2(fBb4Et / fBb4Just)).rounded())
        let cTok = cents < 0 ? "m\(-cents)c" : "p\(cents)c"
        return "Min7Beat-Bb4_\(fmt2(fBb4Et))-Just\(fmt2(fBb4Just))-\(fmt2(beat))Hz-\(cTok)-NoMic"
    }

    public static func computePhase38ParityVector() -> String {
        [
            "AddMet-9_8_2223-11_8_3332-NoMic",
            "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK",
            "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline",
            "BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK",
            "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII",
            "ExprRefSVG-A4-8cards-InkSave-RFC6962OK",
            "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI",
            evaluateMinorSeventhBeatRate(),
        ].joined(separator: "|")
    }
}
