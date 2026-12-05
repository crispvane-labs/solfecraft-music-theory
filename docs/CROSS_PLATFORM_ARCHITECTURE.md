# Solfecraft: Music Theory — Cross-Platform Architectural Plan

**Compliance & Baseline Verification Date:** 5 December 2026  
**Baseline Release Anchor:** Solfecraft: Music Theory (`1.0.0` / `v34`, `80 / 80` features, `org.solfecraft.musictheory`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, 100% offline, zero network SDKs, zero Google Play Services / GMS dependencies, single optional `POST_NOTIFICATIONS` permission).

---

## 1. Date-Stamped Compliance, Policy & Store Size Baselines (5 December 2026)

| Distribution Ecosystem | Verified Limits & Technical Mandates | Enforcement in Solfecraft: Music Theory |
| :--- | :--- | :--- |
| **Google Play Store (Android / Tablet / Fold / ChromeOS / Android XR)** | Base AAB compressed download cap **200 MB** (up to **4 GB** via Play Asset Delivery); **API 36 (Android 16)** mandatory; **16 KB ELF page size** alignment; personal-account 12+ tester / 14-day Closed Testing gate | Base `app-release.aab` stays ultra-lean (`< 12 MiB`), `targetSdk = 36`, zero native `.so` blobs in core release, zero GMS billing/analytics SDKs, offline in-app Privacy Policy dialog |
| **Chrome Web Store & Browser Stores (MV3)** | Max **2 GB** `.zip` package upload; comment-free `manifest.json`; `description <= 132` chars; PNG icons (`16`, `48`, `128`); Manifest V3 Service Worker; **zero remotely hosted code / zero `eval`**; minimal permissions | Minimal `"storage"` permission only, zero host permissions, `"incognito": "split"`, strict MV3 CSP, PNG icon generator strips all `tEXt`/EXIF chunks |
| **Apple Ecosystem (macOS, iOS, iPadOS, visionOS)** | macOS 14+, iOS 17+, visionOS 1+ Swift 6 / CryptoKit / CoreAudio / CoreMIDI; macOS universal ARM64 + x64 binaries; Safari Web Extension wrapper via Xcode `safari-web-extension-converter` | Portable Swift Package (`MusicTheoryMasterCore`) sharing bit-identical RFC-6962 `MTM_MERKLE_V1` + `MTM_SNIPPET_VAULT_V1` models and adaptive spatial/window layout descriptors |
| **Windows, Linux, SteamOS, FreeBSD & OpenBSD** | Windows x64 & Windows on ARM64 (WASAPI Shared/Exclusive, Windows MIDI Services); Linux x64 & Linux ARM64 / SteamOS (PipeWire/JACK, Flatpak XDG Portals, Wayland HiDPI, controller focus nav); FreeBSD (OSS) & OpenBSD (`sndio` + `pledge`/`unveil`) | Pure-Java 17 portable CLI/runtime engine (`desktop-posix-jvm`), Flatpak XDG Portal manifest, `.desktop` handheld entry, OS/Arch/Audio backend resolver, zero third-party native dependencies |
| **HarmonyOS (AOSP-Compat & HarmonyOS NEXT)** | Current HarmonyOS Android-compatible builds run clean GMS-free APKs; HarmonyOS NEXT (API 12+) drops AOSP for native ArkTS + OHOS `@ohos.security.cryptoFramework` + `OHAudio` | GMS-free APK runs natively on AOSP-compat HarmonyOS; `harmonyos-next/` defines `module.json5` (zero sensitive permissions) + ArkTS `UniversalSnippetVaultBridge.ets` |
| **Legal, Accessibility & Zero-PII** | Australian Privacy Act 1988 & APPs, Australian Consumer Law, GDPR/UK GDPR, COPPA/FERPA, CCPA/CPRA, WCAG 2.1/2.2 AA, strict zero-PII default across Android/Desktop/PWA/Swift repos and strict developer attribution scoping in Chromium WebExtension | Zero user tracking, zero microphone/Bluetooth scan permissions in core builds, zero local filesystem paths or personal data in portable code/exports, full E-Ink & high-contrast themes |

---

## 2. Clean Logic vs. Platform Boundary Audit

An automated audit of the existing Android production source tree confirms clear modular separation:

- **Pure Portable Kotlin (~127 files across `model/`, `audio/`, `midi/`, `data/`):** Harmony, counterpoint, world scales/maqam/raga, ear trainers, rhythm/micro-timing, Fourier/vocal formant synthesis math, bounded SMF-0 MIDI & XXE-safe MusicXML codecs, SHA-256 hash chains, GF(256) Shamir secret sharing, and RFC-6962 `MTM_MERKLE_V1` bundle verification require **zero `android.*` APIs**.
- **Isolated Android Platform Adapters (only 5 non-UI files import `android.*`):**
  1. `audio/CadenceSoundEngine.kt` (`android.media.AudioTrack`, `AudioManager`, `AudioFocusRequest`) -> abstracted via `PlatformAudioOutputPort`
  2. `data/ProgressRepository.kt` (`android.content.Context`, Jetpack `DataStore`) -> abstracted via `PlatformStoragePort`
  3. `midi/UsbMidiInputManager.kt` (`android.media.midi.MidiManager`) -> abstracted via `PlatformMidiInputPort`
  4. `data/PdfProgressReportWriter.kt` (`android.graphics.pdf.PdfDocument`) -> platform document adapter / PWA print PDF
  5. `data/PdfWorksheetWriter.kt` (`android.graphics.pdf.PdfDocument`) -> platform document adapter / PWA print PDF

---

## 3. Complete 19-Target Cross-Platform Compatibility Matrix

| # | Target Platform | Form Factor / CPU | UI Layer | Audio & MIDI Path | Packaging & Distribution | Clean Rollback Strategy |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Android (Phone / Tablet)** | ARM64-v8a, x86_64 | Jetpack Compose + adaptive `NavigationBar` (`< 600.dp`) / `NavigationRail` (`>= 600.dp`) | `AudioTrack` PCM + Android USB MIDI | Signed `.aab` / `.apk` (Google Play & Direct) | Revert commit / switch release channel track |
| 2 | **Android Foldables** | Hinge / Half-open / Unfolded | `configChanges` state continuity + `NavigationRail` at `>= 600.dp` | `AudioTrack` PCM (non-interrupting across fold) | Same unified Android `.aab`/`.apk` | Fall back to standard responsive pane |
| 3 | **Samsung DeX & Android Desktop Mode** | Free-form resizable desktop windows + mouse/keyboard | `resizeableActivity="true"` + `Alt+1..4` / `Esc` shortcuts + wide layout | System mixer stereo PCM + USB MIDI | Unified Android `.aab`/`.apk` | Windowed size class reverts cleanly |
| 4 | **Android E-Ink Tablets (Boox, Bigme)** | Monochrome EPD panels | `AppThemeMode.EInkPaper` pure `#000000`/`#FFFFFF` high-contrast theme | Low-latency PCM audio | Unified Android `.aab`/`.apk` | 1-tap theme switch back to Midnight/Light |
| 5 | **GMS-Free Android Forks (GrapheneOS, LineageOS, /e/OS)** | Hardened AOSP without Google Play Services | Full Compose UI; zero Play/Firebase dependencies | AOSP `AudioTrack` + USB-C MIDI | Standalone signed `.apk` / F-Droid-ready | Uninstall/downgrade standalone APK |
| 6 | **Amazon Fire Tablets (Fire OS)** | ARMv7/ARM64 Fire OS (no GMS) | Full Compose UI with touchscreen-optional & GMS-free guarantees | AOSP `AudioTrack` PCM | Standalone signed `.apk` / Amazon Appstore | Same GMS-free APK with zero Firebase calls |
| 7 | **ChromeOS** | x86_64 & ARM64 Chromebooks | Large-screen `NavigationRail` + keyboard `Alt+1..4` + `touchscreen required=false` | ChromeOS ARC audio + USB MIDI + PWA/WebExt | Play Store ARC APK + PWA + Chrome WebExtension | Toggle between ARC app & PWA |
| 8 | **GoogleBook (AluminiumOS)** | Large-screen Google laptop/desktop profile | Resizable desktop `NavigationRail` (`1040.dp` cap) + hardware keyboard nav + PWA | Low-latency PCM + USB/Web MIDI | Unified Android APK (`touchscreen=false`) + PWA | Revert manifest/layout without data loss |
| 9 | **Android XR (Headsets & Smart Glasses)** | Spatial windowed panels + gaze/controller focus | High-legibility Material3 surfaces, `NavigationRail`, `resizeableActivity="true"` | Binaural-ready stereo PCM | Standard Android APK in Spatial Panel + WebXR-safe PWA | Standard 2D panel fallback |
| 10 | **HarmonyOS (AOSP & HarmonyOS NEXT)** | Phone, Tablet, 2-in-1 (Kirin ARM64) | GMS-free APK (AOSP-compat) + ArkTS stage shell (`harmonyos-next/`) | AOSP `AudioTrack` / NEXT `OHAudio` | Signed `.apk` / `.hap` module manifest | Separate `harmonyos-next/` module directory |
| 11 | **macOS (Apple Silicon & Intel)** | ARM64 & x64 | SwiftUI/AppKit over `MusicTheoryMasterCore` + Desktop JVM CLI + Safari Ext | CoreAudio + CoreMIDI + IAC loopback | Signed `.dmg`/`.pkg` + SPM package | Delete `.app` bundle or SPM build dir |
| 12 | **iPadOS** | ARM64 Tablet (Stage Manager / Split View) | SwiftUI adaptive split view over `MusicTheoryMasterCore` | CoreAudio + CoreMIDI + AUv3 roadmap | iOS/iPadOS IPA via Xcode SPM target | Revert SPM target cleanly |
| 13 | **iOS** | ARM64 Phone | SwiftUI compact portrait shell + PWA Universal Snippet Vault | CoreAudio + CoreMIDI | iOS IPA / offline Home-Screen PWA | Remove PWA/IPA without local data lock-in |
| 14 | **Apple visionOS (Apple Vision Pro)** | Spatial glass window / volumetric ornament ready | Swift `MusicTheoryMasterCore` `#if os(visionOS)` spatial metrics + SwiftUI window | Spatial CoreAudio | Xcode visionOS target via `Package.swift` | Standard windowed 2D layout fallback |
| 15 | **Windows (x64 & Windows on ARM64)** | x86_64 & ARM64 PCs | Desktop JVM UI/CLI (`desktop-posix-jvm`) + Edge/Chrome MV3 Ext + PWA | WASAPI Shared/Exclusive + Windows MIDI Services + WebAudio | Portable `.jar`/jpackage + Edge Add-on `.zip` + PWA | Delete portable folder; zero registry bloat |
| 16 | **Linux (x64 & Linux ARM64)** | x86_64 & AArch64 desktops / ARM SBCs | Flatpak XDG Portals + Desktop JVM CLI + Firefox/Chromium MV3 Ext + PWA | PipeWire / WirePlumber / JACK / ALSA | Flatpak (`org.solfecraft.MusicTheory.flatpak.json`) + `.jar` | `flatpak uninstall` cleanly removes sandbox |
| 17 | **SteamOS / Linux Gaming Handhelds (Steam Deck, Bazzite)** | APU x86_64 Gaming Mode & Desktop Mode | Large D-pad/gamepad-friendly focus cards, `Escape`/`Alt` nav, high-contrast PWA & Flatpak | PipeWire audio routed in Gaming & Desktop modes | Flatpak + `steamos-handheld.desktop` | Remove Flatpak / `.desktop` entry |
| 18 | **FreeBSD & OpenBSD Desktops** | x86_64 & ARM64 UNIX workstations | Portable Java 17 JVM CLI/UI (`desktop-posix-jvm`) + offline Chromium/Firefox PWA | FreeBSD OSS (`/dev/dsp`) & OpenBSD `sndio` + `pledge`/`unveil` | Source/JAR + BSD audio backend selector | Remove extracted portable JAR directory |
| 19 | **Cross-Browser WebExtensions & Universal PWA** | Chrome, Edge, Brave, Arc, Firefox, Safari + Any Modern Browser | Zero-dep WebExtension MV3 (`webextension-mv3/`) + Offline PWA (`pwa-universal-snippet-vault/`) | Web Audio API polyphonic synth + optional Web MIDI API | Signed Store `.zip` / Safari converter / static PWA cache | Remove extension or unregister Service Worker |

---

## 4. Portable Data & Cryptographic Wire-Format Contracts

All platforms exchange data 100% offline using identical, bounded, zero-PII formats verified bit-for-bit by CI parity tests:

1. **`MTM_SNIPPET_VAULT_V1` (Universal Snippet Vault):**
   - Bounded (`<= 16` snippets, `<= 64 KB`), strict zero-PII gate (rejects emails, phone runs, OS filesystem paths, URLs, `..`, ASCII controls, Unicode bidi overrides, and `|` pipe delimiter characters in text fields).
   - Seals all snippets into an RFC-6962 SHA-256 Merkle root computed over `"${id}|${title}|${keySignature}|${romanProgression}|${midiNotesCsv}|${bpm}|${tag}"` (`leaf label = "${id}.snippet"`).
2. **`MTM_MERKLE_V1` (RFC-6962 Domain-Separated Integrity Tree):**
   - Leaf hash: `SHA-256(0x00 || utf8(label) || 0x00 || payloadBytes)`
   - Internal hash: `SHA-256(0x01 || leftHash32 || rightHash32)`
   - Verified in constant time (`MessageDigest.isEqual` / `crypto.timingSafeEqual` / bitwise XOR accumulator in JS & Swift).
3. **Musical Exchange Formats:**
   - **SMF Format 0 (`.mid`):** Bounded 4-byte VLQ delta times, US-ASCII sanitized track names.
   - **MusicXML 4.0 (`.musicxml`):** Strict zero-`DOCTYPE` / XXE refusal on import and XML escaping on export.
   - **Scala (`.scl`):** Text-escaped microtonal interval definitions without path or comment PII.
