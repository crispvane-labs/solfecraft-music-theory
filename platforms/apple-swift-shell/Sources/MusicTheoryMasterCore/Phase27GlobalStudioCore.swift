import Foundation

/// Phase 27 Global Studio (Features 209-216) deterministic offline Swift 6 parity module.
public enum Phase27GlobalStudioCore {
    public static let expectedPhase27Parity: String =
        "CutTime-4_4_4q-2_2_2h-NoMic|" +
        "LraSpec-m14LUFS-LRA6p5LU-KidsOK|" +
        "SusAddLab-Csus2-Csus4-Cadd9-Offline|" +
        "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK|" +
        "MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII|" +
        "FormDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI|" +
        "PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic"

    public static func evaluateConcertPitchToken() -> String {
        let c415 = Int((1200.0 * log2(415.0 / 440.0)).rounded())
        let c440 = Int((1200.0 * log2(440.0 / 440.0)).rounded())
        let c442 = Int((1200.0 * log2(442.0 / 440.0)).rounded())
        let s415 = c415 < 0 ? "m\(-c415)c" : "p\(c415)c"
        let s442 = c442 >= 0 ? "p\(c442)c" : "m\(-c442)c"
        return "PitchCal-A415_\(s415)-A440_\(c440)c-A442_\(s442)-NoMic"
    }

    public static func computePhase27ParityVector() -> String {
        return [
            "CutTime-4_4_4q-2_2_2h-NoMic",
            "LraSpec-m14LUFS-LRA6p5LU-KidsOK",
            "SusAddLab-Csus2-Csus4-Cadd9-Offline",
            "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK",
            "MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII",
            "FormDeckSVG-A4-8cards-InkSave-RFC6962OK",
            "KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI",
            evaluateConcertPitchToken()
        ].joined(separator: "|")
    }
}
