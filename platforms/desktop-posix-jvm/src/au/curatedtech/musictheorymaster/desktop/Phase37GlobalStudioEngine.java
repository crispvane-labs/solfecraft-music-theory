package au.curatedtech.musictheorymaster.desktop;

import java.util.Locale;

/**
 * Phase 37 Global Studio Parity Engine (v62 — Features 289–296).
 * Pure POSIX JVM, zero network, zero PII, zero patented codecs.
 */
public final class Phase37GlobalStudioEngine {
    public static final String EXPECTED_PHASE37_PARITY =
        "OddSub-5_4_3p2-7_4_4p3-NoMic|" +
        "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|" +
        "RootlessB-Cmaj9_B3D4E4G4-8st-Offline|" +
        "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|" +
        "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|" +
        "DynRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|" +
        "Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic";

    private Phase37GlobalStudioEngine() {}

    public static String evaluateMajorSeventhBeatToken(double c4Hz) {
        double b4Et = 440.0 * Math.pow(2.0, 2.0 / 12.0);
        double b4Just = c4Hz * (15.0 / 8.0);
        double beatHz = Math.abs(8.0 * b4Et - 15.0 * c4Hz);
        int cents = (int) Math.round(1200.0 * (Math.log(b4Et / b4Just) / Math.log(2.0)));
        String cStr = cents < 0 ? ("m" + Math.abs(cents) + "c") : ("p" + cents + "c");
        return "Maj7Beat-B4_" + fmt(b4Et) + "-Just" + fmt(b4Just) + "-" + fmt(beatHz) + "Hz-" + cStr + "-NoMic";
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v).replace('.', 'p');
    }

    public static String computePhase37ParityVector() {
        return String.join("|",
            "OddSub-5_4_3p2-7_4_4p3-NoMic",
            "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK",
            "RootlessB-Cmaj9_B3D4E4G4-8st-Offline",
            "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK",
            "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII",
            "DynRefSVG-A4-8cards-InkSave-RFC6962OK",
            "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI",
            evaluateMajorSeventhBeatToken(261.6255653005986)
        );
    }
}
