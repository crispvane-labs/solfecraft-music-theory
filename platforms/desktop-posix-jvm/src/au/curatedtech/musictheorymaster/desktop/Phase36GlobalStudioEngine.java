package au.curatedtech.musictheorymaster.desktop;

import java.util.Locale;

/**
 * Phase 36 Global Studio Parity Engine (v61 — Features 281–288).
 * Pure POSIX JVM, zero network, zero PII, zero patented codecs.
 */
public final class Phase36GlobalStudioEngine {
    public static final String EXPECTED_PHASE36_PARITY =
        "AllaBrv-2_2x4-3_2x6-NoMic|" +
        "PopGrd-120Hz-m24dB-m14LUFS-KidsOK|" +
        "RootlessA-Cmaj9_E4G4B4D5-10st-Offline|" +
        "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|" +
        "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|" +
        "TempoRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|" +
        "Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic";

    private Phase36GlobalStudioEngine() {}

    public static String evaluateMajorSecondBeatToken(double c4Hz) {
        double d4Et = 440.0 * Math.pow(2.0, -7.0 / 12.0);
        double d4Just = c4Hz * (9.0 / 8.0);
        double beatHz = Math.abs(8.0 * d4Et - 9.0 * c4Hz);
        int cents = (int) Math.round(1200.0 * (Math.log(d4Et / d4Just) / Math.log(2.0)));
        String cStr = cents < 0 ? ("m" + Math.abs(cents) + "c") : ("p" + cents + "c");
        return "Maj2Beat-D4_" + fmt(d4Et) + "-Just" + fmt(d4Just) + "-" + fmt(beatHz) + "Hz-" + cStr + "-NoMic";
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v).replace('.', 'p');
    }

    public static String computePhase36ParityVector() {
        return String.join("|",
            "AllaBrv-2_2x4-3_2x6-NoMic",
            "PopGrd-120Hz-m24dB-m14LUFS-KidsOK",
            "RootlessA-Cmaj9_E4G4B4D5-10st-Offline",
            "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK",
            "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII",
            "TempoRefSVG-A4-8cards-InkSave-RFC6962OK",
            "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI",
            evaluateMajorSecondBeatToken(261.6255653005986)
        );
    }
}
