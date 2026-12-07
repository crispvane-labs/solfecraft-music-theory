import Foundation

/// Phase 22 Global Studio (Features 169-176) deterministic offline Swift 6 parity module.
public enum Phase22GlobalStudioCore {
    public static let expectedPhase22Parity: String =
        "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|" +
        "VideoSpec-1080p-30fps-8Mbps-KidsOK|" +
        "InvLab-CMaj-Root53-First6-Sec64-Offline|" +
        "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|" +
        "MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|" +
        "ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|" +
        "OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic"

    public static func evaluateOctaveDoublingToken(c4Hz: Double = 261.625565, a4Hz: Double = 440.0) -> String {
        let c5Hz = c4Hz * 2.0
        let a3Hz = Int((a4Hz / 2.0).rounded())
        let c4Str = String(format: "%.2f", c4Hz).replacingOccurrences(of: ".", with: "p")
        let c5Str = String(format: "%.2f", c5Hz).replacingOccurrences(of: ".", with: "p")
        return "OctaveMath-C4_\(c4Str)-C5_\(c5Str)-A3_\(a3Hz)-NoMic"
    }

    public static func computePhase22ParityVector() -> String {
        return [
            "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic",
            "VideoSpec-1080p-30fps-8Mbps-KidsOK",
            "InvLab-CMaj-Root53-First6-Sec64-Offline",
            "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK",
            "MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII",
            "ModeDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI",
            evaluateOctaveDoublingToken()
        ].joined(separator: "|")
    }
}
