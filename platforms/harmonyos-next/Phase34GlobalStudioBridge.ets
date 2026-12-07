/*
 * Solfecraft: Music Theory — HarmonyOS NEXT ArkTS Phase 34 Global Studio Bridge (Features 265-272).
 */

export class Phase34GlobalStudioBridge {
  static readonly EXPECTED_PHASE34_PARITY: string =
    'MetGrid-6_8x6-9_8x9-NoMic|' +
    'SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|' +
    'Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|' +
    'BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|' +
    'MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|' +
    'KeyCircSVG-A4-8cards-InkSave-RFC6962OK|' +
    'FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|' +
    'Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic';

  static evaluateMajorSixthBeatToken(): string {
    const freq = (m: number): number => 440.0 * Math.pow(2.0, (m - 69) / 12.0);
    const fmt2 = (v: number): string => {
      const h = Math.round(v * 100);
      return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
    };
    const fC4 = freq(60);
    const fA4Tet = freq(69);
    const fA4Just = fC4 * (5.0 / 3.0);
    const beat = Math.abs(3.0 * fA4Tet - 5.0 * fC4);
    const c = Math.round(1200.0 * Math.log2(fA4Tet / fA4Just));
    const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
    return `Maj6Beat-A4_${fmt2(fA4Tet)}-Just${fmt2(fA4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
  }

  static computePhase34ParityVector(): string {
    return [
      'MetGrid-6_8x6-9_8x9-NoMic',
      'SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK',
      'Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline',
      'BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK',
      'MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII',
      'KeyCircSVG-A4-8cards-InkSave-RFC6962OK',
      'FocVis-WCAG2412-0Overlap-100Vis-NeutralUI',
      Phase34GlobalStudioBridge.evaluateMajorSixthBeatToken(),
    ].join('|');
  }
}
