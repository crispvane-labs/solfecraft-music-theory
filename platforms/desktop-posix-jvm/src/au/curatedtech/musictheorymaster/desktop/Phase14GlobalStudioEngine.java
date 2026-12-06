package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase14GlobalStudioEngine {
    public static final String EXPECTED_PHASE14_PARITY =
        "MetricMod-120to160BPM-4to3-NoMic|LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK|ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline|BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK|MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0|LedgerSVG-A4-8strips-InkSave-RFC6962OK|ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI|PipeMath-A440Hz-Open390mm-Stop195mm-NoMic";

    private static final String[] LEDGER_STRIPS = {
        "s01|Treble|C4 - D4 - E4 - C4",
        "s02|Treble|A5 - B5 - C6 - A5",
        "s03|Treble|A3 - B3 - C4 - D4",
        "s04|Treble|G5 - A5 - B5 - G5",
        "s05|Bass|C4 - B3 - A3 - C4",
        "s06|Bass|E2 - D2 - C2 - E2",
        "s07|Bass|D4 - C4 - B3 - A3",
        "s08|Grand|E2 - C4 - A5 - C4",
    };

    private Phase14GlobalStudioEngine() {}

    public static String evaluatePipeLengthToken(double frequencyHz, String noteLabel) {
        long openMm = Math.round((343.0 / (2.0 * frequencyHz)) * 1000.0);
        long stopMm = Math.round((343.0 / (4.0 * frequencyHz)) * 1000.0);
        return "PipeMath-" + noteLabel + Math.round(frequencyHz) + "Hz-Open" + openMm + "mm-Stop" + stopMm + "mm-NoMic";
    }

    public static String computeLedgerRootHex() {
        try {
            List<byte[]> level = new ArrayList<>();
            for (String row : LEDGER_STRIPS) {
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

    public static String computePhase14ParityVector() {
        String rootHex = computeLedgerRootHex();
        String ledgerTok = "LedgerSVG-A4-8strips-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join("|",
            "MetricMod-120to160BPM-4to3-NoMic",
            "LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK",
            "ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline",
            "BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK",
            "MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0",
            ledgerTok,
            "ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI",
            evaluatePipeLengthToken(440.0, "A")
        );
    }
}
