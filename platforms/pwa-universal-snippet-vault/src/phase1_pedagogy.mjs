export const PITCH_DIALECTS = {
  english: 'English (C/B/Bb)',
  german_nordic: 'German H/B',
  dutch: 'Dutch B/Bes',
  fixed_do: 'Fixed-Do',
  movable_do_minor: 'Movable-Do (Do-Min)',
  movable_la_minor: 'Movable-Do (La-Min)',
  japanese_iroha: 'Japanese Iroha',
};

export const DURATION_TERMS = {
  us: { whole: 'whole', half: 'half', quarter: 'quarter', eighth: 'eighth', sixteenth: 'sixteenth', measure: 'measure' },
  uk: { whole: 'semibreve', half: 'minim', quarter: 'crotchet', eighth: 'quaver', sixteenth: 'semiquaver', measure: 'bar' },
};

const TABLES = {
  english: {
    sharp: ['C', 'C♯', 'D', 'D♯', 'E', 'F', 'F♯', 'G', 'G♯', 'A', 'A♯', 'B'],
    flat: ['C', 'D♭', 'D', 'E♭', 'E', 'F', 'G♭', 'G', 'A♭', 'A', 'B♭', 'B'],
  },
  german_nordic: {
    sharp: ['C', 'Cis', 'D', 'Dis', 'E', 'F', 'Fis', 'G', 'Gis', 'A', 'Ais', 'H'],
    flat: ['C', 'Des', 'D', 'Es', 'E', 'F', 'Ges', 'G', 'As', 'A', 'B', 'H'],
  },
  dutch: {
    sharp: ['C', 'Cis', 'D', 'Dis', 'E', 'F', 'Fis', 'G', 'Gis', 'A', 'Ais', 'B'],
    flat: ['C', 'Des', 'D', 'Es', 'E', 'F', 'Ges', 'G', 'As', 'A', 'Bes', 'B'],
  },
  fixed_do: {
    sharp: ['Do', 'Do♯', 'Ré', 'Ré♯', 'Mi', 'Fa', 'Fa♯', 'Sol', 'Sol♯', 'La', 'La♯', 'Si'],
    flat: ['Do', 'Ré♭', 'Ré', 'Mi♭', 'Mi', 'Fa', 'Sol♭', 'Sol', 'La♭', 'La', 'Si♭', 'Si'],
  },
  japanese_iroha: {
    sharp: ['ハ', '嬰ハ', 'ニ', '嬰ニ', 'ホ', 'ヘ', '嬰ヘ', 'ト', '嬰ト', 'イ', '嬰イ', 'ロ'],
    flat: ['ハ', '変ニ', 'ニ', '変ホ', 'ホ', 'ヘ', '変ト', 'ト', '変イ', 'イ', '変ロ', 'ロ'],
  },
};

const MOVABLE_DO_MINOR = ['Do', 'Ra', 'Re', 'Me', 'Mi', 'Fa', 'Fi', 'Sol', 'Le', 'La', 'Te', 'Ti'];
const MOVABLE_LA_MINOR = ['La', 'Li', 'Ti', 'Do', 'Di', 'Re', 'Ri', 'Mi', 'Fa', 'Fi', 'Sol', 'Si'];

export function formatPitchInDialect(pc, dialect = 'english', preferFlats = false, keyRootPc = 0, isMinorKey = false) {
  const cleanPc = ((Number(pc) % 12) + 12) % 12;
  const rel = ((cleanPc - (((Number(keyRootPc) % 12) + 12) % 12)) + 12) % 12;
  if (dialect === 'movable_do_minor') return MOVABLE_DO_MINOR[rel];
  if (dialect === 'movable_la_minor') return isMinorKey ? MOVABLE_LA_MINOR[rel] : MOVABLE_DO_MINOR[rel];
  const table = TABLES[dialect] || TABLES.english;
  return preferFlats ? table.flat[cleanPc] : table.sharp[cleanPc];
}

export function formatKeyInDialect(rootPc, isMinor = false, dialect = 'english', preferFlats = false) {
  const cleanPc = ((Number(rootPc) % 12) + 12) % 12;
  if (dialect === 'german_nordic') {
    const base = preferFlats ? TABLES.german_nordic.flat[cleanPc] : TABLES.german_nordic.sharp[cleanPc];
    return isMinor ? `${base.toLowerCase()}-Moll` : `${base}-Dur`;
  }
  if (dialect === 'dutch') {
    const base = preferFlats ? TABLES.dutch.flat[cleanPc] : TABLES.dutch.sharp[cleanPc];
    return isMinor ? `${base} klein` : `${base} groot`;
  }
  if (dialect === 'fixed_do') {
    const base = preferFlats ? TABLES.fixed_do.flat[cleanPc] : TABLES.fixed_do.sharp[cleanPc];
    return isMinor ? `${base} mineur` : `${base} majeur`;
  }
  if (dialect === 'japanese_iroha') {
    const base = preferFlats ? TABLES.japanese_iroha.flat[cleanPc] : TABLES.japanese_iroha.sharp[cleanPc];
    return isMinor ? `${base}短調` : `${base}長調`;
  }
  const base = preferFlats ? TABLES.english.flat[cleanPc] : TABLES.english.sharp[cleanPc];
  return isMinor ? `${base} minor` : `${base} Major`;
}

export function formatDurationTerm(unit = 'quarter', durDialect = 'us') {
  const group = DURATION_TERMS[durDialect] || DURATION_TERMS.us;
  return group[unit] || unit;
}

const PHONETIC_SHARP = ['C', 'C-sharp', 'D', 'D-sharp', 'E', 'F', 'F-sharp', 'G', 'G-sharp', 'A', 'A-sharp', 'B'];
const PHONETIC_FLAT = ['C', 'D-flat', 'D', 'E-flat', 'E', 'F', 'G-flat', 'G', 'A-flat', 'A', 'B-flat', 'B'];
const QUALITY_WORDS = {
  maj: 'major triad',
  major: 'major triad',
  min: 'minor triad',
  minor: 'minor triad',
  dim: 'diminished triad',
  aug: 'augmented triad',
  maj7: 'major seventh',
  min7: 'minor seventh',
  m7: 'minor seventh',
  dom7: 'dominant seventh',
  7: 'dominant seventh',
  m7b5: 'half-diminished seventh',
  dim7: 'fully diminished seventh',
};

export function narrateChordSymbol(rootPc, qualityCode = 'maj7', preferFlats = false) {
  const cleanPc = ((Number(rootPc) % 12) + 12) % 12;
  const root = preferFlats ? PHONETIC_FLAT[cleanPc] : PHONETIC_SHARP[cleanPc];
  const q = QUALITY_WORDS[String(qualityCode || '').trim().toLowerCase()] || String(qualityCode);
  return `${root} ${q}`;
}

export const CVD_SHAPE_SYMBOLS = ['●C', '◎C♯', '■D', '◐D♯', '▲E', '◆F', '✚F♯', '⬟G', '➤G♯', '⬢A', '⬮A♯', '★B'];
export const CVD_PRESETS = {
  standard: 'Standard Chroma',
  protanopia: 'Protanopia (Okabe-Ito)',
  deuteranopia: 'Deuteranopia (Okabe-Ito)',
  tritanopia: 'Tritanopia',
  achromatopsia: 'Achromatopsia Monochrome',
};

export const SENSORY_CALM_GAIN = 0.65;

export function envelopeGainForCalm(calmEnabled) {
  return calmEnabled ? SENSORY_CALM_GAIN : 1.0;
}

export function diagnoseChordConfusion(expectedLabel, chosenLabel, expectedMidi, chosenMidi) {
  const expPcs = [...new Set(expectedMidi.map((m) => ((m % 12) + 12) % 12))].sort((a, b) => a - b);
  const choPcs = [...new Set(chosenMidi.map((m) => ((m % 12) + 12) % 12))].sort((a, b) => a - b);
  const sharedPitchClasses = expPcs.filter((p) => choPcs.includes(p));
  const expBass = Math.min(...expectedMidi) % 12;
  const choBass = Math.min(...chosenMidi) % 12;
  const bassDiffers = expBass !== choBass;
  return {
    sharedPitchClasses,
    bassDiffers,
    summary: `Why ${expectedLabel} vs ${chosenLabel}: shared pcs [${sharedPitchClasses.join(', ')}]; bass ${bassDiffers ? 'differs' : 'matches'}.`,
  };
}

export function sm2Review(state, rating, currentDay = 0) {
  const ef = Number(state.easeFactor ?? 2.5);
  const reps = Number(state.repetitions ?? 0);
  const interval = Number(state.intervalDays ?? 0);
  const lapses = Number(state.lapses ?? 0);
  if (rating === 'again') {
    const nextEf = Math.round(Math.max(1.3, Math.min(3.0, ef - 0.2)) * 100) / 100;
    return { easeFactor: nextEf, intervalDays: 1, repetitions: 0, lapses: lapses + 1, dueDay: currentDay + 1 };
  }
  if (rating === 'hard') {
    const nextEf = Math.round(Math.max(1.3, Math.min(3.0, ef - 0.14)) * 100) / 100;
    const nextInt = reps === 0 ? 1 : Math.max(2, Math.round(interval * 1.2));
    return { easeFactor: nextEf, intervalDays: nextInt, repetitions: reps + 1, lapses, dueDay: currentDay + nextInt };
  }
  if (rating === 'easy') {
    const nextEf = Math.round(Math.max(1.3, Math.min(3.0, ef + 0.1)) * 100) / 100;
    const nextInt = reps === 0 ? 4 : reps === 1 ? 8 : Math.max(interval + 2, Math.round(interval * ef * 1.3));
    return { easeFactor: nextEf, intervalDays: nextInt, repetitions: reps + 1, lapses, dueDay: currentDay + nextInt };
  }
  // 'good'
  const nextInt = reps === 0 ? 1 : reps === 1 ? 6 : Math.max(interval + 1, Math.round(interval * ef));
  return { easeFactor: Math.round(ef * 100) / 100, intervalDays: nextInt, repetitions: reps + 1, lapses, dueDay: currentDay + nextInt };
}

const RIEMANN_MAJOR = { I: 'T', ii: 'Sp', iii: 'Dp', IV: 'S', V: 'D', V7: 'D7', vi: 'Tp', 'vii°': 'Đ7' };
const RIEMANN_MINOR = { i: 't', 'ii°': 's6', '♭III': 'tP', iv: 's', V: 'D', v: 'd', '♭VI': 'sP', '♭VII': 'dP' };

export function mapRiemannianFunction(roman, isMinor = false) {
  const map = isMinor ? RIEMANN_MINOR : RIEMANN_MAJOR;
  return map[String(roman || '').trim()] || String(roman || '').trim();
}

export function formatRiemannDual(roman, isMinor = false) {
  return `${roman} | ${mapRiemannianFunction(roman, isMinor)}`;
}

export function computePhase1ParityVector() {
  const s0 = { easeFactor: 2.5, intervalDays: 0, repetitions: 0, lapses: 0 };
  const s1 = sm2Review(s0, 'good', 0);
  const s2 = sm2Review(s1, 'good', 1);
  const s3 = sm2Review(s2, 'good', 7);
  const diag = diagnoseChordConfusion('IV6', 'ii', [57, 60, 65], [62, 65, 69]);
  return [
    formatPitchInDialect(11, 'german_nordic'),
    formatPitchInDialect(10, 'german_nordic', true),
    formatKeyInDialect(2, false, 'german_nordic'),
    formatPitchInDialect(0, 'japanese_iroha'),
    formatPitchInDialect(6, 'japanese_iroha'),
    formatDurationTerm('quarter', 'uk'),
    narrateChordSymbol(1, 'm7b5'),
    mapRiemannianFunction('vii°', false),
    [s1.intervalDays, s2.intervalDays, s3.intervalDays].join(','),
    diag.sharedPitchClasses.join(','),
  ].join('|');
}
