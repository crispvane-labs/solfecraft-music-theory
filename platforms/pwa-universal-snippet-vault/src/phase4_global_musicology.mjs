const PC_TO_JIANPU = ['1', '#1', '2', 'b3', '3', '4', '#4', '5', '#5', '6', 'b7', '7'];
const BHATKHANDE_12 = ['S', 'r', 'R', 'g', 'G', 'm', 'M', 'P', 'd', 'D', 'n', 'N'];
const RG_PAIRS = [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]];
const DN_PAIRS = [[8, 9], [8, 10], [8, 11], [9, 10], [9, 11], [10, 11]];
const EASTERN_DIGITS = ['٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'];

export const TEN_THAATS = [
  { id: 'bilawal', name: 'Bilawal', semitones: [0, 2, 4, 5, 7, 9, 11] },
  { id: 'kalyan', name: 'Kalyan', semitones: [0, 2, 4, 6, 7, 9, 11] },
  { id: 'khamaj', name: 'Khamaj', semitones: [0, 2, 4, 5, 7, 9, 10] },
  { id: 'bhairav', name: 'Bhairav', semitones: [0, 1, 4, 5, 7, 8, 11] },
  { id: 'poorvi', name: 'Poorvi', semitones: [0, 1, 4, 6, 7, 8, 11] },
  { id: 'marwa', name: 'Marwa', semitones: [0, 1, 4, 6, 7, 9, 11] },
  { id: 'kafi', name: 'Kafi', semitones: [0, 2, 3, 5, 7, 9, 10] },
  { id: 'asavari', name: 'Asavari', semitones: [0, 2, 3, 5, 7, 8, 10] },
  { id: 'bhairavi', name: 'Bhairavi', semitones: [0, 1, 3, 5, 7, 8, 10] },
  { id: 'todi', name: 'Todi', semitones: [0, 1, 3, 6, 7, 8, 11] },
];

export const SEVEN_DASTGAHS = [
  { id: 'shur', name: 'Shur', cents: [0, 150, 300, 500, 700, 800, 1000, 1200] },
  { id: 'segah', name: 'Segah', cents: [0, 150, 350, 500, 700, 850, 1000, 1200] },
  { id: 'chahargah', name: 'Chahargah', cents: [0, 150, 400, 500, 700, 850, 1100, 1200] },
  { id: 'homayun', name: 'Homayun', cents: [0, 150, 400, 500, 700, 800, 1000, 1200] },
  { id: 'mahur', name: 'Mahur', cents: [0, 200, 400, 500, 700, 900, 1100, 1200] },
  { id: 'nava', name: 'Nava', cents: [0, 150, 300, 500, 700, 850, 1000, 1200] },
  { id: 'rast_panjgah', name: 'Rast-Panjgah', cents: [0, 200, 350, 500, 700, 900, 1050, 1200] },
];

export const JAPANESE_SCALES = [
  { id: 'in_sen', code: 'InSen', name: 'In Sen', semitones: [0, 1, 5, 7, 10] },
  { id: 'hirajoshi', code: 'Hirajoshi', name: 'Hirajōshi', semitones: [0, 2, 3, 7, 8] },
  { id: 'iwato', code: 'Iwato', name: 'Iwato', semitones: [0, 1, 5, 6, 10] },
  { id: 'yo', code: 'Yo', name: 'Yō Scale', semitones: [0, 2, 5, 7, 9] },
  { id: 'ryukyu', code: 'Ryukyu', name: 'Ryūkyū', semitones: [0, 4, 5, 7, 11] },
];

export function midiToJianpu(midis, keyRootPc = 0) {
  const baseMidi = 60 + (((keyRootPc % 12) + 12) % 12);
  return midis.slice(0, 32).map((raw) => {
    const diff = Math.trunc(raw) - baseMidi;
    const pc = ((diff % 12) + 12) % 12;
    const oct = Math.floor(diff / 12);
    const sfx = oct > 0 ? "'".repeat(Math.min(2, oct)) : oct < 0 ? ','.repeat(Math.min(2, -oct)) : '';
    return `${PC_TO_JIANPU[pc]}${sfx}`;
  }).join(' ');
}

export function formatBhatkhandeSwaras(semitones) {
  return semitones.map((s) => BHATKHANDE_12[((s % 12) + 12) % 12]).join(' ');
}

export function tanpuraPresetCode(mode = 'sa_ma') {
  return mode === 'sa_pa' ? 'Sa-Pa(3:2)' : 'Sa-Ma(4:3)';
}

export function teentalSummary(tala = 'teental') {
  const map = { teental: '16m-Sam1', keherwa: '8m-Sam1', dadra: '6m-Sam1', rupak: '7m-Sam1', deepchandi: '14m-Sam1' };
  return map[tala] || '16m-Sam1';
}

export function melakartaByNumber(num = 15) {
  const m = Math.max(1, Math.min(72, Math.trunc(num)));
  const idx0 = m - 1;
  const ma = idx0 < 36 ? 5 : 6;
  const sub = idx0 % 36;
  const [r, g] = RG_PAIRS[Math.floor(sub / 6)];
  const [d, n] = DN_PAIRS[sub % 6];
  const semitones = [0, r, g, ma, 7, d, n];
  return { number: m, semitones, summaryCode: `72M-M${m}-${semitones.join(',')}` };
}

export function turkish53EdoCents(komas = 17) {
  return Math.round((Number(komas) * 1200.0) / 53.0);
}

export function turkish53EdoCode(komas = 17) {
  return `53EDO-${komas}k-${turkish53EdoCents(komas)}c`;
}

export function exportPersianScalaScl(dastgahId = 'shur') {
  const spec = SEVEN_DASTGAHS.find((d) => d.id === dastgahId) || SEVEN_DASTGAHS[0];
  const steps = spec.cents.slice(1).map((c) => ` ${c.toFixed(4)}`).join('\n');
  return `! mtm_${spec.id}.scl\n!\nSolfecraft: Music Theory — Dastgah ${spec.name}\n ${spec.cents.length - 1}\n!\n${steps}\n`;
}

export function persianDastgahSummary(dastgahId = 'shur') {
  const spec = SEVEN_DASTGAHS.find((d) => d.id === dastgahId) || SEVEN_DASTGAHS[0];
  return `${SEVEN_DASTGAHS.length}D-${spec.name}-${Math.trunc(spec.cents[1])}c-SCL`;
}

export function japaneseScaleParityToken(id = 'in_sen') {
  const s = JAPANESE_SCALES.find((x) => x.id === id) || JAPANESE_SCALES[0];
  return `${s.code}-${s.semitones.join(',')}-ハ`;
}

export function formatEasternArabicDigits(raw) {
  return String(raw ?? '').replace(/[0-9]/g, (d) => EASTERN_DIGITS[Number(d)]);
}

export function hybridRtlIsolationBadge(locale = 'ar') {
  const rtl = locale === 'ar' || locale === 'he' || locale === 'fa' || locale === 'ur';
  return `${locale}:${rtl ? 'RTL' : 'LTR'}/Music:LTR`;
}

export function computePhase4ParityVector() {
  const jianpu = midiToJianpu([60, 62, 64, 65, 67, 72], 0);
  const bhairav = TEN_THAATS.find((t) => t.id === 'bhairav');
  return [
    jianpu,
    'beams-above',
    formatBhatkhandeSwaras(bhairav.semitones),
    String(TEN_THAATS.length),
    tanpuraPresetCode('sa_ma'),
    teentalSummary('teental'),
    melakartaByNumber(15).summaryCode,
    turkish53EdoCode(17),
    persianDastgahSummary('shur'),
    japaneseScaleParityToken('in_sen'),
    hybridRtlIsolationBadge('ar'),
    formatEasternArabicDigits('123'),
  ].join('|');
}
