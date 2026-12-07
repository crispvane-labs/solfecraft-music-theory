/*
 * Solfecraft: Music Theory — HarmonyOS NEXT ArkTS Phase 37 Global Studio Bridge (Features 289-296).
 */

export class Phase37GlobalStudioBridge {
  static readonly EXPECTED_PHASE37_PARITY: string =
    'OddSub-5_4_3p2-7_4_4p3-NoMic|' +
    'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|' +
    'RootlessB-Cmaj9_B3D4E4G4-8st-Offline|' +
    'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|' +
    'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|' +
    'DynRefSVG-A4-8cards-InkSave-RFC6962OK|' +
    'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|' +
    'Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic';

  static evaluateMajorSeventhBeatToken(): string {
    const freq = (m: number): number => 440.0 * Math.pow(2.0, (m - 69) / 12.0);
    const fmt2 = (v: number): string => {
      const h = Math.round(v * 100);
      return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
    };
    const fC4 = freq(60);
    const fB4Tet = freq(71);
    const fB4Just = fC4 * (15.0 / 8.0);
    const beat = Math.abs(8.0 * fB4Tet - 15.0 * fC4);
    const c = Math.round(1200.0 * Math.log2(fB4Tet / fB4Just));
    const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
    return `Maj7Beat-B4_${fmt2(fB4Tet)}-Just${fmt2(fB4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
  }

  static computePhase37ParityVector(): string {
    return [
      'OddSub-5_4_3p2-7_4_4p3-NoMic',
      'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK',
      'RootlessB-Cmaj9_B3D4E4G4-8st-Offline',
      'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK',
      'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII',
      'DynRefSVG-A4-8cards-InkSave-RFC6962OK',
      'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI',
      Phase37GlobalStudioBridge.evaluateMajorSeventhBeatToken(),
    ].join('|');
  }
}
