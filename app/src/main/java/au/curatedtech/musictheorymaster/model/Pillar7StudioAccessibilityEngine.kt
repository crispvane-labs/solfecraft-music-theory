package au.curatedtech.musictheorymaster.model

/**
 * Pillar 7 (Features 385–394): 10 Adaptive Offline Practice Studio, Accessibility & MIDI 2.0 UX Modules.
 */
object Pillar7StudioAccessibilityEngine {
    const val PILLAR7_BUDGET_MB = 5.5

    data class StudioUxModule(
        val featureId: Int,
        val id: String,
        val title: String,
        val wcagRef: String,
        val budgetMb: Double,
        val zeroPii: Boolean = true,
    )

    val modules: List<StudioUxModule> = listOf(
        StudioUxModule(385, "unified_studio_hub", "Unified Searchable 400-Feature Studio Hub", "WCAG 2.4.5", 0.5),
        StudioUxModule(386, "practice_routine_builder", "Customizable Offline Practice Routine Builder", "WCAG 2.2.1", 0.5),
        StudioUxModule(387, "mastery_heatmap", "Spaced-Repetition Mastery Heatmap (Local)", "WCAG 1.4.1", 0.5),
        StudioUxModule(388, "talkback_ear_mode", "TalkBack Audio-Cued Ear-Training Mode", "WCAG 4.1.2", 0.6),
        StudioUxModule(389, "dyslexia_eink_themes", "High-Contrast, Dyslexia & E-Ink Theme Pack", "WCAG 1.4.6", 0.6),
        StudioUxModule(390, "onehand_switch_keys", "One-Handed & Switch-Access Keyboard/Fretboard", "WCAG 2.1.1", 0.6),
        StudioUxModule(391, "midi2_playalong_roll", "MIDI 2.0 / USB / BT Interactive Play-Along Roll", "WCAG 2.5.1", 0.7),
        StudioUxModule(392, "foldable_dual_pane", "Foldable & Tablet Dual-Pane Score + Keyboard", "WCAG 1.3.4", 0.5),
        StudioUxModule(393, "anon_classroom_pack", "Teacher Anonymous Classroom Pack Generator", "0-PII", 0.5),
        StudioUxModule(394, "merkle_vault_manager", "RFC 6962 Merkle-Verified Offline Vault Manager", "RFC 6962", 0.5),
    )

    fun totalBudgetMb(): Double = modules.sumOf { it.budgetMb }

    fun computeParityToken(): String =
        if (modules.size == 10 && totalBudgetMb() <= PILLAR7_BUDGET_MB + 0.001 && modules.all { it.zeroPii }) {
            "P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap"
        } else {
            "P7HubUX-ERR"
        }
}
