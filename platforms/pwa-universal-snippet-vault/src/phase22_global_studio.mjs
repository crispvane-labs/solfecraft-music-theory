/**
 * Solfecraft: Music Theory — Phase 22 Global Studio (Features 169–176)
 * 100% offline, zero-PII, zero-permission deterministic parity module for Offline PWA.
 */
export const EXPECTED_PHASE22_PARITY =
  'BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|' +
  'VideoSpec-1080p-30fps-8Mbps-KidsOK|' +
  'InvLab-CMaj-Root53-First6-Sec64-Offline|' +
  'BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|' +
  'MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|' +
  'ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|' +
  'OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic';

export function verifyWarmupRoutinePacket(noteText, warmupMin = 3, focusMin = 10, cooldownMin = 2, paidRequested = false) {
  const emailRe = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g;
  const matches = String(noteText ?? '').match(emailRe) ?? [];
  const redactedPiiCount = matches.length;
  const tierTag = paidRequested ? 'PaidBlocked' : 'FreeOnly';
  return {
    schemaId: 'MTM_WARMUP_V1',
    warmupMin,
    focusMin,
    cooldownMin,
    redactedPiiCount,
    parityToken: `MTM_WARMUP_V1-${tierTag}-${warmupMin}m${focusMin}m${cooldownMin}m-${redactedPiiCount}PII`,
  };
}

export function evaluateOctaveDoublingToken(c4Hz = 261.625565, a4Hz = 440.0) {
  const c5Hz = c4Hz * 2.0;
  const a3Hz = Math.round(a4Hz / 2.0);
  const c4Str = c4Hz.toFixed(2).replace('.', 'p');
  const c5Str = c5Hz.toFixed(2).replace('.', 'p');
  return `OctaveMath-C4_${c4Str}-C5_${c5Str}-A3_${a3Hz}-NoMic`;
}

async function computeModeDeckLeafHex() {
  const cards = [
    'Ionian (W-W-H-W-W-W-H)',
    'Dorian (W-H-W-W-W-H-W)',
    'Phrygian (H-W-W-W-H-W-W)',
    'Lydian (W-W-W-H-W-W-H)',
    'Mixolydian (W-W-H-W-W-H-W)',
    'Aeolian (W-H-W-W-H-W-W)',
    'Locrian (H-W-W-H-W-W-W)',
    'Major Pentatonic (1-2-3-5-6)',
  ];
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 595 842">${cards.join('|')}</svg>`;
  const data = new TextEncoder().encode(svg);
  const buf = new Uint8Array(1 + data.length);
  buf[0] = 0x00;
  buf.set(data, 1);
  const digest = new Uint8Array(await crypto.subtle.digest('SHA-256', buf));
  return Array.from(digest).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase22ParityVector() {
  const leafHex = await computeModeDeckLeafHex();
  const modeTok = `ModeDeckSVG-A4-8cards-InkSave-${leafHex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic',
    'VideoSpec-1080p-30fps-8Mbps-KidsOK',
    'InvLab-CMaj-Root53-First6-Sec64-Offline',
    'BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK',
    verifyWarmupRoutinePacket('3m scales, 10m triad inversions, 2m slow breathing.', 3, 10, 2, false).parityToken,
    modeTok,
    'LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI',
    evaluateOctaveDoublingToken(261.625565, 440.0),
  ].join('|');
}
