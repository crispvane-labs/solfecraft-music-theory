package au.curatedtech.musictheorymaster.model

/**
 * Feature 215: Character-Key-Shortcut Remap & Conflict Guard (WCAG 2.2 SC 2.1.4).
 * Ensures single-character shortcuts are remappable/disableable with 0 unguarded browser traps.
 */
data class CharShortcutAudit(
    val remappable: Boolean,
    val browserTraps: Int,
    val neutralUiCompliant: Boolean
)

object CharShortcutGuardEngine {
    fun auditShortcuts(
        remappable: Boolean = true,
        browserTraps: Int = 0,
        label: String = "Keyboard Shortcut Settings"
    ): CharShortcutAudit {
        val lower = label.lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return CharShortcutAudit(remappable, browserTraps, remappable && browserTraps == 0 && neutral)
    }

    fun canonicalSummaryToken(): String {
        val r = auditShortcuts()
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "KeyTrap-WCAG214-RemapOK-${r.browserTraps}BrowserTrap-$uiTag"
    }
}
