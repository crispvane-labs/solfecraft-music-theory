// Solfecraft: Music Theory — HarmonyOS NEXT ArkTS Vault & Audio Contract
// Wire-compatible with MTM_SNIPPET_VAULT_V1 & RFC-6962 MTM_MERKLE_V1 (OHOS CryptoFramework SHA256 + OHAudio)

export interface TheorySnippetDto {
  id: string;
  title: string;
  keySignature: string;
  romanProgression: string;
  midiNotes: number[];
  bpm: number;
  tag: string;
}

export interface UniversalSnippetVaultDto {
  formatVersion: string;
  targetCompatibility: string;
  merkleRootHex: string;
  snippets: TheorySnippetDto[];
}

const SHA256_K: Uint32Array = new Uint32Array([
  0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
  0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
  0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
  0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
  0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
  0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
  0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
  0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
]);

function rotr(x: number, n: number): number {
  return ((x >>> n) | (x << (32 - n))) >>> 0;
}

function encodeUtf8(str: string): Uint8Array {
  const bytes: number[] = [];
  for (let i = 0; i < str.length; i++) {
    const code = str.charCodeAt(i);
    if (code < 0x80) {
      bytes.push(code);
    } else if (code < 0x800) {
      bytes.push(0xc0 | (code >> 6), 0x80 | (code & 0x3f));
    } else if (code >= 0xd800 && code <= 0xdbff && i + 1 < str.length) {
      const next = str.charCodeAt(++i);
      const cp = ((code - 0xd800) << 10) + (next - 0xdc00) + 0x10000;
      bytes.push(0xf0 | (cp >> 18), 0x80 | ((cp >> 12) & 0x3f), 0x80 | ((cp >> 6) & 0x3f), 0x80 | (cp & 0x3f));
    } else {
      bytes.push(0xe0 | (code >> 12), 0x80 | ((code >> 6) & 0x3f), 0x80 | (code & 0x3f));
    }
  }
  return new Uint8Array(bytes);
}

function sha256(msg: Uint8Array): Uint8Array {
  const bitLenHi = Math.floor((msg.length * 8) / 0x100000000);
  const bitLenLo = (msg.length * 8) >>> 0;
  const padLen = ((56 - ((msg.length + 1) % 64)) + 64) % 64;
  const totalLen = msg.length + 1 + padLen + 8;
  const padded = new Uint8Array(totalLen);
  padded.set(msg, 0);
  padded[msg.length] = 0x80;
  const dv = new DataView(padded.buffer);
  dv.setUint32(totalLen - 8, bitLenHi, false);
  dv.setUint32(totalLen - 4, bitLenLo, false);

  const H = new Uint32Array([
    0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a,
    0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19,
  ]);
  const w = new Uint32Array(64);
  for (let off = 0; off < padded.length; off += 64) {
    for (let i = 0; i < 16; i++) {
      w[i] = dv.getUint32(off + i * 4, false);
    }
    for (let i = 16; i < 64; i++) {
      const s0 = rotr(w[i - 15], 7) ^ rotr(w[i - 15], 18) ^ (w[i - 15] >>> 3);
      const s1 = rotr(w[i - 2], 17) ^ rotr(w[i - 2], 19) ^ (w[i - 2] >>> 10);
      w[i] = (w[i - 16] + s0 + w[i - 7] + s1) >>> 0;
    }
    let a = H[0], b = H[1], c = H[2], d = H[3], e = H[4], f = H[5], g = H[6], h = H[7];
    for (let i = 0; i < 64; i++) {
      const S1 = rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25);
      const ch = (e & f) ^ (~e & g);
      const temp1 = (h + S1 + ch + SHA256_K[i] + w[i]) >>> 0;
      const S0 = rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const temp2 = (S0 + maj) >>> 0;
      h = g; g = f; f = e; e = (d + temp1) >>> 0;
      d = c; c = b; b = a; a = (temp1 + temp2) >>> 0;
    }
    H[0] = (H[0] + a) >>> 0; H[1] = (H[1] + b) >>> 0; H[2] = (H[2] + c) >>> 0; H[3] = (H[3] + d) >>> 0;
    H[4] = (H[4] + e) >>> 0; H[5] = (H[5] + f) >>> 0; H[6] = (H[6] + g) >>> 0; H[7] = (H[7] + h) >>> 0;
  }
  const out = new Uint8Array(32);
  const outView = new DataView(out.buffer);
  for (let i = 0; i < 8; i++) outView.setUint32(i * 4, H[i], false);
  return out;
}

export class UniversalSnippetVaultBridge {
  static readonly FORMAT_VERSION: string = 'MTM_SNIPPET_VAULT_V1';
  static readonly LEAF_PREFIX: number = 0x00;
  static readonly NODE_PREFIX: number = 0x01;
  static readonly MAX_ITEMS: number = 16;
  static readonly MAX_FIELD_CHARS: number = 80;
  static readonly MAX_MIDI_NOTES: number = 24;

  static starterSnippets(): TheorySnippetDto[] {
    return [
      {
        id: 'ii_v_i_jazz',
        title: 'Jazz ii-V-I Turnaround',
        keySignature: 'C Major',
        romanProgression: 'ii7 - V7 - Imaj7',
        midiNotes: [62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71],
        bpm: 112,
        tag: 'jazz',
      },
      {
        id: 'andalusian_cadence',
        title: 'Andalusian Phrygian Descent',
        keySignature: 'A Minor',
        romanProgression: 'i - bVII - bVI - V7',
        midiNotes: [57, 60, 64, 55, 59, 62, 53, 57, 60, 52, 56, 59, 62],
        bpm: 96,
        tag: 'modal',
      },
      {
        id: 'modal_dorian_vamp',
        title: 'So What Dorian Vamp',
        keySignature: 'D Dorian',
        romanProgression: 'i11 - bVII11 - i11',
        midiNotes: [50, 55, 60, 65, 69, 48, 53, 58, 63, 67, 50, 55, 60, 65, 69],
        bpm: 108,
        tag: 'quartal',
      },
    ];
  }

  static canonicalPayload(s: TheorySnippetDto): string {
    return `${s.id}|${s.title}|${s.keySignature}|${s.romanProgression}|${s.midiNotes.join(',')}|${s.bpm}|${s.tag}`;
  }

  static hasDisallowedPii(text: string): boolean {
    const emailRe = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/;
    const pathRe = /(\/Users\/|\/home\/|\/var\/|\/tmp\/|[A-Za-z]:\\|https?:\/\/)/i;
    const phoneRe = /\+?\d[\d\s().-]{6,}\d/;
    const ctrlRe = /[\u0000-\u001F\u007F\u200E\u200F\u202A-\u202E\u2066-\u2069]/;
    return emailRe.test(text) || pathRe.test(text) || phoneRe.test(text) || ctrlRe.test(text) || text.includes('|');
  }

  static validateSnippet(s: TheorySnippetDto): boolean {
    if (!/^[a-z0-9_-]{2,40}$/.test(s.id)) return false;
    for (const f of [s.title, s.keySignature, s.romanProgression, s.tag]) {
      if (!f || f.length > UniversalSnippetVaultBridge.MAX_FIELD_CHARS || UniversalSnippetVaultBridge.hasDisallowedPii(f)) {
        return false;
      }
    }
    if (s.midiNotes.length === 0 || s.midiNotes.length > UniversalSnippetVaultBridge.MAX_MIDI_NOTES) return false;
    if (!s.midiNotes.every((n) => Number.isInteger(n) && n >= 21 && n <= 108)) return false;
    return Number.isInteger(s.bpm) && s.bpm >= 30 && s.bpm <= 240;
  }

  static computeMerkleRootHex(snippets: TheorySnippetDto[]): string {
    if (snippets.length === 0 || snippets.length > UniversalSnippetVaultBridge.MAX_ITEMS) {
      throw new Error('Snippet count out of bounds.');
    }
    const seen = new Set<string>();
    let level: Uint8Array[] = [];
    for (const s of snippets) {
      if (!UniversalSnippetVaultBridge.validateSnippet(s) || seen.has(s.id)) {
        throw new Error(`Invalid or duplicate snippet: ${s.id}`);
      }
      seen.add(s.id);
      const label = encodeUtf8(`${s.id}.snippet`);
      const payload = encodeUtf8(UniversalSnippetVaultBridge.canonicalPayload(s));
      const frame = new Uint8Array(1 + label.length + 1 + payload.length);
      frame[0] = UniversalSnippetVaultBridge.LEAF_PREFIX;
      frame.set(label, 1);
      frame[1 + label.length] = 0x00;
      frame.set(payload, 2 + label.length);
      level.push(sha256(frame));
    }
    while (level.length > 1) {
      const padded = level.length % 2 === 1 ? [...level, level[level.length - 1]] : level;
      const next: Uint8Array[] = [];
      for (let i = 0; i < padded.length; i += 2) {
        const node = new Uint8Array(65);
        node[0] = UniversalSnippetVaultBridge.NODE_PREFIX;
        node.set(padded[i], 1);
        node.set(padded[i + 1], 33);
        next.push(sha256(node));
      }
      level = next;
    }
    return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
  }

  static validateVaultShape(vault: UniversalSnippetVaultDto): boolean {
    if (vault.formatVersion !== UniversalSnippetVaultBridge.FORMAT_VERSION) {
      return false;
    }
    if (!/^[0-9a-f]{64}$/i.test(vault.merkleRootHex)) {
      return false;
    }
    try {
      const actual = UniversalSnippetVaultBridge.computeMerkleRootHex(vault.snippets);
      return actual === vault.merkleRootHex.trim().toLowerCase();
    } catch {
      return false;
    }
  }
}
