export const EXPECTED_PHASE7_PARITY =
  'YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE';

const TEXT_ENC = new TextEncoder();
const PII_REDACT_RE = /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|\/Users\/[^\s,;]+|\/home\/[^\s,;]+|[A-Za-z]:\\[^\s,;]+|https?:\/\/[^\s,;]+|\+?\d[\d\s().-]{6,}\d)/gi;

export const GAMELAN_TUNINGS = {
  pelog7: { code: 'Pelog7', label: 'Javanese Pelog (7-Tone)', cents: [0, 120, 270, 540, 670, 790, 950] },
  slendro5: { code: 'Slendro5', label: 'Javanese Slendro (5-Tone)', cents: [0, 240, 480, 720, 960] },
  pelogNem5: { code: 'PelogNem5', label: 'Pelog Pathet Nem (5-Tone)', cents: [0, 120, 270, 670, 790] },
};

export const HISTORICAL_TEMPERAMENTS = {
  werck3: { code: 'WerckIII', label: 'Werckmeister III (1691)', fifthTenthCents: 6961 },
  meantone: { code: 'MeantoneQC', label: 'Quarter-Comma Meantone (1523)', fifthTenthCents: 6966 },
  kirn3: { code: 'KirnIII', label: 'Kirnberger III (1779)', fifthTenthCents: 6966 },
  vallotti: { code: 'Vallotti', label: 'Vallotti (1754)', fifthTenthCents: 6980 },
  pythag: { code: 'Pythag', label: 'Pythagorean 3:2', fifthTenthCents: 7020 },
};

export function evaluateCreatorCueSheet(
  chapters = [
    { startSec: 0, title: 'Intro Cadence' },
    { startSec: 24, title: 'ii-V-I Breakdown' },
    { startSec: 52, title: 'Modal Turnaround' },
    { startSec: 88, title: 'Practice Loop' },
  ],
  measuredLufsTenths = -142,
  truePeakTenthsDb = -12,
) {
  const sorted = [...chapters].sort((a, b) => a.startSec - b.startSec);
  const anchor = sorted.length > 0 && sorted[0].startSec === 0 ? '00:00' : 'ERR';
  const peakStatus = truePeakTenthsDb <= -10 ? 'PeakSafe' : 'PeakTrim';
  const sign = measuredLufsTenths < 0 ? '-' : '';
  const absT = Math.abs(measuredLufsTenths);
  const lufsStr = `${sign}${Math.trunc(absT / 10)}.${absT % 10}`;
  return {
    chapterCount: sorted.length,
    peakStatus,
    parityToken: `YT-${sorted.length}ch-${anchor}-${lufsStr}LUFS-${peakStatus}`,
  };
}

export async function sealProceduralStem(
  stemId = 'c_maj_ii_v_i',
  keySignature = 'C Major',
  chordsCsv = '62,65,69,72-67,71,74,77-60,64,67,71',
  bpm = 108,
  bars = 4,
) {
  const label = TEXT_ENC.encode(`${stemId}.stem`);
  const payload = TEXT_ENC.encode(`MTM_STEM_V1|${stemId}|${keySignature}|${chordsCsv}|${bpm}|${bars}bars|CC0-Procedural`);
  const buf = new Uint8Array(1 + label.length + 1 + payload.length);
  buf[0] = 0x00;
  buf.set(label, 1);
  buf[1 + label.length] = 0x00;
  buf.set(payload, 2 + label.length);
  const hash = new Uint8Array(await crypto.subtle.digest('SHA-256', buf));
  const hex = Array.from(hash).map((b) => b.toString(16).padStart(2, '0')).join('');
  return { provenanceHashHex: hex, parityToken: `MTM_STEM_V1-${bars}b-${hex.slice(0, 12)}` };
}

export function exportBloggerLessonHtml(ideaCount = 2) {
  const html = [
    '<article style="font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, Helvetica, Arial, sans-serif;font-size:clamp(16px, 0.95rem + 0.35vw, 18.5px);line-height:1.75;color:#1f2937;">',
    '  <h2 style="font-size:clamp(19px, 1.05rem + 0.45vw, 22px);font-weight:700;color:#0f172a;">Idea 1: Voice-Leading the ii7-V7-Imaj7 Cadence</h2>',
    '  <p>Resolve the seventh of the supertonic chord down by semitone to the third of the dominant seventh.</p>',
    '  <hr style="width:100%;height:2px;border:0;background-color:#94a3b8;margin:28px 0;" />',
    '  <h2 style="font-size:clamp(19px, 1.05rem + 0.45vw, 22px);font-weight:700;color:#0f172a;">Idea 2: Hearing Guide-Tone Motion at Slow Tempo</h2>',
    '  <p>Loop bars at 75% tempo while sustaining only thirds and sevenths to lock harmonic gravity.</p>',
    '  <figure><figcaption><em>Note.</em> From <em>Guide-Tone Voice Leading Chart</em> [Diagram], by Open Music Theory Archive, 2026, Offline Study Diagram. CC0 1.0 Public Domain.</figcaption></figure>',
    '</article>',
  ].join('\n');
  return { html, parityToken: `BlogHTML-${ideaCount}ideas-APA7Note1-Ref0` };
}

export function buildSanitizedStudyBrief(
  topics = ['Phrygian bII vs Neapolitan N6', 'Half-diminished viiø7 vs iiø7'],
  learnerNote = 'Review N6 voice leading for student@example.com',
) {
  let redacted = 0;
  const scrub = (s) => s.replace(PII_REDACT_RE, () => {
    redacted += 1;
    return '[REDACTED_PII]';
  });
  const cleanTopics = topics.map((t) => scrub(t));
  const cleanNote = scrub(learnerNote);
  const markdown = [
    '# MTM_STUDY_BRIEF_V1 — Offline Socratic Music Theory Study Brief',
    `- Privacy Gate: Zero-PII local export (${redacted} token redacted)`,
    ...cleanTopics.map((t, i) => `${i + 1}. ${t}`),
    `- Practice Note: ${cleanNote}`,
  ].join('\n');
  return {
    markdown,
    redacted,
    parityToken: `MTM_STUDY_BRIEF_V1-${cleanTopics.length}t-Redacted${redacted}`,
  };
}

export function evaluateGamelanTuning(larasKey = 'pelog7') {
  const spec = GAMELAN_TUNINGS[larasKey] || GAMELAN_TUNINGS.pelog7;
  const sig = spec.cents.slice(1, 6).join(',');
  return { spec, parityToken: `${spec.code}-${sig}c-ICIP` };
}

export function evaluateOvertoneFft(fundamentalHz = 220, f2Hz = 1090, vowelCode = 'Ah', fftSize = 1024) {
  let bestH = 1;
  let bestDist = Infinity;
  for (let h = 1; h <= 8; h += 1) {
    const d = Math.abs(fundamentalHz * h - f2Hz);
    if (d < bestDist) {
      bestDist = d;
      bestH = h;
    }
  }
  return {
    dominantPartial: bestH,
    dominantHz: fundamentalHz * bestH,
    parityToken: `FFT${fftSize}-F0:${fundamentalHz}Hz-H${bestH}:${fundamentalHz * bestH}Hz-${vowelCode}`,
  };
}

export function realizeHistoricalContinuo(tempKey = 'werck3', concertA4Hz = 415, bassMidi = 52) {
  const spec = HISTORICAL_TEMPERAMENTS[tempKey] || HISTORICAL_TEMPERAMENTS.werck3;
  const fifth = Math.trunc((spec.fifthTenthCents + 5) / 10);
  const notes = [0, 3, 7, 8].map((iv) => bassMidi + iv);
  return {
    spec,
    fifth,
    notes,
    parityToken: `${spec.code}-A${concertA4Hz}-${fifth}c-FB65:${notes.join(',')}`,
  };
}

export function buildSpatialXrRubric(anonCode = 'STU-042', curriculumCode = 'AC9AMU8E01', widthDp = 960, targetDp = 56) {
  return {
    anonCode,
    curriculumCode,
    parityToken: `XR-${widthDp}dp-${targetDp}t-${curriculumCode}-ANON_CODE`,
  };
}

export async function computePhase7ParityVector() {
  const stem = await sealProceduralStem();
  return [
    evaluateCreatorCueSheet().parityToken,
    stem.parityToken,
    exportBloggerLessonHtml().parityToken,
    buildSanitizedStudyBrief().parityToken,
    evaluateGamelanTuning('pelog7').parityToken,
    evaluateOvertoneFft(220, 1090, 'Ah', 1024).parityToken,
    realizeHistoricalContinuo('werck3', 415, 52).parityToken,
    buildSpatialXrRubric().parityToken,
  ].join('|');
}
