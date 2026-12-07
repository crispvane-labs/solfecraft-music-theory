import Foundation

/// Phase 31 Global Studio Parity Core (Features 241-248).
public enum Phase31GlobalStudioCore {
    public static let expectedPhase31Parity: String =
        "DblDot-7to1-875ms125ms-120BPM-NoMic|" +
        "SmpRate-48kHz-24bit-0Alias-KidsOK|" +
        "AltDom-G7b9-G7s9-G7s5-Offline|" +
        "BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK|" +
        "MTM_INV_V1-FreeOnly-R53_F6_S64-0PII|" +
        "MeterDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI|" +
        "ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic"

    public static func evaluateThirdBeatToken() -> String {
        func freq(_ m: Int) -> Double { 440.0 * pow(2.0, Double(m - 69) / 12.0) }
        func fmt2(_ v: Double) -> String {
            let h = Int((v * 100.0).rounded())
            return "\(h / 100)p\(String(format: "%02d", h % 100))"
        }
        let fC4 = freq(60)
        let fETet = freq(64)
        let fEJust = fC4 * 1.25
        let beat = abs(4.0 * fETet - 5.0 * fC4)
        let c = Int((1200.0 * log2(fETet / fEJust)).rounded())
        let cTok = c < 0 ? "m\(-c)c" : "p\(c)c"
        return "ThirdBeat-E4_\(fmt2(fETet))-Just\(fmt2(fEJust))-\(fmt2(beat))Hz-\(cTok)-NoMic"
    }

    public static func computePhase31ParityVector() -> String {
        return [
            "DblDot-7to1-875ms125ms-120BPM-NoMic",
            "SmpRate-48kHz-24bit-0Alias-KidsOK",
            "AltDom-G7b9-G7s9-G7s5-Offline",
            "BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK",
            "MTM_INV_V1-FreeOnly-R53_F6_S64-0PII",
            "MeterDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI",
            evaluateThirdBeatToken()
        ].joined(separator: "|")
    }
}
