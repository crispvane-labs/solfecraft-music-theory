export const NOTE_NAMES_SHARP = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B'];
export const NOTE_NAMES_FLAT = ['C', 'Db', 'D', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A', 'Bb', 'B'];

export const SCALE_FORMULAS = {
  major: { label: 'Major (Ionian)', intervals: [0, 2, 4, 5, 7, 9, 11] },
  natural_minor: { label: 'Natural Minor (Aeolian)', intervals: [0, 2, 3, 5, 7, 8, 10] },
  dorian: { label: 'Dorian Mode', intervals: [0, 2, 3, 5, 7, 9, 10] },
  phrygian: { label: 'Phrygian Mode', intervals: [0, 1, 3, 5, 7, 8, 10] },
  lydian: { label: 'Lydian Mode', intervals: [0, 2, 4, 6, 7, 9, 11] },
  mixolydian: { label: 'Mixolydian Mode', intervals: [0, 2, 4, 5, 7, 9, 10] },
  harmonic_minor: { label: 'Harmonic Minor', intervals: [0, 2, 3, 5, 7, 8, 11] },
  pentatonic_major: { label: 'Major Pentatonic', intervals: [0, 2, 4, 7, 9] },
};

export const CHORD_FORMULAS = {
  maj: { label: 'Major Triad', intervals: [0, 4, 7] },
  min: { label: 'Minor Triad', intervals: [0, 3, 7] },
  dom7: { label: 'Dominant 7th', intervals: [0, 4, 7, 10] },
  maj7: { label: 'Major 7th', intervals: [0, 4, 7, 11] },
  min7: { label: 'Minor 7th', intervals: [0, 3, 7, 10] },
  m7b5: { label: 'Half-Diminished (m7b5)', intervals: [0, 3, 6, 10] },
  dim7: { label: 'Diminished 7th', intervals: [0, 3, 6, 9] },
};

export function midiToHz(midi, concertA4Hz = 440) {
  const safeMidi = Math.max(21, Math.min(108, Number(midi) || 60));
  const safeA4 = Math.max(415, Math.min(466, Number(concertA4Hz) || 440));
  return safeA4 * Math.pow(2, (safeMidi - 69) / 12);
}

export function formatMidiNote(midi, preferFlats = false) {
  const clean = Math.max(0, Math.min(127, Math.round(midi)));
  const pc = ((clean % 12) + 12) % 12;
  const octave = Math.floor(clean / 12) - 1;
  const table = preferFlats ? NOTE_NAMES_FLAT : NOTE_NAMES_SHARP;
  return `${table[pc]}${octave}`;
}

export function buildChordMidi(rootPc, chordKey, octave = 4) {
  const spec = CHORD_FORMULAS[chordKey] || CHORD_FORMULAS.maj7;
  const base = (Math.max(1, Math.min(6, octave)) + 1) * 12 + (((rootPc % 12) + 12) % 12);
  return spec.intervals.map((i) => Math.max(21, Math.min(108, base + i)));
}

export function buildScaleMidi(rootPc, scaleKey, octave = 4) {
  const spec = SCALE_FORMULAS[scaleKey] || SCALE_FORMULAS.major;
  const base = (Math.max(1, Math.min(6, octave)) + 1) * 12 + (((rootPc % 12) + 12) % 12);
  return [...spec.intervals, 12].map((i) => Math.max(21, Math.min(108, base + i)));
}
