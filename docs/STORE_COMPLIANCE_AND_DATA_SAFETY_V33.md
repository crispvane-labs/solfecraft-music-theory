# Solfecraft: Music Theory (`1.0.0` / `v33`) — Store Compliance, Legal & Data Safety Gate

**Compliance Baseline Date:** 5 December 2026  
**Supersedes / Extends:** `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V32.md`  
**Default Zero-PII Android Application ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*  
**Scope:** `80 / 80` Complete Across 10 Offline Studios & 6 Companion Runtimes

---

## 1. Platform Technical Baselines (Verified 5 December 2026)

| Platform / Store | Requirement Baseline | Solfecraft `1.0.0` / `v33` Status |
| --- | --- | --- |
| **Google Play (Android 16)** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, R8 shrinking, 16 KB ELF64 page size, AAB <= 200 MB base cap | Compliant (`10.57 MiB` AAB, `4.08 MiB` APK, `pii_hits=0`, `custom_so=[]`, `elf64_non16k=[]`, `0` new permissions) |
| **Apple App Store / macOS** | `PrivacyInfo.xcprivacy` required keys (`NSPrivacyTracking`, `NSPrivacyAccessedAPITypes`), zero tracking | Compliant (`platforms/apple-swift-shell/PrivacyInfo.xcprivacy`, Swift 6 `2/2` XCTest, Safari Release `** BUILD SUCCEEDED **`) |
| **Chrome Web Store & Firefox AMO** | Manifest V3, <=132-char summary, zero remote code/eval, `<= 2 GB` CWS / `<= 200 MiB` AMO, CWS Limited Use, WCAG 2.2 AA | Compliant (`102`-char summary, `21,184` B Chromium / `21,255` B Firefox `.zip`, `"permissions": ["storage"]`, `"incognito": "split"`, `104/104` WCAG contrast PASS) |
| **GitHub Repository & Supply Chain** | Zero PII/secrets in tracked files & commit history, governance docs, CycloneDX 1.5 SBOM | Compliant (neutral `Solfecraft Contributors <contributors@users.noreply.github.com>`, pre-commit guard, `sbom.cdx.json`) |

---

## 2. Australian, International Legal & Alphabet Ecosystem Compliance Matrix (`v33`)

- **Australian Privacy Act 1988 (Cth) & 10 December 2026 APP 1.7–1.9 ADM Disclosures:** Zero personal data collected or processed in automated decisions; Feature 75 (`MTM_GEMINI_RUBRIC_V1`) explicitly grades via deterministic offline math and scrubs emails/URLs/phones/paths before export.
- **Australian Consumer Law (*Competition and Consumer Act 2010 (Cth)*):** Non-excludable statutory guarantees preserved in `PRIVACY.md`, `TRADEMARK_NOTICE.md`, store listing copy, and Google Ads destination audits (Feature 74).
- **Australian Copyright Act 1968, Spam Act 2003 & Online Safety Act 2021:** 100% original procedural audio/SVG plus verified pre-1930 / ~1025 AD Guidonian public-domain pedagogy (Feature 77); zero messaging, chat, or UGC.
- **International Law (GDPR, UK GDPR, EU DSA, EU AI Act Art. 50, EU CRA Art. 14, EAA / WCAG 2.2 AA, CCPA/CPRA, COPPA, 2026 US OS Age-Signal APIs):** Zero telemetry, WCAG 2.2 SC `2.5.7` drag-free single-tap builder (`>=48dp`, `>=8dp` gap, 8-step undo — Feature 76), WCAG `1.4.7` `+14 dB` speech-over-music dubbing SNR (Feature 73), Sabine `RT60` room clarity for `<= 70 dBA` child-safe listening (Feature 78), screen-free A4 cutout wheel (Feature 80), and CRA intake in `SECURITY.md`.
- **Alphabet & Google Ecosystem Policies:**
  - **YouTube & YouTube Studio:** Multi-track dubbing `-12 dB` ducking (`+14 dB` SNR), `1280x720` (`<= 2 MiB`, `196x80` timestamp exclusion) thumbnail safety, *Made for Kids* COPPA guard, and *Altered/Synthetic Content* flag (`SynthNone`) (Feature 73).
  - **Blogger.com, Google AdSense & Google Ads:** Parameterized custom-domain (`https://example.com/`) responsive `clamp()` sans-serif HTML, inline `600x160` SVG stave (`0.000` CLS), `>=24px` TFAT spacing, **single APA 7 `Note.` `<figcaption>` (`0` duplicate `Reference:` lines)**, and Google Ads Destination/Misrepresentation policy pre-check (Feature 74).
  - **Gemini, NotebookLM & Antigravity:** Free-tier-first (`confirmPaid = false`, `free_or_offline_only`), zero-PII scrubbed, locally ground-truth-verified structured JSON-Schema rubric (`MTM_GEMINI_RUBRIC_V1`) (Feature 75).
  - **Google Play & Health/Medical Boundaries:** Explicit non-medical educational music-practice pacing disclaimers for young brass, woodwind, and bowed-string beginners (Feature 79).

---

## 3. Data Safety & Zero-PII Verification Summary

- **Data Collected:** None (`0` data types)
- **Data Shared:** None (`0` third parties)
- **Network / Mic / Bluetooth / Camera / Calendar Permissions:** None declared
- **Verified Android Release Binaries (`1.0.0` / `v33`):** `app-release.aab` (`11,084,248` B / `10.57 MiB`, SHA-256 `0be49b2bc843e2f4b0017057f071786c9aab4b6b0b8bfc9cea7718f5cad6453e`) and `app-release-unsigned.apk` (`4,278,298` B / `4.08 MiB`, SHA-256 `55a86b8140ebba76de5dfeba734c2b290adc269bf768102d4321df346833b605`) — `pii_hits=0`, `custom_so=[]`, `elf64_non16k=[]`.
- **Strict Auditor Gate (`audit_project.py --strict`):** Verified `0 error(s), 0 warning(s)` across all 5 targets (`github`, `android` repo, `ios` repo, `cws` Chromium `.zip` with authorized store-only contact flags, and `android` Release APK).
