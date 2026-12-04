import Foundation

public enum Phase7CreatorMusicologyXrCore {
    public static let expectedPhase7Parity =
        "YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE"

    public static func evaluateCreatorCueToken(
        chapterCount: Int = 4,
        measuredLufsTenths: Int = -142,
        truePeakTenthsDb: Int = -12
    ) -> String {
        let sign = measuredLufsTenths < 0 ? "-" : ""
        let a = abs(measuredLufsTenths)
        let peak = truePeakTenthsDb <= -10 ? "PeakSafe" : "PeakTrim"
        return "YT-\(chapterCount)ch-00:00-\(sign)\(a / 10).\(a % 10)LUFS-\(peak)"
    }

    public static func sealStarterStemToken() -> String {
        let payload = "MTM_STEM_V1|c_maj_ii_v_i|C Major|62,65,69,72-67,71,74,77-60,64,67,71|108|4bars|CC0-Procedural"
        let leaf = MerkleRfc6962.hashLeaf(label: "c_maj_ii_v_i.stem", payloadBytes: Data(payload.utf8))
        let hex = MerkleRfc6962.toHex(leaf)
        return "MTM_STEM_V1-4b-\(hex.prefix(12))"
    }

    public static func bloggerHtmlToken(ideaCount: Int = 2) -> String {
        "BlogHTML-\(ideaCount)ideas-APA7Note1-Ref0"
    }

    public static func sanitizedStudyBriefToken(
        topicCount: Int = 2,
        learnerNote: String = "Review N6 voice leading for student@example.com"
    ) -> String {
        let pattern = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
        let regex = try? NSRegularExpression(pattern: pattern, options: [.caseInsensitive])
        let range = NSRange(learnerNote.startIndex..<learnerNote.endIndex, in: learnerNote)
        let count = regex?.numberOfMatches(in: learnerNote, options: [], range: range) ?? 0
        return "MTM_STUDY_BRIEF_V1-\(topicCount)t-Redacted\(count)"
    }

    public static func gamelanPelogToken() -> String {
        "Pelog7-120,270,540,670,790c-ICIP"
    }

    public static func helmholtzFftToken(fundamentalHz: Int = 220, f2Hz: Int = 1090, vowelCode: String = "Ah") -> String {
        var bestH = 1
        var bestDist = Int.max
        for h in 1...8 {
            let d = abs(fundamentalHz * h - f2Hz)
            if d < bestDist {
                bestDist = d
                bestH = h
            }
        }
        return "FFT1024-F0:\(fundamentalHz)Hz-H\(bestH):\(fundamentalHz * bestH)Hz-\(vowelCode)"
    }

    public static func historicalContinuoToken(concertA4Hz: Int = 415, bassMidi: Int = 52) -> String {
        let fifth = (6961 + 5) / 10
        let notes = [0, 3, 7, 8].map { String(bassMidi + $0) }.joined(separator: ",")
        return "WerckIII-A\(concertA4Hz)-\(fifth)c-FB65:\(notes)"
    }

    public static func spatialXrRubricToken(widthDp: Int = 960, targetDp: Int = 56, curriculumCode: String = "AC9AMU8E01") -> String {
        "XR-\(widthDp)dp-\(targetDp)t-\(curriculumCode)-ANON_CODE"
    }

    public static func computePhase7ParityVector() -> String {
        [
            evaluateCreatorCueToken(),
            sealStarterStemToken(),
            bloggerHtmlToken(),
            sanitizedStudyBriefToken(),
            gamelanPelogToken(),
            helmholtzFftToken(),
            historicalContinuoToken(),
            spatialXrRubricToken(),
        ].joined(separator: "|")
    }
}
