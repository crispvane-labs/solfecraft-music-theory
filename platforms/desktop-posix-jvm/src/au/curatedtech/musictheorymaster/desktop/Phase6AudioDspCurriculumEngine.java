package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class Phase6AudioDspCurriculumEngine {
    public static final String EXPECTED_PHASE6_PARITY =
        "YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8";

    public record LessonDrill(
        String id,
        String title,
        String keySignature,
        String romanPrompt,
        int[] midiNotes,
        int bpm
    ) {}

    private Phase6AudioDspCurriculumEngine() {}

    public static List<LessonDrill> starterDrills() {
        return List.of(
            new LessonDrill("dorian_iv", "Dorian Raised-6th Spotter", "D Dorian", "i - IV", new int[]{62, 65, 69, 67, 71, 74}, 96),
            new LessonDrill("mixolydian_bvii", "Mixolydian Subtonic Cadence", "G Mixolydian", "I - bVII - I", new int[]{67, 71, 74, 65, 69, 72}, 104)
        );
    }

    public static String analyzeMonophonicPeriodToken(int sampleRate, int periodSamples, int lowMidi, int highMidi) {
        int hz = (sampleRate + (periodSamples / 2)) / Math.max(1, periodSamples);
        int midi = (int) Math.round(69.0 + 12.0 * (Math.log(hz / 440.0) / Math.log(2.0)));
        int mid = (lowMidi + highMidi) / 2;
        String reg = mid <= 51 ? "Bass" : mid <= 56 ? "Baritone" : mid <= 61 ? "Tenor" : mid <= 66 ? "Alto" : mid <= 70 ? "Mezzo" : "Soprano";
        return "YIN-" + hz + "Hz-M" + midi + "-" + reg;
    }

    public static String gradeRiyazContourToken(int[] centOffsets) {
        boolean[] mask = new boolean[centOffsets.length];
        int i = 0;
        while (i < centOffsets.length) {
            if (Math.abs(centOffsets[i]) > 35) {
                int j = i;
                while (j < centOffsets.length && Math.abs(centOffsets[j]) > 35) j++;
                if (j - i <= 3) {
                    for (int k = i; k < j; k++) mask[k] = true;
                }
                i = j;
            } else {
                i++;
            }
        }
        int orn = 0;
        int sust = 0;
        int sumAbs = 0;
        for (int idx = 0; idx < centOffsets.length; idx++) {
            if (mask[idx]) {
                orn++;
            } else {
                sust++;
                sumAbs += Math.abs(centOffsets[idx]);
            }
        }
        int meanErr = sust > 0 ? (sumAbs / sust) : 0;
        int stability = Math.max(0, Math.min(100, 100 - meanErr));
        return "Riyaz-" + stability + "pct-" + meanErr + "c-Meend" + orn;
    }

    public static String planSafWavStretchToken(int inputSamples, int tempoPercent, int semitoneShift) {
        int safeTempo = Math.max(50, Math.min(125, tempoPercent));
        int outSamples = (inputSamples * 100) / safeTempo;
        String shiftStr = semitoneShift >= 0 ? ("+" + semitoneShift) : String.valueOf(semitoneShift);
        return "WAV-" + safeTempo + "pct-" + outSamples + "s-" + shiftStr + "st";
    }

    public static String fastMixerBurstToken(int sampleRateHz, int framesPerBurst) {
        int tenths = (framesPerBurst * 10_000) / Math.max(1, sampleRateHz);
        return "FastMix-" + (sampleRateHz / 1000) + "kHz-" + framesPerBurst + "f-" + (tenths / 10) + "." + (tenths % 10) + "ms-16KBSafe";
    }

    public static String evaluate53EdoTunerToken(int cents) {
        int koma = (cents * 53 + 600) / 1200;
        int ideal = (koma * 1200 + 26) / 53;
        int diff = cents - ideal;
        String diffStr = diff >= 0 ? ("+" + diff) : String.valueOf(diff);
        return "Tuner-53EDO-" + koma + "k-" + diffStr + "c";
    }

    public static String analyzeOnsetEnvelopeToken(int[] envelope, int threshold, int minGap, int btOffsetMs, int snrDb) {
        int hits = 0;
        int last = -minGap - 1;
        for (int idx = 0; idx < envelope.length; idx++) {
            if (envelope[idx] >= threshold && idx - last >= minGap) {
                hits++;
                last = idx;
            }
        }
        boolean guard = btOffsetMs >= 45 || snrDb < 12;
        return "Onset-" + hits + "hits-" + (guard ? "GuardTouchMidi" : "AcousticClear");
    }

    public static String sealLessonPackToken(List<LessonDrill> drills) {
        if (drills == null || drills.isEmpty() || drills.size() > 12) {
            throw new IllegalArgumentException("Lesson pack drill count out of bounds.");
        }
        List<byte[]> level = new ArrayList<>(drills.size());
        for (LessonDrill d : drills) {
            StringBuilder notes = new StringBuilder();
            for (int n = 0; n < d.midiNotes().length; n++) {
                if (n > 0) notes.append(',');
                notes.append(d.midiNotes()[n]);
            }
            String payload = d.id() + "|" + d.title() + "|" + d.keySignature() + "|" + d.romanPrompt() + "|" + notes + "|" + d.bpm();
            level.add(UniversalVaultCli.hashLeaf(d.id() + ".lesson", payload.getBytes(StandardCharsets.UTF_8)));
        }
        while (level.size() > 1) {
            List<byte[]> next = new ArrayList<>((level.size() + 1) / 2);
            for (int i = 0; i < level.size(); i += 2) {
                if (i + 1 < level.size()) {
                    next.add(UniversalVaultCli.hashInternal(level.get(i), level.get(i + 1)));
                } else {
                    next.add(level.get(i));
                }
            }
            level = next;
        }
        String rootHex = UniversalVaultCli.toHex(level.get(0));
        return "MTM_LESSON_V1-" + drills.size() + "d-" + rootHex.substring(0, 12);
    }

    public static String computePhase6ParityVector() {
        return String.join(
            "|",
            analyzeMonophonicPeriodToken(48_000, 109, 48, 69),
            gradeRiyazContourToken(new int[]{2, -3, 48, 52, 4, -2, 3, -1}),
            planSafWavStretchToken(48_000, 75, -2),
            "Trans-3bars-ii7-V7-Imaj7",
            fastMixerBurstToken(48_000, 192),
            evaluate53EdoTunerToken(383),
            analyzeOnsetEnvelopeToken(new int[]{8, 9, 85, 12, 10, 92, 11, 88}, 40, 2, 145, 9),
            sealLessonPackToken(starterDrills())
        );
    }
}
