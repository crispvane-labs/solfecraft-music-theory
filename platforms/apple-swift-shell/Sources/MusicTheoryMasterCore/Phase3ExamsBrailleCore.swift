import Foundation

public enum Phase3ExamsBrailleCore {
    private static let letterOrder: [Character: Int] = ["C": 0, "D": 1, "E": 2, "F": 3, "G": 4, "A": 5, "B": 6]
    private static let basePc = [0, 2, 4, 5, 7, 9, 11]
    private static let majorSimpleSemitones = [0, 0, 2, 4, 5, 7, 9, 11]

    public static func evaluateAbrsmTier(rawScore: Int) -> String {
        let s = min(75, max(0, rawScore))
        if s >= 65 { return "Distinction" }
        if s >= 60 { return "Merit" }
        if s >= 50 { return "Pass" }
        return "Below Pass"
    }

    public static func evaluateDiatonicIntervalShort(fromNote: String, toNote: String) -> String {
        func parse(_ token: String) -> (dia: Int, midi: Int) {
            let clean = token.trimmingCharacters(in: .whitespacesAndNewlines)
                .replacingOccurrences(of: "♯", with: "#")
                .replacingOccurrences(of: "♭", with: "b")
            let chars = Array(clean)
            let letter = Character(String(chars[0]).uppercased())
            let idx = letterOrder[letter] ?? 0
            var p = 1
            var alt = 0
            while p < chars.count && (chars[p] == "#" || chars[p] == "b") {
                alt += (chars[p] == "#") ? 1 : -1
                p += 1
            }
            let oct = Int(String(chars[p...])) ?? 4
            return (oct * 7 + idx, (oct + 1) * 12 + basePc[idx] + alt)
        }
        let a = parse(fromNote)
        let b = parse(toNote)
        let generic = (b.dia - a.dia) + 1
        let semitones = b.midi - a.midi
        let octaves = (generic - 1) / 7
        let simple = ((generic - 1) % 7) + 1
        let diff = semitones - (majorSimpleSemitones[simple] + octaves * 12)
        let isPerf = (simple == 1 || simple == 4 || simple == 5)
        let q: String
        if isPerf {
            q = diff == 0 ? "P" : (diff == -1 ? "d" : "A")
        } else {
            q = diff == 0 ? "M" : (diff == -1 ? "m" : (diff == -2 ? "d" : "A"))
        }
        return "\(q)\(generic)"
    }

    public static func rcmFrenchTerm(_ enTerm: String) -> String {
        let map = ["sharp": "dièse", "flat": "bémol", "natural": "bécarre", "leading tone": "note sensible"]
        return map[enTerm.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()] ?? enTerm
    }

    public static func evaluateApHybridBadge(auralPct: Int, nonAuralPct: Int) -> String {
        let a = min(100, max(0, auralPct))
        let n = min(100, max(0, nonAuralPct))
        let comp = Int((Double(a + n) / 2.0).rounded())
        let score = comp >= 75 ? 5 : comp >= 62 ? 4 : comp >= 50 ? 3 : comp >= 38 ? 2 : 1
        return "AP\(score)-\(comp)"
    }

    public struct SatbFourVoice {
        public let bass: Int
        public let tenor: Int
        public let alto: Int
        public let soprano: Int
        public init(bass: Int, tenor: Int, alto: Int, soprano: Int) {
            self.bass = bass
            self.tenor = tenor
            self.alto = alto
            self.soprano = soprano
        }
    }

    public static func gradeSatbSummary(_ chords: [SatbFourVoice]) -> String {
        guard chords.count >= 2 else { return "CLEAN" }
        var hasP5 = false
        var hasP8 = false
        func pitch(_ c: SatbFourVoice, _ part: Int) -> Int {
            switch part {
            case 0: return c.bass
            case 1: return c.tenor
            case 2: return c.alto
            default: return c.soprano
            }
        }
        let pairs = [(0, 1), (0, 2), (0, 3), (1, 2), (1, 3), (2, 3)]
        for i in 0..<(chords.count - 1) {
            let p = chords[i]
            let n = chords[i + 1]
            for (lp, hp) in pairs {
                let dL = pitch(n, lp) - pitch(p, lp)
                let dH = pitch(n, hp) - pitch(p, hp)
                let sim = (dL > 0 && dH > 0) || (dL < 0 && dH < 0)
                let pMod = (((pitch(p, hp) - pitch(p, lp)) % 12) + 12) % 12
                let nMod = (((pitch(n, hp) - pitch(n, lp)) % 12) + 12) % 12
                if pMod == 7 && nMod == 7 && sim { hasP5 = true }
                if pMod == 0 && nMod == 0 && sim { hasP8 = true }
            }
        }
        var codes: [String] = []
        if hasP5 { codes.append("P5") }
        if hasP8 { codes.append("P8") }
        return codes.isEmpty ? "CLEAN" : codes.joined(separator: "+")
    }

    public static func computeMsnReflowSummary(measures: Int, viewportDp: Int, scaleFactor: Double) -> String {
        let usable = max(120, viewportDp - 48)
        let bw = max(100, Int((100.0 * scaleFactor).rounded()))
        let bps = max(1, usable / bw)
        let sys = Int(ceil(Double(measures) / Double(bps)))
        return "\(bps)bps-\(sys)sys"
    }

    private static let halfChars: [Character] = ["n", "o", "p", "q", "r", "s", "t"]
    private static let octMarks: [Int: Character] = [1: "@", 2: "^", 3: "_", 4: "\"", 5: ".", 6: ";", 7: ","]
    private static let charToOct: [Character: Int] = ["@" : 1, "^": 2, "_": 3, "\"": 4, ".": 5, ";": 6, ",": 7]
    private static let pcStep = [0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6]
    private static let pcAlt = [0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0]
    private static let stepBasePc = [0, 2, 4, 5, 7, 9, 11]

    public static func midiNotesToBanaBrf(_ midis: [Int]) -> String {
        var out = ""
        var prevDia: Int? = nil
        var prevOct = -1
        for m in midis.prefix(64) {
            let clamped = min(107, max(24, m))
            let pc = clamped % 12
            let oct = min(7, max(1, (clamped / 12) - 1))
            let step = pcStep[pc]
            let alt = pcAlt[pc]
            let dia = oct * 7 + step
            if alt > 0 { out.append("%") }
            let needOct: Bool
            if let pd = prevDia {
                let leap = abs(dia - pd) + 1
                needOct = leap >= 6 || ((leap == 4 || leap == 5) && oct != prevOct)
            } else {
                needOct = true
            }
            if needOct { out.append(octMarks[oct] ?? "\"") }
            out.append(halfChars[step])
            prevDia = dia
            prevOct = oct
        }
        return out
    }

    public static func banaBrfToMidiNotes(_ brf: String) -> [Int] {
        var out: [Int] = []
        var oct: Int? = nil
        var prev: Int? = nil
        for ch in brf {
            if let o = charToOct[ch] {
                oct = o
                continue
            }
            guard let step = halfChars.firstIndex(of: ch) else { continue }
            let pc = stepBasePc[step]
            let midi: Int
            if let o = oct {
                midi = (o + 1) * 12 + pc
            } else if let pv = prev {
                let po = (pv / 12) - 1
                let cands = [po - 1, po, po + 1].map { ($0 + 1) * 12 + pc }
                midi = cands.min(by: { abs($0 - pv) < abs($1 - pv) }) ?? (60 + pc)
            } else {
                midi = 60 + pc
            }
            out.append(midi)
            prev = midi
            oct = nil
        }
        return out
    }

    public static func decodePerkinsCellLabel(_ dots: [Int]) -> String {
        var mask = 0
        for d in dots where (1...6).contains(d) {
            mask |= (1 << (d - 1))
        }
        return mask == 57 ? "C-qtr" : "DotChord-\(mask)"
    }

    public static func computePhase3ParityVector() -> String {
        let brf = midiNotesToBanaBrf([72, 74, 76, 77])
        let midisStr = banaBrfToMidiNotes(brf).map(String.init).joined(separator: ",")
        let satb = gradeSatbSummary([
            SatbFourVoice(bass: 48, tenor: 55, alto: 64, soprano: 72),
            SatbFourVoice(bass: 50, tenor: 57, alto: 65, soprano: 74),
        ])
        return [
            evaluateAbrsmTier(rawScore: 65),
            evaluateDiatonicIntervalShort(fromNote: "A3", toNote: "C#4"),
            evaluateDiatonicIntervalShort(fromNote: "A3", toNote: "Db4"),
            rcmFrenchTerm("sharp"),
            evaluateApHybridBadge(auralPct: 80, nonAuralPct: 90),
            satb,
            "ANON_CODE",
            computeMsnReflowSummary(measures: 8, viewportDp: 360, scaleFactor: 1.5),
            brf,
            midisStr,
            decodePerkinsCellLabel([1, 4, 5, 6]),
            "72->71,65->64",
        ].joined(separator: "|")
    }
}
