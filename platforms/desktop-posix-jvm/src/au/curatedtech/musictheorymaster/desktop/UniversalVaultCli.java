package au.curatedtech.musictheorymaster.desktop;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UniversalVaultCli {
    public static final String FORMAT_VERSION = "MTM_SNIPPET_VAULT_V1";
    public static final String TARGET_COMPATIBILITY =
        "macOS,iPadOS,iOS,visionOS,Android,Foldables,DeX,EInk,GrapheneOS,FireOS,ChromeOS,AluminiumOS,AndroidXR,HarmonyOS,Windows-x64-ARM64,Linux-x64-ARM64,SteamOS,FreeBSD,OpenBSD,PWA,WebExtensions-MV3";
    public static final int MAX_ITEMS = 16;
    public static final int MAX_VAULT_BYTES = 65_536;
    public static final int MAX_FIELD_CHARS = 80;
    public static final int MAX_MIDI_NOTES = 24;
    private static final byte LEAF_PREFIX = 0x00;
    private static final byte NODE_PREFIX = 0x01;

    private static final Pattern ID_PATTERN = Pattern.compile("^[a-z0-9_-]{2,40}$");
    private static final Pattern CONTROL_OR_BIDI_PATTERN = Pattern.compile("[\\u0000-\\u001F\\u007F\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069]");
    private static final Pattern PII_PATTERN = Pattern.compile(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|/var/|/tmp/|[A-Za-z]:\\\\|https?://|\\+?\\d[\\d\\s().-]{6,}\\d)",
        Pattern.CASE_INSENSITIVE
    );

    public record Snippet(
        String id,
        String title,
        String keySignature,
        String romanProgression,
        int[] midiNotes,
        int bpm,
        String tag
    ) {}

    public record DesktopRuntimeProfile(
        String platformLabel,
        String archLabel,
        String audioBackend,
        String midiBackend,
        String packagingHint
    ) {}

    private UniversalVaultCli() {}

    public static List<Snippet> starterSnippets() {
        return List.of(
            new Snippet("ii_v_i_jazz", "Jazz ii-V-I Turnaround", "C Major", "ii7 - V7 - Imaj7", new int[]{62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71}, 112, "jazz"),
            new Snippet("andalusian_cadence", "Andalusian Phrygian Descent", "A Minor", "i - bVII - bVI - V7", new int[]{57, 60, 64, 55, 59, 62, 53, 57, 60, 52, 56, 59, 62}, 96, "modal"),
            new Snippet("modal_dorian_vamp", "So What Dorian Vamp", "D Dorian", "i11 - bVII11 - i11", new int[]{50, 55, 60, 65, 69, 48, 53, 58, 63, 67, 50, 55, 60, 65, 69}, 108, "quartal")
        );
    }

    public static DesktopRuntimeProfile resolveDesktopProfile(String osName, String osArch, boolean steamOsHint) {
        String os = (osName == null ? "" : osName).toLowerCase(Locale.US);
        String archRaw = (osArch == null ? "" : osArch).toLowerCase(Locale.US);
        String arch = (archRaw.contains("aarch64") || archRaw.contains("arm64")) ? "ARM64" : "x86_64";

        if (os.contains("win")) {
            return new DesktopRuntimeProfile(
                arch.equals("ARM64") ? "Windows on ARM64" : "Windows Desktop",
                arch,
                "WASAPI Shared/Exclusive",
                "Windows MIDI Services",
                "Portable Java 17 + Edge MV3 Ext"
            );
        }
        if (os.contains("mac")) {
            return new DesktopRuntimeProfile(
                "macOS Desktop",
                arch,
                "Multi-Client CoreAudio",
                "CoreMIDI + IAC Driver",
                "Apple SPM + Safari Ext + Portable JAR"
            );
        }
        if (os.contains("freebsd")) {
            return new DesktopRuntimeProfile(
                "FreeBSD Desktop",
                arch,
                "FreeBSD OSS (/dev/dsp)",
                "UMIDI / JACK",
                "Portable OpenJDK 17+ JAR + Offline PWA"
            );
        }
        if (os.contains("openbsd")) {
            return new DesktopRuntimeProfile(
                "OpenBSD Desktop",
                arch,
                "OpenBSD sndio",
                "sndio MIDI + pledge/unveil",
                "Portable OpenJDK 17+ JAR + Offline PWA"
            );
        }
        if (steamOsHint || os.contains("steamos")) {
            return new DesktopRuntimeProfile(
                "SteamOS / Handheld Linux",
                arch,
                "PipeWire",
                "PipeWire MIDI + Gamepad Focus Nav",
                "Flatpak + steamos-handheld.desktop"
            );
        }
        return new DesktopRuntimeProfile(
            arch.equals("ARM64") ? "Linux ARM64 Desktop" : "Linux x64 Desktop",
            arch,
            "PipeWire / WirePlumber / JACK",
            "PipeWire / ALSA MIDI",
            "Flatpak XDG Portal (No Network)"
        );
    }

    public static String canonicalPayloadString(Snippet s) {
        StringBuilder notes = new StringBuilder();
        for (int i = 0; i < s.midiNotes().length; i++) {
            if (i > 0) notes.append(',');
            notes.append(s.midiNotes()[i]);
        }
        return s.id() + "|" + s.title() + "|" + s.keySignature() + "|" + s.romanProgression() + "|" + notes + "|" + s.bpm() + "|" + s.tag();
    }

    public static byte[] hashLeaf(String label, byte[] payload) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(LEAF_PREFIX);
            md.update(label.getBytes(StandardCharsets.UTF_8));
            md.update((byte) 0x00);
            md.update(payload);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static byte[] hashInternal(byte[] left32, byte[] right32) {
        if (left32.length != 32 || right32.length != 32) {
            throw new IllegalArgumentException("Expected 32-byte Merkle node hashes.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(NODE_PREFIX);
            md.update(left32);
            md.update(right32);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Snippet validateSnippet(Snippet raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Snippet cannot be null.");
        }
        String id = raw.id() == null ? "" : raw.id().trim();
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid snippet id: " + id);
        }
        String title = raw.title() == null ? "" : raw.title().trim();
        String keySig = raw.keySignature() == null ? "" : raw.keySignature().trim();
        String roman = raw.romanProgression() == null ? "" : raw.romanProgression().trim();
        String tag = raw.tag() == null ? "" : raw.tag().trim();

        for (String field : List.of(title, keySig, roman, tag)) {
            if (field.isEmpty() || field.length() > MAX_FIELD_CHARS) {
                throw new IllegalArgumentException("Field length out of 1.." + MAX_FIELD_CHARS + " bounds in: " + id);
            }
            if (field.indexOf('|') >= 0 || CONTROL_OR_BIDI_PATTERN.matcher(field).find() || PII_PATTERN.matcher(field).find()) {
                throw new IllegalArgumentException("Blocked disallowed delimiter, control char, path, URL, or PII in: " + id);
            }
        }
        int[] notes = raw.midiNotes();
        if (notes == null || notes.length == 0 || notes.length > MAX_MIDI_NOTES) {
            throw new IllegalArgumentException("MIDI note count must be 1.." + MAX_MIDI_NOTES + " in: " + id);
        }
        for (int m : notes) {
            if (m < 21 || m > 108) {
                throw new IllegalArgumentException("Out-of-range MIDI pitch in snippet: " + id);
            }
        }
        if (raw.bpm() < 30 || raw.bpm() > 240) {
            throw new IllegalArgumentException("BPM out of 30..240 bounds in snippet: " + id);
        }
        return new Snippet(id, title, keySig, roman, notes.clone(), raw.bpm(), tag);
    }

    public static String computeMerkleRootHex(List<Snippet> snippets) {
        if (snippets == null || snippets.isEmpty() || snippets.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Snippet count must be 1.." + MAX_ITEMS);
        }
        Set<String> seenIds = new HashSet<>();
        List<byte[]> level = new ArrayList<>(snippets.size());
        for (Snippet raw : snippets) {
            Snippet s = validateSnippet(raw);
            if (!seenIds.add(s.id())) {
                throw new IllegalArgumentException("Duplicate snippet id: " + s.id());
            }
            byte[] payload = canonicalPayloadString(s).getBytes(StandardCharsets.UTF_8);
            level.add(hashLeaf(s.id() + ".snippet", payload));
        }
        while (level.size() > 1) {
            List<byte[]> padded = new ArrayList<>(level);
            if ((padded.size() % 2) == 1) {
                padded.add(padded.get(padded.size() - 1));
            }
            List<byte[]> next = new ArrayList<>(padded.size() / 2);
            for (int i = 0; i < padded.size(); i += 2) {
                next.add(hashInternal(padded.get(i), padded.get(i + 1)));
            }
            level = next;
        }
        return toHex(level.get(0));
    }

    public static String encodeVaultJson(List<Snippet> snippets) {
        List<Snippet> validated = new ArrayList<>(snippets.size());
        for (Snippet raw : snippets) {
            validated.add(validateSnippet(raw));
        }
        String rootHex = computeMerkleRootHex(validated);
        StringBuilder sb = new StringBuilder(1024);
        sb.append("{\n");
        sb.append("  \"formatVersion\": \"").append(FORMAT_VERSION).append("\",\n");
        sb.append("  \"targetCompatibility\": \"").append(escapeJson(TARGET_COMPATIBILITY)).append("\",\n");
        sb.append("  \"merkleRootHex\": \"").append(rootHex).append("\",\n");
        sb.append("  \"snippets\": [\n");
        for (int i = 0; i < validated.size(); i++) {
            Snippet s = validated.get(i);
            sb.append("    {\n");
            sb.append("      \"id\": \"").append(escapeJson(s.id())).append("\",\n");
            sb.append("      \"title\": \"").append(escapeJson(s.title())).append("\",\n");
            sb.append("      \"keySignature\": \"").append(escapeJson(s.keySignature())).append("\",\n");
            sb.append("      \"romanProgression\": \"").append(escapeJson(s.romanProgression())).append("\",\n");
            sb.append("      \"midiNotes\": [");
            for (int n = 0; n < s.midiNotes().length; n++) {
                if (n > 0) sb.append(", ");
                sb.append(s.midiNotes()[n]);
            }
            sb.append("],\n");
            sb.append("      \"bpm\": ").append(s.bpm()).append(",\n");
            sb.append("      \"tag\": \"").append(escapeJson(s.tag())).append("\"\n");
            sb.append("    }");
            if (i + 1 < validated.size()) sb.append(',');
            sb.append('\n');
        }
        sb.append("  ]\n}\n");
        String out = sb.toString();
        if (out.getBytes(StandardCharsets.UTF_8).length > MAX_VAULT_BYTES) {
            throw new IllegalArgumentException("Vault JSON exceeds " + MAX_VAULT_BYTES + " bytes.");
        }
        return out;
    }

    public static List<Snippet> decodeAndVerifyVaultJson(String json) {
        if (json == null || json.isEmpty()) {
            throw new IllegalArgumentException("Vault JSON is empty.");
        }
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_VAULT_BYTES) {
            throw new IllegalArgumentException("Vault JSON exceeds " + MAX_VAULT_BYTES + " bytes.");
        }
        if (PII_PATTERN.matcher(json).find()) {
            throw new IllegalArgumentException("Blocked disallowed path, URL, email, or phone PII in imported vault.");
        }
        String fmt = extractJsonString(json, "formatVersion");
        if (!FORMAT_VERSION.equals(fmt)) {
            throw new IllegalArgumentException("Unsupported formatVersion: " + fmt);
        }
        String declaredHex = extractJsonString(json, "merkleRootHex");
        byte[] declaredBytes = decodeHex32(declaredHex);
        if (declaredBytes == null) {
            throw new IllegalArgumentException("Invalid 64-hex merkleRootHex.");
        }
        Matcher arrStart = Pattern.compile("\"snippets\"\\s*:\\s*\\[").matcher(json);
        if (!arrStart.find()) {
            throw new IllegalArgumentException("Missing snippets array.");
        }
        int openIdx = arrStart.end() - 1;
        int closeIdx = findMatchingBracketEnd(json, openIdx);
        if (closeIdx <= openIdx) {
            throw new IllegalArgumentException("Malformed snippets array.");
        }
        String arrayBody = json.substring(openIdx + 1, closeIdx);
        Matcher objMatcher = Pattern.compile("\\{([^{}]{1,2000})\\}", Pattern.DOTALL).matcher(arrayBody);
        List<Snippet> parsed = new ArrayList<>();
        while (objMatcher.find()) {
            String block = objMatcher.group(1);
            String id = requireJsonString(block, "id");
            String title = requireJsonString(block, "title");
            String keySig = requireJsonString(block, "keySignature");
            String roman = requireJsonString(block, "romanProgression");
            String tag = requireJsonString(block, "tag");
            Matcher bpmM = Pattern.compile("\"bpm\"\\s*:\\s*(\\d{1,4})(?=\\s*[,}])").matcher(block);
            if (!bpmM.find()) {
                throw new IllegalArgumentException("Missing or non-integer bpm in: " + id);
            }
            int bpm = Integer.parseInt(bpmM.group(1));
            Matcher notesM = Pattern.compile("\"midiNotes\"\\s*:\\s*\\[([^\\]]{1,256})\\]").matcher(block);
            if (!notesM.find()) {
                throw new IllegalArgumentException("Missing midiNotes in: " + id);
            }
            String[] parts = notesM.group(1).split(",");
            int[] notes = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                notes[i] = Integer.parseInt(parts[i].trim());
            }
            parsed.add(validateSnippet(new Snippet(id, title, keySig, roman, notes, bpm, tag)));
        }
        if (parsed.isEmpty() || parsed.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Snippet count out of 1.." + MAX_ITEMS + " bounds.");
        }
        String actualHex = computeMerkleRootHex(parsed);
        byte[] actualBytes = decodeHex32(actualHex);
        if (actualBytes == null || !MessageDigest.isEqual(declaredBytes, actualBytes)) {
            throw new IllegalArgumentException("Universal Snippet Vault Merkle verification failed.");
        }
        return parsed;
    }

    private static int findMatchingBracketEnd(String s, int openIdx) {
        int depth = 0;
        boolean inString = false;
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
            } else {
                if (c == '"') {
                    inString = true;
                } else if (c == '[') {
                    depth++;
                } else if (c == ']') {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return -1;
    }

    private static String requireJsonString(String src, String key) {
        String v = extractJsonString(src, key);
        if (v == null) throw new IllegalArgumentException("Missing JSON field: " + key);
        return v;
    }

    private static String extractJsonString(String src, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(src);
        if (!m.find()) return null;
        return unescapeJson(m.group(1));
    }

    private static String escapeJson(String raw) {
        StringBuilder sb = new StringBuilder(raw.length() + 4);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String unescapeJson(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char n = raw.charAt(i + 1);
                switch (n) {
                    case '\\', '"' -> sb.append(n);
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    default -> sb.append(n);
                }
                i++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static byte[] decodeHex32(String hex) {
        if (hex == null) return null;
        String clean = hex.trim().toLowerCase(Locale.US);
        if (clean.length() != 64) return null;
        byte[] out = new byte[32];
        for (int i = 0; i < 32; i++) {
            int hi = Character.digit(clean.charAt(i * 2), 16);
            int lo = Character.digit(clean.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    public static byte[] encodeNotesToMidi(int[] notes, int bpm) {
        int[] safeNotes = (notes == null || notes.length == 0) ? new int[]{60} : notes;
        int safeBpm = Math.max(30, Math.min(240, bpm));
        int usPerQuarter = 60_000_000 / safeBpm;
        ByteArrayOutputStream track = new ByteArrayOutputStream();
        track.writeBytes(new byte[]{0x00, (byte) 0xFF, 0x51, 0x03, (byte) ((usPerQuarter >>> 16) & 0xFF), (byte) ((usPerQuarter >>> 8) & 0xFF), (byte) (usPerQuarter & 0xFF)});
        track.writeBytes(new byte[]{0x00, (byte) 0xC0, 0x00});
        for (int i = 0; i < Math.min(64, safeNotes.length); i++) {
            int n = Math.max(21, Math.min(108, safeNotes[i]));
            track.writeBytes(new byte[]{0x00, (byte) 0x90, (byte) n, 88});
            track.writeBytes(new byte[]{(byte) 0x83, 0x60, (byte) 0x80, (byte) n, 0x00});
        }
        track.writeBytes(new byte[]{0x00, (byte) 0xFF, 0x2F, 0x00});
        byte[] trk = track.toByteArray();
        ByteArrayOutputStream out = new ByteArrayOutputStream(22 + trk.length);
        out.writeBytes(new byte[]{0x4D, 0x54, 0x68, 0x64, 0, 0, 0, 6, 0, 0, 0, 1, 0x01, (byte) 0xE0});
        out.writeBytes(new byte[]{0x4D, 0x54, 0x72, 0x6B, (byte) ((trk.length >>> 24) & 0xFF), (byte) ((trk.length >>> 16) & 0xFF), (byte) ((trk.length >>> 8) & 0xFF), (byte) (trk.length & 0xFF)});
        out.writeBytes(trk);
        return out.toByteArray();
    }

    public static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.US, "%02x", b & 0xFF));
        }
        return sb.toString();
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && "--phase1-check".equals(args[0])) {
            System.out.println("JVM_PHASE1_PARITY=" + Phase1PedagogyEngine.computePhase1ParityVector());
            return;
        }
        if (args.length > 0 && "--phase2-check".equals(args[0])) {
            System.out.println("JVM_PHASE2_PARITY=" + Phase2SongwritingEngine.computePhase2ParityVector());
            return;
        }
        if (args.length > 0 && "--phase3-check".equals(args[0])) {
            System.out.println("JVM_PHASE3_PARITY=" + Phase3ExamsBrailleEngine.computePhase3ParityVector());
            return;
        }
        if (args.length > 0 && "--phase4-check".equals(args[0])) {
            System.out.println("JVM_PHASE4_PARITY=" + Phase4GlobalMusicologyEngine.computePhase4ParityVector());
            return;
        }
        if (args.length > 0 && "--phase5-check".equals(args[0])) {
            System.out.println("JVM_PHASE5_PARITY=" + Phase5HardwareMidi2Engine.computePhase5ParityVector());
            return;
        }
        if (args.length > 0 && "--phase6-check".equals(args[0])) {
            System.out.println("JVM_PHASE6_PARITY=" + Phase6AudioDspCurriculumEngine.computePhase6ParityVector());
            return;
        }
        if (args.length > 0 && "--phase7-check".equals(args[0])) {
            System.out.println("JVM_PHASE7_PARITY=" + Phase7CreatorMusicologyXrEngine.computePhase7ParityVector());
            return;
        }
        if (args.length > 0 && "--phase8-check".equals(args[0])) {
            System.out.println("JVM_PHASE8_PARITY=" + Phase8FamilySafeEngine.computePhase8ParityVector());
            return;
        }
        if (args.length > 0 && "--phase9-check".equals(args[0])) {
            System.out.println("JVM_PHASE9_PARITY=" + Phase9LifecycleFamilyEngine.computePhase9ParityVector());
            return;
        }
        if (args.length > 0 && "--phase10-check".equals(args[0])) {
            System.out.println("JVM_PHASE10_PARITY=" + Phase10StudioPedagogyEngine.computePhase10ParityVector());
            return;
        }
        if (args.length > 0 && "--phase11-check".equals(args[0])) {
            System.out.println("JVM_PHASE11_PARITY=" + Phase11GlobalStudioEngine.computePhase11ParityVector());
            return;
        }
        if (args.length > 0 && "--phase12-check".equals(args[0])) {
            System.out.println("JVM_PHASE12_PARITY=" + Phase12GlobalStudioEngine.computePhase12ParityVector());
            return;
        }
        if (args.length > 0 && "--phase13-check".equals(args[0])) {
            System.out.println("JVM_PHASE13_PARITY=" + Phase13GlobalStudioEngine.computePhase13ParityVector());
            return;
        }
        if (args.length > 0 && "--phase14-check".equals(args[0])) {
            System.out.println("JVM_PHASE14_PARITY=" + Phase14GlobalStudioEngine.computePhase14ParityVector());
            return;
        }
        if (args.length > 0 && "--phase15-check".equals(args[0])) {
            System.out.println("JVM_PHASE15_PARITY=" + Phase15GlobalStudioEngine.computePhase15ParityVector());
            return;
        }
        if (args.length > 0 && "--phase16-check".equals(args[0])) {
            System.out.println("JVM_PHASE16_PARITY=" + Phase16GlobalStudioEngine.computePhase16ParityVector());
            return;
        }
        if (args.length > 0 && "--phase17-check".equals(args[0])) {
            System.out.println("JVM_PHASE17_PARITY=" + Phase17GlobalStudioEngine.computePhase17ParityVector());
            return;
        }
        if (args.length > 0 && "--phase18-check".equals(args[0])) {
            System.out.println("JVM_PHASE18_PARITY=" + Phase18GlobalStudioEngine.computePhase18ParityVector());
            return;
        }
        if (args.length > 0 && "--phase19-check".equals(args[0])) {
            System.out.println("JVM_PHASE19_PARITY=" + Phase19GlobalStudioEngine.computePhase19ParityVector());
            return;
        }
        if (args.length > 0 && "--phase20-check".equals(args[0])) {
            System.out.println("JVM_PHASE20_PARITY=" + Phase20GlobalStudioEngine.computePhase20ParityVector());
            return;
        }
        if (args.length > 0 && "--phase21-check".equals(args[0])) {
            System.out.println("JVM_PHASE21_PARITY=" + Phase21GlobalStudioEngine.computePhase21ParityVector());
            return;
        }
        if (args.length > 0 && "--phase22-check".equals(args[0])) {
            System.out.println("JVM_PHASE22_PARITY=" + Phase22GlobalStudioEngine.computePhase22ParityVector());
            return;
        }
        if (args.length > 0 && "--phase23-check".equals(args[0])) {
            System.out.println("JVM_PHASE23_PARITY=" + Phase23GlobalStudioEngine.computePhase23ParityVector());
            return;
        }
        if (args.length > 0 && "--phase24-check".equals(args[0])) {
            System.out.println("JVM_PHASE24_PARITY=" + Phase24GlobalStudioEngine.computePhase24ParityVector());
            return;
        }
        if (args.length > 0 && "--phase25-check".equals(args[0])) {
            System.out.println("JVM_PHASE25_PARITY=" + Phase25GlobalStudioEngine.computePhase25ParityVector());
            return;
        }
        if (args.length > 0 && "--phase26-check".equals(args[0])) {
            System.out.println("JVM_PHASE26_PARITY=" + Phase26GlobalStudioEngine.computePhase26ParityVector());
            return;
        }
        if (args.length > 0 && "--phase27-check".equals(args[0])) {
            System.out.println("JVM_PHASE27_PARITY=" + Phase27GlobalStudioEngine.computePhase27ParityVector());
            return;
        }
        if (args.length > 0 && "--phase28-check".equals(args[0])) {
            System.out.println("JVM_PHASE28_PARITY=" + Phase28GlobalStudioEngine.computePhase28ParityVector());
            return;
        }
        if (args.length > 0 && "--phase29-check".equals(args[0])) {
            System.out.println("JVM_PHASE29_PARITY=" + Phase29GlobalStudioEngine.computePhase29ParityVector());
            return;
        }
        if (args.length > 0 && "--phase30-check".equals(args[0])) {
            System.out.println("JVM_PHASE30_PARITY=" + Phase30GlobalStudioEngine.computePhase30ParityVector());
            return;
        }
        if (args.length > 0 && "--phase31-check".equals(args[0])) {
            System.out.println("JVM_PHASE31_PARITY=" + Phase31GlobalStudioEngine.computePhase31ParityVector());
            return;
        }
        if (args.length > 0 && "--phase32-check".equals(args[0])) {
            System.out.println("JVM_PHASE32_PARITY=" + Phase32GlobalStudioEngine.computePhase32ParityVector());
            return;
        }
        if (args.length > 0 && "--phase33-check".equals(args[0])) {
            System.out.println("JVM_PHASE33_PARITY=" + Phase33GlobalStudioEngine.computePhase33ParityVector());
            return;
        }
        if (args.length > 0 && "--phase34-check".equals(args[0])) {
            System.out.println("JVM_PHASE34_PARITY=" + Phase34GlobalStudioEngine.computePhase34ParityVector());
            return;
        }
        if (args.length > 0 && "--phase35-check".equals(args[0])) {
            System.out.println("JVM_PHASE35_PARITY=" + Phase35GlobalStudioEngine.computePhase35ParityVector());
            return;
        }
        if (args.length > 0 && "--phase36-check".equals(args[0])) {
            System.out.println("JVM_PHASE36_PARITY=" + Phase36GlobalStudioEngine.computePhase36ParityVector());
            return;
        }
        if (args.length > 0 && "--phase37-check".equals(args[0])) {
            System.out.println("JVM_PHASE37_PARITY=" + Phase37GlobalStudioEngine.computePhase37ParityVector());
            return;
        }
        if (args.length > 0 && "--phase38-check".equals(args[0])) {
            System.out.println("JVM_PHASE38_PARITY=" + Phase38GlobalStudioEngine.computePhase38ParityVector());
            return;
        }
        if (args.length > 0 && "--first50-check".equals(args[0])) {
            System.out.println("JVM_FIRST50_PARITY=" + First50ExpansionEngine.computeFirst50ParityVector());
            return;
        }
        if (args.length > 0 && "--final46-check".equals(args[0])) {
            System.out.println("JVM_FINAL46_PARITY=" + Final46ExpansionEngine.computeFinal46ParityVector());
            return;
        }
        if (args.length > 0 && "--export".equals(args[0])) {
            System.out.print(encodeVaultJson(starterSnippets()));
            return;
        }
        if (args.length >= 2 && "--verify".equals(args[0])) {
            Path p = Path.of(args[1]);
            byte[] raw = Files.readAllBytes(p);
            if (raw.length > MAX_VAULT_BYTES) {
                throw new IllegalArgumentException("File exceeds " + MAX_VAULT_BYTES + " byte limit.");
            }
            List<Snippet> verified = decodeAndVerifyVaultJson(new String(raw, StandardCharsets.UTF_8));
            String root = computeMerkleRootHex(verified);
            System.out.println("VERIFIED_OK root=" + root + " snippets=" + verified.size());
            return;
        }
        if (args.length >= 2 && "--export-midi".equals(args[0])) {
            Snippet first = starterSnippets().get(0);
            Files.write(Path.of(args[1]), encodeNotesToMidi(first.midiNotes(), first.bpm()));
            System.out.println("EXPORTED_MIDI=" + args[1]);
            return;
        }
        String root = computeMerkleRootHex(starterSnippets());
        boolean steam = System.getenv("SteamDeck") != null;
        DesktopRuntimeProfile profile = resolveDesktopProfile(System.getProperty("os.name"), System.getProperty("os.arch"), steam);
        System.out.println("DESKTOP_PLATFORM=" + profile.platformLabel() + " (" + profile.archLabel() + ")");
        System.out.println("DESKTOP_AUDIO=" + profile.audioBackend());
        System.out.println("JVM_STARTER_VAULT_MERKLE_ROOT=" + root);
    }
}
