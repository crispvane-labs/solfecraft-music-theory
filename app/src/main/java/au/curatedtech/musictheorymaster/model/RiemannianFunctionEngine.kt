package au.curatedtech.musictheorymaster.model

data class RiemannianChordSpec(
    val roman: String,
    val riemannSymbol: String,
    val germanPoleName: String,
    val poleRole: String,
    val midiOffsetsFromTonic: List<Int>,
)

data class RiemannianProgressionSpec(
    val id: String,
    val title: String,
    val isMinor: Boolean,
    val romanLabels: List<String>,
)

object RiemannianFunctionEngine {

    val majorSpecs: List<RiemannianChordSpec> = listOf(
        RiemannianChordSpec("I", "T", "Tonika", "Tonic Center", listOf(0, 4, 7)),
        RiemannianChordSpec("ii", "Sp", "Subdominantparallele", "Subdominant Relative", listOf(2, 5, 9)),
        RiemannianChordSpec("iii", "Dp", "Dominantparallele", "Dominant Relative", listOf(4, 7, 11)),
        RiemannianChordSpec("IV", "S", "Subdominante", "Subdominant Pole", listOf(5, 9, 12)),
        RiemannianChordSpec("V", "D", "Dominante", "Dominant Pole", listOf(7, 11, 14)),
        RiemannianChordSpec("V7", "D7", "Dominantseptakkord", "Dominant Seventh", listOf(7, 11, 14, 17)),
        RiemannianChordSpec("vi", "Tp", "Tonikaparallele", "Tonic Relative", listOf(9, 12, 16)),
        RiemannianChordSpec("vii°", "Đ7", "Verkürzter D7", "Incomplete D7 (Leading Pole)", listOf(11, 14, 17)),
    )

    val minorSpecs: List<RiemannianChordSpec> = listOf(
        RiemannianChordSpec("i", "t", "Molltonika", "Minor Tonic Center", listOf(0, 3, 7)),
        RiemannianChordSpec("ii°", "s6", "Subdominante + Sexte", "Minor Subdominant Color", listOf(2, 5, 8)),
        RiemannianChordSpec("♭III", "tP", "Tonikaparallele (Moll)", "Relative Major of Minor Tonic", listOf(3, 7, 10)),
        RiemannianChordSpec("iv", "s", "Mollsubdominante", "Minor Subdominant Pole", listOf(5, 8, 12)),
        RiemannianChordSpec("V", "D", "Durdominante (Harmonic)", "Raised-3rd Dominant Pole", listOf(7, 11, 14)),
        RiemannianChordSpec("v", "d", "Molldominante", "Natural Minor Dominant", listOf(7, 10, 14)),
        RiemannianChordSpec("♭VI", "sP", "Subdominantparallele", "Subdominant Major Relative", listOf(8, 12, 15)),
        RiemannianChordSpec("♭VII", "dP", "Dominantparallele", "Natural Dominant Relative", listOf(10, 14, 17)),
    )

    val progressions: List<RiemannianProgressionSpec> = listOf(
        RiemannianProgressionSpec("riemann_sp_d7", "Cadential Functional Cycle", false, listOf("I", "ii", "V7", "I")),
        RiemannianProgressionSpec("riemann_tp_s_d", "Relative Pole Plagal-Dominant", false, listOf("I", "vi", "IV", "V", "I")),
        RiemannianProgressionSpec("riemann_minor_d7", "Minor Pole Cadence", true, listOf("i", "iv", "V", "i")),
        RiemannianProgressionSpec("riemann_shortened_d7", "Shortened Dominant (Đ7)", false, listOf("I", "IV", "vii°", "I")),
    )

    fun mapToRiemannian(roman: String, isMinor: Boolean = false): String {
        val list = if (isMinor) minorSpecs else majorSpecs
        val clean = roman.trim()
        return list.firstOrNull { it.roman == clean }?.riemannSymbol ?: clean
    }

    fun formatDualLabel(roman: String, isMinor: Boolean = false): String {
        val sym = mapToRiemannian(roman, isMinor)
        return "$roman | $sym"
    }

    fun buildProgressionChords(spec: RiemannianProgressionSpec, rootPitchClass: Int = 0): List<List<Int>> {
        val catalog = if (spec.isMinor) minorSpecs else majorSpecs
        val base = 60 + (((rootPitchClass % 12) + 12) % 12)
        return spec.romanLabels.mapNotNull { r ->
            catalog.firstOrNull { it.roman == r }?.midiOffsetsFromTonic?.map { (base + it).coerceIn(36, 96) }
        }
    }
}
