# Music Theory Master — 6-Phase (48-Feature) Roadmap & v25 Progress Tracker

> **Superseded by `docs/ROADMAP_STATUS_V26.md`:** Phase 5 (`v26` — 40 of 48 features) is now implemented and verified; this file preserves the sealed `v25` milestone snapshot record.

**Date-Stamped Baseline:** 4 December 2026  
**Completed Scope:** Phases 1–4 (`v22–v25` — **32 of 48** roadmap features implemented and verified across Android + 5 cross-platform companion runtimes)  
**Remaining Scope:** Phases 5–6 (`v26–v27` — **16 of 48** roadmap features queued)  
**Security & Architecture Invariants:** 100% offline, zero network SDKs, zero Google Play Services (GMS), single optional Android permission (`POST_NOTIFICATIONS`), zero unauthorized PII, `--offline` Gradle builds (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`).

---

## 1. Completed & Verified Phases (32 / 48 Features)

### Phase 1 (`v22`) — Accessibility, Neurodiversity & Decoupled Global Pedagogy Foundations — `[8/8 Verified]`
*Tier: Highest security & stability (zero new permissions, zero manifest/Gradle changes, 100% pure-Kotlin offline logic + Compose UI).*

1. **Sensory Calm & Non-Punitive Focus Mode** — Untimed drills, muted error buzzers, softened audio envelopes, hidden countdown/streak pressure, 3-minute micro-sessions.
2. **CVD Dual-Coded Pitch Shapes & Dyslexia Pastel Stave Theme** — Protanopia, Deuteranopia, Tritanopia, and Achromatopsia notehead shape/initial presets plus anti-glare pastel stave theme.
3. **Phonetic TalkBack Semantic Tree & "Talking Scores" Narration Engine** — Unambiguous phonetic accessibility text (`C-sharp half-diminished seventh`) and interleaved phrase narration.
4. **Decoupled Regional Pitch & Duration Dialect Engine** — English (`C/B/Bb`), German/Nordic (`C/H/B`, `D-Dur`/`d-Moll`), Dutch (`B/Bes`), Romance Fixed-Do, Movable-Do (`Do`-minor/`La`-minor), Japanese *Iroha* (`ハニホヘトイロ` + `嬰/変`), and UK vs. US duration terms.
5. **Deterministic Neuro-Symbolic "Explain-Why" Error Diagnostic Engine** — Exact rule-based acoustic diagnostics (`IV6` vs. `ii` shared pitch-class breakdown + A/B contrast) with zero cloud LLM dependencies.
6. **Per-Item SM-2 Spaced Repetition (`Again / Hard / Good / Easy`) & Confusion-Matrix Analytics** — Item-level interval scheduling and local confusion tracking across 12 keys.
7. **Cadence-Primed Functional Scale-Degree & Continuous-Drone Feeling-State Ear Trainer** — `I–IV–V–I` cadence priming paired with continuous tonic-drone sensation drills across roving keys.
8. **Riemannian German *Funktionstheorie* (`T / S / D / Tp / Sp / Dp / Đ7`) Dual-Label Mode** — Native functional pole labels alongside Anglo-American Roman numerals.

### Phase 2 (`v23`) — Modern Songwriting, Gig Charting & Multi-Instrument Mastery — `[8/8 Verified]`
*Tier: Highest security & stability (zero new permissions, 100% offline deterministic engines + local MIDI/MusicXML export).*

1. **Nashville Number System (NNS) Studio** — Diatonic numeral charts (`6-`, `1/3` inversions), key-agnostic transposition, and clean chart formatting.
2. **Songwriting Melody Harmonizer & Vocal-Range Transposer** — Context-aware reharmonization suggestions and semitone vocal range shifting (`-9` st preset and custom offsets).
3. **Multi-Instrument Fretboard Engine (36 Tunings & Left-Handed Mirror)** — 6/7/8-string guitar, bass, ukulele, mandolin, banjo, and alternate/open tunings with full left-handed mirroring.
4. **Reverse Fretboard & Keyboard Grip Identifier** — Identifies chords and slash inversions directly from arbitrary pitch sets (`[A3, C4, F4] -> F/A`).
5. **Functional Fakebook & 4-Track SMF-0 DAW Step Sequencer** — Key-agnostic jazz/pop chord progressions (`ii–V–I`, turnaround templates) with bounded offline Standard MIDI File (`MThd`) export.
6. **Takadimi / Kodály Rhythm Solfège & Ghost-Bar Metronome** — Multi-tradition rhythm syllables (`Ta-ka-di-mi`, `Ti-ri-ti-ri`) paired with muted ghost-bar internal-pulse training (`8/16`).
7. **Keys-Lock Pivot Modulation Engine** — Identifies smooth pivot chords (`vi -> ii`) and voice-led modulation bridges between any two keys.
8. **12-Key Weak-Spot Remediator** — Automatically rotates weakest intervals, chords, and keys through targeted 12-key mastery queues.

### Phase 3 (`v24`) — International Exam Boards, Braille/Low-Vision & Offline Classroom Suite — `[8/8 Verified]`
*Tier: Highest security & stability (zero new permissions, zero cloud LMS servers, zero student PII).*

1. **ABRSM Grades 1–8 Exam Bridge** — Official rubric grading (`Pass`, `Merit`, `Distinction`) and diatonic/enharmonic interval diagnostics (`M3`, `d4`).
2. **Global Exam Boards Engine (RCM, Trinity & AMEB)** — Board-specific bilingual French/English terminology (`dièse`, cadence conventions) and grade syllabi.
3. **AP Music Theory May 2027 Hybrid Bluebook Simulator** — Capped audio-replay exam simulation (`0/3`), aural/non-aural weighted composite scoring (`AP5-85`), and sight-singing prep timers.
4. **SATB 4-Part Counterpoint & Voice-Leading Grader** — Deterministic detection of parallel 5ths/8ves (`P5+P8`), spacing violations, voice crossings, and doubled leading tones.
5. **Offline Zero-PII Classroom Assignment & CSV Grader** — Anonymous student codes (`ANON_CODE`), local rubric evaluation, and sanitized offline CSV export with zero cloud accounts.
6. **Modified Stave Notation (RNIB Large-Print Low-Vision Engine)** — Configurable magnification (`1.5x` RNIB), `2bps-4sys` line-breaking, enlarged notehead radii, and wide stave spacing.
7. **Bidirectional MusicXML 4.0 <-> BANA 2015 Music Braille (`.brf`) & 6-Key Perkins Lab** — Round-trip ASCII Braille cell encoding (`.nopq <-> [72, 74, 76, 77]`), interactive 6-dot Perkins entry (`C-qtr`), and `.brf` export.
8. **Contextual Ensemble Ear Trainer** — Full-mix vs. isolated-voice guide-tone resolution drills (`72->71, 65->64`) in realistic harmonic context.

### Phase 4 (`v25`) — Global Non-Western Musicological Traditions & Hybrid Bidirectional UI — `[8/8 Verified]`
*Tier: High security & stability (final zero-permission portable offline phase; strict Unicode/BiDi isolation).*

1. **Jianpu (简谱) & Indonesian Angka Numbered Notation Studio** — Movable-do `1–7` notation with Chinese `beams-below` vs. Indonesian Angka `beams-above`, tonic sol-fa (`d r m f s l t`), condensed `SA/TB` hymnal layout, and watermark-free `.txt` export.
2. **Hindustani Classical *Riyaz* & Bhatkhande Notation Lab** — Strict Bhatkhande casing (`S r R g G m M P d D n N`), all 10 *Thaats*, *Jaati*, *Saptaks* (`mandra`/`madhya`/`taar`), and *Ashta Prahar* time-of-day mapping.
3. **Customizable Smart Tanpura (`Sa–Pa` & `Sa–Ma`) & Sam-Tracked *Tala* Engine** — Pure offline just-intonation `Sa–Pa (3:2)` / `Sa–Ma (4:3)` drones paired with *Teental*, *Keherwa*, *Dadra*, *Rupak*, and *Deepchandi* cycles marking *Sam* (beat 1) and *Khali*.
4. **Carnatic *Sarali / Jante Varisai* & 72-*Melakarta* Raga Explorer** — Combinatorial 72-*Melakarta* matrix (`M15`, `M29`, `M65`), Carnatic *Swaras*, and graduated speed ladder (`60 -> 84 -> 108 -> 132 BPM`).
5. **Turkish 53-EDO *Makam* (*Holderian Koma*), *Seyir* & *Aksak Usul* Studio** — 53-tone comma microtonal pitches (`17k = 385c`), *Rast*, *Hicaz*, and *Uşşak* *seyir* trajectories, *Aksak* (`9/8`) cycles, and *oud/bağlama/ney/kanun/tanbur* references.
6. **Persian *Dastgah* & *Gusheh* Explorer + Studio `.scl` / `.kbm` / `.tun` Bridge** — 7 principal *Dastgahs* (*Shur* `150c` *koron*), *gusheh* pathways, and desktop MTS-ESP compatible microtonal scale exports.
7. **Japanese Indigenous Scales & Katakana *Iroha* Companion** — *In Sen*, *Hirajōshi*, *Iwato*, *Yō*, and *Ryūkyū* scales with katakana *Iroha* pitch mapping (`C=ハ`).
8. **Hybrid Bidirectional RTL/LTR Interface Isolation Engine** — Mirrors Arabic, Hebrew, Persian, and Urdu chrome Right-to-Left (with Eastern Arabic digits `١٢٣`) while strictly locking musical staves, keyboards, fretboards, and transport controls Left-to-Right (`ar:RTL/Music:LTR`).

---

## 2. Queued Future Phases (16 / 48 Features)

### Phase 5 (`v26`) — Android & Google Pixel Hardware Optimization, Haptics & Commuter Accessibility — `[0/8 Queued]`
*Tier: High (reversible Android SDK APIs; zero microphone, zero Bluetooth scan/connect permissions, zero network).*

1. **Bluetooth Latency Offset Calibration Wizard & Audio-Route Status Banner** (read-only `AudioManager`).
2. **Silent Tactile Metronome, Polyrhythm & Pitch-Lock Haptics** (`VibrationEffect` / `HapticGenerator`).
3. **Foldable Hinge-Aware Tabletop & Book Adaptive Layouts** (half-open split between upper stave/analyzer and lower touch/haptics pane).
4. **Tablet Stylus Notation Pad & Ambient Docked Hub Reference Display** (beat-anchored ink + calm ambient Circle of Fifths).
5. **Doze-Resilient Drone & Metronome Playback** (wake-safe session / optional `FOREGROUND_SERVICE_MEDIA_PLAYBACK` boundary review).
6. **Hands-Free "Pocket / Commuter" Listen-Only Ear Training Suite** (local on-device Android `TextToSpeech` + media-button controls).
7. **Expanded Interactive Home & Lock Screen Micro-Drill Widgets** (extending `app/src/main/java/au/curatedtech/musictheorymaster/widget/StreakMicroDrillWidgetProvider.kt`).
8. **Android 13+ USB-MIDI 2.0 UMP, MIDI-Out Triggering & OTG Diagnostics** (extending `app/src/main/java/au/curatedtech/musictheorymaster/midi/UsbMidiInputManager.kt`).

### Phase 6 (`v27`) — Strictly Opt-In On-Device Audio/Pitch DSP & Extensible Offline Curricula — `[0/8 Queued]`
*Tier: Medium-High (gated opt-in RAM-only `RECORD_AUDIO` with zero file capture/uploads, plus optional 16 KB page-aligned native Oboe C++ engine with Kotlin `AudioTrack` fallback).*

1. **Opt-In On-Device Monophonic Vocal & Instrumental Pitch Monitor** (RAM-only DSP YIN/MPM + vocal-range onboarding).
2. **Ornament-Aware Monophonic Sight-Singing & *Riyaz* Intonation Grader** (tolerating *meend*, *andolan*, *gamak* glides).
3. **Offline Personal-Recording Audio Slicer, Time-Stretcher & Pitch-Shifter** (user-selected local WAV/PCM via Android SAF).
4. **Guided Active Transcription Workbook** (local A–B looper paired with touch/USB-MIDI harmonic notation entry).
5. **Android Oboe / AAudio Native Low-Latency Audio Path (`48 kHz`, 16 KB ELF Page-Aligned)** with runtime fallback to `AudioTrack`.
6. **Multi-System Offline Acoustic Monophonic Tuner** (12-TET, Just Intonation, historical temperaments, 24-EDO, 53-EDO).
7. **On-Device Rhythm Clap/Tap Onset Detector** with automatic Bluetooth-delay and room-noise guard.
8. **Offline Plain-Text Custom Curriculum Extensibility (`MTM_LESSON_V1`)** — schema-bounded, zero-PII, zero-scripting local lesson pack import/export.

---

## 3. Explicitly Excluded Features (Omitted by Design)

| Research Item | Exclusion Category | Reason Omitted |
| :--- | :--- | :--- |
| Unlicensed pop/jazz song & commercial sheet catalogs | **Illegal** | Copyright and music-publishing infringement risk without licenses. |
| Streaming / YouTube audio ripping or DRM-bypass stem extraction | **Illegal / Policy Violation** | Violates YouTube Terms of Service, copyright law, and store policies. |
| OS-level "Focus Lock" app blockers | **Unsafe / Policy Violation** | Misuses Accessibility / Device Admin APIs and triggers Play policy rejection. |
| Cloud audio/mic uploads, cloud DRM lockouts, ad/tracking SDKs | **Unsafe / Privacy Risk** | Violates zero-PII offline architecture and breaks offline practice rooms. |
| Unencrypted cloud student rosters & live LMS SaaS servers | **Unsafe / Compliance Liability** | Introduces COPPA/FERPA/GDPR exposure; replaced safely by Phase 3 offline anonymous grading. |
| Standalone generative AI music / ungrounded cloud LLM tutors | **Illegal / Unstable** | Active copyright risk plus documented music-theory hallucinations; replaced by Phase 1 neuro-symbolic diagnostics. |
| Polyphonic microphone chord grading on acoustic instruments | **Unstable** | High false-negative rates under sustain blur, detuned pianos, and room noise; chord grading uses touch & USB MIDI. |
| Multi-hundred-MB on-device AI stem separation weights | **Unstable / Size Risk** | Bloats builds past Play's 200 MB mobile-data threshold and causes thermal/OOM instability. |
| Multi-lane DAW / third-party VST plugin host rewrite | **Unstable / Bloated** | High crash risk and sluggish auditioning; replaced by Phase 2 bounded 4-track SMF-0 sequencer. |
| Naive full-screen RTL mirroring | **Unstable UX** | Mirrors staves and keyboards backward; replaced by Phase 4 hybrid RTL-chrome / LTR-music isolation. |

---

## 4. Verified v25 Milestone Audit Snapshot (4 December 2026)

| Verification Gate | Verified Result |
| :--- | :--- |
| **Android Unit Tests (`testDebugUnitTest`)** | `156` suites / `443` tests — `0` failures, `0` errors, `0` skipped |
| **Android Static Lint (`lintDebug` & `lintVitalRelease`)** | `0` Fatal, `0` Error (`144` non-blocking warnings) |
| **Hardware UI Suite (Pixel 11 Pro XL, Android 16)** | `OK (173 tests)` + 4 visually verified Phase 4 theme screenshots + clean cold launch (`AndroidRuntime:E` empty) |
| **Android Release AAB (`app-release.aab`)** | `10,540,015` bytes (`10.05 MiB`) — binary & ZIP zero-PII scan: `pii_hits=0` |
| **Android Release APK (`app-release-unsigned.apk`)** | `4,114,442` bytes (`3.92 MiB`) — binary & ZIP zero-PII scan: `pii_hits=0` |
| **Cross-Platform 6-Runtime Parity (`platforms/verify_all_platforms.py`)** | `ALL_CROSS_PLATFORM_AUDITS_PASSED` across Android Kotlin, Offline PWA (`6/6`), MV3 WebExtension (`2/2` + Safari `xcodebuild` Release), Apple Swift 6 (`2/2`), Desktop POSIX JVM, and HarmonyOS NEXT |

### Canonical Parity Vectors (`v25`)
- **`MTM_SNIPPET_VAULT_V1` RFC-6962 Root:** `186440d4af16b315b20656ef899cd44eb0ed2bf1031df8884c8fae2eb027c7ff`
- **Phase 1 Vector:** `H|B|D-Dur|ハ|嬰ヘ|crotchet|C-sharp half-diminished seventh|Đ7|1,6,15|5,9`
- **Phase 2 Vector:** `Em|G/B|-9|36|7|F/A|Am7-D7-Gmaj7|MThd|Ta-ka-di-mi|Ti-ri-ti-ri|8/16|vi->ii`
- **Phase 3 Vector:** `Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64`
- **Phase 4 Vector:** `1 2 3 4 5 1'|beams-above|S r G m P d N|10|Sa-Ma(4:3)|16m-Sam1|72M-M15-0,1,4,5,7,8,11|53EDO-17k-385c|7D-Shur-150c-SCL|InSen-0,1,5,7,10-ハ|ar:RTL/Music:LTR|١٢٣`
