package au.curatedtech.musictheorymaster.desktop;

import java.util.Locale;

public final class Phase4GlobalMusicologyEngine {

    private static final String[] PC_TO_JIANPU = {"1", "#1", "2", "b3", "3", "4", "#4", "5", "#5", "6", "b7", "7"};
    private static final String[] BHATKHANDE_12 = {"S", "r", "R", "g", "G", "m", "M", "P", "d", "D", "n", "N"};
    private static final int[][] RG_PAIRS = {{1, 2}, {1, 3}, {1, 4}, {2, 3}, {2, 4}, {3, 4}};
    private static final int[][] DN_PAIRS = {{8, 9}, {8, 10}, {8, 11}, {9, 10}, {9, 11}, {10, 11}};
    private static final char[] EASTERN_DIGITS = {'٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'};

    private Phase4GlobalMusicologyEngine() {}

    public static String midiToJianpu(int[] midis, int keyRootPc) {
        int base = 60 + (((keyRootPc % 12) + 12) % 12);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(32, midis.length); i++) {
            if (i > 0) sb.append(' ');
            int diff = midis[i] - base;
            int pc = Math.floorMod(diff, 12);
            int oct = Math.floorDiv(diff, 12);
            sb.append(PC_TO_JIANPU[pc]);
            if (oct > 0) sb.append("'".repeat(Math.min(2, oct)));
            else if (oct < 0) sb.append(",".repeat(Math.min(2, -oct)));
        }
        return sb.toString();
    }

    public static String formatBhatkhandeSwaras(int[] semitones) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < semitones.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(BHATKHANDE_12[Math.floorMod(semitones[i], 12)]);
        }
        return sb.toString();
    }

    public static String melakartaSummary(int num) {
        int m = Math.max(1, Math.min(72, num));
        int idx0 = m - 1;
        int ma = idx0 < 36 ? 5 : 6;
        int sub = idx0 % 36;
        int[] rg = RG_PAIRS[sub / 6];
        int[] dn = DN_PAIRS[sub % 6];
        int[] s = {0, rg[0], rg[1], ma, 7, dn[0], dn[1]};
        return String.format(Locale.US, "72M-M%d-%d,%d,%d,%d,%d,%d,%d", m, s[0], s[1], s[2], s[3], s[4], s[5], s[6]);
    }

    public static String turkish53EdoCode(int komas) {
        long cents = Math.round((komas * 1200.0) / 53.0);
        return "53EDO-" + komas + "k-" + cents + "c";
    }

    public static String formatEasternArabicDigits(String raw) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch >= '0' && ch <= '9') sb.append(EASTERN_DIGITS[ch - '0']);
            else sb.append(ch);
        }
        return sb.toString();
    }

    public static String computePhase4ParityVector() {
        return String.join(
            "|",
            midiToJianpu(new int[]{60, 62, 64, 65, 67, 72}, 0),
            "beams-above",
            formatBhatkhandeSwaras(new int[]{0, 1, 4, 5, 7, 8, 11}),
            "10",
            "Sa-Ma(4:3)",
            "16m-Sam1",
            melakartaSummary(15),
            turkish53EdoCode(17),
            "7D-Shur-150c-SCL",
            "InSen-0,1,5,7,10-ハ",
            "ar:RTL/Music:LTR",
            formatEasternArabicDigits("123")
        );
    }
}
