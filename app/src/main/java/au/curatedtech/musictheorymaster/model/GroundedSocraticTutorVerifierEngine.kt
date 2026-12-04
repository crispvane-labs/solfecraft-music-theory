package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Offline Deterministic Ground-Truth Music-Theory Verifier & Socratic Hint Packager
 * (MTM_SOCRATIC_V1) for family-safe study alongside Gemini, NotebookLM & Antigravity.
 * Zero cloud calls, zero API keys, zero PII.
 */

data class SocraticTutorCard(
    val topicTitle: String,
    val expectedPitchClasses: List<Int>,
    val groundTruthVerified: Boolean,
    val diagnosticNote: String,
    val hints: List<String>,
    val redactedPiiCount: Int,
    val markdownCard: String,
    val parityToken: String,
)

object GroundedSocraticTutorVerifierEngine {

    private val piiRegex = Regex(
        """([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|/Users/[A-Za-z0-9._-]+|\+?\d[\d\s().-]{6,}\d)""",
        RegexOption.IGNORE_CASE,
    )

    private val noteNames = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

    private val qualityIntervals = mapOf(
        "maj" to listOf(0, 4, 7),
        "min" to listOf(0, 3, 7),
        "dom7" to listOf(0, 4, 7, 10),
        "maj7" to listOf(0, 4, 7, 11),
        "min7" to listOf(0, 3, 7, 10),
        "hdim7" to listOf(0, 3, 6, 10),
    )

    fun expectedPitchClassesFor(rootPc: Int, chordQuality: String): List<Int> {
        val root = ((rootPc % 12) + 12) % 12
        val intervals = qualityIntervals[chordQuality.trim().lowercase()] ?: listOf(0, 4, 7)
        return intervals.map { (root + it) % 12 }
    }

    fun verifyIntervalSemitones(fromMidi: Int, toMidi: Int, claimedSemitones: Int): Boolean {
        return kotlin.math.abs(toMidi - fromMidi) == claimedSemitones
    }

    fun verifyAndBuildSocraticCard(
        rootPc: Int = 0,
        chordQuality: String = "maj7",
        claimedPitchClasses: List<Int> = listOf(0, 4, 7, 11),
        studentNote: String = "Practice Cmaj7 guide tones smoothly",
    ): SocraticTutorCard {
        val safeRoot = ((rootPc % 12) + 12) % 12
        val safeQuality = chordQuality.trim().lowercase().ifEmpty { "maj7" }
        val expected = expectedPitchClassesFor(safeRoot, safeQuality)
        val normalizedClaim = claimedPitchClasses.map { ((it % 12) + 12) % 12 }.distinct().sorted()
        val verified = expected.sorted() == normalizedClaim

        val rootName = noteNames[safeRoot]
        val expectedNames = expected.map { noteNames[it] }.joinToString("-")
        val diagnostic = if (verified) {
            "Verified exact pitch classes ($expectedNames) for $rootName$safeQuality."
        } else {
            "Hallucination guard caught mismatch: expected $expectedNames for $rootName$safeQuality."
        }

        val matches = piiRegex.findAll(studentNote).count()
        val scrubbedNote = piiRegex.replace(studentNote, "[REDACTED_PII]")

        val hints = listOf(
            "Hint 1: Start from root $rootName and count 4 semitones up for the major third (or 3 for minor).",
            "Hint 2: Verify the fifth sits 7 semitones above $rootName (or 6 for diminished).",
            "Hint 3: Check the top tension tone against the root octave before checking the answer.",
        )

        val md = buildString {
            appendLine("# MTM_SOCRATIC_V1 — Grounded Socratic Study Card")
            appendLine("- Topic: $rootName$safeQuality Spelling & Voice-Leading")
            appendLine("- Ground-Truth Check: ${if (verified) "PASS" else "FLAGGED"} — $diagnostic")
            appendLine("- Learner Note (Sanitized): $scrubbedNote")
            appendLine()
            hints.forEach { appendLine("- $it") }
            appendLine()
            appendLine("> Spoiler Answer: **$expectedNames**")
        }

        val gtTag = if (verified) "GroundTruthOK" else "GroundTruthFlag"
        val token = "MTM_SOCRATIC_V1-${hints.size}hints-$gtTag"

        return SocraticTutorCard(
            topicTitle = "$rootName$safeQuality Socratic Check",
            expectedPitchClasses = expected,
            groundTruthVerified = verified,
            diagnosticNote = diagnostic,
            hints = hints,
            redactedPiiCount = matches,
            markdownCard = md,
            parityToken = token,
        )
    }
}
