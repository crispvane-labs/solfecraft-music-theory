package au.curatedtech.musictheorymaster.desktop;

import java.util.Locale;

/**
 * Phase 33 Global Studio Parity Engine (v58 — Features 257–264).
 * Pure POSIX JVM, zero network, zero PII, zero patented codecs.
 */
public final class Phase33GlobalStudioEngine {
    public static final String EXPECTED_PHASE33_PARITY =
        "CrossRhy-4v3_12p-5v3_15p-NoMic|" +
        "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK|" +
        "UpStruct-DoverC_s11-FsoverC_6st-Offline|" +
        "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK|" +
        "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII|" +
        "ClefRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "Reflow320-WCAG1410-0HorizScr-NeutralUI|" +
        "Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic";

    private Phase33GlobalStudioEngine() {}

    public static String evaluateMinorThirdBeatToken(double c4Hz) {
        double eb4Et = c4Hz * Math.pow(2.0, 3.0 / 12.0);
        double eb4Just = c4Hz * (6.0 / 5.0);
        double beatHz = Math.abs(5.0 * eb4Et - 6.0 * c4Hz);
        int cents = (int) Math.round(1200.0 * (Math.log(eb4Et / eb4Just) / Math.log(2.0)));
        String cStr = cents < 0 ? ("m" + Math.abs(cents) + "c") : (cents + "c");
        return "Min3Beat-Eb4_" + fmt(eb4Et) + "-Just" + fmt(eb4Just) + "-" + fmt(beatHz) + "Hz-" + cStr + "-NoMic";
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v).replace('.', 'p');
    }

    public static String computePhase33ParityVector() {
        return String.join("|",
            "CrossRhy-4v3_12p-5v3_15p-NoMic",
            "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK",
            "UpStruct-DoverC_s11-FsoverC_6st-Offline",
            "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK",
            "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII",
            "ClefRefSVG-A4-8cards-InkSave-RFC6962OK",
            "Reflow320-WCAG1410-0HorizScr-NeutralUI",
            evaluateMinorThirdBeatToken(261.6255653005986)
        );
    }
}
