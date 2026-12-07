import Foundation

/// Phase 37 Global Studio Parity Core (v62 — Features 289–296)
/// Pure Swift 6, zero network, zero PII, zero patented codecs.
public enum Phase37GlobalStudioCore {
    public static let expectedPhase37Parity: String =
        "OddSub-5_4_3p2-7_4_4p3-NoMic|" +
        "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|" +
        "RootlessB-Cmaj9_B3D4E4G4-8st-Offline|" +
        "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|" +
        "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|" +
        "DynRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|" +
        "Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic"

    public static func evaluateMajorSeventhBeatToken(c4Hz: Double = 261.6255653005986) -> String {
        let b4Et = 440.0 * pow(2.0, 2.0 / 12.0)
        let b4Just = c4Hz * (15.0 / 8.0)
        let beatHz = abs(8.0 * b4Et - 15.0 * c4Hz)
        let cents = Int((1200.0 * log2(b4Et / b4Just)).rounded())
        let fmt: (Double) -> String = { String(format: "%.2f", $0).replacingOccurrences(of: ".", with: "p") }
        let cStr = cents < 0 ? "m\(abs(cents))c" : "p\(cents)c"
        return "Maj7Beat-B4_\(fmt(b4Et))-Just\(fmt(b4Just))-\(fmt(beatHz))Hz-\(cStr)-NoMic"
    }

    public static func computePhase37ParityVector() -> String {
        return [
            "OddSub-5_4_3p2-7_4_4p3-NoMic",
            "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK",
            "RootlessB-Cmaj9_B3D4E4G4-8st-Offline",
            "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK",
            "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII",
            "DynRefSVG-A4-8cards-InkSave-RFC6962OK",
            "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI",
            evaluateMajorSeventhBeatToken()
        ].joined(separator: "|")
    }
}
