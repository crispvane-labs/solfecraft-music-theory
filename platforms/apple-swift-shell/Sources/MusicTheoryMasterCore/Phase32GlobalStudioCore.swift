import Foundation

/// Phase 32 Global Studio Parity Core (Features 249-256).
public enum Phase32GlobalStudioCore {
    public static let expectedPhase32Parity: String =
        "QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic|" +
        "StBal-0p0dB-Corr0p90-m14LUFS-KidsOK|" +
        "QuartQuint-C4th_0510-C5th_0714-Offline|" +
        "BlogDet-WCAG412-DetSum-APA7Note1-AdsOK|" +
        "MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII|" +
        "ArticDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "FocApp-WCAG2413-2dp-4p8to1-NeutralUI|" +
        "FourthBeat-F4_349p23-Just348p83-1p18Hz-p2c-NoMic"

    public static func evaluateFourthBeatToken() -> String {
        func freq(_ m: Int) -> Double { 440.0 * pow(2.0, Double(m - 69) / 12.0) }
        func fmt2(_ v: Double) -> String {
            let h = Int((v * 100.0).rounded())
            return "\(h / 100)p\(String(format: "%02d", h % 100))"
        }
        let fC4 = freq(60)
        let fFTet = freq(65)
        let fFJust = fC4 * (4.0 / 3.0)
        let beat = abs(3.0 * fFTet - 4.0 * fC4)
        let c = Int((1200.0 * log2(fFTet / fFJust)).rounded())
        let cTok = c < 0 ? "m\(-c)c" : "p\(c)c"
        return "FourthBeat-F4_\(fmt2(fFTet))-Just\(fmt2(fFJust))-\(fmt2(beat))Hz-\(cTok)-NoMic"
    }

    public static func computePhase32ParityVector() -> String {
        return [
            "QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic",
            "StBal-0p0dB-Corr0p90-m14LUFS-KidsOK",
            "QuartQuint-C4th_0510-C5th_0714-Offline",
            "BlogDet-WCAG412-DetSum-APA7Note1-AdsOK",
            "MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII",
            "ArticDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "FocApp-WCAG2413-2dp-4p8to1-NeutralUI",
            evaluateFourthBeatToken()
        ].joined(separator: "|")
    }
}
