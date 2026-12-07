package au.curatedtech.musictheorymaster.desktop;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public final class UniversalVaultCliTest {
    public static void main(String[] args) {
        String root = UniversalVaultCli.computeMerkleRootHex(UniversalVaultCli.starterSnippets());
        System.out.println("JVM_STARTER_VAULT_MERKLE_ROOT=" + root);
        if (root.length() != 64) {
            throw new AssertionError("Expected 64-char root hash");
        }

        // Verify constant-time change on 1-bit flip
        List<UniversalVaultCli.Snippet> mutated = List.of(
            new UniversalVaultCli.Snippet("ii_v_i_jazz", "Jazz ii-V-I Turnaround", "C Major", "ii7 - V7 - Imaj7", new int[]{62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71}, 113, "jazz"),
            UniversalVaultCli.starterSnippets().get(1),
            UniversalVaultCli.starterSnippets().get(2)
        );
        String tamperedRoot = UniversalVaultCli.computeMerkleRootHex(mutated);
        if (MessageDigest.isEqual(root.getBytes(StandardCharsets.UTF_8), tamperedRoot.getBytes(StandardCharsets.UTF_8))) {
            throw new AssertionError("Root must change on 1-bit tamper");
        }

        // Verify PII gate rejects email and paths
        boolean rejectedPii = false;
        try {
            UniversalVaultCli.computeMerkleRootHex(List.of(
                new UniversalVaultCli.Snippet("bad_pii", "user@example.com", "C Major", "I-V", new int[]{60, 64, 67}, 100, "test")
            ));
        } catch (IllegalArgumentException expected) {
            rejectedPii = true;
        }
        if (!rejectedPii) throw new AssertionError("PII email was not rejected");

        // Verify Windows ARM64, Linux ARM64, SteamOS, FreeBSD, OpenBSD resolvers
        var winArm = UniversalVaultCli.resolveDesktopProfile("Windows 11", "aarch64", false);
        var linArm = UniversalVaultCli.resolveDesktopProfile("Linux", "aarch64", false);
        var steam = UniversalVaultCli.resolveDesktopProfile("Linux", "amd64", true);
        var fbsd = UniversalVaultCli.resolveDesktopProfile("FreeBSD", "amd64", false);
        var obsd = UniversalVaultCli.resolveDesktopProfile("OpenBSD", "amd64", false);

        if (!winArm.platformLabel().contains("ARM64") || !linArm.audioBackend().contains("PipeWire") ||
            !steam.platformLabel().contains("SteamOS") || !fbsd.audioBackend().contains("OSS") ||
            !obsd.audioBackend().contains("sndio")) {
            throw new AssertionError("Desktop profile resolution mismatch");
        }

        byte[] midi = UniversalVaultCli.encodeNotesToMidi(new int[]{60, 64, 67}, 30);
        if (midi.length < 22 || midi[0] != 'M' || midi[1] != 'T' || midi[2] != 'h' || midi[3] != 'd') {
            throw new AssertionError("Invalid SMF MIDI header");
        }

        // JSON vault roundtrip, tamper detection & validation parity
        String vaultJson = UniversalVaultCli.encodeVaultJson(UniversalVaultCli.starterSnippets());
        List<UniversalVaultCli.Snippet> decoded = UniversalVaultCli.decodeAndVerifyVaultJson(vaultJson);
        if (decoded.size() != 3 || !decoded.get(0).id().equals("ii_v_i_jazz")) {
            throw new AssertionError("Vault JSON roundtrip mismatch");
        }
        boolean caughtTamper = false;
        try {
            UniversalVaultCli.decodeAndVerifyVaultJson(vaultJson.replace("\"bpm\": 112", "\"bpm\": 113"));
        } catch (IllegalArgumentException expected) {
            caughtTamper = true;
        }
        if (!caughtTamper) throw new AssertionError("Tampered vault was not rejected");

        for (UniversalVaultCli.Snippet bad : List.of(
            new UniversalVaultCli.Snippet("bad_pipe", "A|B", "C Major", "I-V", new int[]{60, 64, 67}, 100, "test"),
            new UniversalVaultCli.Snippet("bad_tag", "Clean", "C Major", "I-V", new int[]{60, 64, 67}, 100, "user@example.com"),
            new UniversalVaultCli.Snippet("ii_v_i_jazz", "Dup", "C Major", "I-V", new int[]{60, 64, 67}, 100, "test")
        )) {
            boolean rejected = false;
            try {
                List<UniversalVaultCli.Snippet> list = bad.id().equals("ii_v_i_jazz")
                    ? List.of(UniversalVaultCli.starterSnippets().get(0), bad)
                    : List.of(bad);
                UniversalVaultCli.computeMerkleRootHex(list);
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            if (!rejected) throw new AssertionError("Invalid snippet accepted: " + bad.id());
        }

        String p1 = Phase1PedagogyEngine.computePhase1ParityVector();
        System.out.println("JVM_PHASE1_PARITY=" + p1);
        if (!"H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9".equals(p1)) {
            throw new AssertionError("Phase 1 JVM parity mismatch: " + p1);
        }
        if (Math.abs(Phase1PedagogyEngine.SENSORY_CALM_GAIN - 0.65) > 0.001) {
            throw new AssertionError("Sensory calm gain mismatch");
        }

        String p2 = Phase2SongwritingEngine.computePhase2ParityVector();
        System.out.println("JVM_PHASE2_PARITY=" + p2);
        if (!"Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii".equals(p2)) {
            throw new AssertionError("Phase 2 JVM parity mismatch: " + p2);
        }

        String p3 = Phase3ExamsBrailleEngine.computePhase3ParityVector();
        System.out.println("JVM_PHASE3_PARITY=" + p3);
        if (!"Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64".equals(p3)) {
            throw new AssertionError("Phase 3 JVM parity mismatch: " + p3);
        }

        String p4 = Phase4GlobalMusicologyEngine.computePhase4ParityVector();
        System.out.println("JVM_PHASE4_PARITY=" + p4);
        if (!"1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣".equals(p4)) {
            throw new AssertionError("Phase 4 JVM parity mismatch: " + p4);
        }

        String p5 = Phase5HardwareMidi2Engine.computePhase5ParityVector();
        System.out.println("JVM_PHASE5_PARITY=" + p5);
        if (!Phase5HardwareMidi2Engine.EXPECTED_PHASE5_PARITY.equals(p5)) {
            throw new AssertionError("Phase 5 JVM parity mismatch: " + p5);
        }

        String p6 = Phase6AudioDspCurriculumEngine.computePhase6ParityVector();
        System.out.println("JVM_PHASE6_PARITY=" + p6);
        if (!Phase6AudioDspCurriculumEngine.EXPECTED_PHASE6_PARITY.equals(p6)) {
            throw new AssertionError("Phase 6 JVM parity mismatch: " + p6);
        }

        String p7 = Phase7CreatorMusicologyXrEngine.computePhase7ParityVector();
        System.out.println("JVM_PHASE7_PARITY=" + p7);
        if (!Phase7CreatorMusicologyXrEngine.EXPECTED_PHASE7_PARITY.equals(p7)) {
            throw new AssertionError("Phase 7 JVM parity mismatch: " + p7);
        }

        String p8 = Phase8FamilySafeEngine.computePhase8ParityVector();
        System.out.println("JVM_PHASE8_PARITY=" + p8);
        if (!Phase8FamilySafeEngine.EXPECTED_PHASE8_PARITY.equals(p8)) {
            throw new AssertionError("Phase 8 JVM parity mismatch: " + p8);
        }

        String p9 = Phase9LifecycleFamilyEngine.computePhase9ParityVector();
        System.out.println("JVM_PHASE9_PARITY=" + p9);
        if (!Phase9LifecycleFamilyEngine.EXPECTED_PHASE9_PARITY.equals(p9)) {
            throw new AssertionError("Phase 9 JVM parity mismatch: " + p9);
        }

        String p10 = Phase10StudioPedagogyEngine.computePhase10ParityVector();
        System.out.println("JVM_PHASE10_PARITY=" + p10);
        if (!Phase10StudioPedagogyEngine.EXPECTED_PHASE10_PARITY.equals(p10)) {
            throw new AssertionError("Phase 10 JVM parity mismatch: " + p10);
        }

        String p11 = Phase11GlobalStudioEngine.computePhase11ParityVector();
        System.out.println("JVM_PHASE11_PARITY=" + p11);
        if (!Phase11GlobalStudioEngine.EXPECTED_PHASE11_PARITY.equals(p11)) {
            throw new AssertionError("Phase 11 JVM parity mismatch: " + p11);
        }

        String p12 = Phase12GlobalStudioEngine.computePhase12ParityVector();
        System.out.println("JVM_PHASE12_PARITY=" + p12);
        if (!Phase12GlobalStudioEngine.EXPECTED_PHASE12_PARITY.equals(p12)) {
            throw new AssertionError("Phase 12 JVM parity mismatch: " + p12);
        }

        String p13 = Phase13GlobalStudioEngine.computePhase13ParityVector();
        System.out.println("JVM_PHASE13_PARITY=" + p13);
        if (!Phase13GlobalStudioEngine.EXPECTED_PHASE13_PARITY.equals(p13)) {
            throw new AssertionError("Phase 13 JVM parity mismatch: " + p13);
        }

        String p14 = Phase14GlobalStudioEngine.computePhase14ParityVector();
        System.out.println("JVM_PHASE14_PARITY=" + p14);
        if (!Phase14GlobalStudioEngine.EXPECTED_PHASE14_PARITY.equals(p14)) {
            throw new AssertionError("Phase 14 JVM parity mismatch: " + p14);
        }

        String p15 = Phase15GlobalStudioEngine.computePhase15ParityVector();
        System.out.println("JVM_PHASE15_PARITY=" + p15);
        if (!Phase15GlobalStudioEngine.EXPECTED_PHASE15_PARITY.equals(p15)) {
            throw new AssertionError("Phase 15 JVM parity mismatch: " + p15);
        }

        String p16 = Phase16GlobalStudioEngine.computePhase16ParityVector();
        System.out.println("JVM_PHASE16_PARITY=" + p16);
        if (!Phase16GlobalStudioEngine.EXPECTED_PHASE16_PARITY.equals(p16)) {
            throw new AssertionError("Phase 16 JVM parity mismatch: " + p16);
        }

        String p17 = Phase17GlobalStudioEngine.computePhase17ParityVector();
        System.out.println("JVM_PHASE17_PARITY=" + p17);
        if (!Phase17GlobalStudioEngine.EXPECTED_PHASE17_PARITY.equals(p17)) {
            throw new AssertionError("Phase 17 JVM parity mismatch: " + p17);
        }

        String p18 = Phase18GlobalStudioEngine.computePhase18ParityVector();
        System.out.println("JVM_PHASE18_PARITY=" + p18);
        if (!Phase18GlobalStudioEngine.EXPECTED_PHASE18_PARITY.equals(p18)) {
            throw new AssertionError("Phase 18 JVM parity mismatch: " + p18);
        }

        String p19 = Phase19GlobalStudioEngine.computePhase19ParityVector();
        System.out.println("JVM_PHASE19_PARITY=" + p19);
        if (!Phase19GlobalStudioEngine.EXPECTED_PHASE19_PARITY.equals(p19)) {
            throw new AssertionError("Phase 19 JVM parity mismatch: " + p19);
        }

        String p20 = Phase20GlobalStudioEngine.computePhase20ParityVector();
        System.out.println("JVM_PHASE20_PARITY=" + p20);
        if (!Phase20GlobalStudioEngine.EXPECTED_PHASE20_PARITY.equals(p20)) {
            throw new AssertionError("Phase 20 JVM parity mismatch: " + p20);
        }

        String p21 = Phase21GlobalStudioEngine.computePhase21ParityVector();
        System.out.println("JVM_PHASE21_PARITY=" + p21);
        if (!Phase21GlobalStudioEngine.EXPECTED_PHASE21_PARITY.equals(p21)) {
            throw new AssertionError("Phase 21 JVM parity mismatch: " + p21);
        }

        String p22 = Phase22GlobalStudioEngine.computePhase22ParityVector();
        System.out.println("JVM_PHASE22_PARITY=" + p22);
        if (!Phase22GlobalStudioEngine.EXPECTED_PHASE22_PARITY.equals(p22)) {
            throw new AssertionError("Phase 22 JVM parity mismatch: " + p22);
        }

        String p23 = Phase23GlobalStudioEngine.computePhase23ParityVector();
        System.out.println("JVM_PHASE23_PARITY=" + p23);
        if (!Phase23GlobalStudioEngine.EXPECTED_PHASE23_PARITY.equals(p23)) {
            throw new AssertionError("Phase 23 JVM parity mismatch: " + p23);
        }

        String p24 = Phase24GlobalStudioEngine.computePhase24ParityVector();
        System.out.println("JVM_PHASE24_PARITY=" + p24);
        if (!Phase24GlobalStudioEngine.EXPECTED_PHASE24_PARITY.equals(p24)) {
            throw new AssertionError("Phase 24 JVM parity mismatch: " + p24);
        }

        String p25 = Phase25GlobalStudioEngine.computePhase25ParityVector();
        System.out.println("JVM_PHASE25_PARITY=" + p25);
        if (!Phase25GlobalStudioEngine.EXPECTED_PHASE25_PARITY.equals(p25)) {
            throw new AssertionError("Phase 25 JVM parity mismatch: " + p25);
        }

        String p26 = Phase26GlobalStudioEngine.computePhase26ParityVector();
        System.out.println("JVM_PHASE26_PARITY=" + p26);
        if (!Phase26GlobalStudioEngine.EXPECTED_PHASE26_PARITY.equals(p26)) {
            throw new AssertionError("Phase 26 JVM parity mismatch: " + p26);
        }

        String p27 = Phase27GlobalStudioEngine.computePhase27ParityVector();
        System.out.println("JVM_PHASE27_PARITY=" + p27);
        if (!Phase27GlobalStudioEngine.EXPECTED_PHASE27_PARITY.equals(p27)) {
            throw new AssertionError("Phase 27 JVM parity mismatch: " + p27);
        }

        String p28 = Phase28GlobalStudioEngine.computePhase28ParityVector();
        System.out.println("JVM_PHASE28_PARITY=" + p28);
        if (!Phase28GlobalStudioEngine.EXPECTED_PHASE28_PARITY.equals(p28)) {
            throw new AssertionError("Phase 28 JVM parity mismatch: " + p28);
        }

        String p29 = Phase29GlobalStudioEngine.computePhase29ParityVector();
        System.out.println("JVM_PHASE29_PARITY=" + p29);
        if (!Phase29GlobalStudioEngine.EXPECTED_PHASE29_PARITY.equals(p29)) {
            throw new AssertionError("Phase 29 JVM parity mismatch: " + p29);
        }

        String p30 = Phase30GlobalStudioEngine.computePhase30ParityVector();
        System.out.println("JVM_PHASE30_PARITY=" + p30);
        if (!Phase30GlobalStudioEngine.EXPECTED_PHASE30_PARITY.equals(p30)) {
            throw new AssertionError("Phase 30 JVM parity mismatch: " + p30);
        }

        String p31 = Phase31GlobalStudioEngine.computePhase31ParityVector();
        System.out.println("JVM_PHASE31_PARITY=" + p31);
        if (!Phase31GlobalStudioEngine.EXPECTED_PHASE31_PARITY.equals(p31)) {
            throw new AssertionError("Phase 31 JVM parity mismatch: " + p31);
        }

        String p32 = Phase32GlobalStudioEngine.computePhase32ParityVector();
        System.out.println("JVM_PHASE32_PARITY=" + p32);
        if (!Phase32GlobalStudioEngine.EXPECTED_PHASE32_PARITY.equals(p32)) {
            throw new AssertionError("Phase 32 JVM parity mismatch: " + p32);
        }

        String p33 = Phase33GlobalStudioEngine.computePhase33ParityVector();
        System.out.println("JVM_PHASE33_PARITY=" + p33);
        if (!Phase33GlobalStudioEngine.EXPECTED_PHASE33_PARITY.equals(p33)) {
            throw new AssertionError("Phase 33 JVM parity mismatch: " + p33);
        }

        String p34 = Phase34GlobalStudioEngine.computePhase34ParityVector();
        System.out.println("JVM_PHASE34_PARITY=" + p34);
        if (!Phase34GlobalStudioEngine.EXPECTED_PHASE34_PARITY.equals(p34)) {
            throw new AssertionError("Phase 34 JVM parity mismatch: " + p34);
        }

        String p35 = Phase35GlobalStudioEngine.computePhase35ParityVector();
        System.out.println("JVM_PHASE35_PARITY=" + p35);
        if (!Phase35GlobalStudioEngine.EXPECTED_PHASE35_PARITY.equals(p35)) {
            throw new AssertionError("Phase 35 JVM parity mismatch: " + p35);
        }

        String p36 = Phase36GlobalStudioEngine.computePhase36ParityVector();
        System.out.println("JVM_PHASE36_PARITY=" + p36);
        if (!Phase36GlobalStudioEngine.EXPECTED_PHASE36_PARITY.equals(p36)) {
            throw new AssertionError("Phase 36 JVM parity mismatch: " + p36);
        }

        String p37 = Phase37GlobalStudioEngine.computePhase37ParityVector();
        System.out.println("JVM_PHASE37_PARITY=" + p37);
        if (!Phase37GlobalStudioEngine.EXPECTED_PHASE37_PARITY.equals(p37)) {
            throw new AssertionError("Phase 37 JVM parity mismatch: " + p37);
        }

        String p38 = Phase38GlobalStudioEngine.computePhase38ParityVector();
        System.out.println("JVM_PHASE38_PARITY=" + p38);
        if (!Phase38GlobalStudioEngine.EXPECTED_PHASE38_PARITY.equals(p38)) {
            throw new AssertionError("Phase 38 JVM parity mismatch: " + p38);
        }

        String p50 = First50ExpansionEngine.computeFirst50ParityVector();
        System.out.println("JVM_FIRST50_PARITY=" + p50);
        if (!First50ExpansionEngine.EXPECTED_FIRST50_PARITY.equals(p50)) {
            throw new AssertionError("First-50 JVM parity mismatch: " + p50);
        }

        String p46 = Final46ExpansionEngine.computeFinal46ParityVector();
        System.out.println("JVM_FINAL46_PARITY=" + p46);
        if (!Final46ExpansionEngine.EXPECTED_FINAL46_PARITY.equals(p46)) {
            throw new AssertionError("Final-46 JVM parity mismatch: " + p46);
        }

        System.out.println("DESKTOP_JVM_TESTS_PASSED=true");
    }
}
