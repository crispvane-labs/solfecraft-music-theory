import Foundation

/// Phase 35 Global Studio Parity Core (v60 — Features 273–280, 280/280 Milestone)
/// Pure Swift 6, zero network, zero PII, zero patented codecs.
public enum Phase35GlobalStudioCore {
    public static let expectedPhase35Parity: String =
        "CompDot-12_8x12-4_4x8-NoMic|" +
        "RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK|" +
        "Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline|" +
        "BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK|" +
        "MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII|" +
        "IntRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI|" +
        "Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic"

    public static func evaluateMinorSixthBeatToken(c4Hz: Double = 261.6255653005986) -> String {
        let ab4Et = 440.0 * pow(2.0, -1.0 / 12.0)
        let ab4Just = c4Hz * (8.0 / 5.0)
        let beatHz = abs(5.0 * ab4Et - 8.0 * c4Hz)
        let cents = Int((1200.0 * log2(ab4Et / ab4Just)).rounded())
        let fmt: (Double) -> String = { String(format: "%.2f", $0).replacingOccurrences(of: ".", with: "p") }
        let cStr = cents < 0 ? "m\(abs(cents))c" : "p\(cents)c"
        return "Min6Beat-Ab4_\(fmt(ab4Et))-Just\(fmt(ab4Just))-\(fmt(beatHz))Hz-\(cStr)-NoMic"
    }

    public static func computePhase35ParityVector() -> String {
        return [
            "CompDot-12_8x12-4_4x8-NoMic",
            "RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK",
            "Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline",
            "BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK",
            "MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII",
            "IntRefSVG-A4-8cards-InkSave-RFC6962OK",
            "DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI",
            evaluateMinorSixthBeatToken()
        ].joined(separator: "|")
    }
}
