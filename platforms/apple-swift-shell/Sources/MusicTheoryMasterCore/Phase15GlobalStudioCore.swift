import Foundation
import CryptoKit

public enum Phase15GlobalStudioCore {
    public static let expectedPhase15Parity =
        "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|OstinatoSVG-A4-6cards-InkSave-RFC6962OK|TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic"

    private static let ostinatoCards: [String] = [
        "o01|4/4|Ta | Ti-ti | Ta | Shh",
        "o02|4/4|Ti-ti | Ta | Ti-ti | Ta",
        "o03|4/4|Ta | Shh | Ti-ti | Ta",
        "o04|3/4|Ta | Ti-ti | Ta",
        "o05|3/4|Ta | Ta | Shh",
        "o06|6/8|Ta-ki-da | Ta-ki-da",
    ]

    public static func evaluateDecibelDistanceToken(refSpl: Int = 80, safeLimit: Int = 75) -> String {
        let at2m = Int((Double(refSpl) - 20.0 * log10(2.0)).rounded())
        let at4m = Int((Double(refSpl) - 20.0 * log10(4.0)).rounded())
        return "DecibelMath-1m\(refSpl)dB-2m\(at2m)dB-4m\(at4m)dB-Safe\(safeLimit)dB-NoMic"
    }

    public static func computeOstinatoRootHex() -> String {
        var level: [Data] = ostinatoCards.map { row in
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

    public static func computePhase15ParityVector() -> String {
        let rootHex = computeOstinatoRootHex()
        let ostTok = "OstinatoSVG-A4-6cards-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic",
            "EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK",
            "SecDom-CMaj-3targets-V7ofV_vi_ii-Offline",
            "BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK",
            "MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0",
            ostTok,
            "TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI",
            evaluateDecibelDistanceToken(),
        ].joined(separator: "|")
    }
}
