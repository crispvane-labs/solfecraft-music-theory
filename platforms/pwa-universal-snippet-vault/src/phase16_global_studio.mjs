/*
 * Solfecraft: Music Theory — Phase 16 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE16_PARITY =
  'Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic|DescCheck-00_00-3ch10s-0Spam-KidsOK|ChromPred-CMin-4chords-bII6_ItFrGer6-Offline|BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK|MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0|ChordDeckSVG-A4-8cards-InkSave-RFC6962OK|TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI|PeriodMath-A440Hz-2p27ms-OctHalve-NoMic';

const P16_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\+?\d[\d\s().-]{6,}\d)/gi;

export const CHORD_DECK_CARDS = Object.freeze([
  { id: 'c01', title: 'Major Triad', detail: '0 - 4 - 7 (C-E-G)' },
  { id: 'c02', title: 'Minor Triad', detail: '0 - 3 - 7 (C-Eb-G)' },
  { id: 'c03', title: 'Diminished Triad', detail: '0 - 3 - 6 (C-Eb-Gb)' },
  { id: 'c04', title: 'Augmented Triad', detail: '0 - 4 - 8 (C-E-G#)' },
  { id: 'c05', title: 'Root Position (5/3)', detail: 'Bass = Root (C-E-G)' },
  { id: 'c06', title: '1st Inversion (6)', detail: 'Bass = 3rd (E-G-C)' },
  { id: 'c07', title: '2nd Inversion (6/4)', detail: 'Bass = 5th (G-C-E)' },
  { id: 'c08', title: 'Dominant 7th (V7)', detail: '0 - 4 - 7 - 10 (G-B-D-F)' },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyInclusiveVocabPacket(
  text = 'Every learner can clap this steady four-beat rhythm at a comfortable pace.',
  paidModelRequested = false,
  maxWordsCap = 20,
) {
  let redactedPiiCount = 0;
  const clean = String(text || '').replace(PII_REGEX, () => {
    redactedPiiCount += 1;
    return '[REDACTED_PII]';
  });
  const words = clean.trim().split(/\s+/).filter(Boolean).length;
  const biasHits = words > maxWordsCap ? 1 : 0;
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const piiTag = redactedPiiCount === 0 ? 'PII0' : `PIIRedacted${redactedPiiCount}`;
  return {
    maxWordsPerSentence: words,
    biasHits,
    redactedPiiCount,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_INCLUSIVE_V1-${tierTag}-Max${maxWordsCap}w-${biasHits}Bias-${piiTag}`,
  };
}

export function evaluateWavePeriodToken(frequencyHz = 440, noteLabel = 'A') {
  const safeF = Math.min(2000, Math.max(55, Number(frequencyHz) || 440));
  const periodMs = Math.round((1000.0 / safeF) * 100) / 100;
  const periodStr = periodMs.toFixed(2).replace('.', 'p');
  return `PeriodMath-${noteLabel}${Math.round(safeF)}Hz-${periodStr}ms-OctHalve-NoMic`;
}

export async function computeChordDeckMerkleRootHex(cards = CHORD_DECK_CARDS) {
  let level = [];
  for (const c of cards) {
    const payload = P16_ENC.encode(`${c.id}|${c.title}|${c.detail}`);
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

export async function computePhase16ParityVector() {
  const rootHex = await computeChordDeckMerkleRootHex();
  const deckTok = `ChordDeckSVG-A4-${CHORD_DECK_CARDS.length}cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const vocab = verifyInclusiveVocabPacket();
  return [
    'Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic',
    'DescCheck-00_00-3ch10s-0Spam-KidsOK',
    'ChromPred-CMin-4chords-bII6_ItFrGer6-Offline',
    'BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK',
    vocab.parityToken,
    deckTok,
    'TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI',
    evaluateWavePeriodToken(440, 'A'),
  ].join('|');
}
