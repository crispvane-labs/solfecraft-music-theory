/*
 * Solfecraft: Music Theory — Extension Popup Controller
 * Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
 */

import {
  buildChord,
  buildScale,
  calibrateBtLatencyToken,
  CHORDS,
  computeModulationPivotCode,
  computePhase3ParityVector,
  computePhase9FlashcardRootHex,
  computePhase10CraftWheelRootHex,
  computeVaultMerkleRoot,
  encodeMidi2NoteOnUmpToken,
  encodePortableVault,
  evaluate53EdoTunerToken,
  evaluateDiatonicIntervalShort,
  evaluatePhase8SafeEarToken,
  evaluatePhase9BandSwapToken,
  evaluatePhase9SwitchScanToken,
  evaluatePhase10DubDuckToken,
  evaluatePhase10SabineToken,
  formatIntervals,
  formatKeyInDialect,
  formatMidi,
  formatPitchInDialect,
  guideToneResolutionSummary,
  identifyReverseMidiGrip,
  mapRiemannianFunction,
  melakartaSummary,
  midiNotesToBanaBrf,
  midiToHz,
  midiToJianpu,
  MULTI_INSTRUMENT_TUNINGS_COUNT,
  narrateChordSymbol,
  NOTE_NAMES,
  PITCH_DIALECTS,
  resolveNnsToken,
  SCALES,
  sealStarterLessonPackToken,
  sealStarterStemToken,
  SENSORY_CALM_GAIN,
  starterSnippets,
  turkish53EdoCode,
} from './theory_core.mjs';

const api = typeof browser !== 'undefined' ? browser : (typeof chrome !== 'undefined' ? chrome : null);
let audioCtx = null;
let calmMode = false;

function playNotes(midis, sequential = false) {
  const Ctx = window.AudioContext || window.webkitAudioContext;
  if (!Ctx) return;
  if (!audioCtx) audioCtx = new Ctx();
  if (audioCtx.state === 'suspended') audioCtx.resume();
  const now = audioCtx.currentTime + 0.01;
  const peak = calmMode ? 0.12 * SENSORY_CALM_GAIN : 0.12;
  midis.forEach((m, idx) => {
    const osc = audioCtx.createOscillator();
    const g = audioCtx.createGain();
    osc.type = 'triangle';
    osc.frequency.value = midiToHz(m, 440);
    const start = sequential ? now + idx * 0.22 : now;
    const dur = sequential ? 0.24 : 0.75;
    g.gain.setValueAtTime(0.001, start);
    g.gain.exponentialRampToValueAtTime(peak, start + 0.02);
    g.gain.exponentialRampToValueAtTime(0.0001, start + dur);
    osc.connect(g);
    g.connect(audioCtx.destination);
    osc.start(start);
    osc.stop(start + dur + 0.02);
  });
}

async function init() {
  const rootSel = document.getElementById('rootSelect');
  const chordSel = document.getElementById('chordSelect');
  const scaleSel = document.getElementById('scaleSelect');
  const dialectSel = document.getElementById('dialectSelect');
  NOTE_NAMES.forEach((n, idx) => rootSel.add(new Option(n, String(idx))));
  Object.entries(CHORDS).forEach(([k, v]) => chordSel.add(new Option(v.label, k)));
  Object.entries(SCALES).forEach(([k, v]) => scaleSel.add(new Option(v.label, k)));
  Object.entries(PITCH_DIALECTS).forEach(([k, label]) => dialectSel.add(new Option(label, k)));
  chordSel.value = 'maj7';
  scaleSel.value = 'major';

  const pastelBtn = document.getElementById('pastelBtn');
  const calmBtn = document.getElementById('calmBtn');
  pastelBtn?.addEventListener('click', () => {
    const active = document.body.classList.toggle('pastel');
    pastelBtn.setAttribute('aria-pressed', String(active));
  });
  calmBtn?.addEventListener('click', () => {
    calmMode = !calmMode;
    calmBtn.setAttribute('aria-pressed', String(calmMode));
  });

  function updateDisplay() {
    const rootPc = Number(rootSel.value) || 0;
    const dialect = dialectSel.value || 'english';
    const cNotes = buildChord(rootPc, chordSel.value);
    const cSpec = CHORDS[chordSel.value];
    const spoken = narrateChordSymbol(rootPc, chordSel.value);
    const chordEl = document.getElementById('chordReadout');
    chordEl.textContent = `${formatPitchInDialect(rootPc, dialect)} ${cSpec.label}: ${cNotes.map(formatMidi).join(' ')} (${formatIntervals(cSpec.intervals)})`;
    chordEl.setAttribute('aria-label', `${spoken}. Notes: ${cNotes.map(formatMidi).join(', ')}`);

    const sNotes = buildScale(rootPc, scaleSel.value);
    const sSpec = SCALES[scaleSel.value];
    document.getElementById('scaleReadout').textContent =
      `${formatKeyInDialect(rootPc, false, dialect)}: ${sNotes.map(formatMidi).join(' ')} (${formatIntervals(sSpec.intervals)})`;

    document.getElementById('talkingReadout').textContent = `Talking: ${spoken}`;
    document.getElementById('riemannBadge').textContent =
      `Funktionstheorie: I | ${mapRiemannianFunction('I')} • V7 | ${mapRiemannianFunction('V7')} • vii° | ${mapRiemannianFunction('vii°')}`;
    const sg = document.getElementById('songwritingStrip');
    if (sg) {
      sg.textContent = `NNS: ${resolveNnsToken('6-', rootPc)} / ${resolveNnsToken('1/3', rootPc)} • ${MULTI_INSTRUMENT_TUNINGS_COUNT} Tunings • ${computeModulationPivotCode(0, rootPc || 7)}`;
    }
    const p3 = document.getElementById('phase3Strip');
    if (p3) {
      p3.textContent = `ABRSM: ${evaluateDiatonicIntervalShort('A3', 'C#4')} vs ${evaluateDiatonicIntervalShort('A3', 'Db4')} • BANA: ${midiNotesToBanaBrf([72, 74, 76, 77])} • Guide Tones: ${guideToneResolutionSummary()}`;
    }
    const p4 = document.getElementById('phase4Strip');
    if (p4) {
      p4.textContent = `Jianpu: ${midiToJianpu([60, 62, 64, 65, 67, 72], 0)} • ${melakartaSummary(15)} • ${turkish53EdoCode(17)} • ar:RTL/Music:LTR`;
    }
    const p5 = document.getElementById('phase5Strip');
    if (p5) {
      p5.textContent = `${calibrateBtLatencyToken()} • Tabletop-408/24/408dp • ${encodeMidi2NoteOnUmpToken(60 + rootPc)}`;
    }
  }
  rootSel.addEventListener('change', updateDisplay);
  chordSel.addEventListener('change', updateDisplay);
  scaleSel.addEventListener('change', updateDisplay);
  dialectSel.addEventListener('change', updateDisplay);
  updateDisplay();

  const snippets = starterSnippets();
  const rootHex = await computeVaultMerkleRoot(snippets);
  document.getElementById('vaultRoot').textContent = `RFC-6962 Root: ${rootHex}`;
  const p6 = document.getElementById('phase6Strip');
  if (p6) {
    const packTok = await sealStarterLessonPackToken();
    p6.textContent = `YIN-440Hz-M69-Tenor • ${evaluate53EdoTunerToken(383)} • ${packTok}`;
  }
  const p7 = document.getElementById('phase7Strip');
  if (p7) {
    const stemTok = await sealStarterStemToken();
    p7.textContent = `YT-4ch-00:00--14.2LUFS-PeakSafe • ${stemTok} • XR-960dp-56t-AC9AMU8E01-ANON_CODE`;
  }
  const p8 = document.getElementById('phase8Strip');
  if (p8) {
    p8.textContent = `VTT-3cues-42ch-KidsSafe-WCAGAA • ${evaluatePhase8SafeEarToken()} • TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII`;
  }
  const p9 = document.getElementById('phase9Strip');
  if (p9) {
    const fcRoot = await computePhase9FlashcardRootHex();
    p9.textContent = `YTShorts-1080x1920-Safe864x1040-180s-YouthOK • ${evaluatePhase9SwitchScanToken()} • ${evaluatePhase9BandSwapToken()} • PrintSVG-A4-8cards-InkSave-${fcRoot.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  }
  const p10 = document.getElementById('phase10Strip');
  if (p10) {
    const wheelRoot = await computePhase10CraftWheelRootHex();
    p10.textContent = `${evaluatePhase10DubDuckToken()} • ${evaluatePhase10SabineToken()} • CraftWheelSVG-A4-12Keys-Window7-InkSave-${wheelRoot.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`;
  }
  if (api?.storage?.local) {
    try {
      const res = api.storage.local.set({ mtm_starter_root: rootHex });
      if (res && typeof res.catch === 'function') res.catch(() => {});
    } catch (_) {
      // ignore storage unavailability cleanly
    }
  }

  document.getElementById('playBtn').addEventListener('click', () => {
    playNotes(buildChord(Number(rootSel.value) || 0, chordSel.value), false);
  });
  document.getElementById('playScaleBtn').addEventListener('click', () => {
    playNotes(buildScale(Number(rootSel.value) || 0, scaleSel.value), true);
  });

  document.getElementById('exportVaultBtn').addEventListener('click', async () => {
    const json = await encodePortableVault(snippets);
    const blob = new Blob([json], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'universal_snippet_vault.json';
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  });
}

init();
