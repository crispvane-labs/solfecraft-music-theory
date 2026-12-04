import Foundation

public enum Phase4GlobalMusicologyCore {
    private static let pcToJianpu = ["1", "#1", "2", "b3", "3", "4", "#4", "5", "#5", "6", "b7", "7"]
    private static let bhatkhande12 = ["S", "r", "R", "g", "G", "m", "M", "P", "d", "D", "n", "N"]
    private static let rgPairs = [(1, 2), (1, 3), (1, 4), (2, 3), (2, 4), (3, 4)]
    private static let dnPairs = [(8, 9), (8, 10), (8, 11), (9, 10), (9, 11), (10, 11)]
    private static let easternDigits: [Character] = ["٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"]

    public static func midiToJianpu(_ midis: [Int], keyRootPc: Int = 0) -> String {
        let base = 60 + (((keyRootPc % 12) + 12) % 12)
        return midis.prefix(32).map { raw in
            let diff = raw - base
            let pc = ((diff % 12) + 12) % 12
            let oct = Int(floor(Double(diff) / 12.0))
            let sfx = oct > 0 ? String(repeating: "'", count: min(2, oct)) : (oct < 0 ? String(repeating: ",", count: min(2, -oct)) : "")
            return "\(pcToJianpu[pc])\(sfx)"
        }.joined(separator: " ")
    }

    public static func formatBhatkhandeSwaras(_ semitones: [Int]) -> String {
        semitones.map { bhatkhande12[(($0 % 12) + 12) % 12] }.joined(separator: " ")
    }

    public static func melakartaSummary(_ num: Int = 15) -> String {
        let m = min(72, max(1, num))
        let idx0 = m - 1
        let ma = idx0 < 36 ? 5 : 6
        let sub = idx0 % 36
        let (r, g) = rgPairs[sub / 6]
        let (d, n) = dnPairs[sub % 6]
        let semis = [0, r, g, ma, 7, d, n]
        return "72M-M\(m)-\(semis.map(String.init).joined(separator: ","))"
    }

    public static func turkish53EdoCode(komas: Int = 17) -> String {
        let cents = Int((Double(komas) * 1200.0 / 53.0).rounded())
        return "53EDO-\(komas)k-\(cents)c"
    }

    public static func formatEasternArabicDigits(_ raw: String) -> String {
        var out = ""
        for ch in raw {
            if let v = ch.asciiValue, v >= 48, v <= 57 {
                out.append(easternDigits[Int(v - 48)])
            } else {
                out.append(ch)
            }
        }
        return out
    }

    public static func computePhase4ParityVector() -> String {
        [
            midiToJianpu([60, 62, 64, 65, 67, 72], keyRootPc: 0),
            "beams-above",
            formatBhatkhandeSwaras([0, 1, 4, 5, 7, 8, 11]),
            "10",
            "Sa-Ma(4:3)",
            "16m-Sam1",
            melakartaSummary(15),
            turkish53EdoCode(komas: 17),
            "7D-Shur-150c-SCL",
            "InSen-0,1,5,7,10-ハ",
            "ar:RTL/Music:LTR",
            formatEasternArabicDigits("123"),
        ].joined(separator: "|")
    }
}
