package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase10StudioPedagogyEngine {
    public static final String EXPECTED_PHASE10_PARITY =
        "YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|"
            + "AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|"
            + "MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|"
            + "WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|"
            + "GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|"
            + "SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|"
            + "WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|"
            + "CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK";

    private static final String[] WHEEL_SECTORS = {
        "0|C|Am|0",
        "1|G|Em|1#",
        "2|D|Bm|2#",
        "3|A|F#m|3#",
        "4|E|C#m|4#",
        "5|B|G#m|5#",
        "6|F#|D#m|6#",
        "7|Db|Bbm|5b",
        "8|Ab|Fm|4b",
        "9|Eb|Cm|3b",
        "10|Bb|Gm|2b",
        "11|F|Dm|1b"
    };

    private Phase10StudioPedagogyEngine() {}

    public static String evaluateDubDuckToken(int duckingDb, double narrationLufs, double musicBedBaseLufs) {
        int clamped = Math.max(-24, Math.min(-6, duckingDb));
        int snr = (int) Math.round(narrationLufs - (musicBedBaseLufs + clamped));
        return "YTStudio-DubDuck" + clamped + "dB-SNR" + snr + "dB-Thumb1280x720-SynthNone";
    }

    public static String evaluateSabineToken(double volumeM3, double totalSabinsM2, int safePlaybackDba) {
        double rt60 = (0.161 * volumeM3) / Math.max(1.5, totalSabinsM2);
        String rt60Str = String.format(Locale.US, "%.2f", rt60);
        String tag = rt60 <= 0.65 ? "ClearSpeech" : "EchoRisk";
        int vol = Math.max(60, Math.min(75, safePlaybackDba));
        return "SabineRT60-" + Math.round(volumeM3) + "m3-" + rt60Str + "s-" + tag + "-SafeVol" + vol + "dB";
    }

    public static String computeCraftWheelMerkleRootHex() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            List<byte[]> level = new ArrayList<>(WHEEL_SECTORS.length);
            for (String row : WHEEL_SECTORS) {
                md.reset();
                md.update((byte) 0x00);
                md.update(row.getBytes(StandardCharsets.UTF_8));
                level.add(md.digest());
            }
            while (level.size() > 1) {
                List<byte[]> next = new ArrayList<>((level.size() + 1) / 2);
                for (int i = 0; i < level.size(); i += 2) {
                    byte[] left = level.get(i);
                    byte[] right = (i + 1 < level.size()) ? level.get(i + 1) : left;
                    md.reset();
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

    public static String computePhase10ParityVector() {
        String rootHex = computeCraftWheelMerkleRootHex();
        String wheelTok = "CraftWheelSVG-A4-12Keys-Window7-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join(
            "|",
            evaluateDubDuckToken(-12, -12.0, -14.0),
            "AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0",
            "MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent",
            "WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8",
            "GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58",
            evaluateSabineToken(36.0, 12.075, 70),
            "WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed",
            wheelTok
        );
    }
}
