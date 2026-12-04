# Music Theory Master (`1.0.0` / `v28`) — Multi-Store Compliance & Data Safety Reference

**Compliance Verification Date:** 5 December 2026  
**Scope:** Complete `48/48` Master Roadmap (`v22–v28`, Phases 1–6) Android `1.0.0` Release AAB/APK, Google Play Store Submission Kit, Chrome/Edge/Firefox/Safari MV3 WebExtensions + CWS Store Assets, Offline PWA, Apple Swift 6 Core, Desktop POSIX JVM / Flatpak, and HarmonyOS NEXT companion targets.

---

## 1. Google Play Store Technical & Policy Compliance (Verified 5 December 2026)

| Requirement | Official Limit / Policy (as of 5 Dec 2026) | Verified `1.0.0` (`v28`) Status |
| :--- | :--- | :--- |
| **Target API Level** | New apps & updates must target **Android 16 (`targetSdk = 36`)** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `versionCode = 1`, `versionName = "1.0.0"` (`app/build.gradle.kts`) |
| **AAB Base Download Size** | **200 MB** compressed download threshold / **500 MB** base cap (up to **4 GB** install-time, **34 GB** total) | `app-release.aab` = **`10,724,939` bytes (`10.23 MiB`)** — `< 5.2%` of threshold |
| **16 KB Native Memory Page Size** | Required for 64-bit native `.so` binaries targeting API 35+ | `0` custom NDK/JNI `.so` libraries (pure-Kotlin `48 kHz` FastMixer); all transitive 64-bit AndroidX `.so` libraries (`arm64-v8a` & `x86_64`) verified `PT_LOAD p_align = 16384` |
| **Permissions Minimization** | Least privilege; no sensitive permissions without core need | Only `android.permission.POST_NOTIFICATIONS` declared (`app/src/main/AndroidManifest.xml`); zero `INTERNET`, `RECORD_AUDIO`, `CAMERA`, `LOCATION`, `VIBRATE`, `BLUETOOTH_*`, or `FOREGROUND_SERVICE*` |
| **Hardware Form Factors** | Phones, Foldables, 7"/10" Tablets, ChromeOS, DeX, XR, E-Ink | `touchscreen`, `audio.output`, `usb.host` all `android:required="false"`; `resizeableActivity="true"`; `supportsRtl="true"` |
| **Store Listing Graphics** | Icon `512x512` 32-bit RGBA `<= 1,024 KB`; Feature `1024x500` 24-bit RGB; Screenshots 24-bit RGB, ratio `<= 2:1` | All 10 Google Play PNGs in `store-assets/google-play/` verified chunk-pure (`IHDR`, `IDAT`, `IEND` only), exact dimensions & color types, ratio `<= 1.78:1`, `< 350 KB` each |
| **Release Shrinking & Integrity** | R8 code/resource shrinking; zero release lint errors | `isMinifyEnabled = true`, `isShrinkResources = true`, `lintVitalRelease` passed, `lintDebug` = `0` Fatal / `0` Error |
| **Binary Zero-PII Audit** | Zero developer/user PII or local machine paths in artifacts | `app-release.aab` & `app-release-unsigned.apk` verified `pii_hits=0` |

### Google Play Console — Data Safety Questionnaire Answers (`1.0.0` / `v28`)

- **Does your app collect or share any of the required user data types?** — **No.**
- **Is all of the user data collected by your app encrypted in transit?** — **Not applicable** (no `INTERNET` permission, zero network SDKs, zero off-device transmission).
- **Do you provide a way for users to request that their data is deleted?** — **Not applicable for server data** (zero accounts or servers); **all local on-device Jetpack DataStore progress and local files can be deleted immediately** via Android App Info -> Clear Storage / Uninstall (documented in `docs/PRIVACY_POLICY_ZERO_PII.md`).
- **Third-Party Analytics, Ad, Crash, or Telemetry SDKs:** **None.** Zero Google Play Services (GMS), zero Firebase, zero AdMob, zero remote crash uploaders.
- **SAF Audio & Curriculum Privacy Guardrails:** All Phase 6 SAF `.wav` pitch/stretcher processing runs strictly in volatile RAM with zero `RECORD_AUDIO` or broad storage permissions; `MTM_LESSON_V1` custom curriculum packs and `MTM_SNIPPET_VAULT_V1` vaults pass strict local PII/script sanitization + RFC-6962 SHA-256 Merkle verification.

---

## 2. GMS-Free Android Forks & Amazon Fire OS

- **Covered Targets:** GrapheneOS, LineageOS, `/e/OS`, AOSP tablets, E-Ink devices (Boox, Bigme), Amazon Fire Tablets (Fire OS), and HarmonyOS AOSP-compatible builds.
- **Verified Standalone Binary:** `app/build/outputs/apk/release/app-release-unsigned.apk` (`4,163,594` bytes / `3.97 MiB`, `pii_hits=0`, `0` custom `.so` libs, all 64-bit AndroidX `.so` libs 16 KB aligned).
- **GMS Independence:** Zero Play Services, zero Play Integrity hard locks, zero Firebase dependencies; 100% of all `48/48` features operate offline.

---

## 3. Cross-Browser WebExtensions (Chrome Web Store, Edge, Firefox, Safari)

- **Package Artifacts (`platforms/webextension-mv3/dist/`):**
  - `mtm-webextension-chromium-mv3.zip` (`17,477` bytes — `< 0.014%` of the verified **128 MB** Chrome Web Store dashboard upload cap as of 5 December 2026)
  - `mtm-webextension-firefox-mv3.zip` (`17,535` bytes)
- **Store Listing Graphics (`platforms/webextension-mv3/store-assets/`, excluded from runtime `.zip`):**
  - Screenshots (`1280x800`, 24-bit RGB PNG): `cws-screenshot-1-popup-and-vault-1280x800.png`, `cws-screenshot-2-six-phase-parity-1280x800.png`
  - Small Promotional Tile (`440x280`, 24-bit RGB PNG): `cws-small-promo-tile-440x280.png`
  - Marquee Promotional Tile (`1400x560`, 24-bit RGB PNG): `cws-marquee-promo-tile-1400x560.png`
- **Safari Web Extension Wrapper:** Verified Release build via Xcode `safari-web-extension-converter` (`xcodebuild -configuration Release` -> `** BUILD SUCCEEDED **`).
- **Manifest V3 Guardrails:** Comment-free `manifest.json` (`manifest_version: 3`, `version: "1.0.0"`, deprecated `"author"` omitted), `description` = `102 / 132` chars, `"permissions": ["storage"]` only, zero `host_permissions`, `"incognito": "split"`, zero remote code / `eval()`, and chunk-pure PNG icons & store assets (`IHDR`, `IDAT`, `IEND` only).

---

## 4. Apple, Desktop POSIX (Windows / Linux / SteamOS / BSD), PWA & HarmonyOS NEXT

| Ecosystem | Privacy / Sandbox Posture | Verified `v28` (`48/48`) Status |
| :--- | :--- | :--- |
| **Apple (macOS, iOS, iPadOS, visionOS)** | App Store Privacy Label: **"Data Not Collected"**; CryptoKit SHA-256 | `platforms/apple-swift-shell/` (`swift test` `2/2` pass; Phases 1–6 parity) |
| **Windows / Linux / SteamOS / FreeBSD / OpenBSD** | Flatpak forbids `--share=network` & `--device=all`; zero external JVM deps | `platforms/desktop-posix-jvm/` (`UniversalVaultCliTest` + `--phase1..6-check` pass) |
| **Offline PWA (Universal Snippet Vault)** | Service Worker cache `mtm-universal-vault-v9`, zero third-party CDNs/cookies | `platforms/pwa-universal-snippet-vault/` (`8/8` tests + live Chrome Beta QA) |
| **HarmonyOS NEXT (ArkTS)** | `module.json5` declares `"requestPermissions": []` (zero permissions) | `platforms/harmonyos-next/` (6-runtime root + Phases 1–6 parity) |

---

## 5. Local & International Legal / Alphabet Ecosystem Alignment

- **Privacy & Data Protection:** Aligned with the *Australian Privacy Act 1988 (Cth)* & Australian Privacy Principles (APPs), EU **GDPR** / UK GDPR, EU **Digital Services Act (DSA)**, California **CCPA/CPRA**, **COPPA**, **FERPA**, and Singapore **PDPA**.
- **Consumer Protection & IP:** No store listing, privacy notice, or license excludes non-excludable statutory consumer guarantees under the *Australian Consumer Law (Competition and Consumer Act 2010)*. Third-party names are cited purely for factual compatibility with explicit non-affiliation notices.
- **Alphabet & Google Ecosystem Policies:** Verified compliant with Google Play Developer Program Policies, Chrome Web Store Developer Program Policies, Google Brand & Trademark Guidelines, and zero interference with YouTube, Google AdSense, Google Ads, or Blogger services.
- **Updated `v30` (`56/56`) Superseding Reference:** See `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V30.md` for complete Phase 1–7 (`56/56`) compliance, exact `v30` release binary metrics, and Australian/international/Alphabet ecosystem alignment.
