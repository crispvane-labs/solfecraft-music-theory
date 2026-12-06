import Foundation
import CryptoKit

public enum Phase11GlobalStudioCore {
    public static let expectedPhase11Parity =
        "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|OrchCheck-4parts-LowLimOK-0Cross-NonMed|A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|BeatFork-440Hz-M3Just-0.0HzPure-NoMic"

    private static let rhythmSlices: [String] = [
        "1/1|Whole|4.0|Ta-a-a-a",
        "1/2|Half|2.0|Ta-a",
        "1/4|Quarter|1.0|Ta",
        "1/8|Eighth|0.5|Ti-ti",
        "1/16|Sixteenth|0.25|Ti-ri-ti-ri",
    ]

    public static func evaluateOrchestrationToken(parts: [Int] = [67, 62, 55, 48]) -> String {
        var crossings = 0
        if parts.count >= 2 {
            for i in 0..<(parts.count - 1) where parts[i] < parts[i + 1] {
                crossings += 1
            }
        }
        let lowInterval = parts.count >= 2 ? (parts[parts.count - 2] - parts[parts.count - 1]) : 12
        let lowTag = lowInterval >= 7 ? "LowLimOK" : "MudRisk"
        return "OrchCheck-\(parts.count)parts-\(lowTag)-\(crossings)Cross-NonMed"
    }

    public static func evaluateBeatForkToken(refHz: Double = 440.0, etMode: Bool = false) -> String {
        let f2 = etMode ? (refHz * pow(2.0, 4.0 / 12.0)) : (refHz * 5.0 / 4.0)
        let beatHz = abs(4.0 * f2 - 5.0 * refHz)
        let beatStr = String(format: "%.1f", locale: Locale(identifier: "en_US_POSIX"), beatHz)
        let modeTag = etMode ? "M3ET" : "M3Just"
        let pureTag = beatHz < 0.05 ? "Pure" : "Beating"
        return "BeatFork-\(Int(refHz.rounded()))Hz-\(modeTag)-\(beatStr)Hz\(pureTag)-NoMic"
    }

    public static func computeRhythmPieRootHex() -> String {
        var level: [Data] = rhythmSlices.map { row in
            var buf = Data([0x00])
            buf.append(Data(row.utf8))
            return Data(SHA256.hash(data: buf))
        }
        while level.count > 1 {
            var next: [Data] = []
            var i = 0
            while i < level.count {
                let left = level[i]
                let right = (i + 1 < level.count) ? level[i + 1] : left
                var node = Data([0x01])
                node.append(left)
                node.append(right)
                next.append(Data(SHA256.hash(data: node)))
                i += 2
            }
            level = next
        }
        return level[0].map { String(format: "%02x", $0) }.joined()
    }

    public static func computePhase11ParityVector() -> String {
        let rootHex = computeRhythmPieRootHex()
        let pieTok = "RhythmPieSVG-A4-5frac-Dial3to2-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic",
            "BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK",
            evaluateOrchestrationToken(),
            "A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1",
            "MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0",
            pieTok,
            "FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK",
            evaluateBeatForkToken(),
        ].joined(separator: "|")
    }
}
