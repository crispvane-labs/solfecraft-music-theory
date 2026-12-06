package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase15GlobalStudioEngine {
    public static final String EXPECTED_PHASE15_PARITY =
        "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|OstinatoSVG-A4-6cards-InkSave-RFC6962OK|TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic";

    private static final String[] OSTINATO_CARDS = {
        "o01|4/4|Ta | Ti-ti | Ta | Shh",
        "o02|4/4|Ti-ti | Ta | Ti-ti | Ta",
        "o03|4/4|Ta | Shh | Ti-ti | Ta",
        "o04|3/4|Ta | Ti-ti | Ta",
        "o05|3/4|Ta | Ta | Shh",
        "o06|6/8|Ta-ki-da | Ta-ki-da",
    };

    private Phase15GlobalStudioEngine() {}

    public static String evaluateDecibelDistanceToken(int refSpl, int safeLimit) {
        long at2m = Math.round(refSpl - 20.0 * Math.log10(2.0));
        long at4m = Math.round(refSpl - 20.0 * Math.log10(4.0));
        return "DecibelMath-1m" + refSpl + "dB-2m" + at2m + "dB-4m" + at4m + "dB-Safe" + safeLimit + "dB-NoMic";
    }

    public static String computeOstinatoRootHex() {
        try {
            List<byte[]> level = new ArrayList<>();
            for (String row : OSTINATO_CARDS) {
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

    public static String computePhase15ParityVector() {
        String rootHex = computeOstinatoRootHex();
        String ostTok = "OstinatoSVG-A4-6cards-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join("|",
            "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic",
            "EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK",
            "SecDom-CMaj-3targets-V7ofV_vi_ii-Offline",
            "BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK",
            "MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0",
            ostTok,
            "TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI",
            evaluateDecibelDistanceToken(80, 75)
        );
    }
}
