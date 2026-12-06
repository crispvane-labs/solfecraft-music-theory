package au.curatedtech.musictheorymaster.model

/**
 * Feature 81: Public-Domain Lyric Syllabification & IPA Vocal Diction Coach.
 * Uses worldwide public-domain (<= 1850) melodies and standard IPA (1888) vowel guides.
 * Zero microphone permissions, zero cloud speech APIs, zero PII.
 */

data class LyricSyllableGuide(
    val syllable: String,
    val ipa: String,
    val solfege: String,
    val midiNote: Int,
)

data class LyricDictionPlan(
    val pieceId: String,
    val languageCode: String,
    val publicationYear: Int,
    val title: String,
    val syllables: List<LyricSyllableGuide>,
    val isWorldwidePublicDomain: Boolean,
    val parityToken: String,
)

object LyricIpaDictionCoachEngine {

    const val MAX_PD_YEAR = 1850

    fun buildDictionPlan(pieceId: String = "twinkle_fr_1761"): LyricDictionPlan {
        return when (pieceId.trim().lowercase()) {
            "ode_de_1824" -> {
                val syls = listOf(
                    LyricSyllableGuide("Freu-", "[fʁɔʏ]", "Mi", 64),
                    LyricSyllableGuide("de,", "[də]", "Mi", 64),
                    LyricSyllableGuide("schö-", "[ʃøː]", "Fa", 65),
                    LyricSyllableGuide("ner", "[nɐ]", "Sol", 67),
                )
                LyricDictionPlan(
                    pieceId = "ode_de_1824",
                    languageCode = "de",
                    publicationYear = 1824,
                    title = "Ode an die Freude (1824)",
                    syllables = syls,
                    isWorldwidePublicDomain = true,
                    parityToken = "LyricIPA-PD1824-${syls.size}syl-SolfegeMiFaSol-NoMic",
                )
            }
            "caro_it_1783" -> {
                val syls = listOf(
                    LyricSyllableGuide("Ca-", "[ka]", "Do", 60),
                    LyricSyllableGuide("ro", "[ɾo]", "Re", 62),
                    LyricSyllableGuide("mio", "[mi.o]", "Mi", 64),
                    LyricSyllableGuide("ben", "[bɛn]", "Fa", 65),
                )
                LyricDictionPlan(
                    pieceId = "caro_it_1783",
                    languageCode = "it",
                    publicationYear = 1783,
                    title = "Caro mio ben (1783)",
                    syllables = syls,
                    isWorldwidePublicDomain = true,
                    parityToken = "LyricIPA-PD1783-${syls.size}syl-SolfegeDoReMi-NoMic",
                )
            }
            else -> {
                val syls = listOf(
                    LyricSyllableGuide("Ah!", "[a]", "Do", 60),
                    LyricSyllableGuide("vous", "[vu]", "Do", 60),
                    LyricSyllableGuide("di-", "[di]", "Sol", 67),
                    LyricSyllableGuide("rai-je", "[ʁɛʒ]", "Sol", 67),
                )
                LyricDictionPlan(
                    pieceId = "twinkle_fr_1761",
                    languageCode = "fr",
                    publicationYear = 1761,
                    title = "Ah! vous dirai-je, maman (1761)",
                    syllables = syls,
                    isWorldwidePublicDomain = true,
                    parityToken = "LyricIPA-PD1761-${syls.size}syl-SolfegeDoReMi-NoMic",
                )
            }
        }
    }
}
