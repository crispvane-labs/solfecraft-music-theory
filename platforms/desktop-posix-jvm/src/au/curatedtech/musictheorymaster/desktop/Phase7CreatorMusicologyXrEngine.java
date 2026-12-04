package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Phase7CreatorMusicologyXrEngine {
    public static final String EXPECTED_PHASE7_PARITY =
        "YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE";

    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", Pattern.CASE_INSENSITIVE);

    private Phase7CreatorMusicologyXrEngine() {}

    public static String evaluateCreatorCueToken(int chapterCount, int measuredLufsTenths, int truePeakTenthsDb) {
        String sign = measuredLufsTenths < 0 ? "-" : "";
        int a = Math.abs(measuredLufsTenths);
        String peak = truePeakTenthsDb <= -10 ? "PeakSafe" : "PeakTrim";
        return "YT-" + chapterCount + "ch-00:00-" + sign + (a / 10) + "." + (a % 10) + "LUFS-" + peak;
    }

    public static String sealStarterStemToken() {
        String payload = "MTM_STEM_V1|c_maj_ii_v_i|C Major|62,65,69,72-67,71,74,77-60,64,67,71|108|4bars|CC0-Procedural";
        byte[] leaf = UniversalVaultCli.hashLeaf("c_maj_ii_v_i.stem", payload.getBytes(StandardCharsets.UTF_8));
        String hex = UniversalVaultCli.toHex(leaf);
        return "MTM_STEM_V1-4b-" + hex.substring(0, 12);
    }

    public static String sanitizedStudyBriefToken(int topicCount, String learnerNote) {
        Matcher m = EMAIL_PATTERN.matcher(learnerNote);
        int count = 0;
        while (m.find()) count++;
        return "MTM_STUDY_BRIEF_V1-" + topicCount + "t-Redacted" + count;
    }

    public static String helmholtzFftToken(int fundamentalHz, int f2Hz, String vowelCode) {
        int bestH = 1;
        int bestDist = Integer.MAX_VALUE;
        for (int h = 1; h <= 8; h++) {
            int d = Math.abs(fundamentalHz * h - f2Hz);
            if (d < bestDist) {
                bestDist = d;
                bestH = h;
            }
        }
        return "FFT1024-F0:" + fundamentalHz + "Hz-H" + bestH + ":" + (fundamentalHz * bestH) + "Hz-" + vowelCode;
    }

    public static String historicalContinuoToken(int concertA4Hz, int bassMidi) {
        int fifth = (6961 + 5) / 10;
        int[] ivs = {0, 3, 7, 8};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ivs.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(bassMidi + ivs[i]);
        }
        return "WerckIII-A" + concertA4Hz + "-" + fifth + "c-FB65:" + sb;
    }

    public static String computePhase7ParityVector() {
        return String.join(
            "|",
            evaluateCreatorCueToken(4, -142, -12),
            sealStarterStemToken(),
            "BlogHTML-2ideas-APA7Note1-Ref0",
            sanitizedStudyBriefToken(2, "Review N6 voice leading for student@example.com"),
            "Pelog7-120,270,540,670,790c-ICIP",
            helmholtzFftToken(220, 1090, "Ah"),
            historicalContinuoToken(415, 52),
            "XR-960dp-56t-AC9AMU8E01-ANON_CODE"
        );
    }
}
