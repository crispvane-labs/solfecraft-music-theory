# Third-Party Open-Source Software Notices

**Solfecraft: Music Theory (`1.0.0` / `v34`)**  
**Baseline Date:** 5 December 2026  
**SBOM & Lockfile References:** [sbom.cdx.json](./sbom.cdx.json) • [app/gradle.lockfile](./app/gradle.lockfile)

All third-party libraries used by Solfecraft are bundled strictly at build time with zero third-party telemetry, analytics, or advertising SDKs.

---

## 1. Android / Kotlin Runtime Dependencies (`gradle/libs.versions.toml`)

| Component | Version | License |
| --- | --- | --- |
| Kotlin Standard Library & Compose Compiler (`org.jetbrains.kotlin`) | `2.2.21` | Apache License 2.0 |
| AndroidX Core KTX (`androidx.core:core-ktx`) | `1.17.0` | Apache License 2.0 |
| AndroidX Lifecycle Runtime & ViewModel Compose (`androidx.lifecycle`) | `2.9.4` | Apache License 2.0 |
| AndroidX Activity Compose (`androidx.activity:activity-compose`) | `1.12.1` | Apache License 2.0 |
| Jetpack Compose BOM (`androidx.compose:compose-bom`, UI, Graphics, Material 3, Icons Extended) | `2025.12.01` | Apache License 2.0 |
| AndroidX Navigation Compose (`androidx.navigation:navigation-compose`) | `2.9.7` | Apache License 2.0 |
| AndroidX DataStore Preferences (`androidx.datastore:datastore-preferences`) | `1.1.7` | Apache License 2.0 |
| AndroidX WorkManager (`androidx.work:work-runtime-ktx`) | `2.12.0` | Apache License 2.0 |

## 2. Test-Only Dependencies (Excluded from Release Artifacts)

| Component | Version | License |
| --- | --- | --- |
| JUnit 4 (`junit:junit`) | `4.13.2` | Eclipse Public License 1.0 |
| AndroidX Test Ext JUnit (`androidx.test.ext:junit`) | `1.2.1` | Apache License 2.0 |
| AndroidX Espresso Core (`androidx.test.espresso:espresso-core`) | `3.7.0` | Apache License 2.0 |
| AndroidX Test Runner & Rules (`androidx.test:runner`, `androidx.test:rules`) | `1.7.0` | Apache License 2.0 |

## 3. Cross-Platform Companion Dependencies

- **Offline PWA (`platforms/pwa-universal-snippet-vault/`):** Zero external npm/CDN runtime dependencies (standard Web Platform APIs only: Service Worker, Web Audio API, Web Crypto API).
- **MV3 WebExtensions (`platforms/webextension-mv3/`):** Zero external runtime dependencies (standard Manifest V3 / WebExtensions APIs + Node built-in `node:test` for dev tests).
- **Apple Swift 6 Core (`platforms/apple-swift-shell/`):** Zero third-party Swift packages (Apple `Foundation` and `CryptoKit` system frameworks only).
- **Desktop POSIX JVM (`platforms/desktop-posix-jvm/`):** Zero third-party JAR dependencies (Java 17+ standard library only).
- **HarmonyOS NEXT (`platforms/harmonyos-next/`):** Zero third-party ArkTS dependencies.

## 4. Bundled Open-License Music Engraving Fonts (`app/src/main/assets/fonts/`)

| Component | Upstream Source | License | SHA-256 Digest |
| --- | --- | --- | --- |
| **Bravura (`Bravura.otf`)** — SMuFL Reference Music Font | Steinberg Media Technologies GmbH (`steinbergmedia/bravura`) | SIL Open Font License 1.1 (`OFL-1.1`) | `cdf0f893ee1fdb64b7f6713d71ee0dcfc349c0ac01429a8e451b01a9e79f5f3b` |
| **Bravura Text (`BravuraText.otf`)** — SMuFL Text Music Font | Steinberg Media Technologies GmbH (`steinbergmedia/bravura`) | SIL Open Font License 1.1 (`OFL-1.1`) | `e515b9534ee4acce6d64e086b26c872d67507b85586af18b4f77402b695bf6bf` |

Full `SIL OFL 1.1` license text is bundled alongside the fonts in `app/src/main/assets/fonts/BRAVURA_OFL_LICENSE.txt` (`sha256: bdca252186865f3b2c0e76da4a4e335c14ba1d37f80194fca254ddfa88e84fbf`).

## 5. Bundled Open-License Offline Neural Models (`app/src/main/assets/models/`)

| Component | Upstream Source | License | SHA-256 Digest |
| --- | --- | --- | --- |
| **Spotify Basic Pitch (`basic_pitch_nmp.tflite`)** — Polyphonic Audio-to-MIDI LiteRT/TFLite Model (`204,448 B`) | Spotify AB (`spotify/basic-pitch`) | Apache License 2.0 (`Apache-2.0`) | `3db297d54af8e01c6e5618245c956b1d71b6a2b978cb2dedb527173186552676` |

Full `Apache-2.0` license text is bundled alongside the model in `app/src/main/assets/models/BASIC_PITCH_APACHE2_LICENSE.txt` (`sha256: 929c910bae2152fa87199a5d0660e09263419b7eee6d4b301d05ee2aaf211c37`).

## 6. Bundled Public-Domain Acoustic Instrument Samples (`app/src/main/assets/samples/`)

| Component | Upstream Source | License | SHA-256 Digest |
| --- | --- | --- | --- |
| **VSCO 2 Community Edition Upright Piano Subset (`3` WAV files, `2.01 MB`, `vsco2_manifest.json`)** | Versilian Studios / `sgossner/VSCO-2-CE` | CC0 1.0 Universal (`CC0-1.0`) | `d1a7ae5f79d528be7763c8effb0a919c58c202ebd56fd2b4ded5331b914aa701` |

Full `CC0-1.0` dedication text is bundled alongside the samples in `app/src/main/assets/samples/VSCO2_CC0_LICENSE.txt` (`sha256: 36ffd9dc085d529a7e60e1276d73ae5a030b020313e6c5408593a6ae2af39673`).

---

Full license texts for Apache License 2.0 (`Apache-2.0`), Eclipse Public License 1.0 (`EPL-1.0`), and SIL Open Font License 1.1 (`OFL-1.1`) apply to the respective upstream components listed above.
