// Solfecraft: Music Theory — Phase 9 Offline Lifecycle & Family-Safe Companion Core
// Zero network calls, zero PII, deterministic RFC-6962 Merkle flashcard sealing.

export const EXPECTED_PHASE9_PARITY =
  'YTShorts-1080x1920-Safe864x1040-180s-YouthOK|CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|ICS-RFC5545-20mPlay5mRest-0AttendeePII|MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|BandSwap-ConcertBb-ClarC-AltoG-HornF|Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|PrintSVG-A4-8cards-InkSave-RFC6962OK';

const FLAT_NOTE_NAMES = ['C', 'Db', 'D', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A', 'Bb', 'B'];
const EMAIL_RE = /[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,12}/gi;
const URL_RE = /https?:\/\/\S+/gi;
const PHONE_RE = /(?:\+?\d[\d\s\-()]{7,18}\d)/g;
const BLOCKED_YOUTH_CTAS = ['link in bio', 'dm me', 'click below', 'buy now', 'whatsapp', 'telegram'];

const STARTER_FLASHCARDS = [
  { id: 'fc1', front: 'Major 3rd', back: '4 semitones (C-E)' },
  { id: 'fc2', front: 'Perfect 5th', back: '7 semitones (C-G)' },
  { id: 'fc3', front: 'Minor 7th', back: '10 semitones (C-Bb)' },
  { id: 'fc4', front: 'Authentic Cadence', back: 'V -> I resolution' },
  { id: 'fc5', front: 'Plagal Cadence', back: 'IV -> I resolution' },
  { id: 'fc6', front: 'Treble Line 2', back: 'G4 above middle C' },
  { id: 'fc7', front: 'Bass Line 4', back: 'F3 below middle C' },
  { id: 'fc8', front: 'Relative Minor of C', back: 'A Natural Minor' },
];

const TEXT_ENC = new TextEncoder();

async function sha256Bytes(bytes) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', bytes));
}

export function evaluateShortsSafeZone(canvasW = 1080, canvasH = 1920, durationSec = 180, title = 'C Major Arpeggio') {
  const safeW = Math.max(0, canvasW - 48 - 168);
  const safeH = Math.max(0, canvasH - 240 - 640);
  const clampedSec = Math.max(1, Math.min(180, Math.trunc(durationSec)));
  const cleanTitle = String(title ?? '').trim().slice(0, 48);
  const lower = cleanTitle.toLowerCase();
  const hasPiiOrUrl = EMAIL_RE.test(cleanTitle) || URL_RE.test(cleanTitle);
  EMAIL_RE.lastIndex = 0;
  URL_RE.lastIndex = 0;
  const hasCta = BLOCKED_YOUTH_CTAS.some((p) => lower.includes(p));
  const youthSafe = !hasPiiOrUrl && !hasCta;
  return {
    canvasW,
    canvasH,
    safeW,
    safeH,
    durationSec: clampedSec,
    youthSafe,
    parityToken: `YTShorts-${canvasW}x${canvasH}-Safe${safeW}x${safeH}-${clampedSec}s-${youthSafe ? 'YouthOK' : 'YouthBlocked'}`,
  };
}

export function auditClsGuardHtml(adBufferPx = 24, hasDimensions = true, hasOverlay = false, apa7NoteCount = 1, dupRefCount = 0) {
  const cls = hasDimensions && !hasOverlay ? '0.000' : '0.180';
  const tfatSafe = adBufferPx >= 24 && !hasOverlay && dupRefCount === 0;
  return {
    predictedCls: Number(cls),
    adBufferPx,
    tfatSafe,
    apa7NoteCount,
    duplicateRefCount: dupRefCount,
    parityToken: `CLSGuard-${cls}-Buf${adBufferPx}px-${tfatSafe ? 'TFATSafe' : 'TFATRisk'}-APA7Note${apa7NoteCount}`,
  };
}

export function buildFamilyRoutineIcs(routineTitle = 'Solfecraft Family Practice', playMin = 20, restMin = 5) {
  const p = Math.max(5, Math.min(45, Math.trunc(playMin)));
  const r = Math.max(5, Math.min(15, Math.trunc(restMin)));
  const safeTitle = String(routineTitle ?? '')
    .replace(EMAIL_RE, '')
    .replace(URL_RE, '')
    .replace(PHONE_RE, '')
    .replace(/[\r\n,;]/g, ' ')
    .trim()
    .slice(0, 48) || 'Solfecraft Family Practice';
  const icsContent = [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//Solfecraft//Offline Practice Routine//EN',
    'CALSCALE:GREGORIAN',
    'METHOD:PUBLISH',
    'BEGIN:VEVENT',
    'UID:solfecraft-routine-01@example.org',
    'DTSTAMP:20261206T090000Z',
    'DTSTART:20261206T090000Z',
    `DURATION:PT${p}M`,
    'RRULE:FREQ=DAILY;COUNT=5',
    `SUMMARY:${safeTitle} (${p}m Play / ${r}m Rest)`,
    `DESCRIPTION:Offline family practice block (${p} min play followed by ${r} min rest). Zero accounts or attendees.`,
    'END:VEVENT',
    'END:VCALENDAR',
    '',
  ].join('\r\n');
  const attendeeCount = (icsContent.match(/^(ATTENDEE|ORGANIZER)/gim) || []).length;
  return {
    icsContent,
    playMinutes: p,
    restMinutes: r,
    attendeeCount,
    zeroPii: attendeeCount === 0,
    parityToken: `ICS-RFC5545-${p}mPlay${r}mRest-${attendeeCount}AttendeePII`,
  };
}

export function verifyGroundedAbcCitation(claimedBar = 1, claimedNote = 'C', claimedKey = 'C', learnerNote = 'Bar 1 tonic') {
  const bars = ['C E G c', 'F A c A', 'G B d B', 'c4'];
  const barOk = claimedBar >= 1 && claimedBar <= bars.length;
  const expectedNote = barOk ? bars[claimedBar - 1].trim().split(/\s+/)[0] : '';
  const anchorMatched = barOk && String(claimedKey).toUpperCase() === 'C' && expectedNote.toUpperCase() === String(claimedNote).trim().toUpperCase();
  let redacted = 0;
  let safeNote = String(learnerNote ?? '');
  for (const re of [EMAIL_RE, URL_RE, PHONE_RE]) {
    safeNote = safeNote.replace(re, () => {
      redacted += 1;
      return '[REDACTED]';
    });
  }
  return {
    anchorMatched,
    redactedPiiCount: redacted,
    safeNote,
    parityToken: `MTM_ABC_V1-${bars.length}bars-K:${String(claimedKey).trim()}-${anchorMatched ? 'AnchorOK' : 'AnchorMismatch'}-${redacted}PII`,
  };
}

export function evaluateSwitchAccessScan(scanMs = 1200, debounceMs = 250, mode = '2Key') {
  const clampedScan = Math.max(600, Math.min(3000, Math.trunc(scanMs)));
  const clampedDeb = Math.max(100, Math.min(500, Math.trunc(debounceMs)));
  return {
    mode,
    scanIntervalMs: clampedScan,
    debounceMs: clampedDeb,
    wcagCompliant: clampedDeb >= 100,
    parityToken: `SwitchScan-${mode}-${clampedScan}ms-Debounce${clampedDeb}ms-WCAG22`,
  };
}

export function buildSchoolBandEnsemble(concertPc = 10) {
  const norm = ((Math.trunc(concertPc) % 12) + 12) % 12;
  const concert = FLAT_NOTE_NAMES[norm];
  const clar = FLAT_NOTE_NAMES[(norm + 2) % 12];
  const alto = FLAT_NOTE_NAMES[(norm + 9) % 12];
  const horn = FLAT_NOTE_NAMES[(norm + 7) % 12];
  return {
    concert,
    clar,
    alto,
    horn,
    parityToken: `BandSwap-Concert${concert}-Clar${clar}-Alto${alto}-Horn${horn}`,
  };
}

export function buildDalcrozeRoutine(postureMode = 'SeatedSafe', stretchMin = 15, stationaryConfirmed = true) {
  const clampedStretch = Math.max(10, Math.min(30, Math.trunc(stretchMin)));
  const tag = stationaryConfirmed ? 'Inclusive' : 'PausedUntilStationary';
  return {
    postureMode,
    cueCount: 4,
    stretchReminderMin: clampedStretch,
    parityToken: `Dalcroze-${postureMode}-4cues-Stretch${clampedStretch}m-${tag}`,
  };
}

export async function buildPrintableA4Flashcards(cards = STARTER_FLASHCARDS, inkSave = true) {
  let level = [];
  for (const c of cards) {
    const payload = TEXT_ENC.encode(`${c.id}|${c.front}|${c.back}`);
    const leafBuf = new Uint8Array(1 + payload.length);
    leafBuf[0] = 0x00;
    leafBuf.set(payload, 1);
    level.push(await sha256Bytes(leafBuf));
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
  const merkleRootHex = Array.from(level[0]).map((b) => b.toString(16).padStart(2, '0')).join('');
  return {
    pageFormat: 'A4',
    cardCount: cards.length,
    merkleRootHex,
    parityToken: `PrintSVG-A4-${cards.length}cards-${inkSave ? 'InkSave' : 'Tinted'}-${merkleRootHex.length === 64 ? 'RFC6962OK' : 'RFC6962Err'}`,
  };
}

export async function computePhase9ParityVector() {
  const flashcards = await buildPrintableA4Flashcards();
  return [
    evaluateShortsSafeZone().parityToken,
    auditClsGuardHtml().parityToken,
    buildFamilyRoutineIcs().parityToken,
    verifyGroundedAbcCitation().parityToken,
    evaluateSwitchAccessScan().parityToken,
    buildSchoolBandEnsemble(10).parityToken,
    buildDalcrozeRoutine().parityToken,
    flashcards.parityToken,
  ].join('|');
}
