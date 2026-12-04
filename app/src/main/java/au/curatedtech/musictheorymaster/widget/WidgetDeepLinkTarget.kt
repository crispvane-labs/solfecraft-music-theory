package au.curatedtech.musictheorymaster.widget

enum class WidgetDeepLinkTarget(val actionKey: String) {
    Path("path"),
    SpeedReader("speed_reader"),
    RhythmDrill("rhythm_drill"),
    SatbLab("satb_lab"),
    AnalysisLab("analysis_lab"),
    CustomDecks("custom_decks");

    companion object {
        const val EXTRA_WIDGET_TARGET = "au.curatedtech.musictheorymaster.extra.WIDGET_TARGET"
        private const val MAX_KEY_LENGTH = 32

        fun parseOrNull(raw: String?): WidgetDeepLinkTarget? {
            if (raw.isNullOrBlank() || raw.length > MAX_KEY_LENGTH) return null
            val trimmed = raw.trim()
            return entries.firstOrNull { it.actionKey == trimmed }
        }
    }
}
