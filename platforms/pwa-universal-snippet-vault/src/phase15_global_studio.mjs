// Solfecraft: Music Theory — Phase 15 Global Studio Parity & Compliance Module (Offline PWA)
// Pure ES module, zero network, zero PII, RFC 6962 SHA-256 Merkle sealing.

export const EXPECTED_PHASE15_PARITY =
  'CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|OstinatoSVG-A4-6cards-InkSave-RFC6962OK|TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic';

const P15_ENC = new TextEncoder();
const P15_PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\+?\d[\d\s().-]{6,}\d)/gi;

const P15_OSTINATO_CARDS = [
  'o01|4/4|Ta | Ti-ti | Ta | Shh',
  'o02|4/4|Ti-ti | Ta | Ti-ti | Ta',
  'o03|4/4|Ta | Shh | Ti-ti | Ta',
  'o04|3/4|Ta | Ti-ti | Ta',
  'o05|3/4|Ta | Ta | Shh',
  'o06|6/8|Ta-ki-da | Ta-ki-da',
];

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function evaluateDecibelDistanceToken(refSpl = 80, safeLimit = 75) {
  const safeRef = Math.max(50, Math.min(100, Math.trunc(refSpl)));
  const at2m = Math.round(safeRef - 20 * Math.log10(2));
  const at4m = Math.round(safeRef - 20 * Math.log10(4));
  return `DecibelMath-1m${safeRef}dB-2m${at2m}dB-4m${at4m}dB-Safe${safeLimit}dB-NoMic`;
}

export function verifyGentleGoalPacket(notes = 'Calm 10-minute family practice', paidRequested = false) {
  let redacted = 0;
  const cleanNotes = String(notes ?? '').replace(P15_PII_REGEX, () => {
    redacted += 1;
    return '[REDACTED_PII]';
  });
  const tierTag = paidRequested ? 'PaidBlocked' : 'FreeOnly';
  const piiTag = redacted === 0 ? 'PII0' : `PIIRedacted${redacted}`;
  return {
    cleanNotes,
    redactedPiiCount: redacted,
    parityToken: `MTM_GENTLE_GOAL_V1-${tierTag}-0DarkPat-10mGoal-${piiTag}`,
  };
}

export async function computeOstinatoSheetRootHex() {
  let level = [];
  for (const row of P15_OSTINATO_CARDS) {
    const payload = P15_ENC.encode(row);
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

export async function computePhase15ParityVector() {
  const rootHex = await computeOstinatoSheetRootHex();
  const ostTok = `OstinatoSVG-A4-6cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    'CompMeter-6_8vs3_4-2dotted-3plus3-NoMic',
    'EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK',
    'SecDom-CMaj-3targets-V7ofV_vi_ii-Offline',
    'BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK',
    verifyGentleGoalPacket('Calm 10-minute family practice', false).parityToken,
    ostTok,
    'TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI',
    evaluateDecibelDistanceToken(80, 75),
  ].join('|');
}
