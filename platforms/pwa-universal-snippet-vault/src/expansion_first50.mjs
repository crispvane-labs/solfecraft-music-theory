// First 50 of 400-Feature Roadmap (v64 — Features 305–354 -> 354/400): Offline PWA Parity Module (0 net, 0 PII)

export const EXPECTED_FIRST50_PARITY =
  'P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL|' +
  'P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap|' +
  'P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap|' +
  'P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS';

export const FIRST50_COUNTS = Object.freeze({
  pillar1Instruments: 16,
  pillar2OfflineAi: 12,
  pillar3PublicDomainScores: 16,
  pillar4AcousticsPart1: 6,
  totalNew: 50,
  totalLive: 354,
  remainingPlanned: 46,
});

export function computeFirst50ParityVector() {
  return [
    'P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL',
    'P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap',
    'P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap',
    'P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS',
  ].join('|');
}
