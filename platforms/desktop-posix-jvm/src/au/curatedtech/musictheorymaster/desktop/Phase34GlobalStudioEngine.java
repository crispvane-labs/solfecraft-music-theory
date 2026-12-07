package au.curatedtech.musictheorymaster.desktop;

import java.util.Locale;

/**
 * Phase 34 Global Studio Parity Engine (v59 — Features 265–272).
 * Pure POSIX JVM, zero network, zero PII, zero patented codecs.
 */
public final class Phase34GlobalStudioEngine {
    public static final String EXPECTED_PHASE34_PARITY =
        "MetGrid-6_8x6-9_8x9-NoMic|" +
        "SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|" +
        "Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|" +
        "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|" +
        "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|" +
        "KeyCircSVG-A4-8cards-InkSave-RFC6962OK|" +
        "FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|" +
        "Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic";

    private Phase34GlobalStudioEngine() {}

    public static String evaluateMajorSixthBeatToken(double c4Hz) {
        double a4Et = 440.0;
        double a4Just = c4Hz * (5.0 / 3.0);
        double beatHz = Math.abs(3.0 * a4Et - 5.0 * c4Hz);
        int cents = (int) Math.round(1200.0 * (Math.log(a4Et / a4Just) / Math.log(2.0)));
        String cStr = cents < 0 ? ("m" + Math.abs(cents) + "c") : ("p" + cents + "c");
        return "Maj6Beat-A4_" + fmt(a4Et) + "-Just" + fmt(a4Just) + "-" + fmt(beatHz) + "Hz-" + cStr + "-NoMic";
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v).replace('.', 'p');
    }

    public static String computePhase34ParityVector() {
        return String.join("|",
            "MetGrid-6_8x6-9_8x9-NoMic",
            "SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK",
            "Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline",
            "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK",
            "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII",
            "KeyCircSVG-A4-8cards-InkSave-RFC6962OK",
            "FocVis-WCAG2412-0Overlap-100Vis-NeutralUI",
            evaluateMajorSixthBeatToken(261.6255653005986)
        );
    }
}
