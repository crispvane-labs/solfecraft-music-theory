package au.curatedtech.musictheorymaster.widget

import au.curatedtech.musictheorymaster.model.MasterSearchCatalog

data class PinnedWidgetShortcut(
    val pinKey: String,
    val label: String,
    val isUserPinned: Boolean,
)

data class PinnedWidgetSnapshot(
    val shortcuts: List<PinnedWidgetShortcut>,
    val userPinnedCount: Int,
    val statusBadge: String,
)

object PinnedWidgetShortcutsEngine {
    const val SLOT_COUNT = 3
    private const val MAX_LABEL_CHARS = 16

    private val defaultFallbacks: List<Pair<String, String>> = listOf(
        "tools-circle-of-fifths" to "Circle of 5ths",
        "tab-harmony" to "Harmony Lab",
        "lesson-mode-speed-reader" to "Speed Reader",
    )

    fun resolve(pinnedFeatureIds: List<String>): PinnedWidgetSnapshot {
        val resolvedUserPins = MasterSearchCatalog.resolvePinnedItems(pinnedFeatureIds)
        val usedKeys = LinkedHashSet<String>()
        val result = ArrayList<PinnedWidgetShortcut>(SLOT_COUNT)

        for ((pinKey, item) in resolvedUserPins) {
            if (result.size >= SLOT_COUNT) break
            if (usedKeys.add(pinKey)) {
                result += PinnedWidgetShortcut(
                    pinKey = pinKey,
                    label = compactLabel(item.title),
                    isUserPinned = true,
                )
            }
        }

        for ((fallbackKey, fallbackLabel) in defaultFallbacks) {
            if (result.size >= SLOT_COUNT) break
            if (usedKeys.add(fallbackKey) && MasterSearchCatalog.resolvePinnedItem(fallbackKey) != null) {
                result += PinnedWidgetShortcut(
                    pinKey = fallbackKey,
                    label = fallbackLabel,
                    isUserPinned = false,
                )
            }
        }

        val count = resolvedUserPins.size
        val badge = if (count > 0) {
            "$count pinned"
        } else {
            "Tap Pin in app"
        }

        return PinnedWidgetSnapshot(
            shortcuts = result,
            userPinnedCount = count,
            statusBadge = badge,
        )
    }

    internal fun compactLabel(title: String): String {
        val trimmed = title.trim()
        if (trimmed.length <= MAX_LABEL_CHARS) return trimmed
        val beforeParen = trimmed.substringBefore(" (").trim()
        if (beforeParen.length in 1..MAX_LABEL_CHARS) return beforeParen
        val beforeColon = trimmed.substringBefore(":").trim()
        if (beforeColon.length in 1..MAX_LABEL_CHARS) return beforeColon
        return trimmed.take(MAX_LABEL_CHARS - 1).trimEnd() + "…"
    }
}
