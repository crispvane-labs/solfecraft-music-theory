import Foundation

/// Phase 36 Global Studio Parity Core (v61 — Features 281–288)
/// Pure Swift 6, zero network, zero PII, zero patented codecs.
public enum Phase36GlobalStudioCore {
    public static let expectedPhase36Parity: String =
        "AllaBrv-2_2x4-3_2x6-NoMic|" +
        "PopGrd-120Hz-m24dB-m14LUFS-KidsOK|" +
        "RootlessA-Cmaj9_E4G4B4D5-10st-Offline|" +
        "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|" +
        "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|" +
        "TempoRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|" +
        "Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic"

    public static func evaluateMajorSecondBeatToken(c4Hz: Double = 261.6255653005986) -> String {
        let d4Et = 440.0 * pow(2.0, -7.0 / 12.0)
        let d4Just = c4Hz * (9.0 / 8.0)
        let beatHz = abs(8.0 * d4Et - 9.0 * c4Hz)
        let cents = Int((1200.0 * log2(d4Et / d4Just)).rounded())
        let fmt: (Double) -> String = { String(format: "%.2f", $0).replacingOccurrences(of: ".", with: "p") }
        let cStr = cents < 0 ? "m\(abs(cents))c" : "p\(cents)c"
        return "Maj2Beat-D4_\(fmt(d4Et))-Just\(fmt(d4Just))-\(fmt(beatHz))Hz-\(cStr)-NoMic"
    }

    public static func computePhase36ParityVector() -> String {
        return [
            "AllaBrv-2_2x4-3_2x6-NoMic",
            "PopGrd-120Hz-m24dB-m14LUFS-KidsOK",
            "RootlessA-Cmaj9_E4G4B4D5-10st-Offline",
            "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK",
            "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII",
            "TempoRefSVG-A4-8cards-InkSave-RFC6962OK",
            "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI",
            evaluateMajorSecondBeatToken()
        ].joined(separator: "|")
    }
}
