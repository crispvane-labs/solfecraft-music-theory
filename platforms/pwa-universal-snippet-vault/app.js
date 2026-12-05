import {
  buildChordMidi,
  buildScaleMidi,
  CHORD_FORMULAS,
  formatMidiNote,
  midiToHz,
  NOTE_NAMES_SHARP,
  SCALE_FORMULAS,
} from './src/music_core.mjs';
import {
  decodeAndVerifyVault,
  defaultStarterSnippets,
  encodeVault,
  computeVaultMerkleRootHex,
} from './src/vault_codec.mjs';
import {
  encodeNotesToMidi,
  encodeNotesToMusicXml,
} from './src/midi_xml_writer.mjs';
import {
  CVD_PRESETS,
  CVD_SHAPE_SYMBOLS,
  diagnoseChordConfusion,
  envelopeGainForCalm,
  formatDurationTerm,
  formatKeyInDialect,
  formatPitchInDialect,
  formatRiemannDual,
  narrateChordSymbol,
  PITCH_DIALECTS,
  sm2Review,
} from './src/phase1_pedagogy.mjs';
import {
  computeKeysLockModulation,
  dawExportMidiHeader,
  ghostPulseRatio,
  identifyReverseMidiGrip,
  mirrorFretColumn,
  MULTI_INSTRUMENT_TUNINGS,
  resolveNnsToken,
  RHYTHM_SOLFEGE_PATTERNS,
  transposeFakebookSequence,
  transposeMelodyToVocalRange,
} from './src/phase2_songwriting.mjs';
import {
  banaBrfToMidiNotes,
  CLEAN_SATB_CHORALE,
  computeMsnReflowLayout,
  decodePerkinsDots,
  evaluateAbrsmScore,
  evaluateApHybridScore,
  evaluateDiatonicInterval,
  exportAnonymousClassroomCsv,
  FAULTY_SATB_CHORALE,
  gradeSatbProgression,
  guideToneResolutionSummary,
  midiNotesToBanaBrf,
  rcmFrenchTerm,
} from './src/phase3_exams_braille.mjs';
import {
  exportPersianScalaScl,
  formatBhatkhandeSwaras,
  formatEasternArabicDigits,
  hybridRtlIsolationBadge,
  japaneseScaleParityToken,
  melakartaByNumber,
  midiToJianpu,
  persianDastgahSummary,
  tanpuraPresetCode,
  teentalSummary,
  TEN_THAATS,
  turkish53EdoCode,
} from './src/phase4_global_musicology.mjs';
import {
  anchorStylusPoint,
  buildCommuterCycle,
  buildTactilePolyrhythm,
  calibrateAudioRoute,
  encodeMidi2NoteOnUmp,
  evaluateWakeSafeSession,
  selectHomeWidgetMicroDrill,
  solveFoldableTabletop,
} from './src/phase5_hardware_midi2.mjs';
import {
  analyzeMonophonicPeriod,
  analyzeOnsetEnvelope,
  auditTranscriptionWorkbook,
  encodeLessonPackPlainText,
  evaluateFastMixerBurst,
  evaluateMultiSystemTuner,
  gradeRiyazContour,
  planSafWavStretch,
  sealLessonPack,
} from './src/phase6_dsp_curriculum.mjs';
import {
  buildSanitizedStudyBrief,
  buildSpatialXrRubric,
  evaluateCreatorCueSheet,
  evaluateGamelanTuning,
  evaluateOvertoneFft,
  exportBloggerLessonHtml,
  realizeHistoricalContinuo,
  sealProceduralStem,
} from './src/phase7_creator_xr.mjs';
import {
  auditBloggerAdSenseSchema,
  buildFamilyOrffEnsemble,
  buildLivingRoomTvQuiz,
  buildYoungBeginnerCurwen,
  evaluateSafeListeningGuard,
  evaluateYouTubeKidsWebVtt,
  transposePublicDomainSong,
  verifySocraticTutorCard,
} from './src/phase8_family_safe.mjs';
import {
  auditClsGuardHtml,
  buildDalcrozeRoutine,
  buildFamilyRoutineIcs,
  buildPrintableA4Flashcards,
  buildSchoolBandEnsemble,
  evaluateShortsSafeZone,
  evaluateSwitchAccessScan,
  verifyGroundedAbcCitation,
} from './src/phase9_lifecycle_family.mjs';
import {
  auditGoogleAdsBloggerSvg,
  buildFreeTierGeminiRubricPacket,
  buildHealthyWindStringPlan,
  buildPrintableCircleOfFifthsWheel,
  evaluateClassroomSabineRoom,
  evaluateGuidonianDuet,
  evaluateWcagDragFreeBuilder,
  evaluateYouTubeStudioDubDuck,
} from './src/phase10_studio_pedagogy.mjs';

const STORAGE_KEY = 'mtm_universal_snippet_vault_v1';
const THEME_STORAGE_KEY = 'mtm_pwa_theme_v1';
const CALM_STORAGE_KEY = 'mtm_pwa_calm_v1';
let audioCtx = null;
let activeNodes = [];
let snippets = defaultStarterSnippets();
let selectedSnippetIdx = 0;
let calmEnabled = false;
let sm2Card = { easeFactor: 2.5, intervalDays: 0, repetitions: 0, lapses: 0 };

function safeGetStorage(key) {
  try {
    return window.localStorage ? window.localStorage.getItem(key) : null;
  } catch (_) {
    return null;
  }
}

function safeSetStorage(key, value) {
  try {
    if (window.localStorage) {
      window.localStorage.setItem(key, value);
    }
  } catch (_) {
    // ignore private-browsing / disabled storage errors cleanly
  }
}

function clampedA4Hz() {
  const raw = Number(document.getElementById('a4Input')?.value);
  if (!Number.isFinite(raw)) return 440;
  return Math.max(415, Math.min(466, raw));
}

function safeFileId(raw) {
  const clean = String(raw ?? 'snippet').replace(/[^a-z0-9_-]/gi, '_');
  return clean || 'snippet';
}

function nextUniqueSnippetId(existing) {
  let n = existing.length + 1;
  while (existing.some((s) => s.id === `snip_${n}`)) {
    n += 1;
  }
  return `snip_${n}`;
}

function ensureAudioContext() {
  if (!audioCtx && (window.AudioContext || window.webkitAudioContext)) {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    audioCtx = new Ctx();
  }
  if (audioCtx && audioCtx.state === 'suspended') {
    audioCtx.resume();
  }
  return audioCtx;
}

function stopAudio() {
  activeNodes.forEach((n) => {
    try {
      n.stop();
    } catch (_) {
      // ignore already stopped
    }
  });
  activeNodes = [];
}

function playMidiList(midis, sequential = false, a4Hz = 440) {
  const ctx = ensureAudioContext();
  if (!ctx) return;
  stopAudio();
  const now = ctx.currentTime + 0.02;
  midis.forEach((m, idx) => {
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'triangle';
    osc.frequency.value = midiToHz(m, a4Hz);
    const start = sequential ? now + idx * 0.24 : now;
    const dur = sequential ? 0.26 : 0.9;
    gain.gain.setValueAtTime(0.001, start);
    const peakGain = (0.14 * envelopeGainForCalm(calmEnabled)) / Math.max(1, sequential ? 1 : Math.sqrt(midis.length));
    gain.gain.exponentialRampToValueAtTime(peakGain, start + 0.02);
    gain.gain.exponentialRampToValueAtTime(0.0001, start + dur);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(start);
    osc.stop(start + dur + 0.02);
    activeNodes.push(osc);
  });
}

function downloadBlob(bytesOrText, filename, mimeType) {
  const blob = new Blob([bytesOrText], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

async function refreshVaultUi() {
  const badge = document.getElementById('merkleBadge');
  const rootBox = document.getElementById('rootHashBox');
  const listEl = document.getElementById('snippetList');
  try {
    const { rootHashHex } = await computeVaultMerkleRootHex(snippets);
    badge.textContent = 'Merkle Verified';
    rootBox.textContent = `RFC-6962 Root: ${rootHashHex}`;
    listEl.innerHTML = '';
    snippets.forEach((s, idx) => {
      const li = document.createElement('li');
      li.className = `snippet-item${idx === selectedSnippetIdx ? ' active' : ''}`;
      li.tabIndex = 0;
      li.textContent = `${s.title} (${s.keySignature}) — ${s.romanProgression} @ ${s.bpm} BPM`;
      const activateSnippet = () => {
        selectedSnippetIdx = idx;
        refreshVaultUi();
        playMidiList(s.midiNotes, true, clampedA4Hz());
      };
      li.addEventListener('click', activateSnippet);
      li.addEventListener('keydown', (ev) => {
        if (ev.key === 'Enter' || ev.key === ' ') {
          ev.preventDefault();
          activateSnippet();
        }
      });
      listEl.appendChild(li);
    });
  } catch (err) {
    badge.textContent = 'Error';
    document.getElementById('statusLog').textContent = err.message;
  }
}

async function init() {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }

  const applyTheme = (theme) => {
    const valid = theme === 'paper' || theme === 'eink' || theme === 'pastel' ? theme : 'midnight';
    document.body.dataset.theme = valid;
    document.querySelectorAll('[data-theme-choice]').forEach((btn) => {
      btn.setAttribute('aria-pressed', btn.dataset.themeChoice === valid ? 'true' : 'false');
    });
    safeSetStorage(THEME_STORAGE_KEY, valid);
  };

  applyTheme(safeGetStorage(THEME_STORAGE_KEY) || 'midnight');
  document.querySelectorAll('[data-theme-choice]').forEach((btn) => {
    btn.addEventListener('click', () => applyTheme(btn.dataset.themeChoice));
  });

  const applyCalm = (next) => {
    calmEnabled = Boolean(next);
    const calmBtn = document.getElementById('calmToggleBtn');
    const calmPill = document.getElementById('calmStatusPill');
    if (calmBtn) calmBtn.setAttribute('aria-pressed', calmEnabled ? 'true' : 'false');
    if (calmPill) calmPill.textContent = calmEnabled ? 'Sensory Calm (65% Env • 3m)' : 'Standard Envelope';
    safeSetStorage(CALM_STORAGE_KEY, calmEnabled ? '1' : '0');
  };
  applyCalm(safeGetStorage(CALM_STORAGE_KEY) === '1');
  document.getElementById('calmToggleBtn')?.addEventListener('click', () => applyCalm(!calmEnabled));

  const dialectSel = document.getElementById('dialectSelect');
  const durSel = document.getElementById('durationSelect');
  const cvdSel = document.getElementById('cvdSelect');
  if (dialectSel && cvdSel) {
    Object.entries(PITCH_DIALECTS).forEach(([k, label]) => dialectSel.add(new Option(label, k)));
    Object.entries(CVD_PRESETS).forEach(([k, label]) => cvdSel.add(new Option(label, k)));
  }

  function updatePedagogyReadout() {
    const rootPc = Number(document.getElementById('rootSelect')?.value) || 0;
    const chordKey = document.getElementById('chordSelect')?.value || 'maj7';
    const dId = dialectSel?.value || 'english';
    const durId = durSel?.value || 'us';
    const cvdId = cvdSel?.value || 'protanopia';

    const talkingBox = document.getElementById('talkingScoreBox');
    if (talkingBox) {
      talkingBox.textContent = `Talking Score: ${narrateChordSymbol(rootPc, chordKey, false)}`;
    }
    const dialectBox = document.getElementById('dialectReadoutBox');
    if (dialectBox) {
      const bSym = formatPitchInDialect(11, dId, false, rootPc, false);
      const bbSym = formatPitchInDialect(10, dId, true, rootPc, false);
      const keyD = formatKeyInDialect(2, false, dId);
      const beatWord = formatDurationTerm('quarter', durId);
      dialectBox.textContent = `Dialect: B=${bSym} • Bb=${bbSym} • Key=${keyD} • Beat=${beatWord}`;
    }
    const cvdBox = document.getElementById('cvdShapesBox');
    if (cvdBox) {
      cvdBox.textContent = `CVD (${CVD_PRESETS[cvdId] || cvdId}): ${CVD_SHAPE_SYMBOLS.join('  ')}`;
    }
    const riemannBox = document.getElementById('riemannBox');
    if (riemannBox) {
      const dual = ['I', 'ii', 'IV', 'V7', 'vi', 'vii°'].map((r) => formatRiemannDual(r, false)).join(' • ');
      riemannBox.textContent = `Funktionstheorie: ${dual}`;
    }
    const explainBox = document.getElementById('explainWhyBox');
    if (explainBox) {
      explainBox.textContent = diagnoseChordConfusion('IV6', 'ii', [57, 60, 65], [62, 65, 69]).summary;
    }
  }
  dialectSel?.addEventListener('change', updatePedagogyReadout);
  durSel?.addEventListener('change', updatePedagogyReadout);
  cvdSel?.addEventListener('change', updatePedagogyReadout);

  const renderSm2 = () => {
    const box = document.getElementById('sm2StatusBox');
    if (box) {
      box.textContent = `SM-2 Card: Interval ${sm2Card.intervalDays}d • Reps ${sm2Card.repetitions} • Ease ${sm2Card.easeFactor} • Lapses ${sm2Card.lapses}`;
    }
  };
  [['sm2AgainBtn', 'again'], ['sm2HardBtn', 'hard'], ['sm2GoodBtn', 'good'], ['sm2EasyBtn', 'easy']].forEach(([id, rating]) => {
    document.getElementById(id)?.addEventListener('click', () => {
      sm2Card = sm2Review(sm2Card, rating, 0);
      renderSm2();
    });
  });
  renderSm2();

  const rootSel = document.getElementById('rootSelect');
  NOTE_NAMES_SHARP.forEach((name, idx) => {
    const opt = new Option(name, String(idx));
    rootSel.add(opt);
  });
  const chordSel = document.getElementById('chordSelect');
  Object.entries(CHORD_FORMULAS).forEach(([k, v]) => chordSel.add(new Option(v.label, k)));
  chordSel.value = 'maj7';

  const scaleSel = document.getElementById('scaleSelect');
  Object.entries(SCALE_FORMULAS).forEach(([k, v]) => scaleSel.add(new Option(v.label, k)));

  function updateReadout() {
    const r = Number(rootSel.value) || 0;
    const cNotes = buildChordMidi(r, chordSel.value, 4).map((m) => formatMidiNote(m)).join(' ');
    const sNotes = buildScaleMidi(r, scaleSel.value, 4).map((m) => formatMidiNote(m)).join(' ');
    document.getElementById('readoutBox').textContent = `Chord: ${cNotes} | Scale: ${sNotes}`;
    updatePedagogyReadout();
  }
  rootSel.addEventListener('change', updateReadout);
  chordSel.addEventListener('change', updateReadout);
  scaleSel.addEventListener('change', updateReadout);
  updateReadout();

  document.getElementById('playChordBtn').addEventListener('click', () => {
    playMidiList(buildChordMidi(Number(rootSel.value), chordSel.value, 4), false, clampedA4Hz());
  });
  document.getElementById('playScaleBtn').addEventListener('click', () => {
    playMidiList(buildScaleMidi(Number(rootSel.value), scaleSel.value, 4), true, clampedA4Hz());
  });
  document.getElementById('stopAudioBtn').addEventListener('click', stopAudio);
  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') stopAudio();
  });

  const saved = safeGetStorage(STORAGE_KEY);
  if (saved) {
    try {
      const verified = await decodeAndVerifyVault(saved);
      snippets = verified.snippets;
    } catch (_) {
      snippets = defaultStarterSnippets();
    }
  }
  await refreshVaultUi();

  document.getElementById('addSnippetForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const title = document.getElementById('newTitle').value;
    const keySig = document.getElementById('newKeySig').value;
    const roman = document.getElementById('newRoman').value;
    const id = nextUniqueSnippetId(snippets);
    const next = [...snippets, {
      id,
      title,
      keySignature: keySig,
      romanProgression: roman,
      midiNotes: buildChordMidi(Number(rootSel.value) || 0, chordSel.value, 4),
      bpm: 104,
      tag: 'custom',
    }];
    try {
      const encoded = await encodeVault(next);
      safeSetStorage(STORAGE_KEY, encoded);
      snippets = next;
      selectedSnippetIdx = snippets.length - 1;
      await refreshVaultUi();
      document.getElementById('statusLog').textContent = `Sealed '${title}' into verified vault.`;
      ev.target.reset();
    } catch (err) {
      document.getElementById('statusLog').textContent = err.message;
    }
  });

  document.getElementById('exportJsonBtn').addEventListener('click', async () => {
    const json = await encodeVault(snippets);
    downloadBlob(json, 'universal_snippet_vault.json', 'application/json');
  });
  document.getElementById('exportMidiBtn').addEventListener('click', () => {
    const s = snippets[selectedSnippetIdx] || snippets[0];
    downloadBlob(encodeNotesToMidi(s.midiNotes, s.bpm, s.title), `${safeFileId(s.id)}.mid`, 'audio/midi');
  });
  document.getElementById('exportXmlBtn').addEventListener('click', () => {
    const s = snippets[selectedSnippetIdx] || snippets[0];
    downloadBlob(encodeNotesToMusicXml(s.midiNotes, s.title), `${safeFileId(s.id)}.musicxml`, 'application/xml');
  });
  document.getElementById('importJsonInput').addEventListener('change', async (ev) => {
    const file = ev.target.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const verified = await decodeAndVerifyVault(text);
      snippets = verified.snippets;
      safeSetStorage(STORAGE_KEY, text);
      selectedSnippetIdx = 0;
      await refreshVaultUi();
      document.getElementById('statusLog').textContent = `Imported ${snippets.length} Merkle-verified snippets.`;
    } catch (err) {
      document.getElementById('statusLog').textContent = err.message;
    } finally {
      ev.target.value = '';
    }
  });
  const nnsKeySel = document.getElementById('nnsKeySelect');
  const tuningSel = document.getElementById('tuningSelect');
  const leftMirrorBtn = document.getElementById('leftMirrorBtn');
  const rhythmSysSel = document.getElementById('rhythmSysSelect');
  const modTargetSel = document.getElementById('keysLockTargetSelect');
  let leftHandedMirror = false;

  if (tuningSel && tuningSel.options.length === 0) {
    MULTI_INSTRUMENT_TUNINGS.forEach((t) => tuningSel.add(new Option(`${t.instrument}: ${t.name}`, t.id)));
  }

  function updatePhase2SongwritingUi() {
    const keyPc = Number(nnsKeySel?.value ?? 7);
    const nnsBox = document.getElementById('nnsReadoutBox');
    if (nnsBox) {
      const sixMinor = resolveNnsToken('6-', keyPc);
      const slashOneThree = resolveNnsToken('1/3', keyPc);
      nnsBox.textContent = `NNS (Key ${keyPc}): 6- = ${sixMinor} • 1/3 = ${slashOneThree}`;
    }
    const tuningSpec = MULTI_INSTRUMENT_TUNINGS.find((t) => t.id === tuningSel?.value) || MULTI_INSTRUMENT_TUNINGS[0];
    const fretBox = document.getElementById('fretboardReadoutBox');
    if (fretBox) {
      const col = mirrorFretColumn(5, 12, leftHandedMirror);
      fretBox.textContent = `Fretboard: ${tuningSpec.name} (${MULTI_INSTRUMENT_TUNINGS.length} tunings) • Fret 5 -> Col ${col}`;
    }
    const gripBox = document.getElementById('reverseGripBox');
    if (gripBox) {
      const grip = identifyReverseMidiGrip([57, 60, 65]);
      const vShift = transposeMelodyToVocalRange([60, 64, 68], 'baritone').semitoneShift;
      gripBox.textContent = `Reverse Grip [A3 C4 F4]: ${grip.symbol} • Vocal Shift: ${vShift} st`;
    }
    const fbBox = document.getElementById('fakebookBox');
    if (fbBox) {
      const seq = transposeFakebookSequence(['ii7', 'V7', 'Imaj7'], keyPc, keyPc === 5 || keyPc === 10);
      fbBox.textContent = `Fakebook ii-V-I: ${seq} • DAW: ${dawExportMidiHeader(110)}`;
    }
    const rBox = document.getElementById('rhythmGhostBox');
    if (rBox) {
      const sysKey = rhythmSysSel?.value === 'kodaly' ? 'kodaly' : 'takadimi';
      const patLabel = RHYTHM_SOLFEGE_PATTERNS.simple_16[sysKey];
      const titleSys = sysKey === 'kodaly' ? 'Kodály' : 'Takadimi';
      rBox.textContent = `${titleSys}: ${patLabel} • Ghost Mode: ${ghostPulseRatio(2, 2, 4)}`;
    }
    const mBox = document.getElementById('keysLockModBox');
    if (mBox) {
      const targetPc = Number(modTargetSel?.value ?? 7);
      const mod = computeKeysLockModulation(0, targetPc);
      mBox.textContent = `Keys Lock C -> ${mod.targetName}: Pivot ${mod.pivotCode}`;
    }
  }

  nnsKeySel?.addEventListener('change', updatePhase2SongwritingUi);
  tuningSel?.addEventListener('change', updatePhase2SongwritingUi);
  rhythmSysSel?.addEventListener('change', updatePhase2SongwritingUi);
  modTargetSel?.addEventListener('change', updatePhase2SongwritingUi);
  leftMirrorBtn?.addEventListener('click', () => {
    leftHandedMirror = !leftHandedMirror;
    leftMirrorBtn.setAttribute('aria-pressed', String(leftHandedMirror));
    updatePhase2SongwritingUi();
  });
  updatePhase2SongwritingUi();

  const abrsmMarkIn = document.getElementById('abrsmMarkInput');
  const diatonicPairSel = document.getElementById('diatonicPairSelect');
  const msnScaleSel = document.getElementById('msnScaleSelect');
  const apReplayBtn = document.getElementById('apReplayBtn');
  const satbModeBtn = document.getElementById('satbModeBtn');
  const exportBrailleBtn = document.getElementById('exportBrailleBtn');
  const exportCsvBtn = document.getElementById('exportCsvBtn');
  let apPlays = 0;
  let satbStrict = true;

  function updatePhase3Ui() {
    const abrsm = evaluateAbrsmScore(abrsmMarkIn?.value ?? 65);
    const [fromN, toN] = String(diatonicPairSel?.value || 'A3|C#4').split('|');
    const interval = evaluateDiatonicInterval(fromN, toN);
    const abrsmBox = document.getElementById('p3AbrsmBox');
    if (abrsmBox) {
      abrsmBox.textContent = `ABRSM: ${abrsm.summary} • ${fromN}->${toN} = ${interval.shortName} • RCM sharp = ${rcmFrenchTerm('sharp')}`;
    }
    const ap = evaluateApHybridScore(80, 90);
    const satb = gradeSatbProgression(satbStrict ? FAULTY_SATB_CHORALE : CLEAN_SATB_CHORALE, satbStrict);
    const msn = computeMsnReflowLayout(8, 360, Number(msnScaleSel?.value || 1.5));
    const graderBox = document.getElementById('p3GraderMsnBox');
    if (graderBox) {
      graderBox.textContent = `SATB Flags: ${satb.summaryCode} • MSN: ${msn.summaryCode} • ${ap.badge}`;
    }
    const brf = midiNotesToBanaBrf([72, 74, 76, 77], 'half');
    const brfMidis = banaBrfToMidiNotes(brf).join(',');
    const perkins = decodePerkinsDots([1, 4, 5, 6]);
    const brBox = document.getElementById('p3BrailleBox');
    if (brBox) {
      brBox.textContent = `BANA .brf: ${brf} -> [${brfMidis}] • Perkins ${perkins.label} (${perkins.brfChar}) • Guide Tones: ${guideToneResolutionSummary()}`;
    }
  }

  abrsmMarkIn?.addEventListener('change', updatePhase3Ui);
  diatonicPairSel?.addEventListener('change', updatePhase3Ui);
  msnScaleSel?.addEventListener('change', updatePhase3Ui);
  apReplayBtn?.addEventListener('click', () => {
    if (apPlays >= 3) return;
    apPlays += 1;
    apReplayBtn.textContent = `AP Replay (${apPlays}/3)${apPlays >= 3 ? ' Locked' : ''}`;
    if (apPlays >= 3) apReplayBtn.disabled = true;
    playMidiList([60, 65, 67, 69, 67, 65], true, clampedA4Hz());
  });
  satbModeBtn?.addEventListener('click', () => {
    satbStrict = !satbStrict;
    satbModeBtn.setAttribute('aria-pressed', String(satbStrict));
    satbModeBtn.textContent = satbStrict ? 'SATB Strict P5/P8' : 'SATB Contrasting Clean';
    updatePhase3Ui();
  });
  exportBrailleBtn?.addEventListener('click', () => {
    const brf = midiNotesToBanaBrf([72, 74, 76, 77], 'half');
    downloadBlob(`${brf}\n`, 'mtm-score.brf', 'text/plain');
  });
  exportCsvBtn?.addEventListener('click', async () => {
    const csv = await exportAnonymousClassroomCsv('STU-042', 'MTM-ABRSM5-A', 87, 'Distinction');
    downloadBlob(csv, 'mtm-classroom-gradebook.csv', 'text/csv');
  });
  updatePhase3Ui();

  const p4JianpuSel = document.getElementById('p4JianpuSelect');
  const p4ThaatSel = document.getElementById('p4ThaatSelect');
  const p4LocaleSel = document.getElementById('p4LocaleSelect');
  const p4ExportSclBtn = document.getElementById('p4ExportSclBtn');

  function updatePhase4Ui() {
    const beamMode = p4JianpuSel?.value === 'angka' ? 'beams-above' : 'beams-below';
    const thaat = TEN_THAATS.find((t) => t.id === p4ThaatSel?.value) || TEN_THAATS[3];
    const asianBox = document.getElementById('p4AsianBox');
    if (asianBox) {
      asianBox.textContent = `Jianpu: ${midiToJianpu([60, 62, 64, 65, 67, 72], 0)} (${beamMode}) • ${thaat.name}: ${formatBhatkhandeSwaras(thaat.semitones)} • ${tanpuraPresetCode('sa_ma')} • ${teentalSummary('teental')}`;
    }
    const microBox = document.getElementById('p4MicrotonalBox');
    if (microBox) {
      microBox.textContent = `Melakarta: ${melakartaByNumber(15).summaryCode} • Makam: ${turkish53EdoCode(17)} • Dastgah: ${persianDastgahSummary('shur')} • ${japaneseScaleParityToken('in_sen')}`;
    }
    const loc = p4LocaleSel?.value === 'ar' ? 'ar' : 'en';
    const chromeBox = document.getElementById('p4RtlChromeBox');
    if (chromeBox) {
      chromeBox.dir = loc === 'ar' ? 'rtl' : 'ltr';
      const nums = loc === 'ar' ? formatEasternArabicDigits('123') : '123';
      chromeBox.textContent = `Chrome Layout: ${hybridRtlIsolationBadge(loc)} • Numerals: ${nums}`;
    }
  }

  p4JianpuSel?.addEventListener('change', updatePhase4Ui);
  p4ThaatSel?.addEventListener('change', updatePhase4Ui);
  p4LocaleSel?.addEventListener('change', updatePhase4Ui);
  p4ExportSclBtn?.addEventListener('click', () => {
    downloadBlob(exportPersianScalaScl('shur'), 'mtm-shur.scl', 'text/plain');
  });
  updatePhase4Ui();

  const p5RouteSel = document.getElementById('p5RouteSelect');
  const p5PostureSel = document.getElementById('p5PostureSelect');
  const p5UmpNoteSel = document.getElementById('p5UmpNoteSelect');

  function updatePhase5Ui() {
    const routeKey = p5RouteSel?.value || 'bt_a2dp';
    const tapSamples = routeKey === 'bt_a2dp'
      ? [142, 148, 145, 195, 110]
      : routeKey === 'bt_le'
        ? [52, 58, 55, 80, 35]
        : routeKey === 'usb'
          ? [11, 13, 12, 22, 6]
          : [7, 9, 8, 15, 4];
    const lat = calibrateAudioRoute(routeKey, tapSamples);
    const tac = buildTactilePolyrhythm(3, 2, 6, true);
    const wake = evaluateWakeSafeSession(true, 900_000, 80, 45);
    const box1 = document.getElementById('p5LatencyHapticsBox');
    if (box1) {
      box1.textContent = `Route: ${lat.parityToken} • Tactile: ${tac.parityToken} • Wake: ${wake.parityToken}`;
    }
    const posture = solveFoldableTabletop(840, 408, 432, p5PostureSel?.value !== 'flat');
    const stylus = anchorStylusPoint(300, 100, 400, 4, 140, 160, 5, 2);
    const widget = selectHomeWidgetMicroDrill(20791, 3);
    const box2 = document.getElementById('p5PostureStylusBox');
    if (box2) {
      box2.textContent = `Posture: ${posture.parityToken} • Stylus: ${stylus.parityToken} • Widget: ${widget.parityToken}`;
    }
    const commuter = buildCommuterCycle(8, 4);
    const umpNote = Number(p5UmpNoteSel?.value || 60);
    const ump = encodeMidi2NoteOnUmp(0, 0, umpNote, 0xc000);
    const box3 = document.getElementById('p5CommuterMidiBox');
    if (box3) {
      box3.textContent = `Commuter: ${commuter.parityToken} • MIDI 2.0: ${ump.parityToken}`;
    }
  }

  p5RouteSel?.addEventListener('change', updatePhase5Ui);
  p5PostureSel?.addEventListener('change', updatePhase5Ui);
  p5UmpNoteSel?.addEventListener('change', updatePhase5Ui);
  updatePhase5Ui();

  const p6TempoSel = document.getElementById('p6TempoSelect');
  const p6TunerSel = document.getElementById('p6TunerSelect');
  const p6ExportLessonBtn = document.getElementById('p6ExportLessonBtn');
  const sealedLessonPack = await sealLessonPack();

  function updatePhase6Ui() {
    const pitch = analyzeMonophonicPeriod(48_000, 109, 48, 69);
    const riyaz = gradeRiyazContour([2, -3, 48, 52, 4, -2, 3, -1]);
    const wb = auditTranscriptionWorkbook();
    const b1 = document.getElementById('p6PitchRiyazBox');
    if (b1) {
      b1.textContent = `Pitch: ${pitch.parityToken} • Riyaz: ${riyaz.parityToken} • Workbook: ${wb.parityToken}`;
    }
    const wav = planSafWavStretch(48_000, Number(p6TempoSel?.value || 75), -2);
    const fm = evaluateFastMixerBurst(48_000, 192);
    const b2 = document.getElementById('p6WavFastMixBox');
    if (b2) {
      b2.textContent = `WAV: ${wav.parityToken} • Mixer: ${fm.parityToken}`;
    }
    const tuner = evaluateMultiSystemTuner(383, p6TunerSel?.value || '53EDO');
    const onset = analyzeOnsetEnvelope([8, 9, 85, 12, 10, 92, 11, 88], 40, 2, 145, 9);
    const b3 = document.getElementById('p6TunerLessonBox');
    if (b3) {
      b3.textContent = `Tuner: ${tuner.parityToken} • Onset: ${onset.parityToken} • Pack: ${sealedLessonPack.parityToken}`;
    }
  }

  p6TempoSel?.addEventListener('change', updatePhase6Ui);
  p6TunerSel?.addEventListener('change', updatePhase6Ui);
  p6ExportLessonBtn?.addEventListener('click', () => {
    downloadBlob(encodeLessonPackPlainText(sealedLessonPack), 'mtm-modal-ear-pack-01.txt', 'text/plain');
  });
  updatePhase6Ui();

  const p7TempSel = document.getElementById('p7TempSelect');
  const p7GamelanSel = document.getElementById('p7GamelanSelect');
  const p7ExportBriefBtn = document.getElementById('p7ExportBriefBtn');
  const sealedStem = await sealProceduralStem();
  const sanitizedBrief = buildSanitizedStudyBrief();

  function updatePhase7Ui() {
    const yt = evaluateCreatorCueSheet();
    const blog = exportBloggerLessonHtml();
    const c1 = document.getElementById('p7CreatorBlogBox');
    if (c1) {
      c1.textContent = `YouTube: ${yt.parityToken} • Stem: ${sealedStem.parityToken} • Blog: ${blog.parityToken}`;
    }
    const gam = evaluateGamelanTuning(p7GamelanSel?.value || 'pelog7');
    const fft = evaluateOvertoneFft(220, 1090, 'Ah', 1024);
    const c2 = document.getElementById('p7AiGamelanBox');
    if (c2) {
      c2.textContent = `Brief: ${sanitizedBrief.parityToken} • Gamelan: ${gam.parityToken} • FFT: ${fft.parityToken}`;
    }
    const cont = realizeHistoricalContinuo(p7TempSel?.value || 'werck3', 415, 52);
    const xr = buildSpatialXrRubric();
    const c3 = document.getElementById('p7ContinuoXrBox');
    if (c3) {
      c3.textContent = `Continuo: ${cont.parityToken} • Spatial XR: ${xr.parityToken}`;
    }
  }

  p7TempSel?.addEventListener('change', updatePhase7Ui);
  p7GamelanSel?.addEventListener('change', updatePhase7Ui);
  p7ExportBriefBtn?.addEventListener('click', () => {
    downloadBlob(sanitizedBrief.markdown, 'mtm-study-brief-v1.md', 'text/markdown');
  });
  updatePhase7Ui();

  const p8VoiceSel = document.getElementById('p8VoiceSelect');
  const p8OrffSel = document.getElementById('p8OrffKeySelect');
  const p8ExportVttBtn = document.getElementById('p8ExportVttBtn');
  const kidsVtt = evaluateYouTubeKidsWebVtt();

  function updatePhase8Ui() {
    const safeEar = evaluateSafeListeningGuard();
    const curwen = buildYoungBeginnerCurwen();
    const d1 = document.getElementById('p8VttSafeCurwenBox');
    if (d1) {
      d1.textContent = `WebVTT: ${kidsVtt.parityToken} • SafeEar: ${safeEar.parityToken} • Curwen: ${curwen.parityToken}`;
    }
    const schema = auditBloggerAdSenseSchema();
    const socratic = verifySocraticTutorCard();
    const orff = buildFamilyOrffEnsemble(p8OrffSel?.value || 'C');
    const d2 = document.getElementById('p8SchemaSocraticOrffBox');
    if (d2) {
      d2.textContent = `Schema: ${schema.parityToken} • Socratic: ${socratic.parityToken} • Orff: ${orff.parityToken}`;
    }
    const song = transposePublicDomainSong(p8VoiceSel?.value || 'child_d4_b4');
    const tv = buildLivingRoomTvQuiz(4);
    const d3 = document.getElementById('p8SongTvBox');
    if (d3) {
      d3.textContent = `Songbook: ${song.parityToken} • TV Quiz: ${tv.parityToken}`;
    }
  }

  p8VoiceSel?.addEventListener('change', updatePhase8Ui);
  p8OrffSel?.addEventListener('change', updatePhase8Ui);
  p8ExportVttBtn?.addEventListener('click', () => {
    downloadBlob(kidsVtt.vttText, 'youtube-kids-solfege.vtt', 'text/vtt');
  });
  updatePhase8Ui();

  const p9ConcertSel = document.getElementById('p9ConcertSelect');
  const p9ScanMsSel = document.getElementById('p9ScanMsSelect');
  const p9ExportIcsBtn = document.getElementById('p9ExportIcsBtn');
  const p9RoutineIcs = buildFamilyRoutineIcs();
  const p9Flashcards = await buildPrintableA4Flashcards();

  function updatePhase9Ui() {
    const shorts = evaluateShortsSafeZone();
    const cls = auditClsGuardHtml();
    const b1 = document.getElementById('p9ShortsClsIcsBox');
    if (b1) {
      b1.textContent = `Shorts: ${shorts.parityToken} • CLS: ${cls.parityToken} • ICS: ${p9RoutineIcs.parityToken}`;
    }
    const abc = verifyGroundedAbcCitation();
    const sw = evaluateSwitchAccessScan(Number(p9ScanMsSel?.value || 1200), 250, '2Key');
    const band = buildSchoolBandEnsemble(Number(p9ConcertSel?.value ?? 10));
    const b2 = document.getElementById('p9AbcSwitchBandBox');
    if (b2) {
      b2.textContent = `ABC: ${abc.parityToken} • Switch: ${sw.parityToken} • Band: ${band.parityToken}`;
    }
    const dalc = buildDalcrozeRoutine();
    const b3 = document.getElementById('p9DalcrozePrintBox');
    if (b3) {
      b3.textContent = `Dalcroze: ${dalc.parityToken} • Flashcards: ${p9Flashcards.parityToken}`;
    }
  }

  p9ConcertSel?.addEventListener('change', updatePhase9Ui);
  p9ScanMsSel?.addEventListener('change', updatePhase9Ui);
  p9ExportIcsBtn?.addEventListener('click', () => {
    downloadBlob(p9RoutineIcs.icsContent, 'solfecraft-practice-routine.ics', 'text/calendar');
  });
  updatePhase9Ui();

  const p10DuckSel = document.getElementById('p10DuckSelect');
  const p10RoomSel = document.getElementById('p10RoomSelect');
  const p10ExportWheelBtn = document.getElementById('p10ExportWheelBtn');
  const p10Rubric = await buildFreeTierGeminiRubricPacket();
  const p10Wheel = await buildPrintableCircleOfFifthsWheel();

  function updatePhase10Ui() {
    const duck = evaluateYouTubeStudioDubDuck(Number(p10DuckSel?.value ?? -12));
    const adsSvg = auditGoogleAdsBloggerSvg();
    const e1 = document.getElementById('p10DubAdsRubricBox');
    if (e1) {
      e1.textContent = `Dubbing: ${duck.parityToken} • Ads SVG: ${adsSvg.parityToken} • Rubric: ${p10Rubric.parityToken}`;
    }
    const wcag = evaluateWcagDragFreeBuilder();
    const guido = evaluateGuidonianDuet();
    const sabins = (p10RoomSel?.value || 'treated') === 'untreated' ? 5.2 : 12.075;
    const room = evaluateClassroomSabineRoom(4.0, 3.0, 3.0, sabins, 70);
    const e2 = document.getElementById('p10WcagGuidoSabineBox');
    if (e2) {
      e2.textContent = `WCAG 2.5.7: ${wcag.parityToken} • Guidonian: ${guido.parityToken} • Room: ${room.parityToken}`;
    }
    const wind = buildHealthyWindStringPlan();
    const e3 = document.getElementById('p10WindCraftBox');
    if (e3) {
      e3.textContent = `Wind/String: ${wind.parityToken} • Craft Wheel: ${p10Wheel.parityToken}`;
    }
  }

  p10DuckSel?.addEventListener('change', updatePhase10Ui);
  p10RoomSel?.addEventListener('change', updatePhase10Ui);
  p10ExportWheelBtn?.addEventListener('click', () => {
    downloadBlob(p10Wheel.svgContent, 'solfecraft-circle-wheel-a4.svg', 'image/svg+xml');
  });
  updatePhase10Ui();
}

init();
