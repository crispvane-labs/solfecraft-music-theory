# Privacy Policy — Solfecraft: Music Theory

**Effective Date:** 5 December 2026  
**Canonical Root Policy:** See also `PRIVACY.md`  
**Applies To:** Solfecraft: Music Theory (`1.0.0` / `v34`) across Android (`org.solfecraft.musictheory`), Offline Progressive Web App (PWA), Apple Swift Companion (`PrivacyInfo.xcprivacy`), Desktop POSIX JVM / Flatpak (`org.solfecraft.MusicTheory`), and HarmonyOS NEXT companion targets. *(For the separate browser toolbar WebExtension, see `platforms/webextension-mv3/docs/PRIVACY.md`.)*

---

## 1. Zero Personal Data Collection

Solfecraft: Music Theory operates **100% locally on your device** and does **not** collect, transmit, sell, rent, profile, or share any personal identifying information (PII) or usage analytics.

- **No Network Access:** The Android app declares zero `INTERNET` or `ACCESS_NETWORK_STATE` permissions and bundles zero advertising, analytics, telemetry, crash-reporting, or Google Play Services (GMS) SDKs.
- **No Accounts:** No sign-up, login, email address, phone number, or cloud account is requested or stored.
- **No Background Tracking:** Zero location, contacts, camera, Bluetooth scanning, or microphone (`RECORD_AUDIO`) permissions are declared.

---

## 2. Permissions & Local On-Device Storage

- **Optional Notifications (`android.permission.POST_NOTIFICATIONS` on Android 13+):** Used solely if you choose to enable local offline practice reminders. The app works completely if denied.
- **Local Preferences & Practice Progress:** Settings, spaced-repetition intervals, and study progress are stored strictly on-device inside Android Jetpack DataStore (or local browser storage in the Offline PWA).
- **User-Initiated Storage Access Framework (SAF) Files:** Importing or exporting local `.wav` practice loops, `.json` Merkle snippet vaults (`MTM_SNIPPET_VAULT_V1`), `.txt` custom lesson packs (`MTM_LESSON_V1`), `.mid`, `.musicxml`, `.scl`, `.brf`, or anonymous classroom `.csv` files occurs strictly in memory or to the file location you explicitly pick via the system file picker. Local PII sanitization filters block emails, filesystem paths, and URLs from vault and classroom exports.

---

## 3. Data Deletion & User Control

Because no server, cloud database, or user account exists, **you hold 100% control over all local data at all times**:
- Clear local practice state at any time via Android **Settings -> Apps -> Solfecraft: Music Theory -> Storage -> Clear storage**, or by uninstalling the app.
- For the Offline PWA, clear site data via your browser's Site Settings.

---

## 4. Children's Privacy & Educational Use

Solfecraft: Music Theory is safe for learners of all ages, classrooms, and music schools. It collects zero personal information from children or students, displays zero behavioral ads or ungated external links, and uses anonymous alphanumeric codes (`ANON_CODE`) for offline classroom grading exports, supporting compliance with **COPPA**, **FERPA**, Google Play Families Policy, and school data-minimization policies.

---

## 5. Local & International Legal Alignment

This zero-PII offline design aligns with:
- **Australia:** *Privacy Act 1988 (Cth)* & Australian Privacy Principles (APPs, including **10 December 2026 APP 1.7–1.9 Automated Decision-Making transparency** — zero personal data is used in automated decisions), statutory privacy tort compliance, and the *Australian Consumer Law (Competition and Consumer Act 2010)* (nothing in this policy excludes non-excludable statutory consumer guarantees).
- **International:** EU **GDPR**, UK GDPR, EU **Digital Services Act (DSA)**, **EU AI Act Art. 50** (deterministic offline algorithms only), **EU Cyber Resilience Act (CRA) Art. 14** (`SECURITY.md` intake), California **CCPA/CPRA**, **COPPA**, Texas SB 2420 / California AB 1043 OS age-signal readiness, Chrome Web Store **Limited Use**, and Singapore **PDPA**.

---

## 6. Privacy Inquiries

For platform store submissions (such as Google Play Console), official developer privacy contact details are maintained directly in the verified store developer profile (`<Play Console Verified Developer Contact>`).

## Official Website & Legal Documentation

- **Official Website:** [https://www.crispvanelabs.com/](https://www.crispvanelabs.com/)
- **Privacy Policy:** [https://www.crispvanelabs.com/solfecraft-privacy](https://www.crispvanelabs.com/solfecraft-privacy)
- **Terms of Service:** [https://www.crispvanelabs.com/solfecraft-terms](https://www.crispvanelabs.com/solfecraft-terms)
