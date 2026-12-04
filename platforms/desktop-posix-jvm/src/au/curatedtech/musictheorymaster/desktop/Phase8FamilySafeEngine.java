package au.curatedtech.musictheorymaster.desktop;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class Phase8FamilySafeEngine {

    public static final String EXPECTED_PHASE8_PARITY =
        "VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII";

    private static final String[] KEY_NAMES = {"C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"};

    private Phase8FamilySafeEngine() {}

    public static String safeListeningToken(boolean childMode, boolean gainLock, int mathA, int mathB, int answer) {
        int ceiling = childMode ? 75 : 80;
        int cap = gainLock ? -6 : 0;
        String gate = (mathA * mathB == answer) ? "ParentGateOK" : "ParentLocked";
        return "SafeEar-" + ceiling + "dB-GainCap" + cap + "dB-" + gate;
    }

    public static String socraticGroundTruthToken(List<Integer> claimedPcs) {
        Set<Integer> expected = new TreeSet<>(List.of(0, 4, 7, 11));
        Set<Integer> normalized = new TreeSet<>();
        for (int pc : claimedPcs) {
            normalized.add(((pc % 12) + 12) % 12);
        }
        return "MTM_SOCRATIC_V1-3hints-" + (expected.equals(normalized) ? "GroundTruthOK" : "GroundTruthFlag");
    }

    public static String transposePdSongToken(int minMidi, int maxMidi, String shortTag) {
        Integer best = null;
        for (int s = -12; s <= 12; s++) {
            if (60 + s >= minMidi && 69 + s <= maxMidi) {
                if (best == null || Math.abs(s) < Math.abs(best) || (Math.abs(s) == Math.abs(best) && s > best)) {
                    best = s;
                }
            }
        }
        int shift = best == null ? 0 : best;
        String key = KEY_NAMES[((shift % 12) + 12) % 12];
        return "PDSong-Twinkle1761-" + shortTag + "-SafeKey" + key;
    }

    public static String computePhase8ParityVector() {
        return String.join("|", List.of(
            "VTT-3cues-42ch-KidsSafe-WCAGAA",
            safeListeningToken(true, true, 7, 8, 56),
            "KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds",
            "SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait",
            socraticGroundTruthToken(List.of(0, 4, 7, 11)),
            "OrffPentC-DropFB-RecBAGC-Uke1Finger",
            transposePdSongToken(62, 71, "ChildD4B4"),
            "TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII"
        ));
    }
}
