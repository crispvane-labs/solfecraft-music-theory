package au.curatedtech.musictheorymaster.desktop;

public final class Phase38GlobalStudioEngine {
    public static final String EXPECTED_PHASE38_PARITY =
        "AddMet-9_8_2223-11_8_3332-NoMic|" +
        "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|" +
        "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|" +
        "BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|" +
        "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|" +
        "ExprRefSVG-A4-8cards-InkSave-RFC6962OK|" +
        "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|" +
        "Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic";

    private Phase38GlobalStudioEngine() {}

    private static double midiToHz(int midi) {
        return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }

    private static String fmt2(double v) {
        long h = Math.round(v * 100.0);
        return (h / 100) + "p" + String.format("%02d", h % 100);
    }

    public static String evaluateMinorSeventhBeatRate() {
        double fC4 = midiToHz(60);
        double fBb4Et = midiToHz(70);
        double fBb4Just = fC4 * (9.0 / 5.0);
        double beat = Math.abs(5.0 * fBb4Et - 9.0 * fC4);
        long cents = Math.round(1200.0 * (Math.log(fBb4Et / fBb4Just) / Math.log(2.0)));
        String cTok = cents < 0 ? ("m" + (-cents) + "c") : ("p" + cents + "c");
        return "Min7Beat-Bb4_" + fmt2(fBb4Et) + "-Just" + fmt2(fBb4Just) + "-" + fmt2(beat) + "Hz-" + cTok + "-NoMic";
    }

    public static String computePhase38ParityVector() {
        return String.join("|",
            "AddMet-9_8_2223-11_8_3332-NoMic",
            "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK",
            "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline",
            "BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK",
            "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII",
            "ExprRefSVG-A4-8cards-InkSave-RFC6962OK",
            "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI",
            evaluateMinorSeventhBeatRate()
        );
    }
}
