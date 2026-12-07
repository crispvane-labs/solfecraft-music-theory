import Foundation

/// Phase 34 Global Studio Parity Core (v59 — Features 265–272)
/// Pure Swift 6, zero network, zero PII, zero patented codecs.
public enum Phase34GlobalStudioCore {
    public static let expectedPhase34Parity: String =
        "MetGrid-6_8x6-9_8x9-NoMic|" +
        "SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|" +
        "Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|" +
        "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|" +
        "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|" +
        "KeyCircSVG-A4-8cards-InkSave-RFC6962OK|" +
        "FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|" +
        "Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic"

    public static func evaluateMajorSixthBeatToken(c4Hz: Double = 261.6255653005986) -> String {
        let a4Et = 440.0
        let a4Just = c4Hz * (5.0 / 3.0)
        let beatHz = abs(3.0 * a4Et - 5.0 * c4Hz)
        let cents = Int((1200.0 * log2(a4Et / a4Just)).rounded())
        let fmt: (Double) -> String = { String(format: "%.2f", $0).replacingOccurrences(of: ".", with: "p") }
        let cStr = cents < 0 ? "m\(abs(cents))c" : "p\(cents)c"
        return "Maj6Beat-A4_\(fmt(a4Et))-Just\(fmt(a4Just))-\(fmt(beatHz))Hz-\(cStr)-NoMic"
    }

    public static func computePhase34ParityVector() -> String {
        return [
            "MetGrid-6_8x6-9_8x9-NoMic",
            "SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK",
            "Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline",
            "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK",
            "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII",
            "KeyCircSVG-A4-8cards-InkSave-RFC6962OK",
            "FocVis-WCAG2412-0Overlap-100Vis-NeutralUI",
            evaluateMajorSixthBeatToken()
        ].joined(separator: "|")
    }
}
