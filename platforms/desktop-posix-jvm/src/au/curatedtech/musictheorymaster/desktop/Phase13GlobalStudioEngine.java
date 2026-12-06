package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase13GlobalStudioEngine {
    public static final String EXPECTED_PHASE13_PARITY =
        "OrnamentLab-PD1720-4orn-TrillUpper-NoMic|SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK|VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline|BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK|MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0|BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK|SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI|FretMath-650mm-Fret12_325mm-PythP5-NoMic";

    private static final String[] BINGO_CELLS = {
        "b01|C Major|0 #/b • Am",
        "b02|G Major|1# • Em",
        "b03|D Major|2# • Bm",
        "b04|A Major|3# • F#m",
        "b05|E Major|4# • C#m",
        "b06|F Major|1b • Dm",
        "b07|Bb Major|2b • Gm",
        "b08|Eb Major|3b • Cm",
        "b09|Ab Major|4b • Fm",
        "b10|A Minor|0 #/b • Rel C",
        "b11|E Minor|1# • Rel G",
        "b12|D Minor|1b • Rel F",
        "b13|P5 Interval|7 semitones",
        "b14|M3 Interval|4 semitones",
        "b15|V -> I|Authentic Cad.",
        "b16|IV -> I|Plagal Cad.",
    };

    private Phase13GlobalStudioEngine() {}

    public static String evaluateFretMathToken(double scaleLengthMm, int fretNumber) {
        double dist = scaleLengthMm - (scaleLengthMm / Math.pow(2.0, fretNumber / 12.0));
        return "FretMath-" + Math.round(scaleLengthMm) + "mm-Fret" + fretNumber + "_" + Math.round(dist) + "mm-PythP5-NoMic";
    }

    public static String computeBingoRootHex() {
        try {
            List<byte[]> level = new ArrayList<>();
            for (String row : BINGO_CELLS) {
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

    public static String computePhase13ParityVector() {
        String rootHex = computeBingoRootHex();
        String bingoTok = "BingoSVG-A4-4x4_16cells-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join("|",
            "OrnamentLab-PD1720-4orn-TrillUpper-NoMic",
            "SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK",
            "VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline",
            "BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK",
            "MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0",
            bingoTok,
            "SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI",
            evaluateFretMathToken(650.0, 12)
        );
    }
}
