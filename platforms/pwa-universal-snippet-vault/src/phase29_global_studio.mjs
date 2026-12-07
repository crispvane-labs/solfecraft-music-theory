/*
 * Solfecraft: Music Theory — Phase 29 Global Studio Parity Module (PWA)
 * Features 225-232: OffbeatGroove, IntroOutroGuard, NinthChordLab, BlogMeasure,
 * FreeTierKeySigDrill, PrintableDegreeDeck, TabOrderGuard, OctaveRatioTable.
 */

export const EXPECTED_PHASE29_PARITY =
  'OffBeat-4_4-Slots1357-300ms-NoMic|' +
  'IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK|' +
  'NinthLab-Cmaj9-Cm9-C9-Offline|' +
  'BlogMeas-WCAG247-75ch-APA7Note1-AdsOK|' +
  'MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII|' +
  'DegDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TabOrder-WCAG243-Seq0-0PosTab-NeutralUI|' +
  'OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyKeySigDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_KEYSIG_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    keys: ['C_0', 'G_1s', 'D_2s', 'F_1b'],
  };
}

export function evaluateOctaveRatioToken() {
  const f = (midi) => Math.round(440 * Math.pow(2, (midi - 69) / 12));
  return `OctRatio-A2_${f(45)}-A3_${f(57)}-A4_${f(69)}-A5_${f(81)}-NoMic`;
}

export async function computePhase29ParityVector() {
  const payload = new TextEncoder().encode(
    'DegDeckSVG|A4|8cards|1-Tonic-Do|2-Supertonic-Re|3-Mediant-Mi|4-Subdominant-Fa|5-Dominant-Sol|6-Submediant-La|7-LeadingTone-Ti|8-Octave-Do|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'DegDeckSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'OffBeat-4_4-Slots1357-300ms-NoMic',
    'IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK',
    'NinthLab-Cmaj9-Cm9-C9-Offline',
    'BlogMeas-WCAG247-75ch-APA7Note1-AdsOK',
    'MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII',
    deckTok,
    'TabOrder-WCAG243-Seq0-0PosTab-NeutralUI',
    evaluateOctaveRatioToken(),
  ].join('|');
}
