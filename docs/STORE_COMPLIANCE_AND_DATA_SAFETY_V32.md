# Solfecraft: Music Theory (`1.0.0` / `v32`) — Store Compliance, Legal & Data Safety Gate

**Compliance Baseline Date:** 5 December 2026  
**Supersedes / Extends:** `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V31.md` & `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md`  
**Default Zero-PII Android Application ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*

---

## 1. Platform Technical Baselines (Verified 5 December 2026)

| Platform / Store | Requirement Baseline | Solfecraft `1.0.0` / `v32` Status |
| --- | --- | --- |
| **Google Play (Android 16)** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, R8 shrinking, 16 KB ELF64 page size, AAB <= 200 MB base cap | Compliant (`isMinifyEnabled = true`, `isShrinkResources = true`, pure Kotlin audio/DSP, `custom_so=[]`, `elf64_non16k=[]`) |
| **Apple App Store / macOS** | `PrivacyInfo.xcprivacy` required keys (`NSPrivacyTracking`, `NSPrivacyAccessedAPITypes`), zero tracking | Compliant (`platforms/apple-swift-shell/PrivacyInfo.xcprivacy` validated) |
| **Chrome Web Store & Firefox AMO** | Manifest V3, <=132-char summary, zero remote code/eval, `<= 2 GB` CWS / `<= 200 MiB` AMO, CWS Limited Use | Compliant (`102`-char summary, `~20 KB` `.zip`, `"permissions": ["storage"]`, `"incognito": "split"`, Firefox gecko UUID `{7e8c9b4a-5610-4f32-9b81-720100720032}`) |
| **GitHub Repository & Supply Chain** | Zero PII/secrets in tracked files & commit history, governance docs, CycloneDX/SPDX SBOM | Compliant (neutral `Solfecraft Contributors <contributors@users.noreply.github.com>`, pre-commit hook, `sbom.cdx.json`) |

---

## 2. Australian, International Legal & Alphabet Ecosystem Compliance Matrix

- **Australian Privacy Act 1988 (Cth) & 10 December 2026 APP 1.7–1.9 ADM Disclosures:** Zero personal data collected or processed in automated decisions; documented explicitly in root `PRIVACY.md`.
- **Australian Consumer Law (*Competition and Consumer Act 2010 (Cth)*):** Non-excludable statutory guarantees explicitly preserved in `PRIVACY.md`, `TRADEMARK_NOTICE.md`, and store listing copy.
- **International Law (GDPR, UK GDPR, EU DSA, EU AI Act Art. 50, EU CRA Art. 14, EAA / WCAG 2.2 AA, CCPA/CPRA, COPPA, Texas/California OS Age-Signal APIs):** Zero telemetry, deterministic offline music engines (no cloud AI), WCAG 2.2 AA switch-access (`250ms` debounce, `>=48dp` targets), seated Dalcroze inclusivity, and CRA 24h/72h vulnerability handling documented in `SECURITY.md`.
- **Alphabet & Google Ecosystem Policies:**
  - **YouTube & YouTube Kids:** `1080x1920` (`864x1040` safe box, `<=180s`) Shorts safe-zone guard blocking off-platform CTAs/PII, plus W3C WebVTT captions & `-14.0 LUFS` cue-sheets.
  - **Blogger.com & Google AdSense:** `0.000` CLS aspect-ratio wrappers, `>=24px` TFAT ad clearance, family-safe JSON-LD, and strict single APA 7 `Note.` `<figcaption>` (zero duplicate `Reference:` lines).
  - **Google Play & Google Ads:** Zero ad SDKs, zero behavioral profiling, zero deceptive claims, accurate non-affiliation disclaimers.

---

## 3. Data Safety & Zero-PII Verification Summary

- **Data Collected:** None (`0` data types)
- **Data Shared:** None (`0` third parties)
- **Network / Mic / Bluetooth / Camera / Calendar Permissions:** None declared
- **Verified Android Release Binaries (`1.0.0`):** `app-release.aab` (`11,002,252` B / `10.49 MiB`, SHA-256 `eb6d88ab414f838c46d1421ccb21ff9c8b4abffc8efb84907a78da26c1ee3921`) and `app-release-unsigned.apk` (`4,245,530` B / `4.05 MiB`, SHA-256 `9308df19180424188fd9ffccdeaf8e371dea5c8167cbcaaeb5f0595570287869`) — both verified `pii_hits=0`, `custom_so=[]`, `elf64_non16k=[]`.
- **Strict Auditor Gate (`audit_project.py --strict`):** Verified `0 error(s), 0 warning(s)` across GitHub, Android, iOS, CWS Chromium `.zip` (with authorized store-only attribution), and Android Release APK in Step 8.
