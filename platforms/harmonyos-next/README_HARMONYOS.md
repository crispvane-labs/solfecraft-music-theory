# HarmonyOS & HarmonyOS NEXT Compatibility Guide

1. **AOSP-Compatible HarmonyOS Devices:** Install the signed GMS-free `Solfecraft: Music Theory` APK directly. Zero Google Play Services / Firebase dependencies ensure offline execution without GMS prompts.
2. **HarmonyOS NEXT (ArkTS / API 12+):** Use `module.json5` (zero `requestPermissions`, `tablet` & `2in1` floating window support) paired with `UniversalSnippetVaultBridge.ets` wired to `@ohos.security.cryptoFramework` (`SHA256`) and `OHAudio` stereo PCM output.
3. **Wire Format Parity:** Consumes and produces identical `MTM_SNIPPET_VAULT_V1` JSON and RFC-6962 `MTM_MERKLE_V1` SHA-256 roots as Android, iOS, macOS, Windows, Linux, BSD, ChromeOS, WebExtension, and PWA targets.
