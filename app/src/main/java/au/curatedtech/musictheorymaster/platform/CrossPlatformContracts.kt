package au.curatedtech.musictheorymaster.platform

import au.curatedtech.musictheorymaster.data.BundleLeafItem
import au.curatedtech.musictheorymaster.data.BundleMerkleVerifierEngine
import au.curatedtech.musictheorymaster.data.MerkleBuildResult
import java.security.MessageDigest
import java.util.Locale

interface PlatformAudioOutputPort {
    val backendName: String
    val sampleRateHz: Int
    fun playFrequencies(frequenciesHz: List<Double>, sustain: Boolean)
    fun stopAll()
}

interface PlatformStoragePort {
    val storageKind: String
    suspend fun readUtf8(key: String): String?
    suspend fun writeUtf8(key: String, value: String): Result<Unit>
}

interface PlatformMidiInputPort {
    val driverName: String
    val connectedDeviceName: String?
    fun refreshDevices()
}

enum class CrossPlatformTargetId {
    MacOsDesktop,
    IPadOsTablet,
    IOsPhone,
    AppleVisionOs,
    AndroidPhoneFoldable,
    SamsungDeXDesktop,
    AndroidEInkTablets,
    GmsFreeAndFireOs,
    ChromeOs,
    GoogleBookAluminiumOs,
    AndroidXrSpatial,
    HarmonyOsNext,
    WindowsX64,
    Arm64Desktops,
    LinuxX64Desktop,
    SteamOsHandhelds,
    BsdDesktops,
    UniversalPwa,
    CrossBrowserWebExt,
}

data class CrossPlatformTargetSpec(
    val id: CrossPlatformTargetId,
    val displayName: String,
    val family: String,
    val cpuArches: String,
    val audioBackend: String,
    val midiBackend: String,
    val packagingFormat: String,
    val offlineSupport: Boolean = true,
    val gmsFree: Boolean = true,
)

object CrossPlatformTargetCatalog {
    val targets: List<CrossPlatformTargetSpec> = listOf(
        CrossPlatformTargetSpec(CrossPlatformTargetId.MacOsDesktop, "macOS (Apple Silicon & Intel)", "Apple", "ARM64, x86_64", "CoreAudio", "CoreMIDI / IAC", "SPM / .app / Safari Ext"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.IPadOsTablet, "iPadOS (Tablet & Stage Manager)", "Apple", "ARM64", "CoreAudio", "CoreMIDI / USB-C", "SPM / iPadOS IPA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.IOsPhone, "iOS (iPhone)", "Apple", "ARM64", "CoreAudio", "CoreMIDI", "SPM / iOS IPA + PWA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.AppleVisionOs, "Apple visionOS (Vision Pro)", "Apple", "ARM64", "Spatial CoreAudio", "CoreMIDI / Eye-Hand", "SPM Spatial Window"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.AndroidPhoneFoldable, "Android Phones & Foldables", "Android/XR", "ARM64-v8a, x86_64", "AudioTrack PCM", "Android USB MIDI", "AAB / APK (Zero GMS)"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.SamsungDeXDesktop, "Samsung DeX & Android Desktop", "Android/XR", "ARM64-v8a, x86_64", "System Mixer PCM", "USB MIDI + Alt+1..4", "Resizable Window APK"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.AndroidEInkTablets, "Android E-Ink (Boox / Bigme)", "Android/XR", "ARM64-v8a", "AudioTrack PCM", "EInkPaper + USB MIDI", "Zero-GMS APK"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.GmsFreeAndFireOs, "GrapheneOS / LineageOS / /e/OS / Fire OS", "Android/XR", "ARM64-v8a, ARMv7", "AOSP AudioTrack", "AOSP USB MIDI", "Standalone Signed APK"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.ChromeOs, "ChromeOS Laptops & Tablets", "Android/XR", "x86_64, ARM64", "ARC Audio / WebAudio", "USB MIDI / Web MIDI", "Play ARC + PWA + MV3 Ext"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.GoogleBookAluminiumOs, "GoogleBook (AluminiumOS)", "Android/XR", "x86_64, ARM64", "Low-Latency PCM", "Keyboard / Web MIDI", "Resizable APK + PWA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.AndroidXrSpatial, "Android XR (Headsets & Glasses)", "Android/XR", "ARM64-v8a", "Spatial Stereo PCM", "Gaze/Hand/Keyboard", "Spatial Window APK"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.HarmonyOsNext, "HarmonyOS & HarmonyOS NEXT", "HarmonyOS", "ARM64", "AudioTrack / OHAudio", "OHOS / Stage Bridge", "GMS-Free APK + .ets Bridge"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.WindowsX64, "Windows x64 Desktop", "Desktop/BSD", "x86_64", "WASAPI Shared/Excl", "Windows MIDI Services", "JVM CLI/JAR + Edge MV3 + PWA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.Arm64Desktops, "ARM64 Desktops (Win ARM64 / Linux ARM64)", "Desktop/BSD", "AArch64 / ARM64", "Native ARM64 WASAPI/PipeWire", "Multi-Client / ALSA", "Portable JVM + PWA + MV3 Ext"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.LinuxX64Desktop, "Linux x64 Desktop (Wayland / Flatpak)", "Desktop/BSD", "x86_64", "PipeWire / WirePlumber / JACK", "PipeWire / ALSA MIDI", "Flatpak XDG Portal + JAR"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.SteamOsHandhelds, "SteamOS Handhelds (Steam Deck / Bazzite)", "Desktop/BSD", "x86_64", "PipeWire", "Gamepad/Key + USB MIDI", "Flatpak + Handheld .desktop"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.BsdDesktops, "FreeBSD & OpenBSD Desktops", "Desktop/BSD", "x86_64, ARM64", "FreeBSD OSS / OpenBSD sndio", "UMIDI / sndio MIDI", "Portable OpenJDK JAR + PWA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.UniversalPwa, "Web App / PWA (Universal Snippet Vault)", "Web/Ext", "Browser-Agnostic", "Web Audio API", "Optional Web MIDI", "Offline Service Worker PWA"),
        CrossPlatformTargetSpec(CrossPlatformTargetId.CrossBrowserWebExt, "WebExtensions MV3 (Chrome/Edge/Brave/Arc/Firefox/Safari)", "Web/Ext", "Desktop Browsers", "Web Audio API", "Zero Host Perms", "Audited MV3 .zip + Safari"),
    )

    val families: List<String> = listOf("All 19", "Apple", "Android/XR", "Desktop/BSD", "HarmonyOS", "Web/Ext")
}

enum class AndroidFormFactorClass(val label: String) {
    CompactPhone("Compact Phone (Bottom Nav)"),
    FoldableOrTablet("Foldable / Tablet (NavigationRail)"),
    DesktopOrDeX("Samsung DeX / Desktop Window"),
    ChromeOsOrAluminiumOs("ChromeOS / GoogleBook Desktop"),
    AndroidXrSpatial("Android XR Spatial Panel"),
    EInkMonochrome("E-Ink Monochrome Tablet"),
}

data class RuntimePlatformDiagnostics(
    val formFactor: AndroidFormFactorClass,
    val gmsFreeVerified: Boolean,
    val touchscreenOptional: Boolean,
    val hardwareKeyboardSupported: Boolean,
    val activeThemeMode: String,
    val summary: String,
)

data class TheorySnippet(
    val id: String,
    val title: String,
    val keySignature: String,
    val romanProgression: String,
    val midiNotes: List<Int>,
    val bpm: Int,
    val tag: String,
)

data class UniversalSnippetVault(
    val formatVersion: String,
    val targetCompatibility: String,
    val merkleRootHex: String,
    val snippets: List<TheorySnippet>,
)

object UniversalSnippetVaultCodec {
    const val FORMAT_VERSION = "MTM_SNIPPET_VAULT_V1"
    const val TARGET_COMPATIBILITY = "macOS,iPadOS,iOS,visionOS,Android,Foldables,DeX,EInk,GrapheneOS,FireOS,ChromeOS,AluminiumOS,AndroidXR,HarmonyOS,Windows-x64-ARM64,Linux-x64-ARM64,SteamOS,FreeBSD,OpenBSD,PWA,WebExtensions-MV3"
    const val MAX_SNIPPETS = BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS
    const val MAX_VAULT_BYTES = 65_536
    const val MAX_FIELD_CHARS = 80
    const val MAX_MIDI_NOTES = 24

    private val idRegex = Regex("^[a-z0-9_\\-]{2,40}$")
    private val safeTextControlOrBidiRegex = Regex("[\\u0000-\\u001F\\u007F\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069]")
    private val piiRegex = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|/var/|/tmp/|[A-Za-z]:\\\\|https?://|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE,
    )

    fun defaultStarterSnippets(): List<TheorySnippet> = listOf(
        TheorySnippet(
            id = "ii_v_i_jazz",
            title = "Jazz ii-V-I Turnaround",
            keySignature = "C Major",
            romanProgression = "ii7 - V7 - Imaj7",
            midiNotes = listOf(62, 65, 69, 72, 67, 71, 74, 77, 60, 64, 67, 71),
            bpm = 112,
            tag = "jazz",
        ),
        TheorySnippet(
            id = "andalusian_cadence",
            title = "Andalusian Phrygian Descent",
            keySignature = "A Minor",
            romanProgression = "i - bVII - bVI - V7",
            midiNotes = listOf(57, 60, 64, 55, 59, 62, 53, 57, 60, 52, 56, 59, 62),
            bpm = 96,
            tag = "modal",
        ),
        TheorySnippet(
            id = "modal_dorian_vamp",
            title = "So What Dorian Vamp",
            keySignature = "D Dorian",
            romanProgression = "i11 - bVII11 - i11",
            midiNotes = listOf(50, 55, 60, 65, 69, 48, 53, 58, 63, 67, 50, 55, 60, 65, 69),
            bpm = 108,
            tag = "quartal",
        ),
    )

    fun canonicalPayloadString(snippet: TheorySnippet): String {
        val cleanNotes = snippet.midiNotes.take(MAX_MIDI_NOTES).map { it.coerceIn(21, 108) }
        val safeBpm = snippet.bpm.coerceIn(30, 240)
        return "${snippet.id}|${snippet.title}|${snippet.keySignature}|${snippet.romanProgression}|${cleanNotes.joinToString(",")}|$safeBpm|${snippet.tag}"
    }

    private fun validateSnippet(snippet: TheorySnippet): Result<TheorySnippet> {
        val id = snippet.id.trim()
        if (!idRegex.matches(id)) {
            return Result.failure(IllegalArgumentException("Snippet id '$id' must be 2..40 lowercase ASCII chars [a-z0-9_-]."))
        }
        val fields = listOf(snippet.title.trim(), snippet.keySignature.trim(), snippet.romanProgression.trim(), snippet.tag.trim())
        fields.forEach { f ->
            if (f.isEmpty() || f.length > MAX_FIELD_CHARS) {
                return Result.failure(IllegalArgumentException("Snippet text field must be 1..$MAX_FIELD_CHARS chars."))
            }
            if (f.contains('|') || safeTextControlOrBidiRegex.containsMatchIn(f) || piiRegex.containsMatchIn(f)) {
                return Result.failure(IllegalArgumentException("Blocked disallowed control, delimiter, path, URL, or PII text in snippet '$id'."))
            }
        }
        if (snippet.midiNotes.isEmpty() || snippet.midiNotes.size > MAX_MIDI_NOTES) {
            return Result.failure(IllegalArgumentException("Snippet '$id' must contain 1..$MAX_MIDI_NOTES MIDI notes."))
        }
        if (snippet.midiNotes.any { it !in 21..108 }) {
            return Result.failure(IllegalArgumentException("Snippet '$id' contains out-of-range MIDI pitch (must be 21..108)."))
        }
        if (snippet.bpm !in 30..240) {
            return Result.failure(IllegalArgumentException("Snippet '$id' BPM must be between 30 and 240."))
        }
        return Result.success(
            TheorySnippet(
                id = id,
                title = fields[0],
                keySignature = fields[1],
                romanProgression = fields[2],
                midiNotes = snippet.midiNotes.toList(),
                bpm = snippet.bpm,
                tag = fields[3],
            ),
        )
    }

    fun computeMerkleRootHex(snippets: List<TheorySnippet>): Result<String> {
        if (snippets.isEmpty() || snippets.size > MAX_SNIPPETS) {
            return Result.failure(IllegalArgumentException("Vault must contain 1..$MAX_SNIPPETS snippets."))
        }
        val validated = mutableListOf<TheorySnippet>()
        val seenIds = HashSet<String>()
        for (s in snippets) {
            val clean = validateSnippet(s).getOrElse { return Result.failure(it) }
            if (!seenIds.add(clean.id)) {
                return Result.failure(IllegalArgumentException("Duplicate snippet id '${clean.id}'."))
            }
            validated.add(clean)
        }
        // Group into <= 16 batches matching MTM_MERKLE_V1 cap if needed, or direct leaves when <= 16
        val leaves = validated.map { s ->
            BundleLeafItem(
                label = "${s.id}.snippet",
                payloadBytes = canonicalPayloadString(s).toByteArray(Charsets.UTF_8),
            )
        }
        return when (val built = BundleMerkleVerifierEngine.buildManifest(leaves)) {
            is MerkleBuildResult.Success -> Result.success(built.manifest.rootHashHex)
            is MerkleBuildResult.Failure -> Result.failure(IllegalArgumentException(built.reason))
        }
    }

    fun encodeVault(snippets: List<TheorySnippet>): Result<String> {
        // Guard MTM_MERKLE_V1 16-leaf default tree bound cleanly; enforce <= MAX_BUNDLE_ITEMS
        if (snippets.isEmpty() || snippets.size > BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS) {
            return Result.failure(IllegalArgumentException("Universal Vault supports 1..${BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS} Merkle-verified snippets."))
        }
        val validated = snippets.map { validateSnippet(it).getOrElse { err -> return Result.failure(err) } }
        val rootHex = computeMerkleRootHex(validated).getOrElse { return Result.failure(it) }

        val json = buildString(1024) {
            append("{\n")
            append("  \"formatVersion\": \"").append(FORMAT_VERSION).append("\",\n")
            append("  \"targetCompatibility\": \"").append(escapeJson(TARGET_COMPATIBILITY)).append("\",\n")
            append("  \"merkleRootHex\": \"").append(rootHex).append("\",\n")
            append("  \"snippets\": [\n")
            validated.forEachIndexed { idx, s ->
                append("    {\n")
                append("      \"id\": \"").append(escapeJson(s.id)).append("\",\n")
                append("      \"title\": \"").append(escapeJson(s.title)).append("\",\n")
                append("      \"keySignature\": \"").append(escapeJson(s.keySignature)).append("\",\n")
                append("      \"romanProgression\": \"").append(escapeJson(s.romanProgression)).append("\",\n")
                append("      \"midiNotes\": [").append(s.midiNotes.joinToString(", ")).append("],\n")
                append("      \"bpm\": ").append(s.bpm).append(",\n")
                append("      \"tag\": \"").append(escapeJson(s.tag)).append("\"\n")
                append("    }")
                if (idx < validated.lastIndex) append(",")
                append("\n")
            }
            append("  ]\n")
            append("}\n")
        }
        val utf8 = json.toByteArray(Charsets.UTF_8)
        if (utf8.size > MAX_VAULT_BYTES) {
            return Result.failure(IllegalArgumentException("Vault JSON exceeds $MAX_VAULT_BYTES bytes limit."))
        }
        return Result.success(json)
    }

    fun decodeAndVerifyVault(json: String): Result<UniversalSnippetVault> {
        val rawBytes = json.toByteArray(Charsets.UTF_8)
        if (rawBytes.isEmpty() || rawBytes.size > MAX_VAULT_BYTES) {
            return Result.failure(IllegalArgumentException("Vault JSON missing or exceeds $MAX_VAULT_BYTES bytes limit."))
        }
        if (piiRegex.containsMatchIn(json)) {
            return Result.failure(IllegalArgumentException("Blocked disallowed path, URL, email, or phone PII in imported vault."))
        }

        val formatVersion = extractJsonString(json, "formatVersion")
        if (formatVersion != FORMAT_VERSION) {
            return Result.failure(IllegalArgumentException("Unsupported vault format '$formatVersion'. Expected $FORMAT_VERSION."))
        }
        val targetCompatibility = extractJsonString(json, "targetCompatibility") ?: TARGET_COMPATIBILITY
        val declaredRootHex = extractJsonString(json, "merkleRootHex")?.trim()?.lowercase(Locale.US)
            ?: return Result.failure(IllegalArgumentException("Missing merkleRootHex."))
        val declaredRootBytes = decodeHex32(declaredRootHex)
            ?: return Result.failure(IllegalArgumentException("Invalid 64-hex merkleRootHex."))

        val snippetsArrayStart = Regex("\"snippets\"\\s*:\\s*\\[").find(json)?.range?.last
            ?: return Result.failure(IllegalArgumentException("Missing snippets array."))
        val snippetsArrayEnd = findMatchingBracketEnd(json, snippetsArrayStart)
            ?: return Result.failure(IllegalArgumentException("Malformed snippets JSON array."))
        val arrayContent = json.substring(snippetsArrayStart + 1, snippetsArrayEnd)
        val objMatches = Regex("\\{([^{}]{1,2000})\\}", setOf(RegexOption.DOT_MATCHES_ALL)).findAll(arrayContent).toList()
        if (objMatches.isEmpty() || objMatches.size > BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS) {
            return Result.failure(IllegalArgumentException("Snippet count out of bounds (1..${BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS})."))
        }

        val parsedSnippets = mutableListOf<TheorySnippet>()
        for (m in objMatches) {
            val block = m.groupValues[1]
            val id = extractJsonString(block, "id") ?: return Result.failure(IllegalArgumentException("Missing snippet id."))
            val title = extractJsonString(block, "title") ?: return Result.failure(IllegalArgumentException("Missing snippet title."))
            val keySig = extractJsonString(block, "keySignature") ?: return Result.failure(IllegalArgumentException("Missing keySignature."))
            val roman = extractJsonString(block, "romanProgression") ?: return Result.failure(IllegalArgumentException("Missing romanProgression."))
            val tag = extractJsonString(block, "tag") ?: return Result.failure(IllegalArgumentException("Missing tag."))
            val bpm = Regex("\"bpm\"\\s*:\\s*(\\d{1,4})(?=\\s*[,}])").find(block)?.groupValues?.getOrNull(1)?.toIntOrNull()
                ?: return Result.failure(IllegalArgumentException("Missing or non-integer snippet bpm."))
            val notesStr = Regex("\"midiNotes\"\\s*:\\s*\\[([^\\]]{1,256})\\]").find(block)?.groupValues?.getOrNull(1)
                ?: return Result.failure(IllegalArgumentException("Missing midiNotes array."))
            val noteTokens = notesStr.split(',')
            if (noteTokens.any { it.trim().toIntOrNull() == null }) {
                return Result.failure(IllegalArgumentException("Malformed non-integer entry inside midiNotes array."))
            }
            val notes = noteTokens.map { it.trim().toInt() }
            val candidate = validateSnippet(TheorySnippet(id, title, keySig, roman, notes, bpm, tag))
                .getOrElse { return Result.failure(it) }
            parsedSnippets.add(candidate)
        }

        val actualRootHex = computeMerkleRootHex(parsedSnippets).getOrElse { return Result.failure(it) }
        val actualRootBytes = decodeHex32(actualRootHex)
            ?: return Result.failure(IllegalArgumentException("Internal root encoding failure."))

        if (!MessageDigest.isEqual(declaredRootBytes, actualRootBytes)) {
            return Result.failure(IllegalArgumentException("Universal Snippet Vault Merkle verification failed (tampered payload or mismatched root)."))
        }

        return Result.success(
            UniversalSnippetVault(
                formatVersion = FORMAT_VERSION,
                targetCompatibility = targetCompatibility,
                merkleRootHex = actualRootHex,
                snippets = parsedSnippets,
            ),
        )
    }

    fun runInMemorySelfTest(): Boolean {
        val starters = defaultStarterSnippets()
        val encoded = encodeVault(starters).getOrNull() ?: return false
        val decoded = decodeAndVerifyVault(encoded).getOrNull() ?: return false
        if (decoded.snippets != starters) return false

        // 1-bit payload tamper rejected
        val tampered = encoded.replace("\"bpm\": 112", "\"bpm\": 113")
        if (decodeAndVerifyVault(tampered).isSuccess) return false

        // PII rejection
        val piiBad = TheorySnippet("bad_email", "artist@example.com", "C Major", "I - V", listOf(60, 64, 67), 90, "pop")
        if (encodeVault(listOf(piiBad)).isSuccess) return false

        return true
    }

    private fun findMatchingBracketEnd(source: String, openIndex: Int): Int? {
        if (openIndex !in source.indices || source[openIndex] != '[') return null
        var depth = 0
        var inString = false
        var idx = openIndex
        while (idx < source.length) {
            val ch = source[idx]
            if (inString) {
                if (ch == '\\') {
                    idx += 2
                    continue
                }
                if (ch == '"') inString = false
            } else {
                when (ch) {
                    '"' -> inString = true
                    '[' -> depth += 1
                    ']' -> {
                        depth -= 1
                        if (depth == 0) return idx
                    }
                }
            }
            idx += 1
        }
        return null
    }

    private fun extractJsonString(source: String, key: String): String? {
        val m = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(source) ?: return null
        return unescapeJson(m.groupValues[1])
    }

    private fun escapeJson(raw: String): String = buildString(raw.length + 4) {
        raw.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun unescapeJson(raw: String): String = buildString(raw.length) {
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            if (ch == '\\' && i + 1 < raw.length) {
                when (val next = raw[i + 1]) {
                    '\\', '"' -> append(next)
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    else -> append(next)
                }
                i += 2
            } else {
                append(ch)
                i++
            }
        }
    }

    private fun decodeHex32(hex: String): ByteArray? {
        if (hex.length != 64) return null
        val out = ByteArray(32)
        for (i in 0 until 32) {
            val hi = hex[i * 2].digitToIntOrNull(16) ?: return null
            val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
