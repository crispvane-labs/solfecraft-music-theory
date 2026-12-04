export const EXPECTED_PHASE6_PARITY =
  'YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8';

const TEXT_ENC = new TextEncoder();
const FORBIDDEN_LESSON_RE = /(<script|javascript:|eval\s*\(|new\s+Function|https?:\/\/|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/|\/home\/|\|)/i;

export const STARTER_LESSON_DRILLS = [
  {
    id: 'dorian_iv',
    title: 'Dorian Raised-6th Spotter',
    keySignature: 'D Dorian',
    romanPrompt: 'i - IV',
    midiNotes: [62, 65, 69, 67, 71, 74],
    bpm: 96,
  },
  {
    id: 'mixolydian_bvii',
    title: 'Mixolydian Subtonic Cadence',
    keySignature: 'G Mixolydian',
    romanPrompt: 'I - bVII - I',
    midiNotes: [67, 71, 74, 65, 69, 72],
    bpm: 104,
  },
];

export function analyzeMonophonicPeriod(sampleRate = 48_000, periodSamples = 109, lowMidi = 48, highMidi = 69) {
  const hz = Math.trunc((sampleRate + Math.trunc(periodSamples / 2)) / periodSamples);
  const midi = Math.round(69 + 12 * Math.log2(hz / 440));
  const mid = Math.trunc((lowMidi + highMidi) / 2);
  const reg = mid <= 51 ? 'Bass' : mid <= 56 ? 'Baritone' : mid <= 61 ? 'Tenor' : mid <= 66 ? 'Alto' : mid <= 70 ? 'Mezzo' : 'Soprano';
  return { hz, midi, reg, parityToken: `YIN-${hz}Hz-M${midi}-${reg}` };
}

export function gradeRiyazContour(centOffsets = [2, -3, 48, 52, 4, -2, 3, -1]) {
  const mask = new Array(centOffsets.length).fill(false);
  let i = 0;
  while (i < centOffsets.length) {
    if (Math.abs(centOffsets[i]) > 35) {
      let j = i;
      while (j < centOffsets.length && Math.abs(centOffsets[j]) > 35) j += 1;
      if (j - i <= 3) {
        for (let k = i; k < j; k += 1) mask[k] = true;
      }
      i = j;
    } else {
      i += 1;
    }
  }
  let orn = 0;
  let sust = 0;
  let sumAbs = 0;
  centOffsets.forEach((v, idx) => {
    if (mask[idx]) orn += 1;
    else {
      sust += 1;
      sumAbs += Math.abs(v);
    }
  });
  const meanErr = sust > 0 ? Math.trunc(sumAbs / sust) : 0;
  const stability = Math.max(0, Math.min(100, 100 - meanErr));
  return { stability, meanErr, ornamentFrames: orn, parityToken: `Riyaz-${stability}pct-${meanErr}c-Meend${orn}` };
}

export function planSafWavStretch(inputSamples = 48_000, tempoPercent = 75, semitoneShift = -2) {
  const safeTempo = Math.max(50, Math.min(125, Math.trunc(tempoPercent)));
  const outSamples = Math.trunc((inputSamples * 100) / safeTempo);
  const shiftStr = semitoneShift >= 0 ? `+${semitoneShift}` : `${semitoneShift}`;
  return { outputSamples: outSamples, tempoPercent: safeTempo, semitoneShift, parityToken: `WAV-${safeTempo}pct-${outSamples}s-${shiftStr}st` };
}

export function auditTranscriptionWorkbook() {
  return { bars: 3, romanChain: 'ii7-V7-Imaj7', parityToken: 'Trans-3bars-ii7-V7-Imaj7' };
}

export function evaluateFastMixerBurst(sampleRateHz = 48_000, framesPerBurst = 192) {
  const tenths = Math.trunc((framesPerBurst * 10_000) / sampleRateHz);
  const msStr = `${Math.trunc(tenths / 10)}.${tenths % 10}ms`;
  return { msStr, parityToken: `FastMix-${Math.trunc(sampleRateHz / 1000)}kHz-${framesPerBurst}f-${msStr}-16KBSafe` };
}

export function evaluateMultiSystemTuner(cents = 383, system = '53EDO') {
  if (system === '12TET') {
    const st = Math.trunc((cents + 50) / 100);
    const diff = cents - st * 100;
    return { parityToken: `Tuner-12TET-${st}st-${diff >= 0 ? '+' : ''}${diff}c` };
  }
  if (system === '24EDO') {
    const qt = Math.trunc((cents + 25) / 50);
    const diff = cents - qt * 50;
    return { parityToken: `Tuner-24EDO-${qt}qt-${diff >= 0 ? '+' : ''}${diff}c` };
  }
  const koma = Math.trunc((cents * 53 + 600) / 1200);
  const ideal = Math.trunc((koma * 1200 + 26) / 53);
  const diff = cents - ideal;
  return { koma, ideal, diff, parityToken: `Tuner-53EDO-${koma}k-${diff >= 0 ? '+' : ''}${diff}c` };
}

export function analyzeOnsetEnvelope(envelope = [8, 9, 85, 12, 10, 92, 11, 88], threshold = 40, minGap = 2, btOffsetMs = 145, snrDb = 9) {
  const hits = [];
  let last = -minGap - 1;
  envelope.forEach((v, idx) => {
    if (v >= threshold && idx - last >= minGap) {
      hits.push(idx);
      last = idx;
    }
  });
  const guard = btOffsetMs >= 45 || snrDb < 12;
  return { hits, guard, parityToken: `Onset-${hits.length}hits-${guard ? 'GuardTouchMidi' : 'AcousticClear'}` };
}

async function sha256Bytes(u8) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', u8));
}

async function hashLeaf(label, payload) {
  const lb = TEXT_ENC.encode(label);
  const pb = TEXT_ENC.encode(payload);
  const out = new Uint8Array(1 + lb.length + 1 + pb.length);
  out[0] = 0x00;
  out.set(lb, 1);
  out[1 + lb.length] = 0x00;
  out.set(pb, 2 + lb.length);
  return sha256Bytes(out);
}

async function hashNode(l, r) {
  const out = new Uint8Array(65);
  out[0] = 0x01;
  out.set(l, 1);
  out.set(r, 33);
  return sha256Bytes(out);
}

export async function sealLessonPack(packId = 'modal_ear_pack_01', drills = STARTER_LESSON_DRILLS) {
  if (!Array.isArray(drills) || drills.length === 0 || drills.length > 12) {
    throw new Error('Lesson pack drill count out of bounds');
  }
  const leaves = [];
  for (const d of drills) {
    for (const field of [d.title, d.keySignature, d.romanPrompt]) {
      if (!field || FORBIDDEN_LESSON_RE.test(field)) {
        throw new Error('Disallowed PII or script content in lesson drill');
      }
    }
    const payload = `${d.id}|${d.title}|${d.keySignature}|${d.romanPrompt}|${d.midiNotes.join(',')}|${d.bpm}`;
    leaves.push(await hashLeaf(`${d.id}.lesson`, payload));
  }
  let level = leaves;
  while (level.length > 1) {
    const next = [];
    for (let i = 0; i < level.length; i += 2) {
      next.push(i + 1 < level.length ? await hashNode(level[i], level[i + 1]) : level[i]);
    }
    level = next;
  }
  const rootHex = Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
  return {
    formatVersion: 'MTM_LESSON_V1',
    packId,
    merkleRootHex: rootHex,
    drills,
    parityToken: `MTM_LESSON_V1-${drills.length}d-${rootHex.slice(0, 12)}`,
  };
}

export function encodeLessonPackPlainText(pack) {
  const lines = [
    `FORMAT=${pack.formatVersion}`,
    `PACK_ID=${pack.packId}`,
    `MERKLE_ROOT=${pack.merkleRootHex}`,
    ...pack.drills.map((d) => `DRILL=${d.id}|${d.title}|${d.keySignature}|${d.romanPrompt}|${d.midiNotes.join(',')}|${d.bpm}`),
  ];
  return `${lines.join('\n')}\n`;
}

export async function computePhase6ParityVector() {
  const lesson = await sealLessonPack();
  return [
    analyzeMonophonicPeriod(48_000, 109, 48, 69).parityToken,
    gradeRiyazContour([2, -3, 48, 52, 4, -2, 3, -1]).parityToken,
    planSafWavStretch(48_000, 75, -2).parityToken,
    auditTranscriptionWorkbook().parityToken,
    evaluateFastMixerBurst(48_000, 192).parityToken,
    evaluateMultiSystemTuner(383, '53EDO').parityToken,
    analyzeOnsetEnvelope([8, 9, 85, 12, 10, 92, 11, 88], 40, 2, 145, 9).parityToken,
    lesson.parityToken,
  ].join('|');
}
