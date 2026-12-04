package au.curatedtech.musictheorymaster.desktop;

import java.util.Arrays;
import java.util.Locale;

public final class Phase5HardwareMidi2Engine {
    public static final String EXPECTED_PHASE5_PARITY =
        "BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60";

    private static final String[] PITCH_LABELS = {"C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"};
    private static final String[] INTERVAL_NAMES = {
        "perfect unison", "minor second", "major second", "minor third", "major third",
        "perfect fourth", "tritone", "perfect fifth", "minor sixth", "major sixth",
        "minor seventh", "major seventh", "perfect octave",
    };
    private static final String[] WIDGET_CODES = {
        "ii7->V7->I", "vii°7->I", "IV->iv->I", "V7/V->V", "bVI->bVII->I", "i->V7->i",
    };

    private Phase5HardwareMidi2Engine() {}

    public static String calibrateBluetoothA2dpToken(int[] tapDeltas) {
        int[] copy = new int[tapDeltas.length];
        for (int i = 0; i < tapDeltas.length; i++) {
            copy[i] = Math.max(0, Math.min(450, tapDeltas[i]));
        }
        Arrays.sort(copy);
        int start = copy.length >= 4 ? 1 : 0;
        int end = copy.length >= 4 ? copy.length - 1 : copy.length;
        int sum = 0;
        for (int i = start; i < end; i++) sum += copy[i];
        int avg = (end > start) ? (sum / (end - start)) : 0;
        return "BT-" + avg + "ms-" + (avg >= 45 ? "EchoMute" : "EchoLive");
    }

    public static String encodeMidi2NoteOnUmpToken(int group, int channel, int note, int velocity16) {
        int w0 = (0x4 << 28) | ((group & 0xF) << 24) | (0x9 << 20) | ((channel & 0xF) << 16) | ((note & 0x7F) << 8);
        int w1 = (velocity16 & 0xFFFF) << 16;
        String hex = String.format(Locale.US, "%08X%08X", w0, w1);
        int decodedNote = (w0 >>> 8) & 0x7F;
        return "UMP64-" + hex + "-N" + decodedNote;
    }

    public static String computePhase5ParityVector() {
        String t1 = calibrateBluetoothA2dpToken(new int[]{142, 148, 145, 195, 110});

        StringBuilder steps = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            if (i % 2 == 0 || i % 3 == 0) {
                if (steps.length() > 0) steps.append(',');
                steps.append(i);
            }
        }
        String t2 = "3x2-" + steps + "-HapticSilent";
        String t3 = "Tabletop-408/" + (432 - 408) + "/" + (840 - 432) + "dp";

        int beatTenths = ((300 - 100) * 4 * 10) / 400;
        int staffOff = (160 - 140) / 5;
        String hubKey = PITCH_LABELS[(2 * 7) % 12];
        String t4 = "Stylus-B" + (beatTenths / 10) + "." + (beatTenths % 10) + "-S+" + staffOff + "-Hub" + hubKey;

        long beats = (900_000L * 80L) / 60_000L;
        String t5 = "Wake45m-" + beats + "b";
        String t6 = "Commuter-4s-" + INTERVAL_NAMES[8];
        int wIdx = (int) (((20791L % WIDGET_CODES.length) + WIDGET_CODES.length) % WIDGET_CODES.length);
        String t7 = "Widget-Due3-" + WIDGET_CODES[wIdx];
        String t8 = encodeMidi2NoteOnUmpToken(0, 0, 60, 0xC000);

        return String.join("|", t1, t2, t3, t4, t5, t6, t7, t8);
    }
}
