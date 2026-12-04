const SHARP_STEPS = ['C', 'C', 'D', 'D', 'E', 'F', 'F', 'G', 'G', 'A', 'A', 'B'];
const SHARP_ALTERS = [0, 1, 0, 1, 0, 0, 1, 0, 1, 0, 1, 0];

export function encodeVlq(value) {
  let rem = Math.max(0, value | 0);
  const rev = [rem & 0x7f];
  rem >>>= 7;
  while (rem > 0) {
    rev.push((rem & 0x7f) | 0x80);
    rem >>>= 7;
  }
  rev.reverse();
  return rev;
}

export function sanitizeAsciiTitle(raw, fallback = 'Universal Snippet') {
  const cleaned = String(raw ?? '')
    .replace(/[^\x20-\x7E]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .slice(0, 48);
  return cleaned || fallback;
}

export function encodeNotesToMidi(notes, bpm = 112, title = 'Universal Snippet') {
  const safeBpm = Math.max(30, Math.min(240, Math.round(bpm || 112)));
  const safeTitle = sanitizeAsciiTitle(title);
  const cleanNotes = (notes || []).slice(0, 64).map((n) => Math.max(21, Math.min(108, Math.round(n))));
  const track = [];

  // Track Name meta FF 03
  track.push(0x00, 0xff, 0x03, ...encodeVlq(safeTitle.length));
  for (let i = 0; i < safeTitle.length; i += 1) {
    track.push(safeTitle.charCodeAt(i) & 0x7f);
  }

  // Tempo FF 51 03
  const usPerQuarter = Math.floor(60_000_000 / safeBpm);
  track.push(0x00, 0xff, 0x51, 0x03, (usPerQuarter >>> 16) & 0xff, (usPerQuarter >>> 8) & 0xff, usPerQuarter & 0xff);

  // Program change ch 0
  track.push(0x00, 0xc0, 0x00);

  const durVlq = encodeVlq(480);
  for (const n of cleanNotes) {
    track.push(0x00, 0x90, n, 88);
    track.push(...durVlq, 0x80, n, 0x00);
  }
  track.push(0x00, 0xff, 0x2f, 0x00);

  const header = [
    0x4d, 0x54, 0x68, 0x64,
    0x00, 0x00, 0x00, 0x06,
    0x00, 0x00, 0x00, 0x01, 0x01, 0xe0,
    0x4d, 0x54, 0x72, 0x6b,
    (track.length >>> 24) & 0xff,
    (track.length >>> 16) & 0xff,
    (track.length >>> 8) & 0xff,
    track.length & 0xff,
  ];
  return new Uint8Array([...header, ...track]);
}

export function escapeXml(raw) {
  return String(raw ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

export function encodeNotesToMusicXml(notes, title = 'Universal Snippet') {
  const safeTitle = escapeXml(sanitizeAsciiTitle(title));
  const rawList = Array.isArray(notes) && notes.length > 0 ? notes : [60];
  const cleanNotes = rawList.slice(0, 64).map((n) => Math.max(21, Math.min(108, Math.round(n))));
  const lines = [
    '<?xml version="1.0" encoding="UTF-8"?>',
    '<score-partwise version="4.0">',
    `  <work><work-title>${safeTitle}</work-title></work>`,
    '  <part-list><score-part id="P1"><part-name>Keyboard</part-name></score-part></part-list>',
    '  <part id="P1">',
  ];
  for (let start = 0, measureNum = 1; start < cleanNotes.length; start += 4, measureNum += 1) {
    const slice = cleanNotes.slice(start, start + 4);
    lines.push(`    <measure number="${measureNum}">`);
    if (measureNum === 1) {
      lines.push('      <attributes><divisions>1</divisions><key><fifths>0</fifths></key><time><beats>4</beats><beat-type>4</beat-type></time><clef><sign>G</sign><line>2</line></clef></attributes>');
    }
    for (const midi of slice) {
      const pc = ((midi % 12) + 12) % 12;
      const oct = Math.floor(midi / 12) - 1;
      const alterTag = SHARP_ALTERS[pc] ? `<alter>${SHARP_ALTERS[pc]}</alter>` : '';
      lines.push(`      <note><pitch><step>${SHARP_STEPS[pc]}</step>${alterTag}<octave>${oct}</octave></pitch><duration>1</duration><type>quarter</type></note>`);
    }
    for (let pad = slice.length; pad < 4; pad += 1) {
      lines.push('      <note><rest/><duration>1</duration><type>quarter</type></note>');
    }
    lines.push('    </measure>');
  }
  lines.push('  </part>', '</score-partwise>');
  return `${lines.join('\n')}\n`;
}
