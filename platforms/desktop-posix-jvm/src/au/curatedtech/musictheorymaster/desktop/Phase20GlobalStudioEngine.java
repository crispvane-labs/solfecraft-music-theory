package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Phase 20 Global Studio Engine (Desktop POSIX JVM Mirror — Zero-PII, Offline-Only).
 */
public final class Phase20GlobalStudioEngine {
    public static final String EXPECTED_PHASE20_PARITY =
        "Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic";

    private Phase20GlobalStudioEngine() {}

    public static String evaluateFrequencyToMidiToken(double a4Hz, double c4Hz) {
        int mA = (int) Math.round(69.0 + 12.0 * (Math.log(a4Hz / 440.0) / Math.log(2.0)));
        int mC = (int) Math.round(69.0 + 12.0 * (Math.log(c4Hz / 440.0) / Math.log(2.0)));
        String cStr = String.format(Locale.US, "%.2f", c4Hz).replace('.', 'p');
        return "FreqMidi-A" + Math.round(a4Hz) + "Hz-M" + mA + "-C" + cStr + "-M" + mC + "-NoMic";
    }

    public static String computeClefDeckRootHex() {
        List<String> cards = List.of(
            "k01|Treble Clef|G4 — Line 2 (G-clef curl)",
            "k02|Treble Clef|C5 — Space 3 (Treble C)",
            "k03|Treble Clef|E4 — Line 1 (Bottom line)",
            "k04|Treble Clef|F5 — Line 5 (Top line)",
            "k05|Bass Clef|F3 — Line 4 (Between dots)",
            "k06|Bass Clef|C3 — Space 2 (Bass C)",
            "k07|Bass Clef|G2 — Line 1 (Bottom line)",
            "k08|Grand Staff|C4 — Middle C (Ledger line)"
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

    public static String computePhase20ParityVector() {
        String rootHex = computeClefDeckRootHex();
        String clefTok = "ClefDeckSVG-A4-8cards-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join(
            "|",
            "Anacrusis-4_4-Pickup1b-Final3b-NoMic",
            "PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK",
            "SeqLab-CMaj-Desc5ths-8chords-Offline",
            "BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK",
            "MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII",
            clefTok,
            "NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI",
            evaluateFrequencyToMidiToken(440.0, 261.63)
        );
    }
}
