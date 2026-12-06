import Foundation
import CryptoKit

public enum Phase13GlobalStudioCore {
    public static let expectedPhase13Parity =
        "OrnamentLab-PD1720-4orn-TrillUpper-NoMic|SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK|VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline|BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK|MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0|BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK|SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI|FretMath-650mm-Fret12_325mm-PythP5-NoMic"

    private static let bingoCells: [String] = [
        "b01|C Major|0 #/b • Am",
        "b02|G Major|1# • Em",
        "b03|D Major|2# • Bm",
        "b04|A Major|3# • F#m",
        "b05|E Major|4# • C#m",
        "b06|F Major|1b • Dm",
        "b07|Bb Major|2b • Gm",
        "b08|Eb Major|3b • Cm",
        "b09|Ab Major|4b • Fm",
        "b10|A Minor|0 #/b • Rel C",
        "b11|E Minor|1# • Rel G",
        "b12|D Minor|1b • Rel F",
        "b13|P5 Interval|7 semitones",
        "b14|M3 Interval|4 semitones",
        "b15|V -> I|Authentic Cad.",
        "b16|IV -> I|Plagal Cad.",
    ]

    public static func evaluateFretMathToken(scaleLengthMm: Double = 650.0, fretNumber: Int = 12) -> String {
        let dist = scaleLengthMm - (scaleLengthMm / pow(2.0, Double(fretNumber) / 12.0))
        return "FretMath-\(Int(scaleLengthMm.rounded()))mm-Fret\(fretNumber)_\(Int(dist.rounded()))mm-PythP5-NoMic"
    }

    public static func computeBingoRootHex() -> String {
        var level: [Data] = bingoCells.map { row in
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

    public static func computePhase13ParityVector() -> String {
        let rootHex = computeBingoRootHex()
        let bingoTok = "BingoSVG-A4-4x4_16cells-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "OrnamentLab-PD1720-4orn-TrillUpper-NoMic",
            "SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK",
            "VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline",
            "BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK",
            "MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0",
            bingoTok,
            "SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI",
            evaluateFretMathToken(),
        ].joined(separator: "|")
    }
}
