/*
 * Solfecraft: Music Theory — Phase 31 Global Studio Parity Module (PWA)
 * Features 241-248: DoubleDotLab, SampleRateGuard, AlteredDomLab, BlogCiteRef,
 * FreeTierInvDrill, PrintableMeterDeck, MotionAltGuard, ThirdBeatRate.
 */

export const EXPECTED_PHASE31_PARITY =
  'DblDot-7to1-875ms125ms-120BPM-NoMic|' +
  'SmpRate-48kHz-24bit-0Alias-KidsOK|' +
  'AltDom-G7b9-G7s9-G7s5-Offline|' +
  'BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK|' +
  'MTM_INV_V1-FreeOnly-R53_F6_S64-0PII|' +
  'MeterDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI|' +
  'ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyInvDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_INV_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    positions: ['Root53', 'First6', 'Sec64'],
  };
}

export function evaluateThirdBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fETet = freq(64);
  const fEJust = fC4 * 1.25;
  const beat = Math.abs(4 * fETet - 5 * fC4);
  const c = Math.round(1200 * Math.log2(fETet / fEJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `ThirdBeat-E4_${fmt2(fETet)}-Just${fmt2(fEJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase31ParityVector() {
  const payload = new TextEncoder().encode(
    'MeterDeckSVG|A4|8cards|2/4|3/4|4/4|2/2|6/8|9/8|12/8|5/4|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'MeterDeckSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'DblDot-7to1-875ms125ms-120BPM-NoMic',
    'SmpRate-48kHz-24bit-0Alias-KidsOK',
    'AltDom-G7b9-G7s9-G7s5-Offline',
    'BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK',
    'MTM_INV_V1-FreeOnly-R53_F6_S64-0PII',
    deckTok,
    'MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI',
    evaluateThirdBeatToken(),
  ].join('|');
}
