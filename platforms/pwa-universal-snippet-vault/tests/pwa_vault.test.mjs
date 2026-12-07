import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {
  decodeAndVerifyVault,
  defaultStarterSnippets,
  encodeVault,
} from '../src/vault_codec.mjs';
import { buildChordMidi, formatMidiNote, midiToHz } from '../src/music_core.mjs';
import { encodeNotesToMidi, encodeNotesToMusicXml } from '../src/midi_xml_writer.mjs';
import { computePhase1ParityVector, envelopeGainForCalm, sm2Review } from '../src/phase1_pedagogy.mjs';
import { computePhase2ParityVector } from '../src/phase2_songwriting.mjs';
import {
  computePhase3ParityVector,
  exportAnonymousClassroomCsv,
  musicXmlToBanaBrf,
  validateClassroomAnonCode,
} from '../src/phase3_exams_braille.mjs';
import {
  computePhase4ParityVector,
  exportPersianScalaScl,
  melakartaByNumber,
} from '../src/phase4_global_musicology.mjs';
import {
  computePhase5ParityVector,
  encodeMidi2NoteOnUmp,
} from '../src/phase5_hardware_midi2.mjs';
import {
  computePhase6ParityVector,
  sealLessonPack,
} from '../src/phase6_dsp_curriculum.mjs';
import {
  buildSanitizedStudyBrief,
  computePhase7ParityVector,
  EXPECTED_PHASE7_PARITY,
} from '../src/phase7_creator_xr.mjs';
import {
  computePhase8ParityVector,
  EXPECTED_PHASE8_PARITY,
  transposePublicDomainSong,
  verifySocraticTutorCard,
} from '../src/phase8_family_safe.mjs';
import {
  buildFamilyRoutineIcs,
  buildSchoolBandEnsemble,
  computePhase9ParityVector,
  EXPECTED_PHASE9_PARITY,
  verifyGroundedAbcCitation,
} from '../src/phase9_lifecycle_family.mjs';
import {
  buildFreeTierGeminiRubricPacket,
  computePhase10ParityVector,
  evaluateClassroomSabineRoom,
  EXPECTED_PHASE10_PARITY,
} from '../src/phase10_studio_pedagogy.mjs';
import {
  computePhase11ParityVector,
  evaluateAcousticBeatForkToken,
  evaluateFreeTierPracticePlanPacket,
  EXPECTED_PHASE11_PARITY,
} from '../src/phase11_global_studio.mjs';
import {
  computePhase12ParityVector,
  evaluateHarmonicSeriesToken,
  EXPECTED_PHASE12_PARITY,
  verifyFreeTierQuizPacket,
} from '../src/phase12_global_studio.mjs';
import {
  computePhase13ParityVector,
  evaluateFretMathToken,
  EXPECTED_PHASE13_PARITY,
  verifyCurriculumAlignPacket,
} from '../src/phase13_global_studio.mjs';
import {
  computePhase14ParityVector,
  evaluatePipeLengthToken,
  EXPECTED_PHASE14_PARITY,
  verifyMasteryProgressionPacket,
} from '../src/phase14_global_studio.mjs';
import {
  computePhase15ParityVector,
  evaluateDecibelDistanceToken,
  EXPECTED_PHASE15_PARITY,
  verifyGentleGoalPacket,
} from '../src/phase15_global_studio.mjs';
import {
  computePhase16ParityVector,
  evaluateWavePeriodToken,
  EXPECTED_PHASE16_PARITY,
  verifyInclusiveVocabPacket,
} from '../src/phase16_global_studio.mjs';
import {
  computePhase17ParityVector,
  evaluateWavelengthToken,
  EXPECTED_PHASE17_PARITY,
  verifyPracticeNoteSafePacket,
} from '../src/phase17_global_studio.mjs';
import {
  computePhase18ParityVector,
  evaluateCentDeviationToken,
  EXPECTED_PHASE18_PARITY,
  verifyJargonExplainerPacket,
} from '../src/phase18_global_studio.mjs';
import {
  computePhase19ParityVector,
  evaluateSemitoneRatioToken,
  EXPECTED_PHASE19_PARITY,
  verifyEncouragementPacket,
} from '../src/phase19_global_studio.mjs';
import {
  computePhase20ParityVector,
  evaluateFrequencyToMidiToken,
  EXPECTED_PHASE20_PARITY,
  verifyHandoutAttributionPacket,
} from '../src/phase20_global_studio.mjs';
import {
  computePhase21ParityVector,
  evaluateBeatIntervalBpmToken,
  EXPECTED_PHASE21_PARITY,
  verifyAttentionPacePacket,
} from '../src/phase21_global_studio.mjs';
import {
  computePhase22ParityVector,
  evaluateOctaveDoublingToken,
  EXPECTED_PHASE22_PARITY,
  verifyWarmupRoutinePacket,
} from '../src/phase22_global_studio.mjs';
import {
  computePhase23ParityVector,
  evaluateIntervalRatioToken,
  EXPECTED_PHASE23_PARITY,
  verifySightReadRampPacket,
} from '../src/phase23_global_studio.mjs';
import {
  computePhase24ParityVector,
  evaluateSubdivisionMsToken,
  EXPECTED_PHASE24_PARITY,
  verifyEarIntervalSetPacket,
} from '../src/phase24_global_studio.mjs';
import {
  computePhase25ParityVector,
  evaluateOvertoneCentsToken,
  EXPECTED_PHASE25_PARITY,
  verifyMilestoneReviewPacket,
} from '../src/phase25_global_studio.mjs';
import {
  computePhase26ParityVector,
  evaluateSemitoneCentsToken,
  EXPECTED_PHASE26_PARITY,
  verifyRepertoireBalancePacket,
} from '../src/phase26_global_studio.mjs';
import {
  computePhase27ParityVector,
  evaluateConcertPitchToken,
  EXPECTED_PHASE27_PARITY,
  verifyProgDrillPacket,
} from '../src/phase27_global_studio.mjs';
import {
  computePhase28ParityVector,
  evaluateSemitoneFreqToken,
  EXPECTED_PHASE28_PARITY,
  verifyCadenceDrillPacket,
} from '../src/phase28_global_studio.mjs';
import {
  computePhase29ParityVector,
  evaluateOctaveRatioToken,
  EXPECTED_PHASE29_PARITY,
  verifyKeySigDrillPacket,
} from '../src/phase29_global_studio.mjs';
import {
  computePhase30ParityVector,
  evaluateFifthBeatToken,
  EXPECTED_PHASE30_PARITY,
  verifyModeDrillPacket,
} from '../src/phase30_global_studio.mjs';
import {
  computePhase31ParityVector,
  evaluateThirdBeatToken,
  EXPECTED_PHASE31_PARITY,
  verifyInvDrillPacket,
} from '../src/phase31_global_studio.mjs';
import {
  computePhase32ParityVector,
  evaluateFourthBeatToken,
  EXPECTED_PHASE32_PARITY,
  verifyIntQualDrillPacket,
} from '../src/phase32_global_studio.mjs';
import {
  computePhase33ParityVector,
  evaluateMinorThirdBeatToken,
  EXPECTED_PHASE33_PARITY,
  verifyScaleDrillPacket,
} from '../src/phase33_global_studio.mjs';
import {
  computePhase34ParityVector,
  evaluateMajorSixthBeatToken,
  EXPECTED_PHASE34_PARITY,
  verifyTriadDrillPacket,
} from '../src/phase34_global_studio.mjs';
import {
  computePhase35ParityVector,
  evaluateMinorSixthBeatToken,
  EXPECTED_PHASE35_PARITY,
  verifySeventhDrillPacket,
} from '../src/phase35_global_studio.mjs';
import {
  computePhase36ParityVector,
  evaluateMajorSecondBeatToken,
  EXPECTED_PHASE36_PARITY,
  verifyCadenceTypeDrillPacket,
} from '../src/phase36_global_studio.mjs';
import {
  computePhase37ParityVector,
  evaluateMajorSeventhBeatToken,
  EXPECTED_PHASE37_PARITY,
  verifyRhythmGridDrillPacket,
} from '../src/phase37_global_studio.mjs';
import {
  computePhase38ParityVector,
  evaluateMinorSeventhBeatRate,
  EXPECTED_PHASE38_PARITY,
} from '../src/phase38_global_studio.mjs';
import {
  computeFirst50ParityVector,
  EXPECTED_FIRST50_PARITY,
  FIRST50_COUNTS,
} from '../src/expansion_first50.mjs';
import {
  computeFinal46ParityVector,
  EXPECTED_FINAL46_PARITY,
  FINAL46_COUNTS,
} from '../src/expansion_final46.mjs';

test('Universal Snippet Vault roundtrip, 1-bit tamper rejection & PII block', async () => {
  const starters = defaultStarterSnippets();
  const json = await encodeVault(starters);
  const parsed = await decodeAndVerifyVault(json);
  assert.equal(parsed.formatVersion, 'MTM_SNIPPET_VAULT_V1');
  assert.equal(parsed.snippets.length, 3);
  console.log(`PWA_STARTER_VAULT_MERKLE_ROOT=${parsed.merkleRootHex}`);

  // 1-bit tamper rejected
  const tampered = json.replace('"bpm": 112', '"bpm": 113');
  await assert.rejects(() => decodeAndVerifyVault(tampered));

  // PII rejected
  await assert.rejects(() =>
    encodeVault([{
      id: 'pii_test',
      title: 'user@example.com',
      keySignature: 'C Major',
      romanProgression: 'I - V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'test',
    }]),
  );
  await assert.rejects(() =>
    encodeVault([{
      id: 'path_test',
      title: '/' + 'Users/dev/secret',
      keySignature: 'C Major',
      romanProgression: 'I - V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'test',
    }]),
  );

  // Pipe delimiter & non-object JSON rejected
  await assert.rejects(() =>
    encodeVault([{
      id: 'pipe_test',
      title: 'Chord|Injected',
      keySignature: 'C Major',
      romanProgression: 'I - V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'test',
    }]),
  );
  await assert.rejects(() => decodeAndVerifyVault('null'));
  await assert.rejects(() => decodeAndVerifyVault('[]'));
});

test('Music math and binary MIDI / multi-measure XXE-free MusicXML + PNG icons work cleanly', () => {
  assert.ok(Math.abs(midiToHz(69, 440) - 440.0) < 1e-6);
  const cmaj7 = buildChordMidi(0, 'maj7', 4);
  assert.deepEqual(cmaj7, [60, 64, 67, 71]);
  assert.equal(formatMidiNote(60), 'C4');

  const midi30 = encodeNotesToMidi(cmaj7, 30, 'Slow Grave');
  assert.equal(String.fromCharCode(...midi30.slice(0, 4)), 'MThd');
  // Tempo meta FF 51 03 followed by 2,000,000 us = 0x1E8480
  const idx = midi30.indexOf(0x51);
  assert.ok(idx > 0);
  const us = (midi30[idx + 2] << 16) | (midi30[idx + 3] << 8) | midi30[idx + 4];
  assert.equal(us, 2_000_000);

  // 6 notes -> 2 bars in 4/4 (bar 2 padded with 2 quarter rests)
  const xml = encodeNotesToMusicXml([60, 62, 64, 65, 67, 69], 'Test <Snippet>');
  assert.equal(xml.includes('<!DOCTYPE'), false);
  assert.equal(xml.includes('&lt;Snippet&gt;'), true);
  assert.equal(xml.includes('<measure number="1">'), true);
  assert.equal(xml.includes('<measure number="2">'), true);
  assert.equal(xml.includes('<rest/>'), true);

  for (const iconName of ['icon-192.png', 'icon-512.png']) {
    const png = fs.readFileSync(new URL(`../icons/${iconName}`, import.meta.url));
    assert.equal(png.subarray(0, 8).toString('hex'), '89504e470d0a1a0a');
    let off = 8;
    const chunks = [];
    while (off + 8 <= png.length) {
      const len = png.readUInt32BE(off);
      const type = png.subarray(off + 4, off + 8).toString('ascii');
      chunks.push(type);
      off += 12 + len;
    }
    assert.deepEqual(chunks, ['IHDR', 'IDAT', 'IEND']);
  }

  const cspHtml = fs.readFileSync(new URL('../index.html', import.meta.url), 'utf8');
  assert.equal(cspHtml.includes("default-src 'self'"), true);
});

test('Phase 1 pedagogy parity, sensory calm, dialects, explain-why, SM-2 & Riemann pass in PWA', () => {
  const parity = computePhase1ParityVector();
  console.log(`PWA_PHASE1_PARITY=${parity}`);
  assert.equal(parity, 'H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9');
  assert.equal(envelopeGainForCalm(true), 0.65);
  assert.equal(envelopeGainForCalm(false), 1.0);
  const relapsed = sm2Review({ easeFactor: 2.5, intervalDays: 15, repetitions: 3, lapses: 0 }, 'again', 22);
  assert.equal(relapsed.lapses, 1);
  assert.equal(relapsed.intervalDays, 1);
});

test('Phase 2 songwriting, NNS, 36 tunings, reverse grip, Fakebook, DAW MIDI & Takadimi/Kodaly pass in PWA', () => {
  const parity2 = computePhase2ParityVector();
  console.log(`PWA_PHASE2_PARITY=${parity2}`);
  assert.equal(parity2, 'Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii');
});

test('Phase 3 exams, BANA Braille, MSN reflow, zero-PII classroom CSV & context ear pass in PWA', async () => {
  const parity3 = computePhase3ParityVector();
  console.log(`PWA_PHASE3_PARITY=${parity3}`);
  assert.equal(parity3, 'Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64');

  assert.throws(() => validateClassroomAnonCode('student@example.com'));
  assert.throws(() => validateClassroomAnonCode('=HYPERLINK()'));
  assert.throws(() => musicXmlToBanaBrf('<!DOCTYPE score-partwise><score-partwise/>'));
  const csv = await exportAnonymousClassroomCsv('STU-042');
  assert.equal(csv.startsWith('ANON_CODE,PACK_ID,SCORE_PCT,TIER,CHECKSUM_8\n'), true);
});

test('Phase 4 global musicology, 72-Melakarta, 53-EDO, Dastgah .scl & RTL/LTR isolation pass in PWA', () => {
  const parity4 = computePhase4ParityVector();
  console.log(`PWA_PHASE4_PARITY=${parity4}`);
  assert.equal(
    parity4,
    "1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣",
  );
  assert.deepEqual(melakartaByNumber(29).semitones, [0, 2, 4, 5, 7, 9, 11]);
  assert.deepEqual(melakartaByNumber(65).semitones, [0, 2, 4, 6, 7, 9, 11]);
  const scl = exportPersianScalaScl('shur');
  assert.equal(scl.startsWith('! mtm_shur.scl'), true);
  assert.equal(scl.includes('150.0000'), true);
});

test('Phase 5 hardware latency, tactile haptics, foldable split, stylus, wake, commuter, widget & MIDI 2.0 UMP pass in PWA', () => {
  const parity5 = computePhase5ParityVector();
  console.log(`PWA_PHASE5_PARITY=${parity5}`);
  assert.equal(
    parity5,
    'BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60',
  );
  const pkt = encodeMidi2NoteOnUmp(0, 0, 64, 0xc000);
  assert.equal(pkt.decodedNote, 64);
});

test('Phase 6 YIN pitch, Riyaz grader, SAF WAV stretch, FastMixer, 53-EDO tuner, onset guard & MTM_LESSON_V1 pass in PWA', async () => {
  const parity6 = await computePhase6ParityVector();
  console.log(`PWA_PHASE6_PARITY=${parity6}`);
  assert.equal(
    parity6,
    'YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8',
  );
  await assert.rejects(() =>
    sealLessonPack('bad_pack', [{
      id: 'bad_js',
      title: '<script>alert(1)</script>',
      keySignature: 'C Major',
      romanPrompt: 'I-V',
      midiNotes: [60, 64],
      bpm: 100,
    }]),
  );
});

test('Phase 7 Creator Cue, Procedural Stem, Blogger HTML, AI Brief, Gamelan, FFT, Continuo & XR pass in PWA', async () => {
  const parity7 = await computePhase7ParityVector();
  console.log(`PWA_PHASE7_PARITY=${parity7}`);
  assert.equal(parity7, EXPECTED_PHASE7_PARITY);
  const brief = buildSanitizedStudyBrief(['N6'], 'Check user@example.com');
  assert.equal(brief.redacted, 1);
  assert.equal(brief.markdown.includes('[REDACTED_PII]'), true);
});

test('Phase 8 Family-Safe Captions, Safe-Ear, Curwen, JSON-LD, Socratic, Orff, Songbook & TV Quiz pass in PWA', () => {
  const parity8 = computePhase8ParityVector();
  console.log(`PWA_PHASE8_PARITY=${parity8}`);
  assert.equal(parity8, EXPECTED_PHASE8_PARITY);
  assert.throws(() => transposePublicDomainSong('child_d4_b4', 2020));
  assert.equal(transposePublicDomainSong('cambiata_f3_f4').parityToken, 'PDSong-Twinkle1761-CambiataF3F4-SafeKeyAb');
  const hallucinated = verifySocraticTutorCard(0, 'maj7', [0, 3, 7, 10], 'Ask kid@example.com');
  assert.equal(hallucinated.groundTruthVerified, false);
  assert.equal(hallucinated.redactedPiiCount, 1);
});

test('Phase 9 Shorts 9:16, Zero-CLS, Calendar .ics, ABC Anchor, Switch Scan, Band Swap, Dalcroze & A4 Cards pass in PWA', async () => {
  const parity9 = await computePhase9ParityVector();
  console.log(`PWA_PHASE9_PARITY=${parity9}`);
  assert.equal(parity9, EXPECTED_PHASE9_PARITY);
  const ics = buildFamilyRoutineIcs('Family Warmup parent@example.com');
  assert.equal(ics.zeroPii, true);
  assert.equal(ics.icsContent.includes('parent@example.com'), false);
  assert.equal(buildSchoolBandEnsemble(3).parityToken, 'BandSwap-ConcertEb-ClarF-AltoC-HornBb');
  const badCite = verifyGroundedAbcCitation(2, 'G', 'D', 'Email teacher@example.com');
  assert.equal(badCite.anchorMatched, false);
  assert.equal(badCite.redactedPiiCount, 1);
});

test('Phase 10 Dubbing, Ads SVG, Free Gemini Rubric, Drag-Free Tap, Guidonian Duet, Sabine RT60, Wind/String & A4 Wheel pass in PWA', async () => {
  const parity10 = await computePhase10ParityVector();
  console.log(`PWA_PHASE10_PARITY=${parity10}`);
  assert.equal(parity10, EXPECTED_PHASE10_PARITY);
  const rubricLeak = await buildFreeTierGeminiRubricPacket('Contact student@example.com', true);
  assert.equal(rubricLeak.redactedPiiCount, 1);
  assert.equal(rubricLeak.parityToken.includes('-PaidBlocked-'), true);
  const untreated = evaluateClassroomSabineRoom(4.0, 3.0, 3.0, 5.2, 70);
  assert.equal(untreated.clarityTag, 'EchoRisk');
});

test('Phase 11 Lyric IPA, 2Hz Beat Cue, Orch Check, A11y Blog, Free Plan, Rhythm Pie, Focus Order & Beat Fork pass in PWA', async () => {
  const parity11 = await computePhase11ParityVector();
  console.log(`PWA_PHASE11_PARITY=${parity11}`);
  assert.equal(parity11, EXPECTED_PHASE11_PARITY);
  const planLeak = evaluateFreeTierPracticePlanPacket('Email coach@example.com', true);
  assert.equal(planLeak.redactedPiiCount, 1);
  assert.equal(planLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateAcousticBeatForkToken(440, 5, 4, true).includes('M3ET-'), true);
});

test('Phase 12 Chorale Breath, AD Script, Hand-Span, Blog FAQ, Free Quiz, Dominoes, Calm Display & Harmonics pass in PWA', async () => {
  const parity12 = await computePhase12ParityVector();
  console.log(`PWA_PHASE12_PARITY=${parity12}`);
  assert.equal(parity12, EXPECTED_PHASE12_PARITY);
  const quizLeak = verifyFreeTierQuizPacket('Email student@example.com', true);
  assert.equal(quizLeak.redactedPiiCount, 1);
  assert.equal(quizLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateHarmonicSeriesToken('A2', 110, 8, 75), 'HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic');
});

test('Phase 13 Ornaments, Sub Speed, Voice Hints, Blog TOC, Curriculum Align, Bingo, Split Guard & Fret Math pass in PWA', async () => {
  const parity13 = await computePhase13ParityVector();
  console.log(`PWA_PHASE13_PARITY=${parity13}`);
  assert.equal(parity13, EXPECTED_PHASE13_PARITY);
  const alignLeak = verifyCurriculumAlignPacket('Email teacher@example.com', true);
  assert.equal(alignLeak.redactedPiiCount, 1);
  assert.equal(alignLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateFretMathToken(650, 12), 'FretMath-650mm-Fret12_325mm-PythP5-NoMic');
});

test('Phase 14 Metric Mod, Loudness Guard, Modal Swap, Blog Alt, Mastery, Ledger Strips, Scale Guard & Pipe Math pass in PWA', async () => {
  const parity14 = await computePhase14ParityVector();
  console.log(`PWA_PHASE14_PARITY=${parity14}`);
  assert.equal(parity14, EXPECTED_PHASE14_PARITY);
  const masteryLeak = verifyMasteryProgressionPacket('Email learner@example.com', true);
  assert.equal(masteryLeak.redactedPiiCount, 1);
  assert.equal(masteryLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluatePipeLengthToken(440, 'A'), 'PipeMath-A440Hz-Open390mm-Stop195mm-NoMic');
});

test('Phase 15 Compound Meter, End Screen, SecDom, Breadcrumb, Gentle Goal, Ostinato, Tap Cancel & Decibel Lab pass in PWA', async () => {
  const parity15 = await computePhase15ParityVector();
  console.log(`PWA_PHASE15_PARITY=${parity15}`);
  assert.equal(parity15, EXPECTED_PHASE15_PARITY);
  const goalLeak = verifyGentleGoalPacket('Notify parent@example.com', true);
  assert.equal(goalLeak.redactedPiiCount, 1);
  assert.equal(goalLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateDecibelDistanceToken(80, 75), 'DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic');
});

test('Phase 16 Syncopation, DescCheck, ChromPred, BlogPrint, InclusiveVocab, ChordDeck, TooltipGuard & WavePeriod pass in PWA', async () => {
  const parity16 = await computePhase16ParityVector();
  console.log(`PWA_PHASE16_PARITY=${parity16}`);
  assert.equal(parity16, EXPECTED_PHASE16_PARITY);
  const vocabLeak = verifyInclusiveVocabPacket('Contact student@example.com for details.', true);
  assert.equal(vocabLeak.redactedPiiCount, 1);
  assert.equal(vocabLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateWavePeriodToken(440, 'A'), 'PeriodMath-A440Hz-2p27ms-OctHalve-NoMic');
});

test('Phase 17 Hemiola, CaptionSafe, CadenceLab, BlogTable, NoteSafe, SolfegeLadder, TargetSize & WaveLen pass in PWA', async () => {
  const parity17 = await computePhase17ParityVector();
  console.log(`PWA_PHASE17_PARITY=${parity17}`);
  assert.equal(parity17, EXPECTED_PHASE17_PARITY);
  const syntheticPath = `${'/'}Users${'/'}sample/notes.txt`;
  const noteLeak = verifyPracticeNoteSafePacket(`Saved at ${syntheticPath} email parent@example.com`, true);
  assert.equal(noteLeak.redactedPiiCount, 2);
  assert.equal(noteLeak.pathHits, 1);
  assert.equal(noteLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateWavelengthToken(440, 'A', 343), 'WaveLenMath-A440Hz-0p78m-343ms-NoMic');
});

test('Phase 18 DotRhythm, TitleLang, SuspLab, BlogHead, JargonGloss, DynArt, ErrPrev & CentMath pass in PWA', async () => {
  const parity18 = await computePhase18ParityVector();
  console.log(`PWA_PHASE18_PARITY=${parity18}`);
  assert.equal(parity18, EXPECTED_PHASE18_PARITY);
  const jargonLeak = verifyJargonExplainerPacket('Email teacher@example.com for a cadence (phrase ending).', true);
  assert.equal(jargonLeak.redactedPiiCount, 1);
  assert.equal(jargonLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateCentDeviationToken(440), 'CentMath-P5_3to2-701p96c-Plus1p96c-NoMic');
});

test('Phase 19 Tuplet, ThumbGuard, PedalLab, BlogLink, Encourage, TempoDeck, HelpGuard & TetRatio pass in PWA', async () => {
  const parity19 = await computePhase19ParityVector();
  console.log(`PWA_PHASE19_PARITY=${parity19}`);
  assert.equal(parity19, EXPECTED_PHASE19_PARITY);
  const encLeak = verifyEncouragementPacket('Contact parent@example.com for feedback.', true);
  assert.equal(encLeak.redactedPiiCount, 1);
  assert.equal(encLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateSemitoneRatioToken(440), 'TetRatio-2pow1_12-1p0595-A440_As466-NoMic');
});

test('Phase 20 Anacrusis, PlaylistGuard, SeqLab, BlogQuote, Handout, ClefDeck, NoReEntry & FreqMidi pass in PWA', async () => {
  const parity20 = await computePhase20ParityVector();
  console.log(`PWA_PHASE20_PARITY=${parity20}`);
  assert.equal(parity20, EXPECTED_PHASE20_PARITY);
  const handoutLeak = verifyHandoutAttributionPacket('Send handout to student@example.com', 1761, true);
  assert.equal(handoutLeak.redactedPiiCount, 1);
  assert.equal(handoutLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateFrequencyToMidiToken(440, 261.63), 'FreqMidi-A440Hz-M69-C261p63-M60-NoMic');
});

test('Phase 21 AsymMeter, AudioSpec, Dia7Lab, BlogGloss, AttentionPace, IntDeck, FocusClear & BpmMath pass in PWA', async () => {
  const parity21 = await computePhase21ParityVector();
  console.log(`PWA_PHASE21_PARITY=${parity21}`);
  assert.equal(parity21, EXPECTED_PHASE21_PARITY);
  const paceLeak = verifyAttentionPacePacket('Send schedule to parent@example.com', 10, 2, true);
  assert.equal(paceLeak.redactedPiiCount, 1);
  assert.equal(paceLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateBeatIntervalBpmToken(500, 1000), 'BpmMath-500ms_120BPM-1000ms_60BPM-NoMic');
});

test('Phase 22 Backbeat, VideoSpec, InvLab, BlogCode, WarmupRoutine, ModeDeck, LiveReg & OctaveMath pass in PWA', async () => {
  const parity22 = await computePhase22ParityVector();
  console.log(`PWA_PHASE22_PARITY=${parity22}`);
  assert.equal(parity22, EXPECTED_PHASE22_PARITY);
  const warmupLeak = verifyWarmupRoutinePacket('Send routine to parent@example.com', 3, 10, 2, true);
  assert.equal(warmupLeak.redactedPiiCount, 1);
  assert.equal(warmupLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateOctaveDoublingToken(261.625565, 440.0), 'OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic');
});

test('Phase 23 SwingLab, MonoCompat, KeyPairLab, BlogSkip, SightRead, KeySigDeck, InputGuard & RatioMath pass in PWA', async () => {
  const parity23 = await computePhase23ParityVector();
  console.log(`PWA_PHASE23_PARITY=${parity23}`);
  assert.equal(parity23, EXPECTED_PHASE23_PARITY);
  const sightLeak = verifySightReadRampPacket('Send sheet to student@example.com', true);
  assert.equal(sightLeak.redactedPiiCount, 1);
  assert.equal(sightLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateIntervalRatioToken(), 'RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic');
});

test('Phase 24 PolyGrid, EndFade, PentaBlues, BlogFig, EarSet, RhythmRest, TitleGuard & SubdivMs pass in PWA', async () => {
  const parity24 = await computePhase24ParityVector();
  console.log(`PWA_PHASE24_PARITY=${parity24}`);
  assert.equal(parity24, EXPECTED_PHASE24_PARITY);
  const earLeak = verifyEarIntervalSetPacket('Send set to parent@example.com', true);
  assert.equal(earLeak.redactedPiiCount, 1);
  assert.equal(earLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateSubdivisionMsToken(120), 'SubdivMs-120BPM-Q500-E250-S125-NoMic');
});

test('Phase 25 MeterShift, NoiseFloor, SymScale, BlogLang, MilestoneReview, CadenceDeck, NonTextUI & OvertoneCents pass in PWA', async () => {
  const parity25 = await computePhase25ParityVector();
  console.log(`PWA_PHASE25_PARITY=${parity25}`);
  assert.equal(parity25, EXPECTED_PHASE25_PARITY);
  const msLeak = verifyMilestoneReviewPacket('Send milestone to parent@example.com', true);
  assert.equal(msLeak.redactedPiiCount, 1);
  assert.equal(msLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateOvertoneCentsToken(), 'OvertoneCents-H2_1200-H3_1902-H4_2400-H5_2786-NoMic');
});

test('Phase 26 DotQtrPulse, DcOffset, AugDimLab, BlogTime, RepertoireBalance, OrnDeck, TapAlt & TetCents pass in PWA', async () => {
  const parity26 = await computePhase26ParityVector();
  console.log(`PWA_PHASE26_PARITY=${parity26}`);
  assert.equal(parity26, EXPECTED_PHASE26_PARITY);
  const repLeak = verifyRepertoireBalancePacket('Send repertoire to student@example.com', true);
  assert.equal(repLeak.redactedPiiCount, 1);
  assert.equal(repLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateSemitoneCentsToken(), 'TetCents-m2_100-M3_400-P5_700-P8_1200-NoMic');
});

test('Phase 27 CutTime, LraSpec, SusAddLab, BlogAbbr, ProgDrill, FormDeck, KeyTrap & PitchCal pass in PWA', async () => {
  const parity27 = await computePhase27ParityVector();
  console.log(`PWA_PHASE27_PARITY=${parity27}`);
  assert.equal(parity27, EXPECTED_PHASE27_PARITY);
  const progLeak = verifyProgDrillPacket('Send drill to student@example.com', true);
  assert.equal(progLeak.redactedPiiCount, 1);
  assert.equal(progLeak.parityToken.includes('-PaidBlocked-'), true);
  assert.equal(evaluateConcertPitchToken(), 'PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic');
});

test('Phase 28 TripletFeel, DialogLufs, SixthChord, BlogLand, CadenceDrill, InvDeck, TimeGuard & SemiFreq pass in PWA', async () => {
  const parity28 = await computePhase28ParityVector();
  console.log(`PWA_PHASE28_PARITY=${parity28}`);
  assert.equal(parity28, EXPECTED_PHASE28_PARITY);
  const cadLeak = verifyCadenceDrillPacket('Email cadence drill to pupil@example.com', true);
  assert.equal(cadLeak.redactedPiiCount, 1);
  assert.equal(evaluateSemitoneFreqToken(), 'SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic');
});

test('Phase 29 Offbeat, IntroTrim, NinthLab, BlogMeas, KeySigDrill, DegDeck, TabOrder & OctRatio pass in PWA', async () => {
  const parity29 = await computePhase29ParityVector();
  console.log(`PWA_PHASE29_PARITY=${parity29}`);
  assert.equal(parity29, EXPECTED_PHASE29_PARITY);
  const ksLeak = verifyKeySigDrillPacket('Email key sigs to pupil@example.com', true);
  assert.equal(ksLeak.redactedPiiCount, 1);
  assert.equal(evaluateOctaveRatioToken(), 'OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic');
});

test('Phase 30 DotEighth, Headroom, TriSub, BlogPart, ModeDrill, QualDeck, TxtSpace & FifthBeat pass in PWA', async () => {
  const parity30 = await computePhase30ParityVector();
  console.log(`PWA_PHASE30_PARITY=${parity30}`);
  assert.equal(parity30, EXPECTED_PHASE30_PARITY);
  const mLeak = verifyModeDrillPacket('Email modes to pupil@example.com', true);
  assert.equal(mLeak.redactedPiiCount, 1);
  assert.equal(evaluateFifthBeatToken(), 'FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic');
});

test('Phase 31 DblDot, SmpRate, AltDom, BlogCite, InvDrill, MeterDeck, MotAlt & ThirdBeat pass in PWA', async () => {
  const parity31 = await computePhase31ParityVector();
  console.log(`PWA_PHASE31_PARITY=${parity31}`);
  assert.equal(parity31, EXPECTED_PHASE31_PARITY);
  const invLeak = verifyInvDrillPacket('Email inversions to pupil@example.com', true);
  assert.equal(invLeak.redactedPiiCount, 1);
  assert.equal(evaluateThirdBeatToken(), 'ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic');
});

test('Phase 32 QuinSep, StBal, QuartQuint, BlogDet, IntQualDrill, ArticDeck, FocApp & FourthBeat pass in PWA', async () => {
  const parity32 = await computePhase32ParityVector();
  console.log(`PWA_PHASE32_PARITY=${parity32}`);
  assert.equal(parity32, EXPECTED_PHASE32_PARITY);
  const iqLeak = verifyIntQualDrillPacket('Email intervals to pupil@example.com', true);
  assert.equal(iqLeak.redactedPiiCount, 1);
  assert.equal(evaluateFourthBeatToken(), 'FourthBeat-F4_349p23-Just348p83-1p18Hz-p2c-NoMic');
});

test('Phase 33 CrossRhy, CrestGrd, UpStruct, BlogDfn, ScaleDrill, ClefRef, Reflow320 & Min3Beat pass in PWA', async () => {
  const parity33 = await computePhase33ParityVector();
  console.log(`PWA_PHASE33_PARITY=${parity33}`);
  assert.equal(parity33, EXPECTED_PHASE33_PARITY);
  const scLeak = verifyScaleDrillPacket('Email scales to pupil@example.com', true);
  assert.equal(scLeak.redactedPiiCount, 1);
  assert.equal(evaluateMinorThirdBeatToken(), 'Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic');
});

test('Phase 34 MetGrid, SibGrd, Drop2Lab, BlogKbd, TriadDrill, KeyCirc, FocVis & Maj6Beat pass in PWA', async () => {
  const parity34 = await computePhase34ParityVector();
  console.log(`PWA_PHASE34_PARITY=${parity34}`);
  assert.equal(parity34, EXPECTED_PHASE34_PARITY);
  const trLeak = verifyTriadDrillPacket('Email triads to pupil@example.com', true);
  assert.equal(trLeak.redactedPiiCount, 1);
  assert.equal(evaluateMajorSixthBeatToken(), 'Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic');
});

test('Phase 35 CompDot, RumbGrd, Drop3Lab, BlogSamp, SeventhDrill, IntRef, DragAlt & Min6Beat pass in PWA', async () => {
  const parity35 = await computePhase35ParityVector();
  console.log(`PWA_PHASE35_PARITY=${parity35}`);
  assert.equal(parity35, EXPECTED_PHASE35_PARITY);
  const sLeak = verifySeventhDrillPacket('Email sevenths to pupil@example.com', true);
  assert.equal(sLeak.redactedPiiCount, 1);
  assert.equal(evaluateMinorSixthBeatToken(), 'Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic');
});

test('Phase 36 AllaBrv, PopGrd, RootlessA, BlogVar, CadTypeDrill, TempoRef, TgtSpc & Maj2Beat pass in PWA', async () => {
  const parity36 = await computePhase36ParityVector();
  console.log(`PWA_PHASE36_PARITY=${parity36}`);
  assert.equal(parity36, EXPECTED_PHASE36_PARITY);
  const cLeak = verifyCadenceTypeDrillPacket('Email cadences to pupil@example.com', true);
  assert.equal(cLeak.redactedPiiCount, 1);
  assert.equal(evaluateMajorSecondBeatToken(), 'Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic');
});

test('Phase 37 OddSub, RevGrd, RootlessB, BlogMark, RhyGridDrill, DynRef, HelpLoc & Maj7Beat pass in PWA', async () => {
  const parity37 = await computePhase37ParityVector();
  console.log(`PWA_PHASE37_PARITY=${parity37}`);
  assert.equal(parity37, EXPECTED_PHASE37_PARITY);
  const rLeak = verifyRhythmGridDrillPacket('Email rhythm grid to pupil@example.com', true);
  assert.equal(rLeak.redactedPiiCount, 1);
  assert.equal(evaluateMajorSeventhBeatToken(), 'Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic');
});

test('Phase 38 AddMet, DuckGrd, ShellLab, BlogQuote, ScalDegDrill, ExprRef, RedEnt & Min7Beat pass in PWA', async () => {
  const parity38 = computePhase38ParityVector();
  console.log(`PWA_PHASE38_PARITY=${parity38}`);
  assert.equal(parity38, EXPECTED_PHASE38_PARITY);
  assert.equal(evaluateMinorSeventhBeatRate(), 'Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic');
});

test('First 50 of 400-Feature Expansion (Features 305–354 -> 354/400) pass in PWA', async () => {
  const parity50 = computeFirst50ParityVector();
  console.log(`PWA_FIRST50_PARITY=${parity50}`);
  assert.equal(parity50, EXPECTED_FIRST50_PARITY);
  assert.equal(FIRST50_COUNTS.totalNew, 50);
  assert.equal(FIRST50_COUNTS.totalLive, 354);
});

test('Final 46 of 400-Feature Expansion (Features 355–400 -> 400/400 Milestone) pass in PWA', async () => {
  const parity46 = computeFinal46ParityVector();
  console.log(`PWA_FINAL46_PARITY=${parity46}`);
  assert.equal(parity46, EXPECTED_FINAL46_PARITY);
  assert.equal(FINAL46_COUNTS.totalNew, 46);
  assert.equal(FINAL46_COUNTS.totalLive, 400);
});
