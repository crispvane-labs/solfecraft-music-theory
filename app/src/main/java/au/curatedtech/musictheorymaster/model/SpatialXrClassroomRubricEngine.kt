package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Android XR Spatial Stave, ChromeOS Keyboard-First & Google Classroom Zero-PII Rubric Engine.
 * Enforces anonymous ANON_CODE identifiers aligned to Australian Curriculum v9.0 (AC9AMU8E01) and computes
 * the canonical Phase 7 (v30) 6-runtime parity vector.
 */

data class SpatialXrPaneProfile(
    val paneWidthDp: Int,
    val viewingDepthCm: Int,
    val minSpatialTargetDp: Int,
    val automotivePolicy: String,
    val chromeOsShortcuts: List<String>,
)

data class ClassroomRubricExport(
    val anonCode: String,
    val curriculumCode: String,
    val masteryPercent: Int,
    val csvText: String,
    val spatialProfile: SpatialXrPaneProfile,
    val parityToken: String,
)

object SpatialXrClassroomRubricEngine {

    const val EXPECTED_PHASE7_PARITY =
        "YT-4ch-00:00--14.2LUFS-PeakSafe|MTM_STEM_V1-4b-af2d1948e58f|BlogHTML-2ideas-APA7Note1-Ref0|MTM_STUDY_BRIEF_V1-2t-Redacted1|Pelog7-120,270,540,670,790c-ICIP|FFT1024-F0:220Hz-H5:1100Hz-Ah|WerckIII-A415-696c-FB65:52,55,59,60|XR-960dp-56t-AC9AMU8E01-ANON_CODE"

    private val anonCodeRe = Regex("^[A-Z0-9_-]{3,20}$")
    private val formulaInjectionPrefix = setOf('=', '+', '-', '@', '\t', '\r')

    val CHROME_OS_SHORTCUTS = listOf(
        "Space: Audition Active Chord",
        "1-7: Diatonic Scale Degree",
        "[ / ]: Transpose -1 / +1 Semitone",
        "Alt+P: Toggle Sensory Calm",
    )

    fun validateAnonCode(raw: String): Result<String> {
        val clean = raw.trim().uppercase()
        if (clean.isEmpty() || clean.first() in formulaInjectionPrefix || !anonCodeRe.matches(clean)) {
            return Result.failure(IllegalArgumentException("Invalid or PII-risk anonymous classroom code: $raw"))
        }
        return Result.success(clean)
    }

    fun buildSpatialRubric(
        anonCode: String = "STU-042",
        curriculumCode: String = "AC9AMU8E01",
        masteryPercent: Int = 92,
        paneWidthDp: Int = 960,
        minTargetDp: Int = 56,
    ): Result<ClassroomRubricExport> {
        val safeCode = validateAnonCode(anonCode).getOrElse { return Result.failure(it) }
        val safeCurr = curriculumCode.trim().uppercase().takeIf { anonCodeRe.matches(it) }
            ?: return Result.failure(IllegalArgumentException("Invalid curriculum code."))
        val safePct = masteryPercent.coerceIn(0, 100)
        val safeWidth = paneWidthDp.coerceIn(600, 1600)
        val safeTarget = minTargetDp.coerceIn(48, 72)

        val profile = SpatialXrPaneProfile(
            paneWidthDp = safeWidth,
            viewingDepthCm = 150,
            minSpatialTargetDp = safeTarget,
            automotivePolicy = "ParkedOnly",
            chromeOsShortcuts = CHROME_OS_SHORTCUTS,
        )
        val csv = buildString {
            appendLine("ANON_CODE,CURRICULUM_CODE,MASTERY_PCT,XR_PANE_DP,MIN_TARGET_DP")
            appendLine("$safeCode,$safeCurr,$safePct,$safeWidth,$safeTarget")
        }
        val token = "XR-${safeWidth}dp-${safeTarget}t-$safeCurr-ANON_CODE"
        return Result.success(
            ClassroomRubricExport(
                anonCode = safeCode,
                curriculumCode = safeCurr,
                masteryPercent = safePct,
                csvText = csv,
                spatialProfile = profile,
                parityToken = token,
            ),
        )
    }

    fun computePhase7ParityVector(): String {
        val t1 = CreatorCueSheetLufsEngine.evaluateCueSheetAndLoudness().parityToken
        val t2 = ProceduralSafeBackingStemEngine.sealStem().parityToken
        val t3 = BloggerLessonHtmlExporterEngine.buildSemanticLessonHtml().parityToken
        val t4 = SanitizedAiStudyPromptEngine.buildStudyBrief().parityToken
        val t5 = OceaniaGamelanTuningEngine.buildTuningProfile().parityToken
        val t6 = HelmholtzOvertoneSpectrumEngine.analyzeOvertoneFormant().parityToken
        val t7 = HistoricalTemperamentContinuoEngine.realizeContinuo().parityToken
        val t8 = buildSpatialRubric().getOrThrow().parityToken
        return listOf(t1, t2, t3, t4, t5, t6, t7, t8).joinToString("|")
    }
}
