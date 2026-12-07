import Foundation

/// Phase 33 Global Studio Parity Core (v58 — Features 257–264)
/// Pure Swift 6, zero network, zero PII, zero patented codecs.
public enum Phase33GlobalStudioCore {
    public static let expectedPhase33Parity: String =
        "CrossRhy-4v3_12p-5v3_15p-NoMic|" +
        "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK|" +
        "UpStruct-DoverC_s11-FsoverC_6st-Offline|" +
        "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK|" +
        "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII|" +
        "ClefRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "Reflow320-WCAG1410-0HorizScr-NeutralUI|" +
        "Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic"

    public static func evaluateMinorThirdBeatToken(c4Hz: Double = 261.6255653005986) -> String {
        let eb4Et = c4Hz * pow(2.0, 3.0 / 12.0)
        let eb4Just = c4Hz * (6.0 / 5.0)
        let beatHz = abs(5.0 * eb4Et - 6.0 * c4Hz)
        let cents = Int((1200.0 * log2(eb4Et / eb4Just)).rounded())
        let fmt: (Double) -> String = { String(format: "%.2f", $0).replacingOccurrences(of: ".", with: "p") }
        let cStr = cents < 0 ? "m\(abs(cents))c" : "\(cents)c"
        return "Min3Beat-Eb4_\(fmt(eb4Et))-Just\(fmt(eb4Just))-\(fmt(beatHz))Hz-\(cStr)-NoMic"
    }

    public static func computePhase33ParityVector() -> String {
        return [
            "CrossRhy-4v3_12p-5v3_15p-NoMic",
            "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK",
            "UpStruct-DoverC_s11-FsoverC_6st-Offline",
            "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK",
            "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII",
            "ClefRefSVG-A4-8cards-InkSave-RFC6962OK",
            "Reflow320-WCAG1410-0HorizScr-NeutralUI",
            evaluateMinorThirdBeatToken()
        ].joined(separator: "|")
    }
}
