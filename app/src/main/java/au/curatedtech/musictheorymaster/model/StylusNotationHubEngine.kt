package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Tablet Stylus Notation Pad & Ambient Docked Hub Reference Engine.
 * Normalizes raw stylus canvas strokes into beat-and-staff anchored coordinates (resize-invariant)
 * and computes calm Circle-of-Fifths Ambient Hub key slots.
 */

data class AnchoredStylusPoint(
    val beatTenths: Int,
    val staffHalfStepOffset: Int,
    val pressurePercent: Int,
    val hubKeyLabel: String,
    val parityToken: String,
) {
    val beatFormatted: String
        get() = "${beatTenths / 10}.${beatTenths % 10}"
}

object StylusNotationHubEngine {

    private val pitchClassLabels = listOf(
        "C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B",
    )

    fun hubKeyForCircleSlot(slot: Int): String {
        val norm = ((slot % 12) + 12) % 12
        val pc = (norm * 7) % 12
        return pitchClassLabels[pc]
    }

    fun anchorStylusPoint(
        xPx: Int,
        measureStartPx: Int,
        measureWidthPx: Int,
        beatsPerBar: Int,
        yPx: Int,
        middleCYpx: Int,
        halfSpacePx: Int,
        pressurePercent: Int = 78,
        hubSlot: Int = 2,
    ): AnchoredStylusPoint {
        val safeWidth = measureWidthPx.coerceAtLeast(1)
        val safeBeats = beatsPerBar.coerceIn(1, 16)
        val safeHalfSpace = halfSpacePx.coerceAtLeast(1)
        val clampedDx = (xPx - measureStartPx).coerceIn(0, safeWidth)
        val beatTenths = (clampedDx * safeBeats * 10) / safeWidth
        val staffOffset = (middleCYpx - yPx) / safeHalfSpace
        val hubKey = hubKeyForCircleSlot(hubSlot)
        val signedStaff = if (staffOffset >= 0) "+$staffOffset" else "$staffOffset"
        val beatStr = "${beatTenths / 10}.${beatTenths % 10}"
        return AnchoredStylusPoint(
            beatTenths = beatTenths,
            staffHalfStepOffset = staffOffset,
            pressurePercent = pressurePercent.coerceIn(0, 100),
            hubKeyLabel = hubKey,
            parityToken = "Stylus-B$beatStr-S$signedStaff-Hub$hubKey",
        )
    }

    fun projectBeatToCanvasX(
        beatTenths: Int,
        measureStartPx: Int,
        measureWidthPx: Int,
        beatsPerBar: Int,
    ): Int {
        val safeBeats = beatsPerBar.coerceIn(1, 16)
        return measureStartPx + (beatTenths.coerceIn(0, safeBeats * 10) * measureWidthPx.coerceAtLeast(1)) / (safeBeats * 10)
    }
}
