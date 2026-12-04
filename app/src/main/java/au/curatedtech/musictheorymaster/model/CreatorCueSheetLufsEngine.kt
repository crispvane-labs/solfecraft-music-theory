package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

/**
 * Pure-Kotlin YouTube Studio Creator Cue-Sheet, Chapter Timestamp & -14.0 LUFS Loudness Planner.
 * Zero network calls, zero scraping, zero YouTube downloading — strictly creator-side metadata & PCM math.
 */

data class CreatorChapterEntry(
    val startSeconds: Int,
    val title: String,
)

data class CreatorCueSheetAudit(
    val isChapterValid: Boolean,
    val chapterCount: Int,
    val minGapSeconds: Int,
    val measuredLufsTenths: Int,
    val truePeakTenthsDb: Int,
    val normalizationAttenuationTenthsDb: Int,
    val peakStatus: String,
    val formattedCueSheet: String,
    val parityToken: String,
)

object CreatorCueSheetLufsEngine {

    const val YOUTUBE_TARGET_LUFS_TENTHS = -140
    const val YOUTUBE_TRUE_PEAK_CEILING_TENTHS = -10
    const val MIN_CHAPTERS = 3
    const val MIN_CHAPTER_GAP_SECONDS = 10

    private val disallowedTextRe = Regex(
        "(<script|javascript:|https?://|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|\\|)",
        RegexOption.IGNORE_CASE,
    )

    fun starterChapters(): List<CreatorChapterEntry> = listOf(
        CreatorChapterEntry(0, "Intro Cadence"),
        CreatorChapterEntry(24, "ii-V-I Breakdown"),
        CreatorChapterEntry(52, "Modal Turnaround"),
        CreatorChapterEntry(88, "Practice Loop"),
    )

    fun formatTimestamp(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun formatTenths(tenths: Int): String {
        val sign = if (tenths < 0) "-" else ""
        val a = abs(tenths)
        return "$sign${a / 10}.${a % 10}"
    }

    fun evaluateCueSheetAndLoudness(
        chapters: List<CreatorChapterEntry> = starterChapters(),
        measuredLufsTenths: Int = -142,
        truePeakTenthsDb: Int = -12,
    ): CreatorCueSheetAudit {
        val sorted = chapters.sortedBy { it.startSeconds }
        var minGap = Int.MAX_VALUE
        var textSafe = true
        for (i in sorted.indices) {
            val title = sorted[i].title.trim()
            if (title.isEmpty() || title.length > 80 || disallowedTextRe.containsMatchIn(title)) {
                textSafe = false
            }
            if (i > 0) {
                val gap = sorted[i].startSeconds - sorted[i - 1].startSeconds
                if (gap < minGap) minGap = gap
            }
        }
        if (minGap == Int.MAX_VALUE) minGap = 0

        val startsAtZero = sorted.isNotEmpty() && sorted.first().startSeconds == 0
        val valid = startsAtZero && sorted.size >= MIN_CHAPTERS && minGap >= MIN_CHAPTER_GAP_SECONDS && textSafe

        // YouTube attenuates tracks louder than -14.0 LUFS and does not boost quieter tracks
        val attenuationTenths = if (measuredLufsTenths > YOUTUBE_TARGET_LUFS_TENTHS) {
            measuredLufsTenths - YOUTUBE_TARGET_LUFS_TENTHS
        } else {
            0
        }
        val peakStatus = if (truePeakTenthsDb <= YOUTUBE_TRUE_PEAK_CEILING_TENTHS) "PeakSafe" else "PeakTrim"
        val anchor = if (startsAtZero) "00:00" else formatTimestamp(sorted.firstOrNull()?.startSeconds ?: 0)
        val formatted = sorted.joinToString("\n") { "${formatTimestamp(it.startSeconds)} ${it.title.trim()}" }
        val lufsStr = formatTenths(measuredLufsTenths)
        val token = "YT-${sorted.size}ch-$anchor-${lufsStr}LUFS-$peakStatus"

        return CreatorCueSheetAudit(
            isChapterValid = valid,
            chapterCount = sorted.size,
            minGapSeconds = minGap,
            measuredLufsTenths = measuredLufsTenths,
            truePeakTenthsDb = truePeakTenthsDb,
            normalizationAttenuationTenthsDb = attenuationTenths,
            peakStatus = peakStatus,
            formattedCueSheet = formatted,
            parityToken = token,
        )
    }
}
