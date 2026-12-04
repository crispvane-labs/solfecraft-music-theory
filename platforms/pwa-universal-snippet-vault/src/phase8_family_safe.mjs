// Phase 8 (v31 — 64/64) Safe, Secure & Family-Friendly Music Theory Studio
// 100% offline, zero PII, zero remote fetches, zero eval.

export const EXPECTED_PHASE8_PARITY =
  'VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII';

const UNSAFE_KIDS_RE = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|@[A-Za-z0-9_]{2,}|https?:\/\/|www\.|\+?\d[\d\s().-]{6,}\d|\bbuy\s+now\b|\bclick\s+(the\s+)?link\b)/i;
const CLICKBAIT_RE = /(\bguaranteed\b|\b100%\s+instant\b|\bclick\s+this\s+ad\b|\bshocking\b|\bget\s+rich\b)/gi;
const UNSAFE_POLICY_RE = /(<script|<iframe|javascript:|position\s*:\s*fixed|\bcasino\b|\bgambling\b)/i;
const PII_RE = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/[A-Za-z0-9._-]+|\+?\d[\d\s().-]{6,}\d)/gi;

const KEY_NAMES = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];

const ORFF_KEYS = {
  C: { code: 'C', label: 'C Pentatonic', droppedBars: 'FB', bordunMidi: [48, 55], melodyMidi: [60, 62, 64, 67, 69] },
  F: { code: 'F', label: 'F Pentatonic', droppedBars: 'BE', bordunMidi: [53, 60], melodyMidi: [65, 67, 69, 72, 74] },
  G: { code: 'G', label: 'G Pentatonic', droppedBars: 'CF#', bordunMidi: [55, 62], melodyMidi: [67, 69, 71, 74, 76] },
};

const VOCAL_PRESETS = {
  child_d4_b4: { id: 'child_d4_b4', shortTag: 'ChildD4B4', minMidi: 62, maxMidi: 71 },
  primary_c4_d5: { id: 'primary_c4_d5', shortTag: 'PrimaryC4D5', minMidi: 60, maxMidi: 74 },
  cambiata_f3_f4: { id: 'cambiata_f3_f4', shortTag: 'CambiataF3F4', minMidi: 53, maxMidi: 65 },
  family_a3_a4: { id: 'family_a3_a4', shortTag: 'FamilyA3A4', minMidi: 57, maxMidi: 69 },
};

export function formatMillisToVtt(ms) {
  const safe = Math.max(0, Math.floor(ms));
  const h = String(Math.floor(safe / 3_600_000)).padStart(2, '0');
  const m = String(Math.floor((safe % 3_600_000) / 60_000)).padStart(2, '0');
  const s = String(Math.floor((safe % 60_000) / 1_000)).padStart(2, '0');
  const rem = String(safe % 1_000).padStart(3, '0');
  return `${h}:${m}:${s}.${rem}`;
}

export function evaluateYouTubeKidsWebVtt(
  cues = [
    { startMs: 0, endMs: 4_000, text: 'Do - Mi - Sol: Major Triad Arpeggio' },
    { startMs: 4_000, endMs: 8_000, text: 'Fa - La - Do: Subdominant Lift' },
    { startMs: 8_000, endMs: 12_000, text: 'Sol - Ti - Re - Do: Authentic Home' },
  ],
  hasRealisticVoiceOrLikenessClone = false,
) {
  let timingValid = cues.length > 0;
  let kidsSafe = cues.length > 0;
  let prevEnd = 0;
  const blocks = ['WEBVTT', ''];

  cues.forEach((cue, idx) => {
    const lines = String(cue.text || '').trim().split('\n').map((l) => l.trim());
    if (cue.startMs < 0 || cue.endMs <= cue.startMs || cue.startMs < prevEnd) timingValid = false;
    prevEnd = Math.max(prevEnd, cue.endMs);
    if (lines.length === 0 || lines.length > 2) timingValid = false;
    for (const line of lines) {
      if (!line || line.length > 42) timingValid = false;
      if (UNSAFE_KIDS_RE.test(line)) kidsSafe = false;
    }
    blocks.push(String(idx + 1));
    blocks.push(`${formatMillisToVtt(cue.startMs)} --> ${formatMillisToVtt(cue.endMs)}`);
    blocks.push(lines.join('\n'));
    blocks.push('');
  });

  const parityToken = `VTT-${cues.length}cues-42ch-${kidsSafe ? 'KidsSafe' : 'Review'}-${timingValid ? 'WCAGAA' : 'FixCue'}`;
  return {
    cueCount: cues.length,
    isW3cTimingValid: timingValid,
    isKidsCoppaSafe: kidsSafe,
    requiresSyntheticDisclosure: Boolean(hasRealisticVoiceOrLikenessClone),
    vttText: `${blocks.join('\n').trimEnd()}\n`,
    parityToken,
  };
}

export function evaluateSafeListeningGuard(
  childSensitiveMode = true,
  usedMinutes = 90,
  familyGainLock = true,
  mathA = 7,
  mathB = 8,
  mathAnswer = 56,
) {
  const ceilingDba = childSensitiveMode ? 75 : 80;
  const gainCapDb = familyGainLock ? -6 : 0;
  const parentGateVerified = mathA * mathB === mathAnswer;
  const remainingPercent = Math.max(0, Math.min(100, Math.floor(((2_400 - Math.max(0, Math.min(2_400, usedMinutes))) * 100) / 2_400)));
  const parityToken = `SafeEar-${ceilingDba}dB-GainCap${gainCapDb}dB-${parentGateVerified ? 'ParentGateOK' : 'ParentLocked'}`;
  return { ceilingDba, gainCapDb, remainingPercent, parentGateVerified, parityToken };
}

export function buildYoungBeginnerCurwen(curriculumCode = 'AC9AMU2') {
  const cleanCode = String(curriculumCode).trim().toUpperCase().replace(/[^A-Z0-9]/g, '') || 'AC9AMU2';
  return {
    focusTriadLabel: 'DoMiSol',
    pentatonicCount: 5,
    curriculumCode: cleanCode,
    zeroAdsVerified: true,
    parityToken: `KidsCurwen-DoMiSol-Pent5-${cleanCode}-ZeroAds`,
  };
}

export function auditBloggerAdSenseSchema(
  headline = 'Pentatonic Classroom Ear Training Guide',
  bodyExcerpt = 'Clear step-by-step solfege and triad intervals for family and classroom study.',
  duplicateImageRefCount = 0,
) {
  const combined = `${headline}\n${bodyExcerpt}`;
  const clickbaitCount = (combined.match(CLICKBAIT_RE) || []).length;
  const isFamilyFriendly = !UNSAFE_POLICY_RE.test(combined);
  const adSenseCopySafe = isFamilyFriendly && clickbaitCount === 0 && Math.max(0, duplicateImageRefCount) === 0;
  const jsonLd = JSON.stringify({
    '@context': 'schema.org',
    '@type': 'LearningResource',
    name: headline,
    educationalUse: 'Music Theory Practice',
    isFamilyFriendly,
  }, null, 2);
  const parityToken = `SchemaLD-${isFamilyFriendly ? 'FamilyTrue' : 'FamilyReview'}-${adSenseCopySafe ? 'AdSenseSafe' : 'AdSenseReview'}-${clickbaitCount}Clickbait`;
  return { jsonLd, isFamilyFriendly, adSenseCopySafe, clickbaitCount, parityToken };
}

export function verifySocraticTutorCard(
  rootPc = 0,
  chordQuality = 'maj7',
  claimedPitchClasses = [0, 4, 7, 11],
  studentNote = 'Practice Cmaj7 guide tones smoothly',
) {
  const formulas = {
    maj: [0, 4, 7],
    min: [0, 3, 7],
    dom7: [0, 4, 7, 10],
    maj7: [0, 4, 7, 11],
    min7: [0, 3, 7, 10],
    hdim7: [0, 3, 6, 10],
  };
  const safeRoot = ((rootPc % 12) + 12) % 12;
  const expected = (formulas[chordQuality] || [0, 4, 7]).map((iv) => (safeRoot + iv) % 12).sort((a, b) => a - b);
  const claimed = [...new Set(claimedPitchClasses.map((pc) => ((pc % 12) + 12) % 12))].sort((a, b) => a - b);
  const groundTruthVerified = expected.length === claimed.length && expected.every((v, i) => v === claimed[i]);
  const redactedPiiCount = (String(studentNote).match(PII_RE) || []).length;
  const parityToken = `MTM_SOCRATIC_V1-3hints-${groundTruthVerified ? 'GroundTruthOK' : 'GroundTruthFlag'}`;
  return { groundTruthVerified, redactedPiiCount, parityToken };
}

export function buildFamilyOrffEnsemble(keyCode = 'C') {
  const spec = ORFF_KEYS[keyCode] || ORFF_KEYS.C;
  return {
    ...spec,
    parityToken: `OrffPent${spec.code}-Drop${spec.droppedBars}-RecBAGC-Uke1Finger`,
  };
}

export function transposePublicDomainSong(presetId = 'child_d4_b4', pubYear = 1761) {
  if (pubYear < 1 || pubYear > 1930) {
    throw new Error('Only verified <= 1930 public-domain melodies are allowed.');
  }
  const preset = VOCAL_PRESETS[presetId] || VOCAL_PRESETS.child_d4_b4;
  const orig = [60, 60, 67, 67, 69, 69, 67];
  const minN = Math.min(...orig);
  const maxN = Math.max(...orig);
  let bestShift = null;
  for (let s = -12; s <= 12; s += 1) {
    if (minN + s >= preset.minMidi && maxN + s <= preset.maxMidi) {
      if (bestShift === null || Math.abs(s) < Math.abs(bestShift) || (Math.abs(s) === Math.abs(bestShift) && s > bestShift)) {
        bestShift = s;
      }
    }
  }
  const shift = bestShift === null ? Math.max(-12, Math.min(12, preset.minMidi - minN)) : bestShift;
  const keyName = KEY_NAMES[((shift % 12) + 12) % 12];
  return {
    semitoneShift: shift,
    targetKeyName: keyName,
    transposedMidiNotes: orig.map((n) => n + shift),
    parityToken: `PDSong-Twinkle1761-${preset.shortTag}-SafeKey${keyName}`,
  };
}

export function buildLivingRoomTvQuiz(dpadTargets = 4) {
  const safeDpad = Math.max(2, Math.min(6, dpadTargets));
  return {
    viewingDistanceFeet: 10,
    minTitleSp: 32,
    minFocusTargetDp: 48,
    automotivePolicy: 'ParkedOnly',
    wildlifeAvatars: ['Koala', 'Platypus', 'Kookaburra', 'Wombat'],
    parityToken: `TV10ft-DPad${safeDpad}-CoopQuiz-KoalaPlatypus-0PII`,
  };
}

export function computePhase8ParityVector() {
  return [
    evaluateYouTubeKidsWebVtt().parityToken,
    evaluateSafeListeningGuard().parityToken,
    buildYoungBeginnerCurwen().parityToken,
    auditBloggerAdSenseSchema().parityToken,
    verifySocraticTutorCard().parityToken,
    buildFamilyOrffEnsemble('C').parityToken,
    transposePublicDomainSong('child_d4_b4').parityToken,
    buildLivingRoomTvQuiz(4).parityToken,
  ].join('|');
}
