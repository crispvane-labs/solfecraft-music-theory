const P4_PC_JIANPU: string[] = ['1', '#1', '2', 'b3', '3', '4', '#4', '5', '#5', '6', 'b7', '7'];
const P4_BHATKHANDE: string[] = ['S', 'r', 'R', 'g', 'G', 'm', 'M', 'P', 'd', 'D', 'n', 'N'];
const P4_RG: number[][] = [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]];
const P4_DN: number[][] = [[8, 9], [8, 10], [8, 11], [9, 10], [9, 11], [10, 11]];
const P4_EASTERN: string[] = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];

export class Phase4GlobalMusicologyBridge {
  static midiToJianpu(midis: number[], keyRootPc = 0): string {
    const base = 60 + (((keyRootPc % 12) + 12) % 12);
    return midis.slice(0, 32).map((raw) => {
      const diff = Math.trunc(raw) - base;
      const pc = ((diff % 12) + 12) % 12;
      const oct = Math.floor(diff / 12);
      const sfx = oct > 0 ? "'".repeat(Math.min(2, oct)) : oct < 0 ? ','.repeat(Math.min(2, -oct)) : '';
      return `${P4_PC_JIANPU[pc]}${sfx}`;
    }).join(' ');
  }

  static formatBhatkhandeSwaras(semitones: number[]): string {
    return semitones.map((s) => P4_BHATKHANDE[((s % 12) + 12) % 12]).join(' ');
  }

  static melakartaSummary(num = 15): string {
    const m = Math.max(1, Math.min(72, Math.trunc(num)));
    const idx0 = m - 1;
    const ma = idx0 < 36 ? 5 : 6;
    const sub = idx0 % 36;
    const [r, g] = P4_RG[Math.floor(sub / 6)];
    const [d, n] = P4_DN[sub % 6];
    return `72M-M${m}-${[0, r, g, ma, 7, d, n].join(',')}`;
  }

  static turkish53EdoCode(komas = 17): string {
    return `53EDO-${komas}k-${Math.round((komas * 1200.0) / 53.0)}c`;
  }

  static formatEasternArabicDigits(raw: string): string {
    return String(raw ?? '').replace(/[0-9]/g, (d) => P4_EASTERN[Number(d)]);
  }

  static computePhase4ParityVector(): string {
    return [
      Phase4GlobalMusicologyBridge.midiToJianpu([60, 62, 64, 65, 67, 72], 0),
      'beams-above',
      Phase4GlobalMusicologyBridge.formatBhatkhandeSwaras([0, 1, 4, 5, 7, 8, 11]),
      '10',
      'Sa-Ma(4:3)',
      '16m-Sam1',
      Phase4GlobalMusicologyBridge.melakartaSummary(15),
      Phase4GlobalMusicologyBridge.turkish53EdoCode(17),
      '7D-Shur-150c-SCL',
      'InSen-0,1,5,7,10-ハ',
      'ar:RTL/Music:LTR',
      Phase4GlobalMusicologyBridge.formatEasternArabicDigits('123'),
    ].join('|');
  }
}
