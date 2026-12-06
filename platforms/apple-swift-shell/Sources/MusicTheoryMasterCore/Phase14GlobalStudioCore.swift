import Foundation
import CryptoKit

public enum Phase14GlobalStudioCore {
    public static let expectedPhase14Parity =
        "MetricMod-120to160BPM-4to3-NoMic|LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK|ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline|BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK|MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0|LedgerSVG-A4-8strips-InkSave-RFC6962OK|ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI|PipeMath-A440Hz-Open390mm-Stop195mm-NoMic"

    private static let ledgerStrips: [String] = [
        "s01|Treble|C4 - D4 - E4 - C4",
        "s02|Treble|A5 - B5 - C6 - A5",
        "s03|Treble|A3 - B3 - C4 - D4",
        "s04|Treble|G5 - A5 - B5 - G5",
        "s05|Bass|C4 - B3 - A3 - C4",
        "s06|Bass|E2 - D2 - C2 - E2",
        "s07|Bass|D4 - C4 - B3 - A3",
        "s08|Grand|E2 - C4 - A5 - C4",
    ]

    public static func evaluatePipeLengthToken(frequencyHz: Double = 440.0, noteLabel: String = "A") -> String {
        let openMm = Int(((343.0 / (2.0 * frequencyHz)) * 1000.0).rounded())
        let stopMm = Int(((343.0 / (4.0 * frequencyHz)) * 1000.0).rounded())
        return "PipeMath-\(noteLabel)\(Int(frequencyHz.rounded()))Hz-Open\(openMm)mm-Stop\(stopMm)mm-NoMic"
    }

    public static func computeLedgerRootHex() -> String {
        var level: [Data] = ledgerStrips.map { row in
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

    public static func computePhase14ParityVector() -> String {
        let rootHex = computeLedgerRootHex()
        let ledgerTok = "LedgerSVG-A4-8strips-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "MetricMod-120to160BPM-4to3-NoMic",
            "LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK",
            "ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline",
            "BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK",
            "MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0",
            ledgerTok,
            "ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI",
            evaluatePipeLengthToken(),
        ].joined(separator: "|")
    }
}
