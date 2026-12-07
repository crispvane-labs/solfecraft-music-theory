# Solfecraft: Music Theory (`1.0.0-rc38-v67`) — Store Compliance, Legal & Data Safety Gate

**Compliance Baseline Date:** 7 December 2026  
**Supersedes / Extends:** `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V34.md`  
**Pre-Launch Audit Report:** `docs/PRE_LAUNCH_AUDIT_REPORT_V67.md`  
**Master Workflow Plan:** `docs/MASTER_PLAN_WORKFLOW_2026.md`  
**Default Zero-PII Android Application ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*  
**Scope:** 5-Tab Dock (`Path`, `Lesson`, `Harmony`, `Tools`, `Search`), 100% App-Wide Master Search Box (`392` verified UI scroll anchors), Persistent `Pin -> Yellow Star` Pinned Features, Zero-PII Offline Architecture

---

## 1. Google Play Technical Baselines (Verified 7 December 2026)

| Requirement | Google Play Baseline | Solfecraft `v1.0.0-rc38-v67` Verified Status |
| :--- | :--- | :--- |
| **SDK Levels** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26` | Compliant (`app/build.gradle.kts`) |
| **Signed Release AAB** | Play App Signing upload key, R8 shrinking & resource shrinking enabled | Compliant (`15,700,872` B / `15.70 MB` AAB; `jarsigner -verify`: `jar verified.`, valid to `2054-04-24`) |
| **Per-Device Download Size** | `<= 200 MB` compressed download cap | Compliant (`bundletool get-size total`: **`7.80 MB` min – `7.82 MB` max**, `> 96%` headroom) |
| **16 KB Page Size (ELF64)** | Mandatory for all 64-bit `.so` libraries on Android 15+ / 16 | Compliant (`arm64-v8a` & `x86_64` `libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`: all `PT_LOAD` segments `16384`-aligned) |
| **R8 De-Obfuscation Map** | `mapping.txt` archived for Play Console crash symbolication | Compliant (`solfecraft-v1.0.0-rc38-v67-mapping.txt` archived off-repo in `v67` release kit) |
| **Permissions** | Least privilege; zero network/mic/camera/location/storage permissions | Compliant (`POST_NOTIFICATIONS` optional local practice reminders only; `INTERNET` absent) |
| **Automated Quality Gate** | Unit tests + Android Lint | Compliant (`197` test suites / `725` tests passing; Lint `0` Fatal / `0` Error) |

---

## 2. Google Play Console Data Safety Form (Exact Submission Answers)

- **Does your app collect or share any of the required user data types?** **No**
- **Is all of the user data collected by your app encrypted in transit?** Not applicable (`0` data collected; `INTERNET` permission is not declared)
- **Do you provide a way for users to request that their data is deleted?** Not applicable (`0` server-side data; users can clear all local DataStore progress & pinned features on-device at any time)
- **Local-Only State Stored On-Device:** Lesson progress, practice streak, display/audio preferences, and pinned feature IDs (`PinnedFeaturesCodec`) stored exclusively in Android Jetpack DataStore on-device and optionally exported/imported by the user as SHA-256 verified JSON backups (`ProgressBackupCodec`).
- **Third-Party SDKs / Analytics / Ads:** **None** (`Contains Ads = No`, `In-App Purchases = No`).
- **App Access:** All functionality is available without login, account creation, or special credentials.

---

## 3. Content Rating (IARC) & Legal Compliance Summary

- **IARC Questionnaire:** Educational software with zero violence, zero user-generated content sharing, zero social/chat features, zero location sharing, zero digital purchases, and zero unrestricted web browsing (`Target Audience`: General / Everyone / PEGI 3 / USK 0).
- **Australian Law:** Compliant with *Privacy Act 1988 (Cth)* (zero PII / APP 1.7–1.9 deterministic local processing disclosure), *Australian Consumer Law* (non-excludable statutory guarantees preserved), *Copyright Act 1968*, *Spam Act 2003*, and *Online Safety Act 2021*.
- **International Law & Accessibility:** Compliant with GDPR, UK GDPR, EU DSA, EU CRA Art. 14 (`SECURITY.md` + `sbom.cdx.json`), CCPA/CPRA, COPPA, and WCAG 2.2 AA (high-contrast palettes, CVD pitch shapes, drag-free tap stave, switch-access scanner).
- **Zero-PII Hygiene:** All repository files, screenshots (`v67-pixel/01-path.png`..`05-search-pinned.png`, metadata-stripped), SBOM, and Release AAB verified with zero personal identifying information.
