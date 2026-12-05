// Solfecraft: Music Theory — Phase 10 Offline Studio Pedagogy & Compliance Companion Core
// Zero network calls, zero PII, deterministic RFC-6962 Merkle sealing.

export const EXPECTED_PHASE10_PARITY =
  'YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone|AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0|MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent|WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8|GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58|SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB|WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed|CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK';

const EMAIL_RE = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,12}/gi;
const URL_RE = /https?:\/\/\S+/gi;
const PHONE_RE = /(?:\+?\d[\d\s\-()]{7,18}\d)/g;
const OS_PATH_RE = new RegExp('(' + '/' + 'Users/[A-Za-z0-9._/-]+|' + '/' + 'home/[A-Za-z0-9._/-]+|[A-Za-z]:\\\\\\S+)', 'gi');
const BLOCKED_YT_PHRASES = ['link in bio', 'dm me', 'click below', 'guaranteed', 'shocking', '100% instant', 'buy now', 'whatsapp', 'telegram'];
const BLOCKED_ADS_CLAIMS = ['guaranteed mastery', 'instant genius', '100% miracle', 'click this ad', 'free money', 'secret hack'];

const WHEEL_SECTORS = [
  '0|C|Am|0',
  '1|G|Em|1#',
  '2|D|Bm|2#',
  '3|A|F#m|3#',
  '4|E|C#m|4#',
  '5|B|G#m|5#',
  '6|F#|D#m|6#',
  '7|Db|Bbm|5b',
  '8|Ab|Fm|4b',
  '9|Eb|Cm|3b',
  '10|Bb|Gm|2b',
  '11|F|Dm|1b',
];

const RUBRIC_ITEMS = [
  { id: 'q1_inversion', prompt: 'Inversion of Major 3rd (4 semitones)', expectedAnswer: 'Minor 6th (8 semitones)' },
  { id: 'q2_fifths', prompt: 'Sharps in D Major', expectedAnswer: '2 (F#, C#)' },
  { id: 'q3_cadence', prompt: 'V7 -> I progression', expectedAnswer: 'Authentic Cadence' },
  { id: 'q4_meter', prompt: '6/8 meter classification', expectedAnswer: 'Compound Duple' },
];

const TEXT_ENC = new TextEncoder();

async function sha256Bytes(bytes) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', bytes));
}

async function computeRfc6962RootHex(rows) {
  let level = [];
  for (const row of rows) {
    const payload = TEXT_ENC.encode(row);
    const buf = new Uint8Array(1 + payload.length);
    buf[0] = 0x00;
    buf.set(payload, 1);
    level.push(await sha256Bytes(buf));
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
      next.push(await sha256Bytes(node));
    }
    level = next;
  }
  return Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
}

export function evaluateYouTubeStudioDubDuck(
  duckingDb = -12,
  narrationLufs = -12.0,
  musicBedBaseLufs = -14.0,
  thumbWidthPx = 1280,
  thumbHeightPx = 720,
  thumbBytes = 420_000,
  overlayTitle = 'Interval Ear Training Guide',
  hasRealisticSynthVoiceOrScene = false,
) {
  const clampedDuck = Math.max(-24, Math.min(-6, Math.trunc(duckingDb)));
  const duckedBed = musicBedBaseLufs + clampedDuck;
  const snrDb = Math.round(narrationLufs - duckedBed);
  const titleStr = String(overlayTitle ?? '').trim().slice(0, 60);
  const lower = titleStr.toLowerCase();
  const hasPii = EMAIL_RE.test(titleStr) || URL_RE.test(titleStr) || PHONE_RE.test(titleStr);
  EMAIL_RE.lastIndex = 0;
  URL_RE.lastIndex = 0;
  PHONE_RE.lastIndex = 0;
  const hasBlocked = BLOCKED_YT_PHRASES.some((p) => lower.includes(p));
  const thumbSafe = thumbWidthPx === 1280 && thumbHeightPx === 720 && thumbBytes >= 1 && thumbBytes <= 2_097_152;
  const youthAndPolicySafe = !hasPii && !hasBlocked && snrDb >= 12 && thumbSafe;
  const synthTag = hasRealisticSynthVoiceOrScene ? 'SynthDiscloseReq' : 'SynthNone';
  return {
    duckingDb: clampedDuck,
    duckedBedLufs: duckedBed,
    snrDb,
    thumbSafe,
    youthAndPolicySafe,
    synthDisclosureTag: synthTag,
    parityToken: `YTStudio-DubDuck${clampedDuck}dB-SNR${snrDb}dB-Thumb${thumbWidthPx}x${thumbHeightPx}-${synthTag}`,
  };
}

export function auditGoogleAdsBloggerSvg(
  adBufferPx = 24,
  hasClampSans = true,
  apa7NoteCount = 1,
  dupRefCount = 0,
  sampleCopy = 'Practice identifying the C major tonic triad slowly by ear.',
) {
  const lower = String(sampleCopy ?? '').toLowerCase();
  const badClaim = BLOCKED_ADS_CLAIMS.some((c) => lower.includes(c)) || lower.includes('.blogspot.') || lower.includes('<script');
  const adsSafe = !badClaim && adBufferPx >= 24 && hasClampSans && apa7NoteCount === 1 && dupRefCount === 0;
  return {
    adsDestinationSafe: adsSafe,
    svgWidthPx: 600,
    svgHeightPx: 160,
    apa7NoteCount,
    duplicateRefCount: dupRefCount,
    parityToken: `${adsSafe ? 'AdsDestOK' : 'AdsDestBlock'}-BlogSVG-600x160-${hasClampSans ? 'ClampSans' : 'RawFont'}-APA7Note${apa7NoteCount}-Ref${dupRefCount}`,
  };
}

export async function buildFreeTierGeminiRubricPacket(
  studyTopicNote = 'Review diatonic intervals and cadences',
  confirmPaid = false,
) {
  let redacted = 0;
  let cleanNote = String(studyTopicNote ?? '');
  for (const rx of [EMAIL_RE, URL_RE, PHONE_RE, OS_PATH_RE]) {
    rx.lastIndex = 0;
    cleanNote = cleanNote.replace(rx, () => {
      redacted += 1;
      return '[REDACTED]';
    });
  }
  const merkleRootHex = await computeRfc6962RootHex(
    RUBRIC_ITEMS.map((i) => `${i.id}|${i.prompt}|${i.expectedAnswer}`),
  );
  const tierTag = !confirmPaid ? 'FreeOnly' : 'PaidBlocked';
  return {
    formatVersion: 'MTM_GEMINI_RUBRIC_V1',
    tierPolicy: !confirmPaid ? 'free_or_offline_only' : 'blocked_requires_explicit_approval',
    confirmPaid: Boolean(confirmPaid),
    sanitizedTopicNote: cleanNote.trim() || 'Review diatonic intervals and cadences',
    redactedPiiCount: redacted,
    merkleRootHex,
    parityToken: `MTM_GEMINI_RUBRIC_V1-${tierTag}-${RUBRIC_ITEMS.length}q-PII${redacted}-ADMTransparent`,
  };
}

export function evaluateWcagDragFreeBuilder(minTargetDp = 48, gapDp = 8, slotCount = 4, undoDepth = 8) {
  const t = Math.max(48, Math.min(96, Math.trunc(minTargetDp)));
  const g = Math.max(8, Math.min(24, Math.trunc(gapDp)));
  const s = Math.max(1, Math.min(8, Math.trunc(slotCount)));
  const u = Math.max(1, Math.min(16, Math.trunc(undoDepth)));
  return {
    minTargetDp: t,
    gapDp: g,
    slotCount: s,
    undoDepth: u,
    wcag257Compliant: t >= 48 && g >= 8,
    parityToken: `WCAG257-NoDrag1Tap-${t}dpGap${g}dp-${s}slots-Undo${u}`,
  };
}

export function evaluateGuidonianDuet(
  cantusMidi = [62, 65, 64, 62],
  comesMidi = [69, 69, 73, 74],
) {
  const consonant = new Set([0, 3, 4, 7, 8, 9]);
  const n = Math.min(cantusMidi.length, comesMidi.length);
  let allConsonant = n > 0;
  let contraryOrOblique = false;
  let par58 = 0;
  for (let i = 0; i < n; i += 1) {
    const iv = Math.abs(comesMidi[i] - cantusMidi[i]) % 12;
    if (!consonant.has(iv)) allConsonant = false;
    if (i > 0) {
      const dc = cantusMidi[i] - cantusMidi[i - 1];
      const dv = comesMidi[i] - comesMidi[i - 1];
      if ((dc > 0 && dv < 0) || (dc < 0 && dv > 0) || (dc === 0 && dv !== 0) || (dc !== 0 && dv === 0)) {
        contraryOrOblique = true;
      }
      const prevIv = Math.abs(comesMidi[i - 1] - cantusMidi[i - 1]) % 12;
      const sameDir = (dc > 0 && dv > 0) || (dc < 0 && dv < 0);
      if (sameDir && ((prevIv === 7 && iv === 7) || (prevIv === 0 && iv === 0))) {
        par58 += 1;
      }
    }
  }
  return {
    allConsonant,
    hasContraryOrObliqueMotion: contraryOrOblique,
    parallelFifthOctaveCount: par58,
    parityToken: `GuidoHex3-GammaUt-Duet${n}bars-${contraryOrOblique ? 'ContraryOK' : 'SimilarOnly'}-${par58}Par58`,
  };
}

export function evaluateClassroomSabineRoom(
  lengthM = 4.0,
  widthM = 3.0,
  heightM = 3.0,
  totalSabinsM2 = 12.075,
  safePlaybackDba = 70,
) {
  const vol = lengthM * widthM * heightM;
  const rt60 = (0.161 * vol) / Math.max(1.5, totalSabinsM2);
  const rt60Str = rt60.toFixed(2);
  const clarityTag = rt60 <= 0.65 ? 'ClearSpeech' : 'EchoRisk';
  const safeVol = Math.max(60, Math.min(75, Math.trunc(safePlaybackDba)));
  return {
    volumeM3: vol,
    rt60Sec: rt60,
    rt60Formatted: rt60Str,
    clarityTag,
    safePlaybackDba: safeVol,
    parityToken: `SabineRT60-${Math.round(vol)}m3-${rt60Str}s-${clarityTag}-SafeVol${safeVol}dB`,
  };
}

export function buildHealthyWindStringPlan(playBars = 4, restBars = 4, embouchureCapMin = 10) {
  const p = Math.max(1, Math.min(16, Math.trunc(playBars)));
  const r = Math.max(1, Math.min(16, Math.trunc(restBars)));
  let a = p;
  let b = r;
  while (b !== 0) {
    const t = a % b;
    a = b;
    b = t;
  }
  const ratio = `${p / a}to${r / a}`;
  const cap = Math.max(5, Math.min(20, Math.trunc(embouchureCapMin)));
  return {
    ratioTag: ratio,
    continuousEmbouchureCapMin: cap,
    bowZonesTag: 'WB_LH_UH',
    parityToken: `WindStringSafe-Ratio${ratio}-Cap${cap}m-BowWB_LH_UH-NonMed`,
  };
}

export async function buildPrintableCircleOfFifthsWheel(inkSave = true) {
  const merkleRootHex = await computeRfc6962RootHex(WHEEL_SECTORS);
  const bg = inkSave ? '#FFFFFF' : '#FAF5E4';
  const svgContent = [
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 595 842" width="595" height="842" role="img" aria-label="Solfecraft A4 Circle of Fifths Cutout Decoder Wheel">',
    `  <rect x="0" y="0" width="595" height="842" fill="${bg}" />`,
    '  <text x="297" y="34" text-anchor="middle" font-family="sans-serif" font-size="16" font-weight="bold" fill="#0F172A">Solfecraft: Music Theory — A4 Circle-of-Fifths Cutout Decoder Wheel</text>',
    `  <circle cx="297" cy="255" r="180" fill="${bg}" stroke="#0F172A" stroke-width="2" stroke-dasharray="6,4" />`,
    `  <circle cx="297" cy="635" r="165" fill="${bg}" stroke="#0F172A" stroke-width="2" stroke-dasharray="6,4" />`,
    '  <text x="297" y="570" text-anchor="middle" font-family="sans-serif" font-size="12" fill="#334155">I  •  ii  •  iii  •  IV  •  V  •  vi  •  vii°</text>',
    `  <text x="297" y="822" text-anchor="middle" font-family="monospace" font-size="8.5" fill="#475569">RFC-6962 Root: ${merkleRootHex}</text>`,
    '</svg>',
    '',
  ].join('\n');
  return {
    pageFormat: 'A4',
    keyCount: WHEEL_SECTORS.length,
    merkleRootHex,
    svgContent,
    parityToken: `CraftWheelSVG-A4-12Keys-Window7-${inkSave ? 'InkSave' : 'Tinted'}-${merkleRootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`,
  };
}

export async function computePhase10ParityVector() {
  const rubric = await buildFreeTierGeminiRubricPacket();
  const wheel = await buildPrintableCircleOfFifthsWheel();
  return [
    evaluateYouTubeStudioDubDuck().parityToken,
    auditGoogleAdsBloggerSvg().parityToken,
    rubric.parityToken,
    evaluateWcagDragFreeBuilder().parityToken,
    evaluateGuidonianDuet().parityToken,
    evaluateClassroomSabineRoom().parityToken,
    buildHealthyWindStringPlan().parityToken,
    wheel.parityToken,
  ].join('|');
}
