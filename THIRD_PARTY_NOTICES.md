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

---

Full license texts for Apache License 2.0 (`Apache-2.0`) and Eclipse Public License 1.0 (`EPL-1.0`) apply to the respective upstream components listed above.
