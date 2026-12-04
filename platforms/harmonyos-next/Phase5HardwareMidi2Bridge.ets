/**
 * HarmonyOS NEXT (ArkTS) Phase 5 Hardware Latency, Tactile Pulse, Foldable, Stylus, Commuter & MIDI 2.0 UMP Bridge.
 * Pure offline TypeScript/ArkTS contract — zero network, zero Bluetooth or microphone permissions.
 */

const P5_PITCH_LABELS: string[] = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];
const P5_INTERVAL_NAMES: string[] = [
  'perfect unison', 'minor second', 'major second', 'minor third', 'major third',
  'perfect fourth', 'tritone', 'perfect fifth', 'minor sixth', 'major sixth',
  'minor seventh', 'major seventh', 'perfect octave',
];
const P5_WIDGET_CODES: string[] = ['ii7->V7->I', 'vii°7->I', 'IV->iv->I', 'V7/V->V', 'bVI->bVII->I', 'i->V7->i'];

export class Phase5HardwareMidi2Bridge {
  static calibrateBtA2dpToken(tapDeltas: number[] = [142, 148, 145, 195, 110]): string {
    const sorted = tapDeltas.map((v) => Math.max(0, Math.min(450, Math.trunc(v)))).sort((a, b) => a - b);
    const win = sorted.length >= 4 ? sorted.slice(1, sorted.length - 1) : sorted;
    const avg = Math.trunc(win.reduce((s, v) => s + v, 0) / win.length);
    return `BT-${avg}ms-${avg >= 45 ? 'EchoMute' : 'EchoLive'}`;
  }

  static encodeMidi2NoteOnUmpToken(note: number = 60, velocity16: number = 0xc000): string {
    const w0 = (((0x4 << 28) | (0x9 << 20) | ((note & 0x7f) << 8)) >>> 0);
    const w1 = (((velocity16 & 0xffff) << 16) >>> 0);
    const hex = w0.toString(16).toUpperCase().padStart(8, '0') + w1.toString(16).toUpperCase().padStart(8, '0');
    const decoded = (w0 >>> 8) & 0x7f;
    return `UMP64-${hex}-N${decoded}`;
  }

  static computePhase5ParityVector(): string {
    const active: number[] = [];
    for (let i = 0; i < 6; i += 1) {
      if (i % 2 === 0 || i % 3 === 0) active.push(i);
    }
    const beatTenths = Math.trunc(((300 - 100) * 4 * 10) / 400);
    const staffOff = Math.trunc((160 - 140) / 5);
    const hubKey = P5_PITCH_LABELS[(2 * 7) % 12];
    const beats = Math.trunc((900_000 * 80) / 60_000);
    const widgetCode = P5_WIDGET_CODES[((20791 % 6) + 6) % 6];
    return [
      Phase5HardwareMidi2Bridge.calibrateBtA2dpToken([142, 148, 145, 195, 110]),
      `3x2-${active.join(',')}-HapticSilent`,
      `Tabletop-408/${432 - 408}/${840 - 432}dp`,
      `Stylus-B${Math.trunc(beatTenths / 10)}.${beatTenths % 10}-S+${staffOff}-Hub${hubKey}`,
      `Wake45m-${beats}b`,
      `Commuter-4s-${P5_INTERVAL_NAMES[8]}`,
      `Widget-Due3-${widgetCode}`,
      Phase5HardwareMidi2Bridge.encodeMidi2NoteOnUmpToken(60, 0xc000),
    ].join('|');
  }
}
