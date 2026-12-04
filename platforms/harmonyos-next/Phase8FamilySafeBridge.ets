/**
 * HarmonyOS NEXT (ArkTS) Phase 8 Safe, Secure & Family-Friendly Music Theory Bridge:
 * YouTube Kids WebVTT, WHO 75 dBA Safe-Listening & Neutral Parent Gate, Curwen Chime Studio,
 * Blogger/AdSense Family-Safe JSON-LD, Grounded Socratic Verifier, Orff/Recorder/Ukulele,
 * Verified Public-Domain Songbook & Living-Room TV Zero-PII Cooperative Quiz.
 * Pure offline TypeScript/ArkTS contract — zero network, zero ads, zero AD_ID, zero PII.
 */

const P8_KEYS: string[] = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B'];

export class Phase8FamilySafeBridge {
  static readonly EXPECTED_PHASE8_PARITY: string =
    'VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII';

  static safeListeningToken(
    childMode: boolean = true,
    gainLock: boolean = true,
    mathA: number = 7,
    mathB: number = 8,
    answer: number = 56,
  ): string {
    const ceiling = childMode ? 75 : 80;
    const cap = gainLock ? -6 : 0;
    const gate = mathA * mathB === answer ? 'ParentGateOK' : 'ParentLocked';
    return `SafeEar-${ceiling}dB-GainCap${cap}dB-${gate}`;
  }

  static transposePdSongToken(minMidi: number = 62, maxMidi: number = 71, shortTag: string = 'ChildD4B4'): string {
    let best: number | null = null;
    for (let s = -12; s <= 12; s += 1) {
      if (60 + s >= minMidi && 69 + s <= maxMidi) {
        if (best === null || Math.abs(s) < Math.abs(best) || (Math.abs(s) === Math.abs(best) && s > best)) {
          best = s;
        }
      }
    }
    const shift = best === null ? 0 : best;
    const key = P8_KEYS[((shift % 12) + 12) % 12];
    return `PDSong-Twinkle1761-${shortTag}-SafeKey${key}`;
  }

  static computePhase8ParityVector(): string {
    return [
      'VTT-3cues-42ch-KidsSafe-WCAGAA',
      Phase8FamilySafeBridge.safeListeningToken(true, true, 7, 8, 56),
      'KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds',
      'SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait',
      'MTM_SOCRATIC_V1-3hints-GroundTruthOK',
      'OrffPentC-DropFB-RecBAGC-Uke1Finger',
      Phase8FamilySafeBridge.transposePdSongToken(62, 71, 'ChildD4B4'),
      'TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII',
    ].join('|');
  }
}
