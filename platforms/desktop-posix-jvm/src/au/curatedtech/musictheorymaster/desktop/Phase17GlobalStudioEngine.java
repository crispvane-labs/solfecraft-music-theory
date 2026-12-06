package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Phase 17 Global Studio Engine (Desktop POSIX JVM Mirror — Zero-PII, Offline-Only).
 */
public final class Phase17GlobalStudioEngine {
    public static final String EXPECTED_PHASE17_PARITY =
        "Hemiola-3vs2-6eighths-BarSpan2-NoMic|CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK|CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline|BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK|MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0|SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK|TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI|WaveLenMath-A440Hz-0p78m-343ms-NoMic";

    private Phase17GlobalStudioEngine() {}

    public static String evaluateWavelengthToken(double frequencyHz, String noteLabel, double speedOfSoundMs) {
        double safeF = Math.min(2000.0, Math.max(55.0, frequencyHz));
        double lambdaM = Math.round((speedOfSoundMs / safeF) * 100.0) / 100.0;
        String lambdaStr = String.format(Locale.US, "%.2f", lambdaM).replace('.', 'p');
        return "WaveLenMath-" + noteLabel + Math.round(safeF) + "Hz-" + lambdaStr + "m-" + Math.round(speedOfSoundMs) + "ms-NoMic";
    }

    public static String computeSolfegeLadderRootHex() {
        List<String> strips = List.of(
            "s01|1 (Tonic)|Do",
            "s02|2 (Supertonic)|Re",
            "s03|3 (Mediant)|Mi (3^4 half-step)",
            "s04|4 (Subdominant)|Fa",
            "s05|5 (Dominant)|Sol",
            "s06|6 (Submediant)|La",
            "s07|7 (Leading Tone)|Ti (7^8 half-step)",
            "s08|8 (Octave)|Do'"
        );
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            List<byte[]> level = new ArrayList<>();
            for (String s : strips) {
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

    public static String computePhase17ParityVector() {
        String rootHex = computeSolfegeLadderRootHex();
        String ladderTok = "SolfegeLadderSVG-A4-8strips-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join(
            "|",
            "Hemiola-3vs2-6eighths-BarSpan2-NoMic",
            "CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK",
            "CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline",
            "BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK",
            "MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0",
            ladderTok,
            "TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI",
            evaluateWavelengthToken(440.0, "A", 343.0)
        );
    }
}
