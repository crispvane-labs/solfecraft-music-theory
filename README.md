# Solfecraft: Music Theory (`1.0.0` / `v41` RC)

**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)  
**Compliance Baseline:** 7 December 2026  
**Status:** Release Candidate (`v1.0.0-rc12-v41`) — `128 / 128` Offline Features Across 16 Studios & 6 Runtimes  
**Master Workflow Plan, Store Kit & FTO Audit:** [docs/MASTER_PLAN_WORKFLOW_2026.md](./docs/MASTER_PLAN_WORKFLOW_2026.md) • [docs/STORE_READINESS_KIT_STEP9.md](./docs/STORE_READINESS_KIT_STEP9.md) • [docs/PATENT_FTO_AND_GLOBAL_STORE_AUDIT_V35.md](./docs/PATENT_FTO_AND_GLOBAL_STORE_AUDIT_V35.md) • [docs/ROADMAP_STATUS_V41.md](./docs/ROADMAP_STATUS_V41.md)

**Solfecraft: Music Theory** is a 100% offline, zero-PII, zero-tracking music theory studio, ear trainer, global musicology lab, family classroom companion, and RFC-6962 cryptographic snippet vault.

---

## Core Architecture & Privacy Guarantees

- **100% Offline & Zero Telemetry:** Declares zero internet/network permissions on Android (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`), zero host permissions in Manifest V3 WebExtensions (`"permissions": ["storage"]`, `"incognito": "split"`), zero permissions in HarmonyOS NEXT, zero tracking in Apple `PrivacyInfo.xcprivacy`, and zero external network clients.
- **Zero-PII Git vs. Store Dual-Target Packaging:** All Git-tracked source files, tests, and documentation remain 100% zero-PII under neutral contributor attribution (`Solfecraft Contributors <contributors@users.noreply.github.com>`). Local-only git-ignored configuration (`keystore.properties` / `MTM_APPLICATION_ID` for Android, `platforms/webextension-mv3/store-attribution.local.json` for Chrome Web Store `.zip` builds) injects store-specific metadata strictly at release-packaging time without ever touching tracked files.
- **6-Runtime Deterministic Parity:** Cryptographic RFC-6962 Merkle roots (`MTM_SNIPPET_VAULT_V1`, `MTM_LESSON_V1`, `MTM_STEM_V1`, `PrintSVG-A4`, `MTM_GEMINI_RUBRIC_V1`, `CraftWheelSVG-A4`, `RhythmPieSVG-A4`, `DominoSVG-A4`, `BingoSVG-A4`, `LedgerSVG-A4`, `OstinatoSVG-A4`, `ChordDeckSVG-A4`) and all 16 feature-phase parity vectors execute identically across:
  1. **Android (`app/`)** — Kotlin 2.2 / Jetpack Compose / Material 3 / 48 kHz FastMixer (16 KB ELF page-size safe)
  2. **Offline PWA (`platforms/pwa-universal-snippet-vault/`)** — Service Worker (`mtm-universal-vault-v19`) + Web Audio + Web Crypto
  3. **Cross-Browser MV3 WebExtensions (`platforms/webextension-mv3/`)** — Chrome, Edge, Brave, Arc, Firefox (121+), and macOS Safari Desktop
  4. **Apple Swift 6 Core (`platforms/apple-swift-shell/`)** — macOS / iOS / iPadOS / visionOS SPM package with `PrivacyInfo.xcprivacy`
  5. **Desktop POSIX JVM (`platforms/desktop-posix-jvm/`)** — Portable Java 17+ CLI/JAR (Windows, macOS, Linux/SteamOS, FreeBSD, OpenBSD)
  6. **HarmonyOS NEXT (`platforms/harmonyos-next/`)** — ArkTS zero-permission bridge modules

---

## Feature Summary (128 / 128 Across 16 Phases)

1. **Phase 1 — Global Pedagogy & Accessibility:** Sensory Calm mode, CVD dual-coded pitch shapes, Dyslexia Pastel & E-Ink themes, phonetic Talking Scores, German/Nordic/Japanese *Iroha* & UK/US dialects, Riemannian *Funktionstheorie*, neuro-symbolic Explain-Why diagnostics, SM-2 spaced repetition, and cadence-primed functional drone ear training.
2. **Phase 2 — Songwriting & Multi-Instrument Lab:** Nashville Number System, vocal transposer, 36-tuning fretboard with left-handed mirror, reverse chord grip identifier, functional fakebook templates, 4-track SMF-0 MIDI step sequencer, Takadimi/Kodály rhythm solfège with ghost metronome, and pivot-chord modulation.
3. **Phase 3 — Exam Boards, Braille & Classroom Tools:** ABRSM Grades 1–8, RCM, Trinity, AMEB terminology bridges, AP May 2027 Bluebook pacing simulator, SATB 4-part counterpoint checker, anonymous `ANON_CODE` classroom CSV grader, RNIB Modified Stave Notation (`1.5x`), and bidirectional MusicXML 4.0 <-> BANA 2015 Music Braille (`.brf`) with 6-key Perkins input.
4. **Phase 4 — Global Non-Western Musicology & RTL/LTR Isolation:** Jianpu & Indonesian Angka numbered notation, Hindustani 10-*Thaat* Riyaz lab, Smart Tanpura & *Tala* cycles, Carnatic 72-*Melakarta*, Turkish 53-EDO *Makam*, Persian *Dastgah* (`.scl` export), Japanese Indigenous scales, and strict RTL-chrome / LTR-music isolation.
5. **Phase 5 — Hardware, Foldables & USB-MIDI 2.0:** Bluetooth latency calibration, silent tactile polyrhythm haptics, hinge-aware foldable Tabletop/Book layouts, stylus beat pad, wake-safe timer, hands-free commuter ear training, home-screen micro-drill widget, and USB-MIDI 2.0 `UMP64` diagnostics.
6. **Phase 6 — Zero-Mic SAF Audio DSP & Custom Packs:** `48 kHz` FastMixer low-latency audio path, RAM-only SAF `.wav` time-stretcher (`50%–125%`) & pitch-shifter, YIN pitch analyzer, *Riyaz* contour grader, 3-bar transcription workbook, multi-system microtonal tuner (`12-TET`, `5-Limit JI`, `24-EDO`, `53-EDO`), onset noise guard, and Merkle-verified `MTM_LESSON_V1` custom curriculum packs.
7. **Phase 7 — Creator Cue-Sheet, Musicology & XR Studio:** YouTube `00:00` chapter & `-14.0 LUFS` cue-sheets, Merkle-sealed `MTM_STEM_V1` backing stems, Blogger/AdSense semantic lesson HTML with single APA 7 `Note.`, zero-PII `MTM_STUDY_BRIEF_V1` Markdown briefs, Javanese/Balinese *Gamelan* (*Pélog*/*Sléndro*) with ICIP notes, `1024`-pt Radix-2 FFT formant lab, historical temperaments & baroque continuo, and Android XR / `AC9AMU8E01` rubrics.
8. **Phase 8 — Family-Safe Captions, Safe-Ear, Curwen, JSON-LD, Socratic, Orff, Songbook & TV Quiz:** YouTube Kids W3C WebVTT captions, WHO `75 dBA` safe-listening guard with `-6 dBFS` cap & neutral math parent gate, young beginner Curwen hand-signs & pitch-tube colors (`AC9AMU2`), family-safe `JSON-LD` auditor, deterministic `MTM_SOCRATIC_V1` hallucination guard, Orff/recorder/1-finger ukulele ensemble, pre-1931 public-domain songbook with child/*Cambiata* range transposition, and `10-ft` Google TV D-Pad cooperative quiz.
9. **Phase 9 — Vertical Shorts Safe-Zone, Zero-CLS, Calendar `.ics`, ABC Citation, Switch Scan, Band Swap, Dalcroze & A4 Flashcards:** YouTube Shorts `1080x1920` (`864x1040` safe box, `<=180s`, `YouthOK`), Blogger/AdSense `0.000` CLS & `24px` TFAT guard, RFC 5545 zero-attendee-PII practice `.ics` routines (`20m` play / `5m` rest), grounded `MTM_ABC_V1` 4-bar score citations, WCAG 2.2 AA `2-Key` `1200ms`/`250ms`-debounce switch-access step scanner, school concert band part-swapper (Concert `Bb` -> Clarinet `C` / Alto `G` / Horn `F`), wheelchair/seated-safe Dalcroze rhythm cues with `15m` stretch reminders, and ink-saving A4 (`595x842` pt) 8-card RFC-6962 sealed SVG flashcards.
10. **Phase 10 — Dubbing Ducking, Ads SVG Guard, Free-Tier Gemini Rubric, Drag-Free Tap, Guidonian Duet, Sabine `RT60`, Wind/String Pacer & A4 Chord Wheel:** YouTube Studio `-12 dB` dubbing bed (`+14 dB` SNR) & `1280x720` thumbnail/synthetic-content guard, Google Ads destination & Blogger `clamp()` inline `600x160` SVG stave guard with single APA 7 `Note.`, free-tier zero-PII `MTM_GEMINI_RUBRIC_V1` packet (AU APP 1.7–1.9 transparent ADM), WCAG 2.2 SC `2.5.7` drag-free single-tap stave builder (`>=48dp`/`>=8dp`, 8-step undo), Guidonian 3-hexachord & 4-bar family duet lab, practice-room Sabine `RT60` (`0.48s` `<=70 dBA`) clarity planner, young brass/wind/string `1:1` rest-ratio & bow-division pacer (non-medical), and printable A4 two-disc 12-key RFC-6962 sealed Circle-of-Fifths cutout decoder wheel.
11. **Phase 11 — Lyric IPA Diction, 2 Hz Flash-Safe Beat Cues, Orchestration Range Checker, WCAG 2.2 AA Blog Auditor, Free-Tier Practice Plan Diff, Printable Rhythm Pie Dial, Keyboard Focus Order Tester & Acoustic Beat-Frequency Fork:** Pre-1931 public-domain IPA diction & solfège coach (`NoMic`), `<= 2 Hz` photosensitivity-safe YouTube Studio SRT/WebVTT beat-cue & `-14 LUFS` exporter (`KidsOK`), 4-part orchestration range, voice-crossing & low-interval-limit checker (`NonMed`), WCAG 2.2 AA `4.5:1` contrast, `24px` TFAT & single APA 7 `Note.` Blogger/AdSense lesson auditor, free-tier zero-PII `MTM_STUDY_PLAN_V1` 5-day practice plan diff & hallucination guard, printable A4 5-fraction & `3:2` polyrhythm RFC-6962 sealed SVG pie dial, WCAG 2.2 SC `2.4.11` 5-key hardware keyboard/DeX focus-order tester (`NeutralUI`), and pure-math `440 Hz` Just vs. Equal-Temperament acoustic beat-frequency tuning fork (`0.0 Hz` pure M3, `NoMic`).
12. **Phase 12 — Chorale Phrase-Breathing Pacer, Audio-Description (`AD`) Script Formatter, Hand-Span Voicing Checker, Blog FAQ Linter, Free-Tier Quiz Verifier, Printable A4 Theory Dominoes, Reduced-Motion/E-Ink Display Guard & Overtone Series Explorer:** Pre-1931 public-domain 4-bar phrase-breathing pacer (`NonMed`, `NoMic`), WCAG 2.2 SC `1.2.5` spoken audio-description & `00:00` chapter formatter (`<= 150 WPM`, `-14 LUFS`, `KidsOK`), small-hand (`7-semitone`) keyboard voicing ergonomics checker (`NonMed`), Blogger/AdSense semantic `<details>/<summary>` FAQ & link-integrity linter (`ClampSans`, single APA 7 `Note.`), free-tier zero-PII `MTM_QUIZ_VERIFY_V1` distractor & hallucination verifier (AU APP 1.7–1.9), ink-saving A4 12-tile RFC-6962 sealed SVG theory dominoes, WCAG 2.2 SC `2.3.3` `0 ms` reduced-motion & `7:1` AAA E-Ink/DeX display guard, and pure-math `A2 = 110 Hz` harmonics `1..8` overtone explorer (`H7 -31c`, WHO `<= 75 dBA`, `NoMic`).
13. **Phase 13 — Baroque Ornamentation Realizer, Kids Subtitle Speed Guard, Offline Voice-Leading Hints, Blog TOC Linter, Free-Tier Curriculum Alignment, Printable A4 Key-Signature Bingo, Split-Screen Layout Guard & String-Length Fret Math:** Public-domain 1720 ornament realizer (`NoMic`), `<= 14 CPS` / `>= 1.5s` Kids & ESL subtitle speed guard, deterministic offline `V7 -> I` tendency-tone resolution hints (`0` parallel 5ths/8ves), Blogger/AdSense accessible `<nav>` TOC & reading-time linter (`APA7Note1`), free-tier zero-PII `MTM_CURR_ALIGN_V1` Grade 1–5 / `AC9AMU` verifier (AU APP 1.7–1.9), ink-saving A4 `4x4` (`16`-cell) RFC-6962 sealed SVG theory bingo board, WCAG 2.2 SC `1.3.4` unrestricted orientation & `>= 48dp` touch-target guard (`NeutralUI`), and pure-math `650 mm` `12-TET` fret-position & Pythagorean `3:2` STEM calculator (`NoMic`).
14. **Phase 14 — Metric-Modulation Converter, Loudness & True-Peak Guard, Modal Interchange Explorer, Blog Alt/APA 7 Verifier, Free-Tier Mastery Verifier, Printable A4 Ledger Strips, `200%` Text-Scaling Focus Guard & Acoustic Pipe-Length Lab:** Rational tempo-ratio converter (`120 -> 160 BPM`, `4:3`, `NoMic`), `-14 LUFS` / `-1.0 dBTP` / `>= 50 ms` fade-in Kids pre-upload guard, offline parallel-mode borrowed-chord explorer (`iv`, `bVI`, `bVII`, `ii°`), WCAG `1.1.1` alt-text + `0.000` CLS + single APA 7 `Note.` Blogger/Ads verifier, free-tier zero-PII `MTM_MASTERY_V1` `85%` 4-tier progression verifier (AU APP 1.7–1.9), ink-saving A4 8-strip RFC-6962 sealed SVG ledger-line worksheet, WCAG 2.2 SC `1.4.4`/`2.4.13` `200%` text-scaling & `>= 2px` focus-ring guard (`NeutralUI`), and pure-math `A4 = 440 Hz` open (`390 mm`) / stopped (`195 mm`) acoustic pipe-length calculator (`NoMic`).
15. **Phase 15 — Compound-Meter Grouping Trainer, `16:9` End-Screen Safe-Zone Guard, Secondary-Dominant Builder, Blog Breadcrumb/Canonical Verifier, Free-Tier Gentle-Goal Verifier, Printable A4 Rhythm Ostinato Cards, Pointer-Cancellation Undo Guard & Acoustic Decibel Distance Lab:** `6/8` (`3+3`) vs. `3/4` (`2+2+2`) compound-meter trainer (`NoMic`), `1920x1080` `20s` clean-outro Kids guard, offline `V7/V`, `V7/vi`, `V7/ii` secondary-dominant tonicization builder, WCAG `2.4.8` breadcrumb + canonical URL + single APA 7 `Note.` Blogger/Ads verifier, free-tier zero-PII `MTM_GENTLE_GOAL_V1` zero-dark-pattern `10m` goal verifier (AU APP 1.7–1.9), ink-saving A4 6-card RFC-6962 sealed SVG family ostinato cards, WCAG 2.2 SC `2.5.2` up-event pointer-cancellation & undo guard (`NeutralUI`), and pure-math inverse-square decibel distance lab (`1m 80 dB -> 2m 74 dB -> 4m 68 dB`, WHO `<= 75 dBA`, `NoMic`).
16. **Phase 16 — Syncopation & Off-Beat Subdivision Trainer, Description-Box Chapter & Link-Hygiene Verifier, Chromatic Predominant Lab, Ink-Saving Print-Stylesheet (`@media print`) & APA 7 Verifier, Free-Tier Zero-PII Inclusive-Vocabulary Verifier, Printable A4 Chord-Quality & Inversion Matching Deck, Hover-Free Tooltip & Disclosure Guard & Acoustic Wave-Period Lab:** `4/4` upbeat anticipation (`4-and` tied to `1`, `NoMic`), `00:00` chapter-spacing (`>= 10s`, `0` spam links) Kids guard, offline C-minor chromatic predominants (`bII6`, `It+6`, `Fr+6`, `Ger+6`), WCAG 2.2 AA `@media print` + `clamp()` sans-serif + single APA 7 `Note.` Blogger/Ads verifier, free-tier zero-PII `MTM_INCLUSIVE_V1` (`<= 20w/sentence`, `0` bias, AU APP 1.7–1.9), ink-saving A4 8-card RFC-6962 sealed SVG chord-inversion matching deck, WCAG 2.2 SC `1.4.13` Esc-dismissible & tap-accessible disclosure guard (`NeutralUI`), and pure-math `T = 1000 / f` wave-period lab (`A4 440 Hz = 2.27 ms`, octave halves period, `NoMic`).

---

## Verification & Build Commands

```bash
# Android unit tests + Lint + Release AAB/APK
./gradlew testDebugUnitTest lintDebug
./gradlew bundleRelease assembleRelease

# Cross-platform companions & 6-runtime parity gate
node --test platforms/pwa-universal-snippet-vault/tests/pwa_vault.test.mjs
node platforms/webextension-mv3/scripts/build_and_audit.mjs
node --test platforms/webextension-mv3/tests/webext.test.mjs
swift test --package-path platforms/apple-swift-shell
python3 platforms/desktop-posix-jvm/scripts/build_portable_jar.py
python3 platforms/verify_all_platforms.py
python3 platforms/generate_sbom.py
```

---

## Governance & Legal

- **License:** MIT License ([LICENSE](./LICENSE)) — source code only; see [TRADEMARK_NOTICE.md](./TRADEMARK_NOTICE.md) for reserved brand/icon rights.
- **Privacy Policy:** [PRIVACY.md](./PRIVACY.md)
- **Security & Vulnerability Disclosure:** [SECURITY.md](./SECURITY.md)
- **Third-Party Notices, Lockfile & SBOM:** [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md), [app/gradle.lockfile](./app/gradle.lockfile) & [sbom.cdx.json](./sbom.cdx.json)
