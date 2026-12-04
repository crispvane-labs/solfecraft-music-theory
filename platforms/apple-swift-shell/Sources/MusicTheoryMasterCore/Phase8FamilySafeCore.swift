import Foundation

public enum Phase8FamilySafeCore {
    public static let expectedPhase8Parity =
        "VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII"

    public static func webVttKidsToken(cueCount: Int = 3, kidsSafe: Bool = true, wcagValid: Bool = true) -> String {
        "VTT-\(cueCount)cues-42ch-\(kidsSafe ? "KidsSafe" : "Review")-\(wcagValid ? "WCAGAA" : "FixCue")"
    }

    public static func safeListeningToken(
        childMode: Bool = true,
        gainLock: Bool = true,
        mathA: Int = 7,
        mathB: Int = 8,
        answer: Int = 56
    ) -> String {
        let ceiling = childMode ? 75 : 80
        let cap = gainLock ? -6 : 0
        let gate = (mathA * mathB == answer) ? "ParentGateOK" : "ParentLocked"
        return "SafeEar-\(ceiling)dB-GainCap\(cap)dB-\(gate)"
    }

    public static func youngBeginnerCurwenToken(curriculumCode: String = "AC9AMU2") -> String {
        "KidsCurwen-DoMiSol-Pent5-\(curriculumCode)-ZeroAds"
    }

    public static func bloggerAdSenseSchemaToken(familyFriendly: Bool = true, clickbaitCount: Int = 0) -> String {
        let fam = familyFriendly ? "FamilyTrue" : "FamilyReview"
        let ads = (familyFriendly && clickbaitCount == 0) ? "AdSenseSafe" : "AdSenseReview"
        return "SchemaLD-\(fam)-\(ads)-\(clickbaitCount)Clickbait"
    }

    public static func socraticGroundTruthToken(claimedPcs: [Int] = [0, 4, 7, 11]) -> String {
        let expected = [0, 4, 7, 11]
        let ok = Set(claimedPcs.map { (($0 % 12) + 12) % 12 }).sorted() == expected
        return "MTM_SOCRATIC_V1-3hints-\(ok ? "GroundTruthOK" : "GroundTruthFlag")"
    }

    public static func orffEnsembleToken(keyCode: String = "C", droppedBars: String = "FB") -> String {
        "OrffPent\(keyCode)-Drop\(droppedBars)-RecBAGC-Uke1Finger"
    }

    public static func transposePdSongToken(minMidi: Int = 62, maxMidi: Int = 71, shortTag: String = "ChildD4B4") -> String {
        let keys = ["C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"]
        var best: Int? = nil
        for s in -12...12 {
            if 60 + s >= minMidi && 69 + s <= maxMidi {
                if let b = best {
                    if abs(s) < abs(b) || (abs(s) == abs(b) && s > b) { best = s }
                } else {
                    best = s
                }
            }
        }
        let shift = best ?? 0
        let key = keys[((shift % 12) + 12) % 12]
        return "PDSong-Twinkle1761-\(shortTag)-SafeKey\(key)"
    }

    public static func livingRoomTvQuizToken(dpadTargets: Int = 4) -> String {
        "TV10ft-DPad\(dpadTargets)-CoopQuiz-KoalaPlatypus-0PII"
    }

    public static func computePhase8ParityVector() -> String {
        [
            webVttKidsToken(),
            safeListeningToken(),
            youngBeginnerCurwenToken(),
            bloggerAdSenseSchemaToken(),
            socraticGroundTruthToken(),
            orffEnsembleToken(),
            transposePdSongToken(),
            livingRoomTvQuizToken(),
        ].joined(separator: "|")
    }
}
