# Music Theory Master (v25) — Multi-Store Compliance & Data Safety Reference

> **Superseded by `STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md` (5 December 2026 baseline):** Updated for `1.0.0` (`v28`, `48/48` roadmap complete), 16 KB ELF verification, verified 128 MB CWS cap, and full Google Play + Chrome Web Store graphic kits. Preserved here as the verified `v25` snapshot.

**Compliance Verification Date:** 4 December 2026  
**Scope:** Verified v25 (Phases 1–4) Android Release AAB/APK, Offline PWA, MV3 & Safari WebExtensions, Apple Swift 6 Core, Desktop POSIX JVM / Flatpak, and HarmonyOS NEXT companion targets.

---

## 1. Google Play Store Technical & Policy Compliance (Android 16 / API 36)

| Requirement | Official Limit / Policy (as of 4 Dec 2026) | Verified v25 Status |
| :--- | :--- | :--- |
| **Target API Level** | Android 16 (`targetSdk = 36`) | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26` (`app/build.gradle.kts`) |
| **AAB Base Download Size** | Max **500 MB** base module; **200 MB** mobile-data prompt | `app-release.aab` = **`10.05 MiB`** (`10,540,015` B) — `< 5.1%` of warning threshold |
| **16 KB Native Memory Page Size** | Required for native `.so` binaries targeting API 35+ | Zero native `.so` binaries bundled in v25 core release (100% compliant) |
| **Permissions Minimization** | Least privilege; no sensitive permissions without core need | Only `android.permission.POST_NOTIFICATIONS` declared (`app/src/main/AndroidManifest.xml`); zero `INTERNET`, `RECORD_AUDIO`, `CAMERA`, `LOCATION`, or `BLUETOOTH_*` permissions |
| **Hardware Form Factors** | Foldable, Tablet, ChromeOS, GoogleBook, DeX, XR, E-Ink | `touchscreen`, `audio.output`, `usb.host` all `android:required="false"`; `resizeableActivity="true"`; `supportsRtl="true"` |
| **Release Shrinking & Integrity** | R8 code/resource shrinking; zero release lint errors | `isMinifyEnabled = true`, `isShrinkResources = true`, `lintVitalRelease` passed, `lintDebug` = `0` Fatal / `0` Error |
| **Binary Zero-PII Audit** | Zero developer/user PII or local machine paths in artifacts | `app-release.aab` & `app-release-unsigned.apk` verified `pii_hits=0` |

### Google Play Console — Data Safety Questionnaire Answers (v25)

- **Does your app collect or share any of the required user data types?** — **No.**
- **Is all of the user data collected by your app encrypted in transit?** — **Not applicable** (no network permission, zero network SDKs, zero off-device transmission).
- **Do you provide a way for users to request that their data is deleted?** — **Not applicable for server data** (no account creation or server storage exists); **all local on-device Jetpack DataStore progress and encrypted local backups can be cleared immediately** via in-app reset controls or Android App Info -> Clear Storage / Uninstall.
- **Third-Party Analytics, Ad, Crash, or Telemetry SDKs:** **None.** Zero Google Play Services (GMS), zero Firebase, zero AdMob, zero remote crash uploaders.
- **Local Export & Classroom Privacy Guardrails:** User-initiated local SAF exports (`.json`, `.mid`, `.musicxml`, `.scl`, `.brf`, `.csv`, `.txt`) pass through local PII sanitization gates (`BackupDiffPiiGateEngine` / `OfflineClassroomPackagerEngine`) using anonymous classroom codes (`ANON_CODE`) rather than student names or emails.

---

## 2. GMS-Free Android Forks & Amazon Fire OS

- **Covered Targets:** GrapheneOS, LineageOS, `/e/OS`, AOSP tablets, E-Ink devices (Boox, Bigme), Amazon Fire Tablets (Fire OS), and HarmonyOS AOSP-compatible builds.
- **Verified Standalone Binary:** `app/build/outputs/apk/release/app-release-unsigned.apk` (`4,114,442` bytes / `3.92 MiB`, `pii_hits=0`).
- **GMS Independence:** Zero Play Services, zero Play Integrity hard locks, zero Firebase dependencies; 100% functionality works strictly offline.
- **E-Ink & Low-Vision Support:** Built-in high-contrast monochrome `AppThemeMode.EInkPaper`, `DyslexiaPastel`, `SensoryCalm`, RNIB Modified Stave Notation (`1.5x`), and BANA 2015 Music Braille (`.brf`).

---

## 3. Cross-Browser WebExtensions (Chrome Web Store, Edge, Firefox, Safari)

- **Package Artifacts (`platforms/webextension-mv3/dist/`):**
  - `mtm-webextension-chromium-mv3.zip` (`15,463` bytes — well below the 2 GB Chrome Web Store cap)
  - `mtm-webextension-firefox-mv3.zip` (`15,521` bytes)
- **Safari Web Extension Wrapper:** Verified Release build via Xcode `safari-web-extension-converter` (`xcodebuild -configuration Release` succeeded).
- **Manifest V3 Guardrails:**
  - Comment-free `manifest.json` (`manifest_version: 3`), Service Worker background (`src/background.js`, `"type": "module"`), deprecated `"author"` key omitted.
  - `description` length = `102` characters (`<= 132`-character store cap).
  - `"permissions": ["storage"]` only, zero `host_permissions`, `"incognito": "split"`.
  - Zero remotely hosted code, zero `eval()`, zero `new Function()`, zero external URLs in runtime files, and PNG icons stripped of all `tEXt`/EXIF chunks.
- **Publisher Attribution Scope:** Store-specific developer attribution and listing copy reside strictly inside `platforms/webextension-mv3/docs/` (`PRIVACY.md`, `TRADEMARK_AND_IP_NOTICE.md`, `COMPLIANCE_CHECKLIST.md`, `STORE_LISTING_COPY.md`) and are excluded from release `.zip` archives.

---

## 4. Apple, Desktop POSIX (Windows / Linux / SteamOS / BSD) & HarmonyOS NEXT

| Ecosystem | Privacy / Sandbox Posture | Verified Artifact / Contract |
| :--- | :--- | :--- |
| **Apple (macOS, iOS, iPadOS, visionOS)** | App Store Privacy Label: **"Data Not Collected"**; CryptoKit SHA-256; `#if os(visionOS)` spatial layout | `platforms/apple-swift-shell/` (`swift test` `2/2` passed; 6-runtime parity verified) |
| **Windows (x64 & ARM64), Linux (x64 & ARM64), SteamOS, FreeBSD, OpenBSD** | Flatpak manifest forbids `--share=network` and `--device=all`; OpenBSD `sndio` + `pledge`/`unveil` notes; zero external JVM dependencies | `platforms/desktop-posix-jvm/` (`UniversalVaultCliTest` + `--phase1..4-check` passed) |
| **Offline PWA (Universal Snippet Vault)** | Service Worker offline cache (`mtm-universal-vault-v7`), zero third-party CDNs, zero cookies/analytics, live Chrome Beta QA passed (`0` console errors) | `platforms/pwa-universal-snippet-vault/` (`pwa_vault.test.mjs` `6/6` passed) |
| **HarmonyOS NEXT (ArkTS)** | `module.json5` declares `"requestPermissions": []` (zero permissions) | `platforms/harmonyos-next/` (6-runtime root + Phase 1–4 parity verified) |

---

## 5. Local & International Legal / Accessibility Alignment

- **Privacy & Data Protection:** Designed for data-minimization and zero-PII offline operation aligned with the *Australian Privacy Act 1988 (Cth)* & Australian Privacy Principles (APPs), EU **GDPR** / UK GDPR, California **CCPA/CPRA**, **COPPA**, **FERPA**, and Singapore **PDPA**.
- **Consumer Protection & IP:** No store listing, notice, or license purports to exclude non-excludable statutory consumer guarantees under the *Australian Consumer Law (Competition and Consumer Act 2010)*. Third-party platform and exam-board names are referenced solely for factual compatibility/educational context with explicit non-affiliation disclaimers.
- **Alphabet & Google Ecosystem Parity:** Complies with Google Play Developer Program Policies, Chrome Web Store Developer Program Policies, Google Brand & Trademark Guidelines, and never interferes with YouTube, Google AdSense, Google Ads, or Blogger services.
- **Accessibility:** Meets WCAG 2.1/2.2 AA contrast targets across themes, supports screen-reader phonetic descriptions, CVD dual-coded pitch shapes, RNIB large-print Modified Stave Notation, BANA 2015 Music Braille (`.brf`), and hybrid RTL-chrome / LTR-music isolation.
