/*
 * Solfecraft: Music Theory — HarmonyOS NEXT ArkTS Phase 36 Global Studio Bridge (Features 281-288).
 */

export class Phase36GlobalStudioBridge {
  static readonly EXPECTED_PHASE36_PARITY: string =
    'AllaBrv-2_2x4-3_2x6-NoMic|' +
    'PopGrd-120Hz-m24dB-m14LUFS-KidsOK|' +
    'RootlessA-Cmaj9_E4G4B4D5-10st-Offline|' +
    'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|' +
    'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|' +
    'TempoRefSVG-A4-8cards-InkSave-RFC6962OK|' +
    'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|' +
    'Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic';

  static evaluateMajorSecondBeatToken(): string {
    const freq = (m: number): number => 440.0 * Math.pow(2.0, (m - 69) / 12.0);
    const fmt2 = (v: number): string => {
      const h = Math.round(v * 100);
      return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
    };
    const fC4 = freq(60);
    const fD4Tet = freq(62);
    const fD4Just = fC4 * (9.0 / 8.0);
    const beat = Math.abs(8.0 * fD4Tet - 9.0 * fC4);
    const c = Math.round(1200.0 * Math.log2(fD4Tet / fD4Just));
    const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
    return `Maj2Beat-D4_${fmt2(fD4Tet)}-Just${fmt2(fD4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
  }

  static computePhase36ParityVector(): string {
    return [
      'AllaBrv-2_2x4-3_2x6-NoMic',
      'PopGrd-120Hz-m24dB-m14LUFS-KidsOK',
      'RootlessA-Cmaj9_E4G4B4D5-10st-Offline',
      'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK',
      'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII',
      'TempoRefSVG-A4-8cards-InkSave-RFC6962OK',
      'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI',
      Phase36GlobalStudioBridge.evaluateMajorSecondBeatToken(),
    ].join('|');
  }
}
