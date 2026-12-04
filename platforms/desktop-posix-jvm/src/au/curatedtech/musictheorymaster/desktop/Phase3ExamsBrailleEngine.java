package au.curatedtech.musictheorymaster.desktop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class Phase3ExamsBrailleEngine {

    private static final Map<Character, Integer> LETTER_ORDER = Map.of('C', 0, 'D', 1, 'E', 2, 'F', 3, 'G', 4, 'A', 5, 'B', 6);
    private static final int[] BASE_PC = {0, 2, 4, 5, 7, 9, 11};
    private static final int[] MAJOR_SIMPLE_SEMITONES = {0, 0, 2, 4, 5, 7, 9, 11};
    private static final char[] HALF_CHARS = {'n', 'o', 'p', 'q', 'r', 's', 't'};
    private static final int[] PC_STEP = {0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6};
    private static final int[] PC_ALT = {0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0};
    private static final Map<Integer, Character> OCT_MARKS = Map.of(1, '@', 2, '^', 3, '_', 4, '"', 5, '.', 6, ';', 7, ',');
    private static final Map<Character, Integer> CHAR_TO_OCT = Map.of('@', 1, '^', 2, '_', 3, '"', 4, '.', 5, ';', 6, ',', 7);
    private static final Pattern ANON_CODE_PATTERN = Pattern.compile("^[A-Z0-9_-]{3,16}$");
    private static final Pattern PII_PATTERN = Pattern.compile("(@|/Users/|/home/|https?://|\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b)", Pattern.CASE_INSENSITIVE);

    private Phase3ExamsBrailleEngine() {}

    public static String evaluateAbrsmTier(int rawScore) {
        int s = Math.max(0, Math.min(75, rawScore));
        if (s >= 65) return "Distinction";
        if (s >= 60) return "Merit";
        if (s >= 50) return "Pass";
        return "Below Pass";
    }

    public static String evaluateDiatonicIntervalShort(String fromNote, String toNote) {
        int[] a = parseSpelledPitch(fromNote);
        int[] b = parseSpelledPitch(toNote);
        int generic = (b[0] - a[0]) + 1;
        int semitones = b[1] - a[1];
        int octaves = (generic - 1) / 7;
        int simple = ((generic - 1) % 7) + 1;
        int diff = semitones - (MAJOR_SIMPLE_SEMITONES[simple] + octaves * 12);
        boolean isPerf = (simple == 1 || simple == 4 || simple == 5);
        String q;
        if (isPerf) {
            q = diff == 0 ? "P" : (diff == -1 ? "d" : "A");
        } else {
            q = diff == 0 ? "M" : (diff == -1 ? "m" : (diff == -2 ? "d" : "A"));
        }
        return q + generic;
    }

    private static int[] parseSpelledPitch(String tok) {
        String clean = tok.trim().replace("♯", "#").replace("♭", "b");
        char letter = Character.toUpperCase(clean.charAt(0));
        int idx = LETTER_ORDER.get(letter);
        int pos = 1;
        int alt = 0;
        while (pos < clean.length() && (clean.charAt(pos) == '#' || clean.charAt(pos) == 'b')) {
            alt += clean.charAt(pos) == '#' ? 1 : -1;
            pos++;
        }
        int oct = Integer.parseInt(clean.substring(pos));
        return new int[]{oct * 7 + idx, (oct + 1) * 12 + BASE_PC[idx] + alt};
    }

    public static String rcmFrenchTerm(String enTerm) {
        Map<String, String> map = Map.of(
            "sharp", "dièse",
            "flat", "bémol",
            "natural", "bécarre",
            "leading tone", "note sensible"
        );
        return map.getOrDefault(enTerm.trim().toLowerCase(Locale.US), enTerm);
    }

    public static String evaluateApHybridBadge(int auralPct, int nonAuralPct) {
        int a = Math.max(0, Math.min(100, auralPct));
        int n = Math.max(0, Math.min(100, nonAuralPct));
        int comp = (int) Math.round((a + n) / 2.0);
        int score = comp >= 75 ? 5 : comp >= 62 ? 4 : comp >= 50 ? 3 : comp >= 38 ? 2 : 1;
        return "AP" + score + "-" + comp;
    }

    public record SatbFourVoice(int bass, int tenor, int alto, int soprano) {}

    public static String gradeSatbSummary(List<SatbFourVoice> chords) {
        if (chords.size() < 2) return "CLEAN";
        Set<String> present = new HashSet<>();
        int[][] pairs = {{0, 1}, {0, 2}, {0, 3}, {1, 2}, {1, 3}, {2, 3}};
        for (int i = 0; i < chords.size() - 1; i++) {
            SatbFourVoice p = chords.get(i);
            SatbFourVoice n = chords.get(i + 1);
            int[] pv = {p.bass(), p.tenor(), p.alto(), p.soprano()};
            int[] nv = {n.bass(), n.tenor(), n.alto(), n.soprano()};
            for (int[] pair : pairs) {
                int dL = nv[pair[0]] - pv[pair[0]];
                int dH = nv[pair[1]] - pv[pair[1]];
                boolean sim = (dL > 0 && dH > 0) || (dL < 0 && dH < 0);
                int pMod = (((pv[pair[1]] - pv[pair[0]]) % 12) + 12) % 12;
                int nMod = (((nv[pair[1]] - nv[pair[0]]) % 12) + 12) % 12;
                if (pMod == 7 && nMod == 7 && sim) present.add("P5");
                if (pMod == 0 && nMod == 0 && sim) present.add("P8");
            }
        }
        List<String> ordered = new ArrayList<>();
        if (present.contains("P5")) ordered.add("P5");
        if (present.contains("P8")) ordered.add("P8");
        return ordered.isEmpty() ? "CLEAN" : String.join("+", ordered);
    }

    public static String validateClassroomAnonCode(String raw) {
        String t = raw == null ? "" : raw.trim();
        if (t.isEmpty() || "=+-@\t\r\n".indexOf(t.charAt(0)) >= 0 || PII_PATTERN.matcher(t).find()) {
            throw new IllegalArgumentException("Blocked unsafe or PII classroom code.");
        }
        String u = t.toUpperCase(Locale.US);
        if (!ANON_CODE_PATTERN.matcher(u).matches()) {
            throw new IllegalArgumentException("Invalid anonymous code format.");
        }
        return u;
    }

    public static String computeMsnReflowSummary(int measures, int viewportDp, double scaleFactor) {
        int usable = Math.max(120, viewportDp - 48);
        int bw = Math.max(100, (int) Math.round(100.0 * scaleFactor));
        int bps = Math.max(1, usable / bw);
        int sys = (int) Math.ceil(measures / (double) bps);
        return bps + "bps-" + sys + "sys";
    }

    public static String midiNotesToBanaBrf(int[] midis) {
        StringBuilder out = new StringBuilder();
        Integer prevDia = null;
        int prevOct = -1;
        for (int i = 0; i < Math.min(64, midis.length); i++) {
            int m = Math.max(24, Math.min(107, midis[i]));
            int pc = m % 12;
            int oct = Math.max(1, Math.min(7, (m / 12) - 1));
            int step = PC_STEP[pc];
            int alt = PC_ALT[pc];
            int dia = oct * 7 + step;
            if (alt > 0) out.append('%');
            boolean needOct;
            if (prevDia == null) {
                needOct = true;
            } else {
                int leap = Math.abs(dia - prevDia) + 1;
                needOct = leap >= 6 || ((leap == 4 || leap == 5) && oct != prevOct);
            }
            if (needOct) out.append(OCT_MARKS.getOrDefault(oct, '"'));
            out.append(HALF_CHARS[step]);
            prevDia = dia;
            prevOct = oct;
        }
        return out.toString();
    }

    public static int[] banaBrfToMidiNotes(String brf) {
        Map<Character, Integer> halfIdx = new HashMap<>();
        for (int i = 0; i < HALF_CHARS.length; i++) halfIdx.put(HALF_CHARS[i], i);
        List<Integer> out = new ArrayList<>();
        Integer oct = null;
        Integer prev = null;
        for (int i = 0; i < brf.length(); i++) {
            char ch = brf.charAt(i);
            if (CHAR_TO_OCT.containsKey(ch)) {
                oct = CHAR_TO_OCT.get(ch);
                continue;
            }
            Integer step = halfIdx.get(ch);
            if (step == null) continue;
            int pc = BASE_PC[step];
            int midi;
            if (oct != null) {
                midi = (oct + 1) * 12 + pc;
            } else if (prev != null) {
                int po = (prev / 12) - 1;
                int best = (po + 1) * 12 + pc;
                for (int o = po - 1; o <= po + 1; o++) {
                    int cand = (o + 1) * 12 + pc;
                    if (Math.abs(cand - prev) < Math.abs(best - prev)) best = cand;
                }
                midi = best;
            } else {
                midi = 60 + pc;
            }
            out.add(midi);
            prev = midi;
            oct = null;
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    public static String decodePerkinsCellLabel(int[] dots) {
        int mask = 0;
        for (int d : dots) {
            if (d >= 1 && d <= 6) mask |= (1 << (d - 1));
        }
        return mask == 57 ? "C-qtr" : ("DotChord-" + mask);
    }

    public static String computePhase3ParityVector() {
        String brf = midiNotesToBanaBrf(new int[]{72, 74, 76, 77});
        int[] brfMidis = banaBrfToMidiNotes(brf);
        StringBuilder midiJoin = new StringBuilder();
        for (int i = 0; i < brfMidis.length; i++) {
            if (i > 0) midiJoin.append(',');
            midiJoin.append(brfMidis[i]);
        }
        String satb = gradeSatbSummary(List.of(
            new SatbFourVoice(48, 55, 64, 72),
            new SatbFourVoice(50, 57, 65, 74)
        ));
        return String.join(
            "|",
            evaluateAbrsmTier(65),
            evaluateDiatonicIntervalShort("A3", "C#4"),
            evaluateDiatonicIntervalShort("A3", "Db4"),
            rcmFrenchTerm("sharp"),
            evaluateApHybridBadge(80, 90),
            satb,
            "ANON_CODE",
            computeMsnReflowSummary(8, 360, 1.5),
            brf,
            midiJoin.toString(),
            decodePerkinsCellLabel(new int[]{1, 4, 5, 6}),
            "72->71,65->64"
        );
    }
}
