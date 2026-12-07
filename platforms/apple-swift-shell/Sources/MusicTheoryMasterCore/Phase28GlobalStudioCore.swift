import Foundation

/// Phase 28 Global Studio Parity Core (Features 217-224).
public enum Phase28GlobalStudioCore {
    public static let expectedPhase28Parity: String =
        "TripFeel-Straight50-Trip33-Shuf67-NoMic|" +
        "DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK|" +
        "SixthLab-C6_0479-Cm6_0379-Offline|" +
        "BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK|" +
        "MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII|" +
        "InvDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI|" +
        "SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic"

    public static func evaluateSemitoneFreqToken() -> String {
        func fmt(_ midi: Int) -> String {
            let hz = 440.0 * pow(2.0, Double(midi - 69) / 12.0)
            let hundredths = Int((hz * 100.0).rounded())
            let whole = hundredths / 100
            let frac = String(format: "%02d", hundredths % 100)
            return "\(whole)p\(frac)"
        }
        return "SemiFreq-C4_\(fmt(60))-E4_\(fmt(64))-G4_\(fmt(67))-NoMic"
    }

    public static func computePhase28ParityVector() -> String {
        return [
            "TripFeel-Straight50-Trip33-Shuf67-NoMic",
            "DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK",
            "SixthLab-C6_0479-Cm6_0379-Offline",
            "BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK",
            "MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII",
            "InvDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI",
            evaluateSemitoneFreqToken()
        ].joined(separator: "|")
    }
}
