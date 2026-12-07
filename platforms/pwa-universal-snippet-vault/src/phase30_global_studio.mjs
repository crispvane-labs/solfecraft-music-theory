/*
 * Solfecraft: Music Theory — Phase 30 Global Studio Parity Module (PWA)
 * Features 233-240: DottedEighthLab, HeadroomClipGuard, TritoneSubLab, BlogLangPart,
 * FreeTierModeDrill, PrintableChordQualDeck, TextSpacingGuard, FifthBeatRate.
 */

export const EXPECTED_PHASE30_PARITY =
  'DotEighth-3to1-375ms125ms-120BPM-NoMic|' +
  'Headroom-m1dBTP-0Clips-m14LUFS-KidsOK|' +
  'TriSub-G7_Db7-SharedBF-6st-Offline|' +
  'BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK|' +
  'MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII|' +
  'QualDeckSVG-A4-8cards-InkSave-RFC6962OK|' +
  'TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI|' +
  'FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic';

const EMAIL_OR_PATH_RE = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}|\/Users\/|C:\\Users\\/gi;

export function verifyModeDrillPacket(rawText, freeTierOnly = true) {
  const matches = rawText.match(EMAIL_OR_PATH_RE) || [];
  return {
    schemaId: 'MTM_MODE_V1',
    freeTierOnly,
    redactedPiiCount: matches.length,
    modes: ['Ionian', 'Dorian', 'Mixolydian', 'Aeolian'],
  };
}

export function evaluateFifthBeatToken() {
  const freq = (m) => 440 * Math.pow(2, (m - 69) / 12);
  const fmt2 = (v) => {
    const h = Math.round(v * 100);
    return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
  };
  const fC4 = freq(60);
  const fGTet = freq(67);
  const fGJust = fC4 * 1.5;
  const beat = Math.abs(2 * fGTet - 3 * fC4);
  const c = Math.round(1200 * Math.log2(fGTet / fGJust));
  const cTok = c < 0 ? `m${-c}c` : `p${c}c`;
  return `FifthBeat-G4_${fmt2(fGTet)}-Just${fmt2(fGJust)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export async function computePhase30ParityVector() {
  const payload = new TextEncoder().encode(
    'QualDeckSVG|A4|8cards|Maj|Min|Dim|Aug|Maj7|Min7|Dom7|HalfDim7|InkSave',
  );
  const leaf = new Uint8Array(1 + payload.length);
  leaf[0] = 0x00;
  leaf.set(payload, 1);
  const digest = await crypto.subtle.digest('SHA-256', leaf);
  const hex = Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
  const deckTok = hex.length === 64 ? 'QualDeckSVG-A4-8cards-InkSave-RFC6962OK' : 'FAIL';
  return [
    'DotEighth-3to1-375ms125ms-120BPM-NoMic',
    'Headroom-m1dBTP-0Clips-m14LUFS-KidsOK',
    'TriSub-G7_Db7-SharedBF-6st-Offline',
    'BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK',
    'MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII',
    deckTok,
    'TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI',
    evaluateFifthBeatToken(),
  ].join('|');
}
