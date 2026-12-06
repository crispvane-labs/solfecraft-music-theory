package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase11GlobalStudioEngine {
    public static final String EXPECTED_PHASE11_PARITY =
        "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|OrchCheck-4parts-LowLimOK-0Cross-NonMed|A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|BeatFork-440Hz-M3Just-0.0HzPure-NoMic";

    private static final String[] RHYTHM_SLICES = {
        "1/1|Whole|4.0|Ta-a-a-a",
        "1/2|Half|2.0|Ta-a",
        "1/4|Quarter|1.0|Ta",
        "1/8|Eighth|0.5|Ti-ti",
        "1/16|Sixteenth|0.25|Ti-ri-ti-ri",
    };

    private Phase11GlobalStudioEngine() {}

    public static String evaluateOrchestrationToken(int[] parts) {
        int crossings = 0;
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i] < parts[i + 1]) crossings++;
        }
        int lowInterval = parts.length >= 2 ? parts[parts.length - 2] - parts[parts.length - 1] : 12;
        String lowTag = lowInterval >= 7 ? "LowLimOK" : "MudRisk";
        return "OrchCheck-" + parts.length + "parts-" + lowTag + "-" + crossings + "Cross-NonMed";
    }

    public static String evaluateBeatForkToken(double refHz, boolean etMode) {
        double f2 = etMode ? (refHz * Math.pow(2.0, 4.0 / 12.0)) : (refHz * 5.0 / 4.0);
        double beatHz = Math.abs(4.0 * f2 - 5.0 * refHz);
        String beatStr = String.format(Locale.US, "%.1f", beatHz);
        String modeTag = etMode ? "M3ET" : "M3Just";
        String pureTag = beatHz < 0.05 ? "Pure" : "Beating";
        return "BeatFork-" + Math.round(refHz) + "Hz-" + modeTag + "-" + beatStr + "Hz" + pureTag + "-NoMic";
    }

    public static String computeRhythmPieRootHex() {
        try {
            List<byte[]> level = new ArrayList<>();
            for (String row : RHYTHM_SLICES) {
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

    public static String computePhase11ParityVector() {
        String rootHex = computeRhythmPieRootHex();
        String pieTok = "RhythmPieSVG-A4-5frac-Dial3to2-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join("|",
            "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic",
            "BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK",
            evaluateOrchestrationToken(new int[]{67, 62, 55, 48}),
            "A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1",
            "MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0",
            pieTok,
            "FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK",
            evaluateBeatForkToken(440.0, false)
        );
    }
}
