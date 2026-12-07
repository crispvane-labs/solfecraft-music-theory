import XCTest
@testable import MusicTheoryMasterCore

final class MusicTheoryMasterCoreTests: XCTestCase {
    func testUniversalSnippetVaultMerkleParityAndSecurityGates() throws {
        let starters = UniversalSnippetVault.defaultStarterSnippets()
        let encoded = try UniversalSnippetVault.encodeVault(snippets: starters)
        let decoded = try UniversalSnippetVault.decodeAndVerifyVault(data: encoded)

        XCTAssertEqual(decoded.formatVersion, UniversalSnippetVault.formatVersion)
        XCTAssertEqual(decoded.snippets, starters)
        print("SWIFT_STARTER_VAULT_MERKLE_ROOT=\(decoded.merkleRootHex)")

        // 1-bit tamper rejection
        let text = String(data: encoded, encoding: .utf8)!
        let tamperedData = Data(text.replacingOccurrences(of: "112", with: "113").utf8)
        XCTAssertThrowsError(try UniversalSnippetVault.decodeAndVerifyVault(data: tamperedData))

        // PII rejection
        let badEmail = TheorySnippet(
            id: "bad_mail",
            title: "teacher@example.com",
            keySignature: "C Major",
            romanProgression: "I - V",
            midiNotes: [60, 64, 67],
            bpm: 100,
            tag: "test"
        )
        XCTAssertThrowsError(try UniversalSnippetVault.encodeVault(snippets: [badEmail]))

        // Pipe delimiter, duplicate ID, tag PII & >24 notes rejection
        let pipeBad = TheorySnippet(id: "pipe_bad", title: "A|B", keySignature: "C Major", romanProgression: "I-V", midiNotes: [60, 64, 67], bpm: 100, tag: "test")
        XCTAssertThrowsError(try UniversalSnippetVault.encodeVault(snippets: [pipeBad]))

        let tagPii = TheorySnippet(id: "tag_bad", title: "Clean", keySignature: "C Major", romanProgression: "I-V", midiNotes: [60, 64, 67], bpm: 100, tag: "user@example.com")
        XCTAssertThrowsError(try UniversalSnippetVault.encodeVault(snippets: [tagPii]))

        let tooManyNotes = TheorySnippet(id: "many_notes", title: "Clean", keySignature: "C Major", romanProgression: "I-V", midiNotes: Array(repeating: 60, count: 25), bpm: 100, tag: "test")
        XCTAssertThrowsError(try UniversalSnippetVault.encodeVault(snippets: [tooManyNotes]))

        XCTAssertThrowsError(try UniversalSnippetVault.computeMerkleRootHex(snippets: [starters[0], starters[0]]))

        // WebExt-style minimal JSON without targetCompatibility decodes cleanly
        let minJson = """
        {
          "formatVersion": "MTM_SNIPPET_VAULT_V1",
          "merkleRootHex": "\(decoded.merkleRootHex)",
          "snippets": \(String(data: try JSONEncoder().encode(starters), encoding: .utf8)!)
        }
        """
        let minDecoded = try UniversalSnippetVault.decodeAndVerifyVault(data: Data(minJson.utf8))
        XCTAssertEqual(minDecoded.snippets, starters)
    }

    func testMusicMathAndAppleProfile() {
        XCTAssertEqual(MusicTheoryCore.midiToHz(midi: 69, concertA4Hz: 440.0), 440.0, accuracy: 0.0001)
        XCTAssertEqual(MusicTheoryCore.buildMajorSeventhChord(rootPitchClass: 0, octave: 4), [60, 64, 67, 71])
        XCTAssertFalse(ApplePlatformProfile.current.osName.isEmpty)
        XCTAssertFalse(ApplePlatformProfile.current.audioBackend.isEmpty)

        let parity = RiemannianFunctionMapper.computePhase1ParityVector()
        print("SWIFT_PHASE1_PARITY=\(parity)")
        XCTAssertEqual(parity, "H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9")
        XCTAssertEqual(SensoryCalmProfile(enabled: true).envelopeGainMultiplier, 0.65, accuracy: 0.001)
        XCTAssertEqual(FunctionalDroneEar.buildCadencePrimeMidi(rootPc: 0).count, 4)
        XCTAssertEqual(CvdPreset.allCases.count, 5)

        let p2 = Phase2SongwritingCore.computePhase2ParityVector()
        print("SWIFT_PHASE2_PARITY=\(p2)")
        XCTAssertEqual(p2, "Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii")

        let p3 = Phase3ExamsBrailleCore.computePhase3ParityVector()
        print("SWIFT_PHASE3_PARITY=\(p3)")
        XCTAssertEqual(p3, "Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64")

        let p4 = Phase4GlobalMusicologyCore.computePhase4ParityVector()
        print("SWIFT_PHASE4_PARITY=\(p4)")
        XCTAssertEqual(p4, "1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣")

        let p5 = Phase5HardwareMidi2Core.computePhase5ParityVector()
        print("SWIFT_PHASE5_PARITY=\(p5)")
        XCTAssertEqual(p5, Phase5HardwareMidi2Core.expectedPhase5Parity)

        let p6 = Phase6AudioDspCurriculumCore.computePhase6ParityVector()
        print("SWIFT_PHASE6_PARITY=\(p6)")
        XCTAssertEqual(p6, Phase6AudioDspCurriculumCore.expectedPhase6Parity)

        let p7 = Phase7CreatorMusicologyXrCore.computePhase7ParityVector()
        print("SWIFT_PHASE7_PARITY=\(p7)")
        XCTAssertEqual(p7, Phase7CreatorMusicologyXrCore.expectedPhase7Parity)

        let p8 = Phase8FamilySafeCore.computePhase8ParityVector()
        print("SWIFT_PHASE8_PARITY=\(p8)")
        XCTAssertEqual(p8, Phase8FamilySafeCore.expectedPhase8Parity)

        let p9 = Phase9LifecycleFamilyCore.computePhase9ParityVector()
        print("SWIFT_PHASE9_PARITY=\(p9)")
        XCTAssertEqual(p9, Phase9LifecycleFamilyCore.expectedPhase9Parity)

        let p10 = Phase10StudioPedagogyCore.computePhase10ParityVector()
        print("SWIFT_PHASE10_PARITY=\(p10)")
        XCTAssertEqual(p10, Phase10StudioPedagogyCore.expectedPhase10Parity)

        let p11 = Phase11GlobalStudioCore.computePhase11ParityVector()
        print("SWIFT_PHASE11_PARITY=\(p11)")
        XCTAssertEqual(p11, Phase11GlobalStudioCore.expectedPhase11Parity)

        let p12 = Phase12GlobalStudioCore.computePhase12ParityVector()
        print("SWIFT_PHASE12_PARITY=\(p12)")
        XCTAssertEqual(p12, Phase12GlobalStudioCore.expectedPhase12Parity)

        let p13 = Phase13GlobalStudioCore.computePhase13ParityVector()
        print("SWIFT_PHASE13_PARITY=\(p13)")
        XCTAssertEqual(p13, Phase13GlobalStudioCore.expectedPhase13Parity)

        let p14 = Phase14GlobalStudioCore.computePhase14ParityVector()
        print("SWIFT_PHASE14_PARITY=\(p14)")
        XCTAssertEqual(p14, Phase14GlobalStudioCore.expectedPhase14Parity)

        let p15 = Phase15GlobalStudioCore.computePhase15ParityVector()
        print("SWIFT_PHASE15_PARITY=\(p15)")
        XCTAssertEqual(p15, Phase15GlobalStudioCore.expectedPhase15Parity)

        let p16 = Phase16GlobalStudioCore.computePhase16ParityVector()
        print("SWIFT_PHASE16_PARITY=\(p16)")
        XCTAssertEqual(p16, Phase16GlobalStudioCore.expectedPhase16Parity)

        let p17 = Phase17GlobalStudioCore.computePhase17ParityVector()
        print("SWIFT_PHASE17_PARITY=\(p17)")
        XCTAssertEqual(p17, Phase17GlobalStudioCore.expectedPhase17Parity)

        let p18 = Phase18GlobalStudioCore.computePhase18ParityVector()
        print("SWIFT_PHASE18_PARITY=\(p18)")
        XCTAssertEqual(p18, Phase18GlobalStudioCore.expectedPhase18Parity)

        let p19 = Phase19GlobalStudioCore.computePhase19ParityVector()
        print("SWIFT_PHASE19_PARITY=\(p19)")
        XCTAssertEqual(p19, Phase19GlobalStudioCore.expectedPhase19Parity)

        let p20 = Phase20GlobalStudioCore.computePhase20ParityVector()
        print("SWIFT_PHASE20_PARITY=\(p20)")
        XCTAssertEqual(p20, Phase20GlobalStudioCore.expectedPhase20Parity)

        let p21 = Phase21GlobalStudioCore.computePhase21ParityVector()
        print("SWIFT_PHASE21_PARITY=\(p21)")
        XCTAssertEqual(p21, Phase21GlobalStudioCore.expectedPhase21Parity)

        let p22 = Phase22GlobalStudioCore.computePhase22ParityVector()
        print("SWIFT_PHASE22_PARITY=\(p22)")
        XCTAssertEqual(p22, Phase22GlobalStudioCore.expectedPhase22Parity)

        let p23 = Phase23GlobalStudioCore.computePhase23ParityVector()
        print("SWIFT_PHASE23_PARITY=\(p23)")
        XCTAssertEqual(p23, Phase23GlobalStudioCore.expectedPhase23Parity)

        let p24 = Phase24GlobalStudioCore.computePhase24ParityVector()
        print("SWIFT_PHASE24_PARITY=\(p24)")
        XCTAssertEqual(p24, Phase24GlobalStudioCore.expectedPhase24Parity)

        let p25 = Phase25GlobalStudioCore.computePhase25ParityVector()
        print("SWIFT_PHASE25_PARITY=\(p25)")
        XCTAssertEqual(p25, Phase25GlobalStudioCore.expectedPhase25Parity)

        let p26 = Phase26GlobalStudioCore.computePhase26ParityVector()
        print("SWIFT_PHASE26_PARITY=\(p26)")
        XCTAssertEqual(p26, Phase26GlobalStudioCore.expectedPhase26Parity)

        let p27 = Phase27GlobalStudioCore.computePhase27ParityVector()
        print("SWIFT_PHASE27_PARITY=\(p27)")
        XCTAssertEqual(p27, Phase27GlobalStudioCore.expectedPhase27Parity)

        let p28 = Phase28GlobalStudioCore.computePhase28ParityVector()
        print("SWIFT_PHASE28_PARITY=\(p28)")
        XCTAssertEqual(p28, Phase28GlobalStudioCore.expectedPhase28Parity)

        let p29 = Phase29GlobalStudioCore.computePhase29ParityVector()
        print("SWIFT_PHASE29_PARITY=\(p29)")
        XCTAssertEqual(p29, Phase29GlobalStudioCore.expectedPhase29Parity)

        let p30 = Phase30GlobalStudioCore.computePhase30ParityVector()
        print("SWIFT_PHASE30_PARITY=\(p30)")
        XCTAssertEqual(p30, Phase30GlobalStudioCore.expectedPhase30Parity)

        let p31 = Phase31GlobalStudioCore.computePhase31ParityVector()
        print("SWIFT_PHASE31_PARITY=\(p31)")
        XCTAssertEqual(p31, Phase31GlobalStudioCore.expectedPhase31Parity)

        let p32 = Phase32GlobalStudioCore.computePhase32ParityVector()
        print("SWIFT_PHASE32_PARITY=\(p32)")
        XCTAssertEqual(p32, Phase32GlobalStudioCore.expectedPhase32Parity)

        let p33 = Phase33GlobalStudioCore.computePhase33ParityVector()
        print("SWIFT_PHASE33_PARITY=\(p33)")
        XCTAssertEqual(p33, Phase33GlobalStudioCore.expectedPhase33Parity)

        let p34 = Phase34GlobalStudioCore.computePhase34ParityVector()
        print("SWIFT_PHASE34_PARITY=\(p34)")
        XCTAssertEqual(p34, Phase34GlobalStudioCore.expectedPhase34Parity)

        let p35 = Phase35GlobalStudioCore.computePhase35ParityVector()
        print("SWIFT_PHASE35_PARITY=\(p35)")
        XCTAssertEqual(p35, Phase35GlobalStudioCore.expectedPhase35Parity)

        let p36 = Phase36GlobalStudioCore.computePhase36ParityVector()
        print("SWIFT_PHASE36_PARITY=\(p36)")
        XCTAssertEqual(p36, Phase36GlobalStudioCore.expectedPhase36Parity)

        let p37 = Phase37GlobalStudioCore.computePhase37ParityVector()
        print("SWIFT_PHASE37_PARITY=\(p37)")
        XCTAssertEqual(p37, Phase37GlobalStudioCore.expectedPhase37Parity)

        let p38 = Phase38GlobalStudioCore.computePhase38ParityVector()
        print("SWIFT_PHASE38_PARITY=\(p38)")
        XCTAssertEqual(p38, Phase38GlobalStudioCore.expectedPhase38Parity)

        let p50 = First50ExpansionCore.computeFirst50ParityVector()
        print("SWIFT_FIRST50_PARITY=\(p50)")
        XCTAssertEqual(p50, First50ExpansionCore.expectedFirst50Parity)

        let p46 = Final46ExpansionCore.computeFinal46ParityVector()
        print("SWIFT_FINAL46_PARITY=\(p46)")
        XCTAssertEqual(p46, Final46ExpansionCore.expectedFinal46Parity)
    }
}
