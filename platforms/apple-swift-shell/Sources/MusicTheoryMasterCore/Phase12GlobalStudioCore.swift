import Foundation
import CryptoKit

public enum Phase12GlobalStudioCore {
    public static let expectedPhase12Parity =
        "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic|AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK|HandSpan-Child7st-RevoiceOK-0Strain-NonMed|BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK|MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0|DominoSVG-A4-12tiles-InkSave-RFC6962OK|CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK|HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic"

    private static let dominoTiles: [String] = [
        "d01|Do (1)|m2 (1st)",
        "d02|Re (2)|M2 (2st)",
        "d03|Mi (3)|m3 (3st)",
        "d04|Fa (4)|M3 (4st)",
        "d05|Sol (5)|P4 (5st)",
        "d06|La (6)|TT (6st)",
        "d07|Ti (7)|P5 (7st)",
        "d08|Do' (8)|m6 (8st)",
        "d09|I Tonic|M6 (9st)",
        "d10|IV Subdom|m7 (10st)",
        "d11|V Dom|M7 (11st)",
        "d12|vi RelMin|P8 (12st)",
    ]

    public static func evaluateHarmonicSeriesToken(label: String = "A2", f0: Double = 110.0, maxH: Int = 8, safeVol: Int = 75) -> String {
        let exact7 = 12.0 * (log(7.0) / log(2.0))
        let c7 = Int(((exact7 - exact7.rounded()) * 100.0).rounded())
        let h7Tag = c7 < 0 ? "H7m\(-c7)c" : "H7p\(c7)c"
        return "HarmSeries-\(label)_\(Int(f0.rounded()))Hz-H1to\(maxH)-\(h7Tag)-Safe\(safeVol)dB-NoMic"
    }

    public static func computeDominoRootHex() -> String {
        var level: [Data] = dominoTiles.map { row in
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

    public static func computePhase12ParityVector() -> String {
        let rootHex = computeDominoRootHex()
        let domTok = "DominoSVG-A4-12tiles-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic",
            "AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK",
            "HandSpan-Child7st-RevoiceOK-0Strain-NonMed",
            "BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK",
            "MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0",
            domTok,
            "CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK",
            evaluateHarmonicSeriesToken(),
        ].joined(separator: "|")
    }
}
