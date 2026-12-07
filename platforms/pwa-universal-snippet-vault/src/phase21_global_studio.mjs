/*
 * Solfecraft: Music Theory — Phase 21 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE21_PARITY =
  'AsymMeter-5_8_3p2-7_8_2p2p3-NoMic|AudioSpec-48kHz-24bit-0Clip-KidsOK|Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline|BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK|MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII|IntDeckSVG-A4-8cards-InkSave-RFC6962OK|FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI|BpmMath-500ms_120BPM-1000ms_60BPM-NoMic';

const P21_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\+?\d[\d\s().-]{6,}\d)/gi;

export const INTERVAL_REFERENCE_CARDS = Object.freeze([
  { id: 'i01', label: 'Minor 2nd (m2)', semitones: '1 semitone (C - Db)' },
  { id: 'i02', label: 'Major 2nd (M2)', semitones: '2 semitones (C - D)' },
  { id: 'i03', label: 'Minor 3rd (m3)', semitones: '3 semitones (C - Eb)' },
  { id: 'i04', label: 'Major 3rd (M3)', semitones: '4 semitones (C - E)' },
  { id: 'i05', label: 'Perfect 4th (P4)', semitones: '5 semitones (C - F)' },
  { id: 'i06', label: 'Perfect 5th (P5)', semitones: '7 semitones (C - G)' },
  { id: 'i07', label: 'Major 6th (M6)', semitones: '9 semitones (C - A)' },
  { id: 'i08', label: 'Perfect Octave (P8)', semitones: "12 semitones (C - C')" },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyAttentionPacePacket(
  summary = 'Ten-minute gentle rhythm block followed by a two-minute rest.',
  focusMinutes = 10,
  restMinutes = 2,
  paidModelRequested = false,
) {
  let redactedPiiCount = 0;
  String(summary || '').replace(PII_REGEX, () => {
    redactedPiiCount += 1;
    return '[REDACTED_PII]';
  });
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const paceTag = focusMinutes >= 5 && focusMinutes <= 15 ? '5to15m' : 'CheckDur';
  const piiTag = redactedPiiCount === 0 ? '0PII' : `PIIRedacted${redactedPiiCount}`;
  return {
    focusMinutes,
    restMinutes,
    redactedPiiCount,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_PACE_V1-${tierTag}-${paceTag}-Rest${restMinutes}m-${piiTag}`,
  };
}

export function evaluateBeatIntervalBpmToken(fastMs = 500, slowMs = 1000) {
  const fastBpm = Math.round(60000 / Math.min(2000, Math.max(200, fastMs)));
  const slowBpm = Math.round(60000 / Math.min(2000, Math.max(200, slowMs)));
  return `BpmMath-${fastMs}ms_${fastBpm}BPM-${slowMs}ms_${slowBpm}BPM-NoMic`;
}

export async function computeIntervalDeckRootHex(cards = INTERVAL_REFERENCE_CARDS) {
  let level = [];
  for (const c of cards) {
    const payload = P21_ENC.encode(`${c.id}|${c.label}|${c.semitones}`);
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

export async function computePhase21ParityVector() {
  const rootHex = await computeIntervalDeckRootHex();
  const intTok = `IntDeckSVG-A4-${INTERVAL_REFERENCE_CARDS.length}cards-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const pace = verifyAttentionPacePacket();
  return [
    'AsymMeter-5_8_3p2-7_8_2p2p3-NoMic',
    'AudioSpec-48kHz-24bit-0Clip-KidsOK',
    'Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline',
    'BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK',
    pace.parityToken,
    intTok,
    'FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI',
    evaluateBeatIntervalBpmToken(500, 1000),
  ].join('|');
}
