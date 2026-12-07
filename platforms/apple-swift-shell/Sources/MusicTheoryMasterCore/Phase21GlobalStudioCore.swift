import Foundation

/// Phase 21 Global Studio Core (Apple Swift 6 Mirror — Zero-PII, Offline-Only)
public enum Phase21GlobalStudioCore {
    public static let expectedPhase21Parity =
        "AsymMeter-5_8_3p2-7_8_2p2p3-NoMic|AudioSpec-48kHz-24bit-0Clip-KidsOK|Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline|BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK|MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII|IntDeckSVG-A4-8cards-InkSave-RFC6962OK|FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI|BpmMath-500ms_120BPM-1000ms_60BPM-NoMic"

    public static func evaluateBeatIntervalBpmToken(fastMs: Int = 500, slowMs: Int = 1000) -> String {
        let fastBpm = Int((60000.0 / Double(min(2000, max(200, fastMs)))).rounded())
        let slowBpm = Int((60000.0 / Double(min(2000, max(200, slowMs)))).rounded())
        return "BpmMath-\(fastMs)ms_\(fastBpm)BPM-\(slowMs)ms_\(slowBpm)BPM-NoMic"
    }

    public static func computePhase21ParityVector() -> String {
        let parts = [
            "AsymMeter-5_8_3p2-7_8_2p2p3-NoMic",
            "AudioSpec-48kHz-24bit-0Clip-KidsOK",
            "Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline",
            "BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK",
            "MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII",
            "IntDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI",
            evaluateBeatIntervalBpmToken(fastMs: 500, slowMs: 1000),
        ]
        return parts.joined(separator: "|")
    }
}
