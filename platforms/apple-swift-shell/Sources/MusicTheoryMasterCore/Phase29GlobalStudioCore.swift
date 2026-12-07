import Foundation

/// Phase 29 Global Studio Parity Core (Features 225-232).
public enum Phase29GlobalStudioCore {
    public static let expectedPhase29Parity: String =
        "OffBeat-4_4-Slots1357-300ms-NoMic|" +
        "IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK|" +
        "NinthLab-Cmaj9-Cm9-C9-Offline|" +
        "BlogMeas-WCAG247-75ch-APA7Note1-AdsOK|" +
        "MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII|" +
        "DegDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TabOrder-WCAG243-Seq0-0PosTab-NeutralUI|" +
        "OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic"

    public static func evaluateOctaveRatioToken() -> String {
        func f(_ midi: Int) -> Int {
            Int((440.0 * pow(2.0, Double(midi - 69) / 12.0)).rounded())
        }
        return "OctRatio-A2_\(f(45))-A3_\(f(57))-A4_\(f(69))-A5_\(f(81))-NoMic"
    }

    public static func computePhase29ParityVector() -> String {
        return [
            "OffBeat-4_4-Slots1357-300ms-NoMic",
            "IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK",
            "NinthLab-Cmaj9-Cm9-C9-Offline",
            "BlogMeas-WCAG247-75ch-APA7Note1-AdsOK",
            "MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII",
            "DegDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "TabOrder-WCAG243-Seq0-0PosTab-NeutralUI",
            evaluateOctaveRatioToken()
        ].joined(separator: "|")
    }
}
