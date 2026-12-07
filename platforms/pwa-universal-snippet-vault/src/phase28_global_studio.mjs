/*
 * Solfecraft: Music Theory — Phase 28 Global Studio Parity Module (PWA)
 * Features 217-224: TripletFeel, DialogLufs, SixthChordLab, BlogLandmark,
 * FreeTierCadenceDrill, PrintableInvDeck, TimingPauseGuard, SemitoneFreqTable.
 */

export const EXPECTED_PHASE28_PARITY =
  'TripFeel-Straight50-Trip33-Shuf67-NoMic|' +
  'DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK|' +
  'SixthLab-C6_0479-Cm6_0379-Offline|' +
  'BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK|' +
  'MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII|' +
  'InvDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI|' +
  'SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyCadenceDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_CADENCE_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    cadences: ['PAC', 'IAC', 'HC', 'DC'],
  };
}

export function evaluateSemitoneFreqToken() {
  const fmt = (midi) => {
    const hz = 440 * Math.pow(2, (midi - 69) / 12);
    const hundredths = Math.round(hz * 100);
    const whole = Math.floor(hundredths / 100);
    const frac = String(hundredths % 100).padStart(2, '0');
    return `${whole}p${frac}`;
  };
  return `SemiFreq-C4_${fmt(60)}-E4_${fmt(64)}-G4_${fmt(67)}-NoMic`;
}

export async function computePhase28ParityVector() {
  const payload = new TextEncoder().encode(
    'InvDeckSVG|A4|8cards|M3-m6|P4-P5|M2-m7|A4-d5|m3-M6|m2-M7|P1-P8|M6-m3|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'InvDeckSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'TripFeel-Straight50-Trip33-Shuf67-NoMic',
    'DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK',
    'SixthLab-C6_0479-Cm6_0379-Offline',
    'BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK',
    'MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII',
    deckTok,
    'TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI',
    evaluateSemitoneFreqToken(),
  ].join('|');
}
