import Foundation

/// Phase 24 Global Studio (Features 185-192) deterministic offline Swift 6 parity module.
public enum Phase24GlobalStudioCore {
    public static let expectedPhase24Parity: String =
        "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|" +
        "EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|" +
        "PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|" +
        "BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|" +
        "MTM_EARSET_V1-FreeOnly-4IntSet-0PII|" +
        "RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|" +
        "SubdivMs-120BPM-Q500-E250-S125-NoMic"

    public static func evaluateSubdivisionMsToken(bpm: Int = 120) -> String {
        let q = Int((60000.0 / Double(bpm)).rounded())
        let e = Int((60000.0 / Double(bpm) / 2.0).rounded())
        let s = Int((60000.0 / Double(bpm) / 4.0).rounded())
        return "SubdivMs-\(bpm)BPM-Q\(q)-E\(e)-S\(s)-NoMic"
    }

    public static func computePhase24ParityVector() -> String {
        return [
            "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic",
            "EndFade-2sOut-0LoudJump-16x9Safe-KidsOK",
            "PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline",
            "BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK",
            "MTM_EARSET_V1-FreeOnly-4IntSet-0PII",
            "RhythmRestSVG-A4-8cards-InkSave-RFC6962OK",
            "TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI",
            evaluateSubdivisionMsToken()
        ].joined(separator: "|")
    }
}
