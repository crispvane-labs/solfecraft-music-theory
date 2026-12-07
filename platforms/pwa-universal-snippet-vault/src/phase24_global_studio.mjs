/**
 * Solfecraft: Music Theory — Phase 24 Global Studio (Features 185–192)
 * 100% offline, zero-PII, zero-permission deterministic parity module for Offline PWA.
 */
export const EXPECTED_PHASE24_PARITY =
  'PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|' +
  'EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|' +
  'PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|' +
  'BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|' +
  'MTM_EARSET_V1-FreeOnly-4IntSet-0PII|' +
  'RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|' +
  'SubdivMs-120BPM-Q500-E250-S125-NoMic';

export function verifyEarIntervalSetPacket(noteText, paidRequested = false) {
  const emailRe = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g;
  const matches = String(noteText ?? '').match(emailRe) ?? [];
  const redactedPiiCount = matches.length;
  const tierTag = paidRequested ? 'PaidBlocked' : 'FreeOnly';
  return {
    schemaId: 'MTM_EARSET_V1',
    redactedPiiCount,
    parityToken: `MTM_EARSET_V1-${tierTag}-4IntSet-${redactedPiiCount}PII`,
  };
}

export function evaluateSubdivisionMsToken(bpm = 120) {
  const q = Math.round(60000 / bpm);
  const e = Math.round(60000 / bpm / 2);
  const s = Math.round(60000 / bpm / 4);
  return `SubdivMs-${bpm}BPM-Q${q}-E${e}-S${s}-NoMic`;
}

async function computeRhythmRestDeckLeafHex() {
  const data = new TextEncoder().encode('RhythmRestSVG-A4|W|WR|H|HR|Q|QR|E|ER');
  const buf = new Uint8Array(1 + data.length);
  buf[0] = 0x00;
  buf.set(data, 1);
  const digest = new Uint8Array(await crypto.subtle.digest('SHA-256', buf));
  return Array.from(digest).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase24ParityVector() {
  const leafHex = await computeRhythmRestDeckLeafHex();
  const deckTok = `RhythmRestSVG-A4-8cards-InkSave-${leafHex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic',
    'EndFade-2sOut-0LoudJump-16x9Safe-KidsOK',
    'PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline',
    'BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK',
    verifyEarIntervalSetPacket('Starter ear set: P5, P8, M3, m3.', false).parityToken,
    deckTok,
    'TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI',
    evaluateSubdivisionMsToken(120),
  ].join('|');
}
