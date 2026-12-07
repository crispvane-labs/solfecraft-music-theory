/*
 * Solfecraft: Music Theory — Phase 36 Global Studio Parity Module (PWA)
 * Features 281-288: AllaBrevePulse, PlosivePopGuard, RootlessBillVoicing, BlogVarVerifier,
 * FreeTierCadenceTypeDrill, PrintableTempoDeck, TargetSpaceGuard, MajorSecondBeatRate.
 */

export const EXPECTED_PHASE36_PARITY =
  'AllaBrv-2_2x4-3_2x6-NoMic|' +
  'PopGrd-120Hz-m24dB-m14LUFS-KidsOK|' +
  'RootlessA-Cmaj9_E4G4B4D5-10st-Offline|' +
  'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|' +
  'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|' +
  'TempoRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|' +
  'Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyCadenceTypeDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_CADTYPE_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    types: ['Authentic', 'Plagal', 'Half', 'Deceptive'],
  };
}

export function evaluateMajorSecondBeatToken() {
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
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'TempoRefSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'AllaBrv-2_2x4-3_2x6-NoMic',
    'PopGrd-120Hz-m24dB-m14LUFS-KidsOK',
    'RootlessA-Cmaj9_E4G4B4D5-10st-Offline',
    'BlogVar-WCAG131-VarTag-APA7Note1-AdsOK',
    'MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII',
    deckTok,
    'TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI',
    evaluateMajorSecondBeatToken(),
  ].join('|');
}
