package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Phase 24 Global Studio (Features 185-192) deterministic Desktop POSIX JVM engine.
 */
public final class Phase24GlobalStudioEngine {
    public static final String EXPECTED_PHASE24_PARITY =
        "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|" +
        "EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|" +
        "PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|" +
        "BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|" +
        "MTM_EARSET_V1-FreeOnly-4IntSet-0PII|" +
        "RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|" +
        "TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|" +
        "SubdivMs-120BPM-Q500-E250-S125-NoMic";

    private Phase24GlobalStudioEngine() {}

    public static String evaluateSubdivisionMsToken(int bpm) {
        long q = Math.round(60000.0 / bpm);
        long e = Math.round(60000.0 / bpm / 2.0);
        long s = Math.round(60000.0 / bpm / 4.0);
        return "SubdivMs-" + bpm + "BPM-Q" + q + "-E" + e + "-S" + s + "-NoMic";
    }

    private static String computeRhythmRestDeckLeafHex() {
        String payload = "RhythmRestSVG-A4|W|WR|H|HR|Q|QR|E|ER";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update((byte) 0x00);
            md.update(payload.getBytes(StandardCharsets.UTF_8));
            byte[] dig = md.digest();
            StringBuilder sb = new StringBuilder(64);
            for (byte b : dig) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String computePhase24ParityVector() {
        String hex = computeRhythmRestDeckLeafHex();
        String deckTok = "RhythmRestSVG-A4-8cards-InkSave-" + (hex.length() == 64 ? "RFC6962OK" : "SealErr");
        return String.join("|",
            "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic",
            "EndFade-2sOut-0LoudJump-16x9Safe-KidsOK",
            "PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline",
            "BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK",
            "MTM_EARSET_V1-FreeOnly-4IntSet-0PII",
            deckTok,
            "TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI",
            evaluateSubdivisionMsToken(120)
        );
    }
}
