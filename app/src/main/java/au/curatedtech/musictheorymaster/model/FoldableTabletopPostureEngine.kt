package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Foldable Hinge-Aware Tabletop & Book Adaptive Layout Engine.
 * Solves split-pane upper/lower or left/right dimensions around physical hinge bounds.
 */

enum class FoldablePostureMode(val label: String) {
    FLAT_COMPACT("Flat Compact"),
    FLAT_EXPANDED("Flat Expanded"),
    TABLETOP_HALF_OPENED("Tabletop"),
    BOOK_HALF_OPENED("Book"),
}

data class FoldableSplitGeometry(
    val posture: FoldablePostureMode,
    val primaryPaneDp: Int,
    val hingeGutterDp: Int,
    val secondaryPaneDp: Int,
    val upperRole: String,
    val lowerRole: String,
    val parityToken: String,
)

object FoldableTabletopPostureEngine {

    fun solveTabletopSplit(
        totalHeightDp: Int,
        hingeTopDp: Int,
        hingeBottomDp: Int,
        isHalfOpened: Boolean,
    ): FoldableSplitGeometry {
        val total = totalHeightDp.coerceIn(320, 2400)
        if (!isHalfOpened) {
            val mode = if (total >= 800) FoldablePostureMode.FLAT_EXPANDED else FoldablePostureMode.FLAT_COMPACT
            return FoldableSplitGeometry(
                posture = mode,
                primaryPaneDp = total,
                hingeGutterDp = 0,
                secondaryPaneDp = 0,
                upperRole = "Unified Responsive Canvas",
                lowerRole = "Inline Docked Controls",
                parityToken = "${mode.label}-$total/0/0dp",
            )
        }
        val top = hingeTopDp.coerceIn(120, total - 120)
        val bottom = hingeBottomDp.coerceIn(top, total - 120)
        val gutter = (bottom - top).coerceAtLeast(0)
        val lower = (total - bottom).coerceAtLeast(0)
        return FoldableSplitGeometry(
            posture = FoldablePostureMode.TABLETOP_HALF_OPENED,
            primaryPaneDp = top,
            hingeGutterDp = gutter,
            secondaryPaneDp = lower,
            upperRole = "Angled Stave, Harmony & Analyzer Deck",
            lowerRole = "Flat Touch Keyboard, Fretboard & Tactile Pad",
            parityToken = "Tabletop-$top/$gutter/${lower}dp",
        )
    }

    fun solveBookSplit(
        totalWidthDp: Int,
        hingeLeftDp: Int,
        hingeRightDp: Int,
        isHalfOpened: Boolean,
    ): FoldableSplitGeometry {
        val total = totalWidthDp.coerceIn(320, 2400)
        if (!isHalfOpened) {
            return FoldableSplitGeometry(
                posture = FoldablePostureMode.FLAT_EXPANDED,
                primaryPaneDp = total,
                hingeGutterDp = 0,
                secondaryPaneDp = 0,
                upperRole = "Wide Score & Reference",
                lowerRole = "Standard Controls",
                parityToken = "Flat-$total/0/0dp",
            )
        }
        val left = hingeLeftDp.coerceIn(120, total - 120)
        val right = hingeRightDp.coerceIn(left, total - 120)
        val gutter = (right - left).coerceAtLeast(0)
        val rhs = (total - right).coerceAtLeast(0)
        return FoldableSplitGeometry(
            posture = FoldablePostureMode.BOOK_HALF_OPENED,
            primaryPaneDp = left,
            hingeGutterDp = gutter,
            secondaryPaneDp = rhs,
            upperRole = "Left Reference Score & Theory Guide",
            lowerRole = "Right Interactive Notation & Quiz",
            parityToken = "Book-$left/$gutter/${rhs}dp",
        )
    }
}
