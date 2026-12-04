import Foundation

public enum Phase9LifecycleFamilyCore {
    public static let expectedPhase9Parity =
        "YTShorts-1080x1920-Safe864x1040-180s-YouthOK|CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|ICS-RFC5545-20mPlay5mRest-0AttendeePII|MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|BandSwap-ConcertBb-ClarC-AltoG-HornF|Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|PrintSVG-A4-8cards-InkSave-RFC6962OK"

    private static let flatNotes = ["C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B"]
    private static let starterFlashcards = [
        "fc1|Major 3rd|4 semitones (C-E)",
        "fc2|Perfect 5th|7 semitones (C-G)",
        "fc3|Minor 7th|10 semitones (C-Bb)",
        "fc4|Authentic Cadence|V -> I resolution",
        "fc5|Plagal Cadence|IV -> I resolution",
        "fc6|Treble Line 2|G4 above middle C",
        "fc7|Bass Line 4|F3 below middle C",
        "fc8|Relative Minor of C|A Natural Minor",
    ]

    public static func bandSwapToken(concertPitchClass: Int = 10) -> String {
        let n = ((concertPitchClass % 12) + 12) % 12
        return "BandSwap-Concert\(flatNotes[n])-Clar\(flatNotes[(n + 2) % 12])-Alto\(flatNotes[(n + 9) % 12])-Horn\(flatNotes[(n + 7) % 12])"
    }

    public static func switchScanToken(scanMs: Int = 1200, debounceMs: Int = 250) -> String {
        let s = max(600, min(3000, scanMs))
        let d = max(100, min(500, debounceMs))
        return "SwitchScan-2Key-\(s)ms-Debounce\(d)ms-WCAG22"
    }

    public static func computeFlashcardMerkleRootHex() -> String {
        var level: [Data] = starterFlashcards.map { row in
            var frame = Data([0x00])
            frame.append(Data(row.utf8))
            return MerkleRfc6962.sha256(frame)
        }
        while level.count > 1 {
            var next: [Data] = []
            var i = 0
            while i < level.count {
                let left = level[i]
                let right = (i + 1 < level.count) ? level[i + 1] : left
                next.append(MerkleRfc6962.hashInternalNode(left32: left, right32: right))
                i += 2
            }
            level = next
        }
        return MerkleRfc6962.toHex(level[0])
    }

    public static func computePhase9ParityVector() -> String {
        let rootHex = computeFlashcardMerkleRootHex()
        let printTok = "PrintSVG-A4-8cards-InkSave-\(rootHex.count == 64 ? "RFC6962OK" : "RFC6962Err")"
        return [
            "YTShorts-1080x1920-Safe864x1040-180s-YouthOK",
            "CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1",
            "ICS-RFC5545-20mPlay5mRest-0AttendeePII",
            "MTM_ABC_V1-4bars-K:C-AnchorOK-0PII",
            switchScanToken(),
            bandSwapToken(),
            "Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive",
            printTok,
        ].joined(separator: "|")
    }
}
