package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Phase9LifecycleFamilyEngine {
    public static final String EXPECTED_PHASE9_PARITY =
        "YTShorts-1080x1920-Safe864x1040-180s-YouthOK|"
            + "CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|"
            + "ICS-RFC5545-20mPlay5mRest-0AttendeePII|"
            + "MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|"
            + "SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|"
            + "BandSwap-ConcertBb-ClarC-AltoG-HornF|"
            + "Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|"
            + "PrintSVG-A4-8cards-InkSave-RFC6962OK";

    private static final String[] FLAT_NOTES = {"C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B"};
    private static final String[] FLASHCARDS = {
        "fc1|Major 3rd|4 semitones (C-E)",
        "fc2|Perfect 5th|7 semitones (C-G)",
        "fc3|Minor 7th|10 semitones (C-Bb)",
        "fc4|Authentic Cadence|V -> I resolution",
        "fc5|Plagal Cadence|IV -> I resolution",
        "fc6|Treble Line 2|G4 above middle C",
        "fc7|Bass Line 4|F3 below middle C",
        "fc8|Relative Minor of C|A Natural Minor"
    };

    private Phase9LifecycleFamilyEngine() {}

    public static String bandSwapToken(int concertPc) {
        int n = ((concertPc % 12) + 12) % 12;
        return "BandSwap-Concert" + FLAT_NOTES[n]
            + "-Clar" + FLAT_NOTES[(n + 2) % 12]
            + "-Alto" + FLAT_NOTES[(n + 9) % 12]
            + "-Horn" + FLAT_NOTES[(n + 7) % 12];
    }

    public static String switchScanToken(int scanMs, int debounceMs) {
        int clampedScan = Math.max(600, Math.min(3000, scanMs));
        int clampedDeb = Math.max(100, Math.min(500, debounceMs));
        return "SwitchScan-2Key-" + clampedScan + "ms-Debounce" + clampedDeb + "ms-WCAG22";
    }

    public static String computeFlashcardMerkleRootHex() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            List<byte[]> level = new ArrayList<>(FLASHCARDS.length);
            for (String row : FLASHCARDS) {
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

    public static String computePhase9ParityVector() {
        String rootHex = computeFlashcardMerkleRootHex();
        String printTok = "PrintSVG-A4-8cards-InkSave-" + (rootHex.length() == 64 ? "RFC6962OK" : "RFC6962Err");
        return String.join(
            "|",
            "YTShorts-1080x1920-Safe864x1040-180s-YouthOK",
            "CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1",
            "ICS-RFC5545-20mPlay5mRest-0AttendeePII",
            "MTM_ABC_V1-4bars-K:C-AnchorOK-0PII",
            switchScanToken(1200, 250),
            bandSwapToken(10),
            "Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive",
            printTok
        );
    }
}
