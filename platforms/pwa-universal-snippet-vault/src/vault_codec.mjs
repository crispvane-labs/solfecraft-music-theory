import {
  buildMerkleTree,
  constantTimeEqual32,
  hexToBytes32,
  MAX_BUNDLE_ITEMS,
} from './merkle_rfc6962.mjs';

const encoder = new TextEncoder();

export const FORMAT_VERSION = 'MTM_SNIPPET_VAULT_V1';
export const TARGET_COMPATIBILITY =
  'macOS,iPadOS,iOS,visionOS,Android,Foldables,DeX,EInk,GrapheneOS,FireOS,ChromeOS,AluminiumOS,AndroidXR,HarmonyOS,Windows-x64-ARM64,Linux-x64-ARM64,SteamOS,FreeBSD,OpenBSD,PWA,WebExtensions-MV3';
export const MAX_VAULT_BYTES = 65536;
export const MAX_FIELD_CHARS = 80;
export const MAX_MIDI_NOTES = 24;

const ID_REGEX = /^[a-z0-9_-]{2,40}$/;
const CONTROL_OR_BIDI_REGEX = /[\u0000-\u001F\u007F\u200E\u200F\u202A-\u202E\u2066-\u2069]/;
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\/var\/|\/tmp\/|[A-Za-z]:\\|https?:\/\/|\+?\d[\d\s().-]{6,}\d)/i;

export function defaultStarterSnippets() {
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

export function validateSnippet(snippet) {
  if (!snippet || typeof snippet !== 'object') {
    throw new Error('Snippet must be an object.');
  }
  const id = String(snippet.id ?? '').trim();
  if (!ID_REGEX.test(id)) {
    throw new Error(`Invalid snippet id '${id}'.`);
  }
  const title = String(snippet.title ?? '').trim();
  const keySignature = String(snippet.keySignature ?? '').trim();
  const romanProgression = String(snippet.romanProgression ?? '').trim();
  const tag = String(snippet.tag ?? '').trim();

  for (const field of [title, keySignature, romanProgression, tag]) {
    if (!field || field.length > MAX_FIELD_CHARS) {
      throw new Error(`Snippet field exceeds 1..${MAX_FIELD_CHARS} chars.`);
    }
    if (field.includes('|') || CONTROL_OR_BIDI_REGEX.test(field) || PII_REGEX.test(field)) {
      throw new Error(`Blocked disallowed control, delimiter, path, URL, or PII text in '${id}'.`);
    }
  }
  if (!Array.isArray(snippet.midiNotes) || snippet.midiNotes.length === 0 || snippet.midiNotes.length > MAX_MIDI_NOTES) {
    throw new Error(`Snippet '${id}' must contain 1..${MAX_MIDI_NOTES} MIDI notes.`);
  }
  const midiNotes = snippet.midiNotes.map((n) => Number(n));
  if (midiNotes.some((n) => !Number.isInteger(n) || n < 21 || n > 108)) {
    throw new Error(`Snippet '${id}' contains out-of-range MIDI pitch (21..108).`);
  }
  const bpm = Number(snippet.bpm);
  if (!Number.isInteger(bpm) || bpm < 30 || bpm > 240) {
    throw new Error(`Snippet '${id}' BPM must be 30..240.`);
  }
  return { id, title, keySignature, romanProgression, midiNotes, bpm, tag };
}

export function canonicalPayloadString(snippet) {
  return `${snippet.id}|${snippet.title}|${snippet.keySignature}|${snippet.romanProgression}|${snippet.midiNotes.join(',')}|${snippet.bpm}|${snippet.tag}`;
}

export async function computeVaultMerkleRootHex(snippets) {
  if (!Array.isArray(snippets) || snippets.length === 0 || snippets.length > MAX_BUNDLE_ITEMS) {
    throw new Error(`Universal Vault supports 1..${MAX_BUNDLE_ITEMS} snippets.`);
  }
  const seenIds = new Set();
  const validated = [];
  for (const raw of snippets) {
    const clean = validateSnippet(raw);
    if (seenIds.has(clean.id)) {
      throw new Error(`Duplicate snippet id '${clean.id}'.`);
    }
    seenIds.add(clean.id);
    validated.push(clean);
  }
  const leaves = validated.map((s) => ({
    label: `${s.id}.snippet`,
    payloadBytes: encoder.encode(canonicalPayloadString(s)),
  }));
  const tree = await buildMerkleTree(leaves);
  return { rootHashHex: tree.rootHashHex, validated };
}

export async function encodeVault(snippets) {
  const { rootHashHex, validated } = await computeVaultMerkleRootHex(snippets);
  const payload = {
    formatVersion: FORMAT_VERSION,
    targetCompatibility: TARGET_COMPATIBILITY,
    merkleRootHex: rootHashHex,
    snippets: validated,
  };
  const json = `${JSON.stringify(payload, null, 2)}\n`;
  if (encoder.encode(json).length > MAX_VAULT_BYTES) {
    throw new Error(`Vault JSON exceeds ${MAX_VAULT_BYTES} bytes.`);
  }
  return json;
}

export async function decodeAndVerifyVault(jsonText) {
  if (typeof jsonText !== 'string' || jsonText.length === 0) {
    throw new Error('Vault JSON is empty.');
  }
  if (encoder.encode(jsonText).length > MAX_VAULT_BYTES) {
    throw new Error(`Vault JSON exceeds ${MAX_VAULT_BYTES} bytes.`);
  }
  if (PII_REGEX.test(jsonText)) {
    throw new Error('Blocked disallowed path, URL, email, or phone PII in imported vault.');
  }
  const parsed = JSON.parse(jsonText);
  if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('Vault JSON root must be a JSON object.');
  }
  if (parsed.formatVersion !== FORMAT_VERSION) {
    throw new Error(`Unsupported vault format '${parsed.formatVersion}'.`);
  }
  const declaredRootBytes = hexToBytes32(parsed.merkleRootHex);
  if (!declaredRootBytes) {
    throw new Error('Invalid merkleRootHex.');
  }
  const { rootHashHex, validated } = await computeVaultMerkleRootHex(parsed.snippets);
  const actualRootBytes = hexToBytes32(rootHashHex);
  if (!actualRootBytes || !constantTimeEqual32(declaredRootBytes, actualRootBytes)) {
    throw new Error('Universal Snippet Vault Merkle verification failed.');
  }
  return {
    formatVersion: FORMAT_VERSION,
    targetCompatibility: String(parsed.targetCompatibility ?? TARGET_COMPATIBILITY),
    merkleRootHex: rootHashHex,
    snippets: validated,
  };
}
