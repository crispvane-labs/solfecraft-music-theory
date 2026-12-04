package au.curatedtech.musictheorymaster.desktop;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class Phase1PedagogyEngine {
    public static final double SENSORY_CALM_GAIN = 0.65;

    private static final String[] EN_SHARP = {"C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"};
    private static final String[] EN_FLAT  = {"C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B"};
    private static final String[] DE_SHARP = {"C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "H"};
    private static final String[] DE_FLAT  = {"C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "B", "H"};
    private static final String[] NL_SHARP = {"C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "B"};
    private static final String[] NL_FLAT  = {"C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "Bes", "B"};
    private static final String[] RO_SHARP = {"Do", "Do♯", "Ré", "Ré♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "La♯", "Si"};
    private static final String[] RO_FLAT  = {"Do", "Ré♭", "Ré", "Mi♭", "Mi", "Fa", "Sol♭", "Sol", "La♭", "La", "Si♭", "Si"};
    private static final String[] JP_SHARP = {"ハ", "嬰ハ", "ニ", "嬰ニ", "ホ", "ヘ", "嬰ヘ", "ト", "嬰ト", "イ", "嬰イ", "ロ"};
    private static final String[] JP_FLAT  = {"ハ", "変ニ", "ニ", "変ホ", "ホ", "ヘ", "変ト", "ト", "変イ", "イ", "変ロ", "ロ"};
    private static final String[] PHONETIC = {"C", "C-sharp", "D", "D-sharp", "E", "F", "F-sharp", "G", "G-sharp", "A", "A-sharp", "B"};

    private static final Map<String, String> RIEMANN_MAJOR = Map.of(
        "I", "T", "ii", "Sp", "iii", "Dp", "IV", "S", "V", "D", "V7", "D7", "vi", "Tp", "vii°", "Đ7"
    );
    private static final Map<String, String> RIEMANN_MINOR = Map.of(
        "i", "t", "ii°", "s6", "♭III", "tP", "iv", "s", "V", "D", "v", "d", "♭VI", "sP", "♭VII", "dP"
    );

    public record Sm2Card(double easeFactor, int intervalDays, int repetitions, int lapses) {}

    private Phase1PedagogyEngine() {}

    public static String formatPitchClass(int pc, String dialect, boolean preferFlats) {
        int c = ((pc % 12) + 12) % 12;
        return switch (dialect) {
            case "german_nordic" -> preferFlats ? DE_FLAT[c] : DE_SHARP[c];
            case "dutch" -> preferFlats ? NL_FLAT[c] : NL_SHARP[c];
            case "fixed_do" -> preferFlats ? RO_FLAT[c] : RO_SHARP[c];
            case "japanese_iroha" -> preferFlats ? JP_FLAT[c] : JP_SHARP[c];
            default -> preferFlats ? EN_FLAT[c] : EN_SHARP[c];
        };
    }

    public static String formatKeyName(int rootPc, boolean isMinor, String dialect, boolean preferFlats) {
        String base = formatPitchClass(rootPc, dialect, preferFlats);
        return switch (dialect) {
            case "german_nordic" -> isMinor ? base.toLowerCase() + "-Moll" : base + "-Dur";
            case "dutch" -> isMinor ? base + " klein" : base + " groot";
            case "fixed_do" -> isMinor ? base + " mineur" : base + " majeur";
            case "japanese_iroha" -> isMinor ? base + "短調" : base + "長調";
            default -> isMinor ? base + " minor" : base + " Major";
        };
    }

    public static String formatDurationTerm(String unit, String durDialect) {
        if ("uk".equalsIgnoreCase(durDialect)) {
            return switch (unit) {
                case "whole" -> "semibreve";
                case "half" -> "minim";
                case "quarter" -> "crotchet";
                case "eighth" -> "quaver";
                case "sixteenth" -> "semiquaver";
                case "measure" -> "bar";
                default -> unit;
            };
        }
        return unit;
    }

    public static String narrateChordSymbol(int rootPc, String qualityCode) {
        int c = ((rootPc % 12) + 12) % 12;
        String q = switch (qualityCode.trim().toLowerCase()) {
            case "maj" -> "major triad";
            case "min" -> "minor triad";
            case "dim" -> "diminished triad";
            case "aug" -> "augmented triad";
            case "maj7" -> "major seventh";
            case "min7" -> "minor seventh";
            case "dom7" -> "dominant seventh";
            case "m7b5" -> "half-diminished seventh";
            case "dim7" -> "fully diminished seventh";
            default -> qualityCode;
        };
        return PHONETIC[c] + " " + q;
    }

    public static List<Integer> sharedPitchClasses(int[] expectedMidi, int[] chosenMidi) {
        Set<Integer> exp = new TreeSet<>();
        for (int m : expectedMidi) exp.add(((m % 12) + 12) % 12);
        Set<Integer> cho = new TreeSet<>();
        for (int m : chosenMidi) cho.add(((m % 12) + 12) % 12);
        exp.retainAll(cho);
        return List.copyOf(exp);
    }

    public static Sm2Card reviewSm2(Sm2Card state, String rating) {
        if ("again".equals(rating)) {
            double ef = Math.round(Math.max(1.3, state.easeFactor() - 0.2) * 100.0) / 100.0;
            return new Sm2Card(ef, 1, 0, state.lapses() + 1);
        }
        int nextInt = switch (state.repetitions()) {
            case 0 -> 1;
            case 1 -> 6;
            default -> (int) Math.max(state.intervalDays() + 1, Math.round(state.intervalDays() * state.easeFactor()));
        };
        return new Sm2Card(state.easeFactor(), nextInt, state.repetitions() + 1, state.lapses());
    }

    public static String mapRiemannianFunction(String roman, boolean isMinor) {
        Map<String, String> map = isMinor ? RIEMANN_MINOR : RIEMANN_MAJOR;
        return map.getOrDefault(roman.trim(), roman.trim());
    }

    public static String computePhase1ParityVector() {
        Sm2Card s1 = reviewSm2(new Sm2Card(2.5, 0, 0, 0), "good");
        Sm2Card s2 = reviewSm2(s1, "good");
        Sm2Card s3 = reviewSm2(s2, "good");
        List<Integer> shared = sharedPitchClasses(new int[]{57, 60, 65}, new int[]{62, 65, 69});
        String sharedCsv = shared.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
        return String.join("|",
            formatPitchClass(11, "german_nordic", false),
            formatPitchClass(10, "german_nordic", true),
            formatKeyName(2, false, "german_nordic", false),
            formatPitchClass(0, "japanese_iroha", false),
            formatPitchClass(6, "japanese_iroha", false),
            formatDurationTerm("quarter", "uk"),
            narrateChordSymbol(1, "m7b5"),
            mapRiemannianFunction("vii°", false),
            s1.intervalDays() + "," + s2.intervalDays() + "," + s3.intervalDays(),
            sharedCsv
        );
    }
}
