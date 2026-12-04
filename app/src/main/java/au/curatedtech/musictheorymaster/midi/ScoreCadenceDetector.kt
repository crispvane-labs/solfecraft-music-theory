package au.curatedtech.musictheorymaster.midi

enum class CadenceDemoPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val chordsMidi: List<List<Int>>,
    val summary: String,
) {
    ClassicalModulationCtoG(
        id = "cad_c_to_g",
        shortLabel = "C→G Pivot",
        label = "C Major → G Major Pivot Modulation",
        chordsMidi = listOf(
            listOf(48, 60, 64, 67), // C (I)
            listOf(53, 60, 65, 69), // F (IV)
            listOf(50, 62, 65, 69), // Dm
            listOf(55, 59, 62, 65), // G7 (V7)
            listOf(48, 60, 64, 67), // C (I / IV of G)
            listOf(57, 60, 64, 69), // Am (ii of G)
            listOf(50, 60, 66, 69), // D7 (V7/G)
            listOf(55, 59, 62, 67), // G (PAC in G)
        ),
        summary = "Demonstrates a common-chord modulation (C / Am pivot) resolving with a V7→I PAC in G major.",
    ),
    MinorDeceptiveToPac(
        id = "cad_am_dc",
        shortLabel = "Am Deceptive",
        label = "A Minor Deceptive (V7→VI) & Final PAC",
        chordsMidi = listOf(
            listOf(45, 60, 64, 69), // Am (i)
            listOf(50, 62, 65, 69), // Dm (iv)
            listOf(52, 59, 64, 68), // E7 (V)
            listOf(53, 60, 65, 69), // F (VI - Deceptive!)
            listOf(50, 62, 65, 69), // Dm (iv)
            listOf(52, 59, 62, 68), // E7 (V7)
            listOf(45, 60, 64, 69), // Am (PAC)
        ),
        summary = "Triggers an expressive V7→VI deceptive interruption to F major before sealing an A minor PAC.",
    ),
    PlagalAndHalfCadence(
        id = "cad_f_plagal",
        shortLabel = "F Plagal & HC",
        label = "F Major Half Cadence + Plagal Amen",
        chordsMidi = listOf(
            listOf(53, 60, 65, 69), // F (I)
            listOf(50, 62, 65, 69), // Dm (vi)
            listOf(58, 62, 65, 70), // Bb (IV)
            listOf(48, 60, 64, 67), // C (V - Half Cadence)
            listOf(53, 60, 65, 69), // F (I)
            listOf(58, 62, 65, 70), // Bb (IV)
            listOf(53, 60, 65, 69), // F (PC Plagal Amen)
        ),
        summary = "Pauses on dominant C (Half Cadence) then closes gently with a IV→I (B♭→F) Plagal cadence.",
    ),
}

enum class DetectedCadenceType(
    val code: String,
    val label: String,
) {
    PAC("PAC", "Perfect Authentic Cadence"),
    IAC("IAC", "Imperfect Authentic Cadence"),
    HC("HC", "Half Cadence"),
    DC("DC", "Deceptive Cadence"),
    PC("PC", "Plagal Cadence"),
}

data class DetectedCadence(
    val barStepIndex: Int,
    val cadenceType: DetectedCadenceType,
    val fromChordLabel: String,
    val toChordLabel: String,
    val localKeyLabel: String,
    val detail: String,
)

data class ScoreCadenceReport(
    val sourceTitle: String,
    val formatLabel: String,
    val chordCount: Int,
    val primaryKeyLabel: String,
    val finalKeyLabel: String,
    val modulationSummary: String,
    val hasModulation: Boolean,
    val cadences: List<DetectedCadence>,
    val auditionChords: List<List<Int>>,
    val textReport: String,
)

sealed interface ScoreCadenceResult {
    data class Success(val report: ScoreCadenceReport) : ScoreCadenceResult
    data class Failure(val reason: String) : ScoreCadenceResult
}

private data class ClassifiedChord(
    val rootPc: Int,
    val bassPc: Int,
    val topPc: Int,
    val isMinor: Boolean,
    val isDominant7: Boolean,
    val isDiminished: Boolean,
    val label: String,
    val pitchClasses: Set<Int>,
)

/**
 * Offline harmony cadence & key-modulation detector (`<= 64 KB`, zero PII).
 * Reuses `SafeScoreImporter.importAuto` for strict bounds checking & XXE refusal.
 */
object ScoreCadenceDetector {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MAX_ANALYZED_CHORDS = 64

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private data class KeyProfile(val tonicPc: Int, val isMinor: Boolean, val scalePcs: Set<Int>)

    private val majorSteps = setOf(0, 2, 4, 5, 7, 9, 11)
    private val harmMinorSteps = setOf(0, 2, 3, 5, 7, 8, 10, 11)

    private val allKeys: List<KeyProfile> = (0 until 12).flatMap { pc ->
        listOf(
            KeyProfile(pc, false, majorSteps.map { (pc + it) % 12 }.toSet()),
            KeyProfile(pc, true, harmMinorSteps.map { (pc + it) % 12 }.toSet()),
        )
    }

    fun scanPreset(preset: CadenceDemoPreset): ScoreCadenceResult =
        analyzeChords(
            sourceTitle = preset.label,
            formatLabel = "Built-In Harmonic Score",
            rawChords = preset.chordsMidi,
        )

    fun scanBytes(bytes: ByteArray): ScoreCadenceResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreCadenceResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB cap.")
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreCadenceResult.Failure(imported.reason)
            is ScoreImportResult.Success -> analyzeChords(
                sourceTitle = imported.score.title,
                formatLabel = imported.score.formatLabel,
                rawChords = imported.score.chordsMidi,
            )
        }
    }

    fun scanText(rawText: String): ScoreCadenceResult =
        scanBytes(rawText.toByteArray(Charsets.UTF_8))

    private fun keyLabel(tonicPc: Int, isMinor: Boolean): String {
        val clean = ((tonicPc % 12) + 12) % 12
        val preferFlats = clean in setOf(1, 3, 5, 8, 10) || (isMinor && clean in setOf(0, 2, 7))
        val name = if (preferFlats) flatNames[clean] else sharpNames[clean]
        return "$name ${if (isMinor) "Minor" else "Major"}"
    }

    private fun classifyChord(midis: List<Int>): ClassifiedChord {
        val cleanMidis = midis.map { it.coerceIn(24, 96) }.distinct().sorted()
        val bassPc = (cleanMidis.first() % 12 + 12) % 12
        val topPc = (cleanMidis.last() % 12 + 12) % 12
        val pcs = cleanMidis.map { (it % 12 + 12) % 12 }.toSet()

        if (pcs.size == 1) {
            val r = bassPc
            return ClassifiedChord(r, bassPc, topPc, false, false, false, sharpNames[r], pcs)
        }

        var bestRoot = bassPc
        var bestScore = Int.MIN_VALUE
        var bestMinor = false
        var bestDom7 = false
        var bestDim = false

        for (cand in pcs) {
            val hasM3 = ((cand + 4) % 12) in pcs
            val hasm3 = ((cand + 3) % 12) in pcs
            val hasP5 = ((cand + 7) % 12) in pcs
            val hasb5 = ((cand + 6) % 12) in pcs
            val hasb7 = ((cand + 10) % 12) in pcs

            var s = 0
            if (cand == bassPc) s += 4
            if (hasM3) s += 5
            if (hasm3) s += 4
            if (hasP5) s += 4
            if (hasb5 && hasm3) s += 3
            if (hasM3 && hasb7) s += 4
            if (s > bestScore) {
                bestScore = s
                bestRoot = cand
                bestMinor = hasm3 && !hasM3
                bestDom7 = hasM3 && hasb7
                bestDim = hasm3 && hasb5 && !hasP5
            }
        }

        val name = sharpNames[bestRoot]
        val suffix = when {
            bestDom7 -> "7"
            bestDim -> "°"
            bestMinor -> "m"
            else -> ""
        }
        return ClassifiedChord(bestRoot, bassPc, topPc, bestMinor, bestDom7, bestDim, "$name$suffix", pcs)
    }

    private fun estimateLocalKey(window: List<ClassifiedChord>): KeyProfile {
        val last = window.lastOrNull()
        val prev = if (window.size >= 2) window[window.size - 2] else null
        return allKeys.maxBy { kp ->
            var score = 0
            window.forEachIndexed { idx, ch ->
                val weight = idx + 1
                ch.pitchClasses.forEach { pc ->
                    if (pc in kp.scalePcs) score += 2 * weight else score -= 3 * weight
                }
                if (ch.rootPc == kp.tonicPc && ch.isMinor == kp.isMinor) score += 4 * weight
                if (ch.rootPc == (kp.tonicPc + 7) % 12 && !ch.isMinor) score += 3 * weight
            }
            if (prev != null && last != null &&
                prev.rootPc == (kp.tonicPc + 7) % 12 && !prev.isMinor &&
                last.rootPc == kp.tonicPc && last.isMinor == kp.isMinor
            ) {
                score += 14
            }
            if (last != null && last.rootPc == kp.tonicPc && last.isMinor == kp.isMinor) {
                score += 6
            }
            score
        }
    }

    private fun analyzeChords(
        sourceTitle: String,
        formatLabel: String,
        rawChords: List<List<Int>>,
    ): ScoreCadenceResult {
        val safeChords = rawChords
            .map { ch -> ch.map { it.coerceIn(24, 96) }.distinct().sorted() }
            .filter { it.isNotEmpty() }
            .take(MAX_ANALYZED_CHORDS)

        if (safeChords.size < 3) {
            return ScoreCadenceResult.Failure("Need at least 3 non-empty harmonic slices to detect cadences.")
        }

        val classified = safeChords.map { classifyChord(it) }
        val openingKey = estimateLocalKey(classified.take(4.coerceAtMost(classified.size)))
        val closingKey = estimateLocalKey(classified.takeLast(4.coerceAtMost(classified.size)))

        val cadences = mutableListOf<DetectedCadence>()
        for (i in 1 until classified.size) {
            val prev = classified[i - 1]
            val curr = classified[i]
            val windowStart = (i - 3).coerceAtLeast(0)
            val localKey = estimateLocalKey(classified.subList(windowStart, i + 1))
            val localKeyName = keyLabel(localKey.tonicPc, localKey.isMinor)

            val tonicPc = localKey.tonicPc
            val domPc = (tonicPc + 7) % 12
            val subdomPc = (tonicPc + 5) % 12
            val deceptiveTargetPc = if (localKey.isMinor) (tonicPc + 8) % 12 else (tonicPc + 9) % 12

            val isAuthenticRes = prev.rootPc == domPc && !prev.isMinor && curr.rootPc == tonicPc
            val isDeceptive = prev.rootPc == domPc && !prev.isMinor && curr.rootPc == deceptiveTargetPc
            val isPlagal = prev.rootPc == subdomPc && curr.rootPc == tonicPc
            val isPhraseBoundaryOrFinal = (i == classified.lastIndex) || (i == classified.size / 2)

            when {
                isAuthenticRes -> {
                    val isRootClosure = curr.bassPc == tonicPc && (curr.topPc == tonicPc || i == classified.lastIndex)
                    val cType = if (isRootClosure) DetectedCadenceType.PAC else DetectedCadenceType.IAC
                    cadences.add(
                        DetectedCadence(
                            barStepIndex = i + 1,
                            cadenceType = cType,
                            fromChordLabel = prev.label,
                            toChordLabel = curr.label,
                            localKeyLabel = localKeyName,
                            detail = "${prev.label}→${curr.label} (V→${if (localKey.isMinor) "i" else "I"}) in $localKeyName",
                        ),
                    )
                }
                isDeceptive -> {
                    cadences.add(
                        DetectedCadence(
                            barStepIndex = i + 1,
                            cadenceType = DetectedCadenceType.DC,
                            fromChordLabel = prev.label,
                            toChordLabel = curr.label,
                            localKeyLabel = localKeyName,
                            detail = "${prev.label}→${curr.label} (V→${if (localKey.isMinor) "VI" else "vi"}) evades tonic in $localKeyName",
                        ),
                    )
                }
                isPlagal && i >= classified.lastIndex - 2 -> {
                    cadences.add(
                        DetectedCadence(
                            barStepIndex = i + 1,
                            cadenceType = DetectedCadenceType.PC,
                            fromChordLabel = prev.label,
                            toChordLabel = curr.label,
                            localKeyLabel = localKeyName,
                            detail = "${prev.label}→${curr.label} (IV→${if (localKey.isMinor) "i" else "I"}) Plagal Amen close",
                        ),
                    )
                }
                curr.rootPc == domPc && !curr.isMinor && isPhraseBoundaryOrFinal -> {
                    cadences.add(
                        DetectedCadence(
                            barStepIndex = i + 1,
                            cadenceType = DetectedCadenceType.HC,
                            fromChordLabel = prev.label,
                            toChordLabel = curr.label,
                            localKeyLabel = localKeyName,
                            detail = "${prev.label}→${curr.label} pauses on dominant V in $localKeyName",
                        ),
                    )
                }
            }
        }

        val openLbl = keyLabel(openingKey.tonicPc, openingKey.isMinor)
        val closeLbl = keyLabel(closingKey.tonicPc, closingKey.isMinor)
        val hasMod = openingKey.tonicPc != closingKey.tonicPc || openingKey.isMinor != closingKey.isMinor
        val modSummary = if (hasMod) {
            "Modulation Detected: $openLbl → $closeLbl"
        } else {
            "Tonal Center Stable in $openLbl"
        }

        val textReport = buildString {
            appendLine("Cadence & Modulation Report (Offline Zero-PII)")
            appendLine("Score: $sourceTitle ($formatLabel)")
            appendLine("Harmonic Slices: ${safeChords.size}")
            appendLine("Opening Key: $openLbl")
            appendLine("Closing Key: $closeLbl")
            appendLine("Modulation Status: $modSummary")
            appendLine("Detected Cadences (${cadences.size}):")
            if (cadences.isEmpty()) {
                appendLine("  - No textbook phrase-ending cadence signatures isolated.")
            } else {
                cadences.forEach { c ->
                    appendLine("  - Step ${c.barStepIndex}: [${c.cadenceType.code}] ${c.detail}")
                }
            }
        }

        return ScoreCadenceResult.Success(
            ScoreCadenceReport(
                sourceTitle = sourceTitle,
                formatLabel = formatLabel,
                chordCount = safeChords.size,
                primaryKeyLabel = openLbl,
                finalKeyLabel = closeLbl,
                modulationSummary = modSummary,
                hasModulation = hasMod,
                cadences = cadences,
                auditionChords = safeChords.take(24),
                textReport = textReport,
            ),
        )
    }
}
