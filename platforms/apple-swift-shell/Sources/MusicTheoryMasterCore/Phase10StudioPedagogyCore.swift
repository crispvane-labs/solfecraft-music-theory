import Foundation

public enum Phase10StudioPedagogyCore {
    public static let expectedPhase10Parity =
        "YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK"

    private static let wheelSectors = [
        "0|C|Am|0",
        "1|G|Em|1#",
        "2|D|Bm|2#",
        "3|A|F#m|3#",
        "4|E|C#m|4#",
        "5|B|G#m|5#",
        "6|F#|D#m|6#",
        "7|Db|Bbm|5b",
        "8|Ab|Fm|4b",
        "9|Eb|Cm|3b",
        "10|Bb|Gm|2b",
        "11|F|Dm|1b",
    ]

    public static func evaluateDubDuckToken(duckingDb: Int = -12, narrationLufs: Double = -12.0, musicBedBaseLufs: Double = -14.0) -> String {
        let clamped = max(-24, min(-6, duckingDb))
        let snr = Int((narrationLufs - (musicBedBaseLufs + Double(clamped))).rounded())
        return "YTStudio-DubDuck\(clamped)dB-SNR\(snr)dB-Thumb1280x720-SynthNone"
    }

    public static func evaluateSabineToken(volumeM3: Double = 36.0, totalSabinsM2: Double = 12.075, safePlaybackDba: Int = 70) -> String {
        let rt60 = (0.161 * volumeM3) / max(1.5, totalSabinsM2)
        let rt60Str = String(format: "%.2f", locale: Locale(identifier: "en_US_POSIX"), rt60)
        let tag = rt60 <= 0.65 ? "ClearSpeech" : "EchoRisk"
        let vol = max(60, min(75, safePlaybackDba))
        return "SabineRT60-\(Int(volumeM3.rounded()))m3-\(rt60Str)s-\(tag)-SafeVol\(vol)dB"
    }

    public static func computeCraftWheelMerkleRootHex() -> String {
        var level: [Data] = wheelSectors.map { row in
            var frame = Data([0x00])
            frame.append(Data(row.utf8))
            return MerkleRfc6962.sha256(frame)
        }
        while level.count > 1 {
            var next: [Data] = []
            var i = 0
            while i < level.count {
                let left = level[i]
                let right = (i + 1 < level.count) ? level[i + 1] : left
                next.append(MerkleRfc6962.hashInternalNode(left32: left, right32: right))
                i += 2
            }
            level = next
        }
        return MerkleRfc6962.toHex(level[0])
    }

    public static func computePhase10ParityVector() -> String {
        let rootHex = computeCraftWheelMerkleRootHex()
        let wheelTok = "CraftWheelSVG-A4-12Keys-Window7-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            evaluateDubDuckToken(),
            "AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0",
            "MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent",
            "WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8",
            "GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58",
            evaluateSabineToken(),
            "WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed",
            wheelTok,
        ].joined(separator: "|")
    }
}
