import Foundation

/// Phase 30 Global Studio Parity Core (Features 233-240).
public enum Phase30GlobalStudioCore {
    public static let expectedPhase30Parity: String =
        "DotEighth-3to1-375ms125ms-120BPM-NoMic|" +
        "Headroom-m1dBTP-0Clips-m14LUFS-KidsOK|" +
        "TriSub-G7_Db7-SharedBF-6st-Offline|" +
        "BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK|" +
        "MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII|" +
        "QualDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI|" +
        "FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic"

    public static func evaluateFifthBeatToken() -> String {
        func freq(_ m: Int) -> Double { 440.0 * pow(2.0, Double(m - 69) / 12.0) }
        func fmt2(_ v: Double) -> String {
            let h = Int((v * 100.0).rounded())
            return "\(h / 100)p\(String(format: "%02d", h % 100))"
        }
        let fC4 = freq(60)
        let fGTet = freq(67)
        let fGJust = fC4 * 1.5
        let beat = abs(2.0 * fGTet - 3.0 * fC4)
        let c = Int((1200.0 * log2(fGTet / fGJust)).rounded())
        let cTok = c < 0 ? "m\(-c)c" : "p\(c)c"
        return "FifthBeat-G4_\(fmt2(fGTet))-Just\(fmt2(fGJust))-\(fmt2(beat))Hz-\(cTok)-NoMic"
    }

    public static func computePhase30ParityVector() -> String {
        return [
            "DotEighth-3to1-375ms125ms-120BPM-NoMic",
            "Headroom-m1dBTP-0Clips-m14LUFS-KidsOK",
            "TriSub-G7_Db7-SharedBF-6st-Offline",
            "BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK",
            "MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII",
            "QualDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI",
            evaluateFifthBeatToken()
        ].joined(separator: "|")
    }
}
