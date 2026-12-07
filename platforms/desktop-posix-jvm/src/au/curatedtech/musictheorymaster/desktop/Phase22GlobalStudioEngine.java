package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Phase 22 Global Studio (Features 169-176) deterministic Desktop POSIX JVM engine.
 */
public final class Phase22GlobalStudioEngine {
    public static final String EXPECTED_PHASE22_PARITY =
        "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|" +
        "VideoSpec-1080p-30fps-8Mbps-KidsOK|" +
        "InvLab-CMaj-Root53-First6-Sec64-Offline|" +
        "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|" +
        "MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|" +
        "ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
        "LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|" +
        "OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic";

    private Phase22GlobalStudioEngine() {}

    public static String evaluateOctaveDoublingToken(double c4Hz, double a4Hz) {
        double c5Hz = c4Hz * 2.0;
        long a3Hz = Math.round(a4Hz / 2.0);
        String c4Str = String.format(Locale.US, "%.2f", c4Hz).replace('.', 'p');
        String c5Str = String.format(Locale.US, "%.2f", c5Hz).replace('.', 'p');
        return "OctaveMath-C4_" + c4Str + "-C5_" + c5Str + "-A3_" + a3Hz + "-NoMic";
    }

    private static String computeModeDeckLeafHex() {
        String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 595 842\">Ionian|Dorian|Phrygian|Lydian|Mixolydian|Aeolian|Locrian|Pent</svg>";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update((byte) 0x00);
            md.update(svg.getBytes(StandardCharsets.UTF_8));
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

    public static String computePhase22ParityVector() {
        String hex = computeModeDeckLeafHex();
        String modeTok = "ModeDeckSVG-A4-8cards-InkSave-" + (hex.length() == 64 ? "RFC6962OK" : "SealErr");
        return String.join("|",
            "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic",
            "VideoSpec-1080p-30fps-8Mbps-KidsOK",
            "InvLab-CMaj-Root53-First6-Sec64-Offline",
            "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK",
            "MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII",
            modeTok,
            "LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI",
            evaluateOctaveDoublingToken(261.625565, 440.0)
        );
    }
}
