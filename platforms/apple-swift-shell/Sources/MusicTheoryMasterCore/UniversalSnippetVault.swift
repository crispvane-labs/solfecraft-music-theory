import Foundation

public struct TheorySnippet: Codable, Equatable, Sendable {
    public let id: String
    public let title: String
    public let keySignature: String
    public let romanProgression: String
    public let midiNotes: [Int]
    public let bpm: Int
    public let tag: String

    public init(
        id: String,
        title: String,
        keySignature: String,
        romanProgression: String,
        midiNotes: [Int],
        bpm: Int,
        tag: String
    ) {
        self.id = id
        self.title = title
        self.keySignature = keySignature
        self.romanProgression = romanProgression
        self.midiNotes = midiNotes
        self.bpm = bpm
        self.tag = tag
    }
}

public struct UniversalSnippetVaultDocument: Codable, Equatable, Sendable {
    public let formatVersion: String
    public let targetCompatibility: String
    public let merkleRootHex: String
    public let snippets: [TheorySnippet]

    public init(
        formatVersion: String,
        targetCompatibility: String,
        merkleRootHex: String,
        snippets: [TheorySnippet]
    ) {
        self.formatVersion = formatVersion
        self.targetCompatibility = targetCompatibility
        self.merkleRootHex = merkleRootHex
        self.snippets = snippets
    }

    private enum CodingKeys: String, CodingKey {
        case formatVersion
        case targetCompatibility
        case merkleRootHex
        case snippets
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.formatVersion = try container.decode(String.self, forKey: .formatVersion)
        self.targetCompatibility = try container.decodeIfPresent(String.self, forKey: .targetCompatibility)
            ?? UniversalSnippetVault.defaultTargetCompatibility
        self.merkleRootHex = try container.decode(String.self, forKey: .merkleRootHex)
        self.snippets = try container.decode([TheorySnippet].self, forKey: .snippets)
    }
}

public enum UniversalSnippetVault {
    public static let formatVersion = "MTM_SNIPPET_VAULT_V1"
    public static let defaultTargetCompatibility = "macOS,iPadOS,iOS,visionOS,Android,Foldables,DeX,EInk,GrapheneOS,FireOS,ChromeOS,AluminiumOS,AndroidXR,HarmonyOS,Windows-x64-ARM64,Linux-x64-ARM64,SteamOS,FreeBSD,OpenBSD,PWA,WebExtensions-MV3"
    public static let maxVaultBytes = 65_536
    public static let maxFieldChars = 80
    public static let maxMidiNotes = 24

    public static func defaultStarterSnippets() -> [TheorySnippet] {
        [
            TheorySnippet(
                id: "ii_v_i_jazz",
                title: "Jazz ii-V-I Turnaround",
                keySignature: "C Major",
                romanProgression: "ii7 - V7 - Imaj7",
                midiNotes: [62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71],
                bpm: 112,
                tag: "jazz"
            ),
            TheorySnippet(
                id: "andalusian_cadence",
                title: "Andalusian Phrygian Descent",
                keySignature: "A Minor",
                romanProgression: "i - bVII - bVI - V7",
                midiNotes: [57, 60, 64, 55, 59, 62, 53, 57, 60, 52, 56, 59, 62],
                bpm: 96,
                tag: "modal"
            ),
            TheorySnippet(
                id: "modal_dorian_vamp",
                title: "So What Dorian Vamp",
                keySignature: "D Dorian",
                romanProgression: "i11 - bVII11 - i11",
                midiNotes: [50, 55, 60, 65, 69, 48, 53, 58, 63, 67, 50, 55, 60, 65, 69],
                bpm: 108,
                tag: "quartal"
            ),
        ]
    }

    public static func containsDisallowedPii(_ text: String) -> Bool {
        let patterns = [
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",
            "/Users/",
            "/home/",
            "/var/",
            "/tmp/",
            "[A-Za-z]:\\\\",
            "https?://",
            "\\+?\\d[\\d\\s().-]{6,}\\d",
        ]
        for p in patterns {
            if let regex = try? NSRegularExpression(pattern: p, options: [.caseInsensitive]) {
                let range = NSRange(text.startIndex..<text.endIndex, in: text)
                if regex.firstMatch(in: text, options: [], range: range) != nil {
                    return true
                }
            }
        }
        return false
    }

    public static func containsDisallowedControlOrBidi(_ text: String) -> Bool {
        for scalar in text.unicodeScalars {
            let v = scalar.value
            if v < 0x20 || v == 0x7F || v == 0x200E || v == 0x200F || (0x202A...0x202E).contains(v) || (0x2066...0x2069).contains(v) {
                return true
            }
        }
        return false
    }

    public static func isValidSnippetId(_ id: String) -> Bool {
        guard (2...40).contains(id.count) else { return false }
        return id.unicodeScalars.allSatisfy { s in
            (97...122).contains(s.value) || (48...57).contains(s.value) || s.value == 95 || s.value == 45
        }
    }

    public static func canonicalPayloadString(_ s: TheorySnippet) -> String {
        let notesCsv = s.midiNotes.map { String($0) }.joined(separator: ",")
        return "\(s.id)|\(s.title)|\(s.keySignature)|\(s.romanProgression)|\(notesCsv)|\(s.bpm)|\(s.tag)"
    }

    private static func validateSnippet(_ raw: TheorySnippet) throws -> TheorySnippet {
        let id = raw.id.trimmingCharacters(in: .whitespacesAndNewlines)
        guard isValidSnippetId(id) else {
            throw NSError(domain: "UniversalSnippetVault", code: 2, userInfo: [NSLocalizedDescriptionKey: "Invalid snippet id '\(id)'."])
        }
        let title = raw.title.trimmingCharacters(in: .whitespacesAndNewlines)
        let keySignature = raw.keySignature.trimmingCharacters(in: .whitespacesAndNewlines)
        let romanProgression = raw.romanProgression.trimmingCharacters(in: .whitespacesAndNewlines)
        let tag = raw.tag.trimmingCharacters(in: .whitespacesAndNewlines)

        for field in [title, keySignature, romanProgression, tag] {
            guard !field.isEmpty && field.count <= maxFieldChars else {
                throw NSError(domain: "UniversalSnippetVault", code: 2, userInfo: [NSLocalizedDescriptionKey: "Snippet field exceeds 1..\(maxFieldChars) chars."])
            }
            guard !field.contains("|"), !containsDisallowedControlOrBidi(field), !containsDisallowedPii(field) else {
                throw NSError(domain: "UniversalSnippetVault", code: 2, userInfo: [NSLocalizedDescriptionKey: "Blocked PII, pipe delimiter, control char, or URL in '\(id)'."])
            }
        }
        guard !raw.midiNotes.isEmpty && raw.midiNotes.count <= maxMidiNotes,
              raw.midiNotes.allSatisfy({ $0 >= 21 && $0 <= 108 }),
              (30...240).contains(raw.bpm) else {
            throw NSError(domain: "UniversalSnippetVault", code: 3, userInfo: [NSLocalizedDescriptionKey: "Invalid MIDI notes, pitch, or BPM bounds in '\(id)'."])
        }
        return TheorySnippet(
            id: id,
            title: title,
            keySignature: keySignature,
            romanProgression: romanProgression,
            midiNotes: raw.midiNotes,
            bpm: raw.bpm,
            tag: tag
        )
    }

    public static func computeMerkleRootHex(snippets: [TheorySnippet]) throws -> String {
        guard !snippets.isEmpty && snippets.count <= MerkleRfc6962.maxBundleItems else {
            throw NSError(domain: "UniversalSnippetVault", code: 1, userInfo: [NSLocalizedDescriptionKey: "Snippet count out of bounds."])
        }
        var seenIds = Set<String>()
        var items: [(label: String, payload: Data)] = []
        for raw in snippets {
            let s = try validateSnippet(raw)
            guard seenIds.insert(s.id).inserted else {
                throw NSError(domain: "UniversalSnippetVault", code: 2, userInfo: [NSLocalizedDescriptionKey: "Duplicate snippet id '\(s.id)'."])
            }
            items.append((label: "\(s.id).snippet", payload: Data(canonicalPayloadString(s).utf8)))
        }
        let result = try MerkleRfc6962.buildRootHexAndProofs(items: items)
        return result.rootHex
    }

    public static func encodeVault(snippets: [TheorySnippet]) throws -> Data {
        let rootHex = try computeMerkleRootHex(snippets: snippets)
        let validated = try snippets.map(validateSnippet)
        let doc = UniversalSnippetVaultDocument(
            formatVersion: formatVersion,
            targetCompatibility: defaultTargetCompatibility,
            merkleRootHex: rootHex,
            snippets: validated
        )
        let enc = JSONEncoder()
        enc.outputFormatting = [.prettyPrinted, .sortedKeys]
        let data = try enc.encode(doc)
        guard data.count <= maxVaultBytes else {
            throw NSError(domain: "UniversalSnippetVault", code: 4, userInfo: [NSLocalizedDescriptionKey: "Vault JSON exceeds 64 KB cap."])
        }
        return data
    }

    public static func decodeAndVerifyVault(data: Data) throws -> UniversalSnippetVaultDocument {
        guard !data.isEmpty && data.count <= maxVaultBytes else {
            throw NSError(domain: "UniversalSnippetVault", code: 5, userInfo: [NSLocalizedDescriptionKey: "Invalid vault payload size."])
        }
        guard let txt = String(data: data, encoding: .utf8), !containsDisallowedPii(txt) else {
            throw NSError(domain: "UniversalSnippetVault", code: 6, userInfo: [NSLocalizedDescriptionKey: "Invalid UTF-8 or blocked PII in imported vault JSON."])
        }
        let doc = try JSONDecoder().decode(UniversalSnippetVaultDocument.self, from: data)
        guard doc.formatVersion == formatVersion else {
            throw NSError(domain: "UniversalSnippetVault", code: 7, userInfo: [NSLocalizedDescriptionKey: "Unsupported vault version."])
        }
        let expectedRoot = try computeMerkleRootHex(snippets: doc.snippets)
        guard let a = MerkleRfc6962.decodeHex32(expectedRoot),
              let b = MerkleRfc6962.decodeHex32(doc.merkleRootHex),
              MerkleRfc6962.constantTimeEqual32(a, b) else {
            throw NSError(domain: "UniversalSnippetVault", code: 8, userInfo: [NSLocalizedDescriptionKey: "Vault Merkle integrity mismatch."])
        }
        return doc
    }
}
