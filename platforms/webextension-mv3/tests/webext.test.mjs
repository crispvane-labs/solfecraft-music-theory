/*
 * Solfecraft: Music Theory — MV3 WebExtension Compliance & Crypto Tests
 * Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
 */

import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  buildChord,
  buildScale,
  computePhase1ParityVector,
  computePhase2ParityVector,
  computePhase3ParityVector,
  computePhase4ParityVector,
  computePhase5ParityVector,
  computePhase6ParityVector,
  computePhase7ParityVector,
  computePhase8ParityVector,
  computePhase9ParityVector,
  computePhase10ParityVector,
  computePhase11ParityVector,
  computePhase12ParityVector,
  computePhase13ParityVector,
  computePhase14ParityVector,
  computePhase15ParityVector,
  computePhase16ParityVector,
  computePhase17ParityVector,
  computePhase18ParityVector,
  computePhase19ParityVector,
  computePhase20ParityVector,
  computePhase21ParityVector,
  computePhase22ParityVector,
  computePhase23ParityVector,
  computePhase24ParityVector,
  computePhase25ParityVector,
  computePhase26ParityVector,
  computePhase27ParityVector,
  computePhase28ParityVector,
  computePhase29ParityVector,
  computePhase30ParityVector,
  computePhase31ParityVector,
  computePhase32ParityVector,
  computePhase33ParityVector,
  computePhase34ParityVector,
  computePhase35ParityVector,
  computePhase36ParityVector,
  computePhase37ParityVector,
  computePhase38ParityVector,
  computeFirst50ParityVector,
  computeFinal46ParityVector,
  computeVaultMerkleRoot,
  decodeAndVerifyPortableVault,
  encodePortableVault,
  EXPECTED_PHASE8_PARITY,
  EXPECTED_PHASE9_PARITY,
  EXPECTED_PHASE10_PARITY,
  EXPECTED_PHASE11_PARITY,
  EXPECTED_PHASE12_PARITY,
  EXPECTED_PHASE13_PARITY,
  EXPECTED_PHASE14_PARITY,
  EXPECTED_PHASE15_PARITY,
  EXPECTED_PHASE16_PARITY,
  EXPECTED_PHASE17_PARITY,
  EXPECTED_PHASE18_PARITY,
  EXPECTED_PHASE19_PARITY,
  EXPECTED_PHASE20_PARITY,
  EXPECTED_PHASE21_PARITY,
  EXPECTED_PHASE22_PARITY,
  EXPECTED_PHASE23_PARITY,
  EXPECTED_PHASE24_PARITY,
  EXPECTED_PHASE25_PARITY,
  EXPECTED_PHASE26_PARITY,
  EXPECTED_PHASE27_PARITY,
  EXPECTED_PHASE28_PARITY,
  EXPECTED_PHASE29_PARITY,
  EXPECTED_PHASE30_PARITY,
  EXPECTED_PHASE31_PARITY,
  EXPECTED_PHASE32_PARITY,
  EXPECTED_PHASE33_PARITY,
  EXPECTED_PHASE34_PARITY,
  EXPECTED_PHASE35_PARITY,
  EXPECTED_PHASE36_PARITY,
  EXPECTED_PHASE37_PARITY,
  EXPECTED_PHASE38_PARITY,
  EXPECTED_FIRST50_PARITY,
  EXPECTED_FINAL46_PARITY,
  formatIntervals,
  formatMidi,
  SENSORY_CALM_GAIN,
  starterSnippets,
} from '../src/theory_core.mjs';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');

test('MV3 WebExtension computes identical starter Merkle root and enforces PII/validation gate', async () => {
  const rootHex = await computeVaultMerkleRoot(starterSnippets());
  console.log(`WEBEXT_STARTER_VAULT_MERKLE_ROOT=${rootHex}`);
  assert.equal(rootHex.length, 64);

  const json = await encodePortableVault(starterSnippets());
  assert.equal(json.includes('MTM_SNIPPET_VAULT_V1'), true);
  assert.equal(json.includes('targetCompatibility'), true);

  const decoded = await decodeAndVerifyPortableVault(json);
  assert.equal(decoded.merkleRootHex, rootHex);
  assert.equal(decoded.snippets.length, 3);
  await assert.rejects(() => decodeAndVerifyPortableVault(json.replace('"bpm": 112', '"bpm": 113')));

  await assert.rejects(() =>
    computeVaultMerkleRoot([{
      id: 'bad',
      title: 'leak@example.com',
      keySignature: 'C Major',
      romanProgression: 'I-V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'test',
    }]),
  );
  await assert.rejects(() =>
    computeVaultMerkleRoot([{
      id: 'bad_pipe',
      title: 'A|B',
      keySignature: 'C Major',
      romanProgression: 'I-V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'test',
    }]),
  );
  await assert.rejects(() =>
    computeVaultMerkleRoot([{
      id: 'bad_tag',
      title: 'Safe Title',
      keySignature: 'C Major',
      romanProgression: 'I-V',
      midiNotes: [60, 64, 67],
      bpm: 100,
      tag: 'leak@example.com',
    }]),
  );

  assert.deepEqual(buildChord(0, 'maj7'), [60, 64, 67, 71]);
  assert.deepEqual(buildScale(0, 'major'), [60, 62, 64, 65, 67, 69, 71, 72]);
  assert.equal(formatIntervals([0, 2, 4, 5, 7, 9, 11]), 'P1 M2 M3 P4 P5 M6 M7');
  assert.equal(formatMidi(60), 'C4');

  const p1 = computePhase1ParityVector();
  console.log(`WEBEXT_PHASE1_PARITY=${p1}`);
  assert.equal(p1, 'H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9');
  assert.equal(SENSORY_CALM_GAIN, 0.65);

  const p2 = computePhase2ParityVector();
  console.log(`WEBEXT_PHASE2_PARITY=${p2}`);
  assert.equal(p2, 'Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii');

  const p3 = computePhase3ParityVector();
  console.log(`WEBEXT_PHASE3_PARITY=${p3}`);
  assert.equal(p3, 'Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64');

  const p4 = computePhase4ParityVector();
  console.log(`WEBEXT_PHASE4_PARITY=${p4}`);
  assert.equal(
    p4,
    "1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣",
  );

  const p5 = computePhase5ParityVector();
  console.log(`WEBEXT_PHASE5_PARITY=${p5}`);
  assert.equal(
    p5,
    'BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60',
  );

  const p6 = await computePhase6ParityVector();
  console.log(`WEBEXT_PHASE6_PARITY=${p6}`);
  assert.equal(
    p6,
    'YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8',
  );

  const p7 = await computePhase7ParityVector();
  console.log(`WEBEXT_PHASE7_PARITY=${p7}`);
  assert.equal(
    p7,
    'YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE',
  );

  const p8 = computePhase8ParityVector();
  console.log(`WEBEXT_PHASE8_PARITY=${p8}`);
  assert.equal(p8, EXPECTED_PHASE8_PARITY);

  const p9 = await computePhase9ParityVector();
  console.log(`WEBEXT_PHASE9_PARITY=${p9}`);
  assert.equal(p9, EXPECTED_PHASE9_PARITY);

  const p10 = await computePhase10ParityVector();
  console.log(`WEBEXT_PHASE10_PARITY=${p10}`);
  assert.equal(p10, EXPECTED_PHASE10_PARITY);

  const p11 = await computePhase11ParityVector();
  console.log(`WEBEXT_PHASE11_PARITY=${p11}`);
  assert.equal(p11, EXPECTED_PHASE11_PARITY);

  const p12 = await computePhase12ParityVector();
  console.log(`WEBEXT_PHASE12_PARITY=${p12}`);
  assert.equal(p12, EXPECTED_PHASE12_PARITY);

  const p13 = await computePhase13ParityVector();
  console.log(`WEBEXT_PHASE13_PARITY=${p13}`);
  assert.equal(p13, EXPECTED_PHASE13_PARITY);

  const p14 = await computePhase14ParityVector();
  console.log(`WEBEXT_PHASE14_PARITY=${p14}`);
  assert.equal(p14, EXPECTED_PHASE14_PARITY);

  const p15 = await computePhase15ParityVector();
  console.log(`WEBEXT_PHASE15_PARITY=${p15}`);
  assert.equal(p15, EXPECTED_PHASE15_PARITY);

  const p16 = await computePhase16ParityVector();
  console.log(`WEBEXT_PHASE16_PARITY=${p16}`);
  assert.equal(p16, EXPECTED_PHASE16_PARITY);

  const p17 = await computePhase17ParityVector();
  console.log(`WEBEXT_PHASE17_PARITY=${p17}`);
  assert.equal(p17, EXPECTED_PHASE17_PARITY);

  const p18 = await computePhase18ParityVector();
  console.log(`WEBEXT_PHASE18_PARITY=${p18}`);
  assert.equal(p18, EXPECTED_PHASE18_PARITY);

  const p19 = await computePhase19ParityVector();
  console.log(`WEBEXT_PHASE19_PARITY=${p19}`);
  assert.equal(p19, EXPECTED_PHASE19_PARITY);

  const p20 = await computePhase20ParityVector();
  console.log(`WEBEXT_PHASE20_PARITY=${p20}`);
  assert.equal(p20, EXPECTED_PHASE20_PARITY);

  const p21 = await computePhase21ParityVector();
  console.log(`WEBEXT_PHASE21_PARITY=${p21}`);
  assert.equal(p21, EXPECTED_PHASE21_PARITY);

  const p22 = await computePhase22ParityVector();
  console.log(`WEBEXT_PHASE22_PARITY=${p22}`);
  assert.equal(p22, EXPECTED_PHASE22_PARITY);

  const p23 = await computePhase23ParityVector();
  console.log(`WEBEXT_PHASE23_PARITY=${p23}`);
  assert.equal(p23, EXPECTED_PHASE23_PARITY);

  const p24 = await computePhase24ParityVector();
  console.log(`WEBEXT_PHASE24_PARITY=${p24}`);
  assert.equal(p24, EXPECTED_PHASE24_PARITY);

  const p25 = await computePhase25ParityVector();
  console.log(`WEBEXT_PHASE25_PARITY=${p25}`);
  assert.equal(p25, EXPECTED_PHASE25_PARITY);

  const p26 = await computePhase26ParityVector();
  console.log(`WEBEXT_PHASE26_PARITY=${p26}`);
  assert.equal(p26, EXPECTED_PHASE26_PARITY);

  const p27 = await computePhase27ParityVector();
  console.log(`WEBEXT_PHASE27_PARITY=${p27}`);
  assert.equal(p27, EXPECTED_PHASE27_PARITY);

  const p28 = await computePhase28ParityVector();
  console.log(`WEBEXT_PHASE28_PARITY=${p28}`);
  assert.equal(p28, EXPECTED_PHASE28_PARITY);

  const p29 = await computePhase29ParityVector();
  console.log(`WEBEXT_PHASE29_PARITY=${p29}`);
  assert.equal(p29, EXPECTED_PHASE29_PARITY);

  const p30 = await computePhase30ParityVector();
  console.log(`WEBEXT_PHASE30_PARITY=${p30}`);
  assert.equal(p30, EXPECTED_PHASE30_PARITY);

  const p31 = await computePhase31ParityVector();
  console.log(`WEBEXT_PHASE31_PARITY=${p31}`);
  assert.equal(p31, EXPECTED_PHASE31_PARITY);

  const p32 = await computePhase32ParityVector();
  console.log(`WEBEXT_PHASE32_PARITY=${p32}`);
  assert.equal(p32, EXPECTED_PHASE32_PARITY);

  const p33 = await computePhase33ParityVector();
  console.log(`WEBEXT_PHASE33_PARITY=${p33}`);
  assert.equal(p33, EXPECTED_PHASE33_PARITY);

  const p34 = await computePhase34ParityVector();
  console.log(`WEBEXT_PHASE34_PARITY=${p34}`);
  assert.equal(p34, EXPECTED_PHASE34_PARITY);

  const p35 = await computePhase35ParityVector();
  console.log(`WEBEXT_PHASE35_PARITY=${p35}`);
  assert.equal(p35, EXPECTED_PHASE35_PARITY);

  const p36 = await computePhase36ParityVector();
  console.log(`WEBEXT_PHASE36_PARITY=${p36}`);
  assert.equal(p36, EXPECTED_PHASE36_PARITY);

  const p37 = await computePhase37ParityVector();
  console.log(`WEBEXT_PHASE37_PARITY=${p37}`);
  assert.equal(p37, EXPECTED_PHASE37_PARITY);

  const p38 = await computePhase38ParityVector();
  console.log(`WEBEXT_PHASE38_PARITY=${p38}`);
  assert.equal(p38, EXPECTED_PHASE38_PARITY);

  const p50 = await computeFirst50ParityVector();
  console.log(`WEBEXT_FIRST50_PARITY=${p50}`);
  assert.equal(p50, EXPECTED_FIRST50_PARITY);

  const p46 = computeFinal46ParityVector();
  console.log(`WEBEXT_FINAL46_PARITY=${p46}`);
  assert.equal(p46, EXPECTED_FINAL46_PARITY);
});

test('Generated ZIP archives, clean PNG icons, and compliant manifests exist', () => {
  const chromeZip = path.join(ROOT, 'dist', 'mtm-webextension-chromium-mv3.zip');
  const firefoxZip = path.join(ROOT, 'dist', 'mtm-webextension-firefox-mv3.zip');
  assert.equal(fs.existsSync(chromeZip), true);
  assert.equal(fs.existsSync(firefoxZip), true);
  assert.ok(fs.statSync(chromeZip).size > 500 && fs.statSync(chromeZip).size < 2 * 1024 * 1024 * 1024);

  const manifest = JSON.parse(fs.readFileSync(path.join(ROOT, 'manifest.json'), 'utf8'));
  assert.equal(manifest.manifest_version, 3);
  assert.equal('author' in manifest, false);
  assert.ok(manifest.description.length <= 132);
  assert.deepEqual(manifest.permissions, ['storage']);
});
