package au.curatedtech.musictheorymaster.widget

import au.curatedtech.musictheorymaster.data.PinnedFeaturesCodec
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog

enum class WidgetDeepLinkTarget(val actionKey: String) {
    Path("path"),
    SpeedReader("speed_reader"),
    RhythmDrill("rhythm_drill"),
    SatbLab("satb_lab"),
    AnalysisLab("analysis_lab"),
    CustomDecks("custom_decks"),
    Search("search"),
    PinnedFeature("pinned_feature");

    companion object {
        const val EXTRA_WIDGET_TARGET = "au.curatedtech.musictheorymaster.extra.WIDGET_TARGET"
        const val EXTRA_WIDGET_PIN_KEY = "au.curatedtech.musictheorymaster.extra.WIDGET_PIN_KEY"
        private const val MAX_KEY_LENGTH = 32

        fun parseOrNull(raw: String?): WidgetDeepLinkTarget? {
            if (raw.isNullOrBlank() || raw.length > MAX_KEY_LENGTH) return null
            val trimmed = raw.trim()
            return entries.firstOrNull { it.actionKey == trimmed }
        }

        fun parsePinKeyOrNull(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            val clean = PinnedFeaturesCodec.sanitizeId(raw) ?: return null
            return if (MasterSearchCatalog.resolvePinnedItem(clean) != null) clean else null
        }
    }
}
