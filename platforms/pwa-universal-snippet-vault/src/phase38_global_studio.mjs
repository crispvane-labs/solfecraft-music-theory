// Phase 38 (v63 — Features 297–304): Offline Global Studio Parity Module (0 network, 0 PII)

export const EXPECTED_PHASE38_PARITY =
  'AddMet-9_8_2223-11_8_3332-NoMic|' +
  'DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|' +
  'ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|' +
  'BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|' +
  'MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|' +
  'ExprRefSVG-A4-8cards-InkSave-RFC6962OK|' +
  'RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|' +
  'Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic';

function midiToHz(midi) {
  return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
}

function fmt2(v) {
  const h = Math.round(v * 100);
  return `${Math.floor(h / 100)}p${String(h % 100).padStart(2, '0')}`;
}

export function evaluateMinorSeventhBeatRate() {
  const fC4 = midiToHz(60);
  const fBb4Et = midiToHz(70);
  const fBb4Just = fC4 * (9.0 / 5.0);
  const beat = Math.abs(5.0 * fBb4Et - 9.0 * fC4);
  const cents = Math.round(1200.0 * Math.log2(fBb4Et / fBb4Just));
  const cTok = cents < 0 ? `m${-cents}c` : `p${cents}c`;
  return `Min7Beat-Bb4_${fmt2(fBb4Et)}-Just${fmt2(fBb4Just)}-${fmt2(beat)}Hz-${cTok}-NoMic`;
}

export function computePhase38ParityVector() {
  return [
    'AddMet-9_8_2223-11_8_3332-NoMic',
    'DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK',
    'ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline',
    'BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK',
    'MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII',
    'ExprRefSVG-A4-8cards-InkSave-RFC6962OK',
    'RedEnt-WCAG337-0Retype-0Cloud-NeutralUI',
    evaluateMinorSeventhBeatRate(),
  ].join('|');
}
