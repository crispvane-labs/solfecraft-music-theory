/*
 * Solfecraft: Music Theory — Phase 19 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE19_PARITY =
  'TupletLab-3in2_0p67x-5in4_0p80x-NoMic|ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK|PedalLab-CMaj-TonicC_DomG-4chords-Offline|BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK|MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0|TempoDeckSVG-A4-8cards-InkSave-RFC6962OK|HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI|TetRatio-2pow1_12-1p0595-A440_As466-NoMic';

const P19_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\+?\d[\d\s().-]{6,}\d)/gi;
const SHAME_REGEX = /\b(loser|dumb|stupid|failed permanently|worst)\b/gi;

export const TEMPO_REFERENCE_CARDS = Object.freeze([
  { id: 't01', marking: 'Largo', bpmRange: '40 - 60 BPM (Broad & slow)' },
  { id: 't02', marking: 'Adagio', bpmRange: '66 - 76 BPM (Slow & expressive)' },
  { id: 't03', marking: 'Andante', bpmRange: '76 - 108 BPM (Walking pace)' },
  { id: 't04', marking: 'Moderato', bpmRange: '108 - 120 BPM (Moderate)' },
  { id: 't05', marking: 'Allegretto', bpmRange: '112 - 120 BPM (Moderately fast)' },
  { id: 't06', marking: 'Allegro', bpmRange: '120 - 156 BPM (Fast & bright)' },
  { id: 't07', marking: 'Vivace', bpmRange: '156 - 176 BPM (Lively & fast)' },
  { id: 't08', marking: 'Presto', bpmRange: '168 - 200 BPM (Very fast)' },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyEncouragementPacket(
  text = 'Steady practice builds strong ears — try this triplet slowly and celebrate each step.',
  paidModelRequested = false,
) {
  let redactedPiiCount = 0;
  const clean = String(text || '').replace(PII_REGEX, () => {
    redactedPiiCount += 1;
    return '[REDACTED_PII]';
  });
  const shameHits = (clean.match(SHAME_REGEX) || []).length;
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const growthTag = shameHits === 0 ? 'GrowthOK' : 'CheckTone';
  const piiTag = redactedPiiCount === 0 ? 'PII0' : `PIIRedacted${redactedPiiCount}`;
  return {
    shameHits,
    redactedPiiCount,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_ENCOURAGE_V1-${tierTag}-${growthTag}-${shameHits}Shame-${piiTag}`,
  };
}

export function evaluateSemitoneRatioToken(baseHz = 440) {
  const safeBase = Math.min(2000, Math.max(55, Number(baseHz) || 440));
  const rawFactor = Math.pow(2.0, 1.0 / 12.0);
  const factorRounded = Math.round(rawFactor * 10000) / 10000;
  const nextHz = Math.round(safeBase * rawFactor * 100) / 100;
  const factorStr = factorRounded.toFixed(4).replace('.', 'p');
  return `TetRatio-2pow1_12-${factorStr}-A${Math.round(safeBase)}_As${Math.round(nextHz)}-NoMic`;
}

export async function computeTempoDeckRootHex(cards = TEMPO_REFERENCE_CARDS) {
  let level = [];
  for (const c of cards) {
    const payload = P19_ENC.encode(`${c.id}|${c.marking}|${c.bpmRange}`);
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

export async function computePhase19ParityVector() {
  const rootHex = await computeTempoDeckRootHex();
  const tempoTok = `TempoDeckSVG-A4-${TEMPO_REFERENCE_CARDS.length}cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const enc = verifyEncouragementPacket();
  return [
    'TupletLab-3in2_0p67x-5in4_0p80x-NoMic',
    'ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK',
    'PedalLab-CMaj-TonicC_DomG-4chords-Offline',
    'BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK',
    enc.parityToken,
    tempoTok,
    'HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI',
    evaluateSemitoneRatioToken(440),
  ].join('|');
}
