import { encodeNotesToMidi } from './midi_xml_writer.mjs';

const SHARP_NAMES = ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'];
const FLAT_NAMES = ['C', 'D♭', 'D', 'E♭', 'E', 'F', 'G♭', 'G', 'A♭', 'A', 'B♭', 'B'];
const MAJOR_OFFSETS = [0, 2, 4, 5, 7, 9, 11];

function noteName(pc, preferFlats = false) {
  const clean = ((Number(pc) % 12) + 12) % 12;
  return preferFlats ? FLAT_NAMES[clean] : SHARP_NAMES[clean];
}

function parseDegreeOffset(degDigit, accShift) {
  const idx = Math.max(1, Math.min(7, Number(degDigit) || 1)) - 1;
  return (((MAJOR_OFFSETS[idx] + accShift) % 12) + 12) % 12;
}

function resolveSingleNnsPart(part, keyPc, preferFlats = false) {
  let raw = String(part ?? '').trim();
  let acc = 0;
  while (raw.startsWith('b') || raw.startsWith('♭') || raw.startsWith('#') || raw.startsWith('♯')) {
    acc += (raw.startsWith('b') || raw.startsWith('♭')) ? -1 : 1;
    raw = raw.slice(1);
  }
  const digitMatch = raw.match(/[1-7]/);
  const deg = digitMatch ? digitMatch[0] : '1';
  const rest = digitMatch ? raw.slice(raw.indexOf(deg) + 1) : '';
  const rootPc = (((Number(keyPc) % 12) + 12) % 12 + parseDegreeOffset(deg, acc)) % 12;
  let suffix = rest;
  if (rest.startsWith('-7')) suffix = 'm7';
  else if (rest.startsWith('-')) suffix = 'm';
  else if (rest.startsWith('°7') || rest.startsWith('o7')) suffix = 'dim7';
  else if (rest.startsWith('°') || rest.startsWith('o')) suffix = 'dim';
  else if (rest.startsWith('sus4') || rest.startsWith('sus')) suffix = 'sus4';
  return `${noteName(rootPc, preferFlats)}${suffix}`;
}

export function resolveNnsToken(token, keyPc, preferFlats = false) {
  const clean = String(token ?? '').trim();
  if (!clean.includes('/')) return resolveSingleNnsPart(clean, keyPc, preferFlats);
  const [mainRaw, bassRawRaw] = clean.split('/', 2);
  const main = resolveSingleNnsPart(mainRaw, keyPc, preferFlats);
  let bassRaw = bassRawRaw.trim();
  let bassAcc = 0;
  while (bassRaw.startsWith('b') || bassRaw.startsWith('♭') || bassRaw.startsWith('#') || bassRaw.startsWith('♯')) {
    bassAcc += (bassRaw.startsWith('b') || bassRaw.startsWith('♭')) ? -1 : 1;
    bassRaw = bassRaw.slice(1);
  }
  const bDigit = (bassRaw.match(/[1-7]/) || ['1'])[0];
  const bassPc = (((Number(keyPc) % 12) + 12) % 12 + parseDegreeOffset(bDigit, bassAcc)) % 12;
  return `${main}/${noteName(bassPc, preferFlats)}`;
}

export const VOCAL_RANGES = {
  soprano: { label: 'Soprano', minMidi: 60, maxMidi: 81 },
  alto: { label: 'Alto', minMidi: 55, maxMidi: 76 },
  tenor: { label: 'Tenor', minMidi: 48, maxMidi: 69 },
  baritone: { label: 'Baritone', minMidi: 45, maxMidi: 65 },
  bass: { label: 'Bass', minMidi: 40, maxMidi: 60 },
};

export function transposeMelodyToVocalRange(midiNotes, rangeKey = 'baritone') {
  const r = VOCAL_RANGES[rangeKey] || VOCAL_RANGES.baritone;
  const minN = Math.min(...midiNotes);
  const maxN = Math.max(...midiNotes);
  const melMid = Math.trunc((minN + maxN) / 2);
  const rngMid = Math.trunc((r.minMidi + r.maxMidi) / 2);
  const shift = Math.max(-12, Math.min(12, rngMid - melMid));
  return { semitoneShift: shift, transposedMidi: midiNotes.map((m) => m + shift), label: r.label };
}

export const MULTI_INSTRUMENT_TUNINGS = [
  { id: 'g6_std', instrument: '6-Str Guitar', name: 'Standard E', midi: [64, 59, 55, 50, 45, 40] },
  { id: 'g6_drop_d', instrument: '6-Str Guitar', name: 'Drop D', midi: [64, 59, 55, 50, 45, 38] },
  { id: 'g6_dadgad', instrument: '6-Str Guitar', name: 'DADGAD', midi: [62, 57, 55, 50, 45, 38] },
  { id: 'g6_open_g', instrument: '6-Str Guitar', name: 'Open G', midi: [62, 59, 55, 50, 43, 38] },
  { id: 'g6_open_d', instrument: '6-Str Guitar', name: 'Open D', midi: [62, 57, 54, 50, 45, 38] },
  { id: 'g6_open_e', instrument: '6-Str Guitar', name: 'Open E', midi: [64, 59, 56, 52, 47, 40] },
  { id: 'g6_open_c', instrument: '6-Str Guitar', name: 'Open C', midi: [64, 60, 55, 48, 43, 36] },
  { id: 'g6_open_a', instrument: '6-Str Guitar', name: 'Open A', midi: [64, 61, 57, 52, 45, 40] },
  { id: 'g6_dbl_drop_d', instrument: '6-Str Guitar', name: 'Double Drop D', midi: [62, 59, 55, 50, 45, 38] },
  { id: 'g6_drop_c', instrument: '6-Str Guitar', name: 'Drop C', midi: [62, 57, 53, 48, 43, 36] },
  { id: 'g6_drop_b', instrument: '6-Str Guitar', name: 'Drop B', midi: [61, 56, 52, 47, 42, 35] },
  { id: 'g6_drop_a', instrument: '6-Str Guitar', name: 'Drop A', midi: [59, 54, 50, 45, 40, 33] },
  { id: 'g6_eb_std', instrument: '6-Str Guitar', name: 'Eb Standard', midi: [63, 58, 54, 49, 44, 39] },
  { id: 'g6_d_std', instrument: '6-Str Guitar', name: 'D Standard', midi: [62, 57, 53, 48, 43, 38] },
  { id: 'g6_cs_std', instrument: '6-Str Guitar', name: 'C# Standard', midi: [61, 56, 52, 47, 42, 37] },
  { id: 'g6_c_std', instrument: '6-Str Guitar', name: 'C Standard', midi: [60, 55, 51, 46, 41, 36] },
  { id: 'g6_nash_hs', instrument: '6-Str Guitar', name: 'Nashville High-Strung', midi: [64, 59, 67, 62, 57, 52] },
  { id: 'g6_p4', instrument: '6-Str Guitar', name: 'All Fourths', midi: [65, 60, 55, 50, 45, 40] },
  { id: 'g6_nst', instrument: '6-Str Guitar', name: 'New Standard', midi: [67, 64, 57, 50, 43, 36] },
  { id: 'g7_std', instrument: '7-Str Guitar', name: '7-Str Standard', midi: [64, 59, 55, 50, 45, 40, 35] },
  { id: 'g7_drop_a', instrument: '7-Str Guitar', name: '7-Str Drop A', midi: [64, 59, 55, 50, 45, 40, 33] },
  { id: 'g7_drop_g', instrument: '7-Str Guitar', name: '7-Str Drop G', midi: [62, 57, 53, 48, 43, 38, 31] },
  { id: 'g8_std', instrument: '8-Str Guitar', name: '8-Str Standard', midi: [64, 59, 55, 50, 45, 40, 35, 30] },
  { id: 'g8_drop_e', instrument: '8-Str Guitar', name: '8-Str Drop E', midi: [64, 59, 55, 50, 45, 40, 35, 28] },
  { id: 'b4_std', instrument: '4-Str Bass', name: 'Bass 4 Standard', midi: [43, 38, 33, 28] },
  { id: 'b4_drop_d', instrument: '4-Str Bass', name: 'Bass 4 Drop D', midi: [43, 38, 33, 26] },
  { id: 'b4_eb', instrument: '4-Str Bass', name: 'Bass 4 Eb', midi: [42, 37, 32, 27] },
  { id: 'b4_d', instrument: '4-Str Bass', name: 'Bass 4 D Standard', midi: [41, 36, 31, 26] },
  { id: 'b5_std', instrument: '5-Str Bass', name: 'Bass 5 Standard', midi: [43, 38, 33, 28, 23] },
  { id: 'b5_tenor', instrument: '5-Str Bass', name: 'Bass 5 Tenor C', midi: [48, 43, 38, 33, 28] },
  { id: 'b5_drop_a', instrument: '5-Str Bass', name: 'Bass 5 Drop A', midi: [43, 38, 33, 28, 21] },
  { id: 'bj5_openg', instrument: '5-Str Banjo', name: 'Banjo 5 Open G', midi: [62, 59, 55, 50, 67] },
  { id: 'bj5_dblc', instrument: '5-Str Banjo', name: 'Banjo 5 Double C', midi: [62, 60, 55, 48, 67] },
  { id: 'bj5_sawmill', instrument: '5-Str Banjo', name: 'Banjo 5 Sawmill', midi: [62, 60, 55, 50, 67] },
  { id: 'md4_std', instrument: 'Mandolin', name: 'Mandolin GDAE', midi: [76, 69, 62, 55] },
  { id: 'bu4_std', instrument: 'Baritone Uke', name: 'Baritone Uke DGBE', midi: [64, 59, 55, 50] },
];

export function mirrorFretColumn(fret, maxFret = 12, isLeftHanded = false) {
  const cleanMax = Math.max(1, maxFret | 0);
  const cleanFret = Math.max(0, Math.min(cleanMax, fret | 0));
  return isLeftHanded ? cleanMax - cleanFret : cleanFret;
}

const REVERSE_CHORD_TEMPLATES = [
  { suffix: '', pcs: [0, 4, 7], prio: 100 },
  { suffix: 'm', pcs: [0, 3, 7], prio: 99 },
  { suffix: 'dim', pcs: [0, 3, 6], prio: 95 },
  { suffix: '7', pcs: [0, 4, 7, 10], prio: 90 },
  { suffix: 'maj7', pcs: [0, 4, 7, 11], prio: 89 },
  { suffix: 'm7', pcs: [0, 3, 7, 10], prio: 88 },
  { suffix: 'm7♭5', pcs: [0, 3, 6, 10], prio: 87 },
];

export function identifyReverseMidiGrip(midiNotes, preferFlats = false) {
  const sorted = [...new Set(midiNotes.map((n) => Math.max(21, Math.min(108, Number(n)))))].sort((a, b) => a - b);
  if (sorted.length < 2) return { symbol: 'Unassigned', bassName: '—', scales: [] };
  const bassPc = ((sorted[0] % 12) + 12) % 12;
  const bassName = noteName(bassPc, preferFlats);
  const pcs = [...new Set(sorted.map((m) => ((m % 12) + 12) % 12))];
  let best = null;
  let bestScore = -1;
  for (const rootPc of pcs) {
    const rel = new Set(pcs.map((p) => ((p - rootPc) + 12) % 12));
    for (const tpl of REVERSE_CHORD_TEMPLATES) {
      if (rel.size === tpl.pcs.length && tpl.pcs.every((x) => rel.has(x))) {
        const isRoot = rootPc === bassPc;
        const score = tpl.prio + (isRoot ? 25 : 0);
        if (score > bestScore) {
          bestScore = score;
          best = `${noteName(rootPc, preferFlats)}${tpl.suffix}${isRoot ? '' : `/${bassName}`}`;
        }
      }
    }
  }
  return {
    symbol: best || `${bassName} cluster`,
    bassName,
    scales: [`${noteName(pcs[0], preferFlats)} Major`, `${bassName} Dorian`],
  };
}

export function transposeFakebookSequence(romans, targetKeyPc, preferFlats = false) {
  const map = { I: [0, ''], Imaj7: [0, 'maj7'], ii7: [2, 'm7'], ii: [2, 'm'], IV: [5, ''], V: [7, ''], V7: [7, '7'], vi: [9, 'm'], vi7: [9, 'm7'] };
  const keyClean = ((Number(targetKeyPc) % 12) + 12) % 12;
  return romans.map((r) => {
    const [off, suffix] = map[r.trim()] || [0, ''];
    return `${noteName((keyClean + off) % 12, preferFlats)}${suffix}`;
  }).join('-');
}

export function dawExportMidiHeader(bpm = 110) {
  const midi = encodeNotesToMidi([36, 48, 52, 55], bpm, 'Phase 2 Step Groove');
  return String.fromCharCode(...midi.slice(0, 4));
}

export const RHYTHM_SOLFEGE_PATTERNS = {
  simple_16: { label: 'Four Sixteenths', takadimi: 'Ta-ka-di-mi', kodaly: 'Ti-ri-ti-ri' },
  even_8: { label: 'Even Eighths', takadimi: 'Ta-di', kodaly: 'Ti-ti' },
  compound_68: { label: 'Compound 6/8', takadimi: 'Ta-ki-da', kodaly: 'Tri-o-la' },
};

export function ghostPulseRatio(audibleBars = 2, mutedGhostBars = 2, beatsPerBar = 4) {
  const total = (audibleBars + mutedGhostBars) * beatsPerBar;
  const muted = mutedGhostBars * beatsPerBar;
  return `${muted}/${total}`;
}

const FIFTH_ORDER = [0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5];

export function computeKeysLockModulation(sourceKeyPc = 0, targetKeyPc = 7) {
  const src = ((Number(sourceKeyPc) % 12) + 12) % 12;
  const dst = ((Number(targetKeyPc) % 12) + 12) % 12;
  const diffRaw = ((FIFTH_ORDER.indexOf(dst) - FIFTH_ORDER.indexOf(src)) + 12) % 12;
  const steps = diffRaw > 6 ? diffRaw - 12 : diffRaw;
  const pivotCode = steps === 0 ? 'I=I' : steps === 1 ? 'vi->ii' : steps === -1 ? 'ii->vi' : steps === 2 ? 'V->IV' : steps === -2 ? 'IV->V' : 'PLR';
  return {
    sourceName: `${noteName(src)} Major`,
    targetName: `${noteName(dst)} Major`,
    fifthSteps: steps,
    pivotCode,
  };
}

export function computePhase2ParityVector() {
  return [
    resolveNnsToken('6-', 7),
    resolveNnsToken('1/3', 7),
    String(transposeMelodyToVocalRange([60, 64, 68], 'baritone').semitoneShift),
    String(MULTI_INSTRUMENT_TUNINGS.length),
    String(mirrorFretColumn(5, 12, true)),
    identifyReverseMidiGrip([57, 60, 65]).symbol,
    transposeFakebookSequence(['ii7', 'V7', 'Imaj7'], 7),
    dawExportMidiHeader(110),
    RHYTHM_SOLFEGE_PATTERNS.simple_16.takadimi,
    RHYTHM_SOLFEGE_PATTERNS.simple_16.kodaly,
    ghostPulseRatio(2, 2, 4),
    computeKeysLockModulation(0, 7).pivotCode,
  ].join('|');
}
