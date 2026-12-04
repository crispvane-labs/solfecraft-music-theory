import Foundation

public enum CvdPreset: String, CaseIterable, Sendable {
    case standard = "standard"
    case protanopia = "protanopia"
    case deuteranopia = "deuteranopia"
    case tritanopia = "tritanopia"
    case achromatopsia = "achromatopsia"
}

public struct SensoryCalmProfile: Equatable, Sendable {
    public let enabled: Bool
    public let untimedDrills: Bool
    public let muteErrorBuzzers: Bool
    public let softenAudioEnvelope: Bool
    public let hideCountdownAndStreaks: Bool
    public let microSessionMinutes: Int

    public init(
        enabled: Bool = false,
        untimedDrills: Bool = true,
        muteErrorBuzzers: Bool = true,
        softenAudioEnvelope: Bool = true,
        hideCountdownAndStreaks: Bool = true,
        microSessionMinutes: Int = 3
    ) {
        self.enabled = enabled
        self.untimedDrills = untimedDrills
        self.muteErrorBuzzers = muteErrorBuzzers
        self.softenAudioEnvelope = softenAudioEnvelope
        self.hideCountdownAndStreaks = hideCountdownAndStreaks
        self.microSessionMinutes = microSessionMinutes
    }

    public var envelopeGainMultiplier: Double {
        (enabled && softenAudioEnvelope) ? 0.65 : 1.0
    }
}

public enum PitchDialect: String, CaseIterable, Sendable {
    case english, germanNordic, dutch, romanceFixedDo, movableDoMinor, movableLaMinor, japaneseIroha
}

public enum DurationDialect: String, CaseIterable, Sendable {
    case us, uk
}

public enum RegionalDialectEngine {
    private static let enSharp = ["C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"]
    private static let enFlat  = ["C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B"]
    private static let deSharp = ["C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "H"]
    private static let deFlat  = ["C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "B", "H"]
    private static let nlSharp = ["C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "B"]
    private static let nlFlat  = ["C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "Bes", "B"]
    private static let roSharp = ["Do", "Do♯", "Ré", "Ré♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "La♯", "Si"]
    private static let roFlat  = ["Do", "Ré♭", "Ré", "Mi♭", "Mi", "Fa", "Sol♭", "Sol", "La♭", "La", "Si♭", "Si"]
    private static let jpSharp = ["ハ", "嬰ハ", "ニ", "嬰ニ", "ホ", "ヘ", "嬰ヘ", "ト", "嬰ト", "イ", "嬰イ", "ロ"]
    private static let jpFlat  = ["ハ", "変ニ", "ニ", "変ホ", "ホ", "ヘ", "変ト", "ト", "変イ", "イ", "変ロ", "ロ"]
    private static let movDo   = ["Do", "Ra", "Re", "Me", "Mi", "Fa", "Fi", "Sol", "Le", "La", "Te", "Ti"]
    private static let movLa   = ["La", "Li", "Ti", "Do", "Di", "Re", "Ri", "Mi", "Fa", "Fi", "Sol", "Si"]

    public static func formatPitchClass(
        _ pc: Int,
        dialect: PitchDialect,
        preferFlats: Bool = false,
        keyRootPc: Int = 0,
        isMinorKey: Bool = false
    ) -> String {
        let c = ((pc % 12) + 12) % 12
        let rel = ((c - (((keyRootPc % 12) + 12) % 12)) + 12) % 12
        switch dialect {
        case .english: return preferFlats ? enFlat[c] : enSharp[c]
        case .germanNordic: return preferFlats ? deFlat[c] : deSharp[c]
        case .dutch: return preferFlats ? nlFlat[c] : nlSharp[c]
        case .romanceFixedDo: return preferFlats ? roFlat[c] : roSharp[c]
        case .japaneseIroha: return preferFlats ? jpFlat[c] : jpSharp[c]
        case .movableDoMinor: return movDo[rel]
        case .movableLaMinor: return isMinorKey ? movLa[rel] : movDo[rel]
        }
    }

    public static func formatKeyName(rootPc: Int, isMinor: Bool, dialect: PitchDialect, preferFlats: Bool = false) -> String {
        let base = formatPitchClass(rootPc, dialect: dialect, preferFlats: preferFlats)
        switch dialect {
        case .germanNordic: return isMinor ? "\(base.lowercased())-Moll" : "\(base)-Dur"
        case .dutch: return isMinor ? "\(base) klein" : "\(base) groot"
        case .romanceFixedDo: return isMinor ? "\(base) mineur" : "\(base) majeur"
        case .japaneseIroha: return isMinor ? "\(base)短調" : "\(base)長調"
        case .english, .movableDoMinor, .movableLaMinor: return isMinor ? "\(base) minor" : "\(base) Major"
        }
    }

    public static func formatDurationTerm(unit: String, dialect: DurationDialect) -> String {
        let uk = ["whole": "semibreve", "half": "minim", "quarter": "crotchet", "eighth": "quaver", "sixteenth": "semiquaver", "measure": "bar"]
        let us = ["whole": "whole", "half": "half", "quarter": "quarter", "eighth": "eighth", "sixteenth": "sixteenth", "measure": "measure"]
        return (dialect == .uk ? uk[unit] : us[unit]) ?? unit
    }
}

public enum TalkingScoreNarrator {
    private static let sharpNames = ["C", "C-sharp", "D", "D-sharp", "E", "F", "F-sharp", "G", "G-sharp", "A", "A-sharp", "B"]

    public static func narrateChordSymbol(rootPc: Int, qualityCode: String) -> String {
        let c = ((rootPc % 12) + 12) % 12
        let qMap = [
            "maj": "major triad", "min": "minor triad", "dim": "diminished triad", "aug": "augmented triad",
            "maj7": "major seventh", "min7": "minor seventh", "dom7": "dominant seventh",
            "m7b5": "half-diminished seventh", "dim7": "fully diminished seventh",
        ]
        let q = qMap[qualityCode.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()] ?? qualityCode
        return "\(sharpNames[c]) \(q)"
    }
}

public enum ExplainWhyDiagnostic {
    public static func sharedPitchClasses(expectedMidi: [Int], chosenMidi: [Int]) -> [Int] {
        let exp = Set(expectedMidi.map { (($0 % 12) + 12) % 12 })
        let cho = Set(chosenMidi.map { (($0 % 12) + 12) % 12 })
        return exp.intersection(cho).sorted()
    }
}

public enum Sm2Rating: Sendable { case again, hard, good, easy }

public struct Sm2CardState: Equatable, Sendable {
    public let easeFactor: Double
    public let intervalDays: Int
    public let repetitions: Int
    public let lapses: Int

    public init(easeFactor: Double = 2.5, intervalDays: Int = 0, repetitions: Int = 0, lapses: Int = 0) {
        self.easeFactor = easeFactor
        self.intervalDays = intervalDays
        self.repetitions = repetitions
        self.lapses = lapses
    }
}

public enum Sm2Scheduler {
    public static func review(_ state: Sm2CardState, rating: Sm2Rating) -> Sm2CardState {
        switch rating {
        case .again:
            return Sm2CardState(easeFactor: ((max(1.3, state.easeFactor - 0.2) * 100).rounded() / 100), intervalDays: 1, repetitions: 0, lapses: state.lapses + 1)
        case .hard:
            let nextInt = state.repetitions == 0 ? 1 : max(2, Int((Double(state.intervalDays) * 1.2).rounded()))
            return Sm2CardState(easeFactor: ((max(1.3, state.easeFactor - 0.14) * 100).rounded() / 100), intervalDays: nextInt, repetitions: state.repetitions + 1, lapses: state.lapses)
        case .good:
            let nextInt: Int
            if state.repetitions == 0 { nextInt = 1 }
            else if state.repetitions == 1 { nextInt = 6 }
            else { nextInt = max(state.intervalDays + 1, Int((Double(state.intervalDays) * state.easeFactor).rounded())) }
            return Sm2CardState(easeFactor: ((state.easeFactor * 100).rounded() / 100), intervalDays: nextInt, repetitions: state.repetitions + 1, lapses: state.lapses)
        case .easy:
            let nextInt: Int
            if state.repetitions == 0 { nextInt = 4 }
            else if state.repetitions == 1 { nextInt = 8 }
            else { nextInt = max(state.intervalDays + 2, Int((Double(state.intervalDays) * state.easeFactor * 1.3).rounded())) }
            return Sm2CardState(easeFactor: ((min(3.0, state.easeFactor + 0.1) * 100).rounded() / 100), intervalDays: nextInt, repetitions: state.repetitions + 1, lapses: state.lapses)
        }
    }
}

public enum FunctionalDroneEar {
    public static func buildCadencePrimeMidi(rootPc: Int) -> [[Int]] {
        let base = 48 + (((rootPc % 12) + 12) % 12)
        return [
            [base, base + 12, base + 16, base + 19],
            [base + 5, base + 12, base + 17, base + 21],
            [base + 7, base + 11, base + 14, base + 19],
            [base, base + 12, base + 16, base + 19],
        ]
    }
}

public enum RiemannianFunctionMapper {
    public static func mapFunction(roman: String, isMinor: Bool = false) -> String {
        let maj = ["I": "T", "ii": "Sp", "iii": "Dp", "IV": "S", "V": "D", "V7": "D7", "vi": "Tp", "vii°": "Đ7"]
        let min = ["i": "t", "ii°": "s6", "♭III": "tP", "iv": "s", "V": "D", "v": "d", "♭VI": "sP", "♭VII": "dP"]
        let key = roman.trimmingCharacters(in: .whitespacesAndNewlines)
        return (isMinor ? min[key] : maj[key]) ?? key
    }

    public static func computePhase1ParityVector() -> String {
        let s1 = Sm2Scheduler.review(Sm2CardState(), rating: .good)
        let s2 = Sm2Scheduler.review(s1, rating: .good)
        let s3 = Sm2Scheduler.review(s2, rating: .good)
        let shared = ExplainWhyDiagnostic.sharedPitchClasses(expectedMidi: [57, 60, 65], chosenMidi: [62, 65, 69]).map(String.init).joined(separator: ",")
        return [
            RegionalDialectEngine.formatPitchClass(11, dialect: .germanNordic),
            RegionalDialectEngine.formatPitchClass(10, dialect: .germanNordic, preferFlats: true),
            RegionalDialectEngine.formatKeyName(rootPc: 2, isMinor: false, dialect: .germanNordic),
            RegionalDialectEngine.formatPitchClass(0, dialect: .japaneseIroha),
            RegionalDialectEngine.formatPitchClass(6, dialect: .japaneseIroha),
            RegionalDialectEngine.formatDurationTerm(unit: "quarter", dialect: .uk),
            TalkingScoreNarrator.narrateChordSymbol(rootPc: 1, qualityCode: "m7b5"),
            mapFunction(roman: "vii°", isMinor: false),
            "\(s1.intervalDays),\(s2.intervalDays),\(s3.intervalDays)",
            shared,
        ].joined(separator: "|")
    }
}
