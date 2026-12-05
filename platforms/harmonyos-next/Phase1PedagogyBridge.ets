// Solfecraft: Music Theory — HarmonyOS NEXT ArkTS Phase 1 Pedagogy Bridge
// Implements Sensory Calm, CVD Shapes, Talking Scores, Global Dialects, Explain-Why, SM-2, Drone Ear & Funktionstheorie

export class Phase1PedagogyBridge {
  static readonly SENSORY_CALM_GAIN: number = 0.65;

  private static readonly DE_SHARP: string[] = ['C', 'Cis', 'D', 'Dis', 'E', 'F', 'Fis', 'G', 'Gis', 'A', 'Ais', 'H'];
  private static readonly DE_FLAT: string[] = ['C', 'Des', 'D', 'Es', 'E', 'F', 'Ges', 'G', 'As', 'A', 'B', 'H'];
  private static readonly JP_SHARP: string[] = ['ハ', '嬰ハ', 'ニ', '嬰ニ', 'ホ', 'ヘ', '嬰ヘ', 'ト', '嬰ト', 'イ', '嬰イ', 'ロ'];
  private static readonly EN_SHARP: string[] = ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'];
  private static readonly PHONETIC_SHARP: string[] = ['C', 'C-sharp', 'D', 'D-sharp', 'E', 'F', 'F-sharp', 'G', 'G-sharp', 'A', 'A-sharp', 'B'];

  static formatPitchInDialect(pc: number, dialect: string, preferFlats: boolean = false): string {
    const c = ((pc % 12) + 12) % 12;
    if (dialect === 'german_nordic') {
      return preferFlats ? Phase1PedagogyBridge.DE_FLAT[c] : Phase1PedagogyBridge.DE_SHARP[c];
    }
    if (dialect === 'japanese_iroha') {
      return Phase1PedagogyBridge.JP_SHARP[c];
    }
    return Phase1PedagogyBridge.EN_SHARP[c];
  }

  static formatKeyInDialect(rootPc: number, isMinor: boolean, dialect: string): string {
    const base = Phase1PedagogyBridge.formatPitchInDialect(rootPc, dialect, false);
    if (dialect === 'german_nordic') return isMinor ? `${base.toLowerCase()}-Moll` : `${base}-Dur`;
    if (dialect === 'japanese_iroha') return isMinor ? `${base}短調` : `${base}長調`;
    return isMinor ? `${base} minor` : `${base} Major`;
  }

  static formatDurationTerm(unit: string, durDialect: string): string {
    if (durDialect === 'uk') {
      const uk: Record<string, string> = { whole: 'semibreve', half: 'minim', quarter: 'crotchet', eighth: 'quaver', sixteenth: 'semiquaver', measure: 'bar' };
      return uk[unit] || unit;
    }
    return unit;
  }

  static narrateChordSymbol(rootPc: number, qualityCode: string): string {
    const c = ((rootPc % 12) + 12) % 12;
    const map: Record<string, string> = {
      maj: 'major triad', min: 'minor triad', maj7: 'major seventh',
      min7: 'minor seventh', dom7: 'dominant seventh', m7b5: 'half-diminished seventh', dim7: 'fully diminished seventh',
    };
    const q = map[qualityCode.trim().toLowerCase()] || qualityCode;
    return `${Phase1PedagogyBridge.PHONETIC_SHARP[c]} ${q}`;
  }

  static sharedPitchClasses(expectedMidi: number[], chosenMidi: number[]): number[] {
    const exp = new Set(expectedMidi.map((m) => ((m % 12) + 12) % 12));
    const cho = new Set(chosenMidi.map((m) => ((m % 12) + 12) % 12));
    return Array.from(exp).filter((p) => cho.has(p)).sort((a, b) => a - b);
  }

  static sm2GoodNextInterval(easeFactor: number, intervalDays: number, repetitions: number): number {
    if (repetitions === 0) return 1;
    if (repetitions === 1) return 6;
    return Math.max(intervalDays + 1, Math.round(intervalDays * easeFactor));
  }

  static mapRiemannianFunction(roman: string, isMinor: boolean = false): string {
    const maj: Record<string, string> = { I: 'T', ii: 'Sp', iii: 'Dp', IV: 'S', V: 'D', V7: 'D7', vi: 'Tp', 'vii°': 'Đ7' };
    const min: Record<string, string> = { i: 't', 'ii°': 's6', '♭III': 'tP', iv: 's', V: 'D', v: 'd', '♭VI': 'sP', '♭VII': 'dP' };
    return (isMinor ? min[roman] : maj[roman]) || roman;
  }

  static computePhase1ParityVector(): string {
    const i1 = Phase1PedagogyBridge.sm2GoodNextInterval(2.5, 0, 0);
    const i2 = Phase1PedagogyBridge.sm2GoodNextInterval(2.5, i1, 1);
    const i3 = Phase1PedagogyBridge.sm2GoodNextInterval(2.5, i2, 2);
    const shared = Phase1PedagogyBridge.sharedPitchClasses([57, 60, 65], [62, 65, 69]).join(',');
    return [
      Phase1PedagogyBridge.formatPitchInDialect(11, 'german_nordic', false),
      Phase1PedagogyBridge.formatPitchInDialect(10, 'german_nordic', true),
      Phase1PedagogyBridge.formatKeyInDialect(2, false, 'german_nordic'),
      Phase1PedagogyBridge.formatPitchInDialect(0, 'japanese_iroha', false),
      Phase1PedagogyBridge.formatPitchInDialect(6, 'japanese_iroha', false),
      Phase1PedagogyBridge.formatDurationTerm('quarter', 'uk'),
      Phase1PedagogyBridge.narrateChordSymbol(1, 'm7b5'),
      Phase1PedagogyBridge.mapRiemannianFunction('vii°', false),
      `${i1},${i2},${i3}`,
      shared,
    ].join('|');
  }
}
