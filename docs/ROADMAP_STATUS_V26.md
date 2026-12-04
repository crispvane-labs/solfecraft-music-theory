# Music Theory Master — 6-Phase (48-Feature) Roadmap & v26 Progress Tracker

> **Superseded by `ROADMAP_STATUS_V27.md`:** Phase 6 (`v27`) is now complete and verified across all 6 runtimes (`48 of 48` roadmap features). This document is preserved as the verified `v26` (`40/48`) historical snapshot.

**Date-Stamped Baseline:** 4 December 2026  
**Completed Scope:** Phases 1–5 (`v22–v26` — **40 of 48** roadmap features implemented and verified across Android + 5 cross-platform companion runtimes)  
**Remaining Scope:** Phase 6 (`v27` — **8 of 48** roadmap features queued: 3 zero-permission Phase 6A SAF/curriculum features + 5 opt-in Phase 6B `RECORD_AUDIO`/Oboe features)  
**Security & Architecture Invariants:** 100% offline, zero network SDKs, zero Google Play Services (GMS), single optional Android permission (`POST_NOTIFICATIONS` — zero `VIBRATE`, zero `BLUETOOTH_*`, zero `FOREGROUND_SERVICE*`, zero `RECORD_AUDIO`), zero unauthorized PII, `--offline` Gradle builds (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`).

---

## 1. Completed & Verified Phases (40 / 48 Features)

- **Phase 1 (`v22` — `[8/8 Verified]`):** Sensory Calm, CVD Dual-Coded Pitch Shapes & Dyslexia Pastel, Phonetic TalkBack & Talking Scores, Decoupled Regional Pitch/Duration Dialects, Neuro-Symbolic Explain-Why Diagnostics, Per-Item SM-2 & Confusion Matrix, Cadence-Primed Functional Drone Ear Trainer, Riemannian *Funktionstheorie*.
- **Phase 2 (`v23` — `[8/8 Verified]`):** Nashville Number System, Songwriting Harmonizer & Vocal Transpose, 36-Tuning Multi-Instrument Fretboard & Left-Handed Mirror, Reverse Grip Identifier, Functional Fakebook & 4-Track SMF-0 DAW Step Sequencer, Takadimi/Kodály Rhythm Solfège & Ghost Metronome, Keys-Lock Pivot Modulation, 12-Key Weak-Spot Remediator.
- **Phase 3 (`v24` — `[8/8 Verified]`):** ABRSM Grades 1–8 Bridge, Global Exam Boards (RCM/Trinity/AMEB), AP May 2027 Hybrid Bluebook Simulator, SATB 4-Part Counterpoint Grader, Offline Zero-PII Classroom Assignment & CSV Grader, Modified Stave Notation (RNIB), Bidirectional MusicXML 4.0 <-> BANA 2015 `.brf` & 6-Key Perkins Lab, Contextual Ensemble Ear Trainer.
- **Phase 4 (`v25` — `[8/8 Verified]`):** Jianpu & Indonesian Angka Studio, Hindustani *Riyaz* & Bhatkhande Lab, Smart Tanpura (`Sa–Pa`/`Sa–Ma`) & Sam *Tala*, Carnatic *Varisai* & 72-*Melakarta* Explorer, Turkish 53-EDO *Makam* Studio, Persian *Dastgah* & `.scl`/`.kbm`/`.tun` Bridge, Japanese Indigenous Scales & *Iroha*, Hybrid RTL/LTR Interface Isolation.

### Phase 5 (`v26`) — Android & Google Pixel Hardware Optimization, Tactile Haptics, Fold/Stylus, Commuter TTS, Widgets & USB-MIDI 2.0 — `[8/8 Verified]`
*Tier: Highest stability in zero-new-permission `--offline` mode (`POST_NOTIFICATIONS` only; zero `AndroidManifest.xml`, `build.gradle.kts`, or `libs.versions.toml` edits).*

1. **Bluetooth Latency Offset Calibration Wizard & Audio-Route Status Banner** (`BluetoothAudioLatencyEngine.kt`, `BluetoothLatencyWizardCard.kt`) — Read-only `AudioManager.getDevices(GET_DEVICES_OUTPUTS)` route detection (zero Bluetooth permissions), trimmed-mean tap latency offset (`BT-145ms-EchoMute`), auto tap-echo mute, and onset compensation.
2. **Silent Tactile Metronome, Polyrhythm & Pitch-Lock Haptics** (`TactileMetronomeHapticsEngine.kt`, `TactileMetronomeHapticsCard.kt`, `CadenceHaptics.subdivisionPulse()`) — Permission-free `HapticFeedbackConstants.SEGMENT_TICK` (API 34+) / `CLOCK_TICK` pulses + `HapticGenerator.isAvailable()` hardware check (`3x2-0,2,3,4-HapticSilent`) with zero `VIBRATE` permission.
3. **Foldable Hinge-Aware Tabletop & Book Adaptive Layouts** (`FoldableTabletopPostureEngine.kt`, `FoldableTabletopPostureCard.kt`) — Hinge-gutter split-pane solver (`Tabletop-408/24/408dp`, `Book-428/24/428dp`) separating upper score/analyzer and lower touch/haptics panes with zero audio drop.
4. **Tablet Stylus Notation Pad & Ambient Docked Hub Reference Display** (`StylusNotationHubEngine.kt`, `StylusNotationHubCard.kt`) — Resize-invariant beat-and-staff anchored ink coordinates (`Stylus-B2.0-S+4-HubD`) plus calm Ambient Hub Circle-of-Fifths display.
5. **Wake-Safe / Doze-Resilient Drone & Metronome Practice Session** (`WakeSafePracticeSessionEngine.kt`, `WakeSafeDroneSessionCard.kt`) — In-window `view.keepScreenOn` guard cleanly disposed on exit, monotonic elapsed beat tracker, and battery-safe cap (`Wake45m-1200b`) with zero foreground-service permissions.
6. **Hands-Free "Pocket / Commuter" Listen-Only Ear Training Suite** (`CommuterHandsFreeEarEngine.kt`, `CommuterHandsFreeEarCard.kt`) — Audio prompt -> configurable think pause -> local on-device Android `TextToSpeech` phonetic reveal (`Commuter-4s-minor sixth`) and media-key mapping.
7. **Interactive Home & Lock Screen Micro-Drill Widgets** (`HomeWidgetMicroDrillEngine.kt`, `HomeWidgetMicroDrillCard.kt`, `StreakMicroDrillWidgetProvider.kt`) — Deterministic day-seeded 3-second micro-drills (`Widget-Due3-vii°7->I`) wired directly into the Android home-screen widget and in-app quick-sync card.
8. **Android 13+ USB-MIDI 2.0 UMP, MIDI-Out & OTG Diagnostics** (`UsbMidi2UmpDiagnosticsEngine.kt`, `UsbMidi2UmpDiagnosticsCard.kt`, `UsbMidiInputManager.inspectMidi2AndOtgSummary`) — Bounds-safe 64-bit `MT=0x4` & 32-bit `MT=0x2` Universal MIDI Packet codec (`UMP64-40903C00C0000000-N60`), MIDI-Out chord loopback, and USB-OTG host diagnostics excluding Bluetooth MIDI.

---

## 2. Remaining Queued Phase (8 / 48 Features)

### Phase 6 (`v27`) — Strictly Opt-In On-Device Audio/Pitch DSP & Extensible Offline Curricula — `[0/8 Queued]`
- **Phase 6A (Zero-Permission Pure Offline — 3 features):** Offline SAF `.wav` A–B slicer/time-stretcher/pitch-shifter, Guided Active Transcription Workbook, and sanitized offline `MTM_LESSON_V1` custom curriculum packs.
- **Phase 6B (Opt-In RAM-Only `RECORD_AUDIO` & 16 KB Page-Aligned Native Oboe — 5 features):** Monophonic vocal/instrumental pitch monitor, ornament-aware sight-singing/*Riyaz* intonation grader, 48 kHz Oboe native audio path (with Kotlin `AudioTrack` fallback), multi-system offline acoustic tuner, and clap/tap onset detector with Bluetooth & room-noise guard.

---

## 3. Verified v26 Milestone Audit Snapshot (4 December 2026)

| Verification Gate | Verified Result |
| :--- | :--- |
| **Android Unit Tests (`testDebugUnitTest`)** | `157` suites / `446` tests — `0` failures, `0` errors, `0` skipped |
| **Android Static Lint (`lintDebug` & `lintVitalRelease`)** | `0` Fatal, `0` Error (`146` non-blocking warnings) |
| **Hardware UI Suite (Pixel 11 Pro XL, Android 16)** | `OK (177 tests)` + 4 visually verified Phase 5 theme screenshots + clean cold launch (`Status: ok`, `AndroidRuntime:E` empty) |
| **Android Release AAB (`app-release.aab`)** | `10,633,763` bytes (`10.14 MiB`) — binary & ZIP zero-PII scan: `pii_hits=0` |
| **Android Release APK (`app-release-unsigned.apk`)** | `4,147,210` bytes (`3.96 MiB`) — binary & ZIP zero-PII scan: `pii_hits=0` |
| **Cross-Platform 6-Runtime Parity (`platforms/verify_all_platforms.py`)** | `ALL_CROSS_PLATFORM_AUDITS_PASSED` across Android Kotlin, Offline PWA (`7/7` + live Chrome Beta `sw.js` `v8`), MV3 WebExtension (`2/2` + Safari `xcodebuild` Release), Apple Swift 6 (`2/2`), Desktop POSIX JVM, and HarmonyOS NEXT |

### Canonical Parity Vectors (`v26`)
- **`MTM_SNIPPET_VAULT_V1` RFC-6962 Root:** `186440d4af16b315b20656ef899cd44eb0ed2bf1031df8884c8fae2eb027c7ff`
- **Phase 1 Vector:** `H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9`
- **Phase 2 Vector:** `Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii`
- **Phase 3 Vector:** `Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64`
- **Phase 4 Vector:** `1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣`
- **Phase 5 Vector:** `BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60`
