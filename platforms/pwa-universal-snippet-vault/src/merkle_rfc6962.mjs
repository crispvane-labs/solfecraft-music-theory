const encoder = new TextEncoder();

export const LEAF_DOMAIN_PREFIX = 0x00;
export const NODE_DOMAIN_PREFIX = 0x01;
export const MAX_BUNDLE_ITEMS = 16;
export const MAX_ITEM_BYTES = 65536;
export const MAX_PROOF_DEPTH = 8;

export async function sha256(bytes) {
  const digest = await globalThis.crypto.subtle.digest('SHA-256', bytes);
  return new Uint8Array(digest);
}

export function concatBytes(...arrays) {
  const total = arrays.reduce((sum, arr) => sum + arr.length, 0);
  const out = new Uint8Array(total);
  let offset = 0;
  for (const arr of arrays) {
    out.set(arr, offset);
    offset += arr.length;
  }
  return out;
}

export function bytesToHex(bytes) {
  let hex = '';
  for (let i = 0; i < bytes.length; i += 1) {
    hex += bytes[i].toString(16).padStart(2, '0');
  }
  return hex;
}

export function hexToBytes32(hex) {
  if (typeof hex !== 'string') return null;
  const clean = hex.trim().toLowerCase();
  if (!/^[0-9a-f]{64}$/.test(clean)) return null;
  const out = new Uint8Array(32);
  for (let i = 0; i < 32; i += 1) {
    out[i] = parseInt(clean.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

export function constantTimeEqual32(a, b) {
  if (!(a instanceof Uint8Array) || !(b instanceof Uint8Array)) return false;
  if (a.length !== 32 || b.length !== 32) return false;
  let diff = 0;
  for (let i = 0; i < 32; i += 1) {
    diff |= a[i] ^ b[i];
  }
  return diff === 0;
}

export async function hashLeaf(label, payloadBytes) {
  const labelBytes = encoder.encode(label);
  const frame = concatBytes(
    new Uint8Array([LEAF_DOMAIN_PREFIX]),
    labelBytes,
    new Uint8Array([0x00]),
    payloadBytes,
  );
  return sha256(frame);
}

export async function hashInternalNode(left32, right32) {
  if (left32.length !== 32 || right32.length !== 32) {
    throw new Error('Merkle internal nodes must be 32-byte hashes.');
  }
  const frame = concatBytes(new Uint8Array([NODE_DOMAIN_PREFIX]), left32, right32);
  return sha256(frame);
}

export async function buildMerkleTree(items) {
  if (!Array.isArray(items) || items.length === 0 || items.length > MAX_BUNDLE_ITEMS) {
    throw new Error(`Bundle item count must be 1..${MAX_BUNDLE_ITEMS}.`);
  }
  const leafHashes = [];
  for (const item of items) {
    if (!(item.payloadBytes instanceof Uint8Array) || item.payloadBytes.length > MAX_ITEM_BYTES) {
      throw new Error(`Item ${item.label} exceeds ${MAX_ITEM_BYTES} byte limit.`);
    }
    leafHashes.push(await hashLeaf(item.label, item.payloadBytes));
  }

  const proofs = Array.from({ length: items.length }, () => []);
  const positions = items.map((_, i) => i);
  let level = leafHashes;
  let height = 0;

  while (level.length > 1) {
    const padded = level.length % 2 === 1 ? [...level, level[level.length - 1]] : level;
    for (let i = 0; i < items.length; i += 1) {
      const pos = positions[i];
      const siblingPos = pos ^ 1;
      const siblingIsRight = pos % 2 === 0;
      proofs[i].push({
        siblingHashHex: bytesToHex(padded[siblingPos]),
        siblingIsRight,
      });
      positions[i] = Math.floor(pos / 2);
    }
    const nextLevel = [];
    for (let j = 0; j < padded.length; j += 2) {
      nextLevel.push(await hashInternalNode(padded[j], padded[j + 1]));
    }
    level = nextLevel;
    height += 1;
  }

  return {
    rootHashHex: bytesToHex(level[0]),
    treeHeight: height,
    leaves: items.map((item, idx) => ({
      index: idx,
      label: item.label,
      byteSize: item.payloadBytes.length,
      leafHashHex: bytesToHex(leafHashes[idx]),
      proof: proofs[idx],
    })),
  };
}

export async function verifyInclusionProof(label, payloadBytes, proof, expectedRootHex) {
  if (typeof label !== 'string' || label.length === 0) return false;
  if (!(payloadBytes instanceof Uint8Array) || payloadBytes.length > MAX_ITEM_BYTES) return false;
  if (!Array.isArray(proof) || proof.length > MAX_PROOF_DEPTH) return false;
  const expectedRoot = hexToBytes32(expectedRootHex);
  if (!expectedRoot) return false;

  let acc = await hashLeaf(label, payloadBytes);
  for (const step of proof) {
    const sibling = hexToBytes32(step.siblingHashHex);
    if (!sibling) return false;
    acc = step.siblingIsRight
      ? await hashInternalNode(acc, sibling)
      : await hashInternalNode(sibling, acc);
  }
  return constantTimeEqual32(acc, expectedRoot);
}
