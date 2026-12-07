# Solfecraft: Music Theory — `400`-Feature / `180 MB` Google Play Expansion Blueprint

**Baseline Milestone:** `v1.0.0-rc34-v63` (`304 / 304` offline features, `4.44 MB` Release APK / `11.80 MB` Release AAB)  
**Target Milestone:** `400 / 400` offline features (`+96` flagship features across Phases `39–50` / `v64–v75`)  
**Target User-Download Ceiling:** `<= 180.00 MB` (`20.00 MB` / `10%` engineering safety buffer below Google Play's `200.00 MB` base-module compressed download limit)

---

## 1. Google Play Store Size Constraints & Current Empirical Baseline

| Metric | Current (`v63`) | Hard Play Limit | Target Cap (`90%`) | Usable Budget |
| :--- | :---: | :---: | :---: | :---: |
| **User-Downloaded APK** (`app-release-unsigned.apk`) | `4.44 MB` (`4.24 MiB`) | `200.00 MB` | `180.00 MB` | `175.56 MB` |
| **Release AAB Upload** (`app-release.aab`) | `11.80 MB` (`11.25 MiB`)* | `200.00 MB` *(base download)* | `180.00 MB` *(base download)* | *`7.53 MB` is `proguard.map`, stripped by Play* |

- **Current APK Payload Breakdown (`4.36 MB` compressed):** `3.433 MB` DEX, `0.682 MB` resources, `0.139 MB` resource table, `0.060 MB` 16 KB-aligned native libs, `0.006 MB` assets.
- **Empirical Pure-Code Cost:** `~0.5–2.2 KB` compressed per pure-Kotlin/Compose feature (`~12–18 KB` per 8-feature phase). Closing the `175.56 MB` gap cleanly without UX bloat or Play spam/quality risk requires **asset-backed and on-device ML/audio/corpus features**, not tens of thousands of thin UI cards.
- **Mobile-Data Warning Avoidance:** Keeping base-module compressed download `<= 180 MB` avoids Google Play's `> 200 MB` mobile-data warning dialog and preserves 100% instant offline usability without requiring Play Asset Delivery network fetches.

---

## 2. Eight-Pillar Expansion Matrix (`+96` Features | `175.50 MB`)

| Pillar | Category | New Features | Budget (Compressed) | Phases | Compliance & Legal Basis |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **1** | **Studio-Grade Offline Multi-Sampled Acoustic Instruments** | `16` | `68.0 MB` | `39–40` | CC0 / PD / MIT samples encoded in royalty-free Opus or chunked SF2 (`< 45 MB`/file) |
| **2** | **Offline On-Device Neural Audio & Notation AI (LiteRT/ONNX)** | `12` | `36.0 MB` | `41–42` | Apache-2.0 / MIT quantized INT8/FP16 models; opt-in mic/camera strictly in RAM, `0` uploads, `0` PII |
| **3** | **Curated Public-Domain Interactive Score & Anthology Library** | `16` | `24.0 MB` | `43–44` | Verified pre-1929 Public Domain / CC0 MusicXML & MIDI corpora |
| **4** | **Acoustic Space Impulse Responses & Real-Timbre Ear-Training Stems** | `12` | `20.0 MB` | `45–46` | CC0 convolution IRs + Opus reference stems normalized to Safe-SPL (`-14 LUFS`, `-1 dBTP`) |
| **5** | **Offline Engraving Fonts (SMuFL), Braille, Global Scripts & Vector Charts** | `12` | `10.5 MB` | `47` | SIL OFL 1.1 music fonts (Bravura, Petaluma, Leland), UEB/BANA Braille tables, SVG charts |
| **6** | **Offline Multi-Language Music Dictionary, History & Exam Corpora** | `12` | `8.5 MB` | `48` | Compressed SQLite/JSON knowledge bases (20+ languages + IPA); trademark-neutral terminology |
| **7** | **Unified Studio Hub, Adaptive Practice, MIDI 2.0 & Accessibility UX** | `10` | `5.5 MB` | `49` | Searchable 400-feature Studio Hub (`StudioHubScreen`), WCAG 2.2 AA, TalkBack, E-Ink, MIDI 2.0 |
| **8** | **Offline Governance, Print/PDF Engine & Cross-Runtime Sync Bridge** | `6` | `3.0 MB` | `50` | In-app CC0/OFL/Apache-2.0 license viewer, Android PrintManager PDF export, 16 KB/zero-PII self-check |
| **Total** | **Phases `39–50` (`v64` → `v75`)** | **`+96`** | **`175.5 MB`** | `12` phases | **Projected APK: `179.94 MB` (`400` features) • `20.06 MB` safety headroom below `200 MB`** |

---

## 3. Repository, Security & Cross-Platform Guardrails

1. **GitHub Size Hygiene (`< 45 MB` Per-File Rule):** Never commit any single file `>= 50 MB` to Git (GitHub warns at `50 MB` and rejects at `100 MB`). Chunk instrument banks and models under `45 MB` each or fetch SHA-256-verified binary asset packs from GitHub Releases at Android build time.
2. **6-Runtime Parity Split:** Keep the 5 companion runtimes (Offline PWA, MV3 WebExtension, Apple Swift 6 SPM, Desktop POSIX JVM, HarmonyOS NEXT) sharing the deterministic lightweight logic core (`~0.1–0.2 MB`), while Android bundles the full `~175.5 MB` offline media/ML/corpus packs.
3. **Pre-Release Size & Compliance Gate:** Every phase from `v64` to `v75` must pass:
   - `bundletool get-size total` / APK compressed size check (`<= 180.00 MB` base module),
   - `verify_all_platforms.py` (`ALL_CROSS_PLATFORM_AUDITS_PASSED`),
   - `audit_project.py --strict` (`0` errors / `0` warnings across `github`, `android`, `ios`, `cws`, Release APK),
   - 16 KB ELF64 page-alignment verification (`elf64_non16k == []`),
   - Zero-PII verification across source, R8 `mapping.txt`, AAB, and APK (`pii_hits == 0`).
4. **Provenance Companion Document:** See `docs/ASSET_PROVENANCE_MANIFEST_400.md` for verified upstream CC0, Public Domain, MIT, Apache-2.0, and SIL OFL 1.1 sources and licensing rules.
