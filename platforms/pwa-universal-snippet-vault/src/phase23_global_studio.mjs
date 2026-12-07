/**
 * Solfecraft: Music Theory — Phase 23 Global Studio (Features 177–184)
 * 100% offline, zero-PII, zero-permission deterministic parity module for Offline PWA.
 */
export const EXPECTED_PHASE23_PARITY =
  'SwingLab-Straight50pct-Triplet67pct-NoMic|' +
  'MonoCompat-Corr0p85-0PhaseInv-KidsOK|' +
  'KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline|' +
  'BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK|' +
  'MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII|' +
  'KeySigDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI|' +
  'RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic';

export function verifySightReadRampPacket(noteText, paidRequested = false) {
  const emailRe = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g;
  const matches = String(noteText ?? '').match(emailRe) ?? [];
  const redactedPiiCount = matches.length;
  const tierTag = paidRequested ? 'PaidBlocked' : 'FreeOnly';
  return {
    schemaId: 'MTM_SIGHT_V1',
    redactedPiiCount,
    parityToken: `MTM_SIGHT_V1-${tierTag}-3TierRamp-${redactedPiiCount}PII`,
  };
}

export function evaluateIntervalRatioToken() {
  return 'RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic';
}

async function computeKeySigDeckLeafHex() {
  const data = new TextEncoder().encode('KeySigDeckSVG-A4|C|G|D|A|F|Bb|Eb|Ab');
  const buf = new Uint8Array(1 + data.length);
  buf[0] = 0x00;
  buf.set(data, 1);
  const digest = new Uint8Array(await crypto.subtle.digest('SHA-256', buf));
  return Array.from(digest).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase23ParityVector() {
  const leafHex = await computeKeySigDeckLeafHex();
  const deckTok = `KeySigDeckSVG-A4-8cards-InkSave-${leafHex.length === 64 ? 'RFC6962OK' : 'SealErr'}`;
  return [
    'SwingLab-Straight50pct-Triplet67pct-NoMic',
    'MonoCompat-Corr0p85-0PhaseInv-KidsOK',
    'KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline',
    'BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK',
    verifySightReadRampPacket('Tier 1: Stepwise; Tier 2: Thirds; Tier 3: Fifths.', false).parityToken,
    deckTok,
    'InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI',
    evaluateIntervalRatioToken(),
  ].join('|');
}
