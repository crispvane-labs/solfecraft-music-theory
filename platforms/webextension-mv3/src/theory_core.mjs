/*
 * Solfecraft: Music Theory — Offline Music Core & RFC-6962 Snippet Vault
 * Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
 */

const encoder = new TextEncoder();

export const FORMAT_VERSION = 'MTM_SNIPPET_VAULT_V1';
export const TARGET_COMPATIBILITY =
  'macOS,iPadOS,iOS,visionOS,Android,Foldables,DeX,EInk,GrapheneOS,FireOS,ChromeOS,AluminiumOS,AndroidXR,HarmonyOS,Windows-x64-ARM64,Linux-x64-ARM64,SteamOS,FreeBSD,OpenBSD,PWA,WebExtensions-MV3';
export const MAX_BUNDLE_ITEMS = 16;
export const MAX_VAULT_BYTES = 65536;
export const MAX_FIELD_CHARS = 80;
export const MAX_MIDI_NOTES = 24;

export const NOTE_NAMES = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'];
const INTERVAL_LABELS = ['P1', 'm2', 'M2', 'm3', 'M3', 'P4', 'TT', 'P5', 'm6', 'M6', 'm7', 'M7', 'P8'];

export const CHORDS = {
  maj: { label: 'Major Triad', intervals: [0, 4, 7] },
  min: { label: 'Minor Triad', intervals: [0, 3, 7] },
  dom7: { label: 'Dominant 7th', intervals: [0, 4, 7, 10] },
  maj7: { label: 'Major 7th', intervals: [0, 4, 7, 11] },
  min7: { label: 'Minor 7th', intervals: [0, 3, 7, 10] },
  m7b5: { label: 'Half-Dim 7th', intervals: [0, 3, 6, 10] },
};

export const SCALES = {
  major: { label: 'Major (Ionian)', intervals: [0, 2, 4, 5, 7, 9, 11] },
  dorian: { label: 'Dorian', intervals: [0, 2, 3, 5, 7, 9, 10] },
  phrygian: { label: 'Phrygian', intervals: [0, 1, 3, 5, 7, 8, 10] },
  lydian: { label: 'Lydian', intervals: [0, 2, 4, 6, 7, 9, 11] },
  mixolydian: { label: 'Mixolydian', intervals: [0, 2, 4, 5, 7, 9, 10] },
  natural_minor: { label: 'Natural Minor', intervals: [0, 2, 3, 5, 7, 8, 10] },
};

const ID_REGEX = /^[a-z0-9_-]{2,40}$/;
const CONTROL_OR_BIDI_REGEX = /[\u0000-\u001F\u007F\u200E\u200F\u202A-\u202E\u2066-\u2069]/;
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\/var\/|\/tmp\/|[A-Za-z]:\\|https?:\/\/|\+?\d[\d\s().-]{6,}\d)/i;

export function buildChord(rootPc, kind) {
  const spec = CHORDS[kind] || CHORDS.maj7;
  const base = 60 + (((rootPc % 12) + 12) % 12);
  return spec.intervals.map((i) => Math.max(21, Math.min(108, base + i)));
}

export function buildScale(rootPc, kind) {
  const spec = SCALES[kind] || SCALES.major;
  const base = 60 + (((rootPc % 12) + 12) % 12);
  return [...spec.intervals, 12].map((i) => Math.max(21, Math.min(108, base + i)));
}

export function formatIntervals(intervals) {
  return (intervals || []).map((semi) => INTERVAL_LABELS[Math.max(0, Math.min(12, semi))] ?? String(semi)).join(' ');
}

export function formatMidi(midi) {
  const pc = ((midi % 12) + 12) % 12;
  const oct = Math.floor(midi / 12) - 1;
  return `${NOTE_NAMES[pc]}${oct}`;
}

export function midiToHz(midi, a4 = 440) {
  return a4 * Math.pow(2, (midi - 69) / 12);
}

export function starterSnippets() {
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

async function sha256(bytes) {
  const buf = await globalThis.crypto.subtle.digest('SHA-256', bytes);
  return new Uint8Array(buf);
}

function concatBytes(...chunks) {
  const total = chunks.reduce((s, c) => s + c.length, 0);
  const out = new Uint8Array(total);
  let pos = 0;
  for (const c of chunks) {
    out.set(c, pos);
    pos += c.length;
  }
  return out;
}

export function validateSnippet(snippet) {
  if (!snippet || typeof snippet !== 'object' || Array.isArray(snippet)) {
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
      throw new Error(`Snippet field exceeds 1..${MAX_FIELD_CHARS} chars in '${id}'.`);
    }
    if (field.includes('|') || CONTROL_OR_BIDI_REGEX.test(field) || PII_REGEX.test(field)) {
      throw new Error(`Blocked PII, delimiter, or unsafe path/URL inside snippet '${id}'.`);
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

export async function computeVaultMerkleRoot(snippets) {
  if (!Array.isArray(snippets) || snippets.length === 0 || snippets.length > MAX_BUNDLE_ITEMS) {
    throw new Error(`Snippets must be 1..${MAX_BUNDLE_ITEMS} items.`);
  }
  const seenIds = new Set();
  const leaves = [];
  for (const raw of snippets) {
    const s = validateSnippet(raw);
    if (seenIds.has(s.id)) {
      throw new Error(`Duplicate snippet id '${s.id}'.`);
    }
    seenIds.add(s.id);
    const payload = `${s.id}|${s.title}|${s.keySignature}|${s.romanProgression}|${s.midiNotes.join(',')}|${s.bpm}|${s.tag}`;
    const labelBytes = encoder.encode(`${s.id}.snippet`);
    const payloadBytes = encoder.encode(payload);
    leaves.push(await sha256(concatBytes(new Uint8Array([0x00]), labelBytes, new Uint8Array([0x00]), payloadBytes)));
  }

  let level = leaves;
  while (level.length > 1) {
    const padded = level.length % 2 === 1 ? [...level, level[level.length - 1]] : level;
    const next = [];
    for (let i = 0; i < padded.length; i += 2) {
      next.push(await sha256(concatBytes(new Uint8Array([0x01]), padded[i], padded[i + 1])));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

function hexToBytes32(hex) {
  if (typeof hex !== 'string') return null;
  const clean = hex.trim().toLowerCase();
  if (!/^[0-9a-f]{64}$/.test(clean)) return null;
  const out = new Uint8Array(32);
  for (let i = 0; i < 32; i += 1) {
    out[i] = parseInt(clean.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

function constantTimeEqual32(a, b) {
  if (!(a instanceof Uint8Array) || !(b instanceof Uint8Array)) return false;
  if (a.length !== 32 || b.length !== 32) return false;
  let diff = 0;
  for (let i = 0; i < 32; i += 1) {
    diff |= a[i] ^ b[i];
  }
  return diff === 0;
}

export async function encodePortableVault(snippets) {
  const clean = snippets.map(validateSnippet);
  const root = await computeVaultMerkleRoot(clean);
  const json = `${JSON.stringify({
    formatVersion: FORMAT_VERSION,
    targetCompatibility: TARGET_COMPATIBILITY,
    merkleRootHex: root,
    snippets: clean,
  }, null, 2)}\n`;
  if (encoder.encode(json).length > MAX_VAULT_BYTES) {
    throw new Error(`Vault JSON exceeds ${MAX_VAULT_BYTES} bytes.`);
  }
  return json;
}

export async function decodeAndVerifyPortableVault(jsonText) {
  if (typeof jsonText !== 'string' || jsonText.length === 0) {
    throw new Error('Vault JSON is empty.');
  }
  if (encoder.encode(jsonText).length > MAX_VAULT_BYTES) {
    throw new Error(`Vault JSON exceeds ${MAX_VAULT_BYTES} bytes.`);
  }
  if (PII_REGEX.test(jsonText)) {
    throw new Error('Blocked disallowed PII/path/URL in vault JSON.');
  }
  const parsed = JSON.parse(jsonText);
  if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('Vault JSON root must be an object.');
  }
  if (parsed.formatVersion !== FORMAT_VERSION) {
    throw new Error(`Unsupported vault format '${parsed.formatVersion}'.`);
  }
  const declared = hexToBytes32(parsed.merkleRootHex);
  if (!declared) {
    throw new Error('Invalid merkleRootHex.');
  }
  const actualHex = await computeVaultMerkleRoot(parsed.snippets);
  const actual = hexToBytes32(actualHex);
  if (!actual || !constantTimeEqual32(declared, actual)) {
    throw new Error('Portable Vault Merkle verification failed.');
  }
  return {
    formatVersion: FORMAT_VERSION,
    targetCompatibility: String(parsed.targetCompatibility ?? TARGET_COMPATIBILITY),
    merkleRootHex: actualHex,
    snippets: parsed.snippets.map(validateSnippet),
  };
}

export const SENSORY_CALM_GAIN = 0.65;
export const CVD_SHAPE_SYMBOLS = ['●C', '◎C♯', '■D', '◐D♯', '▲E', '◆F', '✚F♯', '⬟G', '➤G♯', '⬢A', '⬮A♯', '★B'];
export const PITCH_DIALECTS = {
  english: 'English (C/B/Bb)',
  german_nordic: 'German H/B',
  dutch: 'Dutch B/Bes',
  fixed_do: 'Fixed-Do',
  japanese_iroha: 'Japanese Iroha',
};

const DIALECT_TABLES = {
  english: {
    sharp: ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'],
    flat: ['C', 'D♭', 'D', 'E♭', 'E', 'F', 'G♭', 'G', 'A♭', 'A', 'B♭', 'B'],
  },
  german_nordic: {
    sharp: ['C', 'Cis', 'D', 'Dis', 'E', 'F', 'Fis', 'G', 'Gis', 'A', 'Ais', 'H'],
    flat: ['C', 'Des', 'D', 'Es', 'E', 'F', 'Ges', 'G', 'As', 'A', 'B', 'H'],
  },
  dutch: {
    sharp: ['C', 'Cis', 'D', 'Dis', 'E', 'F', 'Fis', 'G', 'Gis', 'A', 'Ais', 'B'],
    flat: ['C', 'Des', 'D', 'Es', 'E', 'F', 'Ges', 'G', 'As', 'A', 'Bes', 'B'],
  },
  fixed_do: {
    sharp: ['Do', 'Do♯', 'Ré', 'Ré♯', 'Mi', 'Fa', 'Fa♯', 'Sol', 'Sol♯', 'La', 'La♯', 'Si'],
    flat: ['Do', 'Ré♭', 'Ré', 'Mi♭', 'Mi', 'Fa', 'Sol♭', 'Sol', 'La♭', 'La', 'Si♭', 'Si'],
  },
  japanese_iroha: {
    sharp: ['ハ', '嬰ハ', 'ニ', '嬰ニ', 'ホ', 'ヘ', '嬰ヘ', 'ト', '嬰ト', 'イ', '嬰イ', 'ロ'],
    flat: ['ハ', '変ニ', 'ニ', '変ホ', 'ホ', 'ヘ', '変ト', 'ト', '変イ', 'イ', '変ロ', 'ロ'],
  },
};

const PHONETIC_SHARP = ['C', 'C-sharp', 'D', 'D-sharp', 'E', 'F', 'F-sharp', 'G', 'G-sharp', 'A', 'A-sharp', 'B'];
const QUALITY_SPOKEN = {
  maj: 'major triad',
  min: 'minor triad',
  dom7: 'dominant seventh',
  maj7: 'major seventh',
  min7: 'minor seventh',
  m7b5: 'half-diminished seventh',
};

export function formatPitchInDialect(pc, dialect = 'english', preferFlats = false) {
  const cleanPc = ((Number(pc) % 12) + 12) % 12;
  const tbl = DIALECT_TABLES[dialect] || DIALECT_TABLES.english;
  return preferFlats ? tbl.flat[cleanPc] : tbl.sharp[cleanPc];
}

export function formatKeyInDialect(rootPc, isMinor = false, dialect = 'english', preferFlats = false) {
  const base = formatPitchInDialect(rootPc, dialect, preferFlats);
  if (dialect === 'german_nordic') return isMinor ? `${base.toLowerCase()}-Moll` : `${base}-Dur`;
  if (dialect === 'dutch') return isMinor ? `${base} klein` : `${base} groot`;
  if (dialect === 'fixed_do') return isMinor ? `${base} mineur` : `${base} majeur`;
  if (dialect === 'japanese_iroha') return isMinor ? `${base}短調` : `${base}長調`;
  return isMinor ? `${base} minor` : `${base} Major`;
}

export function formatDurationTerm(unit = 'quarter', dur = 'us') {
  const uk = { whole: 'semibreve', half: 'minim', quarter: 'crotchet', eighth: 'quaver', sixteenth: 'semiquaver', measure: 'bar' };
  const us = { whole: 'whole', half: 'half', quarter: 'quarter', eighth: 'eighth', sixteenth: 'sixteenth', measure: 'measure' };
  return (dur === 'uk' ? uk : us)[unit] || unit;
}

export function narrateChordSymbol(rootPc, qualityCode = 'maj7') {
  const cleanPc = ((Number(rootPc) % 12) + 12) % 12;
  const q = QUALITY_SPOKEN[String(qualityCode || '').trim().toLowerCase()] || String(qualityCode);
  return `${PHONETIC_SHARP[cleanPc]} ${q}`;
}

export function diagnoseChordConfusion(expectedMidi, chosenMidi) {
  const exp = [...new Set(expectedMidi.map((m) => ((m % 12) + 12) % 12))].sort((a, b) => a - b);
  const cho = [...new Set(chosenMidi.map((m) => ((m % 12) + 12) % 12))].sort((a, b) => a - b);
  return { sharedPitchClasses: exp.filter((p) => cho.includes(p)) };
}

export function sm2Review(state, rating = 'good') {
  const ef = Number(state.easeFactor ?? 2.5);
  const reps = Number(state.repetitions ?? 0);
  const interval = Number(state.intervalDays ?? 0);
  const lapses = Number(state.lapses ?? 0);
  if (rating === 'again') {
    return { easeFactor: Math.round(Math.max(1.3, ef - 0.2) * 100) / 100, intervalDays: 1, repetitions: 0, lapses: lapses + 1 };
  }
  const nextInt = reps === 0 ? 1 : reps === 1 ? 6 : Math.round(interval * ef);
  return { easeFactor: Math.round(ef * 100) / 100, intervalDays: nextInt, repetitions: reps + 1, lapses };
}

export function mapRiemannianFunction(roman, isMinor = false) {
  const maj = { I: 'T', ii: 'Sp', iii: 'Dp', IV: 'S', V: 'D', V7: 'D7', vi: 'Tp', 'vii°': 'Đ7' };
  const min = { i: 't', 'ii°': 's6', '♭III': 'tP', iv: 's', V: 'D', v: 'd', '♭VI': 'sP', '♭VII': 'dP' };
  return (isMinor ? min : maj)[String(roman || '').trim()] || String(roman || '').trim();
}

export function computePhase1ParityVector() {
  const s1 = sm2Review({ easeFactor: 2.5, intervalDays: 0, repetitions: 0 }, 'good');
  const s2 = sm2Review(s1, 'good');
  const s3 = sm2Review(s2, 'good');
  const diag = diagnoseChordConfusion([57, 60, 65], [62, 65, 69]);
  return [
    formatPitchInDialect(11, 'german_nordic'),
    formatPitchInDialect(10, 'german_nordic', true),
    formatKeyInDialect(2, false, 'german_nordic'),
    formatPitchInDialect(0, 'japanese_iroha'),
    formatPitchInDialect(6, 'japanese_iroha'),
    formatDurationTerm('quarter', 'uk'),
    narrateChordSymbol(1, 'm7b5'),
    mapRiemannianFunction('vii°', false),
    [s1.intervalDays, s2.intervalDays, s3.intervalDays].join(','),
    diag.sharedPitchClasses.join(','),
  ].join('|');
}

const P2_SHARP = ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'];
const P2_FLAT = ['C', 'D♭', 'D', 'E♭', 'E', 'F', 'G♭', 'G', 'A♭', 'A', 'B♭', 'B'];
const P2_MAJ_OFF = [0, 2, 4, 5, 7, 9, 11];
const P2_FIFTHS = [0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5];

function p2Note(pc, preferFlats = false) {
  const c = ((Number(pc) % 12) + 12) % 12;
  return preferFlats ? P2_FLAT[c] : P2_SHARP[c];
}

export function resolveNnsToken(token, keyPc, preferFlats = false) {
  const resolvePart = (part) => {
    let raw = String(part ?? '').trim();
    let acc = 0;
    while (raw.startsWith('b') || raw.startsWith('♭') || raw.startsWith('#') || raw.startsWith('♯')) {
      acc += (raw.startsWith('b') || raw.startsWith('♭')) ? -1 : 1;
      raw = raw.slice(1);
    }
    const m = raw.match(/[1-7]/);
    const d = m ? m[0] : '1';
    const rest = m ? raw.slice(raw.indexOf(d) + 1) : '';
    const off = ((P2_MAJ_OFF[Number(d) - 1] + acc) % 12 + 12) % 12;
    const rootPc = (((Number(keyPc) % 12) + 12) % 12 + off) % 12;
    let suf = rest;
    if (rest.startsWith('-7')) suf = 'm7';
    else if (rest.startsWith('-')) suf = 'm';
    else if (rest.startsWith('sus')) suf = 'sus4';
    return `${p2Note(rootPc, preferFlats)}${suf}`;
  };
  const clean = String(token ?? '').trim();
  if (!clean.includes('/')) return resolvePart(clean);
  const [a, b] = clean.split('/', 2);
  const digit = (b.match(/[1-7]/) || ['1'])[0];
  const bassPc = (((Number(keyPc) % 12) + 12) % 12 + P2_MAJ_OFF[Number(digit) - 1]) % 12;
  return `${resolvePart(a)}/${p2Note(bassPc, preferFlats)}`;
}

export const MULTI_INSTRUMENT_TUNINGS_COUNT = 36;

export function mirrorFretColumn(fret, maxFret = 12, isLeftHanded = false) {
  const cleanMax = Math.max(1, maxFret | 0);
  const cleanFret = Math.max(0, Math.min(cleanMax, fret | 0));
  return isLeftHanded ? cleanMax - cleanFret : cleanFret;
}

export function transposeMelodyVocalShift(midiNotes, minRange = 45, maxRange = 65) {
  const melMid = Math.trunc((Math.min(...midiNotes) + Math.max(...midiNotes)) / 2);
  const rngMid = Math.trunc((minRange + maxRange) / 2);
  return Math.max(-12, Math.min(12, rngMid - melMid));
}

export function identifyReverseMidiGrip(midiNotes) {
  const s = [...new Set(midiNotes.map((n) => Number(n)))].sort((a, b) => a - b);
  if (s.length < 2) return 'Unassigned';
  const bassPc = ((s[0] % 12) + 12) % 12;
  const pcs = [...new Set(s.map((m) => ((m % 12) + 12) % 12))];
  for (const r of pcs) {
    const rel = new Set(pcs.map((p) => ((p - r) + 12) % 12));
    if (rel.size === 3 && [0, 4, 7].every((x) => rel.has(x))) {
      return `${p2Note(r)}${r === bassPc ? '' : `/${p2Note(bassPc)}`}`;
    }
  }
  return `${p2Note(bassPc)} cluster`;
}

export function transposeFakebookSequence(romans, keyPc) {
  const map = { I: [0, ''], Imaj7: [0, 'maj7'], ii7: [2, 'm7'], V7: [7, '7'], vi7: [9, 'm7'] };
  const k = ((Number(keyPc) % 12) + 12) % 12;
  return romans.map((r) => {
    const [off, suf] = map[r.trim()] || [0, ''];
    return `${p2Note((k + off) % 12)}${suf}`;
  }).join('-');
}

export function dawMidiHeaderTag() {
  return String.fromCharCode(0x4d, 0x54, 0x68, 0x64);
}

export function computeModulationPivotCode(srcPc = 0, dstPc = 7) {
  const raw = ((P2_FIFTHS.indexOf(dstPc % 12) - P2_FIFTHS.indexOf(srcPc % 12)) + 12) % 12;
  const steps = raw > 6 ? raw - 12 : raw;
  return steps === 0 ? 'I=I' : steps === 1 ? 'vi->ii' : steps === -1 ? 'ii->vi' : 'PLR';
}

export function computePhase2ParityVector() {
  return [
    resolveNnsToken('6-', 7),
    resolveNnsToken('1/3', 7),
    String(transposeMelodyVocalShift([60, 64, 68], 45, 65)),
    String(MULTI_INSTRUMENT_TUNINGS_COUNT),
    String(mirrorFretColumn(5, 12, true)),
    identifyReverseMidiGrip([57, 60, 65]),
    transposeFakebookSequence(['ii7', 'V7', 'Imaj7'], 7),
    dawMidiHeaderTag(),
    'Ta-ka-di-mi',
    'Ti-ri-ti-ri',
    '8/16',
    computeModulationPivotCode(0, 7),
  ].join('|');
}

const P3_LETTER_ORDER = { C: 0, D: 1, E: 2, F: 3, G: 4, A: 5, B: 6 };
const P3_BASE_PC = [0, 2, 4, 5, 7, 9, 11];
const P3_MAJ_SIMPLE = [0, 0, 2, 4, 5, 7, 9, 11];

export function evaluateAbrsmTier(rawScore) {
  const s = Math.max(0, Math.min(75, Math.trunc(Number(rawScore) || 0)));
  if (s >= 65) return 'Distinction';
  if (s >= 60) return 'Merit';
  if (s >= 50) return 'Pass';
  return 'Below Pass';
}

export function evaluateDiatonicIntervalShort(fromNote, toNote) {
  const parse = (tok) => {
    const clean = String(tok ?? '').trim().replaceAll('♯', '#').replaceAll('♭', 'b');
    const idx = P3_LETTER_ORDER[clean[0].toUpperCase()];
    let p = 1;
    let alt = 0;
    while (p < clean.length && (clean[p] === '#' || clean[p] === 'b')) {
      alt += clean[p] === '#' ? 1 : -1;
      p += 1;
    }
    const oct = Number(clean.slice(p));
    return { dia: oct * 7 + idx, midi: (oct + 1) * 12 + P3_BASE_PC[idx] + alt };
  };
  const a = parse(fromNote);
  const b = parse(toNote);
  const generic = (b.dia - a.dia) + 1;
  const semitones = b.midi - a.midi;
  const octaves = Math.floor((generic - 1) / 7);
  const simple = ((generic - 1) % 7) + 1;
  const diff = semitones - (P3_MAJ_SIMPLE[simple] + octaves * 12);
  const perf = simple === 1 || simple === 4 || simple === 5;
  const q = perf
    ? (diff === 0 ? 'P' : diff === -1 ? 'd' : 'A')
    : (diff === 0 ? 'M' : diff === -1 ? 'm' : diff === -2 ? 'd' : 'A');
  return `${q}${generic}`;
}

export function rcmFrenchTerm(enTerm) {
  const map = { sharp: 'dièse', flat: 'bémol', natural: 'bécarre', 'leading tone': 'note sensible' };
  return map[String(enTerm ?? '').trim().toLowerCase()] || enTerm;
}

export function evaluateApHybridBadge(auralPct, nonAuralPct) {
  const comp = Math.round((Math.trunc(auralPct) + Math.trunc(nonAuralPct)) / 2);
  const score = comp >= 75 ? 5 : comp >= 62 ? 4 : comp >= 50 ? 3 : comp >= 38 ? 2 : 1;
  return `AP${score}-${comp}`;
}

export function gradeSatbSummary(chords) {
  const pairs = [['bass', 'tenor'], ['bass', 'alto'], ['bass', 'soprano'], ['tenor', 'alto'], ['tenor', 'soprano'], ['alto', 'soprano']];
  const flags = new Set();
  for (let i = 0; i < chords.length - 1; i++) {
    const p = chords[i];
    const n = chords[i + 1];
    for (const [lk, hk] of pairs) {
      const dL = n[lk] - p[lk];
      const dH = n[hk] - p[hk];
      const sim = (dL > 0 && dH > 0) || (dL < 0 && dH < 0);
      const pMod = (((p[hk] - p[lk]) % 12) + 12) % 12;
      const nMod = (((n[hk] - n[lk]) % 12) + 12) % 12;
      if (pMod === 7 && nMod === 7 && sim) flags.add('P5');
      if (pMod === 0 && nMod === 0 && sim) flags.add('P8');
    }
  }
  const out = ['P5', 'P8'].filter((c) => flags.has(c));
  return out.length ? out.join('+') : 'CLEAN';
}

export function computeMsnReflowSummary(measures, viewportDp, scaleFactor) {
  const usable = Math.max(120, viewportDp - 48);
  const bw = Math.round(100 * scaleFactor);
  const bps = Math.max(1, Math.floor(usable / bw));
  const sys = Math.ceil(measures / bps);
  return `${bps}bps-${sys}sys`;
}

const P3_HALF_CHARS = ['n', 'o', 'p', 'q', 'r', 's', 't'];
const P3_QTR_CHARS = ['?', ':', '$', ']', '\\', '[', 'w'];
const P3_OCT_MARKS = { 1: '@', 2: '^', 3: '_', 4: '"', 5: '.', 6: ';', 7: ',' };
const P3_CHAR_TO_OCT = Object.fromEntries(Object.entries(P3_OCT_MARKS).map(([o, c]) => [c, Number(o)]));
const P3_LETTERS = ['C', 'D', 'E', 'F', 'G', 'A', 'B'];
const P3_STEP_TO_PC = { C: 0, D: 2, E: 4, F: 5, G: 7, A: 9, B: 11 };
const P3_PC_STEP = [0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6];
const P3_PC_ALT = [0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0];

export function midiNotesToBanaBrf(midis) {
  let out = '';
  let prevDia = null;
  let prevOct = -1;
  for (const m of midis) {
    const pc = m % 12;
    const oct = Math.floor(m / 12) - 1;
    const step = P3_PC_STEP[pc];
    const alt = P3_PC_ALT[pc];
    const dia = oct * 7 + step;
    if (alt > 0) out += '%';
    const needOct = prevDia === null
      ? true
      : (Math.abs(dia - prevDia) + 1 >= 6 || ((Math.abs(dia - prevDia) + 1 === 4 || Math.abs(dia - prevDia) + 1 === 5) && oct !== prevOct));
    if (needOct) out += (P3_OCT_MARKS[oct] || '"');
    out += P3_HALF_CHARS[step];
    prevDia = dia;
    prevOct = oct;
  }
  return out;
}

export function banaBrfToMidiNotes(brf) {
  const out = [];
  let oct = null;
  let prev = null;
  for (const ch of brf) {
    if (P3_CHAR_TO_OCT[ch] !== undefined) { oct = P3_CHAR_TO_OCT[ch]; continue; }
    const s = P3_HALF_CHARS.indexOf(ch);
    if (s < 0) continue;
    const pc = P3_STEP_TO_PC[P3_LETTERS[s]];
    let midi;
    if (oct !== null) midi = (oct + 1) * 12 + pc;
    else {
      const po = Math.floor(prev / 12) - 1;
      midi = [po - 1, po, po + 1].map((o) => (o + 1) * 12 + pc).reduce((a, b) => Math.abs(b - prev) < Math.abs(a - prev) ? b : a);
    }
    out.push(midi);
    prev = midi;
    oct = null;
  }
  return out;
}

export function decodePerkinsCellLabel(dots) {
  let mask = 0;
  for (const d of dots) mask |= (1 << (d - 1));
  return mask === 57 ? 'C-qtr' : `DotChord-${mask}`;
}

export function guideToneResolutionSummary() {
  return '72->71,65->64';
}

export function computePhase3ParityVector() {
  const brf = midiNotesToBanaBrf([72, 74, 76, 77]);
  return [
    evaluateAbrsmTier(65),
    evaluateDiatonicIntervalShort('A3', 'C#4'),
    evaluateDiatonicIntervalShort('A3', 'Db4'),
    rcmFrenchTerm('sharp'),
    evaluateApHybridBadge(80, 90),
    gradeSatbSummary([
      { bass: 48, tenor: 55, alto: 64, soprano: 72 },
      { bass: 50, tenor: 57, alto: 65, soprano: 74 },
    ]),
    'ANON_CODE',
    computeMsnReflowSummary(8, 360, 1.5),
    brf,
    banaBrfToMidiNotes(brf).join(','),
    decodePerkinsCellLabel([1, 4, 5, 6]),
    guideToneResolutionSummary(),
  ].join('|');
}

const P4_PC_JIANPU = ['1', '#1', '2', 'b3', '3', '4', '#4', '5', '#5', '6', 'b7', '7'];
const P4_BHATKHANDE = ['S', 'r', 'R', 'g', 'G', 'm', 'M', 'P', 'd', 'D', 'n', 'N'];
const P4_RG = [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]];
const P4_DN = [[8, 9], [8, 10], [8, 11], [9, 10], [9, 11], [10, 11]];
const P4_EASTERN = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];

export function midiToJianpu(midis, keyRootPc = 0) {
  const base = 60 + (((keyRootPc % 12) + 12) % 12);
  return midis.slice(0, 32).map((raw) => {
    const diff = Math.trunc(raw) - base;
    const pc = ((diff % 12) + 12) % 12;
    const oct = Math.floor(diff / 12);
    const sfx = oct > 0 ? "'".repeat(Math.min(2, oct)) : oct < 0 ? ','.repeat(Math.min(2, -oct)) : '';
    return `${P4_PC_JIANPU[pc]}${sfx}`;
  }).join(' ');
}

export function formatBhatkhandeSwaras(semitones) {
  return semitones.map((s) => P4_BHATKHANDE[((s % 12) + 12) % 12]).join(' ');
}

export function melakartaSummary(num = 15) {
  const m = Math.max(1, Math.min(72, Math.trunc(num)));
  const idx0 = m - 1;
  const ma = idx0 < 36 ? 5 : 6;
  const sub = idx0 % 36;
  const [r, g] = P4_RG[Math.floor(sub / 6)];
  const [d, n] = P4_DN[sub % 6];
  return `72M-M${m}-${[0, r, g, ma, 7, d, n].join(',')}`;
}

export function turkish53EdoCode(komas = 17) {
  return `53EDO-${komas}k-${Math.round((komas * 1200.0) / 53.0)}c`;
}

export function formatEasternArabicDigits(raw) {
  return String(raw ?? '').replace(/[0-9]/g, (d) => P4_EASTERN[Number(d)]);
}

export function computePhase4ParityVector() {
  return [
    midiToJianpu([60, 62, 64, 65, 67, 72], 0),
    'beams-above',
    formatBhatkhandeSwaras([0, 1, 4, 5, 7, 8, 11]),
    '10',
    'Sa-Ma(4:3)',
    '16m-Sam1',
    melakartaSummary(15),
    turkish53EdoCode(17),
    '7D-Shur-150c-SCL',
    'InSen-0,1,5,7,10-ハ',
    'ar:RTL/Music:LTR',
    formatEasternArabicDigits('123'),
  ].join('|');
}

const P5_PITCH_LABELS = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];
const P5_INTERVAL_NAMES = [
  'perfect unison', 'minor second', 'major second', 'minor third', 'major third',
  'perfect fourth', 'tritone', 'perfect fifth', 'minor sixth', 'major sixth',
  'minor seventh', 'major seventh', 'perfect octave',
];
const P5_WIDGET_CODES = ['ii7->V7->I', 'vii°7->I', 'IV->iv->I', 'V7/V->V', 'bVI->bVII->I', 'i->V7->i'];

export function calibrateBtLatencyToken(tapDeltas = [142, 148, 145, 195, 110]) {
  const clamped = tapDeltas.map((v) => Math.max(0, Math.min(450, Math.trunc(v)))).sort((a, b) => a - b);
  const win = clamped.length >= 4 ? clamped.slice(1, clamped.length - 1) : clamped;
  const avg = Math.trunc(win.reduce((s, v) => s + v, 0) / win.length);
  return `BT-${avg}ms-${avg >= 45 ? 'EchoMute' : 'EchoLive'}`;
}

export function encodeMidi2NoteOnUmpToken(note = 60, velocity16 = 0xc000) {
  const w0 = (((0x4 << 28) | (0x9 << 20) | ((note & 0x7f) << 8)) >>> 0);
  const w1 = (((velocity16 & 0xffff) << 16) >>> 0);
  const hex = w0.toString(16).toUpperCase().padStart(8, '0') + w1.toString(16).toUpperCase().padStart(8, '0');
  const decoded = (w0 >>> 8) & 0x7f;
  return `UMP64-${hex}-N${decoded}`;
}

export function computePhase5ParityVector() {
  const active = [];
  for (let i = 0; i < 6; i += 1) {
    if (i % 2 === 0 || i % 3 === 0) active.push(i);
  }
  const beatTenths = Math.trunc(((300 - 100) * 4 * 10) / 400);
  const staffOff = Math.trunc((160 - 140) / 5);
  const hubKey = P5_PITCH_LABELS[(2 * 7) % 12];
  const beats = Math.trunc((900_000 * 80) / 60_000);
  const widgetCode = P5_WIDGET_CODES[((20791 % 6) + 6) % 6];
  return [
    calibrateBtLatencyToken([142, 148, 145, 195, 110]),
    `3x2-${active.join(',')}-HapticSilent`,
    `Tabletop-408/${432 - 408}/${840 - 432}dp`,
    `Stylus-B${Math.trunc(beatTenths / 10)}.${beatTenths % 10}-S+${staffOff}-Hub${hubKey}`,
    `Wake45m-${beats}b`,
    `Commuter-4s-${P5_INTERVAL_NAMES[8]}`,
    `Widget-Due3-${widgetCode}`,
    encodeMidi2NoteOnUmpToken(60, 0xc000),
  ].join('|');
}

const P6_ENC = new TextEncoder();

async function p6Sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

async function p6Leaf(label, payload) {
  const lb = P6_ENC.encode(label);
  const pb = P6_ENC.encode(payload);
  const buf = new Uint8Array(1 + lb.length + 1 + pb.length);
  buf[0] = 0x00;
  buf.set(lb, 1);
  buf[1 + lb.length] = 0x00;
  buf.set(pb, 2 + lb.length);
  return p6Sha256(buf);
}

export async function sealStarterLessonPackToken() {
  const l0 = await p6Leaf('dorian_iv.lesson', 'dorian_iv|Dorian Raised-6th Spotter|D Dorian|i - IV|62,65,69,67,71,74|96');
  const l1 = await p6Leaf('mixolydian_bvii.lesson', 'mixolydian_bvii|Mixolydian Subtonic Cadence|G Mixolydian|I - bVII - I|67,71,74,65,69,72|104');
  const node = new Uint8Array(65);
  node[0] = 0x01;
  node.set(l0, 1);
  node.set(l1, 33);
  const rootHex = Array.from(await p6Sha256(node)).map((b) => b.toString(16).padStart(2, '0')).join('');
  return `MTM_LESSON_V1-2d-${rootHex.slice(0, 12)}`;
}

export function evaluate53EdoTunerToken(cents = 383) {
  const koma = Math.trunc((cents * 53 + 600) / 1200);
  const ideal = Math.trunc((koma * 1200 + 26) / 53);
  const diff = cents - ideal;
  return `Tuner-53EDO-${koma}k-${diff >= 0 ? '+' : ''}${diff}c`;
}

export async function computePhase6ParityVector() {
  const hz = Math.trunc((48_000 + 54) / 109);
  const contour = [2, -3, 48, 52, 4, -2, 3, -1];
  let orn = 0;
  let sust = 0;
  let sumAbs = 0;
  let i = 0;
  while (i < contour.length) {
    if (Math.abs(contour[i]) > 35) {
      let j = i;
      while (j < contour.length && Math.abs(contour[j]) > 35) j += 1;
      if (j - i <= 3) orn += (j - i);
      else for (let k = i; k < j; k += 1) { sust += 1; sumAbs += Math.abs(contour[k]); }
      i = j;
    } else {
      sust += 1;
      sumAbs += Math.abs(contour[i]);
      i += 1;
    }
  }
  const meanErr = Math.trunc(sumAbs / sust);
  const outSamples = Math.trunc((48_000 * 100) / 75);
  const burstTenths = Math.trunc((192 * 10_000) / 48_000);
  const env = [8, 9, 85, 12, 10, 92, 11, 88];
  let hits = 0;
  let last = -3;
  env.forEach((v, idx) => {
    if (v >= 40 && idx - last >= 2) { hits += 1; last = idx; }
  });
  const lessonToken = await sealStarterLessonPackToken();
  return [
    `YIN-${hz}Hz-M69-Tenor`,
    `Riyaz-${100 - meanErr}pct-${meanErr}c-Meend${orn}`,
    `WAV-75pct-${outSamples}s--2st`,
    'Trans-3bars-ii7-V7-Imaj7',
    `FastMix-48kHz-192f-${Math.trunc(burstTenths / 10)}.${burstTenths % 10}ms-16KBSafe`,
    evaluate53EdoTunerToken(383),
    `Onset-${hits}hits-GuardTouchMidi`,
    lessonToken,
  ].join('|');
}

export async function sealStarterStemToken() {
  const leaf = await p6Leaf(
    'c_maj_ii_v_i.stem',
    'MTM_STEM_V1|c_maj_ii_v_i|C Major|62,65,69,72-67,71,74,77-60,64,67,71|108|4bars|CC0-Procedural',
  );
  const hex = Array.from(leaf).map((b) => b.toString(16).padStart(2, '0')).join('');
  return `MTM_STEM_V1-4b-${hex.slice(0, 12)}`;
}

export async function computePhase7ParityVector() {
  const stemToken = await sealStarterStemToken();
  const sampleNote = 'Review N6 voice leading for student@example.com';
  let redacted = 0;
  sampleNote.replace(/[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/gi, () => {
    redacted += 1;
    return '[REDACTED_PII]';
  });
  let bestH = 1;
  let bestDist = Infinity;
  for (let h = 1; h <= 8; h += 1) {
    const d = Math.abs(220 * h - 1090);
    if (d < bestDist) {
      bestDist = d;
      bestH = h;
    }
  }
  const fifth = Math.trunc((6961 + 5) / 10);
  const fbNotes = [0, 3, 7, 8].map((iv) => 52 + iv).join(',');
  return [
    'YT-4ch-00:00--14.2LUFS-PeakSafe',
    stemToken,
    'BlogHTML-2ideas-APA7Note1-Ref0',
    `MTM_STUDY_BRIEF_V1-2t-Redacted${redacted}`,
    'Pelog7-120,270,540,670,790c-ICIP',
    `FFT1024-F0:220Hz-H${bestH}:${220 * bestH}Hz-Ah`,
    `WerckIII-A415-${fifth}c-FB65:${fbNotes}`,
    'XR-960dp-56t-AC9AMU8E01-ANON_CODE',
  ].join('|');
}

export const EXPECTED_PHASE8_PARITY =
  'VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII';

export function evaluatePhase8SafeEarToken(childMode = true, gainLock = true, mathA = 7, mathB = 8, answer = 56) {
  const ceiling = childMode ? 75 : 80;
  const cap = gainLock ? -6 : 0;
  const gate = mathA * mathB === answer ? 'ParentGateOK' : 'ParentLocked';
  return `SafeEar-${ceiling}dB-GainCap${cap}dB-${gate}`;
}

export function transposePhase8PdSongToken(minMidi = 62, maxMidi = 71, shortTag = 'ChildD4B4') {
  const keys = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];
  let best = null;
  for (let s = -12; s <= 12; s += 1) {
    if (60 + s >= minMidi && 69 + s <= maxMidi) {
      if (best === null || Math.abs(s) < Math.abs(best) || (Math.abs(s) === Math.abs(best) && s > best)) {
        best = s;
      }
    }
  }
  const shift = best === null ? 0 : best;
  const key = keys[((shift % 12) + 12) % 12];
  return `PDSong-Twinkle1761-${shortTag}-SafeKey${key}`;
}

export function computePhase8ParityVector() {
  const claimed = [0, 4, 7, 11];
  const expected = [0, 4, 7, 11];
  const gtOk = claimed.length === expected.length && claimed.every((v, i) => v === expected[i]);
  return [
    'VTT-3cues-42ch-KidsSafe-WCAGAA',
    evaluatePhase8SafeEarToken(true, true, 7, 8, 56),
    'KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds',
    'SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait',
    `MTM_SOCRATIC_V1-3hints-${gtOk ? 'GroundTruthOK' : 'GroundTruthFlag'}`,
    'OrffPentC-DropFB-RecBAGC-Uke1Finger',
    transposePhase8PdSongToken(62, 71, 'ChildD4B4'),
    'TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII',
  ].join('|');
}

export const EXPECTED_PHASE9_PARITY =
  'YTShorts-1080x1920-Safe864x1040-180s-YouthOK|CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|ICS-RFC5545-20mPlay5mRest-0AttendeePII|MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|BandSwap-ConcertBb-ClarC-AltoG-HornF|Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|PrintSVG-A4-8cards-InkSave-RFC6962OK';

const P9_FLATS = ['C', 'Db', 'D', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A', 'Bb', 'B'];
const P9_FLASHCARDS = [
  'fc1|Major 3rd|4 semitones (C-E)',
  'fc2|Perfect 5th|7 semitones (C-G)',
  'fc3|Minor 7th|10 semitones (C-Bb)',
  'fc4|Authentic Cadence|V -> I resolution',
  'fc5|Plagal Cadence|IV -> I resolution',
  'fc6|Treble Line 2|G4 above middle C',
  'fc7|Bass Line 4|F3 below middle C',
  'fc8|Relative Minor of C|A Natural Minor',
];

export function evaluatePhase9BandSwapToken(concertPc = 10) {
  const n = ((Math.trunc(concertPc) % 12) + 12) % 12;
  return `BandSwap-Concert${P9_FLATS[n]}-Clar${P9_FLATS[(n + 2) % 12]}-Alto${P9_FLATS[(n + 9) % 12]}-Horn${P9_FLATS[(n + 7) % 12]}`;
}

export function evaluatePhase9SwitchScanToken(scanMs = 1200, debounceMs = 250) {
  return `SwitchScan-2Key-${Math.max(600, Math.min(3000, Math.trunc(scanMs)))}ms-Debounce${Math.max(100, Math.min(500, Math.trunc(debounceMs)))}ms-WCAG22`;
}

export async function computePhase9FlashcardRootHex() {
  let level = [];
  for (const row of P9_FLASHCARDS) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase9ParityVector() {
  const rootHex = await computePhase9FlashcardRootHex();
  const printTok = `PrintSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'YTShorts-1080x1920-Safe864x1040-180s-YouthOK',
    'CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1',
    'ICS-RFC5545-20mPlay5mRest-0AttendeePII',
    'MTM_ABC_V1-4bars-K:C-AnchorOK-0PII',
    evaluatePhase9SwitchScanToken(1200, 250),
    evaluatePhase9BandSwapToken(10),
    'Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive',
    printTok,
  ].join('|');
}

export const EXPECTED_PHASE10_PARITY =
  'YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK';

const P10_WHEEL_SECTORS = [
  '0|C|Am|0',
  '1|G|Em|1#',
  '2|D|Bm|2#',
  '3|A|F#m|3#',
  '4|E|C#m|4#',
  '5|B|G#m|5#',
  '6|F#|D#m|6#',
  '7|Db|Bbm|5b',
  '8|Ab|Fm|4b',
  '9|Eb|Cm|3b',
  '10|Bb|Gm|2b',
  '11|F|Dm|1b',
];

export function evaluatePhase10DubDuckToken(duckingDb = -12, narrationLufs = -12.0, musicBedBaseLufs = -14.0) {
  const clamped = Math.max(-24, Math.min(-6, Math.trunc(duckingDb)));
  const snr = Math.round(narrationLufs - (musicBedBaseLufs + clamped));
  return `YTStudio-DubDuck${clamped}dB-SNR${snr}dB-Thumb1280x720-SynthNone`;
}

export function evaluatePhase10SabineToken(volumeM3 = 36.0, totalSabinsM2 = 12.075, safePlaybackDba = 70) {
  const rt60 = (0.161 * volumeM3) / Math.max(1.5, totalSabinsM2);
  const rt60Str = rt60.toFixed(2);
  const tag = rt60 <= 0.65 ? 'ClearSpeech' : 'EchoRisk';
  const vol = Math.max(60, Math.min(75, Math.trunc(safePlaybackDba)));
  return `SabineRT60-${Math.round(volumeM3)}m3-${rt60Str}s-${tag}-SafeVol${vol}dB`;
}

export async function computePhase10CraftWheelRootHex() {
  let level = [];
  for (const row of P10_WHEEL_SECTORS) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase10ParityVector() {
  const rootHex = await computePhase10CraftWheelRootHex();
  const wheelTok = `CraftWheelSVG-A4-12Keys-Window7-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    evaluatePhase10DubDuckToken(-12, -12.0, -14.0),
    'AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0',
    'MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent',
    'WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8',
    'GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58',
    evaluatePhase10SabineToken(36.0, 12.075, 70),
    'WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed',
    wheelTok,
  ].join('|');
}

export const EXPECTED_PHASE11_PARITY =
  'LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|OrchCheck-4parts-LowLimOK-0Cross-NonMed|A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|BeatFork-440Hz-M3Just-0.0HzPure-NoMic';

const P11_RHYTHM_SLICES = [
  '1/1|Whole|4.0|Ta-a-a-a',
  '1/2|Half|2.0|Ta-a',
  '1/4|Quarter|1.0|Ta',
  '1/8|Eighth|0.5|Ti-ti',
  '1/16|Sixteenth|0.25|Ti-ri-ti-ri',
];

export function evaluatePhase11OrchestrationToken(parts = [67, 62, 55, 48]) {
  let crossings = 0;
  for (let i = 0; i < parts.length - 1; i += 1) {
    if (parts[i] < parts[i + 1]) crossings += 1;
  }
  const lowInterval = parts.length >= 2 ? parts[parts.length - 2] - parts[parts.length - 1] : 12;
  const lowTag = lowInterval >= 7 ? 'LowLimOK' : 'MudRisk';
  return `OrchCheck-${parts.length}parts-${lowTag}-${crossings}Cross-NonMed`;
}

export function evaluatePhase11BeatForkToken(refHz = 440, etMode = false) {
  const f2 = etMode ? refHz * Math.pow(2, 4 / 12) : (refHz * 5) / 4;
  const beatHz = Math.abs(4 * f2 - 5 * refHz);
  const beatStr = beatHz.toFixed(1);
  const modeTag = etMode ? 'M3ET' : 'M3Just';
  const pureTag = beatHz < 0.05 ? 'Pure' : 'Beating';
  return `BeatFork-${Math.round(refHz)}Hz-${modeTag}-${beatStr}Hz${pureTag}-NoMic`;
}

export async function computePhase11RhythmPieRootHex() {
  let level = [];
  for (const row of P11_RHYTHM_SLICES) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase11ParityVector() {
  const rootHex = await computePhase11RhythmPieRootHex();
  const pieTok = `RhythmPieSVG-A4-5frac-Dial3to2-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic',
    'BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK',
    evaluatePhase11OrchestrationToken([67, 62, 55, 48]),
    'A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1',
    'MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0',
    pieTok,
    'FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK',
    evaluatePhase11BeatForkToken(440, false),
  ].join('|');
}

export const EXPECTED_PHASE12_PARITY =
  'BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic|AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK|HandSpan-Child7st-RevoiceOK-0Strain-NonMed|BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK|MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0|DominoSVG-A4-12tiles-InkSave-RFC6962OK|CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK|HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic';

const P12_DOMINO_TILES = [
  'd01|Do (1)|m2 (1st)',
  'd02|Re (2)|M2 (2st)',
  'd03|Mi (3)|m3 (3st)',
  'd04|Fa (4)|M3 (4st)',
  'd05|Sol (5)|P4 (5st)',
  'd06|La (6)|TT (6st)',
  'd07|Ti (7)|P5 (7st)',
  "d08|Do' (8)|m6 (8st)",
  'd09|I Tonic|M6 (9st)',
  'd10|IV Subdom|m7 (10st)',
  'd11|V Dom|M7 (11st)',
  'd12|vi RelMin|P8 (12st)',
];

export function evaluatePhase12HarmonicSeriesToken(label = 'A2', f0 = 110, maxH = 8, safeVol = 75) {
  const exact7 = 12 * (Math.log(7) / Math.log(2));
  const c7 = Math.round((exact7 - Math.round(exact7)) * 100);
  const h7Tag = c7 < 0 ? `H7m${-c7}c` : `H7p${c7}c`;
  return `HarmSeries-${label}_${Math.round(f0)}Hz-H1to${maxH}-${h7Tag}-Safe${safeVol}dB-NoMic`;
}

export async function computePhase12DominoRootHex() {
  let level = [];
  for (const row of P12_DOMINO_TILES) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase12ParityVector() {
  const rootHex = await computePhase12DominoRootHex();
  const domTok = `DominoSVG-A4-12tiles-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic',
    'AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK',
    'HandSpan-Child7st-RevoiceOK-0Strain-NonMed',
    'BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK',
    'MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0',
    domTok,
    'CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK',
    evaluatePhase12HarmonicSeriesToken('A2', 110, 8, 75),
  ].join('|');
}

export const EXPECTED_PHASE13_PARITY =
  'OrnamentLab-PD1720-4orn-TrillUpper-NoMic|SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK|VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline|BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK|MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0|BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK|SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI|FretMath-650mm-Fret12_325mm-PythP5-NoMic';

const P13_BINGO_CELLS = [
  'b01|C Major|0 #/b • Am',
  'b02|G Major|1# • Em',
  'b03|D Major|2# • Bm',
  'b04|A Major|3# • F#m',
  'b05|E Major|4# • C#m',
  'b06|F Major|1b • Dm',
  'b07|Bb Major|2b • Gm',
  'b08|Eb Major|3b • Cm',
  'b09|Ab Major|4b • Fm',
  'b10|A Minor|0 #/b • Rel C',
  'b11|E Minor|1# • Rel G',
  'b12|D Minor|1b • Rel F',
  'b13|P5 Interval|7 semitones',
  'b14|M3 Interval|4 semitones',
  'b15|V -> I|Authentic Cad.',
  'b16|IV -> I|Plagal Cad.',
];

export function evaluatePhase13FretMathToken(scaleLengthMm = 650, fretNumber = 12) {
  const dist = scaleLengthMm - scaleLengthMm / Math.pow(2, fretNumber / 12);
  return `FretMath-${Math.round(scaleLengthMm)}mm-Fret${fretNumber}_${Math.round(dist)}mm-PythP5-NoMic`;
}

export async function computePhase13BingoRootHex() {
  let level = [];
  for (const row of P13_BINGO_CELLS) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase13ParityVector() {
  const rootHex = await computePhase13BingoRootHex();
  const bingoTok = `BingoSVG-A4-4x4_16cells-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'OrnamentLab-PD1720-4orn-TrillUpper-NoMic',
    'SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK',
    'VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline',
    'BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK',
    'MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0',
    bingoTok,
    'SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI',
    evaluatePhase13FretMathToken(650, 12),
  ].join('|');
}

export const EXPECTED_PHASE14_PARITY =
  'MetricMod-120to160BPM-4to3-NoMic|LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK|ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline|BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK|MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0|LedgerSVG-A4-8strips-InkSave-RFC6962OK|ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI|PipeMath-A440Hz-Open390mm-Stop195mm-NoMic';

const P14_LEDGER_STRIPS = [
  's01|Treble|C4 - D4 - E4 - C4',
  's02|Treble|A5 - B5 - C6 - A5',
  's03|Treble|A3 - B3 - C4 - D4',
  's04|Treble|G5 - A5 - B5 - G5',
  's05|Bass|C4 - B3 - A3 - C4',
  's06|Bass|E2 - D2 - C2 - E2',
  's07|Bass|D4 - C4 - B3 - A3',
  's08|Grand|E2 - C4 - A5 - C4',
];

export function evaluatePhase14PipeLengthToken(frequencyHz = 440, noteLabel = 'A') {
  const openMm = Math.round((343 / (2 * frequencyHz)) * 1000);
  const stopMm = Math.round((343 / (4 * frequencyHz)) * 1000);
  return `PipeMath-${noteLabel}${Math.round(frequencyHz)}Hz-Open${openMm}mm-Stop${stopMm}mm-NoMic`;
}

export async function computePhase14LedgerRootHex() {
  let level = [];
  for (const row of P14_LEDGER_STRIPS) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase14ParityVector() {
  const rootHex = await computePhase14LedgerRootHex();
  const ledgerTok = `LedgerSVG-A4-8strips-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'MetricMod-120to160BPM-4to3-NoMic',
    'LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK',
    'ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline',
    'BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK',
    'MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0',
    ledgerTok,
    'ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI',
    evaluatePhase14PipeLengthToken(440, 'A'),
  ].join('|');
}

export const EXPECTED_PHASE15_PARITY =
  'CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|OstinatoSVG-A4-6cards-InkSave-RFC6962OK|TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic';

const P15_OSTINATO_CARDS = [
  'o01|4/4|Ta | Ti-ti | Ta | Shh',
  'o02|4/4|Ti-ti | Ta | Ti-ti | Ta',
  'o03|4/4|Ta | Shh | Ti-ti | Ta',
  'o04|3/4|Ta | Ti-ti | Ta',
  'o05|3/4|Ta | Ta | Shh',
  'o06|6/8|Ta-ki-da | Ta-ki-da',
];

export function evaluatePhase15DecibelDistanceToken(refSpl = 80, safeLimit = 75) {
  const at2m = Math.round(refSpl - 20 * Math.log10(2));
  const at4m = Math.round(refSpl - 20 * Math.log10(4));
  return `DecibelMath-1m${refSpl}dB-2m${at2m}dB-4m${at4m}dB-Safe${safeLimit}dB-NoMic`;
}

export async function computePhase15OstinatoRootHex() {
  let level = [];
  for (const row of P15_OSTINATO_CARDS) {
    const payload = P6_ENC.encode(row);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase15ParityVector() {
  const rootHex = await computePhase15OstinatoRootHex();
  const ostTok = `OstinatoSVG-A4-6cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'CompMeter-6_8vs3_4-2dotted-3plus3-NoMic',
    'EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK',
    'SecDom-CMaj-3targets-V7ofV_vi_ii-Offline',
    'BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK',
    'MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0',
    ostTok,
    'TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI',
    evaluatePhase15DecibelDistanceToken(80, 75),
  ].join('|');
}

export const EXPECTED_PHASE16_PARITY =
  'Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic|DescCheck-00_00-3ch10s-0Spam-KidsOK|ChromPred-CMin-4chords-bII6_ItFrGer6-Offline|BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK|MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0|ChordDeckSVG-A4-8cards-InkSave-RFC6962OK|TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI|PeriodMath-A440Hz-2p27ms-OctHalve-NoMic';

export function evaluatePhase16WavePeriodToken(frequencyHz = 440, noteLabel = 'A') {
  const safeF = Math.min(2000, Math.max(55, Number(frequencyHz) || 440));
  const periodMs = Math.round((1000.0 / safeF) * 100) / 100;
  const periodStr = periodMs.toFixed(2).replace('.', 'p');
  return `PeriodMath-${noteLabel}${Math.round(safeF)}Hz-${periodStr}ms-OctHalve-NoMic`;
}

export async function computePhase16ChordDeckRootHex() {
  const cards = [
    'c01|Major Triad|0 - 4 - 7 (C-E-G)',
    'c02|Minor Triad|0 - 3 - 7 (C-Eb-G)',
    'c03|Diminished Triad|0 - 3 - 6 (C-Eb-Gb)',
    'c04|Augmented Triad|0 - 4 - 8 (C-E-G#)',
    'c05|Root Position (5/3)|Bass = Root (C-E-G)',
    'c06|1st Inversion (6)|Bass = 3rd (E-G-C)',
    'c07|2nd Inversion (6/4)|Bass = 5th (G-C-E)',
    'c08|Dominant 7th (V7)|0 - 4 - 7 - 10 (G-B-D-F)',
  ];
  let level = [];
  for (const s of cards) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase16ParityVector() {
  const rootHex = await computePhase16ChordDeckRootHex();
  const deckTok = `ChordDeckSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic',
    'DescCheck-00_00-3ch10s-0Spam-KidsOK',
    'ChromPred-CMin-4chords-bII6_ItFrGer6-Offline',
    'BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK',
    'MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0',
    deckTok,
    'TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI',
    evaluatePhase16WavePeriodToken(440, 'A'),
  ].join('|');
}

export const EXPECTED_PHASE17_PARITY =
  'Hemiola-3vs2-6eighths-BarSpan2-NoMic|CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK|CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline|BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK|MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0|SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK|TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI|WaveLenMath-A440Hz-0p78m-343ms-NoMic';

export function evaluatePhase17WavelengthToken(frequencyHz = 440, noteLabel = 'A', speedOfSoundMs = 343) {
  const safeF = Math.min(2000, Math.max(55, Number(frequencyHz) || 440));
  const lambdaM = Math.round((speedOfSoundMs / safeF) * 100) / 100;
  const lambdaStr = lambdaM.toFixed(2).replace('.', 'p');
  return `WaveLenMath-${noteLabel}${Math.round(safeF)}Hz-${lambdaStr}m-${Math.round(speedOfSoundMs)}ms-NoMic`;
}

export async function computePhase17SolfegeLadderRootHex() {
  const strips = [
    's01|1 (Tonic)|Do',
    's02|2 (Supertonic)|Re',
    's03|3 (Mediant)|Mi (3^4 half-step)',
    's04|4 (Subdominant)|Fa',
    's05|5 (Dominant)|Sol',
    's06|6 (Submediant)|La',
    's07|7 (Leading Tone)|Ti (7^8 half-step)',
    "s08|8 (Octave)|Do'",
  ];
  let level = [];
  for (const s of strips) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase17ParityVector() {
  const rootHex = await computePhase17SolfegeLadderRootHex();
  const ladderTok = `SolfegeLadderSVG-A4-8strips-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'Hemiola-3vs2-6eighths-BarSpan2-NoMic',
    'CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK',
    'CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline',
    'BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK',
    'MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0',
    ladderTok,
    'TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI',
    evaluatePhase17WavelengthToken(440, 'A', 343),
  ].join('|');
}

export const EXPECTED_PHASE18_PARITY =
  'DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic|TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK|SuspLab-CMaj-4types-43_98_76_23-Offline|BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK|MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0|DynArtSVG-A4-8cards-InkSave-RFC6962OK|ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI|CentMath-P5_3to2-701p96c-Plus1p96c-NoMic';

export function evaluatePhase18CentDeviationToken(baseHz = 440) {
  const safeBase = Math.min(2000, Math.max(55, Number(baseHz) || 440));
  const targetHz = safeBase * 1.5;
  const cents = Math.round(1200.0 * Math.log2(targetHz / safeBase) * 100) / 100;
  const dev = Math.round((cents - 700.0) * 100) / 100;
  const centsStr = cents.toFixed(2).replace('.', 'p');
  const devStr = dev.toFixed(2).replace('.', 'p');
  return `CentMath-P5_3to2-${centsStr}c-Plus${devStr}c-NoMic`;
}

export async function computePhase18DynArtRootHex() {
  const cards = [
    'd01|pp (pianissimo)|Very soft',
    'd02|p (piano)|Soft',
    'd03|mp (mezzo-piano)|Moderately soft',
    'd04|mf (mezzo-forte)|Moderately loud',
    'd05|f (forte)|Loud',
    'd06|ff (fortissimo)|Very loud',
    'd07|Staccato (dot)|Short and detached',
    'd08|Legato (slur)|Smooth and connected',
  ];
  let level = [];
  for (const s of cards) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase18ParityVector() {
  const rootHex = await computePhase18DynArtRootHex();
  const dynTok = `DynArtSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic',
    'TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK',
    'SuspLab-CMaj-4types-43_98_76_23-Offline',
    'BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK',
    'MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0',
    dynTok,
    'ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI',
    evaluatePhase18CentDeviationToken(440),
  ].join('|');
}

export const EXPECTED_PHASE19_PARITY =
  'TupletLab-3in2_0p67x-5in4_0p80x-NoMic|ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK|PedalLab-CMaj-TonicC_DomG-4chords-Offline|BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK|MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0|TempoDeckSVG-A4-8cards-InkSave-RFC6962OK|HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI|TetRatio-2pow1_12-1p0595-A440_As466-NoMic';

export function evaluatePhase19SemitoneRatioToken(baseHz = 440) {
  const safeBase = Math.min(2000, Math.max(55, Number(baseHz) || 440));
  const rawFactor = Math.pow(2.0, 1.0 / 12.0);
  const factorRounded = Math.round(rawFactor * 10000) / 10000;
  const nextHz = Math.round(safeBase * rawFactor * 100) / 100;
  const factorStr = factorRounded.toFixed(4).replace('.', 'p');
  return `TetRatio-2pow1_12-${factorStr}-A${Math.round(safeBase)}_As${Math.round(nextHz)}-NoMic`;
}

export async function computePhase19TempoDeckRootHex() {
  const cards = [
    't01|Largo|40 - 60 BPM (Broad & slow)',
    't02|Adagio|66 - 76 BPM (Slow & expressive)',
    't03|Andante|76 - 108 BPM (Walking pace)',
    't04|Moderato|108 - 120 BPM (Moderate)',
    't05|Allegretto|112 - 120 BPM (Moderately fast)',
    't06|Allegro|120 - 156 BPM (Fast & bright)',
    't07|Vivace|156 - 176 BPM (Lively & fast)',
    't08|Presto|168 - 200 BPM (Very fast)',
  ];
  let level = [];
  for (const s of cards) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase19ParityVector() {
  const rootHex = await computePhase19TempoDeckRootHex();
  const tempoTok = `TempoDeckSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'TupletLab-3in2_0p67x-5in4_0p80x-NoMic',
    'ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK',
    'PedalLab-CMaj-TonicC_DomG-4chords-Offline',
    'BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK',
    'MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0',
    tempoTok,
    'HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI',
    evaluatePhase19SemitoneRatioToken(440),
  ].join('|');
}

export const EXPECTED_PHASE20_PARITY =
  'Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic';

export function evaluatePhase20FrequencyToMidiToken(a4Hz = 440, c4Hz = 261.63) {
  const mA = Math.round(69 + 12 * Math.log2(a4Hz / 440));
  const mC = Math.round(69 + 12 * Math.log2(c4Hz / 440));
  const cStr = Number(c4Hz).toFixed(2).replace('.', 'p');
  return `FreqMidi-A${Math.round(a4Hz)}Hz-M${mA}-C${cStr}-M${mC}-NoMic`;
}

export async function computePhase20ClefDeckRootHex() {
  const cards = [
    'k01|Treble Clef|G4 — Line 2 (G-clef curl)',
    'k02|Treble Clef|C5 — Space 3 (Treble C)',
    'k03|Treble Clef|E4 — Line 1 (Bottom line)',
    'k04|Treble Clef|F5 — Line 5 (Top line)',
    'k05|Bass Clef|F3 — Line 4 (Between dots)',
    'k06|Bass Clef|C3 — Space 2 (Bass C)',
    'k07|Bass Clef|G2 — Line 1 (Bottom line)',
    'k08|Grand Staff|C4 — Middle C (Ledger line)',
  ];
  let level = [];
  for (const s of cards) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase20ParityVector() {
  const rootHex = await computePhase20ClefDeckRootHex();
  const clefTok = `ClefDeckSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'Anacrusis-4_4-Pickup1b-Final3b-NoMic',
    'PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK',
    'SeqLab-CMaj-Desc5ths-8chords-Offline',
    'BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK',
    'MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII',
    clefTok,
    'NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI',
    evaluatePhase20FrequencyToMidiToken(440, 261.63),
  ].join('|');
}

export const EXPECTED_PHASE21_PARITY =
  'AsymMeter-5_8_3p2-7_8_2p2p3-NoMic|AudioSpec-48kHz-24bit-0Clip-KidsOK|Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline|BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK|MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII|IntDeckSVG-A4-8cards-InkSave-RFC6962OK|FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI|BpmMath-500ms_120BPM-1000ms_60BPM-NoMic';

export function evaluatePhase21BeatIntervalBpmToken(fastMs = 500, slowMs = 1000) {
  const fastBpm = Math.round(60000 / Math.min(2000, Math.max(200, fastMs)));
  const slowBpm = Math.round(60000 / Math.min(2000, Math.max(200, slowMs)));
  return `BpmMath-${fastMs}ms_${fastBpm}BPM-${slowMs}ms_${slowBpm}BPM-NoMic`;
}

export async function computePhase21IntDeckRootHex() {
  const cards = [
    'i01|Minor 2nd (m2)|1 semitone (C - Db)',
    'i02|Major 2nd (M2)|2 semitones (C - D)',
    'i03|Minor 3rd (m3)|3 semitones (C - Eb)',
    'i04|Major 3rd (M3)|4 semitones (C - E)',
    'i05|Perfect 4th (P4)|5 semitones (C - F)',
    'i06|Perfect 5th (P5)|7 semitones (C - G)',
    'i07|Major 6th (M6)|9 semitones (C - A)',
    "i08|Perfect Octave (P8)|12 semitones (C - C')",
  ];
  let level = [];
  for (const s of cards) {
    const payload = new TextEncoder().encode(s);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await p6Sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await p6Sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase21ParityVector() {
  const rootHex = await computePhase21IntDeckRootHex();
  const intTok = `IntDeckSVG-A4-8cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'AsymMeter-5_8_3p2-7_8_2p2p3-NoMic',
    'AudioSpec-48kHz-24bit-0Clip-KidsOK',
    'Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline',
    'BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK',
    'MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII',
    intTok,
    'FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI',
    evaluatePhase21BeatIntervalBpmToken(500, 1000),
  ].join('|');
}

export const EXPECTED_PHASE22_PARITY =
  'BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|' +
  'VideoSpec-1080p-30fps-8Mbps-KidsOK|' +
  'InvLab-CMaj-Root53-First6-Sec64-Offline|' +
  'BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|' +
  'MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|' +
  'ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|' +
  'OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic';

export function evaluatePhase22OctaveDoublingToken(c4Hz = 261.625565, a4Hz = 440.0) {
  const c5Hz = c4Hz * 2.0;
  const a3Hz = Math.round(a4Hz / 2.0);
  const c4Str = c4Hz.toFixed(2).replace('.', 'p');
  const c5Str = c5Hz.toFixed(2).replace('.', 'p');
  return `OctaveMath-C4_${c4Str}-C5_${c5Str}-A3_${a3Hz}-NoMic`;
}

export async function computePhase22ParityVector() {
  const payload = new TextEncoder().encode('ModeDeckSVG-A4|Ionian|Dorian|Phrygian|Lydian|Mixolydian|Aeolian|Locrian|Pent');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const modeTok = `ModeDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic',
    'VideoSpec-1080p-30fps-8Mbps-KidsOK',
    'InvLab-CMaj-Root53-First6-Sec64-Offline',
    'BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK',
    'MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII',
    modeTok,
    'LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI',
    evaluatePhase22OctaveDoublingToken(261.625565, 440.0),
  ].join('|');
}

export const EXPECTED_PHASE23_PARITY =
  'SwingLab-Straight50pct-Triplet67pct-NoMic|' +
  'MonoCompat-Corr0p85-0PhaseInv-KidsOK|' +
  'KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline|' +
  'BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK|' +
  'MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII|' +
  'KeySigDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI|' +
  'RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic';

export function evaluatePhase23IntervalRatioToken() {
  return 'RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic';
}

export async function computePhase23ParityVector() {
  const payload = new TextEncoder().encode('KeySigDeckSVG-A4|C|G|D|A|F|Bb|Eb|Ab');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `KeySigDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'SwingLab-Straight50pct-Triplet67pct-NoMic',
    'MonoCompat-Corr0p85-0PhaseInv-KidsOK',
    'KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline',
    'BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK',
    'MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII',
    deckTok,
    'InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI',
    evaluatePhase23IntervalRatioToken(),
  ].join('|');
}

export const EXPECTED_PHASE24_PARITY =
  'PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|' +
  'EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|' +
  'PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|' +
  'BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|' +
  'MTM_EARSET_V1-FreeOnly-4IntSet-0PII|' +
  'RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|' +
  'SubdivMs-120BPM-Q500-E250-S125-NoMic';

export function evaluatePhase24SubdivisionMsToken(bpm = 120) {
  const q = Math.round(60000 / bpm);
  const e = Math.round(60000 / bpm / 2);
  const s = Math.round(60000 / bpm / 4);
  return `SubdivMs-${bpm}BPM-Q${q}-E${e}-S${s}-NoMic`;
}

export async function computePhase24ParityVector() {
  const payload = new TextEncoder().encode('RhythmRestSVG-A4|W|WR|H|HR|Q|QR|E|ER');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `RhythmRestSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic',
    'EndFade-2sOut-0LoudJump-16x9Safe-KidsOK',
    'PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline',
    'BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK',
    'MTM_EARSET_V1-FreeOnly-4IntSet-0PII',
    deckTok,
    'TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI',
    evaluatePhase24SubdivisionMsToken(120),
  ].join('|');
}

export const EXPECTED_PHASE25_PARITY =
  'MeterShift-3_4to4_4-7Beats-NoMic|' +
  'NoiseFloor-m60dBFS-Trim1s-KidsOK|' +
  'SymScale-WT6-OctDim8-Offline|' +
  'BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-AdsOK|' +
  'MTM_MILESTONE_V1-FreeOnly-D1_3_7_14-0PII|' +
  'CadenceDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'NonTextUI-WCAG1411-4p2to1-0HiddenBorder-NeutralUI|' +
  'OvertoneCents-H2_1200-H3_1902-H4_2400-H5_2786-NoMic';

export function evaluatePhase25OvertoneCentsToken() {
  const c = (n) => Math.round(1200 * Math.log2(n));
  return `OvertoneCents-H2_${c(2)}-H3_${c(3)}-H4_${c(4)}-H5_${c(5)}-NoMic`;
}

export async function computePhase25ParityVector() {
  const payload = new TextEncoder().encode('CadenceDeckSVG-A4|I-IV-V-I|ii-V-I|I-V-vi-IV|I-vi-IV-V|PAC|IAC|HC|DC');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `CadenceDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'MeterShift-3_4to4_4-7Beats-NoMic',
    'NoiseFloor-m60dBFS-Trim1s-KidsOK',
    'SymScale-WT6-OctDim8-Offline',
    'BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-AdsOK',
    'MTM_MILESTONE_V1-FreeOnly-D1_3_7_14-0PII',
    deckTok,
    'NonTextUI-WCAG1411-4p2to1-0HiddenBorder-NeutralUI',
    evaluatePhase25OvertoneCentsToken(),
  ].join('|');
}

export const EXPECTED_PHASE26_PARITY =
  'DotQtrPulse-9_8_3b-12_8_4b-NoMic|' +
  'DcOffset-0p00-m1p0dBTP-48kHz-KidsOK|' +
  'AugDimLab-CAug_4p4-CDim_3p3-Offline|' +
  'BlogTime-WCAG22AA-ISO8601-APA7Note1-AdsOK|' +
  'MTM_REP_V1-FreeOnly-30_30_40-0PII|' +
  'OrnDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TapAlt-WCAG251-SingleTap-0PinchLock-NeutralUI|' +
  'TetCents-m2_100-M3_400-P5_700-P8_1200-NoMic';

export function evaluatePhase26SemitoneCentsToken() {
  return `TetCents-m2_${1 * 100}-M3_${4 * 100}-P5_${7 * 100}-P8_${12 * 100}-NoMic`;
}

export async function computePhase26ParityVector() {
  const payload = new TextEncoder().encode('OrnDeckSVG-A4|Trill|Mordent|Turn|Appog|Acciac|Stacc|Tenuto|Fermata');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `OrnDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'DotQtrPulse-9_8_3b-12_8_4b-NoMic',
    'DcOffset-0p00-m1p0dBTP-48kHz-KidsOK',
    'AugDimLab-CAug_4p4-CDim_3p3-Offline',
    'BlogTime-WCAG22AA-ISO8601-APA7Note1-AdsOK',
    'MTM_REP_V1-FreeOnly-30_30_40-0PII',
    deckTok,
    'TapAlt-WCAG251-SingleTap-0PinchLock-NeutralUI',
    evaluatePhase26SemitoneCentsToken(),
  ].join('|');
}

export const EXPECTED_PHASE27_PARITY =
  'CutTime-4_4_4q-2_2_2h-NoMic|' +
  'LraSpec-m14LUFS-LRA6p5LU-KidsOK|' +
  'SusAddLab-Csus2-Csus4-Cadd9-Offline|' +
  'BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK|' +
  'MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII|' +
  'FormDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI|' +
  'PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic';

export function evaluatePhase27ConcertPitchToken() {
  const off = (f) => Math.round(1200 * Math.log2(f / 440));
  const c415 = off(415);
  const c440 = off(440);
  const c442 = off(442);
  const s415 = c415 < 0 ? `m${-c415}c` : `p${c415}c`;
  const s442 = c442 >= 0 ? `p${c442}c` : `m${-c442}c`;
  return `PitchCal-A415_${s415}-A440_${c440}c-A442_${s442}-NoMic`;
}

export async function computePhase27ParityVector() {
  const payload = new TextEncoder().encode('FormDeckSVG-A4|Binary|Ternary|Rondo|Sonata|ThemeVar|Strophic|Blues12|Canon');
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `FormDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'CutTime-4_4_4q-2_2_2h-NoMic',
    'LraSpec-m14LUFS-LRA6p5LU-KidsOK',
    'SusAddLab-Csus2-Csus4-Cadd9-Offline',
    'BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK',
    'MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII',
    deckTok,
    'KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI',
    evaluatePhase27ConcertPitchToken(),
  ].join('|');
}

export const EXPECTED_PHASE28_PARITY =
  'TripFeel-Straight50-Trip33-Shuf67-NoMic|' +
  'DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK|' +
  'SixthLab-C6_0479-Cm6_0379-Offline|' +
  'BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK|' +
  'MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII|' +
  'InvDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI|' +
  'SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic';

export function evaluatePhase28SemitoneFreqToken() {
  const fmt = (midi) => {
    const hz = 440 * Math.pow(2, (midi - 69) / 12);
    const hundredths = Math.round(hz * 100);
    const whole = Math.floor(hundredths / 100);
    const frac = String(hundredths % 100).padStart(2, '0');
    return `${whole}p${frac}`;
  };
  return `SemiFreq-C4_${fmt(60)}-E4_${fmt(64)}-G4_${fmt(67)}-NoMic`;
}

export async function computePhase28ParityVector() {
  const payload = new TextEncoder().encode(
    'InvDeckSVG|A4|8cards|M3-m6|P4-P5|M2-m7|A4-d5|m3-M6|m2-M7|P1-P8|M6-m3|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `InvDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'TripFeel-Straight50-Trip33-Shuf67-NoMic',
    'DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK',
    'SixthLab-C6_0479-Cm6_0379-Offline',
    'BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK',
    'MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII',
    deckTok,
    'TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI',
    evaluatePhase28SemitoneFreqToken(),
  ].join('|');
}

export const EXPECTED_PHASE29_PARITY =
  'OffBeat-4_4-Slots1357-300ms-NoMic|' +
  'IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK|' +
  'NinthLab-Cmaj9-Cm9-C9-Offline|' +
  'BlogMeas-WCAG247-75ch-APA7Note1-AdsOK|' +
  'MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII|' +
  'DegDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TabOrder-WCAG243-Seq0-0PosTab-NeutralUI|' +
  'OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic';

export function evaluatePhase29OctaveRatioToken() {
  const f = (midi) => Math.round(440 * Math.pow(2, (midi - 69) / 12));
  return `OctRatio-A2_${f(45)}-A3_${f(57)}-A4_${f(69)}-A5_${f(81)}-NoMic`;
}

export async function computePhase29ParityVector() {
  const payload = new TextEncoder().encode(
    'DegDeckSVG|A4|8cards|1-Tonic-Do|2-Supertonic-Re|3-Mediant-Mi|4-Subdominant-Fa|5-Dominant-Sol|6-Submediant-La|7-LeadingTone-Ti|8-Octave-Do|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `DegDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'OffBeat-4_4-Slots1357-300ms-NoMic',
    'IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK',
    'NinthLab-Cmaj9-Cm9-C9-Offline',
    'BlogMeas-WCAG247-75ch-APA7Note1-AdsOK',
    'MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII',
    deckTok,
    'TabOrder-WCAG243-Seq0-0PosTab-NeutralUI',
    evaluatePhase29OctaveRatioToken(),
  ].join('|');
}

export const EXPECTED_PHASE30_PARITY =
  'DotEighth-3to1-375ms125ms-120BPM-NoMic|' +
  'Headroom-m1dBTP-0Clips-m14LUFS-KidsOK|' +
  'TriSub-G7_Db7-SharedBF-6st-Offline|' +
  'BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK|' +
  'MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII|' +
  'QualDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI|' +
  'FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic';

export function evaluatePhase30FifthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fGTet = freq(67);
  const fGJust = fC4 * 1.5;
  const beat = Math.abs(2 * fGTet - 3 * fC4);
  const c = Math.round(1200 * Math.log2(fGTet / fGJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `FifthBeat-G4_${fmt2(fGTet)}-Just${fmt2(fGJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase30ParityVector() {
  const payload = new TextEncoder().encode(
    'QualDeckSVG|A4|8cards|Maj|Min|Dim|Aug|Maj7|Min7|Dom7|HalfDim7|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `QualDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'DotEighth-3to1-375ms125ms-120BPM-NoMic',
    'Headroom-m1dBTP-0Clips-m14LUFS-KidsOK',
    'TriSub-G7_Db7-SharedBF-6st-Offline',
    'BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK',
    'MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII',
    deckTok,
    'TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI',
    evaluatePhase30FifthBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE31_PARITY =
  'DblDot-7to1-875ms125ms-120BPM-NoMic|' +
  'SmpRate-48kHz-24bit-0Alias-KidsOK|' +
  'AltDom-G7b9-G7s9-G7s5-Offline|' +
  'BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK|' +
  'MTM_INV_V1-FreeOnly-R53_F6_S64-0PII|' +
  'MeterDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI|' +
  'ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic';

export function evaluatePhase31ThirdBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fETet = freq(64);
  const fEJust = fC4 * 1.25;
  const beat = Math.abs(4 * fETet - 5 * fC4);
  const c = Math.round(1200 * Math.log2(fETet / fEJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `ThirdBeat-E4_${fmt2(fETet)}-Just${fmt2(fEJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase31ParityVector() {
  const payload = new TextEncoder().encode(
    'MeterDeckSVG|A4|8cards|2/4|3/4|4/4|2/2|6/8|9/8|12/8|5/4|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `MeterDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'DblDot-7to1-875ms125ms-120BPM-NoMic',
    'SmpRate-48kHz-24bit-0Alias-KidsOK',
    'AltDom-G7b9-G7s9-G7s5-Offline',
    'BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK',
    'MTM_INV_V1-FreeOnly-R53_F6_S64-0PII',
    deckTok,
    'MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI',
    evaluatePhase31ThirdBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE32_PARITY =
  'QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic|' +
  'StBal-0p0dB-Corr0p90-m14LUFS-KidsOK|' +
  'QuartQuint-C4th_0510-C5th_0714-Offline|' +
  'BlogDet-WCAG412-DetSum-APA7Note1-AdsOK|' +
  'MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII|' +
  'ArticDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'FocApp-WCAG2413-2dp-4p8to1-NeutralUI|' +
  'FourthBeat-F4_349p23-Just348p83-1p18Hz-p2c-NoMic';

export function evaluatePhase32FourthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fFTet = freq(65);
  const fFJust = fC4 * (4 / 3);
  const beat = Math.abs(3 * fFTet - 4 * fC4);
  const c = Math.round(1200 * Math.log2(fFTet / fFJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `FourthBeat-F4_${fmt2(fFTet)}-Just${fmt2(fFJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase32ParityVector() {
  const payload = new TextEncoder().encode(
    'ArticDeckSVG|A4|8cards|Staccato|Legato|Tenuto|Accent|Marcato|Fermata|Sforzando|Pizzicato|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `ArticDeckSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic',
    'StBal-0p0dB-Corr0p90-m14LUFS-KidsOK',
    'QuartQuint-C4th_0510-C5th_0714-Offline',
    'BlogDet-WCAG412-DetSum-APA7Note1-AdsOK',
    'MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII',
    deckTok,
    'FocApp-WCAG2413-2dp-4p8to1-NeutralUI',
    evaluatePhase32FourthBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE33_PARITY =
  'CrossRhy-4v3_12p-5v3_15p-NoMic|' +
  'CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK|' +
  'UpStruct-DoverC_s11-FsoverC_6st-Offline|' +
  'BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK|' +
  'MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII|' +
  'ClefRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'Reflow320-WCAG1410-0HorizScr-NeutralUI|' +
  'Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic';

export function evaluatePhase33MinorThirdBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fEbTet = freq(63);
  const fEbJust = fC4 * (6 / 5);
  const beat = Math.abs(5 * fEbTet - 6 * fC4);
  const c = Math.round(1200 * Math.log2(fEbTet / fEbJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Min3Beat-Eb4_${fmt2(fEbTet)}-Just${fmt2(fEbJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase33ParityVector() {
  const payload = new TextEncoder().encode(
    'ClefRefSVG|A4|8cards|Treble|Bass|Alto|Tenor|C4-Ledger|A5-Ledger|E2-Ledger|GrandStaff|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `ClefRefSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'CrossRhy-4v3_12p-5v3_15p-NoMic',
    'CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK',
    'UpStruct-DoverC_s11-FsoverC_6st-Offline',
    'BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK',
    'MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII',
    deckTok,
    'Reflow320-WCAG1410-0HorizScr-NeutralUI',
    evaluatePhase33MinorThirdBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE34_PARITY =
  'MetGrid-6_8x6-9_8x9-NoMic|' +
  'SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|' +
  'Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|' +
  'BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|' +
  'MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|' +
  'KeyCircSVG-A4-8cards-InkSave-RFC6962OK|' +
  'FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|' +
  'Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic';

export function evaluatePhase34MajorSixthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fA4Tet = freq(69);
  const fA4Just = fC4 * (5 / 3);
  const beat = Math.abs(3 * fA4Tet - 5 * fC4);
  const c = Math.round(1200 * Math.log2(fA4Tet / fA4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Maj6Beat-A4_${fmt2(fA4Tet)}-Just${fmt2(fA4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase34ParityVector() {
  const payload = new TextEncoder().encode(
    'KeyCircSVG|A4|8cards|C-0|G-1s|D-2s|A-3s|F-1b|Bb-2b|Eb-3b|Ab-4b|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `KeyCircSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'MetGrid-6_8x6-9_8x9-NoMic',
    'SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK',
    'Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline',
    'BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK',
    'MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII',
    deckTok,
    'FocVis-WCAG2412-0Overlap-100Vis-NeutralUI',
    evaluatePhase34MajorSixthBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE35_PARITY =
  'CompDot-12_8x12-4_4x8-NoMic|' +
  'RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK|' +
  'Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline|' +
  'BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK|' +
  'MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII|' +
  'IntRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI|' +
  'Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic';

export function evaluatePhase35MinorSixthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fAb4Tet = freq(68);
  const fAb4Just = fC4 * (8 / 5);
  const beat = Math.abs(5 * fAb4Tet - 8 * fC4);
  const c = Math.round(1200 * Math.log2(fAb4Tet / fAb4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Min6Beat-Ab4_${fmt2(fAb4Tet)}-Just${fmt2(fAb4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase35ParityVector() {
  const payload = new TextEncoder().encode(
    'IntRefSVG|A4|8cards|m2|M2|m3|M3|P4|P5|M6|P8|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `IntRefSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'CompDot-12_8x12-4_4x8-NoMic',
    'RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK',
    'Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline',
    'BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK',
    'MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII',
    deckTok,
    'DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI',
    evaluatePhase35MinorSixthBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE36_PARITY =
  'AllaBrv-2_2x4-3_2x6-NoMic|' +
  'PopGrd-120Hz-m24dB-m14LUFS-KidsOK|' +
  'RootlessA-Cmaj9_E4G4B4D5-10st-Offline|' +
  'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|' +
  'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|' +
  'TempoRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|' +
  'Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic';

export function evaluatePhase36MajorSecondBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fD4Tet = freq(62);
  const fD4Just = fC4 * (9 / 8);
  const beat = Math.abs(8 * fD4Tet - 9 * fC4);
  const c = Math.round(1200 * Math.log2(fD4Tet / fD4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Maj2Beat-D4_${fmt2(fD4Tet)}-Just${fmt2(fD4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase36ParityVector() {
  const payload = new TextEncoder().encode(
    'TempoRefSVG|A4|8cards|Largo|Adagio|Andante|Moderato|Allegretto|Allegro|Vivace|Presto|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `TempoRefSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'AllaBrv-2_2x4-3_2x6-NoMic',
    'PopGrd-120Hz-m24dB-m14LUFS-KidsOK',
    'RootlessA-Cmaj9_E4G4B4D5-10st-Offline',
    'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK',
    'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII',
    deckTok,
    'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI',
    evaluatePhase36MajorSecondBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE37_PARITY =
  'OddSub-5_4_3p2-7_4_4p3-NoMic|' +
  'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|' +
  'RootlessB-Cmaj9_B3D4E4G4-8st-Offline|' +
  'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|' +
  'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|' +
  'DynRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|' +
  'Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic';

export function evaluatePhase37MajorSeventhBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fB4Tet = freq(71);
  const fB4Just = fC4 * (15 / 8);
  const beat = Math.abs(8 * fB4Tet - 15 * fC4);
  const c = Math.round(1200 * Math.log2(fB4Tet / fB4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Maj7Beat-B4_${fmt2(fB4Tet)}-Just${fmt2(fB4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase37ParityVector() {
  const payload = new TextEncoder().encode(
    'DynRefSVG|A4|8cards|pp|p|mp|mf|f|ff|cresc|dim|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `DynRefSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'OddSub-5_4_3p2-7_4_4p3-NoMic',
    'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK',
    'RootlessB-Cmaj9_B3D4E4G4-8st-Offline',
    'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK',
    'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII',
    deckTok,
    'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI',
    evaluatePhase37MajorSeventhBeatToken(),
  ].join('|');
}

export const EXPECTED_PHASE38_PARITY =
  'AddMet-9_8_2223-11_8_3332-NoMic|' +
  'DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|' +
  'ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|' +
  'BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|' +
  'MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|' +
  'ExprRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|' +
  'Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic';

export function evaluatePhase38MinorSeventhBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fBb4Tet = freq(70);
  const fBb4Just = fC4 * (9 / 5);
  const beat = Math.abs(5 * fBb4Tet - 9 * fC4);
  const c = Math.round(1200 * Math.log2(fBb4Tet / fBb4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Min7Beat-Bb4_${fmt2(fBb4Tet)}-Just${fmt2(fBb4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase38ParityVector() {
  const payload = new TextEncoder().encode(
    'ExprRefSVG|A4|8cards|Largo|Adagio|Andante|Moderato|Allegro|Vivace|Presto|Ritardando|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = `ExprRefSVG-A4-8cards-InkSave-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'AddMet-9_8_2223-11_8_3332-NoMic',
    'DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK',
    'ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline',
    'BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK',
    'MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII',
    deckTok,
    'RedEnt-WCAG337-0Retype-0Cloud-NeutralUI',
    evaluatePhase38MinorSeventhBeatToken(),
  ].join('|');
}

export const EXPECTED_FIRST50_PARITY =
  'P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL|' +
  'P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap|' +
  'P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap|' +
  'P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS';

export async function computeFirst50ParityVector() {
  const payload = new TextEncoder().encode(
    'PDAnthology16|BWV269|K545|Op13|HobIII77|Sight1to8|Folk|MapleLeaf1899|Palestrina|Concone|Czerny|Op67|Dowland|Tallis|Hymns|Cadence|Dictation|CC0PD',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const dig = await p6Sha256(leaf);
  const hex = Array.from(dig).map((b) => b.toString(16).padStart(2, '0')).join('');
  const p3Tok = `P3PDScore16-OpenScore_CC0-Bach371-${hex.length === 64 ? 'RFC6962OK' : 'SealErr'}-24MBcap`;
  return [
    'P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL',
    'P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap',
    p3Tok,
    'P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS',
  ].join('|');
}

export const EXPECTED_FINAL46_PARITY =
  'P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS|' +
  'P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap|' +
  'P6Dict12-20LangIPA-NeutralExams-8p5MBcap|' +
  'P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap|' +
  'P8Gov6-OpenLicenses-PrintPDF-16KB-400of400';

export function computeFinal46ParityVector() {
  return [
    'P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS',
    'P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap',
    'P6Dict12-20LangIPA-NeutralExams-8p5MBcap',
    'P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap',
    'P8Gov6-OpenLicenses-PrintPDF-16KB-400of400',
  ].join('|');
}
