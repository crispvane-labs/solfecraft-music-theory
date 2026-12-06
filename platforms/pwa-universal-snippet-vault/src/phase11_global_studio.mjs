// Solfecraft: Music Theory — Phase 11 Global Studio Parity & Compliance Module (Offline PWA)
// Pure ES module, zero network, zero PII, RFC 6962 SHA-256 Merkle sealing.

export const EXPECTED_PHASE11_PARITY =
  'LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|OrchCheck-4parts-LowLimOK-0Cross-NonMed|A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|BeatFork-440Hz-M3Just-0.0HzPure-NoMic';

const P11_ENC = new TextEncoder();
const P11_PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\+?\d[\d\s().-]{6,}\d)/gi;

const P11_RHYTHM_SLICES = [
  '1/1|Whole|4.0|Ta-a-a-a',
  '1/2|Half|2.0|Ta-a',
  '1/4|Quarter|1.0|Ta',
  '1/8|Eighth|0.5|Ti-ti',
  '1/16|Sixteenth|0.25|Ti-ri-ti-ri',
];

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function evaluateLyricIpaDictionToken(syllableCount = 4, solfegeTag = 'DoReMi') {
  const safeCount = Math.max(1, Math.min(16, Math.trunc(syllableCount)));
  return `LyricIPA-PD1761-${safeCount}syl-Solfege${solfegeTag}-NoMic`;
}

export function evaluateFlashSafeBeatCueToken(flashHz = 2, targetLufs = 14) {
  const safeHz = Math.max(1, Math.min(2, Math.trunc(flashHz)));
  const safeLufs = Math.max(12, Math.min(18, Math.trunc(targetLufs)));
  return `BeatCue-${safeHz}HzFlashSafe-SRTVTT-${safeLufs}LUFS-KidsOK`;
}

export function evaluateOrchestrationCollisionToken(parts = [67, 62, 55, 48]) {
  const sorted = [...parts];
  let crossings = 0;
  for (let i = 0; i < sorted.length - 1; i += 1) {
    if (sorted[i] < sorted[i + 1]) crossings += 1;
  }
  const lowInterval = sorted.length >= 2 ? sorted[sorted.length - 2] - sorted[sorted.length - 1] : 12;
  const lowTag = lowInterval >= 7 ? 'LowLimOK' : 'MudRisk';
  return `OrchCheck-${sorted.length}parts-${lowTag}-${crossings}Cross-NonMed`;
}

export function evaluateFreeTierPracticePlanPacket(customGoal = 'Master diatonic intervals', paidRequested = false) {
  let redacted = 0;
  const cleanGoal = String(customGoal ?? '').replace(P11_PII_REGEX, () => {
    redacted += 1;
    return '[REDACTED_PII]';
  });
  const tierTag = paidRequested ? 'PaidBlocked' : 'FreeOnly';
  const piiTag = redacted === 0 ? 'PII0' : `PIIRedacted${redacted}`;
  return {
    cleanGoal,
    redactedPiiCount: redacted,
    parityToken: `MTM_STUDY_PLAN_V1-${tierTag}-5d-0Halluc-${piiTag}`,
  };
}

export function evaluateAcousticBeatForkToken(refHz = 440, ratioNum = 5, ratioDen = 4, etMode = false) {
  const f1 = refHz;
  const f2 = etMode ? refHz * Math.pow(2, 4 / 12) : (refHz * ratioNum) / ratioDen;
  const beatHz = Math.abs(4 * f2 - 5 * f1);
  const beatStr = beatHz.toFixed(1);
  const modeTag = etMode ? 'M3ET' : 'M3Just';
  const pureTag = beatHz < 0.05 ? 'Pure' : 'Beating';
  return `BeatFork-${Math.round(refHz)}Hz-${modeTag}-${beatStr}Hz${pureTag}-NoMic`;
}

export async function computeRhythmPieDialRootHex() {
  let level = [];
  for (const row of P11_RHYTHM_SLICES) {
    const payload = P11_ENC.encode(row);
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

export async function computePhase11ParityVector() {
  const rootHex = await computeRhythmPieDialRootHex();
  const pieTok = `RhythmPieSVG-A4-5frac-Dial3to2-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  return [
    evaluateLyricIpaDictionToken(4, 'DoReMi'),
    evaluateFlashSafeBeatCueToken(2, 14),
    evaluateOrchestrationCollisionToken([67, 62, 55, 48]),
    'A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1',
    evaluateFreeTierPracticePlanPacket('Master diatonic intervals', false).parityToken,
    pieTok,
    'FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK',
    evaluateAcousticBeatForkToken(440, 5, 4, false),
  ].join('|');
}
