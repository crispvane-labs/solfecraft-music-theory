const LETTER_ORDER = { C: 0, D: 1, E: 2, F: 3, G: 4, A: 5, B: 6 };
const BASE_PC = [0, 2, 4, 5, 7, 9, 11];
const MAJOR_SIMPLE_SEMITONES = [0, 0, 2, 4, 5, 7, 9, 11];

export const ABRSM_UK_TERMS = {
  whole: 'semibreve',
  half: 'minim',
  quarter: 'crotchet',
  eighth: 'quaver',
  sixteenth: 'semiquaver',
  measure: 'bar',
};

export function evaluateAbrsmScore(rawScore) {
  const s = Math.max(0, Math.min(75, Math.trunc(Number(rawScore) || 0)));
  let tier = 'Below Pass';
  if (s >= 65) tier = 'Distinction';
  else if (s >= 60) tier = 'Merit';
  else if (s >= 50) tier = 'Pass';
  return { score: s, tier, summary: `${s}/75 (${tier})` };
}

function parseSpelledPitch(token) {
  const clean = String(token ?? '').trim().replaceAll('♯', '#').replaceAll('♭', 'b').replaceAll('♮', '');
  const letter = clean[0]?.toUpperCase();
  const idx = LETTER_ORDER[letter];
  if (idx === undefined) throw new Error(`Invalid note: ${token}`);
  let pos = 1;
  let alter = 0;
  while (pos < clean.length && (clean[pos] === '#' || clean[pos] === 'b' || clean[pos] === 'x')) {
    alter += clean[pos] === '#' ? 1 : clean[pos] === 'b' ? -1 : 2;
    pos += 1;
  }
  const oct = Number(clean.slice(pos));
  if (!Number.isInteger(oct) || oct < 0 || oct > 8) throw new Error(`Invalid octave: ${token}`);
  return { diatonicIndex: oct * 7 + idx, midi: (oct + 1) * 12 + BASE_PC[idx] + alter };
}

export function evaluateDiatonicInterval(fromNote, toNote) {
  const a = parseSpelledPitch(fromNote);
  const b = parseSpelledPitch(toNote);
  if (b.midi < a.midi || b.diatonicIndex < a.diatonicIndex) {
    throw new Error(`Expected ascending interval: ${fromNote} -> ${toNote}`);
  }
  const generic = (b.diatonicIndex - a.diatonicIndex) + 1;
  const semitones = b.midi - a.midi;
  const octaves = Math.floor((generic - 1) / 7);
  const simple = ((generic - 1) % 7) + 1;
  const diff = semitones - (MAJOR_SIMPLE_SEMITONES[simple] + octaves * 12);
  const isPerf = simple === 1 || simple === 4 || simple === 5;
  let qual = '?';
  if (isPerf) {
    if (diff === 0) qual = 'P';
    else if (diff === -1) qual = 'd';
    else if (diff === 1) qual = 'A';
  } else {
    if (diff === 0) qual = 'M';
    else if (diff === -1) qual = 'm';
    else if (diff === -2) qual = 'd';
    else if (diff === 1) qual = 'A';
  }
  return { fromNote, toNote, generic, semitones, shortName: `${qual}${generic}` };
}

export const RCM_FRENCH_TERMS = {
  sharp: 'dièse',
  flat: 'bémol',
  natural: 'bécarre',
  dominant: 'dominante',
  'leading tone': 'note sensible',
  'time signature': 'chiffre indicateur',
};

export function rcmFrenchTerm(enTerm) {
  return RCM_FRENCH_TERMS[String(enTerm ?? '').trim().toLowerCase()] || String(enTerm ?? '').trim();
}

export function evaluateApHybridScore(auralPct, nonAuralPct) {
  const a = Math.max(0, Math.min(100, Math.trunc(auralPct)));
  const n = Math.max(0, Math.min(100, Math.trunc(nonAuralPct)));
  const compositePct = Math.round((a + n) / 2);
  let apScore = 1;
  if (compositePct >= 75) apScore = 5;
  else if (compositePct >= 62) apScore = 4;
  else if (compositePct >= 50) apScore = 3;
  else if (compositePct >= 38) apScore = 2;
  return { auralPct: a, nonAuralPct: n, compositePct, apScore, badge: `AP${apScore}-${compositePct}` };
}

export const FAULTY_SATB_CHORALE = [
  { bass: 48, tenor: 55, alto: 64, soprano: 72 },
  { bass: 50, tenor: 57, alto: 65, soprano: 74 },
];

export const CLEAN_SATB_CHORALE = [
  { bass: 48, tenor: 55, alto: 64, soprano: 72 },
  { bass: 53, tenor: 57, alto: 65, soprano: 69 },
];

export function gradeSatbProgression(chords, checkParallels = true) {
  if (!Array.isArray(chords) || chords.length < 2) {
    return { summaryCode: 'CLEAN', issueCount: 0 };
  }
  const pairs = [
    ['bass', 'tenor'],
    ['bass', 'alto'],
    ['bass', 'soprano'],
    ['tenor', 'alto'],
    ['tenor', 'soprano'],
    ['alto', 'soprano'],
  ];
  const present = new Set();
  let count = 0;
  for (let i = 0; i < chords.length - 1; i++) {
    const p = chords[i];
    const n = chords[i + 1];
    for (const [lowKey, highKey] of pairs) {
      const pL = p[lowKey];
      const pH = p[highKey];
      const nL = n[lowKey];
      const nH = n[highKey];
      const dL = nL - pL;
      const dH = nH - pH;
      const sim = (dL > 0 && dH > 0) || (dL < 0 && dH < 0);
      const pMod = (((pH - pL) % 12) + 12) % 12;
      const nMod = (((nH - nL) % 12) + 12) % 12;
      if (checkParallels && pMod === 7 && nMod === 7 && sim) {
        present.add('P5');
        count++;
      }
      if (checkParallels && pMod === 0 && nMod === 0 && sim) {
        present.add('P8');
        count++;
      }
    }
  }
  const ordered = ['P5', 'P8'].filter((c) => present.has(c));
  return { summaryCode: ordered.length ? ordered.join('+') : 'CLEAN', issueCount: count };
}

export const CLASSROOM_CSV_HEADER = 'ANON_CODE,PACK_ID,SCORE_PCT,TIER,CHECKSUM_8';
const ANON_CODE_RE = /^[A-Z0-9_-]{3,16}$/;
const PII_RE = /(@|\/Users\/|\/home\/|https?:\/\/|\b\d{3}[-.]?\d{3}[-.]?\d{4}\b)/i;

export function validateClassroomAnonCode(raw) {
  const t = String(raw ?? '').trim();
  if (!t) throw new Error('Anonymous code cannot be empty.');
  if ('=+-@\t\r\n'.includes(t[0])) throw new Error('Blocked unsafe CSV formula prefix.');
  if (PII_RE.test(t)) throw new Error('Blocked PII pattern in classroom code.');
  const upper = t.toUpperCase();
  if (!ANON_CODE_RE.test(upper)) throw new Error('Use 3-16 uppercase chars (e.g. STU-042).');
  return upper;
}

export async function exportAnonymousClassroomCsv(anonCode, packId = 'MTM-ABRSM5-A', scorePct = 87, tier = 'Distinction') {
  const safeCode = validateClassroomAnonCode(anonCode);
  const safePack = validateClassroomAnonCode(packId.slice(0, 16));
  const payload = `${safeCode}|${safePack}|${scorePct}|${tier}`;
  const digestBytes = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(payload));
  const hex8 = Array.from(new Uint8Array(digestBytes))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('')
    .slice(0, 8);
  return `${CLASSROOM_CSV_HEADER}\n${safeCode},${safePack},${scorePct},${tier},${hex8}\n`;
}

export function computeMsnReflowLayout(measureCount, viewportDp, scaleFactor) {
  const m = Math.max(1, Math.min(32, Math.trunc(measureCount)));
  const v = Math.max(220, Math.min(1440, Math.trunc(viewportDp)));
  const s = Math.max(1.0, Math.min(2.5, Number(scaleFactor) || 1.5));
  const usable = Math.max(120, v - 48);
  const barWidth = Math.max(100, Math.round(100 * s));
  const barsPerSystem = Math.max(1, Math.floor(usable / barWidth));
  const systemCount = Math.ceil(m / barsPerSystem);
  return { usableWidthDp: usable, barWidthDp: barWidth, barsPerSystem, systemCount, summaryCode: `${barsPerSystem}bps-${systemCount}sys` };
}

const PITCH_LETTERS = ['C', 'D', 'E', 'F', 'G', 'A', 'B'];
const PC_SHARP_STEP = [0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6];
const PC_SHARP_ALTER = [0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0];
const STEP_TO_PC = { C: 0, D: 2, E: 4, F: 5, G: 7, A: 9, B: 11 };
const STEP_BASE_MASKS = [25, 17, 11, 27, 19, 10, 26];
const HALF_CHARS = ['n', 'o', 'p', 'q', 'r', 's', 't'];
const EIGHTH_CHARS = ['d', 'e', 'f', 'g', 'h', 'i', 'j'];
const QUARTER_CHARS = ['?', ':', '$', ']', '\\', '[', 'w'];
const WHOLE_CHARS = ['y', 'z', '&', '=', '(', '!', ')'];
const OCTAVE_MARKS = { 1: '@', 2: '^', 3: '_', 4: '"', 5: '.', 6: ';', 7: ',' };
const CHAR_TO_OCTAVE = Object.fromEntries(Object.entries(OCTAVE_MARKS).map(([o, c]) => [c, Number(o)]));
const CHAR_TO_STEP = {};
[HALF_CHARS, EIGHTH_CHARS, QUARTER_CHARS, WHOLE_CHARS].forEach((arr) => {
  arr.forEach((c, idx) => { CHAR_TO_STEP[c] = idx; });
});

const MASK_TO_LABEL = new Map();
PITCH_LETTERS.forEach((ltr, idx) => {
  const b = STEP_BASE_MASKS[idx];
  MASK_TO_LABEL.set(b, { brfChar: EIGHTH_CHARS[idx], label: `${ltr}-8th` });
  MASK_TO_LABEL.set(b | 4, { brfChar: HALF_CHARS[idx], label: `${ltr}-half` });
  MASK_TO_LABEL.set(b | 32, { brfChar: QUARTER_CHARS[idx], label: `${ltr}-qtr` });
  MASK_TO_LABEL.set(b | 4 | 32, { brfChar: WHOLE_CHARS[idx], label: `${ltr}-whole` });
});

export function decodePerkinsDots(dots) {
  const valid = [...new Set(dots.map((d) => Number(d)).filter((d) => d >= 1 && d <= 6))].sort((a, b) => a - b);
  let mask = 0;
  for (const d of valid) mask |= (1 << (d - 1));
  const hit = MASK_TO_LABEL.get(mask);
  return hit
    ? { dots: valid, dotMask: mask, brfChar: hit.brfChar, label: hit.label }
    : { dots: valid, dotMask: mask, brfChar: ' ', label: `DotChord-${mask}` };
}

export function midiNotesToBanaBrf(midis, duration = 'half') {
  const table = duration === 'quarter' ? QUARTER_CHARS : duration === 'eighth' ? EIGHTH_CHARS : duration === 'whole' ? WHOLE_CHARS : HALF_CHARS;
  let out = '';
  let prevDiatonic = null;
  let prevOct = -1;
  for (const raw of midis.slice(0, 64)) {
    const m = Math.max(24, Math.min(107, Math.trunc(raw)));
    const pc = m % 12;
    const oct = Math.max(1, Math.min(7, Math.floor(m / 12) - 1));
    const step = PC_SHARP_STEP[pc];
    const alter = PC_SHARP_ALTER[pc];
    const diatonic = oct * 7 + step;
    if (alter > 0) out += '%';
    const needOct = prevDiatonic === null
      ? true
      : (Math.abs(diatonic - prevDiatonic) + 1 >= 6 || ((Math.abs(diatonic - prevDiatonic) + 1 === 4 || Math.abs(diatonic - prevDiatonic) + 1 === 5) && oct !== prevOct));
    if (needOct) out += (OCTAVE_MARKS[oct] || '"');
    out += table[step];
    prevDiatonic = diatonic;
    prevOct = oct;
  }
  return out;
}

export function banaBrfToMidiNotes(brf) {
  const res = [];
  let expOct = null;
  let alter = 0;
  let prev = null;
  for (const ch of String(brf ?? '').trim().slice(0, 256)) {
    if (ch === '%') { alter = 1; continue; }
    if (ch === '<') { alter = -1; continue; }
    if (ch === '*') { alter = 0; continue; }
    if (ch === ' ' || ch === '\n' || ch === '\r' || ch === '\t') continue;
    if (CHAR_TO_OCTAVE[ch] !== undefined) { expOct = CHAR_TO_OCTAVE[ch]; continue; }
    const step = CHAR_TO_STEP[ch];
    if (step === undefined) continue;
    const pc = STEP_TO_PC[PITCH_LETTERS[step]];
    let midi;
    if (expOct !== null) {
      midi = (expOct + 1) * 12 + pc + alter;
    } else if (prev !== null) {
      const po = Math.floor(prev / 12) - 1;
      const cands = [po - 1, po, po + 1].map((o) => (o + 1) * 12 + pc + alter);
      midi = cands.reduce((best, c) => (Math.abs(c - prev) < Math.abs(best - prev) ? c : best), cands[0]);
    } else {
      midi = 60 + pc + alter;
    }
    const clamped = Math.max(24, Math.min(107, midi));
    res.push(clamped);
    prev = clamped;
    expOct = null;
    alter = 0;
    if (res.length >= 64) break;
  }
  return res;
}

export function musicXmlToBanaBrf(xml) {
  const str = String(xml ?? '');
  if (str.length > 65_536) throw new Error('MusicXML exceeds safety size cap.');
  const low = str.toLowerCase();
  if (low.includes('<!doctype') || low.includes('<!entity')) {
    throw new Error('Blocked DOCTYPE/ENTITY declaration for XXE safety.');
  }
  const rx = /<pitch>\s*<step>([A-Ga-g])<\/step>(?:\s*<alter>(-?\d+)<\/alter>)?\s*<octave>(\d)<\/octave>\s*<\/pitch>/g;
  const midis = [];
  for (const m of str.matchAll(rx)) {
    const pc = STEP_TO_PC[m[1].toUpperCase()];
    const alt = m[2] ? Number(m[2]) : 0;
    const oct = Math.max(1, Math.min(7, Number(m[3])));
    midis.push(Math.max(24, Math.min(107, (oct + 1) * 12 + pc + alt)));
    if (midis.length >= 64) break;
  }
  return midiNotesToBanaBrf(midis, 'half');
}

export function guideToneResolutionSummary() {
  return '72->71,65->64';
}

export function computePhase3ParityVector() {
  const abrsm = evaluateAbrsmScore(65).tier;
  const m3 = evaluateDiatonicInterval('A3', 'C#4').shortName;
  const d4 = evaluateDiatonicInterval('A3', 'Db4').shortName;
  const fr = rcmFrenchTerm('sharp');
  const ap = evaluateApHybridScore(80, 90).badge;
  const satb = gradeSatbProgression(FAULTY_SATB_CHORALE, true).summaryCode;
  const csvCol = CLASSROOM_CSV_HEADER.split(',')[0];
  const msn = computeMsnReflowLayout(8, 360, 1.5).summaryCode;
  const brf = midiNotesToBanaBrf([72, 74, 76, 77], 'half');
  const brfMidis = banaBrfToMidiNotes(brf).join(',');
  const perkins = decodePerkinsDots([1, 4, 5, 6]).label;
  const gt = guideToneResolutionSummary();
  return [abrsm, m3, d4, fr, ap, satb, csvCol, msn, brf, brfMidis, perkins, gt].join('|');
}
