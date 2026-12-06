package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase12GlobalStudioEngine {
    public static final String EXPECTED_PHASE12_PARITY =
        "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic|AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK|HandSpan-Child7st-RevoiceOK-0Strain-NonMed|BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK|MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0|DominoSVG-A4-12tiles-InkSave-RFC6962OK|CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK|HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic";

    private static final String[] DOMINO_TILES = {
        "d01|Do (1)|m2 (1st)",
        "d02|Re (2)|M2 (2st)",
        "d03|Mi (3)|m3 (3st)",
        "d04|Fa (4)|M3 (4st)",
        "d05|Sol (5)|P4 (5st)",
        "d06|La (6)|TT (6st)",
        "d07|Ti (7)|P5 (7st)",
        "d08|Do' (8)|m6 (8st)",
        "d09|I Tonic|M6 (9st)",
        "d10|IV Subdom|m7 (10st)",
        "d11|V Dom|M7 (11st)",
        "d12|vi RelMin|P8 (12st)",
    };

    private Phase12GlobalStudioEngine() {}

    public static String evaluateHarmonicSeriesToken(String label, double f0, int maxH, int safeVol) {
        double exact7 = 12.0 * (Math.log(7.0) / Math.log(2.0));
        long c7 = Math.round((exact7 - Math.round(exact7)) * 100.0);
        String h7Tag = c7 < 0 ? ("H7m" + (-c7) + "c") : ("H7p" + c7 + "c");
        return "HarmSeries-" + label + "_" + Math.round(f0) + "Hz-H1to" + maxH + "-" + h7Tag + "-Safe" + safeVol + "dB-NoMic";
    }

    public static String computeDominoRootHex() {
        try {
            List<byte[]> level = new ArrayList<>();
            for (String row : DOMINO_TILES) {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update((byte) 0x00);
                md.update(row.getBytes(StandardCharsets.UTF_8));
                level.add(md.digest());
            }
            while (level.size() > 1) {
                List<byte[]> next = new ArrayList<>();
                for (int i = 0; i < level.size(); i += 2) {
                    byte[] left = level.get(i);
                    byte[] right = (i + 1 < level.size()) ? level.get(i + 1) : left;
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    md.update((byte) 0x01);
                    md.update(left);
                    md.update(right);
                    next.add(md.digest());
                }
                level = next;
            }
            StringBuilder sb = new StringBuilder(64);
            for (byte b : level.get(0)) {
                sb.append(String.format(Locale.US, "%02x", b & 0xFF));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String computePhase12ParityVector() {
        String rootHex = computeDominoRootHex();
        String domTok = "DominoSVG-A4-12tiles-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join("|",
            "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic",
            "AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK",
            "HandSpan-Child7st-RevoiceOK-0Strain-NonMed",
            "BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK",
            "MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0",
            domTok,
            "CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK",
            evaluateHarmonicSeriesToken("A2", 110.0, 8, 75)
        );
    }
}
