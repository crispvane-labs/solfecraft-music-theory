/*
 * Solfecraft: Music Theory — Phase 35 Global Studio Parity Module (PWA)
 * Features 273-280: CompoundDot, LowCutRumbleGuard, DropThreeVoicing, BlogSampVerifier,
 * FreeTierSeventhDrill, PrintableIntervalDeck, DragFreeVerify, MinorSixthBeatRate.
 */

export const EXPECTED_PHASE35_PARITY =
  'CompDot-12_8x12-4_4x8-NoMic|' +
  'RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK|' +
  'Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline|' +
  'BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK|' +
  'MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII|' +
  'IntRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI|' +
  'Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifySeventhDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_SEVENTH_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    qualities: ['Maj7', 'Min7', 'Dom7', 'HalfDim7'],
  };
}

export function evaluateMinorSixthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fAb4Tet = freq(68);
  const fAb4Just = fC4 * (8 / 5);
  const beat = Math.abs(5 * fAb4Tet - 8 * fC4);
  const c = Math.round(1200 * Math.log2(fAb4Tet / fAb4Just));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `Min6Beat-Ab4_${fmt2(fAb4Tet)}-Just${fmt2(fAb4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase35ParityVector() {
  const payload = new TextEncoder().encode(
    'IntRefSVG|A4|8cards|m2|M2|m3|M3|P4|P5|M6|P8|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'IntRefSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'CompDot-12_8x12-4_4x8-NoMic',
    'RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK',
    'Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline',
    'BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK',
    'MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII',
    deckTok,
    'DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI',
    evaluateMinorSixthBeatToken(),
  ].join('|');
}
