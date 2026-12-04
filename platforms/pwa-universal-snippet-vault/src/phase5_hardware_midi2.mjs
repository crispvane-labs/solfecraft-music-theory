export const EXPECTED_PHASE5_PARITY =
  'BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60';

export const AUDIO_ROUTES = {
  bt_a2dp: { shortCode: 'BT', label: 'Bluetooth A2DP', isBluetooth: true, defaultOffsetMs: 145 },
  bt_le: { shortCode: 'BTLE', label: 'Bluetooth LE Audio', isBluetooth: true, defaultOffsetMs: 55 },
  usb: { shortCode: 'USB', label: 'USB-C DAC / Audio', isBluetooth: false, defaultOffsetMs: 12 },
  wired: { shortCode: 'WIRED', label: 'Wired Headset / Aux', isBluetooth: false, defaultOffsetMs: 8 },
  speaker: { shortCode: 'SPK', label: 'Built-In Speaker', isBluetooth: false, defaultOffsetMs: 18 },
};

const PITCH_CLASS_LABELS = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];
const INTERVAL_SPOKEN_NAMES = [
  'perfect unison', 'minor second', 'major second', 'minor third', 'major third',
  'perfect fourth', 'tritone', 'perfect fifth', 'minor sixth', 'major sixth',
  'minor seventh', 'major seventh', 'perfect octave',
];
const WIDGET_DRILLS = [
  { code: 'ii7->V7->I', prompt: 'Resolve Dm7 -> G7 -> ?', answer: 'Cmaj7 (ii7->V7->I)' },
  { code: 'vii°7->I', prompt: 'Resolve F#°7 -> ?', answer: 'G Major (vii°7->I)' },
  { code: 'IV->iv->I', prompt: 'Borrowed minor iv in C?', answer: 'Fm (IV->iv->I)' },
  { code: 'V7/V->V', prompt: 'Secondary dom of G in C?', answer: 'D7 -> G (V7/V->V)' },
  { code: 'bVI->bVII->I', prompt: 'Backdoor cadence in C?', answer: 'Ab -> Bb -> C (bVI->bVII->I)' },
  { code: 'i->V7->i', prompt: 'Harmonic minor V7 in Am?', answer: 'E7 -> Am (i->V7->i)' },
];

export function computeTrimmedLatencyMs(tapDeltasMs) {
  if (!Array.isArray(tapDeltasMs) || tapDeltasMs.length === 0) return 0;
  const clamped = tapDeltasMs.map((v) => Math.max(0, Math.min(450, Math.trunc(v)))).sort((a, b) => a - b);
  const win = clamped.length >= 4 ? clamped.slice(1, clamped.length - 1) : clamped;
  return Math.trunc(win.reduce((s, v) => s + v, 0) / win.length);
}

export function calibrateAudioRoute(routeKey = 'bt_a2dp', tapDeltasMs = [142, 148, 145, 195, 110]) {
  const route = AUDIO_ROUTES[routeKey] || AUDIO_ROUTES.bt_a2dp;
  const offsetMs = tapDeltasMs.length ? computeTrimmedLatencyMs(tapDeltasMs) : route.defaultOffsetMs;
  const muteTapEcho = route.isBluetooth || offsetMs >= 45;
  return {
    route,
    offsetMs,
    muteTapEcho,
    parityToken: `${route.shortCode}-${offsetMs}ms-${muteTapEcho ? 'EchoMute' : 'EchoLive'}`,
  };
}

export function buildTactilePolyrhythm(primary = 3, secondary = 2, cycleSteps = 6, silentMode = true) {
  const s1 = Math.max(1, Math.trunc(cycleSteps / primary));
  const s2 = Math.max(1, Math.trunc(cycleSteps / secondary));
  const active = [];
  for (let i = 0; i < cycleSteps; i += 1) {
    if (i % s1 === 0 || i % s2 === 0) active.push(i);
  }
  return {
    active,
    parityToken: `${primary}x${secondary}-${active.join(',')}-${silentMode ? 'HapticSilent' : 'HapticHybrid'}`,
  };
}

export function solveFoldableTabletop(totalHeightDp = 840, hingeTopDp = 408, hingeBottomDp = 432, isHalfOpened = true) {
  if (!isHalfOpened) {
    return { primaryPaneDp: totalHeightDp, hingeGutterDp: 0, secondaryPaneDp: 0, parityToken: `Flat-${totalHeightDp}/0/0dp` };
  }
  const gutter = Math.max(0, hingeBottomDp - hingeTopDp);
  const lower = Math.max(0, totalHeightDp - hingeBottomDp);
  return {
    primaryPaneDp: hingeTopDp,
    hingeGutterDp: gutter,
    secondaryPaneDp: lower,
    parityToken: `Tabletop-${hingeTopDp}/${gutter}/${lower}dp`,
  };
}

export function anchorStylusPoint(
  xPx = 300,
  measureStartPx = 100,
  measureWidthPx = 400,
  beatsPerBar = 4,
  yPx = 140,
  middleCYpx = 160,
  halfSpacePx = 5,
  hubSlot = 2,
) {
  const dx = Math.max(0, Math.min(measureWidthPx, xPx - measureStartPx));
  const beatTenths = Math.trunc((dx * beatsPerBar * 10) / measureWidthPx);
  const staffOffset = Math.trunc((middleCYpx - yPx) / halfSpacePx);
  const hubKey = PITCH_CLASS_LABELS[(((hubSlot % 12) + 12) % 12 * 7) % 12];
  const beatStr = `${Math.trunc(beatTenths / 10)}.${beatTenths % 10}`;
  const signedStaff = staffOffset >= 0 ? `+${staffOffset}` : `${staffOffset}`;
  return {
    beatTenths,
    staffOffset,
    hubKey,
    parityToken: `Stylus-B${beatStr}-S${signedStaff}-Hub${hubKey}`,
  };
}

export function evaluateWakeSafeSession(active = true, elapsedMs = 900_000, bpm = 80, capMinutes = 45) {
  const capMs = capMinutes * 60_000;
  const capped = Math.min(Math.max(0, elapsedMs), capMs);
  const beats = Math.trunc((capped * bpm) / 60_000);
  return {
    keepScreenOn: active && elapsedMs < capMs,
    beats,
    parityToken: `Wake${capMinutes}m-${beats}b`,
  };
}

export function buildCommuterCycle(intervalSemitones = 8, thinkPauseSec = 4) {
  const clamped = Math.max(0, Math.min(12, Math.trunc(intervalSemitones)));
  const name = INTERVAL_SPOKEN_NAMES[clamped];
  return {
    spokenIntervalName: name,
    parityToken: `Commuter-${thinkPauseSec}s-${name}`,
  };
}

export function selectHomeWidgetMicroDrill(epochDay = 20791, dueWeakSpotCount = 3) {
  const idx = ((epochDay % WIDGET_DRILLS.length) + WIDGET_DRILLS.length) % WIDGET_DRILLS.length;
  const drill = WIDGET_DRILLS[idx];
  return {
    ...drill,
    dueWeakSpotCount,
    parityToken: `Widget-Due${dueWeakSpotCount}-${drill.code}`,
  };
}

export function encodeMidi2NoteOnUmp(group = 0, channel = 0, note = 60, velocity16 = 0xc000) {
  const w0 = (((0x4 << 28) | ((group & 0xf) << 24) | (0x9 << 20) | ((channel & 0xf) << 16) | ((note & 0x7f) << 8)) >>> 0);
  const w1 = (((velocity16 & 0xffff) << 16) >>> 0);
  const hex = w0.toString(16).toUpperCase().padStart(8, '0') + w1.toString(16).toUpperCase().padStart(8, '0');
  const decodedNote = (w0 >>> 8) & 0x7f;
  return {
    word0: w0,
    word1: w1,
    hex,
    decodedNote,
    parityToken: `UMP64-${hex}-N${decodedNote}`,
  };
}

export function computePhase5ParityVector() {
  return [
    calibrateAudioRoute('bt_a2dp', [142, 148, 145, 195, 110]).parityToken,
    buildTactilePolyrhythm(3, 2, 6, true).parityToken,
    solveFoldableTabletop(840, 408, 432, true).parityToken,
    anchorStylusPoint(300, 100, 400, 4, 140, 160, 5, 2).parityToken,
    evaluateWakeSafeSession(true, 900_000, 80, 45).parityToken,
    buildCommuterCycle(8, 4).parityToken,
    selectHomeWidgetMicroDrill(20791, 3).parityToken,
    encodeMidi2NoteOnUmp(0, 0, 60, 0xc000).parityToken,
  ].join('|');
}
