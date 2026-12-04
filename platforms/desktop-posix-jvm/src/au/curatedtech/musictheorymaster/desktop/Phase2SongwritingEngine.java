package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Phase2SongwritingEngine {

    private static final String[] SHARP_NAMES = {"C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"};
    private static final String[] FLAT_NAMES = {"C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B"};
    private static final int[] MAJOR_OFFSETS = {0, 2, 4, 5, 7, 9, 11};
    private static final List<Integer> FIFTHS = List.of(0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5);
    public static final int BUILT_IN_TUNINGS_COUNT = 36;

    private Phase2SongwritingEngine() {}

    private static String noteName(int pc, boolean preferFlats) {
        int clean = ((pc % 12) + 12) % 12;
        return preferFlats ? FLAT_NAMES[clean] : SHARP_NAMES[clean];
    }

    private static String resolveSingleNnsPart(String part, int keyPc, boolean preferFlats) {
        String raw = part.trim();
        int acc = 0;
        while (raw.startsWith("b") || raw.startsWith("♭") || raw.startsWith("#") || raw.startsWith("♯")) {
            acc += (raw.startsWith("b") || raw.startsWith("♭")) ? -1 : 1;
            raw = raw.substring(1);
        }
        int digitIdx = -1;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch >= '1' && ch <= '7') {
                digitIdx = i;
                break;
            }
        }
        int degNum = digitIdx >= 0 ? (raw.charAt(digitIdx) - '0') : 1;
        String rest = digitIdx >= 0 ? raw.substring(digitIdx + 1) : "";
        int off = ((MAJOR_OFFSETS[degNum - 1] + acc) % 12 + 12) % 12;
        int rootPc = (((keyPc % 12) + 12) % 12 + off) % 12;
        String suf = rest;
        if (rest.startsWith("-7")) suf = "m7";
        else if (rest.startsWith("-")) suf = "m";
        else if (rest.startsWith("sus")) suf = "sus4";
        return noteName(rootPc, preferFlats) + suf;
    }

    public static String resolveNnsToken(String token, int keyPc, boolean preferFlats) {
        String clean = token.trim();
        int slash = clean.indexOf('/');
        if (slash < 0) return resolveSingleNnsPart(clean, keyPc, preferFlats);
        String main = resolveSingleNnsPart(clean.substring(0, slash), keyPc, preferFlats);
        String bRaw = clean.substring(slash + 1).trim();
        int bDeg = 1;
        for (int i = 0; i < bRaw.length(); i++) {
            char ch = bRaw.charAt(i);
            if (ch >= '1' && ch <= '7') {
                bDeg = ch - '0';
                break;
            }
        }
        int bassPc = (((keyPc % 12) + 12) % 12 + MAJOR_OFFSETS[bDeg - 1]) % 12;
        return main + "/" + noteName(bassPc, preferFlats);
    }

    public static int baritoneVocalShift(int[] midiNotes, int minRange, int maxRange) {
        int lo = Arrays.stream(midiNotes).min().orElse(60);
        int hi = Arrays.stream(midiNotes).max().orElse(60);
        int melMid = (lo + hi) / 2;
        int rngMid = (minRange + maxRange) / 2;
        return Math.max(-12, Math.min(12, rngMid - melMid));
    }

    public static int mirrorFretColumn(int fret, int maxFret, boolean leftHanded) {
        int m = Math.max(1, maxFret);
        int f = Math.max(0, Math.min(m, fret));
        return leftHanded ? (m - f) : f;
    }

    public static String identifyReverseMidiGrip(int[] midiNotes) {
        int[] sorted = Arrays.stream(midiNotes).distinct().sorted().toArray();
        if (sorted.length < 2) return "Unassigned";
        int bassPc = ((sorted[0] % 12) + 12) % 12;
        Set<Integer> pcs = new HashSet<>();
        for (int m : sorted) pcs.add(((m % 12) + 12) % 12);
        for (int root : pcs) {
            Set<Integer> rel = new HashSet<>();
            for (int p : pcs) rel.add(((p - root) + 12) % 12);
            if (rel.equals(Set.of(0, 4, 7))) {
                return root == bassPc ? SHARP_NAMES[root] : SHARP_NAMES[root] + "/" + SHARP_NAMES[bassPc];
            }
        }
        return SHARP_NAMES[bassPc] + " cluster";
    }

    public static String transposeFakebookSequence(List<String> romans, int keyPc) {
        Map<String, int[]> offMap = Map.of("I", new int[]{0}, "Imaj7", new int[]{0}, "ii7", new int[]{2}, "V7", new int[]{7}, "vi7", new int[]{9});
        Map<String, String> sufMap = Map.of("I", "", "Imaj7", "maj7", "ii7", "m7", "V7", "7", "vi7", "m7");
        int k = ((keyPc % 12) + 12) % 12;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < romans.size(); i++) {
            if (i > 0) sb.append("-");
            String r = romans.get(i).trim();
            int off = offMap.getOrDefault(r, new int[]{0})[0];
            String suf = sufMap.getOrDefault(r, "");
            sb.append(SHARP_NAMES[(k + off) % 12]).append(suf);
        }
        return sb.toString();
    }

    public static String computeModulationPivotCode(int srcPc, int dstPc) {
        int i1 = FIFTHS.indexOf(((srcPc % 12) + 12) % 12);
        int i2 = FIFTHS.indexOf(((dstPc % 12) + 12) % 12);
        int raw = ((i2 - i1) + 12) % 12;
        int steps = raw > 6 ? raw - 12 : raw;
        return switch (steps) {
            case 0 -> "I=I";
            case 1 -> "vi->ii";
            case -1 -> "ii->vi";
            case 2 -> "V->IV";
            case -2 -> "IV->V";
            default -> "PLR";
        };
    }

    public static String computePhase2ParityVector() {
        String n1 = resolveNnsToken("6-", 7, false);
        String n2 = resolveNnsToken("1/3", 7, false);
        int shift = baritoneVocalShift(new int[]{60, 64, 68}, 45, 65);
        int col = mirrorFretColumn(5, 12, true);
        String grip = identifyReverseMidiGrip(new int[]{57, 60, 65});
        String fb = transposeFakebookSequence(List.of("ii7", "V7", "Imaj7"), 7);
        byte[] midi = UniversalVaultCli.encodeNotesToMidi(new int[]{36, 48, 52, 55}, 110);
        String midiHdr = new String(midi, 0, 4, StandardCharsets.US_ASCII);
        String mod = computeModulationPivotCode(0, 7);
        return String.join(
            "|",
            n1,
            n2,
            String.valueOf(shift),
            String.valueOf(BUILT_IN_TUNINGS_COUNT),
            String.valueOf(col),
            grip,
            fb,
            midiHdr,
            "Ta-ka-di-mi",
            "Ti-ri-ti-ri",
            "8/16",
            mod
        );
    }
}
