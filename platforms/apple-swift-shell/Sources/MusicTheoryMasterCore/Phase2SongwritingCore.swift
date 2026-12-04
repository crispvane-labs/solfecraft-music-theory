import Foundation

public enum Phase2SongwritingCore {
    private static let sharpNames = ["C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"]
    private static let flatNames = ["C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B"]
    private static let majorOffsets = [0, 2, 4, 5, 7, 9, 11]
    private static let fifths = [0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5]

    public static let builtInTuningCount = 36

    public static func mirrorFretColumn(_ fret: Int, maxFret: Int = 12, isLeftHanded: Bool = false) -> Int {
        let m = max(1, maxFret)
        let f = min(max(0, fret), m)
        return isLeftHanded ? (m - f) : f
    }

    public static func resolveNnsToken(_ token: String, keyPc: Int, preferFlats: Bool = false) -> String {
        func note(_ pc: Int) -> String {
            let c = ((pc % 12) + 12) % 12
            return preferFlats ? flatNames[c] : sharpNames[c]
        }
        func singlePart(_ part: String) -> String {
            var raw = part.trimmingCharacters(in: .whitespacesAndNewlines)
            var acc = 0
            while raw.hasPrefix("b") || raw.hasPrefix("♭") || raw.hasPrefix("#") || raw.hasPrefix("♯") {
                acc += (raw.hasPrefix("b") || raw.hasPrefix("♭")) ? -1 : 1
                raw.removeFirst()
            }
            let dChar = raw.first(where: { $0 >= "1" && $0 <= "7" }) ?? "1"
            let dIdx = (Int(String(dChar)) ?? 1) - 1
            let rest = raw.components(separatedBy: String(dChar)).dropFirst().joined(separator: String(dChar))
            let off = ((majorOffsets[dIdx] + acc) % 12 + 12) % 12
            let rootPc = (((keyPc % 12) + 12) % 12 + off) % 12
            let suf: String
            if rest.hasPrefix("-7") { suf = "m7" }
            else if rest.hasPrefix("-") { suf = "m" }
            else if rest.hasPrefix("sus") { suf = "sus4" }
            else { suf = rest }
            return "\(note(rootPc))\(suf)"
        }
        let clean = token.trimmingCharacters(in: .whitespacesAndNewlines)
        if !clean.contains("/") { return singlePart(clean) }
        let pieces = clean.split(separator: "/", maxSplits: 1).map(String.init)
        let bDigit = pieces[1].first(where: { $0 >= "1" && $0 <= "7" }) ?? "1"
        let bIdx = (Int(String(bDigit)) ?? 1) - 1
        let bPc = (((keyPc % 12) + 12) % 12 + majorOffsets[bIdx]) % 12
        return "\(singlePart(pieces[0]))/\(note(bPc))"
    }

    public static func baritoneVocalShift(midiNotes: [Int], minRange: Int = 45, maxRange: Int = 65) -> Int {
        guard let lo = midiNotes.min(), let hi = midiNotes.max() else { return 0 }
        let melMid = (lo + hi) / 2
        let rngMid = (minRange + maxRange) / 2
        return min(max(rngMid - melMid, -12), 12)
    }

    public static func identifyReverseGrip(_ midiNotes: [Int]) -> String {
        let sorted = Array(Set(midiNotes)).sorted()
        guard let bass = sorted.first, sorted.count >= 2 else { return "Unassigned" }
        let bassPc = ((bass % 12) + 12) % 12
        let pcs = Array(Set(sorted.map { (($0 % 12) + 12) % 12 })).sorted()
        for r in pcs {
            let rel = Set(pcs.map { (($0 - r) + 12) % 12 })
            if rel == [0, 4, 7] {
                return r == bassPc ? sharpNames[r] : "\(sharpNames[r])/\(sharpNames[bassPc])"
            }
        }
        return "\(sharpNames[bassPc]) cluster"
    }

    public static func transposeFakebookSequence(_ romans: [String], keyPc: Int) -> String {
        let table: [String: (Int, String)] = ["I": (0, ""), "Imaj7": (0, "maj7"), "ii7": (2, "m7"), "V7": (7, "7"), "vi7": (9, "m7")]
        let cleanKey = ((keyPc % 12) + 12) % 12
        return romans.map { r in
            let entry = table[r] ?? (0, "")
            return "\(sharpNames[(cleanKey + entry.0) % 12])\(entry.1)"
        }.joined(separator: "-")
    }

    public static func computeModulationPivotCode(srcPc: Int = 0, dstPc: Int = 7) -> String {
        let i1 = fifths.firstIndex(of: ((srcPc % 12) + 12) % 12) ?? 0
        let i2 = fifths.firstIndex(of: ((dstPc % 12) + 12) % 12) ?? 0
        let raw = ((i2 - i1) + 12) % 12
        let steps = raw > 6 ? raw - 12 : raw
        switch steps {
        case 0: return "I=I"
        case 1: return "vi->ii"
        case -1: return "ii->vi"
        case 2: return "V->IV"
        case -2: return "IV->V"
        default: return "PLR"
        }
    }

    public static func encodeSimpleMidi(_ notes: [Int], bpm: Int = 110) -> Data {
        let safeBpm = min(240, max(40, bpm))
        let us = 60_000_000 / safeBpm
        var trk: [UInt8] = [
            0x00, 0xFF, 0x51, 0x03, UInt8((us >> 16) & 0xFF), UInt8((us >> 8) & 0xFF), UInt8(us & 0xFF),
            0x00, 0xC0, 0x00,
        ]
        for raw in notes.prefix(16) {
            let n = UInt8(min(108, max(21, raw)))
            trk.append(contentsOf: [0x00, 0x90, n, 88, 0x83, 0x60, 0x80, n, 0x00])
        }
        trk.append(contentsOf: [0x00, 0xFF, 0x2F, 0x00])
        let len = trk.count
        let hdr: [UInt8] = [
            0x4D, 0x54, 0x68, 0x64, 0x00, 0x00, 0x00, 0x06,
            0x00, 0x00, 0x00, 0x01, 0x01, 0xE0,
            0x4D, 0x54, 0x72, 0x6B,
            UInt8((len >> 24) & 0xFF), UInt8((len >> 16) & 0xFF), UInt8((len >> 8) & 0xFF), UInt8(len & 0xFF),
        ]
        return Data(hdr + trk)
    }

    public static func computePhase2ParityVector() -> String {
        let n1 = resolveNnsToken("6-", keyPc: 7)
        let n2 = resolveNnsToken("1/3", keyPc: 7)
        let shift = String(baritoneVocalShift(midiNotes: [60, 64, 68]))
        let grip = identifyReverseGrip([57, 60, 65])
        let fb = transposeFakebookSequence(["ii7", "V7", "Imaj7"], keyPc: 7)
        let midiBytes = encodeSimpleMidi([60, 64, 67], bpm: 110)
        let midiHdr = String(decoding: midiBytes.prefix(4), as: UTF8.self)
        let mod = computeModulationPivotCode(srcPc: 0, dstPc: 7)
        return [n1, n2, shift, "\(builtInTuningCount)", "\(mirrorFretColumn(5, maxFret: 12, isLeftHanded: true))", grip, fb, midiHdr, "Ta-ka-di-mi", "Ti-ri-ti-ri", "8/16", mod].joined(separator: "|")
    }
}
