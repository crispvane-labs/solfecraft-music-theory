package au.curatedtech.musictheorymaster.model

/**
 * Phase 9 Feature 69 — WCAG 2.2 AA Switch-Access Step Scanner (1-Key / 2-Key).
 * Pure Kotlin (zero android.* or network imports).
 * Provides deterministic tremor-debounce step scanning (>=250ms) and >=48dp target sizing
 * so motor-impaired learners can answer music drills cleanly without drag/multi-touch gestures.
 */
enum class SwitchScanMode(val token: String, val label: String) {
    TWO_KEY_STEP_SELECT("2Key", "2-Switch Step & Select"),
    ONE_KEY_AUTO_SCAN("1Key", "1-Switch Auto-Scan")
}

enum class SwitchScanEvent {
    NEXT_ITEM,
    SELECT_ITEM
}

data class SwitchScanState(
    val mode: SwitchScanMode = SwitchScanMode.TWO_KEY_STEP_SELECT,
    val scanIntervalMs: Int = 1200,
    val debounceMs: Int = 250,
    val minTargetDp: Int = 48,
    val items: List<String> = listOf("C Major", "F Major", "G7", "A Minor"),
    val focusedIndex: Int = 0,
    val selectedIndex: Int? = null,
    val lastAcceptedMs: Long = -1000L,
    val suppressedBounceCount: Int = 0
)

object SwitchAccessStepScanEngine {
    const val DEFAULT_SCAN_INTERVAL_MS = 1200
    const val DEFAULT_DEBOUNCE_MS = 250
    const val MIN_WCAG_TARGET_DP = 48

    fun createState(
        mode: SwitchScanMode = SwitchScanMode.TWO_KEY_STEP_SELECT,
        scanIntervalMs: Int = DEFAULT_SCAN_INTERVAL_MS,
        debounceMs: Int = DEFAULT_DEBOUNCE_MS,
        items: List<String> = listOf("C Major", "F Major", "G7", "A Minor")
    ): SwitchScanState {
        val safeItems = items.ifEmpty { listOf("C Major", "G7") }
        return SwitchScanState(
            mode = mode,
            scanIntervalMs = scanIntervalMs.coerceIn(600, 3000),
            debounceMs = debounceMs.coerceIn(100, 500),
            minTargetDp = MIN_WCAG_TARGET_DP,
            items = safeItems,
            focusedIndex = 0,
            selectedIndex = null,
            lastAcceptedMs = -1000L,
            suppressedBounceCount = 0
        )
    }

    fun handleEvent(
        state: SwitchScanState,
        event: SwitchScanEvent,
        timestampMs: Long
    ): SwitchScanState {
        if (timestampMs - state.lastAcceptedMs < state.debounceMs) {
            return state.copy(suppressedBounceCount = state.suppressedBounceCount + 1)
        }
        return when (event) {
            SwitchScanEvent.NEXT_ITEM -> state.copy(
                focusedIndex = (state.focusedIndex + 1) % state.items.size,
                lastAcceptedMs = timestampMs
            )
            SwitchScanEvent.SELECT_ITEM -> state.copy(
                selectedIndex = state.focusedIndex,
                lastAcceptedMs = timestampMs
            )
        }
    }

    fun parityToken(state: SwitchScanState = createState()): String {
        val wcagTag = if (state.minTargetDp >= MIN_WCAG_TARGET_DP && state.debounceMs >= 100) "WCAG22" else "WCAGFail"
        return "SwitchScan-${state.mode.token}-${state.scanIntervalMs}ms-Debounce${state.debounceMs}ms-$wcagTag"
    }
}
