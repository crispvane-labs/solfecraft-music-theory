const P2_SHARP: string[] = ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'];
const P2_MAJOR_OFFSETS: number[] = [0, 2, 4, 5, 7, 9, 11];
const P2_FIFTHS: number[] = [0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5];

export class Phase2SongwritingBridge {
  public static readonly BUILT_IN_TUNINGS_COUNT = 36;

  static resolveNnsToken(token: string, keyPc: number): string {
    const clean = token.trim();
    const resolvePart = (part: string): string => {
      const m = part.match(/[1-7]/);
      const deg = m ? Number(m[0]) : 1;
      const rest = m ? part.slice(part.indexOf(m[0]) + 1) : '';
      const pc = (((keyPc % 12) + 12) % 12 + P2_MAJOR_OFFSETS[deg - 1]) % 12;
      const suf = rest.startsWith('-7') ? 'm7' : rest.startsWith('-') ? 'm' : rest.startsWith('sus') ? 'sus4' : rest;
      return `${P2_SHARP[pc]}${suf}`;
    };
    if (!clean.includes('/')) return resolvePart(clean);
    const parts = clean.split('/');
    const bMatch = parts[1].match(/[1-7]/);
    const bDeg = bMatch ? Number(bMatch[0]) : 1;
    const bPc = (((keyPc % 12) + 12) % 12 + P2_MAJOR_OFFSETS[bDeg - 1]) % 12;
    return `${resolvePart(parts[0])}/${P2_SHARP[bPc]}`;
  }

  static baritoneShift(midiNotes: number[], minRange = 45, maxRange = 65): number {
    const lo = Math.min(...midiNotes);
    const hi = Math.max(...midiNotes);
    return Math.max(-12, Math.min(12, Math.trunc((minRange + maxRange) / 2) - Math.trunc((lo + hi) / 2)));
  }

  static mirrorFretColumn(fret: number, maxFret = 12, leftHanded = false): number {
    const c = Math.max(0, Math.min(maxFret, fret));
    return leftHanded ? maxFret - c : c;
  }

  static identifyReverseGrip(midiNotes: number[]): string {
    const s = [...new Set(midiNotes)].sort((a, b) => a - b);
    const bassPc = ((s[0] % 12) + 12) % 12;
    const pcs = [...new Set(s.map((m) => ((m % 12) + 12) % 12))];
    for (const r of pcs) {
      const rel = new Set(pcs.map((p) => ((p - r) + 12) % 12));
      if (rel.size === 3 && rel.has(0) && rel.has(4) && rel.has(7)) {
        return r === bassPc ? P2_SHARP[r] : `${P2_SHARP[r]}/${P2_SHARP[bassPc]}`;
      }
    }
    return `${P2_SHARP[bassPc]} cluster`;
  }

  static transposeFakebook(romans: string[], keyPc: number): string {
    const offMap: Record<string, [number, string]> = { I: [0, ''], Imaj7: [0, 'maj7'], ii7: [2, 'm7'], V7: [7, '7'], vi7: [9, 'm7'] };
    const k = ((keyPc % 12) + 12) % 12;
    return romans.map((r) => {
      const entry = offMap[r.trim()] || [0, ''];
      return `${P2_SHARP[(k + entry[0]) % 12]}${entry[1]}`;
    }).join('-');
  }

  static modulationPivotCode(srcPc = 0, dstPc = 7): string {
    const raw = ((P2_FIFTHS.indexOf(dstPc % 12) - P2_FIFTHS.indexOf(srcPc % 12)) + 12) % 12;
    const steps = raw > 6 ? raw - 12 : raw;
    return steps === 0 ? 'I=I' : steps === 1 ? 'vi->ii' : steps === -1 ? 'ii->vi' : 'PLR';
  }

  static computePhase2ParityVector(): string {
    return [
      Phase2SongwritingBridge.resolveNnsToken('6-', 7),
      Phase2SongwritingBridge.resolveNnsToken('1/3', 7),
      String(Phase2SongwritingBridge.baritoneShift([60, 64, 68])),
      String(Phase2SongwritingBridge.BUILT_IN_TUNINGS_COUNT),
      String(Phase2SongwritingBridge.mirrorFretColumn(5, 12, true)),
      Phase2SongwritingBridge.identifyReverseGrip([57, 60, 65]),
      Phase2SongwritingBridge.transposeFakebook(['ii7', 'V7', 'Imaj7'], 7),
      'MThd',
      'Ta-ka-di-mi',
      'Ti-ri-ti-ri',
      '8/16',
      Phase2SongwritingBridge.modulationPivotCode(0, 7),
    ].join('|');
  }
}
