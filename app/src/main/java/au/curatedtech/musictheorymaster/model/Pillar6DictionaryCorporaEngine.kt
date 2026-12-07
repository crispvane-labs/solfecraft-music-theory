package au.curatedtech.musictheorymaster.model

/**
 * Pillar 6 (Features 373–384): 12 Offline Multi-Language Dictionaries, IPA Snippets, History & Exam Corpora.
 */
object Pillar6DictionaryCorporaEngine {
    const val PILLAR6_BUDGET_MB = 8.5

    data class KnowledgeCorpusSpec(
        val featureId: Int,
        val id: String,
        val title: String,
        val languageCount: Int,
        val budgetMb: Double,
        val trademarkNeutral: Boolean = true,
    )

    val corpora: List<KnowledgeCorpusSpec> = listOf(
        KnowledgeCorpusSpec(373, "glossary_20lang", "20-Language Music Theory Dictionary", 20, 1.2),
        KnowledgeCorpusSpec(374, "ipa_pronunciation", "Musical Terms IPA Pronunciation Guide", 12, 1.0),
        KnowledgeCorpusSpec(375, "graded_syllabus_1_4", "Graded Theory Curriculum Framework (L1–4)", 1, 0.7),
        KnowledgeCorpusSpec(376, "graded_syllabus_5_8", "Graded Theory Curriculum Framework (L5–8)", 1, 0.7),
        KnowledgeCorpusSpec(377, "history_timeline", "Interactive Music History Timeline (900–2026)", 1, 0.8),
        KnowledgeCorpusSpec(378, "composer_encyclopedia", "Public-Domain Composer Encyclopedia", 1, 0.7),
        KnowledgeCorpusSpec(379, "form_encyclopedia", "Musical Form & Sonata Architecture Atlas", 1, 0.6),
        KnowledgeCorpusSpec(380, "organology_atlas", "Acoustic Physics & Organology Instrument Atlas", 1, 0.6),
        KnowledgeCorpusSpec(381, "chord_scale_matrix", "Chord-Scale & Reharmonization Matrix", 1, 0.5),
        KnowledgeCorpusSpec(382, "counterpoint_corpus", "Species Counterpoint Rule-Checker Corpus", 1, 0.6),
        KnowledgeCorpusSpec(383, "scoring_mood_guide", "Film & Interactive Scoring Mood Guide", 1, 0.6),
        KnowledgeCorpusSpec(384, "orchestration_balance", "Orchestration Doubling & Balance Guide", 1, 0.5),
    )

    fun totalBudgetMb(): Double = corpora.sumOf { it.budgetMb }

    fun computeParityToken(): String =
        if (corpora.size == 12 && totalBudgetMb() <= PILLAR6_BUDGET_MB + 0.001 && corpora.all { it.trademarkNeutral }) {
            "P6Dict12-20LangIPA-NeutralExams-8p5MBcap"
        } else {
            "P6Dict-ERR"
        }
}
