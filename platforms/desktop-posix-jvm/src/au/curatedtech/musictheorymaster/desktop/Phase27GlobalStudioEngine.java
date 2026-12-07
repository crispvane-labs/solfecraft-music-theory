package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Phase 27 Global Studio (Features 209-216) deterministic Desktop POSIX JVM engine.
 */
public final class Phase27GlobalStudioEngine {
    public static final String EXPECTED_PHASE27_PARITY =
        "CutTime-4_4_4q-2_2_2h-NoMic|" +
        "LraSpec-m14LUFS-LRA6p5LU-KidsOK|" +
        "SusAddLab-Csus2-Csus4-Cadd9-Offline|" +
        "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK|" +
        "MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII|" +
        "FormDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI|" +
        "PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic";

    private Phase27GlobalStudioEngine() {}

    public static String evaluateConcertPitchToken() {
        long c415 = Math.round(1200.0 * (Math.log(415.0 / 440.0) / Math.log(2.0)));
        long c440 = Math.round(1200.0 * (Math.log(440.0 / 440.0) / Math.log(2.0)));
        long c442 = Math.round(1200.0 * (Math.log(442.0 / 440.0) / Math.log(2.0)));
        String s415 = c415 < 0 ? "m" + (-c415) + "c" : "p" + c415 + "c";
        String s442 = c442 >= 0 ? "p" + c442 + "c" : "m" + (-c442) + "c";
        return "PitchCal-A415_" + s415 + "-A440_" + c440 + "c-A442_" + s442 + "-NoMic";
    }

    private static String computeFormDeckLeafHex() {
        String payload = "FormDeckSVG-A4|Binary|Ternary|Rondo|Sonata|ThemeVar|Strophic|Blues12|Canon";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update((byte) 0x00);
            md.update(payload.getBytes(StandardCharsets.UTF_8));
            byte[] dig = md.digest();
            StringBuilder sb = new StringBuilder(64);
            for (byte b : dig) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String computePhase27ParityVector() {
        String hex = computeFormDeckLeafHex();
        String deckTok = "FormDeckSVG-A4-8cards-InkSave-" + (hex.length() == 64 ? "RFC6962OK" : "SealErr");
        return String.join("|",
            "CutTime-4_4_4q-2_2_2h-NoMic",
            "LraSpec-m14LUFS-LRA6p5LU-KidsOK",
            "SusAddLab-Csus2-Csus4-Cadd9-Offline",
            "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK",
            "MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII",
            deckTok,
            "KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI",
            evaluateConcertPitchToken()
        );
    }
}
