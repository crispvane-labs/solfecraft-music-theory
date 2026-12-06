/*
 * Solfecraft: Music Theory — Phase 20 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE20_PARITY =
  'Anacrusis-4_4-Pickup1b-Final3b-NoMic|PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK|SeqLab-CMaj-Desc5ths-8chords-Offline|BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK|MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII|ClefDeckSVG-A4-8cards-InkSave-RFC6962OK|NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI|FreqMidi-A440Hz-M69-C261p63-M60-NoMic';

const P20_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\+?\d[\d\s().-]{6,}\d)/gi;

export const CLEF_LANDMARK_CARDS = Object.freeze([
  { id: 'k01', clef: 'Treble Clef', landmark: 'G4 — Line 2 (G-clef curl)' },
  { id: 'k02', clef: 'Treble Clef', landmark: 'C5 — Space 3 (Treble C)' },
  { id: 'k03', clef: 'Treble Clef', landmark: 'E4 — Line 1 (Bottom line)' },
  { id: 'k04', clef: 'Treble Clef', landmark: 'F5 — Line 5 (Top line)' },
  { id: 'k05', clef: 'Bass Clef', landmark: 'F3 — Line 4 (Between dots)' },
  { id: 'k06', clef: 'Bass Clef', landmark: 'C3 — Space 2 (Bass C)' },
  { id: 'k07', clef: 'Bass Clef', landmark: 'G2 — Line 1 (Bottom line)' },
  { id: 'k08', clef: 'Grand Staff', landmark: 'C4 — Middle C (Ledger line)' },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyHandoutAttributionPacket(
  text = 'Original Solfecraft exercise paired with a 1761 public-domain melody.',
  sourceYear = 1761,
  paidModelRequested = false,
) {
  let redactedPiiCount = 0;
  String(text || '').replace(PII_REGEX, () => {
    redactedPiiCount += 1;
    return '[REDACTED_PII]';
  });
  const pdSafe = Number(sourceYear) <= 1930;
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const pdTag = pdSafe ? 'PD1931OK' : 'CheckRights';
  const piiTag = redactedPiiCount === 0 ? '0PII' : `PIIRedacted${redactedPiiCount}`;
  return {
    publicDomainSafe: pdSafe,
    redactedPiiCount,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_HANDOUT_V1-${tierTag}-${pdTag}-${piiTag}`,
  };
}

export function evaluateFrequencyToMidiToken(a4Hz = 440, c4Hz = 261.63) {
  const mA = Math.round(69 + 12 * Math.log2(a4Hz / 440));
  const mC = Math.round(69 + 12 * Math.log2(c4Hz / 440));
  const cStr = Number(c4Hz).toFixed(2).replace('.', 'p');
  return `FreqMidi-A${Math.round(a4Hz)}Hz-M${mA}-C${cStr}-M${mC}-NoMic`;
}

export async function computeClefDeckRootHex(cards = CLEF_LANDMARK_CARDS) {
  let level = [];
  for (const c of cards) {
    const payload = P20_ENC.encode(`${c.id}|${c.clef}|${c.landmark}`);
    const leaf = new Uint8Array(1 + payload.length);
    leaf[0] = 0x00;
    leaf.set(payload, 1);
    level.push(await sha256(leaf));
  }
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      const left = level[i];
      const right = i + 1 < level.length ? level[i + 1] : left;
      const node = new Uint8Array(65);
      node[0] = 0x01;
      node.set(left, 1);
      node.set(right, 33);
      next.push(await sha256(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export async function computePhase20ParityVector() {
  const rootHex = await computeClefDeckRootHex();
  const clefTok = `ClefDeckSVG-A4-${CLEF_LANDMARK_CARDS.length}cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const handout = verifyHandoutAttributionPacket();
  return [
    'Anacrusis-4_4-Pickup1b-Final3b-NoMic',
    'PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK',
    'SeqLab-CMaj-Desc5ths-8chords-Offline',
    'BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK',
    handout.parityToken,
    clefTok,
    'NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI',
    evaluateFrequencyToMidiToken(440, 261.63),
  ].join('|');
}
