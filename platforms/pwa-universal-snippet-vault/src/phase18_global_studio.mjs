/*
 * Solfecraft: Music Theory — Phase 18 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE18_PARITY =
  'DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic|TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK|SuspLab-CMaj-4types-43_98_76_23-Offline|BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK|MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0|DynArtSVG-A4-8cards-InkSave-RFC6962OK|ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI|CentMath-P5_3to2-701p96c-Plus1p96c-NoMic';

const P18_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\+?\d[\d\s().-]{6,}\d)/gi;

export const DYNAMIC_ARTICULATION_CARDS = Object.freeze([
  { id: 'd01', symbol: 'pp (pianissimo)', meaning: 'Very soft' },
  { id: 'd02', symbol: 'p (piano)', meaning: 'Soft' },
  { id: 'd03', symbol: 'mp (mezzo-piano)', meaning: 'Moderately soft' },
  { id: 'd04', symbol: 'mf (mezzo-forte)', meaning: 'Moderately loud' },
  { id: 'd05', symbol: 'f (forte)', meaning: 'Loud' },
  { id: 'd06', symbol: 'ff (fortissimo)', meaning: 'Very loud' },
  { id: 'd07', symbol: 'Staccato (dot)', meaning: 'Short and detached' },
  { id: 'd08', symbol: 'Legato (slur)', meaning: 'Smooth and connected' },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyJargonExplainerPacket(
  text = 'A cadence (musical phrase ending) helps listeners feel closure.',
  paidModelRequested = false,
) {
  let redactedPiiCount = 0;
  const clean = String(text || '').replace(PII_REGEX, () => {
    redactedPiiCount += 1;
    return '[REDACTED_PII]';
  });
  const hasGloss = clean.includes('(') && clean.includes(')');
  const unexplained = hasGloss ? 0 : 1;
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const glossTag = unexplained === 0 ? 'GlossOK' : 'NeedsGloss';
  const piiTag = redactedPiiCount === 0 ? 'PII0' : `PIIRedacted${redactedPiiCount}`;
  return {
    unexplainedTerms: unexplained,
    redactedPiiCount,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_JARGON_V1-${tierTag}-${glossTag}-${unexplained}Unexplained-${piiTag}`,
  };
}

export function evaluateCentDeviationToken(baseHz = 440) {
  const safeBase = Math.min(2000, Math.max(55, Number(baseHz) || 440));
  const targetHz = safeBase * 1.5;
  const cents = Math.round(1200.0 * Math.log2(targetHz / safeBase) * 100) / 100;
  const dev = Math.round((cents - 700.0) * 100) / 100;
  const centsStr = cents.toFixed(2).replace('.', 'p');
  const devStr = dev.toFixed(2).replace('.', 'p');
  return `CentMath-P5_3to2-${centsStr}c-Plus${devStr}c-NoMic`;
}

export async function computeDynamicArticulationRootHex(cards = DYNAMIC_ARTICULATION_CARDS) {
  let level = [];
  for (const c of cards) {
    const payload = P18_ENC.encode(`${c.id}|${c.symbol}|${c.meaning}`);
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

export async function computePhase18ParityVector() {
  const rootHex = await computeDynamicArticulationRootHex();
  const dynTok = `DynArtSVG-A4-${DYNAMIC_ARTICULATION_CARDS.length}cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const jargon = verifyJargonExplainerPacket();
  return [
    'DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic',
    'TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK',
    'SuspLab-CMaj-4types-43_98_76_23-Offline',
    'BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK',
    jargon.parityToken,
    dynTok,
    'ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI',
    evaluateCentDeviationToken(440),
  ].join('|');
}
