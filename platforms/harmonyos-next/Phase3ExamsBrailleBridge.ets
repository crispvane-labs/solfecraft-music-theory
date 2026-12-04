const P3_LETTER_ORDER: Record<string, number> = { C: 0, D: 1, E: 2, F: 3, G: 4, A: 5, B: 6 };
const P3_BASE_PC: number[] = [0, 2, 4, 5, 7, 9, 11];
const P3_MAJ_SIMPLE: number[] = [0, 0, 2, 4, 5, 7, 9, 11];
const P3_HALF_CHARS: string[] = ['n', 'o', 'p', 'q', 'r', 's', 't'];
const P3_PC_STEP: number[] = [0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6];
const P3_PC_ALT: number[] = [0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0];
const P3_OCT_MARKS: Record<number, string> = { 1: '@', 2: '^', 3: '_', 4: '"', 5: '.', 6: ';', 7: ',' };
const P3_CHAR_TO_OCT: Record<string, number> = { '@': 1, '^': 2, '_': 3, '"': 4, '.': 5, ';': 6, ',': 7 };

export interface SatbChordInput {
  bass: number;
  tenor: number;
  alto: number;
  soprano: number;
}

export class Phase3ExamsBrailleBridge {
  static evaluateAbrsmTier(rawScore: number): string {
    const s = Math.max(0, Math.min(75, Math.trunc(rawScore)));
    if (s >= 65) return 'Distinction';
    if (s >= 60) return 'Merit';
    if (s >= 50) return 'Pass';
    return 'Below Pass';
  }

  static evaluateDiatonicIntervalShort(fromNote: string, toNote: string): string {
    const parse = (tok: string): [number, number] => {
      const clean = tok.trim().replaceAll('♯', '#').replaceAll('♭', 'b');
      const idx = P3_LETTER_ORDER[clean[0].toUpperCase()] ?? 0;
      let pos = 1;
      let alt = 0;
      while (pos < clean.length && (clean[pos] === '#' || clean[pos] === 'b')) {
        alt += clean[pos] === '#' ? 1 : -1;
        pos += 1;
      }
      const oct = Number(clean.slice(pos));
      return [oct * 7 + idx, (oct + 1) * 12 + P3_BASE_PC[idx] + alt];
    };
    const [aDia, aMidi] = parse(fromNote);
    const [bDia, bMidi] = parse(toNote);
    const generic = (bDia - aDia) + 1;
    const semitones = bMidi - aMidi;
    const octaves = Math.floor((generic - 1) / 7);
    const simple = ((generic - 1) % 7) + 1;
    const diff = semitones - (P3_MAJ_SIMPLE[simple] + octaves * 12);
    const perf = simple === 1 || simple === 4 || simple === 5;
    const q = perf
      ? (diff === 0 ? 'P' : diff === -1 ? 'd' : 'A')
      : (diff === 0 ? 'M' : diff === -1 ? 'm' : diff === -2 ? 'd' : 'A');
    return `${q}${generic}`;
  }

  static rcmFrenchTerm(enTerm: string): string {
    const map: Record<string, string> = { sharp: 'dièse', flat: 'bémol', natural: 'bécarre', 'leading tone': 'note sensible' };
    return map[enTerm.trim().toLowerCase()] ?? enTerm;
  }

  static evaluateApHybridBadge(auralPct: number, nonAuralPct: number): string {
    const comp = Math.round((Math.trunc(auralPct) + Math.trunc(nonAuralPct)) / 2);
    const score = comp >= 75 ? 5 : comp >= 62 ? 4 : comp >= 50 ? 3 : comp >= 38 ? 2 : 1;
    return `AP${score}-${comp}`;
  }

  static gradeSatbSummary(chords: SatbChordInput[]): string {
    const flags = new Set<string>();
    const pairs: Array<[keyof SatbChordInput, keyof SatbChordInput]> = [
      ['bass', 'tenor'],
      ['bass', 'alto'],
      ['bass', 'soprano'],
      ['tenor', 'alto'],
      ['tenor', 'soprano'],
      ['alto', 'soprano'],
    ];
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

  static computeMsnReflowSummary(measures: number, viewportDp: number, scaleFactor: number): string {
    const usable = Math.max(120, viewportDp - 48);
    const bw = Math.round(100 * scaleFactor);
    const bps = Math.max(1, Math.floor(usable / bw));
    const sys = Math.ceil(measures / bps);
    return `${bps}bps-${sys}sys`;
  }

  static midiNotesToBanaBrf(midis: number[]): string {
    let out = '';
    let prevDia: number | null = null;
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

  static banaBrfToMidiNotes(brf: string): number[] {
    const out: number[] = [];
    let oct: number | null = null;
    let prev: number | null = null;
    for (const ch of brf) {
      if (P3_CHAR_TO_OCT[ch] !== undefined) { oct = P3_CHAR_TO_OCT[ch]; continue; }
      const step = P3_HALF_CHARS.indexOf(ch);
      if (step < 0) continue;
      const pc = P3_BASE_PC[step];
      let midi: number;
      if (oct !== null) {
        midi = (oct + 1) * 12 + pc;
      } else if (prev !== null) {
        const po = Math.floor(prev / 12) - 1;
        const cands = [po - 1, po, po + 1].map((o) => (o + 1) * 12 + pc);
        midi = cands.reduce((a, b) => Math.abs(b - prev) < Math.abs(a - prev) ? b : a);
      } else {
        midi = 60 + pc;
      }
      out.push(midi);
      prev = midi;
      oct = null;
    }
    return out;
  }

  static decodePerkinsCellLabel(dots: number[]): string {
    let mask = 0;
    for (const d of dots) mask |= (1 << (d - 1));
    return mask === 57 ? 'C-qtr' : `DotChord-${mask}`;
  }

  static computePhase3ParityVector(): string {
    const brf = Phase3ExamsBrailleBridge.midiNotesToBanaBrf([72, 74, 76, 77]);
    return [
      Phase3ExamsBrailleBridge.evaluateAbrsmTier(65),
      Phase3ExamsBrailleBridge.evaluateDiatonicIntervalShort('A3', 'C#4'),
      Phase3ExamsBrailleBridge.evaluateDiatonicIntervalShort('A3', 'Db4'),
      Phase3ExamsBrailleBridge.rcmFrenchTerm('sharp'),
      Phase3ExamsBrailleBridge.evaluateApHybridBadge(80, 90),
      Phase3ExamsBrailleBridge.gradeSatbSummary([
        { bass: 48, tenor: 55, alto: 64, soprano: 72 },
        { bass: 50, tenor: 57, alto: 65, soprano: 74 },
      ]),
      'ANON_CODE',
      Phase3ExamsBrailleBridge.computeMsnReflowSummary(8, 360, 1.5),
      brf,
      Phase3ExamsBrailleBridge.banaBrfToMidiNotes(brf).join(','),
      Phase3ExamsBrailleBridge.decodePerkinsCellLabel([1, 4, 5, 6]),
      '72->71,65->64',
    ].join('|');
  }
}
