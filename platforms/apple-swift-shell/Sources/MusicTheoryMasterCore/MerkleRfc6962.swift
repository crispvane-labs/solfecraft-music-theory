import CryptoKit
import Foundation

public struct MerkleProofStep: Equatable, Sendable {
    public let siblingHashHex: String
    public let siblingIsRight: Bool

    public init(siblingHashHex: String, siblingIsRight: Bool) {
        self.siblingHashHex = siblingHashHex
        self.siblingIsRight = siblingIsRight
    }
}

public enum MerkleRfc6962 {
    public static let leafDomainPrefix: UInt8 = 0x00
    public static let nodeDomainPrefix: UInt8 = 0x01
    public static let maxBundleItems = 16
    public static let maxItemBytes = 65_536

    public static func sha256(_ data: Data) -> Data {
        Data(SHA256.hash(data: data))
    }

    public static func hashLeaf(label: String, payloadBytes: Data) -> Data {
        var frame = Data()
        frame.append(leafDomainPrefix)
        frame.append(Data(label.utf8))
        frame.append(0x00)
        frame.append(payloadBytes)
        return sha256(frame)
    }

    public static func hashInternalNode(left32: Data, right32: Data) -> Data {
        precondition(left32.count == 32 && right32.count == 32)
        var frame = Data()
        frame.append(nodeDomainPrefix)
        frame.append(left32)
        frame.append(right32)
        return sha256(frame)
    }

    public static func buildRootHexAndProofs(items: [(label: String, payload: Data)]) throws -> (rootHex: String, proofs: [[MerkleProofStep]]) {
        guard !items.isEmpty && items.count <= maxBundleItems else {
            throw NSError(domain: "MerkleRfc6962", code: 1, userInfo: [NSLocalizedDescriptionKey: "Item count must be 1..\(maxBundleItems)"])
        }
        var leafHashes: [Data] = []
        for item in items {
            guard item.payload.count <= maxItemBytes else {
                throw NSError(domain: "MerkleRfc6962", code: 2, userInfo: [NSLocalizedDescriptionKey: "Item \(item.label) exceeds byte cap."])
            }
            leafHashes.append(hashLeaf(label: item.label, payloadBytes: item.payload))
        }

        var proofs = Array(repeating: [MerkleProofStep](), count: items.count)
        var positions = Array(0..<items.count)
        var level = leafHashes

        while level.count > 1 {
            let padded = (level.count % 2 == 1) ? (level + [level.last!]) : level
            for i in 0..<items.count {
                let pos = positions[i]
                let siblingPos = pos ^ 1
                proofs[i].append(
                    MerkleProofStep(
                        siblingHashHex: toHex(padded[siblingPos]),
                        siblingIsRight: pos % 2 == 0
                    )
                )
                positions[i] = pos / 2
            }
            var nextLevel: [Data] = []
            var idx = 0
            while idx < padded.count {
                nextLevel.append(hashInternalNode(left32: padded[idx], right32: padded[idx + 1]))
                idx += 2
            }
            level = nextLevel
        }

        return (toHex(level[0]), proofs)
    }

    public static func verifyInclusionProof(
        label: String,
        payload: Data,
        proof: [MerkleProofStep],
        expectedRootHex: String
    ) -> Bool {
        guard !label.isEmpty, payload.count <= maxItemBytes, proof.count <= 8 else { return false }
        guard let expectedRoot = decodeHex32(expectedRootHex) else { return false }

        var acc = hashLeaf(label: label, payloadBytes: payload)
        for step in proof {
            guard let sibling = decodeHex32(step.siblingHashHex) else { return false }
            acc = step.siblingIsRight
                ? hashInternalNode(left32: acc, right32: sibling)
                : hashInternalNode(left32: sibling, right32: acc)
        }
        return constantTimeEqual32(acc, expectedRoot)
    }

    public static func toHex(_ data: Data) -> String {
        data.map { String(format: "%02x", $0) }.joined()
    }

    public static func decodeHex32(_ hex: String) -> Data? {
        let clean = hex.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard clean.count == 64 else { return nil }
        var out = Data(capacity: 32)
        var i = clean.startIndex
        for _ in 0..<32 {
            let next = clean.index(i, offsetBy: 2)
            guard let byte = UInt8(clean[i..<next], radix: 16) else { return nil }
            out.append(byte)
            i = next
        }
        return out
    }

    public static func constantTimeEqual32(_ a: Data, _ b: Data) -> Bool {
        guard a.count == 32 && b.count == 32 else { return false }
        var diff: UInt8 = 0
        for (ba, bb) in zip(a, b) {
            diff |= (ba ^ bb)
        }
        return diff == 0
    }
}
