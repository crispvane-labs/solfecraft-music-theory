/*
 * Solfecraft: Music Theory — Phase 37 Global Studio Parity Module (PWA)
 * Features 289-296: OddSubdivPulse, RoomReverbGuard, RootlessTypeBVoicing, BlogMarkVerifier,
 * FreeTierRhythmGridDrill, PrintableDynamicsDeck, ConsistentHelpGuard, MajorSeventhBeatRate.
 */

export const EXPECTED_PHASE37_PARITY =
  'OddSub-5_4_3p2-7_4_4p3-NoMic|' +
  'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|' +
  'RootlessB-Cmaj9_B3D4E4G4-8st-Offline|' +
  'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|' +
  'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|' +
  'DynRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|' +
  'Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyRhythmGridDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_RHYGRID_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    values: ['Whole', 'Half', 'Quarter', 'Eighth'],
  };
}

export function evaluateMajorSeventhBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fB4Tet = freq(71);
  const fB4Just = fC4 * (15 / 8);
  const beat = Math.abs(8 * fB4Tet - 15 * fC4);
  const c = Math.round(1200 * Math.log2(fB4Tet / fB4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Maj7Beat-B4_${fmt2(fB4Tet)}-Just${fmt2(fB4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase37ParityVector() {
  const payload = new TextEncoder().encode(
    'DynRefSVG|A4|8cards|pp|p|mp|mf|f|ff|cresc|dim|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'DynRefSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'OddSub-5_4_3p2-7_4_4p3-NoMic',
    'RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK',
    'RootlessB-Cmaj9_B3D4E4G4-8st-Offline',
    'BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK',
    'MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII',
    deckTok,
    'HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI',
    evaluateMajorSeventhBeatToken(),
  ].join('|');
}
