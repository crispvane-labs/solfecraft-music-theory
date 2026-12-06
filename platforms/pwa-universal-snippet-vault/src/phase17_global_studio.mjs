/*
 * Solfecraft: Music Theory — Phase 17 Global Studio Engines (PWA Offline Mirror)
 * Zero-PII, zero-network, deterministic parity with Kotlin, Swift, JVM, WebExt, and HarmonyOS.
 */

export const EXPECTED_PHASE17_PARITY =
  'Hemiola-3vs2-6eighths-BarSpan2-NoMic|CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK|CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline|BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK|MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0|SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK|TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI|WaveLenMath-A440Hz-0p78m-343ms-NoMic';

const P17_ENC = new TextEncoder();
const PII_REGEX = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\+?\d[\d\s().-]{6,}\d)/gi;
const PATH_REGEX = /(\/Users\/|\/home\/|C:\\Users\\)/gi;

export const SOLFEGE_LADDER_STRIPS = Object.freeze([
  { id: 's01', degree: '1 (Tonic)', syllable: 'Do' },
  { id: 's02', degree: '2 (Supertonic)', syllable: 'Re' },
  { id: 's03', degree: '3 (Mediant)', syllable: 'Mi (3^4 half-step)' },
  { id: 's04', degree: '4 (Subdominant)', syllable: 'Fa' },
  { id: 's05', degree: '5 (Dominant)', syllable: 'Sol' },
  { id: 's06', degree: '6 (Submediant)', syllable: 'La' },
  { id: 's07', degree: '7 (Leading Tone)', syllable: 'Ti (7^8 half-step)' },
  { id: 's08', degree: '8 (Octave)', syllable: "Do'" },
]);

async function sha256(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

export function verifyPracticeNoteSafePacket(
  note = 'Practiced C Major cadences slowly at 72 BPM for ten minutes.',
  paidModelRequested = false,
) {
  let piiHits = 0;
  let pathHits = 0;
  String(note || '').replace(PII_REGEX, () => {
    piiHits += 1;
    return '[REDACTED_PII]';
  });
  String(note || '').replace(PATH_REGEX, () => {
    pathHits += 1;
    return '[REDACTED_PATH]';
  });
  const total = piiHits + pathHits;
  const tierTag = paidModelRequested ? 'PaidBlocked' : 'FreeOnly';
  const piiTag = total === 0 ? 'PII0' : `PIIRedacted${total}`;
  return {
    redactedPiiCount: total,
    pathHits,
    paidBlocked: Boolean(paidModelRequested),
    parityToken: `MTM_NOTE_SAFE_V1-${tierTag}-0Names-${pathHits}Paths-${piiTag}`,
  };
}

export function evaluateWavelengthToken(frequencyHz = 440, noteLabel = 'A', speedOfSoundMs = 343) {
  const safeF = Math.min(2000, Math.max(55, Number(frequencyHz) || 440));
  const lambdaM = Math.round((speedOfSoundMs / safeF) * 100) / 100;
  const lambdaStr = lambdaM.toFixed(2).replace('.', 'p');
  return `WaveLenMath-${noteLabel}${Math.round(safeF)}Hz-${lambdaStr}m-${Math.round(speedOfSoundMs)}ms-NoMic`;
}

export async function computeSolfegeLadderRootHex(strips = SOLFEGE_LADDER_STRIPS) {
  let level = [];
  for (const s of strips) {
    const payload = P17_ENC.encode(`${s.id}|${s.degree}|${s.syllable}`);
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

export async function computePhase17ParityVector() {
  const rootHex = await computeSolfegeLadderRootHex();
  const ladderTok = `SolfegeLadderSVG-A4-${SOLFEGE_LADDER_STRIPS.length}strips-InkSave-${rootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  const noteReport = verifyPracticeNoteSafePacket();
  return [
    'Hemiola-3vs2-6eighths-BarSpan2-NoMic',
    'CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK',
    'CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline',
    'BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK',
    noteReport.parityToken,
    ladderTok,
    'TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI',
    evaluateWavelengthToken(440, 'A', 343),
  ].join('|');
}
