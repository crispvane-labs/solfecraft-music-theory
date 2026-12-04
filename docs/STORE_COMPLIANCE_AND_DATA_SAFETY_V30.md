# Music Theory Master (`1.0.0` / `v30` — `56/56` Features) — Multi-Store, Legal & Alphabet Ecosystem Compliance Reference

**Compliance Verification Date:** 5 December 2026  
**Scope:** Complete **`56/56` (`100%`)** Master Roadmap (`v22–v30`, Phases 1–7) Android `1.0.0` Release AAB/APK, Google Play Store Submission Kit, Chrome/Edge/Firefox/Safari MV3 WebExtensions + CWS Store Assets, Offline PWA (`mtm-offline-pwa-1.0.0.zip`), Apple Swift 6 Core, Desktop POSIX JVM / Portable JAR / Flatpak, and HarmonyOS NEXT companion targets.

---

## 1. Google Play Store Technical & Policy Compliance (Verified 5 December 2026)

| Requirement | Official Limit / Policy (as of 5 Dec 2026) | Verified `1.0.0` (`v30`) Status |
| :--- | :--- | :--- |
| **Target API Level** | New apps & updates must target **Android 16 (`targetSdk = 36`)** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `versionCode = 1`, `versionName = "1.0.0"` (`app/build.gradle.kts`) |
| **AAB Base Download Size** | **200 MB** compressed download threshold / **500 MB** base cap (up to **4 GB** install-time, **34 GB** total) | `app-release.aab` = **`10,841,019` bytes (`10.34 MiB`)** — `< 5.2%` of threshold (SHA-256 `e57dccd885d00e50dc1cf98fc8a3c2d605bc0a3cc989be3e54cd658e0760af67`) |
| **16 KB Native Memory Page Size** | Required for 64-bit native `.so` binaries targeting API 35+ | `0` custom NDK/JNI `.so` libraries (pure-Kotlin `48 kHz` FastMixer & pure-Kotlin Radix-2 `1024`-point Hann FFT); all transitive 64-bit AndroidX `.so` libraries (`arm64-v8a` & `x86_64`) verified `PT_LOAD p_align = 16384` |
| **Permissions Minimization** | Least privilege; no sensitive permissions without core need | Only `android.permission.POST_NOTIFICATIONS` declared (`app/src/main/AndroidManifest.xml`); zero `INTERNET`, `RECORD_AUDIO`, `CAMERA`, `LOCATION`, `VIBRATE`, `BLUETOOTH_*`, or `FOREGROUND_SERVICE*` |
| **Hardware Form Factors** | Phones, Foldables, 7"/10" Tablets, ChromeOS, DeX, Android XR, Automotive, E-Ink | `touchscreen`, `audio.output`, `usb.host` all `android:required="false"`; `resizeableActivity="true"`; `supportsRtl="true"`; Phase 7 adds `960dp` / `56dp` XR spatial layout sizing, ChromeOS keyboard shortcuts, and `ParkedOnly` automotive distraction safety |
| **Store Listing Graphics** | Icon `512x512` 32-bit RGBA `<= 1,024 KB`; Feature `1024x500` 24-bit RGB; Screenshots 24-bit RGB, ratio `<= 2:1` | All 10 Google Play PNGs in `store-assets/google-play/` verified chunk-pure (`IHDR`, `IDAT`, `IEND` only), exact dimensions & color types, ratio `<= 1.78:1`, `< 350 KB` each |
| **Release Shrinking & Integrity** | R8 code/resource shrinking; zero release lint errors | `isMinifyEnabled = true`, `isShrinkResources = true`, `lintVitalRelease` passed, `lintDebug` = `0` Fatal / `0` Error, `159` unit suites (`453` tests) & `185` Pixel 11 Pro XL UI tests passed |
| **Binary & Mapping Zero-PII Audit** | Zero developer/user PII or local machine paths in artifacts | `app-release.aab`, `app-release-unsigned.apk`, and R8 `mapping.txt` (`138.20 MiB`) verified `pii_hits=0` |

### Google Play Console — Data Safety Questionnaire Answers (`1.0.0` / `v30`)

- **Does your app collect or share any of the required user data types?** — **No.**
- **Is all of the user data collected by your app encrypted in transit?** — **Not applicable** (no `INTERNET` permission, zero network SDKs, zero off-device transmission).
- **Do you provide a way for users to request that their data is deleted?** — **Not applicable for server data** (zero accounts or servers); **all local on-device Jetpack DataStore progress and user-initiated SAF exports can be deleted immediately** via Android App Info -> Clear Storage / Uninstall (documented in `docs/PRIVACY_POLICY_ZERO_PII.md`).
- **Third-Party Analytics, Ad, Crash, or Telemetry SDKs:** **None.** Zero Google Play Services (GMS), zero Firebase, zero AdMob, zero remote crash uploaders, zero cloud AI SDKs.
- **SAF Audio, AI Study-Brief & Rubric Privacy Guardrails:** All Phase 6 SAF `.wav` pitch/stretcher processing and Phase 7 Radix-2 `1024`-point Hann FFT calculations run strictly in volatile RAM with zero `RECORD_AUDIO` permission; `MTM_STUDY_BRIEF_V1` Markdown exports and `AC9AMU8E01` Google Classroom CSV rubrics enforce mandatory zero-PII redaction (`ANON_CODE`, stripping emails, phone numbers, URLs, and local paths) before any user-initiated SAF save.

---

## 2. GMS-Free Android Forks, Cross-Browser Extensions & Companion Ecosystems (`v30`)

| Ecosystem | Verified `v30` (`56/56`) Artifact / Test Evidence | Privacy / Policy Posture |
| :--- | :--- | :--- |
| **GMS-Free Android Forks & Fire OS** | `app/build/outputs/apk/release/app-release-unsigned.apk` (`4,196,362` B / `4.00 MiB`, SHA-256 `b257a5eed0f0313afc8461a31dfebf9f289cdc391782276c7d0170440778ff85`, `pii_hits=0`, `0` custom `.so`, 16 KB ELF64 aligned) | Zero Play Services, zero Play Integrity hard locks, 100% offline operation across all `56/56` features |
| **Chrome Web Store, Edge, Firefox & Safari MV3** | `mtm-webextension-chromium-mv3.zip` (`18,170` B — `< 0.015%` of verified **128 MB** CWS upload cap as of 5 Dec 2026) & `mtm-webextension-firefox-mv3.zip` (`18,228` B); `2/2` unit tests; Safari Release `xcodebuild` `** BUILD SUCCEEDED **` | Manifest V3 (`version: "1.0.0"`, deprecated `"author"` omitted), `description` `102 / 132` chars, `"permissions": ["storage"]` only, `"incognito": "split"`, zero `host_permissions`, zero remote code / `eval()`, 4 chunk-pure CWS store PNGs excluded from `.zip` |
| **Offline PWA (Universal Snippet Vault)** | `platforms/pwa-universal-snippet-vault/dist/mtm-offline-pwa-1.0.0.zip` (`47,032` B, `19` entries, SHA-256 `40eeefab1c61764146d7920f480ebc8c64e4d34482d8543c9b6ef3d08291a2a9`), `9/9` tests, live browser QA verified `mtm-universal-vault-v10` cache & `0` console errors | Zero third-party CDNs, zero cookies, zero tracking; full Card 9 Phase 7 parity |
| **Apple (macOS, iOS, iPadOS, visionOS)** | `platforms/apple-swift-shell/` (`swift test` `2/2` pass, exact `SWIFT_PHASE7_PARITY`) | App Store Privacy Label **"Data Not Collected"**; CryptoKit SHA-256 |
| **Windows / Linux / SteamOS / BSD (POSIX JVM)** | `platforms/desktop-posix-jvm/dist/mtm-universal-vault-cli-1.0.0.jar` (`41,665` B, `14` entries, SHA-256 `32fffb1d0cb2405f689f5d94cdfe0c1137f331138081ce7e5c8073f5c4229334`), `DESKTOP_JVM_TESTS_PASSED=true` | Flatpak manifest forbids `--share=network` & `--device=all`; zero external JVM dependencies |
| **HarmonyOS NEXT (ArkTS)** | `platforms/harmonyos-next/Phase7CreatorMusicologyXrBridge.ets` verified in 6-runtime audit | `module.json5` declares `"requestPermissions": []` (zero permissions) |

---

## 3. Australian, International & Alphabet / Google Ecosystem Compliance Matrix (Phase 7 `v30`)

| Jurisdiction / Product Policy | Specific `v30` Safeguards Built Into Music Theory Master |
| :--- | :--- |
| **Australian Privacy Act 1988 (Cth) & APPs; GDPR / UK GDPR; CCPA/CPRA; COPPA; FERPA; Singapore PDPA** | Zero-collection architecture (`0` `INTERNET` permission, `0` telemetry). Phase 7 Study-Brief (`MTM_STUDY_BRIEF_V1`) and Classroom Rubric (`AC9AMU8E01`) exporters strip emails, phone numbers, URLs, and local paths and enforce anonymized `ANON_CODE` identifiers so zero student or creator PII leaves the device. |
| **Australian Consumer Law (*Competition and Consumer Act 2010*), *Copyright Act 1968*, *Spam Act 2003*, *Online Safety Act*, EU DSA** | No store listing, license, or privacy notice purports to exclude non-excludable statutory consumer guarantees. All Phase 7 historical temperaments (Werckmeister III 1691, Meantone, Kirnberger III, Vallotti, Pythagorean), Helmholtz acoustic physics, and baroque continuo rules use public-domain mathematics; procedural stems are 100% algorithmic CC0 synthesis with zero sampled third-party masters. |
| **Indigenous Cultural & Intellectual Property (ICIP) Protocols & *Australian Curriculum v9.0*** | Feature 53 (*Gamelan* *Sléndro*/*Pélog* & Pasifika log-drum organology lab) restricts content strictly to public acoustic physics and published interval ratios—never appropriating sacred, restricted, or community-custodial repertoire—with explicit ICIP attribution guidance. Feature 56 aligns educator rubric exports cleanly with *Australian Curriculum v9.0* (`AC9AMU8E01`) using anonymized `ANON_CODE` rows. |
| **YouTube & YouTube Studio Policies** | Feature 49 validates YouTube Studio chapter descriptions (`00:00` anchor, `>= 3` chapters, `>= 10s` spacing) and targets `-14.0 LUFS` / `-1.0 dBTP` loudness ceilings locally without touching YouTube accounts or automating uploads. Feature 50 synthesizes 100% Content-ID-safe algorithmic backing stems sealed with RFC-6962 provenance digests—zero unauthorized downloading, scraping, or ad circumvention. |
| **Blogger.com & Google AdSense / Google Ads Policies** | Feature 51 exports clean semantic HTML with responsive `clamp()` sans-serif typography, `Idea N:` headings, `#94a3b8` horizontal dividers, and **strictly one** APA 7 `Note.` attribution inside `<figcaption>` (zero duplicate `Reference:` paragraphs for images), zero `<script>` / `<iframe>` / `onclick` injections, and zero interference with Blogger themes, Google AdSense placements, or Google Ads measurement. |
| **Gemini, NotebookLM & Antigravity Ecosystem Policies** | Feature 52 packages local SM-2 weak spots into deterministic, redacted, zero-PII Markdown study briefs (`MTM_STUDY_BRIEF_V1`) for optional manual copy/SAF export—zero automated scraping, zero hidden API keys, zero silent cloud calls, and strict free/offline-first posture. |
| **Google Play, Android XR, Automotive & ChromeOS Guidelines** | Feature 56 honors Android XR `960dp` / `56dp` comfortable spatial touch ergonomics, ChromeOS full keyboard navigation (`Space`, `1-7`, `[`/`]`, `Alt+P`), and `ParkedOnly` automotive distraction-safety notices while maintaining zero restricted permissions. |
| **Alphabet Brand & Trademark Guidelines** | Third-party product and exam-board names (Alphabet, Google, Android, Chrome, YouTube, Blogger, AdSense, Gemini, NotebookLM, ABRSM, RCM, College Board, RNIB) are cited purely for factual compatibility with explicit independent non-affiliation disclaimers. |
| **Updated `v31` (`64/64`) Superseding Reference** | See `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V31.md` for complete Phase 1–8 (`64/64`) family-safe compliance, exact `v31` binary metrics, Google Play Families alignment, and Australian/international/Alphabet ecosystem safeguards. |
