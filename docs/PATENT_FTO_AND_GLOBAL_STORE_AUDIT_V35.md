# Solfecraft: Music Theory (`1.0.0` / `v35`) — Australian & International Patent FTO & Global Store Policy Audit

**Audit Date:** 7 December 2026  
**Scope:** All `80 / 80` Features Across 10 Offline Studios & 6 Companion Runtimes  
**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)

> **Disclaimer:** This is a technical codebase and metadata compliance audit, not a formal legal opinion. For commercial flagship assurance, consult a registered Australian / international patent attorney.

---

## 1. Australian (*Patents Act 1990 (Cth)*) & International Patent FTO Screening

| Subsystem / Feature Area | Implemented Mechanism | Prior-Art / Standards Basis | Patent Encumbrance Finding |
| :--- | :--- | :--- | :--- |
| **Audio Synthesis & I/O** | Uncompressed PCM16 `.wav` (`SafeWavExporter`, `SafWavTimeStretchLooperEngine`) + procedural waveform synthesis | Uncompressed RIFF/WAVE PCM (1991); zero MP3, AAC, HE-AAC, Dolby, DTS, aptX, LDAC, or MQA codecs | **Clear (`0` patented codecs)** |
| **Time-Stretching & Pitch Detection** | Linear sample-index resampling (`SafWavTimeStretchLooperEngine`) + YIN CMNDF with parabolic interpolation (`MonophonicPitchYinEngine`) | de Cheveigné & Kawahara (*JASA* 2002, >24 yrs); zero proprietary polyphonic note-separation or patented phase-vocoder algorithms | **Clear (public-domain prior art)** |
| **Spectrum & Room Acoustics** | Radix-2 Cooley–Tukey `1024`-pt FFT with Hann window + Sabine `RT60 = 0.161 * V / A` | Cooley–Tukey (1965), Hann (1958), Sabine (1898) | **Clear (public-domain mathematics)** |
| **Spaced Repetition & Pedagogy** | SM-2 interval math (`SpacedRepetitionConfusionEngine`), Curwen hand-signs (1870) + standard rainbow spectrum colors + CVD shapes (`YoungBeginnerChimeCurwenEngine`) | Woźniak SM-2 (1987/1990); zero SuperMemo, Boomwhackers®, or Chroma-Notes® trademarks | **Clear** |
| **Public-Domain Songbook** | 3 bundled melodies: *Ah! vous dirai-je, maman* (`1761`), *Hot Cross Buns* (`1798`), *Ode to Joy* (`1824`, Beethoven d. `1827`) | Worldwide public domain under Australian Life+70, US pre-1931, and EU/UK Life+70 copyright law | **Clear (worldwide PD)** |
| **Cryptography & Wire Formats** | SHA-256, AES-GCM, RFC-6962 Merkle trees, Shamir `GF(256)` (1979), MIDI SMF-0 / MIDI 2.0 UMP, MusicXML 4.0, BANA 2015 Braille, Scala `.scl`, RFC 5545 `.ics`, W3C WebVTT, ABC | NIST FIPS 180-4 / 197, IETF RFC-6962, W3C Royalty-Free Community specs | **Clear (open royalty-free standards)** |

---

## 2. Remediations Applied in `v35`

1. **Removed Hardcoded Personal Domain from Shipped App Code & UI (`GoogleAdsDestinationBloggerSvgEngine.kt` & `GoogleAdsDestinationBloggerSvgCard.kt`):**
   - Parameterized `customDomainUrl: String = "https://example.com/"` and `publisherLabel: String = "Solfecraft Contributors"`, eliminating hardcoded `curatedtech.au` from shipped app binaries and Git-tracked Kotlin source while preserving `EXPECTED_PHASE10_PARITY` (`AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0`) bit-for-bit.
2. **Removed Third-Party Trademark Density from Store Listing Copy (`store-assets/google-play/GOOGLE_PLAY_LISTING_COPY.md`):**
   - Replaced third-party brand names in the store Full Description with clean descriptive phrasing to prevent automated Google Play, Samsung Galaxy Store, or Apple App Store Impersonation / Metadata rejections.

---

## 3. Global App Store & Browser Extension Store Compliance Matrix (7 December 2026)

| Store / Ecosystem | Key Policy & Technical Requirements | Solfecraft `1.0.0` / `v35` Status |
| :--- | :--- | :--- |
| **Google Play Store** | Android 16 (`API 36`), 16 KB ELF64 alignment, R8 shrinking, Data Safety (`0` data collected), Families Policy (zero ads, zero ungated external links), clean metadata, 12+ tester / 14-day Closed Testing | **Compliant** (`app-release.aab`, offline Privacy Policy dialog, clean listing copy) |
| **Samsung Galaxy Store** | Zero references to competing stores in Samsung listing copy, `resizeableActivity="true"` + DeX/Foldable posture support, IARC/Samsung age rating, hosted Privacy Policy URL | **Compliant** (manifest verified; use neutral copy without competing store names when submitting to Galaxy Seller Portal) |
| **Apple App Store (iOS/iPadOS/macOS/visionOS)** | Xcode 26 / iOS 26 SDK readiness, `PrivacyInfo.xcprivacy` (`NSPrivacyTracking = false`), Guideline 2.3.10 (no competing OS/store names in Apple UI or listing copy), no private APIs | **Compliant** (`PrivacyInfo.xcprivacy`, Swift 6 `2/2` XCTest, Safari Release `** BUILD SUCCEEDED **`) |
| **Chrome Web Store & Microsoft Edge Add-ons** | Manifest V3, `<= 132`-char summary (`102`), omitted deprecated `"author"`, zero remote executable code / `eval`, `"permissions": ["storage"]`, `"incognito": "split"`, Limited Use, 24-bit no-alpha screenshots | **Compliant** (`audit_project.py --target cws --strict` = `0` errors / `0` warnings) |
| **Firefox Add-ons (AMO)** | MV3 + `browser_specific_settings.gecko`, `.zip < 200 MiB`, per-JS `< 5 MiB`, zero obfuscation or remote code | **Compliant** (`21,259` B `.zip`) |
| **Amazon Appstore / Huawei AppGallery / F-Droid** | GMS-free standalone APK (`0` Google Play Services / Firebase dependencies), `touchscreen required=false` for Fire OS, zero permissions on HarmonyOS NEXT (`module.json5`) | **Compliant** (`app-release-unsigned.apk` + `platforms/harmonyos-next/`) |
| **Alphabet Ecosystem (Google, Antigravity, Gemini, AdSense, Blogger, Google Ads, YouTube, YouTube Studio)** | Free-tier-first zero-PII AI boundaries, no YouTube downloading/scraping/ad circumvention, synthetic-content disclosure guards, zero AdSense/Google Ads interference, Blogger `clamp()` + single APA 7 `Note.`, non-affiliation disclaimers | **Compliant** |
