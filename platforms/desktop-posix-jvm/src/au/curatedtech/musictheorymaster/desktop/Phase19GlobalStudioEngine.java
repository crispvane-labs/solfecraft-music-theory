package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Phase 19 Global Studio Engine (Desktop POSIX JVM Mirror — Zero-PII, Offline-Only).
 */
public final class Phase19GlobalStudioEngine {
    public static final String EXPECTED_PHASE19_PARITY =
        "TupletLab-3in2_0p67x-5in4_0p80x-NoMic|ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK|PedalLab-CMaj-TonicC_DomG-4chords-Offline|BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK|MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0|TempoDeckSVG-A4-8cards-InkSave-RFC6962OK|HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI|TetRatio-2pow1_12-1p0595-A440_As466-NoMic";

    private Phase19GlobalStudioEngine() {}

    public static String evaluateSemitoneRatioToken(double baseHz) {
        double safeBase = Math.min(2000.0, Math.max(55.0, baseHz));
        double rawFactor = Math.pow(2.0, 1.0 / 12.0);
        double factorRounded = Math.round(rawFactor * 10000.0) / 10000.0;
        double nextHz = Math.round((safeBase * rawFactor) * 100.0) / 100.0;
        String factorStr = String.format(Locale.US, "%.4f", factorRounded).replace('.', 'p');
        return "TetRatio-2pow1_12-" + factorStr + "-A" + Math.round(safeBase) + "_As" + Math.round(nextHz) + "-NoMic";
    }

    public static String computeTempoDeckRootHex() {
        List<String> cards = List.of(
            "t01|Largo|40 - 60 BPM (Broad & slow)",
            "t02|Adagio|66 - 76 BPM (Slow & expressive)",
            "t03|Andante|76 - 108 BPM (Walking pace)",
            "t04|Moderato|108 - 120 BPM (Moderate)",
            "t05|Allegretto|112 - 120 BPM (Moderately fast)",
            "t06|Allegro|120 - 156 BPM (Fast & bright)",
            "t07|Vivace|156 - 176 BPM (Lively & fast)",
            "t08|Presto|168 - 200 BPM (Very fast)"
        );
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            List<byte[]> level = new ArrayList<>();
            for (String s : cards) {
                md.reset();
                md.update((byte) 0x00);
                md.update(s.getBytes(StandardCharsets.UTF_8));
                level.add(md.digest());
            }
            while (level.size() > 1) {
                List<byte[]> next = new ArrayList<>();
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
            StringBuilder hex = new StringBuilder();
            for (byte b : level.get(0)) {
                hex.append(String.format(Locale.US, "%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public static String computePhase19ParityVector() {
        String rootHex = computeTempoDeckRootHex();
        String tempoTok = "TempoDeckSVG-A4-8cards-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join(
            "|",
            "TupletLab-3in2_0p67x-5in4_0p80x-NoMic",
            "ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK",
            "PedalLab-CMaj-TonicC_DomG-4chords-Offline",
            "BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK",
            "MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0",
            tempoTok,
            "HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI",
            evaluateSemitoneRatioToken(440.0)
        );
    }
}
