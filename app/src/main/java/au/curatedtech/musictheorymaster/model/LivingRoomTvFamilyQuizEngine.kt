package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Google TV / Living-Room 10-Foot D-Pad Cooperative Family Quiz
 * & Zero-PII Printable Milestone Certificate Exporter.
 * Also defines and computes the canonical Phase 8 (v31 — 64/64) 6-runtime parity vector.
 */

data class LivingRoomTvQuizProfile(
    val viewingDistanceFeet: Int,
    val minTitleSp: Int,
    val minFocusTargetDp: Int,
    val dpadTargets: Int,
    val automotivePolicy: String,
    val wildlifeAvatars: List<String>,
    val certificateSvg: String,
    val parityToken: String,
)

object LivingRoomTvFamilyQuizEngine {

    const val EXPECTED_PHASE8_PARITY =
        "VTT-3cues-42ch-KidsSafe-WCAGAA|SafeEar-75dB-GainCap-6dB-ParentGateOK|KidsCurwen-DoMiSol-Pent5-AC9AMU2-ZeroAds|SchemaLD-FamilyTrue-AdSenseSafe-0Clickbait|MTM_SOCRATIC_V1-3hints-GroundTruthOK|OrffPentC-DropFB-RecBAGC-Uke1Finger|PDSong-Twinkle1761-ChildD4B4-SafeKeyD|TV10ft-DPad4-CoopQuiz-KoalaPlatypus-0PII"

    val WILDLIFE_AVATARS = listOf("Koala", "Platypus", "Kookaburra", "Wombat")

    private val disallowedCertPattern = Regex(
        """([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|/Users/|<script|<iframe|\+?\d[\d\s().-]{6,}\d)""",
        RegexOption.IGNORE_CASE,
    )

    private fun escapeXml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun buildZeroPiiCertificateSvg(
        avatar: String = "Koala",
        milestoneTitle: String = "Pentatonic Ensemble Explorer",
    ): Result<String> {
        val cleanAvatar = avatar.trim()
        val cleanTitle = milestoneTitle.trim()
        if (cleanAvatar.isEmpty() || cleanTitle.isEmpty() ||
            disallowedCertPattern.containsMatchIn(cleanAvatar) ||
            disallowedCertPattern.containsMatchIn(cleanTitle)
        ) {
            return Result.failure(IllegalArgumentException("Certificate rejected PII or unsafe markup."))
        }
        val svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 480 200">
  <rect width="480" height="200" rx="16" fill="#0F172A"/>
  <rect x="10" y="10" width="460" height="180" rx="12" fill="none" stroke="#38BDF8" stroke-width="2"/>
  <text x="240" y="54" text-anchor="middle" fill="#94A3B8" font-family="sans-serif" font-size="14">MUSIC THEORY MASTER • ZERO-PII FAMILY CERTIFICATE</text>
  <text x="240" y="104" text-anchor="middle" fill="#F8FAFC" font-family="sans-serif" font-size="24" font-weight="bold">${escapeXml(cleanAvatar)} Team</text>
  <text x="240" y="144" text-anchor="middle" fill="#34D399" font-family="sans-serif" font-size="16">${escapeXml(cleanTitle)}</text>
</svg>"""
        return Result.success(svg)
    }

    fun buildLivingRoomQuiz(
        leadAvatars: List<String> = listOf("Koala", "Platypus"),
        dpadTargets: Int = 4,
    ): Result<LivingRoomTvQuizProfile> {
        val safeAvatars = leadAvatars.filter { it in WILDLIFE_AVATARS }.ifEmpty { listOf("Koala", "Platypus") }
        val safeDpad = dpadTargets.coerceIn(2, 6)
        val badgeLabel = safeAvatars.take(2).joinToString("")
        val svg = buildZeroPiiCertificateSvg(
            avatar = safeAvatars.joinToString(" & "),
            milestoneTitle = "Cooperative Family Theory Quiz",
        ).getOrElse { return Result.failure(it) }

        val token = "TV10ft-DPad$safeDpad-CoopQuiz-$badgeLabel-0PII"
        return Result.success(
            LivingRoomTvQuizProfile(
                viewingDistanceFeet = 10,
                minTitleSp = 32,
                minFocusTargetDp = 48,
                dpadTargets = safeDpad,
                automotivePolicy = "ParkedOnly",
                wildlifeAvatars = WILDLIFE_AVATARS,
                certificateSvg = svg,
                parityToken = token,
            ),
        )
    }

    fun computePhase8ParityVector(): String {
        val t1 = YouTubeWebVttKidsCaptionEngine.evaluateWebVttCaptions().parityToken
        val t2 = FamilySafeListeningGuardEngine.evaluateSafeListening().parityToken
        val t3 = YoungBeginnerChimeCurwenEngine.buildBeginnerCurwenPack().parityToken
        val t4 = BloggerAdSenseFaqSchemaEngine.auditAndBuildSchema().parityToken
        val t5 = GroundedSocraticTutorVerifierEngine.verifyAndBuildSocraticCard().parityToken
        val t6 = FamilyOrffRecorderUkuleleEngine.buildEnsemble().parityToken
        val t7 = PublicDomainFamilySongbookEngine.transposeForSafeVoice().getOrThrow().parityToken
        val t8 = buildLivingRoomQuiz().getOrThrow().parityToken
        return listOf(t1, t2, t3, t4, t5, t6, t7, t8).joinToString("|")
    }
}
